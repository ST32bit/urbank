package com.urbank.app.ui.account

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.urbank.app.UrBankApplication
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.model.MortgageAccountDetails
import com.urbank.app.domain.util.CurrencyFormatter
import com.urbank.app.ui.common.label
import com.urbank.app.ui.theme.ChampagneRose
import com.urbank.app.ui.theme.CosmicAmberGold
import com.urbank.app.ui.theme.CosmicBorderSubtle
import com.urbank.app.ui.theme.CosmicCardSurface
import com.urbank.app.ui.theme.CosmicControlBg
import com.urbank.app.ui.theme.CosmicCrimsonAlert
import com.urbank.app.ui.theme.CosmicEmeraldText
import com.urbank.app.ui.theme.CosmicNebulaBackground
import com.urbank.app.ui.theme.CosmicTopBar
import com.urbank.app.ui.theme.UrBankTheme
import com.urbank.app.ui.theme.PlatinumIce
import com.urbank.app.ui.theme.SapphireGlow
import com.urbank.app.ui.theme.TextPrimaryDark
import com.urbank.app.ui.theme.TextSecondaryDark
import com.urbank.app.ui.theme.rememberIsDarkTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val GoldAccent = Color(0xFFF59E0B)
private val LightCardBorder = Color(0xFFE2E8F0)
private val LightInk = Color(0xFF0F172A)
private val LightSub = Color(0xFF64748B)
private val LightRoyalBlue = Color(0xFF1E3A8A)
private val LocalAccountRefreshCallback = androidx.compose.runtime.staticCompositionLocalOf<() -> Unit> { {} }

