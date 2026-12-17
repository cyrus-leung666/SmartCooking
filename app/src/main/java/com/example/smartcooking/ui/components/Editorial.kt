package com.example.smartcooking.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartcooking.ui.theme.LedgerType
import com.example.smartcooking.ui.theme.OnForestBlock

// ---------------------------------------------------------------------------
// "餐桌手账" (Kitchen Ledger) editorial building blocks shared by every screen.
// Reference: the STAY / hotel-go direction — paper ground, forest-green ink,
// hairline rules, square-cornered forms and serif mastheads.
// ---------------------------------------------------------------------------

private val Corner = RoundedCornerShape(2.dp)

/**
 * Masthead used at the top of every page: green "食" seal + serif wordmark +
 * strapline, closed by a double rule. [trailing] renders a small outlined
 * status tag on the right (reference: "信息完整").
 */
@Composable
fun BrandBar(
    modifier: Modifier = Modifier,
    trailing: String? = null
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(30.dp)
                    .background(colors.primary, Corner),
                contentAlignment = Alignment.Center
            ) {
                Text("食", style = LedgerType.Seal, color = colors.onPrimary)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "SMART COOKING",
                    style = LedgerType.Wordmark,
                    color = colors.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "每日饮食手账",
                    style = LedgerType.WordmarkSub,
                    color = colors.onSurfaceVariant
                )
            }
            if (trailing != null) {
                Spacer(Modifier.width(6.dp))
                Surface(
                    color = Color.Transparent,
                    shape = Corner,
                    border = BorderStroke(1.dp, colors.primary)
                ) {
                    Text(
                        trailing,
                        Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.3.sp),
                        color = colors.primary,
                        maxLines = 1
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(1.5.dp).background(colors.onBackground))
        Spacer(Modifier.height(2.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.onBackground.copy(alpha = 0.45f))
        )
    }
}

/** Large serif page title with an optional deck line beneath it. */
@Composable
fun PageTitle(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier) {
        Text(
            title,
            style = MaterialTheme.typography.headlineLarge,
            color = colors.onBackground
        )
        if (subtitle != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
        }
    }
}

/** Section heading: small forest square bullet + title + optional right note. */
@Composable
fun SectionHeading(
    text: String,
    modifier: Modifier = Modifier,
    note: String? = null
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(7.dp).background(colors.primary))
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.titleSmall,
            color = colors.onBackground,
            modifier = Modifier.weight(1f)
        )
        if (note != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                note,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}

/** 1dp hairline divider. */
@Composable
fun Hairline(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.outlineVariant
) {
    Box(modifier.fillMaxWidth().height(1.dp).background(color))
}

/** Small bordered square tag (reference: 安静 / 含早 / 信息完整). */
@Composable
fun LedgerTag(
    text: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = Corner,
        color = if (highlighted) colors.primaryContainer else Color.Transparent,
        border = BorderStroke(1.dp, if (highlighted) colors.primary else colors.outlineVariant)
    ) {
        Text(
            text,
            Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.4.sp),
            color = if (highlighted) colors.onPrimaryContainer else colors.onSurface
        )
    }
}

/** Selectable rectangular tag (reference: 最在意 chips). */
@Composable
fun TagChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = Corner,
        color = if (selected) colors.primaryContainer else colors.surface,
        contentColor = if (selected) colors.onPrimaryContainer else colors.onSurface,
        border = BorderStroke(1.dp, if (selected) colors.primary else colors.outlineVariant)
    ) {
        Text(
            text,
            Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                letterSpacing = 0.3.sp
            )
        )
    }
}

/** Joined rectangular segmented control (reference: 上海 | 广州 | 深圳). */
@Composable
fun SegmentedToggle(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val dividerColor = colors.outlineVariant
    Row(
        modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(Corner)
            .border(1.dp, colors.outlineVariant, Corner)
            .background(colors.surface)
            .drawBehind {
                if (options.size > 1) {
                    val cellWidth = size.width / options.size
                    for (i in 1 until options.size) {
                        if (i != selectedIndex && i - 1 != selectedIndex) {
                            val x = cellWidth * i
                            drawLine(
                                color = dividerColor,
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                    }
                }
            }
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(if (selected) colors.primary else Color.Transparent)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Tab
                    ) { onSelect(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 0.8.sp),
                    color = if (selected) colors.onPrimary else colors.onSurface,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                )
            }
        }
    }
}

/** Small field label that sits above an input box. */
@Composable
fun FieldLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier,
        style = LedgerType.FieldLabel,
        color = MaterialTheme.colorScheme.onSurface
    )
}

