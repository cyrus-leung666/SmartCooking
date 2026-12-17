package com.example.smartcooking.data.ai.remote

import com.example.smartcooking.domain.ai.LlmChatClient
import com.example.smartcooking.domain.model.LlmSettings
import com.google.gson.Gson
import com.google.gson.JsonParser
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * OpenAI 兼容的 Chat Completions 客户端（POST {baseUrl}/chat/completions）。
 *
 * 支持 DeepSeek、OpenAI、Moonshot Kimi、智谱 GLM、通义千问兼容模式、OpenRouter、
 * Ollama / LM Studio 等所有遵循该协议的模型服务。
 */
@Singleton
class OpenAiCompatibleClient @Inject constructor(
    @Named("llm") private val client: OkHttpClient,
    private val gson: Gson
) : LlmChatClient {

    override suspend fun complete(
        settings: LlmSettings,
        systemPrompt: String,
        userPrompt: String
    ): String {
        val request = buildChatCompletionRequest(settings, systemPrompt, userPrompt, gson)
        val body = execute(request)
        return parseChatCompletionContent(body)
    }

    private suspend fun execute(request: Request): String = suspendCancellableCoroutine { cont ->
        val call = client.newCall(request)
        cont.invokeOnCancellation { call.cancel() }
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (cont.isActive) {
                    cont.resumeWithException(
                        LlmApiException("Network error: ${e.message ?: "request failed"}")
                    )
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { res ->
                    val body = res.body?.string().orEmpty()
                    if (res.isSuccessful) {
                        if (cont.isActive) cont.resume(body)
                    } else {
                        val providerMessage = extractErrorMessage(body)
                        val message = friendlyHttpError(res.code, providerMessage)
                        if (cont.isActive) {
                            cont.resumeWithException(LlmApiException(message, res.code))
                        }
                    }
                }
            }
        })
    }
}

private data class ChatMessage(val role: String, val content: String)

private data class ChatCompletionRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val stream: Boolean = false
)

private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

internal fun buildChatCompletionRequest(
    settings: LlmSettings,
    systemPrompt: String,
    userPrompt: String,
    gson: Gson
): Request {
    val httpUrl = settings.chatCompletionsUrl.toHttpUrlOrNull()
        ?: throw LlmApiException("Invalid Base URL: ${settings.chatCompletionsUrl}")
    val payload = ChatCompletionRequest(
        model = settings.model.trim(),
        messages = listOf(
            ChatMessage("system", systemPrompt),
            ChatMessage("user", userPrompt)
        )
    )
    val builder = Request.Builder()
        .url(httpUrl)
        .post(gson.toJson(payload).toRequestBody(JSON_MEDIA_TYPE))
        .header("Accept", "application/json")
    // 本机服务（Ollama 等）可不填 Key；填写了才发送 Authorization 头
    if (settings.apiKey.isNotBlank()) {
        builder.header("Authorization", "Bearer ${settings.apiKey.trim()}")
    }
    return builder.build()
}

/** 解析 OpenAI 兼容响应中的 choices[0].message.content。 */
internal fun parseChatCompletionContent(json: String): String {
    val root = runCatching { JsonParser.parseString(json) }
        .getOrNull()
        ?.takeIf { it.isJsonObject }
        ?.asJsonObject
        ?: throw LlmApiException("The model response is not a valid JSON object")

    val errorElement = root.get("error")
    if (errorElement != null && !errorElement.isJsonNull) {
        val message = when {
            errorElement.isJsonObject ->
                errorElement.asJsonObject.get("message")?.takeIf { it.isJsonPrimitive }?.asString
            errorElement.isJsonPrimitive -> errorElement.asString
            else -> null
        }
        throw LlmApiException(message?.takeIf { it.isNotBlank() } ?: "The provider returned an error")
    }

    val choices = root.get("choices")?.takeIf { it.isJsonArray }?.asJsonArray
        ?: throw LlmApiException("The model response did not contain any choices")
    val firstChoice = choices.firstOrNull()?.takeIf { it.isJsonObject }?.asJsonObject
        ?: throw LlmApiException("The model response did not contain any choices")
    val message = firstChoice.get("message")?.takeIf { it.isJsonObject }?.asJsonObject
        ?: throw LlmApiException("The model response did not contain a message")
    val content = message.get("content")
    val text = when {
        content == null || content.isJsonNull -> ""
        content.isJsonPrimitive -> content.asString
        content.isJsonArray -> content.asJsonArray.mapNotNull { part ->
            part.takeIf { it.isJsonObject }
                ?.asJsonObject
                ?.get("text")
                ?.takeIf { it.isJsonPrimitive }
                ?.asString
        }.joinToString("")
        else -> ""
    }
    if (text.isBlank()) throw LlmApiException("The model returned an empty response")
    return text
}

internal fun extractErrorMessage(json: String): String? = runCatching {
    val root = JsonParser.parseString(json)
    if (!root.isJsonObject) return@runCatching null
    val error = root.asJsonObject.get("error") ?: return@runCatching null
    val message = when {
        error.isJsonObject ->
            error.asJsonObject.get("message")?.takeIf { it.isJsonPrimitive }?.asString
        error.isJsonPrimitive -> error.asString
        else -> null
    }
    message?.trim()?.take(300)?.takeIf { it.isNotEmpty() }
}.getOrNull()

internal fun friendlyHttpError(code: Int, providerMessage: String?): String {
    val base = when (code) {
        400 -> "Bad request (HTTP 400). Check the model name and Base URL."
        401 -> "Invalid API key (HTTP 401). Please check your API key."
        403 -> "Access denied (HTTP 403). Your key may not have access to this model."
        404 -> "Endpoint or model not found (HTTP 404). Check the Base URL and model name."
        429 -> "Rate limit or insufficient quota (HTTP 429). Please try again later."
        in 500..599 -> "Provider server error (HTTP $code). Please try again later."
        else -> "HTTP $code"
    }
    return if (providerMessage.isNullOrBlank()) base else "$base ${providerMessage.take(200)}"
}
