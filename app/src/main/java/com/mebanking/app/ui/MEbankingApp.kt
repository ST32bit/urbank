package com.mebanking.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.mebanking.app.ui.theme.AppAmbientBackground
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.SessionState
import com.mebanking.app.ui.account.AccountDetailScreen
import com.mebanking.app.ui.analytics.SpendingAnalyticsScreen
import com.mebanking.app.ui.auth.LoginScreen
import com.mebanking.app.ui.beneficiary.BeneficiaryScreen
import com.mebanking.app.ui.bills.BillPaymentScreen
import com.mebanking.app.ui.cards.CardManagementScreen
import com.mebanking.app.ui.chatbot.ChatbotScreen
import com.mebanking.app.ui.deposit.DepositScreen
import com.mebanking.app.ui.fx.FxRateScreen
import com.mebanking.app.ui.fx.FxRateViewModel
import com.mebanking.app.ui.history.TransactionHistoryScreen
import com.mebanking.app.ui.home.HomeScreen
import com.mebanking.app.ui.lifestyle.cinema.CinemaBookingScreen
import com.mebanking.app.ui.lifestyle.flights.FlightBookingScreen
import com.mebanking.app.ui.lifestyle.hotels.HotelBookingScreen
import com.mebanking.app.ui.lifestyle.shop.ShopScreen
import com.mebanking.app.ui.loan.LoanCalculatorScreen
import com.mebanking.app.ui.loan.LoanCalculatorViewModel
import com.mebanking.app.ui.navigation.BranchLocatorScreen
import com.mebanking.app.ui.notifications.NotificationCenterScreen
import com.mebanking.app.ui.officer.OfficerDashboardScreen
import com.mebanking.app.ui.profile.ProfileScreen
import com.mebanking.app.ui.qr.MyQrScreen
import com.mebanking.app.ui.rewards.RewardsScreen
import com.mebanking.app.ui.savings.SavingsScreen
import com.mebanking.app.ui.scheduled.ScheduledTransferScreen
import com.mebanking.app.ui.scheduled.ScheduledTransferViewModel
import com.mebanking.app.ui.security.SecurityCenterScreen
import com.mebanking.app.ui.splitbill.SplitBillScreen
import com.mebanking.app.ui.splitbill.SplitBillViewModel
import com.mebanking.app.ui.transfer.TransferScreen
import com.mebanking.app.ui.wealth.WealthScreen
import com.mebanking.app.ui.withdraw.WithdrawScreen

/**
 * Root composable hosting authentication gating and top-level Compose
 * navigation for the MEbanking application.
 *
 * Financial screens are only reachable after [SessionState.Authenticated], and
 * every route relies on the real domain service for authorization, so a deep
 * link can never bypass role or ownership checks.
 */
@Composable
fun MEbankingApp() {
    val container = (LocalContext.current.applicationContext as MEbankingApplication).container
    val sessionState by container.authService.sessionState.collectAsStateWithLifecycle()

    AppAmbientBackground(isHero = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) {
            when (val state = sessionState) {
                is SessionState.Authenticated -> {
                    if (state.user.role == Role.OFFICER) {
                        OfficerDashboardScreen(
                            onLogout = { container.sessionManager.logout() },
                        )
                    } else {
                        AuthenticatedApp(
                            isCustomer = true,
                            onLogout = { container.sessionManager.logout() },
                        )
                    }
                }
                else -> LoginScreen()
            }
        }
    }
}

@Composable
private fun AuthenticatedApp(
    isCustomer: Boolean,
    onLogout: () -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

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
            )
        }
        composable(
            route = "transfer?targetAccount={targetAccount}",
            arguments = listOf(
                navArgument("targetAccount") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val target = backStackEntry.arguments?.getString("targetAccount")
            TransferScreen(
                initialTargetAccount = target,
                onBack = { navController.popBackStack() },
                onNavigateToBeneficiaries = { if (isCustomer) navController.navigate("beneficiaries") },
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
                factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
            )
            LoanCalculatorScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable("fx_rates") {
            val viewModel: FxRateViewModel = viewModel(
                factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
            )
            FxRateScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable("split_bill") {
            val viewModel: SplitBillViewModel = viewModel(
                factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
            )
            SplitBillScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable("scheduled_transfer") {
            val viewModel: ScheduledTransferViewModel = viewModel(
                factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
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
            SavingsScreen(onBack = { navController.popBackStack() })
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
        composable("deposit") {
            DepositScreen(onBack = { navController.popBackStack() })
        }
        composable("withdraw") {
            WithdrawScreen(onBack = { navController.popBackStack() })
        }
        composable("history") {
            TransactionHistoryScreen(onBack = { navController.popBackStack() })
        }
        composable("bills") {
            BillPaymentScreen(onBack = { navController.popBackStack() })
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
            val container = (LocalContext.current.applicationContext as MEbankingApplication).container
            FlightBookingScreen(
                viewModel = viewModel(factory = container.viewModelFactory),
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable("hotels") {
            val container = (LocalContext.current.applicationContext as MEbankingApplication).container
            HotelBookingScreen(
                viewModel = viewModel(factory = container.viewModelFactory),
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable("cinema") {
            val container = (LocalContext.current.applicationContext as MEbankingApplication).container
            CinemaBookingScreen(
                viewModel = viewModel(factory = container.viewModelFactory),
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable("shop") {
            val container = (LocalContext.current.applicationContext as MEbankingApplication).container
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
                onNavigateToQr = { if (isCustomer) navController.navigate("my_qr") },
                onNavigateToHistory = { if (isCustomer) navController.navigate("history") },
            )
        }
    }

        AnimatedVisibility(
            visible = isCustomer && currentRoute != "chatbot" && currentRoute != "home" && currentRoute != "bills" && currentRoute != "analytics" && currentRoute != "withdraw" && currentRoute != "rewards" && currentRoute != "savings" && currentRoute != "cards" && currentRoute != "loan_calculator" && currentRoute != "split_bill" && currentRoute != "shop" && currentRoute != "my_qr" && currentRoute != "hotels" && currentRoute != "branch_locator" && currentRoute != "notifications" && currentRoute != "profile",
            enter = scaleIn(tween(200)) + fadeIn(tween(200)),
            exit = scaleOut(tween(150)) + fadeOut(tween(150)),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 18.dp, bottom = 24.dp),
        ) {
            FloatingAssistantBubble(
                onClick = {
                    navController.navigate("chatbot") {
                        launchSingleTop = true
                    }
                },
            )
        }
    }
}

@Composable
private fun FloatingAssistantBubble(
    onClick: () -> Unit,
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX += dragAmount.x
                    offsetY += dragAmount.y
                }
            }
            .size(56.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = CircleShape,
                    ambientColor = Color(0xFF0F172A),
                    spotColor = Color(0xFF000000),
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1E293B),
                            Color(0xFF0F172A),
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF60A5FA).copy(alpha = 0.55f),
                            Color(0xFF94A3B8).copy(alpha = 0.25f),
                        )
                    ),
                    shape = CircleShape,
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = "Trợ lý ảo AI",
                tint = Color(0xFF93C5FD),
                modifier = Modifier.size(21.dp),
            )
        }

        // Clean online indicator dot
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(3.dp)
                .size(10.dp)
                .clip(CircleShape)
                .background(Color(0xFF10B981))
                .border(1.5.dp, Color(0xFF0E121A), CircleShape),
        )
    }
}
