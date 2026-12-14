package com.example.ui.components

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.LocalRole
import com.example.model.MAX_MULTIPLAYER_PLAYERS
import com.example.model.OnlineLobbyState
import com.example.model.OnlineRoomStatus
import com.example.model.PlayerAvatar
import com.example.ui.localization.formatNum
import com.example.ui.localization.tr
import com.example.ui.theme.LapisBlue
import com.example.ui.theme.PersianTeal
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.ScoreTenGreen
import com.example.ui.theme.ScoreTenGreenBg

@Composable
fun OnlineLobbyCard(
    onlineState: OnlineLobbyState,
    localAvatar: PlayerAvatar,
    localPhotoBase64: String,
    localName: String,
    onSignInWithGoogle: () -> Unit,
    onCreateRoom: () -> Unit,
    onJoinRoom: (String) -> Unit,
    onSelectReferee: (String) -> Unit,
    onLeaveRoom: () -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var joinCodeInput by remember { mutableStateOf("") }
    var copiedNotice by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current

    val visibleLapis = cardSurfaceAccent(LapisBlue)
    Game3DSurfaceCard(
        cornerRadius = 22.dp,
        borderColor = visibleLapis.copy(alpha = 0.65f),
        contentPadding = 16.dp,
        infoTitle = tr("راهنمای مسابقه آنلاین ابری", "Cloud Online Match Guide"),
        infoBody = tr(
            "با ورود به حساب گوگل، یک اتاق آنلاین ۶ رقمی بسازید و کد اتاق را برای دوستان بفرستید تا از راه دور هم‌زمان بازی کنید و داور مشخص نمایید.",
            "Sign in with Google, create a Cloud room, share the 6-character code with friends anywhere, and play together with synchronized rounds and refereeing.",
        ),
        infoHighlights = listOf(
            tr("ظرفیت همزمان تا ۱۲ بازیکن در یک اتاق", "Supports up to 12 players per room"),
            tr("همگام‌سازی فوری استاپ، داوری و امتیازات", "Real-time STOP sync & live scores via Firestore"),
        ),
        infoTestTag = "online_lobby_info_btn",
        modifier = modifier
            .fillMaxWidth()
            .testTag("online_lobby_card"),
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
                    imageVector = Icons.Rounded.Public,
                    contentDescription = null,
                    tint = visibleLapis,
                )
                Column {
                    Text(
                        text = tr(
                            "مسابقه آنلاین ابری (تا ${formatNum(MAX_MULTIPLAYER_PLAYERS)} بازیکن)",
                            "Cloud Online Match (Up to ${formatNum(MAX_MULTIPLAYER_PLAYERS)} Players)",
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = visibleLapis,
                    )
                    Text(
                        text = tr(
                            "اتاق بسازید و کد ۶ رقمی را برای دوستان بفرستید تا از هر جا هم‌بازی شوند",
                            "Create a room and share the 6-char code with friends anywhere",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (onlineState.errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                        )
                        Text(
                            text = onlineState.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = onClearError, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            if (!onlineState.isSignedIn) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, LapisBlue.copy(alpha = 0.35f)),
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
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = null,
                                tint = LapisBlue,
                                modifier = Modifier.size(32.dp),
                            )
                            Text(
                                text = tr(
                                    "برای ورود به بخش آنلاین و ساخت اتاق ابری، کافیست با حساب گوگل خود وارد شوید.",
                                    "Sign in with your Google account to create or join online rooms.",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Button(
                            onClick = onSignInWithGoogle,
                            enabled = !onlineState.isAuthenticating,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = LapisBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("online_google_signin_button"),
                        ) {
                            if (onlineState.isAuthenticating) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (onlineState.isAuthenticating) {
                                    tr("در حال ورود با گوگل...", "Signing in...")
                                } else {
                                    tr("ورود با حساب گوگل", "Sign in with Google")
                                },
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            } else if (onlineState.roomCode.isBlank()) {
                // Signed-in summary chip
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PlayerAvatarBadge(
                            avatar = localAvatar,
                            size = 38.dp,
                            photoBase64 = localPhotoBase64,
                            photoUrl = onlineState.photoUrl,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = localName.ifBlank { onlineState.displayName.ifBlank { "بازیکن" } },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = onlineState.email.ifBlank { tr("حساب گوگل متصل", "Google Connected") },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Create Room
                Button(
                    onClick = onCreateRoom,
                    enabled = onlineState.status != OnlineRoomStatus.CREATING && onlineState.status != OnlineRoomStatus.JOINING,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PersianTeal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("online_create_room_button"),
                ) {
                    if (onlineState.status == OnlineRoomStatus.CREATING) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr("ساخت اتاق آنلاین جدید (میزبان)", "Create New Online Room (Host)"),
                        fontWeight = FontWeight.Bold,
                    )
                }

                // Join by 6-char room code
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = joinCodeInput,
                        onValueChange = { raw ->
                            val clean = raw.uppercase().filter { it in 'A'..'Z' || it in '0'..'9' }.take(6)
                            joinCodeInput = clean
                        },
                        label = { Text(tr("کد ۶ رقمی اتاق", "6-Char Room Code")) },
                        placeholder = { Text("A7K9M2") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("online_room_code_input"),
                    )
                    OutlinedButton(
                        onClick = { onJoinRoom(joinCodeInput) },
                        enabled = joinCodeInput.length == 6 &&
                            onlineState.status != OnlineRoomStatus.JOINING &&
                            onlineState.status != OnlineRoomStatus.CREATING,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(0.9f)
                            .height(54.dp)
                            .testTag("online_join_room_button"),
                    ) {
                        if (onlineState.status == OnlineRoomStatus.JOINING) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Text(tr("ورود به اتاق", "Join Room"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                // Active Online Room Lobby
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ScoreTenGreenBg,
                    border = BorderStroke(1.dp, ScoreTenGreen.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("online_room_active_card"),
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr("کد اتاق آنلاین:", "Online Room Code:"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF1F2937),
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = RoyalGold.copy(alpha = 0.28f),
                                        border = BorderStroke(1.dp, RoyalGold),
                                    ) {
                                        Text(
                                            text = onlineState.roomCode,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF1F2937),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(onlineState.roomCode))
                                            copiedNotice = true
                                        },
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ContentCopy,
                                            contentDescription = tr("کپی کد اتاق", "Copy room code"),
                                            tint = ScoreTenGreen,
                                        )
                                    }
                                }
                                if (copiedNotice) {
                                    Text(
                                        text = tr("کد کپی شد! برای دوستان بفرستید.", "Code copied! Share with friends."),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ScoreTenGreen,
                                    )
                                }
                            }
                            TextButton(onClick = onLeaveRoom) {
                                Text(
                                    text = if (onlineState.role == LocalRole.HOST) {
                                        tr("بستن اتاق", "Close Room")
                                    } else {
                                        tr("خروج", "Leave")
                                    },
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }

                        if (onlineState.participants.isNotEmpty()) {
                            MultiplayerRosterAndRefereePanel(
                                participants = onlineState.participants,
                                selectedRefereeId = onlineState.selectedRefereeId,
                                localPlayerId = onlineState.uid,
                                canHostSelectReferee = onlineState.role == LocalRole.HOST,
                                maxPlayers = MAX_MULTIPLAYER_PLAYERS,
                                onSelectReferee = onSelectReferee,
                            )
                        }
                    }
                }
            }
        }
    }
}
