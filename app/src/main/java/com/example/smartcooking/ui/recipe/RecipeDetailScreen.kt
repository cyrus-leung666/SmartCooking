package com.example.smartcooking.ui.recipe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.smartcooking.R
import com.example.smartcooking.domain.model.RecipeDetail
import com.example.smartcooking.domain.usecase.RecipeDetailWithCalories
import com.example.smartcooking.ui.components.EnergyCard
import com.example.smartcooking.ui.components.Hairline
import com.example.smartcooking.ui.components.LedgerTag
import com.example.smartcooking.ui.components.NoticeLine
import com.example.smartcooking.ui.components.SectionHeading
import com.example.smartcooking.ui.components.difficultyLabel
import com.example.smartcooking.ui.components.uiMessage
import com.example.smartcooking.ui.theme.LedgerType
import java.util.Locale

@Composable
fun RecipeDetailScreen(
    recipeId: String,
    onBack: () -> Unit,
    viewModel: RecipeDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val detail = state.detail
    val error = state.error
    val colors = MaterialTheme.colorScheme

    LaunchedEffect(recipeId) { viewModel.load(recipeId) }

    Scaffold(containerColor = colors.background) { innerPadding ->
        when {
            state.loading -> Box(
                Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = colors.primary,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(28.dp)
                )
            }

            error != null -> Column(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BackButton(onBack)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "菜谱详情",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(28.dp))
                NoticeLine(uiMessage(error))
            }

            detail != null -> DetailContent(detail, onBack, Modifier.padding(innerPadding))

            else -> Box(Modifier.fillMaxSize().padding(innerPadding))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailContent(
    detail: RecipeDetailWithCalories,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val d = detail.detail
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp, bottom = 34.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BackButton(onBack)
            Spacer(Modifier.width(12.dp))
            Text(
                "菜谱详情",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(16.dp))

        CoverImage(d)

        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(7.dp).background(colors.primary))
            Spacer(Modifier.width(8.dp))
            Text(
                "家常菜谱 · RECIPE",
                style = LedgerType.Caption,
                color = colors.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            d.title,
            style = MaterialTheme.typography.headlineLarge,
            color = colors.onBackground
        )
        Spacer(Modifier.height(12.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LedgerTag(if (d.cookingTimeMinutes > 0) "${d.cookingTimeMinutes} 分钟" else "即食")
            LedgerTag(difficultyLabel(d.difficulty))
            LedgerTag(
                text = String.format(Locale.US, "%.0f kcal", detail.calories.totalCalories),
                highlighted = true
            )
        }
        if (d.description.isNotBlank()) {
            Spacer(Modifier.height(14.dp))
            Text(
                d.description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(20.dp))
        EnergyCard(
            label = "总热量",
            value = String.format(Locale.US, "%.0f", detail.calories.totalCalories),
            unit = "kcal",
            stats = listOf(
                "蛋白质" to String.format(Locale.US, "%.0f g", detail.calories.totalProteinG),
                "碳水" to String.format(Locale.US, "%.0f g", detail.calories.totalCarbsG),
                "脂肪" to String.format(Locale.US, "%.0f g", detail.calories.totalFatG)
            )
        )

        Spacer(Modifier.height(26.dp))
        SectionHeading("食材", note = "${d.items.size} 种")
        Spacer(Modifier.height(10.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = colors.surface,
            border = BorderStroke(1.dp, colors.outlineVariant)
        ) {
            Column(Modifier.padding(horizontal = 14.dp)) {
                d.items.forEachIndexed { index, item ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                item.name,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = colors.onSurface
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                buildString {
                                    append(String.format(Locale.US, "%.0f g · %s", item.weightG, item.methodName))
                                    if (item.addedOilG > 0) {
                                        append(String.format(Locale.US, " · 另加 %.0f g 油", item.addedOilG))
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            String.format(Locale.US, "%.0f kcal", item.caloriesPer100g * item.weightG / 100.0),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primary
                        )
                    }
                    if (index < d.items.lastIndex) Hairline()
                }
            }
        }

        Spacer(Modifier.height(26.dp))
        SectionHeading("做法", note = "${d.instructions.size} 步")
        Spacer(Modifier.height(6.dp))
        d.instructions.forEachIndexed { index, step ->
            Row(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
                Text(
                    String.format(Locale.US, "%02d", index + 1),
                    style = LedgerType.IndexNumber.copy(fontSize = 19.sp),
                    color = colors.primary,
                    modifier = Modifier.width(38.dp)
                )
                Text(
                    step,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 15.sp,
                        lineHeight = 24.sp
                    ),
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
            if (index < d.instructions.lastIndex) Hairline()
        }
    }
}

@Composable
private fun BackButton(onBack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onBack,
        shape = RoundedCornerShape(2.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.onBackground.copy(alpha = 0.75f)),
        modifier = Modifier.size(40.dp)
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_left),
                contentDescription = "返回",
                tint = colors.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun CoverImage(d: RecipeDetail) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.large
    val res = recipeCoverImageRes(d.recipeId)
    Box(
        Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(shape)
            .background(colors.surfaceVariant)
            .border(1.dp, colors.outlineVariant, shape)
    ) {
        when {
            res != null -> Image(
                painter = painterResource(res),
                contentDescription = d.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            d.coverImageUrl.isNotBlank() -> AsyncImage(
                model = d.coverImageUrl,
                contentDescription = d.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}
