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
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class FallbackAiRecipeAssistantTest {

    private val profile = UserProfile(Gender.MALE, 24, 175.0, 70.0, 1.375)
    private val recipes = listOf(
        RecipeSummary("r1", "凉拌黄瓜", "", 10, "简单", 44.5),
        RecipeSummary("r2", "番茄炒蛋", "", 15, "简单", 309.0),
        RecipeSummary("r3", "红烧牛肉炖土豆", "", 90, "困难", 589.8),
        RecipeSummary("r4", "香煎三文鱼配土豆", "", 25, "中等", 439.4)
    )
    private val configured = LlmSettings("https://api.deepseek.com/v1", "sk-test", "deepseek-chat")

    private fun fallback(
        settings: LlmSettings,
        chatClient: FakeLlmChatClient
    ): FallbackAiRecipeAssistant {
        val calculateBmiUseCase = CalculateBmiUseCase()
        val remote = RemoteAiRecipeAssistant(
            llmClient = chatClient,
            settingsRepository = FakeLlmSettingsRepository(settings),
            calculateBmiUseCase = calculateBmiUseCase,
            gson = Gson()
        )
        val local = LocalRuleBasedAiAssistant(calculateBmiUseCase, Random(42))
        return FallbackAiRecipeAssistant(remote, local)
    }

    @Test
    fun `uses remote model picks when configured and successful`() = runBlocking {
        val chat = FakeLlmChatClient(
            reply = """{"recommendations":[{"recipeId":"r4","reason":"ok"},{"recipeId":"r2","reason":"ok"}]}"""
        )

        val result = fallback(configured, chat).recommend(profile, recipes)

        assertEquals(listOf("r4", "r2"), result.map { it.recipeId })
        assertEquals(1, chat.calls)
    }

    @Test
    fun `falls back to local rules when the model call fails`() = runBlocking {
        val chat = FakeLlmChatClient(error = RuntimeException("network down"))

        val result = fallback(configured, chat).recommend(profile, recipes)

        assertEquals(1, chat.calls)
        assertEquals(2, result.size)
        assertTrue(result.all { it.recipeId in setOf("r2", "r3", "r4") })
    }

    @Test
    fun `falls back to local rules when the model output is invalid`() = runBlocking {
        val chat = FakeLlmChatClient(reply = "sorry I cannot help")

        val result = fallback(configured, chat).recommend(profile, recipes)

        assertEquals(2, result.size)
        assertTrue(result.all { it.totalCalories in 307.7..1231.1 })
    }

    @Test
    fun `skips remote completely when not configured`() = runBlocking {
        val chat = FakeLlmChatClient(
            reply = """{"recommendations":[{"recipeId":"r1","reason":"ok"}]}"""
        )

        val result = fallback(LlmSettings(), chat).recommend(profile, recipes)

        assertEquals(0, chat.calls)
        assertEquals(2, result.size)
    }
}
