package com.mebanking.app.ui.home

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallSplit
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ScheduleSend
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalAtm
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.R
import com.mebanking.app.data.model.Account
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.profile.AvatarManager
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
    onNavigateToSecurityCenter: () -> Unit = {},
    onNavigateToWealth: () -> Unit = {},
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
        onNavigateToSecurityCenter = onNavigateToSecurityCenter,
        onNavigateToWealth = onNavigateToWealth,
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
    onNavigateToSecurityCenter: () -> Unit = {},
    onNavigateToWealth: () -> Unit = {},
    onNavigateToAccountDetail: (Long) -> Unit = {},
    onLogout: () -> Unit = {},
    isCustomer: Boolean = true,
) {
    val context = LocalContext.current
    val avatarBitmap by AvatarManager.avatarBitmap.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        AvatarManager.loadAvatar(context)
    }

    val currentThemeMode by ThemeManager.themeMode.collectAsState()
    val isDark = when (currentThemeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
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
                            if (avatarBitmap != null) {
                                Image(
                                    bitmap = avatarBitmap!!.asImageBitmap(),
                                    contentDescription = "Ảnh đại diện",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Text(
                                    text = "VK",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MintNeon,
                                )
                            }
                        }

                        Spacer(Modifier.width(10.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Xin chào,",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFFF59E0B).copy(alpha = 0.16f),
                                    border = BorderStroke(0.8.dp, Color(0xFFF59E0B).copy(alpha = 0.5f)),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Diamond,
                                            contentDescription = null,
                                            tint = Color(0xFFF59E0B),
                                            modifier = Modifier.size(10.dp),
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            text = "VIP",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFF59E0B),
                                        )
                                    }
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
                            Icon(
                                imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Đổi giao diện",
                                tint = if (isDark) Color(0xFFFBBF24) else ForestPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        if (isCustomer) {
                            IconButton(onClick = onNavigateToMyQr, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.QrCode2,
                                    contentDescription = "QR của tôi",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                            IconButton(onClick = onNavigateToNotifications, modifier = Modifier.size(36.dp)) {
                                Box {
                                    Icon(
                                        imageVector = Icons.Rounded.Notifications,
                                        contentDescription = "Thông báo",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(21.dp),
                                    )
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
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Cài đặt",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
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
                onNavigateToSecurityCenter = onNavigateToSecurityCenter,
                onNavigateToWealth = onNavigateToWealth,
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
    onNavigateToSecurityCenter: () -> Unit = {},
    onNavigateToWealth: () -> Unit = {},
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
                onNavigateToSecurityCenter = onNavigateToSecurityCenter,
                onNavigateToWealth = onNavigateToWealth,
                onNavigateToBranchLocator = onNavigateToBranchLocator,
                isCustomer = isCustomer,
            )
        }
        item {
            Text(
                text = stringResource(R.string.home_accounts_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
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
    onNavigateToSecurityCenter: () -> Unit,
    onNavigateToWealth: () -> Unit,
    onNavigateToBranchLocator: () -> Unit,
    isCustomer: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (isCustomer) {
            // 1. Primary 4-Action Dock (4 tác vụ cốt lõi hàng ngày)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    PrimaryDockItem(Icons.Rounded.SwapHoriz, "Chuyển tiền", Color(0xFF4F7DF3), onNavigateToTransfer, Modifier.weight(1f))
                    PrimaryDockItem(Icons.Rounded.QrCode2, "QR của tôi", Color(0xFF6366F1), onNavigateToMyQr, Modifier.weight(1f))
                    PrimaryDockItem(Icons.Rounded.SouthWest, "Nạp tiền", Color(0xFFA855F7), onNavigateToDeposit, Modifier.weight(1f))
                    PrimaryDockItem(Icons.AutoMirrored.Rounded.ReceiptLong, "Sao kê", Color(0xFFF59E0B), onNavigateToHistory, Modifier.weight(1f))
                }
            }

            // 2. Lưới 4x3 cân đối tuyệt đối (12 dịch vụ tài chính & tiện ích)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Tiện ích tài chính",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            CompactGridAction(Icons.Rounded.LocalAtm, "Rút ATM", Color(0xFFEA580C), Color(0xFFFFEDD5), onNavigateToWithdraw, Modifier.weight(1f))
                            CompactGridAction(Icons.Rounded.Bolt, "Hóa đơn", Color(0xFFD97706), Color(0xFFFEF3C7), onNavigateToBills, Modifier.weight(1f))
                            CompactGridAction(Icons.Rounded.Savings, "Tiết kiệm", Color(0xFF00B4CC), Color(0xFFE0F7FA), onNavigateToSavings, Modifier.weight(1f))
                            CompactGridAction(Icons.Rounded.CreditCard, "Quản lý thẻ", Color(0xFFDB2777), Color(0xFFFCE7F3), onNavigateToCards, Modifier.weight(1f))
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            CompactGridAction(Icons.Rounded.Analytics, "Thống kê", Color(0xFF2563EB), Color(0xFFDBEAFE), onNavigateToAnalytics, Modifier.weight(1f))
                            CompactGridAction(Icons.Rounded.CardGiftcard, "ME-Rewards", Color(0xFFEA580C), Color(0xFFFFEDD5), onNavigateToRewards, Modifier.weight(1f))
                            CompactGridAction(Icons.Rounded.Contacts, "Danh bạ", Color(0xFF5B5FE9), Color(0xFFEEF2FF), onNavigateToBeneficiaries, Modifier.weight(1f))
                            CompactGridAction(Icons.Rounded.Calculate, "Tính lãi vay", Color(0xFFCA8A04), Color(0xFFFEF9C3), onNavigateToLoanCalculator, Modifier.weight(1f))
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            CompactGridAction(Icons.Rounded.CurrencyExchange, "Tỷ giá & Vàng", Color(0xFFDB2777), Color(0xFFFCE7F3), onNavigateToFxRates, Modifier.weight(1f))
                            CompactGridAction(Icons.AutoMirrored.Rounded.CallSplit, "Chia bill", Color(0xFF7C3AED), Color(0xFFEDE9FE), onNavigateToSplitBill, Modifier.weight(1f))
                            CompactGridAction(Icons.AutoMirrored.Rounded.ScheduleSend, "Định kỳ", Color(0xFF2563EB), Color(0xFFDBEAFE), onNavigateToScheduledTransfer, Modifier.weight(1f))
                            CompactGridAction(Icons.Rounded.LocationOn, "Chi nhánh", Color(0xFF00B4CC), Color(0xFFE0F7FA), onNavigateToBranchLocator, Modifier.weight(1f))
                        }
                    }
                }
            }

            // 3. Hệ sinh thái Lifestyle & AI (Vuốt ngang thanh lịch)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Phong cách sống & Trợ lý AI",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        LifestyleCarouselCard(Icons.Rounded.Diamond, "Đầu tư VIP", "Quỹ & Trái phiếu 14.5%", Color(0xFFD97706), Color(0xFFFEF3C7), onNavigateToWealth)
                    }
                    item {
                        LifestyleCarouselCard(Icons.Rounded.Security, "Bảo mật VIP", "Panic Freeze & Điểm 100%", Color(0xFFDC2626), Color(0xFFFEE2E2), onNavigateToSecurityCenter)
                    }
                    item {
                        LifestyleCarouselCard(Icons.Rounded.SmartToy, "Trợ lý AI", "Hỏi đáp thông minh", Color(0xFF7C3AED), Color(0xFFF3E8FF), onNavigateToChatbot)
                    }
                    item {
                        LifestyleCarouselCard(Icons.Rounded.FlightTakeoff, "Vé máy bay", "Vietnam Airlines, VJ", Color(0xFF0284C7), Color(0xFFE0F2FE), onNavigateToFlights)
                    }
                    item {
                        LifestyleCarouselCard(Icons.Rounded.Hotel, "Khách sạn", "Resort 5 sao", Color(0xFFEA580C), Color(0xFFFFEDD5), onNavigateToHotels)
                    }
                    item {
                        LifestyleCarouselCard(Icons.Rounded.Movie, "Vé xem phim", "CGV, Galaxy, BHD", Color(0xFFDB2777), Color(0xFFFCE7F3), onNavigateToCinema)
                    }
                    item {
                        LifestyleCarouselCard(Icons.Rounded.ShoppingBag, "ME-Shop", "Công nghệ Apple", Color(0xFFA855F7), Color(0xFFF3F0FF), onNavigateToShop)
                    }
                    item {
                        LifestyleCarouselCard(Icons.Rounded.Settings, "Hồ sơ & PIN", "Bảo mật & Hạn mức", Color(0xFF4F46E5), Color(0xFFE0E7FF), onNavigateToProfile)
                    }
                }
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
                    iconBg = Color(0xFFEEF2FF),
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
private fun adaptiveIconTint(baseTint: Color): Color {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return if (isDark) lerp(baseTint, Color.White, 0.45f) else baseTint
}

