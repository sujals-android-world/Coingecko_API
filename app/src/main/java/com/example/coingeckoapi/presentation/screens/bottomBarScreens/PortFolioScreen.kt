package com.example.coingeckoapi.presentation.screens.bottomBarScreens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coingeckoapi.domain.model.TransactionModel
import com.example.coingeckoapi.presentation.coinViewModel.UserDetailState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

fun calculateSellPnLMap(transactions: List<TransactionModel>): Map<Long, Double> {
    val sorted = transactions.sortedBy { it.timestamp }
    val runningQty = mutableMapOf<String, Double>()
    val runningCost = mutableMapOf<String, Double>()
    val sellPnLMap = mutableMapOf<Long, Double>()

    for (tx in sorted) {
        val currentQty = runningQty[tx.coinId] ?: 0.0
        val currentCost = runningCost[tx.coinId] ?: 0.0
        val txTotal = tx.total ?: 0.0

        if (tx.transactionType == "BUY") {
            runningQty[tx.coinId] = currentQty + tx.quantity
            runningCost[tx.coinId] = currentCost + txTotal
        } else if (tx.transactionType == "SELL") {
            val avgBuyPrice = if (currentQty > 0) currentCost / currentQty else 0.0
            val costOfSoldCoins = avgBuyPrice * tx.quantity
            val pnl = txTotal - costOfSoldCoins
            sellPnLMap[tx.id] = pnl

            val newQty = (currentQty - tx.quantity).coerceAtLeast(0.0)
            val newCost = (currentCost - costOfSoldCoins).coerceAtLeast(0.0)
            runningQty[tx.coinId] = newQty
            runningCost[tx.coinId] = newCost
        }
    }
    return sellPnLMap
}

@Composable
fun PortFolioScreen(
    isLoggedIn: Boolean,
    userState: UserDetailState,
    transactions: List<TransactionModel>,
    livePrices: Map<String, Double>,
    onNavigateToAuth: () -> Unit,
    onProfileClick: () -> Unit,
    onViewAllTransactionsClick: () -> Unit
) {
    if (isLoggedIn) {
        UserScreen(
            userState = userState,
            transactions = transactions,
            livePrices = livePrices,
            onProfileClick = onProfileClick,
            onViewAllTransactionsClick = onViewAllTransactionsClick
        )
    } else {
        ShowEmptyProfileScreen(onNavigateToAuth)
    }
}

