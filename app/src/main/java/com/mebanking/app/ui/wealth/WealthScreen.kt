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
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.TextStyle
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
import com.mebanking.app.ui.theme.ChampagneMetallicEnd
import com.mebanking.app.ui.theme.ChampagneMetallicStart
import com.mebanking.app.ui.theme.ChampagneRose
import com.mebanking.app.ui.theme.CosmicActionGradient
import com.mebanking.app.ui.theme.CosmicAmberGold
import com.mebanking.app.ui.theme.CosmicBorderActive
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.IceMist
import com.mebanking.app.ui.theme.NebulaSapphire
import com.mebanking.app.ui.theme.SapphireGlow
import com.mebanking.app.ui.theme.StellarCyan
import com.mebanking.app.ui.theme.CosmicBorderSubtle
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicCardSurface
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicCrimsonAlert
import com.mebanking.app.ui.theme.CosmicEmeraldBg
import com.mebanking.app.ui.theme.CosmicEmeraldText
import com.mebanking.app.ui.theme.CosmicNebulaBackground
import com.mebanking.app.ui.theme.CosmicTopBar
import com.mebanking.app.ui.theme.TextOnChampagne
import com.mebanking.app.ui.theme.TextPrimaryDark
import com.mebanking.app.ui.theme.TextSecondaryDark
import com.mebanking.app.ui.theme.cosmicOutlinedTextFieldColors
import com.mebanking.app.ui.theme.rememberIsDarkTheme

private val LightBg = Color(0xFFF1F5F9)
private val LightBorder = Color(0xFFE2E8F0)
private val LightInk = Color(0xFF0F172A)
private val LightRoyal = Color(0xFF1E3A8A)
private val LightSub = Color(0xFF64748B)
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

    val isDark = rememberIsDarkTheme()

    Box(modifier = modifier.fillMaxSize()) {
        if (isDark) {
            CosmicNebulaBackground()
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (isDark) Color.Transparent else LightBg,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (isDark) {
                    CosmicTopBar(
                        title = "ME-Wealth & Đầu Tư VIP",
                        subtitle = "Private Wealth • Quản lý tài sản 24/7",
                        onBack = onBack,
                    )
                } else {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = "ME-Wealth & Đầu Tư VIP",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = LightInk,
                                )
                                Text(
                                    text = "Private Wealth • Quản lý tài sản 24/7",
                                    fontSize = 11.sp,
                                    color = Color(0xFFD97706),
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại", tint = LightInk)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                    )
                }
            },
        ) { innerPadding ->
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = if (isDark) ChampagneRose else LightRoyal)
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
                        NetWorthHeroCard(uiState = uiState, isDark = isDark)
                    }

                    item {
                        WealthTabSwitcher(
                            selectedTab = uiState.selectedTab,
                            onSelectTab = viewModel::selectTab,
                            isDark = isDark,
                        )
                    }

                    when (uiState.selectedTab) {
                        WealthTab.PORTFOLIO -> {
                            if (uiState.holdings.isEmpty()) {
                                item {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isDark) CosmicCardSurface else Color.White,
                                        ),
                                        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else LightBorder),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(56.dp)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(if (isDark) CosmicControlBg else LightBg),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.BusinessCenter,
                                                    contentDescription = null,
                                                    tint = if (isDark) ChampagneRose else LightRoyal,
                                                    modifier = Modifier.size(28.dp),
                                                )
                                            }
                                            Text(
                                                text = "Danh mục đầu tư đang trống",
                                                color = if (isDark) TextPrimaryDark else LightInk,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Text(
                                                text = "Chuyển sang tab Thị trường VIP để chọn quỹ hoặc trái phiếu sinh lời.",
                                                color = if (isDark) TextSecondaryDark else LightSub,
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
                                        isDark = isDark,
                                        onRedeem = { viewModel.redeemHolding(holding) },
                                    )
                                }
                            }
                        }

                        WealthTab.MARKET -> {
                            items(uiState.products, key = { it.id }) { product ->
                                WealthProductCard(
                                    product = product,
                                    isDark = isDark,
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
                isDark = isDark,
                onAmountChanged = viewModel::onInvestAmountChanged,
                onDismiss = viewModel::dismissInvestDialog,
                onConfirm = viewModel::requestAuthAndInvest,
            )
        }

        if (uiState.showOtpDialog || uiState.showFaceDialog) {
            com.mebanking.app.ui.common.TransactionAuthSheet(
                transactionTitle = "Đầu tư ${uiState.selectedProductForInvest?.ticker ?: "ME Wealth"}",
                amount = uiState.pendingAmount,
                requiresBiometricFirst = uiState.showFaceDialog,
                simulatedOtpCode = uiState.simulatedOtpCode,
                isVerifying = uiState.isVerifyingOtp || uiState.isVerifyingFace || uiState.isSubmitting,
                errorMessage = uiState.otpErrorMessage ?: uiState.faceErrorMessage,
                reasonText = uiState.faceReasonMessage,
                onResendOtp = viewModel::onResendOtp,
                onVerifyPinOrOtp = viewModel::onVerifyOtp,
                onVerifyBiometricAndPin = viewModel::onVerifyFaceWithPin,
                onDismiss = {
                    viewModel.dismissOtpDialog()
                    viewModel.dismissFaceDialog()
                },
            )
        }

        uiState.completedReceipt?.let { receipt ->
            com.mebanking.app.ui.common.ReceiptDialog(
                receipt = receipt,
                onDismiss = viewModel::dismissReceipt,
                onSaveTemplate = viewModel::dismissReceipt,
                onNewTransaction = viewModel::dismissReceipt,
                onGoHome = {
                    viewModel.dismissReceipt()
                    onBack()
                },
                saveTemplateLabel = "Lưu danh mục",
            )
        }
    }
}

