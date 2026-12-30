package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Event
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import android.os.Build
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameEvent
import com.example.data.MoonCapture
import com.example.data.PremsCatalog
import com.example.data.SeasonalEventDefinition
import com.example.data.SpotifyTrackInfo
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.CelestialCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MoonPhaseMiniIcon
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.RankBadge
import com.example.ui.components.SpotifyNowPlayingChip
import com.example.ui.components.StatMiniBadge
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.LunarGold
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.NebulaCyan
import com.example.ui.theme.OnLunarGold
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.TwilightOutlineSubtle
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    currentUserId: String,
    profileState: UiState<UserProfile?>,
    dayCapturesState: UiState<List<MoonCapture>>,
    bannedUserIds: Set<String>,
    avatarByUid: Map<String, String?>,
    avatarPhotoByUid: Map<String, String?>,
    spotifyTrackByUid: Map<String, SpotifyTrackInfo>,
    activeEvents: List<GameEvent>,
    seasonalEvents: List<SeasonalEventDefinition> = PremsCatalog.activeSeasonalEvents(),
    todayDateKey: String,
    onOpenCamera: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenProfileEdit: () -> Unit,
    onSelectSpotifyTrack: (SpotifyTrackInfo) -> Unit,
    hasNotifPermission: Boolean = true,
    canExactAlarms: Boolean = true,
    notificationsEnabled: Boolean = true,
    onRequestNotifPermission: () -> Unit = {},
    onRequestExactAlarmPermission: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val profile = (profileState as? UiState.Success)?.data
    val isBanned = profile?.isCurrentlyBanned() == true
    val dayCaptures = (dayCapturesState as? UiState.Success)?.data.orEmpty()
        .filter { it.userId !in bannedUserIds }

    val alreadyCapturedToday = dayCaptures.any { it.userId == currentUserId } ||
        profile?.lastCaptureDateKey == todayDateKey
    val effectiveStreak = profile?.effectiveStreak(todayDateKey = todayDateKey) ?: 0L
    val daysToStreakBonus = PremsCatalog.STREAK_BONUS_INTERVAL - (effectiveStreak.toInt() % PremsCatalog.STREAK_BONUS_INTERVAL)
    val myTodayRank = dayCaptures.indexOfFirst { it.userId == currentUserId }.let { if (it >= 0) it + 1 else null }
    val (moonPhaseName, illumination) = remember(s.language) { PremsCatalog.computeCurrentMoonPhase(s.language) }

    var remainingMs by remember { mutableLongStateOf(PremsCatalog.millisUntilMidnight()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            remainingMs = PremsCatalog.millisUntilMidnight()
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.homeGreetingPrefix,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = profile?.displayName?.ifBlank { s.homeDefaultPlayer } ?: s.homeDefaultPlayer,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = onOpenLeaderboard,
                            modifier = Modifier.testTag("home_search_player_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = s.lbSearchPlaceholder,
                                tint = NebulaCyan,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                        IconButton(
                            onClick = onOpenProfileEdit,
                            modifier = Modifier.testTag("home_locker_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Category,
                                contentDescription = "Casier",
                                tint = Color(0xFFFFD15C),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("home_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = s.settingsTitle,
                                tint = LunarGold,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onOpenProfileEdit)
                                .testTag("home_avatar_button")
                        ) {
                            PlayerAvatar(
                                displayName = profile?.displayName ?: "P",
                                photoUrl = profile?.photoUrl,
                                avatarIcon = profile?.avatarIcon,
                                avatarPhotoBase64 = profile?.avatarPhotoBase64,
                                size = 48.dp,
                                borderColor = LunarGold.copy(alpha = 0.7f),
                                isListeningOnSpotify = profile?.spotifyTrackInfo() != null
                            )
                        }
                    }
                }
            }

            if (notificationsEnabled && !hasNotifPermission) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ErrorCoral.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_notif_perm_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = ErrorCoral,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = s.settingsNotifDisabledWarningDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = onRequestNotifPermission,
                                modifier = Modifier.testTag("home_grant_notif_button")
                            ) {
                                Text(s.settingsNotifGrantBtn, color = LunarGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else if (notificationsEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !canExactAlarms) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = LunarGold.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_exact_alarm_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = LunarGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = s.settingsExactAlarmWarningDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = onRequestExactAlarmPermission,
                                modifier = Modifier.testTag("home_grant_exact_alarm_button")
                            ) {
                                Text(s.settingsExactAlarmGrantBtn, color = LunarGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Ban notice banner if current player is banned
            if (isBanned && profile != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ErrorCoral.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.Block, contentDescription = null, tint = ErrorCoral, modifier = Modifier.size(28.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (profile.banStatus == "PERM") s.homeBannedPermTitle else s.homeBannedTempTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ErrorCoral,
                                    fontWeight = FontWeight.Bold
                                )
                                if (profile.banStatus == "TEMP" && profile.bannedUntilMs > 0L) {
                                    Text(
                                        text = s.homeBannedUntilLabel(
                                            PremsCatalog.formatDateTimeUtcPlus1(profile.bannedUntilMs, s.language)
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (!profile.banReason.isNullOrBlank()) {
                                    Text(
                                        text = s.homeBannedReasonLabel(profile.banReason),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Active Admin & Seasonal Events banner(s)
            if (activeEvents.isNotEmpty() || seasonalEvents.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        seasonalEvents.forEach { sEv ->
                            CelestialCard(
                                modifier = Modifier.fillMaxWidth(),
                                highlighted = true
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Event,
                                        contentDescription = null,
                                        tint = NebulaCyan,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            StatusPill(text = s.eventSeasonalBadge, accent = NebulaCyan)
                                            if (sEv.bonusPoints > 0L) {
                                                StatusPill(text = s.homeEventBonusLabel(sEv.bonusPoints), accent = SuccessMint)
                                            }
                                        }
                                        Text(
                                            text = sEv.localizedTitle(s.language),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = sEv.localizedDesc(s.language),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        activeEvents.forEach { ev ->
                            CelestialCard(
                                modifier = Modifier.fillMaxWidth(),
                                highlighted = true
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Event,
                                        contentDescription = null,
                                        tint = LunarGold,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            StatusPill(text = s.homeActiveEventBadge, accent = LunarGold)
                                            if (ev.bonusPoints > 0L) {
                                                StatusPill(text = s.homeEventBonusLabel(ev.bonusPoints), accent = SuccessMint)
                                            }
                                        }
                                        Text(
                                            text = ev.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = ev.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Hero Moon Race Banner
            item {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.35f)),
                    color = MidnightVoid,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_moon),
                            contentDescription = stringResource(R.string.home_hero_desc),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(292.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(292.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            MidnightVoid.copy(alpha = 0.94f),
                                            MidnightVoid.copy(alpha = 0.72f),
                                            MidnightVoid.copy(alpha = 0.18f)
                                        )
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(292.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            MidnightVoid.copy(alpha = 0.90f)
                                        ),
                                        startY = 120f
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(292.dp)
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(
                                    text = if (alreadyCapturedToday) s.homeValidatedPill else s.homeRaceLive,
                                    accent = if (alreadyCapturedToday) SuccessMint else LunarGold
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MidnightVoid.copy(alpha = 0.72f),
                                    border = BorderStroke(1.dp, TwilightOutlineSubtle)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        MoonPhaseMiniIcon(illumination = illumination, size = 14.dp)
                                        Text(
                                            text = "${(illumination * 100).toInt()}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            Column {
                                Text(
                                    text = moonPhaseName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LunarGold
                                )
                                Spacer(Modifier.height(4.dp))
                                if (alreadyCapturedToday) {
                                    Text(
                                        text = if (myTodayRank == 1) s.homePremsNumberOne else s.homeAlreadyCaptured,
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = myTodayRank?.let { s.homeRankedToday(it) }
                                            ?: s.homeAlreadyCapturedSub,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    Text(
                                        text = s.homeHeroDayNightTitle,
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            tint = NebulaCyan,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "${s.homeNextResetLabel} ${PremsCatalog.formatCountdown(remainingMs)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NebulaCyan
                                        )
                                    }
                                }

                                Spacer(Modifier.height(14.dp))

                                Button(
                                    onClick = onOpenCamera,
                                    enabled = !isBanned && !alreadyCapturedToday,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (alreadyCapturedToday) SuccessMint.copy(alpha = 0.22f) else LunarGold,
                                        contentColor = if (alreadyCapturedToday) SuccessMint else OnLunarGold,
                                        disabledContainerColor = if (alreadyCapturedToday) SuccessMint.copy(alpha = 0.20f) else ErrorCoral.copy(alpha = 0.20f),
                                        disabledContentColor = if (alreadyCapturedToday) SuccessMint else ErrorCoral
                                    ),
                                    border = if (alreadyCapturedToday) BorderStroke(1.dp, SuccessMint.copy(alpha = 0.45f)) else null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("capture_moon_cta")
                                ) {
                                    Icon(
                                        imageVector = when {
                                            isBanned -> Icons.Rounded.Block
                                            alreadyCapturedToday -> Icons.Rounded.CheckCircle
                                            else -> Icons.Rounded.CameraAlt
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = when {
                                            isBanned && profile?.banStatus == "PERM" -> s.homeBannedPermTitle
                                            isBanned -> s.homeBannedTempTitle
                                            alreadyCapturedToday -> "${s.homeValidatedPill} (${PremsCatalog.formatCountdown(remainingMs)})"
                                            else -> s.homeCaptureCta
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = s.homeAnyHourHint,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // Player Quick Stats (with effective streak & lunar points)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMiniBadge(
                            label = s.homeStatStreak,
                            value = "$effectiveStreak ${s.dayShort}",
                            icon = Icons.Rounded.LocalFireDepartment,
                            accent = Color(0xFFFF9B54),
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniBadge(
                            label = s.homeStatLunarPoints,
                            value = "${profile?.lunarPoints ?: 0}",
                            icon = Icons.Rounded.NightsStay,
                            accent = LunarGold,
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniBadge(
                            label = s.homeStatPoints,
                            value = "${profile?.allTimePoints ?: 0}",
                            icon = Icons.Rounded.EmojiEvents,
                            accent = NebulaCyan,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF131B2E),
                        border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.28f)),
                        onClick = onOpenProfileEdit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_lunar_streak_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = Color(0xFFFF9B54),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = s.homeStreakBonusHint(daysToStreakBonus),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            StatusPill(
                                text = s.lunarPointsBalance(profile?.lunarPoints ?: 0L),
                                accent = LunarGold
                            )
                        }
                    }
                    profile?.favoriteTrackInfo()?.let { favTrack ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = LunarGold.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.35f)),
                            onClick = { onSelectSpotifyTrack(favTrack) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_favorite_track_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = s.playerCardFavMusicTitle,
                                    tint = LunarGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = favTrack.displayLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Top 3 Today Podium Preview (banned players excluded)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.homePodiumTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(
                        onClick = onOpenLeaderboard,
                        modifier = Modifier.testTag("home_see_leaderboard_button")
                    ) {
                        Text(text = s.homeSeeAll, color = LunarGold)
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = LunarGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                val rankedDayCaptures = dayCaptures.filter { it.points > 0L }
                if (rankedDayCaptures.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.CameraAlt,
                        title = s.homePodiumEmptyTitle,
                        subtitle = s.homePodiumEmptySub
                    )
                } else {
                    CelestialCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rankedDayCaptures.take(3).forEachIndexed { index, capture ->
                                val timeText = capture.capturedAt?.toDate()?.time
                                    ?.let { PremsCatalog.formatTimeOfDay(it) } ?: "--:--"
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val spTrack = spotifyTrackByUid[capture.userId]
                                    RankBadge(rank = index + 1)
                                    Box(
                                        modifier = if (spTrack != null) {
                                            Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(CircleShape)
                                                .clickable { onSelectSpotifyTrack(spTrack) }
                                        } else {
                                            Modifier
                                        }
                                    ) {
                                        PlayerAvatar(
                                            displayName = capture.displayName,
                                            photoUrl = capture.photoUrl,
                                            avatarIcon = avatarByUid[capture.userId] ?: capture.avatarIcon,
                                            avatarPhotoBase64 = avatarPhotoByUid[capture.userId],
                                            size = 38.dp,
                                            isListeningOnSpotify = spTrack != null
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = capture.displayName + if (capture.userId == currentUserId) s.youSuffix else "",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$timeText • ${capture.moonPhase}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                        if (spTrack != null) {
                                            Spacer(Modifier.height(4.dp))
                                            SpotifyNowPlayingChip(
                                                trackText = spTrack.displayLabel,
                                                trackUrl = spTrack.trackUrl,
                                                onClick = { onSelectSpotifyTrack(spTrack) }
                                            )
                                        }
                                    }
                                    Text(
                                        text = "+${capture.points}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = LunarGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
