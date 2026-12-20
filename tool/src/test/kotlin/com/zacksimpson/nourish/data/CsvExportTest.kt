package com.zacksimpson.nourish.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CsvExportTest {
    private val bom = "\uFEFF"

    private fun data(vararg e: Entry) =
        AppData(e.associateBy { it.date }, DEFAULT_SIGNALS, emptyMap())

    private fun lines(csv: String) = csv.removePrefix(bom).split("\r\n").dropLast(1)

    @Test
    fun emptyLogIsHeaderOnly() {
        assertEquals("${bom}Date,Day,Breakfast,Lunch,Dinner,Snacks,Tags,Note\r\n", buildCsv(data()))
    }

    @Test
    fun matchesExample() {
        val e = Entry(
            date = "2026-12-17",
            breakfast = "~1 cup of cheerios, coffee",
            lunch = "turkey sandwich",
            dinner = "pasta, salad",
            snacks = "apple",
            signals = mapOf("calories" to SignalRating.ON_TRACK, "protein" to SignalRating.ROUGHLY),
            tags = listOf("slept-well", "busy-day"),
        )
        assertEquals(
            "Date,Day,Breakfast,Lunch,Dinner,Snacks,Calories,Protein,Tags,Note",
            lines(buildCsv(data(e)))[0],
        )
        assertEquals(
            "2026-12-17,Thu,\"~1 cup of cheerios, coffee\",\"turkey sandwich\",\"pasta, salad\",\"apple\",on track,roughly,\"Slept well; Busy day\",\"\"",
            lines(buildCsv(data(e)))[1],
        )
    }

    @Test
    fun startsWithBomAndUsesCrlf() {
        val csv = buildCsv(data(Entry(date = "2026-01-02")))
        assertTrue(csv.startsWith(bom))
        assertTrue(csv.endsWith("\r\n"))
        assertEquals(2, lines(csv).size)
    }

    @Test
    fun quotesAreDoubled() {
        val csv = buildCsv(data(Entry(date = "2026-01-02", lunch = "the \"big\" one")))
        assertTrue(csv.contains("\"the \"\"big\"\" one\""))
    }

    @Test
    fun noteLineBreaksStayInsideTheCell() {
        val csv = buildCsv(data(Entry(date = "2026-01-02", note = "line one\nline two")))
        assertTrue(csv.contains("\"line one\nline two\""))
    }

    @Test
    fun emojiSurvivesUtf8() {
        val csv = buildCsv(data(Entry(date = "2026-01-02", snacks = "🍎 apple, café")))
        val back = csv.toByteArray(Charsets.UTF_8).toString(Charsets.UTF_8)
        assertTrue(back.contains("\"🍎 apple, café\""))
    }

    @Test
    fun daysWithNoSignalsAddNoColumnsOrBlankCells() {
        val csv = buildCsv(data(Entry(date = "2026-01-02", breakfast = "toast")))
        assertEquals("Date,Day,Breakfast,Lunch,Dinner,Snacks,Tags,Note", lines(csv)[0])
        assertEquals("2026-01-02,Fri,\"toast\",\"\",\"\",\"\",\"\",\"\"", lines(csv)[1])
    }

    @Test
    fun signalColumnsFollowOptionOrderAndBlankWhenUnrated() {
        val a = Entry(date = "2026-01-02", signals = mapOf("caffeine" to SignalRating.OFF_TRACK))
        val b = Entry(date = "2026-01-03", signals = mapOf("calories" to SignalRating.ON_TRACK))
        val rows = lines(buildCsv(data(b, a)))
        assertEquals("Date,Day,Breakfast,Lunch,Dinner,Snacks,Calories,Caffeine,Tags,Note", rows[0])
        assertEquals("2026-01-02,Fri,\"\",\"\",\"\",\"\",,off track,\"\",\"\"", rows[1])
        assertEquals("2026-01-03,Sat,\"\",\"\",\"\",\"\",on track,,\"\",\"\"", rows[2])
    }

    @Test
    fun formulaLookingTextIsLeftAlone() {
        val csv = buildCsv(data(Entry(date = "2026-01-02", snacks = "+1 coffee")))
        assertTrue(csv.contains("\"+1 coffee\""))
    }
}