@Composable
fun UserScreen(
    userState: UserDetailState,
    transactions: List<TransactionModel>,
    livePrices: Map<String, Double>,
    onProfileClick: () -> Unit,
    onViewAllTransactionsClick: () -> Unit
) {
    if (userState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
    } else {
        val sellPnLMap = remember(transactions) { calculateSellPnLMap(transactions) }

        val portfolioSummary = remember(transactions, livePrices) {
            val grouped = transactions.groupBy { it.coinId }
            var totalInvested = 0.0
            var totalCurrentValue = 0.0

            grouped.forEach { (coinId, list) ->
                val remainingQty = list.sumOf {
                    if (it.transactionType == "BUY") it.quantity else -it.quantity
                }
                if (remainingQty > 0.00000001) {
                    val netInvested = list.sumOf {
                        val amt = it.total ?: 0.0
                        if (it.transactionType == "BUY") amt else -amt
                    }.coerceAtLeast(0.0)
                    val livePrice = livePrices[coinId] ?: 0.0
                    totalInvested += netInvested
                    totalCurrentValue += remainingQty * livePrice
                }
            }
            val unrealizedPnL = totalCurrentValue - totalInvested
            val pnlPercent = if (totalInvested > 0) (unrealizedPnL / totalInvested) * 100 else 0.0
            Triple(totalInvested, totalCurrentValue, Pair(unrealizedPnL, pnlPercent))
        }

        val totalInvested = portfolioSummary.first
        val totalCurrentValue = portfolioSummary.second
        val unrealizedPnL = portfolioSummary.third.first
        val pnlPercent = portfolioSummary.third.second
        val isMarketUp = unrealizedPnL >= 0
        val pnlColor = if (isMarketUp) Color(0xFF2E7D32) else Color(0xFFDC2222)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            userState.user?.let { user ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onProfileClick),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = user.name.firstOrNull()?.uppercase() ?: "U",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Wallet: ₹${"%.2f".format(Locale.US, user.amount)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        if (totalInvested > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Current Holdings Value",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "₹${String.format(Locale.US, "%.2f", totalCurrentValue)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = pnlColor.copy(alpha = 0.15f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isMarketUp) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                            contentDescription = null,
                                            tint = pnlColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${if (isMarketUp) "+" else "-"}₹${String.format(Locale.US, "%.2f", abs(unrealizedPnL))} (${String.format(Locale.US, "%.1f", abs(pnlPercent))}%)",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = pnlColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Recent Transactions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    val recentTwo = remember(transactions) {
                        transactions.sortedByDescending { it.timestamp }.take(2)
                    }

                    if (recentTwo.isEmpty()) {
                        Text(
                            text = "No transactions yet. Buy your first coin!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        recentTwo.forEach { tx ->
                            TransactionRowItem(
                                tx = tx,
                                realizedPnL = sellPnLMap[tx.id]
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = onViewAllTransactionsClick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "View All with Filters",
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "View All",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            PortfolioChartSection(
                transactions = transactions,
                livePrices = livePrices
            )
        }
    }
}

@Composable
fun TransactionRowItem(
    tx: TransactionModel,
    realizedPnL: Double? = null
) {
    val isBuy = tx.transactionType == "BUY"
    val badgeColor = if (isBuy) Color(0xFF2E7D32) else Color(0xFFDC2222)
    val dateString = remember(tx.timestamp) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(tx.timestamp))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isBuy) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                    contentDescription = tx.transactionType,
                    tint = badgeColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${tx.transactionType} ${tx.symbol.uppercase()}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = dateString,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!isBuy && realizedPnL != null) {
                    val isGain = realizedPnL >= 0
                    val pnlTextColor = if (isGain) Color(0xFF2E7D32) else Color(0xFFDC2222)
                    Text(
                        text = "${if (isGain) "Gain: +₹" else "Loss: -₹"}${String.format(Locale.US, "%.2f", abs(realizedPnL))}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = pnlTextColor
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${if (isBuy) "-" else "+"}₹${String.format(Locale.US, "%.2f", tx.total ?: 0.0)}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = badgeColor
            )
            Text(
                text = "${String.format(Locale.US, "%.5f", tx.quantity).trimEnd('0').trimEnd('.')} ${tx.symbol.uppercase()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PortfolioChartSection(
    transactions: List<TransactionModel>,
    livePrices: Map<String, Double>
) {
    val coinHoldings = remember(transactions, livePrices) {
        transactions
            .groupBy { it.coinId }
            .mapNotNull { (coinId, list) ->
                val symbol = list.first().symbol.uppercase()
                val remainingQty = list.sumOf {
                    if (it.transactionType == "BUY") it.quantity else -it.quantity
                }
                if (remainingQty > 0.00000001) {
                    val netInvested = list.sumOf {
                        val amt = it.total ?: 0.0
                        if (it.transactionType == "BUY") amt else -amt
                    }.coerceAtLeast(0.0)
                    val livePrice = livePrices[coinId] ?: 0.0
                    val currentValue = if (livePrice > 0) remainingQty * livePrice else netInvested
                    val gainLoss = currentValue - netInvested
                    Triple(symbol, currentValue, gainLoss)
                } else {
                    null
                }
            }
            .sortedByDescending { it.second }
    }

    val totalValue = coinHoldings.sumOf { it.second }
    val sliceColors = listOf(
        Color(0xFF4CAF50),
        Color(0xFF2196F3),
        Color(0xFFFF9800),
        Color(0xFF9C27B0),
        Color(0xFFE91E63),
        Color(0xFF00BCD4)
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Holdings & Live Gain/Loss",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (coinHoldings.isEmpty() || totalValue <= 0.0) {
                Text(
                    text = "No active holdings to display chart.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier.size(136.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(126.dp)) {
                            val strokeWidth = 24.dp.toPx()
                            val diameter = size.minDimension - strokeWidth
                            var startAngle = -90f

                            coinHoldings.forEachIndexed { index, (_, value, _) ->
                                val sweepAngle = ((value / totalValue) * 360f).toFloat()
                                drawArc(
                                    color = sliceColors[index % sliceColors.size],
                                    startAngle = startAngle,
                                    sweepAngle = sweepAngle,
                                    useCenter = false,
                                    topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f),
                                    size = Size(diameter, diameter),
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                )
                                startAngle += sweepAngle
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Value",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "₹${String.format(Locale.US, "%.0f", totalValue)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        coinHoldings.forEachIndexed { index, (symbol, value, gainLoss) ->
                            val percentage = (value / totalValue) * 100
                            val isUp = gainLoss >= 0
                            val coinPnLColor = if (isUp) Color(0xFF2E7D32) else Color(0xFFDC2222)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(sliceColors[index % sliceColors.size])
                                    )
                                    Column {
                                        Text(
                                            text = "$symbol (${String.format(Locale.US, "%.0f", percentage)}%)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${if (isUp) "+₹" else "-₹"}${String.format(Locale.US, "%.2f", abs(gainLoss))}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = coinPnLColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShowEmptyProfileScreen(onNavigateToAuth: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Create an Account to Use This Feature",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onNavigateToAuth,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "Sign Up", fontWeight = FontWeight.Bold)
            }
        }
    }
}