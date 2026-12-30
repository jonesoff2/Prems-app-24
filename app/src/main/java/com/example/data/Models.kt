package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class LeaderboardPeriod {
    DAY,
    MONTH,
    YEAR,
    ALL_TIME
}

enum class AppTab {
    HOME,
    LEADERBOARD,
    SHOP,
    TROPHIES,
    ADMIN
}

enum class CardTheme(val key: String, val shopItemId: String? = null) {
    GOLD("gold"),
    CYAN("cyan"),
    EMERALD("emerald"),
    VIOLET("violet"),
    CRIMSON("crimson"),
    ECLIPSE("eclipse"),
    AURORA("aurora", shopItemId = "theme_aurora"),
    SUPERNOVA("supernova", shopItemId = "theme_supernova");

    companion object {
        fun fromKey(key: String?): CardTheme =
            entries.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: GOLD
    }
}

enum class AppBackdrop(val key: String, val shopItemId: String? = null) {
    MIDNIGHT("midnight", shopItemId = null),
    NEBULA("nebula", shopItemId = "backdrop_nebula"),
    AURORA("aurora", shopItemId = "backdrop_aurora"),
    GALAXY("galaxy", shopItemId = "backdrop_galaxy"),
    ECLIPSE("eclipse", shopItemId = "backdrop_eclipse"),
    GOLDEN("golden", shopItemId = "backdrop_golden");

    companion object {
        fun fromKey(key: String?): AppBackdrop =
            entries.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: MIDNIGHT
    }
}

enum class ShopItemCategory {
    BACKDROP,
    CARD_THEME,
    CARD_FRAME,
    AVATAR_ICON
}

data class ShopItemDefinition(
    val id: String,
    val category: ShopItemCategory,
    val cosmeticKey: String,
    val price: Long,
    val accentHex: Long,
    val secondaryHex: Long,
    val rarity: RarityTier = RarityTier.COMMON
)



