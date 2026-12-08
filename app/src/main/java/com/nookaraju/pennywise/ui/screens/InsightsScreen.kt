package com.nookaraju.pennywise.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.nookaraju.pennywise.ui.theme.*
import com.nookaraju.pennywise.ui.viewmodel.PennyWiseViewModel
import com.nookaraju.pennywise.ui.viewmodel.PennyWiseUiState
import com.nookaraju.pennywise.ui.preview.PennyWisePreviews
import com.nookaraju.pennywise.ui.preview.PennyWisePreviewData
import androidx.compose.ui.tooling.preview.Preview
import java.math.BigDecimal
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class MonthlySpending(
    val month: String,
    val amountInPence: Long
)

private data class CategorySpending(
    val category: String,
    val amountInPence: Long,
    val color: Color
)

@Composable
fun InsightsScreen(
    pennyWiseViewModel: PennyWiseViewModel
) {

    // Observe live financial data
    val uiState by pennyWiseViewModel.uiState
        .collectAsStateWithLifecycle()

    InsightsScreenContent(
        uiState = uiState
    )
}

@Composable
internal fun InsightsScreenContent(
    uiState: PennyWiseUiState
) {

    val isDataAvailable =
        !uiState.isLoading && !uiState.hasLoadError

    // Current month boundaries
    val monthStart = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    val currentMonthStart = monthStart.timeInMillis

    val nextMonthStart = (
        monthStart.clone() as Calendar
    ).apply {
        add(Calendar.MONTH, 1)
    }.timeInMillis

    val currentMonthLabel = SimpleDateFormat(
        "MMMM yyyy",
        Locale.UK
    ).format(monthStart.time)

    // Retrieve expense transactions only
    val expenses = remember(uiState.transactions) {

        uiState.transactions.filter {
            it.type == "Expense"
        }
    }

    // Filter current month expenses
    val currentMonthExpenses = remember(
        expenses,
        currentMonthStart,
        nextMonthStart
    ) {

        expenses.filter { transaction ->

            transaction.date >= currentMonthStart &&
                    transaction.date < nextMonthStart
        }
    }

    // Calculate spending for the last six months
    val monthlySpending = remember(
        expenses,
        currentMonthStart
    ) {

        (5 downTo 0).map { monthsAgo ->

            val start = Calendar.getInstance().apply {
                timeInMillis = currentMonthStart
                add(Calendar.MONTH, -monthsAgo)
            }

            val end = (
                start.clone() as Calendar
            ).apply {
                add(Calendar.MONTH, 1)
            }

            val amount = expenses.filter {

                it.date >= start.timeInMillis &&
                        it.date < end.timeInMillis

            }.sumOf {
                it.amountInPence
            }

            MonthlySpending(
                month = SimpleDateFormat(
                    "MMM",
                    Locale.UK
                ).format(start.time),

                amountInPence = amount
            )
        }
    }

    // Additional chart colours
    val chartColors = listOf(
        Teal,
        Amber,
        SecondaryText,
        ExpenseRed,
        Color(0xFF6366F1),
        Color(0xFF0EA5E9),
        Color(0xFF8B5CF6),
        Color(0xFFEC4899),
        Color(0xFF84CC16),
        Color(0xFFF97316)
    )

    // Group current month expenses by category
    val categories = remember(currentMonthExpenses) {

        currentMonthExpenses
            .groupBy { transaction ->

                transaction.category.trim()
                    .ifBlank { "Other" }
            }
            .map { (category, transactions) ->

                category to transactions.sumOf {
                    it.amountInPence
                }
            }
            .filter { it.second > 0 }
            .sortedWith(
                compareByDescending<Pair<String, Long>> {
                    it.second
                }.thenBy {
                    it.first
                }
            )
            .mapIndexed { index, item ->

                CategorySpending(
                    category = item.first,
                    amountInPence = item.second,
                    color = chartColors[
                        index % chartColors.size
                    ]
                )
            }
    }

    // Current month expense total
    val totalExpenses = currentMonthExpenses.sumOf {
        it.amountInPence
    }

    val monthlyBudget = uiState.monthlyBudgetInPence

    val budgetRatio = if (monthlyBudget > 0) {

        totalExpenses.toDouble() /
                monthlyBudget.toDouble()

    } else {
        0.0
    }

    val budgetPercentage =
        formatInsightsPercentage(budgetRatio)

    val remainingBudget =
        monthlyBudget - totalExpenses

    val highestCategory = categories.firstOrNull()

    // Generate dynamic budget status
    val budgetStatus = when {

        monthlyBudget <= 0 -> {
            "No monthly budget available"
        }

        totalExpenses == 0L -> {
            "No spending recorded this month"
        }

        budgetRatio > 1.0 -> {
            "${formatInsightsCurrency(-remainingBudget)} over budget"
        }

        budgetRatio == 1.0 -> {
            "Monthly budget limit reached"
        }

        budgetRatio >= 0.9 -> {
            "Approaching your monthly budget limit"
        }

        else -> {
            "Within your monthly budget"
        }
    }

    val budgetStatusColor = when {

        budgetRatio >= 1.0 -> Color(0xFFFCA5A5)

        budgetRatio >= 0.9 -> Color(0xFFFCD34D)

        else -> Color(0xFF86EFAC)
    }

    // Generate dynamic spending insight
    val spendingInsight = when {

        totalExpenses == 0L -> {

            "No expenses have been recorded this month. " +
                    "Add an expense to see your spending insights."
        }

        highestCategory != null -> {

            val categoryRatio =
                highestCategory.amountInPence.toDouble() /
                        totalExpenses.toDouble()

            val categoryPercentage =
                formatInsightsPercentage(categoryRatio)

            val categoryMessage =
                "${highestCategory.category} is your highest " +
                        "spending category, accounting for " +
                        "$categoryPercentage of this month's expenses."

            val budgetMessage = if (monthlyBudget > 0) {

                " You have used $budgetPercentage " +
                        "of your monthly budget."

            } else {

                " Set a monthly budget to track your spending limit."
            }

            categoryMessage + budgetMessage
        }

        else -> {
            "Add more expense transactions to see spending insights."
        }
    }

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
                    text = currentMonthLabel,
                    color = Color(0xFF94A3B8),
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = if (isDataAvailable) {

                        formatInsightsCurrency(totalExpenses)

                    } else {
                        "--"
                    },
                    color = Color.White,
                    style = MaterialTheme.typography.displayLarge
                )

                Text(
                    text = if (isDataAvailable) {

                        budgetStatus

                    } else {
                        "Spending information unavailable"
                    },
                    color = if (isDataAvailable) {

                        budgetStatusColor

                    } else {
                        Color(0xFFCBD5E1)
                    },
                    style = MaterialTheme.typography.bodySmall
                )

                if (isDataAvailable && monthlyBudget > 0) {

                    HorizontalDivider(
                        color = Color(0xFF334155)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {

                        Text(
                            text = "Monthly budget",
                            color = Color(0xFFCBD5E1),
                            style = MaterialTheme.typography.bodySmall
                        )

                        Text(
                            text = formatInsightsCurrency(
                                monthlyBudget
                            ),
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Text(
                        text = "$budgetPercentage used",
                        color = budgetStatusColor,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // Loading and error handling
        when {

            uiState.isLoading -> {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator(
                        color = Teal
                    )
                }
            }

            uiState.hasLoadError -> {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.errorContainer
                    )
                ) {

                    Text(
                        text = "Unable to load spending data. " +
                                "Please restart the application.",
                        modifier = Modifier.padding(20.dp),
                        color =
                            MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            else -> {

                // Monthly spending bar chart
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.surface
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(16.dp)
                    ) {

                        Text(
                            text = "Spending Overview",
                            style =
                                MaterialTheme.typography.titleLarge
                        )

                        Text(
                            text = "Last 6 months",
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant,
                            style =
                                MaterialTheme.typography.bodySmall
                        )

                        // Avoid division by zero
                        val maxAmount = monthlySpending
                            .maxOfOrNull {
                                it.amountInPence
                            }
                            ?.coerceAtLeast(1L)
                            ?: 1L

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            horizontalArrangement =
                                Arrangement.spacedBy(6.dp),
                            verticalAlignment =
                                Alignment.Bottom
                        ) {

                            monthlySpending.forEachIndexed {
                                    index, item ->

                                val barRatio =
                                    item.amountInPence.toDouble() /
                                            maxAmount.toDouble()

                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment =
                                        Alignment.CenterHorizontally
                                ) {

                                    Text(
                                        text =
                                            formatCompactInsightsCurrency(
                                                item.amountInPence
                                            ),
                                        style =
                                            MaterialTheme.typography.labelSmall
                                    )

                                    Spacer(
                                        Modifier.height(8.dp)
                                    )

                                    Box(
                                        modifier = Modifier
                                            .width(26.dp)
                                            .height(
                                                if (
                                                    item.amountInPence == 0L
                                                ) {
                                                    2.dp
                                                } else {
                                                    (
                                                        barRatio * 145
                                                    ).toFloat()
                                                        .coerceAtLeast(3f).dp
                                                }
                                            )
                                            .background(
                                                color = when {

                                                    item.amountInPence == 0L -> {
                                                        BorderGray
                                                    }

                                                    index ==
                                                            monthlySpending.lastIndex -> {
                                                        Teal
                                                    }

                                                    else -> {
                                                        Teal.copy(
                                                            alpha = 0.35f
                                                        )
                                                    }
                                                },
                                                shape =
                                                    RoundedCornerShape(
                                                        topStart = 8.dp,
                                                        topEnd = 8.dp
                                                    )
                                            )
                                    )

                                    Spacer(
                                        Modifier.height(8.dp)
                                    )

                                    Text(
                                        text = item.month,
                                        style =
                                            MaterialTheme.typography.labelSmall,
                                        color =
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (
                            monthlySpending.all {
                                it.amountInPence == 0L
                            }
                        ) {

                            Text(
                                text = "No expenses recorded in the last six months.",
                                style =
                                    MaterialTheme.typography.bodySmall,
                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Category spending chart
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.surface
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(18.dp)
                    ) {

                        Text(
                            text = "Spending by Category",
                            style =
                                MaterialTheme.typography.titleLarge
                        )

                        Text(
                            text = currentMonthLabel,
                            style =
                                MaterialTheme.typography.bodySmall,
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Dynamic doughnut chart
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

                                val chartOffset = Offset(
                                    strokeWidth / 2,
                                    strokeWidth / 2
                                )

                                val chartSize = Size(
                                    size.width - strokeWidth,
                                    size.height - strokeWidth
                                )

                                if (totalExpenses <= 0L) {

                                    // Empty chart
                                    drawArc(
                                        color = BorderGray,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        topLeft = chartOffset,
                                        size = chartSize,
                                        style = Stroke(
                                            width = strokeWidth
                                        )
                                    )

                                } else {

                                    var startAngle = -90f

                                    categories.forEach { item ->

                                        val sweepAngle = (
                                            item.amountInPence.toDouble() /
                                                    totalExpenses.toDouble() *
                                                    360.0
                                            ).toFloat()

                                        drawArc(
                                            color = item.color,
                                            startAngle = startAngle,
                                            sweepAngle = sweepAngle,
                                            useCenter = false,
                                            topLeft = chartOffset,
                                            size = chartSize,
                                            style = Stroke(
                                                width = strokeWidth
                                            )
                                        )

                                        startAngle += sweepAngle
                                    }
                                }
                            }

                            Column(
                                horizontalAlignment =
                                    Alignment.CenterHorizontally
                            ) {

                                Text(
                                    text =
                                        formatCompactInsightsCurrency(
                                            totalExpenses
                                        ),
                                    style =
                                        MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "Monthly expenses",
                                    style =
                                        MaterialTheme.typography.labelSmall,
                                    color =
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Empty category state
                        if (categories.isEmpty()) {

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment =
                                    Alignment.CenterHorizontally,
                                verticalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                Text(
                                    text = "No expenses this month",
                                    style =
                                        MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Text(
                                    text = "Your spending categories will appear here.",
                                    style =
                                        MaterialTheme.typography.bodySmall,
                                    color =
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                        } else {

                            // Dynamic category breakdown
                            categories.forEach { item ->

                                val categoryRatio =
                                    item.amountInPence.toDouble() /
                                            totalExpenses.toDouble()

                                Column(
                                    verticalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {

                                    Row(
                                        modifier =
                                            Modifier.fillMaxWidth(),
                                        verticalAlignment =
                                            Alignment.CenterVertically
                                    ) {

                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .background(
                                                    color = item.color,
                                                    shape = CircleShape
                                                )
                                        )

                                        Spacer(
                                            Modifier.width(12.dp)
                                        )

                                        Column(
                                            modifier =
                                                Modifier.weight(1f)
                                        ) {

                                            Text(
                                                text = item.category,
                                                style =
                                                    MaterialTheme.typography.bodyMedium
                                            )

                                            Text(
                                                text =
                                                    formatInsightsPercentage(
                                                        categoryRatio
                                                    ),
                                                style =
                                                    MaterialTheme.typography.labelSmall,
                                                color =
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Text(
                                            text =
                                                formatInsightsCurrency(
                                                    item.amountInPence
                                                ),
                                            fontWeight =
                                                FontWeight.SemiBold
                                        )
                                    }

                                    LinearProgressIndicator(
                                        progress = {
                                            categoryRatio
                                                .coerceIn(0.0, 1.0)
                                                .toFloat()
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp),
                                        color = item.color,
                                        trackColor = BorderGray
                                    )
                                }
                            }

                            HorizontalDivider(
                                color = BorderGray
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.SpaceBetween
                            ) {

                                Text(
                                    text = "Total",
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text =
                                        formatInsightsCurrency(
                                            totalExpenses
                                        ),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Dynamic spending insight
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Teal.copy(
                            alpha = 0.12f
                        )
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = "Spending Insight",
                            style =
                                MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = spendingInsight,
                            style =
                                MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

// Format integer pence as UK currency
private fun formatInsightsCurrency(
    amountInPence: Long
): String {

    return NumberFormat
        .getCurrencyInstance(Locale.UK)
        .format(
            BigDecimal.valueOf(amountInPence, 2)
        )
}

// Format percentages
private fun formatInsightsPercentage(
    ratio: Double
): String {

    return NumberFormat
        .getPercentInstance(Locale.UK)
        .apply {
            maximumFractionDigits = 1
        }
        .format(ratio)
}

// Compact currency labels for charts
private fun formatCompactInsightsCurrency(
    amountInPence: Long
): String {

    val amount =
        BigDecimal.valueOf(amountInPence, 2)

    val formatter =
        NumberFormat.getNumberInstance(Locale.UK).apply {
            maximumFractionDigits = 2
            minimumFractionDigits = 0
        }

    return when {

        amountInPence >= 100000000L -> {

            "\u00A3" +
                    formatter.format(
                        amount.movePointLeft(6)
                    ) + "m"
        }

        amountInPence >= 100000L -> {

            "\u00A3" +
                    formatter.format(
                        amount.movePointLeft(3)
                    ) + "k"
        }

        else -> {

            "\u00A3" + formatter.format(amount)
        }
    }
}


// Standard Insights Screen previews
@PennyWisePreviews
@Composable
private fun InsightsScreenPreview() {

    PennyWiseTheme {

        InsightsScreenContent(
            uiState = PennyWisePreviewData.sixMonthHistory
        )
    }
}

// Empty Insights preview
@Preview(
    name = "Insights - Empty",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun InsightsEmptyPreview() {

    PennyWiseTheme {

        InsightsScreenContent(
            uiState = PennyWisePreviewData.empty
        )
    }
}

// Loading Insights preview
@Preview(
    name = "Insights - Loading",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun InsightsLoadingPreview() {

    PennyWiseTheme {

        InsightsScreenContent(
            uiState = PennyWisePreviewData.loading
        )
    }
}

// Insights error preview
@Preview(
    name = "Insights - Error",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun InsightsErrorPreview() {

    PennyWiseTheme {

        InsightsScreenContent(
            uiState = PennyWisePreviewData.error
        )
    }
}

// Single spending category
@Preview(
    name = "Insights - Single Category",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun InsightsSingleCategoryPreview() {

    PennyWiseTheme {

        InsightsScreenContent(
            uiState = PennyWisePreviewData.populated
        )
    }
}

// Multiple spending categories
@Preview(
    name = "Insights - Multiple Categories",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun InsightsMultipleCategoriesPreview() {

    PennyWiseTheme {

        InsightsScreenContent(
            uiState = PennyWisePreviewData.multipleCategories
        )
    }
}

// Six-month spending history
@Preview(
    name = "Insights - Six Month History",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun InsightsHistoryPreview() {

    PennyWiseTheme {

        InsightsScreenContent(
            uiState = PennyWisePreviewData.sixMonthHistory
        )
    }
}

// Income without expense transactions
@Preview(
    name = "Insights - Income Only",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun InsightsIncomeOnlyPreview() {

    PennyWiseTheme {

        InsightsScreenContent(
            uiState = PennyWisePreviewData.incomeOnly
        )
    }
}

// Near budget limit
@Preview(
    name = "Insights - Near Budget",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun InsightsNearBudgetPreview() {

    PennyWiseTheme {

        InsightsScreenContent(
            uiState = PennyWisePreviewData.nearBudget
        )
    }
}

// Over budget limit
@Preview(
    name = "Insights - Over Budget",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun InsightsOverBudgetPreview() {

    PennyWiseTheme {

        InsightsScreenContent(
            uiState = PennyWisePreviewData.overBudget
        )
    }
}
