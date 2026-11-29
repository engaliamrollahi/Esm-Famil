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
import java.util.UUID

class BluetoothSyncTransport(
    context: Context,
    private val scope: CoroutineScope,
    private val onConnected: (peerLabel: String) -> Unit,
    private val onMessage: (SyncMessage) -> Unit,
    private val onPeersUpdated: (List<DiscoveredPeer>) -> Unit,
    private val onError: (String) -> Unit,
    private val onDisconnected: (String) -> Unit,
) {
    private val appContext = context.applicationContext
    private val bluetoothManager = appContext.getSystemService(BluetoothManager::class.java)
    private val adapter: BluetoothAdapter? get() = bluetoothManager?.adapter

    private var serverSocket: BluetoothServerSocket? = null
    private var clientSocket: BluetoothSocket? = null
    private var writer: BufferedWriter? = null
    private var discoveryReceiver: BroadcastReceiver? = null
    private var ioJob: Job? = null

    private val writeMutex = Mutex()
    private val discoveredMap = LinkedHashMap<String, DiscoveredPeer>()

    @Volatile
    private var isClosed = false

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
    fun startHosting(onReady: (deviceName: String) -> Unit) {
        close()
        isClosed = false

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

                val socket = server.accept()
                if (isClosed) {
                    runCatching { socket.close() }
                    return@launch
                }
                runCatching { server.close() }
                serverSocket = null

                val remoteName = runCatching { socket.remoteDevice?.name }.getOrNull()
                    .orEmpty()
                    .ifBlank { socket.remoteDevice?.address ?: "بازیکن بلوتوث" }
                attachSocket(socket, remoteName)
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
                attachSocket(socket, displayName.ifBlank { address })
            } catch (e: Exception) {
                if (!isClosed) {
                    withContext(Dispatchers.Main) {
                        onError("اتصال بلوتوث برقرار نشد: ${e.localizedMessage ?: "مطمئن شوید میزبان آماده است"}")
                    }
                }
            }
        }
    }

    private suspend fun attachSocket(socket: BluetoothSocket, peerLabel: String) {
        clientSocket = socket
        val out = BufferedWriter(OutputStreamWriter(socket.outputStream, Charsets.UTF_8))
        val input = BufferedReader(InputStreamReader(socket.inputStream, Charsets.UTF_8))
        writer = out

        withContext(Dispatchers.Main) {
            onConnected(peerLabel)
        }

        try {
            while (!isClosed && scope.isActive) {
                val line = input.readLine() ?: break
                val msg = SyncProtocol.decode(line)
                if (msg != null) {
                    withContext(Dispatchers.Main) {
                        onMessage(msg)
                    }
                }
            }
        } catch (_: Exception) {
            // Connection closed
        } finally {
            if (!isClosed) {
                withContext(Dispatchers.Main) {
                    onDisconnected("ارتباط بلوتوث قطع شد.")
                }
            }
        }
    }

    suspend fun send(message: SyncMessage): Boolean {
        val currentWriter = writer ?: return false
        val payload = SyncProtocol.encode(message)
        return withContext(Dispatchers.IO) {
            writeMutex.withLock {
                runCatching {
                    currentWriter.write(payload)
                    currentWriter.newLine()
                    currentWriter.flush()
                    true
                }.getOrDefault(false)
            }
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
        stopDiscoveryOnly()
        ioJob?.cancel()
        ioJob = null
        runCatching { writer?.close() }
        writer = null
        runCatching { clientSocket?.close() }
        clientSocket = null
        runCatching { serverSocket?.close() }
        serverSocket = null
    }

    companion object {
        private const val SERVICE_NAME = "EsmFamilBluetooth"
        private val APP_UUID: UUID = UUID.fromString("8f9d1d78-9d8a-4e82-9a5f-4b5a7c1d8801")
    }
}
