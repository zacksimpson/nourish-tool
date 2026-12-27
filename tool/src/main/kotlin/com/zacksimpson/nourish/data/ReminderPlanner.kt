package com.zacksimpson.nourish.data

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

const val DEFAULT_REMINDER_TIME = "20:00"

/** kept on this phone only, since notification permission is per phone */
data class ReminderSettings(
    val enabled: Boolean = false,
    val time: String = DEFAULT_REMINDER_TIME, // "HH:MM", 24 hour
)

/** works out when the daily reminder should go off next */
object ReminderPlanner {
    const val ALERT_ID = "daily-log"
    const val TITLE = "Nourish"
    const val TEXT = "Time to log your day"

    /** the next reminder time after [now], skipping a day that's already logged. null means none. */
    fun nextAt(settings: ReminderSettings, loggedDates: Set<String>, now: Long, zone: ZoneId): Long? {
        if (!settings.enabled) return null
        val time = runCatching { LocalTime.parse(settings.time) }.getOrNull() ?: return null
        val current = Instant.ofEpochMilli(now)
        var day = current.atZone(zone).toLocalDate()
        repeat(3) {
            val at = day.atTime(time).atZone(zone).toInstant()
            if (at.isAfter(current) && day.toString() !in loggedDates) return at.toEpochMilli()
            day = day.plusDays(1)
        }
        return null
    }
}
