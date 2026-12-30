package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.AppBackdrop
import com.example.data.CardTheme
import com.example.data.CosmeticsCatalog
import com.example.data.ShopItemCategory
import com.example.data.ShopItemDefinition
import java.util.Locale

enum class AppLanguage(val code: String, val nativeLabel: String, val flag: String) {
    FR("fr", "Français", "FR"),
    EN("en", "English", "EN"),
    FI("fi", "Suomi", "FI");

    fun toLocale(): Locale = when (this) {
        FR -> Locale.FRANCE
        EN -> Locale.ENGLISH
        FI -> Locale.Builder().setLanguage("fi").setRegion("FI").build()
    }

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: FR
    }
}

interface AppStrings {
    val language: AppLanguage
    // Navigation
    val navHome: String
    val navLeaderboard: String
    val navShop: String
    val navTrophies: String
    val navAdmin: String
    // Auth
    val authTagline: String
    val authTitle: String
    val authSubtitle: String
    val authGoogleCta: String
    val authLoading: String
    val authPerkCamera: String
    val authPerkLeaderboard: String
    // Home
    val homeGreetingPrefix: String
    val homeDefaultPlayer: String
    val homeRaceLive: String
    val homeValidatedPill: String
    val homeNextResetLabel: String
    val homeHeroDayNightTitle: String
    val homeCaptureCta: String
    val homeAlreadyCaptured: String
    val homeAlreadyCapturedSub: String
    val homePremsNumberOne: String
    val homeRankedToday: (Int) -> String
    val homePodiumTitle: String
    val homePodiumEmptyTitle: String
    val homePodiumEmptySub: String
    val homeSeeAll: String
    val homeStatStreak: String
    val homeStatPrems: String
    val homeStatPoints: String
    val homeAnyHourHint: String
    val homeActiveEventBadge: String
    val homeEventBonusLabel: (Long) -> String
    val homeBannedPermTitle: String
    val homeBannedTempTitle: String
    val homeBannedUntilLabel: (String) -> String
    val homeBannedReasonLabel: (String) -> String
    val homeMaxOnePhotoReached: String
    val homeStatLunarPoints: String
    val homeStreakBonusHint: (Int) -> String
    val lunarPointsBalance: (Long) -> String
    val camLunarPointsEarned: (Long) -> String
    val camStreakBonusLunar: (Long, Int) -> String
    // Profile Edit
    val profileWelcomeTitle: String
    val profileWelcomeSubtitle: String
    val profileEditTitle: String
    val profileEditSubtitle: String
    val profileFreeBadge: String
    val profileCostBadge: (Long) -> String
    val profileChooseIconLabel: String
    val profileSaveFreeBtn: String
    val profileSavePaidBtn: (Long) -> String
    val profileSkipForNow: String
    val profileNeedMoreLunarPoints: (Long, Long) -> String
    val profileEditBtnLabel: String
    val profileEditSavedFree: String
    val profileEditSavedPaid: String
    val profileEditNotEnoughPoints: String
    val profileFreeAvatarBadge: String
    val profileImportPhotoBtn: String
    val profileRemovePhotoBtn: String
    val profileSaveAvatarOnlyBtn: String
    val profileAvatarUpdatedFree: String
    val profilePhotoImportError: String
    val profileNameFreeBadge: String
    val profileNamePaidBadge: (Long) -> String
    val profileCardSectionTitle: String
    val profileCardThemeLabel: String
    val profileCardBioLabel: String
    val profileCardBioHint: String
    val profileCardTrophyLabel: String
    val profileCardTrophyNone: String
    val profileCardTrophyNoneUnlocked: String
    val profileSaveChangesFreeBtn: String
    val cardThemeName: (CardTheme) -> String
    val profileFavMusicLabel: String
    val profileFavMusicSearchHint: String
    val profileFavMusicSearchBtn: String
    val profileFavMusicTitleLabel: String
    val profileFavMusicArtistLabel: String
    val profileFavMusicUseSpotifyBtn: String
    val profileFavMusicClearBtn: String
    val profileFavMusicNoResults: String
    // Leaderboard & Player Search / Card
    val lbTitle: String
    val lbSubtitle: String
    val lbPeriodDay: String
    val lbPeriodMonth: String
    val lbPeriodYear: String
    val lbPeriodAll: String
    val lbSeasonPrefix: String
    val lbAllTimeLabel: String
    val lbDailySectionTitle: String
    val lbAllTimeSectionTitle: String
    val lbTotalPointsRankLabel: (Long, Int) -> String
    val lbEmptyTitle: String
    val lbEmptySub: String
    val lbLoadErrorTitle: String
    val lbYouBadge: String
    val lbPremsBadge: String
    val lbMoonsCount: (Int, Int) -> String
    val lbSearchPlaceholder: String
    val lbSearchResultsHeader: (Int) -> String
    val lbSearchNoResult: String
    val lbSearchTapForCard: String
    val lbUnrankedEmptyTitle: String
    val lbUnrankedEmptySub: String
    val lbArchiveLiveBadge: String
    val lbArchiveClosedBadge: String
    val lbArchivePickerTitleMonth: String
    val lbArchivePickerTitleYear: String
    val lbArchiveMonthlyRecapTitle: String
    val lbArchiveYearlyRecapTitle: String
    val lbArchiveHallOfFameTitle: String
    val lbArchiveNoWinner: String
    val lbArchiveNoPastMonths: String
    val lbArchiveNoPastYears: String
    val lbArchiveBackToCurrentMonth: String
    val lbArchiveBackToCurrentYear: String
    val lbArchivePrevCd: String
    val lbArchiveNextCd: String
    val lbArchiveChoosePeriodCd: String
    val lbArchiveWinnerStats: (Long, Int, Int) -> String
    val lbArchiveViewRanking: String
    val playerCardBadge: String
    val playerCardFeaturedTrophy: String
    val playerCardNoTrophy: String
    val playerCardBioEmpty: String
    val playerCardStatCaptures: String
    val playerCardStatPrems: String
    val playerCardStatStreak: String
    val playerCardStatBestRank: String
    val playerCardStatLunar: String
    val playerCardStatTrophies: String
    val playerCardMusicListening: String
    val playerCardFavMusicTitle: String
    // Trophies
    val trophiesTitle: String
    val trophiesSubtitle: String
    val trophiesUnlocked: String
    val trophiesCollectionPct: (Int) -> String
    val trophiesStatsLine: (Long, Long, Long) -> String
    val trophiesBestRank: (Long) -> String
    val trophiesStatusUnlocked: String
    val trophiesStatusLocked: (Int) -> String
    val trophiesFilterAll: String
    val trophiesFilterUnlocked: String
    val trophiesFilterLocked: String
    // Camera & Analysis & Penalty & Report (NO AI/Gemini wording!)
    val camHintAnyTime: String
    val camPermissionTitle: String
    val camPermissionBody: String
    val camPermissionCta: String
    val camVerifying: String
    val camVerifyingSub: String
    val camAcceptedTitle: String
    val camRejectedTitle: String
    val camPenaltyApplied: (Long, Long) -> String
    val camPenaltyFloorZero: String
    val camConfidence: (Int) -> String
    val camRankLabel: String
    val camClarityLabel: String
    val camPointsLabel: String
    val camTrophiesUnlockedHeader: String
    val camReportProblemBtn: String
    val camReportDialogTitle: String
    val camReportDialogBody: String
    val camReportNoteLabel: String
    val camReportSubmit: String
    val camReportSentTitle: String
    val camReportSentBody: String
    val camRetry: String
    val camDone: String
    val camSubmitError: String
    // Settings & Admin
    val settingsTitle: String
    val settingsLanguageTitle: String
    val settingsNotifTitle: String
    val settingsNotifDesc: String
    val settingsTimeLabel: String
    val settingsAddReminderBtn: String
    val settingsReminderCountLabel: (Int) -> String
    val settingsPickTimeTitle: String
    val settingsReminderDuplicateMsg: String
    val settingsReminderLimitMsg: String
    val settingsTestNotif: String
    val settingsNotifSent: String
    val settingsNotifPermNeeded: String
    val settingsNotifDisabledWarningDesc: String
    val settingsNotifGrantBtn: String
    val settingsExactAlarmWarningDesc: String
    val settingsExactAlarmGrantBtn: String
    val settingsReminderScheduledToast: (String, Boolean) -> String
    val settingsTestBgNotifBtn: String
    val settingsTestBgNotifScheduledToast: (String) -> String
    val settingsNotifDiagTitle: String
    val settingsNotifDiagNotifPerm: String
    val settingsNotifDiagDailyChannel: String
    val settingsNotifDiagEventsChannel: String
    val settingsNotifDiagExactAlarms: String
    val settingsNotifDiagBattery: String
    val settingsNotifDiagOk: String
    val settingsNotifDiagFix: String
    val settingsNotifDiagNextLabel: (String, String) -> String
    val settingsNotifDiagLastLabel: (String, String) -> String
    val settingsNotifDiagForceStopNote: String
    val settingsDisplayName: String
    val settingsAdminSection: String
    val settingsAdminActive: String
    val settingsAdminCodeLabel: String
    val settingsAdminUnlockBtn: String
    val settingsAdminOpenPanelBtn: String
    val settingsAdminWrongCode: String
    val settingsAdminUnlockedMsg: String
    val settingsSave: String
    val settingsSignOut: String
    // Admin Console
    val adminTitle: String
    val adminSubtitle: String
    val adminTabReports: String
    val adminTabPhotos: String
    val adminTabEvents: String
    val adminTabPlayers: String
    val adminEmptyTitle: String
    val adminEmptySub: String
    val adminPhotosEmptyTitle: String
    val adminPhotosEmptySub: String
    val adminPhotoDeletedMsg: String
    val adminDeletePhotoBtn: String
    val adminAnalysisLabel: String
    val adminApproveBtn: String
    val adminRejectBtn: String
    val adminNoteLabel: String
    val adminPenaltyRefundLabel: (Long) -> String
    val adminApprovedMsg: String
    val adminRejectedMsg: String
    // Admin Events
    val adminCreateEventBtn: String
    val adminEventDialogTitle: String
    val adminEventTitleLabel: String
    val adminEventDescLabel: String
    val adminEventBonusLabel: String
    val adminEventStatusActive: String
    val adminEventStatusEnded: String
    val adminEventEndBtn: String
    val adminEventReopenBtn: String
    val adminEventDeleteBtn: String
    val adminEventsEmptyTitle: String
    val adminEventsEmptySub: String
    val adminEventCreatedMsg: String
    val adminEventUpdatedMsg: String
    val adminEventDeletedMsg: String
    // Admin Bans / Players
    val adminPlayersSearchLabel: String
    val adminPlayerActive: String
    val adminPlayerBannedPerm: String
    val adminPlayerBannedTemp: (String) -> String
    val adminBanTempBtn: String
    val adminBanPermBtn: String
    val adminUnbanBtn: String
    val adminBanDialogTempTitle: String
    val adminBanDialogPermTitle: String
    val adminBanDurationLabel: String
    val adminBanReasonLabel: String
    val adminBanAppliedMsg: String
    val adminUnbannedMsg: String
    val adminBanConfirmBtn: String
    val adminDur1h: String
    val adminDur24h: String
    val adminDur7d: String
    val adminDur30d: String
    val adminQuickBanBtn: String
    val adminModerationTitle: String
    val adminBanNoPlayersFound: String
    // Admin Points Adjustment
    val adminPointsBtn: String
    val adminPointsDialogTitle: (String) -> String
    val adminLunarPointsLabel: String
    val adminRankingPointsLabel: String
    val adminPointsUpdatedMsg: (Long, Long) -> String
    val adminPointsCurrentLabel: (Long, Long) -> String
    val adminPointsPreviewLabel: (Long, Long) -> String
    val adminCustomAmountLabel: String
    val adminApplyPointsBtn: String
    val adminGiveCosmeticsTitle: String
    val adminGiveAllShopBtn: String
    val adminGiveShopSuccessMsg: (Int) -> String
    val adminGiveItemBtn: String
    val adminGiveSearchItemLabel: String
    // Spotify Integration
    val settingsSpotifyTitle: String
    val settingsSpotifySubtitle: String
    val settingsSpotifyBonusBadge: String
    val settingsSpotifyBonusClaimedBadge: String
    val settingsSpotifyConnectBtn: String
    val settingsSpotifyDisconnectBtn: String
    val settingsSpotifyRefreshBtn: String
    val settingsSpotifyConnectedAs: (String) -> String
    val settingsSpotifyListeningLabel: String
    val settingsSpotifyNothingPlaying: String
    val settingsSpotifyLinkedBonusMsg: String
    val settingsSpotifyLinkedMsg: String
    val settingsSpotifyDisconnectedMsg: String
    val settingsSpotifyConfigMissing: String
    val settingsSpotifyAuthError: String
    val settingsSpotifySyncedMsg: String
    val spotifyTrackListenerSubtitle: (String) -> String
    val spotifyFavTrackSubtitle: (String) -> String
    val spotifyPreviewPlayBtn: String
    val spotifyPreviewPauseBtn: String
    val spotifyPreviewUnavailable: String
    val spotifyOpenInAppBtn: String
    // Events & Notifications
    val eventSeasonalBadge: String
    val eventNotifAdminPrefix: String
    val eventNotifSeasonalPrefix: String
    val adminSeasonalSectionTitle: String
    val notifTitle: String
    val notifBody: String
    // Shop & Cosmetics
    val shopTitle: String
    val shopSubtitle: String
    val shopFilterAll: String
    val shopFilterBackdrops: String
    val shopFilterThemes: String
    val shopFilterAvatars: String
    val shopBuyBtn: (Long) -> String
    val shopEquipBtn: String
    val shopEquippedBadge: String
    val shopAlreadyOwnedBadge: String
    val shopPurchasedMsg: (String) -> String
    val shopEquippedMsg: (String) -> String
    val shopNotEnoughPoints: (Long) -> String
    val shopNotOwnedError: String
    val shopSoonTitle: String
    val shopSoonSubtitle: String
    val shopItemTitle: (ShopItemDefinition) -> String
    val shopItemCategoryLabel: (ShopItemCategory) -> String
    val backdropName: (AppBackdrop) -> String
    // Locker (Casier)
    val lockerTitle: String
    val lockerSubtitle: String
    val lockerTabAll: String
    val lockerTabBackdrop: String
    val lockerTabCard: String
    val lockerTabAvatar: String
    val lockerTabMusicTrophy: String
    val lockerTabIdentity: String
    val lockerAppBackdropLabel: String
    val lockerCountryLabel: String
    val lockerCountryAutoBtn: String
    val lockerShopLockedHint: (Long) -> String
    // World Map Heatmap
    val worldMapButtonLabel: (Int) -> String
    val worldMapTitle: String
    val worldMapSubtitle: String
    val worldMapEmptyTitle: String
    val worldMapEmptySub: String
    val worldMapCapturesCount: (Int) -> String
    val worldMapCountriesCount: (Int) -> String
    val worldMapPrivacyHint: String
    // Account Deletion
    val settingsDeleteAccountBtn: String
    val settingsDeleteAccountTitle: String
    val settingsDeleteAccountBody: String
    val settingsDeleteAccountConfirmBtn: String
    val settingsDeleteAccountReauthMsg: String
    // Generic
    val cancel: String
    val confirm: String
    val close: String
    val youSuffix: String
    val dayShort: String
    val back: String
}

