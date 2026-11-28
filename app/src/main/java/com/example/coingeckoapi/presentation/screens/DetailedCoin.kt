package com.example.coingeckoapi.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.coingeckoapi.domain.model.CoinModel
import com.example.coingeckoapi.domain.model.TransactionModel
import com.example.coingeckoapi.presentation.coinViewModel.CoinDetailState

enum class TransactionType { BUY, SELL }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailedCoin(
    state: CoinDetailState,
    balance: Double,
    totalCoin : Double,
    onConfirmTransaction: (transaction: TransactionModel) -> Unit
) {
    var showBottomSheet by remember { mutableStateOf(false) }
    var selectedTransactionType by remember { mutableStateOf(TransactionType.BUY) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            state.isError.isNotBlank() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = state.isError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            state.coin != null -> {
                val coin: CoinModel = state.coin
                val isPositive = coin.price_change_percentage_24h >= 0
                val priceColor = if (isPositive) Color(0xFF2E7D32) else Color(0xFFC62828)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(15.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(modifier = Modifier.height(10.dp))

                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = coin.name,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = coin.symbol.uppercase(),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Text(
                                        text = "Rank #${coin.market_cap_rank}",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text(
                                        text = "Current Price",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "₹${coin.current_price}",
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "24h Change",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${if (isPositive) "+" else ""}${String.format("%.2f", coin.price_change_percentage_24h)}%",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = priceColor
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Market Statistics",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCard(
                            title = "24h High",
                            value = "₹${coin.high_24h}",
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "24h Low",
                            value = "₹${coin.low_24h}",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCard(
                            title = "Market Cap",
                            value = "₹${coin.market_cap}",
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Total Volume",
                            value = "${coin.total_volume}",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    selectedTransactionType = TransactionType.BUY
                                    showBottomSheet = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2E7D32),
                                    contentColor = Color.White
                                )
                            ) {
                                Text(
                                    text = "BUY",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Button(
                                onClick = {
                                    selectedTransactionType = TransactionType.SELL
                                    showBottomSheet = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFDC2222),
                                    contentColor = Color.White
                                )
                            ) {
                                Text(
                                    text = "SELL",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (showBottomSheet) {
                    ModalBottomSheet(
                        onDismissRequest = { showBottomSheet = false },
                        sheetState = sheetState,
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    ) {
                        BuySellBottomSheetContent(
                            coin = coin,
                            type = selectedTransactionType,
                            userBalance = balance,
                            totalCoin = totalCoin,
                            onConfirm = { amount, quantity ->
                                val transaction = TransactionModel(
                                    id = 0,
                                    coinId = coin.id,
                                    coinHold = if (selectedTransactionType == TransactionType.BUY) quantity else null,
                                    name = coin.name,
                                    symbol = coin.symbol,
                                    quantity = quantity,
                                    transactionType = selectedTransactionType.name,
                                    buyPrice = if (selectedTransactionType == TransactionType.BUY) coin.current_price else null,
                                    sellPrice = if (selectedTransactionType == TransactionType.SELL) coin.current_price else null,
                                    total = amount,
                                    timestamp = System.currentTimeMillis()
                                )

                                onConfirmTransaction(transaction)
                                showBottomSheet = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BuySellBottomSheetContent(
    coin: CoinModel,
    type: TransactionType,
    userBalance: Double,
    totalCoin: Double,
    onConfirm: (amount: Double, quantity: Double) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var quantityText by remember { mutableStateOf("") }

    val isBuy = type == TransactionType.BUY
    val themeColor = if (isBuy) Color(0xFF2E7D32) else Color(0xFFDC2222)

    val amountValue = amountText.toDoubleOrNull() ?: 0.0
    val quantityValue = quantityText.toDoubleOrNull() ?: 0.0

    val isValidInput = if (isBuy) {
        amountValue > 0 && amountValue <= userBalance
    } else {
        quantityValue > 0 && quantityValue <= totalCoin
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${if (isBuy) "Buy" else "Sell"} ${coin.name} (${coin.symbol.uppercase()})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = themeColor
            )

            FilledTonalButton(
                onClick = {
                    if (isBuy) {
                        amountText = String.format(java.util.Locale.US, "%.2f", userBalance)
                        val qty = if (coin.current_price > 0) userBalance / coin.current_price else 0.0
                        quantityText = if (qty > 0) String.format(java.util.Locale.US, "%.8f", qty).trimEnd('0').trimEnd('.') else ""
                    } else {
                        quantityText = if (totalCoin > 0) String.format(java.util.Locale.US, "%.8f", totalCoin).trimEnd('0').trimEnd('.') else ""
                        val amt = totalCoin * coin.current_price
                        amountText = if (amt > 0) String.format(java.util.Locale.US, "%.2f", amt) else ""
                    }
                },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = "MAX", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isBuy) "Available Balance:" else "Available Coin:",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (isBuy) {
                    "₹${String.format(java.util.Locale.US, "%.2f", userBalance)}"
                } else {
                    "${String.format(java.util.Locale.US, "%.10f", totalCoin)} ${coin.symbol.uppercase()}"
                },
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (!isBuy) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Available Value:",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "₹${String.format(java.util.Locale.US, "%.2f", totalCoin * coin.current_price)}",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Current Price:", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = "₹${coin.current_price}",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        OutlinedTextField(
            value = amountText,
            onValueChange = { newText ->
                amountText = newText
                val parsedAmt = newText.toDoubleOrNull()
                if (parsedAmt != null && coin.current_price > 0) {
                    val calcQty = parsedAmt / coin.current_price
                    quantityText = String.format(java.util.Locale.US, "%.8f", calcQty)
                        .trimEnd('0')
                        .trimEnd('.')
                } else {
                    quantityText = ""
                }
            },
            label = { Text("Amount in ₹") },
            prefix = { Text("₹ ") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            isError = (amountValue > 0 || quantityValue > 0) && !isValidInput
        )

        OutlinedTextField(
            value = quantityText,
            onValueChange = { newText ->
                quantityText = newText
                val parsedQty = newText.toDoubleOrNull()
                if (parsedQty != null && coin.current_price > 0) {
                    val calcAmt = parsedQty * coin.current_price
                    amountText = String.format(java.util.Locale.US, "%.2f", calcAmt)
                } else {
                    amountText = ""
                }
            },
            label = { Text("Quantity (${coin.symbol.uppercase()})") },
            suffix = { Text(coin.symbol.uppercase()) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            isError = (amountValue > 0 || quantityValue > 0) && !isValidInput
        )

        if ((amountValue > 0 || quantityValue > 0) && !isValidInput) {
            Text(
                text = if (isBuy) {
                    "Insufficient balance in your account!"
                } else {
                    "You don't have enough ${coin.symbol.uppercase()} to sell!"
                },
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isBuy) "You will pay ₹${String.format(java.util.Locale.US, "%.2f", amountValue)} & receive:"
                    else "You will sell & receive:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (isBuy) {
                        "${String.format(java.util.Locale.US, "%.6f", quantityValue)} ${coin.symbol.uppercase()}"
                    } else {
                        "₹${String.format(java.util.Locale.US, "%.2f", amountValue)}"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = themeColor
                )
            }
        }

        Button(
            onClick = {
                if (isValidInput) {
                    onConfirm(amountValue, quantityValue)
                }
            },
            enabled = isValidInput,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = themeColor)
        ) {
            Text(
                text = "Confirm ${if (isBuy) "Purchase" else "Sale"}",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    ElevatedCard(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}