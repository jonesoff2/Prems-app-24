package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppTab
import com.example.data.CapturePhoto
import com.example.data.CaptureRewardSummary
import com.example.data.GameEvent
import com.example.data.LeaderboardPeriod
import com.example.data.MoonAiVerifier
import com.example.data.MoonCapture
import com.example.data.MoonReport
import com.example.data.MoonVerificationResult
import com.example.data.PendingSignupProfile
import com.example.data.PeriodArchiveSummary
import com.example.data.PremsCatalog
import com.example.data.PremsRepository
import com.example.data.RankedEntry
import com.example.data.ShopItemDefinition
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.UserSettings
import com.example.notifications.DailyReminderScheduler
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.stringsFor
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

sealed interface CaptureFlowState {
    data object Idle : CaptureFlowState
    data class Preview(val bitmap: Bitmap) : CaptureFlowState
    data class Verifying(val bitmap: Bitmap) : CaptureFlowState
    data class Accepted(val bitmap: Bitmap, val summary: CaptureRewardSummary) : CaptureFlowState
    data class Rejected(
        val bitmap: Bitmap,
        val result: MoonVerificationResult,
        val deductedPoints: Long,
        val newTotalPoints: Long,
        val reportSubmitted: Boolean = false,
        val isSubmittingReport: Boolean = false
    ) : CaptureFlowState
    data class Error(val bitmap: Bitmap?, val message: String) : CaptureFlowState
}