@Composable
fun AccountDetailScreen(
    accountId: Long,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToTransfer: () -> Unit = {},
    onNavigateToDeposit: () -> Unit = {},
    onNavigateToWithdraw: () -> Unit = {},
    onNavigateToQr: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    viewModel: AccountDetailViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as UrBankApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(accountId) {
        viewModel.load(accountId)
    }

    androidx.compose.runtime.CompositionLocalProvider(
        LocalAccountRefreshCallback provides { viewModel.load(accountId) },
    ) {
        AccountDetailContent(
            uiState = uiState,
            onBack = onBack,
            onNavigateToTransfer = onNavigateToTransfer,
            onNavigateToDeposit = onNavigateToDeposit,
            onNavigateToWithdraw = onNavigateToWithdraw,
            onNavigateToQr = onNavigateToQr,
            onNavigateToHistory = onNavigateToHistory,
            modifier = modifier,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountDetailContent(
    uiState: AccountDetailUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToTransfer: () -> Unit = {},
    onNavigateToDeposit: () -> Unit = {},
    onNavigateToWithdraw: () -> Unit = {},
    onNavigateToQr: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
) {
    val context = LocalContext.current
    val isDark = rememberIsDarkTheme()
    var showMortgageSchedule by remember { mutableStateOf(false) }
    var isMortgageBiweekly by remember { mutableStateOf(false) }
    var isMortgageFullPayoff by remember { mutableStateOf(false) }
    var showMortgageOtpSheet by remember { mutableStateOf(false) }
    var mortgagePayError by remember { mutableStateOf<String?>(null) }
    var paidMortgageReceipt by remember { mutableStateOf<com.urbank.app.ui.common.TransactionReceipt?>(null) }
    var payingSourceChecking by remember { mutableStateOf<Account?>(null) }
    val mortgageContainer = (context.applicationContext as? UrBankApplication)?.container
    val mortgageScope = androidx.compose.runtime.rememberCoroutineScope()
    val refreshAccount = LocalAccountRefreshCallback.current

    val activeMortgageDetails = uiState.mortgageDetails
    val currentAccountNumber = uiState.account?.accountNumber.orEmpty()
    val mortgagePeriodAmount = remember(activeMortgageDetails, isMortgageBiweekly, isMortgageFullPayoff) {
        if (activeMortgageDetails == null) {
            0L
        } else if (isMortgageFullPayoff) {
            activeMortgageDetails.remainingBalance
        } else {
            val rawMonthly = activeMortgageDetails.monthlyPayment.coerceAtLeast(1L)
            val baseAmount = if (isMortgageBiweekly) (rawMonthly / 2L).coerceAtLeast(1L) else rawMonthly
            if (activeMortgageDetails.remainingBalance > 0L) {
                baseAmount.coerceAtMost(activeMortgageDetails.remainingBalance)
            } else {
                0L
            }
        }
    }
    val mortgageNextDueDate = if (isMortgageBiweekly) "15/12/2026 (2 tuần tới)" else "29/12/2026 (Kỳ tháng 12)"

    LaunchedEffect(mortgageContainer, uiState.account?.id, uiState.account?.userId) {
        val uid = mortgageContainer?.sessionManager?.currentSession?.userId
        if (uid != null && uiState.account?.accountType == AccountType.MORTGAGE) {
            val userAccounts = mortgageContainer.accountDao.getAccountsByUserIdSync(uid)
            payingSourceChecking = userAccounts.firstOrNull {
                it.accountType == AccountType.CHECKING && it.status == "ACTIVE"
            }?.toDomainModel() ?: userAccounts.firstOrNull {
                it.accountType == AccountType.CHECKING
            }?.toDomainModel()
        }
    }

    val requestMortgagePayment: () -> Unit = request@{
        mortgagePayError = null
        val details = uiState.mortgageDetails
        if (details == null || details.remainingBalance <= 0L || mortgagePeriodAmount <= 0L) {
            mortgagePayError = "Khoản vay đã tất toán hoặc chưa có kỳ hạn cần thanh toán."
            return@request
        }
        val container = mortgageContainer
        val session = container?.sessionManager?.currentSession
        if (container == null || session == null) {
            mortgagePayError = "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại."
            return@request
        }
        mortgageScope.launch {
            val userAccounts = container.accountDao.getAccountsByUserIdSync(session.userId)
            val checking = userAccounts.firstOrNull {
                it.accountType == AccountType.CHECKING && it.status == "ACTIVE" && it.balance >= mortgagePeriodAmount
            }?.toDomainModel() ?: userAccounts.firstOrNull {
                it.accountType == AccountType.CHECKING
            }?.toDomainModel()
            payingSourceChecking = checking
            if (checking == null) {
                mortgagePayError = "Không tìm thấy tài khoản thanh toán để trích nợ."
                return@launch
            }
            if (checking.status != "ACTIVE") {
                mortgagePayError = "Tài khoản thanh toán ${checking.accountNumber} đang bị khóa."
                return@launch
            }
            if (checking.balance < mortgagePeriodAmount) {
                mortgagePayError = "Số dư tài khoản ${checking.accountNumber} (${CurrencyFormatter.formatVnd(checking.balance)}) không đủ thanh toán kỳ hạn (${CurrencyFormatter.formatVnd(mortgagePeriodAmount)})."
                return@launch
            }
            showMortgageOtpSheet = true
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (isDark) {
            CosmicNebulaBackground()
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (isDark) Color.Transparent else Color(0xFFF1F5F9),
            topBar = {
                if (isDark) {
                    CosmicTopBar(
                        title = "Chi tiết tài khoản VIP",
                        subtitle = "Private Wealth Management",
                        onBack = onBack,
                    )
                } else {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    "Chi tiết tài khoản VIP",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = LightInk,
                                )
                                Text(
                                    "Private Wealth Management",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LightRoyalBlue,
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Quay lại",
                                    tint = LightInk,
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                    )
                }
            },
        ) { innerPadding ->
            when {
                uiState.isLoading -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator(color = if (isDark) ChampagneRose else LightRoyalBlue)
                }

                uiState.errorMessage != null -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }

                uiState.account != null -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item {
                        AccountSummaryCard(
                            account = uiState.account,
                            isDark = isDark,
                            onShare = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Thông tin tài khoản UrBank:\n- Chủ TK: ${uiState.accountHolderName}\n- Số TK: ${uiState.account.accountNumber}\n- Ngân hàng: UrBank (Hội Sở TP.HCM)\n- Loại TK: ${uiState.account.accountType.label()}",
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ số tài khoản"))
                            },
                        )
                    }

                    item {
                        QuickActionsRow(
                            isDark = isDark,
                            accountType = uiState.account.accountType,
                            onNavigateToDeposit = onNavigateToDeposit,
                            onNavigateToWithdraw = onNavigateToWithdraw,
                            onNavigateToTransfer = onNavigateToTransfer,
                            onNavigateToQr = onNavigateToQr,
                            onNavigateToHistory = onNavigateToHistory,
                            onMortgagePayment = requestMortgagePayment,
                            onMortgageSchedule = { showMortgageSchedule = true },
                        )
                    }

                    item {
                        MonthlyCashflowSummaryCard(
                            balance = uiState.account.balance,
                            monthlyIncome = uiState.monthlyIncomeVnd,
                            monthlyExpense = uiState.monthlyExpenseVnd,
                            isDark = isDark,
                        )
                    }

                    if (uiState.account.accountType == AccountType.SAVING) {
                        item {
                            SavingCard(
                                account = uiState.account,
                                profit = uiState.savingProfit,
                                formulaNotice = uiState.formulaNotice,
                                isDark = isDark,
                            )
                        }
                    }

                    uiState.mortgageDetails?.let { details ->
                        item {
                            MortgageCard(
                                details = details,
                                interestRate = uiState.account.interestRate,
                                isDark = isDark,
                                isBiweekly = isMortgageBiweekly,
                                isFullPayoff = isMortgageFullPayoff,
                                periodAmount = mortgagePeriodAmount,
                                nextDueDate = mortgageNextDueDate,
                                payingSourceChecking = payingSourceChecking,
                                onSelectBiweekly = { bi ->
                                    isMortgageFullPayoff = false
                                    isMortgageBiweekly = bi
                                },
                                onSelectFullPayoff = { isMortgageFullPayoff = true },
                                onPayClick = requestMortgagePayment,
                            )
                        }
                    }

                    item {
                        AccountMetadataSheet(uiState = uiState, isDark = isDark)
                    }
                }
            }
        }
    }

    if (showMortgageSchedule) {
        uiState.mortgageDetails?.let { details ->
            MortgageScheduleDialog(
                details = details,
                interestRate = uiState.account?.interestRate ?: 8.5,
                isDark = isDark,
                onDismiss = { showMortgageSchedule = false },
            )
        }
    }

    if (mortgagePayError != null && !showMortgageOtpSheet) {
        AlertDialog(
            onDismissRequest = { mortgagePayError = null },
            title = { Text("Không thể thanh toán khoản vay", fontWeight = FontWeight.Bold) },
            text = { Text(mortgagePayError.orEmpty()) },
            confirmButton = {
                TextButton(onClick = { mortgagePayError = null }) {
                    Text("Đóng")
                }
            },
        )
    }

    if (showMortgageOtpSheet && activeMortgageDetails != null) {
        var mortgageOtpCodeSheet by remember { mutableStateOf("123456") }
        var mortgageRequiresFace by remember { mutableStateOf(mortgagePeriodAmount > 10_000_000L) }
        var isPaying by remember { mutableStateOf(false) }
        var otpErr by remember { mutableStateOf<String?>(null) }

        LaunchedEffect(showMortgageOtpSheet, mortgageContainer) {
            val uid = mortgageContainer?.sessionManager?.currentSession?.userId
            if (uid != null) {
                val accounts = mortgageContainer.accountRepository.getAccountsByUserIdSync(uid)
                val challenge = com.urbank.app.ui.common.CoreBankingAuthSupport.evaluateAuthChallenge(
                    userId = uid,
                    amount = mortgagePeriodAmount,
                    accounts = accounts,
                    otpService = mortgageContainer.otpService,
                    securityRepository = mortgageContainer.securityRepository,
                    transactionRepository = mortgageContainer.transactionRepository,
                )
                mortgageOtpCodeSheet = challenge.simulatedOtpCode
                mortgageRequiresFace = challenge.requiresBiometricFirst
            }
        }

        val submitMortgagePayment: (String) -> Unit = { enteredCode ->
            val container = mortgageContainer
            val session = container?.sessionManager?.currentSession
            if (container != null && session != null && !isPaying) {
                isPaying = true
                otpErr = null
                mortgageScope.launch {
                    val codeValid = com.urbank.app.ui.common.CoreBankingAuthSupport.verifySmartOtpOrPin(
                        userId = session.userId,
                        code = enteredCode,
                        otpService = container.otpService,
                        securityRepository = container.securityRepository,
                    )
                    if (!codeValid) {
                        otpErr = "Mã PIN Smart OTP không chính xác hoặc đã hết hạn"
                        isPaying = false
                        return@launch
                    }
                    val mortgageEntity = container.accountDao.getByAccountNumber(currentAccountNumber)
                    val checkingAccounts = container.accountDao.getAccountsByUserIdSync(session.userId)
                    val checkingEntity = checkingAccounts
                        .firstOrNull { it.accountType == AccountType.CHECKING && it.status == "ACTIVE" && it.balance >= mortgagePeriodAmount }
                        ?: checkingAccounts.firstOrNull { it.accountType == AccountType.CHECKING }
                    if (mortgageEntity == null || checkingEntity == null) {
                        otpErr = "Không tìm thấy tài khoản thanh toán hoặc tài khoản vay."
                        isPaying = false
                        return@launch
                    }
                    container.coreBankingOperations.payMortgageInstallment(
                        customerSession = session,
                        checkingAccountId = checkingEntity.id,
                        mortgageAccountId = mortgageEntity.id,
                        installmentAmount = mortgagePeriodAmount,
                        isBiWeekly = isMortgageBiweekly,
                    ).onSuccess { res ->
                        container.securityRepository.recordDailySpend(session.userId, mortgagePeriodAmount)
                        val updatedChecking = container.accountDao.getById(checkingEntity.id)?.toDomainModel()
                        val updatedMortgage = container.accountDao.getById(mortgageEntity.id)?.toDomainModel()
                        container.cloudSyncService.pushTransactionAsync(
                            com.urbank.app.domain.model.Transaction(
                                id = res.transactionResult.transactionId,
                                fromAccountId = checkingEntity.id,
                                toAccountId = mortgageEntity.id,
                                amount = mortgagePeriodAmount,
                                type = com.urbank.app.domain.model.TransactionType.INTERNAL_TRANSFER,
                                status = com.urbank.app.domain.model.TransactionStatus.SUCCESS,
                                note = res.transactionResult.note,
                                timestamp = res.transactionResult.timestamp,
                            ),
                            listOfNotNull(updatedChecking, updatedMortgage),
                        )
                        isPaying = false
                        showMortgageOtpSheet = false
                        refreshAccount()
                        paidMortgageReceipt = com.urbank.app.ui.common.TransactionReceipt(
                            transactionId = res.transactionResult.transactionId,
                            amount = mortgagePeriodAmount,
                            transactionType = "Thanh toán kỳ hạn vay",
                            fromAccountNumber = checkingEntity.accountNumber,
                            fromAccountName = uiState.accountHolderName,
                            toAccountNumber = currentAccountNumber,
                            toAccountName = "Khoản vay thế chấp UrBank",
                            bankName = "UrBank • Dịch vụ Vay",
                            timestamp = res.transactionResult.timestamp,
                            note = "Kỳ ${if (isMortgageBiweekly) "2 tuần" else "hàng tháng"} • Còn lại: ${CurrencyFormatter.formatVnd(res.remainingMortgagePrincipal)} • Hạn tới: ${res.nextDueDate}",
                        )
                    }.onFailure { err ->
                        otpErr = err.message ?: "Thanh toán kỳ hạn vay thất bại"
                        isPaying = false
                    }
                }
            }
        }

        com.urbank.app.ui.common.TransactionAuthSheet(
            transactionTitle = "Thanh toán kỳ hạn vay thế chấp",
            amount = mortgagePeriodAmount,
            requiresBiometricFirst = mortgageRequiresFace,
            simulatedOtpCode = mortgageOtpCodeSheet,
            isVerifying = isPaying,
            errorMessage = otpErr,
            onResendOtp = {
                mortgageScope.launch {
                    val uid = mortgageContainer?.sessionManager?.currentSession?.userId ?: return@launch
                    val otp = mortgageContainer.otpService.generateOtp(uid).getOrNull()
                    if (otp != null) mortgageOtpCodeSheet = otp.code
                }
            },
            onVerifyPinOrOtp = submitMortgagePayment,
            onVerifyBiometricAndPin = submitMortgagePayment,
            onDismiss = { if (!isPaying) showMortgageOtpSheet = false },
        )
    }

    paidMortgageReceipt?.let { receipt ->
        com.urbank.app.ui.common.ReceiptDialog(
            receipt = receipt,
            onDismiss = { paidMortgageReceipt = null },
            onSaveTemplate = { paidMortgageReceipt = null },
            onNewTransaction = { paidMortgageReceipt = null },
            onGoHome = { paidMortgageReceipt = null },
            saveTemplateLabel = "Lưu lịch sử",
        )
    }
}

