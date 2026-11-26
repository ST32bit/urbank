package com.mebanking.app.ui.wealth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.model.WealthHolding
import com.mebanking.app.domain.model.WealthProduct
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.theme.ForestDark
import com.mebanking.app.ui.theme.ForestPrimary
import com.mebanking.app.ui.theme.MintNeon

private val DeepBg = Color(0xFF070B1A)
private val CardBg = Color(0xFF101730)
private val GoldVip = Color(0xFFF59E0B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WealthScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WealthViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissMessages()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        if (uiState.selectedProductForInvest == null) {
            uiState.errorMessage?.let {
                snackbarHostState.showSnackbar(it)
                viewModel.dismissMessages()
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeepBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "ME-Wealth & Đầu Tư VIP",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White,
                        )
                        Text(
                            text = "💎 Private Wealth • Quản lý tài sản 24/7",
                            fontSize = 11.sp,
                            color = GoldVip,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ForestDark),
            )
        },
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = MintNeon)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    NetWorthHeroCard(uiState = uiState)
                }

                item {
                    WealthTabSwitcher(
                        selectedTab = uiState.selectedTab,
                        onSelectTab = viewModel::selectTab,
                    )
                }

                when (uiState.selectedTab) {
                    WealthTab.PORTFOLIO -> {
                        if (uiState.holdings.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = CardBg),
                                    border = BorderStroke(1.dp, Color(0xFF1E4D3B)),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text("💼", fontSize = 32.sp)
                                        Text(
                                            text = "Danh mục đầu tư đang trống",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = "Chuyển sang tab Thị trường VIP để chọn quỹ hoặc trái phiếu sinh lời.",
                                            color = Color(0xFF94A3B8),
                                            fontSize = 12.sp,
                                        )
                                    }
                                }
                            }
                        } else {
                            items(uiState.holdings, key = { it.id }) { holding ->
                                HoldingCard(
                                    holding = holding,
                                    isSubmitting = uiState.isSubmitting,
                                    onRedeem = { viewModel.redeemHolding(holding) },
                                )
                            }
                        }
                    }

                    WealthTab.MARKET -> {
                        items(uiState.products, key = { it.id }) { product ->
                            WealthProductCard(
                                product = product,
                                onInvestClick = { viewModel.openInvestDialog(product) },
                            )
                        }
                    }
                }
            }
        }
    }

    uiState.selectedProductForInvest?.let { product ->
        InvestDialog(
            product = product,
            checkingBalance = uiState.checkingAccount?.balance ?: 0L,
            amountInput = uiState.investAmountInput,
            isSubmitting = uiState.isSubmitting,
            errorMessage = uiState.errorMessage,
            onAmountChanged = viewModel::onInvestAmountChanged,
            onDismiss = viewModel::dismissInvestDialog,
            onConfirm = viewModel::confirmInvest,
        )
    }
}

@Composable
private fun NetWorthHeroCard(uiState: WealthUiState) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, GoldVip.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(listOf(ForestPrimary, ForestDark, Color(0xFF0A1F18))),
                RoundedCornerShape(22.dp),
            ),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "TỔNG TÀI SẢN RÒNG (NET WORTH)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldVip,
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MintNeon.copy(alpha = 0.18f),
                ) {
                    Text(
                        text = "+${CurrencyFormatter.formatVnd(uiState.totalProfit)}",
                        color = MintNeon,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            Text(
                text = CurrencyFormatter.formatVnd(uiState.totalNetWorth),
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            )

            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Tiền gửi & Tiết kiệm", fontSize = 11.sp, color = Color(0xFF94A3B8))
                    Text(
                        text = CurrencyFormatter.formatVnd(uiState.totalCashAndSavings),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Danh mục Đầu tư", fontSize = 11.sp, color = Color(0xFF94A3B8))
                    Text(
                        text = CurrencyFormatter.formatVnd(uiState.totalPortfolioValue),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MintNeon,
                    )
                }
            }
        }
    }
}

@Composable
private fun WealthTabSwitcher(
    selectedTab: WealthTab,
    onSelectTab: (WealthTab) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardBg)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        WealthTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) MintNeon else Color.Transparent)
                    .clickable { onSelectTab(tab) }
                    .padding(vertical = 10.dp),
            ) {
                Text(
                    text = tab.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) ForestDark else Color(0xFFCBD5E1),
                )
            }
        }
    }
}

