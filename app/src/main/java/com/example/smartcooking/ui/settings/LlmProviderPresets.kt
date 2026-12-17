package com.example.smartcooking.ui.settings

/** 常见 OpenAI 兼容服务商的预设；模型名仅为示例，实际以服务商控制台为准。 */
data class LlmProviderPreset(
    val name: String,
    val baseUrl: String,
    val defaultModel: String
)

val LLM_PROVIDER_PRESETS = listOf(
    LlmProviderPreset(
        name = "DeepSeek",
        baseUrl = "https://api.deepseek.com/v1",
        defaultModel = "deepseek-chat"
    ),
    LlmProviderPreset(
        name = "OpenAI",
        baseUrl = "https://api.openai.com/v1",
        defaultModel = "gpt-4o-mini"
    ),
    LlmProviderPreset(
        name = "Moonshot Kimi",
        baseUrl = "https://api.moonshot.cn/v1",
        defaultModel = "moonshot-v1-8k"
    ),
    LlmProviderPreset(
        name = "Zhipu GLM",
        baseUrl = "https://open.bigmodel.cn/api/paas/v4",
        defaultModel = "glm-4-flash"
    ),
    LlmProviderPreset(
        name = "Qwen DashScope",
        baseUrl = "https://dashscope.aliyuncs.com/compatible-mode/v1",
        defaultModel = "qwen-plus"
    ),
    LlmProviderPreset(
        name = "OpenRouter",
        baseUrl = "https://openrouter.ai/api/v1",
        defaultModel = "deepseek/deepseek-chat"
    ),
    LlmProviderPreset(
        name = "Ollama (local)",
        baseUrl = "http://10.0.2.2:11434/v1",
        defaultModel = "qwen2.5:7b"
    )
)
