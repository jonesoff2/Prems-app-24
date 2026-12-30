package com.example

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.signOutUser
import com.example.data.AppBackdrop
import com.example.data.AppTab
import com.example.data.CountryCatalog
import com.example.data.LeaderboardPeriod
import com.example.data.MoonAiVerifier
import com.example.data.PendingSignupProfile
import com.example.data.PremsCatalog
import com.example.data.PremsRepository
import com.example.data.RankedEntry
import com.example.data.SpotifyTrackInfo
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.firebase.configureAppCheck
import com.example.notifications.DailyReminderScheduler
import com.example.spotify.SpotifyService
import com.example.ui.PremsViewModel
import com.example.ui.components.CelestialBackdrop
import com.example.ui.components.PlayerCardSheet
import com.example.ui.components.SpotifyTrackSheet
import com.example.ui.components.WorldMoonMapSheet
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AdminReportsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CameraCaptureScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.ProfileEditSheet
import com.example.ui.screens.SettingsSheet
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.TrophiesScreen
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.LunarGold
import com.example.ui.theme.LunarGoldContainer
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.OnLunarGold
import com.example.ui.theme.PremsTheme
import com.example.ui.theme.TextSecondary
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val _spotifyCallbackUri = MutableStateFlow<Uri?>(null)
    val spotifyCallbackUri: StateFlow<Uri?> = _spotifyCallbackUri.asStateFlow()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)
        captureSpotifyCallback(intent)

        // Ensure notification channel exists cleanly on startup
        DailyReminderScheduler.ensureChannel(this)

        // STEP 2: Enable edge-to-edge display and compose UI
        enableEdgeToEdge()
        setContent {
            PremsTheme {
                PremsRoot(
                    spotifyCallbackUriFlow = spotifyCallbackUri,
                    onConsumeSpotifyCallback = { _spotifyCallbackUri.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureSpotifyCallback(intent)
    }

    private fun captureSpotifyCallback(intent: Intent?) {
        val data = intent?.data ?: return
        if (SpotifyService.isCallbackUri(data)) {
            _spotifyCallbackUri.value = data
            intent.data = null
        }
    }
}

private data class NavItemSpec(
    val tab: AppTab,
    val labelOf: (AppStrings) -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val baseNavItems = listOf(
    NavItemSpec(AppTab.HOME, { it.navHome }, Icons.Rounded.Bedtime, Icons.Outlined.Bedtime, "nav_home"),
    NavItemSpec(AppTab.LEADERBOARD, { it.navLeaderboard }, Icons.Rounded.Leaderboard, Icons.Outlined.Leaderboard, "nav_leaderboard"),
    NavItemSpec(AppTab.SHOP, { it.navShop }, Icons.Rounded.Storefront, Icons.Outlined.Storefront, "nav_shop"),
    NavItemSpec(AppTab.TROPHIES, { it.navTrophies }, Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_trophies")
)

private val adminNavItem = NavItemSpec(
    tab = AppTab.ADMIN,
    labelOf = { it.navAdmin },
    selectedIcon = Icons.Rounded.AdminPanelSettings,
    unselectedIcon = Icons.Outlined.AdminPanelSettings,
    tag = "nav_admin"
)

@Composable
private fun PremsRoot(
    spotifyCallbackUriFlow: StateFlow<Uri?>,
    onConsumeSpotifyCallback: () -> Unit
) {
    val context = LocalContext.current
    val persistedLanguage by DailyReminderScheduler
        .observeLanguage(context)
        .collectAsStateWithLifecycle(initialValue = AppLanguage.FR)

    val persistedSkipAutoWelcome by DailyReminderScheduler
        .observeSkipAutoWelcome(context)
        .collectAsStateWithLifecycle(initialValue = false)

    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser
    var pendingSignupProfile by remember { mutableStateOf<PendingSignupProfile?>(null) }
    var skipAutoWelcomeOnce by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalAppStrings provides stringsFor(persistedLanguage)) {
        if (user == null) {
            AuthScreen(
                onSignupDraftReady = { draft ->
                    pendingSignupProfile = draft
                    skipAutoWelcomeOnce = draft != null
                },
                onAuthSuccess = { /* AuthStateListener updates currentUser reactively */ }
            )
        } else {
            val blockedGoogleNames = remember(user.uid, user.displayName, user.email) {
                listOfNotNull(
                    user.displayName?.trim(),
                    user.email?.substringBefore("@")?.trim()
                ).filter { it.isNotEmpty() }.toSet()
            }
            key(user.uid) {
                PremsAuthenticatedApp(
                    currentUserId = user.uid,
                    initialDisplayName = stringsFor(persistedLanguage).homeDefaultPlayer,
                    initialPhotoUrl = user.photoUrl?.toString(),
                    pendingSignupProfile = pendingSignupProfile,
                    blockedGoogleNames = blockedGoogleNames,
                    skipAutoWelcomePrompt = skipAutoWelcomeOnce || persistedSkipAutoWelcome,
                    onPendingSignupConsumed = { pendingSignupProfile = null },
                    persistedLanguage = persistedLanguage,
                    spotifyCallbackUriFlow = spotifyCallbackUriFlow,
                    onConsumeSpotifyCallback = onConsumeSpotifyCallback
                )
            }
        }
    }
}

@Composable
private fun PremsAuthenticatedApp(
    currentUserId: String,
    initialDisplayName: String,
    initialPhotoUrl: String?,
    pendingSignupProfile: PendingSignupProfile?,
    blockedGoogleNames: Set<String>,
    skipAutoWelcomePrompt: Boolean,
    onPendingSignupConsumed: () -> Unit,
    persistedLanguage: AppLanguage,
    spotifyCallbackUriFlow: StateFlow<Uri?>,
    onConsumeSpotifyCallback: () -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: PremsViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                PremsViewModel(
                    repository = PremsRepository(db),
                    aiVerifier = MoonAiVerifier(),
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName,
                    initialPhotoUrl = initialPhotoUrl,
                    pendingSignupProfile = pendingSignupProfile,
                    blockedGoogleNames = blockedGoogleNames,
                    onPendingSignupConsumed = onPendingSignupConsumed,
                    onReadPersistedSignupDraft = { DailyReminderScheduler.readPendingSignupDraft(app) },
                    onClearPersistedSignupDraft = { DailyReminderScheduler.clearPendingSignupDraft(app) },
                    appContext = app.applicationContext
                )
            }
        }
    )

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val selectedPeriod by viewModel.selectedPeriod.collectAsStateWithLifecycle()
    val selectedMonthKey by viewModel.selectedMonthKey.collectAsStateWithLifecycle()
    val selectedYearKey by viewModel.selectedYearKey.collectAsStateWithLifecycle()
    val isCameraOpen by viewModel.isCameraOpen.collectAsStateWithLifecycle()
    val captureState by viewModel.captureState.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()

    val isAdminState by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isAdmin = (isAdminState as? UiState.Success)?.data == true
    val pendingReportsState by viewModel.pendingReports.collectAsStateWithLifecycle()
    val postedPhotosState by viewModel.postedPhotos.collectAsStateWithLifecycle()
    val gameEventsState by viewModel.gameEvents.collectAsStateWithLifecycle()
    val pendingReportsCount = (pendingReportsState as? UiState.Success)?.data?.size ?: 0
    val visibleNavItems = remember(isAdmin) {
        if (isAdmin) baseNavItems + adminNavItem else baseNavItems
    }

    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val publicProfilesState by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val dayCapturesState by viewModel.dayCaptures.collectAsStateWithLifecycle()
    val allPublicCapturesState by viewModel.allPublicCaptures.collectAsStateWithLifecycle()
    val monthCapturesState by viewModel.monthCaptures.collectAsStateWithLifecycle()
    val yearCapturesState by viewModel.yearCaptures.collectAsStateWithLifecycle()
    val settingsState by viewModel.userSettings.collectAsStateWithLifecycle()

    var showSettingsSheet by remember { mutableStateOf(false) }
    var showProfileEditSheet by remember { mutableStateOf(false) }
    var isFirstTimeWelcomeMode by remember { mutableStateOf(false) }
    var firstTimePromptDismissed by remember(currentUserId) { mutableStateOf(false) }
    var pendingOpenAdminTab by remember(currentUserId) { mutableStateOf(false) }
    var isSpotifyBusy by remember(currentUserId) { mutableStateOf(false) }
    var selectedSpotifyTrack by remember { mutableStateOf<SpotifyTrackInfo?>(null) }
    var selectedPlayerCardProfile by remember { mutableStateOf<UserProfile?>(null) }
    var showWorldMapSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(isAdmin, pendingOpenAdminTab) {
        if (isAdmin && pendingOpenAdminTab) {
            pendingOpenAdminTab = false
            viewModel.selectTab(AppTab.ADMIN)
        }
    }

    LaunchedEffect(isAdminState, selectedTab) {
        if (isAdminState is UiState.Success && !(isAdminState as UiState.Success<Boolean>).data && selectedTab == AppTab.ADMIN) {
            viewModel.selectTab(AppTab.HOME)
        }
    }

    // Periodic clock refresh so expired temporary bans automatically lift live in rankings
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val profileReady by viewModel.profileReady.collectAsStateWithLifecycle()
    val currentProfile = (profileState as? UiState.Success)?.data
    val defaultPlaceholderNames = remember { setOf("Chasseur Lunaire", "Moon Hunter", "Kuunmetsästäjä") }
    val needsChosenPseudo = profileReady && currentProfile != null && (
        currentProfile.displayName.isBlank() ||
            defaultPlaceholderNames.any { it.equals(currentProfile.displayName.trim(), ignoreCase = true) } ||
            (currentProfile.profileEditCount == 0L &&
                blockedGoogleNames.any { it.isNotBlank() && it.equals(currentProfile.displayName.trim(), ignoreCase = true) })
        )
    LaunchedEffect(currentProfile?.userId, currentProfile?.profileEditCount, skipAutoWelcomePrompt, needsChosenPseudo) {
        if (currentProfile != null && currentProfile.hasFreeProfileEdit && !firstTimePromptDismissed && !skipAutoWelcomePrompt && !needsChosenPseudo) {
            isFirstTimeWelcomeMode = true
            showProfileEditSheet = true
        }
    }

    val bannedUserIds = remember(publicProfilesState, nowMs) {
        (publicProfilesState as? UiState.Success)?.data
            ?.filter { it.isCurrentlyBanned(nowMs) }
            ?.map { it.userId }
            ?.toSet()
            .orEmpty()
    }

    val avatarByUid = remember(publicProfilesState) {
        (publicProfilesState as? UiState.Success)?.data
            ?.associate { it.userId to it.avatarIcon }
            .orEmpty()
    }

    val avatarPhotoByUid = remember(publicProfilesState) {
        (publicProfilesState as? UiState.Success)?.data
            ?.associate { it.userId to it.avatarPhotoBase64 }
            .orEmpty()
    }

    val spotifyTrackByUid = remember(publicProfilesState) {
        (publicProfilesState as? UiState.Success)?.data
            ?.mapNotNull { prof -> prof.spotifyTrackInfo()?.let { prof.userId to it } }
            ?.toMap()
            .orEmpty()
    }

    val launchSpotifyConnect: () -> Unit = {
        val activeStrings = stringsFor(viewModel.activeLanguage.value)
        if (!SpotifyService.isConfigured()) {
            viewModel.postBanner(activeStrings.settingsSpotifyConfigMissing)
            if (showSettingsSheet) {
                Toast.makeText(context, activeStrings.settingsSpotifyConfigMissing, Toast.LENGTH_LONG).show()
            }
        } else {
            scope.launch {
                isSpotifyBusy = true
                try {
                    val intentResult = SpotifyService.startAuthorization(context)
                    intentResult.onSuccess { authIntent ->
                        try {
                            context.startActivity(authIntent)
                        } catch (_: Exception) {
                            viewModel.postBanner(activeStrings.settingsSpotifyAuthError)
                            if (showSettingsSheet) {
                                Toast.makeText(context, activeStrings.settingsSpotifyAuthError, Toast.LENGTH_LONG).show()
                            }
                        }
                    }.onFailure {
                        viewModel.postBanner(activeStrings.settingsSpotifyConfigMissing)
                        if (showSettingsSheet) {
                            Toast.makeText(context, activeStrings.settingsSpotifyConfigMissing, Toast.LENGTH_LONG).show()
                        }
                    }
                } finally {
                    isSpotifyBusy = false
                }
            }
        }
    }

    // Complete Spotify OAuth2 PKCE redirect callback inside a non-cancelling collect loop
    LaunchedEffect(Unit) {
        spotifyCallbackUriFlow.collect { uri ->
            if (uri == null) return@collect
            onConsumeSpotifyCallback()
            val activeStrings = stringsFor(viewModel.activeLanguage.value)
            isSpotifyBusy = true
            try {
                val result = SpotifyService.handleCallbackUri(context, uri)
                result.onSuccess { snap ->
                    viewModel.completeSpotifyLink(
                        displayName = snap.spotifyDisplayName,
                        trackName = snap.playback.trackName,
                        artistName = snap.playback.artistName,
                        trackId = snap.playback.trackId,
                        trackUrl = snap.playback.trackUrl,
                        previewUrl = snap.playback.previewUrl
                    )
                    if (showSettingsSheet) {
                        Toast.makeText(context, activeStrings.settingsSpotifyLinkedMsg, Toast.LENGTH_SHORT).show()
                    }
                }.onFailure { err ->
                    val errMsg = err.message ?: activeStrings.settingsSpotifyAuthError
                    viewModel.postBanner(errMsg)
                    if (showSettingsSheet) {
                        Toast.makeText(context, errMsg, Toast.LENGTH_LONG).show()
                    }
                }
            } finally {
                isSpotifyBusy = false
            }
        }
    }

    // Periodically sync live Spotify "Currently Playing" while linked on this device
    LaunchedEffect(currentProfile?.spotifyLinked, currentUserId) {
        if (currentProfile?.spotifyLinked != true) return@LaunchedEffect
        var lastSignature: String? = null
        while (true) {
            if (SpotifyService.hasLocalSession(context)) {
                SpotifyService.refreshPlayback(context).onSuccess { pb ->
                    val sig = "${pb.trackId.orEmpty()}|${pb.trackName.orEmpty()}|${pb.artistName.orEmpty()}|${pb.trackUrl.orEmpty()}"
                    if (sig != lastSignature) {
                        lastSignature = sig
                        viewModel.syncSpotifyPlayback(
                            trackName = pb.trackName,
                            artistName = pb.artistName,
                            trackId = pb.trackId,
                            trackUrl = pb.trackUrl,
                            previewUrl = pb.previewUrl,
                            showToast = false
                        )
                    }
                }
            }
            delay(30_000L)
        }
    }

    var hasNotifPerm by remember {
        mutableStateOf(DailyReminderScheduler.hasNotificationPermission(context))
    }
    var canExactAlarms by remember {
        mutableStateOf(DailyReminderScheduler.canScheduleExactAlarms(context))
    }
    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasNotifPerm = DailyReminderScheduler.hasNotificationPermission(context)
        canExactAlarms = DailyReminderScheduler.canScheduleExactAlarms(context)
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        DailyReminderScheduler.scheduleEventSyncWorker(context)
        DailyReminderScheduler.triggerImmediateEventSync(context)
    }

    LaunchedEffect(currentUserId, needsChosenPseudo, hasNotifPerm) {
        if (!hasNotifPerm && !needsChosenPseudo && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!DailyReminderScheduler.hasPromptedNotificationPermission(context)) {
                DailyReminderScheduler.markNotificationPermissionPrompted(context)
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(currentUserId) {
        DailyReminderScheduler.scheduleEventSyncWorker(context)
    }

    val loadedSettings = (settingsState as? UiState.Success)?.data
    LaunchedEffect(currentUserId, loadedSettings, canExactAlarms) {
        val local = DailyReminderScheduler.readLocalPrefsFull(context)
        val cloud = loadedSettings
        val useLocal = cloud == null || local.pendingCloudSync
        val enabled = if (useLocal) local.enabled else cloud.notificationsEnabled
        val times = if (useLocal) local.reminderTimes else cloud.resolvedReminderTimes()
        if (cloud != null && local.pendingCloudSync) {
            viewModel.syncLocalSettingsToCloud(enabled, times, local.language.code)
        } else if (cloud != null) {
            DailyReminderScheduler.saveLocalPrefs(
                context = context,
                enabled = enabled,
                reminderTimes = times,
                languageCode = cloud.languageCode ?: persistedLanguage.code,
                pendingCloudSync = false
            )
        }
        if (enabled) {
            DailyReminderScheduler.scheduleDailyReminders(context, times)
        } else {
            DailyReminderScheduler.cancelDailyReminder(context)
        }
    }

    val activeEvents = remember(gameEventsState) {
        (gameEventsState as? UiState.Success)?.data
            ?.filter { it.status == "ACTIVE" }
            .orEmpty()
    }

    // Send local notifications when an admin publishes/activates an event OR a pre-registered seasonal event starts
    LaunchedEffect(activeEvents, persistedLanguage, hasNotifPerm) {
        if (hasNotifPerm) {
            DailyReminderScheduler.notifyAdminEvents(context, activeEvents, persistedLanguage)
            DailyReminderScheduler.checkAndNotifySeasonalEvents(context, persistedLanguage)
        }
    }

    LaunchedEffect(persistedLanguage) {
        viewModel.setLanguage(persistedLanguage)
    }

    val cloudLanguageCode = (settingsState as? UiState.Success)?.data?.languageCode
    var syncedCloudOnce by remember(currentUserId) { mutableStateOf(false) }
    LaunchedEffect(cloudLanguageCode) {
        if (!syncedCloudOnce && !cloudLanguageCode.isNullOrBlank()) {
            syncedCloudOnce = true
            val local = DailyReminderScheduler.readLocalPrefsFull(context)
            if (!local.pendingCloudSync) {
                val cloudLang = AppLanguage.fromCode(cloudLanguageCode)
                if (cloudLang != persistedLanguage) {
                    DailyReminderScheduler.saveLanguage(context, cloudLang)
                    viewModel.setLanguage(cloudLang)
                }
            }
        }
    }

    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeBannerMessage()
    }

    val leaderboardState: UiState<List<RankedEntry>> = remember(
        selectedPeriod,
        dayCapturesState,
        monthCapturesState,
        yearCapturesState,
        publicProfilesState,
        s.language,
        nowMs
    ) {
        val activeSource = when (selectedPeriod) {
            LeaderboardPeriod.DAY -> dayCapturesState
            LeaderboardPeriod.MONTH -> monthCapturesState
            LeaderboardPeriod.YEAR -> yearCapturesState
            LeaderboardPeriod.ALL_TIME -> publicProfilesState
        }
        when (activeSource) {
            is UiState.Loading -> UiState.Loading
            is UiState.Error -> UiState.Error(activeSource.message)
            is UiState.Success -> UiState.Success(
                viewModel.buildRankedList(
                    period = selectedPeriod,
                    day = (dayCapturesState as? UiState.Success)?.data.orEmpty(),
                    month = (monthCapturesState as? UiState.Success)?.data.orEmpty(),
                    year = (yearCapturesState as? UiState.Success)?.data.orEmpty(),
                    profiles = (publicProfilesState as? UiState.Success)?.data.orEmpty(),
                    strings = s,
                    nowMs = nowMs
                )
            )
        }
    }

    val liveCurrentDate = remember(nowMs) { java.util.Date(nowMs) }
    val liveCurrentMonthKey = remember(liveCurrentDate) { PremsCatalog.currentMonthKey(liveCurrentDate) }
    val liveCurrentYearKey = remember(liveCurrentDate) { PremsCatalog.currentYearKey(liveCurrentDate) }

    val monthlyArchives = remember(allPublicCapturesState, publicProfilesState, s.language, nowMs) {
        viewModel.buildArchiveSummaries(
            allCaptures = (allPublicCapturesState as? UiState.Success)?.data.orEmpty(),
            profiles = (publicProfilesState as? UiState.Success)?.data.orEmpty(),
            strings = s,
            isYearly = false,
            nowMs = nowMs
        )
    }

    val yearlyArchives = remember(allPublicCapturesState, publicProfilesState, s.language, nowMs) {
        viewModel.buildArchiveSummaries(
            allCaptures = (allPublicCapturesState as? UiState.Success)?.data.orEmpty(),
            profiles = (publicProfilesState as? UiState.Success)?.data.orEmpty(),
            strings = s,
            isYearly = true,
            nowMs = nowMs
        )
    }

    val allTimeLeaderboardState: UiState<List<RankedEntry>> = remember(
        publicProfilesState,
        s.language,
        nowMs
    ) {
        when (val source = publicProfilesState) {
            is UiState.Loading -> UiState.Loading
            is UiState.Error -> UiState.Error(source.message)
            is UiState.Success -> UiState.Success(
                viewModel.buildRankedList(
                    period = LeaderboardPeriod.ALL_TIME,
                    day = emptyList(),
                    month = emptyList(),
                    year = emptyList(),
                    profiles = source.data,
                    strings = s,
                    nowMs = nowMs
                )
            )
        }
    }

    if (isCameraOpen) {
        CameraCaptureScreen(
            captureState = captureState,
            onPhotoCaptured = { bitmap ->
                val country = CountryCatalog.detectCountryCode(context, currentProfile?.countryCode)
                viewModel.onPhotoCaptured(bitmap, country)
            },
            onSubmitReport = { bitmap, verification, penaltyPoints, note ->
                viewModel.submitReportForRejectedPhoto(bitmap, verification, penaltyPoints, note)
            },
            onRetry = { viewModel.retryCamera() },
            onDoneToLeaderboard = {
                viewModel.closeCamera()
                viewModel.selectPeriod(LeaderboardPeriod.DAY)
                viewModel.selectTab(AppTab.LEADERBOARD)
            },
            onClose = { viewModel.closeCamera() }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        CelestialBackdrop(
            backdrop = currentProfile?.resolvedAppBackdrop() ?: AppBackdrop.MIDNIGHT
        ) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MidnightDeep.copy(alpha = 0.96f),
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            visibleNavItems.forEach { item ->
                                val selected = selectedTab == item.tab
                                val label = item.labelOf(s)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        if (item.tab == AppTab.ADMIN && pendingReportsCount > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge {
                                                        Text(
                                                            text = if (pendingReportsCount > 99) "99+" else "$pendingReportsCount"
                                                        )
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = label
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = label
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = LunarGold,
                                        selectedTextColor = LunarGold,
                                        indicatorColor = LunarGoldContainer,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    ),
                                    modifier = Modifier.testTag(item.tag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MidnightDeep.copy(alpha = 0.94f),
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            visibleNavItems.forEach { item ->
                                val selected = selectedTab == item.tab
                                val label = item.labelOf(s)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        if (item.tab == AppTab.ADMIN && pendingReportsCount > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge {
                                                        Text(
                                                            text = if (pendingReportsCount > 99) "99+" else "$pendingReportsCount"
                                                        )
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = label
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = label
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = LunarGold,
                                        selectedTextColor = LunarGold,
                                        indicatorColor = LunarGoldContainer,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    ),
                                    modifier = Modifier.testTag(item.tag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (selectedTab) {
                            AppTab.HOME -> {
                                val localFast = remember(context, loadedSettings) {
                                    DailyReminderScheduler.readLocalPrefsFullFast(context)
                                }
                                val effectiveNotifEnabled = if (loadedSettings == null || localFast?.pendingCloudSync == true) {
                                    localFast?.enabled ?: true
                                } else {
                                    loadedSettings.notificationsEnabled
                                }
                                HomeScreen(
                                    currentUserId = currentUserId,
                                    profileState = profileState,
                                    dayCapturesState = dayCapturesState,
                                    bannedUserIds = bannedUserIds,
                                    avatarByUid = avatarByUid,
                                    avatarPhotoByUid = avatarPhotoByUid,
                                    spotifyTrackByUid = spotifyTrackByUid,
                                    activeEvents = activeEvents,
                                    todayDateKey = viewModel.todayDateKey,
                                    onOpenCamera = { viewModel.openCamera() },
                                    onOpenLeaderboard = { viewModel.selectTab(AppTab.LEADERBOARD) },
                                    onOpenSettings = { showSettingsSheet = true },
                                    onOpenProfileEdit = {
                                        if (currentProfile == null) {
                                            viewModel.retryEnsureProfile()
                                        }
                                        isFirstTimeWelcomeMode = currentProfile?.hasFreeProfileEdit == true
                                        showProfileEditSheet = true
                                    },
                                    onSelectSpotifyTrack = { selectedSpotifyTrack = it },
                                    hasNotifPermission = hasNotifPerm,
                                    canExactAlarms = canExactAlarms,
                                    notificationsEnabled = effectiveNotifEnabled,
                                    onRequestNotifPermission = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            val appSettingsIntent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                            }
                                            context.startActivity(appSettingsIntent)
                                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    },
                                    onRequestExactAlarmPermission = {
                                        DailyReminderScheduler.requestExactAlarmPermission(context)
                                    }
                                )
                            }

                            AppTab.LEADERBOARD -> LeaderboardScreen(
                                selectedPeriod = selectedPeriod,
                                entriesState = leaderboardState,
                                allTimeEntriesState = allTimeLeaderboardState,
                                allProfiles = (publicProfilesState as? UiState.Success)?.data.orEmpty(),
                                dayCaptures = (dayCapturesState as? UiState.Success)?.data.orEmpty(),
                                bannedUserIds = bannedUserIds,
                                todayDateKey = viewModel.todayDateKey,
                                currentMonthKey = liveCurrentMonthKey,
                                currentYearKey = liveCurrentYearKey,
                                selectedMonthKey = selectedMonthKey,
                                selectedYearKey = selectedYearKey,
                                monthlyArchives = monthlyArchives,
                                yearlyArchives = yearlyArchives,
                                onSelectPeriod = { viewModel.selectPeriod(it) },
                                onSelectMonth = { viewModel.selectMonth(it) },
                                onSelectYear = { viewModel.selectYear(it) },
                                onSelectSpotifyTrack = { selectedSpotifyTrack = it },
                                onOpenPlayerCard = { selectedPlayerCardProfile = it },
                                onOpenWorldMap = { showWorldMapSheet = true }
                            )



                            AppTab.SHOP -> ShopScreen(
                                profileState = profileState,
                                onBuyShopItem = { item, onResult -> viewModel.buyShopItem(item, onResult) },
                                onEquipShopCosmetic = { item, onResult -> viewModel.equipShopCosmetic(item, onResult) },
                                onRetryProfile = { viewModel.retryEnsureProfile() }
                            )

                            AppTab.TROPHIES -> TrophiesScreen(
                                profileState = profileState,
                                isAdmin = isAdmin,
                                onOpenSettings = { showSettingsSheet = true },
                                onOpenProfileEdit = {
                                    if (currentProfile == null) {
                                        viewModel.retryEnsureProfile()
                                    }
                                    showProfileEditSheet = true
                                }
                            )

                            AppTab.ADMIN -> if (isAdmin) {
                                AdminReportsScreen(
                                    currentUserId = currentUserId,
                                    reportsState = pendingReportsState,
                                    photosState = postedPhotosState,
                                    eventsState = gameEventsState,
                                    profilesState = publicProfilesState,
                                    onApprove = { report, note -> viewModel.approveReport(report, note) },
                                    onReject = { report, note -> viewModel.rejectReport(report, note) },
                                    onDeletePhoto = { photo -> viewModel.deletePostedPhoto(photo) },
                                    onCreateEvent = { title, desc, bonus -> viewModel.createEvent(title, desc, bonus) },
                                    onToggleEventStatus = { ev -> viewModel.toggleEventStatus(ev) },
                                    onDeleteEvent = { ev -> viewModel.deleteEvent(ev) },
                                    onApplyBan = { uid, status, untilMs, reason ->
                                        viewModel.applyBanToPlayer(uid, status, untilMs, reason)
                                    },
                                    onAdjustPoints = { uid, lunarDelta, rankingDelta ->
                                        viewModel.adjustPlayerPoints(uid, lunarDelta, rankingDelta)
                                    },
                                    onGiveShopItems = { uid, itemIds ->
                                        viewModel.giveShopItemsToPlayer(uid, itemIds)
                                    },
                                    onOpenSettings = { showSettingsSheet = true }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSettingsSheet) {
        SettingsSheet(
            profile = currentProfile,
            settings = (settingsState as? UiState.Success)?.data,
            currentLanguage = persistedLanguage,
            isAdmin = isAdmin,
            pendingReportsCount = pendingReportsCount,
            onLanguageSelected = { lang -> viewModel.setLanguage(lang) },
            onUnlockAdmin = { code, onResult ->
                viewModel.unlockAdminWithCode(code) { ok ->
                    if (ok) {
                        pendingOpenAdminTab = true
                    }
                    onResult(ok)
                }
            },
            onOpenAdminPanel = { viewModel.selectTab(AppTab.ADMIN) },
            onOpenProfileEdit = {
                if (currentProfile == null) {
                    viewModel.retryEnsureProfile()
                }
                isFirstTimeWelcomeMode = currentProfile?.hasFreeProfileEdit == true
                showProfileEditSheet = true
            },
            onRenamePseudo = { newPseudo, onResult ->
                viewModel.saveProfileIdentity(
                    newName = newPseudo,
                    newAvatarIcon = null,
                    newAvatarPhotoBase64 = null,
                    onResult = onResult
                )
            },
            isSpotifyBusy = isSpotifyBusy,
            onConnectSpotify = launchSpotifyConnect,
            onRefreshSpotify = {
                scope.launch {
                    isSpotifyBusy = true
                    try {
                        val res = SpotifyService.refreshPlayback(context)
                        res.onSuccess { pb ->
                            viewModel.syncSpotifyPlayback(
                                trackName = pb.trackName,
                                artistName = pb.artistName,
                                trackId = pb.trackId,
                                trackUrl = pb.trackUrl,
                                previewUrl = pb.previewUrl,
                                showToast = true
                            )
                            Toast.makeText(context, s.settingsSpotifySyncedMsg, Toast.LENGTH_SHORT).show()
                        }.onFailure { err ->
                            val msg = err.message ?: s.settingsSpotifyAuthError
                            viewModel.postBanner(msg)
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        }
                    } finally {
                        isSpotifyBusy = false
                    }
                }
            },
            onDisconnectSpotify = {
                scope.launch {
                    isSpotifyBusy = true
                    SpotifyService.clearSession(context)
                    isSpotifyBusy = false
                    viewModel.disconnectSpotify()
                }
            },
            onSelectSpotifyTrack = { selectedSpotifyTrack = it },
            onAutoSaveSettings = { enabled, reminderTimes, languageCode ->
                viewModel.saveSettingsOnly(enabled, reminderTimes, languageCode) {}
            },
            onSave = { enabled, reminderTimes, languageCode, onDone ->
                viewModel.saveSettingsOnly(enabled, reminderTimes, languageCode, onDone)
            },
            onSignOut = {
                signOutUser(credentialManager, scope)
            },
            onDeleteAccount = { onResult ->
                viewModel.deleteAccount(context, onResult)
            },
            onDismiss = { showSettingsSheet = false }
        )
    }

    if (showWorldMapSheet) {
        WorldMoonMapSheet(
            dayCaptures = (dayCapturesState as? UiState.Success)?.data.orEmpty(),
            bannedUserIds = bannedUserIds,
            onDismiss = { showWorldMapSheet = false }
        )
    }

    selectedPlayerCardProfile?.let { cardProfile ->
        val latestProfile = (publicProfilesState as? UiState.Success)?.data
            ?.firstOrNull { it.userId == cardProfile.userId }
            ?: cardProfile
        PlayerCardSheet(
            profile = latestProfile,
            onSelectSpotifyTrack = { selectedSpotifyTrack = it },
            onDismiss = { selectedPlayerCardProfile = null },
            isAdmin = isAdmin,
            currentUserId = currentUserId,
            onApplyBan = { uid, status, untilMs, reason ->
                viewModel.applyBanToPlayer(uid, status, untilMs, reason)
            }
        )
    }

    selectedSpotifyTrack?.let { trackInfo ->
        SpotifyTrackSheet(
            track = trackInfo,
            onDismiss = { selectedSpotifyTrack = null }
        )
    }

    if (showProfileEditSheet && currentProfile != null) {
        ProfileEditSheet(
            profile = currentProfile,
            isAdmin = isAdmin,
            isFirstTimeWelcome = isFirstTimeWelcomeMode && currentProfile.hasFreeProfileEdit,
            onSave = { newName, newAvatarIcon, newAvatarPhotoBase64, newCardTheme, newCardFrame, newCardBio, newFeaturedTrophyId, newFavTitle, newFavArtist, newFavUrl, newFavPreview, newAppBackdrop, newCountryCode, onResult ->
                viewModel.saveProfileIdentity(
                    newName = newName,
                    newAvatarIcon = newAvatarIcon,
                    newAvatarPhotoBase64 = newAvatarPhotoBase64,
                    newCardTheme = newCardTheme,
                    newCardFrame = newCardFrame,
                    newCardBio = newCardBio,
                    newFeaturedTrophyId = newFeaturedTrophyId,
                    newFavoriteTrackTitle = newFavTitle,
                    newFavoriteTrackArtist = newFavArtist,
                    newFavoriteTrackUrl = newFavUrl,
                    newFavoriteTrackPreviewUrl = newFavPreview,
                    newAppBackdrop = newAppBackdrop,
                    newCountryCode = newCountryCode,
                    onResult = onResult
                )
            },
            onDismiss = {
                firstTimePromptDismissed = true
                isFirstTimeWelcomeMode = false
                showProfileEditSheet = false
            }
        )
    }

    if (needsChosenPseudo) {
        var pseudoInput by remember(currentUserId) { mutableStateOf("") }
        var isSavingPseudo by remember(currentUserId) { mutableStateOf(false) }
        var pseudoError by remember(currentUserId) { mutableStateOf<String?>(null) }
        val pseudoTitle = when (s.language) {
            AppLanguage.FR -> "Choisissez votre pseudo"
            AppLanguage.EN -> "Choose your username"
            AppLanguage.FI -> "Valitse nimimerkkisi"
        }
        val pseudoHint = when (s.language) {
            AppLanguage.FR -> "Votre nom Google n'est jamais affiché. Choisissez votre pseudo (14 caractères max)."
            AppLanguage.EN -> "Your Google name is never shown. Pick your username (14 characters max)."
            AppLanguage.FI -> "Google-nimeäsi ei näytetä koskaan. Valitse nimimerkki (enintään 14 merkkiä)."
        }
        AlertDialog(
            onDismissRequest = { /* Mandatory so Google name is never kept */ },
            title = { Text(pseudoTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(pseudoHint)
                    OutlinedTextField(
                        value = pseudoInput,
                        onValueChange = {
                            if (it.length <= PremsCatalog.MAX_PSEUDO_LENGTH) {
                                pseudoInput = it
                                pseudoError = null
                            }
                        },
                        singleLine = true,
                        label = { Text("${s.settingsDisplayName} (14 max)") },
                        supportingText = { Text("${pseudoInput.length} / ${PremsCatalog.MAX_PSEUDO_LENGTH}") },
                        enabled = !isSavingPseudo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mandatory_pseudo_input")
                    )
                    if (pseudoError != null) {
                        Text(text = pseudoError.orEmpty(), color = ErrorCoral)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = pseudoInput.trim().take(PremsCatalog.MAX_PSEUDO_LENGTH)
                        if (trimmed.isEmpty()) return@Button
                        isSavingPseudo = true
                        pseudoError = null
                        viewModel.saveProfileIdentity(
                            newName = trimmed,
                            newAvatarIcon = null,
                            newAvatarPhotoBase64 = null
                        ) { ok, err ->
                            isSavingPseudo = false
                            if (!ok) {
                                pseudoError = err
                            }
                        }
                    },
                    enabled = !isSavingPseudo && pseudoInput.trim().isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = LunarGold, contentColor = OnLunarGold),
                    modifier = Modifier.testTag("mandatory_pseudo_confirm")
                ) {
                    if (isSavingPseudo) {
                        CircularProgressIndicator(
                            color = OnLunarGold,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Text(s.profileSaveFreeBtn)
                    }
                }
            }
        )
    }
}
