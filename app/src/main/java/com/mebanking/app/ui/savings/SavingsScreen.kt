package com.mebanking.app.ui.savings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.RolloverOption
import com.mebanking.app.domain.model.SavingsGoal
import com.mebanking.app.domain.model.TermDeposit
import com.mebanking.app.domain.model.TermDepositStatus
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.home.MEBankingIcons
import com.mebanking.app.ui.theme.ChampagneMetallicGradient
import com.mebanking.app.ui.theme.ChampagneMetallicStart
import com.mebanking.app.ui.theme.ChampagneRose
import com.mebanking.app.ui.theme.CosmicActionBlue
import com.mebanking.app.ui.theme.CosmicActionCopper
import com.mebanking.app.ui.theme.CosmicActionGradient
import com.mebanking.app.ui.theme.CosmicAmberGold
import com.mebanking.app.ui.theme.CosmicBorderSubtle
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicCardSurface
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicCrimsonAlert
import com.mebanking.app.ui.theme.CosmicEmeraldBg
import com.mebanking.app.ui.theme.CosmicEmeraldText
import com.mebanking.app.ui.theme.CosmicInputBg
import com.mebanking.app.ui.theme.CosmicNebulaScaffold
import com.mebanking.app.ui.theme.CosmicTopBar
import com.mebanking.app.ui.theme.HairlineBorderSelected
import com.mebanking.app.ui.theme.IceMist
import com.mebanking.app.ui.theme.IncomeEmerald
import com.mebanking.app.ui.theme.PlatinumIce
import com.mebanking.app.ui.theme.SapphireGlow
import com.mebanking.app.ui.theme.SoftNebulaCard
import com.mebanking.app.ui.theme.TextOnChampagne
import com.mebanking.app.ui.theme.TextPrimaryDark
import com.mebanking.app.ui.theme.TextSecondaryDark
import com.mebanking.app.ui.theme.UniverseProgressGradient
import com.mebanking.app.ui.theme.cosmicOutlinedTextFieldColors
import com.mebanking.app.ui.theme.rememberIsDarkTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val SavingsPrimaryBlue = Color(0xFF1E3A8A)
private val SavingsMidnightNavy = Color(0xFF0F172A)
private val SavingsSlateBg = Color(0xFFF1F5F9)
private val SavingsCardBorder = Color(0xFFE2E8F0)
private val SavingsSoftBlueBg = Color(0xFFEFF6FF)
private val SavingsEmerald = Color(0xFF059669)
private val SavingsGold = Color(0xFFF59E0B)
private val SavingsGoldText = Color(0xFFFCD34D)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsScreen(
    onBack: () -> Unit,
    onGoHome: () -> Unit = onBack,
    modifier: Modifier = Modifier,
    viewModel: SavingsViewModel = run {
        val app = LocalContext.current.applicationContext as MEbankingApplication
        viewModel(factory = app.container.viewModelFactory)
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var isBalanceVisible by rememberSaveable { mutableStateOf(true) }

    val isDark = rememberIsDarkTheme()
    val pillInk = if (isDark) ChampagneRose else SavingsPrimaryBlue

    val totalGoalSavings = remember(uiState.goals) { uiState.goals.sumOf { it.currentAmount } }
    val totalTermDeposits = remember(uiState.termDeposits) {
        uiState.termDeposits.filter { it.status == TermDepositStatus.ACTIVE }.sumOf { it.principalAmount }
    }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    val topActionClick = {
        if (uiState.selectedTab == SavingsTab.GOALS) {
            viewModel.showCreateGoalDialog(true)
        } else {
            viewModel.showOpenDepositDialog(true)
        }
    }
    val actionLabel = if (uiState.selectedTab == SavingsTab.GOALS) "+ Mục tiêu mới" else "+ Mở sổ mới"

    val savingsBody: @Composable (PaddingValues) -> Unit = { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
        ) {
            Spacer(Modifier.height(10.dp))

            // Savings Overview Hero Banner
            SavingsSummaryBanner(
                totalAmount = uiState.totalSavingsAmount,
                totalGoalSavings = totalGoalSavings,
                totalTermDeposits = totalTermDeposits,
                isBalanceVisible = isBalanceVisible,
                isDark = isDark,
                onToggleBalanceVisibility = { isBalanceVisible = !isBalanceVisible },
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            Spacer(Modifier.height(14.dp))

            // Segmented Control Tab Selector
            SavingsSegmentedControl(
                selectedTab = uiState.selectedTab,
                onTabSelected = { viewModel.selectTab(it) },
                isDark = isDark,
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            Spacer(Modifier.height(4.dp))

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = if (isDark) ChampagneRose else SavingsPrimaryBlue)
                }
            } else {
                when (uiState.selectedTab) {
                    SavingsTab.GOALS -> {
                        GoalSavingsTabContent(
                            goals = uiState.goals,
                            isBalanceVisible = isBalanceVisible,
                            isDark = isDark,
                            onDepositClick = { viewModel.showDepositGoalDialog(it, true) },
                            onWithdrawClick = { viewModel.showWithdrawGoalDialog(it, true) },
                            onDeleteClick = { viewModel.deleteGoal(it.id) },
                            onCreateNewClick = { viewModel.showCreateGoalDialog(true) },
                        )
                    }
                    SavingsTab.TERM_DEPOSIT -> {
                        TermDepositTabContent(
                            deposits = uiState.termDeposits,
                            isBalanceVisible = isBalanceVisible,
                            isDark = isDark,
                            onSettleClick = { viewModel.showSettleDepositDialog(it, true) },
                            onOpenNewClick = { viewModel.showOpenDepositDialog(true) },
                        )
                    }
                }
            }
        }
    }

    if (isDark) {
        CosmicNebulaScaffold(
            modifier = modifier,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                CosmicTopBar(
                    title = "Tiết kiệm & Tích lũy",
                    subtitle = "Mục tiêu & Sổ tiết kiệm trực tuyến",
                    onBack = onBack,
                    actions = {
                        Surface(
                            onClick = topActionClick,
                            shape = RoundedCornerShape(999.dp),
                            color = CosmicControlBg,
                            border = BorderStroke(1.dp, SapphireGlow.copy(alpha = 0.45f)),
                        ) {
                            Text(
                                text = actionLabel,
                                color = IceMist,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    },
                )
            },
            content = savingsBody,
        )
    } else {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = SavingsSlateBg,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Column {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = "Tiết kiệm & Tích lũy",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = SavingsMidnightNavy,
                                )
                                Text(
                                    text = "Mục tiêu & Sổ tiết kiệm trực tuyến",
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF64748B),
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFF1F5F9))
                                        .border(0.8.dp, Color(0xFFE2E8F0), CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Quay lại",
                                        tint = SavingsMidnightNavy,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        },
                        actions = {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SavingsSoftBlueBg,
                                border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(onClick = topActionClick),
                            ) {
                                Text(
                                    text = actionLabel,
                                    color = SavingsPrimaryBlue,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.White,
                        ),
                    )
                    HorizontalDivider(thickness = 0.8.dp, color = SavingsCardBorder)
                }
            },
            content = savingsBody,
        )
    }

    // Dialog 1: Create New Savings Goal
    if (uiState.showCreateGoalDialog) {
        CreateGoalDialog(
            isDark = isDark,
            onDismiss = { viewModel.showCreateGoalDialog(false) },
            onConfirm = { name, target, date, icon ->
                viewModel.createSavingsGoal(name, target, date, icon)
            },
            isSubmitting = uiState.isSubmitting,
        )
    }

    // Dialog 2: Deposit to Goal (Top-up)
    if (uiState.showDepositGoalDialog && uiState.selectedGoalForDeposit != null) {
        DepositGoalDialog(
            isDark = isDark,
            goal = uiState.selectedGoalForDeposit!!,
            accounts = uiState.accounts,
            onDismiss = { viewModel.showDepositGoalDialog(null, false) },
            onConfirm = { sourceId, amount ->
                viewModel.initiateDepositGoal(uiState.selectedGoalForDeposit!!, sourceId, amount)
            },
            isSubmitting = uiState.isSubmitting,
        )
    }

    // Dialog 3: Withdraw from Goal
    if (uiState.showWithdrawGoalDialog && uiState.selectedGoalForWithdraw != null) {
        WithdrawGoalDialog(
            isDark = isDark,
            goal = uiState.selectedGoalForWithdraw!!,
            accounts = uiState.accounts,
            onDismiss = { viewModel.showWithdrawGoalDialog(null, false) },
            onConfirm = { destId, amount ->
                viewModel.withdrawFromGoal(uiState.selectedGoalForWithdraw!!.id, destId, amount)
            },
            isSubmitting = uiState.isSubmitting,
        )
    }

    // Dialog 4: Open Term Deposit (with Interest Calculator)
    if (uiState.showOpenDepositDialog) {
        OpenTermDepositDialog(
            isDark = isDark,
            accounts = uiState.accounts,
            onDismiss = { viewModel.showOpenDepositDialog(false) },
            onConfirm = { sourceId, principal, termMonths, rollover ->
                viewModel.initiateOpenTermDeposit(sourceId, principal, termMonths, rollover)
            },
            isSubmitting = uiState.isSubmitting,
        )
    }

    // Dialog 5: Settle Term Deposit
    if (uiState.showSettleDepositDialog && uiState.selectedDepositForSettle != null) {
        SettleTermDepositDialog(
            isDark = isDark,
            deposit = uiState.selectedDepositForSettle!!,
            accounts = uiState.accounts,
            onDismiss = { viewModel.showSettleDepositDialog(null, false) },
            onConfirm = { destId ->
                viewModel.settleTermDeposit(uiState.selectedDepositForSettle!!.id, destId)
            },
            isSubmitting = uiState.isSubmitting,
        )
    }

    // Unified Smart OTP / QĐ 2345 Auth Sheet
    if (uiState.showOtpDialog || uiState.showFaceDialog) {
        com.mebanking.app.ui.common.TransactionAuthSheet(
            transactionTitle = uiState.pendingAuthTitle,
            amount = uiState.pendingAuthAmount,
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

    // Unified E-Slip Receipt Dialog
    uiState.completedReceipt?.let { receipt ->
        com.mebanking.app.ui.common.ReceiptDialog(
            receipt = receipt,
            onDismiss = viewModel::dismissReceipt,
            onSaveTemplate = viewModel::saveTemplateFromReceipt,
            onNewTransaction = viewModel::dismissReceipt,
            onGoHome = {
                viewModel.dismissReceipt()
                onGoHome()
            },
            saveTemplateLabel = "Lưu danh mục",
        )
    }
}

@Composable
private fun SavingsSummaryBanner(
    totalAmount: Long,
    totalGoalSavings: Long,
    totalTermDeposits: Long,
    isBalanceVisible: Boolean,
    isDark: Boolean,
    onToggleBalanceVisibility: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bannerBrush = if (isDark) {
        Brush.linearGradient(
            listOf(
                Color(0xFF0A142D),
                Color(0xFF15295E),
                Color(0xFF1E3A8A),
            ),
        )
    } else {
        Brush.linearGradient(
            listOf(SavingsMidnightNavy, Color(0xFF172554), SavingsPrimaryBlue),
        )
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = if (isDark) BorderStroke(1.dp, HairlineBorderSelected) else null,
        shadowElevation = if (isDark) 0.dp else 4.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(bannerBrush),
        ) {
            // Subtle sunken wave pattern matching Home/Withdraw cards
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val primaryWave = Path().apply {
                    moveTo(0f, h * 0.72f)
                    cubicTo(w * 0.28f, h * 0.42f, w * 0.62f, h * 0.96f, w, h * 0.48f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(path = primaryWave, color = Color.White.copy(alpha = 0.055f))

                val secondaryWave = Path().apply {
                    moveTo(w * 0.15f, h * 0.20f)
                    cubicTo(w * 0.46f, h * 0.02f, w * 0.72f, h * 0.46f, w, h * 0.18f)
                }
                drawPath(
                    path = secondaryWave,
                    color = Color.White.copy(alpha = 0.07f),
                    style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "TỔNG TIỀN TÍCH LŨY",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                        )
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onToggleBalanceVisibility),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isBalanceVisible) MEBankingIcons.Eye else MEBankingIcons.EyeOff,
                                contentDescription = if (isBalanceVisible) "Ẩn số tiền" else "Hiện số tiền",
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isDark) IncomeEmerald.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(
                            1.dp,
                            if (isDark) IncomeEmerald.copy(alpha = 0.50f) else Color(0xFF7DD3FC).copy(alpha = 0.55f),
                        ),
                    ) {
                        Text(
                            text = "Lãi suất tới 6.8%",
                            color = if (isDark) Color(0xFF6EE7B7) else Color(0xFFE0F2FE),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    text = if (isBalanceVisible) CurrencyFormatter.formatVnd(totalAmount) else "•••••••• ₫",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "Heo đất mục tiêu",
                            color = Color.White.copy(alpha = 0.68f),
                            fontSize = 11.sp,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (isBalanceVisible) CurrencyFormatter.formatVnd(totalGoalSavings) else "•••••• ₫",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Sổ tiết kiệm Online",
                            color = Color.White.copy(alpha = 0.68f),
                            fontSize = 11.sp,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (isBalanceVisible) CurrencyFormatter.formatVnd(totalTermDeposits) else "•••••• ₫",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SavingsSegmentedControl(
    selectedTab: SavingsTab,
    onTabSelected: (SavingsTab) -> Unit,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val trackBg = if (isDark) CosmicCardSolid else Color(0xFFE2E8F0)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = trackBg,
        border = if (isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            SavingsTab.values().forEach { tab ->
                val isSelected = selectedTab == tab
                val icon = if (tab == SavingsTab.GOALS) MEBankingIcons.Savings else MEBankingIcons.Landmark

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .then(
                            when {
                                isDark && isSelected -> Modifier.background(
                                    Brush.horizontalGradient(listOf(Color(0xFF1D4ED8), Color(0xFF0284C7))),
                                )
                                !isDark && isSelected -> Modifier.background(Color.White)
                                else -> Modifier
                            },
                        )
                        .clickable { onTabSelected(tab) },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = when {
                                isDark && isSelected -> Color.White
                                isDark -> TextSecondaryDark
                                isSelected -> SavingsPrimaryBlue
                                else -> Color(0xFF64748B)
                            },
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = tab.title,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = when {
                                isDark && isSelected -> Color.White
                                isDark -> TextSecondaryDark
                                isSelected -> SavingsMidnightNavy
                                else -> Color(0xFF64748B)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalSavingsTabContent(
    goals: List<SavingsGoal>,
    isBalanceVisible: Boolean,
    isDark: Boolean,
    onDepositClick: (SavingsGoal) -> Unit,
    onWithdrawClick: (SavingsGoal) -> Unit,
    onDeleteClick: (SavingsGoal) -> Unit,
    onCreateNewClick: () -> Unit,
) {
    if (goals.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isDark) CosmicControlBg.copy(alpha = 0.75f) else SavingsSoftBlueBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MEBankingIcons.Savings,
                        contentDescription = null,
                        tint = if (isDark) PlatinumIce else SavingsPrimaryBlue,
                        modifier = Modifier.size(34.dp),
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "Chưa có heo đất mục tiêu nào",
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) TextPrimaryDark else SavingsMidnightNavy,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Tạo mục tiêu để bắt đầu tích lũy mua xe, du lịch, sắm đồ công nghệ!",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDark) TextSecondaryDark else Color(0xFF64748B),
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onCreateNewClick,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) ChampagneMetallicStart else SavingsPrimaryBlue,
                        contentColor = if (isDark) TextOnChampagne else Color.White,
                    ),
                ) {
                    Text("Tạo mục tiêu ngay", fontWeight = FontWeight.Bold)
                }
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(goals, key = { it.id }) { goal ->
                SavingsGoalCard(
                    goal = goal,
                    isBalanceVisible = isBalanceVisible,
                    isDark = isDark,
                    onDepositClick = { onDepositClick(goal) },
                    onWithdrawClick = { onWithdrawClick(goal) },
                    onDeleteClick = { onDeleteClick(goal) },
                )
            }
        }
    }
}

@Composable
private fun SavingsGoalCard(
    goal: SavingsGoal,
    isBalanceVisible: Boolean,
    isDark: Boolean,
    onDepositClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val formattedTargetDate = remember(goal.targetDate) { dateFormatter.format(Date(goal.targetDate)) }
    val percentInt = (goal.progressPercent * 100).toInt()
    var showMoreMenu by remember { mutableStateOf(false) }

    val cardBg = if (isDark) CosmicCardSurface else Color.White
    val cardBorder = if (isDark) CosmicBorderSubtle else SavingsCardBorder
    val primaryInk = if (isDark) TextPrimaryDark else SavingsMidnightNavy
    val secondaryInk = if (isDark) TextSecondaryDark else Color(0xFF64748B)
    val tintBg = if (isDark) CosmicControlBg.copy(alpha = 0.75f) else SavingsSoftBlueBg
    val tintInk = if (isDark) PlatinumIce else SavingsPrimaryBlue
    val isNearCompletion = goal.isCompleted || goal.progressPercent >= 0.82f
    val progressBarColor = if (isNearCompletion) {
        if (isDark) CosmicEmeraldText else SavingsEmerald
    } else {
        if (isDark) SapphireGlow else SavingsPrimaryBlue
    }
    val progressTrackColor = if (isDark) CosmicControlBg else Color(0xFFE2E8F0)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = if (isDark) 0.dp else 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Icon + Title + Percent Pill + Overflow Menu (•••)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = tintBg,
                        border = if (isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
                        modifier = Modifier.size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = goalCategoryIcon(goal.categoryIcon),
                                contentDescription = null,
                                tint = tintInk,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = goal.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = primaryInk,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Đích: $formattedTargetDate • Lãi ${goal.interestRate}%/năm",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = secondaryInk,
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (goal.isCompleted) {
                            if (isDark) CosmicEmeraldBg else Color(0xFFECFDF5)
                        } else if (isDark) {
                            CosmicControlBg
                        } else {
                            tintBg
                        },
                        border = if (isDark) {
                            BorderStroke(
                                0.8.dp,
                                if (goal.isCompleted) CosmicEmeraldText.copy(alpha = 0.4f) else SapphireGlow.copy(alpha = 0.30f),
                            )
                        } else {
                            null
                        },
                    ) {
                        Text(
                            text = if (goal.isCompleted) "Hoàn thành" else "$percentInt%",
                            color = if (goal.isCompleted) {
                                if (isDark) CosmicEmeraldText else SavingsEmerald
                            } else if (isDark) {
                                IceMist
                            } else {
                                tintInk
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }

                    Box {
                        IconButton(
                            onClick = { showMoreMenu = true },
                            modifier = Modifier.size(30.dp),
                        ) {
                            Icon(
                                imageVector = MEBankingIcons.MoreHoriz,
                                contentDescription = "Tùy chọn mục tiêu",
                                tint = secondaryInk,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        DropdownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false },
                        ) {
                            if (goal.currentAmount > 0) {
                                DropdownMenuItem(
                                    text = { Text("Tất toán / Rút tiền", fontSize = 14.sp) },
                                    onClick = {
                                        showMoreMenu = false
                                        onWithdrawClick()
                                    },
                                )
                            }
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Xóa mục tiêu",
                                        color = Color(0xFFDC2626),
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp,
                                    )
                                },
                                onClick = {
                                    showMoreMenu = false
                                    onDeleteClick()
                                },
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // 8dp Progress Bar
            if (isDark) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(progressTrackColor),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(goal.progressPercent.coerceIn(0f, 1f))
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (isNearCompletion) {
                                    Brush.horizontalGradient(listOf(Color(0xFF10B981), IncomeEmerald))
                                } else {
                                    UniverseProgressGradient
                                },
                            ),
                    )
                }
            } else {
                LinearProgressIndicator(
                    progress = { goal.progressPercent },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = progressBarColor,
                    trackColor = progressTrackColor,
                )
            }

            Spacer(Modifier.height(12.dp))

            // Amount Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Đã tích lũy", fontSize = 11.sp, color = secondaryInk)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (isBalanceVisible) CurrencyFormatter.formatVnd(goal.currentAmount) else "•••••• ₫",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = primaryInk,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Mục tiêu cần đạt", fontSize = 11.sp, color = secondaryInk)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (isBalanceVisible) CurrencyFormatter.formatVnd(goal.targetAmount) else "•••••• ₫",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = secondaryInk,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = if (isDark) Color.White.copy(alpha = 0.06f) else Color(0xFFF1F5F9))
            Spacer(Modifier.height(12.dp))

            // 50% - 50% Balanced Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onDepositClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) Color.Transparent else SavingsPrimaryBlue,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                            .then(
                                if (isDark) {
                                    Modifier.background(CosmicActionGradient)
                                } else {
                                    Modifier.background(SavingsPrimaryBlue)
                                },
                            )
                            .padding(horizontal = 12.dp),
                    ) {
                        Text("+ Nạp thêm", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                    }
                }

                OutlinedButton(
                    onClick = onWithdrawClick,
                    enabled = goal.currentAmount > 0,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isDark) CosmicControlBg.copy(alpha = 0.75f) else Color(0xFFF8FAFC),
                        contentColor = primaryInk,
                        disabledContainerColor = if (isDark) CosmicControlBg.copy(alpha = 0.35f) else Color(0xFFF8FAFC),
                        disabledContentColor = secondaryInk.copy(alpha = 0.5f),
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isDark) CosmicBorderSubtle else Color(0xFFCBD5E1),
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                    Text("Rút tiền", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun TermDepositTabContent(
    deposits: List<TermDeposit>,
    isBalanceVisible: Boolean,
    isDark: Boolean,
    onSettleClick: (TermDeposit) -> Unit,
    onOpenNewClick: () -> Unit,
) {
    if (deposits.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isDark) CosmicControlBg.copy(alpha = 0.75f) else SavingsSoftBlueBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MEBankingIcons.Landmark,
                        contentDescription = null,
                        tint = if (isDark) PlatinumIce else SavingsPrimaryBlue,
                        modifier = Modifier.size(34.dp),
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "Chưa có sổ tiết kiệm trực tuyến nào",
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) TextPrimaryDark else SavingsMidnightNavy,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Mở sổ tiết kiệm online nhận lãi suất tới 6.8%/năm chỉ từ 1.000.000 ₫!",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDark) TextSecondaryDark else Color(0xFF64748B),
                )
                Spacer(Modifier.height(16.dp))
                SavingsInterestRateTableCard(isDark = isDark)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onOpenNewClick,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) ChampagneMetallicStart else SavingsPrimaryBlue,
                        contentColor = if (isDark) TextOnChampagne else Color.White,
                    ),
                ) {
                    Text("Mở sổ tiết kiệm ngay", fontWeight = FontWeight.Bold)
                }
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "rate-table") {
                SavingsInterestRateTableCard(
                    isDark = isDark,
                    onOpenNewClick = onOpenNewClick,
                )
            }
            items(deposits, key = { it.id }) { deposit ->
                TermDepositCard(
                    deposit = deposit,
                    isBalanceVisible = isBalanceVisible,
                    isDark = isDark,
                    onSettleClick = { onSettleClick(deposit) },
                )
            }
        }
    }
}

