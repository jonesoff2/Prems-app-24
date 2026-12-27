package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CountryCatalog
import com.example.data.PremsCatalog
import com.example.data.SpotifyTrackInfo
import com.example.data.UserProfile
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.LunarGold
import com.example.ui.theme.NebulaCyan
import com.example.ui.theme.OnLunarGold
import com.example.ui.theme.SpotifyGreen
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.TwilightOutlineSubtle
import com.example.ui.theme.TwilightSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerCardSheet(
    profile: UserProfile,
    onSelectSpotifyTrack: (SpotifyTrackInfo) -> Unit,
    onDismiss: () -> Unit,
    isAdmin: Boolean = false,
    currentUserId: String = "",
    onApplyBan: ((userId: String, banStatus: String, bannedUntilMs: Long, reason: String) -> Unit)? = null
) {
    val s = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var banDialogInitialPerm by remember(profile.userId) { mutableStateOf<Boolean?>(null) }
    val themeSpec = profile.resolvedCardThemeSpec()
    val frameSpec = profile.resolvedCardFrameSpec()
    val accent = cardThemeAccentForKey(themeSpec.key)
    val gradient = cardThemeGradientForKey(themeSpec.key)
    val featuredTrophy = remember(profile.featuredTrophyId) {
        PremsCatalog.trophyById(profile.featuredTrophyId?.takeIf { it.isNotBlank() })
    }
    val trackInfo = profile.spotifyTrackInfo()
    val favTrackInfo = profile.favoriteTrackInfo()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TwilightSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .testTag("player_card_sheet"),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Themed Card Hero
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .cardFrameBorder(frameSpec, cornerRadius = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(gradient))
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(text = s.playerCardBadge, accent = accent)
                        if (profile.bestRank > 0L) {
                            StatusPill(text = s.trophiesBestRank(profile.bestRank), accent = NebulaCyan)
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    PlayerAvatar(
                        displayName = profile.displayName.ifBlank { s.homeDefaultPlayer },
                        photoUrl = profile.photoUrl,
                        avatarIcon = profile.avatarIcon,
                        avatarPhotoBase64 = profile.avatarPhotoBase64,
                        size = 86.dp,
                        borderColor = accent,
                        isListeningOnSpotify = trackInfo != null
                    )

                    Text(
                        text = profile.displayName.ifBlank { s.homeDefaultPlayer },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    CountryCatalog.normalizeCode(profile.countryCode)?.let { code ->
                        val countryName = CountryCatalog.displayCountryName(code, s.language.toLocale())
                        val flag = CountryCatalog.flagEmoji(code)
                        StatusPill(text = "$flag $countryName", accent = accent)
                    }

                    Text(
                        text = profile.cardBio?.takeIf { it.isNotBlank() } ?: s.playerCardBioEmpty,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (!profile.cardBio.isNullOrBlank()) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Featured Trophy Showcase
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (featuredTrophy != null) trophyTierColor(featuredTrophy.tier).copy(alpha = 0.55f) else TwilightOutlineSubtle
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = LunarGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = s.playerCardFeaturedTrophy,
                            style = MaterialTheme.typography.titleSmall,
                            color = LunarGold,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (featuredTrophy != null) {
                        val tColor = trophyTierColor(featuredTrophy.tier)
                        val (tTitle, tDesc) = PremsCatalog.localizedTrophy(featuredTrophy, s.language)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(tColor.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = trophyIconForKey(featuredTrophy.iconKey),
                                    contentDescription = tTitle,
                                    tint = tColor,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = tTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = tColor.copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = featuredTrophy.tier.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tColor,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = tDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        Text(
                            text = s.playerCardNoTrophy,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Stats Grid (2x3)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMiniBadge(
                        label = s.homeStatPoints,
                        value = "${profile.allTimePoints}",
                        icon = Icons.Rounded.EmojiEvents,
                        accent = accent,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniBadge(
                        label = s.playerCardStatLunar,
                        value = "${profile.lunarPoints}",
                        icon = Icons.Rounded.NightsStay,
                        accent = LunarGold,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniBadge(
                        label = s.playerCardStatCaptures,
                        value = "${profile.totalCaptures}",
                        icon = Icons.Rounded.CameraAlt,
                        accent = NebulaCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMiniBadge(
                        label = s.playerCardStatPrems,
                        value = "${profile.firstPlaces}",
                        icon = Icons.Rounded.WorkspacePremium,
                        accent = LunarGold,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniBadge(
                        label = s.playerCardStatStreak,
                        value = "${profile.bestStreak} ${s.dayShort}",
                        icon = Icons.Rounded.LocalFireDepartment,
                        accent = SuccessMint,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniBadge(
                        label = s.playerCardStatTrophies,
                        value = "${PremsCatalog.regularUnlockedCount(profile.unlockedTrophies)}/${PremsCatalog.trophies.size}",
                        icon = Icons.Rounded.AutoAwesome,
                        accent = accent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Live Spotify track if currently playing
            if (trackInfo != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SpotifyGreen.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, SpotifyGreen.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = "Spotify",
                                tint = SpotifyGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = s.playerCardMusicListening,
                                style = MaterialTheme.typography.labelMedium,
                                color = SpotifyGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        SpotifyNowPlayingChip(
                            trackText = trackInfo.displayLabel,
                            trackUrl = trackInfo.trackUrl,
                            onClick = { onSelectSpotifyTrack(trackInfo) }
                        )
                    }
                }
            }

            // Favorite Music Track chosen by the player
            if (favTrackInfo != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = accent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                    onClick = { onSelectSpotifyTrack(favTrackInfo) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("player_card_favorite_track")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = s.playerCardFavMusicTitle,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = s.playerCardFavMusicTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = favTrackInfo.displayLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Admin Moderation Section
            if (isAdmin && profile.userId.isNotBlank() && profile.userId != currentUserId && onApplyBan != null) {
                val nowMs = System.currentTimeMillis()
                val isBanned = profile.isCurrentlyBanned(nowMs)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ErrorCoral.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("player_card_admin_moderation")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = ErrorCoral,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = s.adminModerationTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ErrorCoral,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            StatusPill(
                                text = when {
                                    profile.banStatus == "PERM" -> s.adminPlayerBannedPerm
                                    isBanned -> s.adminPlayerBannedTemp(
                                        PremsCatalog.formatDateTimeUtcPlus1(profile.bannedUntilMs, s.language)
                                    )
                                    else -> s.adminPlayerActive
                                },
                                accent = if (isBanned) ErrorCoral else SuccessMint
                            )
                        }

                        if (isBanned && !profile.banReason.isNullOrBlank()) {
                            Text(
                                text = s.homeBannedReasonLabel(profile.banReason),
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorCoral
                            )
                        }

                        if (isBanned) {
                            Button(
                                onClick = { onApplyBan(profile.userId, "NONE", 0L, "") },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SuccessMint,
                                    contentColor = OnLunarGold
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("player_card_unban_button")
                            ) {
                                Text(s.adminUnbanBtn, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { banDialogInitialPerm = false },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.6f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = LunarGold),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("player_card_ban_temp_button")
                                ) {
                                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(s.adminBanTempBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = { banDialogInitialPerm = true },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.6f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCoral),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("player_card_ban_perm_button")
                                ) {
                                    Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(s.adminBanPermBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = OnLunarGold
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("player_card_close_button")
            ) {
                Text(s.close, fontWeight = FontWeight.Bold)
            }
        }
    }

    banDialogInitialPerm?.let { initialPerm ->
        if (onApplyBan != null) {
            BanPlayerDialog(
                playerName = profile.displayName.ifBlank { s.homeDefaultPlayer },
                initialPermanent = initialPerm,
                onDismiss = { banDialogInitialPerm = null },
                onConfirm = { permanentChoice, durationMs, reason ->
                    banDialogInitialPerm = null
                    if (permanentChoice) {
                        onApplyBan(profile.userId, "PERM", 0L, reason)
                    } else {
                        onApplyBan(profile.userId, "TEMP", System.currentTimeMillis() + durationMs, reason)
                    }
                }
            )
        }
    }
}
