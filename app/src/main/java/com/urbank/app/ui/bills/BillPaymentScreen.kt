package com.urbank.app.ui.bills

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
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Check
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import com.urbank.app.ui.common.FaceVerificationDialog
import com.urbank.app.ui.common.OtpVerificationDialog
import com.urbank.app.ui.theme.cosmicSwitchColors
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
import com.urbank.app.UrBankApplication
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.model.Bill
import com.urbank.app.domain.model.BillType
import com.urbank.app.domain.util.CurrencyFormatter
import com.urbank.app.ui.common.label
import com.urbank.app.ui.theme.ChampagneMetallicGradient
import com.urbank.app.ui.theme.ChampagneMetallicStart
import com.urbank.app.ui.theme.ChampagneRose
import com.urbank.app.ui.theme.CosmicActionGradient
import com.urbank.app.ui.theme.CosmicAmberGold
import com.urbank.app.ui.theme.CosmicBorderActive
import com.urbank.app.ui.theme.CosmicBorderSubtle
import com.urbank.app.ui.theme.CosmicCardSolid
import com.urbank.app.ui.theme.CosmicCardSurface
import com.urbank.app.ui.theme.CosmicControlBg
import com.urbank.app.ui.theme.CosmicCrimsonAlert
import com.urbank.app.ui.theme.CosmicEmeraldBg
import com.urbank.app.ui.theme.CosmicEmeraldText
import com.urbank.app.ui.theme.CosmicInputBg
import com.urbank.app.ui.theme.CosmicNebulaBackground
import com.urbank.app.ui.theme.CosmicTopBar
import com.urbank.app.ui.theme.IceMist
import com.urbank.app.ui.theme.PlatinumIce
import com.urbank.app.ui.theme.SapphireGlow
import com.urbank.app.ui.theme.TextOnChampagne
import com.urbank.app.ui.theme.TextPlaceholderDark
import com.urbank.app.ui.theme.TextPrimaryDark
import com.urbank.app.ui.theme.TextSecondaryDark
import com.urbank.app.ui.theme.cosmicOutlinedTextFieldColors
import com.urbank.app.ui.theme.rememberIsDarkTheme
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
private val BadgeAmberText = Color(0xFFB45309)
private val UnpaidOrangeBg = Color(0xFFFFEDD5)
private val UnpaidOrangeText = Color(0xFFC2410C)

@Composable
fun MobileTopUpScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BillPaymentViewModel = run {
        val app = LocalContext.current.applicationContext as UrBankApplication
        viewModel(factory = app.container.viewModelFactory)
    },
) {
    LaunchedEffect(Unit) {
        viewModel.onTabSelected(BillHubTab.TOPUP)
    }
    BillPaymentScreen(
        onBack = onBack,
        modifier = modifier,
        viewModel = viewModel,
    )
}

