package com.mebanking.app.ui.home

import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.R
import com.mebanking.app.data.model.Account
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.theme.ForestDark
import com.mebanking.app.ui.theme.ForestPrimary
import com.mebanking.app.ui.theme.ThemeManager
import com.mebanking.app.ui.theme.ThemeMode
import com.mebanking.app.ui.theme.MEbankingTheme
import com.mebanking.app.ui.theme.MintLight
import com.mebanking.app.ui.theme.MintNeon
import java.util.Locale

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as? MEbankingApplication)?.container?.viewModelFactory,
    ),
    onNavigateToBranchLocator: () -> Unit = {},
    onNavigateToTransfer: () -> Unit = {},
    onNavigateToDeposit: () -> Unit = {},
    onNavigateToWithdraw: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    onNavigateToBills: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {},
    onNavigateToFlights: () -> Unit = {},
    onNavigateToHotels: () -> Unit = {},
    onNavigateToCinema: () -> Unit = {},
    onNavigateToShop: () -> Unit = {},
    onNavigateToMyQr: () -> Unit = {},
    onNavigateToCards: () -> Unit = {},
    onNavigateToSavings: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToAnalytics: () -> Unit = {},
    onNavigateToRewards: () -> Unit = {},
    onNavigateToBeneficiaries: () -> Unit = {},
    onNavigateToLoanCalculator: () -> Unit = {},
    onNavigateToFxRates: () -> Unit = {},
    onNavigateToSplitBill: () -> Unit = {},
    onNavigateToScheduledTransfer: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToAccountDetail: (Long) -> Unit = {},
    onLogout: () -> Unit = {},
    isCustomer: Boolean = true,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onRetry = viewModel::refresh,
        onNavigateToBranchLocator = onNavigateToBranchLocator,
        onNavigateToTransfer = onNavigateToTransfer,
        onNavigateToDeposit = onNavigateToDeposit,
        onNavigateToWithdraw = onNavigateToWithdraw,
        onNavigateToHistory = onNavigateToHistory,
        onNavigateToBills = onNavigateToBills,
        onNavigateToChatbot = onNavigateToChatbot,
        onNavigateToFlights = onNavigateToFlights,
        onNavigateToHotels = onNavigateToHotels,
        onNavigateToCinema = onNavigateToCinema,
        onNavigateToShop = onNavigateToShop,
        onNavigateToMyQr = onNavigateToMyQr,
        onNavigateToCards = onNavigateToCards,
        onNavigateToSavings = onNavigateToSavings,
        onNavigateToNotifications = onNavigateToNotifications,
        onNavigateToAnalytics = onNavigateToAnalytics,
        onNavigateToRewards = onNavigateToRewards,
        onNavigateToBeneficiaries = onNavigateToBeneficiaries,
        onNavigateToLoanCalculator = onNavigateToLoanCalculator,
        onNavigateToFxRates = onNavigateToFxRates,
        onNavigateToSplitBill = onNavigateToSplitBill,
        onNavigateToScheduledTransfer = onNavigateToScheduledTransfer,
        onNavigateToProfile = onNavigateToProfile,
        onNavigateToAccountDetail = onNavigateToAccountDetail,
        onLogout = onLogout,
        isCustomer = isCustomer,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToBranchLocator: () -> Unit = {},
    onNavigateToTransfer: () -> Unit = {},
    onNavigateToDeposit: () -> Unit = {},
    onNavigateToWithdraw: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    onNavigateToBills: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {},
    onNavigateToFlights: () -> Unit = {},
    onNavigateToHotels: () -> Unit = {},
    onNavigateToCinema: () -> Unit = {},
    onNavigateToShop: () -> Unit = {},
    onNavigateToMyQr: () -> Unit = {},
    onNavigateToCards: () -> Unit = {},
    onNavigateToSavings: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToAnalytics: () -> Unit = {},
    onNavigateToRewards: () -> Unit = {},
    onNavigateToBeneficiaries: () -> Unit = {},
    onNavigateToLoanCalculator: () -> Unit = {},
    onNavigateToFxRates: () -> Unit = {},
    onNavigateToSplitBill: () -> Unit = {},
    onNavigateToScheduledTransfer: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToAccountDetail: (Long) -> Unit = {},
    onLogout: () -> Unit = {},
    isCustomer: Boolean = true,
) {
    val currentThemeMode by ThemeManager.themeMode.collectAsState()
    val isDark = when (currentThemeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Left: Avatar + Greeting (Click to go to Profile)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onNavigateToProfile)
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(ForestPrimary, ForestDark)))
                                .border(1.5.dp, MintNeon, CircleShape),
                        ) {
                            Text(
                                text = "VK",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MintNeon,
                            )
                        }

                        Spacer(Modifier.width(10.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Xin chào 👋",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = Color(0xFFFEF3C7),
                                ) {
                                    Text(
                                        text = "👑 VIP",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF92400E),
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                    )
                                }
                            }
                            Text(
                                text = "Nguyễn Văn Khách",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    // Right: Actions (Theme Toggle, My QR, Notifications, Profile Settings)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { ThemeManager.toggleTheme(isDark) },
                            modifier = Modifier.size(36.dp),
                        ) {
                            Text(if (isDark) "☀️" else "🌙", fontSize = 18.sp)
                        }
                        if (isCustomer) {
                            IconButton(onClick = onNavigateToMyQr, modifier = Modifier.size(36.dp)) {
                                Text("📱", fontSize = 18.sp)
                            }
                            IconButton(onClick = onNavigateToNotifications, modifier = Modifier.size(36.dp)) {
                                Box {
                                    Text("🔔", fontSize = 18.sp)
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFEF4444))
                                            .align(Alignment.TopEnd),
                                    )
                                }
                            }
                        }
                        IconButton(onClick = onNavigateToProfile, modifier = Modifier.size(36.dp)) {
                            Text("⚙️", fontSize = 18.sp)
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        when {
            uiState.isLoading -> LoadingContent(Modifier.padding(innerPadding))
            uiState.errorMessage != null -> ErrorContent(
                message = uiState.errorMessage,
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding),
            )

            else -> AccountsContent(
                uiState = uiState,
                onNavigateToBranchLocator = onNavigateToBranchLocator,
                onNavigateToTransfer = onNavigateToTransfer,
                onNavigateToDeposit = onNavigateToDeposit,
                onNavigateToWithdraw = onNavigateToWithdraw,
                onNavigateToHistory = onNavigateToHistory,
                onNavigateToBills = onNavigateToBills,
                onNavigateToChatbot = onNavigateToChatbot,
                onNavigateToFlights = onNavigateToFlights,
                onNavigateToHotels = onNavigateToHotels,
                onNavigateToCinema = onNavigateToCinema,
                onNavigateToShop = onNavigateToShop,
                onNavigateToMyQr = onNavigateToMyQr,
                onNavigateToCards = onNavigateToCards,
                onNavigateToSavings = onNavigateToSavings,
                onNavigateToAnalytics = onNavigateToAnalytics,
                onNavigateToRewards = onNavigateToRewards,
                onNavigateToBeneficiaries = onNavigateToBeneficiaries,
                onNavigateToLoanCalculator = onNavigateToLoanCalculator,
                onNavigateToFxRates = onNavigateToFxRates,
                onNavigateToSplitBill = onNavigateToSplitBill,
                onNavigateToScheduledTransfer = onNavigateToScheduledTransfer,
                onNavigateToProfile = onNavigateToProfile,
                onNavigateToAccountDetail = onNavigateToAccountDetail,
                isCustomer = isCustomer,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}

@Composable
private fun LoadingContent(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.home_loading))
        }
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
            )
            Spacer(Modifier.height(16.dp))
            OutlinedButton(onClick = onRetry) {
                Text(stringResource(R.string.home_retry))
            }
        }
    }
}

