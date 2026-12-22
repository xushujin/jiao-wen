package com.jiaowen.app.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.jiaowen.app.domain.AppTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/** 全进程唯一的设置 DataStore；所有主题读写都必须经过 [SettingsRepository]。 */
val Context.jiaoWenSettingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "jiaowen_settings")

/**
 * 应用设置仓库（当前仅包含主题）。
 * 主题只有这一份持久化实现与这一个键，界面状态由 ViewModel 统一持有并下发。
 */
class SettingsRepository(private val dataStore: DataStore<Preferences>) {
    val theme: Flow<AppTheme> = dataStore.data
        .catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { preferences -> AppTheme.fromStored(preferences[THEME_KEY]) }

    suspend fun setTheme(theme: AppTheme) {
        dataStore.edit { preferences -> preferences[THEME_KEY] = theme.name }
    }

    private companion object {
        val THEME_KEY = stringPreferencesKey("app_theme")
    }
}
