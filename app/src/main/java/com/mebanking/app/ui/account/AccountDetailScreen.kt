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
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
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
import com.mebanking.app.ui.theme.MEbankingTheme

// Bioluminescent Peony Color Palette
private val ForestPrimary = Color(0xFF5B5FE9)
private val DeepForest = Color(0xFF0B1228)
private val MintNeon = Color(0xFF7DD3FC)
private val GoldAccent = Color(0xFFF59E0B)
private val CardBg = Color(0xFF101730)

@Composable
fun AccountDetailScreen(
    accountId: Long,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToTransfer: () -> Unit = {},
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
    onNavigateToQr: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
) {
    val context = LocalContext.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Chi tiết tài khoản VIP",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "Private Wealth Management",
                            style = MaterialTheme.typography.bodySmall,
                            color = MintNeon,
                        )
                    }
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("‹ Quay lại", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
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
                CircularProgressIndicator(color = MintNeon)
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
                    text = "⚠️ ${uiState.errorMessage}",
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
                        onShare = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Thông tin tài khoản MEbanking:\n- Chủ TK: NGUYEN VAN KHACH\n- Số TK: ${uiState.account.accountNumber}\n- Ngân hàng: MEbanking (Hội Sở TP.HCM)\n- Loại TK: ${uiState.account.accountType.label()}",
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ số tài khoản"))
                        },
                    )
                }

                // 2. Quick Action Buttons
                item {
                    QuickActionsRow(
                        onNavigateToTransfer = onNavigateToTransfer,
                        onNavigateToQr = onNavigateToQr,
                        onNavigateToHistory = onNavigateToHistory,
                    )
                }

                // 3. Monthly Cashflow Overview
                item {
                    MonthlyCashflowSummaryCard(balance = uiState.account.balance)
                }

                // 4. Saving Card
                if (uiState.account.accountType == AccountType.SAVING) {
                    item {
                        SavingCard(
                            account = uiState.account,
                            profit = uiState.savingProfit,
                            formulaNotice = uiState.formulaNotice,
                        )
                    }
                }

                // 5. Mortgage Card
                uiState.mortgageDetails?.let { details ->
                    item { MortgageCard(details = details) }
                }

                // 6. Metadata Sheet
                item {
                    AccountMetadataSheet(account = uiState.account)
                }
            }
        }
    }
}

@Composable
private fun AccountSummaryCard(
    account: Account,
    onShare: () -> Unit = {},
) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        border = BorderStroke(
            1.2.dp,
            Brush.horizontalGradient(
                listOf(
                    Color(0xFFA855F7).copy(alpha = 0.6f),
                    Color(0xFFF59E0B).copy(alpha = 0.35f),
                )
            ),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF0B1228),
                            Color(0xFF1A1B4B),
                            Color(0xFF311B4F),
                        )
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
                        color = Color(0xFFA855F7).copy(alpha = 0.22f),
                        border = BorderStroke(0.8.dp, Color(0xFFFDE68A).copy(alpha = 0.45f)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = account.accountType.label(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFDE68A),
                            )
                        }
                    }
                    Text(
                        text = "MEbanking VIP Platinum",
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
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 2.sp,
                    )
                    Spacer(Modifier.width(10.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MintNeon.copy(alpha = 0.2f),
                        border = BorderStroke(0.5.dp, MintNeon),
                    ) {
                        Text(
                            text = "Sao chép",
                            style = MaterialTheme.typography.labelSmall,
                            color = MintNeon,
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
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MintNeon,
                        )
                    }

                    Surface(
                        onClick = onShare,
                        shape = CircleShape,
                        color = MintNeon.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, MintNeon),
                        modifier = Modifier.size(36.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Chia sẻ",
                                tint = MintNeon,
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
    onNavigateToTransfer: () -> Unit,
    onNavigateToQr: () -> Unit,
    onNavigateToHistory: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        QuickActionButton(
            icon = Icons.Rounded.SwapHoriz,
            iconTint = Color(0xFF7DD3FC),
            label = "Chuyển tiền",
            modifier = Modifier.weight(1f),
            onClick = onNavigateToTransfer,
        )
        QuickActionButton(
            icon = Icons.Rounded.QrCode2,
            iconTint = Color(0xFFC4B5FD),
            label = "Mã QR nhận",
            modifier = Modifier.weight(1f),
            onClick = onNavigateToQr,
        )
        QuickActionButton(
            icon = Icons.AutoMirrored.Rounded.ReceiptLong,
            iconTint = Color(0xFFFBBF24),
            label = "Lịch sử",
            modifier = Modifier.weight(1f),
            onClick = onNavigateToHistory,
        )
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = CardBg,
        border = BorderStroke(1.dp, Color(0xFF2D3566)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.16f)),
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
                color = Color.White,
            )
        }
    }
}

