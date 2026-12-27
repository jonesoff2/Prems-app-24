package com.example.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class DailyReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        DailyReminderScheduler.ensureChannel(applicationContext)
        val hour = inputData.getInt(DailyReminderScheduler.EXTRA_REMINDER_HOUR, -1)
        val minute = inputData.getInt(DailyReminderScheduler.EXTRA_REMINDER_MINUTE, -1)
        val (enabled, reminderTimes, language) = DailyReminderScheduler.readSyncOrDataStorePrefs(applicationContext)

        if (enabled && hour in 0..23 && minute in 0..59) {
            val posted = DailyReminderScheduler.postReminderSlotIfNotPostedToday(
                context = applicationContext,
                hour = hour,
                minute = minute,
                language = language
            )
            DailyReminderScheduler.recordLastTrigger(
                applicationContext,
                if (posted) "WORKER_OK" else "WORKER_SKIP"
            )
            DailyReminderScheduler.scheduleDailyReminders(
                context = applicationContext,
                reminderTimes = reminderTimes,
                justFiredSlot = hour to minute
            )
        }
        DailyReminderScheduler.syncAndNotifyEventsFromFirestore(applicationContext)
        return Result.success()
    }
}
