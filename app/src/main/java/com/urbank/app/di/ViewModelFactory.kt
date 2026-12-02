package com.urbank.app.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.urbank.app.ui.account.AccountDetailViewModel
import com.urbank.app.ui.analytics.SpendingAnalyticsViewModel
import com.urbank.app.ui.auth.LoginViewModel
import com.urbank.app.ui.beneficiary.BeneficiaryViewModel
import com.urbank.app.ui.bills.BillPaymentViewModel
import com.urbank.app.ui.cards.CardViewModel
import com.urbank.app.ui.chatbot.ChatbotViewModel
import com.urbank.app.ui.deposit.DepositViewModel
import com.urbank.app.ui.fx.FxRateViewModel
import com.urbank.app.ui.history.TransactionHistoryViewModel
import com.urbank.app.ui.home.HomeViewModel
import com.urbank.app.ui.lifestyle.cinema.CinemaBookingViewModel
import com.urbank.app.ui.lifestyle.flights.FlightBookingViewModel
import com.urbank.app.ui.lifestyle.hotels.HotelBookingViewModel
import com.urbank.app.ui.lifestyle.shop.ShopViewModel
import com.urbank.app.ui.loan.LoanCalculatorViewModel
import com.urbank.app.ui.navigation.BranchLocatorViewModel
import com.urbank.app.ui.notifications.NotificationViewModel
import com.urbank.app.ui.officer.OfficerViewModel
import com.urbank.app.ui.profile.ProfileViewModel
import com.urbank.app.ui.qr.MyQrViewModel
import com.urbank.app.ui.rewards.RewardsViewModel
import com.urbank.app.ui.savings.SavingsViewModel
import com.urbank.app.ui.scheduled.ScheduledTransferViewModel
import com.urbank.app.ui.security.SecurityCenterViewModel
import com.urbank.app.ui.splitbill.SplitBillViewModel
import com.urbank.app.ui.transfer.TransferViewModel
import com.urbank.app.ui.wealth.WealthViewModel
import com.urbank.app.ui.withdraw.WithdrawViewModel
import kotlinx.coroutines.flow.firstOrNull

