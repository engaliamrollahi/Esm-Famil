package com.example.network

import android.content.Context
import com.example.model.DiscoveredPeer
import com.example.model.LocalConnectionStatus
import com.example.model.LocalLobbyState
import com.example.model.LocalRole
import com.example.model.LocalTransportType
import com.example.model.MAX_MULTIPLAYER_PLAYERS
import com.example.model.MultiplayerParticipant
import com.example.model.PersianTextHelper
import com.example.model.PlayerAvatar
import com.example.model.REFEREE_AUTO
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LocalProfileSnapshot(
    val playerName: String,
    val avatar: PlayerAvatar,
    val photoBase64: String = "",
    val photoUrl: String = "",
)

class LocalSyncManager(
    context: Context,
    private val scope: CoroutineScope,
    private val localProfileProvider: () -> LocalProfileSnapshot,
) {
    private val _lobbyState = MutableStateFlow(LocalLobbyState())
    val lobbyState: StateFlow<LocalLobbyState> = _lobbyState.asStateFlow()

    private val _incomingMessages = MutableSharedFlow<SyncMessage>(extraBufferCapacity = 64)
    val incomingMessages: SharedFlow<SyncMessage> = _incomingMessages.asSharedFlow()

    private val hostParticipantsMap = LinkedHashMap<String, MultiplayerParticipant>()

    private val wifiTransport = WifiSyncTransport(
        context = context,
        scope = scope,
        onClientConnected = { clientId, peerLabel -> handleSocketConnected(clientId, peerLabel) },
        onMessage = { senderId, msg -> handleIncomingMessage(senderId, msg) },
        onPeersUpdated = { peers -> updateDiscoveredPeers(peers) },
        onError = { err -> handleTransportError(err) },
        onClientDisconnected = { clientId, reason -> handlePeerDisconnected(clientId, reason) },
    )

    private val bluetoothTransport = BluetoothSyncTransport(
        context = context,
        scope = scope,
        onClientConnected = { clientId, peerLabel -> handleSocketConnected(clientId, peerLabel) },
        onMessage = { senderId, msg -> handleIncomingMessage(senderId, msg) },
        onPeersUpdated = { peers -> updateDiscoveredPeers(peers) },
        onError = { err -> handleTransportError(err) },
        onClientDisconnected = { clientId, reason -> handlePeerDisconnected(clientId, reason) },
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
        val profile = localProfileProvider()
        val roomLabel = profile.playerName.ifBlank { "بازیکن" }
        disconnectInternal(keepTransport = true)

        val hostParticipant = MultiplayerParticipant(
            id = HOST_ID,
            name = roomLabel,
            avatar = profile.avatar,
            photoBase64 = profile.photoBase64,
            photoUrl = profile.photoUrl,
            isHost = true,
            isReferee = false,
        )
        hostParticipantsMap.clear()
        hostParticipantsMap[HOST_ID] = hostParticipant

        _lobbyState.update {
            it.copy(
                role = LocalRole.HOST,
                status = LocalConnectionStatus.HOSTING,
                statusDetail = "در حال راه‌اندازی اتاق میزبان...",
                roomName = roomLabel,
                discoveredPeers = emptyList(),
                participants = listOf(hostParticipant),
                selectedRefereeId = REFEREE_AUTO,
                localPlayerId = HOST_ID,
                maxPlayers = MAX_MULTIPLAYER_PLAYERS,
                errorMessage = null,
            )
        }

        if (currentTransport == LocalTransportType.WIFI) {
            wifiTransport.startHosting(roomLabel, MAX_MULTIPLAYER_PLAYERS - 1) { ip, port, registeredName ->
                _lobbyState.update {
                    it.copy(
                        status = LocalConnectionStatus.HOSTING,
                        hostIpAddress = ip,
                        hostPort = port,
                        roomName = registeredName.removePrefix("EsmFamil-"),
                        statusDetail = "منتظر پیوستن بازیکنان در $ip:$port (ظرفیت تا ${PersianTextHelper.toPersianDigits(MAX_MULTIPLAYER_PLAYERS)} نفر)",
                    )
                }
            }
        } else {
            bluetoothTransport.startHosting(MAX_MULTIPLAYER_PLAYERS - 1) { deviceName ->
                _lobbyState.update {
                    it.copy(
                        status = LocalConnectionStatus.HOSTING,
                        roomName = deviceName,
                        statusDetail = "بلوتوث آماده پذیرش تا ${PersianTextHelper.toPersianDigits(MAX_MULTIPLAYER_PLAYERS)} بازیکن است",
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

    fun setSelectedReferee(refereeId: String) {
        if (_lobbyState.value.role != LocalRole.HOST) return
        val normalizedId = if (refereeId == REFEREE_AUTO || hostParticipantsMap.containsKey(refereeId)) {
            refereeId
        } else {
            REFEREE_AUTO
        }
        syncRefereeFlagsInHostMap(normalizedId)
        val roster = hostParticipantsMap.values.toList()
        _lobbyState.update {
            it.copy(
                selectedRefereeId = normalizedId,
                participants = roster,
            )
        }
        scope.launch {
            sendMessage(SyncMessage.RefereeChanged(normalizedId))
            broadcastHostRoster()
        }
    }

    fun stopAcceptingPeers() {
        if (_lobbyState.value.role != LocalRole.HOST) return
        wifiTransport.stopAcceptingPeers()
        bluetoothTransport.stopAcceptingPeers()
    }

    fun refreshLocalProfileInRoster() {
        val current = _lobbyState.value
        val profile = localProfileProvider()
        if (current.role == LocalRole.HOST) {
            val existing = hostParticipantsMap[HOST_ID] ?: return
            hostParticipantsMap[HOST_ID] = existing.copy(
                name = profile.playerName.ifBlank { "بازیکن" },
                avatar = profile.avatar,
                photoBase64 = profile.photoBase64,
                photoUrl = profile.photoUrl,
            )
            syncRefereeFlagsInHostMap(current.selectedRefereeId)
            val roster = hostParticipantsMap.values.toList()
            _lobbyState.update { it.copy(participants = roster, roomName = profile.playerName.ifBlank { it.roomName }) }
            scope.launch { broadcastHostRoster() }
        } else if (current.role == LocalRole.GUEST && current.status == LocalConnectionStatus.CONNECTED) {
            scope.launch {
                sendMessage(
                    SyncMessage.Hello(
                        playerId = current.localPlayerId,
                        playerName = profile.playerName,
                        avatar = profile.avatar,
                        photoBase64 = profile.photoBase64,
                        photoUrl = profile.photoUrl,
                    )
                )
            }
        }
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

    suspend fun sendToClient(clientId: String, message: SyncMessage): Boolean {
        return when (_lobbyState.value.transport) {
            LocalTransportType.WIFI -> wifiTransport.sendTo(clientId, message)
            LocalTransportType.BLUETOOTH -> bluetoothTransport.sendTo(clientId, message)
        }
    }

    private fun handleSocketConnected(clientId: String, peerLabel: String) {
        val current = _lobbyState.value
        if (current.role == LocalRole.HOST) {
            val placeholder = MultiplayerParticipant(
                id = clientId,
                name = peerLabel,
                avatar = PlayerAvatar.EXPLORER,
                isHost = false,
                isReferee = current.selectedRefereeId == clientId,
            )
            hostParticipantsMap[clientId] = placeholder
            val roster = hostParticipantsMap.values.toList()
            _lobbyState.update {
                it.copy(
                    status = LocalConnectionStatus.CONNECTED,
                    participants = roster,
                    opponentName = roster.firstOrNull { p -> !p.isHost }?.name ?: peerLabel,
                    opponentAvatar = roster.firstOrNull { p -> !p.isHost }?.avatar,
                    statusDetail = "${PersianTextHelper.toPersianDigits(roster.size)} بازیکن متصل در اتاق (میزبان می‌تواند داور را انتخاب کند)",
                    errorMessage = null,
                )
            }
            scope.launch {
                sendToClient(clientId, SyncMessage.WelcomeAssigned(clientId))
                val profile = localProfileProvider()
                sendToClient(
                    clientId,
                    SyncMessage.Hello(
                        playerId = HOST_ID,
                        playerName = profile.playerName,
                        avatar = profile.avatar,
                        photoBase64 = profile.photoBase64,
                        photoUrl = profile.photoUrl,
                    )
                )
                broadcastHostRoster()
            }
        } else {
            _lobbyState.update {
                it.copy(
                    status = LocalConnectionStatus.CONNECTED,
                    opponentName = it.opponentName ?: peerLabel,
                    statusDetail = "متصل شد به $peerLabel",
                    errorMessage = null,
                )
            }
            scope.launch {
                val profile = localProfileProvider()
                sendMessage(
                    SyncMessage.Hello(
                        playerId = "",
                        playerName = profile.playerName,
                        avatar = profile.avatar,
                        photoBase64 = profile.photoBase64,
                        photoUrl = profile.photoUrl,
                    )
                )
            }
        }
    }

    private fun handleIncomingMessage(senderId: String, message: SyncMessage) {
        val role = _lobbyState.value.role
        when (message) {
            is SyncMessage.WelcomeAssigned -> {
                _lobbyState.update { it.copy(localPlayerId = message.assignedPlayerId) }
            }
            is SyncMessage.Hello -> {
                if (role == LocalRole.HOST) {
                    val existing = hostParticipantsMap[senderId]
                    val updated = MultiplayerParticipant(
                        id = senderId,
                        name = message.playerName.ifBlank { existing?.name ?: "بازیکن" },
                        avatar = message.avatar,
                        photoBase64 = message.photoBase64,
                        photoUrl = message.photoUrl,
                        isHost = false,
                        isReferee = _lobbyState.value.selectedRefereeId == senderId,
                    )
                    hostParticipantsMap[senderId] = updated
                    syncRefereeFlagsInHostMap(_lobbyState.value.selectedRefereeId)
                    val roster = hostParticipantsMap.values.toList()
                    _lobbyState.update {
                        it.copy(
                            participants = roster,
                            opponentName = roster.firstOrNull { p -> !p.isHost }?.name ?: it.opponentName,
                            opponentAvatar = roster.firstOrNull { p -> !p.isHost }?.avatar ?: it.opponentAvatar,
                            statusDetail = "${PersianTextHelper.toPersianDigits(roster.size)} بازیکن متصل در اتاق",
                        )
                    }
                    scope.launch { broadcastHostRoster() }
                } else {
                    _lobbyState.update {
                        it.copy(
                            opponentName = message.playerName.ifBlank { it.opponentName },
                            opponentAvatar = message.avatar,
                        )
                    }
                }
            }
            is SyncMessage.LobbyRoster -> {
                if (role == LocalRole.GUEST) {
                    val myId = _lobbyState.value.localPlayerId
                    val hostPlayer = message.participants.firstOrNull { it.isHost }
                    _lobbyState.update {
                        it.copy(
                            roomName = message.roomName.ifBlank { it.roomName },
                            participants = message.participants,
                            selectedRefereeId = message.selectedRefereeId,
                            opponentName = hostPlayer?.name ?: it.opponentName,
                            opponentAvatar = hostPlayer?.avatar ?: it.opponentAvatar,
                            statusDetail = if (myId.isNotBlank()) {
                                "${PersianTextHelper.toPersianDigits(message.participants.size)} بازیکن در اتاق آماده هستند"
                            } else {
                                it.statusDetail
                            },
                        )
                    }
                }
            }
            is SyncMessage.RefereeChanged -> {
                if (role == LocalRole.GUEST) {
                    _lobbyState.update { state ->
                        val updatedRoster = state.participants.map { p ->
                            p.copy(isReferee = p.id == message.selectedRefereeId)
                        }
                        state.copy(
                            selectedRefereeId = message.selectedRefereeId,
                            participants = updatedRoster,
                        )
                    }
                }
            }
            is SyncMessage.StopPressed -> {
                val enriched = if (message.byPlayerId.isBlank() && role == LocalRole.HOST) {
                    val senderName = hostParticipantsMap[senderId]?.name ?: "بازیکن"
                    message.copy(byPlayerId = senderId, byPlayerName = senderName)
                } else {
                    message
                }
                if (role == LocalRole.HOST && senderId != HOST_ID) {
                    // Forward STOP notice to all connected guests
                    scope.launch {
                        hostParticipantsMap.keys
                            .filter { it != HOST_ID && it != senderId }
                            .forEach { targetId ->
                                sendToClient(targetId, enriched)
                            }
                    }
                }
                _incomingMessages.tryEmit(enriched)
                return
            }
            is SyncMessage.RoundAnswers -> {
                val enriched = if (message.playerId.isBlank() && role == LocalRole.HOST) {
                    val senderName = hostParticipantsMap[senderId]?.name ?: "بازیکن"
                    message.copy(playerId = senderId, playerName = senderName)
                } else {
                    message
                }
                _incomingMessages.tryEmit(enriched)
                return
            }
            is SyncMessage.RefereeVerdicts -> {
                if (role == LocalRole.HOST && senderId != HOST_ID) {
                    // Forward verdicts from a non-host designated referee to all other guests
                    scope.launch {
                        hostParticipantsMap.keys
                            .filter { it != HOST_ID && it != senderId }
                            .forEach { targetId ->
                                sendToClient(targetId, message)
                            }
                    }
                }
            }
            else -> Unit
        }
        _incomingMessages.tryEmit(message)
    }

    private suspend fun broadcastHostRoster() {
        val state = _lobbyState.value
        val roster = hostParticipantsMap.values.toList()
        sendMessage(
            SyncMessage.LobbyRoster(
                roomName = state.roomName,
                participants = roster,
                selectedRefereeId = state.selectedRefereeId,
            )
        )
    }

    private fun syncRefereeFlagsInHostMap(refereeId: String) {
        val entries = hostParticipantsMap.entries.toList()
        entries.forEach { (id, participant) ->
            hostParticipantsMap[id] = participant.copy(isReferee = id == refereeId)
        }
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

    private fun handlePeerDisconnected(clientId: String, reason: String) {
        val state = _lobbyState.value
        if (state.role == LocalRole.HOST) {
            val removed = hostParticipantsMap.remove(clientId)
            val newRefereeId = if (state.selectedRefereeId == clientId) REFEREE_AUTO else state.selectedRefereeId
            syncRefereeFlagsInHostMap(newRefereeId)
            val remaining = hostParticipantsMap.values.toList()
            val hasGuests = remaining.any { !it.isHost }
            _lobbyState.update {
                it.copy(
                    status = if (hasGuests) LocalConnectionStatus.CONNECTED else LocalConnectionStatus.HOSTING,
                    participants = remaining,
                    selectedRefereeId = newRefereeId,
                    opponentName = remaining.firstOrNull { p -> !p.isHost }?.name,
                    opponentAvatar = remaining.firstOrNull { p -> !p.isHost }?.avatar,
                    statusDetail = if (hasGuests) {
                        "${removed?.name ?: "یک بازیکن"} خارج شد • ${PersianTextHelper.toPersianDigits(remaining.size)} بازیکن متصل"
                    } else {
                        "همه مهمانان خارج شدند. منتظر اتصال بازیکنان..."
                    },
                )
            }
            scope.launch { broadcastHostRoster() }
            if (!hasGuests) {
                _incomingMessages.tryEmit(SyncMessage.LeaveMatch(clientId))
            }
        } else {
            hostParticipantsMap.clear()
            _lobbyState.update {
                LocalLobbyState(
                    transport = it.transport,
                    status = LocalConnectionStatus.IDLE,
                    statusDetail = reason,
                    errorMessage = reason,
                )
            }
            _incomingMessages.tryEmit(SyncMessage.LeaveMatch(clientId))
        }
    }

    fun disconnect() {
        val current = _lobbyState.value
        if (current.status == LocalConnectionStatus.CONNECTED) {
            scope.launch {
                runCatching { sendMessage(SyncMessage.LeaveMatch(current.localPlayerId)) }
            }
        }
        disconnectInternal(keepTransport = true)
    }

    private fun disconnectInternal(keepTransport: Boolean) {
        wifiTransport.close()
        bluetoothTransport.close()
        hostParticipantsMap.clear()
        val transport = if (keepTransport) _lobbyState.value.transport else LocalTransportType.WIFI
        _lobbyState.value = LocalLobbyState(transport = transport)
    }

    fun release() {
        wifiTransport.close()
        bluetoothTransport.close()
    }

    companion object {
        const val HOST_ID = "host"
    }
}
