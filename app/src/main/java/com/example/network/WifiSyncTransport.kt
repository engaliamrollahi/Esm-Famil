package com.example.network

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import com.example.model.DiscoveredPeer
import com.example.model.LocalTransportType
import com.example.model.MAX_MULTIPLAYER_PLAYERS
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

class WifiSyncTransport(
    context: Context,
    private val scope: CoroutineScope,
    private val onClientConnected: (clientId: String, peerLabel: String) -> Unit,
    private val onMessage: (senderClientId: String, SyncMessage) -> Unit,
    private val onPeersUpdated: (List<DiscoveredPeer>) -> Unit,
    private val onError: (String) -> Unit,
    private val onClientDisconnected: (clientId: String, reason: String) -> Unit,
) {
    private data class ClientConnection(
        val id: String,
        val socket: Socket,
        val writer: BufferedWriter,
        val writeMutex: Mutex = Mutex(),
    )

    private val appContext = context.applicationContext
    private val nsdManager: NsdManager? by lazy {
        appContext.getSystemService(Context.NSD_SERVICE) as? NsdManager
    }
    private val wifiManager: WifiManager? by lazy {
        appContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    }

    private var multicastLock: WifiManager.MulticastLock? = null
    private var serverSocket: ServerSocket? = null
    private val connections = ConcurrentHashMap<String, ClientConnection>()
    private val clientCounter = AtomicInteger(0)

    private var registrationListener: NsdManager.RegistrationListener? = null
    private var discoveryListener: NsdManager.DiscoveryListener? = null

    private var ioJob: Job? = null
    private val resolveMutex = Mutex()
    private val discoveredMap = LinkedHashMap<String, DiscoveredPeer>()

    @Volatile
    private var isClosed = false

    @Volatile
    private var acceptingNewClients = false

    @Volatile
    private var isHostRole = false

    fun startHosting(
        roomDisplayName: String,
        maxGuests: Int = MAX_MULTIPLAYER_PLAYERS - 1,
        onReady: (ipAddress: String, port: Int, registeredName: String) -> Unit,
    ) {
        close()
        isClosed = false
        isHostRole = true
        acceptingNewClients = true
        clientCounter.set(0)

        ioJob = scope.launch(Dispatchers.IO) {
            try {
                acquireMulticastLock()
                val server = ServerSocket(0)
                serverSocket = server
                val port = server.localPort
                val ip = resolveLocalIpv4Address() ?: "127.0.0.1"
                val serviceName = "EsmFamil-$roomDisplayName"

                registerNsdService(serviceName, port)
                withContext(Dispatchers.Main) {
                    onReady(ip, port, serviceName)
                }

                while (!isClosed && acceptingNewClients && scope.isActive) {
                    if (connections.size >= maxGuests) {
                        kotlinx.coroutines.delay(400)
                        continue
                    }
                    val accepted = try {
                        server.accept()
                    } catch (_: Exception) {
                        break
                    }
                    if (isClosed || !acceptingNewClients || connections.size >= maxGuests) {
                        runCatching { accepted.close() }
                        continue
                    }
                    val clientId = "w_${clientCounter.incrementAndGet()}"
                    val remoteLabel = accepted.inetAddress?.hostAddress ?: "بازیکن $clientId"
                    scope.launch(Dispatchers.IO) {
                        attachSocket(clientId, accepted, remoteLabel)
                    }
                }
            } catch (e: Exception) {
                if (!isClosed) {
                    withContext(Dispatchers.Main) {
                        onError("خطا در میزبانی وای‌فای: ${e.localizedMessage ?: "خطای شبکه"}")
                    }
                }
            }
        }
    }

    fun stopAcceptingPeers() {
        acceptingNewClients = false
        unregisterNsdService()
        runCatching { serverSocket?.close() }
        serverSocket = null
    }

    fun startDiscovery() {
        stopDiscoveryOnly()
        isClosed = false
        discoveredMap.clear()

        val manager = nsdManager
        if (manager == null) {
            onError("سرویس جست‌وجوی شبکه محلی در این دستگاه در دسترس نیست.")
            return
        }

        acquireMulticastLock()
        val listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) = Unit

            override fun onServiceFound(serviceInfo: NsdServiceInfo) {
                if (serviceInfo.serviceType?.contains(SERVICE_TYPE_BASE) != true) return
                scope.launch(Dispatchers.IO) {
                    resolveMutex.withLock {
                        resolveService(manager, serviceInfo)
                    }
                }
            }

            override fun onServiceLost(serviceInfo: NsdServiceInfo) {
                val name = serviceInfo.serviceName ?: return
                discoveredMap.remove(name)
                scope.launch(Dispatchers.Main) {
                    onPeersUpdated(discoveredMap.values.toList())
                }
            }

            override fun onDiscoveryStopped(serviceType: String) = Unit

            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                scope.launch(Dispatchers.Main) {
                    onError("شروع جست‌وجوی وای‌فای ناموفق بود (کد $errorCode).")
                }
            }

            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) = Unit
        }

        discoveryListener = listener
        runCatching {
            manager.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, listener)
        }.onFailure { err ->
            onError("امکان جست‌وجو در شبکه وای‌فای وجود ندارد: ${err.localizedMessage ?: ""}")
        }
    }

    private fun resolveService(manager: NsdManager, serviceInfo: NsdServiceInfo) {
        @Suppress("DEPRECATION")
        runCatching {
            manager.resolveService(
                serviceInfo,
                object : NsdManager.ResolveListener {
                    override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) = Unit

                    override fun onServiceResolved(resolved: NsdServiceInfo) {
                        @Suppress("DEPRECATION")
                        val hostAddress = resolved.host?.hostAddress ?: return
                        val port = resolved.port
                        val name = resolved.serviceName ?: hostAddress
                        val peer = DiscoveredPeer(
                            id = name,
                            name = name.removePrefix("EsmFamil-"),
                            address = hostAddress,
                            port = port,
                            transport = LocalTransportType.WIFI,
                        )
                        discoveredMap[name] = peer
                        scope.launch(Dispatchers.Main) {
                            onPeersUpdated(discoveredMap.values.toList())
                        }
                    }
                },
            )
        }
    }

    fun connectToHost(ipAddress: String, port: Int, displayLabel: String) {
        close()
        isClosed = false
        isHostRole = false

        ioJob = scope.launch(Dispatchers.IO) {
            try {
                val socket = Socket()
                socket.connect(InetSocketAddress(ipAddress, port), 8_000)
                if (isClosed) {
                    runCatching { socket.close() }
                    return@launch
                }
                attachSocket(HOST_CLIENT_ID, socket, displayLabel.ifBlank { ipAddress })
            } catch (e: Exception) {
                if (!isClosed) {
                    withContext(Dispatchers.Main) {
                        onError("اتصال به میزبان وای‌فای ناموفق بود: ${e.localizedMessage ?: "خطا"}")
                    }
                }
            }
        }
    }

    private suspend fun attachSocket(clientId: String, socket: Socket, peerLabel: String) {
        val out = BufferedWriter(OutputStreamWriter(socket.getOutputStream(), Charsets.UTF_8))
        val input = BufferedReader(InputStreamReader(socket.getInputStream(), Charsets.UTF_8))
        val conn = ClientConnection(id = clientId, socket = socket, writer = out)
        connections[clientId] = conn

        withContext(Dispatchers.Main) {
            onClientConnected(clientId, peerLabel)
        }

        try {
            while (!isClosed && scope.isActive) {
                val line = input.readLine() ?: break
                val msg = SyncProtocol.decode(line)
                if (msg != null) {
                    withContext(Dispatchers.Main) {
                        onMessage(clientId, msg)
                    }
                }
            }
        } catch (_: Exception) {
            // Connection closed
        } finally {
            connections.remove(clientId)
            runCatching { out.close() }
            runCatching { socket.close() }
            if (!isClosed) {
                withContext(Dispatchers.Main) {
                    onClientDisconnected(clientId, "ارتباط وای‌فای با $peerLabel قطع شد.")
                }
            }
        }
    }

    suspend fun sendTo(clientId: String, message: SyncMessage): Boolean {
        val conn = connections[clientId] ?: return false
        val payload = SyncProtocol.encode(message)
        return withContext(Dispatchers.IO) {
            conn.writeMutex.withLock {
                runCatching {
                    conn.writer.write(payload)
                    conn.writer.newLine()
                    conn.writer.flush()
                    true
                }.getOrDefault(false)
            }
        }
    }

    suspend fun broadcast(message: SyncMessage): Boolean {
        val targets = connections.keys.toList()
        if (targets.isEmpty()) return false
        var anyOk = false
        for (clientId in targets) {
            if (sendTo(clientId, message)) {
                anyOk = true
            }
        }
        return anyOk
    }

    suspend fun send(message: SyncMessage): Boolean {
        return if (isHostRole) {
            broadcast(message)
        } else {
            sendTo(HOST_CLIENT_ID, message)
        }
    }

    private fun registerNsdService(serviceName: String, port: Int) {
        val manager = nsdManager ?: return
        val info = NsdServiceInfo().apply {
            this.serviceName = serviceName
            this.serviceType = SERVICE_TYPE
            this.port = port
        }
        val listener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(nsdServiceInfo: NsdServiceInfo) = Unit
            override fun onRegistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) = Unit
            override fun onServiceUnregistered(arg0: NsdServiceInfo) = Unit
            override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) = Unit
        }
        registrationListener = listener
        runCatching {
            manager.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener)
        }
    }

    private fun unregisterNsdService() {
        val listener = registrationListener ?: return
        registrationListener = null
        runCatching { nsdManager?.unregisterService(listener) }
    }

    private fun stopDiscoveryOnly() {
        val listener = discoveryListener ?: return
        discoveryListener = null
        runCatching { nsdManager?.stopServiceDiscovery(listener) }
    }

    private fun acquireMulticastLock() {
        runCatching {
            if (multicastLock == null) {
                multicastLock = wifiManager?.createMulticastLock("EsmFamilNsdLock")?.apply {
                    setReferenceCounted(false)
                }
            }
            if (multicastLock?.isHeld == false) {
                multicastLock?.acquire()
            }
        }
    }

    private fun releaseMulticastLock() {
        runCatching {
            if (multicastLock?.isHeld == true) {
                multicastLock?.release()
            }
        }
    }

    private fun resolveLocalIpv4Address(): String? {
        return runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return null
            while (interfaces.hasMoreElements()) {
                val iface = interfaces.nextElement()
                if (!iface.isUp || iface.isLoopback) continue
                val addrs = iface.inetAddresses
                while (addrs.hasMoreElements()) {
                    val addr = addrs.nextElement()
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        val host = addr.hostAddress
                        if (!host.isNullOrBlank()) return host
                    }
                }
            }
            null
        }.getOrNull()
    }

    fun close() {
        isClosed = true
        acceptingNewClients = false
        stopDiscoveryOnly()
        unregisterNsdService()
        releaseMulticastLock()
        ioJob?.cancel()
        ioJob = null
        connections.values.forEach { conn ->
            runCatching { conn.writer.close() }
            runCatching { conn.socket.close() }
        }
        connections.clear()
        runCatching { serverSocket?.close() }
        serverSocket = null
    }

    companion object {
        const val HOST_CLIENT_ID = "host"
        private const val SERVICE_TYPE = "_esmfamil._tcp."
        private const val SERVICE_TYPE_BASE = "_esmfamil"
    }
}
