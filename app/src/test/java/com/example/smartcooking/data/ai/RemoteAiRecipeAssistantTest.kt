package com.example.smartcooking.data.ai

import com.example.smartcooking.domain.model.Gender
import com.example.smartcooking.domain.model.LlmSettings
import com.example.smartcooking.domain.model.RecipeSummary
import com.example.smartcooking.domain.model.UserProfile
import com.example.smartcooking.domain.usecase.CalculateBmiUseCase
import com.example.smartcooking.testutil.FakeLlmChatClient
import com.example.smartcooking.testutil.FakeLlmSettingsRepository
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteAiRecipeAssistantTest {

    private val profile = UserProfile(Gender.MALE, 24, 175.0, 70.0, 1.375)
    private val recipes = listOf(
        RecipeSummary("r1", "凉拌黄瓜", "", 10, "简单", 44.5),
        RecipeSummary("r2", "番茄炒蛋", "", 15, "简单", 309.0),
        RecipeSummary("r3", "红烧牛肉炖土豆", "", 90, "困难", 589.8),
        RecipeSummary("r4", "香煎三文鱼配土豆", "", 25, "中等", 439.4)
    )
    private val configured = LlmSettings("https://api.deepseek.com/v1", "sk-test", "deepseek-chat")

    private fun assistant(
        settings: LlmSettings = configured,
        chatClient: FakeLlmChatClient
    ) = RemoteAiRecipeAssistant(
        llmClient = chatClient,
        settingsRepository = FakeLlmSettingsRepository(settings),
        calculateBmiUseCase = CalculateBmiUseCase(),
        gson = Gson()
    )

    @Test
    fun `maps model ids to candidate recipes and drops unknown ids`() = runBlocking {
        val chat = FakeLlmChatClient(
            reply = """{"recommendations":[{"recipeId":"r3","reason":"a"},{"recipeId":"ghost","reason":"b"},{"recipeId":"r4","reason":"c"}]}"""
        )

        val result = assistant(chatClient = chat).recommend(profile, recipes)

        assertEquals(listOf("r3", "r4"), result.map { it.recipeId })
        assertEquals(1, chat.calls)
        assertEquals(configured, chat.lastSettings)
    }

    @Test
    fun `limits result to two distinct recipes`() = runBlocking {
        val chat = FakeLlmChatClient(
            reply = """{"recommendations":[{"recipeId":"r2","reason":"a"},{"recipeId":"r2","reason":"b"},{"recipeId":"r1","reason":"c"},{"recipeId":"r4","reason":"d"}]}"""
        )

        val result = assistant(chatClient = chat).recommend(profile, recipes)

        assertEquals(listOf("r2", "r1"), result.map { it.recipeId })
    }

    @Test
    fun `throws when ai model is not configured and never calls the network`() = runBlocking {
        val chat = FakeLlmChatClient(reply = """{"recommendations":[{"recipeId":"r2"}]}""")

        val outcome = runCatching {
            assistant(settings = LlmSettings(), chatClient = chat).recommend(profile, recipes)
        }

        assertTrue(outcome.isFailure)
        assertEquals(0, chat.calls)
    }

    @Test
    fun `throws when model returns no valid candidate id so caller can fall back`() = runBlocking {
        val chat = FakeLlmChatClient(reply = """{"recommendations":[{"recipeId":"r999","reason":"x"}]}""")

        val outcome = runCatching {
            assistant(chatClient = chat).recommend(profile, recipes)
        }

        assertTrue(outcome.isFailure)
        assertNotNull(outcome.exceptionOrNull()?.message)
    }

    @Test
    fun `returns empty for empty catalog without calling the model`() = runBlocking {
        val chat = FakeLlmChatClient(reply = """{"recommendations":[{"recipeId":"r1"}]}""")

        assertTrue(assistant(chatClient = chat).recommend(profile, emptyList()).isEmpty())
        assertEquals(0, chat.calls)
    }

    @Test
    fun `prompt sent to the model contains candidate recipe ids`() = runBlocking {
        val chat = FakeLlmChatClient(reply = """{"recommendations":[{"recipeId":"r2"}]}""")

        assistant(chatClient = chat).recommend(profile, recipes, exclude = setOf("r1"))

        val prompt = chat.lastUserPrompt.orEmpty()
        assertTrue(prompt.contains("\"recipeId\":\"r1\""))
        assertTrue(prompt.contains("\"recipeId\":\"r4\""))
        assertTrue(prompt.contains("Prefer not to repeat"))
        assertTrue(chat.lastSystemPrompt.orEmpty().contains("JSON"))
    }
}