@Composable
private fun NetWorthHeroCard(uiState: WealthUiState, isDark: Boolean) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (isDark) ChampagneRose.copy(alpha = 0.45f) else GoldVip.copy(alpha = 0.5f),
                RoundedCornerShape(22.dp),
            )
            .background(
                Brush.linearGradient(
                    if (isDark) {
                        listOf(Color(0xFF0A1633), Color(0xFF1E3A8A))
                    } else {
                        listOf(Color(0xFF0F172A), Color(0xFF1E3A8A))
                    },
                ),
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
                    color = if (isDark) ChampagneRose else Color(0xFFFCD34D),
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = CosmicEmeraldBg,
                ) {
                    Text(
                        text = "+${CurrencyFormatter.formatVnd(uiState.totalProfit)}",
                        style = TextStyle(
                            color = CosmicEmeraldText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum",
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            Text(
                text = CurrencyFormatter.formatVnd(uiState.totalNetWorth),
                style = TextStyle(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    fontFeatureSettings = "tnum",
                ),
            )

            HorizontalDivider(color = if (isDark) CosmicBorderSubtle else Color.White.copy(alpha = 0.14f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Tiền gửi & Tiết kiệm", fontSize = 11.sp, color = Color(0xFF94A3B8))
                    Text(
                        text = CurrencyFormatter.formatVnd(uiState.totalCashAndSavings),
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Danh mục Đầu tư", fontSize = 11.sp, color = Color(0xFF94A3B8))
                    Text(
                        text = CurrencyFormatter.formatVnd(uiState.totalPortfolioValue),
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) ChampagneRose else Color(0xFFFDE68A),
                            fontFeatureSettings = "tnum",
                        ),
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
    isDark: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isDark) CosmicCardSurface else Color(0xFFE2E8F0))
            .then(
                if (isDark) Modifier.border(1.dp, CosmicBorderSubtle, RoundedCornerShape(16.dp))
                else Modifier
            )
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        WealthTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            val iconVector = when (tab) {
                WealthTab.PORTFOLIO -> Icons.Outlined.AccountBalanceWallet
                WealthTab.MARKET -> Icons.AutoMirrored.Outlined.TrendingUp
            }
            val contentColor = when {
                isDark && selected -> Color.White
                isDark -> TextSecondaryDark
                selected -> LightInk
                else -> LightSub
            }
            val iconTint = when {
                isDark && selected -> StellarCyan
                isDark -> IceMist.copy(alpha = 0.78f)
                selected -> LightRoyal
                else -> LightSub
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .then(
                        when {
                            isDark && selected -> Modifier
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(NebulaSapphire, Color(0xFF2563EB)),
                                    ),
                                )
                                .border(1.dp, SapphireGlow.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            selected -> Modifier.background(Color.White)
                            else -> Modifier
                        }
                    )
                    .clickable { onSelectTab(tab) }
                    .padding(vertical = 10.dp, horizontal = 8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = tab.title,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = contentColor,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun HoldingCard(
    holding: WealthHolding,
    isSubmitting: Boolean,
    isDark: Boolean,
    onRedeem: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) CosmicCardSurface else Color.White),
        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else LightBorder),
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
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDark) CosmicControlBg else LightBg),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = if (isDark) ChampagneRose else LightRoyal,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = holding.ticker,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDark) ChampagneRose else LightRoyal,
                        )
                        Text(
                            text = holding.productName,
                            fontSize = 12.sp,
                            color = if (isDark) TextPrimaryDark else LightInk,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
                Text(
                    text = "+${String.format("%.1f", holding.profitPercent)}%",
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) CosmicEmeraldText else Color(0xFF059669),
                        fontFeatureSettings = "tnum",
                    ),
                )
            }

            HorizontalDivider(color = if (isDark) CosmicBorderSubtle else LightBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Vốn gốc", fontSize = 11.sp, color = if (isDark) TextSecondaryDark else LightSub)
                    Text(
                        text = CurrencyFormatter.formatVnd(holding.investedAmount),
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) TextPrimaryDark else LightInk,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Giá trị hiện tại", fontSize = 11.sp, color = if (isDark) TextSecondaryDark else LightSub)
                    Text(
                        text = CurrencyFormatter.formatVnd(holding.currentValue),
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDark) CosmicEmeraldText else Color(0xFF059669),
                            fontFeatureSettings = "tnum",
                        ),
                    )
                }
            }

            OutlinedButton(
                onClick = onRedeem,
                enabled = !isSubmitting,
                border = BorderStroke(1.dp, if (isDark) ChampagneRose else LightRoyal),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    "Tất toán & Rút vốn",
                    color = if (isDark) ChampagneRose else LightRoyal,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun WealthProductCard(
    product: WealthProduct,
    isDark: Boolean,
    onInvestClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) CosmicCardSurface else Color.White),
        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else LightBorder),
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
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDark) CosmicControlBg else LightBg),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Diamond,
                            contentDescription = null,
                            tint = if (isDark) ChampagneRose else LightRoyal,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "${product.ticker} • ${product.category.label}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) ChampagneRose else Color(0xFFD97706),
                        )
                        Text(
                            text = product.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) TextPrimaryDark else LightInk,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CosmicEmeraldBg,
                ) {
                    Text(
                        text = "+${product.expectedAnnualReturn}%/năm",
                        style = TextStyle(
                            color = CosmicEmeraldText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum",
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = product.description,
                fontSize = 12.sp,
                color = if (isDark) Color(0xFFCBD5E1) else LightSub,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tối thiểu: ${CurrencyFormatter.formatVnd(product.minInvestment)} • ${product.riskLevel.label}",
                    style = TextStyle(
                        fontSize = 11.sp,
                        color = if (isDark) TextSecondaryDark else LightSub,
                        fontFeatureSettings = "tnum",
                    ),
                )
                if (isDark) {
                    Surface(
                        onClick = onInvestClick,
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Transparent,
                    ) {
                        Box(
                            modifier = Modifier
                                .background(CosmicActionGradient)
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                        ) {
                            Text("Đầu tư ngay", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                        }
                    }
                } else {
                    Button(
                        onClick = onInvestClick,
                        colors = ButtonDefaults.buttonColors(containerColor = LightRoyal, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text("Đầu tư ngay", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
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
    isDark: Boolean,
    onAmountChanged: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val parsed = amountInput.toLongOrNull() ?: 0L
    val expected1YearProfit = (parsed * product.expectedAnnualReturn / 100.0).toLong()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CosmicCardSolid else Color.White,
        title = {
            Text(
                text = "Đặt lệnh Đầu tư ${product.ticker}",
                fontWeight = FontWeight.Bold,
                color = if (isDark) TextPrimaryDark else LightInk,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Số dư thanh toán: ${CurrencyFormatter.formatVnd(checkingBalance)}",
                    style = TextStyle(
                        fontSize = 12.sp,
                        color = if (isDark) CosmicEmeraldText else Color(0xFF059669),
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                )
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = onAmountChanged,
                    label = { Text("Số tiền đầu tư (VND)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = if (isDark) cosmicOutlinedTextFieldColors() else OutlinedTextFieldDefaults.colors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf(1_000_000L, 5_000_000L, 10_000_000L)) { amt ->
                        SuggestionChip(
                            onClick = { onAmountChanged(amt.toString()) },
                            label = {
                                Text(
                                    CurrencyFormatter.formatVnd(amt),
                                    style = TextStyle(fontSize = 11.sp, fontFeatureSettings = "tnum"),
                                )
                            },
                        )
                    }
                }
                if (parsed > 0L) {
                    Text(
                        text = "Lợi nhuận dự kiến 1 năm (+${product.expectedAnnualReturn}%): +${CurrencyFormatter.formatVnd(expected1YearProfit)}",
                        style = TextStyle(
                            fontSize = 12.sp,
                            color = if (isDark) CosmicAmberGold else GoldVip,
                            fontWeight = FontWeight.Medium,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                }
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = if (isDark) CosmicCrimsonAlert else Color(0xFFEF4444),
                        fontSize = 12.sp,
                    )
                }
            }
        },
        confirmButton = {
            if (isDark) {
                Surface(
                    onClick = {
                        if (!isSubmitting && parsed >= product.minInvestment) onConfirm()
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Transparent,
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(listOf(ChampagneMetallicStart, ChampagneMetallicEnd)),
                            )
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                    ) {
                        Text(
                            if (isSubmitting) "Đang xử lý..." else "Xác nhận đầu tư",
                            fontWeight = FontWeight.Bold,
                            color = TextOnChampagne,
                        )
                    }
                }
            } else {
                Button(
                    onClick = onConfirm,
                    enabled = !isSubmitting && parsed >= product.minInvestment,
                    colors = ButtonDefaults.buttonColors(containerColor = LightRoyal, contentColor = Color.White),
                ) {
                    Text(if (isSubmitting) "Đang xử lý..." else "Xác nhận đầu tư", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Hủy", color = if (isDark) TextSecondaryDark else LightInk)
            }
        },
    )
}
