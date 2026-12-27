package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PremsCatalog
import com.example.data.UserProfile
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.LunarGold
import com.example.ui.theme.OnLunarGold
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.TwilightOutlineSubtle
import com.example.ui.theme.TwilightSurface

@Composable
fun BanPlayerDialog(
    playerName: String,
    initialPermanent: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (isPermanent: Boolean, durationMs: Long, reason: String) -> Unit
) {
    val s = LocalAppStrings.current
    var isPermanent by remember(playerName, initialPermanent) { mutableStateOf(initialPermanent) }
    var reason by remember(playerName) { mutableStateOf("") }
    var selectedDurationMs by remember(playerName) { mutableLongStateOf(24L * 3600L * 1000L) }

    val durations = listOf(
        s.adminDur1h to 1L * 3600L * 1000L,
        s.adminDur24h to 24L * 3600L * 1000L,
        s.adminDur7d to 7L * 24L * 3600L * 1000L,
        s.adminDur30d to 30L * 24L * 3600L * 1000L
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("${if (isPermanent) s.adminBanDialogPermTitle else s.adminBanDialogTempTitle} — $playerName")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isPermanent,
                        onClick = { isPermanent = false },
                        label = { Text(s.adminBanTempBtn, maxLines = 1) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LunarGold,
                            selectedLabelColor = OnLunarGold,
                            selectedLeadingIconColor = OnLunarGold
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_ban_mode_temp")
                    )
                    FilterChip(
                        selected = isPermanent,
                        onClick = { isPermanent = true },
                        label = { Text(s.adminBanPermBtn, maxLines = 1) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ErrorCoral,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_ban_mode_perm")
                    )
                }

                if (!isPermanent) {
                    Text(s.adminBanDurationLabel, style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        durations.forEach { (label, ms) ->
                            val selected = selectedDurationMs == ms
                            FilterChip(
                                selected = selected,
                                onClick = { selectedDurationMs = ms },
                                label = { Text(label, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = LunarGold,
                                    selectedLabelColor = OnLunarGold
                                ),
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = { if (it.length <= 240) reason = it },
                    label = { Text(s.adminBanReasonLabel) },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_ban_reason_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(isPermanent, selectedDurationMs, reason) },
                colors = ButtonDefaults.buttonColors(containerColor = ErrorCoral, contentColor = Color.White),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("admin_ban_confirm_button")
            ) {
                Text(s.adminBanConfirmBtn, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            ) {
                Text(s.cancel)
            }
        }
    )
}

@Composable
fun BanPlayerPickerDialog(
    profiles: List<UserProfile>,
    currentUserId: String,
    onSelectBan: (profile: UserProfile, isPermanent: Boolean) -> Unit,
    onUnban: (profile: UserProfile) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var query by remember { mutableStateOf("") }
    val nowMs = System.currentTimeMillis()
    val filtered = remember(profiles, currentUserId, query, nowMs) {
        val q = query.trim()
        profiles
            .filter { it.userId.isNotBlank() && it.userId != currentUserId }
            .filter { q.isBlank() || it.displayName.contains(q, ignoreCase = true) }
            .sortedWith(
                compareByDescending<UserProfile> { it.isCurrentlyBanned(nowMs) }
                    .thenByDescending { it.allTimePoints }
            )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.adminQuickBanBtn) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { if (it.length <= 60) query = it },
                    label = { Text(s.adminPlayersSearchLabel) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_quick_ban_search_input")
                )

                if (filtered.isEmpty()) {
                    Text(
                        text = s.adminBanNoPlayersFound,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filtered, key = { it.userId }) { profile ->
                            val isBanned = profile.isCurrentlyBanned(nowMs)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = TwilightSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isBanned) ErrorCoral.copy(alpha = 0.55f) else TwilightOutlineSubtle
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        PlayerAvatar(
                                            displayName = profile.displayName.ifBlank { s.homeDefaultPlayer },
                                            photoUrl = profile.photoUrl,
                                            avatarIcon = profile.avatarIcon,
                                            avatarPhotoBase64 = profile.avatarPhotoBase64,
                                            size = 36.dp,
                                            isListeningOnSpotify = profile.spotifyTrackInfo() != null
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = profile.displayName.ifBlank { s.homeDefaultPlayer },
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (isBanned) {
                                                    if (profile.banStatus == "PERM") {
                                                        s.adminPlayerBannedPerm
                                                    } else {
                                                        s.adminPlayerBannedTemp(
                                                            PremsCatalog.formatDateTimeUtcPlus1(profile.bannedUntilMs, s.language)
                                                        )
                                                    }
                                                } else {
                                                    "${profile.allTimePoints} pts"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isBanned) ErrorCoral else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    if (isBanned) {
                                        Button(
                                            onClick = { onUnban(profile) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = SuccessMint,
                                                contentColor = OnLunarGold
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("admin_picker_unban_${profile.userId}")
                                        ) {
                                            Text(s.adminUnbanBtn, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = { onSelectBan(profile, false) },
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.6f)),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = LunarGold),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("admin_picker_ban_temp_${profile.userId}")
                                            ) {
                                                Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(s.adminBanTempBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            OutlinedButton(
                                                onClick = { onSelectBan(profile, true) },
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.6f)),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCoral),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("admin_picker_ban_perm_${profile.userId}")
                                            ) {
                                                Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(s.adminBanPermBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            ) {
                Text(s.close)
            }
        }
    )
}
