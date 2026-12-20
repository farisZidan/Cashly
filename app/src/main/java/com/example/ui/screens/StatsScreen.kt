package com.example.ui.screens

/**
 * StatsScreen.kt
 * 
 * Layar statistik keuangan. Menampilkan grafik tren dan rincian per kategori.
 */

import android.annotation.SuppressLint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.utils.CurrencyUtils
import com.example.ui.FinanceViewModel
import com.example.ui.CategorySummary
import com.example.ui.state.ChartPoint
import com.example.ui.components.CategoryBreakdownRow
import com.example.ui.components.LegendItem
import com.example.ui.theme.GreenIncome
import com.example.ui.theme.RedExpense
import java.util.*

@Composable
fun StatsScreen(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.statsUiState.collectAsState()

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            StatsTypeTabs(selectedType = uiState.statsType, onTypeSelect = { viewModel.updateStatsType(it) })
        }

        item {
            FinancialTrendCard(
                trendTitle = uiState.trendTitle,
                trendAmount = uiState.monthlyTrendAmount,
                trendPercent = uiState.trendPercentage,
                trendComparisonText = uiState.trendComparisonText,
                chartData = uiState.chartData,
                viewType = uiState.statsType
            )
        }

        item {
            CategoryBreakdownCard(breakdown = uiState.categoryBreakdown, viewType = uiState.statsType)
        }

        item {
            Text(text = "Top Categories", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
        }

        items(uiState.categoryBreakdown) { summary ->
            CategoryBreakdownRow(
                category = summary.category,
                amountString = CurrencyUtils.formatAmount(summary.amount),
                subtext = "${summary.transactionCount} transactions • ${(summary.percentage * 100).toInt()}% of total",
                iconEmoji = summary.icon
            )
        }
        
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
private fun StatsTypeTabs(selectedType: String, onTypeSelect: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)).padding(4.dp)
    ) {
        val types = listOf("EXPENSE" to "Expenses", "INCOME" to "Income")
        types.forEach { (value, label) ->
            val isSelected = selectedType == value
            Box(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSelected)
                            MaterialTheme.colorScheme.primary
                        else
                            Color.Transparent
                    )
                    .clickable { onTypeSelect(value) }.padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontWeight = FontWeight.Bold,
                    color =
                        if (isSelected)
                            Color.White
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FinancialTrendCard(
    trendTitle: String,
    trendAmount: Double,
    trendPercent: Double,
    trendComparisonText: String,
    chartData: List<ChartPoint>,
    viewType: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("financial_trend_stats_card"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = CardDefaults.outlinedCardBorder(),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = trendTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = CurrencyUtils.formatAmount(trendAmount), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val isPositive = trendPercent >= 0
                        val trendIcon = if (isPositive) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown
                        val trendColor = if (viewType == "INCOME") (if (isPositive) GreenIncome else RedExpense) else (if (isPositive) RedExpense else GreenIncome)
                        Icon(trendIcon, null, tint = trendColor, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(text = "${String.format(Locale.forLanguageTag("id-ID"), "%.1f", Math.abs(trendPercent))}% $trendComparisonText", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = trendColor)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            TrendChart(chartData = chartData, viewType = viewType)
        }
    }
}

data class ChartPointPosition(
    val point: ChartPoint,
    val x: Float,
    val y: Float
)
@SuppressLint("UnusedBoxWithConstraintsScope")
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TrendChart(
    chartData: List<ChartPoint>,
    viewType: String
) {
    var selectedPoint by remember {
        mutableStateOf<ChartPoint?>(null)
    }

    var selectedPosition by remember {
        mutableStateOf<Offset?>(null)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
    ) {
        val density = LocalDensity.current

        val widthPx = with(density) {
            maxWidth.toPx()
        }

        val heightPx = with(density) {
            maxHeight.toPx()
        }

        val activeColor =
            if (viewType == "INCOME")
                GreenIncome
            else
                MaterialTheme.colorScheme.primary

        val maxAmount =
            chartData.maxOfOrNull { it.amount }
                ?.coerceAtLeast(1.0)
                ?: 1.0

        val pointCount = chartData.size

        val pointPositions =
            remember(chartData, widthPx, heightPx) {

                chartData.mapIndexed { index, point ->

                    val x =
                        if (pointCount <= 1)
                            widthPx / 2f
                        else
                            (index.toFloat() / (pointCount - 1)) * widthPx

                    val y = heightPx - (point.amount.toFloat() / maxAmount.toFloat()) * heightPx * 0.8f - (heightPx * 0.1f)
                    ChartPointPosition(
                        point = point,
                        x = x,
                        y = y
                    )
                }
            }

        if (
            chartData.isNotEmpty() &&
            chartData.any { it.amount > 0 }
        ) {

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(pointPositions) {

                        detectTapGestures { offset ->

                            val nearest =
                                pointPositions.minByOrNull {

                                    val dx = it.x - offset.x
                                    val dy = it.y - offset.y

                                    dx * dx + dy * dy
                                }

                            nearest?.let {

                                val dx = it.x - offset.x
                                val dy = it.y - offset.y

                                val distance =
                                    kotlin.math.sqrt(
                                        dx * dx + dy * dy
                                    )

                                if (distance < 24f) {

                                    if (selectedPoint == it.point) {

                                        selectedPoint = null
                                        selectedPosition = null

                                    } else {

                                        selectedPoint = it.point
                                        selectedPosition =
                                            Offset(
                                                it.x,
                                                it.y
                                            )
                                    }
                                }
                            }
                        }
                    }
            ) {

                repeat(4) { index ->

                    val y =
                        size.height *
                                (0.2f + index * 0.2f)

                    drawLine(
                        color = Color.LightGray.copy(alpha = 0.20f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val linePath = Path()

                pointPositions.forEachIndexed { index, point ->

                    if (index == 0) {

                        linePath.moveTo(
                            point.x,
                            point.y
                        )

                    } else {

                        val prev =
                            pointPositions[index - 1]

                        linePath.cubicTo(
                            (prev.x + point.x) / 2f,
                            prev.y,
                            (prev.x + point.x) / 2f,
                            point.y,
                            point.x,
                            point.y
                        )
                    }
                }

                drawPath(
                    path = Path().apply {
                        addPath(linePath)
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    },
                    brush = Brush.verticalGradient(
                        listOf(
                            activeColor.copy(alpha = 0.25f),
                            activeColor.copy(alpha = 0f)
                        )
                    )
                )

                drawPath(
                    path = linePath,
                    color = activeColor,
                    style = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )

                pointPositions.forEach {

                    drawCircle(
                        color = activeColor,
                        radius = 4.dp.toPx(),
                        center = Offset(
                            it.x,
                            it.y
                        )
                    )
                }
            }

            selectedPoint?.let { point ->

                selectedPosition?.let { position ->

                    val tooltipWidth = 120.dp
                    val tooltipHeight = 60.dp

                    val xOffset =
                        with(density) {

                            (
                                    position.x.toDp() -
                                            tooltipWidth / 2
                                    ).coerceIn(
                                    0.dp,
                                    maxWidth - tooltipWidth
                                )
                        }

                    val yOffset =
                        with(density) {

                            (
                                    position.y.toDp() -
                                            tooltipHeight -
                                            8.dp
                                    ).coerceAtLeast(0.dp)
                        }

                    Surface(
                        modifier = Modifier
                            .offset(
                                x = xOffset,
                                y = yOffset
                            ),
                        shape = RoundedCornerShape(12.dp),
                        tonalElevation = 4.dp,
                        shadowElevation = 4.dp
                    ) {

                        Column(
                            modifier = Modifier.padding(8.dp)
                        ) {

                            Text(
                                text = point.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = CurrencyUtils.formatAmount(
                                    point.amount
                                ),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

        } else {

            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {

                drawLine(
                    color = Color.LightGray.copy(alpha = 0.5f),
                    start = Offset(
                        0f,
                        size.height * 0.8f
                    ),
                    end = Offset(
                        size.width,
                        size.height * 0.8f
                    ),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(10f, 10f)
                    )
                )
            }
        }
    }
}

@Composable
private fun CategoryBreakdownCard(breakdown: List<CategorySummary>, viewType: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = CardDefaults.outlinedCardBorder(),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "Category Breakdown", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            if (breakdown.isEmpty()) {
                Text(text = if (viewType == "EXPENSE") "No expense data" else "No income data", modifier = Modifier.padding(vertical = 32.dp))
            } else {
                DonutChart(breakdown = breakdown)
                Spacer(modifier = Modifier.height(16.dp))
                ChartLegend(breakdown = breakdown)
            }
        }
    }
}

@Composable
private fun DonutChart(
    breakdown: List<CategorySummary>
) {

    val colors =
        listOf(
            Color(0xFF0D69D5),
            Color(0xFF38BDF8),
            Color(0xFF4ADE80),
            Color(0xFFFBBF24),
            Color(0xFFF87171),
            Color(0xFFA855F7)
        )

    val total =
        breakdown.sumOf { it.amount }

    Box(
        modifier = Modifier.size(180.dp),
        contentAlignment = Alignment.Center
    ) {

        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {

            var startAngle = -90f

            breakdown.forEachIndexed { index, item ->

                val sweep =
                    item.percentage * 360f

                drawArc(
                    color = colors[index % colors.size],
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(
                        width = 28.dp.toPx()
                    )
                )

                startAngle += sweep
            }
        }

        Surface(
            modifier = Modifier.size(110.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface
        ) {

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = CurrencyUtils.formatAmountCompact(total),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ChartLegend(breakdown: List<CategorySummary>) {
    val colors = listOf(Color(0xFF0D69D5), Color(0xFF38BDF8), Color(0xFF4ADE80), Color(0xFFFBBF24), Color(0xFFF87171))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        breakdown.take(4).chunked(2).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                row.forEach { s ->
                    LegendItem(color = colors[breakdown.indexOf(s) % colors.size], label = "${s.category} (${(s.percentage * 100).toInt()}%)")
                }
            }
        }
    }
}
