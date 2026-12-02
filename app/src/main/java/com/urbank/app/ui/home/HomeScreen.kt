package com.urbank.app.ui.home

import android.animation.ValueAnimator
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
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
import com.urbank.app.UrBankApplication
import com.urbank.app.R
import com.urbank.app.data.model.Account
import com.urbank.app.domain.util.CurrencyFormatter
import com.urbank.app.domain.util.VietQrPayload
import com.urbank.app.ui.common.QrScannerDialog
import com.urbank.app.ui.profile.AvatarManager
import com.urbank.app.ui.theme.CosmicBorderSubtle
import com.urbank.app.ui.theme.CosmicCardSolid
import com.urbank.app.ui.theme.CosmicCardSurface
import com.urbank.app.ui.theme.CosmicControlBg
import com.urbank.app.ui.theme.HairlineBorder
import com.urbank.app.ui.theme.IceMist
import com.urbank.app.ui.theme.MEDesignTokens
import com.urbank.app.ui.theme.UrBankTheme
import com.urbank.app.ui.theme.NebulaSapphire
import com.urbank.app.ui.theme.PlatinumIce
import com.urbank.app.ui.theme.SapphireGlow
import com.urbank.app.ui.theme.StellarAmber
import com.urbank.app.ui.theme.StellarCyan
import com.urbank.app.ui.theme.TextSecondaryDark
import com.urbank.app.ui.theme.ThemeManager
import com.urbank.app.ui.theme.ThemeMode
import java.util.Calendar
import java.util.Locale

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as? UrBankApplication)?.container?.viewModelFactory,
    ),
    onNavigateToBranchLocator: () -> Unit = {},
    onNavigateToTransfer: () -> Unit = {},
    onNavigateToTransferWithQr: (accountNumber: String, amount: Long?, note: String?, bankBin: String?, merchantName: String?, isMerchantPayment: Boolean) -> Unit = { _, _, _, _, _, _ -> },
    onNavigateToDeposit: () -> Unit = {},
    onNavigateToWithdraw: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    onNavigateToDepositWithAccount: (Long) -> Unit = { onNavigateToDeposit() },
    onNavigateToWithdrawWithAccount: (Long) -> Unit = { onNavigateToWithdraw() },
    onNavigateToHistoryWithAccount: (Long) -> Unit = { onNavigateToHistory() },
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
        onTogglePrivacyMode = viewModel::togglePrivacyMode,
        onNavigateToBranchLocator = onNavigateToBranchLocator,
        onNavigateToTransfer = onNavigateToTransfer,
        onNavigateToTransferWithQr = onNavigateToTransferWithQr,
        onNavigateToDeposit = onNavigateToDeposit,
        onNavigateToWithdraw = onNavigateToWithdraw,
        onNavigateToHistory = onNavigateToHistory,
        onNavigateToDepositWithAccount = onNavigateToDepositWithAccount,
        onNavigateToWithdrawWithAccount = onNavigateToWithdrawWithAccount,
        onNavigateToHistoryWithAccount = onNavigateToHistoryWithAccount,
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
        onSubmitEkycAccountRequest = viewModel::submitEkycAccountRequest,
        onClearAccountOpenMessage = viewModel::clearAccountOpenMessage,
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
    onTogglePrivacyMode: (() -> Unit)? = null,
    onNavigateToBranchLocator: () -> Unit = {},
    onNavigateToTransfer: () -> Unit = {},
    onNavigateToTransferWithQr: (accountNumber: String, amount: Long?, note: String?, bankBin: String?, merchantName: String?, isMerchantPayment: Boolean) -> Unit = { _, _, _, _, _, _ -> },
    onNavigateToDeposit: () -> Unit = {},
    onNavigateToWithdraw: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    onNavigateToDepositWithAccount: (Long) -> Unit = { onNavigateToDeposit() },
    onNavigateToWithdrawWithAccount: (Long) -> Unit = { onNavigateToWithdraw() },
    onNavigateToHistoryWithAccount: (Long) -> Unit = { onNavigateToHistory() },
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
    onSubmitEkycAccountRequest: (com.urbank.app.domain.model.AccountType, Long, Boolean, String, Long?, Int, String) -> Unit = { _, _, _, _, _, _, _ -> },
    onClearAccountOpenMessage: () -> Unit = {},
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

    // Privacy mask when app enters background or user toggles Privacy Mode
    var isAppInBackground by remember { mutableStateOf(false) }
    var previewPrivacyHidden by remember { mutableStateOf(false) }
    val effectivePrivacyHidden = if (onTogglePrivacyMode != null) {
        uiState.isPrivacyModeEnabled
    } else {
        previewPrivacyHidden
    }
    val togglePrivacyAction: () -> Unit = onTogglePrivacyMode ?: {
        previewPrivacyHidden = !previewPrivacyHidden
    }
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
    var selectedRecentTx by remember { mutableStateOf<com.urbank.app.data.local.entity.TransactionEntity?>(null) }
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
                        hasUnreadNotifications = uiState.unreadNotificationCount > 0,
                        userFullName = uiState.userFullName,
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
                        hasUnreadNotifications = uiState.unreadNotificationCount > 0,
                        userFullName = uiState.userFullName,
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
            val pullRefreshState = rememberPullToRefreshState()
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                state = pullRefreshState,
                onRefresh = {
                    isRefreshing = true
                    onRetry()
                },
                indicator = {
                    PullToRefreshDefaults.Indicator(
                        state = pullRefreshState,
                        isRefreshing = isRefreshing,
                        containerColor = if (isDark) CosmicControlBg else Color.White,
                        color = if (isDark) StellarCyan else Color(0xFF1E3A8A),
                        modifier = Modifier.align(Alignment.TopCenter),
                    )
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
                        isBlurredForPrivacy = isAppInBackground || effectivePrivacyHidden,
                        onTogglePrivacyMode = togglePrivacyAction,
                        onNavigateToBranchLocator = onNavigateToBranchLocator,
                        onNavigateToTransfer = onNavigateToTransfer,
                        onNavigateToDeposit = onNavigateToDeposit,
                        onNavigateToWithdraw = onNavigateToWithdraw,
                        onNavigateToHistory = onNavigateToHistory,
                        onNavigateToDepositWithAccount = onNavigateToDepositWithAccount,
                        onNavigateToWithdrawWithAccount = onNavigateToWithdrawWithAccount,
                        onNavigateToHistoryWithAccount = onNavigateToHistoryWithAccount,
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
                        onSubmitEkycAccountRequest = onSubmitEkycAccountRequest,
                        onClearAccountOpenMessage = onClearAccountOpenMessage,
                        onRecentTransactionClick = { index ->
                            selectedRecentTx = uiState.recentTransactions.getOrNull(index)
                                ?: HomeSampleData.recentTransactions.getOrNull(index)?.let { sample ->
                                    val primaryAcc = uiState.accounts.firstOrNull()
                                    com.urbank.app.data.local.entity.TransactionEntity(
                                        id = index.toLong() + 1L,
                                        fromAccountId = if (sample.isIncome) null else primaryAcc?.id?.toLongOrNull(),
                                        toAccountId = if (sample.isIncome) primaryAcc?.id?.toLongOrNull() else null,
                                        toAccountNo = if (sample.isIncome) primaryAcc?.iban else null,
                                        amount = sample.amount,
                                        type = if (sample.isIncome) {
                                            com.urbank.app.domain.model.TransactionType.DEPOSIT
                                        } else {
                                            com.urbank.app.domain.model.TransactionType.INTERBANK_TRANSFER
                                        },
                                        status = com.urbank.app.domain.model.TransactionStatus.SUCCESS,
                                        note = sample.title,
                                        timestamp = System.currentTimeMillis() - (index + 1) * 3_600_000L,
                                    )
                                }
                        },
                        isCustomer = isCustomer,
                    )
                }
            }
        }
    }
    }

    selectedRecentTx?.let { tx ->
        val ownedIds = uiState.accounts.mapNotNull { it.id.toLongOrNull() }.toSet()
        val isIncome = when (tx.type) {
            com.urbank.app.domain.model.TransactionType.DEPOSIT -> true
            com.urbank.app.domain.model.TransactionType.INTERNAL_TRANSFER ->
                tx.toAccountId != null && tx.toAccountId in ownedIds && tx.fromAccountId !in ownedIds
            else -> false
        }
        val primaryAccountNo = uiState.accounts.firstOrNull()?.iban ?: "190368889999"
        val sourceAccount = uiState.accounts.firstOrNull { it.id.toLongOrNull() == tx.fromAccountId }
        com.urbank.app.ui.common.TransactionDetailBottomSheet(
            transaction = tx,
            fromLabel = if (isIncome) {
                "Đối tác chuyển đến"
            } else {
                uiState.userFullName.ifBlank { "Phạm Minh Quân" }
            },
            fromAccountNumber = sourceAccount?.iban ?: if (isIncome) "Napas 24/7" else primaryAccountNo,
            toLabel = if (isIncome) {
                uiState.userFullName.ifBlank { "Phạm Minh Quân" }
            } else {
                tx.note?.takeIf { it.isNotBlank() } ?: "Người thụ hưởng"
            },
            toAccountNumber = tx.toAccountNo ?: if (isIncome) primaryAccountNo else "Napas 24/7",
            isIncome = isIncome,
            onDismiss = { selectedRecentTx = null },
            onRetransfer = if (isCustomer) {
                { targetAccount, amount, note ->
                    selectedRecentTx = null
                    onNavigateToTransferWithQr(
                        targetAccount,
                        amount.takeIf { it > 0L },
                        note,
                        null,
                        null,
                        false,
                    )
                }
            } else null,
        )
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
                            text = "Trợ lý tài chính Ur AI",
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
                Triple("Chuyển tiền 24/7", UrBankIcons.Transfer, onNavigateToTransfer),
                Triple("Tiết kiệm trực tuyến 6.8%", UrBankIcons.Savings, onNavigateToSavings),
                Triple("Thanh toán hóa đơn điện nước", UrBankIcons.Zap, onNavigateToBills),
                Triple("Quản lý thẻ & Khóa thẻ", UrBankIcons.CreditCard, onNavigateToCards),
                Triple("Thống kê chi tiêu", UrBankIcons.Analytics, onNavigateToAnalytics),
                Triple("Nạp tiền vào tài khoản", UrBankIcons.Deposit, onNavigateToDeposit),
                Triple("Rút tiền ATM bằng mã QR", UrBankIcons.Banknote, onNavigateToWithdraw),
                Triple("Ur-Rewards & Ưu đãi", UrBankIcons.Gift, onNavigateToRewards),
                Triple("Tỷ giá ngoại tệ & Giá vàng", UrBankIcons.CurrencyExchange, onNavigateToFxRates),
                Triple("Chi nhánh & ATM gần nhất", UrBankIcons.MapPin, onNavigateToBranchLocator),
                Triple("Trợ lý tài chính Ur AI", UrBankIcons.Sparkles, onNavigateToChatbot),
                Triple("Cài đặt & Giao diện Sáng/Tối", UrBankIcons.Sliders, onNavigateToProfile),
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
                            imageVector = UrBankIcons.Search,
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
                        parsed.isMerchantPayment,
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
    userFullName: String = com.urbank.app.domain.model.UserState.DEFAULT_HOLDER_NAME,
) {
    val resolvedName = userFullName.trim()
        .ifBlank { com.urbank.app.domain.model.UserState.DEFAULT_HOLDER_NAME }
    val avatarLetter = resolvedName.split(" ").lastOrNull()?.take(1)?.uppercase() ?: "Q"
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
                            text = avatarLetter,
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
                    text = resolvedName,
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
    onTogglePrivacyMode: () -> Unit,
    onNavigateToBranchLocator: () -> Unit,
    onNavigateToTransfer: () -> Unit,
    onNavigateToDeposit: () -> Unit,
    onNavigateToWithdraw: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToDepositWithAccount: (Long) -> Unit,
    onNavigateToWithdrawWithAccount: (Long) -> Unit,
    onNavigateToHistoryWithAccount: (Long) -> Unit,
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
    onSubmitEkycAccountRequest: (com.urbank.app.domain.model.AccountType, Long, Boolean, String, Long?, Int, String) -> Unit = { _, _, _, _, _, _, _ -> },
    onClearAccountOpenMessage: () -> Unit = {},
    onRecentTransactionClick: (Int) -> Unit = {},
    isCustomer: Boolean,
    modifier: Modifier = Modifier,
) {
    var showOpenAccountEkycDialog by remember { mutableStateOf(false) }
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
                            .height(130.dp)
                            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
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
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BalanceCardPager(
                            uiState = uiState,
                            isBlurredForPrivacy = isBlurredForPrivacy,
                            onTogglePrivacyMode = onTogglePrivacyMode,
                            onNavigateToTransfer = onNavigateToTransfer,
                            onNavigateToDeposit = onNavigateToDeposit,
                            onNavigateToWithdraw = onNavigateToWithdraw,
                            onNavigateToBills = onNavigateToBills,
                            onNavigateToMyQr = onNavigateToMyQr,
                            onNavigateToHistory = onNavigateToHistory,
                            onNavigateToDepositWithAccount = onNavigateToDepositWithAccount,
                            onNavigateToWithdrawWithAccount = onNavigateToWithdrawWithAccount,
                            onNavigateToHistoryWithAccount = onNavigateToHistoryWithAccount,
                            onNavigateToAccountDetail = onNavigateToAccountDetail,
                            onNavigateToSavings = onNavigateToSavings,
                        )
                        if (isCustomer) {
                            val isDarkCard = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                            Surface(
                                onClick = { showOpenAccountEkycDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isDarkCard) CosmicControlBg.copy(alpha = 0.72f) else Color(0xFFEFF6FF),
                                border = BorderStroke(
                                    0.8.dp,
                                    if (isDarkCard) SapphireGlow.copy(alpha = 0.25f) else Color(0xFFBFDBFE),
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Mở tài khoản mới + Xác thực khuôn mặt eKYC",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isDarkCard) IceMist else Color(0xFF1E3A8A),
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = if (isDarkCard) StellarCyan else Color(0xFF1E3A8A),
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            uiState.pendingApprovalAccounts.forEach { pending ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isDarkCard) Color(0xFF78350F).copy(alpha = 0.35f) else Color(0xFFFFFBEB),
                                    border = BorderStroke(0.8.dp, Color(0xFFF59E0B).copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "${pending.accountType.name} • ${pending.accountNumber}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isDarkCard) Color.White else Color(0xFF78350F),
                                        )
                                        Text(
                                            text = "Chờ duyệt eKYC",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFD97706),
                                        )
                                    }
                                }
                            }
                        }
                    }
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
                    val hasSeededData = uiState.recentTransactions.isNotEmpty()
                    val displaySpent = if (hasSeededData) {
                        uiState.monthlyExpenseVnd
                    } else {
                        HomeSampleData.monthlySpentAmount
                    }
                    val displayIncome = if (hasSeededData) {
                        uiState.monthlyIncomeVnd
                    } else {
                        28_500_000L
                    }
                    MonthlySpendingMiniCard(
                        spent = displaySpent,
                        income = displayIncome,
                        budget = uiState.monthlyBudgetVnd,
                        isBlurred = isBlurredForPrivacy,
                        onClick = onNavigateToAnalytics,
                        onNavigateToSplitBill = onNavigateToSplitBill,
                        onNavigateToSavings = onNavigateToSavings,
                        onNavigateToScheduledTransfer = onNavigateToScheduledTransfer,
                    )
                }
            }
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    RecentTransactionsSection(
                        displayTransactions = uiState.recentTransactions.toRecentSamples(
                            ownedAccountIds = uiState.accounts.mapNotNull { it.id.toLongOrNull() }.toSet(),
                        ),
                        onViewAll = onNavigateToHistory,
                        onTransactionClick = onRecentTransactionClick,
                    )
                }
            }
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    MeAiSlimBanner(onClick = onNavigateToChatbot)
                }
            }
            item {
                PromoCarousel(
                    onNavigateToRewards = onNavigateToRewards,
                    onNavigateToSavings = onNavigateToSavings,
                    onNavigateToFxRates = onNavigateToFxRates,
                )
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.home_accounts_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Surface(
                    onClick = onTogglePrivacyMode,
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = if (isBlurredForPrivacy) UrBankIcons.EyeOff else UrBankIcons.Eye,
                            contentDescription = if (isBlurredForPrivacy) "Hiện số dư" else "Ẩn số dư",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = if (isBlurredForPrivacy) "Đang che số dư" else "Ẩn số dư",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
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

    if (showOpenAccountEkycDialog) {
        OpenAccountEkycDialog(
            existingAccounts = uiState.accounts,
            onDismiss = { showOpenAccountEkycDialog = false },
            onSubmit = { type, amount, verified, accountNum, sourceId, termMonths, payoutMethod ->
                showOpenAccountEkycDialog = false
                onSubmitEkycAccountRequest(type, amount, verified, accountNum, sourceId, termMonths, payoutMethod)
            },
        )
    }

    uiState.accountOpenMessage?.let { msg ->
        val isDarkMsg = MaterialTheme.colorScheme.surface.luminance() < 0.5f
        AlertDialog(
            onDismissRequest = onClearAccountOpenMessage,
            containerColor = if (isDarkMsg) CosmicCardSolid else Color.White,
            titleContentColor = if (isDarkMsg) Color.White else Color(0xFF0F172A),
            textContentColor = if (isDarkMsg) Color(0xFFCBD5E1) else Color(0xFF475569),
            shape = RoundedCornerShape(22.dp),
            icon = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isDarkMsg) Color(0xFF064E3B).copy(alpha = 0.5f) else Color(0xFFECFDF5)),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(26.dp),
                    )
                }
            },
            title = { Text("Đã gửi hồ sơ eKYC", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = { Text(msg, fontSize = 13.sp, lineHeight = 19.sp) },
            confirmButton = {
                Button(
                    onClick = onClearAccountOpenMessage,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDarkMsg) NebulaSapphire else Color(0xFF1E3A8A),
                        contentColor = Color.White,
                    ),
                ) {
                    Text("Đã hiểu", fontWeight = FontWeight.SemiBold)
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OpenAccountEkycDialog(
    existingAccounts: List<com.urbank.app.data.model.Account> = emptyList(),
    onDismiss: () -> Unit,
    onSubmit: (
        accountType: com.urbank.app.domain.model.AccountType,
        initialAmount: Long,
        faceVerified: Boolean,
        chosenAccountNumber: String,
        sourceCheckingAccountId: Long?,
        termMonths: Int,
        payoutMethod: String,
    ) -> Unit,
) {
    val context = LocalContext.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    var selectedType by remember { mutableStateOf(com.urbank.app.domain.model.AccountType.CHECKING) }

    fun prefixFor(type: com.urbank.app.domain.model.AccountType): String = when (type) {
        com.urbank.app.domain.model.AccountType.CHECKING -> "1001"
        com.urbank.app.domain.model.AccountType.SAVING -> "2001"
        com.urbank.app.domain.model.AccountType.MORTGAGE -> "3001"
    }

    fun generateCandidates(type: com.urbank.app.domain.model.AccountType): List<String> {
        val p = prefixFor(type)
        val set = linkedSetOf<String>()
        while (set.size < 6) {
            set += "$p${(10000000..99999999).random()}"
        }
        return set.toList()
    }

    var suggestedNumbers by remember { mutableStateOf(generateCandidates(selectedType)) }
    var chosenAccountNumber by remember { mutableStateOf(suggestedNumbers.first()) }
    var accountNumberError by remember { mutableStateOf<String?>(null) }

    val checkingAccounts = remember(existingAccounts) {
        existingAccounts.filter { it.iban.startsWith("1") }
    }
    var selectedSourceCheckingId by remember(checkingAccounts) {
        mutableStateOf(checkingAccounts.firstOrNull()?.id?.toLongOrNull())
    }
    var sourceDropdownExpanded by remember { mutableStateOf(false) }

    var savingAmountInput by remember { mutableStateOf("1000000") }
    var selectedSavingTermMonths by remember { mutableIntStateOf(6) }
    var selectedPayoutMethod by remember { mutableStateOf("Cuối kỳ") }

    var collateralValueInput by remember { mutableStateOf("2000000000") }
    var selectedLtvPercent by remember { mutableIntStateOf(75) }
    var mortgageAmountInput by remember { mutableStateOf("1500000000") }
    var selectedMortgageTermMonths by remember { mutableIntStateOf(120) }

    var faceVerified by remember { mutableStateOf(false) }
    var showLivenessSheet by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        if (bitmap != null) {
            AvatarManager.saveEkycPhotoBitmap(context, 1L, bitmap)
            faceVerified = true
        }
    }

    val sheetBg = if (isDark) CosmicCardSolid else Color.White
    val cardBg = if (isDark) CosmicControlBg else Color(0xFFF8FAFC)
    val primaryInk = if (isDark) Color.White else Color(0xFF0F172A)
    val secondaryInk = if (isDark) TextSecondaryDark else Color(0xFF64748B)
    val accentColor = if (isDark) StellarCyan else Color(0xFF1E3A8A)
    val borderSubtle = if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)
    val emerald = if (isDark) Color(0xFF34D399) else Color(0xFF059669)

    val appContainer = (context.applicationContext as? com.urbank.app.UrBankApplication)?.container
    val dynamicSavingRate = remember(context, appContainer) {
        val prefRate = context.getSharedPreferences("urbank_bank_config", android.content.Context.MODE_PRIVATE)
            .getString("global_saving_rate", null)?.toDoubleOrNull()
        prefRate ?: appContainer?.coreBankingOperations?.globalSavingInterestRate ?: 5.5
    }
    val accountTypes = remember(dynamicSavingRate) {
        listOf(
            Triple(com.urbank.app.domain.model.AccountType.CHECKING, "Thanh toán", "Số dư 0đ"),
            Triple(com.urbank.app.domain.model.AccountType.SAVING, "Tiết kiệm", "Lãi ${dynamicSavingRate}%"),
            Triple(com.urbank.app.domain.model.AccountType.MORTGAGE, "Thế chấp", "Dư nợ vay"),
        )
    }

    val currentPrefix = prefixFor(selectedType)
    val isValidUrBankAccount = chosenAccountNumber.length == 12 &&
        chosenAccountNumber.all { it.isDigit() } &&
        chosenAccountNumber.startsWith(currentPrefix)

    val parsedSavingAmount = savingAmountInput.toLongOrNull() ?: 0L
    val selectedCheckingAcc = checkingAccounts.firstOrNull { it.id.toLongOrNull() == selectedSourceCheckingId }
    val collateralValue = collateralValueInput.toLongOrNull() ?: 0L
    val maxAllowedLoan = (collateralValue * 85L) / 100L
    val parsedMortgageAmount = mortgageAmountInput.toLongOrNull() ?: 0L

    val savingValid = selectedCheckingAcc != null &&
        parsedSavingAmount >= 100_000L &&
        parsedSavingAmount <= selectedCheckingAcc.balance
    val mortgageValid = collateralValue >= 20_000_000L &&
        parsedMortgageAmount in 10_000_000L..maxAllowedLoan.coerceAtLeast(10_000_000L)

    val canSubmit = faceVerified && isValidUrBankAccount && when (selectedType) {
        com.urbank.app.domain.model.AccountType.CHECKING -> true
        com.urbank.app.domain.model.AccountType.SAVING -> savingValid
        com.urbank.app.domain.model.AccountType.MORTGAGE -> mortgageValid
    }

    val fieldColors = if (isDark) {
        com.urbank.app.ui.theme.cosmicOutlinedTextFieldColors()
    } else {
        OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color(0xFFF8FAFC),
            unfocusedContainerColor = Color(0xFFF8FAFC),
            focusedBorderColor = Color(0xFF1E3A8A),
            unfocusedBorderColor = Color(0xFFE2E8F0),
            focusedTextColor = Color(0xFF0F172A),
            unfocusedTextColor = Color(0xFF0F172A),
        )
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBg,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isDark) CosmicControlBg else Color(0xFFEFF6FF),
                border = BorderStroke(0.9.dp, accentColor.copy(alpha = 0.38f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "XÁC THỰC GƯƠNG MẶT • URBANK",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp,
                        color = accentColor,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Mở tài khoản trực tuyến",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryInk,
                )
                Text(
                    text = "Chọn loại tài khoản, chọn số tài khoản UrBank mong muốn và xác thực khuôn mặt để Officer phê duyệt.",
                    fontSize = 12.5.sp,
                    color = secondaryInk,
                    lineHeight = 18.sp,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "LOẠI TÀI KHOẢN",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = secondaryInk,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    accountTypes.forEach { (type, title, sub) ->
                        val active = selectedType == type
                        Surface(
                            onClick = {
                                selectedType = type
                                val fresh = generateCandidates(type)
                                suggestedNumbers = fresh
                                chosenAccountNumber = fresh.first()
                                accountNumberError = null
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                active && isDark -> SapphireGlow.copy(alpha = 0.24f)
                                active -> Color(0xFFEFF6FF)
                                else -> cardBg
                            },
                            border = BorderStroke(
                                width = if (active) 1.4.dp else 0.8.dp,
                                color = if (active) accentColor else borderSubtle,
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = title,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) accentColor else primaryInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = sub,
                                    fontSize = 10.5.sp,
                                    color = secondaryInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Chọn số tài khoản UrBank",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryInk,
                    )
                    TextButton(
                        onClick = {
                            val fresh = generateCandidates(selectedType)
                            suggestedNumbers = fresh
                            chosenAccountNumber = fresh.first()
                            accountNumberError = null
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = "Tạo dãy số mới",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accentColor,
                        )
                    }
                }

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(suggestedNumbers) { num ->
                        val isPicked = chosenAccountNumber == num
                        Surface(
                            onClick = {
                                chosenAccountNumber = num
                                accountNumberError = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isPicked) accentColor.copy(alpha = 0.16f) else cardBg,
                            border = BorderStroke(
                                width = if (isPicked) 1.4.dp else 0.9.dp,
                                color = if (isPicked) accentColor else borderSubtle,
                            ),
                        ) {
                            Text(
                                text = num,
                                fontSize = 13.sp,
                                fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Medium,
                                color = if (isPicked) accentColor else primaryInk,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = chosenAccountNumber,
                    onValueChange = { raw ->
                        val digits = raw.filter(Char::isDigit).take(12)
                        chosenAccountNumber = digits
                        accountNumberError = if (digits.isNotEmpty() && (digits.length != 12 || !digits.startsWith(currentPrefix))) {
                            "Số tài khoản UrBank phải gồm đúng 12 chữ số bắt đầu bằng $currentPrefix"
                        } else null
                    },
                    label = { Text("Chọn hoặc nhập số tài khoản UrBank (12 số)") },
                    supportingText = {
                        Text(
                            text = accountNumberError ?: "Định dạng UrBank: $currentPrefix + 8 chữ số bất kỳ",
                            color = if (accountNumberError != null) Color(0xFFDC2626) else secondaryInk,
                            fontSize = 11.sp,
                        )
                    },
                    isError = accountNumberError != null,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                    ),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            when (selectedType) {
                com.urbank.app.domain.model.AccountType.CHECKING -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = cardBg,
                        border = BorderStroke(0.9.dp, borderSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Thông tin Tài khoản thanh toán",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryInk,
                            )
                            Text(
                                text = "• Số dư khởi tạo: 0 đồng (không cần nạp tiền ngay)\n• Số dư duy trì tối thiểu: 0 đồng\n• Kích hoạt và sử dụng ngay sau khi xác thực eKYC & Officer duyệt",
                                fontSize = 12.sp,
                                color = secondaryInk,
                                lineHeight = 18.sp,
                            )
                        }
                    }
                }

                com.urbank.app.domain.model.AccountType.SAVING -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "TÀI KHOẢN THANH TOÁN NGUỒN (BẮT BUỘC)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = secondaryInk,
                        )
                        if (checkingAccounts.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFFEF2F2),
                                border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "Bạn chưa có Tài khoản thanh toán hoạt động. Vui lòng mở Tài khoản thanh toán trước khi gửi tiết kiệm online.",
                                    color = Color(0xFF991B1B),
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        } else {
                            ExposedDropdownMenuBox(
                                expanded = sourceDropdownExpanded,
                                onExpandedChange = { sourceDropdownExpanded = !sourceDropdownExpanded },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                OutlinedTextField(
                                    value = selectedCheckingAcc?.let {
                                        "${it.iban} (${CurrencyFormatter.formatVnd(it.balance)})"
                                    } ?: "Chọn tài khoản thanh toán nguồn",
                                    onValueChange = {},
                                    readOnly = true,
                                    singleLine = true,
                                    label = { Text("Trích tiền từ tài khoản thanh toán") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sourceDropdownExpanded) },
                                    colors = fieldColors,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                                )
                                ExposedDropdownMenu(
                                    expanded = sourceDropdownExpanded,
                                    onDismissRequest = { sourceDropdownExpanded = false },
                                ) {
                                    checkingAccounts.forEach { acc ->
                                        DropdownMenuItem(
                                            text = {
                                                Text("${acc.iban} (${CurrencyFormatter.formatVnd(acc.balance)})")
                                            },
                                            onClick = {
                                                selectedSourceCheckingId = acc.id.toLongOrNull()
                                                sourceDropdownExpanded = false
                                            },
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = savingAmountInput,
                            onValueChange = { savingAmountInput = it.filter(Char::isDigit).take(12) },
                            label = { Text("Số tiền gửi khởi tạo (Tối thiểu 100.000 đ)") },
                            trailingIcon = {
                                Text(
                                    text = "VNĐ",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor,
                                    modifier = Modifier.padding(end = 12.dp),
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                            ),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                100_000L to "+100K",
                                1_000_000L to "+1 triệu",
                                5_000_000L to "+5 triệu",
                            ).forEach { (delta, label) ->
                                Surface(
                                    onClick = {
                                        val cur = savingAmountInput.toLongOrNull() ?: 0L
                                        savingAmountInput = (cur + delta).toString()
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = cardBg,
                                    border = BorderStroke(0.8.dp, borderSubtle),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = accentColor,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 7.dp),
                                    )
                                }
                            }
                        }

                        Text("Kỳ hạn gửi:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = secondaryInk)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(1, 3, 6, 12).forEach { months ->
                                val picked = selectedSavingTermMonths == months
                                Surface(
                                    onClick = { selectedSavingTermMonths = months },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (picked) accentColor.copy(alpha = 0.16f) else cardBg,
                                    border = BorderStroke(1.dp, if (picked) accentColor else borderSubtle),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = "$months tháng",
                                        fontSize = 11.5.sp,
                                        fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium,
                                        color = if (picked) accentColor else primaryInk,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                    )
                                }
                            }
                        }

                        Text("Hình thức nhận lãi:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = secondaryInk)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf("Cuối kỳ", "Đầu kỳ", "Hằng tháng").forEach { method ->
                                val picked = selectedPayoutMethod == method
                                Surface(
                                    onClick = { selectedPayoutMethod = method },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (picked) accentColor.copy(alpha = 0.16f) else cardBg,
                                    border = BorderStroke(1.dp, if (picked) accentColor else borderSubtle),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = method,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium,
                                        color = if (picked) accentColor else primaryInk,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Lưu ý: Rút trước hạn được tính lãi suất không kỳ hạn (0,2%/năm). Số dư được chuyển từ tài khoản thanh toán khi Officer duyệt.",
                            fontSize = 11.sp,
                            color = secondaryInk,
                        )
                    }
                }

                com.urbank.app.domain.model.AccountType.MORTGAGE -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Tài khoản ghi nhận dư nợ gốc (hạn mức tối đa 70%–85% giá trị tài sản bảo đảm).",
                            fontSize = 12.sp,
                            color = secondaryInk,
                        )
                        OutlinedTextField(
                            value = collateralValueInput,
                            onValueChange = { raw ->
                                val digits = raw.filter(Char::isDigit).take(13)
                                collateralValueInput = digits
                                val v = digits.toLongOrNull() ?: 0L
                                mortgageAmountInput = ((v * selectedLtvPercent) / 100L).toString()
                            },
                            label = { Text("Giá trị tài sản bảo đảm (VND)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                            ),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text("Tỷ lệ vay trên tài sản bảo đảm (70% – 85%):", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = secondaryInk)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(70, 75, 80, 85).forEach { pct ->
                                val picked = selectedLtvPercent == pct
                                Surface(
                                    onClick = {
                                        selectedLtvPercent = pct
                                        mortgageAmountInput = ((collateralValue * pct) / 100L).toString()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (picked) accentColor.copy(alpha = 0.16f) else cardBg,
                                    border = BorderStroke(1.dp, if (picked) accentColor else borderSubtle),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = "$pct%",
                                        fontSize = 12.sp,
                                        fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium,
                                        color = if (picked) accentColor else primaryInk,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = mortgageAmountInput,
                            onValueChange = { mortgageAmountInput = it.filter(Char::isDigit).take(13) },
                            label = { Text("Hạn mức vay đề xuất (tối đa ${CurrencyFormatter.formatVnd(maxAllowedLoan)})") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                            ),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text("Kỳ hạn trả nợ dự kiến:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = secondaryInk)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(36, 60, 120, 240).forEach { months ->
                                val picked = selectedMortgageTermMonths == months
                                Surface(
                                    onClick = { selectedMortgageTermMonths = months },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (picked) accentColor.copy(alpha = 0.16f) else cardBg,
                                    border = BorderStroke(1.dp, if (picked) accentColor else borderSubtle),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = "$months th",
                                        fontSize = 11.5.sp,
                                        fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium,
                                        color = if (picked) accentColor else primaryInk,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (faceVerified) {
                    if (isDark) Color(0xFF064E3B).copy(alpha = 0.28f) else Color(0xFFECFDF5)
                } else {
                    cardBg
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (faceVerified) emerald.copy(alpha = 0.65f) else borderSubtle,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (faceVerified) emerald.copy(alpha = 0.16f) else accentColor.copy(alpha = 0.14f),
                                ),
                        ) {
                            Icon(
                                imageVector = if (faceVerified) Icons.Rounded.CheckCircle else Icons.Rounded.Face,
                                contentDescription = null,
                                tint = if (faceVerified) emerald else accentColor,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (faceVerified) "Đã xác thực khuôn mặt eKYC" else "Xác thực khuôn mặt eKYC",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (faceVerified) emerald else primaryInk,
                            )
                            Text(
                                text = if (faceVerified) {
                                    "Dữ liệu gương mặt hợp lệ, sẵn sàng gửi Officer phê duyệt."
                                } else {
                                    "Bắt buộc quét gương mặt trước khi gửi hồ sơ mở tài khoản."
                                },
                                fontSize = 11.5.sp,
                                color = secondaryInk,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { showLivenessSheet = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                            modifier = Modifier.weight(1.45f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Face,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (faceVerified) "Quét lại gương mặt" else "Mở camera",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = accentColor,
                            )
                        }
                        OutlinedButton(
                            onClick = { cameraLauncher.launch(null) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, borderSubtle),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = null,
                                tint = secondaryInk,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Chụp ảnh",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = primaryInk,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, borderSubtle),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Text("Hủy", color = secondaryInk, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = {
                        val submitAmount = when (selectedType) {
                            com.urbank.app.domain.model.AccountType.CHECKING -> 0L
                            com.urbank.app.domain.model.AccountType.SAVING -> parsedSavingAmount
                            com.urbank.app.domain.model.AccountType.MORTGAGE -> parsedMortgageAmount
                        }
                        val submitTerm = when (selectedType) {
                            com.urbank.app.domain.model.AccountType.SAVING -> selectedSavingTermMonths
                            com.urbank.app.domain.model.AccountType.MORTGAGE -> selectedMortgageTermMonths
                            else -> 0
                        }
                        onSubmit(
                            selectedType,
                            submitAmount,
                            faceVerified,
                            chosenAccountNumber,
                            selectedSourceCheckingId,
                            submitTerm,
                            selectedPayoutMethod,
                        )
                    },
                    enabled = canSubmit,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) NebulaSapphire else Color(0xFF1E3A8A),
                        contentColor = Color.White,
                        disabledContainerColor = if (isDark) CosmicControlBg else Color(0xFFE2E8F0),
                        disabledContentColor = secondaryInk,
                    ),
                    modifier = Modifier
                        .weight(1.6f)
                        .height(48.dp),
                ) {
                    Text("Gửi Officer phê duyệt", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                }
            }
        }
    }

    if (showLivenessSheet) {
        com.urbank.app.ui.common.FaceLivenessScannerSheet(
            title = "Quét gương mặt mở tài khoản",
            subtitle = "Mở camera quét gương mặt theo quy định của nhà nước để hoàn tất hồ sơ.",
            onAuthenticated = {
                com.urbank.app.domain.service.SecurityGatekeeper.markEkycVerified()
                faceVerified = true
                showLivenessSheet = false
            },
            onDismiss = { showLivenessSheet = false },
        )
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// 4. BALANCE CARD (MULTI-CARD PAGER + 3D FLIP + GOLD EMV CHIP + COUNT-UP)
// ═════════════════════════════════════════════════════════════════════════════

@Composable
private fun BalanceCardPager(
    uiState: HomeUiState,
    isBlurredForPrivacy: Boolean,
    onTogglePrivacyMode: () -> Unit,
    onNavigateToTransfer: () -> Unit,
    onNavigateToDeposit: () -> Unit,
    onNavigateToWithdraw: () -> Unit,
    onNavigateToBills: () -> Unit,
    onNavigateToMyQr: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToDepositWithAccount: (Long) -> Unit,
    onNavigateToWithdrawWithAccount: (Long) -> Unit,
    onNavigateToHistoryWithAccount: (Long) -> Unit,
    onNavigateToAccountDetail: (Long) -> Unit,
    onNavigateToSavings: () -> Unit,
) {
    val baseCards = HomeSampleData.cards
    val checkingAccount = uiState.accounts.firstOrNull { it.iban.startsWith("1") }
        ?: uiState.accounts.firstOrNull()
    val savingAccount = uiState.accounts.firstOrNull { it.iban.startsWith("2") }
        ?: uiState.accounts.getOrNull(1)
    val mortgageAccount = uiState.accounts.firstOrNull { it.iban.startsWith("3") }
        ?: uiState.accounts.getOrNull(2)

    val cards = baseCards.mapIndexed { idx, sample ->
        when (idx) {
            0 -> if (checkingAccount != null) {
                sample.copy(
                    accountNumber = checkingAccount.iban.chunked(4).joinToString(" "),
                    balanceOverride = checkingAccount.balance,
                )
            } else sample
            1 -> if (savingAccount != null) {
                sample.copy(
                    accountNumber = savingAccount.iban.chunked(4).joinToString(" "),
                    balanceOverride = savingAccount.balance + uiState.savingsExtraVnd,
                )
            } else sample.copy(
                balanceOverride = (sample.balanceOverride ?: 0L) + uiState.savingsExtraVnd,
            )
            2 -> if (mortgageAccount != null) {
                sample.copy(
                    accountNumber = mortgageAccount.iban.chunked(4).joinToString(" "),
                    balanceOverride = if (mortgageAccount.balance > 0L) mortgageAccount.balance else 500_000_000L,
                )
            } else sample
            else -> sample
        }
    }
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
            val actions = when (page) {
                0 -> listOf(
                    HeroQuickAction(UrBankIcons.Transfer, "Chuyển tiền", onNavigateToTransfer),
                    HeroQuickAction(UrBankIcons.Deposit, "Nạp tiền", onNavigateToDeposit),
                    HeroQuickAction(UrBankIcons.Zap, "Hóa đơn", onNavigateToBills),
                    HeroQuickAction(UrBankIcons.QrCode, "QR nhận tiền", onNavigateToMyQr),
                )
                1 -> listOf(
                    HeroQuickAction(UrBankIcons.Deposit, "Gửi thêm") {
                        savingAccount?.id?.toLongOrNull()?.let(onNavigateToDepositWithAccount)
                            ?: onNavigateToDeposit()
                    },
                    HeroQuickAction(UrBankIcons.Banknote, "Tất toán/Rút") {
                        savingAccount?.id?.toLongOrNull()?.let(onNavigateToWithdrawWithAccount)
                            ?: onNavigateToWithdraw()
                    },
                )
                else -> listOf(
                    HeroQuickAction(UrBankIcons.Banknote, "Trả nợ khoản vay") {
                        mortgageAccount?.id?.toLongOrNull()?.let(onNavigateToAccountDetail) ?: Unit
                    },
                    HeroQuickAction(UrBankIcons.Statement, "Lịch sử trả nợ") {
                        mortgageAccount?.id?.toLongOrNull()?.let(onNavigateToHistoryWithAccount)
                            ?: onNavigateToHistory()
                    },
                )
            }
            HeroAccountCard(
                card = card,
                balance = displayBalance,
                isBlurredForPrivacy = isBlurredForPrivacy,
                onTogglePrivacyMode = onTogglePrivacyMode,
                isPrimaryAccount = page == 0,
                actions = actions,
                onNavigateToDetail = when (page) {
                    0 -> onNavigateToHistory
                    1 -> {
                        { savingAccount?.id?.toLongOrNull()?.let(onNavigateToAccountDetail) ?: onNavigateToSavings() }
                    }
                    else -> {
                        { mortgageAccount?.id?.toLongOrNull()?.let(onNavigateToAccountDetail) ?: Unit }
                    }
                },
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

private data class HeroQuickAction(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit,
)

@Composable
private fun HeroAccountCard(
    card: HomeCardSample,
    balance: Long,
    isBlurredForPrivacy: Boolean,
    onTogglePrivacyMode: () -> Unit,
    isPrimaryAccount: Boolean,
    actions: List<HeroQuickAction>,
    onNavigateToDetail: () -> Unit,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val balanceVisible = !isBlurredForPrivacy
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
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) CosmicCardSurface else Color.White,
        ),
        border = bankingCardBorder(isDark),
        modifier = Modifier
            .fillMaxWidth()
            .bankingCardShadow(RoundedCornerShape(22.dp), isDark),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Showcase Zone: Sculpted Metallic Banking Card Deck (both Light & Dark Modes)
            val cardFaceBrush = when {
                isDark && isPrimaryAccount -> Brush.linearGradient(
                    colors = listOf(Color(0xFF0E2356), Color(0xFF1D4ED8), Color(0xFF0284C7)),
                )
                isDark -> Brush.linearGradient(
                    colors = listOf(Color(0xFF0C243E), Color(0xFF0F766E), Color(0xFF0284C7)),
                )
                isPrimaryAccount -> Brush.linearGradient(
                    colors = listOf(Color(0xFF0B1C47), Color(0xFF1E3A8A), Color(0xFF2563EB)),
                )
                else -> Brush.linearGradient(
                    colors = listOf(Color(0xFF0B253A), Color(0xFF0F4C5C), Color(0xFF0E7490)),
                )
            }
            val cardRimColor = if (isPrimaryAccount) Color(0xFF93C5FD) else Color(0xFF67E8F9)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, top = 10.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(cardFaceBrush)
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.42f),
                                cardRimColor.copy(alpha = 0.55f),
                                Color.White.copy(alpha = 0.14f),
                            ),
                        ),
                        shape = RoundedCornerShape(18.dp),
                    ),
            ) {
                // Luxury micro-guilloche waves + radial light sheen + metallic corner aura
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                cardRimColor.copy(alpha = 0.28f),
                                Color.Transparent,
                            ),
                            center = Offset(w * 0.90f, h * 0.12f),
                            radius = w * 0.58f,
                        ),
                        center = Offset(w * 0.90f, h * 0.12f),
                        radius = w * 0.58f,
                    )

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.14f),
                                Color.Transparent,
                            ),
                            center = Offset(w * 0.08f, h * 0.92f),
                            radius = w * 0.45f,
                        ),
                        center = Offset(w * 0.08f, h * 0.92f),
                        radius = w * 0.45f,
                    )

                    for (i in 0..4) {
                        val baseY = h * (0.34f + i * 0.12f)
                        val wave = Path().apply {
                            moveTo(0f, baseY)
                            cubicTo(
                                w * 0.30f, baseY - 18f + i * 3f,
                                w * 0.70f, baseY + 22f - i * 3f,
                                w, baseY - 6f,
                            )
                        }
                        drawPath(
                            path = wave,
                            color = Color.White.copy(alpha = 0.09f),
                            style = Stroke(width = 1.1f),
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    // Row 1: Metallic EMV Chip + Tier Label + Detail Action Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            // Sculpted Miniature Platinum-Gold EMV Chip
                            Canvas(
                                modifier = Modifier
                                    .size(width = 24.dp, height = 18.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                            ) {
                                val cw = size.width
                                val ch = size.height
                                drawRoundRect(
                                    brush = Brush.linearGradient(
                                        listOf(Color(0xFFFDE68A), Color(0xFFF59E0B), Color(0xFFFEF3C7)),
                                    ),
                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                                )
                                val gridColor = Color(0xFF78350F).copy(alpha = 0.45f)
                                drawLine(gridColor, Offset(0f, ch * 0.5f), Offset(cw, ch * 0.5f), strokeWidth = 0.9f)
                                drawLine(gridColor, Offset(cw * 0.35f, 0f), Offset(cw * 0.35f, ch), strokeWidth = 0.9f)
                                drawLine(gridColor, Offset(cw * 0.65f, 0f), Offset(cw * 0.65f, ch), strokeWidth = 0.9f)
                            }
                            Text(
                                text = card.accountLabel,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.92f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Surface(
                            onClick = onNavigateToDetail,
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.28f)),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = if (isPrimaryAccount) "Lịch sử" else "Chi tiết tài khoản",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                )
                                Spacer(Modifier.width(2.dp))
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Row 2: Copyable Account Number Capsule + Contactless Wave
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(
                                    ClipData.newPlainText("Account Number", card.accountNumber.replace(" ", ""))
                                )
                                Toast.makeText(context, "Đã sao chép số tài khoản", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = Color.Black.copy(alpha = 0.18f),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.18f)),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = card.accountNumber,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFE0F2FE),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                )
                                Icon(
                                    imageVector = UrBankIcons.Copy,
                                    contentDescription = "Sao chép số tài khoản",
                                    tint = Color(0xFFBAE6FD),
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF34D399)),
                            )
                            Text(
                                text = card.tierBadge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = Color(0xFFBAE6FD),
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Row 3: Luminous Large Balance + Frosted Eye Toggle
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTogglePrivacyMode()
                            }
                            .padding(vertical = 4.dp),
                    ) {
                        AnimatedContent(
                            targetState = balanceVisible,
                            transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(150)) },
                            label = "heroBalanceToggle",
                        ) { showAmount ->
                            if (showAmount) {
                                Text(
                                    text = CurrencyFormatter.formatVnd(displayedBalance),
                                    fontSize = 29.sp,
                                    lineHeight = 34.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                                )
                            } else {
                                Text(
                                    text = "•••••••• ₫",
                                    fontSize = 29.sp,
                                    lineHeight = 34.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    style = MaterialTheme.typography.headlineMedium,
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                                .border(
                                    width = 0.8.dp,
                                    color = Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (balanceVisible) UrBankIcons.Eye else UrBankIcons.EyeOff,
                                contentDescription = if (balanceVisible) "Ẩn số dư" else "Hiện số dư",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            // Bottom Quick-Action Dock: actions are tailored per account type.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                actions.forEach { action ->
                    HeroCoreActionItem(
                        icon = action.icon,
                        label = action.label,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            action.onClick()
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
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
    val tileBrush = if (isDark) {
        Brush.linearGradient(listOf(CosmicControlBg, Color(0xFF1E3261)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFF0F6FF), Color(0xFFDBEAFE)))
    }
    val tileBorderColor = if (isDark) SapphireGlow.copy(alpha = 0.30f) else Color(0xFFBFDBFE)
    val iconTint = if (isDark) IceMist else Color(0xFF1E3A8A)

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
                .size(46.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(tileBrush)
                .border(
                    width = 1.dp,
                    color = tileBorderColor,
                    shape = RoundedCornerShape(15.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(21.dp),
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
private fun PromoCarousel(
    onNavigateToRewards: () -> Unit,
    onNavigateToSavings: () -> Unit,
    onNavigateToFxRates: () -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val haptic = LocalHapticFeedback.current
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(HomeSampleData.promos, key = { it.id }) { promo ->
            val onPromoClick: () -> Unit = when (promo.id) {
                "rewards" -> onNavigateToRewards
                "savings" -> onNavigateToSavings
                "fx" -> onNavigateToFxRates
                else -> onNavigateToRewards
            }
            val promoIcon = when (promo.id) {
                "rewards" -> Icons.Rounded.CardGiftcard
                "savings" -> Icons.Rounded.Savings
                "fx" -> Icons.Rounded.SwapHoriz
                else -> Icons.Rounded.CardGiftcard
            }
            Card(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onPromoClick()
                },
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
                                color = if (isDark) SapphireGlow.copy(alpha = 0.22f) else promo.accent.copy(alpha = 0.30f),
                                shape = RoundedCornerShape(if (isDark) 14.dp else 12.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = promoIcon,
                            contentDescription = promo.title,
                            tint = if (isDark) PlatinumIce else promo.accent,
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
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthlySpendingMiniCard(
    onClick: () -> Unit,
    spent: Long = HomeSampleData.monthlySpentAmount,
    income: Long = 28_500_000L,
    budget: Long = HomeSampleData.monthlyBudgetAmount,
    isBlurred: Boolean = false,
    onNavigateToSplitBill: () -> Unit = {},
    onNavigateToSavings: () -> Unit = {},
    onNavigateToScheduledTransfer: () -> Unit = {},
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    if (isDark) {
        CosmicSpendingCard(
            onClick = onClick,
            spent = spent,
            income = income,
            budget = budget,
            isBlurred = isBlurred,
            onNavigateToSplitBill = onNavigateToSplitBill,
            onNavigateToSavings = onNavigateToSavings,
            onNavigateToScheduledTransfer = onNavigateToScheduledTransfer,
        )
        return
    }

    val lightPalette = remember {
        PfmSpendingPalette(
            serviceIconBg = Color(0xFFEFF6FF),
            serviceIconBorder = Color(0xFFBFDBFE),
            serviceIconTint = Color(0xFF1D4ED8),
            titleColor = Color(0xFF0F172A),
            mutedColor = Color(0xFF64748B),
            amountColor = Color(0xFF0F172A),
            ctaBg = Color(0xFFEFF6FF),
            ctaBorder = Color(0xFFBFDBFE),
            ctaTextColor = Color(0xFF1D4ED8),
            progressTrackColor = Color(0xFFF1F5F9),
            normalProgressColors = listOf(Color(0xFF1E3A8A), Color(0xFF2563EB)),
            sparkBg = Color(0xFFF8FAFC),
            sparkBorder = Color(0xFFE2E8F0),
            sparkGridColor = Color(0xFFCBD5E1).copy(alpha = 0.55f),
            sparkLineColors = listOf(Color(0xFF1D4ED8), Color(0xFF2563EB)),
            sparkAreaTopAlpha = 0.22f,
            sparkDotHalo = Color(0xFF2563EB).copy(alpha = 0.22f),
            sparkDotRing = Color.White,
            sparkDotCore = Color(0xFF2563EB),
            tileBg = Color(0xFFF8FAFC),
            tileBorder = Color(0xFFE2E8F0),
            incomeAccentBg = Color(0xFFECFDF5),
            incomeAccentColor = Color(0xFF059669),
            remainingAccentBg = Color(0xFFEFF6FF),
            remainingAccentColor = Color(0xFF1E3A8A),
            statusHealthyBg = Color(0xFFECFDF5),
            statusHealthyFg = Color(0xFF059669),
            statusWarnBg = Color(0xFFFFFBEB),
            statusWarnFg = Color(0xFFD97706),
            statusOverBg = Color(0xFFFEF2F2),
            statusOverFg = Color(0xFFDC2626),
            dividerColor = Color(0xFFE2E8F0),
            actionPillBg = Color(0xFFF1F5F9).copy(alpha = 0.85f),
            actionPillBorder = Color(0xFFE2E8F0),
            actionPillIconTint = Color(0xFF1E3A8A),
            actionPillTextTint = Color(0xFF1E293B),
        )
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = bankingCardBorder(isDark = false),
        modifier = Modifier
            .fillMaxWidth()
            .bankingCardShadow(RoundedCornerShape(20.dp), isDark = false),
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            PfmSpendingHubContent(
                palette = lightPalette,
                spent = spent,
                income = income,
                budget = budget,
                isBlurred = isBlurred,
                onClick = onClick,
                onNavigateToSplitBill = onNavigateToSplitBill,
                onNavigateToSavings = onNavigateToSavings,
                onNavigateToScheduledTransfer = onNavigateToScheduledTransfer,
            )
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
    val resolvedTint = if (isDark) PlatinumIce else accentColor
    val containerBg = if (isDark) CosmicControlBg else Color(0xFFEFF6FF)
    val containerBorder = if (isDark) SapphireGlow.copy(alpha = 0.22f) else Color(0xFFDBEAFE)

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

private fun List<com.urbank.app.data.local.entity.TransactionEntity>.toRecentSamples(
    ownedAccountIds: Set<Long>,
): List<RecentTransactionSample> {
    if (isEmpty()) return HomeSampleData.recentTransactions
    val fmt = java.text.SimpleDateFormat("dd/MM, HH:mm", java.util.Locale.getDefault())
    return take(5).map { tx ->
        val isIncome = when (tx.type) {
            com.urbank.app.domain.model.TransactionType.DEPOSIT -> true
            com.urbank.app.domain.model.TransactionType.INTERNAL_TRANSFER ->
                tx.toAccountId != null && tx.toAccountId in ownedAccountIds && tx.fromAccountId !in ownedAccountIds
            else -> false
        }
        val categoryLabel = when (tx.type) {
            com.urbank.app.domain.model.TransactionType.INTERNAL_TRANSFER -> "Chuyển tiền nội bộ"
            com.urbank.app.domain.model.TransactionType.INTERBANK_TRANSFER -> "Chuyển tiền Napas 24/7"
            com.urbank.app.domain.model.TransactionType.BILL_PAYMENT -> "Thanh toán hóa đơn"
            com.urbank.app.domain.model.TransactionType.DEPOSIT -> "Nạp tiền / Hoàn tiền"
            com.urbank.app.domain.model.TransactionType.WITHDRAWAL -> "Chi tiêu & Rút tiền"
        }
        val titleText = tx.note?.takeIf { it.isNotBlank() }
            ?: tx.toAccountNo?.let { "STK $it" }
            ?: categoryLabel
        RecentTransactionSample(
            id = "db_tx_${tx.id}",
            title = titleText,
            category = categoryLabel,
            dateTime = fmt.format(java.util.Date(tx.timestamp)),
            amount = tx.amount,
            isIncome = isIncome,
            icon = when (tx.type) {
                com.urbank.app.domain.model.TransactionType.BILL_PAYMENT -> UrBankIcons.Zap
                com.urbank.app.domain.model.TransactionType.DEPOSIT -> Icons.Rounded.AccountBalanceWallet
                com.urbank.app.domain.model.TransactionType.WITHDRAWAL -> Icons.AutoMirrored.Rounded.ReceiptLong
                else -> UrBankIcons.Transfer
            },
        )
    }
}

@Composable
private fun RecentTransactionsSection(
    onViewAll: () -> Unit,
    displayTransactions: List<RecentTransactionSample> = HomeSampleData.recentTransactions,
    onTransactionClick: ((Int) -> Unit)? = null,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    if (isDark) {
        CosmicRecentTransactionsSection(
            onViewAll = onViewAll,
            displayTransactions = displayTransactions,
            onTransactionClick = onTransactionClick,
        )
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
                displayTransactions.forEachIndexed { index, tx ->
                    val amountColor = if (tx.isIncome) {
                        if (isDark) Color(0xFF34D399) else Color(0xFF059669)
                    } else {
                        if (isDark) Color(0xFFE2E8F0) else Color(0xFF0F172A)
                    }
                    val signPrefix = if (tx.isIncome) "+" else "-"
                    val isGoldTx = tx.category.contains("hóa đơn", ignoreCase = true)
                    val iconTint = if (isDark) PlatinumIce else Color(0xFF1E3A8A)
                    val iconBoxBg = if (isDark) CosmicControlBg else Color(0xFFEFF6FF)
                    val iconBoxBorder = if (isDark) SapphireGlow.copy(alpha = 0.22f) else Color(0xFFDBEAFE)
                    val iconBoxSize = if (isDark) 44.dp else 42.dp
                    val iconBoxCorner = if (isDark) 14.dp else 12.dp
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                enabled = onTransactionClick != null,
                                role = Role.Button,
                            ) { onTransactionClick?.invoke(index) }
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(iconBoxSize)
                                .clip(RoundedCornerShape(iconBoxCorner))
                                .background(iconBoxBg)
                                .border(
                                    width = if (isDark) 1.dp else 0.8.dp,
                                    color = iconBoxBorder,
                                    shape = RoundedCornerShape(iconBoxCorner),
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
                    if (index < displayTransactions.lastIndex) {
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
                    imageVector = UrBankIcons.Sparkles,
                    contentDescription = null,
                    tint = if (isDark) Color(0xFF60A5FA) else Color(0xFF1E3A8A),
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Trợ lý tài chính Ur AI",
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
            item { LifestyleCarouselCard(UrBankIcons.Diamond, "Đầu tư VIP", "Quỹ & Trái phiếu 14.5%", gold, onNavigateToWealth) }
            item { LifestyleCarouselCard(UrBankIcons.ShieldCheck, "Bảo mật VIP", "Panic Freeze & Điểm 100%", sapphire, onNavigateToSecurityCenter) }
            item { LifestyleCarouselCard(UrBankIcons.Sparkles, "Trợ lý AI", "Hỏi đáp thông minh", sapphire, onNavigateToChatbot) }
            item { LifestyleCarouselCard(UrBankIcons.Plane, "Vé máy bay", "Vietnam Airlines, VJ", sapphire, onNavigateToFlights) }
            item { LifestyleCarouselCard(UrBankIcons.Hotel, "Khách sạn", "Resort 5 sao", gold, onNavigateToHotels) }
            item { LifestyleCarouselCard(UrBankIcons.Film, "Vé xem phim", "CGV, Galaxy, BHD", sapphire, onNavigateToCinema) }
            item { LifestyleCarouselCard(UrBankIcons.ShoppingBag, "Ur-Shop", "Công nghệ Apple", sapphire, onNavigateToShop) }
            item { LifestyleCarouselCard(UrBankIcons.Sliders, "Hồ sơ & PIN", "Bảo mật & Hạn mức", sapphire, onNavigateToProfile) }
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
    val iconTint = if (isDark) PlatinumIce else adaptiveHomeIconTint(accentColor, false)
    val containerBg = when {
        isDark -> CosmicControlBg
        isGold -> Color(0xFFFFFBEB)
        else -> Color(0xFFEFF6FF)
    }
    val containerBorder = when {
        isDark -> SapphireGlow.copy(alpha = 0.22f)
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
                                color = SapphireGlow.copy(alpha = 0.22f),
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
                    tint = if (isDark) PlatinumIce else lightIconTint,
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
            BottomNavItem(UrBankIcons.Home, "Trang chủ", selectedTab == 0) {
                selectedTab = 0
                onHome()
            }
            BottomNavItem(UrBankIcons.CreditCard, "Thẻ", selectedTab == 1) {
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
                        imageVector = UrBankIcons.QrCodeScan,
                        contentDescription = "Quét mã QR",
                        tint = if (isDark) Color(0xFF0F172A) else Color.White,
                        modifier = Modifier.size(23.dp),
                    )
                }
            }

            BottomNavItem(UrBankIcons.Gift, "Ưu đãi", selectedTab == 3) {
                selectedTab = 3
                onRewards()
            }
            BottomNavItem(UrBankIcons.User, "Tài khoản", selectedTab == 4) {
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
    UrBankTheme {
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