@Composable
private fun MonthlyCashflowSummaryCard(balance: Long) {
    val estimatedIncome = (balance * 0.45).toLong().coerceAtLeast(15_000_000L)
    val estimatedExpense = (balance * 0.22).toLong().coerceAtLeast(8_500_000L)
    val netCashflow = estimatedIncome - estimatedExpense

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        border = BorderStroke(1.dp, Color(0xFF1E3A34)),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Dòng tiền tháng này (Ước tính)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    text = "Tháng 11/2026",
                    style = MaterialTheme.typography.labelSmall,
                    color = MintNeon,
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Tổng tiền vào", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "+${CurrencyFormatter.formatVnd(estimatedIncome)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MintNeon,
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Tổng tiền ra", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "-${CurrencyFormatter.formatVnd(estimatedExpense)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF87171),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF0F172A)),
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.65f)
                        .fillMaxSize()
                        .background(MintNeon),
                )
                Box(
                    modifier = Modifier
                        .weight(0.35f)
                        .fillMaxSize()
                        .background(Color(0xFFEF4444)),
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Tăng trưởng số dư ròng: +${CurrencyFormatter.formatVnd(netCashflow)}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1),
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
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        border = BorderStroke(1.dp, Color(0xFF1E3A34)),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Thông tin Tiết kiệm Định kỳ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Lãi suất ${account.interestRate}%/năm", style = MaterialTheme.typography.labelSmall, color = GoldAccent, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            DetailRow("Lãi suất năm", "${account.interestRate}%")
            DetailRow("Trạng thái", account.status)
            DetailRow("Kỳ hạn", "12 tháng (Tự động tái tục)")
            Spacer(Modifier.height(12.dp))
            if (profit != null) {
                DetailRow("Lợi nhuận tháng", CurrencyFormatter.formatVnd(profit))
            } else {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF451A03).copy(alpha = 0.7f),
                        contentColor = Color(0xFFFED7AA),
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFF97316)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(
                            text = "Tính lợi nhuận đang tạm khóa",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = formulaNotice ?: "Công thức tính lãi định kỳ chưa được phê duyệt.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MortgageCard(details: MortgageAccountDetails) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        border = BorderStroke(1.dp, Color(0xFF1E3A34)),
    ) {
        Column(Modifier.padding(18.dp)) {
            Text("Khoản vay Thế chấp", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(12.dp))
            DetailRow("Số tiền vay", CurrencyFormatter.formatVnd(details.loanAmount))
            DetailRow("Dư nợ còn lại", CurrencyFormatter.formatVnd(details.remainingBalance))
            DetailRow("Thanh toán hàng tháng", CurrencyFormatter.formatVnd(details.monthlyPayment))
            DetailRow("Thanh toán mỗi 2 tuần", CurrencyFormatter.formatVnd(details.monthlyPayment / 2L))
            DetailRow("Chu kỳ trả nợ", details.payCycle)
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Hỗ trợ thanh toán linh hoạt hàng tháng hoặc mỗi 2 tuần (Bi-weekly) theo chính sách ME Banking.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF94A3B8),
            )
        }
    }
}

@Composable
private fun AccountMetadataSheet(account: Account) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        border = BorderStroke(1.dp, Color(0xFF1E3A34)),
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(
                text = "Thông tin & Hồ sơ Kỹ thuật số",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Spacer(Modifier.height(12.dp))
            DetailRow("Chủ tài khoản", "NGUYEN VAN KHACH")
            DetailRow("Chi nhánh quản lý", "Chi nhánh Quận 1 - Hội Sở TP.HCM")
            DetailRow("Hạn mức chuyển tiền", "500,000,000 VND / ngày")
            DetailRow("Loại tiền tệ", "VND (Việt Nam Đồng)")
            DetailRow("Tình trạng tài khoản", "🟢 Hoạt động bình thường")
            DetailRow("Phương thức tính lãi", "Không kỳ hạn 0.2%/năm")
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF94A3B8),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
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