data class PendingSignupProfile(
    val firstName: String = "",
    val pseudo: String = "",
    val avatarIcon: String = "moon",
    val avatarPhotoBase64: String? = null,
    val favoriteTrackTitle: String = "",
    val favoriteTrackArtist: String = "",
    val favoriteTrackUrl: String = "",
    val favoriteTrackPreviewUrl: String = ""
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val visibility: String = "PUBLIC",
    val displayName: String = "",
    val firstName: String? = null,
    val photoUrl: String? = null,
    val totalCaptures: Long = 0L,
    val firstPlaces: Long = 0L,
    val currentStreak: Long = 0L,
    val bestStreak: Long = 0L,
    val bestRank: Long = 0L,
    val allTimePoints: Long = 0L,
    val lastCaptureDateKey: String? = null,
    val lastCaptureAt: Timestamp? = null,
    val unlockedTrophies: List<String> = emptyList(),
    val lunarPoints: Long = 0L,
    val avatarIcon: String? = null,
    val avatarPhotoBase64: String? = null,
    val profileEditCount: Long = 0L,
    val cardTheme: String? = "gold",
    val cardFrame: String? = "none",
    val cardBio: String? = null,
    val featuredTrophyId: String? = null,
    val favoriteTrackTitle: String? = null,
    val favoriteTrackArtist: String? = null,
    val favoriteTrackUrl: String? = null,
    val favoriteTrackPreviewUrl: String? = null,
    val appBackdrop: String? = "midnight",
    val unlockedShopItems: List<String> = emptyList(),
    val countryCode: String? = null,
    val banStatus: String? = "NONE",
    val bannedUntilMs: Long = 0L,
    val banReason: String? = null,
    val spotifyLinked: Boolean = false,
    val spotifyDisplayName: String? = null,
    val spotifyCurrentTrack: String? = null,
    val spotifyCurrentArtist: String? = null,
    val spotifyCurrentTrackId: String? = null,
    val spotifyCurrentTrackUrl: String? = null,
    val spotifyCurrentPreviewUrl: String? = null,
    val spotifyUpdatedAtMs: Long = 0L,
    val spotifyBonusClaimed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun isCurrentlyBanned(nowMs: Long = System.currentTimeMillis()): Boolean = when (banStatus) {
        "PERM" -> true
        "TEMP" -> bannedUntilMs > nowMs
        else -> false
    }

    fun resolvedCardTheme(): CardTheme {
        val candidate = CardTheme.fromKey(cardTheme)
        val required = candidate.shopItemId
        return if (required == null || required in unlockedShopItems) candidate else CardTheme.GOLD
    }

    fun resolvedCardThemeSpec(): CardThemeSpec {
        val candidate = CosmeticsCatalog.themeByKey(cardTheme)
        val required = candidate.shopItemId
        return if (candidate.adminOnly || required == null || required in unlockedShopItems) candidate else CosmeticsCatalog.themes.first()
    }

    fun resolvedCardFrameSpec(): CardFrameSpec {
        val candidate = CosmeticsCatalog.frameByKey(cardFrame)
        val required = candidate.shopItemId
        return if (candidate.adminOnly || required == null || required in unlockedShopItems) candidate else CosmeticsCatalog.frames.first()
    }

    fun resolvedAppBackdrop(): AppBackdrop {
        val candidate = AppBackdrop.fromKey(appBackdrop)
        val required = candidate.shopItemId
        return if (required == null || required in unlockedShopItems) candidate else AppBackdrop.MIDNIGHT
    }

    fun ownsShopItem(itemId: String): Boolean = itemId in unlockedShopItems

    fun effectiveStreak(
        todayDateKey: String = PremsCatalog.currentDateKey(),
        yesterdayDateKey: String = PremsCatalog.yesterdayDateKey()
    ): Long = PremsCatalog.computeEffectiveStreak(
        lastCaptureDateKey = lastCaptureDateKey,
        storedStreak = currentStreak,
        todayDateKey = todayDateKey,
        yesterdayDateKey = yesterdayDateKey
    )

    fun formattedNowPlaying(): String? {
        if (!spotifyLinked) return null
        val track = spotifyCurrentTrack?.trim().orEmpty()
        if (track.isEmpty()) return null
        val artist = spotifyCurrentArtist?.trim().orEmpty()
        return if (artist.isNotEmpty()) "$track — $artist" else track
    }

    fun spotifyTrackInfo(): SpotifyTrackInfo? {
        if (!spotifyLinked) return null
        val track = spotifyCurrentTrack?.trim().orEmpty()
        if (track.isEmpty()) return null
        val artist = spotifyCurrentArtist?.trim().orEmpty()
        val label = if (artist.isNotEmpty()) "$track — $artist" else track
        return SpotifyTrackInfo(
            listenerName = displayName,
            trackTitle = track,
            artistName = artist,
            displayLabel = label,
            trackId = spotifyCurrentTrackId?.trim()?.takeIf { it.isNotEmpty() },
            trackUrl = spotifyCurrentTrackUrl?.trim()?.takeIf { it.startsWith("https://open.spotify.com/") },
            previewUrl = spotifyCurrentPreviewUrl?.trim()?.takeIf { it.startsWith("https://") }
        )
    }

    fun favoriteTrackInfo(): SpotifyTrackInfo? {
        val track = favoriteTrackTitle?.trim().orEmpty()
        if (track.isEmpty()) return null
        val artist = favoriteTrackArtist?.trim().orEmpty()
        val label = if (artist.isNotEmpty()) "$track — $artist" else track
        val extractedId = favoriteTrackUrl?.substringAfter("/track/", "")
            ?.substringBefore('?')
            ?.substringBefore('/')
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.take(64)
        return SpotifyTrackInfo(
            listenerName = displayName,
            trackTitle = track,
            artistName = artist,
            displayLabel = label,
            trackId = extractedId,
            trackUrl = favoriteTrackUrl?.trim()?.takeIf { it.startsWith("https://open.spotify.com/") },
            previewUrl = favoriteTrackPreviewUrl?.trim()?.takeIf { it.startsWith("https://") },
            isFavoriteTrack = true
        )
    }

    val hasFreeProfileEdit: Boolean get() = profileEditCount == 0L
}