@Composable
private fun HoldingCard(
    holding: WealthHolding,
    isSubmitting: Boolean,
    onRedeem: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        border = BorderStroke(1.dp, Color(0xFF1E4D3B)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ForestPrimary),
                    ) {
                        Text(holding.category.icon, fontSize = 18.sp)
                    }
                    Column {
                        Text(
                            text = holding.ticker,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MintNeon,
                        )
                        Text(
                            text = holding.productName,
                            fontSize = 12.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
                Text(
                    text = "+${String.format("%.1f", holding.profitPercent)}%",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MintNeon,
                )
            }

            HorizontalDivider(color = Color(0xFF163C2F))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Vốn gốc", fontSize = 11.sp, color = Color(0xFF94A3B8))
                    Text(
                        text = CurrencyFormatter.formatVnd(holding.investedAmount),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Giá trị hiện tại", fontSize = 11.sp, color = Color(0xFF94A3B8))
                    Text(
                        text = CurrencyFormatter.formatVnd(holding.currentValue),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MintNeon,
                    )
                }
            }

            OutlinedButton(
                onClick = onRedeem,
                enabled = !isSubmitting,
                border = BorderStroke(1.dp, GoldVip),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("💎 Tất toán & Rút vốn", color = GoldVip, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun WealthProductCard(
    product: WealthProduct,
    onInvestClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        border = BorderStroke(1.dp, Color(0xFF1E4D3B)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(ForestPrimary),
                    ) {
                        Text(product.category.icon, fontSize = 20.sp)
                    }
                    Column {
                        Text(
                            text = "${product.ticker} • ${product.category.label}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldVip,
                        )
                        Text(
                            text = product.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MintNeon.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = "+${product.expectedAnnualReturn}%/năm",
                        color = MintNeon,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = product.description,
                fontSize = 12.sp,
                color = Color(0xFFCBD5E1),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tối thiểu: ${CurrencyFormatter.formatVnd(product.minInvestment)} • ${product.riskLevel.label}",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8),
                )
                Button(
                    onClick = onInvestClick,
                    colors = ButtonDefaults.buttonColors(containerColor = MintNeon, contentColor = ForestDark),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("Đầu tư ngay", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun InvestDialog(
    product: WealthProduct,
    checkingBalance: Long,
    amountInput: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    onAmountChanged: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val parsed = amountInput.toLongOrNull() ?: 0L
    val expected1YearProfit = (parsed * product.expectedAnnualReturn / 100.0).toLong()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBg,
        title = {
            Text("Đặt lệnh Đầu tư ${product.ticker}", fontWeight = FontWeight.Bold, color = Color.White)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Số dư thanh toán: ${CurrencyFormatter.formatVnd(checkingBalance)}",
                    fontSize = 12.sp,
                    color = MintNeon,
                    fontWeight = FontWeight.SemiBold,
                )
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = onAmountChanged,
                    label = { Text("Số tiền đầu tư (VND)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf(1_000_000L, 5_000_000L, 10_000_000L)) { amt ->
                        SuggestionChip(
                            onClick = { onAmountChanged(amt.toString()) },
                            label = { Text(CurrencyFormatter.formatVnd(amt), fontSize = 11.sp) },
                        )
                    }
                }
                if (parsed > 0L) {
                    Text(
                        text = "Lợi nhuận dự kiến 1 năm (+${product.expectedAnnualReturn}%): +${CurrencyFormatter.formatVnd(expected1YearProfit)}",
                        fontSize = 12.sp,
                        color = GoldVip,
                        fontWeight = FontWeight.Medium,
                    )
                }
                if (errorMessage != null) {
                    Text(text = errorMessage, color = Color(0xFFEF4444), fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isSubmitting && parsed >= product.minInvestment,
                colors = ButtonDefaults.buttonColors(containerColor = MintNeon, contentColor = ForestDark),
            ) {
                Text(if (isSubmitting) "Đang xử lý..." else "Xác nhận đầu tư", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Hủy", color = Color.White)
            }
        },
    )
}
