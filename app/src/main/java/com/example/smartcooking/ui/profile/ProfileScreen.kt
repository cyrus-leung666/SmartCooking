package com.example.smartcooking.ui.profile

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.smartcooking.domain.model.Gender
import com.example.smartcooking.ui.components.BrandBar
import com.example.smartcooking.ui.components.EnergyCard
import com.example.smartcooking.ui.components.FieldLabel
import com.example.smartcooking.ui.components.Hairline
import com.example.smartcooking.ui.components.LedgerInputRow
import com.example.smartcooking.ui.components.PageTitle
import com.example.smartcooking.ui.components.PrimaryButton
import com.example.smartcooking.ui.components.SecondaryButton
import com.example.smartcooking.ui.components.SectionHeading
import com.example.smartcooking.ui.components.SegmentedToggle
import com.example.smartcooking.ui.components.TagChip
import com.example.smartcooking.ui.components.uiMessage
import java.util.Locale

private val ACTIVITY_LEVELS = listOf(
    1.2 to "久坐少动",
    1.375 to "轻度活动",
    1.55 to "中度活动",
    1.725 to "高强度"
)

private fun categoryLabel(category: String): String = when (category) {
    "Overweight" -> "超重 · 建议减脂"
    "Underweight" -> "偏瘦 · 建议增重"
    else -> "正常 · 保持"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    onOpenAiSettings: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val colors = MaterialTheme.colorScheme

    LaunchedEffect(state.saved) {
        if (state.saved) {
            snackbarHostState.showSnackbar("档案已保存")
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            BrandBar()
            Spacer(Modifier.height(22.dp))
            PageTitle(
                title = "身体档案",
                subtitle = "填好身体数据，算出今天该吃多少。"
            )
            Spacer(Modifier.height(14.dp))
            SecondaryButton(
                text = "AI Model Settings",
                onClick = onOpenAiSettings,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(20.dp))

            state.result?.let { result ->
                EnergyCard(
                    label = "身体质量指数 · BMI",
                    value = String.format(Locale.US, "%.1f", result.bmi),
                    unit = "BMI",
                    chip = categoryLabel(result.category),
                    stats = listOf(
                        "每日目标" to String.format(Locale.US, "%,.0f kcal", result.targetCalories),
                        "基础代谢" to String.format(Locale.US, "%,.0f", result.bmr),
                        "每日消耗" to String.format(Locale.US, "%,.0f", result.tdee)
                    )
                )
                Spacer(Modifier.height(24.dp))
            }

            SectionHeading("基本信息")
            Spacer(Modifier.height(12.dp))
            FieldLabel("性别")
            Spacer(Modifier.height(6.dp))
            SegmentedToggle(
                options = listOf("男", "女"),
                selectedIndex = if (state.gender == Gender.MALE) 0 else 1,
                onSelect = { index ->
                    viewModel.onGenderChange(if (index == 0) Gender.MALE else Gender.FEMALE)
                }
            )
            Spacer(Modifier.height(14.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = colors.surface,
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Column(Modifier.padding(horizontal = 14.dp)) {
                    LedgerInputRow(
                        label = "年龄",
                        value = state.age,
                        onValueChange = viewModel::onAgeChange,
                        suffix = "岁",
                        placeholder = "如 25",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Hairline()
                    LedgerInputRow(
                        label = "身高",
                        value = state.heightCm,
                        onValueChange = viewModel::onHeightChange,
                        suffix = "cm",
                        placeholder = "如 170",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    Hairline()
                    LedgerInputRow(
                        label = "体重",
                        value = state.weightKg,
                        onValueChange = viewModel::onWeightChange,
                        suffix = "kg",
                        placeholder = "如 60",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            SectionHeading("日常活动量", note = "决定每日热量消耗")
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ACTIVITY_LEVELS.forEach { (level, label) ->
                    TagChip(
                        text = label,
                        selected = state.activityLevel == level,
                        onClick = { viewModel.onActivityChange(level) }
                    )
                }
            }

            state.error?.let { error ->
                Spacer(Modifier.height(14.dp))
                Text(
                    uiMessage(error),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error
                )
            }

            Spacer(Modifier.height(22.dp))
            PrimaryButton(
                text = "计算每日热量目标",
                onClick = viewModel::calculate,
                modifier = Modifier.fillMaxWidth()
            )

            state.result?.let { result ->
                Spacer(Modifier.height(12.dp))
                SecondaryButton(
                    text = "保存档案",
                    onClick = viewModel::save,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(24.dp))
                SectionHeading(
                    text = "三大营养素",
                    note = "碳水 · 蛋白质 · 脂肪 = ${result.nutrition.ratioLabel}"
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                        MacroRow(
                            label = "碳水化合物",
                            value = String.format(Locale.US, "%.0f g", result.nutrition.carbsG)
                        )
                        Hairline(color = colors.outlineVariant.copy(alpha = 0.7f))
                        MacroRow(
                            label = "蛋白质",
                            value = String.format(Locale.US, "%.0f g", result.nutrition.proteinG)
                        )
                        Hairline(color = colors.outlineVariant.copy(alpha = 0.7f))
                        MacroRow(
                            label = "脂肪",
                            value = String.format(Locale.US, "%.0f g", result.nutrition.fatG)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = colors.primaryContainer,
                    border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.28f))
                ) {
                    Text(
                        uiMessage(result.nutrition.dietaryAdvice),
                        Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onPrimaryContainer
                    )
                }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun MacroRow(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
    }
}
