package com.urbank.app.ui

import android.net.Uri
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.PasswordVisualTransformation
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ProcessLifecycleOwner
import com.urbank.app.domain.service.SessionSecurityGuard
import com.urbank.app.ui.theme.AppAmbientBackground
import kotlinx.coroutines.flow.flowOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.urbank.app.UrBankApplication
import com.urbank.app.domain.model.Role
import com.urbank.app.domain.model.SessionState
import com.urbank.app.ui.account.AccountDetailScreen
import com.urbank.app.ui.analytics.SpendingAnalyticsScreen
import com.urbank.app.ui.auth.LoginScreen
import com.urbank.app.ui.beneficiary.BeneficiaryScreen
import com.urbank.app.ui.bills.BillPaymentScreen
import com.urbank.app.ui.cards.CardManagementScreen
import com.urbank.app.ui.chatbot.ChatbotScreen
import com.urbank.app.ui.deposit.DepositScreen
import com.urbank.app.ui.fx.FxRateScreen
import com.urbank.app.ui.fx.FxRateViewModel
import com.urbank.app.ui.history.TransactionHistoryScreen
import com.urbank.app.ui.home.HomeScreen
import com.urbank.app.ui.lifestyle.cinema.CinemaBookingScreen
import com.urbank.app.ui.lifestyle.flights.FlightBookingScreen
import com.urbank.app.ui.lifestyle.hotels.HotelBookingScreen
import com.urbank.app.ui.lifestyle.shop.ShopScreen
import com.urbank.app.ui.loan.LoanCalculatorScreen
import com.urbank.app.ui.loan.LoanCalculatorViewModel
import com.urbank.app.ui.navigation.BranchLocatorScreen
import com.urbank.app.ui.notifications.NotificationCenterScreen
import com.urbank.app.ui.officer.OfficerDashboardScreen
import com.urbank.app.ui.profile.ProfileScreen
import com.urbank.app.ui.qr.MyQrScreen
import com.urbank.app.ui.rewards.RewardsScreen
import com.urbank.app.ui.savings.SavingsScreen
import com.urbank.app.ui.scheduled.ScheduledTransferScreen
import com.urbank.app.ui.scheduled.ScheduledTransferViewModel
import com.urbank.app.ui.security.SecurityCenterScreen
import com.urbank.app.ui.splitbill.SplitBillScreen
import com.urbank.app.ui.splitbill.SplitBillViewModel
import com.urbank.app.ui.transfer.TransferScreen
import com.urbank.app.ui.wealth.WealthScreen
import com.urbank.app.ui.withdraw.WithdrawScreen

@Composable
fun UrBankApp() {
    val container = (LocalContext.current.applicationContext as UrBankApplication).container
    val sessionState by container.authService.sessionState.collectAsStateWithLifecycle()
    val authenticatedUserId = (sessionState as? SessionState.Authenticated)?.user?.userId
    val privacyShieldEnabled by remember(authenticatedUserId) {
        if (authenticatedUserId != null) {
            container.securityRepository.observePrivacyShield(authenticatedUserId)
        } else {
            flowOf(false)
        }
    }.collectAsState(initial = false)

    val performLogout: () -> Unit = {
        container.sessionManager.logout()
        com.urbank.app.ui.profile.AvatarManager.clearSession()
        com.urbank.app.domain.service.SecurityGatekeeper.resetSession()
        container.cloudSyncService.signOut()
    }

    val securityGuard = remember(container) {
        SessionSecurityGuard(
            isAuthenticated = {
                container.authService.sessionState.value is SessionState.Authenticated
            },
            isPrivacyShieldEnabled = { privacyShieldEnabled },
            onSessionTimeout = performLogout,
        )
    }

    DisposableEffect(securityGuard) {
        val lifecycle = ProcessLifecycleOwner.get().lifecycle
        lifecycle.addObserver(securityGuard)
        onDispose {
            lifecycle.removeObserver(securityGuard)
        }
    }

    val isPrivacyShieldActive by securityGuard.isPrivacyShieldActive.collectAsStateWithLifecycle()
    val sessionExpiredMessage by securityGuard.sessionExpiredMessage.collectAsStateWithLifecycle()

    AppAmbientBackground(isHero = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                when (val state = sessionState) {
                    is SessionState.Authenticated -> {
                        if (state.user.role == Role.OFFICER) {
                            OfficerDashboardScreen(
                                onLogout = performLogout,
                            )
                        } else {
                            AuthenticatedApp(
                                isCustomer = true,
                                onLogout = performLogout,
                            )
                        }
                    }
                    else -> LoginScreen(
                        sessionNotice = sessionExpiredMessage,
                        onClearSessionNotice = securityGuard::clearSessionExpiredMessage,
                    )
                }

                if (isPrivacyShieldActive && sessionState is SessionState.Authenticated) {
                    PrivacyShieldOverlay()
                }
            }
        }
    }
}

