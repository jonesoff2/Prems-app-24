package com.example.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class EventSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        DailyReminderScheduler.ensureChannel(applicationContext)
        DailyReminderScheduler.deliverMissedRemindersIfAny(applicationContext)
        val ok = DailyReminderScheduler.syncAndNotifyEventsFromFirestore(applicationContext)
        return if (ok) Result.success() else Result.retry()
    }
}