@Composable
private fun AccountSummaryCard(
    account: Account,
    isDark: Boolean,
    onShare: () -> Unit = {},
) {
    val context = LocalContext.current
    val accent = if (isDark) ChampagneRose else Color(0xFF93C5FD)

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) CosmicCardSurface else Color(0xFF0F172A)),
        border = BorderStroke(
            1.2.dp,
            Brush.horizontalGradient(
                if (isDark) {
                    listOf(ChampagneRose.copy(alpha = 0.65f), CosmicAmberGold.copy(alpha = 0.35f))
                } else {
                    listOf(Color(0xFF1E3A8A), Color(0xFFD97706).copy(alpha = 0.55f))
                },
            ),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        if (isDark) {
                            listOf(Color(0xFF0A142D), Color(0xFF15295E), Color(0xFF1E3A8A))
                        } else {
                            listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF172554))
                        },
                    )
                )
                .padding(22.dp),
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ChampagneRose.copy(alpha = 0.16f),
                        border = BorderStroke(0.8.dp, ChampagneRose.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = CosmicAmberGold,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = account.accountType.label(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) CosmicAmberGold else Color(0xFFFDE68A),
                            )
                        }
                    }
                    Text(
                        text = "UrBank VIP Platinum",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 26.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFFDE68A),
                                        Color(0xFFD97706),
                                        Color(0xFFB45309),
                                    )
                                )
                            )
                            .border(0.5.dp, Color(0xFFFEF3C7), RoundedCornerShape(4.dp)),
                    )
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(18.dp),
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "SỐ TÀI KHOẢN (CHẠM ĐỂ SAO CHÉP)",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF94A3B8),
                    letterSpacing = 1.sp,
                )
                Spacer(Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Account Number", account.accountNumber)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Đã sao chép: ${account.accountNumber}", Toast.LENGTH_SHORT).show()
                    },
                ) {
                    Text(
                        text = formatAccountNumber(account.accountNumber),
                        style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 2.sp,
                    )
                    Spacer(Modifier.width(10.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = accent.copy(alpha = 0.2f),
                        border = BorderStroke(0.5.dp, accent),
                    ) {
                        Text(
                            text = "Sao chép",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column {
                        Text(
                            text = "SỐ DƯ KHẢ DỤNG",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A3B8),
                            letterSpacing = 1.sp,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = CurrencyFormatter.formatVnd(account.balance),
                            style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        )
                    }

                    Surface(
                        onClick = onShare,
                        shape = CircleShape,
                        color = accent.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, accent),
                        modifier = Modifier.size(36.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Chia sẻ",
                                tint = accent,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatAccountNumber(num: String): String {
    val clean = num.replace(" ", "")
    return clean.chunked(4).joinToString(" ")
}

@Composable
private fun QuickActionsRow(
    isDark: Boolean,
    accountType: AccountType,
    onNavigateToDeposit: () -> Unit,
    onNavigateToWithdraw: () -> Unit,
    onNavigateToTransfer: () -> Unit,
    onNavigateToQr: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onMortgagePayment: () -> Unit = {},
    onMortgageSchedule: () -> Unit = {},
) {
    val unifiedTint = if (isDark) PlatinumIce else LightRoyalBlue

    when (accountType) {
        AccountType.SAVING -> Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            QuickActionButton(
                icon = Icons.Rounded.SouthWest,
                iconTint = unifiedTint,
                label = "Gửi thêm",
                isDark = isDark,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToDeposit,
            )
            QuickActionButton(
                icon = Icons.Rounded.NorthEast,
                iconTint = unifiedTint,
                label = "Tất toán/Rút",
                isDark = isDark,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToWithdraw,
            )
            QuickActionButton(
                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                iconTint = unifiedTint,
                label = "Lịch sử",
                isDark = isDark,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToHistory,
            )
        }

        AccountType.MORTGAGE -> Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            QuickActionButton(
                icon = Icons.Rounded.Payments,
                iconTint = unifiedTint,
                label = "Trả nợ khoản vay",
                isDark = isDark,
                modifier = Modifier.weight(1f),
                onClick = onMortgagePayment,
            )
            QuickActionButton(
                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                iconTint = unifiedTint,
                label = "Lịch sử trả nợ",
                isDark = isDark,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToHistory,
            )
            QuickActionButton(
                icon = Icons.Rounded.CalendarMonth,
                iconTint = unifiedTint,
                label = "Lịch trả nợ dự kiến",
                isDark = isDark,
                modifier = Modifier.weight(1f),
                onClick = onMortgageSchedule,
            )
        }

        else -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickActionButton(
                    icon = Icons.Rounded.SouthWest,
                    iconTint = unifiedTint,
                    label = "Nạp tiền",
                    isDark = isDark,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToDeposit,
                )
                QuickActionButton(
                    icon = Icons.Rounded.NorthEast,
                    iconTint = unifiedTint,
                    label = "Rút tiền",
                    isDark = isDark,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToWithdraw,
                )
                QuickActionButton(
                    icon = Icons.Rounded.SwapHoriz,
                    iconTint = unifiedTint,
                    label = "Chuyển tiền",
                    isDark = isDark,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToTransfer,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickActionButton(
                    icon = Icons.Rounded.QrCode2,
                    iconTint = unifiedTint,
                    label = "Mã QR nhận",
                    isDark = isDark,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToQr,
                )
                QuickActionButton(
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    iconTint = unifiedTint,
                    label = "Lịch sử GD",
                    isDark = isDark,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToHistory,
                )
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isDark) CosmicCardSurface else Color.White,
        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else LightCardBorder),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) CosmicControlBg else Color(0xFFEFF6FF))
                    .border(
                        width = if (isDark) 1.dp else 0.8.dp,
                        color = if (isDark) SapphireGlow.copy(alpha = 0.22f) else Color(0xFFDBEAFE),
                        shape = RoundedCornerShape(12.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (isDark) TextPrimaryDark else LightInk,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun MonthlyCashflowSummaryCard(
    balance: Long,
    monthlyIncome: Long? = null,
    monthlyExpense: Long? = null,
    isDark: Boolean,
) {
    val resolvedIncome = monthlyIncome ?: (balance * 0.45).toLong().coerceAtLeast(15_000_000L)
    val resolvedExpense = monthlyExpense ?: (balance * 0.22).toLong().coerceAtLeast(8_500_000L)
    val netCashflow = resolvedIncome - resolvedExpense
    val totalVolume = (resolvedIncome + resolvedExpense).coerceAtLeast(1L)
    val incomeWeight = (resolvedIncome.toFloat() / totalVolume.toFloat()).coerceIn(0.05f, 0.95f)
    val expenseWeight = (1f - incomeWeight).coerceIn(0.05f, 0.95f)
    val incomeCol = if (isDark) CosmicEmeraldText else Color(0xFF059669)
    val expenseCol = if (isDark) CosmicCrimsonAlert else Color(0xFFDC2626)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) CosmicCardSurface else Color.White),
        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else LightCardBorder),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (monthlyIncome != null && monthlyExpense != null) {
                        "Dòng tiền tháng này"
                    } else {
                        "Dòng tiền tháng này (Ước tính)"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) TextPrimaryDark else LightInk,
                )
                Text(
                    text = "Tháng 11/2026",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDark) ChampagneRose else LightRoyalBlue,
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        "Tổng tiền vào",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDark) TextSecondaryDark else LightSub,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "+${CurrencyFormatter.formatVnd(resolvedIncome)}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = incomeCol,
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "Tổng tiền ra",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDark) TextSecondaryDark else LightSub,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "-${CurrencyFormatter.formatVnd(resolvedExpense)}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = expenseCol,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isDark) CosmicControlBg else Color(0xFFE2E8F0)),
            ) {
                Box(
                    modifier = Modifier
                        .weight(incomeWeight)
                        .fillMaxSize()
                        .background(incomeCol),
                )
                Box(
                    modifier = Modifier
                        .weight(expenseWeight)
                        .fillMaxSize()
                        .background(expenseCol),
                )
            }

            Spacer(Modifier.height(8.dp))
            val netSign = if (netCashflow >= 0L) "+" else "-"
            val netAbs = kotlin.math.abs(netCashflow)
            Text(
                text = "Chênh lệch ròng tháng này: $netSign${CurrencyFormatter.formatVnd(netAbs)}",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = if (isDark) Color(0xFFCBD5E1) else Color(0xFF475569),
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun SavingCard(
    account: Account,
    profit: Long?,
    formulaNotice: String?,
    isDark: Boolean,
) {
    val monthlyProfit = profit ?: ((account.balance * account.interestRate / 100.0) / 12.0).toLong()
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) CosmicCardSurface else Color.White),
        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else LightCardBorder),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Thông tin Tiết kiệm Định kỳ",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) TextPrimaryDark else LightInk,
                )
                Text(
                    "Lãi suất ${account.interestRate}%/năm",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = if (isDark) CosmicAmberGold else GoldAccent,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(12.dp))
            DetailRow("Lãi suất hiện hành", "${account.interestRate}%/năm", isDark)
            DetailRow("Lãi sinh lời mỗi tháng", CurrencyFormatter.formatVnd(monthlyProfit), isDark)
            DetailRow("Kỳ hạn", "12 tháng (Tự động tái tục)", isDark)
            if (!formulaNotice.isNullOrBlank() && profit == null) {
                Text(
                    text = "Ước tính theo công thức: Số dư × ${account.interestRate}% / 12",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDark) TextSecondaryDark else LightSub,
                )
            }
        }
    }
}

