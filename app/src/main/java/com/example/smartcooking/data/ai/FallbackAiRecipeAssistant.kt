package com.example.smartcooking.data.ai

import com.example.smartcooking.domain.ai.AiRecipeAssistant
import com.example.smartcooking.domain.model.RecipeSummary
import com.example.smartcooking.domain.model.UserProfile
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 推荐总入口：已配置大模型时优先调用远程模型；
 * 未配置、网络失败、超时、限流或返回非法结果时自动回退到本地规则推荐，
 * 保证离线可用且界面始终能拿到结果。
 */
@Singleton
class FallbackAiRecipeAssistant @Inject constructor(
    private val remote: RemoteAiRecipeAssistant,
    private val local: LocalRuleBasedAiAssistant
) : AiRecipeAssistant {

    override suspend fun recommend(
        profile: UserProfile,
        recipes: List<RecipeSummary>,
        exclude: Set<String>
    ): List<RecipeSummary> {
        if (recipes.isEmpty()) return emptyList()
        val remoteResult = try {
            remote.recommend(profile, recipes, exclude)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyList()
        }
        return remoteResult.ifEmpty { local.recommend(profile, recipes, exclude) }
    }
}
