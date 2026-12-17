package com.example.smartcooking.data.ai

import com.example.smartcooking.data.ai.remote.AiRecommendationPrompt
import com.example.smartcooking.data.ai.remote.LlmApiException
import com.example.smartcooking.data.ai.remote.parseRecommendedRecipeIds
import com.example.smartcooking.domain.ai.AiRecipeAssistant
import com.example.smartcooking.domain.ai.LlmChatClient
import com.example.smartcooking.domain.model.RecipeSummary
import com.example.smartcooking.domain.model.UserProfile
import com.example.smartcooking.domain.repository.LlmSettingsRepository
import com.example.smartcooking.domain.usecase.CalculateBmiUseCase
import com.google.gson.Gson
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 使用用户配置的大模型从候选菜谱中选择推荐。
 * 只把候选集的非敏感字段发给模型，并用候选 ID 白名单校验模型输出；
 * 未配置或任何异常都会抛给 [FallbackAiRecipeAssistant] 回退本地规则。
 */
@Singleton
class RemoteAiRecipeAssistant @Inject constructor(
    private val llmClient: LlmChatClient,
    private val settingsRepository: LlmSettingsRepository,
    private val calculateBmiUseCase: CalculateBmiUseCase,
    private val gson: Gson
) : AiRecipeAssistant {

    override suspend fun recommend(
        profile: UserProfile,
        recipes: List<RecipeSummary>,
        exclude: Set<String>
    ): List<RecipeSummary> {
        if (recipes.isEmpty()) return emptyList()
        val settings = settingsRepository.getSettings().first()
        if (!settings.isConfigured) throw LlmApiException("AI model is not configured")
        val target = calculateBmiUseCase(
            profile.gender,
            profile.age,
            profile.heightCm,
            profile.weightKg,
            profile.activityLevel
        ).targetCalories
        if (!(target > 0.0)) throw LlmApiException("Invalid calorie target")

        val userPrompt = AiRecommendationPrompt.buildUserPrompt(
            profile = profile,
            targetCalories = target,
            recipes = recipes,
            exclude = exclude,
            gson = gson
        )
        val content = llmClient.complete(settings, AiRecommendationPrompt.SYSTEM_PROMPT, userPrompt)
        val ids = parseRecommendedRecipeIds(content)
        val byId = recipes.associateBy { it.recipeId }
        val picked = ids.mapNotNull { byId[it] }.distinctBy { it.recipeId }.take(2)
        if (picked.isEmpty()) throw LlmApiException("The model did not pick any valid recipe")
        return picked
    }
}
