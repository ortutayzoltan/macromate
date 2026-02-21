package com.macromate.app.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.macromate.app.domain.model.DailySummary
import com.macromate.app.ui.theme.AccentBlue
import com.macromate.app.ui.theme.NegativeRed
import com.macromate.app.ui.theme.PositiveGreen
import com.macromate.app.ui.theme.TextPrimary
import com.macromate.app.ui.theme.TextSecondary
import java.time.LocalDate

@Composable
fun CalendarDayCell(
    date: LocalDate,
    isCurrentMonth: Boolean,
    isToday: Boolean,
    summary: DailySummary?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasEntries = summary != null
    val targetsMet = summary?.targetsMet ?: false
    
    val textColor = when {
        isToday -> AccentBlue
        !isCurrentMonth -> TextSecondary.copy(alpha = 0.4f)
        else -> TextPrimary
    }
    
    val backgroundColor = when {
        isToday -> AccentBlue.copy(alpha = 0.15f)
        else -> Color.Transparent
    }
    
    Column(
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable(enabled = isCurrentMonth, onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            fontSize = 14.sp,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
            color = textColor
        )
        
        if (hasEntries) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (targetsMet) PositiveGreen else NegativeRed)
            )
        }
    }
}