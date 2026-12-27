package com.example.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CapturePhoto
import com.example.data.GameEvent
import com.example.data.MoonReport
import com.example.data.PremsCatalog
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.BanPlayerDialog
import com.example.ui.components.BanPlayerPickerDialog
import com.example.ui.components.CelestialCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.LunarGold
import com.example.ui.theme.NebulaCyan
import com.example.ui.theme.OnLunarGold
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.TwilightOutlineSubtle
import com.example.ui.theme.TwilightSurface

private enum class AdminTab {
    REPORTS,
    PHOTOS,
    EVENTS,
    PLAYERS
}

@Composable
fun AdminReportsScreen(
    currentUserId: String,
    reportsState: UiState<List<MoonReport>>,
    photosState: UiState<List<CapturePhoto>>,
    eventsState: UiState<List<GameEvent>>,
    profilesState: UiState<List<UserProfile>>,
    onApprove: (MoonReport, String) -> Unit,
    onReject: (MoonReport, String) -> Unit,
    onDeletePhoto: (CapturePhoto) -> Unit,
    onCreateEvent: (title: String, description: String, bonusPoints: Long) -> Unit,
    onToggleEventStatus: (GameEvent) -> Unit,
    onDeleteEvent: (GameEvent) -> Unit,
    onApplyBan: (userId: String, banStatus: String, bannedUntilMs: Long, reason: String) -> Unit,
    onAdjustPoints: (userId: String, lunarDelta: Long, rankingDelta: Long) -> Unit,
    onGiveShopItems: (userId: String, itemIds: List<String>) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    var activeTab by remember { mutableStateOf(AdminTab.REPORTS) }
    var showCreateEventDialog by remember { mutableStateOf(false) }
    var showBanPickerDialog by remember { mutableStateOf(false) }
    var playerSearch by remember { mutableStateOf("") }

    val pendingCount = (reportsState as? UiState.Success)?.data?.size ?: 0
    val photosCount = (photosState as? UiState.Success)?.data?.size ?: 0

    var banTargetProfile by remember { mutableStateOf<Pair<UserProfile, Boolean>?>(null) } // (profile, isPermanent)
    var pointsTargetProfile by remember { mutableStateOf<UserProfile?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = LunarGold,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = s.adminTitle,
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = s.adminSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("admin_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = s.settingsTitle,
                            tint = LunarGold
                        )
                    }
                }
            }

                // Prominent Quick Ban Action
                item {
                    OutlinedButton(
                        onClick = { showBanPickerDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ErrorCoral.copy(alpha = 0.12f),
                            contentColor = ErrorCoral
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_quick_ban_button")
                    ) {
                        Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(s.adminQuickBanBtn, fontWeight = FontWeight.Bold)
                    }
                }

                // Tab bar (2x2 grid so Players tab is never hidden off-screen)
                item {
                    val tabs = listOf(
                        Triple(AdminTab.REPORTS, if (pendingCount > 0) "${s.adminTabReports} ($pendingCount)" else s.adminTabReports, Icons.Rounded.Flag),
                        Triple(AdminTab.PHOTOS, if (photosCount > 0) "${s.adminTabPhotos} ($photosCount)" else s.adminTabPhotos, Icons.Rounded.PhotoCamera),
                        Triple(AdminTab.EVENTS, s.adminTabEvents, Icons.Rounded.Event),
                        Triple(AdminTab.PLAYERS, s.adminTabPlayers, Icons.Rounded.Group)
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tabs.chunked(2).forEach { rowTabs ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowTabs.forEach { (tab, label, icon) ->
                                    val selected = activeTab == tab
                                    FilterChip(
                                        selected = selected,
                                        onClick = { activeTab = tab },
                                        label = {
                                            Text(
                                                text = label,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = LunarGold,
                                            selectedLabelColor = OnLunarGold,
                                            selectedLeadingIconColor = OnLunarGold
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("admin_tab_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }

                when (activeTab) {
                    AdminTab.REPORTS -> when (reportsState) {
                        is UiState.Loading -> item { LoadingCentered() }
                        is UiState.Error -> item {
                            EmptyStateCard(Icons.Rounded.Flag, s.lbLoadErrorTitle, reportsState.message)
                        }
                        is UiState.Success -> {
                            val reports = reportsState.data
                            if (reports.isEmpty()) {
                                item {
                                    EmptyStateCard(Icons.Rounded.GppGood, s.adminEmptyTitle, s.adminEmptySub)
                                }
                            } else {
                                val allProfiles = (profilesState as? UiState.Success)?.data.orEmpty()
                                items(reports, key = { it.id }) { report ->
                                    AdminReportCard(
                                        report = report,
                                        canBan = report.userId != currentUserId,
                                        onApprove = { note -> onApprove(report, note) },
                                        onReject = { note -> onReject(report, note) },
                                        onQuickBan = {
                                            val target = allProfiles.firstOrNull { it.userId == report.userId }
                                                ?: UserProfile(userId = report.userId, displayName = report.displayName)
                                            banTargetProfile = target to false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    AdminTab.PHOTOS -> when (photosState) {
                        is UiState.Loading -> item { LoadingCentered() }
                        is UiState.Error -> item {
                            EmptyStateCard(Icons.Rounded.PhotoCamera, s.lbLoadErrorTitle, photosState.message)
                        }
                        is UiState.Success -> {
                            val photos = photosState.data
                            if (photos.isEmpty()) {
                                item {
                                    EmptyStateCard(Icons.Rounded.PhotoCamera, s.adminPhotosEmptyTitle, s.adminPhotosEmptySub)
                                }
                            } else {
                                val allProfiles = (profilesState as? UiState.Success)?.data.orEmpty()
                                items(photos, key = { it.id }) { photo ->
                                    AdminPhotoCard(
                                        photo = photo,
                                        canBan = photo.userId != currentUserId,
                                        onDelete = { onDeletePhoto(photo) },
                                        onQuickBan = {
                                            val target = allProfiles.firstOrNull { it.userId == photo.userId }
                                                ?: UserProfile(userId = photo.userId, displayName = photo.displayName)
                                            banTargetProfile = target to false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    AdminTab.EVENTS -> {
                        item {
                            Button(
                                onClick = { showCreateEventDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LunarGold,
                                    contentColor = OnLunarGold
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("admin_create_event_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(s.adminCreateEventBtn, fontWeight = FontWeight.Bold)
                            }
                        }
                        when (eventsState) {
                            is UiState.Loading -> item { LoadingCentered() }
                            is UiState.Error -> item {
                                EmptyStateCard(Icons.Rounded.Event, s.lbLoadErrorTitle, eventsState.message)
                            }
                            is UiState.Success -> {
                                val events = eventsState.data
                                if (events.isEmpty()) {
                                    item {
                                        EmptyStateCard(Icons.Rounded.Event, s.adminEventsEmptyTitle, s.adminEventsEmptySub)
                                    }
                                } else {
                                    items(events, key = { it.id }) { event ->
                                        AdminEventCard(
                                            event = event,
                                            onToggleStatus = { onToggleEventStatus(event) },
                                            onDelete = { onDeleteEvent(event) }
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = s.adminSeasonalSectionTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = NebulaCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val activeSeasonalIds = PremsCatalog.activeSeasonalEvents().map { it.id }.toSet()
                        items(PremsCatalog.seasonalEvents, key = { "seasonal_${it.id}" }) { sEv ->
                            val isActiveToday = sEv.id in activeSeasonalIds
                            val dateSummary = sEv.monthDayPairs
                                .sortedWith(compareBy({ it.first }, { it.second }))
                                .joinToString(", ") { (m, d) -> "%02d/%02d".format(d, m) }
                            CelestialCard(modifier = Modifier.fillMaxWidth(), highlighted = isActiveToday) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = sEv.localizedTitle(s.language),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        StatusPill(
                                            text = if (isActiveToday) s.adminEventStatusActive else dateSummary,
                                            accent = if (isActiveToday) SuccessMint else NebulaCyan
                                        )
                                    }
                                    Text(
                                        text = sEv.localizedDesc(s.language),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    AdminTab.PLAYERS -> {
                        item {
                            OutlinedTextField(
                                value = playerSearch,
                                onValueChange = { playerSearch = it },
                                label = { Text(s.adminPlayersSearchLabel) },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_player_search_input")
                            )
                        }
                        when (profilesState) {
                            is UiState.Loading -> item { LoadingCentered() }
                            is UiState.Error -> item {
                                EmptyStateCard(Icons.Rounded.Group, s.lbLoadErrorTitle, profilesState.message)
                            }
                            is UiState.Success -> {
                                val nowMs = System.currentTimeMillis()
                                val filtered = profilesState.data
                                    .filter {
                                        playerSearch.isBlank() ||
                                            it.displayName.contains(playerSearch.trim(), ignoreCase = true)
                                    }
                                    .sortedWith(
                                        compareByDescending<UserProfile> { it.isCurrentlyBanned(nowMs) }
                                            .thenByDescending { it.allTimePoints }
                                    )
                                items(filtered, key = { it.userId }) { profile ->
                                    AdminPlayerCard(
                                        profile = profile,
                                        isSelf = profile.userId == currentUserId,
                                        nowMs = nowMs,
                                        onManagePoints = { pointsTargetProfile = profile },
                                        onTempBan = { banTargetProfile = profile to false },
                                        onPermBan = { banTargetProfile = profile to true },
                                        onUnban = { onApplyBan(profile.userId, "NONE", 0L, "") }
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }

    if (showCreateEventDialog) {
        CreateEventDialog(
            onDismiss = { showCreateEventDialog = false },
            onConfirm = { title, desc, bonus ->
                showCreateEventDialog = false
                onCreateEvent(title, desc, bonus)
            }
        )
    }

    if (showBanPickerDialog) {
        val allProfiles = (profilesState as? UiState.Success)?.data.orEmpty()
        BanPlayerPickerDialog(
            profiles = allProfiles,
            currentUserId = currentUserId,
            onSelectBan = { target, isPermanent ->
                showBanPickerDialog = false
                banTargetProfile = target to isPermanent
            },
            onUnban = { target ->
                showBanPickerDialog = false
                onApplyBan(target.userId, "NONE", 0L, "")
            },
            onDismiss = { showBanPickerDialog = false }
        )
    }

    banTargetProfile?.let { (target, isPermanent) ->
        BanPlayerDialog(
            playerName = target.displayName.ifBlank { s.homeDefaultPlayer },
            initialPermanent = isPermanent,
            onDismiss = { banTargetProfile = null },
            onConfirm = { permanentChoice, durationMs, reason ->
                banTargetProfile = null
                if (permanentChoice) {
                    onApplyBan(target.userId, "PERM", 0L, reason)
                } else {
                    val untilMs = System.currentTimeMillis() + durationMs
                    onApplyBan(target.userId, "TEMP", untilMs, reason)
                }
            }
        )
    }

    pointsTargetProfile?.let { target ->
        ManagePointsDialog(
            profile = target,
            onDismiss = { pointsTargetProfile = null },
            onConfirmPoints = { lunarDelta, rankingDelta ->
                pointsTargetProfile = null
                onAdjustPoints(target.userId, lunarDelta, rankingDelta)
            },
            onGiveShopItems = { itemIds ->
                pointsTargetProfile = null
                onGiveShopItems(target.userId, itemIds)
            }
        )
    }
}

@Composable
private fun LoadingCentered() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = LunarGold)
    }
}

@Composable
private fun AdminReportCard(
    report: MoonReport,
    canBan: Boolean,
    onApprove: (String) -> Unit,
    onReject: (String) -> Unit,
    onQuickBan: () -> Unit
) {
    val s = LocalAppStrings.current
    var adminNote by remember(report.id) { mutableStateOf("") }
    var isProcessing by remember(report.id) { mutableStateOf(false) }
    val decodedBitmap: ImageBitmap? = remember(report.id, report.photoBase64) {
        decodeBase64Thumbnail(report.photoBase64)
    }

    CelestialCard(modifier = Modifier.fillMaxWidth(), highlighted = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = report.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${PremsCatalog.formatFriendlyDate(report.dateKey, s.language)} • UTC+1",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = s.camConfidence(report.aiConfidence.toInt()),
                    accent = ErrorCoral
                )
            }

            if (decodedBitmap != null) {
                Image(
                    bitmap = decodedBitmap,
                    contentDescription = report.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(TwilightSurface)
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = TwilightSurface,
                border = BorderStroke(1.dp, TwilightOutlineSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${s.adminAnalysisLabel}: ${report.aiComment}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!report.userNote.isNullOrBlank()) {
                        Text(
                            text = "${report.displayName}: \"${report.userNote}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (report.penaltyPoints > 0L) {
                        Text(
                            text = s.adminPenaltyRefundLabel(report.penaltyPoints),
                            style = MaterialTheme.typography.labelMedium,
                            color = NebulaCyan
                        )
                    }
                }
            }

            OutlinedTextField(
                value = adminNote,
                onValueChange = { if (it.length <= 280) adminNote = it },
                label = { Text(s.adminNoteLabel) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_note_input_${report.id}")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        isProcessing = true
                        onReject(adminNote)
                    },
                    enabled = !isProcessing,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCoral),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_reject_btn_${report.id}")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.adminRejectBtn, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = {
                        isProcessing = true
                        onApprove(adminNote)
                    },
                    enabled = !isProcessing,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SuccessMint,
                        contentColor = OnLunarGold
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_approve_btn_${report.id}")
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.adminApproveBtn, fontWeight = FontWeight.Bold)
                }
            }

            if (canBan) {
                OutlinedButton(
                    onClick = onQuickBan,
                    enabled = !isProcessing,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = LunarGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_report_ban_${report.id}")
                ) {
                    Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.adminQuickBanBtn, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun AdminPhotoCard(
    photo: CapturePhoto,
    canBan: Boolean,
    onDelete: () -> Unit,
    onQuickBan: () -> Unit
) {
    val s = LocalAppStrings.current
    val bitmap = remember(photo.id, photo.photoBase64) { decodeBase64Thumbnail(photo.photoBase64) }

    CelestialCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = photo.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${PremsCatalog.formatFriendlyDate(photo.dateKey, s.language)} • ${photo.moonPhase}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(text = "${photo.clarityScore}%", accent = NebulaCyan)
            }

            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = photo.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(TwilightSurface)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (canBan) {
                    OutlinedButton(
                        onClick = onQuickBan,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = LunarGold),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_photo_ban_${photo.id}")
                    ) {
                        Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.adminBanTempBtn, maxLines = 1)
                    }
                }
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCoral),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_photo_delete_${photo.id}")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.adminDeletePhotoBtn, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun AdminEventCard(
    event: GameEvent,
    onToggleStatus: () -> Unit,
    onDelete: () -> Unit
) {
    val s = LocalAppStrings.current
    val isActive = event.status == "ACTIVE"

    CelestialCard(modifier = Modifier.fillMaxWidth(), highlighted = isActive) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                StatusPill(
                    text = if (isActive) s.adminEventStatusActive else s.adminEventStatusEnded,
                    accent = if (isActive) SuccessMint else Color.Gray
                )
            }
            Text(
                text = event.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (event.bonusPoints > 0L) {
                StatusPill(text = s.homeEventBonusLabel(event.bonusPoints), accent = LunarGold)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleStatus,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_event_toggle_${event.id}")
                ) {
                    Text(if (isActive) s.adminEventEndBtn else s.adminEventReopenBtn, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCoral),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_event_delete_${event.id}")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(s.adminEventDeleteBtn, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun AdminPlayerCard(
    profile: UserProfile,
    isSelf: Boolean,
    nowMs: Long,
    onManagePoints: () -> Unit,
    onTempBan: () -> Unit,
    onPermBan: () -> Unit,
    onUnban: () -> Unit
) {
    val s = LocalAppStrings.current
    val isBanned = profile.isCurrentlyBanned(nowMs)

    CelestialCard(modifier = Modifier.fillMaxWidth(), highlighted = isBanned) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PlayerAvatar(
                    displayName = profile.displayName,
                    photoUrl = profile.photoUrl,
                    avatarIcon = profile.avatarIcon,
                    avatarPhotoBase64 = profile.avatarPhotoBase64,
                    size = 42.dp,
                    isListeningOnSpotify = profile.spotifyTrackInfo() != null
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.displayName + if (isSelf) s.youSuffix else "",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${profile.allTimePoints} pts • ${profile.lunarPoints} lun. • ${profile.totalCaptures} lunes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = when {
                        profile.banStatus == "PERM" -> s.adminPlayerBannedPerm
                        profile.isCurrentlyBanned(nowMs) -> s.adminPlayerBannedTemp(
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

            OutlinedButton(
                onClick = onManagePoints,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, NebulaCyan.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = NebulaCyan),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_points_${profile.userId}")
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("${s.adminPointsBtn} (${profile.lunarPoints} lun. / ${profile.allTimePoints} pts)", maxLines = 1)
            }

            if (!isSelf) {
                if (isBanned) {
                    Button(
                        onClick = onUnban,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SuccessMint,
                            contentColor = OnLunarGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_unban_${profile.userId}")
                    ) {
                        Text(s.adminUnbanBtn, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onTempBan,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = LunarGold),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_ban_temp_${profile.userId}")
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.adminBanTempBtn, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onPermBan,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCoral),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_ban_perm_${profile.userId}")
                        ) {
                            Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.adminBanPermBtn, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateEventDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Long) -> Unit
) {
    val s = LocalAppStrings.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var bonusText by remember { mutableStateOf("0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.adminEventDialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 80) title = it },
                    label = { Text(s.adminEventTitleLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_event_title_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= 300) description = it },
                    label = { Text(s.adminEventDescLabel) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("admin_event_desc_input")
                )
                OutlinedTextField(
                    value = bonusText,
                    onValueChange = { raw -> bonusText = raw.filter { it.isDigit() }.take(2) },
                    label = { Text(s.adminEventBonusLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_event_bonus_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val bonus = (bonusText.toLongOrNull() ?: 0L).coerceIn(0L, PremsCatalog.MAX_EVENT_BONUS_POINTS)
                    onConfirm(title, description, bonus)
                },
                enabled = title.trim().length >= 2 && description.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = LunarGold, contentColor = OnLunarGold),
                modifier = Modifier.testTag("admin_event_confirm_button")
            ) {
                Text(s.confirm, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

@Composable
private fun ManagePointsDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onConfirmPoints: (lunarDelta: Long, rankingDelta: Long) -> Unit,
    onGiveShopItems: (itemIds: List<String>) -> Unit
) {
    val s = LocalAppStrings.current
    var lunarDelta by remember(profile.userId) { mutableLongStateOf(0L) }
    var rankingDelta by remember(profile.userId) { mutableLongStateOf(0L) }
    var customLunarText by remember(profile.userId) { mutableStateOf("") }
    var customRankingText by remember(profile.userId) { mutableStateOf("") }
    var cosmeticQuery by remember(profile.userId) { mutableStateOf("") }

    val effectiveLunarDelta = customLunarText.toLongOrNull() ?: lunarDelta
    val effectiveRankingDelta = customRankingText.toLongOrNull() ?: rankingDelta
    val previewLunar = (profile.lunarPoints + effectiveLunarDelta).coerceAtLeast(0L)
    val previewRanking = (profile.allTimePoints + effectiveRankingDelta).coerceAtLeast(0L)
    val unownedItems = remember(profile.unlockedShopItems) {
        val ownedSet = profile.unlockedShopItems.toSet()
        PremsCatalog.shopItems.filter { it.id !in ownedSet }
    }
    val matchingItems = remember(unownedItems, cosmeticQuery, s.language) {
        val q = cosmeticQuery.trim()
        val pool = if (q.isBlank()) {
            unownedItems.take(6)
        } else {
            unownedItems.filter { item ->
                s.shopItemTitle(item).contains(q, ignoreCase = true) ||
                    item.cosmeticKey.contains(q, ignoreCase = true)
            }.take(6)
        }
        pool
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.adminPointsDialogTitle(profile.displayName)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = s.adminPointsCurrentLabel(profile.lunarPoints, profile.allTimePoints),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Lunar Points Section
                Text(
                    text = s.adminLunarPointsLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = LunarGold,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(-10L, -1L, 1L, 10L, 60L, 250L).forEach { preset ->
                        val label = if (preset > 0) "+$preset" else "$preset"
                        val selected = customLunarText.isBlank() && lunarDelta == preset
                        FilterChip(
                            selected = selected,
                            onClick = {
                                customLunarText = ""
                                lunarDelta = preset
                            },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (preset >= 0) LunarGold else ErrorCoral,
                                selectedLabelColor = if (preset >= 0) OnLunarGold else Color.White
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = customLunarText,
                    onValueChange = { raw ->
                        val filtered = raw.filterIndexed { i, c -> c.isDigit() || (i == 0 && c == '-') }.take(6)
                        customLunarText = filtered
                    },
                    label = { Text("${s.adminCustomAmountLabel} (${s.adminLunarPointsLabel})") },
                    placeholder = { Text("+15 / -10") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_points_lunar_input")
                )

                // Ranking Points Section
                Text(
                    text = s.adminRankingPointsLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = NebulaCyan,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(-100L, -50L, -10L, 10L, 100L).forEach { preset ->
                        val label = if (preset > 0) "+$preset" else "$preset"
                        val selected = customRankingText.isBlank() && rankingDelta == preset
                        FilterChip(
                            selected = selected,
                            onClick = {
                                customRankingText = ""
                                rankingDelta = preset
                            },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (preset >= 0) NebulaCyan else ErrorCoral,
                                selectedLabelColor = if (preset >= 0) OnLunarGold else Color.White
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = customRankingText,
                    onValueChange = { raw ->
                        val filtered = raw.filterIndexed { i, c -> c.isDigit() || (i == 0 && c == '-') }.take(7)
                        customRankingText = filtered
                    },
                    label = { Text("${s.adminCustomAmountLabel} (${s.adminRankingPointsLabel})") },
                    placeholder = { Text("-25 / +50") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_points_ranking_input")
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = TwilightSurface,
                    border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = s.adminPointsPreviewLabel(previewLunar, previewRanking),
                        style = MaterialTheme.typography.labelMedium,
                        color = LunarGold,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                // Cosmetics Give Section
                if (unownedItems.isNotEmpty()) {
                    Text(
                        text = s.adminGiveCosmeticsTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = SuccessMint,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = { onGiveShopItems(unownedItems.map { it.id }) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SuccessMint,
                            contentColor = OnLunarGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_give_all_shop_button")
                    ) {
                        Text("${s.adminGiveAllShopBtn} (${unownedItems.size})", fontWeight = FontWeight.Bold)
                    }
                    OutlinedTextField(
                        value = cosmeticQuery,
                        onValueChange = { cosmeticQuery = it },
                        label = { Text(s.adminGiveSearchItemLabel) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_give_cosmetic_search_input")
                    )
                    matchingItems.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = s.shopItemTitle(item),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            OutlinedButton(
                                onClick = { onGiveShopItems(listOf(item.id)) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, SuccessMint.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SuccessMint),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("admin_give_item_${item.id}")
                            ) {
                                Text(s.adminGiveItemBtn)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmPoints(effectiveLunarDelta, effectiveRankingDelta) },
                enabled = effectiveLunarDelta != 0L || effectiveRankingDelta != 0L,
                colors = ButtonDefaults.buttonColors(containerColor = LunarGold, contentColor = OnLunarGold),
                modifier = Modifier.testTag("admin_points_confirm_button")
            ) {
                Text(s.adminApplyPointsBtn, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

private fun decodeBase64Thumbnail(base64: String): ImageBitmap? {
    if (base64.isBlank()) return null
    return try {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}
