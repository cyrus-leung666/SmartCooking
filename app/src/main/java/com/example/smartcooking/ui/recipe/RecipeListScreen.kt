package com.example.smartcooking.ui.recipe

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.smartcooking.R
import com.example.smartcooking.ui.components.BrandBar
import com.example.smartcooking.ui.components.EmptyState
import com.example.smartcooking.ui.components.NoticeLine
import com.example.smartcooking.ui.components.PageTitle
import com.example.smartcooking.ui.components.RecipeCard
import com.example.smartcooking.ui.components.SectionHeading
import com.example.smartcooking.ui.components.TagChip
import com.example.smartcooking.ui.components.uiMessage
import com.example.smartcooking.ui.theme.LedgerType

// 难度 chips: 值保持中文存储值，仅展示文案
private val DIFFICULTY_OPTIONS = listOf(
    "" to "全部",
    "简单" to "简单",
    "中等" to "中等",
    "困难" to "困难"
)

private val TIME_OPTIONS = listOf(
    0 to "不限",
    15 to "≤15 分钟",
    30 to "≤30 分钟",
    60 to "≤60 分钟",
    120 to "≤2 小时"
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun RecipeListScreen(
    onRecipeClick: (String) -> Unit,
    viewModel: RecipeListViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val colors = MaterialTheme.colorScheme
    val error = state.error
    val hasActiveFilter = state.query.isNotBlank() || state.difficulty.isNotEmpty() || state.maxTimeMinutes != 0
    val clearFilters: (() -> Unit)? = if (hasActiveFilter) {
        {
            viewModel.onQueryChange("")
            viewModel.onDifficultyChange("")
            viewModel.onMaxTimeChange(0)
        }
    } else {
        null
    }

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
                    BrandBar(trailing = "${state.recipes.size} 道")
                    Spacer(Modifier.height(22.dp))
                    PageTitle("菜谱库", subtitle = "按菜名或食材查找，挑一道今天想吃的。")
                    Spacer(Modifier.height(18.dp))
                }
            }
            item {
                Column(Modifier.fillMaxWidth()) {
                    SearchField(
                        value = state.query,
                        onValueChange = viewModel::onQueryChange
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }
            item {
                Column(Modifier.fillMaxWidth()) {
                    SectionHeading("难度")
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DIFFICULTY_OPTIONS.forEach { (value, label) ->
                            TagChip(
                                text = label,
                                selected = state.difficulty == value,
                                onClick = { viewModel.onDifficultyChange(value) }
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    SectionHeading("烹饪时长")
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TIME_OPTIONS.forEach { (value, label) ->
                            TagChip(
                                text = label,
                                selected = state.maxTimeMinutes == value,
                                onClick = { viewModel.onMaxTimeChange(value) }
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }

            if (error != null) {
                item {
                    Column(Modifier.fillMaxWidth()) {
                        NoticeLine(uiMessage(error))
                        Spacer(Modifier.height(14.dp))
                    }
                }
            }

            if (state.recommended.isNotEmpty()) {
                item {
                    Column(Modifier.fillMaxWidth()) {
                        SectionHeading(
                            "今日推荐",
                            note = if (state.aiEnabled) "powered by your AI model" else "based on your profile"
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                }
                itemsIndexed(
                    items = state.recommended,
                    key = { _, recipe -> "rec_${recipe.recipeId}" }
                ) { index, recipe ->
                    RecipeCard(
                        recipe = recipe,
                        recommended = true,
                        index = index + 1,
                        onClick = { onRecipeClick(recipe.recipeId) },
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
                item {
                    Spacer(Modifier.height(16.dp))
                }
            }

            item {
                Column(Modifier.fillMaxWidth()) {
                    SectionHeading("全部菜谱", note = "共 ${state.recipes.size} 道")
                    Spacer(Modifier.height(10.dp))
                }
            }

            if (state.loading) {
                item {
                    Box(
                        Modifier.fillMaxWidth().padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = colors.primary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            } else if (state.recipes.isEmpty()) {
                item {
                    EmptyState(
                        title = "没有找到合适的菜谱",
                        body = "换个关键词，或者放宽难度和时长筛选再试试。",
                        primaryLabel = if (clearFilters != null) "清除筛选" else null,
                        onPrimary = clearFilters
                    )
                }
            } else {
                itemsIndexed(
                    items = state.recipes,
                    key = { _, recipe -> recipe.recipeId }
                ) { index, recipe ->
                    RecipeCard(
                        recipe = recipe,
                        index = index + 1,
                        onClick = { onRecipeClick(recipe.recipeId) },
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    value: String,
    onValueChange: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(2.dp)
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Row(
        Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(colors.surface, shape)
            .border(1.dp, if (focused) colors.primary else colors.outlineVariant, shape)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_search),
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(
                    "搜索菜名或食材",
                    style = LedgerType.Input.copy(fontSize = 15.sp),
                    color = colors.onSurfaceVariant.copy(alpha = 0.55f)
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = LedgerType.Input.copy(fontSize = 15.sp, color = colors.onSurface),
                cursorBrush = SolidColor(colors.primary),
                interactionSource = interaction
            )
        }
        if (value.isNotEmpty()) {
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier
                    .size(32.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onValueChange("") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = "清除搜索",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
