package com.example.smartcooking.data.repository

import com.example.smartcooking.data.local.datastore.LlmSettingsDataStore
import com.example.smartcooking.domain.model.LlmSettings
import com.example.smartcooking.domain.repository.LlmSettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

// 用户自行填写的 API Key 仅保存在本机应用私有目录（DataStore），不会随 APK 打包或上传给开发者
@Singleton
class LlmSettingsRepositoryImpl @Inject constructor(
    private val dataStore: LlmSettingsDataStore
) : LlmSettingsRepository {

    override fun getSettings(): Flow<LlmSettings> = dataStore.settingsFlow

    override suspend fun saveSettings(settings: LlmSettings) = dataStore.saveSettings(settings)
}