object FrenchStrings : AppStrings {
    override val language = AppLanguage.FR
    override val navHome = "Accueil"
    override val navLeaderboard = "Classement"
    override val navShop = "Boutique"
    override val navTrophies = "Trophées"
    override val navAdmin = "Admin"
    override val authTagline = "LA COURSE LUNAIRE • RESET 00H UTC+1"
    override val authTitle = "Soyez le premier.\nPhotographiez la Lune."
    override val authSubtitle = "Prenez la Lune en direct à n'importe quelle heure du jour ou de la nuit. Chaque photo est analysée et le premier validé devient Prems !"
    override val authGoogleCta = "Continuer avec Google"
    override val authLoading = "Connexion en cours…"
    override val authPerkCamera = "Analyse photo jour & nuit (-10 pts si recalé)"
    override val authPerkLeaderboard = "Classement mondial jour / mois / année / toujours"
    override val homeGreetingPrefix = "Bonjour,"
    override val homeDefaultPlayer = "Chasseur Lunaire"
    override val homeRaceLive = "COURSE EN DIRECT • UTC+1"
    override val homeValidatedPill = "VALIDÉE"
    override val homeNextResetLabel = "Reset 00:00 UTC+1 dans"
    override val homeHeroDayNightTitle = "Capturez la Lune,\njour et nuit."
    override val homeCaptureCta = "Prendre la Lune"
    override val homeAlreadyCaptured = "Lune du jour validée"
    override val homeAlreadyCapturedSub = "Bravo ! Revenez à 00:00 UTC+1 pour la prochaine course."
    override val homePremsNumberOne = "PREMS ! #1 mondial"
    override val homeRankedToday: (Int) -> String = { rank -> "Vous êtes classé #$rank aujourd'hui." }
    override val homePodiumTitle = "Top 3 du jour"
    override val homePodiumEmptyTitle = "La place de #1 Prems est libre !"
    override val homePodiumEmptySub = "Prenez la Lune à toute heure pour devenir le premier du jour."
    override val homeSeeAll = "Tout voir"
    override val homeStatStreak = "Série"
    override val homeStatPrems = "Titres Prems"
    override val homeStatPoints = "Points"
    override val homeAnyHourHint = "Appareil photo direct • 24h/24 • -10 pts si recalé"
    override val homeActiveEventBadge = "ÉVÉNEMENT EN COURS"
    override val homeEventBonusLabel: (Long) -> String = { pts -> "+$pts pts bonus" }
    override val homeBannedPermTitle = "Compte banni définitivement"
    override val homeBannedTempTitle = "Compte suspendu temporairement"
    override val homeBannedUntilLabel: (String) -> String = { date -> "Retour prévu le $date" }
    override val homeBannedReasonLabel: (String) -> String = { reason -> "Motif : $reason" }
    override val homeMaxOnePhotoReached = "Maximum 1 photo de Lune par jour atteinte. Revenez à 00:00 UTC+1 !"
    override val homeStatLunarPoints = "Pts lunaires"
    override val homeStreakBonusHint: (Int) -> String = { left -> "Série : +2 pts lunaires dans $left j" }
    override val lunarPointsBalance: (Long) -> String = { pts -> "$pts pts lunaires" }
    override val camLunarPointsEarned: (Long) -> String = { pts -> "+$pts pt lunaire" }
    override val camStreakBonusLunar: (Long, Int) -> String = { bonus, streak -> "+$bonus bonus série ($streak j) !" }
    override val profileWelcomeTitle = "Personnalisez votre profil"
    override val profileWelcomeSubtitle = "Votre icône, photo et pseudo sont modifiables gratuitement à tout moment."
    override val profileEditTitle = "Modifier le profil"
    override val profileEditSubtitle = "Icône, photo, pseudo et carte modifiables gratuitement à tout moment."
    override val profileFreeBadge = "Gratuit"
    override val profileCostBadge: (Long) -> String = { cost -> "Nom : $cost pts lunaires" }
    override val profileChooseIconLabel = "Icône ou photo de profil"
    override val profileSaveFreeBtn = "Enregistrer"
    override val profileSavePaidBtn: (Long) -> String = { cost -> "Enregistrer (-$cost pts lunaires)" }
    override val profileSkipForNow = "Plus tard"
    override val profileNeedMoreLunarPoints: (Long, Long) -> String = { cur, cost -> "Il vous faut $cost points lunaires pour changer de nom ($cur / $cost). Votre icône ou photo reste modifiable gratuitement !" }
    override val profileEditBtnLabel = "Modifier le profil"
    override val profileEditSavedFree = "Profil mis à jour !"
    override val profileEditSavedPaid = "Nom mis à jour (-60 pts lunaires)."
    override val profileEditNotEnoughPoints = "Points lunaires insuffisants (60 requis pour changer de nom)."
    override val profileFreeAvatarBadge = "Gratuit • à tout moment"
    override val profileImportPhotoBtn = "Importer ma photo"
    override val profileRemovePhotoBtn = "Retirer la photo"
    override val profileSaveAvatarOnlyBtn = "Enregistrer l'icône (gratuit)"
    override val profileAvatarUpdatedFree = "Icône de profil mise à jour !"
    override val profilePhotoImportError = "Impossible d'importer cette photo."
    override val profileNameFreeBadge = "1er nom gratuit"
    override val profileNamePaidBadge: (Long) -> String = { cost -> "$cost pts lunaires" }
    override val profileCardSectionTitle = "Personnalisation de votre carte"
    override val profileCardThemeLabel = "Thème de carte (gratuit)"
    override val profileCardBioLabel = "Bio de carte (max 100 car.)"
    override val profileCardBioHint = "Ex : Chasseur d'éclipses nocturnes..."
    override val profileCardTrophyLabel = "Succès mis en avant sur votre carte"
    override val profileCardTrophyNone = "Aucun succès affiché"
    override val profileCardTrophyNoneUnlocked = "Débloquez au moins un trophée pour le mettre en avant sur votre carte !"
    override val profileSaveChangesFreeBtn = "Enregistrer les modifications (gratuit)"
    override val cardThemeName: (CardTheme) -> String = { theme ->
        when (theme) {
            CardTheme.GOLD -> "Or Lunaire"
            CardTheme.CYAN -> "Nébuleuse Cyan"
            CardTheme.EMERALD -> "Aurore Boréale"
            CardTheme.VIOLET -> "Cosmos Violet"
            CardTheme.CRIMSON -> "Lune Sanglante"
            CardTheme.ECLIPSE -> "Éclipse Polaire"
            CardTheme.AURORA -> "Voile Boréal"
            CardTheme.SUPERNOVA -> "Supernova Solaire"
        }
    }
    override val profileFavMusicLabel = "Musique préférée (gratuite)"
    override val profileFavMusicSearchHint = "Rechercher un titre ou artiste…"
    override val profileFavMusicSearchBtn = "Chercher"
    override val profileFavMusicTitleLabel = "Titre de la musique"
    override val profileFavMusicArtistLabel = "Artiste"
    override val profileFavMusicUseSpotifyBtn = "Utiliser l'écoute Spotify en cours"
    override val profileFavMusicClearBtn = "Retirer"
    override val profileFavMusicNoResults = "Aucun titre trouvé."
    override val lbTitle = "Classement mondial"
    override val lbSubtitle = "Reset quotidien à 00:00 UTC+1"
    override val lbPeriodDay = "Jour"
    override val lbPeriodMonth = "Mois"
    override val lbPeriodYear = "Année"
    override val lbPeriodAll = "Toujours"
    override val lbSeasonPrefix = "Saison"
    override val lbAllTimeLabel = "Historique mondial"
    override val lbDailySectionTitle = "Classement du jour"
    override val lbAllTimeSectionTitle = "Points depuis toujours"
    override val lbTotalPointsRankLabel: (Long, Int) -> String = { pts, rank ->
        if (rank > 0) "Total : $pts pts (#$rank)" else "Total : $pts pts"
    }
    override val lbEmptyTitle = "Aucun cliché sur cette période"
    override val lbEmptySub = "Capturez la Lune maintenant pour inscrire votre nom en tête !"
    override val lbLoadErrorTitle = "Chargement impossible"
    override val lbYouBadge = "VOUS"
    override val lbPremsBadge = "PREMS"
    override val lbMoonsCount: (Int, Int) -> String = { wins, count -> "$wins× Prems • $count lunes" }
    override val lbSearchPlaceholder = "Rechercher un joueur par pseudo…"
    override val lbSearchResultsHeader: (Int) -> String = { n -> "$n joueur${if (n > 1) "s" else ""} trouvé${if (n > 1) "s" else ""}" }
    override val lbSearchNoResult = "Aucun joueur trouvé avec ce pseudo."
    override val lbSearchTapForCard = "Voir sa carte complète"
    override val lbUnrankedEmptyTitle = "Aucun classement pour le moment"
    override val lbUnrankedEmptySub = "Aucun joueur n'a encore de points sur cette période. Capturez la Lune pour ouvrir le classement !"
    override val lbArchiveLiveBadge = "EN COURS"
    override val lbArchiveClosedBadge = "CLÔTURÉ"
    override val lbArchivePickerTitleMonth = "Choisir un mois"
    override val lbArchivePickerTitleYear = "Choisir une année"
    override val lbArchiveMonthlyRecapTitle = "Récap des mois précédents"
    override val lbArchiveYearlyRecapTitle = "Récap des années précédentes"
    override val lbArchiveHallOfFameTitle = "Palmarès mensuel & annuel"
    override val lbArchiveNoWinner = "Aucun joueur classé"
    override val lbArchiveNoPastMonths = "Dès qu'un mois se termine, son classement et son Prems apparaîtront ici automatiquement."
    override val lbArchiveNoPastYears = "Dès qu'une année se termine, son classement et son Prems apparaîtront ici automatiquement."
    override val lbArchiveBackToCurrentMonth = "Revenir au mois en cours"
    override val lbArchiveBackToCurrentYear = "Revenir à l'année en cours"
    override val lbArchivePrevCd = "Période précédente"
    override val lbArchiveNextCd = "Période suivante"
    override val lbArchiveChoosePeriodCd = "Choisir une période"
    override val lbArchiveWinnerStats: (Long, Int, Int) -> String = { pts, wins, count -> "$pts pts • $wins× Prems • $count lunes" }
    override val lbArchiveViewRanking = "Voir"
    override val playerCardBadge = "CARTE JOUEUR"
    override val playerCardFeaturedTrophy = "Succès mis en avant"
    override val playerCardNoTrophy = "Aucun succès mis en avant pour l'instant."
    override val playerCardBioEmpty = "Ce chasseur lunaire n'a pas encore écrit de bio."
    override val playerCardStatCaptures = "Lunes"
    override val playerCardStatPrems = "Prems #1"
    override val playerCardStatStreak = "Meilleure série"
    override val playerCardStatBestRank = "Meilleur rang"
    override val playerCardStatLunar = "Pts lunaires"
    override val playerCardStatTrophies = "Trophées"
    override val playerCardMusicListening = "Écoute en direct (appuyer pour l'extrait)"
    override val playerCardFavMusicTitle = "Musique préférée (appuyer pour l'extrait)"
    override val trophiesTitle = "Trophées"
    override val trophiesSubtitle = "Vos exploits lunaires"
    override val trophiesUnlocked = "débloqués"
    override val trophiesCollectionPct: (Int) -> String = { pct -> "$pct% de la collection lunaire" }
    override val trophiesStatsLine: (Long, Long, Long) -> String = { cap, wins, streak -> "$cap lunes • $wins× Prems • Record : $streak j" }
    override val trophiesBestRank: (Long) -> String = { r -> "Meilleur rang mondial : #$r" }
    override val trophiesStatusUnlocked = "Statut : Débloqué"
    override val trophiesStatusLocked: (Int) -> String = { pct -> "Statut : Verrouillé • Progression $pct%" }
    override val trophiesFilterAll = "Tous"
    override val trophiesFilterUnlocked = "Débloqués"
    override val trophiesFilterLocked = "Verrouillés"
    override val camHintAnyTime = "Lune jour ou nuit • Centrer dans le viseur"
    override val camPermissionTitle = "Accès à la caméra requis"
    override val camPermissionBody = "Prems utilise uniquement votre appareil photo en direct pour capturer la Lune à toute heure et lancer l'analyse."
    override val camPermissionCta = "Autoriser la caméra"
    override val camVerifying = "Analyse de la Lune…"
    override val camVerifyingSub = "Vérification jour/nuit, phase et netteté"
    override val camAcceptedTitle = "Lune confirmée !"
    override val camRejectedTitle = "Recalé — Pas la Lune"
    override val camPenaltyApplied: (Long, Long) -> String = { deducted, total -> "-$deducted pts appliqués (score : $total pts)" }
    override val camPenaltyFloorZero = "0 pt retiré — plancher atteint (0 pt)"
    override val camConfidence: (Int) -> String = { c -> "Fiabilité analyse : $c%" }
    override val camRankLabel = "RANG"
    override val camClarityLabel = "NETTETE"
    override val camPointsLabel = "POINTS"
    override val camTrophiesUnlockedHeader = "TROPHÉES DÉBLOQUÉS"
    override val camReportProblemBtn = "Signaler un problème (vraie Lune)"
    override val camReportDialogTitle = "Signaler une erreur d'analyse"
    override val camReportDialogBody = "Si vous avez vraiment pris la Lune en photo, envoyez-la à un administrateur. S'il confirme, vos points seront remboursés et votre capture validée."
    override val camReportNoteLabel = "Explication (optionnel)"
    override val camReportSubmit = "Envoyer à l'admin"
    override val camReportSentTitle = "Signalement envoyé !"
    override val camReportSentBody = "Un administrateur va examiner votre photo sous peu."
    override val camRetry = "Réessayer"
    override val camDone = "Voir le classement"
    override val camSubmitError = "Échec de l'enregistrement"
    override val settingsTitle = "Paramètres & Profil"
    override val settingsLanguageTitle = "Langue"
    override val settingsNotifTitle = "Notifications quotidiennes"
    override val settingsNotifDesc = "Rappel chaque jour pour être le premier à photographier la Lune."
    override val settingsTimeLabel = "Heures des rappels"
    override val settingsAddReminderBtn = "Ajouter un rappel"
    override val settingsReminderCountLabel: (Int) -> String = { count -> "$count / 12" }
    override val settingsPickTimeTitle = "Choisir l'heure et la minute"
    override val settingsReminderDuplicateMsg = "Ce rappel existe déjà."
    override val settingsReminderLimitMsg = "Maximum 12 rappels configurés."
    override val settingsTestNotif = "Envoyer un rappel test"
    override val settingsNotifSent = "Notification envoyée !"
    override val settingsNotifPermNeeded = "Autorisez les notifications dans les réglages."
    override val settingsNotifDisabledWarningDesc = "Les notifications sont bloquées par Android : autorisez-les pour recevoir les rappels en quittant l'app."
    override val settingsNotifGrantBtn = "Autoriser"
    override val settingsExactAlarmWarningDesc = "Pour recevoir vos rappels à la minute exacte quand l'app est fermée, autorisez « Alarmes et rappels »."
    override val settingsExactAlarmGrantBtn = "Activer"
    override val settingsReminderScheduledToast: (String, Boolean) -> String = { time, tomorrow ->
        if (tomorrow) "Prochain rappel programmé demain à $time" else "Prochain rappel programmé à $time"
    }
    override val settingsTestBgNotifBtn = "Tester hors app (10 s)"
    override val settingsTestBgNotifScheduledToast: (String) -> String = { mode ->
        "Test programmé dans 10 s ($mode) — ferme l'app maintenant !"
    }
    override val settingsNotifDiagTitle = "Diagnostic arrière-plan"
    override val settingsNotifDiagNotifPerm = "Notifications système"
    override val settingsNotifDiagDailyChannel = "Canal rappels (bannière)"
    override val settingsNotifDiagEventsChannel = "Canal événements"
    override val settingsNotifDiagExactAlarms = "Alarmes exactes"
    override val settingsNotifDiagBattery = "Batterie non restreinte"
    override val settingsNotifDiagOk = "OK"
    override val settingsNotifDiagFix = "Régler"
    override val settingsNotifDiagNextLabel: (String, String) -> String = { time, mode ->
        "Prochaine alarme : $time ($mode)"
    }
    override val settingsNotifDiagLastLabel: (String, String) -> String = { time, source ->
        "Dernier déclenchement : $time ($source)"
    }
    override val settingsNotifDiagForceStopNote = "Évite « Forcer l'arrêt » dans Android : cela coupe les alarmes jusqu'à la réouverture."
    override val settingsDisplayName = "Nom de joueur"
    override val settingsAdminSection = "Accès administrateur"
    override val settingsAdminActive = "Onglet Admin débloqué — gérez les signalements, photos, événements et bannissements depuis la barre de navigation."
    override val settingsAdminCodeLabel = "Code admin"
    override val settingsAdminUnlockBtn = "Activer"
    override val settingsAdminOpenPanelBtn = "Aller à l'onglet Admin"
    override val settingsAdminWrongCode = "Code admin incorrect."
    override val settingsAdminUnlockedMsg = "Code valide ! L'onglet Admin est maintenant disponible."
    override val settingsSave = "Enregistrer"
    override val settingsSignOut = "Se déconnecter"
    override val adminTitle = "Console admin"
    override val adminSubtitle = "Modération, photos, événements et joueurs"
    override val adminTabReports = "Signalements"
    override val adminTabPhotos = "Photos"
    override val adminTabEvents = "Événements"
    override val adminTabPlayers = "Joueurs"
    override val adminEmptyTitle = "Aucun signalement en attente"
    override val adminEmptySub = "Tout est à jour ! Revenez plus tard."
    override val adminPhotosEmptyTitle = "Aucune photo postée"
    override val adminPhotosEmptySub = "Les photos validées des joueurs apparaîtront ici."
    override val adminPhotoDeletedMsg = "Photo supprimée."
    override val adminDeletePhotoBtn = "Supprimer"
    override val adminAnalysisLabel = "Analyse"
    override val adminApproveBtn = "Approuver"
    override val adminRejectBtn = "Refuser"
    override val adminNoteLabel = "Note admin (optionnel)"
    override val adminPenaltyRefundLabel: (Long) -> String = { pts -> "Pénalité à rembourser : +$pts pts" }
    override val adminApprovedMsg = "Signalement approuvé et points remboursés !"
    override val adminRejectedMsg = "Signalement refusé."
    override val adminCreateEventBtn = "Nouvel événement"
    override val adminEventDialogTitle = "Organiser un événement"
    override val adminEventTitleLabel = "Titre de l'événement"
    override val adminEventDescLabel = "Description / règles"
    override val adminEventBonusLabel = "Points bonus (0–25)"
    override val adminEventStatusActive = "ACTIF"
    override val adminEventStatusEnded = "TERMINÉ"
    override val adminEventEndBtn = "Terminer"
    override val adminEventReopenBtn = "Réactiver"
    override val adminEventDeleteBtn = "Supprimer"
    override val adminEventsEmptyTitle = "Aucun événement"
    override val adminEventsEmptySub = "Créez un événement spécial visible par tous les joueurs."
    override val adminEventCreatedMsg = "Événement publié !"
    override val adminEventUpdatedMsg = "Événement mis à jour."
    override val adminEventDeletedMsg = "Événement supprimé."
    override val adminPlayersSearchLabel = "Rechercher un joueur"
    override val adminPlayerActive = "Actif"
    override val adminPlayerBannedPerm = "BANNI DÉFINITIVEMENT"
    override val adminPlayerBannedTemp: (String) -> String = { date -> "BAN TEMP. jusqu'au $date" }
    override val adminBanTempBtn = "Ban temp."
    override val adminBanPermBtn = "Ban perm."
    override val adminUnbanBtn = "Débannir"
    override val adminBanDialogTempTitle = "Bannissement temporaire"
    override val adminBanDialogPermTitle = "Bannissement définitif"
    override val adminBanDurationLabel = "Durée de la suspension"
    override val adminBanReasonLabel = "Motif (optionnel)"
    override val adminBanAppliedMsg = "Sanction appliquée — joueur retiré des classements."
    override val adminUnbannedMsg = "Joueur débanni et rétabli dans les classements."
    override val adminBanConfirmBtn = "Bannir"
    override val adminDur1h = "1h"
    override val adminDur24h = "24h"
    override val adminDur7d = "7j"
    override val adminDur30d = "30j"
    override val adminQuickBanBtn = "Bannir un joueur"
    override val adminModerationTitle = "Modération Admin"
    override val adminBanNoPlayersFound = "Aucun joueur trouvé"
    override val adminPointsBtn = "Give / Points"
    override val adminPointsDialogTitle: (String) -> String = { name -> "Give & Points — $name" }
    override val adminLunarPointsLabel = "Points lunaires"
    override val adminRankingPointsLabel = "Points de classement"
    override val adminPointsUpdatedMsg: (Long, Long) -> String = { lun, rank -> "Points mis à jour : $lun pts lun. • $rank pts class." }
    override val adminPointsCurrentLabel: (Long, Long) -> String = { lun, rank -> "Actuel : $lun pts lun. • $rank pts class." }
    override val adminPointsPreviewLabel: (Long, Long) -> String = { lun, rank -> "Nouveau solde : $lun pts lun. • $rank pts class." }
    override val adminCustomAmountLabel = "Montant personnalisé"
    override val adminApplyPointsBtn = "Appliquer"
    override val adminGiveCosmeticsTitle = "Give cosmétiques (Boutique)"
    override val adminGiveAllShopBtn = "Tout débloquer (Boutique)"
    override val adminGiveShopSuccessMsg: (Int) -> String = { count -> "Give réussi : $count cosmétique(s) débloqué(s) !" }
    override val adminGiveItemBtn = "Give"
    override val adminGiveSearchItemLabel = "Rechercher un cosmétique à give"
    override val settingsSpotifyTitle = "Spotify"
    override val settingsSpotifySubtitle = "Partagez la musique que vous écoutez en direct avec les autres joueurs."
    override val settingsSpotifyBonusBadge = "+10 pts lunaires"
    override val settingsSpotifyBonusClaimedBadge = "Bonus +10 reçu"
    override val settingsSpotifyConnectBtn = "Relier mon Spotify"
    override val settingsSpotifyDisconnectBtn = "Délier Spotify"
    override val settingsSpotifyRefreshBtn = "Actualiser le titre"
    override val settingsSpotifyConnectedAs: (String) -> String = { name -> "Connecté en tant que $name" }
    override val settingsSpotifyListeningLabel = "En écoute"
    override val settingsSpotifyNothingPlaying = "Aucune lecture en cours"
    override val settingsSpotifyLinkedBonusMsg = "Spotify relié ! +10 points lunaires ajoutés."
    override val settingsSpotifyLinkedMsg = "Spotify relié ! Votre titre en cours est partagé."
    override val settingsSpotifyDisconnectedMsg = "Spotify délié."
    override val settingsSpotifyConfigMissing = "Spotify n'est pas configuré : ajoutez SPOTIFY_CLIENT_ID (redirection prems://spotify-callback) dans les Secrets d'AI Studio."
    override val settingsSpotifyAuthError = "Connexion Spotify impossible. Réessayez."
    override val settingsSpotifySyncedMsg = "Titre Spotify mis à jour."
    override val spotifyTrackListenerSubtitle: (String) -> String = { name -> "Écouté en direct par $name" }
    override val spotifyFavTrackSubtitle: (String) -> String = { name -> "Musique préférée de $name" }
    override val spotifyPreviewPlayBtn = "Écouter l'extrait"
    override val spotifyPreviewPauseBtn = "Arrêter l'extrait"
    override val spotifyPreviewUnavailable = "Extrait audio indisponible pour ce titre."
    override val spotifyOpenInAppBtn = "Ouvrir dans Spotify"
    override val eventSeasonalBadge = "ÉVÉNEMENT SAISONNIER"
    override val eventNotifAdminPrefix = "Événement spécial :"
    override val eventNotifSeasonalPrefix = "Événement saisonnier :"
    override val adminSeasonalSectionTitle = "Événements saisonniers automatiques"
    override val notifTitle = "La Lune vous attend !"
    override val notifBody = "Prenez la Lune en photo maintenant et tentez de décrocher le titre Prems du jour (reset 00:00 UTC+1)."
    override val shopTitle = "Boutique lunaire"
    override val shopSubtitle = "Dépensez vos points lunaires en cosmétiques exclusifs — nouveaux objets ajoutés régulièrement !"
    override val shopFilterAll = "Tout"
    override val shopFilterBackdrops = "Arrière-plans"
    override val shopFilterThemes = "Thèmes de carte"
    override val shopFilterAvatars = "Icônes"
    override val shopBuyBtn: (Long) -> String = { price -> "Débloquer ($price lun.)" }
    override val shopEquipBtn = "Équiper"
    override val shopEquippedBadge = "Équipé"
    override val shopAlreadyOwnedBadge = "Déjà débloqué"
    override val shopPurchasedMsg: (String) -> String = { title -> "$title débloqué et équipé !" }
    override val shopEquippedMsg: (String) -> String = { title -> "$title équipé dans votre casier !" }
    override val shopNotEnoughPoints: (Long) -> String = { price -> "Il vous faut $price points lunaires pour cet objet." }
    override val shopNotOwnedError = "Débloquez d'abord cet objet dans la boutique."
    override val shopSoonTitle = "Prochainement dans la boutique"
    override val shopSoonSubtitle = "De nouveaux arrière-plans, cadres et effets arriveront petit à petit !"
    override val shopItemTitle: (ShopItemDefinition) -> String = { item ->
        when (item.category) {
            ShopItemCategory.BACKDROP -> when (item.id) {
                "backdrop_nebula" -> "Fond Nébuleuse Bleue"
                "backdrop_aurora" -> "Fond Aurore Boréale"
                "backdrop_galaxy" -> "Fond Galaxie Pourpre"
                "backdrop_eclipse" -> "Fond Éclipse Rouge"
                "backdrop_golden" -> "Fond Or Solaire"
                else -> item.id
            }
            ShopItemCategory.CARD_THEME -> CosmeticsCatalog.themeByKey(item.cosmeticKey).label(AppLanguage.FR)
            ShopItemCategory.CARD_FRAME -> CosmeticsCatalog.frameByKey(item.cosmeticKey).label(AppLanguage.FR)
            ShopItemCategory.AVATAR_ICON -> CosmeticsCatalog.exclusiveAvatarByKey(item.cosmeticKey)?.label(AppLanguage.FR) ?: item.cosmeticKey
        }
    }
    override val shopItemCategoryLabel: (ShopItemCategory) -> String = { cat ->
        when (cat) {
            ShopItemCategory.BACKDROP -> "Arrière-plan de l'app"
            ShopItemCategory.CARD_THEME -> "Thème de carte"
            ShopItemCategory.CARD_FRAME -> "Cadre lumineux"
            ShopItemCategory.AVATAR_ICON -> "Icône de profil"
        }
    }
    override val backdropName: (AppBackdrop) -> String = { bg ->
        when (bg) {
            AppBackdrop.MIDNIGHT -> "Nuit Originelle"
            AppBackdrop.NEBULA -> "Nébuleuse Bleue"
            AppBackdrop.AURORA -> "Aurore Boréale"
            AppBackdrop.GALAXY -> "Galaxie Pourpre"
            AppBackdrop.ECLIPSE -> "Éclipse Rouge"
            AppBackdrop.GOLDEN -> "Or Solaire"
        }
    }
    override val lockerTitle = "Casier & Profil"
    override val lockerSubtitle = "Personnalisez l'arrière-plan de l'app, votre carte, photo, bio, musique préférée, succès, pseudo et pays."
    override val lockerTabAll = "Tout"
    override val lockerTabBackdrop = "Fonds d'app"
    override val lockerTabCard = "Carte & Bio"
    override val lockerTabAvatar = "Avatar"
    override val lockerTabMusicTrophy = "Musique & Succès"
    override val lockerTabIdentity = "Pseudo & Pays"
    override val lockerAppBackdropLabel = "Arrière-plan de l'application & du profil"
    override val lockerCountryLabel = "Pays affiché sur la carte mondiale"
    override val lockerCountryAutoBtn = "Détecter automatiquement"
    override val lockerShopLockedHint: (Long) -> String = { price -> "$price lun. (Boutique)" }
    override val worldMapButtonLabel: (Int) -> String = { count -> "Carte mondiale ce soir ($count pays)" }
    override val worldMapTitle = "Carte mondiale en direct"
    override val worldMapSubtitle = "Pays d'où les joueurs ont pris la Lune ce soir (pays uniquement)"
    override val worldMapEmptyTitle = "Aucune capture ce soir"
    override val worldMapEmptySub = "Soyez le premier pays à allumer la carte mondiale ce soir !"
    override val worldMapCapturesCount: (Int) -> String = { n -> "$n capture${if (n > 1) "s" else ""}" }
    override val worldMapCountriesCount: (Int) -> String = { n -> "$n pays actif${if (n > 1) "s" else ""}" }
    override val worldMapPrivacyHint = "Confidentialité : seul le pays est affiché, jamais votre position exacte."
    override val settingsDeleteAccountBtn = "Supprimer mon compte"
    override val settingsDeleteAccountTitle = "Supprimer définitivement le compte ?"
    override val settingsDeleteAccountBody = "Votre profil, vos points, vos captures, vos trophées et vos préférences seront supprimés définitivement. Cette action est irréversible."
    override val settingsDeleteAccountConfirmBtn = "Supprimer"
    override val settingsDeleteAccountReauthMsg = "Par sécurité, déconnectez-vous puis reconnectez-vous avant de supprimer votre compte."
    override val cancel = "Annuler"
    override val confirm = "Confirmer"
    override val close = "Fermer"
    override val youSuffix = " (Vous)"
    override val dayShort = "j"
    override val back = "Retour"
}

