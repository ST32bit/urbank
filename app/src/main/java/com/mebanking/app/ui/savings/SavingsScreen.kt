package com.mebanking.app.ui.savings

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SavingsViewModel = run {
        val app = LocalContext.current.applicationContext as MEbankingApplication
        viewModel(factory = app.container.viewModelFactory)
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Tiết kiệm & Tích lũy", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    if (uiState.selectedTab == SavingsTab.GOALS) {
                        TextButton(onClick = { viewModel.showCreateGoalDialog(true) }) {
                            Text("+ Mục tiêu mới", fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        TextButton(onClick = { viewModel.showOpenDepositDialog(true) }) {
                            Text("+ Mở sổ mới", fontWeight = FontWeight.SemiBold)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // Savings Overview Header Card
            SavingsSummaryBanner(
                totalAmount = uiState.totalSavingsAmount,
                modifier = Modifier.padding(16.dp),
            )

            // Tab Selector
            TabRow(
                selectedTabIndex = uiState.selectedTab.ordinal,
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                SavingsTab.values().forEach { tab ->
                    Tab(
                        selected = uiState.selectedTab == tab,
                        onClick = { viewModel.selectTab(tab) },
                        text = {
                            Text(
                                text = tab.title,
                                fontWeight = if (uiState.selectedTab == tab) FontWeight.Bold else FontWeight.Normal,
                            )
                        },
                    )
                }
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                when (uiState.selectedTab) {
                    SavingsTab.GOALS -> {
                        GoalSavingsTabContent(
                            goals = uiState.goals,
                            onDepositClick = { viewModel.showDepositGoalDialog(it, true) },
                            onWithdrawClick = { viewModel.showWithdrawGoalDialog(it, true) },
                            onDeleteClick = { viewModel.deleteGoal(it.id) },
                            onCreateNewClick = { viewModel.showCreateGoalDialog(true) },
                        )
                    }
                    SavingsTab.TERM_DEPOSIT -> {
                        TermDepositTabContent(
                            deposits = uiState.termDeposits,
                            onSettleClick = { viewModel.showSettleDepositDialog(it, true) },
                            onOpenNewClick = { viewModel.showOpenDepositDialog(true) },
                        )
                    }
                }
            }
        }
    }

    // Dialog 1: Create New Savings Goal
    if (uiState.showCreateGoalDialog) {
        CreateGoalDialog(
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
            goal = uiState.selectedGoalForDeposit!!,
            accounts = uiState.accounts,
            onDismiss = { viewModel.showDepositGoalDialog(null, false) },
            onConfirm = { sourceId, amount ->
                viewModel.depositToGoal(uiState.selectedGoalForDeposit!!.id, sourceId, amount)
            },
            isSubmitting = uiState.isSubmitting,
        )
    }

    // Dialog 3: Withdraw from Goal
    if (uiState.showWithdrawGoalDialog && uiState.selectedGoalForWithdraw != null) {
        WithdrawGoalDialog(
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
            accounts = uiState.accounts,
            onDismiss = { viewModel.showOpenDepositDialog(false) },
            onConfirm = { sourceId, principal, termMonths, rollover ->
                viewModel.openTermDeposit(sourceId, principal, termMonths, rollover)
            },
            isSubmitting = uiState.isSubmitting,
        )
    }

    // Dialog 5: Settle Term Deposit
    if (uiState.showSettleDepositDialog && uiState.selectedDepositForSettle != null) {
        SettleTermDepositDialog(
            deposit = uiState.selectedDepositForSettle!!,
            accounts = uiState.accounts,
            onDismiss = { viewModel.showSettleDepositDialog(null, false) },
            onConfirm = { destId ->
                viewModel.settleTermDeposit(uiState.selectedDepositForSettle!!.id, destId)
            },
            isSubmitting = uiState.isSubmitting,
        )
    }
}

@Composable
private fun SavingsSummaryBanner(
    totalAmount: Long,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0B1228), Color(0xFF1A1B4B), Color(0xFF4338CA))
                    )
                )
                .padding(20.dp),
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "TỔNG TIỀN TÍCH LŨY",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.2f),
                    ) {
                        Text(
                            text = "Lãi suất tới 6.5%",
                            color = Color(0xFFFDE68A),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    text = CurrencyFormatter.formatVnd(totalAmount),
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "Sinh lời mỗi ngày • Rút gốc linh hoạt 24/7 an toàn",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
private fun GoalSavingsTabContent(
    goals: List<SavingsGoal>,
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
                        .clip(CircleShape)
                        .background(Color(0xFFEEF2FF)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Savings,
                        contentDescription = null,
                        tint = Color(0xFF5B5FE9),
                        modifier = Modifier.size(36.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text("Chưa có heo đất mục tiêu nào", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Tạo mục tiêu để bắt đầu tích lũy mua xe, du lịch, sắm đồ công nghệ!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = onCreateNewClick) {
                    Text("Tạo mục tiêu ngay")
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
    onDepositClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val formattedTargetDate = remember(goal.targetDate) { dateFormatter.format(Date(goal.targetDate)) }
    val percentInt = (goal.progressPercent * 100).toInt()

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Icon + Title + Percent Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEEF2FF)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = goalCategoryIcon(goal.categoryIcon),
                            contentDescription = null,
                            tint = Color(0xFF5B5FE9),
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = goal.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Đích: $formattedTargetDate • Lãi ${goal.interestRate}%/năm",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (goal.isCompleted) Color(0xFFA855F7) else MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = if (goal.isCompleted) "Hoàn thành!" else "$percentInt%",
                        color = if (goal.isCompleted) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Progress Bar
            LinearProgressIndicator(
                progress = { goal.progressPercent },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Color(0xFF5B5FE9),
                trackColor = Color(0xFFE0E7FF),
            )

            Spacer(Modifier.height(10.dp))

            // Amount stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Đã tích lũy", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                    Text(
                        text = CurrencyFormatter.formatVnd(goal.currentAmount),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF5B5FE9),
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Mục tiêu cần đạt", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                    Text(
                        text = CurrencyFormatter.formatVnd(goal.targetAmount),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            HorizontalDivider(Modifier.padding(vertical = 12.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onDepositClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5B5FE9)),
                ) {
                    Text("+ Nạp tiền")
                }

                OutlinedButton(
                    onClick = onWithdrawClick,
                    enabled = goal.currentAmount > 0,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Rút tiền")
                }

                TextButton(onClick = onDeleteClick) {
                    Text("Xóa", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun TermDepositTabContent(
    deposits: List<TermDeposit>,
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
                        .clip(CircleShape)
                        .background(Color(0xFFDBEAFE)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = Color(0xFF2563EB),
                        modifier = Modifier.size(36.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text("Chưa có sổ tiết kiệm trực tuyến nào", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Mở sổ tiết kiệm online nhận lãi suất tới 6.5%/năm chỉ từ 1.000.000 ₫!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = onOpenNewClick) {
                    Text("Mở sổ tiết kiệm ngay")
                }
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(deposits, key = { it.id }) { deposit ->
                TermDepositCard(
                    deposit = deposit,
                    onSettleClick = { onSettleClick(deposit) },
                )
            }
        }
    }
}

@Composable
private fun TermDepositCard(
    deposit: TermDeposit,
    onSettleClick: () -> Unit,
) {
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val startDateStr = remember(deposit.startDate) { dateFormatter.format(Date(deposit.startDate)) }
    val maturityDateStr = remember(deposit.maturityDate) { dateFormatter.format(Date(deposit.maturityDate)) }
    val isActive = deposit.status == TermDepositStatus.ACTIVE

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
        ),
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
                    Icon(
                        imageVector = Icons.Rounded.AccountBalance,
                        contentDescription = null,
                        tint = Color(0xFF5B5FE9),
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = deposit.depositNumber,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isActive) Color(0xFFFEF3C7) else Color(0xFFE2E8F0),
                ) {
                    Text(
                        text = if (isActive) "Lãi ${deposit.interestRate}%/năm" else "Đã tất toán",
                        color = if (isActive) Color(0xFFB45309) else Color(0xFF64748B),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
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
                    Text("Tiền gửi gốc", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                    Text(
                        text = CurrencyFormatter.formatVnd(deposit.principalAmount),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Tiền lãi dự kiến", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                    Text(
                        text = "+ " + CurrencyFormatter.formatVnd(deposit.projectedInterestAtMaturity),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF5B5FE9),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Period dates & Rollover option
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Kỳ hạn: ${deposit.termMonths} tháng ($startDateStr - $maturityDateStr)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Tái tục: ${deposit.rolloverOption.title}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
            )

            if (isActive) {
                HorizontalDivider(Modifier.padding(vertical = 12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Button(
                        onClick = onSettleClick,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    ) {
                        Text("Tất toán sổ")
                    }
                }
            }
        }
    }
}

// Dialog: Create Goal
@Composable
private fun CreateGoalDialog(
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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tạo heo đất mục tiêu mới", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Vector Icon Picker
                Text("Chọn biểu tượng:", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(icons) { iconKey ->
                        val isSelected = selectedIcon == iconKey
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { selectedIcon = iconKey },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = goalCategoryIcon(iconKey),
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tên mục tiêu (VD: Đổi xe máy)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = targetStr,
                    onValueChange = { if (it.all(Char::isDigit)) targetStr = it },
                    label = { Text("Số tiền mục tiêu (₫)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text("Thời hạn tích lũy:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    monthOptions.forEach { months ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (durationMonths == months) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { durationMonths = months },
                        ) {
                            Text(
                                text = "$months thg",
                                color = if (durationMonths == months) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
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
            ) {
                if (isSubmitting) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White)
                else Text("Tạo mục tiêu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
    )
}

// Dialog: Deposit to Goal
@Composable
private fun DepositGoalDialog(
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

    AlertDialog(
        onDismissRequest = onDismiss,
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
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${acc.accountNumber} • ${acc.accountType}", fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "Khả dụng: ${CurrencyFormatter.formatVnd(acc.balance)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (acc.balance > 0L) Color(0xFF34D399) else MaterialTheme.colorScheme.onSurfaceVariant,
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
                    modifier = Modifier.fillMaxWidth(),
                )

                // Quick Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickAmounts) { amt ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { amountStr = amt.toString() },
                        ) {
                            Text(
                                text = "+${CurrencyFormatter.formatVnd(amt)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            )
                        }
                    }
                }

                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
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
            ) {
                if (isSubmitting) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White)
                else Text("Xác nhận nạp")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
    )
}

// Dialog: Withdraw from Goal
@Composable
private fun WithdrawGoalDialog(
    goal: SavingsGoal,
    accounts: List<Account>,
    onDismiss: () -> Unit,
    onConfirm: (destAccountId: Long, amount: Long) -> Unit,
    isSubmitting: Boolean,
) {
    var amountStr by remember { mutableStateOf(goal.currentAmount.toString()) }
    var selectedAccountId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: 0L) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rút tiền về tài khoản", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Số tiền có thể rút từ \"${goal.name}\": ${CurrencyFormatter.formatVnd(goal.currentAmount)}",
                    style = MaterialTheme.typography.bodyMedium,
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
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("${acc.accountNumber} • ${CurrencyFormatter.formatVnd(acc.balance)}")
                    }
                }

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { if (it.all(Char::isDigit)) amountStr = it },
                    label = { Text("Số tiền rút (₫)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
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
            ) {
                if (isSubmitting) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White)
                else Text("Rút tiền ngay")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
    )
}

// Dialog: Open Term Deposit (with Interactive Interest Calculator)
@Composable
private fun OpenTermDepositDialog(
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
        else -> 5.0
    }
    val estimatedInterest = (principal * (rate / 100.0) * (selectedTermMonths / 12.0)).toLong()
    val totalPayout = principal + estimatedInterest

    val termRates = listOf(1 to 4.0, 3 to 4.6, 6 to 5.6, 12 to 6.5)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mở sổ tiết kiệm Online", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("${acc.accountNumber} (${CurrencyFormatter.formatVnd(acc.balance)})", fontSize = 13.sp)
                    }
                }

                OutlinedTextField(
                    value = principalStr,
                    onValueChange = { if (it.all(Char::isDigit)) principalStr = it },
                    label = { Text("Số tiền gửi (Tối thiểu 1.000.000 ₫)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                // Select Term
                Text("Chọn kỳ hạn gửi:", style = MaterialTheme.typography.labelSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    termRates.forEach { (months, r) ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selectedTermMonths == months) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTermMonths = months },
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text("$months tháng", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("$r%/năm", color = Color(0xFF5B5FE9), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Interactive Interest Calculation Card
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF3F0FF),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Tiền lãi dự tính:", fontSize = 12.sp, color = Color(0xFF4338CA))
                            Text(
                                text = CurrencyFormatter.formatVnd(estimatedInterest),
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF5B5FE9),
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Tổng nhận khi đáo hạn:", fontSize = 12.sp, color = Color(0xFF4338CA))
                            Text(
                                text = CurrencyFormatter.formatVnd(totalPayout),
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0B1228),
                            )
                        }
                    }
                }

                // Rollover Option
                Text("Phương thức tái tục:", style = MaterialTheme.typography.labelSmall)
                RolloverOption.values().forEach { option ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedRollover = option }
                            .padding(vertical = 2.dp),
                    ) {
                        RadioButton(
                            selected = selectedRollover == option,
                            onClick = { selectedRollover = option },
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(option.title, fontSize = 12.sp)
                    }
                }

                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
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
            ) {
                if (isSubmitting) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White)
                else Text("Xác nhận mở sổ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
    )
}

