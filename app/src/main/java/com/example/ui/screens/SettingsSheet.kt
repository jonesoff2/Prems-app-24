package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.data.PremsCatalog
import com.example.data.SpotifyTrackInfo
import com.example.data.UserProfile
import com.example.data.UserSettings
import com.example.notifications.DailyReminderScheduler
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.SpotifyNowPlayingChip
import com.example.ui.components.StatusPill
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.LunarGold
import com.example.ui.theme.NebulaCyan
import com.example.ui.theme.OnLunarGold
import com.example.ui.theme.SpotifyGreen
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.TwilightOutlineSubtle
import com.example.ui.theme.TwilightSurface
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    profile: UserProfile?,
    settings: UserSettings?,
    currentLanguage: AppLanguage,
    isAdmin: Boolean,
    pendingReportsCount: Int,
    onLanguageSelected: (AppLanguage) -> Unit,
    onUnlockAdmin: (String, (Boolean) -> Unit) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenProfileEdit: () -> Unit,
    onRenamePseudo: (String, (Boolean, String?) -> Unit) -> Unit = { _, cb -> cb(false, null) },
    isSpotifyBusy: Boolean = false,
    onConnectSpotify: () -> Unit,
    onRefreshSpotify: () -> Unit,
    onDisconnectSpotify: () -> Unit,
    onSelectSpotifyTrack: (SpotifyTrackInfo) -> Unit,
    onAutoSaveSettings: (enabled: Boolean, reminderTimes: List<Pair<Int, Int>>, languageCode: String) -> Unit = { _, _, _ -> },
    onSave: (enabled: Boolean, reminderTimes: List<Pair<Int, Int>>, languageCode: String, onDone: () -> Unit) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: (onResult: (Boolean, String?) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val initialLocal = remember(context) { DailyReminderScheduler.readLocalPrefsFullFast(context) }
    val preferLocalAtOpen = settings == null || (initialLocal?.pendingCloudSync == true)

    var selectedLanguage by remember(currentLanguage) {
        mutableStateOf(currentLanguage)
    }
    var notifEnabled by remember {
        mutableStateOf(
            if (preferLocalAtOpen) {
                initialLocal?.enabled ?: true
            } else {
                settings?.notificationsEnabled ?: initialLocal?.enabled ?: true
            }
        )
    }
    var reminderTimes by remember {
        mutableStateOf(
            if (preferLocalAtOpen) {
                initialLocal?.reminderTimes ?: listOf(21 to 0)
            } else {
                settings?.resolvedReminderTimes() ?: initialLocal?.reminderTimes ?: listOf(21 to 0)
            }
        )
    }
    LaunchedEffect(
        settings?.notificationsEnabled,
        settings?.reminderHour,
        settings?.reminderMinute,
        settings?.reminderTimes
    ) {
        val local = DailyReminderScheduler.readLocalPrefsFull(context)
        if (settings == null || local.pendingCloudSync) {
            if (local.hasStoredPrefs) {
                notifEnabled = local.enabled
                reminderTimes = local.reminderTimes
            }
        } else {
            notifEnabled = settings.notificationsEnabled
            reminderTimes = settings.resolvedReminderTimes()
        }
    }

    fun persistRemindersImmediately(
        nextEnabled: Boolean = notifEnabled,
        nextTimes: List<Pair<Int, Int>> = reminderTimes,
        nextLang: AppLanguage = selectedLanguage
    ) {
        val normalized = UserSettings.normalizeReminderTimes(nextTimes)
        DailyReminderScheduler.saveLocalPrefsSync(
            context = context,
            enabled = nextEnabled,
            reminderTimes = normalized,
            languageCode = nextLang.code,
            pendingCloudSync = true
        )
        if (nextEnabled) {
            DailyReminderScheduler.scheduleDailyReminders(context, normalized)
        } else {
            DailyReminderScheduler.cancelDailyReminder(context)
        }
        onAutoSaveSettings(nextEnabled, normalized, nextLang.code)
    }
    var editingReminderIndex by remember { mutableStateOf<Int?>(null) }
    var adminCode by remember { mutableStateOf("") }
    var showAdminCode by remember { mutableStateOf(false) }
    var isUnlockingAdmin by remember { mutableStateOf(false) }
    var adminError by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var isDeletingAccount by remember { mutableStateOf(false) }
    var deleteAccountError by remember { mutableStateOf<String?>(null) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameInput by remember(profile?.displayName) { mutableStateOf(profile?.displayName.orEmpty().take(PremsCatalog.MAX_PSEUDO_LENGTH)) }
    var isRenaming by remember { mutableStateOf(false) }
    var renameError by remember { mutableStateOf<String?>(null) }

    var hasNotifPerm by remember {
        mutableStateOf(DailyReminderScheduler.hasNotificationPermission(context))
    }
    var canExactAlarms by remember {
        mutableStateOf(DailyReminderScheduler.canScheduleExactAlarms(context))
    }
    var notifDiagnostics by remember {
        mutableStateOf(DailyReminderScheduler.readDiagnostics(context, reminderTimes, notifEnabled))
    }
    var showExactAlarmPrompt by remember { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasNotifPerm = DailyReminderScheduler.hasNotificationPermission(context)
        canExactAlarms = DailyReminderScheduler.canScheduleExactAlarms(context)
        notifDiagnostics = DailyReminderScheduler.readDiagnostics(context, reminderTimes, notifEnabled)
    }
    LaunchedEffect(notifEnabled, reminderTimes, hasNotifPerm, canExactAlarms) {
        notifDiagnostics = DailyReminderScheduler.readDiagnostics(context, reminderTimes, notifEnabled)
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
        if (granted) {
            DailyReminderScheduler.showMoonNotification(context, selectedLanguage)
            scope.launch {
                DailyReminderScheduler.syncAndNotifyEventsFromFirestore(context)
            }
        } else {
            Toast.makeText(context, s.settingsNotifPermNeeded, Toast.LENGTH_LONG).show()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TwilightSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = s.settingsTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Language Selector (FR / EN / FI)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        tint = LunarGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = s.settingsLanguageTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, TwilightOutlineSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            val active = selectedLanguage == lang
                            Surface(
                                onClick = {
                                    selectedLanguage = lang
                                    onLanguageSelected(lang)
                                    persistRemindersImmediately(nextLang = lang)
                                    scope.launch {
                                        DailyReminderScheduler.saveLanguage(context, lang)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) LunarGold else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("settings_lang_${lang.code}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = lang.nativeLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) OnLunarGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Profile Identity Card (opens paid/free ProfileEditSheet)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PlayerAvatar(
                            displayName = profile?.displayName ?: s.homeDefaultPlayer,
                            photoUrl = profile?.photoUrl,
                            avatarIcon = profile?.avatarIcon,
                            avatarPhotoBase64 = profile?.avatarPhotoBase64,
                            size = 50.dp,
                            borderColor = LunarGold,
                            isListeningOnSpotify = profile?.spotifyTrackInfo() != null
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = profile?.displayName?.ifBlank { s.homeDefaultPlayer } ?: s.homeDefaultPlayer,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            StatusPill(
                                text = s.lunarPointsBalance(profile?.lunarPoints ?: 0L),
                                accent = LunarGold
                            )
                        }
                    }
                    profile?.favoriteTrackInfo()?.let { favTrack ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = LunarGold.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.4f)),
                            onClick = { onSelectSpotifyTrack(favTrack) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_favorite_track_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = s.playerCardFavMusicTitle,
                                    tint = LunarGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = favTrack.displayLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            renameInput = profile?.displayName.orEmpty().take(PremsCatalog.MAX_PSEUDO_LENGTH)
                            renameError = null
                            showRenameDialog = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = LunarGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_edit_profile_button")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("${s.settingsDisplayName} (${s.profileFreeBadge})", maxLines = 1)
                    }
                    TextButton(
                        onClick = {
                            onDismiss()
                            onOpenProfileEdit()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_open_locker_button")
                    ) {
                        Text(
                            text = when (s.language) {
                                AppLanguage.FR -> "Ouvrir le Casier"
                                AppLanguage.EN -> "Open Locker"
                                AppLanguage.FI -> "Avaa kaappi"
                            },
                            color = NebulaCyan
                        )
                    }
                }
            }

            if (showRenameDialog) {
                AlertDialog(
                    onDismissRequest = { if (!isRenaming) showRenameDialog = false },
                    title = { Text(s.settingsDisplayName) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = renameInput,
                                onValueChange = {
                                    if (it.length <= PremsCatalog.MAX_PSEUDO_LENGTH) {
                                        renameInput = it
                                        renameError = null
                                    }
                                },
                                singleLine = true,
                                label = { Text("${s.settingsDisplayName} (14 max)") },
                                supportingText = { Text("${renameInput.length} / ${PremsCatalog.MAX_PSEUDO_LENGTH}") },
                                enabled = !isRenaming,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_rename_input")
                            )
                            if (renameError != null) {
                                Text(
                                    text = renameError.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ErrorCoral
                                )
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val trimmed = renameInput.trim().take(PremsCatalog.MAX_PSEUDO_LENGTH)
                                if (trimmed.isEmpty()) return@Button
                                isRenaming = true
                                renameError = null
                                onRenamePseudo(trimmed) { ok, err ->
                                    isRenaming = false
                                    if (ok) {
                                        showRenameDialog = false
                                    } else {
                                        renameError = err
                                    }
                                }
                            },
                            enabled = !isRenaming && renameInput.trim().isNotEmpty() && renameInput.trim() != profile?.displayName,
                            colors = ButtonDefaults.buttonColors(containerColor = LunarGold, contentColor = OnLunarGold),
                            modifier = Modifier.testTag("settings_rename_confirm_button")
                        ) {
                            if (isRenaming) {
                                CircularProgressIndicator(color = OnLunarGold, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                            } else {
                                Text(s.profileSaveFreeBtn)
                            }
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showRenameDialog = false },
                            enabled = !isRenaming
                        ) {
                            Text(s.cancel)
                        }
                    }
                )
            }

            // Spotify Now Playing Integration Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, SpotifyGreen.copy(alpha = if (profile?.spotifyLinked == true) 0.55f else 0.35f)),
                modifier = Modifier.fillMaxWidth()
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = "Spotify",
                                tint = SpotifyGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = s.settingsSpotifyTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        StatusPill(
                            text = if (profile?.spotifyBonusClaimed == true) {
                                s.settingsSpotifyBonusClaimedBadge
                            } else {
                                s.settingsSpotifyBonusBadge
                            },
                            accent = if (profile?.spotifyBonusClaimed == true) SuccessMint else SpotifyGreen
                        )
                    }

                    if (profile?.spotifyLinked == true) {
                        Text(
                            text = s.settingsSpotifyConnectedAs(
                                profile.spotifyDisplayName?.ifBlank { "Spotify" } ?: "Spotify"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = SuccessMint,
                            fontWeight = FontWeight.SemiBold
                        )
                        val trackInfo = profile.spotifyTrackInfo()
                        if (trackInfo != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = s.settingsSpotifyListeningLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                SpotifyNowPlayingChip(
                                    trackText = trackInfo.displayLabel,
                                    trackUrl = trackInfo.trackUrl,
                                    onClick = { onSelectSpotifyTrack(trackInfo) }
                                )
                            }
                        } else {
                            Text(
                                text = s.settingsSpotifyNothingPlaying,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onRefreshSpotify,
                                enabled = !isSpotifyBusy,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SpotifyGreen.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SpotifyGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("settings_spotify_refresh_button")
                            ) {
                                if (isSpotifyBusy) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = SpotifyGreen,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(s.settingsSpotifyRefreshBtn, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onDisconnectSpotify,
                                enabled = !isSpotifyBusy,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCoral),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("settings_spotify_disconnect_button")
                            ) {
                                Icon(Icons.Rounded.LinkOff, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.settingsSpotifyDisconnectBtn, maxLines = 1)
                            }
                        }
                    } else {
                        Text(
                            text = s.settingsSpotifySubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val isSpotifyConfigured = remember { com.example.spotify.SpotifyService.isConfigured() }
                        if (!isSpotifyConfigured) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ErrorCoral.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = s.settingsSpotifyConfigMissing,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ErrorCoral,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        Button(
                            onClick = onConnectSpotify,
                            enabled = !isSpotifyBusy,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SpotifyGreen,
                                contentColor = Color.Black
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_spotify_connect_button")
                        ) {
                            if (isSpotifyBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.Black,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Rounded.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(s.settingsSpotifyConnectBtn, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }

            HorizontalDivider(color = TwilightOutlineSubtle)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = s.settingsNotifTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = s.settingsNotifDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = notifEnabled,
                    onCheckedChange = { checked ->
                        notifEnabled = checked
                        persistRemindersImmediately(nextEnabled = checked)
                        if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (!granted) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else if (!canExactAlarms) {
                                showExactAlarmPrompt = true
                            }
                        } else if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !canExactAlarms) {
                            showExactAlarmPrompt = true
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OnLunarGold,
                        checkedTrackColor = LunarGold
                    ),
                    modifier = Modifier.testTag("settings_notif_switch")
                )
            }

            if (notifEnabled) {
                if (!hasNotifPerm) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ErrorCoral.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = s.settingsNotifDisabledWarningDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        }
                                        context.startActivity(intent)
                                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                },
                                modifier = Modifier.testTag("settings_grant_notif_button")
                            ) {
                                Text(s.settingsNotifGrantBtn, color = LunarGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !canExactAlarms) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = LunarGold.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = s.settingsExactAlarmWarningDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { DailyReminderScheduler.requestExactAlarmPermission(context) },
                                modifier = Modifier.testTag("settings_grant_exact_alarm_button")
                            ) {
                                Text(s.settingsExactAlarmGrantBtn, color = LunarGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, TwilightOutlineSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = s.settingsTimeLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = s.settingsReminderCountLabel(reminderTimes.size),
                                style = MaterialTheme.typography.labelMedium,
                                color = LunarGold,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        reminderTimes.forEachIndexed { idx, (rHour, rMinute) ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = TwilightSurface,
                                border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.28f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Surface(
                                        onClick = { editingReminderIndex = idx },
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color.Transparent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("settings_reminder_time_$idx")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Schedule,
                                                contentDescription = null,
                                                tint = LunarGold,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = UserSettings.formatReminderTime(rHour, rMinute),
                                                style = MaterialTheme.typography.titleLarge,
                                                color = LunarGold,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = s.settingsPickTimeTitle,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = {
                                            if (reminderTimes.size > 1) {
                                                val updated = reminderTimes.filterIndexed { index, _ -> index != idx }
                                                reminderTimes = updated
                                                persistRemindersImmediately(nextTimes = updated)
                                            }
                                        },
                                        enabled = reminderTimes.size > 1,
                                        modifier = Modifier.testTag("settings_reminder_delete_$idx")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = s.adminDeletePhotoBtn,
                                            tint = if (reminderTimes.size > 1) ErrorCoral else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                if (reminderTimes.size >= UserSettings.MAX_REMINDERS) {
                                    Toast.makeText(context, s.settingsReminderLimitMsg, Toast.LENGTH_SHORT).show()
                                } else {
                                    editingReminderIndex = -1
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = LunarGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_add_reminder_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(s.settingsAddReminderBtn, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED
                        if (!granted) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            return@OutlinedButton
                        }
                    }
                    val posted = DailyReminderScheduler.showMoonNotification(context, selectedLanguage)
                    if (posted) {
                        scope.launch {
                            DailyReminderScheduler.syncAndNotifyEventsFromFirestore(context)
                        }
                    }
                    notifDiagnostics = DailyReminderScheduler.readDiagnostics(context, reminderTimes, notifEnabled)
                    Toast.makeText(
                        context,
                        if (posted) s.settingsNotifSent else s.settingsNotifPermNeeded,
                        Toast.LENGTH_SHORT
                    ).show()
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, NebulaCyan.copy(alpha = 0.55f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = NebulaCyan),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_test_notif_button")
            ) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(s.settingsTestNotif)
            }

            OutlinedButton(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED
                        if (!granted) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            return@OutlinedButton
                        }
                    }
                    val mode = DailyReminderScheduler.scheduleTestReminderInSeconds(
                        context = context,
                        delaySeconds = 10,
                        language = selectedLanguage
                    )
                    notifDiagnostics = DailyReminderScheduler.readDiagnostics(context, reminderTimes, notifEnabled)
                    Toast.makeText(
                        context,
                        s.settingsTestBgNotifScheduledToast(mode),
                        Toast.LENGTH_LONG
                    ).show()
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.55f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = LunarGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_test_bg_notif_button")
            ) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(s.settingsTestBgNotifBtn)
            }

            // Live background notification diagnostics
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, TwilightOutlineSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_notif_diagnostics_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = s.settingsNotifDiagTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    val diagTimeFmt = remember { java.text.SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

                    @Composable
                    fun diagRow(
                        label: String,
                        ok: Boolean,
                        tag: String,
                        onFix: () -> Unit
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            if (ok) {
                                Text(
                                    text = s.settingsNotifDiagOk,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SuccessMint,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                TextButton(
                                    onClick = onFix,
                                    modifier = Modifier.testTag(tag)
                                ) {
                                    Text(
                                        text = s.settingsNotifDiagFix,
                                        color = ErrorCoral,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    diagRow(
                        label = s.settingsNotifDiagNotifPerm,
                        ok = notifDiagnostics.systemNotifAllowed,
                        tag = "diag_fix_notif_perm",
                        onFix = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                context.startActivity(
                                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                    }
                                )
                            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    )
                    diagRow(
                        label = s.settingsNotifDiagDailyChannel,
                        ok = notifDiagnostics.dailyChannelActive && notifDiagnostics.dailyChannelHeadsUp,
                        tag = "diag_fix_daily_channel",
                        onFix = { DailyReminderScheduler.openChannelSettings(context, DailyReminderScheduler.CHANNEL_ID) }
                    )
                    diagRow(
                        label = s.settingsNotifDiagEventsChannel,
                        ok = notifDiagnostics.eventsChannelActive,
                        tag = "diag_fix_events_channel",
                        onFix = { DailyReminderScheduler.openChannelSettings(context, DailyReminderScheduler.CHANNEL_EVENTS) }
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        diagRow(
                            label = s.settingsNotifDiagExactAlarms,
                            ok = notifDiagnostics.exactAlarmsAllowed,
                            tag = "diag_fix_exact_alarms",
                            onFix = { DailyReminderScheduler.requestExactAlarmPermission(context) }
                        )
                    }
                    diagRow(
                        label = s.settingsNotifDiagBattery,
                        ok = notifDiagnostics.ignoringBatteryOptimizations,
                        tag = "diag_fix_battery",
                        onFix = { DailyReminderScheduler.openBatteryOptimizationSettings(context) }
                    )

                    notifDiagnostics.nextTriggerAtMs?.let { nextMs ->
                        Text(
                            text = s.settingsNotifDiagNextLabel(
                                diagTimeFmt.format(java.util.Date(nextMs)),
                                notifDiagnostics.scheduleMode
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = LunarGold
                        )
                    }
                    notifDiagnostics.lastTriggerAtMs?.let { lastMs ->
                        Text(
                            text = s.settingsNotifDiagLastLabel(
                                diagTimeFmt.format(java.util.Date(lastMs)),
                                notifDiagnostics.lastTriggerSource.orEmpty()
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = SuccessMint
                        )
                    }
                    Text(
                        text = s.settingsNotifDiagForceStopNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                    )
                }
            }

            HorizontalDivider(color = TwilightOutlineSubtle)

            // Admin Code / Review Queue Section
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = if (isAdmin) SuccessMint else LunarGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = s.settingsAdminSection,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (isAdmin) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SuccessMint.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, SuccessMint.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = s.settingsAdminActive,
                                style = MaterialTheme.typography.bodySmall,
                                color = SuccessMint
                            )
                            Button(
                                onClick = {
                                    onDismiss()
                                    onOpenAdminPanel()
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SuccessMint,
                                    contentColor = OnLunarGold
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("settings_open_admin_panel_button")
                            ) {
                                Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (pendingReportsCount > 0) {
                                        "${s.settingsAdminOpenPanelBtn} ($pendingReportsCount)"
                                    } else {
                                        s.settingsAdminOpenPanelBtn
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = adminCode,
                            onValueChange = {
                                adminCode = it
                                adminError = null
                            },
                            label = { Text(s.settingsAdminCodeLabel) },
                            singleLine = true,
                            visualTransformation = if (showAdminCode) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showAdminCode = !showAdminCode }) {
                                    Icon(
                                        imageVector = if (showAdminCode) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = s.settingsAdminCodeLabel
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_admin_code_input")
                        )
                        Button(
                            onClick = {
                                isUnlockingAdmin = true
                                adminError = null
                                onUnlockAdmin(adminCode) { ok ->
                                    isUnlockingAdmin = false
                                    if (ok) {
                                        adminCode = ""
                                        onDismiss()
                                    } else {
                                        adminError = s.settingsAdminWrongCode
                                    }
                                }
                            },
                            enabled = adminCode.isNotBlank() && !isUnlockingAdmin,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LunarGold,
                                contentColor = OnLunarGold
                            ),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("settings_admin_unlock_button")
                        ) {
                            if (isUnlockingAdmin) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = OnLunarGold,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    if (adminError != null) {
                        Text(
                            text = adminError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorCoral
                        )
                    }
                }
            }

            HorizontalDivider(color = TwilightOutlineSubtle)

            Button(
                onClick = {
                    val normalizedTimes = UserSettings.normalizeReminderTimes(reminderTimes)
                    isSaving = true
                    DailyReminderScheduler.saveLocalPrefsSync(
                        context = context,
                        enabled = notifEnabled,
                        reminderTimes = normalizedTimes,
                        languageCode = selectedLanguage.code,
                        pendingCloudSync = true
                    )
                    if (notifEnabled) {
                        DailyReminderScheduler.scheduleDailyReminders(context, normalizedTimes)
                        val nowMs = System.currentTimeMillis()
                        val nextSlot = normalizedTimes.minBy { (h, m) ->
                            DailyReminderScheduler.nextReminderTriggerTimeMillis(h, m, nowMs)
                        }
                        val nextTriggerMs = DailyReminderScheduler.nextReminderTriggerTimeMillis(
                            nextSlot.first,
                            nextSlot.second,
                            nowMs
                        )
                        val nowCal = java.util.Calendar.getInstance().apply { timeInMillis = nowMs }
                        val nextCal = java.util.Calendar.getInstance().apply { timeInMillis = nextTriggerMs }
                        val isTomorrow = nowCal.get(java.util.Calendar.DAY_OF_YEAR) != nextCal.get(java.util.Calendar.DAY_OF_YEAR) ||
                            nowCal.get(java.util.Calendar.YEAR) != nextCal.get(java.util.Calendar.YEAR)
                        val formattedTime = UserSettings.formatReminderTime(nextSlot.first, nextSlot.second)
                        Toast.makeText(
                            context,
                            s.settingsReminderScheduledToast(formattedTime, isTomorrow),
                            Toast.LENGTH_SHORT
                        ).show()
                        if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    } else {
                        DailyReminderScheduler.cancelDailyReminder(context)
                    }
                    onSave(
                        notifEnabled,
                        normalizedTimes,
                        selectedLanguage.code
                    ) {
                        isSaving = false
                        onDismiss()
                    }
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LunarGold,
                    contentColor = OnLunarGold
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("settings_save_button")
            ) {
                Text(s.settingsSave, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onSignOut()
                },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCoral),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_sign_out_button")
            ) {
                Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(s.settingsSignOut)
            }

            OutlinedButton(
                onClick = {
                    deleteAccountError = null
                    showDeleteConfirm = true
                },
                enabled = !isDeletingAccount,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.75f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = ErrorCoral.copy(alpha = 0.10f),
                    contentColor = ErrorCoral
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_delete_account_button")
            ) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(s.settingsDeleteAccountBtn, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { if (!isDeletingAccount) showDeleteConfirm = false },
            containerColor = TwilightSurface,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.DeleteForever,
                    contentDescription = null,
                    tint = ErrorCoral
                )
            },
            title = {
                Text(
                    text = s.settingsDeleteAccountTitle,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = s.settingsDeleteAccountBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!deleteAccountError.isNullOrBlank()) {
                        Text(
                            text = deleteAccountError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorCoral
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        isDeletingAccount = true
                        deleteAccountError = null
                        onDeleteAccount { ok, err ->
                            isDeletingAccount = false
                            if (ok) {
                                showDeleteConfirm = false
                                onDismiss()
                            } else {
                                deleteAccountError = err ?: s.settingsDeleteAccountReauthMsg
                            }
                        }
                    },
                    enabled = !isDeletingAccount,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ErrorCoral,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("delete_account_confirm_button")
                ) {
                    if (isDeletingAccount) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Text(s.settingsDeleteAccountConfirmBtn, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirm = false },
                    enabled = !isDeletingAccount,
                    modifier = Modifier.testTag("delete_account_cancel_button")
                ) {
                    Text(s.cancel)
                }
            }
        )
    }

    editingReminderIndex?.let { editIdx ->
        val initialTime = if (editIdx in reminderTimes.indices) {
            reminderTimes[editIdx]
        } else {
            val last = reminderTimes.lastOrNull() ?: (21 to 0)
            ((last.first + 1) % 24) to last.second
        }
        val timePickerState = rememberTimePickerState(
            initialHour = initialTime.first,
            initialMinute = initialTime.second,
            is24Hour = true
        )
        var useKeyboardInput by remember(editIdx) { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { editingReminderIndex = null },
            containerColor = TwilightSurface,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = s.settingsPickTimeTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = { useKeyboardInput = !useKeyboardInput },
                        modifier = Modifier.testTag("settings_time_picker_mode_toggle")
                    ) {
                        Icon(
                            imageVector = if (useKeyboardInput) Icons.Rounded.Schedule else Icons.Rounded.Keyboard,
                            contentDescription = s.settingsPickTimeTitle,
                            tint = LunarGold
                        )
                    }
                }
            },
            text = {
                val pickerColors = TimePickerDefaults.colors(
                    clockDialColor = MaterialTheme.colorScheme.surface,
                    selectorColor = LunarGold,
                    periodSelectorBorderColor = TwilightOutlineSubtle,
                    timeSelectorSelectedContainerColor = LunarGold.copy(alpha = 0.22f),
                    timeSelectorUnselectedContainerColor = MaterialTheme.colorScheme.surface,
                    timeSelectorSelectedContentColor = LunarGold,
                    timeSelectorUnselectedContentColor = MaterialTheme.colorScheme.onSurface
                )
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (useKeyboardInput) {
                        TimeInput(
                            state = timePickerState,
                            colors = pickerColors
                        )
                    } else {
                        TimePicker(
                            state = timePickerState,
                            colors = pickerColors
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val picked = timePickerState.hour to timePickerState.minute
                        val isDuplicate = reminderTimes.indices.any { idx ->
                            idx != editIdx && reminderTimes[idx] == picked
                        }
                        if (isDuplicate) {
                            Toast.makeText(context, s.settingsReminderDuplicateMsg, Toast.LENGTH_SHORT).show()
                        } else {
                            val updated = if (editIdx == -1) {
                                reminderTimes + picked
                            } else {
                                reminderTimes.mapIndexed { idx, item -> if (idx == editIdx) picked else item }
                            }
                            val normalizedUpdated = UserSettings.normalizeReminderTimes(updated)
                            reminderTimes = normalizedUpdated
                            persistRemindersImmediately(nextTimes = normalizedUpdated)
                            if (notifEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !canExactAlarms) {
                                showExactAlarmPrompt = true
                            }
                        }
                        editingReminderIndex = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LunarGold,
                        contentColor = OnLunarGold
                    ),
                    modifier = Modifier.testTag("settings_time_picker_confirm")
                ) {
                    Text(s.confirm, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { editingReminderIndex = null },
                    modifier = Modifier.testTag("settings_time_picker_cancel")
                ) {
                    Text(s.cancel)
                }
            }
        )
    }

    if (showExactAlarmPrompt && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !canExactAlarms) {
        AlertDialog(
            onDismissRequest = { showExactAlarmPrompt = false },
            containerColor = TwilightSurface,
            title = {
                Text(
                    text = s.settingsNotifTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = s.settingsExactAlarmWarningDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExactAlarmPrompt = false
                        DailyReminderScheduler.requestExactAlarmPermission(context)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LunarGold,
                        contentColor = OnLunarGold
                    ),
                    modifier = Modifier.testTag("settings_exact_alarm_dialog_confirm")
                ) {
                    Text(s.settingsExactAlarmGrantBtn, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showExactAlarmPrompt = false },
                    modifier = Modifier.testTag("settings_exact_alarm_dialog_cancel")
                ) {
                    Text(s.cancel)
                }
            }
        )
    }
}
