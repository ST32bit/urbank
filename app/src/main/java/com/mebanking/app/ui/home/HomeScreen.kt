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
import androidx.compose.material.icons.rounded.Notifications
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
import com.mebanking.app.ui.profile.AvatarManager
import com.mebanking.app.ui.theme.MEDesignTokens
import com.mebanking.app.ui.theme.MEbankingTheme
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
    var isRefreshing by remember { mutableStateOf(false) }
    LaunchedEffect(uiState.isLoading) {
        if (!uiState.isLoading) isRefreshing = false
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            HeaderBar(
                avatarBitmap = avatarBitmap,
                isDark = isDark,
                isCustomer = isCustomer,
                unreadNotifications = 3,
                onToggleTheme = { ThemeManager.toggleTheme(isDark) },
                onNavigateToMyQr = onNavigateToMyQr,
                onNavigateToNotifications = onNavigateToNotifications,
                onNavigateToProfile = onNavigateToProfile,
            )
        },
        bottomBar = {
            if (isCustomer) {
                BottomNav(
                    onHome = {},
                    onCards = onNavigateToCards,
                    onQr = onNavigateToMyQr,
                    onRewards = onNavigateToRewards,
                    onProfile = onNavigateToProfile,
                )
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

            if (isCustomer) {
                AIFab(
                    onClick = { showAiSheet = true },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 14.dp),
                )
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
}

// ═════════════════════════════════════════════════════════════════════════════
// 1. HEADER BAR
// ═════════════════════════════════════════════════════════════════════════════

@Composable
private fun HeaderBar(
    avatarBitmap: android.graphics.Bitmap?,
    isDark: Boolean,
    isCustomer: Boolean,
    unreadNotifications: Int,
    onToggleTheme: () -> Unit,
    onNavigateToMyQr: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
) {
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Chào buổi sáng,"
            hour < 18 -> "Chào buổi chiều,"
            else -> "Chào buổi tối,"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(MEDesignTokens.HeaderNavyTop, MEDesignTokens.HeaderNavyMid)
                )
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(
                        role = Role.Button,
                        onClickLabel = "Mở hồ sơ cá nhân",
                        onClick = onNavigateToProfile,
                    )
                    .padding(vertical = 4.dp, horizontal = 2.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(MEDesignTokens.Brand600, MEDesignTokens.Brand900)
                            )
                        )
                        .border(
                            width = 1.8.dp,
                            brush = Brush.linearGradient(
                                listOf(MEDesignTokens.Brand400, MEDesignTokens.Gold300)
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
                            text = "VK",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        )
                    }
                }

                Spacer(Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = greeting,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            softWrap = false,
                        )
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MEDesignTokens.Gold500.copy(alpha = 0.22f),
                            border = BorderStroke(0.8.dp, MEDesignTokens.Gold300.copy(alpha = 0.50f)),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Diamond,
                                    contentDescription = null,
                                    tint = MEDesignTokens.Gold300,
                                    modifier = Modifier.size(10.dp),
                                )
                                Spacer(Modifier.width(2.dp))
                                Text(
                                    text = "VIP",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    softWrap = false,
                                    maxLines = 1,
                                    color = MEDesignTokens.Gold300,
                                )
                            }
                        }
                    }
                    Text(
                        text = "Nguyễn Văn Khách",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeaderActionPill(
                    onClick = onToggleTheme,
                    contentDesc = "Đổi giao diện sáng tối",
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = "Đổi giao diện",
                        tint = if (isDark) MEDesignTokens.WarningOnDark else Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
                if (isCustomer) {
                    HeaderActionPill(
                        onClick = onNavigateToMyQr,
                        contentDesc = "Mở mã QR của tôi",
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCode2,
                            contentDescription = "QR của tôi",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Box(contentAlignment = Alignment.Center) {
                        HeaderActionPill(
                            onClick = onNavigateToNotifications,
                            contentDesc = "Thông báo, $unreadNotifications chưa đọc",
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Thông báo",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        if (unreadNotifications > 0) {
                            Surface(
                                color = MEDesignTokens.Error,
                                shape = CircleShape,
                                border = BorderStroke(1.5.dp, MEDesignTokens.HeaderNavyMid),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 3.dp, y = (-2).dp)
                                    .sizeIn(minWidth = 17.dp, minHeight = 17.dp),
                            ) {
                                Text(
                                    text = if (unreadNotifications > 9) "9+" else unreadNotifications.toString(),
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                )
                            }
                        }
                    }
                }
                HeaderActionPill(
                    onClick = onNavigateToProfile,
                    contentDesc = "Cài đặt tài khoản",
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Cài đặt",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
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
        color = Color.White.copy(alpha = 0.13f),
        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
        shadowElevation = 0.dp,
        modifier = Modifier
            .size(36.dp)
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
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "shimmerAlpha",
    )
    val placeholderColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = shimmerAlpha)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(placeholderColor),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(placeholderColor),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(placeholderColor),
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
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Brand Header Backdrop — Balance Card overlaps half inside, half outside onto #F1F5F9
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(114.dp)
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(MEDesignTokens.HeaderNavyMid, MEDesignTokens.HeaderNavyBottom)
                            )
                        ),
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            color = Color(0xFF60A5FA).copy(alpha = 0.14f),
                            radius = 120.dp.toPx(),
                            center = Offset(size.width * 0.90f, size.height * 0.10f),
                        )
                    }
                }
                Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp)) {
                    BalanceCardPager(
                        uiState = uiState,
                        isBlurredForPrivacy = isBlurredForPrivacy,
                    )
                }
            }
        }
        item {
            PromoCarousel()
        }
        if (isCustomer) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    QuickActions(
                        onNavigateToTransfer = onNavigateToTransfer,
                        onNavigateToMyQr = onNavigateToMyQr,
                        onNavigateToDeposit = onNavigateToDeposit,
                        onNavigateToHistory = onNavigateToHistory,
                    )
                }
            }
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
            BalanceCard(
                card = card,
                balance = displayBalance,
                isBlurredForPrivacy = isBlurredForPrivacy,
            )
        }

        // Pager Indicator Dots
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
                            if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        ),
                )
            }
        }
    }
}