@Composable
fun BillPaymentScreen(
    onBack: () -> Unit,
    onGoHome: () -> Unit = onBack,
    modifier: Modifier = Modifier,
    viewModel: BillPaymentViewModel = run {
        val app = LocalContext.current.applicationContext as UrBankApplication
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
        onSelectSavedCode = viewModel::onSelectSavedCode,
        onToggleAutoDebit = viewModel::onToggleAutoDebit,
        onVerifyOtp = viewModel::onVerifyOtp,
        onResendOtp = viewModel::onResendOtp,
        onDismissOtp = viewModel::dismissOtpDialog,
        onVerifyFace = viewModel::onVerifyFace,
        onVerifyFaceWithPin = viewModel::onVerifyFaceWithPin,
        onDismissFace = viewModel::dismissFaceDialog,
        onSaveReceiptTemplate = viewModel::saveTemplateFromReceipt,
        onDismissReceipt = viewModel::dismissReceipt,
        onPaymentMethodSelected = viewModel::onPaymentMethodSelected,
        onVnPaySandboxConfirmed = viewModel::onVnPaySandboxConfirmed,
        onDismissVnPaySandbox = viewModel::dismissVnPaySandboxSheet,
        onGoHome = onGoHome,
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
    onSelectSavedCode: (SavedBillCode) -> Unit = {},
    onToggleAutoDebit: (String) -> Unit = {},
    onVerifyOtp: (String) -> Unit,
    onResendOtp: () -> Unit,
    onDismissOtp: () -> Unit,
    onVerifyFace: () -> Unit = {},
    onVerifyFaceWithPin: (String) -> Unit = { _ -> onVerifyFace() },
    onDismissFace: () -> Unit = {},
    onSaveReceiptTemplate: () -> Unit = {},
    onDismissReceipt: () -> Unit,
    onPaymentMethodSelected: (BillPaymentMethod) -> Unit = {},
    onVnPaySandboxConfirmed: (String) -> Unit = {},
    onDismissVnPaySandbox: () -> Unit = {},
    onGoHome: () -> Unit = onBack,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    modifier: Modifier = Modifier,
) {
    var showAccountSheet by remember { mutableStateOf(false) }
    val isDark = rememberIsDarkTheme()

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

    Box(modifier = modifier.fillMaxSize()) {
        if (isDark) {
            CosmicNebulaBackground(modifier = Modifier.fillMaxSize())
        }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (isDark) Color.Transparent else IceGrayBg,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Column(
                    modifier = Modifier.background(if (isDark) Color.Transparent else Color.White),
                ) {
                    if (isDark) {
                        CosmicTopBar(
                            title = "Tiện ích & Nạp tiền ĐT",
                            onBack = onBack,
                        )
                    } else {
                        TopAppBar(
                            title = {
                                Text(
                                    text = "Tiện ích & Nạp tiền ĐT",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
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
                    }

                    // Segmented Control Tab Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 12.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isDark) CosmicCardSolid else SegmentedBg,
                            border = if (isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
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
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .then(
                                                when {
                                                    isDark && isSelected -> Modifier.background(ChampagneMetallicGradient)
                                                    !isDark && isSelected -> Modifier.background(Color.White)
                                                    else -> Modifier
                                                },
                                            )
                                            .clickable { onTabSelected(tab) },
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
                                                color = when {
                                                    isDark && isSelected -> TextOnChampagne
                                                    isDark -> TextSecondaryDark
                                                    isSelected -> MidnightSlate
                                                    else -> CoolGray
                                                },
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                            if (tab == BillHubTab.UTILITIES && uiState.unpaidBills.isNotEmpty()) {
                                                Spacer(Modifier.width(5.dp))
                                                Surface(
                                                    shape = CircleShape,
                                                    color = when {
                                                        isDark && isSelected -> TextOnChampagne.copy(alpha = 0.22f)
                                                        isDark -> CosmicCrimsonAlert.copy(alpha = 0.22f)
                                                        else -> UnpaidOrangeBg
                                                    },
                                                ) {
                                                    Text(
                                                        text = "${uiState.unpaidBills.size}",
                                                        color = when {
                                                            isDark && isSelected -> TextOnChampagne
                                                            isDark -> Color(0xFFFCA5A5)
                                                            else -> UnpaidOrangeText
                                                        },
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        style = TextStyle(fontFeatureSettings = "tnum"),
                                                        maxLines = 1,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                                    )
                                                }
                                            } else if (tab == BillHubTab.TOPUP) {
                                                Spacer(Modifier.width(5.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = when {
                                                        isDark && isSelected -> TextOnChampagne.copy(alpha = 0.18f)
                                                        isDark -> ChampagneRose.copy(alpha = 0.20f)
                                                        else -> BadgeAmberBg
                                                    },
                                                ) {
                                                    Text(
                                                        text = "-5%",
                                                        color = when {
                                                            isDark && isSelected -> TextOnChampagne
                                                            isDark -> CosmicAmberGold
                                                            else -> BadgeAmberText
                                                        },
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        style = TextStyle(fontFeatureSettings = "tnum"),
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
                    if (!isDark) {
                        HorizontalDivider(color = CardBorder, thickness = 0.8.dp)
                    }
                }
            },
            bottomBar = {
                if (!uiState.isLoading && uiState.selectedTab != BillHubTab.HISTORY) {
                    StickyPaymentFooter(
                        activeAccount = activeAccount,
                        onOpenAccountPicker = { showAccountSheet = true },
                        ctaText = when (uiState.selectedTab) {
                            BillHubTab.UTILITIES -> {
                                val amountText = uiState.selectedBill?.let { CurrencyFormatter.formatVnd(it.amount) }
                                val prefix = if (uiState.paymentMethod == BillPaymentMethod.VNPAY_SANDBOX) "Thanh toán VNPay" else "Thanh toán"
                                if (amountText.isNullOrBlank()) "Thanh toán hóa đơn" else "$prefix • $amountText"
                            }
                            BillHubTab.TOPUP -> {
                                val prefix = if (uiState.paymentMethod == BillPaymentMethod.VNPAY_SANDBOX) "Nạp qua VNPay" else "Nạp ngay"
                                "$prefix • ${CurrencyFormatter.formatVnd(uiState.topupFinalAmount)}"
                            }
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
                        paymentMethod = uiState.paymentMethod,
                        onPaymentMethodSelected = onPaymentMethodSelected,
                        isDark = isDark,
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .then(if (isDark) Modifier else Modifier.background(IceGrayBg)),
            ) {
                TopUpGuillocheBackdrop(isDark = isDark)

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = if (isDark) ChampagneRose else RoyalNavy)
                    }
                } else {
                    when (uiState.selectedTab) {
                        BillHubTab.UTILITIES -> UtilitiesTabContent(
                            uiState = uiState,
                            isDark = isDark,
                            onBillSelected = onBillSelected,
                            onSearchCustomerCodeChanged = onSearchCustomerCodeChanged,
                            onSearchCategoryChanged = onSearchCategoryChanged,
                            onLookupBill = onLookupBill,
                            onSelectSavedCode = onSelectSavedCode,
                            onToggleAutoDebit = onToggleAutoDebit,
                        )
                        BillHubTab.TOPUP -> TopupTabContent(
                            uiState = uiState,
                            isDark = isDark,
                            onTelcoSelected = onTelcoSelected,
                            onDenominationSelected = onDenominationSelected,
                            onPhoneNumberChanged = onPhoneNumberChanged,
                            onFillMyPhone = onFillMyPhone,
                        )
                        BillHubTab.HISTORY -> HistoryTabContent(
                            isDark = isDark,
                            paidBills = uiState.paidBills,
                        )
                    }
                }
            }
        }
    }

    // Compact Source Account Picker Bottom Sheet
    if (showAccountSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAccountSheet = false },
            containerColor = if (isDark) CosmicCardSolid else Color.White,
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
                    color = if (isDark) TextPrimaryDark else MidnightSlate,
                )
                Text(
                    text = "Chỉ tài khoản thanh toán hỗ trợ trích nợ hóa đơn tự động",
                    fontSize = 12.sp,
                    color = if (isDark) TextSecondaryDark else CoolGray,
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
                        color = when {
                            isDark && isSelected -> ChampagneRose.copy(alpha = 0.16f)
                            isDark -> CosmicInputBg
                            isSelected -> SoftBlueTint
                            else -> Color(0xFFF8FAFC)
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = when {
                                isDark && isSelected -> CosmicBorderActive
                                isDark -> CosmicBorderSubtle
                                isSelected -> RoyalNavy
                                else -> CardBorder
                            },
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
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            isDark && isSelected -> ChampagneRose
                                            isDark -> CosmicControlBg
                                            isSelected -> RoyalNavy
                                            else -> SoftBlueTint
                                        },
                                    ),
                            ) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Rounded.Check else Icons.Rounded.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = when {
                                        isDark && isSelected -> TextOnChampagne
                                        isDark -> ChampagneRose
                                        isSelected -> Color.White
                                        else -> RoyalNavy
                                    },
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = account.accountType.label(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isDark) TextPrimaryDark else MidnightSlate,
                                )
                                Text(
                                    text = account.accountNumber,
                                    fontSize = 12.sp,
                                    color = if (isDark) TextSecondaryDark else CoolGray,
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                )
                            }
                            Text(
                                text = CurrencyFormatter.formatVnd(account.balance),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (isDark) IceMist else RoyalNavy,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.showVnPaySandboxSheet) {
        val pendingAmount = uiState.facePendingAmount.takeIf { it > 0L }
            ?: if (uiState.selectedTab == BillHubTab.TOPUP) uiState.topupFinalAmount else (uiState.selectedBill?.amount ?: 0L)
        val orderDesc = if (uiState.selectedTab == BillHubTab.TOPUP) {
            "Nap DT ${uiState.selectedTelco.shortName} ${uiState.phoneNumber}"
        } else {
            val bill = uiState.selectedBill
            "Thanh toan ${bill?.provider ?: "Hoa don UrBank"}"
        }
        com.urbank.app.ui.common.PaymentGatewaySheet(
            amount = pendingAmount,
            orderDescription = orderDesc,
            initialMode = com.urbank.app.ui.common.SandboxGatewayMode.VNPAY_QR,
            orderType = "billpayment",
            onDismiss = onDismissVnPaySandbox,
            onGatewayConfirmed = { _, ref -> onVnPaySandboxConfirmed(ref) },
        )
    }

    if (uiState.showOtpDialog || uiState.showFaceDialog) {
        val pendingAmount = uiState.facePendingAmount.takeIf { it > 0L }
            ?: if (uiState.selectedTab == BillHubTab.TOPUP) uiState.topupFinalAmount else (uiState.selectedBill?.amount ?: 0L)
        com.urbank.app.ui.common.TransactionAuthSheet(
            transactionTitle = if (uiState.selectedTab == BillHubTab.TOPUP) {
                "Nạp tiền điện thoại"
            } else {
                "Thanh toán hóa đơn dịch vụ"
            },
            amount = pendingAmount,
            requiresBiometricFirst = uiState.showFaceDialog,
            simulatedOtpCode = uiState.simulatedOtpCode,
            isVerifying = uiState.isVerifyingOtp || uiState.isVerifyingFace || uiState.isSubmitting,
            errorMessage = uiState.otpErrorMessage ?: uiState.faceErrorMessage,
            reasonText = uiState.faceReasonMessage,
            onResendOtp = onResendOtp,
            onVerifyPinOrOtp = onVerifyOtp,
            onVerifyBiometricAndPin = onVerifyFaceWithPin,
            onDismiss = {
                onDismissOtp()
                onDismissFace()
            },
        )
    }

    // Unified Digital Luxury Receipt (E-Slip)
    val activeUnifiedReceipt = uiState.completedReceipt ?: uiState.receipt?.let { legacy ->
        com.urbank.app.ui.common.TransactionReceipt(
            transactionId = legacy.transactionId,
            referenceCode = legacy.referenceCode,
            amount = legacy.finalAmount,
            transactionType = legacy.title,
            fromAccountNumber = legacy.fromAccountNumber,
            toAccountNumber = legacy.subtitle,
            toAccountName = legacy.subtitle,
            timestamp = legacy.timestamp,
            note = legacy.subtitle,
        )
    }
    activeUnifiedReceipt?.let { receipt ->
        com.urbank.app.ui.common.ReceiptDialog(
            receipt = receipt,
            onDismiss = onDismissReceipt,
            onSaveTemplate = onSaveReceiptTemplate,
            onNewTransaction = onDismissReceipt,
            onGoHome = {
                onDismissReceipt()
                onGoHome()
            },
            saveTemplateLabel = if (uiState.selectedTab == BillHubTab.TOPUP) "Lưu SĐT mẫu" else "Lưu mã KH",
        )
    }
}

    // Legacy StickyPaymentBottomBar moved to StickyPaymentFooter in MobileTopUpComponents.kt

@Composable
private fun UtilitiesTabContent(
    uiState: BillPaymentUiState,
    isDark: Boolean,
    onBillSelected: (Long) -> Unit,
    onSearchCustomerCodeChanged: (String) -> Unit,
    onSearchCategoryChanged: (BillType) -> Unit,
    onLookupBill: () -> Unit,
    onSelectSavedCode: (SavedBillCode) -> Unit,
    onToggleAutoDebit: (String) -> Unit,
) {
    val primaryInk = if (isDark) TextPrimaryDark else MidnightSlate
    val secondaryInk = if (isDark) TextSecondaryDark else CoolGray
    val cardBg = if (isDark) CosmicCardSurface else Color.White
    val cardBorder = if (isDark) CosmicBorderSubtle else CardBorder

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
                    color = primaryInk,
                )
                Text(
                    text = "${uiState.unpaidBills.size} hóa đơn",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = secondaryInk,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            }
        }

        if (uiState.unpaidBills.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = BorderStroke(1.dp, cardBorder),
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
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isDark) CosmicControlBg.copy(alpha = 0.75f) else SoftBlueTint),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Celebration,
                                contentDescription = null,
                                tint = if (isDark) ChampagneRose else RoyalNavy,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Tuyệt vời! Không có hóa đơn nợ cước",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = primaryInk,
                        )
                        Text(
                            text = "Toàn bộ tiền điện, nước và internet của bạn đã được thanh toán.",
                            fontSize = 12.sp,
                            color = secondaryInk,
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
                    isDark = isDark,
                    onClick = { onBillSelected(bill.id) },
                )
            }
        }

        // 2. Unified "Thanh toán hóa đơn mới" Block
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                border = BorderStroke(1.dp, cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Thanh toán hóa đơn mới",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryInk,
                    )
                    Spacer(Modifier.height(12.dp))

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item {
                            CategoryShortcutItem(
                                icon = Icons.Rounded.Bolt,
                                title = "Điện EVN",
                                isSelected = uiState.searchCategory == BillType.ELECTRICITY,
                                isDark = isDark,
                                onClick = { onSearchCategoryChanged(BillType.ELECTRICITY) },
                            )
                        }
                        item {
                            CategoryShortcutItem(
                                icon = Icons.Rounded.WaterDrop,
                                title = "Nước sạch",
                                isSelected = uiState.searchCategory == BillType.WATER,
                                isDark = isDark,
                                onClick = { onSearchCategoryChanged(BillType.WATER) },
                            )
                        }
                        item {
                            CategoryShortcutItem(
                                icon = Icons.Rounded.Language,
                                title = "Internet/Cáp",
                                isSelected = uiState.searchCategory == BillType.INTERNET,
                                isDark = isDark,
                                onClick = { onSearchCategoryChanged(BillType.INTERNET) },
                            )
                        }
                        item {
                            CategoryShortcutItem(
                                icon = Icons.Rounded.Apartment,
                                title = "Chung cư",
                                isSelected = uiState.searchCategory == BillType.APARTMENT,
                                isDark = isDark,
                                onClick = { onSearchCategoryChanged(BillType.APARTMENT) },
                            )
                        }
                        item {
                            CategoryShortcutItem(
                                icon = Icons.Rounded.School,
                                title = "Học phí",
                                isSelected = uiState.searchCategory == BillType.PHONE,
                                isDark = isDark,
                                onClick = { onSearchCategoryChanged(BillType.PHONE) },
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    val dynamicHint = when (uiState.searchCategory) {
                        BillType.ELECTRICITY -> "Nhập mã PE..."
                        BillType.WATER -> "Nhập mã danh bộ (PE0100...)"
                        BillType.INTERNET -> "Nhập mã hợp đồng FTTH..."
                        BillType.PHONE -> "Nhập mã sinh viên / VNPAY..."
                        BillType.APARTMENT -> "Nhập mã căn hộ (VD: VHM-P1208)..."
                    }
                    val hasCode = uiState.searchCustomerCode.isNotBlank()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isDark) CosmicInputBg else Color(0xFFF8FAFC),
                            border = BorderStroke(
                                width = 1.dp,
                                color = when {
                                    isDark && hasCode -> ChampagneRose.copy(alpha = 0.70f)
                                    isDark -> ChampagneRose.copy(alpha = 0.25f)
                                    hasCode -> RoyalNavy
                                    else -> Color(0xFFCBD5E1)
                                },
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
                                    tint = if (isDark) ChampagneRose else CoolGray,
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
                                            color = if (isDark) TextPlaceholderDark else CoolGray,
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
                                            color = primaryInk,
                                        ),
                                        cursorBrush = SolidColor(if (isDark) ChampagneMetallicStart else RoyalNavy),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = onLookupBill,
                            enabled = !uiState.isSearchingBill && hasCode,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    isDark && hasCode -> ChampagneMetallicStart
                                    isDark -> CosmicControlBg
                                    hasCode -> RoyalNavy
                                    else -> SoftBlueTint
                                },
                                contentColor = when {
                                    isDark && hasCode -> TextOnChampagne
                                    isDark -> TextSecondaryDark
                                    hasCode -> Color.White
                                    else -> RoyalNavy
                                },
                                disabledContainerColor = if (isDark) CosmicControlBg else SoftBlueTint,
                                disabledContentColor = if (isDark) TextSecondaryDark else RoyalNavy,
                            ),
                            modifier = Modifier.height(48.dp),
                        ) {
                            if (uiState.isSearchingBill) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = if (isDark) TextOnChampagne else RoyalNavy,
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

                    if (uiState.savedCustomerCodes.isNotEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(
                            color = if (isDark) Color.White.copy(alpha = 0.06f) else CardBorder,
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoMode,
                                contentDescription = null,
                                tint = if (isDark) ChampagneRose else RoyalNavy,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Mã đã lưu & Thanh toán tự động (Auto-Debit)",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryInk,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.savedCustomerCodes.take(4).forEach { saved ->
                                Surface(
                                    onClick = { onSelectSavedCode(saved) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isDark) CosmicInputBg else Color(0xFFF8FAFC),
                                    border = BorderStroke(
                                        0.8.dp,
                                        if (isDark) CosmicBorderSubtle else CardBorder,
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${saved.label} • ${saved.code}",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = primaryInk,
                                            )
                                            Text(
                                                text = if (saved.autoDebitEnabled) {
                                                    "Auto-Debit hàng tháng đang bật • Chạm để tra cứu"
                                                } else {
                                                    "Chạm để tra cứu nhanh 1 chạm"
                                                },
                                                fontSize = 11.sp,
                                                color = if (saved.autoDebitEnabled) {
                                                    if (isDark) CosmicEmeraldText else Color(0xFF059669)
                                                } else {
                                                    secondaryInk
                                                },
                                            )
                                        }
                                        Switch(
                                            checked = saved.autoDebitEnabled,
                                            onCheckedChange = { onToggleAutoDebit(saved.code) },
                                            colors = if (isDark) {
                                                cosmicSwitchColors()
                                            } else {
                                                androidx.compose.material3.SwitchDefaults.colors(
                                                    checkedThumbColor = Color.White,
                                                    checkedTrackColor = RoyalNavy,
                                                )
                                            },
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
private fun TopupTabContent(
    uiState: BillPaymentUiState,
    isDark: Boolean,
    onTelcoSelected: (Int) -> Unit,
    onDenominationSelected: (Long) -> Unit,
    onPhoneNumberChanged: (String) -> Unit,
    onFillMyPhone: () -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            TopUpVipBanner(isDark = isDark)
        }

        item {
            PhoneInputCard(
                phoneNumber = uiState.phoneNumber,
                phoneErrorMessage = uiState.phoneErrorMessage,
                onPhoneNumberChanged = onPhoneNumberChanged,
                onFillMyPhone = onFillMyPhone,
                isDark = isDark,
            )
        }

        item {
            CarrierSelectorRow(
                telcoProviders = uiState.telcoProviders,
                selectedTelcoIndex = uiState.selectedTelcoIndex,
                onTelcoSelected = onTelcoSelected,
                isDark = isDark,
            )
        }

        item {
            DenominationGrid(
                denominations = uiState.denominationPresets,
                selectedDenomination = uiState.selectedDenomination,
                discountPercent = uiState.selectedTelco.discountPercent,
                onDenominationSelected = onDenominationSelected,
                isDark = isDark,
            )
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun HistoryTabContent(
    isDark: Boolean,
    paidBills: List<Bill>,
) {
    val primaryInk = if (isDark) TextPrimaryDark else MidnightSlate
    val secondaryInk = if (isDark) TextSecondaryDark else CoolGray
    val cardBg = if (isDark) CosmicCardSurface else Color.White
    val cardBorder = if (isDark) CosmicBorderSubtle else CardBorder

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
                color = primaryInk,
            )
        }
        if (paidBills.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = BorderStroke(1.dp, cardBorder),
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
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isDark) CosmicControlBg.copy(alpha = 0.75f) else SoftBlueTint),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = if (isDark) ChampagneRose else RoyalNavy,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Chưa có giao dịch hóa đơn nào",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = primaryInk,
                        )
                        Text(
                            text = "Các hóa đơn đã thanh toán thành công sẽ hiển thị ở đây.",
                            fontSize = 12.sp,
                            color = secondaryInk,
                        )
                    }
                }
            }
        } else {
            items(paidBills, key = { "paid-${it.id}" }) { bill ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val (billIcon, billTint, billBg) = billTypeVisuals(bill.billType, isDark)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(billBg)
                                .then(
                                    if (isDark) Modifier.border(1.dp, CosmicBorderSubtle, RoundedCornerShape(12.dp))
                                    else Modifier,
                                ),
                        ) {
                            Icon(
                                imageVector = billIcon,
                                contentDescription = null,
                                tint = billTint,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bill.provider,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = primaryInk,
                            )
                            Text(
                                text = "Đã thanh toán: ${bill.paidAt?.let(::formatDate) ?: "Thành công"}",
                                fontSize = 11.sp,
                                color = secondaryInk,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                        Text(
                            text = CurrencyFormatter.formatVnd(bill.amount),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (isDark) ChampagneMetallicStart else MidnightSlate,
                            style = TextStyle(fontFeatureSettings = "tnum"),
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
    isDark: Boolean,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    when {
                        isDark && isSelected -> ChampagneRose.copy(alpha = 0.22f)
                        isDark -> CosmicControlBg.copy(alpha = 0.75f)
                        else -> SoftBlueTint
                    },
                )
                .border(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = when {
                        isDark && isSelected -> CosmicBorderActive
                        isDark -> CosmicBorderSubtle
                        isSelected -> RoyalNavy
                        else -> Color(0xFFDBEAFE)
                    },
                    shape = RoundedCornerShape(14.dp),
                ),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isDark) (if (isSelected) ChampagneMetallicStart else ChampagneRose) else RoyalNavy,
                modifier = Modifier.size(21.dp),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = when {
                isDark && isSelected -> ChampagneRose
                isDark -> TextSecondaryDark
                isSelected -> RoyalNavy
                else -> MidnightSlate
            },
        )
    }
}

