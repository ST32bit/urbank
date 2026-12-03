package com.urbank.app.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import com.urbank.app.data.local.AppDatabase
import com.urbank.app.data.local.dao.AccountDao
import com.urbank.app.data.local.dao.BillDao
import com.urbank.app.data.local.dao.BranchDao
import com.urbank.app.data.local.dao.ChatIntentDao
import com.urbank.app.data.local.dao.ExternalBankDao
import com.urbank.app.data.local.dao.OtpCodeDao
import com.urbank.app.data.local.dao.TransactionDao
import com.urbank.app.data.local.dao.UserDao
import com.urbank.app.data.local.security.PasswordHasher
import com.urbank.app.data.local.seed.DatabaseSeeder
import com.urbank.app.data.navigation.RoadGraphLoader
import com.urbank.app.data.remote.FirebaseCloudSyncService
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.data.repository.AuthRepository
import com.urbank.app.data.repository.BeneficiaryRepository
import com.urbank.app.data.repository.BranchNavigationRepository
import com.urbank.app.data.repository.CardRepository
import com.urbank.app.data.repository.ChatbotRepository
import com.urbank.app.data.repository.DefaultAccountRepository
import com.urbank.app.data.repository.DefaultAuthRepository
import com.urbank.app.data.repository.DefaultBeneficiaryRepository
import com.urbank.app.data.repository.DefaultCardRepository
import com.urbank.app.data.repository.DefaultChatbotRepository
import com.urbank.app.data.repository.DefaultLoyaltyRepository
import com.urbank.app.data.repository.DefaultNotificationRepository
import com.urbank.app.data.repository.DefaultSavingsRepository
import com.urbank.app.data.repository.DefaultScheduledTransferRepository
import com.urbank.app.data.repository.DefaultSecurityRepository
import com.urbank.app.data.repository.DefaultSimulatorRepository
import com.urbank.app.data.repository.DefaultSplitBillRepository
import com.urbank.app.data.repository.DefaultTransactionRepository
import com.urbank.app.data.repository.DefaultWealthRepository
import com.urbank.app.data.repository.LoyaltyRepository
import com.urbank.app.data.repository.NotificationRepository
import com.urbank.app.data.repository.SavingsRepository
import com.urbank.app.data.repository.ScheduledTransferRepository
import com.urbank.app.data.repository.SecurityRepository
import com.urbank.app.data.repository.SimulatorRepository
import com.urbank.app.data.repository.SplitBillRepository
import com.urbank.app.data.repository.TransactionRepository
import com.urbank.app.data.repository.WealthRepository
import com.urbank.app.data.repository.lifestyle.DefaultLifestyleRepository
import com.urbank.app.data.repository.lifestyle.LifestyleRepository
import com.urbank.app.domain.service.AccountService
import com.urbank.app.domain.service.AuthService
import com.urbank.app.domain.service.ChatbotService
import com.urbank.app.domain.service.CoreBankingOperations
import com.urbank.app.domain.service.DefaultAccountService
import com.urbank.app.domain.service.DefaultAuthService
import com.urbank.app.domain.service.DefaultChatbotService
import com.urbank.app.domain.service.DefaultFaceRecognitionService
import com.urbank.app.domain.service.DefaultOfficerCustomerService
import com.urbank.app.domain.service.DefaultOtpService
import com.urbank.app.domain.service.DefaultSessionManager
import com.urbank.app.domain.service.DefaultSimulatorService
import com.urbank.app.domain.service.DefaultTransactionAuthenticationPolicy
import com.urbank.app.domain.service.DefaultTransactionService
import com.urbank.app.domain.service.FaceRecognitionService
import com.urbank.app.domain.service.OfficerCustomerService
import com.urbank.app.domain.service.OtpService
import com.urbank.app.domain.service.SecurityPolicyEngine
import com.urbank.app.domain.service.SessionManager
import com.urbank.app.domain.service.SimulatorService
import com.urbank.app.domain.service.TransactionAuthenticationPolicy
import com.urbank.app.domain.service.TransactionService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async

