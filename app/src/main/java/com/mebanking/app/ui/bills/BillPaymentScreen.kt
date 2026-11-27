package com.mebanking.app.ui.bills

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.Bill
import com.mebanking.app.domain.model.BillType
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.common.label
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Light-First Private Banking Palette
private val IceGrayBg = Color(0xFFF1F5F9)
private val SegmentedBg = Color(0xFFE2E8F0)
private val CardBorder = Color(0xFFE2E8F0)
private val RoyalNavy = Color(0xFF1E3A8A)
private val MidnightSlate = Color(0xFF0F172A)
private val CoolGray = Color(0xFF64748B)
private val SoftBlueTint = Color(0xFFEFF6FF)
private val BadgeAmberBg = Color(0xFFFEF3C7)
private val BadgeAmberText = Color(0xFFD97706)
private val UnpaidOrangeBg = Color(0xFFFFEDD5)
private val UnpaidOrangeText = Color(0xFFC2410C)

@Composable
fun BillPaymentScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BillPaymentViewModel = run {
        val app = LocalContext.current.applicationContext as MEbankingApplication
        viewModel(factory = app.container.viewModelFactory)
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    BillPaymentContent(
        uiState = uiState,
        onBack = onBack,
        onTabSelected = viewModel::onTabSelected,
        onBillSelected = viewModel::onBillSelected,
        onAccountSelected = viewModel::onAccountSelected,
        onPayBill = viewModel::initiateBillPayment,
        onTelcoSelected = viewModel::onTelcoSelected,
        onDenominationSelected = viewModel::onDenominationSelected,
        onPhoneNumberChanged = viewModel::onPhoneNumberChanged,
        onFillMyPhone = viewModel::onFillMyPhone,
        onTopup = viewModel::initiateTopup,
        onSearchCustomerCodeChanged = viewModel::onSearchCustomerCodeChanged,
        onSearchCategoryChanged = viewModel::onSearchCategoryChanged,
        onLookupBill = viewModel::onLookupBill,
        onVerifyOtp = viewModel::onVerifyOtp,
        onResendOtp = viewModel::onResendOtp,
        onDismissOtp = viewModel::dismissOtpDialog,
        onDismissReceipt = viewModel::dismissReceipt,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillPaymentContent(
    uiState: BillPaymentUiState,
    onBack: () -> Unit,
    onTabSelected: (BillHubTab) -> Unit,
    onBillSelected: (Long) -> Unit,
    onAccountSelected: (Long) -> Unit,
    onPayBill: () -> Unit,
    onTelcoSelected: (Int) -> Unit,
    onDenominationSelected: (Long) -> Unit,
    onPhoneNumberChanged: (String) -> Unit,
    onFillMyPhone: () -> Unit,
    onTopup: () -> Unit,
    onSearchCustomerCodeChanged: (String) -> Unit,
    onSearchCategoryChanged: (BillType) -> Unit,
    onLookupBill: () -> Unit,
    onVerifyOtp: (String) -> Unit,
    onResendOtp: () -> Unit,
    onDismissOtp: () -> Unit,
    onDismissReceipt: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    modifier: Modifier = Modifier,
) {
    var showAccountSheet by remember { mutableStateOf(false) }

    // Only checking accounts are eligible for utility & topup payments
    val checkingAccounts = remember(uiState.accounts) {
        val checking = uiState.accounts.filter { it.accountType == AccountType.CHECKING }
        checking.ifEmpty { uiState.accounts }
    }
    val activeAccount = remember(checkingAccounts, uiState.selectedAccountId) {
        checkingAccounts.firstOrNull { it.id == uiState.selectedAccountId } ?: checkingAccounts.firstOrNull()
    }

    LaunchedEffect(checkingAccounts, uiState.selectedAccountId) {
        val currentIsChecking = checkingAccounts.any { it.id == uiState.selectedAccountId }
        if (!currentIsChecking && checkingAccounts.isNotEmpty()) {
            onAccountSelected(checkingAccounts.first().id)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = IceGrayBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column(modifier = Modifier.background(Color.White)) {
                TopAppBar(
                    title = {
                        Text(
                            text = "Tiện ích & Nạp tiền ĐT",
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = MidnightSlate,
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Quay lại",
                                tint = MidnightSlate,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White,
                    ),
                )

                // Segmented Control Tab Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SegmentedBg,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            BillHubTab.values().forEach { tab ->
                                val isSelected = uiState.selectedTab == tab
                                val tabLabel = when (tab) {
                                    BillHubTab.UTILITIES -> "Hóa đơn"
                                    BillHubTab.TOPUP -> "Nạp ĐT"
                                    BillHubTab.HISTORY -> "Lịch sử"
                                }
                                Surface(
                                    onClick = { onTabSelected(tab) },
                                    shape = RoundedCornerShape(11.dp),
                                    color = if (isSelected) Color.White else Color.Transparent,
                                    shadowElevation = if (isSelected) 2.dp else 0.dp,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 9.dp, horizontal = 6.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = tabLabel,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 13.5.sp,
                                            color = if (isSelected) MidnightSlate else CoolGray,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                        if (tab == BillHubTab.UTILITIES && uiState.unpaidBills.isNotEmpty()) {
                                            Spacer(Modifier.width(5.dp))
                                            Surface(
                                                shape = CircleShape,
                                                color = UnpaidOrangeBg,
                                            ) {
                                                Text(
                                                    text = "${uiState.unpaidBills.size}",
                                                    color = UnpaidOrangeText,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                                )
                                            }
                                        } else if (tab == BillHubTab.TOPUP) {
                                            Spacer(Modifier.width(5.dp))
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = BadgeAmberBg,
                                            ) {
                                                Text(
                                                    text = "-5%",
                                                    color = BadgeAmberText,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(color = CardBorder, thickness = 0.8.dp)
            }
        },
        bottomBar = {
            if (!uiState.isLoading && uiState.selectedTab != BillHubTab.HISTORY) {
                StickyPaymentBottomBar(
                    activeAccount = activeAccount,
                    onOpenAccountPicker = { showAccountSheet = true },
                    ctaText = when (uiState.selectedTab) {
                        BillHubTab.UTILITIES -> {
                            val amountText = uiState.selectedBill?.let { CurrencyFormatter.formatVnd(it.amount) }
                            if (amountText.isNullOrBlank()) "Thanh toán hóa đơn" else "Thanh toán • $amountText"
                        }
                        BillHubTab.TOPUP -> "Nạp ngay • ${CurrencyFormatter.formatVnd(uiState.topupFinalAmount)}"
                        BillHubTab.HISTORY -> ""
                    },
                    ctaEnabled = when (uiState.selectedTab) {
                        BillHubTab.UTILITIES -> uiState.canPay
                        BillHubTab.TOPUP -> uiState.canTopup
                        BillHubTab.HISTORY -> false
                    },
                    isSubmitting = uiState.isSubmitting,
                    onCtaClick = {
                        when (uiState.selectedTab) {
                            BillHubTab.UTILITIES -> onPayBill()
                            BillHubTab.TOPUP -> onTopup()
                            BillHubTab.HISTORY -> Unit
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(IceGrayBg),
        ) {
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = RoyalNavy)
                }
            } else {
                when (uiState.selectedTab) {
                    BillHubTab.UTILITIES -> UtilitiesTabContent(
                        uiState = uiState,
                        onBillSelected = onBillSelected,
                        onSearchCustomerCodeChanged = onSearchCustomerCodeChanged,
                        onSearchCategoryChanged = onSearchCategoryChanged,
                        onLookupBill = onLookupBill,
                    )
                    BillHubTab.TOPUP -> TopupTabContent(
                        uiState = uiState,
                        onTelcoSelected = onTelcoSelected,
                        onDenominationSelected = onDenominationSelected,
                        onPhoneNumberChanged = onPhoneNumberChanged,
                        onFillMyPhone = onFillMyPhone,
                    )
                    BillHubTab.HISTORY -> HistoryTabContent(
                        paidBills = uiState.paidBills,
                    )
                }
            }
        }
    }

    // Compact Source Account Picker Bottom Sheet
    if (showAccountSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAccountSheet = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Chọn tài khoản thanh toán nguồn",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MidnightSlate,
                )
                Text(
                    text = "Chỉ tài khoản thanh toán hỗ trợ trích nợ hóa đơn tự động",
                    fontSize = 12.sp,
                    color = CoolGray,
                )
                Spacer(Modifier.height(4.dp))
                checkingAccounts.forEach { account ->
                    val isSelected = account.id == activeAccount?.id
                    Surface(
                        onClick = {
                            onAccountSelected(account.id)
                            showAccountSheet = false
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) SoftBlueTint else Color(0xFFF8FAFC),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) RoyalNavy else CardBorder,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) RoyalNavy else SoftBlueTint),
                            ) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Rounded.Check else Icons.Rounded.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else RoyalNavy,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = account.accountType.label(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MidnightSlate,
                                )
                                Text(
                                    text = account.accountNumber,
                                    fontSize = 12.sp,
                                    color = CoolGray,
                                )
                            }
                            Text(
                                text = CurrencyFormatter.formatVnd(account.balance),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = RoyalNavy,
                            )
                        }
                    }
                }
            }
        }
    }

    // Smart OTP Verification Dialog
    if (uiState.showOtpDialog) {
        BillOtpDialog(
            code = uiState.simulatedOtpCode,
            isVerifying = uiState.isVerifyingOtp,
            errorMessage = uiState.otpErrorMessage,
            onVerify = onVerifyOtp,
            onResend = onResendOtp,
            onDismiss = onDismissOtp,
        )
    }

    // Digital Luxury Receipt Modal
    uiState.receipt?.let { receipt ->
        BillReceiptModal(
            receipt = receipt,
            onDismiss = onDismissReceipt,
        )
    }
}