@Composable
private fun LuxuryBillCard(
    bill: Bill,
    isSelected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
) {
    val customerCode = remember(bill.id, bill.provider, bill.billType) {
        customerCodeForBill(bill)
    }
    val primaryInk = if (isDark) TextPrimaryDark else MidnightSlate
    val secondaryInk = if (isDark) TextSecondaryDark else CoolGray

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) CosmicCardSurface else Color.White,
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = when {
                isDark && isSelected -> CosmicBorderActive
                isDark -> CosmicBorderSubtle
                isSelected -> RoyalNavy
                else -> CardBorder
            },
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
                    val (billIcon, billTint, billBg) = billTypeVisuals(bill.billType, isDark)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(billBg)
                            .then(
                                if (isDark) Modifier.border(1.dp, CosmicBorderSubtle, RoundedCornerShape(12.dp))
                                else Modifier,
                            ),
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
                            color = primaryInk,
                        )
                        Text(
                            text = "${bill.provider.substringBefore(" •")} • $customerCode",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = secondaryInk,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                        Text(
                            text = "Hạn đóng: ${formatDate(bill.dueDate)}",
                            fontSize = 11.sp,
                            color = secondaryInk,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isDark) CosmicCrimsonAlert.copy(alpha = 0.20f) else UnpaidOrangeBg,
                    border = if (isDark) BorderStroke(0.8.dp, CosmicCrimsonAlert.copy(alpha = 0.4f)) else null,
                ) {
                    Text(
                        text = "CHƯA ĐÓNG",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFFFCA5A5) else UnpaidOrangeText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            HorizontalDivider(
                Modifier.padding(vertical = 12.dp),
                color = if (isDark) Color.White.copy(alpha = 0.06f) else CardBorder,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Số tiền cước:",
                    fontSize = 12.5.sp,
                    color = secondaryInk,
                )
                Text(
                    text = CurrencyFormatter.formatVnd(bill.amount),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    color = when {
                        isDark && isSelected -> ChampagneMetallicStart
                        isDark -> TextPrimaryDark
                        isSelected -> RoyalNavy
                        else -> MidnightSlate
                    },
                    style = TextStyle(fontFeatureSettings = "tnum"),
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
        BillType.APARTMENT -> "VHM-P1208"
    }
}

