package com.example.smartcooking.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LlmSettingsTest {

    @Test
    fun `cloud endpoint requires api key`() {
        val settings = LlmSettings("https://api.deepseek.com/v1", "", "deepseek-chat")

        assertFalse(settings.isConfigured)
        assertNotNull(settings.validationError())
    }

    @Test
    fun `local endpoint works without api key`() {
        val settings = LlmSettings("http://10.0.2.2:11434/v1", "", "qwen2.5:7b")

        assertTrue(settings.isConfigured)
        assertNull(settings.validationError())
    }

    @Test
    fun `all blank settings are allowed so users can clear configuration`() {
        val settings = LlmSettings()

        assertFalse(settings.isConfigured)
        assertNull(settings.validationError())
    }

    @Test
    fun `normalizes whitespace and trailing slash and builds chat completions url`() {
        val settings = LlmSettings(
            " https://api.deepseek.com/v1/ ",
            " sk-test ",
            " deepseek-chat "
        ).normalized()

        assertEquals("https://api.deepseek.com/v1", settings.baseUrl)
        assertEquals("sk-test", settings.apiKey)
        assertEquals("deepseek-chat", settings.model)
        assertEquals("https://api.deepseek.com/v1/chat/completions", settings.chatCompletionsUrl)
        assertTrue(settings.isConfigured)
    }

    @Test
    fun `does not duplicate chat completions suffix`() {
        val settings = LlmSettings(
            "https://api.openai.com/v1/chat/completions",
            "sk-test",
            "gpt-4o-mini"
        )

        assertEquals("https://api.openai.com/v1/chat/completions", settings.chatCompletionsUrl)
    }

    @Test
    fun `rejects non-http base url`() {
        val settings = LlmSettings("ftp://example.com/v1", "sk-test", "model")

        assertNotNull(settings.validationError())
    }

    @Test
    fun `rejects plain http for non-local endpoints`() {
        val settings = LlmSettings("http://192.168.1.10:11434/v1", "", "qwen2.5:7b")

        val error = settings.validationError()
        assertNotNull(error)
        assertTrue(error.orEmpty().contains("HTTPS"))
    }

    @Test
    fun `requires model name when base url is set`() {
        val settings = LlmSettings("https://api.deepseek.com/v1", "sk-test", "")

        assertFalse(settings.isConfigured)
        assertNotNull(settings.validationError())
    }
}