data class SpotifyTrackInfo(
    val listenerName: String,
    val trackTitle: String,
    val artistName: String,
    val displayLabel: String,
    val trackId: String? = null,
    val trackUrl: String? = null,
    val previewUrl: String? = null,
    val isFavoriteTrack: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class UserSettings(
    @DocumentId val id: String = "",
    val notificationsEnabled: Boolean = true,
    val reminderHour: Long = 21L,
    val reminderMinute: Long = 0L,
    val reminderTimes: List<String> = emptyList(),
    val languageCode: String? = "fr",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedReminderTimes(): List<Pair<Int, Int>> {
        val parsed = reminderTimes.mapNotNull { parseReminderTimeString(it) }
        val base = if (parsed.isNotEmpty()) {
            parsed
        } else {
            listOf(reminderHour.toInt().coerceIn(0, 23) to reminderMinute.toInt().coerceIn(0, 59))
        }
        return normalizeReminderTimes(base)
    }

    companion object {
        const val MAX_REMINDERS = 12

        fun parseReminderTimeString(raw: String): Pair<Int, Int>? {
            val parts = raw.trim().split(":")
            if (parts.size != 2) return null
            val h = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            if (h !in 0..23 || m !in 0..59) return null
            return h to m
        }

        fun formatReminderTime(hour: Int, minute: Int): String =
            String.format(java.util.Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))

        fun normalizeReminderTimes(times: List<Pair<Int, Int>>): List<Pair<Int, Int>> {
            val normalized = times
                .map { (h, m) -> h.coerceIn(0, 23) to m.coerceIn(0, 59) }
                .distinct()
                .sortedWith(compareBy({ it.first }, { it.second }))
                .take(MAX_REMINDERS)
            return normalized.ifEmpty { listOf(21 to 0) }
        }
    }
}

@Keep
@IgnoreExtraProperties
data class MoonCapture(
    @DocumentId val id: String = "",
    val userId: String = "",
    val visibility: String = "PUBLIC",
    val displayName: String = "",
    val photoUrl: String? = null,
    val avatarIcon: String? = null,
    val dateKey: String = "",
    val monthKey: String = "",
    val yearKey: String = "",
    val moonPhase: String = "",
    val clarityScore: Long = 0L,
    val aiComment: String = "",
    val points: Long = 0L,
    val rankBonusApplied: Boolean = false,
    val captureHour: Long = 0L,
    val countryCode: String? = null,
    @ServerTimestamp val capturedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CapturePhoto(
    @DocumentId val id: String = "",
    val captureId: String = "",
    val userId: String = "",
    val displayName: String = "",
    val dateKey: String = "",
    val moonPhase: String = "",
    val clarityScore: Long = 0L,
    val photoBase64: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GameEvent(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val bonusPoints: Long = 0L,
    val status: String = "ACTIVE",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MoonReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val dateKey: String = "",
    val aiComment: String = "",
    val aiConfidence: Long = 0L,
    val userNote: String? = null,
    val photoBase64: String = "",
    val penaltyPoints: Long = 0L,
    val status: String = "PENDING",
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val codeHash: String? = null,
    val roleVersion: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class RankedEntry(
    val userId: String,
    val displayName: String,
    val photoUrl: String?,
    val avatarIcon: String? = null,
    val avatarPhotoBase64: String? = null,
    val points: Long,
    val allTimePoints: Long = 0L,
    val allTimeRank: Int = 0,
    val capturesCount: Int,
    val firstPlaces: Int,
    val subtitle: String,
    val timestampMs: Long?,
    val isCurrentUser: Boolean,
    val rank: Int,
    val spotifyNowPlaying: String? = null,
    val spotifyTrackUrl: String? = null,
    val spotifyTrackInfo: SpotifyTrackInfo? = null
)

data class PeriodArchiveSummary(
    val periodKey: String,
    val isYearly: Boolean,
    val isCompleted: Boolean,
    val winner: RankedEntry?,
    val participantsCount: Int
)

data class MoonVerificationResult(
    val moonDetected: Boolean,
    val confidence: Int,
    val clarityScore: Int,
    val moonPhase: String,
    val comment: String
)

data class CaptureRewardSummary(
    val capture: MoonCapture,
    val dailyRank: Int,
    val earnedPoints: Long,
    val earnedLunarPoints: Long = PremsCatalog.LUNAR_POINTS_PER_PHOTO,
    val streakBonusLunarPoints: Long = 0L,
    val newStreak: Int,
    val newlyUnlockedTrophies: List<TrophyDefinition>,
    val moonPhase: String,
    val clarityScore: Int,
    val aiComment: String
)

data class TrophyDefinition(
    val id: String,
    val title: String,
    val description: String,
    val tier: TrophyTier,
    val iconKey: String,
    val targetValue: Int
)

enum class TrophyTier {
    BRONZE,
    SILVER,
    GOLD,
    COSMIC
}
