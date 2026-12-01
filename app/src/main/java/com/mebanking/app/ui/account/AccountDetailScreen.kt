package com.mebanking.app.ui.account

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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.MortgageAccountDetails
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.common.label
import com.mebanking.app.ui.theme.ChampagneRose
import com.mebanking.app.ui.theme.CosmicAmberGold
import com.mebanking.app.ui.theme.CosmicBorderSubtle
import com.mebanking.app.ui.theme.CosmicCardSurface
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicCrimsonAlert
import com.mebanking.app.ui.theme.CosmicEmeraldText
import com.mebanking.app.ui.theme.CosmicNebulaBackground
import com.mebanking.app.ui.theme.CosmicTopBar
import com.mebanking.app.ui.theme.MEbankingTheme
import com.mebanking.app.ui.theme.PlatinumIce
import com.mebanking.app.ui.theme.SapphireGlow
import com.mebanking.app.ui.theme.TextPrimaryDark
import com.mebanking.app.ui.theme.TextSecondaryDark
import com.mebanking.app.ui.theme.rememberIsDarkTheme

private val GoldAccent = Color(0xFFF59E0B)
private val LightCardBorder = Color(0xFFE2E8F0)
private val LightInk = Color(0xFF0F172A)
private val LightSub = Color(0xFF64748B)
private val LightRoyalBlue = Color(0xFF1E3A8A)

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
        factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(accountId) {
        viewModel.load(accountId)
    }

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
                    // 1. VIP Metal Card
                    item {
                        AccountSummaryCard(
                            account = uiState.account,
                            isDark = isDark,
                            onShare = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Thông tin tài khoản YourBank:\n- Chủ TK: ${uiState.accountHolderName}\n- Số TK: ${uiState.account.accountNumber}\n- Ngân hàng: YourBank (Hội Sở TP.HCM)\n- Loại TK: ${uiState.account.accountType.label()}",
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ số tài khoản"))
                            },
                        )
                    }

                    // 2. Quick Action Buttons (Checking: Deposit, Withdraw, Transfer, QR, History)
                    item {
                        QuickActionsRow(
                            isDark = isDark,
                            onNavigateToDeposit = onNavigateToDeposit,
                            onNavigateToWithdraw = onNavigateToWithdraw,
                            onNavigateToTransfer = onNavigateToTransfer,
                            onNavigateToQr = onNavigateToQr,
                            onNavigateToHistory = onNavigateToHistory,
                        )
                    }

                    // 3. Monthly Cashflow Overview
                    item {
                        MonthlyCashflowSummaryCard(
                            balance = uiState.account.balance,
                            monthlyIncome = uiState.monthlyIncomeVnd,
                            monthlyExpense = uiState.monthlyExpenseVnd,
                            isDark = isDark,
                        )
                    }

                    // 4. Saving Card
                    if (uiState.account.accountType == AccountType.SAVING) {
                        item {
                            SavingCard(
                                account = uiState.account,
                                profit = uiState.savingProfit,
                                formulaNotice = uiState.formulaNotice,
                                isDark = isDark,
                                onDeposit = onNavigateToDeposit,
                                onWithdraw = onNavigateToWithdraw,
                            )
                        }
                    }

                    // 5. Mortgage Card (Monthly vs Bi-weekly switcher + 2FA payment)
                    uiState.mortgageDetails?.let { details ->
                        item {
                            MortgageCard(
                                details = details,
                                accountNumber = uiState.account.accountNumber,
                                holderName = uiState.accountHolderName,
                                isDark = isDark,
                            )
                        }
                    }

                    // 6. Metadata Sheet
                    item {
                        AccountMetadataSheet(uiState = uiState, isDark = isDark)
                    }
                }
            }
        }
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
                        text = "YourBank VIP Platinum",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(Modifier.height(14.dp))

                // EMV Chip Simulation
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
    onNavigateToDeposit: () -> Unit,
    onNavigateToWithdraw: () -> Unit,
    onNavigateToTransfer: () -> Unit,
    onNavigateToQr: () -> Unit,
    onNavigateToHistory: () -> Unit,
) {
    val unifiedTint = if (isDark) PlatinumIce else LightRoyalBlue
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
    onDeposit: () -> Unit,
    onWithdraw: () -> Unit,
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
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onDeposit,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Nạp thêm gửi", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onWithdraw,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Rút tiết kiệm", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun MortgageCard(
    details: MortgageAccountDetails,
    accountNumber: String,
    holderName: String,
    isDark: Boolean,
) {
    var isBiweekly by remember { mutableStateOf(false) }
    var showOtpSheet by remember { mutableStateOf(false) }
    var paidReceipt by remember { mutableStateOf<com.mebanking.app.ui.common.TransactionReceipt?>(null) }

    val periodAmount = if (isBiweekly) details.monthlyPayment / 2L else details.monthlyPayment
    val nextDueDate = if (isBiweekly) "15/12/2026 (2 tuần tới)" else "29/12/2026 (Kỳ tháng 12)"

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

            // Cycle switcher: Monthly vs Bi-weekly
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(false to "Hàng tháng (Monthly)", true to "Mỗi 2 tuần (Bi-weekly)").forEach { (bi, label) ->
                    val selected = isBiweekly == bi
                    Surface(
                        onClick = { isBiweekly = bi },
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
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            DetailRow("Tổng hạn mức vay", CurrencyFormatter.formatVnd(details.loanAmount), isDark)
            DetailRow("Dư nợ thực tế còn lại", CurrencyFormatter.formatVnd(details.remainingBalance), isDark)
            DetailRow("Cần thanh toán kỳ này", CurrencyFormatter.formatVnd(periodAmount), isDark)
            DetailRow("Ngày đến hạn tiếp theo", nextDueDate, isDark)
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { showOtpSheet = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color(0xFF2563EB) else LightRoyalBlue,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Thanh toán kỳ hạn vay (${CurrencyFormatter.formatVnd(periodAmount)})",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }

    if (showOtpSheet) {
        com.mebanking.app.ui.common.TransactionAuthSheet(
            transactionTitle = "Thanh toán kỳ hạn vay thế chấp",
            amount = periodAmount,
            requiresBiometricFirst = periodAmount > 10_000_000L,
            simulatedOtpCode = "123456",
            isVerifying = false,
            onVerifyPinOrOtp = {
                showOtpSheet = false
                paidReceipt = com.mebanking.app.ui.common.TransactionReceipt(
                    transactionId = System.currentTimeMillis() % 1_000_000L,
                    amount = periodAmount,
                    transactionType = "Thanh toán kỳ hạn vay",
                    fromAccountNumber = accountNumber,
                    fromAccountName = holderName,
                    toAccountNumber = "MORTGAGE-MEBANK",
                    toAccountName = "Khoản vay thế chấp YourBank",
                    bankName = "YourBank • Loan Service",
                    timestamp = System.currentTimeMillis(),
                    note = "Thanh toán kỳ ${if (isBiweekly) "Bi-weekly" else "Monthly"} • Hạn $nextDueDate",
                )
            },
            onDismiss = { showOtpSheet = false },
        )
    }

    paidReceipt?.let { receipt ->
        com.mebanking.app.ui.common.ReceiptDialog(
            receipt = receipt,
            onDismiss = { paidReceipt = null },
            onSaveTemplate = { paidReceipt = null },
            onNewTransaction = { paidReceipt = null },
            onGoHome = { paidReceipt = null },
            saveTemplateLabel = "Lưu lịch sử",
        )
    }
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
            DetailRow("Phương thức tính lãi", "Không kỳ hạn 0.2%/năm", isDark)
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
    MEbankingTheme {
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
