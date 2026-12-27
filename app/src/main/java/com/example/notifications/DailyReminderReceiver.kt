package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == DailyReminderScheduler.ACTION_TEST_REMINDER) {
            val langCode = intent.getStringExtra("sync_language_code")
            val language = if (!langCode.isNullOrBlank()) {
                AppLanguage.fromCode(langCode)
            } else {
                DailyReminderScheduler.readSyncPrefsFast(context)?.third ?: AppLanguage.FR
            }
            val posted = DailyReminderScheduler.showTestAlarmNotification(context, language)
            DailyReminderScheduler.recordLastTrigger(
                context,
                if (posted) "TEST_BG_OK" else "TEST_BG_BLOCKED"
            )
            return
        }

        val slotHour = intent?.getIntExtra(DailyReminderScheduler.EXTRA_REMINDER_HOUR, -1) ?: -1
        val slotMinute = intent?.getIntExtra(DailyReminderScheduler.EXTRA_REMINDER_MINUTE, -1) ?: -1
        val fastPrefs = DailyReminderScheduler.readSyncPrefsFast(context)

        val justFiredSlot = if (slotHour in 0..23 && slotMinute in 0..59) slotHour to slotMinute else null
        if (fastPrefs != null) {
            val (enabled, reminderTimes, language) = fastPrefs
            if (enabled) {
                val posted = if (justFiredSlot != null) {
                    DailyReminderScheduler.postReminderSlotIfNotPostedToday(
                        context = context,
                        hour = justFiredSlot.first,
                        minute = justFiredSlot.second,
                        language = language
                    )
                } else {
                    DailyReminderScheduler.showMoonNotification(context, language)
                }
                DailyReminderScheduler.recordLastTrigger(
                    context,
                    if (posted) "ALARM_OK" else "ALARM_SKIP"
                )
                DailyReminderScheduler.scheduleDailyReminders(context, reminderTimes, justFiredSlot)
            }
        }

        val pendingResult: PendingResult? = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (fastPrefs == null) {
                    val (enabled, reminderTimes, language) = withTimeoutOrNull(2_000L) {
                        DailyReminderScheduler.readSyncOrDataStorePrefs(context)
                    } ?: Triple(justFiredSlot != null, listOf(21 to 0), AppLanguage.FR)
                    if (enabled) {
                        val posted = if (justFiredSlot != null) {
                            DailyReminderScheduler.postReminderSlotIfNotPostedToday(
                                context = context,
                                hour = justFiredSlot.first,
                                minute = justFiredSlot.second,
                                language = language
                            )
                        } else {
                            DailyReminderScheduler.showMoonNotification(context, language)
                        }
                        DailyReminderScheduler.recordLastTrigger(
                            context,
                            if (posted) "ALARM_DS_OK" else "ALARM_DS_SKIP"
                        )
                        DailyReminderScheduler.scheduleDailyReminders(context, reminderTimes, justFiredSlot)
                    }
                }
                val synced = withTimeoutOrNull(5_000L) {
                    DailyReminderScheduler.syncAndNotifyEventsFromFirestore(context)
                } ?: false
                if (!synced) {
                    DailyReminderScheduler.triggerImmediateEventSync(context)
                }
            } finally {
                pendingResult?.finish()
            }
        }
    }
}
