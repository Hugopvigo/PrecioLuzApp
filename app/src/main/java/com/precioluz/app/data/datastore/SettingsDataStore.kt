package com.precioluz.app.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class AppTheme { AUTO, LIGHT, DARK }

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val themeKey = stringPreferencesKey("app_theme")
    private val notifyTomorrowKey = booleanPreferencesKey("notify_tomorrow")
    private val notifyDailyKey = booleanPreferencesKey("notify_daily")

    val theme: Flow<AppTheme> = context.dataStore.data.map { prefs ->
        AppTheme.entries.firstOrNull { it.name == prefs[themeKey] } ?: AppTheme.AUTO
    }

    val notifyTomorrow: Flow<Boolean> = context.dataStore.data.map { it[notifyTomorrowKey] ?: true }

    val notifyDaily: Flow<Boolean> = context.dataStore.data.map { it[notifyDailyKey] ?: true }

    suspend fun setTheme(theme: AppTheme) {
        context.dataStore.edit { it[themeKey] = theme.name }
    }

    suspend fun setNotifyTomorrow(enabled: Boolean) {
        context.dataStore.edit { it[notifyTomorrowKey] = enabled }
    }

    suspend fun setNotifyDaily(enabled: Boolean) {
        context.dataStore.edit { it[notifyDailyKey] = enabled }
    }
}