@Composable
private fun BillReceiptModal(
    isDark: Boolean,
    receipt: BillReceiptData,
    onDismiss: () -> Unit,
) {
    val primaryInk = if (isDark) TextPrimaryDark else MidnightSlate
    val secondaryInk = if (isDark) TextSecondaryDark else CoolGray

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CosmicCardSolid else Color.White,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) ChampagneMetallicStart else RoyalNavy,
                    contentColor = if (isDark) TextOnChampagne else Color.White,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Hoàn tất", fontWeight = FontWeight.Bold, fontSize = 15.sp)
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
                        .background(if (isDark) CosmicEmeraldBg else Color(0xFFD1FAE5))
                        .then(
                            if (isDark) Modifier.border(1.dp, CosmicEmeraldText.copy(alpha = 0.4f), CircleShape)
                            else Modifier,
                        ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = if (isDark) CosmicEmeraldText else Color(0xFF065F46),
                        modifier = Modifier.size(30.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = receipt.title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = primaryInk,
                )
                Text(
                    text = "Mã tham chiếu: ${receipt.referenceCode}",
                    fontSize = 11.sp,
                    color = secondaryInk,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            }
        },
        text = {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) CosmicInputBg else Color(0xFFF8FAFC),
                ),
                border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else CardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "SỐ TIỀN THANH TOÁN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = secondaryInk,
                    )
                    Text(
                        text = CurrencyFormatter.formatVnd(receipt.finalAmount),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        color = if (isDark) ChampagneMetallicStart else RoyalNavy,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                    if (receipt.discountAmount > 0L) {
                        Text(
                            text = "Đã hoàn tiền VIP: -${CurrencyFormatter.formatVnd(receipt.discountAmount)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) CosmicEmeraldText else Color(0xFF059669),
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                    }

                    HorizontalDivider(
                        Modifier.padding(vertical = 10.dp),
                        color = if (isDark) Color.White.copy(alpha = 0.08f) else CardBorder,
                    )

                    ReceiptDetailRow("Dịch vụ:", receipt.subtitle, isDark)
                    ReceiptDetailRow("Tài khoản trích nợ:", receipt.fromAccountNumber, isDark)
                    ReceiptDetailRow("Số dư khả dụng mới:", CurrencyFormatter.formatVnd(receipt.newBalance), isDark)
                    ReceiptDetailRow("Thời gian:", formatDate(receipt.timestamp), isDark)
                    ReceiptDetailRow("Bảo chứng giao dịch:", "UrBank Verified", isDark)
                }
            }
        },
    )
}

private fun billTypeVisuals(type: BillType, isDark: Boolean = false): Triple<ImageVector, Color, Color> {
    val bg = if (isDark) CosmicControlBg else SoftBlueTint
    val tint = if (isDark) PlatinumIce else RoyalNavy
    val icon = when (type) {
        BillType.ELECTRICITY -> Icons.Rounded.Bolt
        BillType.WATER -> Icons.Rounded.WaterDrop
        BillType.INTERNET -> Icons.Rounded.Language
        BillType.PHONE -> Icons.Rounded.PhoneAndroid
        BillType.APARTMENT -> Icons.Rounded.Apartment
    }
    return Triple(icon, tint, bg)
}

@Composable
private fun ReceiptDetailRow(label: String, value: String, isDark: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = if (isDark) TextSecondaryDark else CoolGray,
        )
        Text(
            text = value,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isDark) TextPrimaryDark else MidnightSlate,
            style = TextStyle(fontFeatureSettings = "tnum"),
        )
    }
}

private fun formatDate(timestamp: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
    if (cal.get(Calendar.YEAR) < 2026) {
        cal.set(Calendar.YEAR, 2026)
    }
    return SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("vi-VN")).format(cal.time)
}