@Composable
private fun AccountsContent(
    uiState: HomeUiState,
    onNavigateToBranchLocator: () -> Unit,
    onNavigateToTransfer: () -> Unit,
    onNavigateToDeposit: () -> Unit,
    onNavigateToWithdraw: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToBills: () -> Unit,
    onNavigateToChatbot: () -> Unit,
    onNavigateToFlights: () -> Unit,
    onNavigateToHotels: () -> Unit,
    onNavigateToCinema: () -> Unit,
    onNavigateToShop: () -> Unit,
    onNavigateToMyQr: () -> Unit,
    onNavigateToCards: () -> Unit,
    onNavigateToSavings: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToRewards: () -> Unit,
    onNavigateToBeneficiaries: () -> Unit,
    onNavigateToLoanCalculator: () -> Unit,
    onNavigateToFxRates: () -> Unit,
    onNavigateToSplitBill: () -> Unit,
    onNavigateToScheduledTransfer: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToAccountDetail: (Long) -> Unit,
    isCustomer: Boolean,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            BalanceCard(uiState = uiState)
        }
        item {
            FintechPromoBanner()
        }
        item {
            QuickActions(
                onNavigateToTransfer = onNavigateToTransfer,
                onNavigateToDeposit = onNavigateToDeposit,
                onNavigateToWithdraw = onNavigateToWithdraw,
                onNavigateToHistory = onNavigateToHistory,
                onNavigateToBills = onNavigateToBills,
                onNavigateToChatbot = onNavigateToChatbot,
                onNavigateToFlights = onNavigateToFlights,
                onNavigateToHotels = onNavigateToHotels,
                onNavigateToCinema = onNavigateToCinema,
                onNavigateToShop = onNavigateToShop,
                onNavigateToMyQr = onNavigateToMyQr,
                onNavigateToCards = onNavigateToCards,
                onNavigateToSavings = onNavigateToSavings,
                onNavigateToAnalytics = onNavigateToAnalytics,
                onNavigateToRewards = onNavigateToRewards,
                onNavigateToBeneficiaries = onNavigateToBeneficiaries,
                onNavigateToLoanCalculator = onNavigateToLoanCalculator,
                onNavigateToFxRates = onNavigateToFxRates,
                onNavigateToSplitBill = onNavigateToSplitBill,
                onNavigateToScheduledTransfer = onNavigateToScheduledTransfer,
                onNavigateToProfile = onNavigateToProfile,
                onNavigateToBranchLocator = onNavigateToBranchLocator,
                isCustomer = isCustomer,
            )
        }
        item {
            Text(
                text = stringResource(R.string.home_accounts_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        if (uiState.accounts.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.home_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(uiState.accounts, key = { it.id }) { account ->
                AccountRow(
                    account = account,
                    onClick = {
                        account.id.toLongOrNull()?.let(onNavigateToAccountDetail)
                    },
                )
            }
        }
    }
}

@Composable
private fun QuickActions(
    onNavigateToTransfer: () -> Unit,
    onNavigateToDeposit: () -> Unit,
    onNavigateToWithdraw: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToBills: () -> Unit,
    onNavigateToChatbot: () -> Unit,
    onNavigateToFlights: () -> Unit,
    onNavigateToHotels: () -> Unit,
    onNavigateToCinema: () -> Unit,
    onNavigateToShop: () -> Unit,
    onNavigateToMyQr: () -> Unit,
    onNavigateToCards: () -> Unit,
    onNavigateToSavings: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToRewards: () -> Unit,
    onNavigateToBeneficiaries: () -> Unit,
    onNavigateToLoanCalculator: () -> Unit,
    onNavigateToFxRates: () -> Unit,
    onNavigateToSplitBill: () -> Unit,
    onNavigateToScheduledTransfer: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToBranchLocator: () -> Unit,
    isCustomer: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (isCustomer) {
            // Group 1: Dịch vụ Tài chính
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Dịch vụ tài chính",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickActionCard(
                        emoji = "↗",
                        title = "Chuyển tiền",
                        subtitle = "Napas 24/7",
                        iconBg = Color(0xFFE0F2FE),
                        onClick = onNavigateToTransfer,
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionCard(
                        emoji = "📱",
                        title = "QR của tôi",
                        subtitle = "Nhận tiền VietQR",
                        iconBg = Color(0xFFE0E7FF),
                        onClick = onNavigateToMyQr,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickActionCard(
                        emoji = "📥",
                        title = "Nạp tiền",
                        subtitle = "Nạp qua quầy/ATM",
                        iconBg = Color(0xFFD1FAE5),
                        onClick = onNavigateToDeposit,
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionCard(
                        emoji = "🏧",
                        title = "Rút tiền",
                        subtitle = "Không cần thẻ",
                        iconBg = Color(0xFFEDE9FE),
                        onClick = onNavigateToWithdraw,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickActionCard(
                        emoji = "📋",
                        title = "Lịch sử GD",
                        subtitle = "Sao kê giao dịch",
                        iconBg = Color(0xFFFEF3C7),
                        onClick = onNavigateToHistory,
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionCard(
                        emoji = "🧾",
                        title = "Hóa đơn",
                        subtitle = "Điện, nước, internet",
                        iconBg = Color(0xFFFEE2E2),
                        onClick = onNavigateToBills,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickActionCard(
                        emoji = "💳",
                        title = "Quản lý thẻ",
                        subtitle = "Thẻ ATM & Visa",
                        iconBg = Color(0xFFF3E8FF),
                        onClick = onNavigateToCards,
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionCard(
                        emoji = "🐷",
                        title = "Tiết kiệm Online",
                        subtitle = "Heo đất & Lãi 6.5%",
                        iconBg = Color(0xFFD1FAE5),
                        onClick = onNavigateToSavings,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickActionCard(
                        emoji = "📊",
                        title = "Chi tiêu & PFM",
                        subtitle = "Báo cáo ngân sách",
                        iconBg = Color(0xFFFEF3C7),
                        onClick = onNavigateToAnalytics,
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionCard(
                        emoji = "🎁",
                        title = "ME-Rewards",
                        subtitle = "Đổi quà & Hoàn tiền",
                        iconBg = Color(0xFFFFEDD5),
                        onClick = onNavigateToRewards,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickActionCard(
                        emoji = "📍",
                        title = "Chi nhánh & ATM",
                        subtitle = "Chỉ đường gần nhất",
                        iconBg = Color(0xFFDCFCE7),
                        onClick = onNavigateToBranchLocator,
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionCard(
                        emoji = "🛡️",
                        title = "Hồ sơ & Bảo mật",
                        subtitle = "Hạn mức & Smart OTP",
                        iconBg = Color(0xFFE0E7FF),
                        onClick = onNavigateToProfile,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickActionCard(
                        emoji = "👥",
                        title = "Danh bạ thụ hưởng",
                        subtitle = "Người nhận đã lưu",
                        iconBg = Color(0xFFCCFBF1),
                        onClick = onNavigateToBeneficiaries,
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionCard(
                        emoji = "🧮",
                        title = "Tính lãi vay EMI",
                        subtitle = "Dự toán lịch trả góp",
                        iconBg = Color(0xFFFEF3C7),
                        onClick = onNavigateToLoanCalculator,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickActionCard(
                        emoji = "💱",
                        title = "Tỷ giá & Giá vàng",
                        subtitle = "Quy đổi ngoại tệ, SJC",
                        iconBg = Color(0xFFFCE7F3),
                        onClick = onNavigateToFxRates,
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionCard(
                        emoji = "🧾",
                        title = "Chia hóa đơn",
                        subtitle = "Tách bill & nhắc trả",
                        iconBg = Color(0xFFEDE9FE),
                        onClick = onNavigateToSplitBill,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickActionCard(
                        emoji = "⏰",
                        title = "Chuyển định kỳ",
                        subtitle = "Lập lịch tự động",
                        iconBg = Color(0xFFDBEAFE),
                        onClick = onNavigateToScheduledTransfer,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.weight(1f))
                }
            }

            // Group 2: Hệ sinh thái Lifestyle
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Tiện ích & Phong cách sống",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickActionCard(
                        emoji = "✈️",
                        title = "Vé máy bay",
                        subtitle = "Vietnam Airlines, VJ",
                        iconBg = Color(0xFFE0F2FE),
                        onClick = onNavigateToFlights,
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionCard(
                        emoji = "🏨",
                        title = "Khách sạn",
                        subtitle = "Resort 5 sao cao cấp",
                        iconBg = Color(0xFFFFEDD5),
                        onClick = onNavigateToHotels,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickActionCard(
                        emoji = "🎬",
                        title = "Vé xem phim",
                        subtitle = "CGV, Galaxy, BHD",
                        iconBg = Color(0xFFFCE7F3),
                        onClick = onNavigateToCinema,
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionCard(
                        emoji = "🛍️",
                        title = "ME-Shop",
                        subtitle = "Đồ công nghệ Apple",
                        iconBg = Color(0xFFCCFBF1),
                        onClick = onNavigateToShop,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Group 3: Trợ lý AI
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Hỗ trợ thông minh",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                QuickActionCard(
                    emoji = "💬",
                    title = "Trợ lý AI Banking",
                    subtitle = "Hỏi đáp ngoại tuyến & điều hướng thông minh",
                    iconBg = Color(0xFFF3E8FF),
                    onClick = onNavigateToChatbot,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickActionCard(
                    emoji = "💬",
                    title = "Trợ lý ảo",
                    subtitle = "Hỏi đáp ngoại tuyến",
                    iconBg = Color(0xFFF3E8FF),
                    onClick = onNavigateToChatbot,
                    modifier = Modifier.weight(1f),
                )
                QuickActionCard(
                    emoji = "📍",
                    title = "Chi nhánh & ATM",
                    subtitle = "Chỉ đường đi bộ",
                    iconBg = Color(0xFFDCFCE7),
                    onClick = onNavigateToBranchLocator,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    emoji: String,
    title: String,
    subtitle: String,
    iconBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = emoji, style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun BalanceCard(uiState: HomeUiState) {
    var balanceVisible by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF022C22), // Deepest Obsidian Forest
                        Color(0xFF064E3B), // Rich Pine Emerald
                        Color(0xFF0C5A43), // Vibrant Forest Accent
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF34D399).copy(alpha = 0.5f),
                        Color(0xFF00D09C).copy(alpha = 0.15f),
                    )
                ),
                shape = RoundedCornerShape(24.dp),
            )
            .padding(22.dp),
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "ME BANKING",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White.copy(alpha = 0.95f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = Color(0xFF00D09C).copy(alpha = 0.25f),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "SWIFT VIP • 24/7",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF34D399),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = "💳 EMV",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.8f),
                )
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "TỔNG SỐ DƯ KHẢ DỤNG",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Medium,
                )
                TextButton(
                    onClick = { balanceVisible = !balanceVisible },
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Text(
                        text = if (balanceVisible) "👁️ Ẩn" else "👁️‍🗨️ Hiện",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = if (balanceVisible) CurrencyFormatter.formatVnd(uiState.totalBalance) else "•••••••• ₫",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val accNumber = uiState.accounts.firstOrNull()?.let {
                    val digits = it.iban.filter { c -> c.isDigit() }
                    if (digits.length >= 4) digits.takeLast(4) else "1001"
                } ?: "1001"
                Text(
                    text = "••••  ••••  ••••  $accNumber",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.8f),
                )
                Text(
                    text = "VAL THRU 12/29  📶",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.65f),
                )
            }
        }
    }
}

@Composable
private fun AccountRow(account: Account, onClick: () -> Unit) {
    val isSavings = account.name.contains("Saving", ignoreCase = true) || account.name.contains("tiết kiệm", ignoreCase = true)
    val isMortgage = account.name.contains("Mortgage", ignoreCase = true) || account.name.contains("vay", ignoreCase = true)

    val (icon, iconBg) = when {
        isSavings -> "🐷" to Color(0xFFFEF3C7)
        isMortgage -> "🏠" to Color(0xFFFFEDD5)
        else -> "💳" to Color(0xFFE0F2FE)
    }

    val typeLabel = when {
        isSavings -> "Tiết kiệm tích lũy"
        isMortgage -> "Vay thế chấp"
        else -> "Tài khoản thanh toán"
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = icon, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = account.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$typeLabel • ${account.iban.takeLast(8)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = CurrencyFormatter.formatVnd(account.balance),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isMortgage) MaterialTheme.colorScheme.error else Color(0xFF059669),
            )
        }
    }
}

@Composable
private fun FintechPromoBanner() {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, Color(0xFFD1FAE5)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFECFDF5)),
                contentAlignment = Alignment.Center,
            ) {
                Text("🌿", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Đặc quyền ME Banking Rewards",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF064E3B),
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Hoàn tiền 10% nạp tiền & hóa đơn • Miễn phí chuyển khoản 24/7",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun formatAmount(amount: Long, currency: String): String =
    if (currency.equals("VND", ignoreCase = true)) {
        CurrencyFormatter.formatVnd(amount)
    } else {
        String.format(Locale.US, "%,d %s", amount, currency)
    }

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    MEbankingTheme {
        HomeScreen(
            uiState = HomeUiState(
                isLoading = false,
                accounts = listOf(
                    Account(
                        id = "1",
                        name = "Everyday account",
                        iban = "DE89 3704 0044 0532 0130 00",
                        balance = 2_450_000L,
                        currency = "VND",
                    ),
                    Account(
                        id = "2",
                        name = "Savings",
                        iban = "DE89 3704 0044 0532 0130 01",
                        balance = 12_000_000L,
                        currency = "VND",
                    ),
                ),
            ),
            onRetry = {},
        )
    }
}
