package com.zacksimpson.nourish.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** the reminder settings, stored apart from the log so the export doesn't change */
class ReminderPrefs(private val dataStore: DataStore<Preferences>) {
    val settings: Flow<ReminderSettings> = dataStore.data.map { p ->
        ReminderSettings(
            enabled = p[ENABLED] ?: false,
            time = p[TIME] ?: DEFAULT_REMINDER_TIME,
        )
    }

    suspend fun setEnabled(value: Boolean) {
        dataStore.edit { it[ENABLED] = value }
    }

    suspend fun setTime(value: String) {
        dataStore.edit { it[TIME] = value }
    }

    private companion object {
        val ENABLED = booleanPreferencesKey("nourish:reminder_enabled")
        val TIME = stringPreferencesKey("nourish:reminder_time")
    }
}