object EnglishStrings : AppStrings {
    override val language = AppLanguage.EN
    override val navHome = "Home"
    override val navLeaderboard = "Rankings"
    override val navShop = "Shop"
    override val navTrophies = "Trophies"
    override val navAdmin = "Admin"
    override val authTagline = "DAILY MOON RACE • RESET 00:00 UTC+1"
    override val authTitle = "Be the first.\nSnap the Moon."
    override val authSubtitle = "Photograph the Moon live at any hour of day or night. Every shot is analyzed and the first valid capture wins Prems!"
    override val authGoogleCta = "Continue with Google"
    override val authLoading = "Signing in…"
    override val authPerkCamera = "Day & night photo analysis (-10 pts if rejected)"
    override val authPerkLeaderboard = "Global daily / monthly / yearly / all-time rankings"
    override val homeGreetingPrefix = "Hello,"
    override val homeDefaultPlayer = "Moon Hunter"
    override val homeRaceLive = "LIVE RACE • UTC+1"
    override val homeValidatedPill = "VERIFIED"
    override val homeNextResetLabel = "00:00 UTC+1 reset in"
    override val homeHeroDayNightTitle = "Capture the Moon,\nday or night."
    override val homeCaptureCta = "Snap the Moon"
    override val homeAlreadyCaptured = "Today's Moon verified"
    override val homeAlreadyCapturedSub = "Nice! Come back at 00:00 UTC+1 for the next race."
    override val homePremsNumberOne = "PREMS! #1 Worldwide"
    override val homeRankedToday: (Int) -> String = { rank -> "You are ranked #$rank today." }
    override val homePodiumTitle = "Today's Top 3"
    override val homePodiumEmptyTitle = "The #1 Prems spot is open!"
    override val homePodiumEmptySub = "Snap the Moon at any hour to take the daily lead."
    override val homeSeeAll = "See all"
    override val homeStatStreak = "Streak"
    override val homeStatPrems = "Prems Wins"
    override val homeStatPoints = "Points"
    override val homeAnyHourHint = "Live camera only • 24/7 • -10 pts if rejected"
    override val homeActiveEventBadge = "LIVE EVENT"
    override val homeEventBonusLabel: (Long) -> String = { pts -> "+$pts bonus pts" }
    override val homeBannedPermTitle = "Account permanently banned"
    override val homeBannedTempTitle = "Account temporarily suspended"
    override val homeBannedUntilLabel: (String) -> String = { date -> "Ends on $date" }
    override val homeBannedReasonLabel: (String) -> String = { reason -> "Reason: $reason" }
    override val homeMaxOnePhotoReached = "Limit of 1 Moon photo per day reached. Come back at 00:00 UTC+1!"
    override val homeStatLunarPoints = "Lunar pts"
    override val homeStreakBonusHint: (Int) -> String = { left -> "Streak: +2 lunar pts in ${left}d" }
    override val lunarPointsBalance: (Long) -> String = { pts -> "$pts lunar pts" }
    override val camLunarPointsEarned: (Long) -> String = { pts -> "+$pts lunar pt" }
    override val camStreakBonusLunar: (Long, Int) -> String = { bonus, streak -> "+$bonus streak bonus (${streak}d)!" }
    override val profileWelcomeTitle = "Customize your profile"
    override val profileWelcomeSubtitle = "Your icon, photo, and username can be changed for free anytime."
    override val profileEditTitle = "Edit profile"
    override val profileEditSubtitle = "Icon, photo, username, and card are free to edit anytime."
    override val profileFreeBadge = "Free"
    override val profileCostBadge: (Long) -> String = { cost -> "Name: $cost lunar pts" }
    override val profileChooseIconLabel = "Profile icon or photo"
    override val profileSaveFreeBtn = "Save"
    override val profileSavePaidBtn: (Long) -> String = { cost -> "Save (-$cost lunar pts)" }
    override val profileSkipForNow = "Later"
    override val profileNeedMoreLunarPoints: (Long, Long) -> String = { cur, cost -> "You need $cost lunar points to change your name ($cur / $cost). Your icon or photo can still be changed for free!" }
    override val profileEditBtnLabel = "Edit profile"
    override val profileEditSavedFree = "Profile updated!"
    override val profileEditSavedPaid = "Name updated (-60 lunar pts)."
    override val profileEditNotEnoughPoints = "Not enough lunar points (60 required to change name)."
    override val profileFreeAvatarBadge = "Free • anytime"
    override val profileImportPhotoBtn = "Import my photo"
    override val profileRemovePhotoBtn = "Remove photo"
    override val profileSaveAvatarOnlyBtn = "Save icon (free)"
    override val profileAvatarUpdatedFree = "Profile icon updated!"
    override val profilePhotoImportError = "Could not import this photo."
    override val profileNameFreeBadge = "First name free"
    override val profileNamePaidBadge: (Long) -> String = { cost -> "$cost lunar pts" }
    override val profileCardSectionTitle = "Player card customization"
    override val profileCardThemeLabel = "Card theme (free)"
    override val profileCardBioLabel = "Card bio (max 100 chars)"
    override val profileCardBioHint = "E.g. Chasing midnight eclipses..."
    override val profileCardTrophyLabel = "Featured trophy on your card"
    override val profileCardTrophyNone = "No featured trophy"
    override val profileCardTrophyNoneUnlocked = "Unlock at least one trophy to showcase it on your card!"
    override val profileSaveChangesFreeBtn = "Save changes (free)"
    override val cardThemeName: (CardTheme) -> String = { theme ->
        when (theme) {
            CardTheme.GOLD -> "Lunar Gold"
            CardTheme.CYAN -> "Nebula Cyan"
            CardTheme.EMERALD -> "Aurora Mint"
            CardTheme.VIOLET -> "Cosmic Violet"
            CardTheme.CRIMSON -> "Blood Moon"
            CardTheme.ECLIPSE -> "Polar Eclipse"
            CardTheme.AURORA -> "Boreal Veil"
            CardTheme.SUPERNOVA -> "Solar Supernova"
        }
    }
    override val profileFavMusicLabel = "Favorite music track (free)"
    override val profileFavMusicSearchHint = "Search song or artist…"
    override val profileFavMusicSearchBtn = "Search"
    override val profileFavMusicTitleLabel = "Track title"
    override val profileFavMusicArtistLabel = "Artist"
    override val profileFavMusicUseSpotifyBtn = "Use current Spotify track"
    override val profileFavMusicClearBtn = "Clear"
    override val profileFavMusicNoResults = "No tracks found."
    override val lbTitle = "World Rankings"
    override val lbSubtitle = "Daily reset at 00:00 UTC+1"
    override val lbPeriodDay = "Day"
    override val lbPeriodMonth = "Month"
    override val lbPeriodYear = "Year"
    override val lbPeriodAll = "All-time"
    override val lbSeasonPrefix = "Season"
    override val lbAllTimeLabel = "All-time global"
    override val lbDailySectionTitle = "Today's Ranking"
    override val lbAllTimeSectionTitle = "All-Time Points Ranking"
    override val lbTotalPointsRankLabel: (Long, Int) -> String = { pts, rank ->
        if (rank > 0) "Total: $pts pts (#$rank)" else "Total: $pts pts"
    }
    override val lbEmptyTitle = "No captures for this period"
    override val lbEmptySub = "Snap the Moon now to claim the top spot!"
    override val lbLoadErrorTitle = "Could not load"
    override val lbYouBadge = "YOU"
    override val lbPremsBadge = "PREMS"
    override val lbMoonsCount: (Int, Int) -> String = { wins, count -> "$wins× Prems • $count moons" }
    override val lbSearchPlaceholder = "Search any player by username…"
    override val lbSearchResultsHeader: (Int) -> String = { n -> "$n player${if (n > 1) "s" else ""} found" }
    override val lbSearchNoResult = "No player matched that username."
    override val lbSearchTapForCard = "Tap to view full card"
    override val lbUnrankedEmptyTitle = "No ranking yet"
    override val lbUnrankedEmptySub = "No player has scored points in this period yet. Snap the Moon to open the rankings!"
    override val lbArchiveLiveBadge = "LIVE"
    override val lbArchiveClosedBadge = "CLOSED"
    override val lbArchivePickerTitleMonth = "Choose a month"
    override val lbArchivePickerTitleYear = "Choose a year"
    override val lbArchiveMonthlyRecapTitle = "Previous months recap"
    override val lbArchiveYearlyRecapTitle = "Previous years recap"
    override val lbArchiveHallOfFameTitle = "Monthly & yearly champions"
    override val lbArchiveNoWinner = "No ranked player"
    override val lbArchiveNoPastMonths = "Once a month ends, its final ranking and Prems winner will appear here automatically."
    override val lbArchiveNoPastYears = "Once a year ends, its final ranking and Prems winner will appear here automatically."
    override val lbArchiveBackToCurrentMonth = "Back to current month"
    override val lbArchiveBackToCurrentYear = "Back to current year"
    override val lbArchivePrevCd = "Previous period"
    override val lbArchiveNextCd = "Next period"
    override val lbArchiveChoosePeriodCd = "Choose period"
    override val lbArchiveWinnerStats: (Long, Int, Int) -> String = { pts, wins, count -> "$pts pts • $wins× Prems • $count moons" }
    override val lbArchiveViewRanking = "View"
    override val playerCardBadge = "PLAYER CARD"
    override val playerCardFeaturedTrophy = "Featured Trophy"
    override val playerCardNoTrophy = "No featured trophy selected yet."
    override val playerCardBioEmpty = "This moon hunter hasn't added a bio yet."
    override val playerCardStatCaptures = "Moons"
    override val playerCardStatPrems = "Prems #1"
    override val playerCardStatStreak = "Best streak"
    override val playerCardStatBestRank = "Best rank"
    override val playerCardStatLunar = "Lunar pts"
    override val playerCardStatTrophies = "Trophies"
    override val playerCardMusicListening = "Listening live (tap for preview)"
    override val playerCardFavMusicTitle = "Favorite track (tap for preview)"
    override val trophiesTitle = "Trophies"
    override val trophiesSubtitle = "Your lunar achievements"
    override val trophiesUnlocked = "unlocked"
    override val trophiesCollectionPct: (Int) -> String = { pct -> "$pct% of lunar collection" }
    override val trophiesStatsLine: (Long, Long, Long) -> String = { cap, wins, streak -> "$cap moons • $wins× Prems • Best: ${streak}d" }
    override val trophiesBestRank: (Long) -> String = { r -> "Best world rank: #$r" }
    override val trophiesStatusUnlocked = "Status: Unlocked"
    override val trophiesStatusLocked: (Int) -> String = { pct -> "Status: Locked • Progress $pct%" }
    override val trophiesFilterAll = "All"
    override val trophiesFilterUnlocked = "Unlocked"
    override val trophiesFilterLocked = "Locked"
    override val camHintAnyTime = "Day or night Moon • Center inside reticle"
    override val camPermissionTitle = "Camera access required"
    override val camPermissionBody = "Prems uses your live camera only to snap the Moon at any hour and analyze your shot."
    override val camPermissionCta = "Allow camera"
    override val camVerifying = "Analyzing the Moon…"
    override val camVerifyingSub = "Checking day/night visibility, phase & clarity"
    override val camAcceptedTitle = "Moon confirmed!"
    override val camRejectedTitle = "Rejected — Not the Moon"
    override val camPenaltyApplied: (Long, Long) -> String = { deducted, total -> "-$deducted pts applied (score: $total pts)" }
    override val camPenaltyFloorZero = "0 pts removed — floor reached (0 pts)"
    override val camConfidence: (Int) -> String = { c -> "Analysis confidence: $c%" }
    override val camRankLabel = "RANK"
    override val camClarityLabel = "CLARITY"
    override val camPointsLabel = "POINTS"
    override val camTrophiesUnlockedHeader = "TROPHIES UNLOCKED"
    override val camReportProblemBtn = "Report issue (real Moon)"
    override val camReportDialogTitle = "Report analysis mistake"
    override val camReportDialogBody = "If you really photographed the Moon, send it to an admin. If confirmed, your points are refunded and your capture counts."
    override val camReportNoteLabel = "Explanation (optional)"
    override val camReportSubmit = "Send to admin"
    override val camReportSentTitle = "Report submitted!"
    override val camReportSentBody = "An admin will review your photo shortly."
    override val camRetry = "Try again"
    override val camDone = "View rankings"
    override val camSubmitError = "Save failed"
    override val settingsTitle = "Settings & Profile"
    override val settingsLanguageTitle = "Language"
    override val settingsNotifTitle = "Daily notifications"
    override val settingsNotifDesc = "Daily reminder so you never miss the Moon race."
    override val settingsTimeLabel = "Reminder times"
    override val settingsAddReminderBtn = "Add reminder"
    override val settingsReminderCountLabel: (Int) -> String = { count -> "$count / 12" }
    override val settingsPickTimeTitle = "Pick hour & minute"
    override val settingsReminderDuplicateMsg = "This reminder already exists."
    override val settingsReminderLimitMsg = "Maximum 12 reminders reached."
    override val settingsTestNotif = "Send test reminder"
    override val settingsNotifSent = "Notification sent!"
    override val settingsNotifPermNeeded = "Allow notifications in system settings."
    override val settingsNotifDisabledWarningDesc = "Notifications are blocked by Android: allow them to receive reminders when you leave the app."
    override val settingsNotifGrantBtn = "Allow"
    override val settingsExactAlarmWarningDesc = "To receive reminders at the exact minute when the app is closed, allow \"Alarms & reminders\"."
    override val settingsExactAlarmGrantBtn = "Enable"
    override val settingsReminderScheduledToast: (String, Boolean) -> String = { time, tomorrow ->
        if (tomorrow) "Next reminder scheduled tomorrow at $time" else "Next reminder scheduled at $time"
    }
    override val settingsTestBgNotifBtn = "Test closed app (10s)"
    override val settingsTestBgNotifScheduledToast: (String) -> String = { mode ->
        "Test scheduled in 10s ($mode) — close the app now!"
    }
    override val settingsNotifDiagTitle = "Background diagnostics"
    override val settingsNotifDiagNotifPerm = "System notifications"
    override val settingsNotifDiagDailyChannel = "Reminders channel (banner)"
    override val settingsNotifDiagEventsChannel = "Events channel"
    override val settingsNotifDiagExactAlarms = "Exact alarms"
    override val settingsNotifDiagBattery = "Unrestricted battery"
    override val settingsNotifDiagOk = "OK"
    override val settingsNotifDiagFix = "Fix"
    override val settingsNotifDiagNextLabel: (String, String) -> String = { time, mode ->
        "Next alarm: $time ($mode)"
    }
    override val settingsNotifDiagLastLabel: (String, String) -> String = { time, source ->
        "Last trigger: $time ($source)"
    }
    override val settingsNotifDiagForceStopNote = "Avoid Android \"Force stop\": it disables alarms until you reopen the app."
    override val settingsDisplayName = "Player name"
    override val settingsAdminSection = "Admin access"
    override val settingsAdminActive = "Admin tab unlocked — manage reports, photos, events & bans from the navigation bar."
    override val settingsAdminCodeLabel = "Admin code"
    override val settingsAdminUnlockBtn = "Unlock"
    override val settingsAdminOpenPanelBtn = "Go to Admin tab"
    override val settingsAdminWrongCode = "Invalid admin code."
    override val settingsAdminUnlockedMsg = "Valid code! The Admin tab is now available."
    override val settingsSave = "Save"
    override val settingsSignOut = "Sign out"
    override val adminTitle = "Admin Console"
    override val adminSubtitle = "Moderation, photos, events & players"
    override val adminTabReports = "Reports"
    override val adminTabPhotos = "Photos"
    override val adminTabEvents = "Events"
    override val adminTabPlayers = "Players"
    override val adminEmptyTitle = "No pending reports"
    override val adminEmptySub = "Everything is reviewed! Check back later."
    override val adminPhotosEmptyTitle = "No posted photos yet"
    override val adminPhotosEmptySub = "Validated player captures will appear here."
    override val adminPhotoDeletedMsg = "Photo deleted."
    override val adminDeletePhotoBtn = "Delete"
    override val adminAnalysisLabel = "Analysis"
    override val adminApproveBtn = "Approve"
    override val adminRejectBtn = "Reject"
    override val adminNoteLabel = "Admin note (optional)"
    override val adminPenaltyRefundLabel: (Long) -> String = { pts -> "Penalty to refund: +$pts pts" }
    override val adminApprovedMsg = "Report approved & points refunded!"
    override val adminRejectedMsg = "Report rejected."
    override val adminCreateEventBtn = "New event"
    override val adminEventDialogTitle = "Organize an event"
    override val adminEventTitleLabel = "Event title"
    override val adminEventDescLabel = "Description / rules"
    override val adminEventBonusLabel = "Bonus points (0–25)"
    override val adminEventStatusActive = "ACTIVE"
    override val adminEventStatusEnded = "ENDED"
    override val adminEventEndBtn = "End"
    override val adminEventReopenBtn = "Reopen"
    override val adminEventDeleteBtn = "Delete"
    override val adminEventsEmptyTitle = "No events"
    override val adminEventsEmptySub = "Create a special event visible to all players."
    override val adminEventCreatedMsg = "Event published!"
    override val adminEventUpdatedMsg = "Event updated."
    override val adminEventDeletedMsg = "Event deleted."
    override val adminPlayersSearchLabel = "Search player"
    override val adminPlayerActive = "Active"
    override val adminPlayerBannedPerm = "PERMANENTLY BANNED"
    override val adminPlayerBannedTemp: (String) -> String = { date -> "TEMP BAN until $date" }
    override val adminBanTempBtn = "Temp ban"
    override val adminBanPermBtn = "Perm ban"
    override val adminUnbanBtn = "Unban"
    override val adminBanDialogTempTitle = "Temporary ban"
    override val adminBanDialogPermTitle = "Permanent ban"
    override val adminBanDurationLabel = "Suspension duration"
    override val adminBanReasonLabel = "Reason (optional)"
    override val adminBanAppliedMsg = "Ban applied — player removed from rankings."
    override val adminUnbannedMsg = "Player unbanned and restored to rankings."
    override val adminBanConfirmBtn = "Ban"
    override val adminDur1h = "1h"
    override val adminDur24h = "24h"
    override val adminDur7d = "7d"
    override val adminDur30d = "30d"
    override val adminQuickBanBtn = "Ban player"
    override val adminModerationTitle = "Admin Moderation"
    override val adminBanNoPlayersFound = "No players found"
    override val adminPointsBtn = "Give / Points"
    override val adminPointsDialogTitle: (String) -> String = { name -> "Give & Points — $name" }
    override val adminLunarPointsLabel = "Lunar points"
    override val adminRankingPointsLabel = "Ranking points"
    override val adminPointsUpdatedMsg: (Long, Long) -> String = { lun, rank -> "Updated: $lun lunar pts • $rank ranking pts" }
    override val adminPointsCurrentLabel: (Long, Long) -> String = { lun, rank -> "Current: $lun lunar pts • $rank ranking pts" }
    override val adminPointsPreviewLabel: (Long, Long) -> String = { lun, rank -> "New balance: $lun lunar pts • $rank ranking pts" }
    override val adminCustomAmountLabel = "Custom amount"
    override val adminApplyPointsBtn = "Apply"
    override val adminGiveCosmeticsTitle = "Give cosmetics (Shop)"
    override val adminGiveAllShopBtn = "Unlock all (Shop)"
    override val adminGiveShopSuccessMsg: (Int) -> String = { count -> "Granted $count cosmetic item(s)!" }
    override val adminGiveItemBtn = "Give"
    override val adminGiveSearchItemLabel = "Search cosmetic to give"
    override val settingsSpotifyTitle = "Spotify"
    override val settingsSpotifySubtitle = "Share the track you're currently listening to with other players."
    override val settingsSpotifyBonusBadge = "+10 lunar pts"
    override val settingsSpotifyBonusClaimedBadge = "+10 bonus claimed"
    override val settingsSpotifyConnectBtn = "Link my Spotify"
    override val settingsSpotifyDisconnectBtn = "Unlink Spotify"
    override val settingsSpotifyRefreshBtn = "Refresh track"
    override val settingsSpotifyConnectedAs: (String) -> String = { name -> "Connected as $name" }
    override val settingsSpotifyListeningLabel = "Now playing"
    override val settingsSpotifyNothingPlaying = "Nothing playing right now"
    override val settingsSpotifyLinkedBonusMsg = "Spotify linked! +10 lunar points awarded."
    override val settingsSpotifyLinkedMsg = "Spotify linked! Your active track is now shared."
    override val settingsSpotifyDisconnectedMsg = "Spotify unlinked."
    override val settingsSpotifyConfigMissing = "Spotify is not configured: add SPOTIFY_CLIENT_ID (redirect URI prems://spotify-callback) in AI Studio Secrets."
    override val settingsSpotifyAuthError = "Could not connect Spotify. Please try again."
    override val settingsSpotifySyncedMsg = "Spotify track refreshed."
    override val spotifyTrackListenerSubtitle: (String) -> String = { name -> "Listening live: $name" }
    override val spotifyFavTrackSubtitle: (String) -> String = { name -> "$name's favorite track" }
    override val spotifyPreviewPlayBtn = "Play preview"
    override val spotifyPreviewPauseBtn = "Stop preview"
    override val spotifyPreviewUnavailable = "Audio preview unavailable for this track."
    override val spotifyOpenInAppBtn = "Open in Spotify"
    override val eventSeasonalBadge = "SEASONAL EVENT"
    override val eventNotifAdminPrefix = "Special event:"
    override val eventNotifSeasonalPrefix = "Seasonal event:"
    override val adminSeasonalSectionTitle = "Pre-registered seasonal events"
    override val notifTitle = "The Moon awaits!"
    override val notifBody = "Snap the Moon now and claim today's Prems title (resets 00:00 UTC+1)."
    override val shopTitle = "Lunar Shop"
    override val shopSubtitle = "Spend lunar points on exclusive cosmetics — more items arriving gradually!"
    override val shopFilterAll = "All"
    override val shopFilterBackdrops = "Backdrops"
    override val shopFilterThemes = "Card Themes"
    override val shopFilterAvatars = "Icons"
    override val shopBuyBtn: (Long) -> String = { price -> "Unlock ($price lunar)" }
    override val shopEquipBtn = "Equip"
    override val shopEquippedBadge = "Equipped"
    override val shopAlreadyOwnedBadge = "Owned"
    override val shopPurchasedMsg: (String) -> String = { title -> "$title unlocked and equipped!" }
    override val shopEquippedMsg: (String) -> String = { title -> "$title equipped in your Locker!" }
    override val shopNotEnoughPoints: (Long) -> String = { price -> "You need $price lunar points for this item." }
    override val shopNotOwnedError = "Unlock this cosmetic in the Shop first."
    override val shopSoonTitle = "Coming soon to the Shop"
    override val shopSoonSubtitle = "New backdrops, badges, and cosmetics will arrive regularly!"
    override val shopItemTitle: (ShopItemDefinition) -> String = { item ->
        when (item.category) {
            ShopItemCategory.BACKDROP -> when (item.id) {
                "backdrop_nebula" -> "Blue Nebula Backdrop"
                "backdrop_aurora" -> "Northern Aurora Backdrop"
                "backdrop_galaxy" -> "Purple Galaxy Backdrop"
                "backdrop_eclipse" -> "Crimson Eclipse Backdrop"
                "backdrop_golden" -> "Solar Gold Backdrop"
                else -> item.id
            }
            ShopItemCategory.CARD_THEME -> CosmeticsCatalog.themeByKey(item.cosmeticKey).label(AppLanguage.EN)
            ShopItemCategory.CARD_FRAME -> CosmeticsCatalog.frameByKey(item.cosmeticKey).label(AppLanguage.EN)
            ShopItemCategory.AVATAR_ICON -> CosmeticsCatalog.exclusiveAvatarByKey(item.cosmeticKey)?.label(AppLanguage.EN) ?: item.cosmeticKey
        }
    }
    override val shopItemCategoryLabel: (ShopItemCategory) -> String = { cat ->
        when (cat) {
            ShopItemCategory.BACKDROP -> "App Backdrop"
            ShopItemCategory.CARD_THEME -> "Card Theme"
            ShopItemCategory.CARD_FRAME -> "Glowing Frame"
            ShopItemCategory.AVATAR_ICON -> "Profile Icon"
        }
    }
    override val backdropName: (AppBackdrop) -> String = { bg ->
        when (bg) {
            AppBackdrop.MIDNIGHT -> "Midnight Default"
            AppBackdrop.NEBULA -> "Blue Nebula"
            AppBackdrop.AURORA -> "Northern Aurora"
            AppBackdrop.GALAXY -> "Purple Galaxy"
            AppBackdrop.ECLIPSE -> "Crimson Eclipse"
            AppBackdrop.GOLDEN -> "Solar Gold"
        }
    }
    override val lockerTitle = "Profile Locker"
    override val lockerSubtitle = "Customize the app backdrop, your card theme, photo, bio, favorite song, featured trophy, name & country."
    override val lockerTabAll = "All"
    override val lockerTabBackdrop = "Backdrops"
    override val lockerTabCard = "Card & Bio"
    override val lockerTabAvatar = "Avatar"
    override val lockerTabMusicTrophy = "Music & Trophy"
    override val lockerTabIdentity = "Name & Country"
    override val lockerAppBackdropLabel = "App & profile backdrop"
    override val lockerCountryLabel = "Country shown on the world map"
    override val lockerCountryAutoBtn = "Auto-detect"
    override val lockerShopLockedHint: (Long) -> String = { price -> "$price lunar (Shop)" }
    override val worldMapButtonLabel: (Int) -> String = { count -> "Live world heatmap ($count countries)" }
    override val worldMapTitle = "Live World Heatmap"
    override val worldMapSubtitle = "Countries capturing the Moon tonight (country only)"
    override val worldMapEmptyTitle = "No captures tonight yet"
    override val worldMapEmptySub = "Be the first country to light up the Moon heatmap tonight!"
    override val worldMapCapturesCount: (Int) -> String = { n -> "$n capture${if (n > 1) "s" else ""}" }
    override val worldMapCountriesCount: (Int) -> String = { n -> "$n active countr${if (n > 1) "ies" else "y"}" }
    override val worldMapPrivacyHint = "Privacy: only your country is shared, never your exact location."
    override val settingsDeleteAccountBtn = "Delete my account"
    override val settingsDeleteAccountTitle = "Permanently delete account?"
    override val settingsDeleteAccountBody = "Your profile, points, moon captures, trophies, and preferences will be permanently deleted. This cannot be undone."
    override val settingsDeleteAccountConfirmBtn = "Delete"
    override val settingsDeleteAccountReauthMsg = "For security, please sign out and sign back in before deleting your account."
    override val cancel = "Cancel"
    override val confirm = "Confirm"
    override val close = "Close"
    override val youSuffix = " (You)"
    override val dayShort = "d"
    override val back = "Back"
}

