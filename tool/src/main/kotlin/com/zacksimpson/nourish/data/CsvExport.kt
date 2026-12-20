package com.zacksimpson.nourish.data

import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private const val BOM = "\uFEFF"
private const val EOL = "\r\n"

private fun quote(text: String) = "\"" + text.replace("\"", "\"\"") + "\""

private fun ratingText(rating: SignalRating) = when (rating) {
    SignalRating.ON_TRACK -> "on track"
    SignalRating.ROUGHLY -> "roughly"
    SignalRating.OFF_TRACK -> "off track"
}

private fun dayName(date: String): String =
    runCatching { LocalDate.parse(date).dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.US) }
        .getOrDefault("")

/** the whole log as csv text, oldest day first. cell text is never altered, only quoted. */
fun buildCsv(data: AppData): String {
    val entries = data.entries.values.sortedBy { it.date }
    val used = SIGNAL_OPTIONS.filter { option -> entries.any { option.id in it.signals } }

    val header = listOf("Date", "Day", "Breakfast", "Lunch", "Dinner", "Snacks") +
        used.map { toTitleCase(it.label) } + listOf("Tags", "Note")

    val out = StringBuilder(BOM)
    out.append(header.joinToString(",")).append(EOL)
    for (e in entries) {
        val cells = listOf(e.date, dayName(e.date)) +
            listOf(e.breakfast, e.lunch, e.dinner, e.snacks).map(::quote) +
            used.map { option -> e.signals[option.id]?.let(::ratingText) ?: "" } +
            listOf(e.tags.joinToString("; ") { getTagLabel(it) }, e.note).map(::quote)
        out.append(cells.joinToString(",")).append(EOL)
    }
    return out.toString()
}
