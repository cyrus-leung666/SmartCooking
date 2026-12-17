package com.example.smartcooking.data.ai.remote

import com.example.smartcooking.domain.model.LlmSettings
import com.google.gson.Gson
import okhttp3.Request
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenAiCompatibleClientTest {

    private val gson = Gson()

    private fun Request.bodyString(): String {
        val buffer = Buffer()
        body!!.writeTo(buffer)
        return buffer.readUtf8()
    }

    @Test
    fun `builds chat completions request with bearer auth and payload`() {
        val settings = LlmSettings("https://api.deepseek.com/v1", "sk-test", "deepseek-chat")

        val request = buildChatCompletionRequest(settings, "system prompt", "user prompt", gson)

        assertEquals("https://api.deepseek.com/v1/chat/completions", request.url.toString())
        assertEquals("Bearer sk-test", request.header("Authorization"))
        val body = request.bodyString()
        assertTrue(body.contains("\"model\":\"deepseek-chat\""))
        assertTrue(body.contains("\"role\":\"system\""))
        assertTrue(body.contains("\"role\":\"user\""))
        assertTrue(body.contains("user prompt"))
    }

    @Test
    fun `omits authorization header when api key is blank`() {
        val settings = LlmSettings("http://10.0.2.2:11434/v1", "", "qwen2.5:7b")

        val request = buildChatCompletionRequest(settings, "system", "user", gson)

        assertNull(request.header("Authorization"))
        assertEquals("http://10.0.2.2:11434/v1/chat/completions", request.url.toString())
    }

    @Test
    fun `rejects invalid base url`() {
        val settings = LlmSettings("not a url", "sk-test", "model")

        assertThrows(LlmApiException::class.java) {
            buildChatCompletionRequest(settings, "system", "user", gson)
        }
    }

    @Test
    fun `parses standard chat completion content`() {
        val json = """{"choices":[{"index":0,"message":{"role":"assistant","content":"hello"},"finish_reason":"stop"}]}"""

        assertEquals("hello", parseChatCompletionContent(json))
    }

    @Test
    fun `parses array content parts`() {
        val json = """{"choices":[{"message":{"role":"assistant","content":[{"type":"text","text":"hel"},{"type":"text","text":"lo"}]}}]}"""

        assertEquals("hello", parseChatCompletionContent(json))
    }

    @Test
    fun `throws readable error when response has no choices`() {
        val error = assertThrows(LlmApiException::class.java) {
            parseChatCompletionContent("""{"id":"1"}""")
        }

        assertTrue(error.message.orEmpty().contains("choices"))
    }

    @Test
    fun `throws provider error returned in http 200 body`() {
        val error = assertThrows(LlmApiException::class.java) {
            parseChatCompletionContent("""{"error":{"message":"Invalid model"}}""")
        }

        assertEquals("Invalid model", error.message)
    }

    @Test
    fun `throws when content is blank`() {
        val json = """{"choices":[{"message":{"role":"assistant","content":"   "}}]}"""

        assertThrows(LlmApiException::class.java) {
            parseChatCompletionContent(json)
        }
    }

    @Test
    fun `extracts provider error message from error body`() {
        val message = extractErrorMessage("""{"error":{"message":"invalid api key","type":"auth_error"}}""")

        assertEquals("invalid api key", message)
    }

    @Test
    fun `returns null for non-error body`() {
        assertNull(extractErrorMessage("""{"choices":[]}"""))
        assertNull(extractErrorMessage("not json"))
    }

    @Test
    fun `friendly error explains invalid api key`() {
        val message = friendlyHttpError(401, null)

        assertTrue(message.contains("401"))
        assertTrue(message.contains("API key"))
    }

    @Test
    fun `friendly error appends provider detail when present`() {
        val message = friendlyHttpError(404, "model not found")

        assertTrue(message.contains("404"))
        assertTrue(message.contains("model not found"))
        assertNotNull(message)
        assertFalse(message.isBlank())
    }
}
