package com.mba.calendarwidget.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import java.time.LocalDate
import java.time.ZoneId

/** Reads today's event instances from the device Calendar Provider. */
class CalendarRepository(private val context: Context) {

    fun hasPermission(): Boolean =
        context.checkSelfPermission(Manifest.permission.READ_CALENDAR) ==
            PackageManager.PERMISSION_GRANTED

    /** Event instances overlapping today (local time) from every visible calendar. */
    fun todaysEvents(zone: ZoneId = ZoneId.systemDefault()): List<EventItem> {
        if (!hasPermission()) return emptyList()
        val today = LocalDate.now(zone)
        val begin = today.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val projection = arrayOf(
            CalendarContract.Instances.EVENT_ID,      // 0
            CalendarContract.Instances.TITLE,         // 1
            CalendarContract.Instances.BEGIN,         // 2
            CalendarContract.Instances.END,           // 3
            CalendarContract.Instances.ALL_DAY,       // 4
            CalendarContract.Instances.DISPLAY_COLOR, // 5
            CalendarContract.Instances.VISIBLE,       // 6
        )
        return try {
            CalendarContract.Instances.query(context.contentResolver, projection, begin, end)
                ?.use { cursor ->
                    buildList {
                        while (cursor.moveToNext()) {
                            if (cursor.getInt(6) != 1) continue // hidden calendar
                            val beginMillis = cursor.getLong(2)
                            val endMillis = cursor.getLong(3)
                            val allDay = cursor.getInt(4) == 1
                            // All-day instances carry UTC-midnight times; skip adjacent days that
                            // leak into the local query window in non-UTC timezones.
                            if (allDay && !EventLogic.allDayCoversDate(beginMillis, endMillis, today)) continue
                            add(
                                EventItem(
                                    id = cursor.getLong(0),
                                    title = EventLogic.displayTitle(cursor.getString(1)),
                                    begin = beginMillis,
                                    end = endMillis,
                                    allDay = allDay,
                                    color = cursor.getInt(5),
                                )
                            )
                        }
                    }
                } ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }
}
