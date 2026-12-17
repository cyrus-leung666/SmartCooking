package com.example.smartcooking.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.smartcooking.domain.model.RecipeSummary
import com.example.smartcooking.ui.recipe.recipeCoverImageRes
import java.util.Locale

/** Difficulty is stored in Chinese; kept as a helper so display stays consistent. */
fun difficultyLabel(difficulty: String): String = when (difficulty) {
    "简单" -> "简单"
    "中等" -> "中等"
    "困难" -> "困难"
    else -> difficulty
}

/**
 * Editorial recipe row (reference: hotel candidate rows "01 / Ji Hotel / ¥348").
 * Flat warm-white card with a hairline border, optional rank number, framed
 * thumbnail, serif dish name, quiet meta line and a green kcal figure.
 */
@Composable
fun RecipeCard(
    recipe: RecipeSummary,
    recommended: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    index: Int? = null
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (index != null) {
                Text(
                    String.format(Locale.US, "%02d", index),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.width(28.dp)
                )
            }
            RecipeThumbnail(recipe, Modifier.size(62.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    recipe.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    if (recipe.cookingTimeMinutes > 0) {
                        "${recipe.cookingTimeMinutes} 分钟 · ${difficultyLabel(recipe.difficulty)}"
                    } else {
                        difficultyLabel(recipe.difficulty)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
                if (recommended) {
                    Spacer(Modifier.height(7.dp))
                    LedgerTag("今日推荐", highlighted = true)
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    String.format(Locale.US, "%.0f", recipe.totalCalories),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "kcal",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun RecipeThumbnail(recipe: RecipeSummary, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(2.dp)
    val res = recipeCoverImageRes(recipe.recipeId)
    Box(
        modifier
            .clip(shape)
            .background(colors.surfaceVariant)
            .border(1.dp, colors.outlineVariant, shape)
    ) {
        when {
            res != null -> Image(
                painter = painterResource(res),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            recipe.coverImageUrl.isNotBlank() -> AsyncImage(
                model = recipe.coverImageUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}
