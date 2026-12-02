package com.mebanking.app.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import com.mebanking.app.data.local.AppDatabase
import com.mebanking.app.data.local.dao.AccountDao
import com.mebanking.app.data.local.dao.BillDao
import com.mebanking.app.data.local.dao.BranchDao
import com.mebanking.app.data.local.dao.ChatIntentDao
import com.mebanking.app.data.local.dao.ExternalBankDao
import com.mebanking.app.data.local.dao.OtpCodeDao
import com.mebanking.app.data.local.dao.TransactionDao
import com.mebanking.app.data.local.dao.UserDao
import com.mebanking.app.data.local.security.PasswordHasher
import com.mebanking.app.data.local.seed.DatabaseSeeder
import com.mebanking.app.data.navigation.RoadGraphLoader
import com.mebanking.app.data.remote.FirebaseCloudSyncService
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.AuthRepository
import com.mebanking.app.data.repository.BeneficiaryRepository
import com.mebanking.app.data.repository.BranchNavigationRepository
import com.mebanking.app.data.repository.CardRepository
import com.mebanking.app.data.repository.ChatbotRepository
import com.mebanking.app.data.repository.DefaultAccountRepository
import com.mebanking.app.data.repository.DefaultAuthRepository
import com.mebanking.app.data.repository.DefaultBeneficiaryRepository
import com.mebanking.app.data.repository.DefaultCardRepository
import com.mebanking.app.data.repository.DefaultChatbotRepository
import com.mebanking.app.data.repository.DefaultLoyaltyRepository
import com.mebanking.app.data.repository.DefaultNotificationRepository
import com.mebanking.app.data.repository.DefaultSavingsRepository
import com.mebanking.app.data.repository.DefaultScheduledTransferRepository
import com.mebanking.app.data.repository.DefaultSecurityRepository
import com.mebanking.app.data.repository.DefaultSimulatorRepository
import com.mebanking.app.data.repository.DefaultSplitBillRepository
import com.mebanking.app.data.repository.DefaultTransactionRepository
import com.mebanking.app.data.repository.DefaultWealthRepository
import com.mebanking.app.data.repository.LoyaltyRepository
import com.mebanking.app.data.repository.NotificationRepository
import com.mebanking.app.data.repository.SavingsRepository
import com.mebanking.app.data.repository.ScheduledTransferRepository
import com.mebanking.app.data.repository.SecurityRepository
import com.mebanking.app.data.repository.SimulatorRepository
import com.mebanking.app.data.repository.SplitBillRepository
import com.mebanking.app.data.repository.TransactionRepository
import com.mebanking.app.data.repository.WealthRepository
import com.mebanking.app.data.repository.lifestyle.DefaultLifestyleRepository
import com.mebanking.app.data.repository.lifestyle.LifestyleRepository
import com.mebanking.app.domain.service.AccountService
import com.mebanking.app.domain.service.AuthService
import com.mebanking.app.domain.service.ChatbotService
import com.mebanking.app.domain.service.CoreBankingOperations
import com.mebanking.app.domain.service.DefaultAccountService
import com.mebanking.app.domain.service.DefaultAuthService
import com.mebanking.app.domain.service.DefaultChatbotService
import com.mebanking.app.domain.service.DefaultFaceRecognitionService
import com.mebanking.app.domain.service.DefaultOfficerCustomerService
import com.mebanking.app.domain.service.DefaultOtpService
import com.mebanking.app.domain.service.DefaultSessionManager
import com.mebanking.app.domain.service.DefaultSimulatorService
import com.mebanking.app.domain.service.DefaultTransactionAuthenticationPolicy
import com.mebanking.app.domain.service.DefaultTransactionService
import com.mebanking.app.domain.service.FaceRecognitionService
import com.mebanking.app.domain.service.OfficerCustomerService
import com.mebanking.app.domain.service.OtpService
import com.mebanking.app.domain.service.SecurityPolicyEngine
import com.mebanking.app.domain.service.SessionManager
import com.mebanking.app.domain.service.SimulatorService
import com.mebanking.app.domain.service.TransactionAuthenticationPolicy
import com.mebanking.app.domain.service.TransactionService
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

    /**
     * Seeds the offline demo fixtures exactly like the E2E harness. The login
     * screen awaits this before authenticating so a cold first launch cannot
     * race the fixture insert on the IO dispatcher.
     */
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
        DefaultSessionManager(authRepository = authRepository, passwordHasher = passwordHasher)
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
        )
    }

    override val viewModelFactory: ViewModelProvider.Factory by lazy {
        ViewModelFactory(this, context.applicationContext)
    }
}
