package com.example.smartcooking.domain.repository

import com.example.smartcooking.domain.model.LlmSettings
import kotlinx.coroutines.flow.Flow

interface LlmSettingsRepository {
    fun getSettings(): Flow<LlmSettings>
    suspend fun saveSettings(settings: LlmSettings)
}
