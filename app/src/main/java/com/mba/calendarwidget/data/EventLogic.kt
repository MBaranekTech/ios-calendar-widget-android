package com.mba.calendarwidget.data

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Pure display logic for the widget. No Android framework imports — unit-testable on the JVM. */
object EventLogic {

    fun displayTitle(raw: String?): String =
        raw?.takeIf { it.isNotBlank() } ?: "(No title)"

    /**
     * Events still worth showing at [now]: finished timed events drop off; all-day events always
     * stay (their Instances-table times are UTC days, not local, so comparing them to now misfires).
     * All-day first, then by start time, then title for stability.
     */
    fun displayEvents(events: List<EventItem>, now: Long): List<EventItem> =
        events
            .filter { it.allDay || it.end > now }
            .sortedWith(
                compareByDescending<EventItem> { it.allDay }
                    .thenBy { it.begin }
                    .thenBy { it.title }
            )

    fun formatTime(epochMillis: Long, zone: ZoneId, use24h: Boolean, locale: Locale): String {
        val pattern = if (use24h) "H:mm" else "h:mm a"
        return DateTimeFormatter.ofPattern(pattern, locale)
            .format(Instant.ofEpochMilli(epochMillis).atZone(zone))
    }

    /** Time range for a row, or null for all-day events (caller shows its localized label). */
    fun timeLabel(event: EventItem, zone: ZoneId, use24h: Boolean, locale: Locale): String? =
        if (event.allDay) null
        else "${formatTime(event.begin, zone, use24h, locale)} – ${formatTime(event.end, zone, use24h, locale)}"

    /** All-day instances carry UTC-midnight times; they belong to [today] iff today falls in their UTC day range. */
    fun allDayCoversDate(beginUtcMillis: Long, endUtcMillis: Long, today: LocalDate): Boolean {
        val beginDate = Instant.ofEpochMilli(beginUtcMillis).atZone(ZoneOffset.UTC).toLocalDate()
        val endDate = Instant.ofEpochMilli(endUtcMillis).atZone(ZoneOffset.UTC).toLocalDate()
        return !today.isBefore(beginDate) && today.isBefore(endDate)
    }
}
