package com.example.data

import com.example.ui.i18n.AppLanguage
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.floor

object PremsCatalog {
    // Fixed UTC+1 timezone: every daily race starts strictly at 00:00 UTC+1
    val GAME_TIMEZONE: TimeZone = TimeZone.getTimeZone("GMT+01:00")
    const val REJECTION_PENALTY_POINTS = 10L
    const val LUNAR_POINTS_PER_PHOTO = 1L
    const val STREAK_BONUS_INTERVAL = 5
    const val STREAK_BONUS_LUNAR_POINTS = 2L
    const val PROFILE_EDIT_COST_LUNAR_POINTS = 60L
    const val SPOTIFY_LINK_BONUS_LUNAR_POINTS = 10L
    const val MAX_EVENT_BONUS_POINTS = 25L

    const val MAX_UNLOCKED_TROPHIES = 205
    const val MAX_UNLOCKED_SHOP_ITEMS = 200
    const val MAX_PSEUDO_LENGTH = 14
    const val ADMIN_TROPHY_ID = "admin_guardian"

    val trophies: List<TrophyDefinition> = TrophyCatalogData.entries.map { it.def }
    private val regularTrophyIds: Set<String> = trophies.mapTo(HashSet()) { it.id }

    val adminTrophy: TrophyDefinition = TrophyCatalogData.adminTrophyEntry.def

    fun regularUnlockedCount(unlockedTrophies: Collection<String>): Int =
        unlockedTrophies.count { it in regularTrophyIds }

    val seasonalEvents: List<SeasonalEventDefinition> = TrophyCatalogData.seasonalEvents

    val shopItems: List<ShopItemDefinition> = CosmeticsCatalog.allShopItems

    private val shopById: Map<String, ShopItemDefinition> = shopItems.associateBy { it.id }

    fun shopItemById(id: String?): ShopItemDefinition? = id?.let { shopById[it] }

    /**
     * Returns up to 4 deterministic daily offers that the player does NOT already own.
     * Prioritizes variety: 1 card theme, 1 glowing frame, 1 exclusive avatar icon,
     * and 1 bonus item (backdrop or remaining rarity), backfilling from any unowned pool.
     */
    fun dailyRotatingShopItems(
        unlockedIds: Set<String> = emptySet(),
        now: Date = Date(),
        maxItems: Int = 4
    ): List<ShopItemDefinition> {
        val unowned = shopItems.filter { it.id !in unlockedIds }
        if (unowned.isEmpty()) return emptyList()

        val cal = Calendar.getInstance(GAME_TIMEZONE).apply { time = now }
        val dayIndex = (cal.get(Calendar.YEAR) * 366 + cal.get(Calendar.DAY_OF_YEAR)).coerceAtLeast(0)

        fun pickFrom(pool: List<ShopItemDefinition>, seedOffset: Int): ShopItemDefinition? {
            if (pool.isEmpty()) return null
            val idx = ((dayIndex * 7 + seedOffset * 13) % pool.size).let { if (it < 0) it + pool.size else it }
            return pool[idx]
        }

        val themes = unowned.filter { it.category == ShopItemCategory.CARD_THEME }
        val frames = unowned.filter { it.category == ShopItemCategory.CARD_FRAME }
        val avatars = unowned.filter { it.category == ShopItemCategory.AVATAR_ICON }
        val backdrops = unowned.filter { it.category == ShopItemCategory.BACKDROP }

        val chosen = LinkedHashMap<String, ShopItemDefinition>()
        listOfNotNull(
            pickFrom(themes, 1),
            pickFrom(frames, 2),
            pickFrom(avatars, 3),
            pickFrom(backdrops, 4)
        ).forEach { item ->
            if (chosen.size < maxItems) chosen[item.id] = item
        }

        if (chosen.size < maxItems) {
            val remaining = unowned.filter { it.id !in chosen }
            var offset = 5
            while (chosen.size < maxItems && remaining.isNotEmpty()) {
                val nextPool = remaining.filter { it.id !in chosen }
                if (nextPool.isEmpty()) break
                val picked = pickFrom(nextPool, offset) ?: break
                chosen[picked.id] = picked
                offset++
            }
        }
        return chosen.values.toList()
    }