@Composable
private fun PrimaryDockItem(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = adaptiveIconTint(accentColor)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.16f))
                .border(0.8.dp, tint.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(23.dp),
            )
        }
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CompactGridAction(
    icon: ImageVector,
    label: String,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = adaptiveIconTint(iconTint)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(tint.copy(alpha = 0.16f))
                .border(0.8.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun LifestyleCarouselCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit,
) {
    val tint = adaptiveIconTint(iconTint)
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.width(148.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.16f))
                    .border(0.8.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.size(21.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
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
                        Color(0xFF0B1228), // Midnight Indigo-Navy
                        Color(0xFF1A1B4B), // Deep Sapphire-Violet
                        Color(0xFF311B4F), // Mystic Lavender-Plum
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFFA855F7).copy(alpha = 0.55f),
                        Color(0xFFF59E0B).copy(alpha = 0.30f),
                    )
                ),
                shape = RoundedCornerShape(24.dp),
            ),
    ) {
        // Subtle ambient luxury glow circles matching peony petals & golden core
        Box(
            modifier = Modifier
                .size(160.dp)
                .align(Alignment.TopEnd)
                .offset(x = 45.dp, y = (-45).dp)
                .clip(CircleShape)
                .background(Color(0xFF60A5FA).copy(alpha = 0.14f)),
        )
        Box(
            modifier = Modifier
                .size(110.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-30).dp, y = 35.dp)
                .clip(CircleShape)
                .background(Color(0xFFFB7185).copy(alpha = 0.12f)),
        )
        Column(modifier = Modifier.padding(22.dp)) {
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
                        color = Color(0xFFA855F7).copy(alpha = 0.28f),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "SWIFT VIP • 24/7",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFDE68A),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CreditCard,
                        contentDescription = null,
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "EMV",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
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
                    color = Color.White.copy(alpha = 0.72f),
                    fontWeight = FontWeight.Medium,
                )
                TextButton(
                    onClick = { balanceVisible = !balanceVisible },
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (balanceVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = Color(0xFFC4B5FD),
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = if (balanceVisible) "Ẩn" else "Hiện",
                            color = Color.White.copy(alpha = 0.88f),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = "VAL THRU 12/29",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.65f),
                    )
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = null,
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountRow(account: Account, onClick: () -> Unit) {
    val isSavings = account.name.contains("Saving", ignoreCase = true) || account.name.contains("tiết kiệm", ignoreCase = true)
    val isMortgage = account.name.contains("Mortgage", ignoreCase = true) || account.name.contains("vay", ignoreCase = true)

    val (iconVector, iconTint, iconBg) = when {
        isSavings -> Triple(Icons.Rounded.Savings, Color(0xFFD97706), Color(0xFFFEF3C7))
        isMortgage -> Triple(Icons.Rounded.Home, Color(0xFFEA580C), Color(0xFFFFEDD5))
        else -> Triple(Icons.Rounded.AccountBalanceWallet, Color(0xFF0284C7), Color(0xFFE0F2FE))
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
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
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
                    .background(iconTint.copy(alpha = 0.13f))
                    .border(0.8.dp, iconTint.copy(alpha = 0.28f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = typeLabel,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp),
                )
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
        border = BorderStroke(1.dp, Color(0xFFE0E7FF)),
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
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                    .border(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CardGiftcard,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Đặc quyền ME Banking Rewards",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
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
