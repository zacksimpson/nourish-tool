package com.zacksimpson.nourish.data

import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReminderPlannerTest {
    private val zone = ZoneId.of("America/New_York")
    private val on = ReminderSettings(enabled = true, time = "20:00")

    private fun at(text: String) = LocalDateTime.parse(text).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun offMeansNoReminder() {
        assertNull(ReminderPlanner.nextAt(ReminderSettings(enabled = false), emptySet(), at("2026-12-27T09:00"), zone))
    }

    @Test
    fun laterTodayWhenNotLogged() {
        assertEquals(at("2026-12-27T20:00"), ReminderPlanner.nextAt(on, emptySet(), at("2026-12-27T09:00"), zone))
    }

    @Test
    fun tomorrowOnceTheTimeHasPassed() {
        assertEquals(at("2026-12-28T20:00"), ReminderPlanner.nextAt(on, emptySet(), at("2026-12-27T20:00"), zone))
    }

    @Test
    fun skipsTodayWhenAlreadyLogged() {
        val logged = setOf("2026-12-27")
        assertEquals(at("2026-12-28T20:00"), ReminderPlanner.nextAt(on, logged, at("2026-12-27T09:00"), zone))
    }

    @Test
    fun earlyMorningTime() {
        val early = ReminderSettings(enabled = true, time = "06:30")
        assertEquals(at("2026-12-28T06:30"), ReminderPlanner.nextAt(early, emptySet(), at("2026-12-27T09:00"), zone))
    }

    @Test
    fun badTimeMeansNoReminder() {
        val bad = ReminderSettings(enabled = true, time = "nope")
        assertNull(ReminderPlanner.nextAt(bad, emptySet(), at("2026-12-27T09:00"), zone))
    }
}