    fun activeSeasonalEvents(now: Date = Date()): List<SeasonalEventDefinition> {
        val cal = Calendar.getInstance(GAME_TIMEZONE).apply { time = now }
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val pair = month to day
        return seasonalEvents.filter { pair in it.monthDayPairs }
    }

    fun trophyById(id: String?): TrophyDefinition? =
        id?.let { TrophyCatalogData.byId[it]?.def }

    fun localizedTrophy(trophy: TrophyDefinition, language: AppLanguage): Pair<String, String> {
        val entry = TrophyCatalogData.byId[trophy.id]
        return when (language) {
            AppLanguage.FR -> trophy.title to trophy.description
            AppLanguage.EN -> (entry?.titleEn ?: trophy.title) to (entry?.descEn ?: trophy.description)
            AppLanguage.FI -> (entry?.titleFi ?: trophy.title) to (entry?.descFi ?: trophy.description)
        }
    }

    private fun gameFormatter(pattern: String, locale: Locale = Locale.US): SimpleDateFormat =
        SimpleDateFormat(pattern, locale).apply {
            timeZone = GAME_TIMEZONE
        }

    fun currentDateKey(now: Date = Date()): String =
        gameFormatter("yyyy-MM-dd").format(now)

    fun currentMonthKey(now: Date = Date()): String =
        gameFormatter("yyyy-MM").format(now)

    fun currentYearKey(now: Date = Date()): String =
        gameFormatter("yyyy").format(now)

    fun yesterdayDateKey(now: Date = Date()): String {
        val cal = Calendar.getInstance(GAME_TIMEZONE).apply {
            time = now
            add(Calendar.DAY_OF_YEAR, -1)
        }
        return gameFormatter("yyyy-MM-dd").format(cal.time)
    }

    fun currentHour(now: Date = Date()): Int {
        val cal = Calendar.getInstance(GAME_TIMEZONE).apply { time = now }
        return cal.get(Calendar.HOUR_OF_DAY)
    }

    /**
     * Exact milliseconds remaining until 00:00:00 UTC+1.
     */
    fun millisUntilMidnight(): Long {
        val cal = Calendar.getInstance(GAME_TIMEZONE).apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return (cal.timeInMillis - System.currentTimeMillis()).coerceAtLeast(0L)
    }

