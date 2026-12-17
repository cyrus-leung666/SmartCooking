package com.example.smartcooking.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.smartcooking.domain.model.LlmSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// 大模型配置单独使用一个 DataStore 文件，避免与用户档案混淆
private val Context.llmSettingsDataStore by preferencesDataStore(name = "llm_settings")

@Singleton
class LlmSettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val settingsFlow: Flow<LlmSettings> = context.llmSettingsDataStore.data
        .map { prefs ->
            LlmSettings(
                baseUrl = prefs[KEY_BASE_URL].orEmpty(),
                apiKey = prefs[KEY_API_KEY].orEmpty(),
                model = prefs[KEY_MODEL].orEmpty()
            )
        }
        .catch { emit(LlmSettings()) } // 读盘失败时按"未配置"降级，推荐自动走本地规则

    suspend fun saveSettings(settings: LlmSettings) {
        context.llmSettingsDataStore.edit { prefs ->
            prefs[KEY_BASE_URL] = settings.baseUrl
            prefs[KEY_API_KEY] = settings.apiKey
            prefs[KEY_MODEL] = settings.model
        }
    }

    private companion object {
        val KEY_BASE_URL = stringPreferencesKey("base_url")
        val KEY_API_KEY = stringPreferencesKey("api_key")
        val KEY_MODEL = stringPreferencesKey("model")
    }
}