@Composable
private fun BalanceCard(
    card: HomeCardSample,
    balance: Long,
    isBlurredForPrivacy: Boolean,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current.density

    var balanceVisible by remember { mutableStateOf(true) }
    var isFlipped by remember { mutableStateOf(false) }
    var cvvVisible by remember { mutableStateOf(false) }

    val animatorsEnabled = remember { Build.VERSION.SDK_INT < Build.VERSION_CODES.O || ValueAnimator.areAnimatorsEnabled() }
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(
            durationMillis = if (animatorsEnabled) MEDesignTokens.DurationSlow else 0,
            easing = MEDesignTokens.EaseEmphasized,
        ),
        label = "cardFlip",
    )

    // Smooth count-up animation for balance (using 0f..1f progress to preserve Long precision)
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

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color(0xFF020617).copy(alpha = 0.28f),
                spotColor = Color(0xFF020617).copy(alpha = 0.40f),
            )
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(colors = card.gradientColors))
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.36f),
                        MEDesignTokens.Gold300.copy(alpha = 0.32f),
                        Color.White.copy(alpha = 0.12f),
                    )
                ),
                shape = RoundedCornerShape(24.dp),
            )
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                isFlipped = !isFlipped
            }
            .semantics {
                contentDescription = if (isFlipped) "Mặt sau thẻ ${card.title}, chạm để lật lại"
                else "Thẻ ${card.title}, chạm để xem chi tiết thẻ"
            },
    ) {
        // Subtle procedural micro-noise & ambient glass light
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color(0xFF3B82F6).copy(alpha = 0.14f),
                radius = 90.dp.toPx(),
                center = Offset(size.width * 0.88f, size.height * 0.12f),
            )
            drawCircle(
                color = Color(0xFFF59E0B).copy(alpha = 0.08f),
                radius = 60.dp.toPx(),
                center = Offset(size.width * 0.12f, size.height * 0.92f),
            )
            // Subtle texture dots
            val step = 18.dp.toPx()
            var x = step
            while (x < size.width) {
                var y = step
                while (y < size.height) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.025f),
                        radius = 0.8.dp.toPx(),
                        center = Offset(x, y),
                    )
                    y += step
                }
                x += step
            }
        }

        if (rotation <= 90f) {
            // FRONT OF CARD
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = card.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = MEDesignTokens.Gold500.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.6.dp, MEDesignTokens.Gold500.copy(alpha = 0.45f)),
                        ) {
                            Text(
                                text = card.tierBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MEDesignTokens.Gold300,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }

                    // Fictional ME•PAY network emblem + contactless
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = "Thanh toán không chạm",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "ME•PAY",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp,
                            color = MEDesignTokens.Gold300,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Detailed Metallic Gold EMV Chip + Tap Hint
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MetallicEmvChip()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "Chạm để lật thẻ",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.6f),
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "TỔNG SỐ DƯ KHẢ DỤNG",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f),
                        letterSpacing = 0.6.sp,
                    )
                    TextButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            balanceVisible = !balanceVisible
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.sizeIn(minHeight = 36.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (balanceVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = Color(0xFF93C5FD),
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

                // Tabular Numeral Balance with smaller baseline-aligned "₫"
                AnimatedContent(
                    targetState = balanceVisible && !isBlurredForPrivacy,
                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(150)) },
                    label = "balanceToggle",
                ) { showAmount ->
                    if (showAmount) {
                        val numberOnly = CurrencyFormatter.formatVnd(displayedBalance).replace(" ₫", "")
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            modifier = if (isBlurredForPrivacy) Modifier.blur(8.dp) else Modifier,
                        ) {
                            Text(
                                text = numberOnly,
                                style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.alignByBaseline(),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "₫",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.82f),
                                modifier = Modifier.alignByBaseline(),
                            )
                        }
                    } else {
                        Text(
                            text = "•••••••• ₫",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "••••  ••••  ••••  ${card.last4}",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.84f),
                    )
                    Text(
                        text = "VAL THRU ${card.expiry}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.68f),
                    )
                }
            }
        } else {
            // BACK OF CARD (flipped 180° horizontally so text reads naturally)
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .graphicsLayer { rotationY = 180f },
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "CHI TIẾT THẺ BẢO MẬT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MEDesignTokens.Gold300,
                        letterSpacing = 0.8.sp,
                    )
                    Text(
                        text = "Chạm để quay lại",
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.65f),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("SỐ THẺ", fontSize = 10.sp, color = Color.White.copy(alpha = 0.65f))
                            Text(
                                text = card.fullNumber,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White,
                            )
                        }
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Card Number", card.fullNumber.replace(" ", "")))
                                Toast.makeText(context, "Đã sao chép số thẻ", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Sao chép số thẻ",
                                tint = Color(0xFF93C5FD),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("CHỦ THẺ", fontSize = 10.sp, color = Color.White.copy(alpha = 0.65f))
                        Text("NGUYEN VAN KHACH", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("CVV", fontSize = 10.sp, color = Color.White.copy(alpha = 0.65f))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { cvvVisible = !cvvVisible },
                        ) {
                            Text(
                                text = if (cvvVisible) card.cvv else "•••",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MEDesignTokens.Gold300,
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = if (cvvVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Hiện hoặc ẩn CVV",
                                tint = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetallicEmvChip() {
    Canvas(modifier = Modifier.size(width = 38.dp, height = 28.dp)) {
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFDE68A),
                    Color(0xFFD97706),
                    Color(0xFFFBBF24),
                )
            ),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        )
        val lineColor = Color(0xFF78350F).copy(alpha = 0.55f)
        val stroke = 1.dp.toPx()
        drawLine(lineColor, Offset(0f, size.height * 0.35f), Offset(size.width, size.height * 0.35f), stroke)
        drawLine(lineColor, Offset(0f, size.height * 0.65f), Offset(size.width, size.height * 0.65f), stroke)
        drawLine(lineColor, Offset(size.width * 0.35f, 0f), Offset(size.width * 0.35f, size.height), stroke)
        drawLine(lineColor, Offset(size.width * 0.65f, 0f), Offset(size.width * 0.65f, size.height), stroke)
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
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = bankingCardBorder(isDark),
                modifier = Modifier
                    .width(305.dp)
                    .bankingCardShadow(RoundedCornerShape(18.dp), isDark),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        promo.accent.copy(alpha = 0.22f),
                                        promo.accent.copy(alpha = 0.07f),
                                    )
                                )
                            )
                            .border(
                                width = 0.9.dp,
                                brush = Brush.linearGradient(
                                    listOf(
                                        promo.accent.copy(alpha = 0.45f),
                                        promo.accent.copy(alpha = 0.12f),
                                    )
                                ),
                                shape = RoundedCornerShape(14.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = null,
                            tint = promo.accent,
                            modifier = Modifier.size(22.dp),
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
    val spent = HomeSampleData.monthlySpentAmount
    val budget = HomeSampleData.monthlyBudgetAmount
    val remaining = (budget - spent).coerceAtLeast(0L)
    val ratio = (spent.toFloat() / budget.toFloat()).coerceIn(0f, 1f)
    val percent = (ratio * 100).toInt()
    val sparkColor = if (isDark) Color(0xFF60A5FA) else Color(0xFF1E40AF)
    val tealColor = if (isDark) Color(0xFF2DD4BF) else Color(0xFF0F766E)
    val baselineColor = MaterialTheme.colorScheme.outlineVariant

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = bankingCardBorder(isDark),
        modifier = Modifier
            .fillMaxWidth()
            .bankingCardShadow(RoundedCornerShape(22.dp), isDark),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Row: Title + Status Badge + Detail CTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.72f else 0.55f)
                            )
                            .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(9.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Analytics,
                            contentDescription = null,
                            tint = sparkColor,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = "Chi tiêu tháng 11",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = tealColor.copy(alpha = 0.10f),
                        border = BorderStroke(0.6.dp, tealColor.copy(alpha = 0.28f)),
                    ) {
                        Text(
                            text = "Trong hạn mức",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = tealColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "Chi tiết",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Xem chi tiết chi tiêu",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // Middle Section: Amount Summary + Full-Width Smooth Area Chart + Time Axis
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = CurrencyFormatter.formatVnd(spent),
                    style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Còn lại ${CurrencyFormatter.formatVnd(remaining)} / ${CurrencyFormatter.formatVnd(budget)}",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(Modifier.height(12.dp))

                // Smooth Bezier Area Chart with Current-Day Marker & Guide Line
                val surfaceBg = MaterialTheme.colorScheme.surface
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp),
                ) {
                    val points = HomeSampleData.monthlySparkline
                    if (points.size < 2) return@Canvas

                    val padTop = 8.dp.toPx()
                    val padBottom = 6.dp.toPx()
                    val padHorizontal = 6.dp.toPx()
                    val usableWidth = (size.width - padHorizontal * 2f).coerceAtLeast(1f)
                    val usableHeight = (size.height - padTop - padBottom).coerceAtLeast(1f)
                    val stepX = usableWidth / (points.size - 1)
                    val axisY = size.height - 1.dp.toPx()

                    // Subtle dashed mid-reference line
                    drawLine(
                        color = baselineColor.copy(alpha = 0.55f),
                        start = Offset(padHorizontal, padTop + usableHeight * 0.48f),
                        end = Offset(size.width - padHorizontal, padTop + usableHeight * 0.48f),
                        strokeWidth = 0.8.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f)),
                    )

                    // Muted bottom axis hairline
                    drawLine(
                        color = baselineColor.copy(alpha = 0.7f),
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

                    // Soft vertical area gradient under the curve
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                sparkColor.copy(alpha = if (isDark) 0.34f else 0.24f),
                                sparkColor.copy(alpha = if (isDark) 0.10f else 0.06f),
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
                            width = 2.4.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )

                    // Subtle vertical guide line for current day
                    val last = coords.last()
                    drawLine(
                        color = sparkColor.copy(alpha = 0.35f),
                        start = Offset(last.x, last.y + 4.dp.toPx()),
                        end = Offset(last.x, axisY),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f)),
                    )

                    // Current-day dot marker with soft halo
                    drawCircle(
                        color = sparkColor.copy(alpha = 0.22f),
                        radius = 7.dp.toPx(),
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

                Spacer(Modifier.height(4.dp))

                // Muted X-axis time markers
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val timeLabels = listOf("01/11", "09/11", "18/11", "27/11")
                    timeLabels.forEachIndexed { idx, label ->
                        val isToday = idx == timeLabels.lastIndex
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isToday) {
                                sparkColor.copy(alpha = 0.90f)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                            },
                        )
                    }
                }
            }

            // Bottom Row: Budget Progress Track + Percentage
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(ratio)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(sparkColor, tealColor)
                                )
                            ),
                    )
                }
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.Bold,
                    color = sparkColor,
                )
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// 6. QUICK ACTIONS (4-ACTION DOCK) & SERVICE GRID (WITH CUSTOMIZE)
// ═════════════════════════════════════════════════════════════════════════════