    fun formatCountdown(millis: Long): String {
        val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    fun formatTimeOfDay(millis: Long): String =
        gameFormatter("HH:mm:ss", Locale.FRANCE).format(Date(millis)) + " UTC+1"

    fun formatDateTimeUtcPlus1(millis: Long, language: AppLanguage = AppLanguage.FR): String =
        gameFormatter("d MMM yyyy HH:mm", language.toLocale()).format(Date(millis)) + " UTC+1"

    fun formatFriendlyDate(dateKey: String, language: AppLanguage = AppLanguage.FR): String {
        return try {
            val parsed = gameFormatter("yyyy-MM-dd").parse(dateKey)
            if (parsed != null) {
                gameFormatter("d MMMM yyyy", language.toLocale()).format(parsed)
            } else {
                dateKey
            }
        } catch (_: Exception) {
            dateKey
        }
    }

    fun formatMonthLabel(monthKey: String, language: AppLanguage = AppLanguage.FR): String {
        return try {
            val parsed = gameFormatter("yyyy-MM").parse(monthKey)
            if (parsed != null) {
                gameFormatter("MMMM yyyy", language.toLocale()).format(parsed)
                    .replaceFirstChar { it.uppercase(language.toLocale()) }
            } else {
                monthKey
            }
        } catch (_: Exception) {
            monthKey
        }
    }

    fun shiftMonthKey(monthKey: String, deltaMonths: Int): String {
        return try {
            val parsed = gameFormatter("yyyy-MM").parse(monthKey) ?: return monthKey
            val cal = Calendar.getInstance(GAME_TIMEZONE).apply {
                time = parsed
                set(Calendar.DAY_OF_MONTH, 15)
                add(Calendar.MONTH, deltaMonths)
            }
            gameFormatter("yyyy-MM").format(cal.time)
        } catch (_: Exception) {
            monthKey
        }
    }

    fun shiftYearKey(yearKey: String, deltaYears: Int): String {
        val year = yearKey.toIntOrNull() ?: return yearKey
        return (year + deltaYears).coerceIn(2020, 2100).toString()
    }

    fun formatPremsOfMonthTitle(monthKey: String, language: AppLanguage = AppLanguage.FR): String {
        val formatted = try {
            val parsed = gameFormatter("yyyy-MM").parse(monthKey)
            if (parsed != null) {
                gameFormatter("MMMM yyyy", language.toLocale()).format(parsed)
            } else {
                monthKey
            }
        } catch (_: Exception) {
            monthKey
        }
        return when (language) {
            AppLanguage.FR -> {
                val lower = formatted.lowercase(language.toLocale())
                val firstChar = lower.firstOrNull()
                val startsWithVowel = firstChar != null && firstChar in "aeiouyéèêàâîïôûù"
                if (startsWithVowel) "Prems d'$lower" else "Prems de $lower"
            }
            AppLanguage.EN -> {
                val cap = formatted.replaceFirstChar { it.uppercase(language.toLocale()) }
                "$cap Prems"
            }
            AppLanguage.FI -> {
                val lower = formatted.lowercase(language.toLocale())
                "Prems • $lower"
            }
        }
    }

    fun formatPremsOfYearTitle(yearKey: String, language: AppLanguage = AppLanguage.FR): String = when (language) {
        AppLanguage.FR -> "Prems de l'année $yearKey"
        AppLanguage.EN -> "$yearKey Prems"
        AppLanguage.FI -> "Vuoden $yearKey Prems"
    }

    fun computeCurrentMoonPhase(
        language: AppLanguage = AppLanguage.FR,
        now: Date = Date()
    ): Pair<String, Double> {
        val synodicMonth = 29.530588853
        val referenceMs = 947182440000L
        val daysSince = (now.time - referenceMs) / 86_400_000.0
        val phase = ((daysSince / synodicMonth) - floor(daysSince / synodicMonth))
        val index = when {
            phase < 0.0625 || phase >= 0.9375 -> 0
            phase < 0.1875 -> 1
            phase < 0.3125 -> 2
            phase < 0.4375 -> 3
            phase < 0.5625 -> 4
            phase < 0.6875 -> 5
            phase < 0.8125 -> 6
            else -> 7
        }
        val names = when (language) {
            AppLanguage.FR -> listOf("Nouvelle lune", "Premier croissant", "Premier quartier", "Gibbeuse croissante", "Pleine lune", "Gibbeuse décroissante", "Dernier quartier", "Dernier croissant")
            AppLanguage.EN -> listOf("New moon", "Waxing crescent", "First quarter", "Waxing gibbous", "Full moon", "Waning gibbous", "Last quarter", "Waning crescent")
            AppLanguage.FI -> listOf("Uusikuu", "Kasvava sirppi", "Ensimmäinen neljännes", "Kasvava kuperakuu", "Täysikuu", "Vähenevä kuperakuu", "Viimeinen neljännes", "Vähenevä sirppi")
        }
        val illumination = ((1.0 - kotlin.math.cos(2.0 * Math.PI * phase)) / 2.0)
        return names[index] to illumination
    }

    fun computeEffectiveStreak(
        lastCaptureDateKey: String?,
        storedStreak: Long,
        todayDateKey: String = currentDateKey(),
        yesterdayDateKey: String = yesterdayDateKey()
    ): Long = when (lastCaptureDateKey) {
        todayDateKey, yesterdayDateKey -> storedStreak.coerceAtLeast(0L)
        else -> 0L
    }

    /**
     * Returns Pair(totalLunarPointsEarned, streakBonusLunarPoints).
     * Every valid moon capture grants +1 lunar point, plus +2 bonus every 5 consecutive days.
     */
    fun computeLunarPointsReward(newStreak: Int): Pair<Long, Long> {
        val streakBonus = if (newStreak > 0 && newStreak % STREAK_BONUS_INTERVAL == 0) {
            STREAK_BONUS_LUNAR_POINTS
        } else {
            0L
        }
        return (LUNAR_POINTS_PER_PHOTO + streakBonus) to streakBonus
    }

    fun computePointsForCapture(
        dailyRank: Int,
        clarityScore: Int,
        newStreak: Int
    ): Pair<Long, Boolean> {
        val base = 100L
        val rankBonus = when (dailyRank) {
            1 -> 150L
            2 -> 80L
            3 -> 40L
            else -> 0L
        }
        val clarityBonus = if (clarityScore >= 85) 30L else 0L
        val streakBonus = if (newStreak >= 2) (newStreak.toLong() * 10L).coerceAtMost(70L) else 0L
        val total = (base + rankBonus + clarityBonus + streakBonus).coerceIn(1L, 500L)
        return total to (rankBonus > 0L)
    }

    fun computeNewTrophies(
        alreadyUnlocked: Set<String>,
        totalCaptures: Long,
        firstPlaces: Long = 0L,
        dailyRank: Int,
        newStreak: Int,
        clarityScore: Int,
        captureHour: Int,
        allTimePoints: Long,
        lunarPoints: Long = 0L,
        moonPhase: String = "",
        hasActiveEvent: Boolean = false,
        spotifyLinked: Boolean = false,
        cardCustomized: Boolean = false,
        hasFeaturedTrophy: Boolean = false,
        hasFavoriteMusic: Boolean = false,
        hasCustomBio: Boolean = false,
        hasCountry: Boolean = false,
        shopItemsCount: Int = 0,
        hasCustomBackdrop: Boolean = false,
        now: Date = Date()
    ): List<TrophyDefinition> {
        val newly = mutableListOf<TrophyDefinition>()
        fun check(id: String, condition: Boolean) {
            if (condition && id !in alreadyUnlocked) {
                trophyById(id)?.let { newly.add(it) }
            }
        }

        // 1. Captures (35)
        listOf(
            "first_moon" to 1L, "captures_2" to 2L, "captures_3" to 3L, "captures_4" to 4L,
            "captures_5" to 5L, "captures_6" to 6L, "captures_7" to 7L, "captures_8" to 8L,
            "captures_10" to 10L, "captures_12" to 12L, "captures_15" to 15L, "captures_18" to 18L,
            "captures_20" to 20L, "captures_25" to 25L, "captures_30" to 30L, "captures_35" to 35L,
            "captures_40" to 40L, "captures_45" to 45L, "captures_50" to 50L, "captures_60" to 60L,
            "captures_65" to 65L, "captures_75" to 75L, "captures_80" to 80L, "captures_90" to 90L,
            "captures_100" to 100L, "captures_110" to 110L, "captures_125" to 125L, "captures_140" to 140L,
            "captures_150" to 150L, "captures_175" to 175L, "captures_200" to 200L, "captures_250" to 250L,
            "captures_300" to 300L, "captures_365" to 365L, "captures_500" to 500L
        ).forEach { (id, target) -> check(id, totalCaptures >= target) }

        // 2. #1 Wins (25)
        val wins = maxOf(firstPlaces, if (dailyRank == 1) 1L else 0L)
        listOf(
            "prems_winner" to 1L, "wins_2" to 2L, "wins_3" to 3L, "wins_4" to 4L,
            "wins_5" to 5L, "wins_6" to 6L, "wins_7" to 7L, "wins_8" to 8L,
            "wins_10" to 10L, "wins_12" to 12L, "wins_15" to 15L, "wins_18" to 18L,
            "wins_20" to 20L, "wins_25" to 25L, "wins_30" to 30L, "wins_35" to 35L,
            "wins_40" to 40L, "wins_45" to 45L, "wins_50" to 50L, "wins_60" to 60L,
            "wins_70" to 70L, "wins_75" to 75L, "wins_85" to 85L, "wins_100" to 100L,
            "wins_125" to 125L
        ).forEach { (id, target) -> check(id, wins >= target) }

        // 3. Daily rank podiums (10)
        if (dailyRank > 0) {
            check("rank_top100", dailyRank <= 100)
            check("rank_top75", dailyRank <= 75)
            check("rank_top50", dailyRank <= 50)
            check("rank_top25", dailyRank <= 25)
            check("rank_top15", dailyRank <= 15)
            check("rank_top10", dailyRank <= 10)
            check("rank_top5", dailyRank <= 5)
            check("rank_top4", dailyRank <= 4)
            check("podium_top3", dailyRank <= 3)
            check("rank_runner_up", dailyRank <= 2)
        }

        // 4. Streaks (24)
        listOf(
            "streak_2" to 2, "streak_3" to 3, "streak_4" to 4, "streak_5" to 5,
            "streak_6" to 6, "streak_7" to 7, "streak_8" to 8, "streak_9" to 9,
            "streak_10" to 10, "streak_12" to 12, "streak_14" to 14, "streak_16" to 16,
            "streak_21" to 21, "streak_25" to 25, "streak_30" to 30, "streak_35" to 35,
            "streak_45" to 45, "streak_50" to 50, "streak_60" to 60, "streak_75" to 75,
            "streak_90" to 90, "streak_120" to 120, "streak_180" to 180, "streak_365" to 365
        ).forEach { (id, target) -> check(id, newStreak >= target) }

        // 5. Clarity (18)
        listOf(
            "clarity_40" to 40, "clarity_50" to 50, "clarity_55" to 55, "clarity_60" to 60,
            "clarity_65" to 65, "clarity_70" to 70, "clarity_75" to 75, "clarity_78" to 78,
            "clarity_80" to 80, "clarity_82" to 82, "clarity_85" to 85, "clarity_88" to 88,
            "crystal_shot" to 90, "clarity_92" to 92, "clarity_95" to 95, "clarity_97" to 97,
            "clarity_98" to 98, "clarity_100" to 100
        ).forEach { (id, target) -> check(id, clarityScore >= target) }

        // 6. Global points (28)
        listOf(
            "points_100" to 100L, "points_150" to 150L, "points_250" to 250L, "points_350" to 350L,
            "points_500" to 500L, "points_600" to 600L, "points_750" to 750L, "month_legend" to 1000L,
            "points_1200" to 1200L, "points_1500" to 1500L, "points_2000" to 2000L, "points_2500" to 2500L,
            "points_3000" to 3000L, "points_4000" to 4000L, "points_5000" to 5000L, "points_6000" to 6000L,
            "points_7500" to 7500L, "points_8500" to 8500L, "points_10000" to 10000L, "points_12500" to 12500L,
            "points_15000" to 15000L, "points_20000" to 20000L, "points_25000" to 25000L, "points_35000" to 35000L,
            "points_50000" to 50000L, "points_75000" to 75000L, "points_100000" to 100000L, "points_150000" to 150000L
        ).forEach { (id, target) -> check(id, allTimePoints >= target) }

        // 7. Lunar points (14)
        listOf(
            "lunar_1" to 1L, "lunar_3" to 3L, "lunar_5" to 5L, "lunar_10" to 10L,
            "lunar_15" to 15L, "lunar_25" to 25L, "lunar_35" to 35L, "lunar_50" to 50L,
            "lunar_75" to 75L, "lunar_100" to 100L, "lunar_150" to 150L, "lunar_250" to 250L,
            "lunar_500" to 500L, "lunar_1000" to 1000L
        ).forEach { (id, target) -> check(id, lunarPoints >= target) }

        // 8. Capture hours (when >= 0)
        if (captureHour in 0..23) {
            check("hour_midnight", captureHour == 0)
            check("hour_night_owl", captureHour in 1..2)
            check("hour_deep_night", captureHour in 3..5)
            check("early_bird", captureHour in 0..5)
            check("hour_dawn", captureHour in 6..8)
            check("hour_daylight", captureHour in 9..15)
            check("hour_dusk", captureHour in 16..19)
            check("hour_evening", captureHour in 20..23)

            check("exact_hour_01", captureHour == 1)
            check("exact_hour_02", captureHour == 2)
            check("exact_hour_04", captureHour == 4)
            check("exact_hour_05", captureHour == 5)
            check("exact_hour_07", captureHour == 7)
            check("exact_hour_12", captureHour == 12)
            check("exact_hour_18", captureHour == 18)
            check("exact_hour_19", captureHour == 19)
            check("exact_hour_20", captureHour == 20)
            check("exact_hour_21", captureHour == 21)
            check("exact_hour_22", captureHour == 22)
            check("exact_hour_23", captureHour == 23)

            val cal = Calendar.getInstance(GAME_TIMEZONE).apply { time = now }
            val dow = cal.get(Calendar.DAY_OF_WEEK)
            check("weekend_hunter", dow == Calendar.SATURDAY || dow == Calendar.SUNDAY)
            check("midweek_hunter", dow == Calendar.TUESDAY || dow == Calendar.WEDNESDAY || dow == Calendar.THURSDAY)
            check("world_observer", hasCountry)
        }

        // 9. Moon phases (case-insensitive match across FR/EN/FI)
        val normalizedPhase = moonPhase.lowercase(Locale.ROOT)
        if (normalizedPhase.isNotBlank()) {
            check("phase_new_moon", normalizedPhase.contains("nouvelle") || normalizedPhase.contains("new moon") || normalizedPhase.contains("uusikuu"))
            check("phase_waxing_crescent", normalizedPhase.contains("premier croissant") || normalizedPhase.contains("waxing crescent") || normalizedPhase.contains("kasvava sirppi"))
            check("phase_first_quarter", normalizedPhase.contains("premier quartier") || normalizedPhase.contains("first quarter") || normalizedPhase.contains("ensimmäinen neljännes"))
            check("phase_waxing_gibbous", normalizedPhase.contains("gibbeuse croissante") || normalizedPhase.contains("waxing gibbous") || normalizedPhase.contains("kasvava kuperakuu"))
            check("phase_full_moon", normalizedPhase.contains("pleine") || normalizedPhase.contains("full moon") || normalizedPhase.contains("täysikuu"))
            check("phase_waning_gibbous", normalizedPhase.contains("gibbeuse décroissante") || normalizedPhase.contains("waning gibbous") || normalizedPhase.contains("vähenevä kuperakuu"))
            check("phase_last_quarter", normalizedPhase.contains("dernier quartier") || normalizedPhase.contains("last quarter") || normalizedPhase.contains("viimeinen neljännes"))
            check("phase_waning_crescent", normalizedPhase.contains("dernier croissant") || normalizedPhase.contains("waning crescent") || normalizedPhase.contains("vähenevä sirppi"))
        }

        // 10. Social, Locker, Shop & Seasonal events
        check("card_stylist", cardCustomized)
        check("card_showcase", hasFeaturedTrophy)
        check("spotify_melomane", spotifyLinked)
        check("fav_music_set", hasFavoriteMusic)
        check("card_bio_writer", hasCustomBio)
        check("shop_first_buy", shopItemsCount >= 1)
        check("shop_collector_3", shopItemsCount >= 3)
        check("shop_collector_5", shopItemsCount >= 5)
        check("shop_collector_all", shopItemsCount >= 8)
        check("backdrop_stylist", hasCustomBackdrop)

        val activeSeasonal = activeSeasonalEvents(now)
        val seasonalIds = activeSeasonal.map { it.id }.toSet()
        check("event_hunter", (totalCaptures >= 1L && captureHour >= 0) && (hasActiveEvent || activeSeasonal.isNotEmpty()))
        if (totalCaptures >= 1L && captureHour >= 0) {
            check("christmas_moon", "christmas_lunar" in seasonalIds)
            check("solstice_moon", "winter_solstice" in seasonalIds || "summer_solstice" in seasonalIds)
            check("new_year_moon", "new_year_lunar" in seasonalIds)
            check("halloween_moon", "halloween_blood_moon" in seasonalIds)
        }

        return newly
    }

    fun computeProfileMilestoneTrophies(
        alreadyUnlocked: Set<String>,
        totalCaptures: Long,
        firstPlaces: Long,
        bestRank: Long,
        bestStreak: Long,
        allTimePoints: Long,
        lunarPoints: Long,
        spotifyLinked: Boolean,
        cardCustomized: Boolean,
        hasFeaturedTrophy: Boolean,
        hasFavoriteMusic: Boolean = false,
        hasCustomBio: Boolean = false,
        shopItemsCount: Int = 0,
        hasCustomBackdrop: Boolean = false
    ): List<TrophyDefinition> = computeNewTrophies(
        alreadyUnlocked = alreadyUnlocked,
        totalCaptures = totalCaptures,
        firstPlaces = firstPlaces,
        dailyRank = bestRank.toInt(),
        newStreak = bestStreak.toInt(),
        clarityScore = 0,
        captureHour = -1,
        allTimePoints = allTimePoints,
        lunarPoints = lunarPoints,
        moonPhase = "",
        hasActiveEvent = false,
        spotifyLinked = spotifyLinked,
        cardCustomized = cardCustomized,
        hasFeaturedTrophy = hasFeaturedTrophy,
        hasFavoriteMusic = hasFavoriteMusic,
        hasCustomBio = hasCustomBio,
        hasCountry = false,
        shopItemsCount = shopItemsCount,
        hasCustomBackdrop = hasCustomBackdrop
    )

    fun progressForTrophy(
        trophy: TrophyDefinition,
        profile: UserProfile?
    ): Float {
        if (profile == null) return 0f
        if (trophy.id in profile.unlockedTrophies) return 1f
        val current = when {
            trophy.id == "first_moon" || trophy.id.startsWith("captures_") -> profile.totalCaptures.toFloat()
            trophy.id == "prems_winner" || trophy.id.startsWith("wins_") -> profile.firstPlaces.toFloat()
            trophy.id == "rank_top100" -> if (profile.bestRank in 1..100) 1f else 0f
            trophy.id == "rank_top75" -> if (profile.bestRank in 1..75) 1f else 0f
            trophy.id == "rank_top50" -> if (profile.bestRank in 1..50) 1f else 0f
            trophy.id == "rank_top25" -> if (profile.bestRank in 1..25) 1f else 0f
            trophy.id == "rank_top15" -> if (profile.bestRank in 1..15) 1f else 0f
            trophy.id == "rank_top10" -> if (profile.bestRank in 1..10) 1f else 0f
            trophy.id == "rank_top5" -> if (profile.bestRank in 1..5) 1f else 0f
            trophy.id == "rank_top4" -> if (profile.bestRank in 1..4) 1f else 0f
            trophy.id == "podium_top3" -> if (profile.bestRank in 1..3) 1f else 0f
            trophy.id == "rank_runner_up" -> if (profile.bestRank in 1..2) 1f else 0f
            trophy.id.startsWith("streak_") -> profile.bestStreak.toFloat()
            trophy.id == "month_legend" || trophy.id.startsWith("points_") -> profile.allTimePoints.toFloat()
            trophy.id.startsWith("lunar_") -> profile.lunarPoints.toFloat()
            trophy.id == "spotify_melomane" -> if (profile.spotifyLinked) 1f else 0f
            trophy.id == "card_showcase" -> if (!profile.featuredTrophyId.isNullOrBlank()) 1f else 0f
            trophy.id == "fav_music_set" -> if (!profile.favoriteTrackTitle.isNullOrBlank()) 1f else 0f
            trophy.id == "card_bio_writer" -> if (!profile.cardBio.isNullOrBlank()) 1f else 0f
            trophy.id == "backdrop_stylist" -> if (profile.resolvedAppBackdrop() != AppBackdrop.MIDNIGHT) 1f else 0f
            trophy.id == "shop_first_buy" || trophy.id.startsWith("shop_collector_") -> profile.unlockedShopItems.size.toFloat()
            trophy.id == "card_stylist" -> if (!profile.cardBio.isNullOrBlank() || (profile.cardTheme != null && profile.cardTheme != "gold")) 1f else 0f
            trophy.id == ADMIN_TROPHY_ID -> if (ADMIN_TROPHY_ID in profile.unlockedTrophies) 1f else 0f
            else -> 0f
        }
        return (current / trophy.targetValue.toFloat()).coerceIn(0f, 1f)
    }
}
