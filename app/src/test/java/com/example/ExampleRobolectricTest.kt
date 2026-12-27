package com.example

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppTab
import com.example.data.CardTheme
import com.example.data.GameEvent
import com.example.data.PremsCatalog
import com.example.data.UserSettings
import com.example.notifications.DailyReminderReceiver
import com.example.notifications.DailyReminderScheduler
import com.example.spotify.SpotifyService
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.EnglishStrings
import com.example.ui.i18n.FinnishStrings
import com.example.ui.i18n.FrenchStrings
import com.example.ui.i18n.stringsFor
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val activityRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertTrue("Expected non-blank app_name", appName.isNotBlank())
    }

    @Test
    fun `all app strings implementations load without ClassFormatError`() {
        assertEquals(AppLanguage.FR, stringsFor(AppLanguage.FR).language)
        assertEquals(AppLanguage.EN, stringsFor(AppLanguage.EN).language)
        assertEquals(AppLanguage.FI, stringsFor(AppLanguage.FI).language)
        assertTrue(FrenchStrings.playerCardFeaturedTrophy.isNotBlank())
        assertTrue(EnglishStrings.playerCardFeaturedTrophy.isNotBlank())
        assertTrue(FinnishStrings.playerCardFeaturedTrophy.isNotBlank())
        assertTrue(FrenchStrings.lbSearchPlaceholder.isNotBlank())
    }

    @Test
    fun `trophy catalog has 200 distinct trophies, balanced events, shop, locker and country heatmap helpers`() {
        assertEquals("Expected 200 distinct trophies", 200, PremsCatalog.trophies.size)
        assertEquals(200, PremsCatalog.trophies.map { it.id }.distinct().size)
        assertEquals(25L, PremsCatalog.MAX_EVENT_BONUS_POINTS)
        assertTrue(PremsCatalog.seasonalEvents.all { it.bonusPoints in 1L..PremsCatalog.MAX_EVENT_BONUS_POINTS })
        assertTrue(PremsCatalog.shopItems.size >= 9)

        val cal = Calendar.getInstance(PremsCatalog.GAME_TIMEZONE).apply {
            set(2026, Calendar.DECEMBER, 24, 12, 0, 0)
        }
        val christmasEvents = PremsCatalog.activeSeasonalEvents(cal.time)
        assertTrue(christmasEvents.any { it.id == "christmas_lunar" })

        val cardTrophies = PremsCatalog.computeProfileMilestoneTrophies(
            alreadyUnlocked = emptySet(),
            totalCaptures = 0,
            firstPlaces = 0,
            bestRank = 0,
            bestStreak = 0,
            allTimePoints = 0,
            lunarPoints = 0,
            spotifyLinked = false,
            cardCustomized = true,
            hasFeaturedTrophy = true,
            hasFavoriteMusic = true,
            hasCustomBio = true,
            shopItemsCount = 1,
            hasCustomBackdrop = true
        )
        assertTrue(cardTrophies.any { it.id == "card_stylist" })
        assertTrue(cardTrophies.any { it.id == "card_showcase" })
        assertTrue(cardTrophies.any { it.id == "shop_first_buy" })
        assertTrue(cardTrophies.any { it.id == "backdrop_stylist" })
        assertEquals(CardTheme.VIOLET, CardTheme.fromKey("violet"))
        assertEquals(CardTheme.AURORA, CardTheme.fromKey("aurora"))
        assertEquals(CardTheme.GOLD, CardTheme.fromKey("unknown"))

        assertTrue(FrenchStrings.lockerTitle.isNotBlank())
        assertTrue(FrenchStrings.worldMapTitle.isNotBlank())
        assertTrue(FrenchStrings.settingsDeleteAccountBtn.isNotBlank())

        assertEquals("FR", com.example.data.CountryCatalog.normalizeCode(" fr "))
        assertEquals(null, com.example.data.CountryCatalog.normalizeCode("FRANCE"))
        val stats = com.example.data.CountryCatalog.buildCountryStats(
            captures = listOf(
                com.example.data.MoonCapture(userId = "u1", countryCode = "FR"),
                com.example.data.MoonCapture(userId = "u2", countryCode = "fr"),
                com.example.data.MoonCapture(userId = "u3", countryCode = "FI")
            ),
            locale = java.util.Locale.FRENCH
        )
        assertEquals(2, stats.size)
        assertEquals("FR", stats.first().countryCode)
        assertEquals(2, stats.first().count)

        val withFav = com.example.data.UserProfile(
            userId = "u1",
            displayName = "Luna",
            favoriteTrackTitle = "Clair de Lune",
            favoriteTrackArtist = "Debussy",
            favoriteTrackUrl = "https://open.spotify.com/track/abc123",
            favoriteTrackPreviewUrl = "https://example.com/preview.m4a",
            unlockedShopItems = listOf("backdrop_nebula"),
            appBackdrop = "nebula",
            countryCode = "FR"
        )
        val favInfo = withFav.favoriteTrackInfo()
        assertTrue(favInfo != null)
        assertEquals("Clair de Lune — Debussy", favInfo?.displayLabel)
        assertEquals(true, favInfo?.isFavoriteTrack)
        assertEquals("abc123", favInfo?.trackId)
        assertEquals(com.example.data.AppBackdrop.NEBULA, withFav.resolvedAppBackdrop())
    }

    @Test
    fun `tabs include daily shop, exclude season pass, and rotate unowned items across categories`() {
        assertEquals(
            listOf(AppTab.HOME, AppTab.LEADERBOARD, AppTab.SHOP, AppTab.TROPHIES, AppTab.ADMIN),
            AppTab.entries
        )
        assertFalse(PremsCatalog.trophies.any { it.id == "multiplayer_crew" })
        assertEquals(14, PremsCatalog.MAX_PSEUDO_LENGTH)
        assertTrue("Expected 100+ shop cosmetics", PremsCatalog.shopItems.size >= 100)
        assertEquals(40, com.example.data.CosmeticsCatalog.themes.size)
        assertEquals(32, com.example.data.CosmeticsCatalog.frames.size)
        assertEquals(32, com.example.data.CosmeticsCatalog.exclusiveAvatars.size)

        val cal = Calendar.getInstance(PremsCatalog.GAME_TIMEZONE).apply {
            set(2026, Calendar.DECEMBER, 22, 12, 0, 0)
        }
        val daily = PremsCatalog.dailyRotatingShopItems(unlockedIds = emptySet(), now = cal.time, maxItems = 4)
        assertEquals(4, daily.size)
        assertEquals(
            setOf(
                com.example.data.ShopItemCategory.AVATAR_ICON,
                com.example.data.ShopItemCategory.BACKDROP,
                com.example.data.ShopItemCategory.CARD_THEME,
                com.example.data.ShopItemCategory.CARD_FRAME
            ),
            daily.map { it.category }.toSet()
        )
        val ownedFirstTwo = daily.take(2).map { it.id }.toSet()
        val filteredDaily = PremsCatalog.dailyRotatingShopItems(unlockedIds = ownedFirstTwo, now = cal.time, maxItems = 4)
        assertTrue(filteredDaily.none { it.id in ownedFirstTwo })
        assertEquals(4, filteredDaily.size)

        val allOwned = PremsCatalog.shopItems.map { it.id }.toSet()
        assertTrue(PremsCatalog.dailyRotatingShopItems(unlockedIds = allOwned, now = cal.time).isEmpty())

        // Admin bonus trophy is outside the 200 regular trophies and named ADMIN
        assertEquals(200, PremsCatalog.trophies.size)
        assertFalse(PremsCatalog.trophies.any { it.id == PremsCatalog.ADMIN_TROPHY_ID })
        val adminTrophy = PremsCatalog.trophyById(PremsCatalog.ADMIN_TROPHY_ID)
        assertTrue(adminTrophy != null)
        assertEquals("ADMIN", adminTrophy?.title)
        assertEquals("ADMIN", PremsCatalog.localizedTrophy(adminTrophy!!, AppLanguage.EN).first)
        assertEquals("ADMIN", PremsCatalog.localizedTrophy(adminTrophy, AppLanguage.FI).first)
        assertEquals(1, PremsCatalog.regularUnlockedCount(listOf("first_moon", PremsCatalog.ADMIN_TROPHY_ID)))

        // Admin cosmetics exist, start with admin_, resolve cleanly, and stay out of the public shop
        assertTrue(com.example.data.CosmeticsCatalog.adminThemes.isNotEmpty())
        assertTrue(com.example.data.CosmeticsCatalog.adminFrames.isNotEmpty())
        assertTrue(com.example.data.CosmeticsCatalog.adminAvatars.isNotEmpty())
        assertTrue(com.example.data.CosmeticsCatalog.adminThemes.all { it.adminOnly && it.key.startsWith("admin_") })
        assertTrue(com.example.data.CosmeticsCatalog.adminFrames.all { it.adminOnly && it.key.startsWith("admin_") })
        assertTrue(com.example.data.CosmeticsCatalog.adminAvatars.all { it.adminOnly && it.key.startsWith("admin_") })
        val adminCosmeticKeys = (
            com.example.data.CosmeticsCatalog.adminThemes.map { it.key } +
                com.example.data.CosmeticsCatalog.adminFrames.map { it.key } +
                com.example.data.CosmeticsCatalog.adminAvatars.map { it.key }
            ).toSet()
        assertTrue(PremsCatalog.shopItems.none { it.cosmeticKey in adminCosmeticKeys })

        assertTrue(FrenchStrings.navShop.isNotBlank())
    }

    @Test
    fun `spotify callback uri matcher accepts only prems callback scheme`() {
        assertTrue(SpotifyService.isCallbackUri(Uri.parse("prems://spotify-callback?code=abc&state=xyz")))
        assertFalse(SpotifyService.isCallbackUri(Uri.parse("https://open.spotify.com/track/123")))
        assertFalse(SpotifyService.isCallbackUri(null))
    }

    @Test
    fun `admin and seasonal event notifications only mark keys once permission is granted`() = runTest {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val notifManager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shadowNotif = Shadows.shadowOf(notifManager)
        val shadowApp = Shadows.shadowOf(app)

        val adminEvent = GameEvent(
            id = "ev_test_1",
            title = "Nuit des Étoiles",
            description = "Bonus ce soir !",
            bonusPoints = 10L,
            status = "ACTIVE"
        )

        // 1. Without POST_NOTIFICATIONS permission, nothing is posted and key is NOT marked
        shadowApp.denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        DailyReminderScheduler.notifyAdminEvents(app, listOf(adminEvent), AppLanguage.FR)
        assertEquals(0, shadowNotif.allNotifications.size)
        assertFalse("admin_ev_test_1" in DailyReminderScheduler.readNotifiedKeys(app))

        // 2. Once granted, notification posts and key IS marked (and deduplicated)
        shadowApp.grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        DailyReminderScheduler.notifyAdminEvents(app, listOf(adminEvent), AppLanguage.FR)
        assertTrue(shadowNotif.allNotifications.isNotEmpty())
        assertTrue("admin_ev_test_1" in DailyReminderScheduler.readNotifiedKeys(app))

        val countAfterFirst = shadowNotif.allNotifications.size
        DailyReminderScheduler.notifyAdminEvents(app, listOf(adminEvent), AppLanguage.FR)
        assertEquals(countAfterFirst, shadowNotif.allNotifications.size)
    }

    @Test
    fun `multiple reminders with arbitrary minutes resolve, persist, schedule and cancel`() = runTest {
        val legacySettings = UserSettings(reminderHour = 21L, reminderMinute = 37L)
        assertEquals(listOf(21 to 37), legacySettings.resolvedReminderTimes())

        val multiSettings = UserSettings(
            reminderTimes = listOf("22:43", "07:05", "invalid", "07:05", "18:59")
        )
        assertEquals(
            listOf(7 to 5, 18 to 59, 22 to 43),
            multiSettings.resolvedReminderTimes()
        )

        val app = ApplicationProvider.getApplicationContext<Application>()
        val times = listOf(6 to 17, 21 to 42, 23 to 59)
        DailyReminderScheduler.saveLocalPrefsSync(app, true, times, "fr", pendingCloudSync = true)
        val fastLocal = DailyReminderScheduler.readLocalPrefsFullFast(app)
        assertTrue(fastLocal != null && fastLocal.hasStoredPrefs)
        assertTrue(fastLocal!!.enabled)
        assertEquals(times, fastLocal.reminderTimes)
        assertTrue(fastLocal.pendingCloudSync)

        DailyReminderScheduler.markCloudSettingsSynced(app)
        val afterCloudSync = DailyReminderScheduler.readLocalPrefsFullFast(app)
        assertFalse(afterCloudSync!!.pendingCloudSync)
        assertEquals(times, afterCloudSync.reminderTimes)

        DailyReminderScheduler.saveLocalPrefs(app, true, times, "fr")
        val (enabled, loadedTimes) = DailyReminderScheduler.readLocalPrefs(app)
        assertTrue(enabled)
        assertEquals(times, loadedTimes)

        val alarmManager = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarm = Shadows.shadowOf(alarmManager)

        DailyReminderScheduler.scheduleDailyReminders(app, times)
        assertEquals(3, shadowAlarm.scheduledAlarms.size)

        DailyReminderScheduler.cancelDailyReminder(app)
        assertEquals(0, shadowAlarm.scheduledAlarms.size)

        // Verify DailyReminderReceiver posts high-importance notification even when app is closed
        val shadowApp = Shadows.shadowOf(app)
        shadowApp.grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val notifManager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shadowNotif = Shadows.shadowOf(notifManager)
        val beforeCount = shadowNotif.allNotifications.size

        val receiver = DailyReminderReceiver()
        val triggerIntent = Intent(app, DailyReminderReceiver::class.java).apply {
            putExtra(DailyReminderScheduler.EXTRA_REMINDER_HOUR, 21)
            putExtra(DailyReminderScheduler.EXTRA_REMINDER_MINUTE, 42)
        }
        receiver.onReceive(app, triggerIntent)
        val deadline = System.currentTimeMillis() + 3_000L
        while (System.currentTimeMillis() < deadline &&
            (shadowNotif.allNotifications.size <= beforeCount || shadowAlarm.scheduledAlarms.size < 3)
        ) {
            Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
            Thread.sleep(50)
        }

        assertTrue(shadowNotif.allNotifications.size > beforeCount)
        assertEquals(3, shadowAlarm.scheduledAlarms.size)
        assertFalse(
            DailyReminderScheduler.postReminderSlotIfNotPostedToday(app, 21, 42, AppLanguage.FR)
        )
        assertTrue(
            DailyReminderScheduler.postReminderSlotIfNotPostedToday(app, 6, 17, AppLanguage.FR)
        )

        // Verify background missed-slot catch-up posts only slots scheduled before their target minute
        val nowCal = Calendar.getInstance()
        val pastCal = (nowCal.clone() as Calendar).apply { add(Calendar.MINUTE, -2) }
        val pastSlot = pastCal.get(Calendar.HOUR_OF_DAY) to pastCal.get(Calendar.MINUTE)
        DailyReminderScheduler.saveLocalPrefsSync(app, true, listOf(pastSlot), "fr")
        DailyReminderScheduler.scheduleDailyReminders(app, listOf(pastSlot))
        // Simulate that the alarm was scheduled 5 minutes ago and just got missed while app was closed
        app.getSharedPreferences("prems_alarm_slots", Context.MODE_PRIVATE)
            .edit()
            .putLong("last_scheduled_at_ms", nowCal.timeInMillis - 5 * 60_000L)
            .putStringSet("posted_reminder_slots", emptySet())
            .commit()
        val countBeforeCatchup = shadowNotif.allNotifications.size
        val caughtUp = DailyReminderScheduler.deliverMissedRemindersIfAny(app, nowCal.timeInMillis)
        assertEquals(1, caughtUp)
        assertTrue(shadowNotif.allNotifications.size > countBeforeCatchup)
        assertEquals(0, DailyReminderScheduler.deliverMissedRemindersIfAny(app, nowCal.timeInMillis))

        // Verify ACTION_TEST_REMINDER posts even when daily reminders are disabled and records TEST_BG_OK
        DailyReminderScheduler.saveLocalPrefsSync(app, false, listOf(pastSlot), "fr")
        val beforeTestAlarm = shadowNotif.allNotifications.size
        val testIntent = Intent(app, DailyReminderReceiver::class.java).apply {
            action = DailyReminderScheduler.ACTION_TEST_REMINDER
            putExtra("sync_language_code", "fr")
        }
        receiver.onReceive(app, testIntent)
        assertTrue(shadowNotif.allNotifications.size > beforeTestAlarm)
        val diag = DailyReminderScheduler.readDiagnostics(app, listOf(pastSlot), true)
        assertEquals("TEST_BG_OK", diag.lastTriggerSource)
        assertTrue(diag.lastTriggerAtMs != null && diag.lastTriggerAtMs!! > 0L)
        assertTrue(diag.dailyChannelActive)
        assertTrue(diag.eventsChannelActive)

        // Verify rescheduling a future slot for today clears stale posted slot entry so it can ring again
        val futureCal = (nowCal.clone() as Calendar).apply { add(Calendar.MINUTE, 5) }
        if (futureCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR)) {
            val futureSlot = futureCal.get(Calendar.HOUR_OF_DAY) to futureCal.get(Calendar.MINUTE)
            val dateFmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            val staleKey = "${dateFmt.format(nowCal.time)}_${UserSettings.formatReminderTime(futureSlot.first, futureSlot.second)}"
            app.getSharedPreferences("prems_alarm_slots", Context.MODE_PRIVATE)
                .edit()
                .putStringSet("posted_reminder_slots", setOf(staleKey))
                .commit()
            DailyReminderScheduler.scheduleDailyReminders(app, listOf(futureSlot))
            val remainingPosted = app.getSharedPreferences("prems_alarm_slots", Context.MODE_PRIVATE)
                .getStringSet("posted_reminder_slots", emptySet()).orEmpty()
            assertFalse(staleKey in remainingPosted)
        }
    }

    @Test
    fun `mainActivity launches without crashing`() {
        activityRule.waitForIdle()
        assertTrue("MainActivity should launch cleanly", !activityRule.activity.isFinishing)
    }
}
