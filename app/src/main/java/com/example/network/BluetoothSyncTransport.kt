package com.example.network

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.model.DiscoveredPeer
import com.example.model.LocalTransportType
import com.example.model.MAX_MULTIPLAYER_PLAYERS
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

class BluetoothSyncTransport(
    context: Context,
    private val scope: CoroutineScope,
    private val onClientConnected: (clientId: String, peerLabel: String) -> Unit,
    private val onMessage: (senderClientId: String, SyncMessage) -> Unit,
    private val onPeersUpdated: (List<DiscoveredPeer>) -> Unit,
    private val onError: (String) -> Unit,
    private val onClientDisconnected: (clientId: String, reason: String) -> Unit,
) {
    private data class BtClientConnection(
        val id: String,
        val socket: BluetoothSocket,
        val writer: BufferedWriter,
        val writeMutex: Mutex = Mutex(),
    )

    private val appContext = context.applicationContext
    private val bluetoothManager: BluetoothManager? by lazy {
        appContext.getSystemService(BluetoothManager::class.java)
    }
    private val adapter: BluetoothAdapter? get() = bluetoothManager?.adapter

    private var serverSocket: BluetoothServerSocket? = null
    private val connections = ConcurrentHashMap<String, BtClientConnection>()
    private val clientCounter = AtomicInteger(0)
    private var discoveryReceiver: BroadcastReceiver? = null
    private var ioJob: Job? = null

    private val discoveredMap = LinkedHashMap<String, DiscoveredPeer>()

    @Volatile
    private var isClosed = false

    @Volatile
    private var acceptingNewClients = false

    @Volatile
    private var isHostRole = false

    fun isSupported(): Boolean = adapter != null

    fun isEnabled(): Boolean = adapter?.isEnabled == true

    fun missingPermissionsForHost(): List<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            listOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_ADVERTISE,
            ).filter { !hasPermission(it) }
        } else {
            emptyList()
        }
    }

    fun missingPermissionsForScan(): List<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            listOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
            ).filter { !hasPermission(it) }
        } else {
            listOf(Manifest.permission.ACCESS_FINE_LOCATION).filter { !hasPermission(it) }
        }
    }

    private fun hasPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(appContext, permission) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    fun startHosting(
        maxGuests: Int = MAX_MULTIPLAYER_PLAYERS - 1,
        onReady: (deviceName: String) -> Unit,
    ) {
        close()
        isClosed = false
        isHostRole = true
        acceptingNewClients = true
        clientCounter.set(0)

        val btAdapter = adapter
        if (btAdapter == null) {
            onError("این دستگاه از بلوتوث پشتیبانی نمی‌کند.")
            return
        }
        if (!btAdapter.isEnabled) {
            onError("لطفاً ابتدا بلوتوث دستگاه را روشن کنید.")
            return
        }
        if (missingPermissionsForHost().isNotEmpty()) {
            onError("مجوز اتصال بلوتوث داده نشده است.")
            return
        }

        val deviceLabel = runCatching { btAdapter.name }.getOrNull().orEmpty().ifBlank { "گوشی میزبان" }

        ioJob = scope.launch(Dispatchers.IO) {
            try {
                val server = btAdapter.listenUsingRfcommWithServiceRecord(SERVICE_NAME, APP_UUID)
                serverSocket = server
                withContext(Dispatchers.Main) {
                    onReady(deviceLabel)
                }

                while (!isClosed && acceptingNewClients && scope.isActive) {
                    if (connections.size >= maxGuests) {
                        delay(400)
                        continue
                    }
                    val socket = try {
                        server.accept()
                    } catch (_: Exception) {
                        break
                    }
                    if (isClosed || !acceptingNewClients || connections.size >= maxGuests) {
                        runCatching { socket.close() }
                        continue
                    }

                    val clientId = "b_${clientCounter.incrementAndGet()}"
                    val remoteName = runCatching { socket.remoteDevice?.name }.getOrNull()
                        .orEmpty()
                        .ifBlank { socket.remoteDevice?.address ?: "بازیکن بلوتوث" }
                    scope.launch(Dispatchers.IO) {
                        attachSocket(clientId, socket, remoteName)
                    }
                }
            } catch (sec: SecurityException) {
                if (!isClosed) {
                    withContext(Dispatchers.Main) {
                        onError("عدم دسترسی به مجوز بلوتوث: ${sec.localizedMessage ?: ""}")
                    }
                }
            } catch (e: Exception) {
                if (!isClosed) {
                    withContext(Dispatchers.Main) {
                        onError("راه‌اندازی میزبان بلوتوث ناموفق بود: ${e.localizedMessage ?: "خطا"}")
                    }
                }
            }
        }
    }

    fun stopAcceptingPeers() {
        acceptingNewClients = false
        runCatching { serverSocket?.close() }
        serverSocket = null
    }

    @SuppressLint("MissingPermission")
    fun startDiscovery() {
        stopDiscoveryOnly()
        isClosed = false
        discoveredMap.clear()

        val btAdapter = adapter
        if (btAdapter == null) {
            onError("این دستگاه از بلوتوث پشتیبانی نمی‌کند.")
            return
        }
        if (!btAdapter.isEnabled) {
            onError("لطفاً ابتدا بلوتوث دستگاه را روشن کنید.")
            return
        }
        if (missingPermissionsForScan().isNotEmpty()) {
            onError("مجوز جست‌وجوی بلوتوث داده نشده است.")
            return
        }

        runCatching {
            btAdapter.bondedDevices?.forEach { device ->
                val addr = device.address ?: return@forEach
                val name = device.name.orEmpty().ifBlank { addr }
                discoveredMap[addr] = DiscoveredPeer(
                    id = addr,
                    name = name,
                    address = addr,
                    port = 0,
                    transport = LocalTransportType.BLUETOOTH,
                    isPaired = true,
                )
            }
            onPeersUpdated(discoveredMap.values.toList())
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == BluetoothDevice.ACTION_FOUND) {
                    @Suppress("DEPRECATION")
                    val device = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                    } else {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    }
                    if (device != null) {
                        val addr = device.address ?: return
                        val name = runCatching { device.name }.getOrNull().orEmpty().ifBlank { addr }
                        val existing = discoveredMap[addr]
                        discoveredMap[addr] = DiscoveredPeer(
                            id = addr,
                            name = name,
                            address = addr,
                            port = 0,
                            transport = LocalTransportType.BLUETOOTH,
                            isPaired = existing?.isPaired == true,
                        )
                        onPeersUpdated(discoveredMap.values.toList())
                    }
                }
            }
        }
        discoveryReceiver = receiver
        runCatching {
            appContext.registerReceiver(receiver, IntentFilter(BluetoothDevice.ACTION_FOUND))
            if (btAdapter.isDiscovering) {
                btAdapter.cancelDiscovery()
            }
            btAdapter.startDiscovery()
        }.onFailure { err ->
            onError("جست‌وجوی دستگاه‌های بلوتوث ناموفق بود: ${err.localizedMessage ?: ""}")
        }
    }

    @SuppressLint("MissingPermission")
    fun connectToPeer(address: String, displayName: String) {
        close()
        isClosed = false
        isHostRole = false

        val btAdapter = adapter
        if (btAdapter == null) {
            onError("این دستگاه از بلوتوث پشتیبانی نمی‌کند.")
            return
        }
        if (missingPermissionsForScan().isNotEmpty()) {
            onError("مجوز اتصال بلوتوث داده نشده است.")
            return
        }

        ioJob = scope.launch(Dispatchers.IO) {
            try {
                runCatching {
                    if (btAdapter.isDiscovering) btAdapter.cancelDiscovery()
                }
                val device = btAdapter.getRemoteDevice(address)
                val socket = device.createRfcommSocketToServiceRecord(APP_UUID)
                socket.connect()
                if (isClosed) {
                    runCatching { socket.close() }
                    return@launch
                }
                attachSocket(HOST_CLIENT_ID, socket, displayName.ifBlank { address })
            } catch (e: Exception) {
                if (!isClosed) {
                    withContext(Dispatchers.Main) {
                        onError("اتصال بلوتوث برقرار نشد: ${e.localizedMessage ?: "مطمئن شوید میزبان آماده است"}")
                    }
                }
            }
        }
    }

    private suspend fun attachSocket(clientId: String, socket: BluetoothSocket, peerLabel: String) {
        val out = BufferedWriter(OutputStreamWriter(socket.outputStream, Charsets.UTF_8))
        val input = BufferedReader(InputStreamReader(socket.inputStream, Charsets.UTF_8))
        val conn = BtClientConnection(id = clientId, socket = socket, writer = out)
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
                    onClientDisconnected(clientId, "ارتباط بلوتوث با $peerLabel قطع شد.")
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

    @SuppressLint("MissingPermission")
    private fun stopDiscoveryOnly() {
        runCatching {
            val btAdapter = adapter
            if (btAdapter != null && btAdapter.isDiscovering && missingPermissionsForScan().isEmpty()) {
                btAdapter.cancelDiscovery()
            }
        }
        val receiver = discoveryReceiver ?: return
        discoveryReceiver = null
        runCatching { appContext.unregisterReceiver(receiver) }
    }

    fun close() {
        isClosed = true
        acceptingNewClients = false
        stopDiscoveryOnly()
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
        private const val SERVICE_NAME = "EsmFamilBluetooth"
        private val APP_UUID: UUID = UUID.fromString("8f9d1d78-9d8a-4e82-9a5f-4b5a7c1d8801")
    }
}
