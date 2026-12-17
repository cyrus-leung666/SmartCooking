package com.example.smartcooking.domain.model

import java.net.URI

/**
 * 用户在应用内配置的大模型参数（OpenAI 兼容 Chat Completions 接口）。
 *
 * [apiKey] 仅保存在本机应用私有存储中，只会发送到 [baseUrl] 指向的服务商。
 */
data class LlmSettings(
    val baseUrl: String = "",
    val apiKey: String = "",
    val model: String = ""
) {
    val normalizedBaseUrl: String
        get() = baseUrl.trim().trimEnd('/')

    val isLocalEndpoint: Boolean
        get() = runCatching { URI(normalizedBaseUrl).host?.lowercase() }
            .getOrNull() in LOCAL_HOSTS

    /**
     * 未填写 Base URL / 模型，或非本机地址且未填写 API Key 时视为未配置。
     * 本机地址（如模拟器访问宿主机 Ollama 的 10.0.2.2）允许不填 API Key。
     */
    val isConfigured: Boolean
        get() = normalizedBaseUrl.isNotBlank() &&
            model.isNotBlank() &&
            (apiKey.isNotBlank() || isLocalEndpoint)

    /** 统一的 Chat Completions 请求地址；Base URL 已带 /chat/completions 时不重复拼接。 */
    val chatCompletionsUrl: String
        get() {
            val base = normalizedBaseUrl
            return if (base.endsWith("/chat/completions")) base else "$base/chat/completions"
        }

    /**
     * 界面与用例共用的校验。返回 null 表示可保存/测试；三项全空表示清除配置，同样合法。
     */
    fun validationError(): String? {
        if (baseUrl.isBlank() && apiKey.isBlank() && model.isBlank()) return null
        if (normalizedBaseUrl.isBlank()) return "Please enter a base URL"
        val scheme = runCatching { URI(normalizedBaseUrl).scheme?.lowercase() }.getOrNull()
        if (scheme != "http" && scheme != "https") return "Base URL must start with http:// or https://"
        val host = runCatching { URI(normalizedBaseUrl).host }.getOrNull()
        if (host.isNullOrBlank()) return "Base URL is not a valid URL"
        if (scheme == "http" && !isLocalEndpoint) {
            return "Plain HTTP is only allowed for local addresses (localhost / 127.0.0.1 / 10.0.2.2). Please use HTTPS."
        }
        if (model.isBlank()) return "Please enter a model name"
        if (apiKey.isBlank() && !isLocalEndpoint) return "Please enter your API key"
        return null
    }

    fun normalized(): LlmSettings = copy(
        baseUrl = normalizedBaseUrl,
        apiKey = apiKey.trim(),
        model = model.trim()
    )

    private companion object {
        val LOCAL_HOSTS = setOf("localhost", "127.0.0.1", "10.0.2.2")
    }
}
