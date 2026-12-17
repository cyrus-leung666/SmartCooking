package com.example.smartcooking.data.ai.remote

import com.example.smartcooking.domain.model.Gender
import com.example.smartcooking.domain.model.RecipeSummary
import com.example.smartcooking.domain.model.UserProfile
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class AiRecommendationPromptTest {

    private val profile = UserProfile(Gender.MALE, 24, 175.0, 70.0, 1.375)
    private val recipes = listOf(
        RecipeSummary("r1", "凉拌黄瓜", "", 10, "简单", 44.5, proteinG = 1.0, carbsG = 8.0, fatG = 0.5),
        RecipeSummary("r2", "番茄炒蛋", "", 15, "简单", 309.0, proteinG = 18.0, carbsG = 12.0, fatG = 20.0)
    )

    @Test
    fun `prompt includes profile budget candidates and exclude list`() {
        val prompt = AiRecommendationPrompt.buildUserPrompt(
            profile = profile,
            targetCalories = 2308.28,
            recipes = recipes,
            exclude = setOf("r1"),
            gson = Gson()
        )

        assertTrue(prompt.contains("gender=male"))
        assertTrue(prompt.contains("Daily calorie target: 2308 kcal"))
        assertTrue(prompt.contains("Per-meal calorie budget: 769 kcal"))
        assertTrue(prompt.contains("Prefer not to repeat"))
        assertTrue(prompt.contains("\"recipeId\":\"r1\""))
        assertTrue(prompt.contains("\"recipeId\":\"r2\""))
        assertTrue(prompt.contains("\"title\":\"番茄炒蛋\""))
    }

    @Test
    fun `parses plain json recommendations`() {
        val content = """{"recommendations":[{"recipeId":"r2","reason":"高蛋白"},{"recipeId":"r1","reason":"清爽"}]}"""

        assertEquals(listOf("r2", "r1"), parseRecommendedRecipeIds(content))
    }

    @Test
    fun `parses json wrapped in markdown fences and surrounding text`() {
        val content = """
            好的，推荐如下：
            ```json
            {"recommendations":[{"recipeId":"r3","reason":"符合预算"}]}
            ```
            希望你喜欢。
        """.trimIndent()

        assertEquals(listOf("r3"), parseRecommendedRecipeIds(content))
    }

    @Test
    fun `throws when recommendations are missing`() {
        assertThrows(LlmApiException::class.java) {
            parseRecommendedRecipeIds("""{"answer":"r1"}""")
        }
    }

    @Test
    fun `throws when model does not return json`() {
        assertThrows(LlmApiException::class.java) {
            parseRecommendedRecipeIds("I recommend r1 and r2")
        }
    }

    @Test
    fun `throws when recipeId list is empty`() {
        assertThrows(LlmApiException::class.java) {
            parseRecommendedRecipeIds("""{"recommendations":[]}""")
        }
    }
}
