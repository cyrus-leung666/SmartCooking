package com.example.smartcooking.domain.usecase

import com.example.smartcooking.domain.ai.LlmChatClient
import com.example.smartcooking.domain.model.LlmSettings
import javax.inject.Inject

/** 用尽量小的请求验证 Base URL / API Key / 模型名是否可用；失败时抛出带可读信息的异常。 */
class TestLlmConnectionUseCase @Inject constructor(
    private val llmChatClient: LlmChatClient
) {
    suspend operator fun invoke(settings: LlmSettings) {
        val normalized = settings.normalized()
        val error = normalized.validationError()
        if (error != null) throw IllegalArgumentException(error)
        if (!normalized.isConfigured) {
            throw IllegalArgumentException("Please enter a base URL, model name and API key")
        }
        llmChatClient.complete(
            settings = normalized,
            systemPrompt = "You are a connectivity test. Reply with the single word OK.",
            userPrompt = "ping"
        )
    }
}