object FinnishStrings : AppStrings {
    override val language = AppLanguage.FI
    override val navHome = "Koti"
    override val navLeaderboard = "Tulokset"
    override val navShop = "Kauppa"
    override val navTrophies = "Palkinnot"
    override val navAdmin = "Ylläpito"
    override val authTagline = "PÄIVITTÄINEN KUUKISA • NOLLAUS 00:00 UTC+1"
    override val authTitle = "Ole ensimmäinen.\nKuvaa Kuu."
    override val authSubtitle = "Kuvaa Kuu suoraan kameralla mihin vuorokaudenaikaan tahansa. Jokainen kuva analysoidaan ja ensimmäinen hyväksytty on Prems!"
    override val authGoogleCta = "Jatka Googlella"
    override val authLoading = "Kirjaudutaan…"
    override val authPerkCamera = "Päivä- ja yökuva-analyysi (-10 p jos hylätty)"
    override val authPerkLeaderboard = "Maailmanlaajuinen päivä / kk / vuosi / aina"
    override val homeGreetingPrefix = "Hei,"
    override val homeDefaultPlayer = "Kuunmetsästäjä"
    override val homeRaceLive = "KISA KÄYNNISSÄ • UTC+1"
    override val homeValidatedPill = "HYVÄKSYTTY"
    override val homeNextResetLabel = "00:00 UTC+1 nollaus:"
    override val homeHeroDayNightTitle = "Kuvaa Kuu,\npäivällä tai yöllä."
    override val homeCaptureCta = "Kuvaa Kuu"
    override val homeAlreadyCaptured = "Tämän päivän Kuu hyväksytty"
    override val homeAlreadyCapturedSub = "Hienoa! Palaa klo 00:00 UTC+1 seuraavaan kisaan."
    override val homePremsNumberOne = "PREMS! #1 maailmassa"
    override val homeRankedToday: (Int) -> String = { rank -> "Olet tänään sijalla #$rank." }
    override val homePodiumTitle = "Päivän Top 3"
    override val homePodiumEmptyTitle = "#1 Prems-paikka on vapaa!"
    override val homePodiumEmptySub = "Kuvaa Kuu milloin vain ja ota päivän kärkipaikka."
    override val homeSeeAll = "Näytä kaikki"
    override val homeStatStreak = "Putki"
    override val homeStatPrems = "Prems-voitot"
    override val homeStatPoints = "Pisteet"
    override val homeAnyHourHint = "Vain live-kamera • 24/7 • -10 p jos hylätty"
    override val homeActiveEventBadge = "KÄYNNISSÄ OLEVA TAPAHTUMA"
    override val homeEventBonusLabel: (Long) -> String = { pts -> "+$pts bonuspistettä" }
    override val homeBannedPermTitle = "Tili estetty pysyvästi"
    override val homeBannedTempTitle = "Tili estetty väliaikaisesti"
    override val homeBannedUntilLabel: (String) -> String = { date -> "Päättyy $date" }
    override val homeBannedReasonLabel: (String) -> String = { reason -> "Syy: $reason" }
    override val homeMaxOnePhotoReached = "Päivän enimmäismäärä (1 kuukuva) täynnä. Palaa klo 00:00 UTC+1!"
    override val homeStatLunarPoints = "Kuupisteet"
    override val homeStreakBonusHint: (Int) -> String = { left -> "Putki: +2 kuupistettä $left pv päästä" }
    override val lunarPointsBalance: (Long) -> String = { pts -> "$pts kuupistettä" }
    override val camLunarPointsEarned: (Long) -> String = { pts -> "+$pts kuupiste" }
    override val camStreakBonusLunar: (Long, Int) -> String = { bonus, streak -> "+$bonus putkibonus ($streak pv)!" }
    override val profileWelcomeTitle = "Muokkaa profiiliasi"
    override val profileWelcomeSubtitle = "Kuvake, oma kuva ja nimimerkki ovat aina ilmaisia vaihtaa."
    override val profileEditTitle = "Muokkaa profiilia"
    override val profileEditSubtitle = "Kuvake, kuva, nimimerkki ja kortti ovat aina ilmaisia muokata."
    override val profileFreeBadge = "Ilmainen"
    override val profileCostBadge: (Long) -> String = { cost -> "Nimi: $cost kuupistettä" }
    override val profileChooseIconLabel = "Profiilikuvake tai oma kuva"
    override val profileSaveFreeBtn = "Tallenna"
    override val profileSavePaidBtn: (Long) -> String = { cost -> "Tallenna (-$cost kuupistettä)" }
    override val profileSkipForNow = "Myöhemmin"
    override val profileNeedMoreLunarPoints: (Long, Long) -> String = { cur, cost -> "Tarvitset $cost kuupistettä nimen vaihtamiseen ($cur / $cost). Voit silti vaihtaa kuvakkeen tai kuvan ilmaiseksi!" }
    override val profileEditBtnLabel = "Muokkaa profiilia"
    override val profileEditSavedFree = "Profiili päivitetty!"
    override val profileEditSavedPaid = "Nimi päivitetty (-60 kuupistettä)."
    override val profileEditNotEnoughPoints = "Kuupisteitä ei ole tarpeeksi (60 vaaditaan nimen vaihtoon)."
    override val profileFreeAvatarBadge = "Ilmainen • milloin vain"
    override val profileImportPhotoBtn = "Tuo oma kuva"
    override val profileRemovePhotoBtn = "Poista kuva"
    override val profileSaveAvatarOnlyBtn = "Tallenna kuvake (ilmainen)"
    override val profileAvatarUpdatedFree = "Profiilikuvake päivitetty!"
    override val profilePhotoImportError = "Kuvan tuonti epäonnistui."
    override val profileNameFreeBadge = "1. nimi ilmainen"
    override val profileNamePaidBadge: (Long) -> String = { cost -> "$cost kuupistettä" }
    override val profileCardSectionTitle = "Pelaajakortin muokkaus"
    override val profileCardThemeLabel = "Kortin teema (ilmainen)"
    override val profileCardBioLabel = "Kortin esittely (max 100 merkkiä)"
    override val profileCardBioHint = "Esim. Yökuun metsästäjä..."
    override val profileCardTrophyLabel = "Kortilla esiteltävä palkinto"
    override val profileCardTrophyNone = "Ei esiteltävää palkintoa"
    override val profileCardTrophyNoneUnlocked = "Avaa vähintään yksi palkinto esitelläksesi sen kortissasi!"
    override val profileSaveChangesFreeBtn = "Tallenna muutokset (ilmainen)"
    override val cardThemeName: (CardTheme) -> String = { theme ->
        when (theme) {
            CardTheme.GOLD -> "Kuukulta"
            CardTheme.CYAN -> "Sumun Syaani"
            CardTheme.EMERALD -> "Revontuli"
            CardTheme.VIOLET -> "Kosminen Violetti"
            CardTheme.CRIMSON -> "Verikuu"
            CardTheme.ECLIPSE -> "Polaaripimennys"
            CardTheme.AURORA -> "Revontulihuntu"
            CardTheme.SUPERNOVA -> "Aurinkosupernova"
        }
    }
    override val profileFavMusicLabel = "Suosikkikappale (ilmainen)"
    override val profileFavMusicSearchHint = "Hae kappaletta tai artistia…"
    override val profileFavMusicSearchBtn = "Hae"
    override val profileFavMusicTitleLabel = "Kappaleen nimi"
    override val profileFavMusicArtistLabel = "Artisti"
    override val profileFavMusicUseSpotifyBtn = "Käytä nyt soivaa Spotify-kappaletta"
    override val profileFavMusicClearBtn = "Tyhjennä"
    override val profileFavMusicNoResults = "Kappaleita ei löytynyt."
    override val lbTitle = "Maailmanlista"
    override val lbSubtitle = "Päivän nollaus klo 00:00 UTC+1"
    override val lbPeriodDay = "Päivä"
    override val lbPeriodMonth = "Kuukausi"
    override val lbPeriodYear = "Vuosi"
    override val lbPeriodAll = "Aina"
    override val lbSeasonPrefix = "Kausi"
    override val lbAllTimeLabel = "Kaikkien aikojen"
    override val lbDailySectionTitle = "Päivän sijoitus"
    override val lbAllTimeSectionTitle = "Kaikkien aikojen pisteet"
    override val lbTotalPointsRankLabel: (Long, Int) -> String = { pts, rank ->
        if (rank > 0) "Yht: $pts p (#$rank)" else "Yht: $pts p"
    }
    override val lbEmptyTitle = "Ei kuvia tällä jaksolla"
    override val lbEmptySub = "Kuvaa Kuu nyt ja nouse listan kärkeen!"
    override val lbLoadErrorTitle = "Lataus epäonnistui"
    override val lbYouBadge = "SINÄ"
    override val lbPremsBadge = "PREMS"
    override val lbMoonsCount: (Int, Int) -> String = { wins, count -> "$wins× Prems • $count kuuta" }
    override val lbSearchPlaceholder = "Etsi pelaajaa nimimerkillä…"
    override val lbSearchResultsHeader: (Int) -> String = { n -> "$n pelaaja${if (n > 1) "a" else ""} löytyi" }
    override val lbSearchNoResult = "Nimimerkillä ei löytynyt pelaajia."
    override val lbSearchTapForCard = "Näytä koko kortti"
    override val lbUnrankedEmptyTitle = "Ei vielä sijoituksia"
    override val lbUnrankedEmptySub = "Kukaan ei ole vielä saanut pisteitä tällä jaksolla. Kuvaa Kuu avataksesi listan!"
    override val lbArchiveLiveBadge = "KÄYNNISSÄ"
    override val lbArchiveClosedBadge = "PÄÄTTYNYT"
    override val lbArchivePickerTitleMonth = "Valitse kuukausi"
    override val lbArchivePickerTitleYear = "Valitse vuosi"
    override val lbArchiveMonthlyRecapTitle = "Aiemmat kuukaudet"
    override val lbArchiveYearlyRecapTitle = "Aiemmat vuodet"
    override val lbArchiveHallOfFameTitle = "Kuukausi- ja vuosimestarit"
    override val lbArchiveNoWinner = "Ei sijoittunutta pelaajaa"
    override val lbArchiveNoPastMonths = "Kuukauden päätyttyä sen tulokset ja Prems-voittaja näkyvät täällä automaattisesti."
    override val lbArchiveNoPastYears = "Vuoden päätyttyä sen tulokset ja Prems-voittaja näkyvät täällä automaattisesti."
    override val lbArchiveBackToCurrentMonth = "Palaa kuluvaan kuukauteen"
    override val lbArchiveBackToCurrentYear = "Palaa kuluvaan vuoteen"
    override val lbArchivePrevCd = "Edellinen jakso"
    override val lbArchiveNextCd = "Seuraava jakso"
    override val lbArchiveChoosePeriodCd = "Valitse jakso"
    override val lbArchiveWinnerStats: (Long, Int, Int) -> String = { pts, wins, count -> "$pts p • $wins× Prems • $count kuuta" }
    override val lbArchiveViewRanking = "Katso"
    override val playerCardBadge = "PELAAJAKORTTI"
    override val playerCardFeaturedTrophy = "Esitelty palkinto"
    override val playerCardNoTrophy = "Ei vielä esiteltyä palkintoa."
    override val playerCardBioEmpty = "Pelaaja ei ole vielä kirjoittanut esittelyä."
    override val playerCardStatCaptures = "Kuut"
    override val playerCardStatPrems = "Prems #1"
    override val playerCardStatStreak = "Paras putki"
    override val playerCardStatBestRank = "Paras sija"
    override val playerCardStatLunar = "Kuupisteet"
    override val playerCardStatTrophies = "Palkinnot"
    override val playerCardMusicListening = "Kuuntelee nyt (napauta näytettä)"
    override val playerCardFavMusicTitle = "Suosikkikappale (napauta näytettä)"
    override val trophiesTitle = "Palkinnot"
    override val trophiesSubtitle = "Kuusaavutuksesi"
    override val trophiesUnlocked = "avattu"
    override val trophiesCollectionPct: (Int) -> String = { pct -> "$pct% kokoelmasta" }
    override val trophiesStatsLine: (Long, Long, Long) -> String = { cap, wins, streak -> "$cap kuuta • $wins× Prems • Ennätys: $streak pv" }
    override val trophiesBestRank: (Long) -> String = { r -> "Paras sijoitus: #$r" }
    override val trophiesStatusUnlocked = "Tila: Avattu"
    override val trophiesStatusLocked: (Int) -> String = { pct -> "Tila: Lukittu • Edistyminen $pct%" }
    override val trophiesFilterAll = "Kaikki"
    override val trophiesFilterUnlocked = "Avatut"
    override val trophiesFilterLocked = "Lukitut"
    override val camHintAnyTime = "Päivä- tai yökuu • Keskitä tähtäimeen"
    override val camPermissionTitle = "Kameran käyttöoikeus vaaditaan"
    override val camPermissionBody = "Prems käyttää vain live-kameraa Kuun kuvaamiseen ja analyysiin."
    override val camPermissionCta = "Salli kamera"
    override val camVerifying = "Analysoidaan Kuuta…"
    override val camVerifyingSub = "Tarkistetaan päivä/yö-näkyvyys, vaihe ja tarkkuus"
    override val camAcceptedTitle = "Kuu vahvistettu!"
    override val camRejectedTitle = "Hylätty — Ei ole Kuu"
    override val camPenaltyApplied: (Long, Long) -> String = { deducted, total -> "-$deducted p vähennetty (pisteet: $total p)" }
    override val camPenaltyFloorZero = "0 p vähennetty — alaraja saavutettu (0 p)"
    override val camConfidence: (Int) -> String = { c -> "Analyysin varmuus: $c%" }
    override val camRankLabel = "SIJA"
    override val camClarityLabel = "TERÄVYYS"
    override val camPointsLabel = "PISTEET"
    override val camTrophiesUnlockedHeader = "AVATUT PALKINNOT"
    override val camReportProblemBtn = "Ilmoita virhe (aito Kuu)"
    override val camReportDialogTitle = "Ilmoita analyysivirheestä"
    override val camReportDialogBody = "Jos todella kuvasit Kuun, lähetä kuva ylläpitäjälle. Hyväksynnän jälkeen pisteesi palautetaan ja kuva lasketaan."
    override val camReportNoteLabel = "Selitys (valinnainen)"
    override val camReportSubmit = "Lähetä ylläpitäjälle"
    override val camReportSentTitle = "Ilmoitus lähetetty!"
    override val camReportSentBody = "Ylläpitäjä tarkistaa kuvasi pian."
    override val camRetry = "Yritä uudelleen"
    override val camDone = "Katso tulokset"
    override val camSubmitError = "Tallennus epäonnistui"
    override val settingsTitle = "Asetukset & Profiili"
    override val settingsLanguageTitle = "Kieli"
    override val settingsNotifTitle = "Päivittäiset ilmoitukset"
    override val settingsNotifDesc = "Muistutus joka päivä, jotta et missaa Kuukisaa."
    override val settingsTimeLabel = "Muistutusajat"
    override val settingsAddReminderBtn = "Lisää muistutus"
    override val settingsReminderCountLabel: (Int) -> String = { count -> "$count / 12" }
    override val settingsPickTimeTitle = "Valitse tunti ja minuutti"
    override val settingsReminderDuplicateMsg = "Tämä muistutus on jo lisätty."
    override val settingsReminderLimitMsg = "Enintään 12 muistutusta."
    override val settingsTestNotif = "Lähetä testimuistutus"
    override val settingsNotifSent = "Ilmoitus lähetetty!"
    override val settingsNotifPermNeeded = "Salli ilmoitukset järjestelmäasetuksista."
    override val settingsNotifDisabledWarningDesc = "Android estää ilmoitukset: salli ne saadaksesi muistutukset sovelluksen sulkemisen jälkeen."
    override val settingsNotifGrantBtn = "Salli"
    override val settingsExactAlarmWarningDesc = "Salli \"Hälytykset ja muistutukset\", jotta muistutukset tulevat tasan oikealla minuutilla taustalla."
    override val settingsExactAlarmGrantBtn = "Aktivoi"
    override val settingsReminderScheduledToast: (String, Boolean) -> String = { time, tomorrow ->
        if (tomorrow) "Seuraava muistutus huomenna klo $time" else "Seuraava muistutus klo $time"
    }
    override val settingsTestBgNotifBtn = "Testaa suljettuna (10 s)"
    override val settingsTestBgNotifScheduledToast: (String) -> String = { mode ->
        "Testi ajastettu 10 s päähän ($mode) — sulje sovellus nyt!"
    }
    override val settingsNotifDiagTitle = "Taustadiagnostiikka"
    override val settingsNotifDiagNotifPerm = "Järjestelmäilmoitukset"
    override val settingsNotifDiagDailyChannel = "Muistutuskanava (banneri)"
    override val settingsNotifDiagEventsChannel = "Tapahtumakanava"
    override val settingsNotifDiagExactAlarms = "Tarkat hälytykset"
    override val settingsNotifDiagBattery = "Rajoittamaton akku"
    override val settingsNotifDiagOk = "OK"
    override val settingsNotifDiagFix = "Säädä"
    override val settingsNotifDiagNextLabel: (String, String) -> String = { time, mode ->
        "Seuraava hälytys: $time ($mode)"
    }
    override val settingsNotifDiagLastLabel: (String, String) -> String = { time, source ->
        "Viimeisin laukaisu: $time ($source)"
    }
    override val settingsNotifDiagForceStopNote = "Vältä Androidin \"Pakota lopetus\" -toimintoa: se pysäyttää hälytykset."
    override val settingsDisplayName = "Pelaajanimi"
    override val settingsAdminSection = "Ylläpitäjän pääsy"
    override val settingsAdminActive = "Ylläpito-välilehti avattu — hallitse ilmoituksia, kuvia, tapahtumia ja estoja navigaatiopalkista."
    override val settingsAdminCodeLabel = "Ylläpitokoodi"
    override val settingsAdminUnlockBtn = "Aktivoi"
    override val settingsAdminOpenPanelBtn = "Siirry Ylläpito-välilehdelle"
    override val settingsAdminWrongCode = "Virheellinen ylläpitokoodi."
    override val settingsAdminUnlockedMsg = "Koodi hyväksytty! Ylläpito-välilehti on nyt käytössä."
    override val settingsSave = "Tallenna"
    override val settingsSignOut = "Kirjaudu ulos"
    override val adminTitle = "Ylläpitopaneeli"
    override val adminSubtitle = "Ilmoitukset, kuvat, tapahtumat ja pelaajat"
    override val adminTabReports = "Ilmoitukset"
    override val adminTabPhotos = "Kuvat"
    override val adminTabEvents = "Tapahtumat"
    override val adminTabPlayers = "Pelaajat"
    override val adminEmptyTitle = "Ei odottavia ilmoituksia"
    override val adminEmptySub = "Kaikki on tarkistettu! Palaa myöhemmin."
    override val adminPhotosEmptyTitle = "Ei kuvia vielä"
    override val adminPhotosEmptySub = "Pelaajien hyväksytyt kuvat näkyvät täällä."
    override val adminPhotoDeletedMsg = "Kuva poistettu."
    override val adminDeletePhotoBtn = "Poista"
    override val adminAnalysisLabel = "Analyysi"
    override val adminApproveBtn = "Hyväksy"
    override val adminRejectBtn = "Hylkää"
    override val adminNoteLabel = "Ylläpitäjän viesti (valinnainen)"
    override val adminPenaltyRefundLabel: (Long) -> String = { pts -> "Palautettavat pisteet: +$pts p" }
    override val adminApprovedMsg = "Ilmoitus hyväksytty ja pisteet palautettu!"
    override val adminRejectedMsg = "Ilmoitus hylätty."
    override val adminCreateEventBtn = "Uusi tapahtuma"
    override val adminEventDialogTitle = "Luo tapahtuma"
    override val adminEventTitleLabel = "Tapahtuman nimi"
    override val adminEventDescLabel = "Kuvaus / säännöt"
    override val adminEventBonusLabel = "Bonuspisteet (0–25)"
    override val adminEventStatusActive = "AKTIIVINEN"
    override val adminEventStatusEnded = "PÄÄTTYNYT"
    override val adminEventEndBtn = "Päätä"
    override val adminEventReopenBtn = "Avaa uudelleen"
    override val adminEventDeleteBtn = "Poista"
    override val adminEventsEmptyTitle = "Ei tapahtumia"
    override val adminEventsEmptySub = "Luo erikoistapahtuma kaikille pelaajille."
    override val adminEventCreatedMsg = "Tapahtuma julkaistu!"
    override val adminEventUpdatedMsg = "Tapahtuma päivitetty."
    override val adminEventDeletedMsg = "Tapahtuma poistettu."
    override val adminPlayersSearchLabel = "Etsi pelaajaa"
    override val adminPlayerActive = "Aktiivinen"
    override val adminPlayerBannedPerm = "ESTETTY PYSYVÄSTI"
    override val adminPlayerBannedTemp: (String) -> String = { date -> "VÄLIAIKAINEN ESTO $date asti" }
    override val adminBanTempBtn = "Väliaik. esto"
    override val adminBanPermBtn = "Pysyvä esto"
    override val adminUnbanBtn = "Poista esto"
    override val adminBanDialogTempTitle = "Väliaikainen esto"
    override val adminBanDialogPermTitle = "Pysyvä esto"
    override val adminBanDurationLabel = "Eston kesto"
    override val adminBanReasonLabel = "Syy (valinnainen)"
    override val adminBanAppliedMsg = "Esto asetettu — pelaaja poistettu tuloksista."
    override val adminUnbannedMsg = "Esto poistettu — pelaaja palautettu tuloksiin."
    override val adminBanConfirmBtn = "Estä"
    override val adminDur1h = "1t"
    override val adminDur24h = "24t"
    override val adminDur7d = "7pv"
    override val adminDur30d = "30pv"
    override val adminQuickBanBtn = "Estä pelaaja"
    override val adminModerationTitle = "Ylläpidon moderointi"
    override val adminBanNoPlayersFound = "Pelaajia ei löytynyt"
    override val adminPointsBtn = "Anna / Pisteet"
    override val adminPointsDialogTitle: (String) -> String = { name -> "Anna & Pisteet — $name" }
    override val adminLunarPointsLabel = "Kuupisteet"
    override val adminRankingPointsLabel = "Sijoituspisteet"
    override val adminPointsUpdatedMsg: (Long, Long) -> String = { lun, rank -> "Päivitetty: $lun kuupist. • $rank sijoituspist." }
    override val adminPointsCurrentLabel: (Long, Long) -> String = { lun, rank -> "Nykyinen: $lun kuupist. • $rank sijoituspist." }
    override val adminPointsPreviewLabel: (Long, Long) -> String = { lun, rank -> "Uusi saldo: $lun kuupist. • $rank sijoituspist." }
    override val adminCustomAmountLabel = "Mukautettu määrä"
    override val adminApplyPointsBtn = "Käytä"
    override val adminGiveCosmeticsTitle = "Anna kosmeettisia esineitä (Kauppa)"
    override val adminGiveAllShopBtn = "Avaa kaikki (Kauppa)"
    override val adminGiveShopSuccessMsg: (Int) -> String = { count -> "Annettu $count kosmeettinen esine(ttä)!" }
    override val adminGiveItemBtn = "Anna"
    override val adminGiveSearchItemLabel = "Etsi annettavaa esinettä"
    override val settingsSpotifyTitle = "Spotify"
    override val settingsSpotifySubtitle = "Jaa muille pelaajille, mitä kappaletta kuuntelet juuri nyt."
    override val settingsSpotifyBonusBadge = "+10 kuupistettä"
    override val settingsSpotifyBonusClaimedBadge = "+10 bonus lunastettu"
    override val settingsSpotifyConnectBtn = "Yhdistä Spotify"
    override val settingsSpotifyDisconnectBtn = "Poista yhteys"
    override val settingsSpotifyRefreshBtn = "Päivitä kappale"
    override val settingsSpotifyConnectedAs: (String) -> String = { name -> "Yhdistetty: $name" }
    override val settingsSpotifyListeningLabel = "Nyt soi"
    override val settingsSpotifyNothingPlaying = "Mikään ei soi juuri nyt"
    override val settingsSpotifyLinkedBonusMsg = "Spotify yhdistetty! +10 kuupistettä lisätty."
    override val settingsSpotifyLinkedMsg = "Spotify yhdistetty! Kappaleesi jaetaan muille."
    override val settingsSpotifyDisconnectedMsg = "Spotify-yhteys katkaistu."
    override val settingsSpotifyConfigMissing = "Spotifya ei ole määritetty: lisää SPOTIFY_CLIENT_ID (uudelleenohjaus prems://spotify-callback) AI Studion Secrets-paneeliin."
    override val settingsSpotifyAuthError = "Spotify-yhteys epäonnistui. Yritä uudelleen."
    override val settingsSpotifySyncedMsg = "Spotify-kappale päivitetty."
    override val spotifyTrackListenerSubtitle: (String) -> String = { name -> "Kuuntelee nyt: $name" }
    override val spotifyFavTrackSubtitle: (String) -> String = { name -> "Suosikkikappale: $name" }
    override val spotifyPreviewPlayBtn = "Kuuntele näyte"
    override val spotifyPreviewPauseBtn = "Pysäytä näyte"
    override val spotifyPreviewUnavailable = "Ääninäytettä ei saatavilla tälle kappaleelle."
    override val spotifyOpenInAppBtn = "Avaa Spotifyssa"
    override val eventSeasonalBadge = "KAUSITAPAHTUMA"
    override val eventNotifAdminPrefix = "Erikoistapahtuma:"
    override val eventNotifSeasonalPrefix = "Kausitapahtuma:"
    override val adminSeasonalSectionTitle = "Automaattiset kausitapahtumat"
    override val notifTitle = "Kuu odottaa!"
    override val notifBody = "Kuvaa Kuu nyt ja nappaa päivän Prems-titteli (nollaus 00:00 UTC+1)."
    override val shopTitle = "Kuukauppa"
    override val shopSubtitle = "Käytä kuupisteitä erikoisteemoihin — uusia kohteita lisätään vähitellen!"
    override val shopFilterAll = "Kaikki"
    override val shopFilterBackdrops = "Taustat"
    override val shopFilterThemes = "Korttiteemat"
    override val shopFilterAvatars = "Kuvakkeet"
    override val shopBuyBtn: (Long) -> String = { price -> "Avaa ($price kuup.)" }
    override val shopEquipBtn = "Käytä"
    override val shopEquippedBadge = "Käytössä"
    override val shopAlreadyOwnedBadge = "Omistettu"
    override val shopPurchasedMsg: (String) -> String = { title -> "$title avattu ja otettu käyttöön!" }
    override val shopEquippedMsg: (String) -> String = { title -> "$title otettu käyttöön kaapissasi!" }
    override val shopNotEnoughPoints: (Long) -> String = { price -> "Tarvitset $price kuupistettä tähän kohteeseen." }
    override val shopNotOwnedError = "Avaa tämä esine ensin kaupasta."
    override val shopSoonTitle = "Tulossa pian kauppaan"
    override val shopSoonSubtitle = "Lisää taustoja, kortteja ja kuvakkeita lisätään säännöllisesti!"
    override val shopItemTitle: (ShopItemDefinition) -> String = { item ->
        when (item.category) {
            ShopItemCategory.BACKDROP -> when (item.id) {
                "backdrop_nebula" -> "Sininen Sumu -tausta"
                "backdrop_aurora" -> "Revontuli-tausta"
                "backdrop_galaxy" -> "Purppuragalaksi-tausta"
                "backdrop_eclipse" -> "Punainen Pimennys -tausta"
                "backdrop_golden" -> "Aurinkokulta-tausta"
                else -> item.id
            }
            ShopItemCategory.CARD_THEME -> CosmeticsCatalog.themeByKey(item.cosmeticKey).label(AppLanguage.FI)
            ShopItemCategory.CARD_FRAME -> CosmeticsCatalog.frameByKey(item.cosmeticKey).label(AppLanguage.FI)
            ShopItemCategory.AVATAR_ICON -> CosmeticsCatalog.exclusiveAvatarByKey(item.cosmeticKey)?.label(AppLanguage.FI) ?: item.cosmeticKey
        }
    }
    override val shopItemCategoryLabel: (ShopItemCategory) -> String = { cat ->
        when (cat) {
            ShopItemCategory.BACKDROP -> "Sovelluksen tausta"
            ShopItemCategory.CARD_THEME -> "Korttiteema"
            ShopItemCategory.CARD_FRAME -> "Valokehys"
            ShopItemCategory.AVATAR_ICON -> "Profiilikuvake"
        }
    }
    override val backdropName: (AppBackdrop) -> String = { bg ->
        when (bg) {
            AppBackdrop.MIDNIGHT -> "Keskiyö (oletus)"
            AppBackdrop.NEBULA -> "Sininen Sumu"
            AppBackdrop.AURORA -> "Revontuli"
            AppBackdrop.GALAXY -> "Purppuragalaksi"
            AppBackdrop.ECLIPSE -> "Punainen Pimennys"
            AppBackdrop.GOLDEN -> "Aurinkokulta"
        }
    }
    override val lockerTitle = "Kaappi & Profiili"
    override val lockerSubtitle = "Muokkaa sovelluksen taustaa, korttia, kuvaa, esittelyä, lempikappaletta, palkintoa, nimeä ja maata."
    override val lockerTabAll = "Kaikki"
    override val lockerTabBackdrop = "Taustat"
    override val lockerTabCard = "Kortti & Bio"
    override val lockerTabAvatar = "Avatar"
    override val lockerTabMusicTrophy = "Musiikki & Palkinto"
    override val lockerTabIdentity = "Nimi & Maa"
    override val lockerAppBackdropLabel = "Sovelluksen ja profiilin tausta"
    override val lockerCountryLabel = "Maailmankartalla näkyvä maa"
    override val lockerCountryAutoBtn = "Tunnista automaattisesti"
    override val lockerShopLockedHint: (Long) -> String = { price -> "$price kuup. (Kauppa)" }
    override val worldMapButtonLabel: (Int) -> String = { count -> "Maailmankartta tänä yönä ($count maata)" }
    override val worldMapTitle = "Reaaliaikainen maailmankartta"
    override val worldMapSubtitle = "Maat, joista Kuu on kuvattu tänä iltana (vain maa)"
    override val worldMapEmptyTitle = "Ei kuvia vielä tänä iltana"
    override val worldMapEmptySub = "Ole ensimmäinen maa, joka sytyttää Kuukartan tänä iltana!"
    override val worldMapCapturesCount: (Int) -> String = { n -> "$n kuva${if (n > 1) "a" else ""}" }
    override val worldMapCountriesCount: (Int) -> String = { n -> "$n aktiivista maata" }
    override val worldMapPrivacyHint = "Tietosuoja: vain maa näytetään, ei koskaan tarkkaa sijaintia."
    override val settingsDeleteAccountBtn = "Poista tilini"
    override val settingsDeleteAccountTitle = "Poistetaanko tili pysyvästi?"
    override val settingsDeleteAccountBody = "Profiilisi, pisteesi, kuukuvasi, palkintosi ja asetuksesi poistetaan pysyvästi. Tätä ei voi perua."
    override val settingsDeleteAccountConfirmBtn = "Poista"
    override val settingsDeleteAccountReauthMsg = "Turvallisuussyistä kirjaudu ulos ja uudelleen sisään ennen tilin poistamista."
    override val cancel = "Peruuta"
    override val confirm = "Vahvista"
    override val close = "Sulje"
    override val youSuffix = " (Sinä)"
    override val dayShort = "pv"
    override val back = "Takaisin"
}

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.FR -> FrenchStrings
    AppLanguage.EN -> EnglishStrings
    AppLanguage.FI -> FinnishStrings
}

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { FrenchStrings }