@Composable
private fun StickyPaymentBottomBar(
    activeAccount: Account?,
    onOpenAccountPicker: () -> Unit,
    ctaText: String,
    ctaEnabled: Boolean,
    isSubmitting: Boolean,
    onCtaClick: () -> Unit,
) {
    Surface(
        color = Color.White,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            HorizontalDivider(color = CardBorder, thickness = 0.8.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Single-line Compact Account Selector
                Surface(
                    onClick = onOpenAccountPicker,
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = RoyalNavy,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        val tail = activeAccount?.accountNumber?.takeLast(4) ?: "6789"
                        val balanceText = activeAccount?.let { CurrencyFormatter.formatVnd(it.balance) } ?: "0 ₫"
                        Text(
                            text = "Tài khoản thanh toán (••$tail)  |  Số dư: $balanceText",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MidnightSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Đổi tài khoản",
                            tint = CoolGray,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                // Sticky Royal Navy CTA Button (No trailing lightning icon)
                Button(
                    onClick = onCtaClick,
                    enabled = ctaEnabled,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalNavy,
                        contentColor = Color.White,
                        disabledContainerColor = RoyalNavy.copy(alpha = 0.35f),
                        disabledContentColor = Color.White.copy(alpha = 0.75f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            text = ctaText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UtilitiesTabContent(
    uiState: BillPaymentUiState,
    onBillSelected: (Long) -> Unit,
    onSearchCustomerCodeChanged: (String) -> Unit,
    onSearchCategoryChanged: (BillType) -> Unit,
    onLookupBill: () -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // 1. PRIORITY FIRST: Unpaid Bills (1-tap payment without scrolling)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Hóa đơn cần thanh toán",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MidnightSlate,
                )
                Text(
                    text = "${uiState.unpaidBills.size} hóa đơn",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = CoolGray,
                )
            }
        }

        if (uiState.unpaidBills.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(SoftBlueTint),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Celebration,
                                contentDescription = null,
                                tint = RoyalNavy,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Tuyệt vời! Không có hóa đơn nợ cước",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MidnightSlate,
                        )
                        Text(
                            text = "Toàn bộ tiền điện, nước và internet của bạn đã được thanh toán.",
                            fontSize = 12.sp,
                            color = CoolGray,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            items(uiState.unpaidBills, key = { "bill-${it.id}" }) { bill ->
                LuxuryBillCard(
                    bill = bill,
                    isSelected = uiState.selectedBillId == bill.id,
                    onClick = { onBillSelected(bill.id) },
                )
            }
        }

        // 2. Unified "Thanh toán hóa đơn mới" Block (4 Uniform Icons + 48dp Compact Lookup)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Thanh toán hóa đơn mới",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MidnightSlate,
                    )
                    Spacer(Modifier.height(12.dp))

                    // 4 Uniform Icons (#EFF6FF circle + #1E3A8A icon stroke)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        CategoryShortcutItem(
                            icon = Icons.Rounded.Bolt,
                            title = "Điện EVN",
                            isSelected = uiState.searchCategory == BillType.ELECTRICITY,
                            onClick = { onSearchCategoryChanged(BillType.ELECTRICITY) },
                        )
                        CategoryShortcutItem(
                            icon = Icons.Rounded.WaterDrop,
                            title = "Nước sạch",
                            isSelected = uiState.searchCategory == BillType.WATER,
                            onClick = { onSearchCategoryChanged(BillType.WATER) },
                        )
                        CategoryShortcutItem(
                            icon = Icons.Rounded.Language,
                            title = "Internet/Cáp",
                            isSelected = uiState.searchCategory == BillType.INTERNET,
                            onClick = { onSearchCategoryChanged(BillType.INTERNET) },
                        )
                        CategoryShortcutItem(
                            icon = Icons.Rounded.School,
                            title = "Học phí",
                            isSelected = uiState.searchCategory == BillType.PHONE,
                            onClick = { onSearchCategoryChanged(BillType.PHONE) },
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    val dynamicHint = when (uiState.searchCategory) {
                        BillType.ELECTRICITY -> "Nhập mã PE..."
                        BillType.WATER -> "Nhập mã danh bộ (PE0100...)"
                        BillType.INTERNET -> "Nhập mã hợp đồng FTTH..."
                        BillType.PHONE -> "Nhập mã sinh viên / VNPAY..."
                    }
                    val hasCode = uiState.searchCustomerCode.isNotBlank()

                    // Compact 48dp Input + Lookup Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (hasCode) RoyalNavy else Color(0xFFCBD5E1),
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = CoolGray,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    if (uiState.searchCustomerCode.isEmpty()) {
                                        Text(
                                            text = dynamicHint,
                                            fontSize = 13.sp,
                                            color = CoolGray,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    BasicTextField(
                                        value = uiState.searchCustomerCode,
                                        onValueChange = onSearchCustomerCodeChanged,
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MidnightSlate,
                                        ),
                                        cursorBrush = SolidColor(RoyalNavy),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = onLookupBill,
                            enabled = !uiState.isSearchingBill && hasCode,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (hasCode) RoyalNavy else SoftBlueTint,
                                contentColor = if (hasCode) Color.White else RoyalNavy,
                                disabledContainerColor = SoftBlueTint,
                                disabledContentColor = RoyalNavy,
                            ),
                            modifier = Modifier.height(48.dp),
                        ) {
                            if (uiState.isSearchingBill) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = RoyalNavy,
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Text(
                                    text = "Tra cứu",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopupTabContent(
    uiState: BillPaymentUiState,
    onTelcoSelected: (Int) -> Unit,
    onDenominationSelected: (Long) -> Unit,
    onPhoneNumberChanged: (String) -> Unit,
    onFillMyPhone: () -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // VIP Cashback Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(RoyalNavy, Color(0xFF2563EB))
                        )
                    )
                    .padding(16.dp),
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = null,
                            tint = Color(0xFFFDE68A),
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "ĐẶC QUYỀN VIP TOPUP",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFDE68A),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Nạp điện thoại siêu tốc • Hoàn tiền đến 5%",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White,
                    )
                    Text(
                        text = "Chiết khấu trừ trực tiếp vào số tiền thanh toán.",
                        fontSize = 11.5.sp,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
            }
        }

        // Phone Number Input Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, CardBorder),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "SỐ ĐIỆN THOẠI NHẬN TIỀN",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoolGray,
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SoftBlueTint,
                            modifier = Modifier.clickable(onClick = onFillMyPhone),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhoneAndroid,
                                    contentDescription = null,
                                    tint = RoyalNavy,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "SĐT của tôi",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalNavy,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = uiState.phoneNumber,
                        onValueChange = onPhoneNumberChanged,
                        placeholder = { Text("09xx xxx xxx", color = CoolGray) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalNavy,
                            unfocusedBorderColor = CardBorder,
                            focusedTextColor = MidnightSlate,
                            unfocusedTextColor = MidnightSlate,
                        ),
                    )
                    if (uiState.phoneErrorMessage != null) {
                        Text(
                            text = uiState.phoneErrorMessage,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }

        // Select Telco Provider
        item {
            Text(
                text = "Chọn nhà mạng viễn thông",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MidnightSlate,
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(uiState.telcoProviders.indices.toList()) { index ->
                    val telco = uiState.telcoProviders[index]
                    val isSelected = index == uiState.selectedTelcoIndex
                    val (monogram, brandColor) = telcoBrandVisuals(telco.shortName)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) SoftBlueTint else Color.White,
                        border = BorderStroke(
                            if (isSelected) 1.5.dp else 1.dp,
                            if (isSelected) RoyalNavy else CardBorder,
                        ),
                        modifier = Modifier
                            .width(128.dp)
                            .clickable { onTelcoSelected(index) },
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(brandColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = monogram,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = brandColor,
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = telco.shortName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MidnightSlate,
                            )
                            Spacer(Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = BadgeAmberBg,
                            ) {
                                Text(
                                    text = telco.discountLabel,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BadgeAmberText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Denominations Grid
        item {
            Text(
                text = "Chọn mệnh giá nạp",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MidnightSlate,
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val chunked = uiState.denominationPresets.chunked(3)
                chunked.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowItems.forEach { denom ->
                            val isSelected = uiState.selectedDenomination == denom
                            val discount = (denom * uiState.selectedTelco.discountPercent).toLong()
                            val payAmount = denom - discount
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) SoftBlueTint else Color.White,
                                border = BorderStroke(
                                    if (isSelected) 1.5.dp else 1.dp,
                                    if (isSelected) RoyalNavy else CardBorder,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onDenominationSelected(denom) },
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = CurrencyFormatter.formatVnd(denom),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = if (isSelected) RoyalNavy else MidnightSlate,
                                    )
                                    Text(
                                        text = "Trả: ${CurrencyFormatter.formatVnd(payAmount)}",
                                        fontSize = 10.sp,
                                        color = CoolGray,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Price Summary
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, CardBorder),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Mệnh giá gốc:", fontSize = 13.sp, color = CoolGray)
                        Text(CurrencyFormatter.formatVnd(uiState.selectedDenomination), fontSize = 13.sp, color = MidnightSlate)
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Chiết khấu hoàn tiền:", fontSize = 13.sp, color = Color(0xFF059669))
                        Text(
                            "-${CurrencyFormatter.formatVnd(uiState.topupDiscountAmount)} (${uiState.selectedTelco.discountLabel})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF059669),
                        )
                    }
                    HorizontalDivider(Modifier.padding(vertical = 10.dp), color = CardBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("TỔNG TIỀN THANH TOÁN:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MidnightSlate)
                        Text(
                            text = CurrencyFormatter.formatVnd(uiState.topupFinalAmount),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = RoyalNavy,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryTabContent(paidBills: List<Bill>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Text(
                text = "Lịch sử hóa đơn đã thanh toán",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MidnightSlate,
            )
        }
        if (paidBills.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(SoftBlueTint),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = RoyalNavy,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Chưa có giao dịch hóa đơn nào",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MidnightSlate,
                        )
                        Text(
                            text = "Các hóa đơn đã thanh toán thành công sẽ hiển thị ở đây.",
                            fontSize = 12.sp,
                            color = CoolGray,
                        )
                    }
                }
            }
        } else {
            items(paidBills, key = { "paid-${it.id}" }) { bill ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val (billIcon, billTint, billBg) = billTypeVisuals(bill.billType)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(billBg),
                        ) {
                            Icon(
                                imageVector = billIcon,
                                contentDescription = null,
                                tint = billTint,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bill.provider,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MidnightSlate,
                            )
                            Text(
                                text = "Đã thanh toán: ${bill.paidAt?.let(::formatDate) ?: "Thành công"}",
                                fontSize = 11.sp,
                                color = CoolGray,
                            )
                        }
                        Text(
                            text = CurrencyFormatter.formatVnd(bill.amount),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MidnightSlate,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryShortcutItem(
    icon: ImageVector,
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
    ) {
        // Uniform circle #EFF6FF & icon stroke #1E3A8A across all 4 items
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(SoftBlueTint)
                .border(
                    width = if (isSelected) 1.5.dp else 0.8.dp,
                    color = if (isSelected) RoyalNavy else Color(0xFFDBEAFE),
                    shape = CircleShape,
                ),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = RoyalNavy,
                modifier = Modifier.size(21.dp),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) RoyalNavy else MidnightSlate,
        )
    }
}

@Composable
private fun LuxuryBillCard(
    bill: Bill,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val customerCode = remember(bill.id, bill.provider, bill.billType) {
        customerCodeForBill(bill)
    }
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) RoyalNavy else CardBorder,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    val (billIcon, billTint, billBg) = billTypeVisuals(bill.billType)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(billBg),
                    ) {
                        Icon(
                            imageVector = billIcon,
                            contentDescription = null,
                            tint = billTint,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = bill.provider,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MidnightSlate,
                        )
                        Text(
                            text = "${bill.provider.substringBefore(" •")} • $customerCode",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = CoolGray,
                        )
                        Text(
                            text = "Hạn đóng: ${formatDate(bill.dueDate)}",
                            fontSize = 11.sp,
                            color = CoolGray,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = UnpaidOrangeBg,
                ) {
                    Text(
                        text = "CHƯA ĐÓNG",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = UnpaidOrangeText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            HorizontalDivider(Modifier.padding(vertical = 12.dp), color = CardBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Số tiền cước:",
                    fontSize = 12.5.sp,
                    color = CoolGray,
                )
                Text(
                    text = CurrencyFormatter.formatVnd(bill.amount),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    color = if (isSelected) RoyalNavy else MidnightSlate,
                )
            }
        }
    }
}

private fun customerCodeForBill(bill: Bill): String {
    if (bill.provider.contains("Mã ")) {
        return bill.provider.substringAfter("Mã ").trim()
    }
    return when (bill.billType) {
        BillType.WATER -> "PE010029384"
        BillType.ELECTRICITY -> "PE020084512"
        BillType.INTERNET -> "VNPT8829104"
        BillType.PHONE -> "VP20260018"
    }
}

@Composable
private fun BillOtpDialog(
    code: String,
    isVerifying: Boolean,
    errorMessage: String?,
    onVerify: (String) -> Unit,
    onResend: () -> Unit,
    onDismiss: () -> Unit,
) {
    var otpInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(SoftBlueTint),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = RoyalNavy,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Xác thực Smart OTP 2FA",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MidnightSlate,
                )
                Text(
                    text = "Mã xác thực giao dịch an toàn",
                    fontSize = 12.sp,
                    color = CoolGray,
                )
            }
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RoyalNavy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { otpInput = code },
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "MÃ XÁC THỰC SIMULATOR (CHẠM ĐỂ ĐIỀN)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFBFDBFE),
                        )
                        Text(
                            text = code,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            color = Color.White,
                            letterSpacing = 4.sp,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                OutlinedTextField(
                    value = otpInput,
                    onValueChange = { if (it.length <= 6) otpInput = it },
                    label = { Text("Nhập mã OTP 6 số") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalNavy,
                        unfocusedBorderColor = CardBorder,
                    ),
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onVerify(otpInput.ifBlank { code }) },
                enabled = !isVerifying,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy),
                shape = RoundedCornerShape(12.dp),
            ) {
                if (isVerifying) {
                    CircularProgressIndicator(Modifier.size(18.dp), color = Color.White)
                } else {
                    Text("Xác nhận", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = CoolGray)
            }
        },
    )
}

