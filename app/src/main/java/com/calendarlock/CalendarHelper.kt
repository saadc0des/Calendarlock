package com.calendarlock
import android.content.Context
import android.provider.CalendarContract

data class CalEvent(val title: String, val start: Long, val end: Long)

object CalendarHelper {
    fun getActiveEvent(ctx: Context): CalEvent? {
        val now = System.currentTimeMillis()
        val proj = arrayOf(CalendarContract.Events.TITLE, CalendarContract.Events.DTSTART, CalendarContract.Events.DTEND)
        val sel = "\${CalendarContract.Events.DTSTART} <= ? AND \${CalendarContract.Events.DTEND} >= ?"
        ctx.contentResolver.query(CalendarContract.Events.CONTENT_URI, proj, sel, arrayOf(now.toString(), now.toString()), null)?.use {
            if (it.moveToFirst()) return CalEvent(it.getString(0) ?: "Event", it.getLong(1), it.getLong(2))
        }
        return null
    }

    fun getUpcomingEvents(ctx: Context): List<CalEvent> {
        val now = System.currentTimeMillis()
        val end = now + 86_400_000L
        val proj = arrayOf(CalendarContract.Events.TITLE, CalendarContract.Events.DTSTART, CalendarContract.Events.DTEND)
        val sel = "\${CalendarContract.Events.DTSTART} >= ? AND \${CalendarContract.Events.DTSTART} <= ?"
        val results = mutableListOf<CalEvent>()
        ctx.contentResolver.query(CalendarContract.Events.CONTENT_URI, proj, sel, arrayOf(now.toString(), end.toString()), CalendarContract.Events.DTSTART)?.use {
            while (it.moveToNext()) results.add(CalEvent(it.getString(0) ?: "Event", it.getLong(1), it.getLong(2)))
        }
        return results
    }
}
