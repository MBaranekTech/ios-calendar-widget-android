package com.mba.calendarwidget.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

class EventLogicTest {

    private val zone = ZoneId.of("UTC")

    private fun event(
        id: Long = 1L,
        title: String = "Event",
        begin: Long = 0L,
        end: Long = 0L,
        allDay: Boolean = false,
        color: Int = 0xFF0000,
    ) = EventItem(id, title, begin, end, allDay, color)

    private fun millis(iso: String): Long = Instant.parse(iso).toEpochMilli()

    @Test
    fun `displayEvents drops timed events that already ended`() {
        val now = millis("2026-08-15T12:00:00Z")
        val past = event(id = 1, begin = millis("2026-08-15T09:00:00Z"), end = millis("2026-08-15T10:00:00Z"))
        val current = event(id = 2, begin = millis("2026-08-15T11:00:00Z"), end = millis("2026-08-15T13:00:00Z"))
        val future = event(id = 3, begin = millis("2026-08-15T15:00:00Z"), end = millis("2026-08-15T16:00:00Z"))
        assertEquals(listOf(2L, 3L), EventLogic.displayEvents(listOf(past, current, future), now).map { it.id })
    }

    @Test
    fun `displayEvents keeps all-day events even when their UTC end is behind now`() {
        // The Instances table stores all-day times in UTC days, so local "now" can be past them.
        val now = millis("2026-08-15T23:00:00Z")
        val allDay = event(id = 1, allDay = true, begin = millis("2026-08-15T00:00:00Z"), end = millis("2026-08-15T12:00:00Z"))
        assertEquals(listOf(1L), EventLogic.displayEvents(listOf(allDay), now).map { it.id })
    }

    @Test
    fun `displayEvents puts all-day first then sorts by start time`() {
        val now = millis("2026-08-15T08:00:00Z")
        val late = event(id = 1, begin = millis("2026-08-15T15:00:00Z"), end = millis("2026-08-15T16:00:00Z"))
        val early = event(id = 2, begin = millis("2026-08-15T09:00:00Z"), end = millis("2026-08-15T10:00:00Z"))
        val allDay = event(id = 3, allDay = true, begin = millis("2026-08-15T00:00:00Z"), end = millis("2026-08-16T00:00:00Z"))
        assertEquals(listOf(3L, 2L, 1L), EventLogic.displayEvents(listOf(late, early, allDay), now).map { it.id })
    }

    @Test
    fun `displayTitle falls back for blank titles`() {
        assertEquals("(No title)", EventLogic.displayTitle(null))
        assertEquals("(No title)", EventLogic.displayTitle("   "))
        assertEquals("Standup", EventLogic.displayTitle("Standup"))
    }

    @Test
    fun `formatTime respects the 24h setting`() {
        val t = millis("2026-08-15T14:30:00Z")
        assertEquals("14:30", EventLogic.formatTime(t, zone, use24h = true, locale = Locale.US))
        assertEquals("2:30 PM", EventLogic.formatTime(t, zone, use24h = false, locale = Locale.US))
    }

    @Test
    fun `timeLabel is null for all-day and a range for timed events`() {
        assertNull(EventLogic.timeLabel(event(allDay = true), zone, use24h = true, locale = Locale.US))
        val timed = event(begin = millis("2026-08-15T09:00:00Z"), end = millis("2026-08-15T10:30:00Z"))
        assertEquals("9:00 – 10:30", EventLogic.timeLabel(timed, zone, use24h = true, locale = Locale.US))
    }

    @Test
    fun `allDayCoversDate excludes yesterday's one-day all-day event`() {
        val today = LocalDate.of(2026, 8, 15)
        val begin = millis("2026-08-14T00:00:00Z")
        val end = millis("2026-08-15T00:00:00Z")
        assertFalse(EventLogic.allDayCoversDate(begin, end, today))
    }

    @Test
    fun `allDayCoversDate excludes tomorrow's one-day all-day event`() {
        val today = LocalDate.of(2026, 8, 15)
        val begin = millis("2026-08-16T00:00:00Z")
        val end = millis("2026-08-17T00:00:00Z")
        assertFalse(EventLogic.allDayCoversDate(begin, end, today))
    }

    @Test
    fun `allDayCoversDate includes today's one-day all-day event`() {
        val today = LocalDate.of(2026, 8, 15)
        val begin = millis("2026-08-15T00:00:00Z")
        val end = millis("2026-08-16T00:00:00Z")
        assertTrue(EventLogic.allDayCoversDate(begin, end, today))
    }

    @Test
    fun `allDayCoversDate includes today within a multi-day all-day event`() {
        val today = LocalDate.of(2026, 8, 15)
        val begin = millis("2026-08-14T00:00:00Z")
        val end = millis("2026-08-17T00:00:00Z")
        assertTrue(EventLogic.allDayCoversDate(begin, end, today))
    }

    @Test
    fun `displayEvents keeps a timed event that spans midnight`() {
        val now = millis("2026-08-15T08:00:00Z")
        val spansMidnight = event(
            id = 1,
            begin = millis("2026-08-14T22:00:00Z"),
            end = millis("2026-08-15T10:00:00Z"),
        )
        assertEquals(listOf(1L), EventLogic.displayEvents(listOf(spansMidnight), now).map { it.id })
    }
}