@OptIn(ExperimentalCoroutinesApi::class)
class PremsViewModel(
    private val repository: PremsRepository,
    private val aiVerifier: MoonAiVerifier,
    private val currentUserId: String,
    private val initialDisplayName: String,
    private val initialPhotoUrl: String?,
    private val pendingSignupProfile: PendingSignupProfile? = null,
    private val blockedGoogleNames: Set<String> = emptySet(),
    private val onPendingSignupConsumed: () -> Unit = {},
    private val onReadPersistedSignupDraft: suspend () -> PendingSignupProfile? = { null },
    private val onClearPersistedSignupDraft: suspend () -> Unit = {},
    private val appContext: Context? = null
) : ViewModel() {

    val todayDateKey: String = PremsCatalog.currentDateKey()
    val currentMonthKey: String = PremsCatalog.currentMonthKey()
    val currentYearKey: String = PremsCatalog.currentYearKey()

    private val _activeLanguage = MutableStateFlow(AppLanguage.FR)
    val activeLanguage: StateFlow<AppLanguage> = _activeLanguage.asStateFlow()

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _selectedPeriod = MutableStateFlow(LeaderboardPeriod.DAY)
    val selectedPeriod: StateFlow<LeaderboardPeriod> = _selectedPeriod.asStateFlow()

    private val _selectedMonthKey = MutableStateFlow(PremsCatalog.currentMonthKey())
    val selectedMonthKey: StateFlow<String> = _selectedMonthKey.asStateFlow()

    private val _selectedYearKey = MutableStateFlow(PremsCatalog.currentYearKey())
    val selectedYearKey: StateFlow<String> = _selectedYearKey.asStateFlow()

    private val _isCameraOpen = MutableStateFlow(false)
    val isCameraOpen: StateFlow<Boolean> = _isCameraOpen.asStateFlow()

    private val _captureState = MutableStateFlow<CaptureFlowState>(CaptureFlowState.Idle)
    val captureState: StateFlow<CaptureFlowState> = _captureState.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _profileReady = MutableStateFlow(false)
    val profileReady: StateFlow<Boolean> = _profileReady.asStateFlow()
    private val _localProfile = MutableStateFlow<UserProfile?>(null)
    private val _profileRetryTrigger = MutableStateFlow(0)

    val isAdmin: StateFlow<UiState<Boolean>> = repository
        .observeIsAdmin(currentUserId)
        .asUiState("Admin check failed")

    // Only attach restricted listeners when the signed-in user is actually an admin
    val pendingReports: StateFlow<UiState<List<MoonReport>>> = isAdmin
        .flatMapLatest { state ->
            if (state is UiState.Success && state.data) {
                repository.observePendingReportsForAdmin()
                    .map<List<MoonReport>, UiState<List<MoonReport>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        Log.w(TAG, "Failed to load pending reports", firestoreError ?: error)
                        emit(UiState.Error((firestoreError ?: error).message ?: "Error loading reports"))
                    }
            } else {
                flowOf(UiState.Success(emptyList()))
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Success(emptyList())
        )

    val postedPhotos: StateFlow<UiState<List<CapturePhoto>>> = isAdmin
        .flatMapLatest { state ->
            if (state is UiState.Success && state.data) {
                repository.observeCapturePhotosForAdmin()
                    .map<List<CapturePhoto>, UiState<List<CapturePhoto>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        Log.w(TAG, "Failed to load posted photos", firestoreError ?: error)
                        emit(UiState.Error((firestoreError ?: error).message ?: "Error loading photos"))
                    }
            } else {
                flowOf(UiState.Success(emptyList()))
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Success(emptyList())
        )

    val gameEvents: StateFlow<UiState<List<GameEvent>>> = repository
        .observeGameEvents()
        .asUiState("Impossible de charger les événements.")

    private val userProfileStream: StateFlow<UiState<UserProfile?>> = _profileRetryTrigger
        .flatMapLatest { repository.observeUserProfile(currentUserId) }
        .asUiState("Impossible de charger le profil.")

    val userProfile: StateFlow<UiState<UserProfile?>> = combine(
        userProfileStream,
        _localProfile
    ) { remote, local ->
        when {
            remote is UiState.Success && remote.data != null -> remote
            local != null -> UiState.Success(local)
            else -> remote
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = UiState.Loading
    )

    val publicProfiles: StateFlow<UiState<List<UserProfile>>> = repository
        .observePublicProfiles()
        .asUiState("Impossible de charger le classement général.")

    val dayCaptures: StateFlow<UiState<List<MoonCapture>>> = repository
        .observeCapturesForDay(todayDateKey)
        .asUiState("Impossible de charger la course du jour.")

    val allPublicCaptures: StateFlow<UiState<List<MoonCapture>>> = repository
        .observeAllPublicCaptures()
        .asUiState("Impossible de charger l'historique des classements.")

    val monthCaptures: StateFlow<UiState<List<MoonCapture>>> = combine(
        allPublicCaptures,
        _selectedMonthKey
    ) { state, monthKey ->
        when (state) {
            is UiState.Loading -> UiState.Loading
            is UiState.Error -> UiState.Error(state.message)
            is UiState.Success -> UiState.Success(
                state.data.filter {
                    it.monthKey == monthKey || (it.monthKey.isBlank() && it.dateKey.startsWith(monthKey))
                }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = UiState.Loading
    )

    val yearCaptures: StateFlow<UiState<List<MoonCapture>>> = combine(
        allPublicCaptures,
        _selectedYearKey
    ) { state, yearKey ->
        when (state) {
            is UiState.Loading -> UiState.Loading
            is UiState.Error -> UiState.Error(state.message)
            is UiState.Success -> UiState.Success(
                state.data.filter {
                    it.yearKey == yearKey || (it.yearKey.isBlank() && it.dateKey.startsWith(yearKey))
                }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = UiState.Loading
    )

    val userSettings: StateFlow<UiState<UserSettings?>> = repository
        .observeUserSettings(currentUserId)
        .asUiState("Impossible de charger vos préférences.")

    init {
        ensureProfile()
        observeAdminTrophySync()
        observeBackgroundEventNotifications()
    }

    private fun observeBackgroundEventNotifications() {
        val ctx = appContext ?: return
        viewModelScope.launch {
            repository.observeGameEvents()
                .catch { error ->
                    if (error is CancellationException) throw error
                }
                .collect { events ->
                    if (DailyReminderScheduler.hasNotificationPermission(ctx)) {
                        val lang = _activeLanguage.value
                        val active = events.filter { it.status == "ACTIVE" }
                        DailyReminderScheduler.notifyAdminEvents(ctx, active, lang)
                        DailyReminderScheduler.checkAndNotifySeasonalEvents(ctx, lang)
                    }
                }
        }
    }

    private fun observeAdminTrophySync() {
        viewModelScope.launch {
            var synced = false
            combine(isAdmin, userProfile) { adminState, profState ->
                val adminOk = (adminState as? UiState.Success)?.data == true
                val prof = (profState as? UiState.Success)?.data
                adminOk to prof
            }.collect { (adminOk, prof) ->
                if (!synced && adminOk && prof != null && PremsCatalog.ADMIN_TROPHY_ID !in prof.unlockedTrophies) {
                    synced = true
                    repository.grantAdminTrophyIfMissing().onSuccess { updated ->
                        if (updated != null) {
                            _localProfile.value = updated
                        }
                    }
                }
            }
        }
    }

    private fun <T> Flow<T>.asUiState(fallbackError: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackError, rootError)
                emit(UiState.Error(rootError.message ?: fallbackError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    private fun ensureProfile(isManualRetry: Boolean = false) {
        viewModelScope.launch {
            val draftToApply = pendingSignupProfile ?: onReadPersistedSignupDraft()
            var result = repository.ensureUserProfile(
                displayNameFallback = initialDisplayName,
                photoUrl = initialPhotoUrl,
                pendingSignup = draftToApply,
                blockedGoogleNames = blockedGoogleNames
            )
            if (result.isFailure && !isManualRetry) {
                // Retry once after auth token propagation finishes right after sign-in
                delay(1200L)
                result = repository.ensureUserProfile(
                    displayNameFallback = initialDisplayName,
                    photoUrl = initialPhotoUrl,
                    pendingSignup = draftToApply,
                    blockedGoogleNames = blockedGoogleNames
                )
            }
            result.onSuccess { profile ->
                _localProfile.value = profile
                _profileReady.value = true
                if (userProfileStream.value is UiState.Error) {
                    _profileRetryTrigger.value += 1
                }
                if (draftToApply != null) {
                    onClearPersistedSignupDraft()
                    onPendingSignupConsumed()
                }
            }.onFailure { err ->
                Log.e(TAG, "Profile bootstrap failed", err)
                _bannerMessage.value = err.message ?: "Impossible d'initialiser le profil."
            }
        }
    }

    fun retryEnsureProfile() {
        _profileRetryTrigger.value += 1
        ensureProfile(isManualRetry = true)
    }

    fun setLanguage(language: AppLanguage) {
        _activeLanguage.value = language
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun selectPeriod(period: LeaderboardPeriod) {
        _selectedPeriod.value = period
    }

    fun selectMonth(monthKey: String) {
        val maxMonth = PremsCatalog.currentMonthKey()
        _selectedMonthKey.value = if (monthKey > maxMonth) maxMonth else monthKey
    }

    fun selectYear(yearKey: String) {
        val maxYear = PremsCatalog.currentYearKey()
        _selectedYearKey.value = if (yearKey > maxYear) maxYear else yearKey
    }

    fun openCamera() {
        val profile = (userProfile.value as? UiState.Success)?.data
        val s = stringsFor(_activeLanguage.value)
        if (profile != null && profile.isCurrentlyBanned()) {
            _bannerMessage.value = if (profile.banStatus == "PERM") s.homeBannedPermTitle else s.homeBannedTempTitle
            return
        }
        val dayList = (dayCaptures.value as? UiState.Success)?.data.orEmpty()
        val alreadyCapturedToday = dayList.any { it.userId == currentUserId } ||
            profile?.lastCaptureDateKey == todayDateKey
        if (alreadyCapturedToday) {
            _bannerMessage.value = s.homeMaxOnePhotoReached
            return
        }
        _captureState.value = CaptureFlowState.Idle
        _isCameraOpen.value = true
    }

    fun closeCamera() {
        _isCameraOpen.value = false
        _captureState.value = CaptureFlowState.Idle
    }

    fun consumeBannerMessage() {
        _bannerMessage.value = null
    }

    fun onPhotoCaptured(bitmap: Bitmap, countryCode: String? = null) {
        _captureState.value = CaptureFlowState.Preview(bitmap)
        verifyAndSubmit(bitmap, countryCode)
    }

    fun retryCamera() {
        _captureState.value = CaptureFlowState.Idle
    }

    fun verifyAndSubmit(bitmap: Bitmap, countryCode: String? = null) {
        viewModelScope.launch {
            _captureState.value = CaptureFlowState.Verifying(bitmap)
            val lang = _activeLanguage.value
            val s = stringsFor(lang)

            val profile = (userProfile.value as? UiState.Success)?.data
                ?: repository.ensureUserProfile(initialDisplayName, initialPhotoUrl).getOrElse { err ->
                    _captureState.value = CaptureFlowState.Error(bitmap, err.message ?: s.camSubmitError)
                    return@launch
                }

            if (profile.isCurrentlyBanned()) {
                val banMsg = if (profile.banStatus == "PERM") s.homeBannedPermTitle else s.homeBannedTempTitle
                _captureState.value = CaptureFlowState.Error(bitmap, banMsg)
                return@launch
            }

            val dayList = (dayCaptures.value as? UiState.Success)?.data.orEmpty()
            val alreadyCapturedToday = dayList.any { it.userId == currentUserId } ||
                profile.lastCaptureDateKey == todayDateKey

            if (alreadyCapturedToday) {
                _captureState.value = CaptureFlowState.Error(
                    bitmap,
                    s.homeMaxOnePhotoReached
                )
                return@launch
            }

            val verificationResult = aiVerifier.verifyMoonPhoto(bitmap, lang)
            verificationResult.onFailure { err ->
                _captureState.value = CaptureFlowState.Error(
                    bitmap,
                    err.message ?: s.camSubmitError
                )
                return@launch
            }

            val verification = verificationResult.getOrThrow()
            if (!verification.moonDetected) {
                val penaltyResult = repository.applyRejectionPenalty(profile)
                val (deducted, newTotal) = penaltyResult.getOrElse {
                    0L to profile.allTimePoints.coerceAtLeast(0L)
                }
                _captureState.value = CaptureFlowState.Rejected(
                    bitmap = bitmap,
                    result = verification,
                    deductedPoints = deducted,
                    newTotalPoints = newTotal,
                    reportSubmitted = false,
                    isSubmittingReport = false
                )
                return@launch
            }

            val adminEventBonus = (gameEvents.value as? UiState.Success)?.data
                ?.filter { it.status == "ACTIVE" }
                ?.maxOfOrNull { it.bonusPoints }
                ?: 0L
            val seasonalEventBonus = PremsCatalog.activeSeasonalEvents().maxOfOrNull { it.bonusPoints } ?: 0L
            val activeEventBonus = maxOf(adminEventBonus, seasonalEventBonus)

            val saveRes = repository.submitMoonCapture(
                verification = verification,
                currentProfile = profile,
                capturedBitmap = bitmap,
                eventBonusPoints = activeEventBonus,
                countryCode = countryCode
            )
            saveRes.onSuccess { summary ->
                _captureState.value = CaptureFlowState.Accepted(bitmap, summary)
            }.onFailure { err ->
                _captureState.value = CaptureFlowState.Error(
                    bitmap,
                    err.message ?: s.camSubmitError
                )
            }
        }
    }

    fun submitReportForRejectedPhoto(
        bitmap: Bitmap,
        verification: MoonVerificationResult,
        penaltyPoints: Long,
        userNote: String
    ) {
        viewModelScope.launch {
            val current = _captureState.value
            if (current is CaptureFlowState.Rejected) {
                _captureState.value = current.copy(isSubmittingReport = true)
            }
            val profile = (userProfile.value as? UiState.Success)?.data
                ?: repository.ensureUserProfile(initialDisplayName, initialPhotoUrl).getOrElse { err ->
                    _bannerMessage.value = err.message ?: stringsFor(_activeLanguage.value).camSubmitError
                    if (current is CaptureFlowState.Rejected) {
                        _captureState.value = current.copy(isSubmittingReport = false)
                    }
                    return@launch
                }

            val res = repository.submitMoonReport(
                bitmap = bitmap,
                verification = verification,
                penaltyPoints = penaltyPoints,
                userNote = userNote,
                currentProfile = profile
            )
            res.onSuccess {
                val updated = _captureState.value
                if (updated is CaptureFlowState.Rejected) {
                    _captureState.value = updated.copy(
                        reportSubmitted = true,
                        isSubmittingReport = false
                    )
                }
                _bannerMessage.value = stringsFor(_activeLanguage.value).camReportSentTitle
            }.onFailure { err ->
                val updated = _captureState.value
                if (updated is CaptureFlowState.Rejected) {
                    _captureState.value = updated.copy(isSubmittingReport = false)
                }
                _bannerMessage.value = err.message ?: stringsFor(_activeLanguage.value).camSubmitError
            }
        }
    }

    fun unlockAdminWithCode(code: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val s = stringsFor(_activeLanguage.value)
            val profile = (userProfile.value as? UiState.Success)?.data
            val displayName = profile?.displayName ?: initialDisplayName
            val res = repository.claimAdminWithCode(code, displayName)
            res.onSuccess {
                repository.grantAdminTrophyIfMissing().onSuccess { updated ->
                    if (updated != null) {
                        _localProfile.value = updated
                    }
                }
                _profileRetryTrigger.value += 1
                _bannerMessage.value = s.settingsAdminUnlockedMsg
                onResult(true)
            }.onFailure {
                _bannerMessage.value = s.settingsAdminWrongCode
                onResult(false)
            }
        }
    }

    fun approveReport(report: MoonReport, adminNote: String) {
        viewModelScope.launch {
            val s = stringsFor(_activeLanguage.value)
            val res = repository.approveReport(report, adminNote)
            res.onSuccess { _bannerMessage.value = s.adminApprovedMsg }
                .onFailure { err -> _bannerMessage.value = err.message ?: s.camSubmitError }
        }
    }

    fun rejectReport(report: MoonReport, adminNote: String) {
        viewModelScope.launch {
            val s = stringsFor(_activeLanguage.value)
            val res = repository.rejectReport(report, adminNote)
            res.onSuccess { _bannerMessage.value = s.adminRejectedMsg }
                .onFailure { err -> _bannerMessage.value = err.message ?: s.camSubmitError }
        }
    }

    fun createEvent(title: String, description: String, bonusPoints: Long) {
        viewModelScope.launch {
            val s = stringsFor(_activeLanguage.value)
            val res = repository.createGameEvent(title, description, bonusPoints)
            res.onSuccess { _bannerMessage.value = s.adminEventCreatedMsg }
                .onFailure { err -> _bannerMessage.value = err.message ?: s.camSubmitError }
        }
    }

    fun toggleEventStatus(event: GameEvent) {
        viewModelScope.launch {
            val s = stringsFor(_activeLanguage.value)
            val next = if (event.status == "ACTIVE") "ENDED" else "ACTIVE"
            val res = repository.setGameEventStatus(event.id, next)
            res.onSuccess { _bannerMessage.value = s.adminEventUpdatedMsg }
                .onFailure { err -> _bannerMessage.value = err.message ?: s.camSubmitError }
        }
    }

    fun deleteEvent(event: GameEvent) {
        viewModelScope.launch {
            val s = stringsFor(_activeLanguage.value)
            val res = repository.deleteGameEvent(event.id)
            res.onSuccess { _bannerMessage.value = s.adminEventDeletedMsg }
                .onFailure { err -> _bannerMessage.value = err.message ?: s.camSubmitError }
        }
    }

    fun deletePostedPhoto(photo: CapturePhoto) {
        viewModelScope.launch {
            val s = stringsFor(_activeLanguage.value)
            val res = repository.deleteCapturePhoto(photo.id)
            res.onSuccess { _bannerMessage.value = s.adminPhotoDeletedMsg }
                .onFailure { err -> _bannerMessage.value = err.message ?: s.camSubmitError }
        }
    }

    fun applyBanToPlayer(
        targetUserId: String,
        banStatus: String,
        bannedUntilMs: Long,
        banReason: String
    ) {
        viewModelScope.launch {
            val s = stringsFor(_activeLanguage.value)
            val res = repository.applyBan(targetUserId, banStatus, bannedUntilMs, banReason)
            res.onSuccess {
                _bannerMessage.value = if (banStatus == "NONE") s.adminUnbannedMsg else s.adminBanAppliedMsg
            }.onFailure { err ->
                _bannerMessage.value = err.message ?: s.camSubmitError
            }
        }
    }

    fun adjustPlayerPoints(
        targetUserId: String,
        lunarDelta: Long,
        rankingDelta: Long
    ) {
        viewModelScope.launch {
            val s = stringsFor(_activeLanguage.value)
            val res = repository.adjustPlayerPoints(targetUserId, lunarDelta, rankingDelta)
            res.onSuccess { (newLunar, newRanking) ->
                if (targetUserId == currentUserId) {
                    _localProfile.value = _localProfile.value?.copy(
                        lunarPoints = newLunar,
                        allTimePoints = newRanking
                    )
                    _profileRetryTrigger.value += 1
                }
                _bannerMessage.value = s.adminPointsUpdatedMsg(newLunar, newRanking)
            }.onFailure { err ->
                _bannerMessage.value = err.message ?: s.camSubmitError
            }
        }
    }

    fun giveShopItemsToPlayer(
        targetUserId: String,
        itemIds: List<String>
    ) {
        viewModelScope.launch {
            val s = stringsFor(_activeLanguage.value)
            val res = repository.giveShopItems(targetUserId, itemIds)
            res.onSuccess { updatedProfile ->
                if (targetUserId == currentUserId) {
                    _localProfile.value = updatedProfile
                    _profileRetryTrigger.value += 1
                }
                _bannerMessage.value = s.adminGiveShopSuccessMsg(itemIds.distinct().size)
            }.onFailure { err ->
                _bannerMessage.value = err.message ?: s.camSubmitError
            }
        }
    }

    fun completeSpotifyLink(
        displayName: String,
        trackName: String?,
        artistName: String?,
        trackId: String?,
        trackUrl: String?,
        previewUrl: String?
    ) {
        viewModelScope.launch {
            val s = stringsFor(_activeLanguage.value)
            if (!_profileReady.value) {
                withTimeoutOrNull(15_000L) {
                    _profileReady.first { it }
                }
            }
            val res = repository.linkSpotifyAndClaimBonus(
                spotifyDisplayName = displayName,
                currentTrack = trackName,
                currentArtist = artistName,
                currentTrackId = trackId,
                currentTrackUrl = trackUrl,
                currentPreviewUrl = previewUrl
            )
            res.onSuccess { awarded ->
                _bannerMessage.value = if (awarded) s.settingsSpotifyLinkedBonusMsg else s.settingsSpotifyLinkedMsg
                _profileRetryTrigger.value += 1
            }.onFailure { err ->
                _bannerMessage.value = err.message ?: s.settingsSpotifyAuthError
            }
        }
    }

    fun syncSpotifyPlayback(
        trackName: String?,
        artistName: String?,
        trackId: String?,
        trackUrl: String?,
        previewUrl: String?,
        showToast: Boolean = false
    ) {
        viewModelScope.launch {
            val s = stringsFor(_activeLanguage.value)
            val res = repository.updateSpotifyPlayback(
                currentTrack = trackName,
                currentArtist = artistName,
                currentTrackId = trackId,
                currentTrackUrl = trackUrl,
                currentPreviewUrl = previewUrl
            )
            if (res.isSuccess && showToast) {
                _bannerMessage.value = s.settingsSpotifySyncedMsg
            } else if (res.isFailure && showToast) {
                _bannerMessage.value = res.exceptionOrNull()?.message ?: s.settingsSpotifyAuthError
            }
        }
    }

    fun disconnectSpotify() {
        viewModelScope.launch {
            val s = stringsFor(_activeLanguage.value)
            val res = repository.unlinkSpotify()
            res.onSuccess {
                _bannerMessage.value = s.settingsSpotifyDisconnectedMsg
            }.onFailure { err ->
                _bannerMessage.value = err.message ?: s.camSubmitError
            }
        }
    }

    fun postBanner(message: String) {
        _bannerMessage.value = message
    }

    fun saveProfileIdentity(
        newName: String,
        newAvatarIcon: String?,
        newAvatarPhotoBase64: String?,
        newCardTheme: String? = null,
        newCardBio: String? = null,
        newFeaturedTrophyId: String? = null,
        newFavoriteTrackTitle: String? = null,
        newFavoriteTrackArtist: String? = null,
        newFavoriteTrackUrl: String? = null,
        newFavoriteTrackPreviewUrl: String? = null,
        newAppBackdrop: String? = null,
        newCountryCode: String? = null,
        newCardFrame: String? = null,
        onResult: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            val s = stringsFor(_activeLanguage.value)
            val res = repository.updateProfileIdentity(
                newName = newName,
                newAvatarIcon = newAvatarIcon,
                newAvatarPhotoBase64 = newAvatarPhotoBase64,
                newCardTheme = newCardTheme,
                newCardBio = newCardBio,
                newFeaturedTrophyId = newFeaturedTrophyId,
                newFavoriteTrackTitle = newFavoriteTrackTitle,
                newFavoriteTrackArtist = newFavoriteTrackArtist,
                newFavoriteTrackUrl = newFavoriteTrackUrl,
                newFavoriteTrackPreviewUrl = newFavoriteTrackPreviewUrl,
                newAppBackdrop = newAppBackdrop,
                newCountryCode = newCountryCode,
                newCardFrame = newCardFrame
            )
            res.onSuccess { outcome ->
                _localProfile.value = outcome.profile
                _profileReady.value = true
                if (userProfileStream.value is UiState.Error) {
                    _profileRetryTrigger.value += 1
                }
                val msg = if (!outcome.nameChanged) s.profileAvatarUpdatedFree else s.profileEditSavedFree
                _bannerMessage.value = msg
                onResult(true, null)
            }.onFailure { err ->
                val message = when {
                    err.message?.contains("INSUFFICIENT_LUNAR_POINTS") == true -> s.profileEditNotEnoughPoints
                    err.message?.contains("COSMETIC_NOT_OWNED") == true -> s.shopNotOwnedError
                    else -> err.message ?: s.camSubmitError
                }
                _bannerMessage.value = message
                onResult(false, message)
            }
        }
    }



    fun buyShopItem(
        item: ShopItemDefinition,
        onResult: (Boolean, String?) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val s = stringsFor(_activeLanguage.value)
            val res = repository.buyShopItem(item)
            res.onSuccess { updatedProfile ->
                _localProfile.value = updatedProfile
                _profileReady.value = true
                _profileRetryTrigger.value += 1
                val msg = s.shopPurchasedMsg(s.shopItemTitle(item))
                _bannerMessage.value = msg
                onResult(true, msg)
            }.onFailure { err ->
                val curLunar = (userProfile.value as? UiState.Success)?.data?.lunarPoints ?: 0L
                val msg = when {
                    err.message?.contains("INSUFFICIENT_LUNAR_POINTS") == true ->
                        "${s.shopNotEnoughPoints(item.price)} (${s.lunarPointsBalance(curLunar)})"
                    err.message?.contains("ALREADY_OWNED") == true -> s.shopAlreadyOwnedBadge
                    else -> err.message ?: s.camSubmitError
                }
                _bannerMessage.value = msg
                onResult(false, msg)
            }
        }
    }

    fun equipShopCosmetic(
        item: ShopItemDefinition,
        onResult: (Boolean, String?) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val s = stringsFor(_activeLanguage.value)
            val res = repository.equipShopCosmetic(item)
            res.onSuccess { updatedProfile ->
                _localProfile.value = updatedProfile
                _profileReady.value = true
                val msg = s.shopEquippedMsg(s.shopItemTitle(item))
                _bannerMessage.value = msg
                onResult(true, msg)
            }.onFailure { err ->
                val msg = if (err.message?.contains("COSMETIC_NOT_OWNED") == true) {
                    s.shopNotOwnedError
                } else {
                    err.message ?: s.camSubmitError
                }
                _bannerMessage.value = msg
                onResult(false, msg)
            }
        }
    }

    fun deleteAccount(
        context: Context,
        onResult: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            val s = stringsFor(_activeLanguage.value)
            val res = repository.deleteCurrentAccount(context)
            res.onSuccess {
                onResult(true, null)
            }.onFailure { err ->
                val msg = if (err.message?.contains("REAUTH_REQUIRED") == true) {
                    s.settingsDeleteAccountReauthMsg
                } else {
                    err.message ?: s.camSubmitError
                }
                _bannerMessage.value = msg
                onResult(false, msg)
            }
        }
    }

    fun saveSettingsOnly(
        enabled: Boolean,
        reminderTimes: List<Pair<Int, Int>>,
        languageCode: String,
        onComplete: () -> Unit
    ) {
        val lang = AppLanguage.fromCode(languageCode)
        val normalizedTimes = UserSettings.normalizeReminderTimes(reminderTimes)
        _activeLanguage.value = lang
        appContext?.let { ctx ->
            DailyReminderScheduler.saveLocalPrefsSync(
                context = ctx,
                enabled = enabled,
                reminderTimes = normalizedTimes,
                languageCode = lang.code,
                pendingCloudSync = true
            )
            if (enabled) {
                DailyReminderScheduler.scheduleDailyReminders(ctx, normalizedTimes)
            } else {
                DailyReminderScheduler.cancelDailyReminder(ctx)
            }
        }
        onComplete()

        viewModelScope.launch {
            withContext(NonCancellable) {
                appContext?.let { ctx ->
                    DailyReminderScheduler.saveLocalPrefs(
                        context = ctx,
                        enabled = enabled,
                        reminderTimes = normalizedTimes,
                        languageCode = lang.code,
                        pendingCloudSync = true
                    )
                }
                val setRes = repository.saveUserSettings(enabled, normalizedTimes, lang.code)
                if (setRes.isSuccess) {
                    appContext?.let { ctx ->
                        DailyReminderScheduler.markCloudSettingsSynced(ctx)
                    }
                }
            }
        }
    }

    fun syncLocalSettingsToCloud(
        enabled: Boolean,
        reminderTimes: List<Pair<Int, Int>>,
        languageCode: String
    ) {
        val lang = AppLanguage.fromCode(languageCode)
        val normalizedTimes = UserSettings.normalizeReminderTimes(reminderTimes)
        viewModelScope.launch {
            withContext(NonCancellable) {
                val res = repository.saveUserSettings(enabled, normalizedTimes, lang.code)
                if (res.isSuccess) {
                    appContext?.let { ctx ->
                        DailyReminderScheduler.markCloudSettingsSynced(ctx)
                    }
                }
            }
        }
    }

    /**
     * Excludes permanently banned players AND temporarily banned players whose ban has not expired
     * from ALL leaderboards (Day, Month, Year, All-Time). Once a temporary ban expires, they reappear automatically.
     */
    fun buildRankedList(
        period: LeaderboardPeriod,
        day: List<MoonCapture>,
        month: List<MoonCapture>,
        year: List<MoonCapture>,
        profiles: List<UserProfile>,
        strings: AppStrings,
        nowMs: Long = System.currentTimeMillis()
    ): List<RankedEntry> {
        val bannedUserIds = profiles
            .filter { it.isCurrentlyBanned(nowMs) }
            .map { it.userId }
            .toSet()
        val profileByUid = profiles.associateBy { it.userId }
        val allTimeOrdered = profiles
            .filter { !it.isCurrentlyBanned(nowMs) && it.allTimePoints > 0L }
            .sortedWith(
                compareByDescending<UserProfile> { it.allTimePoints }
                    .thenByDescending { it.firstPlaces }
                    .thenByDescending { it.totalCaptures }
            )
        val allTimeRankByUid = allTimeOrdered
            .mapIndexed { idx, prof -> prof.userId to (idx + 1) }
            .toMap()

        return when (period) {
            LeaderboardPeriod.DAY -> day
                .filter { it.userId !in bannedUserIds && it.points > 0L }
                .sortedBy { it.capturedAt?.toDate()?.time ?: Long.MAX_VALUE }
                .mapIndexed { index, cap ->
                    val latestProf = profileByUid[cap.userId]
                    val ms = cap.capturedAt?.toDate()?.time
                    val timeStr = ms?.let { PremsCatalog.formatTimeOfDay(it) } ?: "--:--"
                    RankedEntry(
                        userId = cap.userId,
                        displayName = latestProf?.displayName?.ifBlank { cap.displayName } ?: cap.displayName,
                        photoUrl = latestProf?.photoUrl ?: cap.photoUrl,
                        avatarIcon = latestProf?.avatarIcon ?: cap.avatarIcon,
                        avatarPhotoBase64 = latestProf?.avatarPhotoBase64,
                        points = cap.points,
                        allTimePoints = latestProf?.allTimePoints ?: cap.points,
                        allTimeRank = allTimeRankByUid[cap.userId] ?: 0,
                        capturesCount = 1,
                        firstPlaces = if (index == 0) 1 else 0,
                        subtitle = "$timeStr • ${cap.moonPhase}",
                        timestampMs = ms,
                        isCurrentUser = cap.userId == currentUserId,
                        rank = index + 1,
                        spotifyNowPlaying = latestProf?.formattedNowPlaying(),
                        spotifyTrackUrl = latestProf?.spotifyCurrentTrackUrl,
                        spotifyTrackInfo = latestProf?.spotifyTrackInfo()
                    )
                }

            LeaderboardPeriod.MONTH -> aggregateCaptures(
                captures = month.filter { it.userId !in bannedUserIds },
                profileByUid = profileByUid,
                allTimeRankByUid = allTimeRankByUid,
                myUid = currentUserId,
                strings = strings
            )

            LeaderboardPeriod.YEAR -> aggregateCaptures(
                captures = year.filter { it.userId !in bannedUserIds },
                profileByUid = profileByUid,
                allTimeRankByUid = allTimeRankByUid,
                myUid = currentUserId,
                strings = strings
            )

            LeaderboardPeriod.ALL_TIME -> allTimeOrdered
                .mapIndexed { index, profile ->
                    RankedEntry(
                        userId = profile.userId,
                        displayName = profile.displayName,
                        photoUrl = profile.photoUrl,
                        avatarIcon = profile.avatarIcon,
                        avatarPhotoBase64 = profile.avatarPhotoBase64,
                        points = profile.allTimePoints,
                        allTimePoints = profile.allTimePoints,
                        allTimeRank = index + 1,
                        capturesCount = profile.totalCaptures.toInt(),
                        firstPlaces = profile.firstPlaces.toInt(),
                        subtitle = strings.lbMoonsCount(profile.firstPlaces.toInt(), profile.totalCaptures.toInt()),
                        timestampMs = profile.lastCaptureAt?.toDate()?.time,
                        isCurrentUser = profile.userId == currentUserId,
                        rank = index + 1,
                        spotifyNowPlaying = profile.formattedNowPlaying(),
                        spotifyTrackUrl = profile.spotifyCurrentTrackUrl,
                        spotifyTrackInfo = profile.spotifyTrackInfo()
                    )
                }
        }
    }

    /**
     * Builds monthly or yearly archive summaries sorted newest-first.
     * Each period includes its highest-scoring non-banned player (> 0 pts) as the period's Prems.
     */
    fun buildArchiveSummaries(
        allCaptures: List<MoonCapture>,
        profiles: List<UserProfile>,
        strings: AppStrings,
        isYearly: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ): List<PeriodArchiveSummary> {
        val nowDate = java.util.Date(nowMs)
        val currentKey = if (isYearly) {
            PremsCatalog.currentYearKey(nowDate)
        } else {
            PremsCatalog.currentMonthKey(nowDate)
        }
        val bannedUserIds = profiles
            .filter { it.isCurrentlyBanned(nowMs) }
            .map { it.userId }
            .toSet()
        val profileByUid = profiles.associateBy { it.userId }
        val allTimeRankByUid = profiles
            .filter { !it.isCurrentlyBanned(nowMs) && it.allTimePoints > 0L }
            .sortedWith(
                compareByDescending<UserProfile> { it.allTimePoints }
                    .thenByDescending { it.firstPlaces }
                    .thenByDescending { it.totalCaptures }
            )
            .mapIndexed { idx, prof -> prof.userId to (idx + 1) }
            .toMap()

        val grouped = allCaptures
            .filter { it.userId !in bannedUserIds }
            .mapNotNull { cap ->
                val rawKey = if (isYearly) {
                    cap.yearKey.ifBlank { cap.dateKey.take(4) }
                } else {
                    cap.monthKey.ifBlank { cap.dateKey.take(7) }
                }
                val validLen = if (isYearly) 4 else 7
                if (rawKey.length == validLen && rawKey <= currentKey) rawKey to cap else null
            }
            .groupBy(keySelector = { it.first }, valueTransform = { it.second })

        val allKeys = (grouped.keys + currentKey)
            .distinct()
            .sortedDescending()

        return allKeys.map { periodKey ->
            val capturesInPeriod = grouped[periodKey].orEmpty()
            val ranked = aggregateCaptures(
                captures = capturesInPeriod,
                profileByUid = profileByUid,
                allTimeRankByUid = allTimeRankByUid,
                myUid = currentUserId,
                strings = strings
            )
            PeriodArchiveSummary(
                periodKey = periodKey,
                isYearly = isYearly,
                isCompleted = periodKey < currentKey,
                winner = ranked.firstOrNull(),
                participantsCount = ranked.size
            )
        }
    }

    private fun aggregateCaptures(
        captures: List<MoonCapture>,
        profileByUid: Map<String, UserProfile>,
        allTimeRankByUid: Map<String, Int>,
        myUid: String,
        strings: AppStrings
    ): List<RankedEntry> {
        val dailyWinnersByDate = captures
            .filter { it.points > 0L }
            .groupBy { it.dateKey }
            .mapValues { (_, list) ->
                list.minByOrNull { it.capturedAt?.toDate()?.time ?: Long.MAX_VALUE }?.userId
            }

        return captures
            .groupBy { it.userId }
            .mapNotNull { (uid, list) ->
                val totalPoints = list.sumOf { it.points }
                if (totalPoints <= 0L) return@mapNotNull null
                val latest = list.maxByOrNull { it.capturedAt?.toDate()?.time ?: 0L }
                val latestProf = profileByUid[uid]
                val wins = list.count { dailyWinnersByDate[it.dateKey] == uid }
                RankedEntry(
                    userId = uid,
                    displayName = latestProf?.displayName?.ifBlank { latest?.displayName ?: strings.homeDefaultPlayer }
                        ?: latest?.displayName
                        ?: strings.homeDefaultPlayer,
                    photoUrl = latestProf?.photoUrl ?: latest?.photoUrl,
                    avatarIcon = latestProf?.avatarIcon ?: latest?.avatarIcon,
                    avatarPhotoBase64 = latestProf?.avatarPhotoBase64,
                    points = totalPoints,
                    allTimePoints = latestProf?.allTimePoints ?: totalPoints,
                    allTimeRank = allTimeRankByUid[uid] ?: 0,
                    capturesCount = list.size,
                    firstPlaces = wins,
                    subtitle = strings.lbMoonsCount(wins, list.size),
                    timestampMs = latest?.capturedAt?.toDate()?.time,
                    isCurrentUser = uid == myUid,
                    rank = 0,
                    spotifyNowPlaying = latestProf?.formattedNowPlaying(),
                    spotifyTrackUrl = latestProf?.spotifyCurrentTrackUrl,
                    spotifyTrackInfo = latestProf?.spotifyTrackInfo()
                )
            }
            .sortedWith(
                compareByDescending<RankedEntry> { it.points }
                    .thenByDescending { it.firstPlaces }
                    .thenByDescending { it.capturesCount }
            )
            .mapIndexed { index, entry -> entry.copy(rank = index + 1) }
    }

    private companion object {
        const val TAG = "PremsViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