@Composable
private fun SavingsInterestRateTableCard(
    isDark: Boolean,
    onOpenNewClick: (() -> Unit)? = null,
) {
    val rates = remember {
        listOf(
            Triple(1, "4.0%", false),
            Triple(3, "4.6%", false),
            Triple(6, "5.6%", false),
            Triple(12, "6.5%", false),
            Triple(18, "6.8%", true),
        )
    }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isDark) CosmicCardSurface else Color.White,
        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else SavingsCardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Bảng lãi suất Tiết kiệm Online",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = if (isDark) TextPrimaryDark else SavingsMidnightNavy,
                    )
                    Text(
                        text = "Cộng thêm lãi suất ưu đãi • Tái tục linh hoạt",
                        fontSize = 11.sp,
                        color = if (isDark) TextSecondaryDark else Color(0xFF64748B),
                    )
                }
                if (onOpenNewClick != null) {
                    TextButton(onClick = onOpenNewClick) {
                        Text(
                            text = "+ Mở sổ",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = if (isDark) ChampagneRose else SavingsPrimaryBlue,
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                rates.forEach { (months, rateLabel, isTop) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            isDark && isTop -> ChampagneRose.copy(alpha = 0.16f)
                            isDark -> CosmicControlBg
                            isTop -> SavingsSoftBlueBg
                            else -> Color(0xFFF8FAFC)
                        },
                        border = BorderStroke(
                            width = if (isTop) 1.2.dp else 0.8.dp,
                            color = when {
                                isDark && isTop -> ChampagneRose.copy(alpha = 0.7f)
                                isDark -> CosmicBorderSubtle
                                isTop -> SavingsPrimaryBlue.copy(alpha = 0.55f)
                                else -> SavingsCardBorder
                            },
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "${months}T",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark) TextSecondaryDark else Color(0xFF475569),
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = rateLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = when {
                                    isDark && isTop -> ChampagneMetallicStart
                                    isDark -> CosmicEmeraldText
                                    isTop -> SavingsPrimaryBlue
                                    else -> SavingsMidnightNavy
                                },
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TermDepositCard(
    deposit: TermDeposit,
    isBalanceVisible: Boolean,
    isDark: Boolean,
    onSettleClick: () -> Unit,
) {
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val startDateStr = remember(deposit.startDate) { dateFormatter.format(Date(deposit.startDate)) }
    val maturityDateStr = remember(deposit.maturityDate) { dateFormatter.format(Date(deposit.maturityDate)) }
    val isActive = deposit.status == TermDepositStatus.ACTIVE

    val cardBg = if (isDark) CosmicCardSurface else Color.White
    val cardBorder = if (isDark) CosmicBorderSubtle else SavingsCardBorder
    val primaryInk = if (isDark) TextPrimaryDark else SavingsMidnightNavy
    val secondaryInk = if (isDark) TextSecondaryDark else Color(0xFF64748B)
    val tintBg = if (isDark) CosmicControlBg.copy(alpha = 0.75f) else SavingsSoftBlueBg
    val tintInk = if (isDark) PlatinumIce else SavingsPrimaryBlue

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isActive) cardBg else cardBg.copy(alpha = 0.75f),
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = if (isDark) 0.dp else if (isActive) 2.dp else 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Deposit Number + Interest Rate Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = tintBg,
                        border = if (isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = MEBankingIcons.Landmark,
                                contentDescription = null,
                                tint = tintInk,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = deposit.depositNumber,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        color = primaryInk,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isActive) {
                        if (isDark) CosmicEmeraldBg else Color(0xFFFEF3C7)
                    } else {
                        if (isDark) CosmicControlBg else Color(0xFFF1F5F9)
                    },
                    border = if (isDark) {
                        BorderStroke(
                            0.8.dp,
                            if (isActive) IncomeEmerald.copy(alpha = 0.45f) else CosmicBorderSubtle,
                        )
                    } else {
                        null
                    },
                ) {
                    Text(
                        text = if (isActive) "Lãi ${deposit.interestRate}%/năm" else "Đã tất toán",
                        color = if (isActive) {
                            if (isDark) Color(0xFF6EE7B7) else Color(0xFFB45309)
                        } else {
                            secondaryInk
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Main Info: Principal & Projected Interest
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Tiền gửi gốc", fontSize = 11.sp, color = secondaryInk)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (isBalanceVisible) CurrencyFormatter.formatVnd(deposit.principalAmount) else "•••••• ₫",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryInk,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Tiền lãi dự kiến", fontSize = 11.sp, color = secondaryInk)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (isBalanceVisible) "+ " + CurrencyFormatter.formatVnd(deposit.projectedInterestAtMaturity) else "+ •••••• ₫",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFF34D399) else SavingsEmerald,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Kỳ hạn: ${deposit.termMonths} tháng ($startDateStr - $maturityDateStr)",
                style = MaterialTheme.typography.bodySmall,
                color = secondaryInk,
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Tái tục: ${deposit.rolloverOption.title}",
                fontSize = 11.sp,
                color = secondaryInk,
            )

            if (isActive) {
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = if (isDark) Color.White.copy(alpha = 0.06f) else Color(0xFFF1F5F9))
                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = onSettleClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) Color.Transparent else SavingsPrimaryBlue,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                            .then(
                                if (isDark) Modifier.background(CosmicActionGradient)
                                else Modifier.background(SavingsPrimaryBlue),
                            ),
                    ) {
                        Text("Tất toán sổ", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

// Dialog: Create Goal
@Composable
private fun CreateGoalDialog(
    isDark: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (name: String, targetAmount: Long, targetDate: Long, icon: String) -> Unit,
    isSubmitting: Boolean,
) {
    var name by remember { mutableStateOf("") }
    var targetStr by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf("🎯") }
    var durationMonths by remember { mutableStateOf(6) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val icons = listOf("🎯", "✈️", "🚗", "📱", "💻", "🏠", "🛡️", "🎓", "🎁", "💍")
    val monthOptions = listOf(1, 3, 6, 12, 24)
    val textFieldColors = if (isDark) cosmicOutlinedTextFieldColors() else OutlinedTextFieldDefaults.colors()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CosmicCardSolid else Color.White,
        titleContentColor = if (isDark) TextPrimaryDark else SavingsMidnightNavy,
        textContentColor = if (isDark) TextSecondaryDark else SavingsMidnightNavy,
        title = { Text("Tạo heo đất mục tiêu mới", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Chọn biểu tượng:", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(icons) { iconKey ->
                        val isSelected = selectedIcon == iconKey
                        Surface(
                            shape = CircleShape,
                            color = when {
                                isDark && isSelected -> ChampagneRose.copy(alpha = 0.22f)
                                isDark -> CosmicControlBg
                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = if (isDark) BorderStroke(1.dp, if (isSelected) ChampagneRose else CosmicBorderSubtle) else null,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable { selectedIcon = iconKey },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = goalCategoryIcon(iconKey),
                                    contentDescription = null,
                                    tint = when {
                                        isDark && isSelected -> ChampagneRose
                                        isDark -> TextSecondaryDark
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tên mục tiêu (VD: Đổi xe máy)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = targetStr,
                    onValueChange = { if (it.all(Char::isDigit)) targetStr = it },
                    label = { Text("Số tiền mục tiêu (₫)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text("Thời hạn tích lũy:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    monthOptions.forEach { months ->
                        val isSelected = durationMonths == months
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isDark && isSelected -> ChampagneRose.copy(alpha = 0.20f)
                                isDark -> CosmicControlBg
                                isSelected -> SavingsPrimaryBlue
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = if (isDark) BorderStroke(1.dp, if (isSelected) ChampagneRose else CosmicBorderSubtle) else null,
                            modifier = Modifier.clickable { durationMonths = months },
                        ) {
                            Text(
                                text = "$months thg",
                                color = when {
                                    isDark && isSelected -> ChampagneRose
                                    isDark -> TextSecondaryDark
                                    isSelected -> Color.White
                                    else -> MaterialTheme.colorScheme.onSurface
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                if (errorMsg != null) {
                    Text(errorMsg!!, color = CosmicCrimsonAlert, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = targetStr.toLongOrNull() ?: 0L
                    if (name.isBlank()) {
                        errorMsg = "Vui lòng nhập tên mục tiêu"
                    } else if (target < 100_000L) {
                        errorMsg = "Số tiền tối thiểu là 100.000 ₫"
                    } else {
                        val targetDate = System.currentTimeMillis() + (durationMonths.toLong() * 30L * 24 * 3600 * 1000)
                        onConfirm(name, target, targetDate, selectedIcon)
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) ChampagneMetallicStart else SavingsPrimaryBlue,
                    contentColor = if (isDark) TextOnChampagne else Color.White,
                ),
            ) {
                if (isSubmitting) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = if (isDark) TextOnChampagne else Color.White)
                else Text("Tạo mục tiêu", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = if (isDark) TextSecondaryDark else SavingsMidnightNavy)
            }
        },
    )
}

// Dialog: Deposit to Goal
@Composable
private fun DepositGoalDialog(
    isDark: Boolean,
    goal: SavingsGoal,
    accounts: List<Account>,
    onDismiss: () -> Unit,
    onConfirm: (sourceAccountId: Long, amount: Long) -> Unit,
    isSubmitting: Boolean,
) {
    var amountStr by remember { mutableStateOf("") }
    var selectedAccountId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: 0L) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val quickAmounts = listOf(200_000L, 500_000L, 1_000_000L, 2_000_000L, 5_000_000L)
    val textFieldColors = if (isDark) cosmicOutlinedTextFieldColors() else OutlinedTextFieldDefaults.colors()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CosmicCardSolid else Color.White,
        titleContentColor = if (isDark) TextPrimaryDark else SavingsMidnightNavy,
        textContentColor = if (isDark) TextSecondaryDark else SavingsMidnightNavy,
        title = { Text("Nạp tiền vào \"${goal.name}\"", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Chọn tài khoản nguồn:", style = MaterialTheme.typography.labelSmall)
                accounts.forEach { acc ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedAccountId = acc.id }
                            .padding(vertical = 4.dp),
                    ) {
                        RadioButton(
                            selected = selectedAccountId == acc.id,
                            onClick = { selectedAccountId = acc.id },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = if (isDark) ChampagneRose else SavingsPrimaryBlue,
                                unselectedColor = if (isDark) TextSecondaryDark else SavingsMidnightNavy,
                            ),
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${acc.accountNumber} • ${acc.accountType}",
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark) TextPrimaryDark else SavingsMidnightNavy,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                            Text(
                                text = "Khả dụng: ${CurrencyFormatter.formatVnd(acc.balance)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (acc.balance > 0L) CosmicEmeraldText else TextSecondaryDark,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { if (it.all(Char::isDigit)) amountStr = it },
                    label = { Text("Số tiền nạp (₫)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickAmounts) { amt ->
                        val active = amountStr == amt.toString()
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isDark && active -> ChampagneRose.copy(alpha = 0.2f)
                                isDark -> CosmicControlBg
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = if (isDark) BorderStroke(1.dp, if (active) ChampagneRose else CosmicBorderSubtle) else null,
                            modifier = Modifier.clickable { amountStr = amt.toString() },
                        ) {
                            Text(
                                text = "+${CurrencyFormatter.formatVnd(amt)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark && active) ChampagneRose else if (isDark) TextPrimaryDark else SavingsMidnightNavy,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            )
                        }
                    }
                }

                if (errorMsg != null) {
                    Text(errorMsg!!, color = CosmicCrimsonAlert, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountStr.toLongOrNull() ?: 0L
                    if (amount <= 0) {
                        errorMsg = "Vui lòng nhập số tiền hợp lệ"
                    } else {
                        onConfirm(selectedAccountId, amount)
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) ChampagneMetallicStart else SavingsPrimaryBlue,
                    contentColor = if (isDark) TextOnChampagne else Color.White,
                ),
            ) {
                if (isSubmitting) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = if (isDark) TextOnChampagne else Color.White)
                else Text("Xác nhận nạp", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = if (isDark) TextSecondaryDark else SavingsMidnightNavy)
            }
        },
    )
}

// Dialog: Withdraw from Goal
@Composable
private fun WithdrawGoalDialog(
    isDark: Boolean,
    goal: SavingsGoal,
    accounts: List<Account>,
    onDismiss: () -> Unit,
    onConfirm: (destAccountId: Long, amount: Long) -> Unit,
    isSubmitting: Boolean,
) {
    var amountStr by remember { mutableStateOf(goal.currentAmount.toString()) }
    var selectedAccountId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: 0L) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val textFieldColors = if (isDark) cosmicOutlinedTextFieldColors() else OutlinedTextFieldDefaults.colors()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CosmicCardSolid else Color.White,
        titleContentColor = if (isDark) TextPrimaryDark else SavingsMidnightNavy,
        textContentColor = if (isDark) TextSecondaryDark else SavingsMidnightNavy,
        title = { Text("Rút tiền về tài khoản", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Số tiền có thể rút từ \"${goal.name}\": ${CurrencyFormatter.formatVnd(goal.currentAmount)}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = if (isDark) TextPrimaryDark else SavingsMidnightNavy,
                )

                Text("Chọn tài khoản nhận:", style = MaterialTheme.typography.labelSmall)
                accounts.forEach { acc ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedAccountId = acc.id }
                            .padding(vertical = 4.dp),
                    ) {
                        RadioButton(
                            selected = selectedAccountId == acc.id,
                            onClick = { selectedAccountId = acc.id },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = if (isDark) ChampagneRose else SavingsPrimaryBlue,
                                unselectedColor = if (isDark) TextSecondaryDark else SavingsMidnightNavy,
                            ),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "${acc.accountNumber} • ${CurrencyFormatter.formatVnd(acc.balance)}",
                            color = if (isDark) TextPrimaryDark else SavingsMidnightNavy,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                    }
                }

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { if (it.all(Char::isDigit)) amountStr = it },
                    label = { Text("Số tiền rút (₫)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (errorMsg != null) {
                    Text(errorMsg!!, color = CosmicCrimsonAlert, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountStr.toLongOrNull() ?: 0L
                    if (amount <= 0 || amount > goal.currentAmount) {
                        errorMsg = "Số tiền rút không hợp lệ"
                    } else {
                        onConfirm(selectedAccountId, amount)
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) ChampagneMetallicStart else SavingsPrimaryBlue,
                    contentColor = if (isDark) TextOnChampagne else Color.White,
                ),
            ) {
                if (isSubmitting) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = if (isDark) TextOnChampagne else Color.White)
                else Text("Rút tiền ngay", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = if (isDark) TextSecondaryDark else SavingsMidnightNavy)
            }
        },
    )
}

// Dialog: Open Term Deposit (with Interactive Interest Calculator)
@Composable
private fun OpenTermDepositDialog(
    isDark: Boolean,
    accounts: List<Account>,
    onDismiss: () -> Unit,
    onConfirm: (sourceAccountId: Long, principal: Long, termMonths: Int, rollover: RolloverOption) -> Unit,
    isSubmitting: Boolean,
) {
    var principalStr by remember { mutableStateOf("10000000") }
    var selectedTermMonths by remember { mutableStateOf(6) }
    var selectedRollover by remember { mutableStateOf(RolloverOption.PRINCIPAL_AND_INTEREST) }
    var selectedAccountId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: 0L) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val principal = principalStr.toLongOrNull() ?: 0L
    val rate = when (selectedTermMonths) {
        1 -> 4.0
        3 -> 4.6
        6 -> 5.6
        12 -> 6.5
        18 -> 6.8
        else -> 5.0
    }
    val estimatedInterest = (principal * (rate / 100.0) * (selectedTermMonths / 12.0)).toLong()
    val totalPayout = principal + estimatedInterest

    val termRates = listOf(1 to 4.0, 3 to 4.6, 6 to 5.6, 12 to 6.5, 18 to 6.8)
    val textFieldColors = if (isDark) cosmicOutlinedTextFieldColors() else OutlinedTextFieldDefaults.colors()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CosmicCardSolid else Color.White,
        titleContentColor = if (isDark) TextPrimaryDark else SavingsMidnightNavy,
        textContentColor = if (isDark) TextSecondaryDark else SavingsMidnightNavy,
        title = { Text("Mở sổ tiết kiệm Online", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Tài khoản trích tiền:", style = MaterialTheme.typography.labelSmall)
                accounts.forEach { acc ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedAccountId = acc.id }
                            .padding(vertical = 2.dp),
                    ) {
                        RadioButton(
                            selected = selectedAccountId == acc.id,
                            onClick = { selectedAccountId = acc.id },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = if (isDark) ChampagneRose else SavingsPrimaryBlue,
                                unselectedColor = if (isDark) TextSecondaryDark else SavingsMidnightNavy,
                            ),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "${acc.accountNumber} (${CurrencyFormatter.formatVnd(acc.balance)})",
                            fontSize = 13.sp,
                            color = if (isDark) TextPrimaryDark else SavingsMidnightNavy,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                    }
                }

                OutlinedTextField(
                    value = principalStr,
                    onValueChange = { if (it.all(Char::isDigit)) principalStr = it },
                    label = { Text("Số tiền gửi (Tối thiểu 1.000.000 ₫)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text("Chọn kỳ hạn gửi:", style = MaterialTheme.typography.labelSmall)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    termRates.chunked(3).forEach { rowRates ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            rowRates.forEach { (months, r) ->
                                val selected = selectedTermMonths == months
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        isDark && selected -> ChampagneRose.copy(alpha = 0.20f)
                                        isDark -> CosmicControlBg
                                        selected -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    border = if (isDark) BorderStroke(1.dp, if (selected) ChampagneRose else CosmicBorderSubtle) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedTermMonths = months },
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(
                                            "$months tháng",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (isDark) TextPrimaryDark else SavingsMidnightNavy,
                                        )
                                        Text(
                                            "$r%/năm",
                                            color = if (isDark) ChampagneRose else SavingsPrimaryBlue,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            style = TextStyle(fontFeatureSettings = "tnum"),
                                        )
                                    }
                                }
                            }
                            if (rowRates.size < 3) {
                                repeat(3 - rowRates.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDark) CosmicInputBg else SavingsSoftBlueBg,
                    border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else Color(0xFFDBEAFE)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                "Tiền lãi dự tính:",
                                fontSize = 12.sp,
                                color = if (isDark) TextSecondaryDark else SavingsPrimaryBlue,
                            )
                            Text(
                                text = CurrencyFormatter.formatVnd(estimatedInterest),
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) CosmicEmeraldText else SavingsEmerald,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                "Tổng nhận khi đáo hạn:",
                                fontSize = 12.sp,
                                color = if (isDark) TextSecondaryDark else SavingsPrimaryBlue,
                            )
                            Text(
                                text = CurrencyFormatter.formatVnd(totalPayout),
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isDark) ChampagneMetallicStart else SavingsMidnightNavy,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                    }
                }

                Text("Phương thức tái tục:", style = MaterialTheme.typography.labelSmall)
                RolloverOption.entries.forEach { option ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedRollover = option }
                            .padding(vertical = 4.dp),
                    ) {
                        RadioButton(
                            selected = selectedRollover == option,
                            onClick = { selectedRollover = option },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = if (isDark) ChampagneRose else SavingsPrimaryBlue,
                                unselectedColor = if (isDark) TextSecondaryDark else SavingsMidnightNavy,
                            ),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = option.title,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = if (isDark) TextPrimaryDark else SavingsMidnightNavy,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                if (errorMsg != null) {
                    Text(errorMsg!!, color = CosmicCrimsonAlert, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (principal < 1_000_000L) {
                        errorMsg = "Số tiền gửi tối thiểu là 1.000.000 ₫"
                    } else {
                        onConfirm(selectedAccountId, principal, selectedTermMonths, selectedRollover)
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) ChampagneMetallicStart else SavingsPrimaryBlue,
                    contentColor = if (isDark) TextOnChampagne else Color.White,
                ),
            ) {
                if (isSubmitting) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = if (isDark) TextOnChampagne else Color.White)
                else Text("Xác nhận mở sổ", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = if (isDark) TextSecondaryDark else SavingsMidnightNavy)
            }
        },
    )
}

