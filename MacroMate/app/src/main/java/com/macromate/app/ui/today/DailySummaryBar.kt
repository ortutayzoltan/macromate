package com.macromate.app.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.macromate.app.domain.model.DailySummary
import com.macromate.app.ui.theme.AccentBlue
import com.macromate.app.ui.theme.CarbsColor
import com.macromate.app.ui.theme.FatColor
import com.macromate.app.ui.theme.KcalColor
import com.macromate.app.ui.theme.ProteinColor
import com.macromate.app.ui.theme.TextOnDark
import com.macromate.app.ui.theme.ToolbarDark

@Composable
fun DailySummaryBar(
    summary: DailySummary,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(ToolbarDark)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        MacroItem(
            label = "kcal",
            value = summary.totalKcal.toInt(),
            target = summary.target.kcal.toInt(),
            color = KcalColor
        )
        MacroItem(
            label = "P",
            value = summary.totalProtein.toInt(),
            suffix = "g",
            color = ProteinColor
        )
        MacroItem(
            label = "C",
            value = summary.totalCarbs.toInt(),
            suffix = "g",
            color = CarbsColor
        )
        MacroItem(
            label = "F",
            value = summary.totalFat.toInt(),
            suffix = "g",
            color = FatColor
        )
    }
}

@Composable
private fun MacroItem(
    label: String,
    value: Int,
    target: Int? = null,
    suffix: String = "",
    color: androidx.compose.ui.graphics.Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        if (target != null) {
            Text(
                text = "$value / $target",
                color = TextOnDark,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        } else {
            Text(
                text = "$value$suffix",
                color = TextOnDark,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}