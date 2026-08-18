package com.mba.calendarwidget.data

/** One calendar event instance. [begin] and [end] are epoch millis. */
data class EventItem(
    val id: Long,
    val title: String,
    val begin: Long,
    val end: Long,
    val allDay: Boolean,
    val color: Int,
)