/** Label above a bordered input box (reference: 入住 / 退房 / 每晚预算). */
@Composable
fun LabeledInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    suffix: String? = null,
    placeholder: String = "",
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Column(modifier) {
        FieldLabel(label)
        Spacer(Modifier.height(6.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(colors.surface, Corner)
                .border(1.dp, if (focused) colors.primary else colors.outlineVariant, Corner)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(
                        placeholder,
                        style = LedgerType.Input,
                        color = colors.onSurfaceVariant.copy(alpha = 0.55f)
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = LedgerType.Input.copy(color = colors.onSurface),
                    cursorBrush = SolidColor(colors.primary),
                    keyboardOptions = keyboardOptions,
                    interactionSource = interaction
                )
            }
            if (suffix != null) {
                Spacer(Modifier.width(8.dp))
                Text(
                    suffix,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

/** Ledger row used inside the profile panel: label left, typed value right. */
@Composable
fun LedgerInputRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    suffix: String? = null,
    placeholder: String = "",
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Row(
        modifier.fillMaxWidth().height(54.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            Modifier.width(64.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant
        )
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(
                    placeholder,
                    style = LedgerType.Input,
                    color = colors.onSurfaceVariant.copy(alpha = 0.55f)
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = LedgerType.Input.copy(color = colors.onSurface),
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = keyboardOptions,
                interactionSource = interaction
            )
        }
        if (suffix != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                suffix,
                style = MaterialTheme.typography.labelMedium,
                color = if (focused) colors.primary else colors.onSurfaceVariant
            )
        }
    }
}

/** Flat forest-green primary action (reference: 生成决策卡). */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        enabled = enabled,
        shape = Corner,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
            disabledContainerColor = colors.surfaceVariant,
            disabledContentColor = colors.onSurfaceVariant
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.sp))
    }
}

/** Outlined companion action. */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        enabled = enabled,
        shape = Corner,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = colors.primary,
            disabledContentColor = colors.onSurfaceVariant
        ),
        border = BorderStroke(1.dp, if (enabled) colors.primary else colors.outlineVariant),
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.sp))
    }
}

/** Small outlined button that sits on the deep-green figure block. */
@Composable
fun OnBlockButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(34.dp),
        shape = Corner,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = OnForestBlock),
        border = BorderStroke(1.dp, OnForestBlock.copy(alpha = 0.55f)),
        contentPadding = PaddingValues(horizontal = 12.dp)
    ) {
        if (iconRes != null) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = OnForestBlock,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(text, style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.6.sp))
    }
}

/** Inline tinted notice line (errors or gentle hints). */
@Composable
fun NoticeLine(
    text: String,
    modifier: Modifier = Modifier,
    isError: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = Corner,
        color = if (isError) colors.errorContainer else colors.primaryContainer,
        border = BorderStroke(
            1.dp,
            (if (isError) colors.error else colors.primary).copy(alpha = 0.4f)
        )
    ) {
        Text(
            text,
            Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            style = MaterialTheme.typography.bodySmall,
            color = if (isError) colors.onErrorContainer else colors.onPrimaryContainer
        )
    }
}

/** Editorial empty state: green rule, serif title, deck line and one action. */
@Composable
fun EmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    primaryLabel: String? = null,
    onPrimary: (() -> Unit)? = null,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.width(28.dp).height(2.dp).background(colors.primary))
        Spacer(Modifier.height(18.dp))
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall,
            color = colors.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            body,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (primaryLabel != null && onPrimary != null) {
            Spacer(Modifier.height(22.dp))
            PrimaryButton(
                text = primaryLabel,
                onClick = onPrimary,
                modifier = Modifier.width(220.dp)
            )
        }
        if (secondaryLabel != null && onSecondary != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                secondaryLabel,
                style = MaterialTheme.typography.labelLarge,
                color = colors.primary,
                modifier = Modifier
                    .clickable { onSecondary() }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
    }
}

/**
 * Presentation-only translation of the fixed English messages emitted by the
 * domain / ViewModel layer, so the visible copy stays consistent in Chinese.
 */
fun uiMessage(raw: String): String = when (raw) {
    "Please enter valid age, height and weight" -> "请填写有效的年龄、身高和体重"
    "Failed to save, please try again later" -> "保存失败，请稍后再试"
    "Failed to load data, please try again later" -> "数据加载失败，请稍后再试"
    "Please complete the ingredient, weight and cooking method for every row" -> "请完整填写每一行的食材、重量与烹饪方式"
    "Failed to load, please try again later" -> "加载失败，请稍后再试"
    "Unable to generate a meal plan. Please check your profile and try again." -> "暂时无法生成三餐计划，请检查身体档案后重试"
    "Failed to generate a meal plan, please try again later." -> "三餐计划生成失败，请稍后再试"
    "Recipe not found" -> "没有找到这道菜谱"
    "Control calorie intake and add aerobic exercise 3-5 times per week to gradually lose fat." -> "控制热量摄入，每周搭配 3–5 次有氧运动，循序渐进减脂。"
    "Increase calorie intake moderately and combine with strength training for healthy weight gain." -> "适度增加热量摄入，结合力量训练，健康增重。"
    "Maintain your current weight; moderate-intensity resistance training is recommended." -> "保持当前体重，建议搭配中等强度抗阻训练。"
    else -> raw
}