@Composable
private fun PrivacyShieldOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF060B19).copy(alpha = 0.96f),
                        Color(0xFF0F172A).copy(alpha = 0.96f),
                        Color(0xFF1E3A8A).copy(alpha = 0.94f),
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF1E3A8A))
                    .border(1.5.dp, Color(0xFF93C5FD).copy(alpha = 0.65f), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = "UrBank Privacy Shield",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "UrBank",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Chế độ riêng tư đang bật",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFBAE6FD),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Thông tin số dư được che chắn khi ẩn ứng dụng",
                fontSize = 12.sp,
                color = Color(0xFF94A3B8),
            )
        }
    }
}

@Composable
private fun AuthenticatedApp(
    isCustomer: Boolean,
    onLogout: () -> Unit,
) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as UrBankApplication).container
    val navController = rememberNavController()
    val sessionState by appContainer.sessionManager.sessionState.collectAsStateWithLifecycle()
    val currentUserId = (sessionState as? SessionState.Authenticated)?.user?.userId ?: 0L
    var forcePasswordChangeDialog by remember(currentUserId) {
        mutableStateOf(currentUserId > 0L && appContainer.sessionManager.isPasswordChangeRequired(currentUserId))
    }
    var forcedNewPassword by remember { mutableStateOf("") }
    var forcedConfirmPassword by remember { mutableStateOf("") }
    var forcedPasswordError by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(navController) {
        navController.currentBackStackEntryFlow.collect {
            appContainer.sessionManager.touchSession()
        }
    }

    LaunchedEffect(currentUserId) {
        if (currentUserId > 0L) {
            appContainer.sessionManager.touchSession()
            forcePasswordChangeDialog = appContainer.sessionManager.isPasswordChangeRequired(currentUserId)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
        navController = navController,
        startDestination = "home",
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(260, easing = FastOutSlowInEasing),
                initialOffset = { it / 5 },
            ) + fadeIn(animationSpec = tween(220))
        },
        exitTransition = {
            fadeOut(animationSpec = tween(180))
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(240, easing = FastOutSlowInEasing),
                initialOffset = { it / 6 },
            ) + fadeIn(animationSpec = tween(200))
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(220, easing = FastOutSlowInEasing),
                targetOffset = { it / 5 },
            ) + fadeOut(animationSpec = tween(180))
        },
    ) {
        composable("home") {
            HomeScreen(
                onNavigateToBranchLocator = {
                    navController.navigate("branch_locator") { launchSingleTop = true }
                },
                onNavigateToTransfer = {
                    if (isCustomer) {
                        navController.navigate("transfer") { launchSingleTop = true }
                    }
                },
                onNavigateToTransferWithQr = { accountNumber, amount, note, bankBin, merchantName, isMerchantPayment ->
                    if (isCustomer) {
                        val route = buildString {
                            append("transfer?targetAccount=").append(Uri.encode(accountNumber))
                            amount?.let { append("&amount=").append(it.toString()) }
                            note?.takeIf { it.isNotBlank() }?.let { append("&note=").append(Uri.encode(it)) }
                            bankBin?.takeIf { it.isNotBlank() }?.let { append("&bankBin=").append(Uri.encode(it)) }
                            merchantName?.takeIf { it.isNotBlank() }?.let { append("&merchantName=").append(Uri.encode(it)) }
                            if (isMerchantPayment) append("&isMerchantPayment=true")
                        }
                        navController.navigate(route) { launchSingleTop = true }
                    }
                },
                onNavigateToDeposit = {
                    if (isCustomer) {
                        navController.navigate("deposit") { launchSingleTop = true }
                    }
                },
                onNavigateToWithdraw = {
                    if (isCustomer) {
                        navController.navigate("withdraw") { launchSingleTop = true }
                    }
                },
                onNavigateToHistory = {
                    if (isCustomer) {
                        navController.navigate("history") { launchSingleTop = true }
                    }
                },
                onNavigateToDepositWithAccount = { accountId ->
                    if (isCustomer) {
                        navController.navigate("deposit?accountId=$accountId") { launchSingleTop = true }
                    }
                },
                onNavigateToWithdrawWithAccount = { accountId ->
                    if (isCustomer) {
                        navController.navigate("withdraw?accountId=$accountId") { launchSingleTop = true }
                    }
                },
                onNavigateToHistoryWithAccount = { accountId ->
                    if (isCustomer) {
                        navController.navigate("history?accountId=$accountId") { launchSingleTop = true }
                    }
                },
                onNavigateToBills = {
                    if (isCustomer) {
                        navController.navigate("bills") { launchSingleTop = true }
                    }
                },
                onNavigateToFlights = {
                    if (isCustomer) {
                        navController.navigate("flights") { launchSingleTop = true }
                    }
                },
                onNavigateToHotels = {
                    if (isCustomer) {
                        navController.navigate("hotels") { launchSingleTop = true }
                    }
                },
                onNavigateToCinema = {
                    if (isCustomer) {
                        navController.navigate("cinema") { launchSingleTop = true }
                    }
                },
                onNavigateToShop = {
                    if (isCustomer) {
                        navController.navigate("shop") { launchSingleTop = true }
                    }
                },
                onNavigateToMyQr = {
                    if (isCustomer) {
                        navController.navigate("my_qr") { launchSingleTop = true }
                    }
                },
                onNavigateToCards = {
                    if (isCustomer) {
                        navController.navigate("cards") { launchSingleTop = true }
                    }
                },
                onNavigateToSavings = {
                    if (isCustomer) {
                        navController.navigate("savings") { launchSingleTop = true }
                    }
                },
                onNavigateToNotifications = {
                    navController.navigate("notifications") { launchSingleTop = true }
                },
                onNavigateToAnalytics = {
                    if (isCustomer) {
                        navController.navigate("analytics") { launchSingleTop = true }
                    }
                },
                onNavigateToProfile = {
                    navController.navigate("profile") { launchSingleTop = true }
                },
                onNavigateToRewards = {
                    if (isCustomer) {
                        navController.navigate("rewards") { launchSingleTop = true }
                    }
                },
                onNavigateToBeneficiaries = {
                    if (isCustomer) {
                        navController.navigate("beneficiaries") { launchSingleTop = true }
                    }
                },
                onNavigateToLoanCalculator = {
                    navController.navigate("loan_calculator") { launchSingleTop = true }
                },
                onNavigateToFxRates = {
                    navController.navigate("fx_rates") { launchSingleTop = true }
                },
                onNavigateToSplitBill = {
                    if (isCustomer) {
                        navController.navigate("split_bill") { launchSingleTop = true }
                    }
                },
                onNavigateToScheduledTransfer = {
                    if (isCustomer) {
                        navController.navigate("scheduled_transfer") { launchSingleTop = true }
                    }
                },
                onNavigateToChatbot = {
                    navController.navigate("chatbot") { launchSingleTop = true }
                },
                onNavigateToSecurityCenter = {
                    if (isCustomer) {
                        navController.navigate("security_center") { launchSingleTop = true }
                    }
                },
                onNavigateToWealth = {
                    if (isCustomer) {
                        navController.navigate("wealth") { launchSingleTop = true }
                    }
                },
                onNavigateToAccountDetail = { accountId ->
                    navController.navigate("account_detail/$accountId") { launchSingleTop = true }
                },
                onLogout = onLogout,
                isCustomer = isCustomer,
            )
        }
        composable("branch_locator") {
            BranchLocatorScreen(onBack = { navController.popBackStack() })
        }
        composable("transfer") {
            TransferScreen(
                onBack = { navController.popBackStack() },
                onNavigateToBeneficiaries = { if (isCustomer) navController.navigate("beneficiaries") },
                onGoHome = { navController.popBackStack("home", inclusive = false) },
            )
        }
        composable(
            route = "transfer?targetAccount={targetAccount}&amount={amount}&note={note}&bankBin={bankBin}&merchantName={merchantName}&isMerchantPayment={isMerchantPayment}",
            arguments = listOf(
                navArgument("targetAccount") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("amount") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("note") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("bankBin") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("merchantName") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("isMerchantPayment") {
                    type = NavType.BoolType
                    defaultValue = false
                },
            ),
        ) { backStackEntry ->
            val target = backStackEntry.arguments?.getString("targetAccount")
            val amount = backStackEntry.arguments?.getString("amount")?.toLongOrNull()
            val note = backStackEntry.arguments?.getString("note")
            val bankBin = backStackEntry.arguments?.getString("bankBin")
            val merchantName = backStackEntry.arguments?.getString("merchantName")
            val isMerchantPayment = backStackEntry.arguments?.getBoolean("isMerchantPayment") ?: false
            TransferScreen(
                initialTargetAccount = target,
                initialAmount = amount,
                initialNote = note,
                initialBankBin = bankBin,
                initialMerchantName = merchantName,
                initialIsMerchantPayment = isMerchantPayment,
                onBack = { navController.popBackStack() },
                onNavigateToBeneficiaries = { if (isCustomer) navController.navigate("beneficiaries") },
                onGoHome = { navController.popBackStack("home", inclusive = false) },
            )
        }
        composable("beneficiaries") {
            BeneficiaryScreen(
                onBack = { navController.popBackStack() },
                onNavigateToTransfer = { targetAcc ->
                    navController.navigate("transfer?targetAccount=$targetAcc")
                },
            )
        }
        composable("loan_calculator") {
            val viewModel: LoanCalculatorViewModel = viewModel(
                factory = (LocalContext.current.applicationContext as UrBankApplication).container.viewModelFactory,
            )
            LoanCalculatorScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable("fx_rates") {
            val viewModel: FxRateViewModel = viewModel(
                factory = (LocalContext.current.applicationContext as UrBankApplication).container.viewModelFactory,
            )
            FxRateScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable("split_bill") {
            val viewModel: SplitBillViewModel = viewModel(
                factory = (LocalContext.current.applicationContext as UrBankApplication).container.viewModelFactory,
            )
            SplitBillScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable("scheduled_transfer") {
            val viewModel: ScheduledTransferViewModel = viewModel(
                factory = (LocalContext.current.applicationContext as UrBankApplication).container.viewModelFactory,
            )
            ScheduledTransferScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable("my_qr") {
            MyQrScreen(onBack = { navController.popBackStack() })
        }
        composable("cards") {
            CardManagementScreen(onBack = { navController.popBackStack() })
        }
        composable("savings") {
            SavingsScreen(
                onBack = { navController.popBackStack() },
                onGoHome = { navController.popBackStack("home", inclusive = false) },
            )
        }
        composable("analytics") {
            SpendingAnalyticsScreen(
                onBack = { navController.popBackStack() },
                onNavigateToSavings = {
                    navController.navigate("savings") {
                        launchSingleTop = true
                    }
                },
            )
        }
        composable("rewards") {
            RewardsScreen(onBack = { navController.popBackStack() })
        }
        composable("notifications") {
            NotificationCenterScreen(onBack = { navController.popBackStack() })
        }
        composable("profile") {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onLogout = onLogout,
            )
        }
        composable("security_center") {
            SecurityCenterScreen(
                onBack = { navController.popBackStack() },
            )
        }
        composable("wealth") {
            WealthScreen(
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = "deposit?accountId={accountId}",
            arguments = listOf(
                navArgument("accountId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
        ) { backStackEntry ->
            val initialAccountId = backStackEntry.arguments?.getString("accountId")?.toLongOrNull()
            DepositScreen(
                onBack = { navController.popBackStack() },
                initialAccountId = initialAccountId,
            )
        }
        composable(
            route = "withdraw?accountId={accountId}",
            arguments = listOf(
                navArgument("accountId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
        ) { backStackEntry ->
            val initialAccountId = backStackEntry.arguments?.getString("accountId")?.toLongOrNull()
            WithdrawScreen(
                onBack = { navController.popBackStack() },
                onGoHome = { navController.popBackStack("home", inclusive = false) },
                initialAccountId = initialAccountId,
            )
        }
        composable(
            route = "history?accountId={accountId}",
            arguments = listOf(
                navArgument("accountId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
        ) { backStackEntry ->
            val initialAccountId = backStackEntry.arguments?.getString("accountId")?.toLongOrNull()
            TransactionHistoryScreen(
                onBack = { navController.popBackStack() },
                initialAccountId = initialAccountId,
                onRetransfer = { targetAccount, amount, note ->
                    if (isCustomer) {
                        val route = buildString {
                            append("transfer?targetAccount=").append(Uri.encode(targetAccount))
                            if (amount > 0L) append("&amount=").append(amount.toString())
                            if (note.isNotBlank()) append("&note=").append(Uri.encode(note))
                        }
                        navController.navigate(route) { launchSingleTop = true }
                    }
                },
            )
        }
        composable("bills") {
            BillPaymentScreen(
                onBack = { navController.popBackStack() },
                onGoHome = { navController.popBackStack("home", inclusive = false) },
            )
        }
        composable("chatbot") {
            ChatbotScreen(
                onBack = { navController.popBackStack() },
                onNavigateToTarget = { target ->
                    when (target) {
                        "transfer" -> if (isCustomer) {
                            navController.navigate("transfer") { launchSingleTop = true }
                        }
                        "deposit" -> if (isCustomer) {
                            navController.navigate("deposit") { launchSingleTop = true }
                        }
                        "withdraw" -> if (isCustomer) {
                            navController.navigate("withdraw") { launchSingleTop = true }
                        }
                        "history" -> if (isCustomer) {
                            navController.navigate("history") { launchSingleTop = true }
                        }
                        "bills" -> if (isCustomer) {
                            navController.navigate("bills") { launchSingleTop = true }
                        }
                        "flights" -> if (isCustomer) {
                            navController.navigate("flights") { launchSingleTop = true }
                        }
                        "hotels" -> if (isCustomer) {
                            navController.navigate("hotels") { launchSingleTop = true }
                        }
                        "cinema" -> if (isCustomer) {
                            navController.navigate("cinema") { launchSingleTop = true }
                        }
                        "shop" -> if (isCustomer) {
                            navController.navigate("shop") { launchSingleTop = true }
                        }
                        "analytics" -> if (isCustomer) {
                            navController.navigate("analytics") { launchSingleTop = true }
                        }
                        "savings" -> if (isCustomer) {
                            navController.navigate("savings") { launchSingleTop = true }
                        }
                        "rewards" -> if (isCustomer) {
                            navController.navigate("rewards") { launchSingleTop = true }
                        }
                        "profile" -> navController.navigate("profile") { launchSingleTop = true }
                        "branches" -> navController.navigate("branch_locator") { launchSingleTop = true }
                        "home" -> navController.popBackStack("home", inclusive = false)
                    }
                },
            )
        }
        composable("flights") {
            val container = (LocalContext.current.applicationContext as UrBankApplication).container
            FlightBookingScreen(
                viewModel = viewModel(factory = container.viewModelFactory),
                onNavigateBack = { navController.popBackStack() },
                onGoHome = { navController.popBackStack("home", inclusive = false) },
            )
        }
        composable("hotels") {
            val container = (LocalContext.current.applicationContext as UrBankApplication).container
            HotelBookingScreen(
                viewModel = viewModel(factory = container.viewModelFactory),
                onNavigateBack = { navController.popBackStack() },
                onGoHome = { navController.popBackStack("home", inclusive = false) },
            )
        }
        composable("cinema") {
            val container = (LocalContext.current.applicationContext as UrBankApplication).container
            CinemaBookingScreen(
                viewModel = viewModel(factory = container.viewModelFactory),
                onNavigateBack = { navController.popBackStack() },
                onGoHome = { navController.popBackStack("home", inclusive = false) },
            )
        }
        composable("shop") {
            val container = (LocalContext.current.applicationContext as UrBankApplication).container
            ShopScreen(
                viewModel = viewModel(factory = container.viewModelFactory),
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable("account_detail/{accountId}") { backStackEntry ->
            val accountId = backStackEntry.arguments?.getString("accountId")?.toLongOrNull() ?: -1L
            AccountDetailScreen(
                accountId = accountId,
                onBack = { navController.popBackStack() },
                onNavigateToTransfer = { if (isCustomer) navController.navigate("transfer") },
                onNavigateToDeposit = { if (isCustomer) navController.navigate("deposit?accountId=$accountId") },
                onNavigateToWithdraw = { if (isCustomer) navController.navigate("withdraw?accountId=$accountId") },
                onNavigateToQr = { if (isCustomer) navController.navigate("my_qr") },
                onNavigateToHistory = { if (isCustomer) navController.navigate("history?accountId=$accountId") },
            )
        }
    }

        if (forcePasswordChangeDialog && currentUserId > 0L) {
            AlertDialog(
                onDismissRequest = {},
                title = { Text("Đổi mật khẩu lần đầu", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Tài khoản vừa được cấp lại mật khẩu. Vui lòng đặt mật khẩu mới để tiếp tục sử dụng.",
                            fontSize = 13.sp,
                        )
                        OutlinedTextField(
                            value = forcedNewPassword,
                            onValueChange = { forcedNewPassword = it; forcedPasswordError = null },
                            label = { Text("Mật khẩu mới (>= 6 ký tự)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                        )
                        OutlinedTextField(
                            value = forcedConfirmPassword,
                            onValueChange = { forcedConfirmPassword = it; forcedPasswordError = null },
                            label = { Text("Xác nhận lại mật khẩu mới") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                        )
                        forcedPasswordError?.let { err ->
                            Text(text = err, color = Color(0xFFDC2626), fontSize = 12.sp)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            when {
                                forcedNewPassword.length < 6 -> forcedPasswordError = "Mật khẩu mới phải có ít nhất 6 ký tự."
                                forcedNewPassword != forcedConfirmPassword -> forcedPasswordError = "Mật khẩu xác nhận không khớp."
                                else -> coroutineScope.launch {
                                    val user = appContainer.userDao.getById(currentUserId)
                                    if (user != null) {
                                        val newHash = appContainer.passwordHasher.hashPasswordV1(forcedNewPassword)
                                        val updated = user.copy(passwordHash = newHash)
                                        appContainer.userDao.update(updated)
                                        appContainer.cloudSyncService.pushUserAsync(
                                            user = updated.toDomainModel(),
                                            passwordHash = newHash,
                                            isLoginLocked = updated.isLoginLocked,
                                        )
                                    }
                                    appContainer.sessionManager.setPasswordChangeRequired(currentUserId, false)
                                    forcedNewPassword = ""
                                    forcedConfirmPassword = ""
                                    forcedPasswordError = null
                                    forcePasswordChangeDialog = false
                                }
                            }
                        },
                    ) {
                        Text("Cập nhật mật khẩu", fontWeight = FontWeight.Bold)
                    }
                },
            )
        }
    }
}
