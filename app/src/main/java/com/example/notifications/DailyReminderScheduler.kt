package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.MainActivity
import com.example.R
import com.example.data.GameEvent
import com.example.data.PendingSignupProfile
import com.example.data.PremsCatalog
import com.example.data.UserSettings
import com.example.firebase.configureAppCheck
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.stringsFor
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

private val Context.premsPrefs by preferencesDataStore(name = "prems_notification_prefs")

object DailyReminderScheduler {
    const val CHANNEL_ID = "prems_daily_reminder_v2"
    const val CHANNEL_EVENTS = "prems_events"
    const val ACTION_DAILY_REMINDER = "com.example.notifications.ACTION_DAILY_REMINDER"
    const val ACTION_TEST_REMINDER = "com.example.notifications.ACTION_TEST_REMINDER"
    private const val NOTIFICATION_ID = 2026
    private const val TEST_NOTIFICATION_ID = 2027
    private const val NOTIFICATION_ID_SLOT_BASE = 20000
    private const val REQUEST_CODE = 9001
    private const val REQUEST_CODE_TEST = 9099
    private const val REQUEST_CODE_BASE = 9100
    private const val SHOW_INTENT_OFFSET = 5000
    private const val ALARM_SLOTS_PREFS = "prems_alarm_slots"
    private const val KEY_ACTIVE_REQ_CODES = "active_req_codes"
    private const val KEY_SYNC_ENABLED = "sync_notif_enabled"
    private const val KEY_SYNC_TIMES_CSV = "sync_reminder_times_csv"
    private const val KEY_SYNC_LANG = "sync_language_code"
    private const val KEY_SYNC_PENDING_CLOUD = "sync_pending_cloud"
    private const val KEY_LAST_SCHEDULED_AT_MS = "last_scheduled_at_ms"
    private const val KEY_LAST_SCHEDULE_MODE = "last_schedule_mode"
    private const val KEY_LAST_TRIGGER_MS = "last_trigger_ms"
    private const val KEY_LAST_TRIGGER_SOURCE = "last_trigger_source"
    private const val KEY_POSTED_SLOTS = "posted_reminder_slots"
    private const val EVENT_SYNC_WORK_NAME_OLD = "prems_event_sync_periodic_v2"
    private const val EVENT_SYNC_WORK_NAME = "prems_event_sync_periodic_v3"
    private const val REMINDER_WORK_TAG = "prems_daily_reminder_work"

    data class LocalReminderPrefs(
        val hasStoredPrefs: Boolean,
        val enabled: Boolean,
        val reminderTimes: List<Pair<Int, Int>>,
        val language: AppLanguage,
        val pendingCloudSync: Boolean
    )

    data class NotificationDiagnostics(
        val systemNotifAllowed: Boolean,
        val dailyChannelActive: Boolean,
        val dailyChannelHeadsUp: Boolean,
        val eventsChannelActive: Boolean,
        val exactAlarmsAllowed: Boolean,
        val ignoringBatteryOptimizations: Boolean,
        val scheduleMode: String,
        val nextTriggerAtMs: Long?,
        val lastTriggerAtMs: Long?,
        val lastTriggerSource: String?
    )

    const val EXTRA_REMINDER_HOUR = "reminder_hour"
    const val EXTRA_REMINDER_MINUTE = "reminder_minute"

    private val KEY_ENABLED = booleanPreferencesKey("notif_enabled")
    private val KEY_HOUR = intPreferencesKey("notif_hour")
    private val KEY_MINUTE = intPreferencesKey("notif_minute")
    private val KEY_REMINDER_TIMES_CSV = stringPreferencesKey("notif_reminder_times_csv")
    private val KEY_LANG = stringPreferencesKey("language_code")
    private val KEY_NOTIFIED_EVENT_KEYS = stringSetPreferencesKey("notified_event_keys")
    private val KEY_NOTIF_PERM_ASKED = booleanPreferencesKey("notif_perm_asked")
    private val KEY_DRAFT_HAS = booleanPreferencesKey("signup_draft_has")
    private val KEY_DRAFT_FIRST_NAME = stringPreferencesKey("signup_draft_first_name")
    private val KEY_DRAFT_PSEUDO = stringPreferencesKey("signup_draft_pseudo")
    private val KEY_DRAFT_AVATAR_ICON = stringPreferencesKey("signup_draft_avatar_icon")
    private val KEY_DRAFT_AVATAR_PHOTO = stringPreferencesKey("signup_draft_avatar_photo")
    private val KEY_DRAFT_FAV_TITLE = stringPreferencesKey("signup_draft_fav_title")
    private val KEY_DRAFT_FAV_ARTIST = stringPreferencesKey("signup_draft_fav_artist")
    private val KEY_DRAFT_FAV_URL = stringPreferencesKey("signup_draft_fav_url")
    private val KEY_DRAFT_FAV_PREVIEW = stringPreferencesKey("signup_draft_fav_preview")
    private val KEY_SKIP_AUTO_WELCOME = booleanPreferencesKey("skip_auto_welcome")

