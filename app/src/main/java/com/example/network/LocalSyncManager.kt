package com.example.network

import android.content.Context
import com.example.model.DiscoveredPeer
import com.example.model.LocalConnectionStatus
import com.example.model.LocalLobbyState
import com.example.model.LocalRole
import com.example.model.LocalTransportType
import com.example.model.PlayerAvatar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LocalSyncManager(
    context: Context,
    private val scope: CoroutineScope,
    private val localProfileProvider: () -> Pair<String, PlayerAvatar>,
) {
    private val _lobbyState = MutableStateFlow(LocalLobbyState())
    val lobbyState: StateFlow<LocalLobbyState> = _lobbyState.asStateFlow()

    private val _incomingMessages = MutableSharedFlow<SyncMessage>(extraBufferCapacity = 32)
    val incomingMessages: SharedFlow<SyncMessage> = _incomingMessages.asSharedFlow()

    private val wifiTransport = WifiSyncTransport(
        context = context,
        scope = scope,
        onConnected = { peerLabel -> handleSocketConnected(peerLabel) },
        onMessage = { msg -> handleIncomingMessage(msg) },
        onPeersUpdated = { peers -> updateDiscoveredPeers(peers) },
        onError = { err -> handleTransportError(err) },
        onDisconnected = { reason -> handlePeerDisconnected(reason) },
    )

    private val bluetoothTransport = BluetoothSyncTransport(
        context = context,
        scope = scope,
        onConnected = { peerLabel -> handleSocketConnected(peerLabel) },
        onMessage = { msg -> handleIncomingMessage(msg) },
        onPeersUpdated = { peers -> updateDiscoveredPeers(peers) },
        onError = { err -> handleTransportError(err) },
        onDisconnected = { reason -> handlePeerDisconnected(reason) },
    )

    fun setTransport(transport: LocalTransportType) {
        if (_lobbyState.value.transport == transport) return
        disconnect()
        _lobbyState.value = LocalLobbyState(transport = transport)
    }

    fun isBluetoothSupported(): Boolean = bluetoothTransport.isSupported()
    fun isBluetoothEnabled(): Boolean = bluetoothTransport.isEnabled()
    fun missingBluetoothHostPermissions(): List<String> = bluetoothTransport.missingPermissionsForHost()
    fun missingBluetoothScanPermissions(): List<String> = bluetoothTransport.missingPermissionsForScan()

    fun startHosting() {
        val currentTransport = _lobbyState.value.transport
        val (playerName, _) = localProfileProvider()
        val roomLabel = playerName.ifBlank { "بازیکن" }
        disconnectInternal(keepTransport = true)

        _lobbyState.update {
            it.copy(
                role = LocalRole.HOST,
                status = LocalConnectionStatus.HOSTING,
                statusDetail = "در حال راه‌اندازی اتاق میزبان...",
                roomName = roomLabel,
                discoveredPeers = emptyList(),
                errorMessage = null,
            )
        }

        if (currentTransport == LocalTransportType.WIFI) {
            wifiTransport.startHosting(roomLabel) { ip, port, registeredName ->
                _lobbyState.update {
                    it.copy(
                        status = LocalConnectionStatus.HOSTING,
                        hostIpAddress = ip,
                        hostPort = port,
                        roomName = registeredName.removePrefix("EsmFamil-"),
                        statusDetail = "منتظر پیوستن بازیکن دیگر در $ip:$port",
                    )
                }
            }
        } else {
            bluetoothTransport.startHosting { deviceName ->
                _lobbyState.update {
                    it.copy(
                        status = LocalConnectionStatus.HOSTING,
                        roomName = deviceName,
                        statusDetail = "بلوتوث آماده پذیرش اتصال از دستگاه مقابل است",
                    )
                }
            }
        }
    }

    fun startDiscovery() {
        val currentTransport = _lobbyState.value.transport
        disconnectInternal(keepTransport = true)

        _lobbyState.update {
            it.copy(
                role = LocalRole.GUEST,
                status = LocalConnectionStatus.SCANNING,
                statusDetail = if (currentTransport == LocalTransportType.WIFI) {
                    "در حال جست‌وجوی اتاق‌های اسم فامیل در وای‌فای..."
                } else {
                    "در حال جست‌وجوی دستگاه‌های بلوتوثی نزدیک..."
                },
                discoveredPeers = emptyList(),
                errorMessage = null,
            )
        }

        if (currentTransport == LocalTransportType.WIFI) {
            wifiTransport.startDiscovery()
        } else {
            bluetoothTransport.startDiscovery()
        }
    }

    fun connectToPeer(peer: DiscoveredPeer) {
        val currentTransport = _lobbyState.value.transport
        disconnectInternal(keepTransport = true)
        _lobbyState.update {
            it.copy(
                role = LocalRole.GUEST,
                status = LocalConnectionStatus.CONNECTING,
                statusDetail = "در حال اتصال به ${peer.name}...",
                errorMessage = null,
            )
        }
        if (currentTransport == LocalTransportType.WIFI) {
            wifiTransport.connectToHost(peer.address, peer.port, peer.name)
        } else {
            bluetoothTransport.connectToPeer(peer.address, peer.name)
        }
    }

    fun connectDirectWifi(ip: String, port: Int) {
        disconnectInternal(keepTransport = true)
        _lobbyState.update {
            it.copy(
                transport = LocalTransportType.WIFI,
                role = LocalRole.GUEST,
                status = LocalConnectionStatus.CONNECTING,
                statusDetail = "در حال اتصال به $ip:$port...",
                errorMessage = null,
            )
        }
        wifiTransport.connectToHost(ip.trim(), port, ip.trim())
    }

    fun setWaitingForOpponentAnswers(waiting: Boolean) {
        _lobbyState.update { it.copy(waitingForOpponentAnswers = waiting) }
    }

    suspend fun sendMessage(message: SyncMessage): Boolean {
        return when (_lobbyState.value.transport) {
            LocalTransportType.WIFI -> wifiTransport.send(message)
            LocalTransportType.BLUETOOTH -> bluetoothTransport.send(message)
        }
    }

    private fun handleSocketConnected(peerLabel: String) {
        _lobbyState.update {
            it.copy(
                status = LocalConnectionStatus.CONNECTED,
                opponentName = it.opponentName ?: peerLabel,
                statusDetail = "متصل شد به $peerLabel",
                errorMessage = null,
            )
        }
        scope.launch {
            val (name, avatar) = localProfileProvider()
            sendMessage(SyncMessage.Hello(playerName = name, avatar = avatar))
        }
    }

    private fun handleIncomingMessage(message: SyncMessage) {
        if (message is SyncMessage.Hello) {
            _lobbyState.update {
                it.copy(
                    opponentName = message.playerName.ifBlank { it.opponentName },
                    opponentAvatar = message.avatar,
                )
            }
        }
        _incomingMessages.tryEmit(message)
    }

    private fun updateDiscoveredPeers(peers: List<DiscoveredPeer>) {
        _lobbyState.update { it.copy(discoveredPeers = peers) }
    }

    private fun handleTransportError(error: String) {
        _lobbyState.update {
            it.copy(
                status = LocalConnectionStatus.ERROR,
                errorMessage = error,
                statusDetail = error,
                waitingForOpponentAnswers = false,
            )
        }
    }

    private fun handlePeerDisconnected(reason: String) {
        _lobbyState.update {
            LocalLobbyState(
                transport = it.transport,
                status = LocalConnectionStatus.IDLE,
                statusDetail = reason,
                errorMessage = reason,
            )
        }
        _incomingMessages.tryEmit(SyncMessage.LeaveMatch)
    }

    fun disconnect() {
        if (_lobbyState.value.status == LocalConnectionStatus.CONNECTED) {
            scope.launch {
                runCatching { sendMessage(SyncMessage.LeaveMatch) }
            }
        }
        disconnectInternal(keepTransport = true)
    }

    private fun disconnectInternal(keepTransport: Boolean) {
        wifiTransport.close()
        bluetoothTransport.close()
        val transport = if (keepTransport) _lobbyState.value.transport else LocalTransportType.WIFI
        _lobbyState.value = LocalLobbyState(transport = transport)
    }

    fun release() {
        wifiTransport.close()
        bluetoothTransport.close()
    }
}
