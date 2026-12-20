package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

/**
 * Bar chart mini sebagai elemen dekoratif.
 */
@Composable
fun MiniBarChart(
    modifier: Modifier = Modifier
) {
    val heights = listOf(0.4f, 0.6f, 0.5f, 0.8f, 1.0f)
    Row(
        modifier = modifier
            .width(80.dp)
            .height(40.dp)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        val activeBlue = MaterialTheme.colorScheme.primary
        val disabledBlue = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
        heights.forEachIndexed { index, weight ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(weight)
                    .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                    .background(if (index == heights.lastIndex) activeBlue else disabledBlue)
            )
        }
    }
}
