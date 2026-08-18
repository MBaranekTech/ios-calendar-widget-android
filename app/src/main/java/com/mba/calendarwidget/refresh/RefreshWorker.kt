package com.mba.calendarwidget.refresh

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.mba.calendarwidget.widget.CalendarWidget

/** Re-renders every widget instance; used for both the periodic and the midnight refresh. */
class RefreshWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        CalendarWidget().updateAll(applicationContext)
        // Keep the date flip armed: re-schedule the next midnight one-shot on every run.
        RefreshScheduler.scheduleMidnight(applicationContext)
        return Result.success()
    }
}
