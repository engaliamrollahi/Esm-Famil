package com.example.ui.components

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.DiscoveredPeer
import com.example.model.LocalConnectionStatus
import com.example.model.LocalLobbyState
import com.example.model.LocalRole
import com.example.model.LocalTransportType
import com.example.ui.localization.currentAppLanguage
import com.example.ui.localization.formatNum
import com.example.ui.localization.title
import com.example.ui.localization.tr
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.ScoreTenGreen
import com.example.ui.theme.ScoreTenGreenBg

@Composable
fun LocalNetworkLobbyCard(
    lobbyState: LocalLobbyState,
    isBluetoothSupported: Boolean,
    isBluetoothEnabled: Boolean,
    missingBluetoothHostPermissions: () -> List<String>,
    missingBluetoothScanPermissions: () -> List<String>,
    onSelectTransport: (LocalTransportType) -> Unit,
    onStartHosting: () -> Unit,
    onStartDiscovery: () -> Unit,
    onConnectPeer: (DiscoveredPeer) -> Unit,
    onConnectDirectWifi: (String, Int) -> Unit,
    onSelectReferee: (String) -> Unit,
    onDisconnect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var pendingBluetoothAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showDirectIpForm by remember { mutableStateOf(false) }
    var manualIp by remember { mutableStateOf("") }
    var manualPort by remember { mutableStateOf("") }
    var permissionDeniedNote by remember { mutableStateOf<String?>(null) }
    val lang = currentAppLanguage()

    val bluetoothEnableLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        if (isBluetoothEnabled) {
            permissionDeniedNote = null
            pendingBluetoothAction?.invoke()
        }
        pendingBluetoothAction = null
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        val allGranted = results.values.all { it }
        if (allGranted) {
            permissionDeniedNote = null
            if (!isBluetoothEnabled) {
                bluetoothEnableLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
            } else {
                pendingBluetoothAction?.invoke()
                pendingBluetoothAction = null
            }
        } else {
            pendingBluetoothAction = null
            permissionDeniedNote = tr(
                lang,
                "برای بازی از طریق بلوتوث، تأیید مجوزهای بلوتوث الزامی است.",
                "Bluetooth permissions are required for Bluetooth play.",
            )
        }
    }

    val discoverableLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { }

    fun runWithBluetoothChecks(isHostAction: Boolean, action: () -> Unit) {
        if (!isBluetoothSupported) {
            permissionDeniedNote = tr(lang, "این دستگاه فاقد سخت‌افزار بلوتوث است.", "Bluetooth hardware not supported.")
            return
        }
        val missing = if (isHostAction) missingBluetoothHostPermissions() else missingBluetoothScanPermissions()
        if (missing.isNotEmpty()) {
            pendingBluetoothAction = action
            permissionLauncher.launch(missing.toTypedArray())
            return
        }
        if (!isBluetoothEnabled) {
            pendingBluetoothAction = action
            bluetoothEnableLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
            return
        }
        permissionDeniedNote = null
        action()
    }

    Game3DSurfaceCard(
        cornerRadius = 22.dp,
        contentPadding = 16.dp,
        infoTitle = tr("راهنمای بازی شبکه محلی (تا ۱۲ نفر)", "Local Network (LAN) Guide"),
        infoBody = tr(
            "بدون نیاز به اینترنت با دوستان خود بازی کنید! یک نفر «ساخت اتاق (میزبان)» را بزند و بقیه روی همان وای‌فای/هات‌اسپات یا از طریق بلوتوث به اتاق بپیوندند.",
            "Play offline with up to 12 friends! One device hosts a room while others join over the same Wi-Fi/hotspot, direct IP, or Bluetooth.",
        ),
        infoHighlights = listOf(
            tr("پشتیبانی از اتصال مستقیم با آدرس IP وای‌فای", "Supports automatic NSD & direct Wi-Fi IP entry"),
            tr("امکان انتخاب داور مسابقه بین بازیکنان حاضر", "Host can appoint any player or Auto Referee"),
        ),
        infoTestTag = "local_lobby_info_btn",
        modifier = modifier
            .fillMaxWidth()
            .testTag("local_network_lobby_card"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 22.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Hub,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Column {
                    Text(
                        text = tr(
                            "همگام‌سازی شبکه محلی (تا ${formatNum(lobbyState.maxPlayers)} بازیکن)",
                            "Local Network Sync (Up to ${formatNum(lobbyState.maxPlayers)} Players)",
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = tr(
                            "بدون نیاز به اینترنت، از طریق وای‌فای یا بلوتوث هم‌زمان با دوستان بازی کنید",
                            "Play offline in real time with up to 12 friends over Wi-Fi or Bluetooth",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Transport selector: Wi-Fi vs Bluetooth
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LocalTransportType.entries.forEach { transport ->
                    val selected = lobbyState.transport == transport
                    FilterChip(
                        selected = selected,
                        onClick = {
                            permissionDeniedNote = null
                            onSelectTransport(transport)
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (transport == LocalTransportType.WIFI) {
                                    Icons.Rounded.Wifi
                                } else {
                                    Icons.Rounded.Bluetooth
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        label = {
                            Text(
                                text = transport.title(lang),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("local_transport_${transport.name.lowercase()}"),
                    )
                }
            }

            if (permissionDeniedNote != null || lobbyState.errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                        )
                        Text(
                            text = permissionDeniedNote ?: lobbyState.errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            when (lobbyState.status) {
                LocalConnectionStatus.IDLE, LocalConnectionStatus.ERROR -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = {
                                if (lobbyState.transport == LocalTransportType.BLUETOOTH) {
                                    runWithBluetoothChecks(isHostAction = true, action = onStartHosting)
                                } else {
                                    onStartHosting()
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PersianTeal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("local_host_button"),
                        ) {
                            Icon(
                                imageVector = if (lobbyState.transport == LocalTransportType.WIFI) {
                                    Icons.Rounded.WifiTethering
                                } else {
                                    Icons.Rounded.Bluetooth
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr("ساخت اتاق (میزبان)", "Create Room (Host)"), style = MaterialTheme.typography.labelLarge)
                        }

                        OutlinedButton(
                            onClick = {
                                if (lobbyState.transport == LocalTransportType.BLUETOOTH) {
                                    runWithBluetoothChecks(isHostAction = false, action = onStartDiscovery)
                                } else {
                                    onStartDiscovery()
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("local_join_scan_button"),
                        ) {
                            Icon(
                                imageVector = if (lobbyState.transport == LocalTransportType.WIFI) {
                                    Icons.Rounded.Search
                                } else {
                                    Icons.AutoMirrored.Rounded.BluetoothSearching
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr("پیوستن به بازی", "Join Match"), style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    if (lobbyState.transport == LocalTransportType.WIFI) {
                        TextButton(
                            onClick = { showDirectIpForm = !showDirectIpForm },
                            modifier = Modifier.align(Alignment.Start),
                        ) {
                            Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (showDirectIpForm) {
                                    tr("بستن اتصال مستقیم IP", "Close Direct IP")
                                } else {
                                    tr("اتصال مستقیم با IP و پورت میزبان", "Direct Connect via Host IP & Port")
                                },
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }

                        if (showDirectIpForm) {
                            DirectWifiConnectForm(
                                manualIp = manualIp,
                                onIpChange = { manualIp = it },
                                manualPort = manualPort,
                                onPortChange = { manualPort = it },
                                onConnect = {
                                    val port = manualPort.trim().toIntOrNull() ?: 0
                                    onConnectDirectWifi(manualIp, port)
                                },
                            )
                        }
                    }
                }

                LocalConnectionStatus.HOSTING -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.5.dp,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tr(
                                            "اتاق فعال شد — در انتظار پیوستن بازیکنان (تا ${formatNum(lobbyState.maxPlayers)} نفر)...",
                                            "Room active — waiting for players (up to ${formatNum(lobbyState.maxPlayers)})...",
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = lobbyState.statusDetail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }

                            HostConnectionInfoBanner(
                                lobbyState = lobbyState,
                                onRequestDiscoverable = {
                                    val discoverableIntent = Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).apply {
                                        putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 180)
                                    }
                                    discoverableLauncher.launch(discoverableIntent)
                                },
                            )

                            if (lobbyState.participants.isNotEmpty()) {
                                MultiplayerRosterAndRefereePanel(
                                    participants = lobbyState.participants,
                                    selectedRefereeId = lobbyState.selectedRefereeId,
                                    localPlayerId = lobbyState.localPlayerId,
                                    canHostSelectReferee = true,
                                    maxPlayers = lobbyState.maxPlayers,
                                    onSelectReferee = onSelectReferee,
                                )
                            }

                            TextButton(
                                onClick = onDisconnect,
                                modifier = Modifier.align(Alignment.End),
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(tr("لغو اتاق", "Close Room"), color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                LocalConnectionStatus.SCANNING, LocalConnectionStatus.CONNECTING -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.5.dp,
                                    )
                                    Text(
                                        text = lobbyState.statusDetail,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                                Row {
                                    if (lobbyState.status == LocalConnectionStatus.SCANNING) {
                                        TextButton(onClick = onStartDiscovery) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text(tr("تازه‌سازی", "Refresh"))
                                        }
                                    }
                                    TextButton(onClick = onDisconnect) {
                                        Text(tr("انصراف", "Cancel"), color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }

                            if (lobbyState.discoveredPeers.isEmpty()) {
                                Text(
                                    text = if (lobbyState.transport == LocalTransportType.WIFI) {
                                        tr(
                                            "هنوز اتاقی پیدا نشد. مطمئن شوید گوشی‌ها روی یک وای‌فای یا هات‌اسپات هستند و میزبان اتاق ساخته است.",
                                            "No rooms found yet. Make sure devices share the same Wi-Fi/hotspot and host created a room.",
                                        )
                                    } else {
                                        tr(
                                            "در حال جست‌وجوی دستگاه‌های بلوتوثی... گزینه «قابل مشاهده کردن» را در گوشی میزبان بزنید.",
                                            "Scanning for Bluetooth devices... Make sure the host device is paired or discoverable.",
                                        )
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    lobbyState.discoveredPeers.forEach { peer ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = peer.name,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                    )
                                                    Text(
                                                        text = buildString {
                                                            append(peer.address)
                                                            if (peer.port > 0) append(":${peer.port}")
                                                            if (peer.isPaired) append(" • جفت‌شده")
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                                Button(
                                                    onClick = { onConnectPeer(peer) },
                                                    shape = RoundedCornerShape(10.dp),
                                                    enabled = lobbyState.status != LocalConnectionStatus.CONNECTING,
                                                ) {
                                                    Text(tr("اتصال", "Connect"))
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (lobbyState.transport == LocalTransportType.WIFI) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                DirectWifiConnectForm(
                                    manualIp = manualIp,
                                    onIpChange = { manualIp = it },
                                    manualPort = manualPort,
                                    onPortChange = { manualPort = it },
                                    onConnect = {
                                        val port = manualPort.trim().toIntOrNull() ?: 0
                                        onConnectDirectWifi(manualIp, port)
                                    },
                                )
                            }
                        }
                    }
                }

                LocalConnectionStatus.CONNECTED -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ScoreTenGreenBg,
                        border = BorderStroke(1.dp, ScoreTenGreen.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("local_connected_banner"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = ScoreTenGreen,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Column {
                                        Text(
                                            text = tr(
                                                "اتاق شبکه محلی فعال (${formatNum(lobbyState.participants.size.coerceAtLeast(2))} بازیکن متصل)",
                                                "Local Lobby Ready (${formatNum(lobbyState.participants.size.coerceAtLeast(2))} Players Connected)",
                                            ),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = ScoreTenGreen,
                                        )
                                        Text(
                                            text = if (lobbyState.role == LocalRole.HOST) {
                                                tr(
                                                    "بازیکنان جدید تا ${formatNum(lobbyState.maxPlayers)} نفر همچنان می‌توانند بپیوندند",
                                                    "More friends can still join (up to ${formatNum(lobbyState.maxPlayers)} players) until you start",
                                                )
                                            } else {
                                                tr(
                                                    "منتظر انتخاب داور و شروع بازی توسط میزبان بمانید",
                                                    "Waiting for host to pick referee and start the match",
                                                )
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF1F2937),
                                        )
                                    }
                                }
                                TextButton(onClick = onDisconnect) {
                                    Text(tr("خروج", "Leave"), color = MaterialTheme.colorScheme.error)
                                }
                            }

                            if (lobbyState.role == LocalRole.HOST && lobbyState.participants.size < lobbyState.maxPlayers) {
                                HostConnectionInfoBanner(
                                    lobbyState = lobbyState,
                                    onRequestDiscoverable = {
                                        val discoverableIntent = Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).apply {
                                            putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 180)
                                        }
                                        discoverableLauncher.launch(discoverableIntent)
                                    },
                                )
                            }

                            if (lobbyState.participants.isNotEmpty()) {
                                MultiplayerRosterAndRefereePanel(
                                    participants = lobbyState.participants,
                                    selectedRefereeId = lobbyState.selectedRefereeId,
                                    localPlayerId = lobbyState.localPlayerId,
                                    canHostSelectReferee = lobbyState.role == LocalRole.HOST,
                                    maxPlayers = lobbyState.maxPlayers,
                                    onSelectReferee = onSelectReferee,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HostConnectionInfoBanner(
    lobbyState: LocalLobbyState,
    onRequestDiscoverable: () -> Unit,
) {
    if (lobbyState.transport == LocalTransportType.WIFI && lobbyState.hostPort > 0) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = tr(
                    "آدرس مستقیم برای بقیه: ${lobbyState.hostIpAddress}  |  پورت: ${lobbyState.hostPort}",
                    "Direct IP for others: ${lobbyState.hostIpAddress}  |  Port: ${lobbyState.hostPort}",
                ),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
    }

    if (lobbyState.transport == LocalTransportType.BLUETOOTH) {
        OutlinedButton(
            onClick = onRequestDiscoverable,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(tr("قابل مشاهده کردن بلوتوث برای دستگاه‌های دیگر", "Make Bluetooth Discoverable"))
        }
    }
}

@Composable
private fun DirectWifiConnectForm(
    manualIp: String,
    onIpChange: (String) -> Unit,
    manualPort: String,
    onPortChange: (String) -> Unit,
    onConnect: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = tr(
                "اتصال مستقیم با IP و پورت (در صورت نمایش داده شدن روی گوشی میزبان)",
                "Direct connect using Host IP & Port",
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = manualIp,
                onValueChange = onIpChange,
                label = { Text(tr("IP میزبان", "Host IP")) },
                placeholder = { Text("192.168.1.10") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.weight(1.4f),
            )
            OutlinedTextField(
                value = manualPort,
                onValueChange = onPortChange,
                label = { Text(tr("پورت", "Port")) },
                placeholder = { Text("45812") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(0.9f),
            )
        }
        OutlinedButton(
            onClick = onConnect,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
        ) {
            Text(tr("اتصال مستقیم به IP", "Connect to IP"))
        }
    }
}
