package com.example.smartcooking.domain.ai

import com.example.smartcooking.domain.model.LlmSettings

/**
 * 通用 Chat Completion 客户端抽象；当前由 OpenAI 兼容实现提供。
 * 失败时抛出异常，由上层 FallbackAiRecipeAssistant 决定是否回退本地规则。
 */
interface LlmChatClient {
    suspend fun complete(
        settings: LlmSettings,
        systemPrompt: String,
        userPrompt: String
    ): String
}
