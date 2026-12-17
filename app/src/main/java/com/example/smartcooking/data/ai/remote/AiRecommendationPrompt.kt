package com.example.smartcooking.data.ai.remote

import com.example.smartcooking.domain.model.RecipeSummary
import com.example.smartcooking.domain.model.UserProfile
import com.google.gson.Gson
import com.google.gson.JsonParser
import java.util.Locale

/**
 * 大模型增强推荐：只给模型候选菜谱 + 受约束的 JSON 输出，避免模型编造不存在的菜。
 * 提示词与解析保持为纯函数，便于单元测试。
 */
object AiRecommendationPrompt {

    const val SYSTEM_PROMPT = """You are the SmartCooking nutrition recommendation assistant.
Choose recipes ONLY from the candidate list provided in the user message.
Respond with a single JSON object and nothing else (no markdown fences, no extra text) in this exact shape:
{"recommendations":[{"recipeId":"<id from candidates>","reason":"<short reason in Simplified Chinese, max 40 characters>"}]}
Rules:
1. Pick exactly 2 distinct recipes unless fewer than 2 candidates exist.
2. Every recipeId must exactly match an id from the candidate list. Never invent recipes.
3. Prefer recipes close to the per-meal calorie budget and respect the user's health goal.
4. Give a short Simplified Chinese reason for each pick."""

    fun buildUserPrompt(
        profile: UserProfile,
        targetCalories: Double,
        recipes: List<RecipeSummary>,
        exclude: Set<String>,
        gson: Gson
    ): String {
        val gender = if (profile.gender.name == "MALE") "male" else "female"
        val candidates = recipes.map { recipe ->
            CandidateRecipe(
                recipeId = recipe.recipeId,
                title = recipe.title,
                totalCalories = recipe.totalCalories,
                proteinG = recipe.proteinG,
                carbsG = recipe.carbsG,
                fatG = recipe.fatG,
                cookingTimeMinutes = recipe.cookingTimeMinutes,
                difficulty = recipe.difficulty,
                mealTypes = recipe.mealTypes.map { it.name }.sorted()
            )
        }
        return buildString {
            appendLine(
                "User profile: gender=$gender, age=${profile.age}, heightCm=${profile.heightCm}, " +
                    "weightKg=${profile.weightKg}, activityLevel=${profile.activityLevel}"
            )
            appendLine("Daily calorie target: ${formatNumber(targetCalories)} kcal")
            appendLine("Per-meal calorie budget: ${formatNumber(targetCalories / 3.0)} kcal")
            if (exclude.isNotEmpty()) {
                appendLine(
                    "Prefer not to repeat these recipeIds if alternatives exist: " +
                        exclude.sorted().joinToString(", ")
                )
            }
            appendLine("Candidate recipes (JSON):")
            appendLine(gson.toJson(candidates))
            appendLine("Return your top 2 recommendations as JSON only.")
        }
    }

    private fun formatNumber(value: Double): String = String.format(Locale.US, "%.0f", value)

    private data class CandidateRecipe(
        val recipeId: String,
        val title: String,
        val totalCalories: Double,
        val proteinG: Double,
        val carbsG: Double,
        val fatG: Double,
        val cookingTimeMinutes: Int,
        val difficulty: String,
        val mealTypes: List<String>
    )
}

/**
 * 从模型返回文本中解析 recommendations[].recipeId。
 * 容忍前后说明文字与 ```json 代码块；解析失败抛出 LlmApiException 以触发本地回退。
 */
internal fun parseRecommendedRecipeIds(content: String): List<String> {
    val json = extractJsonObject(content)
        ?: throw LlmApiException("The model response did not contain a JSON object")
    val root = runCatching { JsonParser.parseString(json) }
        .getOrNull()
        ?.takeIf { it.isJsonObject }
        ?.asJsonObject
        ?: throw LlmApiException("The model response is not valid JSON")
    val recommendations = root.get("recommendations")
        ?.takeIf { it.isJsonArray }
        ?.asJsonArray
        ?: throw LlmApiException("The model response is missing recommendations")
    val ids = recommendations.mapNotNull { element ->
        element.takeIf { it.isJsonObject }
            ?.asJsonObject
            ?.get("recipeId")
            ?.takeIf { it.isJsonPrimitive }
            ?.asString
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }
    if (ids.isEmpty()) throw LlmApiException("The model did not return any recipeId")
    return ids
}

internal fun extractJsonObject(content: String): String? {
    val trimmed = content.trim()
    val withoutFences = if (trimmed.startsWith("```")) {
        trimmed.lines()
            .filterNot { it.trim().startsWith("```") }
            .joinToString("\n")
            .trim()
    } else {
        trimmed
    }
    val start = withoutFences.indexOf('{')
    val end = withoutFences.lastIndexOf('}')
    if (start < 0 || end <= start) return null
    return withoutFences.substring(start, end + 1)
}
