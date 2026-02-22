package com.khui13.snaptag.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_preferences")

@Singleton
class AppPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    private object Keys {
        val IS_AUTO_DETECT_ENABLED = booleanPreferencesKey("is_auto_detect_enabled")
        val NOTIFICATION_DISMISS_SECONDS = intPreferencesKey("notification_dismiss_seconds")
    }

    val isAutoDetectEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[Keys.IS_AUTO_DETECT_ENABLED] ?: true
    }

    val notificationDismissSeconds: Flow<Int> = dataStore.data.map { prefs ->
        prefs[Keys.NOTIFICATION_DISMISS_SECONDS] ?: 30
    }

    suspend fun setAutoDetectEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.IS_AUTO_DETECT_ENABLED] = enabled }
    }

    suspend fun setNotificationDismissSeconds(seconds: Int) {
        dataStore.edit { it[Keys.NOTIFICATION_DISMISS_SECONDS] = seconds }
    }
}