    fun hasNotificationPermission(context: Context): Boolean {
        val channelEnabled = try {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        } catch (_: Exception) {
            true
        }
        if (!channelEnabled) return false
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun hasPromptedNotificationPermission(context: Context): Boolean {
        val prefs = context.premsPrefs.data.first()
        return prefs[KEY_NOTIF_PERM_ASKED] == true
    }

    suspend fun markNotificationPermissionPrompted(context: Context) {
        context.premsPrefs.edit { prefs ->
            prefs[KEY_NOTIF_PERM_ASKED] = true
        }
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return alarmManager.canScheduleExactAlarms()
    }

    fun requestExactAlarmPermission(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
        }
    }

    fun openChannelSettings(context: Context, channelId: String) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                putExtra(Settings.EXTRA_CHANNEL_ID, channelId)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
        }
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return true
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun openBatteryOptimizationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
        }
    }

    fun getChannelImportance(context: Context, channelId: String): Int {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return NotificationManager.IMPORTANCE_HIGH
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return NotificationManager.IMPORTANCE_HIGH
        return manager.getNotificationChannel(channelId)?.importance ?: NotificationManager.IMPORTANCE_HIGH
    }

    fun isChannelEnabled(context: Context, channelId: String): Boolean =
        getChannelImportance(context, channelId) != NotificationManager.IMPORTANCE_NONE

    fun recordLastTrigger(context: Context, source: String, timestampMs: Long = System.currentTimeMillis()) {
        context.getSharedPreferences(ALARM_SLOTS_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_LAST_TRIGGER_MS, timestampMs)
            .putString(KEY_LAST_TRIGGER_SOURCE, source)
            .apply()
    }

    fun readDiagnostics(context: Context, reminderTimes: List<Pair<Int, Int>>, enabled: Boolean): NotificationDiagnostics {
        ensureChannel(context)
        val sp = context.getSharedPreferences(ALARM_SLOTS_PREFS, Context.MODE_PRIVATE)
        val dailyImp = getChannelImportance(context, CHANNEL_ID)
        val eventsImp = getChannelImportance(context, CHANNEL_EVENTS)
        val nextMs = if (enabled && reminderTimes.isNotEmpty()) {
            val nowMs = System.currentTimeMillis()
            UserSettings.normalizeReminderTimes(reminderTimes)
                .minOfOrNull { (h, m) -> nextReminderTriggerTimeMillis(h, m, nowMs) }
        } else {
            null
        }
        val lastTriggerMs = sp.getLong(KEY_LAST_TRIGGER_MS, 0L).takeIf { it > 0L }
        return NotificationDiagnostics(
            systemNotifAllowed = hasNotificationPermission(context),
            dailyChannelActive = dailyImp != NotificationManager.IMPORTANCE_NONE,
            dailyChannelHeadsUp = dailyImp >= NotificationManager.IMPORTANCE_HIGH,
            eventsChannelActive = eventsImp != NotificationManager.IMPORTANCE_NONE,
            exactAlarmsAllowed = canScheduleExactAlarms(context),
            ignoringBatteryOptimizations = isIgnoringBatteryOptimizations(context),
            scheduleMode = sp.getString(KEY_LAST_SCHEDULE_MODE, "NONE").orEmpty().ifBlank { "NONE" },
            nextTriggerAtMs = nextMs,
            lastTriggerAtMs = lastTriggerMs,
            lastTriggerSource = sp.getString(KEY_LAST_TRIGGER_SOURCE, null)
        )
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val dailyChannel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notif_channel_desc)
                enableVibration(true)
            }
            val eventsChannel = NotificationChannel(
                CHANNEL_EVENTS,
                context.getString(R.string.notif_channel_events_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notif_channel_events_desc)
                enableVibration(true)
            }
            manager.createNotificationChannel(dailyChannel)
            manager.createNotificationChannel(eventsChannel)
        }
    }

    fun observeLanguage(context: Context): Flow<AppLanguage> =
        context.premsPrefs.data.map { prefs ->
            AppLanguage.fromCode(prefs[KEY_LANG])
        }

    suspend fun saveLanguage(context: Context, language: AppLanguage) {
        context.getSharedPreferences(ALARM_SLOTS_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SYNC_LANG, language.code)
            .apply()
        context.premsPrefs.edit { prefs ->
            prefs[KEY_LANG] = language.code
        }
    }

    suspend fun readLanguage(context: Context): AppLanguage {
        val prefs = context.premsPrefs.data.first()
        return AppLanguage.fromCode(prefs[KEY_LANG])
    }

    suspend fun savePendingSignupDraft(context: Context, draft: PendingSignupProfile) {
        context.premsPrefs.edit { prefs ->
            prefs[KEY_DRAFT_HAS] = true
            prefs[KEY_DRAFT_FIRST_NAME] = draft.firstName.trim().take(50)
            prefs[KEY_DRAFT_PSEUDO] = draft.pseudo.trim().take(PremsCatalog.MAX_PSEUDO_LENGTH)
            prefs[KEY_DRAFT_AVATAR_ICON] = draft.avatarIcon.trim().take(32)
            val photo = draft.avatarPhotoBase64?.takeIf { it.isNotBlank() }?.take(120_000)
            if (photo != null) {
                prefs[KEY_DRAFT_AVATAR_PHOTO] = photo
            } else {
                prefs.remove(KEY_DRAFT_AVATAR_PHOTO)
            }
            prefs[KEY_DRAFT_FAV_TITLE] = draft.favoriteTrackTitle.trim().take(120)
            prefs[KEY_DRAFT_FAV_ARTIST] = draft.favoriteTrackArtist.trim().take(120)
            prefs[KEY_DRAFT_FAV_URL] = draft.favoriteTrackUrl.trim().take(300)
            prefs[KEY_DRAFT_FAV_PREVIEW] = draft.favoriteTrackPreviewUrl.trim().take(500)
            prefs[KEY_SKIP_AUTO_WELCOME] = true
        }
    }

    suspend fun readPendingSignupDraft(context: Context): PendingSignupProfile? {
        val prefs = context.premsPrefs.data.first()
        if (prefs[KEY_DRAFT_HAS] != true) return null
        return PendingSignupProfile(
            firstName = prefs[KEY_DRAFT_FIRST_NAME].orEmpty(),
            pseudo = prefs[KEY_DRAFT_PSEUDO].orEmpty(),
            avatarIcon = prefs[KEY_DRAFT_AVATAR_ICON].orEmpty().ifBlank { "moon" },
            avatarPhotoBase64 = prefs[KEY_DRAFT_AVATAR_PHOTO]?.takeIf { it.isNotBlank() },
            favoriteTrackTitle = prefs[KEY_DRAFT_FAV_TITLE].orEmpty(),
            favoriteTrackArtist = prefs[KEY_DRAFT_FAV_ARTIST].orEmpty(),
            favoriteTrackUrl = prefs[KEY_DRAFT_FAV_URL].orEmpty(),
            favoriteTrackPreviewUrl = prefs[KEY_DRAFT_FAV_PREVIEW].orEmpty()
        )
    }

    suspend fun clearPendingSignupDraft(context: Context) {
        context.premsPrefs.edit { prefs ->
            prefs.remove(KEY_DRAFT_HAS)
            prefs.remove(KEY_DRAFT_FIRST_NAME)
            prefs.remove(KEY_DRAFT_PSEUDO)
            prefs.remove(KEY_DRAFT_AVATAR_ICON)
            prefs.remove(KEY_DRAFT_AVATAR_PHOTO)
            prefs.remove(KEY_DRAFT_FAV_TITLE)
            prefs.remove(KEY_DRAFT_FAV_ARTIST)
            prefs.remove(KEY_DRAFT_FAV_URL)
            prefs.remove(KEY_DRAFT_FAV_PREVIEW)
        }
    }

    fun observeSkipAutoWelcome(context: Context): Flow<Boolean> =
        context.premsPrefs.data.map { prefs -> prefs[KEY_SKIP_AUTO_WELCOME] == true }

    suspend fun clearSkipAutoWelcome(context: Context) {
        context.premsPrefs.edit { prefs -> prefs.remove(KEY_SKIP_AUTO_WELCOME) }
    }

    suspend fun saveLocalPrefs(
        context: Context,
        enabled: Boolean,
        reminderTimes: List<Pair<Int, Int>>,
        languageCode: String,
        pendingCloudSync: Boolean = true
    ) {
        saveLocalPrefsSync(context, enabled, reminderTimes, languageCode, pendingCloudSync)
        val normalized = UserSettings.normalizeReminderTimes(reminderTimes)
        val first = normalized.first()
        val csv = normalized.joinToString(",") { (h, m) -> UserSettings.formatReminderTime(h, m) }
        context.premsPrefs.edit { prefs ->
            prefs[KEY_ENABLED] = enabled
            prefs[KEY_HOUR] = first.first
            prefs[KEY_MINUTE] = first.second
            prefs[KEY_REMINDER_TIMES_CSV] = csv
            prefs[KEY_LANG] = languageCode
        }
    }

    fun saveLocalPrefsSync(
        context: Context,
        enabled: Boolean,
        reminderTimes: List<Pair<Int, Int>>,
        languageCode: String,
        pendingCloudSync: Boolean = true
    ) {
        val normalized = UserSettings.normalizeReminderTimes(reminderTimes)
        val csv = normalized.joinToString(",") { (h, m) -> UserSettings.formatReminderTime(h, m) }
        context.getSharedPreferences(ALARM_SLOTS_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SYNC_ENABLED, enabled)
            .putString(KEY_SYNC_TIMES_CSV, csv)
            .putString(KEY_SYNC_LANG, languageCode)
            .putBoolean(KEY_SYNC_PENDING_CLOUD, pendingCloudSync)
            .commit()
    }

    fun markCloudSettingsSynced(context: Context) {
        context.getSharedPreferences(ALARM_SLOTS_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SYNC_PENDING_CLOUD, false)
            .commit()
    }

    suspend fun readLocalPrefs(context: Context): Pair<Boolean, List<Pair<Int, Int>>> {
        readLocalPrefsFullFast(context)?.let { fast ->
            if (fast.hasStoredPrefs) {
                return fast.enabled to fast.reminderTimes
            }
        }
        val prefs = context.premsPrefs.data.first()
        val enabled = prefs[KEY_ENABLED] ?: true
        val csv = prefs[KEY_REMINDER_TIMES_CSV].orEmpty()
        val parsed = csv.split(",")
            .mapNotNull { token ->
                if (token.isBlank()) null else UserSettings.parseReminderTimeString(token)
            }
        val fallback = listOf((prefs[KEY_HOUR] ?: 21).coerceIn(0, 23) to (prefs[KEY_MINUTE] ?: 0).coerceIn(0, 59))
        return enabled to UserSettings.normalizeReminderTimes(parsed.ifEmpty { fallback })
    }

    fun readLocalPrefsFullFast(context: Context): LocalReminderPrefs? {
        val sp = context.getSharedPreferences(ALARM_SLOTS_PREFS, Context.MODE_PRIVATE)
        if (!sp.contains(KEY_SYNC_ENABLED) && !sp.contains(KEY_SYNC_TIMES_CSV)) return null
        val enabled = sp.getBoolean(KEY_SYNC_ENABLED, true)
        val csv = sp.getString(KEY_SYNC_TIMES_CSV, "").orEmpty()
        val parsed = csv.split(",")
            .mapNotNull { token ->
                if (token.isBlank()) null else UserSettings.parseReminderTimeString(token)
            }
        val lang = AppLanguage.fromCode(sp.getString(KEY_SYNC_LANG, null))
        val pending = sp.getBoolean(KEY_SYNC_PENDING_CLOUD, false)
        return LocalReminderPrefs(
            hasStoredPrefs = true,
            enabled = enabled,
            reminderTimes = UserSettings.normalizeReminderTimes(parsed),
            language = lang,
            pendingCloudSync = pending
        )
    }

    suspend fun readLocalPrefsFull(context: Context): LocalReminderPrefs {
        readLocalPrefsFullFast(context)?.let { return it }
        val (enabled, times) = readLocalPrefs(context)
        val lang = readLanguage(context)
        val hasAny = context.premsPrefs.data.first().let {
            it.contains(KEY_ENABLED) || it.contains(KEY_REMINDER_TIMES_CSV) || it.contains(KEY_HOUR)
        }
        return LocalReminderPrefs(
            hasStoredPrefs = hasAny,
            enabled = enabled,
            reminderTimes = times,
            language = lang,
            pendingCloudSync = false
        )
    }

    fun readSyncPrefsFast(context: Context): Triple<Boolean, List<Pair<Int, Int>>, AppLanguage>? {
        val full = readLocalPrefsFullFast(context) ?: return null
        return Triple(full.enabled, full.reminderTimes, full.language)
    }

    suspend fun readSyncOrDataStorePrefs(context: Context): Triple<Boolean, List<Pair<Int, Int>>, AppLanguage> {
        readSyncPrefsFast(context)?.let { return it }
        val (enabled, times) = readLocalPrefs(context)
        val lang = readLanguage(context)
        return Triple(enabled, times, lang)
    }

    private fun localDateKey(timeMs: Long = System.currentTimeMillis()): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date(timeMs))
    }

    fun reminderRequestCode(hour: Int, minute: Int): Int =
        REQUEST_CODE_BASE + hour.coerceIn(0, 23) * 60 + minute.coerceIn(0, 59)

    fun reminderNotificationId(hour: Int, minute: Int): Int =
        NOTIFICATION_ID_SLOT_BASE + hour.coerceIn(0, 23) * 60 + minute.coerceIn(0, 59)

    fun postReminderSlotIfNotPostedToday(
        context: Context,
        hour: Int,
        minute: Int,
        language: AppLanguage,
        nowMs: Long = System.currentTimeMillis()
    ): Boolean {
        val sp = context.getSharedPreferences(ALARM_SLOTS_PREFS, Context.MODE_PRIVATE)
        val dateKey = localDateKey(nowMs)
        val slotKey = "${dateKey}_${UserSettings.formatReminderTime(hour, minute)}"
        val postedSet = sp.getStringSet(KEY_POSTED_SLOTS, emptySet()).orEmpty()
        if (slotKey in postedSet) {
            return false
        }
        val notifId = reminderNotificationId(hour, minute)
        val posted = showMoonNotification(context, language, notifId)
        if (posted) {
            val updated = (postedSet + slotKey).toList().takeLast(40).toSet()
            sp.edit().putStringSet(KEY_POSTED_SLOTS, updated).commit()
        }
        return posted
    }

    fun nextReminderTriggerTimeMillis(hour: Int, minute: Int, nowMs: Long = System.currentTimeMillis()): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMs) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return calendar.timeInMillis
    }

    fun scheduleTestReminderInSeconds(
        context: Context,
        delaySeconds: Int = 10,
        language: AppLanguage = AppLanguage.FR
    ): String {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerMs = System.currentTimeMillis() + delaySeconds.coerceIn(3, 120) * 1_000L
        val intent = Intent(context, DailyReminderReceiver::class.java).apply {
            action = ACTION_TEST_REMINDER
            putExtra(KEY_SYNC_LANG, language.code)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_TEST,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        val mode = scheduleAlarmWithFallback(context, alarmManager, REQUEST_CODE_TEST, triggerMs, pendingIntent, canExact)
        context.getSharedPreferences(ALARM_SLOTS_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LAST_SCHEDULE_MODE, mode)
            .apply()
        return mode
    }

    private fun scheduleAlarmWithFallback(
        context: Context,
        alarmManager: AlarmManager,
        reqCode: Int,
        triggerMs: Long,
        pendingIntent: PendingIntent,
        canExact: Boolean
    ): String {
        if (canExact) {
            try {
                val showIntent = PendingIntent.getActivity(
                    context,
                    reqCode + SHOW_INTENT_OFFSET,
                    Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(triggerMs, showIntent),
                    pendingIntent
                )
                return "ALARM_CLOCK"
            } catch (_: Exception) {
                try {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerMs,
                        pendingIntent
                    )
                    return "EXACT_IDLE"
                } catch (_: Exception) {
                    // Fall through to inexact idle alarm
                }
            }
        }
        return try {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerMs,
                pendingIntent
            )
            "INEXACT_IDLE"
        } catch (_: Exception) {
            "FAILED"
        }
    }

    fun scheduleDailyReminders(
        context: Context,
        reminderTimes: List<Pair<Int, Int>>,
        justFiredSlot: Pair<Int, Int>? = null
    ) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelAllStoredAlarms(context, alarmManager)

        val normalized = UserSettings.normalizeReminderTimes(reminderTimes)
        val csv = normalized.joinToString(",") { (h, m) -> UserSettings.formatReminderTime(h, m) }
        val newCodes = mutableSetOf<String>()
        val nowMs = System.currentTimeMillis()
        val todayKey = localDateKey(nowMs)
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        val slotPrefs = context.getSharedPreferences(ALARM_SLOTS_PREFS, Context.MODE_PRIVATE)
        val updatedPostedSlots = slotPrefs.getStringSet(KEY_POSTED_SLOTS, emptySet()).orEmpty().toMutableSet()
        var lastMode = "NONE"

        try {
            WorkManager.getInstance(context).cancelAllWorkByTag(REMINDER_WORK_TAG)
        } catch (_: Exception) {
            // Safe guard if WorkManager isn't initialized in tests
        }

        normalized.forEach { (hour, minute) ->
            val reqCode = reminderRequestCode(hour, minute)
            newCodes.add(reqCode.toString())
            val intent = Intent(context, DailyReminderReceiver::class.java).apply {
                action = ACTION_DAILY_REMINDER
                putExtra(EXTRA_REMINDER_HOUR, hour)
                putExtra(EXTRA_REMINDER_MINUTE, minute)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            var triggerMs = nextReminderTriggerTimeMillis(hour, minute, nowMs)
            if (justFiredSlot != null && (hour to minute) == justFiredSlot && (triggerMs - nowMs) < 90_000L) {
                triggerMs = nextReminderTriggerTimeMillis(hour, minute, nowMs + 90_000L)
            }

            // If user explicitly scheduled/saved a future time for today, ensure it can fire even if that minute ran earlier
            if (justFiredSlot == null && localDateKey(triggerMs) == todayKey && triggerMs > nowMs) {
                updatedPostedSlots.remove("${todayKey}_${UserSettings.formatReminderTime(hour, minute)}")
            }

            lastMode = scheduleAlarmWithFallback(
                context = context,
                alarmManager = alarmManager,
                reqCode = reqCode,
                triggerMs = triggerMs,
                pendingIntent = pendingIntent,
                canExact = canExact
            )

            // Enqueue WorkManager backup for each reminder slot so background delivery works even if exact alarm is deferred
            try {
                val delayMs = (triggerMs - nowMs).coerceAtLeast(1_000L)
                val workData = Data.Builder()
                    .putInt(EXTRA_REMINDER_HOUR, hour)
                    .putInt(EXTRA_REMINDER_MINUTE, minute)
                    .build()
                val workRequest = OneTimeWorkRequestBuilder<DailyReminderWorker>()
                    .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                    .setInputData(workData)
                    .addTag(REMINDER_WORK_TAG)
                    .build()
                WorkManager.getInstance(context).enqueueUniqueWork(
                    "prems_reminder_slot_${hour}_${minute}",
                    ExistingWorkPolicy.REPLACE,
                    workRequest
                )
            } catch (_: Exception) {
                // Safe guard in unit tests
            }
        }

        val editor = slotPrefs
            .edit()
            .putBoolean(KEY_SYNC_ENABLED, true)
            .putString(KEY_SYNC_TIMES_CSV, csv)
            .putStringSet(KEY_ACTIVE_REQ_CODES, newCodes)
            .putString(KEY_LAST_SCHEDULE_MODE, lastMode)
            .putStringSet(KEY_POSTED_SLOTS, updatedPostedSlots)
        if (justFiredSlot == null) {
            editor.putLong(KEY_LAST_SCHEDULED_AT_MS, nowMs)
        }
        editor.apply()
    }

    fun deliverMissedRemindersIfAny(
        context: Context,
        nowMs: Long = System.currentTimeMillis()
    ): Int {
        val prefs = readSyncPrefsFast(context) ?: return 0
        val (enabled, reminderTimes, language) = prefs
        if (!enabled) return 0
        val sp = context.getSharedPreferences(ALARM_SLOTS_PREFS, Context.MODE_PRIVATE)
        val scheduledAtMs = sp.getLong(KEY_LAST_SCHEDULED_AT_MS, 0L)
        if (scheduledAtMs <= 0L) return 0

        var postedCount = 0
        reminderTimes.forEach { (h, m) ->
            val slotCal = Calendar.getInstance().apply {
                timeInMillis = nowMs
                set(Calendar.HOUR_OF_DAY, h.coerceIn(0, 23))
                set(Calendar.MINUTE, m.coerceIn(0, 59))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val slotTodayMs = slotCal.timeInMillis
            val dueToday = slotTodayMs <= nowMs
            val scheduledBeforeSlot = slotTodayMs >= (scheduledAtMs - 60_000L)
            val withinCatchupWindow = (nowMs - slotTodayMs) <= 4L * 3_600_000L
            if (dueToday && scheduledBeforeSlot && withinCatchupWindow) {
                if (postReminderSlotIfNotPostedToday(context, h, m, language, nowMs)) {
                    postedCount++
                    recordLastTrigger(context, "CATCHUP", nowMs)
                }
            }
        }
        return postedCount
    }

    fun cancelDailyReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelAllStoredAlarms(context, alarmManager)
        try {
            WorkManager.getInstance(context).cancelAllWorkByTag(REMINDER_WORK_TAG)
        } catch (_: Exception) {
            // Safe guard
        }
        context.getSharedPreferences(ALARM_SLOTS_PREFS, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_ACTIVE_REQ_CODES)
            .putString(KEY_LAST_SCHEDULE_MODE, "CANCELLED")
            .apply()
    }

    private fun cancelAllStoredAlarms(context: Context, alarmManager: AlarmManager) {
        val slotPrefs = context.getSharedPreferences(ALARM_SLOTS_PREFS, Context.MODE_PRIVATE)
        val storedCodes = slotPrefs.getStringSet(KEY_ACTIVE_REQ_CODES, emptySet()).orEmpty()
            .mapNotNull { it.toIntOrNull() }
        val codesToCancel = (storedCodes + REQUEST_CODE).distinct()
        codesToCancel.forEach { code ->
            listOf(
                Intent(context, DailyReminderReceiver::class.java).apply { action = ACTION_DAILY_REMINDER },
                Intent(context, DailyReminderReceiver::class.java)
            ).forEach { intent ->
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    code,
                    intent,
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )
                if (pendingIntent != null) {
                    alarmManager.cancel(pendingIntent)
                    pendingIntent.cancel()
                }
            }
        }
    }

    fun scheduleEventSyncWorker(context: Context) {
        ensureChannel(context)
        try {
            val wm = WorkManager.getInstance(context)
            wm.cancelUniqueWork(EVENT_SYNC_WORK_NAME_OLD)
            val request = PeriodicWorkRequestBuilder<EventSyncWorker>(15, TimeUnit.MINUTES)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
                .build()
            wm.enqueueUniquePeriodicWork(
                EVENT_SYNC_WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        } catch (_: Exception) {
            // Safe guard if WorkManager is unavailable in a Robolectric test without init
        }
    }

    fun triggerImmediateEventSync(context: Context) {
        ensureChannel(context)
        try {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = OneTimeWorkRequestBuilder<EventSyncWorker>()
                .setConstraints(constraints)
                .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                "${EVENT_SYNC_WORK_NAME}_once",
                ExistingWorkPolicy.REPLACE,
                request
            )
        } catch (_: Exception) {
            // Safe guard if WorkManager is unavailable in tests
        }
    }

    fun showMoonNotification(
        context: Context,
        language: AppLanguage = AppLanguage.FR,
        notifId: Int = NOTIFICATION_ID
    ): Boolean {
        ensureChannel(context)
        if (!hasNotificationPermission(context) || !isChannelEnabled(context, CHANNEL_ID)) return false

        val s = stringsFor(language)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notif_moon)
            .setContentTitle(s.notifTitle)
            .setContentText(s.notifBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(s.notifBody))
            .setWhen(System.currentTimeMillis())
            .setShowWhen(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notifId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun showTestAlarmNotification(context: Context, language: AppLanguage): Boolean =
        showMoonNotification(context, language, TEST_NOTIFICATION_ID)

    suspend fun readNotifiedKeys(context: Context): Set<String> {
        val prefs = context.premsPrefs.data.first()
        return prefs[KEY_NOTIFIED_EVENT_KEYS].orEmpty()
    }

    suspend fun markNotifiedKeys(context: Context, keys: Collection<String>) {
        if (keys.isEmpty()) return
        context.premsPrefs.edit { prefs ->
            val existing = prefs[KEY_NOTIFIED_EVENT_KEYS].orEmpty()
            val merged = (existing + keys).toList().takeLast(160).toSet()
            prefs[KEY_NOTIFIED_EVENT_KEYS] = merged
        }
    }

    fun showEventNotification(
        context: Context,
        notifKey: String,
        title: String,
        body: String
    ): Boolean {
        ensureChannel(context)
        if (!hasNotificationPermission(context) || !isChannelEnabled(context, CHANNEL_EVENTS)) return false

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val reqCode = (notifKey.hashCode() and 0x0FFF_FFFF).let { if (it == 0) 4001 else it }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            reqCode,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_EVENTS)
            .setSmallIcon(R.drawable.ic_notif_moon)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setWhen(System.currentTimeMillis())
            .setShowWhen(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        val notifId = 3000 + (notifKey.hashCode() and 0x00FF_FFFF)
        return try {
            NotificationManagerCompat.from(context).notify(notifId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    suspend fun notifyAdminEvents(
        context: Context,
        activeEvents: List<GameEvent>,
        language: AppLanguage
    ) {
        if (activeEvents.isEmpty() || !hasNotificationPermission(context)) return
        val onlyActive = activeEvents.filter { it.status == "ACTIVE" && it.id.isNotBlank() }
        if (onlyActive.isEmpty()) return

        val alreadyNotified = readNotifiedKeys(context)
        val s = stringsFor(language)
        val sentKeys = mutableListOf<String>()

        onlyActive.forEach { ev ->
            val key = "admin_${ev.id}"
            if (key !in alreadyNotified) {
                val bonusSuffix = if (ev.bonusPoints > 0L) " (+${ev.bonusPoints} pts)" else ""
                val posted = showEventNotification(
                    context = context,
                    notifKey = key,
                    title = "${s.eventNotifAdminPrefix} ${ev.title}$bonusSuffix",
                    body = ev.description
                )
                if (posted) {
                    sentKeys.add(key)
                }
            }
        }
        markNotifiedKeys(context, sentKeys)
    }

    suspend fun checkAndNotifySeasonalEvents(
        context: Context,
        language: AppLanguage
    ) {
        if (!hasNotificationPermission(context)) return
        val activeSeasonal = PremsCatalog.activeSeasonalEvents()
        if (activeSeasonal.isEmpty()) return
        val yearKey = PremsCatalog.currentYearKey()
        val alreadyNotified = readNotifiedKeys(context)
        val s = stringsFor(language)
        val sentKeys = mutableListOf<String>()

        activeSeasonal.forEach { ev ->
            val key = "seasonal_${yearKey}_${ev.id}"
            if (key !in alreadyNotified) {
                val posted = showEventNotification(
                    context = context,
                    notifKey = key,
                    title = "${s.eventNotifSeasonalPrefix} ${ev.localizedTitle(language)}",
                    body = ev.localizedDesc(language)
                )
                if (posted) {
                    sentKeys.add(key)
                }
            }
        }
        markNotifiedKeys(context, sentKeys)
    }

    private suspend fun awaitSignedInUser(timeoutMs: Long = 1_500L): FirebaseUser? {
        val auth = try {
            Firebase.auth
        } catch (_: Exception) {
            return null
        }
        auth.currentUser?.let { return it }
        return withTimeoutOrNull(timeoutMs) {
            suspendCancellableCoroutine { cont ->
                lateinit var listener: FirebaseAuth.AuthStateListener
                listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                    val current = firebaseAuth.currentUser
                    if (current != null && cont.isActive) {
                        firebaseAuth.removeAuthStateListener(listener)
                        cont.resume(current)
                    }
                }
                auth.addAuthStateListener(listener)
                cont.invokeOnCancellation {
                    auth.removeAuthStateListener(listener)
                }
            }
        }
    }

    suspend fun syncAndNotifyEventsFromFirestore(context: Context): Boolean {
        configureAppCheck(context.applicationContext, null)
        val language = readSyncPrefsFast(context)?.third ?: readLanguage(context)
        deliverMissedRemindersIfAny(context)
        checkAndNotifySeasonalEvents(context, language)
        if (!hasNotificationPermission(context)) return true
        awaitSignedInUser() ?: return true

        return try {
            val databaseId = context.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            val query = db.collection("game_events").whereEqualTo("status", "ACTIVE")
            val snapshot = try {
                query.get(Source.SERVER).await()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                query.get().await()
            }
            val events = snapshot.toObjects(
                GameEvent::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            notifyAdminEvents(context, events, language)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }
}