@Composable
private fun QuickActions(
    onNavigateToTransfer: () -> Unit,
    onNavigateToMyQr: () -> Unit,
    onNavigateToDeposit: () -> Unit,
    onNavigateToHistory: () -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = bankingCardBorder(isDark),
        modifier = Modifier
            .fillMaxWidth()
            .bankingCardShadow(RoundedCornerShape(20.dp), isDark),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            PrimaryDockItem(
                icon = Icons.Rounded.SwapHoriz,
                label = "Chuyển tiền",
                accent = MEDesignTokens.Brand600,
                isHero = true,
                onClick = onNavigateToTransfer,
                modifier = Modifier.weight(1f),
            )
            PrimaryDockItem(
                icon = Icons.Rounded.QrCode2,
                label = "QR của tôi",
                accent = Color(0xFF1E40AF),
                isHero = false,
                onClick = onNavigateToMyQr,
                modifier = Modifier.weight(1f),
            )
            PrimaryDockItem(
                icon = Icons.Rounded.SouthWest,
                label = "Nạp tiền",
                accent = Color(0xFF0F766E),
                isHero = false,
                onClick = onNavigateToDeposit,
                modifier = Modifier.weight(1f),
            )
            PrimaryDockItem(
                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                label = "Sao kê",
                accent = Color(0xFFB45309),
                isHero = false,
                onClick = onNavigateToHistory,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PrimaryDockItem(
    icon: ImageVector,
    label: String,
    accent: Color,
    isHero: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(MEDesignTokens.DurationFast),
        label = "dockScale",
    )
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    Column(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(14.dp))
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
                .size(50.dp)
                .then(
                    if (isHero) {
                        Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(MEDesignTokens.Brand600)
                    } else {
                        Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.72f else 0.55f)
                            )
                            .border(
                                width = 0.8.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(16.dp),
                            )
                    }
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isHero) Color.White else adaptiveHomeIconTint(accent, isDark),
                modifier = Modifier.size(23.dp),
            )
        }
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = if (isHero) FontWeight.Bold else FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            lineHeight = 14.sp,
            textAlign = TextAlign.Center,
        )
    }
}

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
) {
    var services by remember { mutableStateOf(HomeSampleData.defaultServices) }
    var showCustomizeDialog by remember { mutableStateOf(false) }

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
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Tiện ích tài chính",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Surface(
                onClick = { showCustomizeDialog = true },
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Tùy chỉnh",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = bankingCardBorder(isDark),
            modifier = Modifier
                .fillMaxWidth()
                .bankingCardShadow(RoundedCornerShape(20.dp), isDark),
        ) {
            Column(
                modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                services.chunked(4).forEach { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        rowItems.forEach { item ->
                            CompactGridAction(
                                icon = item.icon,
                                label = item.label,
                                badge = item.badge,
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

    if (showCustomizeDialog) {
        AlertDialog(
            onDismissRequest = { showCustomizeDialog = false },
            title = { Text("Sắp xếp tiện ích", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Chạm vào tiện ích để đưa lên vị trí đầu tiên:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    services.take(6).forEach { item ->
                        Surface(
                            onClick = {
                                services = listOf(item) + services.filter { it.id != item.id }
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(item.icon, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text(item.label, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                                Text("Đưa lên đầu", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showCustomizeDialog = false }) { Text("Xong") }
            },
        )
    }
}

@Composable
private fun CompactGridAction(
    icon: ImageVector,
    label: String,
    badge: String?,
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
    val resolvedTint = adaptiveHomeIconTint(accentColor, isDark)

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
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(resolvedTint.copy(alpha = if (isDark) 0.14f else 0.10f))
                    .border(
                        width = 0.8.dp,
                        color = resolvedTint.copy(alpha = if (isDark) 0.30f else 0.22f),
                        shape = RoundedCornerShape(15.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = resolvedTint,
                    modifier = Modifier.size(22.dp),
                )
            }
            if (badge != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (badge == "Hot") MEDesignTokens.Error else MEDesignTokens.Success,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 8.dp, y = (-4).dp),
                ) {
                    Text(
                        text = badge,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
            }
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
                        if (isDark) Color(0xFF34D399) else MEDesignTokens.Success
                    } else {
                        if (isDark) Color(0xFFE2E8F0) else Color(0xFF1E293B)
                    }
                    val signPrefix = if (tx.isIncome) "+" else "-"
                    val iconTint = when {
                        tx.isIncome -> if (isDark) Color(0xFF2DD4BF) else Color(0xFF0F766E)
                        tx.category.contains("hóa đơn", ignoreCase = true) ->
                            if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
                        tx.category.contains("Chuyển", ignoreCase = true) ->
                            if (isDark) Color(0xFF60A5FA) else Color(0xFF1E40AF)
                        else -> if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155)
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
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.68f else 0.52f)
                                )
                                .border(
                                    width = 0.8.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(13.dp),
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
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${tx.category} · ${tx.dateTime}",
                                fontSize = 11.sp,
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
    val sapphire = Color(0xFF1E40AF)
    val teal = Color(0xFF0F766E)
    val gold = Color(0xFFB45309)
    val slate = Color(0xFF334155)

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
            item { LifestyleCarouselCard(Icons.Rounded.Diamond, "Đầu tư VIP", "Quỹ & Trái phiếu 14.5%", gold, onNavigateToWealth) }
            item { LifestyleCarouselCard(Icons.Rounded.Security, "Bảo mật VIP", "Panic Freeze & Điểm 100%", teal, onNavigateToSecurityCenter) }
            item { LifestyleCarouselCard(Icons.Rounded.SmartToy, "Trợ lý AI", "Hỏi đáp thông minh", sapphire, onNavigateToChatbot) }
            item { LifestyleCarouselCard(Icons.Rounded.FlightTakeoff, "Vé máy bay", "Vietnam Airlines, VJ", slate, onNavigateToFlights) }
            item { LifestyleCarouselCard(Icons.Rounded.Hotel, "Khách sạn", "Resort 5 sao", gold, onNavigateToHotels) }
            item { LifestyleCarouselCard(Icons.Rounded.Movie, "Vé xem phim", "CGV, Galaxy, BHD", slate, onNavigateToCinema) }
            item { LifestyleCarouselCard(Icons.Rounded.ShoppingBag, "ME-Shop", "Công nghệ Apple", sapphire, onNavigateToShop) }
            item { LifestyleCarouselCard(Icons.Rounded.Settings, "Hồ sơ & PIN", "Bảo mật & Hạn mức", teal, onNavigateToProfile) }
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
    val iconTint = if (isDark) {
        if (accentColor == Color(0xFF334155)) Color(0xFFCBD5E1) else accentColor.copy(alpha = 0.92f)
    } else {
        accentColor
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = bankingCardBorder(isDark),
        modifier = Modifier
            .width(152.dp)
            .bankingCardShadow(RoundedCornerShape(18.dp), isDark),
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
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.68f else 0.52f)
                        )
                        .border(
                            width = 0.8.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(12.dp),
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

    val (iconVector, iconTint) = when {
        isSavings -> Icons.Rounded.Savings to MEDesignTokens.Warning
        isMortgage -> Icons.Rounded.Home to MEDesignTokens.Error
        else -> Icons.Rounded.AccountBalanceWallet to MaterialTheme.colorScheme.primary
    }

    val typeLabel = when {
        isSavings -> "Tiết kiệm tích lũy"
        isMortgage -> "Vay thế chấp"
        else -> "Tài khoản thanh toán"
    }

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .bankingCardShadow(RoundedCornerShape(16.dp), isDark),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.14f)),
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
                text = if (isBlurred) "•••••• ₫" else CurrencyFormatter.formatVnd(account.balance),
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = if (isMortgage) MaterialTheme.colorScheme.error else MEDesignTokens.Success,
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
            BottomNavItem(Icons.Rounded.Home, "Trang chủ", selectedTab == 0) {
                selectedTab = 0
                onHome()
            }
            BottomNavItem(Icons.Rounded.CreditCard, "Thẻ", selectedTab == 1) {
                selectedTab = 1
                onCards()
            }

            // Center QR Button — clean matte squircle, no heavy gradient or fake shadow
            Surface(
                onClick = onQr,
                shape = RoundedCornerShape(15.dp),
                color = MEDesignTokens.Brand600,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .size(46.dp)
                    .semantics { contentDescription = "Quét hoặc mở mã QR" },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = "QR",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            BottomNavItem(Icons.Rounded.CardGiftcard, "Ưu đãi", selectedTab == 3) {
                selectedTab = 3
                onRewards()
            }
            BottomNavItem(Icons.Rounded.Person, "Tài khoản", selectedTab == 4) {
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
    val color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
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
            modifier = Modifier.size(21.dp),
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

@Composable
private fun AIFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val animatorsEnabled = remember { Build.VERSION.SDK_INT < Build.VERSION_CODES.O || ValueAnimator.areAnimatorsEnabled() }
    val infiniteTransition = rememberInfiniteTransition(label = "aiBreath")
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (animatorsEnabled) 1.06f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breathScale",
    )

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MEDesignTokens.Brand900,
        border = BorderStroke(1.dp, MEDesignTokens.Gold300.copy(alpha = 0.45f)),
        shadowElevation = 4.dp,
        modifier = modifier
            .scale(breathScale)
            .size(48.dp)
            .semantics { contentDescription = "Mở trợ lý tài chính AI" },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = "Trợ lý AI",
                tint = MEDesignTokens.Gold300,
                modifier = Modifier.size(21.dp),
            )
        }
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
        ambientColor = Color(0xFF0F172A).copy(alpha = 0.05f),
        spotColor = Color(0xFF0F172A).copy(alpha = 0.07f),
    )
}

@Composable
private fun bankingCardBorder(isDark: Boolean): BorderStroke = BorderStroke(
    width = if (isDark) 0.8.dp else 0.6.dp,
    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 1f else 0.65f),
)

private fun adaptiveHomeIconTint(accent: Color, isDark: Boolean): Color {
    if (!isDark) return accent
    return when (accent) {
        Color(0xFF2563EB), Color(0xFF1E40AF), Color(0xFF3D56FB) -> Color(0xFF60A5FA)
        Color(0xFF059669), Color(0xFF0F766E) -> Color(0xFF34D399)
        Color(0xFFD97706), Color(0xFFB45309) -> Color(0xFFFBBF24)
        Color(0xFF7C3AED), Color(0xFF5E5CE6) -> Color(0xFFA78BFA)
        Color(0xFF334155) -> Color(0xFFE2E8F0)
        else -> accent
    }
}
