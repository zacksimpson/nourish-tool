package com.zacksimpson.nourish.data

data class Tag(val id: String, val label: String)

val POSITIVE_TAGS = listOf(
    Tag("stayed-hydrated", "Stayed hydrated"),
    Tag("ate-on-time", "Ate on time"),
    Tag("slept-well", "Slept well"),
    Tag("exercised", "Exercised"),
    Tag("peaceful", "Peaceful"),
    Tag("low-stress", "Low stress"),
    Tag("well-rested", "Well rested"),
    Tag("good-energy", "Good energy"),
)

val CONTEXT_TAGS = listOf(
    Tag("tired", "Tired"),
    Tag("sick", "Sick"),
    Tag("sore", "Sore"),
    Tag("restless", "Restless"),
    Tag("stressed", "Stressed"),
    Tag("anxious", "Anxious"),
    Tag("low-mood", "Low mood"),
    Tag("overwhelmed", "Overwhelmed"),
    Tag("social-eating", "Social eating"),
    Tag("traveling", "Traveling"),
    Tag("busy-day", "Busy day"),
    Tag("worked-late", "Worked late"),
    Tag("ate-out", "Ate out"),
    Tag("skipped-meal", "Skipped a meal"),
    Tag("ate-fast", "Ate fast"),
    Tag("late-night-eating", "Late night eating"),
)

val ALL_TAGS = POSITIVE_TAGS + CONTEXT_TAGS

fun getTagLabel(id: String): String = ALL_TAGS.firstOrNull { it.id == id }?.label ?: id
