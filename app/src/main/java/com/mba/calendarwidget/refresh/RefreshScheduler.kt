package com.mba.calendarwidget.refresh

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

object RefreshScheduler {

    private const val PERIODIC_WORK = "calendar-widget-refresh"
    private const val MIDNIGHT_WORK = "calendar-widget-midnight"

    /** 15-minute periodic refresh (WorkManager's minimum) plus the midnight one-shot. */
    fun schedule(context: Context) {
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<RefreshWorker>(15, TimeUnit.MINUTES).build(),
        )
        scheduleMidnight(context)
    }

    /** One-shot shortly after local midnight so the date header flips promptly. */
    fun scheduleMidnight(context: Context) {
        val zone = ZoneId.systemDefault()
        val now = ZonedDateTime.now(zone)
        val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay(zone)
        val delayMillis = Duration.between(now, nextMidnight).toMillis() + 5_000
        WorkManager.getInstance(context).enqueueUniqueWork(
            MIDNIGHT_WORK,
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<RefreshWorker>()
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .build(),
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(PERIODIC_WORK)
        WorkManager.getInstance(context).cancelUniqueWork(MIDNIGHT_WORK)
    }
}