// Dialog: Settle Term Deposit
@Composable
private fun SettleTermDepositDialog(
    isDark: Boolean,
    deposit: TermDeposit,
    accounts: List<Account>,
    onDismiss: () -> Unit,
    onConfirm: (destAccountId: Long) -> Unit,
    isSubmitting: Boolean,
) {
    var selectedAccountId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: 0L) }
    val payout = deposit.principalAmount + deposit.projectedInterestAtMaturity

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CosmicCardSolid else Color.White,
        titleContentColor = if (isDark) TextPrimaryDark else SavingsMidnightNavy,
        textContentColor = if (isDark) TextSecondaryDark else SavingsMidnightNavy,
        title = { Text("Tất toán sổ ${deposit.depositNumber}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Bạn có chắc chắn muốn tất toán sổ tiết kiệm này?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isDark) TextPrimaryDark else SavingsMidnightNavy,
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDark) CosmicInputBg else MaterialTheme.colorScheme.surfaceVariant,
                    border = if (isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Tiền gốc:", style = MaterialTheme.typography.bodySmall)
                            Text(
                                CurrencyFormatter.formatVnd(deposit.principalAmount),
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) TextPrimaryDark else SavingsMidnightNavy,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Tiền lãi:", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "+ ${CurrencyFormatter.formatVnd(deposit.projectedInterestAtMaturity)}",
                                color = if (isDark) CosmicEmeraldText else SavingsEmerald,
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                        HorizontalDivider(
                            Modifier.padding(vertical = 6.dp),
                            color = if (isDark) Color.White.copy(alpha = 0.08f) else SavingsCardBorder,
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Tổng tiền nhận:", fontWeight = FontWeight.Bold, color = if (isDark) TextPrimaryDark else SavingsMidnightNavy)
                            Text(
                                CurrencyFormatter.formatVnd(payout),
                                color = if (isDark) ChampagneMetallicStart else SavingsPrimaryBlue,
                                fontWeight = FontWeight.ExtraBold,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                    }
                }

                Text("Tài khoản thụ hưởng:", style = MaterialTheme.typography.labelSmall)
                accounts.forEach { acc ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedAccountId = acc.id }
                            .padding(vertical = 2.dp),
                    ) {
                        RadioButton(
                            selected = selectedAccountId == acc.id,
                            onClick = { selectedAccountId = acc.id },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = if (isDark) ChampagneRose else SavingsPrimaryBlue,
                                unselectedColor = if (isDark) TextSecondaryDark else SavingsMidnightNavy,
                            ),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "${acc.accountNumber} • ${CurrencyFormatter.formatVnd(acc.balance)}",
                            color = if (isDark) TextPrimaryDark else SavingsMidnightNavy,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedAccountId) },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) ChampagneMetallicStart else SavingsPrimaryBlue,
                    contentColor = if (isDark) TextOnChampagne else Color.White,
                ),
            ) {
                if (isSubmitting) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = if (isDark) TextOnChampagne else Color.White)
                else Text("Tất toán ngay", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = if (isDark) TextSecondaryDark else SavingsMidnightNavy)
            }
        },
    )
}


private fun goalCategoryIcon(iconKey: String): ImageVector = when (iconKey) {
    "🎯", "goal" -> MEBankingIcons.Target
    "✈️", "flight" -> MEBankingIcons.Plane
    "🚗", "car" -> MEBankingIcons.Car
    "📱", "phone" -> MEBankingIcons.Smartphone
    "💻", "laptop" -> MEBankingIcons.Laptop
    "🏠", "home" -> MEBankingIcons.Home
    "🛡️", "shield" -> MEBankingIcons.ShieldCheck
    "🎓", "school" -> MEBankingIcons.GraduationCap
    "🎁", "gift" -> MEBankingIcons.Gift
    "💍", "diamond" -> MEBankingIcons.Diamond
    else -> MEBankingIcons.Savings
}