@Composable
private fun BillReceiptModal(
    receipt: BillReceiptData,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Hoàn tất", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
            }
        },
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD1FAE5)),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color(0xFF065F46),
                        modifier = Modifier.size(30.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = receipt.title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = MidnightSlate,
                )
                Text(
                    text = "Mã tham chiếu: ${receipt.referenceCode}",
                    fontSize = 11.sp,
                    color = CoolGray,
                )
            }
        },
        text = {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "SỐ TIỀN THANH TOÁN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoolGray,
                    )
                    Text(
                        text = CurrencyFormatter.formatVnd(receipt.finalAmount),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        color = RoyalNavy,
                    )
                    if (receipt.discountAmount > 0L) {
                        Text(
                            text = "Đã hoàn tiền VIP: -${CurrencyFormatter.formatVnd(receipt.discountAmount)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF059669),
                        )
                    }

                    HorizontalDivider(Modifier.padding(vertical = 10.dp), color = CardBorder)

                    ReceiptDetailRow("Dịch vụ:", receipt.subtitle)
                    ReceiptDetailRow("Tài khoản trích nợ:", receipt.fromAccountNumber)
                    ReceiptDetailRow("Số dư khả dụng mới:", CurrencyFormatter.formatVnd(receipt.newBalance))
                    ReceiptDetailRow("Thời gian:", formatDate(receipt.timestamp))
                    ReceiptDetailRow("Bảo chứng giao dịch:", "MEbanking Verified")
                }
            }
        },
    )
}

