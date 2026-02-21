package com.macromate.app.ui.dictionary

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.macromate.app.domain.model.FoodItem
import com.macromate.app.ui.theme.DairyCategoryColor
import com.macromate.app.ui.theme.GrainsCategoryColor
import com.macromate.app.ui.theme.OtherCategoryColor
import com.macromate.app.ui.theme.ProteinCategoryColor
import com.macromate.app.ui.theme.SnacksCategoryColor
import com.macromate.app.ui.theme.TextPrimary
import com.macromate.app.ui.theme.TextSecondary

@Composable
fun FoodItemCard(
    food: FoodItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = food.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                
                CategoryTag(category = food.category)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "per 100g: ${food.kcalPer100g.toInt()} kcal | P: ${food.proteinPer100g.toInt()}g | C: ${food.carbsPer100g.toInt()}g | F: ${food.fatPer100g.toInt()}g",
                fontSize = 12.sp,
                color = TextSecondary
            )
            
            food.notes?.let { notes ->
                if (notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = notes,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryTag(category: String) {
    val backgroundColor = when (category.lowercase()) {
        "protein" -> ProteinCategoryColor
        "dairy" -> DairyCategoryColor
        "grains" -> GrainsCategoryColor
        "snacks" -> SnacksCategoryColor
        else -> OtherCategoryColor
    }
    
    Box(
        modifier = Modifier
            .background(backgroundColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = category,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
    }
}