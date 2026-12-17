package com.example.smartcooking.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartcooking.ui.theme.LedgerType
import com.example.smartcooking.ui.theme.LocalEnergySurface
import com.example.smartcooking.ui.theme.OnForestBlock

/**
 * Deep-green "figure block" — the signature statement of the Kitchen Ledger
 * language (reference: STAY's 总建议 block). Carries the key number of a
 * screen: BMI, daily calorie target, total calories or the day's meal plan.
 */
@Composable
fun EnergyCard(
    label: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier,
    chip: String? = null,
    stats: List<Pair<String, String>> = emptyList(),
    trailing: (@Composable () -> Unit)? = null
) {
    Surface(
        color = LocalEnergySurface.current,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 18.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    label,
                    style = LedgerType.Caption,
                    color = OnForestBlock.copy(alpha = 0.72f),
                    modifier = Modifier.weight(1f)
                )
                if (trailing != null) trailing()
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    value,
                    style = LedgerType.Figure,
                    color = OnForestBlock
                )
                Text(
                    unit,
                    style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 0.5.sp),
                    color = OnForestBlock.copy(alpha = 0.82f),
                    modifier = Modifier.padding(start = 8.dp, bottom = 9.dp)
                )
            }
            if (chip != null) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = Color.Transparent,
                    shape = RoundedCornerShape(2.dp),
                    border = BorderStroke(1.dp, OnForestBlock.copy(alpha = 0.42f))
                ) {
                    Text(
                        chip,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.4.sp),
                        color = OnForestBlock,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            if (stats.isNotEmpty()) {
                HorizontalDivider(
                    color = OnForestBlock.copy(alpha = 0.22f),
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 14.dp)
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    stats.forEach { (key, statValue) ->
                        Column {
                            Text(
                                key,
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                                color = OnForestBlock.copy(alpha = 0.68f)
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                statValue,
                                style = MaterialTheme.typography.titleMedium,
                                color = OnForestBlock
                            )
                        }
                    }
                }
            }
        }
    }
}