private fun billTypeVisuals(type: BillType): Triple<ImageVector, Color, Color> = when (type) {
    BillType.ELECTRICITY -> Triple(Icons.Rounded.Bolt, RoyalNavy, SoftBlueTint)
    BillType.WATER -> Triple(Icons.Rounded.WaterDrop, RoyalNavy, SoftBlueTint)
    BillType.INTERNET -> Triple(Icons.Rounded.Language, RoyalNavy, SoftBlueTint)
    BillType.PHONE -> Triple(Icons.Rounded.PhoneAndroid, RoyalNavy, SoftBlueTint)
}

@Composable
private fun ReceiptDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, fontSize = 11.sp, color = CoolGray)
        Text(text = value, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MidnightSlate)
    }
}

private fun formatDate(timestamp: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
    if (cal.get(Calendar.YEAR) < 2026) {
        cal.set(Calendar.YEAR, 2026)
    }
    return SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("vi-VN")).format(cal.time)
}

private fun telcoBrandVisuals(shortName: String): Pair<String, Color> = when {
    shortName.contains("VIETTEL", ignoreCase = true) -> "VT" to Color(0xFFEE0033)
    shortName.contains("MOBI", ignoreCase = true) -> "MF" to Color(0xFF0068B7)
    shortName.contains("VINA", ignoreCase = true) -> "VN" to Color(0xFF0095D9)
    shortName.contains("VIETNAMOBILE", ignoreCase = true) -> "VM" to Color(0xFFFF6B00)
    else -> shortName.take(2).uppercase() to RoyalNavy
}