@Composable
private fun MortgageCard(
    details: MortgageAccountDetails,
    interestRate: Double = 8.5,
    isDark: Boolean,
    isBiweekly: Boolean,
    isFullPayoff: Boolean,
    periodAmount: Long,
    nextDueDate: String,
    payingSourceChecking: Account?,
    onSelectBiweekly: (Boolean) -> Unit,
    onSelectFullPayoff: () -> Unit,
    onPayClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) CosmicCardSurface else Color.White),
        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else LightCardBorder),
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(
                "Khoản vay Thế chấp",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) TextPrimaryDark else LightInk,
            )
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(false to "Hàng tháng", true to "Mỗi 2 tuần").forEach { (bi, label) ->
                    val selected = !isFullPayoff && isBiweekly == bi
                    Surface(
                        onClick = { onSelectBiweekly(bi) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) {
                            if (isDark) Color(0xFF1E3A8A).copy(alpha = 0.6f) else Color(0xFFEFF6FF)
                        } else {
                            if (isDark) CosmicControlBg.copy(alpha = 0.45f) else Color(0xFFF8FAFC)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (selected) (if (isDark) SapphireGlow else LightRoyalBlue) else (if (isDark) CosmicBorderSubtle else LightCardBorder),
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) (if (isDark) Color.White else LightRoyalBlue) else (if (isDark) TextSecondaryDark else LightSub),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        )
                    }
                }
                Surface(
                    onClick = onSelectFullPayoff,
                    shape = RoundedCornerShape(10.dp),
                    color = if (isFullPayoff) {
                        if (isDark) Color(0xFF78350F).copy(alpha = 0.6f) else Color(0xFFFFFBEB)
                    } else {
                        if (isDark) CosmicControlBg.copy(alpha = 0.45f) else Color(0xFFF8FAFC)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isFullPayoff) CosmicAmberGold else (if (isDark) CosmicBorderSubtle else LightCardBorder),
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "Tất toán hết",
                        fontSize = 11.5.sp,
                        fontWeight = if (isFullPayoff) FontWeight.Bold else FontWeight.Medium,
                        color = if (isFullPayoff) CosmicAmberGold else (if (isDark) TextSecondaryDark else LightSub),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            DetailRow("Tổng hạn mức vay", CurrencyFormatter.formatVnd(details.loanAmount), isDark)
            DetailRow("Lãi suất áp dụng", "$interestRate%/năm (dư nợ giảm dần)", isDark)
            DetailRow("Dư nợ thực tế còn lại", CurrencyFormatter.formatVnd(details.remainingBalance), isDark)
            DetailRow(if (isFullPayoff) "Số tiền tất toán toàn bộ" else "Cần thanh toán kỳ này", CurrencyFormatter.formatVnd(periodAmount), isDark)
            DetailRow("Ngày đến hạn tiếp theo", nextDueDate, isDark)
            payingSourceChecking?.let { src ->
                DetailRow(
                    "TK trích nợ (${src.accountNumber})",
                    CurrencyFormatter.formatVnd(src.balance),
                    isDark,
                )
            }
            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onPayClick,
                enabled = details.remainingBalance > 0L,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFullPayoff) CosmicAmberGold else if (isDark) Color(0xFF2563EB) else LightRoyalBlue,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = when {
                        details.remainingBalance <= 0L -> "Khoản vay đã tất toán"
                        isFullPayoff -> "Tất toán toàn bộ (${CurrencyFormatter.formatVnd(periodAmount)})"
                        else -> "Thanh toán kỳ hạn vay (${CurrencyFormatter.formatVnd(periodAmount)})"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun MortgageScheduleDialog(
    details: MortgageAccountDetails,
    interestRate: Double = 8.5,
    isDark: Boolean,
    onDismiss: () -> Unit,
) {
    val dateFormat = remember { java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()) }
    val calc = remember(details.accountId, details.remainingBalance, interestRate) {
        com.urbank.app.domain.util.LoanCalculatorEngine.calculate(
            principalAmount = details.remainingBalance.coerceAtLeast(0L),
            termMonths = 12,
            annualRatePercent = interestRate,
            method = com.urbank.app.domain.model.LoanInterestMethod.REDUCING_BALANCE,
        )
    }
    val dates = remember(calc.schedule.size) {
        val calendar = java.util.Calendar.getInstance().apply {
            add(java.util.Calendar.MONTH, 1)
            set(java.util.Calendar.DAY_OF_MONTH, 29)
        }
        calc.schedule.map {
            val d = dateFormat.format(calendar.time)
            calendar.add(java.util.Calendar.MONTH, 1)
            d
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CosmicCardSurface else Color.White,
        title = {
            Text(
                text = "Lịch trả nợ dự kiến (12 kỳ tới)",
                fontWeight = FontWeight.Bold,
                color = if (isDark) TextPrimaryDark else LightInk,
            )
        },
        text = {
            Column {
                Text(
                    text = "Lãi suất ${interestRate}%/năm • Dư nợ ${CurrencyFormatter.formatVnd(details.remainingBalance)}",
                    fontSize = 12.sp,
                    color = if (isDark) TextSecondaryDark else LightSub,
                )
                Spacer(Modifier.height(10.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    items(calc.schedule.size) { index ->
                        val row = calc.schedule[index]
                        val date = dates.getOrElse(index) { "" }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 7.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Kỳ ${row.month} • $date",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDark) TextPrimaryDark else LightInk,
                                )
                                Text(
                                    text = CurrencyFormatter.formatVnd(row.totalPayment),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) CosmicAmberGold else LightRoyalBlue,
                                )
                            }
                            Text(
                                text = "Gốc: ${CurrencyFormatter.formatVnd(row.principalPayment)} • Lãi: ${CurrencyFormatter.formatVnd(row.interestPayment)} • Dư nợ: ${CurrencyFormatter.formatVnd(row.remainingBalance)}",
                                fontSize = 11.sp,
                                color = if (isDark) TextSecondaryDark else LightSub,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        },
    )
}

@Composable
private fun AccountMetadataSheet(
    uiState: AccountDetailUiState,
    isDark: Boolean,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) CosmicCardSurface else Color.White),
        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else LightCardBorder),
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(
                text = "Thông tin & Hồ sơ Kỹ thuật số",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) TextPrimaryDark else LightInk,
            )
            Spacer(Modifier.height(12.dp))
            DetailRow("Chủ tài khoản", uiState.accountHolderName, isDark)
            DetailRow("Chi nhánh quản lý", "Chi nhánh Quận 1 - Hội Sở TP.HCM", isDark)
            DetailRow("Hạn mức chuyển tiền", "${CurrencyFormatter.formatVnd(uiState.dailyTransferLimitVnd)} / ngày", isDark)
            DetailRow("Loại tiền tệ", "VND (Việt Nam Đồng)", isDark)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tình trạng tài khoản",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isDark) TextSecondaryDark else LightSub,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (isDark) CosmicEmeraldText else Color(0xFF059669),
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "Hoạt động bình thường",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) CosmicEmeraldText else Color(0xFF059669),
                    )
                }
            }
            val interestMethodText = when (uiState.account?.accountType) {
                AccountType.SAVING -> "Tiết kiệm có kỳ hạn (${uiState.account.interestRate}%/năm)"
                AccountType.MORTGAGE -> "Dư nợ giảm dần (${uiState.account.interestRate}%/năm)"
                AccountType.CHECKING, null -> "Không kỳ hạn 0.2%/năm"
            }
            DetailRow("Phương thức tính lãi", interestMethodText, isDark)
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, isDark: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isDark) TextSecondaryDark else LightSub,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.SemiBold,
            color = if (isDark) TextPrimaryDark else LightInk,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AccountDetailPreview() {
    UrBankTheme {
        AccountDetailContent(
            uiState = AccountDetailUiState(
                isLoading = false,
                account = Account(
                    id = 2,
                    userId = 1,
                    accountNumber = "200123456789",
                    accountType = AccountType.SAVING,
                    balance = 100_000_000L,
                    interestRate = 5.8,
                ),
                formulaNotice = "Công thức tính lãi suất định kỳ chưa được phê duyệt (OPEN/BLOCKED)",
            ),
            onBack = {},
        )
    }
}
