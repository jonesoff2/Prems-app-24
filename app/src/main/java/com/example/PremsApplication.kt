package com.example

import android.app.Application
import com.example.notifications.DailyReminderScheduler

class PremsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        DailyReminderScheduler.ensureChannel(this)
        DailyReminderScheduler.scheduleEventSyncWorker(this)
    }
}