class DefaultAppContainer(
    private val context: Context,
) : AppContainer {

    private val initializationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val database: AppDatabase by lazy {
        AppDatabase.buildDatabase(context)
    }

    override val databaseReady: Deferred<Unit> = initializationScope.async {
        DatabaseSeeder.seed(database)
        branchNavigationRepository.seedExtendedDemoLocations()
        if (database.securityDao().getProfile(1L) == null) {
            beneficiaryRepository.seedDefaultsIfEmpty(1L)
            cardRepository.seedDefaultsIfEmpty(1L)
            notificationRepository.seedDefaultsIfEmpty(1L)
            savingsRepository.seedDefaultsIfEmpty(1L)
            wealthRepository.seedDefaultsIfEmpty(1L)
            loyaltyRepository.seedDefaultsIfEmpty(1L)
            scheduledTransferRepository.seedDefaultsIfEmpty(1L)
            splitBillRepository.seedDefaultsIfEmpty(1L)
            securityRepository.seedDefaultsIfEmpty(1L)
        }
    }

    override val accountDao: AccountDao by lazy { database.accountDao() }
    override val userDao: UserDao by lazy { database.userDao() }
    override val transactionDao: TransactionDao by lazy { database.transactionDao() }
    override val billDao: BillDao by lazy { database.billDao() }
    override val externalBankDao: ExternalBankDao by lazy { database.externalBankDao() }
    override val branchDao: BranchDao by lazy { database.branchDao() }
    override val chatIntentDao: ChatIntentDao by lazy { database.chatIntentDao() }
    override val otpCodeDao: OtpCodeDao by lazy { database.otpCodeDao() }

    override val passwordHasher: PasswordHasher = PasswordHasher

    override val accountRepository: AccountRepository by lazy {
        DefaultAccountRepository(accountDao)
    }

    override val branchNavigationRepository: BranchNavigationRepository by lazy {
        BranchNavigationRepository(
            branchDao = branchDao,
            roadGraphLoader = RoadGraphLoader(context),
        )
    }

    override val authRepository: AuthRepository by lazy {
        DefaultAuthRepository(userDao)
    }

    override val sessionManager: SessionManager by lazy {
        DefaultSessionManager(
            authRepository = authRepository,
            passwordHasher = passwordHasher,
            lockoutPrefs = context.getSharedPreferences("urbank_auth_prefs", Context.MODE_PRIVATE),
        )
    }

    override val authService: AuthService by lazy {
        DefaultAuthService(
            sessionManager = sessionManager,
            authRepository = authRepository,
            passwordHasher = passwordHasher,
            onMissingUserLookup = { username ->
                cloudSyncService.pullUserByUsernameFromCloud(database, username)
            },
        )
    }

    override val officerCustomerService: OfficerCustomerService by lazy {
        DefaultOfficerCustomerService(
            userDao = userDao,
            accountDao = accountDao,
            sessionManager = sessionManager,
            passwordHasher = passwordHasher,
            database = database,
            transactionDao = transactionDao,
            cloudSyncService = cloudSyncService,
        )
    }

    override val accountService: AccountService by lazy {
        DefaultAccountService(
            accountRepository = accountRepository,
            sessionManager = sessionManager,
        )
    }

    override val faceRecognitionService: FaceRecognitionService by lazy {
        DefaultFaceRecognitionService(context = context)
    }

    override val transactionRepository: TransactionRepository by lazy {
        DefaultTransactionRepository(
            transactionDao = transactionDao,
            accountDao = accountDao,
            database = database,
            notificationDao = database.notificationDao(),
        )
    }

    override val simulatorRepository: SimulatorRepository by lazy {
        DefaultSimulatorRepository(
            externalBankDao = externalBankDao,
            billDao = billDao,
            accountDao = accountDao,
            transactionDao = transactionDao,
            database = database,
            cloudSyncService = cloudSyncService,
        )
    }

    override val chatbotRepository: ChatbotRepository by lazy {
        DefaultChatbotRepository(
            chatIntentDao = chatIntentDao,
        )
    }

    override val lifestyleRepository: LifestyleRepository by lazy {
        DefaultLifestyleRepository(
            flightDao = database.flightDao(),
            hotelDao = database.hotelDao(),
            cinemaDao = database.cinemaDao(),
            shopDao = database.shopDao(),
            accountDao = accountDao,
            transactionDao = transactionDao,
            notificationRepository = notificationRepository,
            loyaltyRepository = loyaltyRepository,
            securityRepository = securityRepository,
            cardRepository = cardRepository,
        )
    }

    override val cardRepository: CardRepository by lazy {
        DefaultCardRepository(
            bankCardDao = database.bankCardDao(),
            notificationRepository = notificationRepository,
            cloudSyncService = cloudSyncService,
        )
    }

    override val notificationRepository: NotificationRepository by lazy {
        DefaultNotificationRepository(
            notificationDao = database.notificationDao(),
            cloudSyncService = cloudSyncService,
        )
    }

    override val wealthRepository: WealthRepository by lazy {
        DefaultWealthRepository(
            notificationRepository = notificationRepository,
            wealthDao = database.wealthDao(),
        )
    }

    override val savingsRepository: SavingsRepository by lazy {
        DefaultSavingsRepository(
            accountRepository = accountRepository,
            notificationRepository = notificationRepository,
            savingsDao = database.savingsDao(),
            transactionDao = transactionDao,
            database = database,
            loyaltyRepository = loyaltyRepository,
        )
    }

    override val loyaltyRepository: LoyaltyRepository by lazy {
        DefaultLoyaltyRepository(
            accountRepository = accountRepository,
            notificationRepository = notificationRepository,
            loyaltyDao = database.loyaltyDao(),
            transactionDao = transactionDao,
            database = database,
        )
    }

    override val securityRepository: SecurityRepository by lazy {
        DefaultSecurityRepository(
            notificationRepository = notificationRepository,
            securityDao = database.securityDao(),
            cardRepository = cardRepository,
            cloudSyncService = cloudSyncService,
            faceRecognitionService = faceRecognitionService,
            userDao = userDao,
            transactionDao = transactionDao,
            accountDao = accountDao,
        )
    }

    override val beneficiaryRepository: BeneficiaryRepository by lazy {
        DefaultBeneficiaryRepository(
            beneficiaryDao = database.beneficiaryDao(),
        )
    }

    override val scheduledTransferRepository: ScheduledTransferRepository by lazy {
        DefaultScheduledTransferRepository(
            dao = database.scheduledTransferDao(),
        )
    }

    override val splitBillRepository: SplitBillRepository by lazy {
        DefaultSplitBillRepository(
            dao = database.splitBillDao(),
        )
    }

    override val authenticationPolicy: TransactionAuthenticationPolicy by lazy {
        DefaultTransactionAuthenticationPolicy(
            faceRecognitionService = faceRecognitionService,
            dailyCumulativeSpentProvider = { uid ->
                database.securityDao().getProfile(uid)?.dailySpentToday ?: 0L
            },
        )
    }

    override val cloudSyncService: FirebaseCloudSyncService by lazy {
        FirebaseCloudSyncService(context)
    }

    override val securityPolicyEngine: SecurityPolicyEngine by lazy {
        SecurityPolicyEngine(
            userDao = userDao,
            securityDao = database.securityDao(),
        )
    }

    override val coreBankingOperations: CoreBankingOperations by lazy {
        CoreBankingOperations(
            database = database,
            accountDao = accountDao,
            transactionDao = transactionDao,
            notificationDao = database.notificationDao(),
            userDao = userDao,
            securityPolicyEngine = securityPolicyEngine,
        )
    }

    override val transactionService: TransactionService by lazy {
        DefaultTransactionService(
            transactionRepository = transactionRepository,
            accountRepository = accountRepository,
            accountDao = accountDao,
            transactionDao = transactionDao,
            authenticationPolicy = authenticationPolicy,
            sessionManager = sessionManager,
            notificationRepository = notificationRepository,
            loyaltyRepository = loyaltyRepository,
            securityRepository = securityRepository,
            cloudSyncService = cloudSyncService,
        )
    }

    override val simulatorService: SimulatorService by lazy {
        DefaultSimulatorService(
            simulatorRepository = simulatorRepository,
            accountRepository = accountRepository,
            authenticationPolicy = authenticationPolicy,
            sessionManager = sessionManager,
            notificationRepository = notificationRepository,
            loyaltyRepository = loyaltyRepository,
            securityRepository = securityRepository,
        )
    }

    override val otpService: OtpService by lazy {
        DefaultOtpService(
            otpCodeDao = otpCodeDao,
            passwordHasher = passwordHasher,
        )
    }

    override val chatbotService: ChatbotService by lazy {
        DefaultChatbotService(
            chatbotRepository = chatbotRepository,
            accountRepository = accountRepository,
            sessionManager = sessionManager,
            savingsRepository = savingsRepository,
            bankConfigPrefs = context.getSharedPreferences("urbank_bank_config", android.content.Context.MODE_PRIVATE),
        )
    }

    override val viewModelFactory: ViewModelProvider.Factory by lazy {
        ViewModelFactory(this, context.applicationContext)
    }
}