class ViewModelFactory(
    private val container: AppContainer,
    private val appContext: android.content.Context? = null,
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(LoginViewModel::class.java) -> {
                LoginViewModel(
                    authService = container.authService,
                    awaitDatabaseReady = { container.databaseReady.await() },
                    onCloudSync = { userId, username, password ->
                        val localUser = container.userDao.getById(userId)
                        val email = localUser?.email?.takeIf { it.isNotBlank() }
                            ?: if (username.contains("@")) username else "$username@urbank.vn"
                        container.cloudSyncService.ensureSignedIn(email, password)
                        container.cloudSyncService.syncRoomToCloud(container.database, userId)
                        container.cloudSyncService.syncFromCloudToRoom(container.database, userId)
                        val locationLabel = appContext?.let {
                            com.urbank.app.ui.common.LocationResolver.resolveLoginLocationLabel(it)
                        }
                        container.securityRepository.recordCurrentLoginSession(
                            userId = userId,
                            locationLabel = locationLabel,
                            isSuccess = true,
                        )
                        appContext?.let { ctx ->
                            val settings = container.securityRepository.observeSettings(userId).firstOrNull()
                            if (settings != null && !settings.biometricLoginEnabled) {
                                ctx.getSharedPreferences("urbank_auth_prefs", android.content.Context.MODE_PRIVATE)
                                    .edit()
                                    .putBoolean("biometric_login_enabled", false)
                                    .remove("biometric_enrolled_user_$userId")
                                    .apply()
                            }
                        }
                    },
                ) as T
            }
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                HomeViewModel(
                    repository = container.accountRepository,
                    sessionManager = container.sessionManager,
                    transactionRepository = container.transactionRepository,
                    notificationRepository = container.notificationRepository,
                    securityRepository = container.securityRepository,
                    userDao = container.userDao,
                    savingsRepository = container.savingsRepository,
                    cloudSyncService = container.cloudSyncService,
                ) as T
            }
            modelClass.isAssignableFrom(BranchLocatorViewModel::class.java) -> {
                BranchLocatorViewModel(
                    repository = container.branchNavigationRepository,
                    roadGraphRemoteSource = com.urbank.app.data.navigation.OsmRoadGraphRemoteSource(),
                ) as T
            }
            modelClass.isAssignableFrom(TransferViewModel::class.java) -> {
                TransferViewModel(
                    transactionService = container.transactionService,
                    accountRepository = container.accountRepository,
                    sessionManager = container.sessionManager,
                    otpService = container.otpService,
                    beneficiaryRepository = container.beneficiaryRepository,
                    externalBankDao = container.externalBankDao,
                    securityRepository = container.securityRepository,
                    simulatorService = container.simulatorService,
                    transactionRepository = container.transactionRepository,
                    userDao = container.userDao,
                    cardRepository = container.cardRepository,
                    loyaltyRepository = container.loyaltyRepository,
                ) as T
            }
            modelClass.isAssignableFrom(BillPaymentViewModel::class.java) -> {
                BillPaymentViewModel(
                    simulatorService = container.simulatorService,
                    accountRepository = container.accountRepository,
                    sessionManager = container.sessionManager,
                    otpService = container.otpService,
                    billDao = container.billDao,
                    securityRepository = container.securityRepository,
                    transactionRepository = container.transactionRepository,
                    cardRepository = container.cardRepository,
                ) as T
            }
            modelClass.isAssignableFrom(ChatbotViewModel::class.java) -> {
                ChatbotViewModel(
                    chatbotService = container.chatbotService,
                ) as T
            }
            modelClass.isAssignableFrom(AccountDetailViewModel::class.java) -> {
                AccountDetailViewModel(
                    accountService = container.accountService,
                    sessionManager = container.sessionManager,
                    transactionRepository = container.transactionRepository,
                    securityRepository = container.securityRepository,
                    userDao = container.userDao,
                ) as T
            }
            modelClass.isAssignableFrom(DepositViewModel::class.java) -> {
                DepositViewModel(
                    transactionService = container.transactionService,
                    accountRepository = container.accountRepository,
                    sessionManager = container.sessionManager,
                    securityRepository = container.securityRepository,
                    cardRepository = container.cardRepository,
                    otpService = container.otpService,
                    transactionRepository = container.transactionRepository,
                ) as T
            }
            modelClass.isAssignableFrom(WithdrawViewModel::class.java) -> {
                WithdrawViewModel(
                    transactionService = container.transactionService,
                    accountRepository = container.accountRepository,
                    sessionManager = container.sessionManager,
                    securityRepository = container.securityRepository,
                    otpService = container.otpService,
                    transactionRepository = container.transactionRepository,
                    cardRepository = container.cardRepository,
                ) as T
            }
            modelClass.isAssignableFrom(TransactionHistoryViewModel::class.java) -> {
                TransactionHistoryViewModel(
                    transactionRepository = container.transactionRepository,
                    accountRepository = container.accountRepository,
                    sessionManager = container.sessionManager,
                ) as T
            }
            modelClass.isAssignableFrom(OfficerViewModel::class.java) -> {
                OfficerViewModel(
                    officerCustomerService = container.officerCustomerService,
                    accountService = container.accountService,
                    accountRepository = container.accountRepository,
                    userDao = container.userDao,
                    sessionManager = container.sessionManager,
                    faceRecognitionService = container.faceRecognitionService,
                    securityRepository = container.securityRepository,
                    transactionRepository = container.transactionRepository,
                    notificationRepository = container.notificationRepository,
                    cloudSyncService = container.cloudSyncService,
                ) as T
            }
            modelClass.isAssignableFrom(FlightBookingViewModel::class.java) -> {
                FlightBookingViewModel(
                    lifestyleRepository = container.lifestyleRepository,
                    accountRepository = container.accountRepository,
                    sessionManager = container.sessionManager,
                    otpService = container.otpService,
                    securityRepository = container.securityRepository,
                    transactionRepository = container.transactionRepository,
                    cardRepository = container.cardRepository,
                ) as T
            }
            modelClass.isAssignableFrom(HotelBookingViewModel::class.java) -> {
                HotelBookingViewModel(
                    lifestyleRepository = container.lifestyleRepository,
                    accountRepository = container.accountRepository,
                    sessionManager = container.sessionManager,
                    otpService = container.otpService,
                    securityRepository = container.securityRepository,
                    transactionRepository = container.transactionRepository,
                ) as T
            }
            modelClass.isAssignableFrom(CinemaBookingViewModel::class.java) -> {
                CinemaBookingViewModel(
                    lifestyleRepository = container.lifestyleRepository,
                    accountRepository = container.accountRepository,
                    sessionManager = container.sessionManager,
                    otpService = container.otpService,
                    securityRepository = container.securityRepository,
                    transactionRepository = container.transactionRepository,
                ) as T
            }
            modelClass.isAssignableFrom(ShopViewModel::class.java) -> {
                ShopViewModel(
                    lifestyleRepository = container.lifestyleRepository,
                    accountRepository = container.accountRepository,
                    sessionManager = container.sessionManager,
                    otpService = container.otpService,
                    securityRepository = container.securityRepository,
                    transactionRepository = container.transactionRepository,
                ) as T
            }
            modelClass.isAssignableFrom(MyQrViewModel::class.java) -> {
                MyQrViewModel(
                    accountRepository = container.accountRepository,
                    sessionManager = container.sessionManager,
                    securityRepository = container.securityRepository,
                ) as T
            }
            modelClass.isAssignableFrom(CardViewModel::class.java) -> {
                CardViewModel(
                    cardRepository = container.cardRepository,
                    accountRepository = container.accountRepository,
                    sessionManager = container.sessionManager,
                    securityRepository = container.securityRepository,
                ) as T
            }
            modelClass.isAssignableFrom(NotificationViewModel::class.java) -> {
                NotificationViewModel(
                    notificationRepository = container.notificationRepository,
                    sessionManager = container.sessionManager,
                ) as T
            }
            modelClass.isAssignableFrom(SpendingAnalyticsViewModel::class.java) -> {
                SpendingAnalyticsViewModel(
                    transactionRepository = container.transactionRepository,
                    accountRepository = container.accountRepository,
                    sessionManager = container.sessionManager,
                    savingsRepository = container.savingsRepository,
                    securityRepository = container.securityRepository,
                ) as T
            }
            modelClass.isAssignableFrom(SavingsViewModel::class.java) -> {
                SavingsViewModel(
                    savingsRepository = container.savingsRepository,
                    accountRepository = container.accountRepository,
                    sessionManager = container.sessionManager,
                    otpService = container.otpService,
                    securityRepository = container.securityRepository,
                    transactionRepository = container.transactionRepository,
                ) as T
            }
            modelClass.isAssignableFrom(RewardsViewModel::class.java) -> {
                RewardsViewModel(
                    loyaltyRepository = container.loyaltyRepository,
                    accountRepository = container.accountRepository,
                    sessionManager = container.sessionManager,
                ) as T
            }
            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> {
                ProfileViewModel(
                    sessionManager = container.sessionManager,
                    userDao = container.userDao,
                    securityRepository = container.securityRepository,
                    cloudSyncService = container.cloudSyncService,
                ) as T
            }
            modelClass.isAssignableFrom(BeneficiaryViewModel::class.java) -> {
                BeneficiaryViewModel(
                    beneficiaryRepository = container.beneficiaryRepository,
                    sessionManager = container.sessionManager,
                ) as T
            }
            modelClass.isAssignableFrom(LoanCalculatorViewModel::class.java) -> {
                LoanCalculatorViewModel() as T
            }
            modelClass.isAssignableFrom(FxRateViewModel::class.java) -> {
                FxRateViewModel() as T
            }
            modelClass.isAssignableFrom(SplitBillViewModel::class.java) -> {
                SplitBillViewModel(
                    beneficiaryRepository = container.beneficiaryRepository,
                    sessionManager = container.sessionManager,
                    splitBillRepository = container.splitBillRepository,
                    notificationRepository = container.notificationRepository,
                    transactionRepository = container.transactionRepository,
                    accountRepository = container.accountRepository,
                ) as T
            }
            modelClass.isAssignableFrom(ScheduledTransferViewModel::class.java) -> {
                ScheduledTransferViewModel(
                    accountRepository = container.accountRepository,
                    beneficiaryRepository = container.beneficiaryRepository,
                    sessionManager = container.sessionManager,
                    scheduledTransferRepository = container.scheduledTransferRepository,
                    transactionService = container.transactionService,
                    simulatorService = container.simulatorService,
                ) as T
            }
            modelClass.isAssignableFrom(SecurityCenterViewModel::class.java) -> {
                SecurityCenterViewModel(
                    securityRepository = container.securityRepository,
                    cardRepository = container.cardRepository,
                    notificationRepository = container.notificationRepository,
                    sessionManager = container.sessionManager,
                ) as T
            }
            modelClass.isAssignableFrom(WealthViewModel::class.java) -> {
                WealthViewModel(
                    wealthRepository = container.wealthRepository,
                    accountRepository = container.accountRepository,
                    transactionService = container.transactionService,
                    sessionManager = container.sessionManager,
                    securityRepository = container.securityRepository,
                    otpService = container.otpService,
                    transactionRepository = container.transactionRepository,
                ) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
