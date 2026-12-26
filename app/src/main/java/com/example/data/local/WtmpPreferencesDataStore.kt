package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.wtmpDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "wtmp_v2_preferences",
)

data class WtmpPreferences(
  val themeMode: ThemeMode = ThemeMode.DARK,
  val onboardingCompleted: Boolean = false,
  val appLockEnabled: Boolean = false,
  val defaultUsageRangeDays: Int = 1,
  val mediaRetentionDays: Int = 0, // 0 = Disabled by default (Doc 01 Section 4.7)
  val mediaSortOrder: String = "NEWEST_FIRST",
)

interface PreferencesSource {
  val preferencesFlow: Flow<WtmpPreferences>
  suspend fun setThemeMode(mode: ThemeMode)
  suspend fun setOnboardingCompleted(completed: Boolean)
  suspend fun setAppLockEnabled(enabled: Boolean)
  suspend fun setDefaultUsageRangeDays(days: Int)
  suspend fun setMediaRetentionDays(days: Int)
  suspend fun setMediaSortOrder(order: String)
  suspend fun clearAll()
}

class WtmpPreferencesDataStore(
  private val dataStore: DataStore<Preferences>,
) : PreferencesSource {

  constructor(context: Context) : this(context.applicationContext.wtmpDataStore)

  override val preferencesFlow: Flow<WtmpPreferences> = dataStore.data
    .catch { exception ->
      if (exception is IOException) emit(emptyPreferences()) else throw exception
    }
    .map { prefs ->
      val theme = prefs[KEY_THEME_MODE]
        ?.let { name -> ThemeMode.entries.firstOrNull { it.name == name } }
        ?: ThemeMode.DARK
      WtmpPreferences(
        themeMode = theme,
        onboardingCompleted = prefs[KEY_ONBOARDING_COMPLETED] ?: false,
        appLockEnabled = prefs[KEY_APP_LOCK_ENABLED] ?: false,
        defaultUsageRangeDays = (prefs[KEY_USAGE_RANGE_DAYS] ?: 1).coerceIn(1, 30),
        mediaRetentionDays = (prefs[KEY_MEDIA_RETENTION_DAYS] ?: 0).coerceAtLeast(0),
        mediaSortOrder = prefs[KEY_MEDIA_SORT_ORDER] ?: "NEWEST_FIRST",
      )
    }

  override suspend fun setThemeMode(mode: ThemeMode) {
    dataStore.edit { it[KEY_THEME_MODE] = mode.name }
  }

  override suspend fun setOnboardingCompleted(completed: Boolean) {
    dataStore.edit { it[KEY_ONBOARDING_COMPLETED] = completed }
  }

  override suspend fun setAppLockEnabled(enabled: Boolean) {
    dataStore.edit { it[KEY_APP_LOCK_ENABLED] = enabled }
  }

  override suspend fun setDefaultUsageRangeDays(days: Int) {
    dataStore.edit { it[KEY_USAGE_RANGE_DAYS] = days.coerceIn(1, 30) }
  }

  override suspend fun setMediaRetentionDays(days: Int) {
    dataStore.edit { it[KEY_MEDIA_RETENTION_DAYS] = days.coerceAtLeast(0) }
  }

  override suspend fun setMediaSortOrder(order: String) {
    dataStore.edit { it[KEY_MEDIA_SORT_ORDER] = order }
  }

  override suspend fun clearAll() {
    dataStore.edit { it.clear() }
  }

  companion object {
    val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
    val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val KEY_APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
    val KEY_USAGE_RANGE_DAYS = intPreferencesKey("usage_range_days")
    val KEY_MEDIA_RETENTION_DAYS = intPreferencesKey("media_retention_days")
    val KEY_MEDIA_SORT_ORDER = stringPreferencesKey("media_sort_order")
  }
}
