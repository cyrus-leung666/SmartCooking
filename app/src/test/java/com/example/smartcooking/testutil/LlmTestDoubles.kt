package com.example.smartcooking.testutil

import com.example.smartcooking.domain.ai.LlmChatClient
import com.example.smartcooking.domain.model.LlmSettings
import com.example.smartcooking.domain.repository.LlmSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeLlmChatClient(
    var reply: String = "",
    var error: Exception? = null
) : LlmChatClient {
    var calls: Int = 0
    var lastSettings: LlmSettings? = null
    var lastSystemPrompt: String? = null
    var lastUserPrompt: String? = null

    override suspend fun complete(
        settings: LlmSettings,
        systemPrompt: String,
        userPrompt: String
    ): String {
        calls++
        lastSettings = settings
        lastSystemPrompt = systemPrompt
        lastUserPrompt = userPrompt
        error?.let { throw it }
        return reply
    }
}

class FakeLlmSettingsRepository(initial: LlmSettings = LlmSettings()) : LlmSettingsRepository {
    val settings = MutableStateFlow(initial)

    override fun getSettings(): Flow<LlmSettings> = settings

    override suspend fun saveSettings(settings: LlmSettings) {
        this.settings.value = settings
    }
}
