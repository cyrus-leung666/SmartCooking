package com.example.smartcooking.ui.recipe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.smartcooking.ui.components.BrandBar
import com.example.smartcooking.ui.components.DropdownSelector
import com.example.smartcooking.ui.components.EnergyCard
import com.example.smartcooking.ui.components.Hairline
import com.example.smartcooking.ui.components.LabeledInput
import com.example.smartcooking.ui.components.PageTitle
import com.example.smartcooking.ui.components.PrimaryButton
import com.example.smartcooking.ui.components.SecondaryButton
import com.example.smartcooking.ui.components.uiMessage
import java.util.Locale

@Composable
fun CalorieCalculatorScreen(viewModel: CalculatorViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val colors = MaterialTheme.colorScheme

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        BrandBar(trailing = "自选搭配")
        Spacer(Modifier.height(22.dp))
        PageTitle("热量计算器", subtitle = "选食材、填重量、挑做法，算出一餐的总热量。")
        Spacer(Modifier.height(20.dp))

        state.rows.forEachIndexed { index, row ->
            key(row.id) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    String.format(Locale.US, "%02d", index + 1),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.primary
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "食材 ${index + 1}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.onSurface
                                )
                            }
                            TextButton(
                                onClick = { viewModel.onRemoveRow(row.id) },
                                enabled = state.rows.size > 1
                            ) {
                                Text(
                                    "移除",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (state.rows.size > 1) {
                                        colors.error
                                    } else {
                                        colors.onSurfaceVariant.copy(alpha = 0.45f)
                                    }
                                )
                            }
                        }
                        Hairline()
                        Spacer(Modifier.height(14.dp))
                        DropdownSelector(
                            label = "食材",
                            options = state.ingredients.map { it.ingredientId to it.name },
                            selectedId = row.ingredientId,
                            onSelect = { viewModel.onRowIngredientChange(row.id, it) }
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            LabeledInput(
                                label = "重量",
                                value = row.weightG,
                                onValueChange = { viewModel.onRowWeightChange(row.id, it) },
                                suffix = "g",
                                placeholder = "100",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                            LabeledInput(
                                label = "额外用油",
                                value = row.addedOilG,
                                onValueChange = { viewModel.onRowOilChange(row.id, it) },
                                suffix = "g",
                                placeholder = "0",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        DropdownSelector(
                            label = "烹饪方式",
                            options = state.methods.map { it.methodId to it.methodName },
                            selectedId = row.methodId,
                            onSelect = { viewModel.onRowMethodChange(row.id, it) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }

        SecondaryButton(
            text = "＋ 添加食材",
            onClick = viewModel::onAddRow,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        PrimaryButton(
            text = "计算热量",
            onClick = viewModel::calculate,
            modifier = Modifier.fillMaxWidth()
        )

        state.error?.let { error ->
            Spacer(Modifier.height(12.dp))
            Text(
                uiMessage(error),
                style = MaterialTheme.typography.bodySmall,
                color = colors.error
            )
        }

        state.result?.let { result ->
            Spacer(Modifier.height(20.dp))
            EnergyCard(
                label = "总热量",
                value = String.format(Locale.US, "%.0f", result.totalCalories),
                unit = "kcal",
                stats = listOf(
                    "蛋白质" to String.format(Locale.US, "%.0f g", result.totalProteinG),
                    "碳水" to String.format(Locale.US, "%.0f g", result.totalCarbsG),
                    "脂肪" to String.format(Locale.US, "%.0f g", result.totalFatG)
                )
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}
