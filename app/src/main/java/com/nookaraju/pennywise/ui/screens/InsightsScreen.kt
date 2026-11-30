
package com.nookaraju.pennywise.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nookaraju.pennywise.ui.theme.*

private data class MonthlySpending(
    val month: String,
    val amount: Float
)

private data class CategorySpending(
    val category: String,
    val amount: Float,
    val color: Color
)

@Composable
fun InsightsScreen() {

    // Sample data for Sprint 2
    val monthlySpending = listOf(
        MonthlySpending("Jun", 450f),
        MonthlySpending("Jul", 620f),
        MonthlySpending("Aug", 540f),
        MonthlySpending("Sep", 820f),
        MonthlySpending("Oct", 680f),
        MonthlySpending("Nov", 750f)
    )

    val categories = listOf(
        CategorySpending("Housing", 650f, Teal),
        CategorySpending("Shopping", 45f, Amber),
        CategorySpending("Food", 30f, SecondaryText),
        CategorySpending("Travel", 25f, ExpenseRed)
    )

    val totalExpenses = categories.sumOf {
        it.amount.toDouble()
    }.toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // Screen heading
        Column {
            Text(
                text = "Insights",
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = "Understand your spending habits",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Monthly spending summary
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Navy
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Total Monthly Spending",
                    color = Color(0xFFCBD5E1)
                )

                Text(
                    text = "£750.00",
                    color = Color.White,
                    style = MaterialTheme.typography.displayLarge
                )

                Text(
                    text = "Within your monthly budget",
                    color = Color(0xFF86EFAC),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // Monthly spending bar chart
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Text(
                    text = "Spending Overview",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Last 6 months",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )

                val maxAmount = monthlySpending.maxOf {
                    it.amount
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {

                    monthlySpending.forEachIndexed { index, item ->

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Text(
                                text = "£${item.amount.toInt()}",
                                style = MaterialTheme.typography.labelSmall
                            )

                            Spacer(Modifier.height(8.dp))

                            Box(
                                modifier = Modifier
                                    .width(26.dp)
                                    .height(
                                        (item.amount / maxAmount * 145).dp
                                    )
                                    .background(
                                        color = if (
                                            index == monthlySpending.lastIndex
                                        ) {
                                            Teal
                                        } else {
                                            Teal.copy(alpha = 0.35f)
                                        },
                                        shape = RoundedCornerShape(
                                            topStart = 8.dp,
                                            topEnd = 8.dp
                                        )
                                    )
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = item.month,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Category spending chart
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                Text(
                    text = "Spending by Category",
                    style = MaterialTheme.typography.titleLarge
                )

                // Donut chart
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Canvas(
                        modifier = Modifier.size(180.dp)
                    ) {

                        val strokeWidth = 24.dp.toPx()

                        var startAngle = -90f

                        categories.forEach { item ->

                            val sweepAngle =
                                item.amount / totalExpenses * 360f

                            drawArc(
                                color = item.color,
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = false,
                                topLeft = Offset(
                                    strokeWidth / 2,
                                    strokeWidth / 2
                                ),
                                size = Size(
                                    size.width - strokeWidth,
                                    size.height - strokeWidth
                                ),
                                style = Stroke(
                                    width = strokeWidth
                                )
                            )

                            startAngle += sweepAngle
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "£${totalExpenses.toInt()}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Total expenses",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Category breakdown
                categories.forEach { item ->

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(
                                    color = item.color,
                                    shape = CircleShape
                                )
                        )

                        Spacer(Modifier.width(12.dp))

                        Text(
                            text = item.category,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Text(
                            text = "£${item.amount.toInt()}.00",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Spending insight
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Teal.copy(alpha = 0.12f)
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = "Spending Insight",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Housing is your highest spending category. " +
                            "You have used 75% of your monthly budget.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
