package com.example.smartcooking.ui.plan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.smartcooking.R
import com.example.smartcooking.domain.mealplan.DailyMealPlan
import com.example.smartcooking.domain.mealplan.PlannedMeal
import com.example.smartcooking.domain.model.MealType
import com.example.smartcooking.ui.components.BrandBar
import com.example.smartcooking.ui.components.EmptyState
import com.example.smartcooking.ui.components.EnergyCard
import com.example.smartcooking.ui.components.Hairline
import com.example.smartcooking.ui.components.NoticeLine
import com.example.smartcooking.ui.components.OnBlockButton
import com.example.smartcooking.ui.components.PageTitle
import com.example.smartcooking.ui.components.RecipeCard
import com.example.smartcooking.ui.components.uiMessage
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealPlanScreen(
    onRecipeClick: (String) -> Unit,
    onGoToProfile: () -> Unit,
    viewModel: MealPlanViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    if (state.profileMissing) {
        Column(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            BrandBar(trailing = "早午晚")
            Spacer(Modifier.height(22.dp))
            PageTitle("今日三餐", subtitle = "按每日目标把热量分给早、午、晚三餐。")
            Spacer(Modifier.height(30.dp))
            EmptyState(
                title = "还没有身体档案",
                body = "先在「档案」里填写身体数据并保存，我们会按你的每日热量目标安排三餐。",
                primaryLabel = "去填写档案",
                onPrimary = onGoToProfile
            )
        }
        return
    }

    val plan = state.plan
    val loading = state.loading
    val error = state.error
    val colors = MaterialTheme.colorScheme

    PullToRefreshBox(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
        modifier = Modifier.fillMaxSize().background(colors.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 28.dp)
        ) {
            item {
                Column(Modifier.fillMaxWidth()) {
                    BrandBar(trailing = "早午晚")
                    Spacer(Modifier.height(22.dp))
                    PageTitle("今日三餐", subtitle = "早餐 30% · 午餐 40% · 晚餐 30%，按你的目标分配。")
                    Spacer(Modifier.height(20.dp))
                }
            }

            if (error != null && plan != null) {
                item {
                    Column(Modifier.fillMaxWidth()) {
                        NoticeLine(uiMessage(error))
                        Spacer(Modifier.height(14.dp))
                    }
                }
            }

            when {
                loading && plan == null -> item {
                    Box(
                        Modifier.fillMaxWidth().padding(vertical = 64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = colors.primary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                plan != null -> {
                    item {
                        Column(Modifier.fillMaxWidth()) {
                            PlanSummaryBlock(plan = plan, onRegenerate = viewModel::regenerate)
                            Spacer(Modifier.height(26.dp))
                        }
                    }
                    plan.meals.forEach { meal ->
                        item(key = "header_${meal.type}") {
                            Column(Modifier.fillMaxWidth()) {
                                MealSectionHeader(meal)
                                Spacer(Modifier.height(10.dp))
                            }
                        }
                        itemsIndexed(
                            items = meal.items,
                            key = { _, recipe -> "${meal.type}_${recipe.recipeId}" }
                        ) { index, recipe ->
                            RecipeCard(
                                recipe = recipe,
                                index = index + 1,
                                onClick = { onRecipeClick(recipe.recipeId) },
                                modifier = Modifier.padding(bottom = 10.dp)
                            )
                        }
                        item(key = "spacer_${meal.type}") { Spacer(Modifier.height(12.dp)) }
                    }
                }

                else -> item {
                    EmptyState(
                        title = "暂时没有可用的三餐计划",
                        body = error?.let { uiMessage(it) } ?: "可以换一批试试，或检查一下你的身体档案。",
                        primaryLabel = "换一批",
                        onPrimary = viewModel::regenerate,
                        secondaryLabel = "去填写档案",
                        onSecondary = onGoToProfile
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanSummaryBlock(plan: DailyMealPlan, onRegenerate: () -> Unit) {
    val delta = plan.totalCalories - plan.targetCalories
    val deltaText = when {
        abs(delta) < 0.5 -> "正好贴合目标"
        delta < 0 -> String.format(Locale.US, "比目标少 %.0f kcal", abs(delta))
        else -> String.format(Locale.US, "比目标多 %.0f kcal", delta)
    }
    EnergyCard(
        label = String.format(Locale.US, "今日计划 · 目标 %,.0f kcal", plan.targetCalories),
        value = String.format(Locale.US, "%,.0f", plan.totalCalories),
        unit = "kcal",
        chip = deltaText,
        stats = listOf(
            "蛋白质" to String.format(Locale.US, "%.0f g", plan.proteinG),
            "碳水" to String.format(Locale.US, "%.0f g", plan.carbsG),
            "脂肪" to String.format(Locale.US, "%.0f g", plan.fatG)
        ),
        trailing = {
            OnBlockButton(
                text = "换一批",
                onClick = onRegenerate,
                iconRes = R.drawable.ic_refresh
            )
        }
    )
}

@Composable
private fun MealSectionHeader(meal: PlannedMeal) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    mealTitle(meal.type),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.onBackground
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    mealEnglish(meal.type),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }
            Text(
                String.format(Locale.US, "%.0f / %.0f kcal", meal.totalCalories, meal.targetCalories),
                style = MaterialTheme.typography.labelLarge,
                color = colors.primary,
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Hairline()
    }
}

private fun mealTitle(type: MealType): String = when (type) {
    MealType.BREAKFAST -> "早餐"
    MealType.LUNCH -> "午餐"
    MealType.DINNER -> "晚餐"
}

private fun mealEnglish(type: MealType): String = when (type) {
    MealType.BREAKFAST -> "BREAKFAST"
    MealType.LUNCH -> "LUNCH"
    MealType.DINNER -> "DINNER"
}
