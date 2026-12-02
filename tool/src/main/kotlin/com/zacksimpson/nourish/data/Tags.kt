package com.zacksimpson.nourish.data

data class Tag(val id: String, val label: String)

val POSITIVE_TAGS = listOf(
    Tag("stayed-hydrated", "Stayed Hydrated"),
    Tag("ate-on-time", "Ate On Time"),
    Tag("slept-well", "Slept Well"),
    Tag("exercised", "Exercised"),
    Tag("peaceful", "Peaceful"),
    Tag("low-stress", "Low Stress"),
    Tag("well-rested", "Well Rested"),
    Tag("good-energy", "Good Energy"),
)

val CONTEXT_TAGS = listOf(
    Tag("tired", "Tired"),
    Tag("sick", "Sick"),
    Tag("sore", "Sore"),
    Tag("restless", "Restless"),
    Tag("stressed", "Stressed"),
    Tag("anxious", "Anxious"),
    Tag("low-mood", "Low Mood"),
    Tag("overwhelmed", "Overwhelmed"),
    Tag("social-eating", "Social Eating"),
    Tag("traveling", "Traveling"),
    Tag("busy-day", "Busy Day"),
    Tag("worked-late", "Worked Late"),
    Tag("ate-out", "Ate Out"),
    Tag("skipped-meal", "Skipped a Meal"),
    Tag("ate-fast", "Ate Fast"),
    Tag("late-night-eating", "Late Night Eating"),
)

val ALL_TAGS = POSITIVE_TAGS + CONTEXT_TAGS

fun getTagLabel(id: String): String = ALL_TAGS.firstOrNull { it.id == id }?.label ?: id
