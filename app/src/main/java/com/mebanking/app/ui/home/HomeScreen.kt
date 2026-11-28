package com.mebanking.app.ui.home

import android.animation.ValueAnimator
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.core.view.WindowCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.R
import com.mebanking.app.data.model.Account
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.domain.util.VietQrPayload
import com.mebanking.app.ui.common.QrScannerDialog
import com.mebanking.app.ui.profile.AvatarManager
import com.mebanking.app.ui.theme.CosmicCardSurface
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicViolet
import com.mebanking.app.ui.theme.HairlineBorder
import com.mebanking.app.ui.theme.MEDesignTokens
import com.mebanking.app.ui.theme.MEbankingTheme
import com.mebanking.app.ui.theme.StellarAmber
import com.mebanking.app.ui.theme.ThemeManager
import com.mebanking.app.ui.theme.ThemeMode
import java.util.Calendar
import java.util.Locale

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as? MEbankingApplication)?.container?.viewModelFactory,
    ),
    onNavigateToBranchLocator: () -> Unit = {},
    onNavigateToTransfer: () -> Unit = {},
    onNavigateToTransferWithQr: (accountNumber: String, amount: Long?, note: String?, bankBin: String?, merchantName: String?) -> Unit = { _, _, _, _, _ -> },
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
        onNavigateToTransferWithQr = onNavigateToTransferWithQr,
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
    onNavigateToTransferWithQr: (accountNumber: String, amount: Long?, note: String?, bankBin: String?, merchantName: String?) -> Unit = { _, _, _, _, _ -> },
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

    // Privacy mask when app enters background
    var isAppInBackground by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            isAppInBackground = when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> true
                Lifecycle.Event.ON_RESUME -> false
                else -> isAppInBackground
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Keep status bar icons light against the deep navy brand header
    val view = LocalView.current
    if (!view.isInEditMode) {
        DisposableEffect(isDark) {
            val window = (view.context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            controller?.isAppearanceLightStatusBars = false
            onDispose {
                controller?.isAppearanceLightStatusBars = !isDark
            }
        }
    }

    var showAiSheet by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }
    var showQrScanner by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }
    LaunchedEffect(uiState.isLoading) {
        if (!uiState.isLoading) isRefreshing = false
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (isDark) {
            CosmicNebulaBackdrop(modifier = Modifier.fillMaxSize())
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                if (isDark) {
                    CosmicGreetingHeader(
                        avatarBitmap = avatarBitmap,
                        isCustomer = isCustomer,
                        hasUnreadNotifications = true,
                        onNavigateToQr = {
                            if (isCustomer) {
                                showQrScanner = true
                            } else {
                                onNavigateToMyQr()
                            }
                        },
                        onNavigateToNotifications = onNavigateToNotifications,
                        onNavigateToProfile = onNavigateToProfile,
                    )
                } else {
                    DashboardGreetingHeader(
                        avatarBitmap = avatarBitmap,
                        isCustomer = isCustomer,
                        hasUnreadNotifications = true,
                        onNavigateToQr = {
                            if (isCustomer) {
                                showQrScanner = true
                            } else {
                                onNavigateToMyQr()
                            }
                        },
                        onNavigateToNotifications = onNavigateToNotifications,
                        onNavigateToProfile = onNavigateToProfile,
                    )
                }
            },
            bottomBar = {
                if (isCustomer) {
                    if (isDark) {
                        CosmicBottomNav(
                            onHome = {},
                            onCards = onNavigateToCards,
                            onQr = { showQrScanner = true },
                            onRewards = onNavigateToRewards,
                            onProfile = onNavigateToProfile,
                        )
                    } else {
                        BottomNav(
                            onHome = {},
                            onCards = onNavigateToCards,
                            onQr = { showQrScanner = true },
                            onRewards = onNavigateToRewards,
                            onProfile = onNavigateToProfile,
                        )
                    }
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    isRefreshing = true
                    onRetry()
                },
                modifier = Modifier.fillMaxSize(),
            ) {
                when {
                    uiState.isLoading -> LoadingContent()
                    uiState.errorMessage != null -> ErrorContent(
                        message = uiState.errorMessage,
                        onRetry = onRetry,
                    )

                    else -> AccountsContent(
                        uiState = uiState,
                        isBlurredForPrivacy = isAppInBackground,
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
                    )
                }
            }
        }
    }
    }

    if (showAiSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAiSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Column {
                        Text(
                            text = "Trợ lý tài chính ME AI",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Chọn gợi ý nhanh hoặc mở trò chuyện",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                HomeSampleData.aiSuggestions.forEach { suggestion ->
                    Surface(
                        onClick = {
                            showAiSheet = false
                            onNavigateToChatbot()
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = suggestion,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                Button(
                    onClick = {
                        showAiSheet = false
                        onNavigateToChatbot()
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Text("Mở trợ lý AI đầy đủ", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showSearchSheet) {
        var searchQuery by remember { mutableStateOf("") }
        val quickTargets = remember(isCustomer) {
            listOf(
                Triple("Chuyển tiền 24/7", MEBankingIcons.Transfer, onNavigateToTransfer),
                Triple("Tiết kiệm trực tuyến 6.8%", MEBankingIcons.Savings, onNavigateToSavings),
                Triple("Thanh toán hóa đơn điện nước", MEBankingIcons.Zap, onNavigateToBills),
                Triple("Quản lý thẻ & Khóa thẻ", MEBankingIcons.CreditCard, onNavigateToCards),
                Triple("Thống kê chi tiêu", MEBankingIcons.Analytics, onNavigateToAnalytics),
                Triple("Nạp tiền vào tài khoản", MEBankingIcons.Deposit, onNavigateToDeposit),
                Triple("Rút tiền ATM bằng mã QR", MEBankingIcons.Banknote, onNavigateToWithdraw),
                Triple("ME-Rewards & Ưu đãi", MEBankingIcons.Gift, onNavigateToRewards),
                Triple("Tỷ giá ngoại tệ & Giá vàng", MEBankingIcons.CurrencyExchange, onNavigateToFxRates),
                Triple("Chi nhánh & ATM gần nhất", MEBankingIcons.MapPin, onNavigateToBranchLocator),
                Triple("Trợ lý tài chính ME AI", MEBankingIcons.Sparkles, onNavigateToChatbot),
                Triple("Cài đặt & Giao diện Sáng/Tối", MEBankingIcons.Sliders, onNavigateToProfile),
            )
        }
        val filteredTargets = remember(searchQuery, quickTargets) {
            val q = searchQuery.trim()
            if (q.isEmpty()) quickTargets else quickTargets.filter { it.first.contains(q, ignoreCase = true) }
        }
        ModalBottomSheet(
            onDismissRequest = { showSearchSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Tìm kiếm nhanh",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Nhập tên dịch vụ, hóa đơn, thẻ...") },
                    leadingIcon = {
                        Icon(
                            imageVector = MEBankingIcons.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                filteredTargets.take(6).forEach { (title, icon, action) ->
                    Surface(
                        onClick = {
                            showSearchSheet = false
                            action()
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
    if (showQrScanner && isCustomer) {
        QrScannerDialog(
            onDismiss = { showQrScanner = false },
            onOpenMyQr = {
                showQrScanner = false
                onNavigateToMyQr()
            },
            onScanned = { raw ->
                val parsed = VietQrPayload.parseTransferQr(raw)
                if (parsed != null) {
                    showQrScanner = false
                    onNavigateToTransferWithQr(
                        parsed.accountNumber,
                        parsed.amount,
                        parsed.note,
                        parsed.bankBin,
                        parsed.merchantName,
                    )
                    null
                } else {
                    "Mã QR không thuộc chuẩn VietQR hợp lệ hoặc không chứa số tài khoản (6–19 chữ số)."
                }
            },
        )
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// 1. DASHBOARD GREETING HEADER (Luxury Private Wealth)
// ═════════════════════════════════════════════════════════════════════════════

@Composable
fun DashboardGreetingHeader(
    avatarBitmap: android.graphics.Bitmap?,
    isCustomer: Boolean,
    hasUnreadNotifications: Boolean,
    onNavigateToQr: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Chào buổi sáng,"
            hour < 18 -> "Chào buổi chiều,"
            else -> "Chào buổi tối,"
        }
    }

    val midnightNavy = Color(0xFF0F172A)
    val royalBlue = Color(0xFF1E3A8A)
    val champagneLight = Color(0xFFFDE68A)
    val champagneGold = Color(0xFFD97706)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(midnightNavy, royalBlue),
                    start = Offset(0f, 0f),
                    end = Offset(1100f, 450f),
                ),
            ),
    ) {
        // Guilloche security waves (Champagne Gold + light Sapphire accent on the right)
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            // Soft Sapphire glow at top-right
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF60A5FA).copy(alpha = 0.16f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.90f, h * 0.15f),
                    radius = w * 0.45f,
                ),
                center = Offset(w * 0.90f, h * 0.15f),
                radius = w * 0.45f,
            )

            // Champagne Gold ultra-fine guilloche lines
            for (i in 0..7) {
                val path = Path()
                val baseY = h * (0.48f + i * 0.065f)
                path.moveTo(0f, baseY)
                path.cubicTo(
                    w * 0.28f,
                    baseY + 26f - i * 3f,
                    w * 0.68f,
                    baseY - 30f + i * 2f,
                    w,
                    baseY - 14f,
                )
                drawPath(
                    path = path,
                    color = champagneGold.copy(alpha = 0.18f),
                    style = Stroke(width = 1.0f),
                )
            }

            // Light Sapphire fine accent waves on the right side
            for (i in 0..4) {
                val path = Path()
                val baseY = h * (0.25f + i * 0.08f)
                path.moveTo(w * 0.45f, baseY + 18f)
                path.cubicTo(
                    w * 0.65f,
                    baseY - 18f,
                    w * 0.85f,
                    baseY + 22f,
                    w,
                    baseY - 10f,
                )
                drawPath(
                    path = path,
                    color = Color(0xFF93C5FD).copy(alpha = 0.14f),
                    style = Stroke(width = 0.9f),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Cụm Avatar bên trái (52.dp + viền gradient Champagne 1.8.dp + chấm xanh ngọc #10B981)
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = "Mở hồ sơ cá nhân",
                        onClick = onNavigateToProfile,
                    ),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1E3A8A), Color(0xFF0F172A)),
                            ),
                        )
                        .border(
                            width = 1.8.dp,
                            brush = Brush.linearGradient(
                                listOf(champagneLight, champagneGold),
                            ),
                            shape = CircleShape,
                        ),
                ) {
                    if (avatarBitmap != null) {
                        Image(
                            bitmap = avatarBitmap.asImageBitmap(),
                            contentDescription = "Ảnh đại diện khách hàng",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Text(
                            text = "Q",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = champagneLight,
                        )
                    }
                }

                // Online / Verified Emerald dot
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981))
                        .border(2.dp, midnightNavy, CircleShape),
                )
            }

            // Cụm Lời chào & Huy hiệu VIP ở giữa
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp, end = 10.dp)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = "Mở hồ sơ cá nhân",
                        onClick = onNavigateToProfile,
                    ),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = greeting,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFFCBD5E1),
                        maxLines = 1,
                        softWrap = false,
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(champagneLight, champagneGold),
                                ),
                            )
                            .padding(horizontal = 9.dp, vertical = 3.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Diamond,
                                contentDescription = null,
                                tint = midnightNavy,
                                modifier = Modifier.size(11.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "VIP",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                softWrap = false,
                                maxLines = 1,
                                color = midnightNavy,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Phạm Minh Quân",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Cụm phím tắt nhanh bên phải: QR Scanner & Thông báo
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeaderActionPill(
                    onClick = onNavigateToQr,
                    contentDesc = "Quét mã QR",
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = "Quét mã QR",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }

                if (isCustomer) {
                    HeaderActionPill(
                        onClick = onNavigateToNotifications,
                        contentDesc = "Thông báo",
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Thông báo",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                            if (hasUnreadNotifications) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 1.dp, y = (-1).dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEF4444)),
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
private fun HeaderActionPill(
    onClick: () -> Unit,
    contentDesc: String,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color(0xFFFCD34D).copy(alpha = 0.28f)),
        shadowElevation = 0.dp,
        modifier = Modifier
            .size(40.dp)
            .semantics { contentDescription = contentDesc },
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// 2. LOADING SHIMMER & ERROR STATES
// ═════════════════════════════════════════════════════════════════════════════

@Composable
private fun LoadingContent(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val translateX by infiniteTransition.animateFloat(
        initialValue = -300f,
        targetValue = 1100f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerSweep",
    )
    val baseColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    val highlightColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(baseColor, highlightColor, baseColor),
        start = Offset(translateX, 0f),
        end = Offset(translateX + 320f, 120f),
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(shimmerBrush),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(shimmerBrush),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(shimmerBrush),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(shimmerBrush),
        )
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
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
            OutlinedButton(onClick = onRetry, shape = RoundedCornerShape(50)) {
                Text(stringResource(R.string.home_retry))
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// 3. MAIN SCROLLABLE BODY (WITH STAGGERED ENTRANCE)
// ═════════════════════════════════════════════════════════════════════════════

@Composable
private fun AccountsContent(
    uiState: HomeUiState,
    isBlurredForPrivacy: Boolean,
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
    onNavigateToSecurityCenter: () -> Unit,
    onNavigateToWealth: () -> Unit,
    onNavigateToAccountDetail: (Long) -> Unit,
    isCustomer: Boolean,
    modifier: Modifier = Modifier,
) {
    val animatorsEnabled = remember { Build.VERSION.SDK_INT < Build.VERSION_CODES.O || ValueAnimator.areAnimatorsEnabled() }
    val entranceProgress = remember { Animatable(if (animatorsEnabled) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (animatorsEnabled) {
            entranceProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(MEDesignTokens.DurationSlow, easing = MEDesignTokens.EaseStandard),
            )
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .alpha(entranceProgress.value),
        contentPadding = PaddingValues(top = 0.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Brand Header Backdrop — only in Light Mode; in Dark Mode let CosmicNebulaBackdrop shine through
                val isDarkCard = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                if (!isDarkCard) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(108.dp)
                            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(MEDesignTokens.HeaderNavyMid, MEDesignTokens.HeaderNavyBottom)
                                )
                            ),
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawCircle(
                                color = Color(0xFF60A5FA).copy(alpha = 0.12f),
                                radius = 120.dp.toPx(),
                                center = Offset(size.width * 0.90f, size.height * 0.10f),
                            )
                        }
                    }
                }
                Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp)) {
                    BalanceCardPager(
                        uiState = uiState,
                        isBlurredForPrivacy = isBlurredForPrivacy,
                        onNavigateToTransfer = onNavigateToTransfer,
                        onNavigateToDeposit = onNavigateToDeposit,
                        onNavigateToBills = onNavigateToBills,
                        onNavigateToMyQr = onNavigateToMyQr,
                        onNavigateToHistory = onNavigateToHistory,
                        onNavigateToCards = onNavigateToCards,
                    )
                }
            }
        }
        if (isCustomer) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    ServiceGrid(
                        onNavigateToWithdraw = onNavigateToWithdraw,
                        onNavigateToBills = onNavigateToBills,
                        onNavigateToSavings = onNavigateToSavings,
                        onNavigateToCards = onNavigateToCards,
                        onNavigateToAnalytics = onNavigateToAnalytics,
                        onNavigateToRewards = onNavigateToRewards,
                        onNavigateToBeneficiaries = onNavigateToBeneficiaries,
                        onNavigateToLoanCalculator = onNavigateToLoanCalculator,
                        onNavigateToFxRates = onNavigateToFxRates,
                        onNavigateToSplitBill = onNavigateToSplitBill,
                        onNavigateToScheduledTransfer = onNavigateToScheduledTransfer,
                        onNavigateToBranchLocator = onNavigateToBranchLocator,
                        onNavigateToFlights = onNavigateToFlights,
                        onNavigateToHotels = onNavigateToHotels,
                        onNavigateToCinema = onNavigateToCinema,
                        onNavigateToShop = onNavigateToShop,
                    )
                }
            }
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    MonthlySpendingMiniCard(onClick = onNavigateToAnalytics)
                }
            }
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    RecentTransactionsSection(onViewAll = onNavigateToHistory)
                }
            }
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    MeAiSlimBanner(onClick = onNavigateToChatbot)
                }
            }
            item {
                PromoCarousel()
            }
            item {
                LifestyleCarouselSection(
                    onNavigateToWealth = onNavigateToWealth,
                    onNavigateToSecurityCenter = onNavigateToSecurityCenter,
                    onNavigateToChatbot = onNavigateToChatbot,
                    onNavigateToFlights = onNavigateToFlights,
                    onNavigateToHotels = onNavigateToHotels,
                    onNavigateToCinema = onNavigateToCinema,
                    onNavigateToShop = onNavigateToShop,
                    onNavigateToProfile = onNavigateToProfile,
                )
            }
        } else {
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OfficerQuickActionCard(
                        icon = Icons.Rounded.SmartToy,
                        title = "Trợ lý ảo",
                        subtitle = "Hỏi đáp ngoại tuyến",
                        onClick = onNavigateToChatbot,
                        modifier = Modifier.weight(1f),
                    )
                    OfficerQuickActionCard(
                        icon = Icons.Rounded.LocationOn,
                        title = "Chi nhánh & ATM",
                        subtitle = "Chỉ đường đi bộ",
                        onClick = onNavigateToBranchLocator,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        item {
            Text(
                text = stringResource(R.string.home_accounts_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp),
            )
        }
        if (uiState.accounts.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.home_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        } else {
            items(uiState.accounts, key = { it.id }) { account ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    AccountRow(
                        account = account,
                        isBlurred = isBlurredForPrivacy,
                        onClick = { account.id.toLongOrNull()?.let(onNavigateToAccountDetail) },
                    )
                }
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// 4. BALANCE CARD (MULTI-CARD PAGER + 3D FLIP + GOLD EMV CHIP + COUNT-UP)
// ═════════════════════════════════════════════════════════════════════════════

@Composable
private fun BalanceCardPager(
    uiState: HomeUiState,
    isBlurredForPrivacy: Boolean,
    onNavigateToTransfer: () -> Unit,
    onNavigateToDeposit: () -> Unit,
    onNavigateToBills: () -> Unit,
    onNavigateToMyQr: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToCards: () -> Unit,
) {
    val cards = HomeSampleData.cards
    val pagerState = rememberPagerState(pageCount = { cards.size })

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            val card = cards[page]
            val displayBalance = card.balanceOverride ?: uiState.totalBalance
            HeroAccountCard(
                card = card,
                balance = displayBalance,
                isBlurredForPrivacy = isBlurredForPrivacy,
                isPrimaryAccount = page == 0,
                onNavigateToTransfer = onNavigateToTransfer,
                onNavigateToDeposit = onNavigateToDeposit,
                onNavigateToBills = onNavigateToBills,
                onNavigateToMyQr = onNavigateToMyQr,
                onNavigateToDetail = if (page == 0) onNavigateToHistory else onNavigateToCards,
            )
        }

        // Pager Indicator Dots
        val isDarkDots = MaterialTheme.colorScheme.surface.luminance() < 0.5f
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(cards.size) { idx ->
                val active = pagerState.currentPage == idx
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (active) 18.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                active && isDarkDots -> StellarAmber
                                active -> Color(0xFF1E3A8A)
                                else -> MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                )
            }
        }
    }
}