// Dialog: Settle Term Deposit
@Composable
private fun SettleTermDepositDialog(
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
        title = { Text("Tất toán sổ ${deposit.depositNumber}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Bạn có chắc chắn muốn tất toán sổ tiết kiệm này?",
                    style = MaterialTheme.typography.bodyMedium,
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Tiền gốc:", style = MaterialTheme.typography.bodySmall)
                            Text(CurrencyFormatter.formatVnd(deposit.principalAmount), fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Tiền lãi:", style = MaterialTheme.typography.bodySmall)
                            Text("+ ${CurrencyFormatter.formatVnd(deposit.projectedInterestAtMaturity)}", color = Color(0xFF5B5FE9), fontWeight = FontWeight.Bold)
                        }
                        HorizontalDivider(Modifier.padding(vertical = 6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Tổng tiền nhận:", fontWeight = FontWeight.Bold)
                            Text(CurrencyFormatter.formatVnd(payout), color = Color(0xFF5B5FE9), fontWeight = FontWeight.ExtraBold)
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
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("${acc.accountNumber} • ${CurrencyFormatter.formatVnd(acc.balance)}")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedAccountId) },
                enabled = !isSubmitting,
            ) {
                if (isSubmitting) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White)
                else Text("Tất toán ngay")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
    )
}


private fun goalCategoryIcon(iconKey: String): ImageVector = when (iconKey) {
    "🎯", "goal" -> Icons.Rounded.TrackChanges
    "✈️", "flight" -> Icons.Rounded.Flight
    "🚗", "car" -> Icons.Rounded.DirectionsCar
    "📱", "phone" -> Icons.Rounded.Smartphone
    "💻", "laptop" -> Icons.Rounded.LaptopMac
    "🏠", "home" -> Icons.Rounded.Home
    "🛡️", "shield" -> Icons.Rounded.Shield
    "🎓", "school" -> Icons.Rounded.School
    "🎁", "gift" -> Icons.Rounded.CardGiftcard
    "💍", "diamond" -> Icons.Rounded.Diamond
    else -> Icons.Rounded.Savings
}
