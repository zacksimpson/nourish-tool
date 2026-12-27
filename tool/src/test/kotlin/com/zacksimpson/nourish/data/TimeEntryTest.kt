package com.zacksimpson.nourish.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TimeEntryTest {
    @Test
    fun formatsTwelveHour() {
        assertEquals("8:00 PM", formatTime("20:00"))
        assertEquals("12:15 AM", formatTime("00:15"))
        assertEquals("12:00 PM", formatTime("12:00"))
        assertEquals("6:30 AM", formatTime("06:30"))
    }

    @Test
    fun digitsRoundTrip() {
        listOf("00:15", "06:30", "12:00", "20:00", "23:59").forEach { time ->
            val (digits, ampm) = timeToDigits(time)
            assertEquals(time, digitsToTime(digits, ampm))
        }
        assertEquals("18:30", digitsToTime("630", "PM"))
    }

    @Test
    fun pickerTakesOnlyRealTimes() {
        fun type(s: String) = s.fold("") { acc, c -> if (TimePickerLogic.isValidNextDigit(acc, c)) acc + c else acc }
        assertEquals("630", type("630"))
        assertEquals("1230", type("1230"))
        assertEquals("135", type("1350"))
        assertEquals("0", type("00"))
        assertTrue(TimePickerLogic.isComplete("630"))
        assertFalse(TimePickerLogic.isComplete("063"))
        assertEquals("6:30", TimePickerLogic.display("630"))
    }
}
