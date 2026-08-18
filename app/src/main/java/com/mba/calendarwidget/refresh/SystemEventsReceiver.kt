package com.mba.calendarwidget.refresh

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.updateAll
import com.mba.calendarwidget.widget.CalendarWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Refreshes all widgets when calendar data or the system date/time/timezone changes. */
class SystemEventsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                runCatching { CalendarWidget().updateAll(context) }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