@Composable
private fun HeroAccountCard(
    card: HomeCardSample,
    balance: Long,
    isBlurredForPrivacy: Boolean,
    isPrimaryAccount: Boolean,
    onNavigateToTransfer: () -> Unit,
    onNavigateToDeposit: () -> Unit,
    onNavigateToBills: () -> Unit,
    onNavigateToMyQr: () -> Unit,
    onNavigateToDetail: () -> Unit,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    var balanceVisible by remember { mutableStateOf(true) }
    val animatorsEnabled = remember { Build.VERSION.SDK_INT < Build.VERSION_CODES.O || ValueAnimator.areAnimatorsEnabled() }
    val countProgress = remember(balance) { Animatable(0f) }
    LaunchedEffect(balance) {
        if (animatorsEnabled) {
            countProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
            )
        } else {
            countProgress.snapTo(1f)
        }
    }
    val displayedBalance = (balance.toDouble() * countProgress.value.toDouble()).toLong()

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) CosmicCardSurface else MaterialTheme.colorScheme.surface,
        ),
        border = bankingCardBorder(isDark),
        modifier = Modifier
            .fillMaxWidth()
            .bankingCardShadow(RoundedCornerShape(20.dp), isDark),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Section: Account Info, Copy, History/Card Detail CTA & Large Balance + Eye Toggle
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = card.accountLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(
                                        ClipData.newPlainText("Account Number", card.accountNumber.replace(" ", ""))
                                    )
                                    Toast.makeText(context, "Đã sao chép số tài khoản", Toast.LENGTH_SHORT).show()
                                }
                                .padding(vertical = 2.dp),
                        ) {
                            Text(
                                text = card.accountNumber,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                            )
                            Icon(
                                imageVector = MEBankingIcons.Copy,
                                contentDescription = "Sao chép số tài khoản",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Button, onClick = onNavigateToDetail)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = if (isPrimaryAccount) "Lịch sử" else "Chi tiết thẻ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) StellarAmber else Color(0xFF1E3A8A),
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = if (isDark) StellarAmber else Color(0xFF1E3A8A),
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Middle Left: Large 27sp Bold Balance + Eye Toggle (tap balance or eye to mask)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            balanceVisible = !balanceVisible
                        }
                        .padding(vertical = 2.dp),
                ) {
                    AnimatedContent(
                        targetState = balanceVisible && !isBlurredForPrivacy,
                        transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(150)) },
                        label = "heroBalanceToggle",
                    ) { showAmount ->
                        if (showAmount) {
                            Text(
                                text = CurrencyFormatter.formatVnd(displayedBalance),
                                fontSize = if (isDark) 30.sp else 27.sp,
                                lineHeight = if (isDark) 35.sp else 32.sp,
                                fontWeight = if (isDark) FontWeight.ExtraBold else FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                                modifier = if (isBlurredForPrivacy) Modifier.blur(8.dp) else Modifier,
                            )
                        } else {
                            Text(
                                text = "•••••••• ₫",
                                fontSize = if (isDark) 30.sp else 27.sp,
                                lineHeight = if (isDark) 35.sp else 32.sp,
                                fontWeight = if (isDark) FontWeight.ExtraBold else FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.headlineMedium,
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(
                                if (isDark) CosmicControlBg else Color(0xFFF1F5F9),
                            )
                            .then(
                                if (isDark) {
                                    Modifier.border(
                                        width = 1.dp,
                                        color = CosmicViolet.copy(alpha = 0.22f),
                                        shape = CircleShape,
                                    )
                                } else {
                                    Modifier
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (balanceVisible) MEBankingIcons.EyeOff else MEBankingIcons.Eye,
                            contentDescription = if (balanceVisible) "Ẩn số dư" else "Hiện số dư",
                            tint = if (isDark) StellarAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            // Hairline separator (#F1F5F9 in light mode)
            HorizontalDivider(
                thickness = 1.dp,
                color = if (isDark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f) else Color(0xFFF1F5F9),
            )

            // Bottom Section: 4 Core Actions (Chuyển tiền, Nạp tiền, Hóa đơn, Mã QR nhận tiền)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                HeroCoreActionItem(
                    icon = MEBankingIcons.Transfer,
                    label = "Chuyển tiền",
                    onClick = onNavigateToTransfer,
                    modifier = Modifier.weight(1f),
                )
                HeroCoreActionItem(
                    icon = MEBankingIcons.Deposit,
                    label = "Nạp tiền",
                    onClick = onNavigateToDeposit,
                    modifier = Modifier.weight(1f),
                )
                HeroCoreActionItem(
                    icon = MEBankingIcons.Zap,
                    label = "Hóa đơn",
                    onClick = onNavigateToBills,
                    modifier = Modifier.weight(1f),
                )
                HeroCoreActionItem(
                    icon = MEBankingIcons.QrCode,
                    label = "QR nhận tiền",
                    onClick = onNavigateToMyQr,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun HeroCoreActionItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(MEDesignTokens.DurationFast),
        label = "heroActionScale",
    )
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val circleBg = if (isDark) CosmicControlBg else Color(0xFFEFF6FF)
    val iconTint = if (isDark) StellarAmber else Color(0xFF1E3A8A)

    Column(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            )
            .sizeIn(minHeight = 44.dp)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Box(
            modifier = Modifier
                .size(if (isDark) 44.dp else 42.dp)
                .clip(RoundedCornerShape(if (isDark) 14.dp else 12.dp))
                .background(circleBg)
                .then(
                    if (isDark) {
                        Modifier.border(
                            width = 1.dp,
                            color = CosmicViolet.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(14.dp),
                        )
                    } else {
                        Modifier
                    },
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
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            lineHeight = 14.sp,
            textAlign = TextAlign.Center,
        )
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// 5. PROMO CAROUSEL & MONTHLY SPENDING MINI CARD
// ═════════════════════════════════════════════════════════════════════════════

@Composable
private fun PromoCarousel() {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(HomeSampleData.promos, key = { it.id }) { promo ->
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) CosmicCardSurface else MaterialTheme.colorScheme.surface,
                ),
                border = bankingCardBorder(isDark),
                modifier = Modifier
                    .width(305.dp)
                    .bankingCardShadow(RoundedCornerShape(22.dp), isDark),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isDark) 44.dp else 42.dp)
                            .clip(RoundedCornerShape(if (isDark) 14.dp else 12.dp))
                            .background(
                                if (isDark) {
                                    Brush.linearGradient(listOf(CosmicControlBg, CosmicControlBg))
                                } else {
                                    Brush.linearGradient(
                                        listOf(
                                            promo.accent.copy(alpha = 0.22f),
                                            promo.accent.copy(alpha = 0.07f),
                                        ),
                                    )
                                },
                            )
                            .border(
                                width = 1.dp,
                                color = if (isDark) CosmicViolet.copy(alpha = 0.22f) else promo.accent.copy(alpha = 0.30f),
                                shape = RoundedCornerShape(if (isDark) 14.dp else 12.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = null,
                            tint = if (isDark) StellarAmber else promo.accent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = promo.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = promo.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlySpendingMiniCard(onClick: () -> Unit) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    if (isDark) {
        CosmicSpendingCard(onClick = onClick)
        return
    }
    val spent = HomeSampleData.monthlySpentAmount
    val budget = HomeSampleData.monthlyBudgetAmount
    val ratio = (spent.toFloat() / budget.toFloat()).coerceIn(0f, 1f)
    val percent = (ratio * 100).toInt()
    val sparkColor = if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB)
    val barColor = if (isDark) Color(0xFF3B82F6) else Color(0xFF1E3A8A)
    val baselineColor = MaterialTheme.colorScheme.outlineVariant

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = bankingCardBorder(isDark),
        modifier = Modifier
            .fillMaxWidth()
            .bankingCardShadow(RoundedCornerShape(20.dp), isDark),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left Column: Title, 20sp SemiBold Amount, 6dp Progress Bar + Budget text
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Chi tiêu tháng 11",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = CurrencyFormatter.formatVnd(spent),
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                )
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(if (isDark) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFF1F5F9)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(listOf(barColor, sparkColor))
                                ),
                        )
                    }
                    Text(
                        text = "$percent% của ${CurrencyFormatter.formatVnd(budget)}",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    )
                }
            }

            // Right Column: Smooth Spline Chart with Gradient Shadow & Glowing Current-Day Dot
            val surfaceBg = MaterialTheme.colorScheme.surface
            Canvas(
                modifier = Modifier
                    .width(124.dp)
                    .height(72.dp),
            ) {
                val points = HomeSampleData.monthlySparkline
                if (points.size < 2) return@Canvas

                val padTop = 8.dp.toPx()
                val padBottom = 6.dp.toPx()
                val padHorizontal = 6.dp.toPx()
                val usableWidth = (size.width - padHorizontal * 2f).coerceAtLeast(1f)
                val usableHeight = (size.height - padTop - padBottom).coerceAtLeast(1f)
                val stepX = usableWidth / (points.size - 1)
                val axisY = size.height - 2.dp.toPx()

                drawLine(
                    color = baselineColor.copy(alpha = 0.55f),
                    start = Offset(padHorizontal, axisY),
                    end = Offset(size.width - padHorizontal, axisY),
                    strokeWidth = 0.8.dp.toPx(),
                )

                val coords = points.mapIndexed { idx, value ->
                    Offset(
                        x = padHorizontal + idx * stepX,
                        y = padTop + usableHeight * (1f - value.coerceIn(0f, 1f)),
                    )
                }

                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 0 until coords.lastIndex) {
                        val p0 = coords[i]
                        val p1 = coords[i + 1]
                        val cx = (p0.x + p1.x) / 2f
                        cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, axisY)
                    lineTo(coords.first().x, axisY)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            sparkColor.copy(alpha = if (isDark) 0.34f else 0.24f),
                            sparkColor.copy(alpha = 0.04f),
                            Color.Transparent,
                        ),
                        startY = padTop,
                        endY = axisY,
                    ),
                )

                drawPath(
                    path = linePath,
                    color = sparkColor,
                    style = Stroke(
                        width = 2.2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )

                val last = coords.last()
                drawCircle(
                    color = sparkColor.copy(alpha = 0.25f),
                    radius = 7.5.dp.toPx(),
                    center = last,
                )
                drawCircle(
                    color = surfaceBg,
                    radius = 4.2.dp.toPx(),
                    center = last,
                )
                drawCircle(
                    color = sparkColor,
                    radius = 2.8.dp.toPx(),
                    center = last,
                )
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// 6. QUICK ACTIONS (4-ACTION DOCK) & SERVICE GRID (WITH CUSTOMIZE)
// ═════════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServiceGrid(
    onNavigateToWithdraw: () -> Unit,
    onNavigateToBills: () -> Unit,
    onNavigateToSavings: () -> Unit,
    onNavigateToCards: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToRewards: () -> Unit,
    onNavigateToBeneficiaries: () -> Unit,
    onNavigateToLoanCalculator: () -> Unit,
    onNavigateToFxRates: () -> Unit,
    onNavigateToSplitBill: () -> Unit,
    onNavigateToScheduledTransfer: () -> Unit,
    onNavigateToBranchLocator: () -> Unit,
    onNavigateToFlights: () -> Unit,
    onNavigateToHotels: () -> Unit,
    onNavigateToCinema: () -> Unit,
    onNavigateToShop: () -> Unit,
) {
    var showMoreSheet by remember { mutableStateOf(false) }

    val clickMap = mapOf(
        "withdraw" to onNavigateToWithdraw,
        "bills" to onNavigateToBills,
        "savings" to onNavigateToSavings,
        "cards" to onNavigateToCards,
        "analytics" to onNavigateToAnalytics,
        "rewards" to onNavigateToRewards,
        "beneficiaries" to onNavigateToBeneficiaries,
        "loan" to onNavigateToLoanCalculator,
        "fx" to onNavigateToFxRates,
        "split" to onNavigateToSplitBill,
        "scheduled" to onNavigateToScheduledTransfer,
        "branch" to onNavigateToBranchLocator,
        "flights" to onNavigateToFlights,
        "hotels" to onNavigateToHotels,
        "cinema" to onNavigateToCinema,
        "shop" to onNavigateToShop,
        "more" to { showMoreSheet = true },
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Tiện ích tài chính",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = if (isDark) CosmicCardSurface else MaterialTheme.colorScheme.surface,
            border = bankingCardBorder(isDark),
            modifier = Modifier
                .fillMaxWidth()
                .bankingCardShadow(RoundedCornerShape(22.dp), isDark),
        ) {
            Column(
                modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                HomeSampleData.defaultServices.chunked(4).forEach { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        rowItems.forEach { item ->
                            CompactGridAction(
                                icon = item.icon,
                                label = item.label,
                                accentColor = item.accentColor,
                                onClick = clickMap[item.id] ?: {},
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showMoreSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMoreSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Tất cả tiện ích mở rộng",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                HomeSampleData.moreServices.chunked(4).forEach { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        rowItems.forEach { item ->
                            CompactGridAction(
                                icon = item.icon,
                                label = item.label,
                                accentColor = item.accentColor,
                                onClick = {
                                    showMoreSheet = false
                                    clickMap[item.id]?.invoke()
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactGridAction(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(MEDesignTokens.DurationFast),
        label = "gridScale",
    )
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val resolvedTint = if (isDark) StellarAmber else accentColor
    val containerBg = if (isDark) CosmicControlBg else Color(0xFFEFF6FF)
    val containerBorder = if (isDark) CosmicViolet.copy(alpha = 0.22f) else Color(0xFFDBEAFE)

    Column(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            )
            .sizeIn(minHeight = 44.dp)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(if (isDark) 44.dp else 42.dp)
                .clip(RoundedCornerShape(if (isDark) 14.dp else 12.dp))
                .background(containerBg)
                .border(
                    width = 1.dp,
                    color = containerBorder,
                    shape = RoundedCornerShape(if (isDark) 14.dp else 12.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = resolvedTint,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            lineHeight = 14.sp,
            textAlign = TextAlign.Center,
        )
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// 7. RECENT TRANSACTIONS (5 ROWS, SIGNED +/- ACCESSIBLE)
// ═════════════════════════════════════════════════════════════════════════════

@Composable
private fun RecentTransactionsSection(onViewAll: () -> Unit) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    if (isDark) {
        CosmicRecentTransactionsSection(onViewAll = onViewAll)
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Giao dịch gần đây",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button, onClick = onViewAll)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "Xem tất cả",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = bankingCardBorder(isDark),
            modifier = Modifier
                .fillMaxWidth()
                .bankingCardShadow(RoundedCornerShape(20.dp), isDark),
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                HomeSampleData.recentTransactions.forEachIndexed { index, tx ->
                    val amountColor = if (tx.isIncome) {
                        if (isDark) Color(0xFF34D399) else Color(0xFF059669)
                    } else {
                        if (isDark) Color(0xFFE2E8F0) else Color(0xFF0F172A)
                    }
                    val signPrefix = if (tx.isIncome) "+" else "-"
                    val isGoldTx = tx.category.contains("hóa đơn", ignoreCase = true)
                    val iconTint = if (isGoldTx) {
                        if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
                    } else {
                        if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
                    }
                    val iconBoxBg = when {
                        isDark && isGoldTx -> Color(0xFF78350F).copy(alpha = 0.25f)
                        isDark -> Color(0xFF1E3A8A).copy(alpha = 0.28f)
                        isGoldTx -> Color(0xFFFFFBEB)
                        else -> Color(0xFFEFF6FF)
                    }
                    val iconBoxBorder = when {
                        isDark && isGoldTx -> Color(0xFFF59E0B).copy(alpha = 0.30f)
                        isDark -> Color(0xFF3B82F6).copy(alpha = 0.30f)
                        isGoldTx -> Color(0xFFFDE68A)
                        else -> Color(0xFFDBEAFE)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(iconBoxBg)
                                .border(
                                    width = 0.8.dp,
                                    color = iconBoxBorder,
                                    shape = RoundedCornerShape(12.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = tx.icon,
                                contentDescription = tx.category,
                                tint = iconTint,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tx.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${tx.category} • ${tx.dateTime}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = "$signPrefix${CurrencyFormatter.formatVnd(tx.amount)}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                            color = amountColor,
                        )
                    }
                    if (index < HomeSampleData.recentTransactions.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MeAiSlimBanner(onClick: () -> Unit) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    if (isDark) {
        CosmicMeAiCard(onClick = onClick)
        return
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = bankingCardBorder(isDark),
        modifier = Modifier
            .fillMaxWidth()
            .bankingCardShadow(RoundedCornerShape(16.dp), isDark),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) Color(0xFF1E3A8A).copy(alpha = 0.28f) else Color(0xFFEFF6FF)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = MEBankingIcons.Sparkles,
                    contentDescription = null,
                    tint = if (isDark) Color(0xFF60A5FA) else Color(0xFF1E3A8A),
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Trợ lý tài chính ME AI",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Hỏi đáp giao dịch, chi tiêu & gợi ý tiết kiệm",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Mở trợ lý AI",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// 8. LIFESTYLE CAROUSEL, OFFICER CARDS & ACCOUNT ROW
// ═════════════════════════════════════════════════════════════════════════════

@Composable
private fun LifestyleCarouselSection(
    onNavigateToWealth: () -> Unit,
    onNavigateToSecurityCenter: () -> Unit,
    onNavigateToChatbot: () -> Unit,
    onNavigateToFlights: () -> Unit,
    onNavigateToHotels: () -> Unit,
    onNavigateToCinema: () -> Unit,
    onNavigateToShop: () -> Unit,
    onNavigateToProfile: () -> Unit,
) {
    val sapphire = Color(0xFF1D4ED8)
    val gold = Color(0xFFB45309)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Phong cách sống & Trợ lý AI",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { LifestyleCarouselCard(MEBankingIcons.Diamond, "Đầu tư VIP", "Quỹ & Trái phiếu 14.5%", gold, onNavigateToWealth) }
            item { LifestyleCarouselCard(MEBankingIcons.ShieldCheck, "Bảo mật VIP", "Panic Freeze & Điểm 100%", sapphire, onNavigateToSecurityCenter) }
            item { LifestyleCarouselCard(MEBankingIcons.Sparkles, "Trợ lý AI", "Hỏi đáp thông minh", sapphire, onNavigateToChatbot) }
            item { LifestyleCarouselCard(MEBankingIcons.Plane, "Vé máy bay", "Vietnam Airlines, VJ", sapphire, onNavigateToFlights) }
            item { LifestyleCarouselCard(MEBankingIcons.Hotel, "Khách sạn", "Resort 5 sao", gold, onNavigateToHotels) }
            item { LifestyleCarouselCard(MEBankingIcons.Film, "Vé xem phim", "CGV, Galaxy, BHD", sapphire, onNavigateToCinema) }
            item { LifestyleCarouselCard(MEBankingIcons.ShoppingBag, "ME-Shop", "Công nghệ Apple", sapphire, onNavigateToShop) }
            item { LifestyleCarouselCard(MEBankingIcons.Sliders, "Hồ sơ & PIN", "Bảo mật & Hạn mức", sapphire, onNavigateToProfile) }
        }
    }
}

@Composable
private fun LifestyleCarouselCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val isGold = accentColor == Color(0xFFB45309)
    val iconTint = if (isDark) StellarAmber else adaptiveHomeIconTint(accentColor, false)
    val containerBg = when {
        isDark -> CosmicControlBg
        isGold -> Color(0xFFFFFBEB)
        else -> Color(0xFFEFF6FF)
    }
    val containerBorder = when {
        isDark -> CosmicViolet.copy(alpha = 0.22f)
        isGold -> Color(0xFFFDE68A)
        else -> Color(0xFFDBEAFE)
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) CosmicCardSurface else MaterialTheme.colorScheme.surface,
        ),
        border = bankingCardBorder(isDark),
        modifier = Modifier
            .width(152.dp)
            .bankingCardShadow(RoundedCornerShape(22.dp), isDark),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(if (isDark) 44.dp else 42.dp)
                        .clip(RoundedCornerShape(if (isDark) 14.dp else 12.dp))
                        .background(containerBg)
                        .border(
                            width = 1.dp,
                            color = containerBorder,
                            shape = RoundedCornerShape(if (isDark) 14.dp else 12.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(16.dp),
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
private fun OfficerQuickActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    Card(
        onClick = onClick,
        modifier = modifier.bankingCardShadow(RoundedCornerShape(16.dp), isDark),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = bankingCardBorder(isDark),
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
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun AccountRow(
    account: Account,
    isBlurred: Boolean,
    onClick: () -> Unit,
) {
    val isSavings = account.name.contains("Saving", ignoreCase = true) || account.name.contains("tiết kiệm", ignoreCase = true)
    val isMortgage = account.name.contains("Mortgage", ignoreCase = true) || account.name.contains("vay", ignoreCase = true)

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val (iconVector, lightIconTint) = when {
        isSavings -> Icons.Rounded.Savings to MEDesignTokens.Warning
        isMortgage -> Icons.Rounded.Home to MEDesignTokens.Error
        else -> Icons.Rounded.AccountBalanceWallet to MaterialTheme.colorScheme.primary
    }

    val typeLabel = when {
        isSavings -> "Tiết kiệm tích lũy"
        isMortgage -> "Vay thế chấp"
        else -> "Tài khoản thanh toán"
    }

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .bankingCardShadow(RoundedCornerShape(20.dp), isDark),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) CosmicCardSurface else MaterialTheme.colorScheme.surface,
        ),
        border = bankingCardBorder(isDark),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(if (isDark) 44.dp else 42.dp)
                    .clip(RoundedCornerShape(if (isDark) 14.dp else 12.dp))
                    .background(if (isDark) CosmicControlBg else lightIconTint.copy(alpha = 0.14f))
                    .then(
                        if (isDark) {
                            Modifier.border(
                                width = 1.dp,
                                color = CosmicViolet.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(14.dp),
                            )
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = typeLabel,
                    tint = if (isDark) StellarAmber else lightIconTint,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = account.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$typeLabel • ${account.iban.takeLast(8)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDark) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = if (isBlurred) "•••••• ₫" else CurrencyFormatter.formatVnd(account.balance),
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = when {
                    isDark && isMortgage -> Color(0xFF64748B)
                    isDark -> Color(0xFFFFFFFF)
                    isMortgage -> MaterialTheme.colorScheme.error
                    else -> MEDesignTokens.Success
                },
            )
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// 9. BOTTOM NAVIGATION BAR & BREATHING AI FAB
// ═════════════════════════════════════════════════════════════════════════════

@Composable
private fun BottomNav(
    onHome: () -> Unit,
    onCards: () -> Unit,
    onQr: () -> Unit,
    onRewards: () -> Unit,
    onProfile: () -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val activeNavy = if (isDark) Color(0xFF60A5FA) else Color(0xFF1E3A8A)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomNavItem(MEBankingIcons.Home, "Trang chủ", selectedTab == 0) {
                selectedTab = 0
                onHome()
            }
            BottomNavItem(MEBankingIcons.CreditCard, "Thẻ", selectedTab == 1) {
                selectedTab = 1
                onCards()
            }

            // Center QR Scan Button — Midnight Navy to Royal Blue luxury dock pill with 4dp ring
            val haptic = LocalHapticFeedback.current
            val qrButtonBrush = if (isDark) {
                Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF60A5FA)))
            } else {
                Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E3A8A)))
            }
            Surface(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onQr()
                },
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(4.dp, MaterialTheme.colorScheme.surface),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .size(56.dp)
                    .semantics { contentDescription = "Quét mã QR" },
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(qrButtonBrush),
                ) {
                    Icon(
                        imageVector = MEBankingIcons.QrCodeScan,
                        contentDescription = "Quét mã QR",
                        tint = if (isDark) Color(0xFF0F172A) else Color.White,
                        modifier = Modifier.size(23.dp),
                    )
                }
            }

            BottomNavItem(MEBankingIcons.Gift, "Ưu đãi", selectedTab == 3) {
                selectedTab = 3
                onRewards()
            }
            BottomNavItem(MEBankingIcons.User, "Tài khoản", selectedTab == 4) {
                selectedTab = 4
                onProfile()
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val color = when {
        selected && isDark -> Color(0xFF60A5FA)
        selected -> Color(0xFF1E3A8A)
        else -> Color(0xFF94A3B8)
    }
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Tab, onClick = onClick)
            .sizeIn(minWidth = 52.dp, minHeight = 44.dp)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = color,
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    MEbankingTheme {
        HomeScreen(
            uiState = HomeUiState(
                isLoading = false,
                accounts = listOf(
                    Account("1", "Thanh toán", "DE89 3704 0044 0532 0130 00", 47_153_000L, "VND"),
                    Account("2", "Tiết kiệm", "DE89 3704 0044 0532 0130 01", 101_000_000L, "VND"),
                ),
            ),
            onRetry = {},
        )
    }
}

private fun Modifier.bankingCardShadow(
    shape: Shape,
    isDark: Boolean,
): Modifier = if (isDark) {
    this
} else {
    this.shadow(
        elevation = 8.dp,
        shape = shape,
        ambientColor = Color(0xFF0F172A).copy(alpha = 0.04f),
        spotColor = Color(0xFF0F172A).copy(alpha = 0.05f),
    )
}

@Composable
private fun bankingCardBorder(isDark: Boolean): BorderStroke = if (isDark) {
    BorderStroke(width = 1.dp, brush = HairlineBorder)
} else {
    BorderStroke(width = 1.dp, color = Color(0xFFE2E8F0))
}

private fun adaptiveHomeIconTint(accent: Color, isDark: Boolean): Color {
    if (!isDark) return accent
    return when (accent) {
        Color(0xFF1D4ED8), Color(0xFF2563EB), Color(0xFF1E40AF), Color(0xFF3D56FB) -> Color(0xFF60A5FA)
        Color(0xFF059669), Color(0xFF0F766E) -> Color(0xFF34D399)
        Color(0xFFD97706), Color(0xFFB45309) -> Color(0xFFFBBF24)
        Color(0xFF7C3AED), Color(0xFF5E5CE6) -> Color(0xFFA78BFA)
        Color(0xFF334155) -> Color(0xFFE2E8F0)
        else -> accent
    }
}
