package com.urbank.app.di

import androidx.lifecycle.ViewModelProvider
import com.urbank.app.data.local.AppDatabase
import kotlinx.coroutines.Deferred
import com.urbank.app.data.local.dao.AccountDao
import com.urbank.app.data.local.dao.BillDao
import com.urbank.app.data.local.dao.BranchDao
import com.urbank.app.data.local.dao.ChatIntentDao
import com.urbank.app.data.local.dao.ExternalBankDao
import com.urbank.app.data.local.dao.OtpCodeDao
import com.urbank.app.data.local.dao.TransactionDao
import com.urbank.app.data.local.dao.UserDao
import com.urbank.app.data.local.security.PasswordHasher
import com.urbank.app.data.remote.FirebaseCloudSyncService
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.data.repository.AuthRepository
import com.urbank.app.data.repository.BeneficiaryRepository
import com.urbank.app.data.repository.BranchNavigationRepository
import com.urbank.app.data.repository.CardRepository
import com.urbank.app.data.repository.ChatbotRepository
import com.urbank.app.data.repository.LoyaltyRepository
import com.urbank.app.data.repository.NotificationRepository
import com.urbank.app.data.repository.SavingsRepository
import com.urbank.app.data.repository.ScheduledTransferRepository
import com.urbank.app.data.repository.SecurityRepository
import com.urbank.app.data.repository.SimulatorRepository
import com.urbank.app.data.repository.SplitBillRepository
import com.urbank.app.data.repository.TransactionRepository
import com.urbank.app.data.repository.WealthRepository
import com.urbank.app.data.repository.lifestyle.LifestyleRepository
import com.urbank.app.domain.service.AccountService
import com.urbank.app.domain.service.AuthService
import com.urbank.app.domain.service.ChatbotService
import com.urbank.app.domain.service.CoreBankingOperations
import com.urbank.app.domain.service.FaceRecognitionService
import com.urbank.app.domain.service.OfficerCustomerService
import com.urbank.app.domain.service.SecurityPolicyEngine
import com.urbank.app.domain.service.SessionManager
import com.urbank.app.domain.service.SimulatorService
import com.urbank.app.domain.service.TransactionAuthenticationPolicy
import com.urbank.app.domain.service.TransactionService

interface AppContainer {
    val database: AppDatabase
    /** Completes once offline demo fixtures have been seeded idempotently. */
    val databaseReady: Deferred<Unit>
    val accountDao: AccountDao
    val userDao: UserDao
    val transactionDao: TransactionDao
    val billDao: BillDao
    val externalBankDao: ExternalBankDao
    val branchDao: BranchDao
    val chatIntentDao: ChatIntentDao
    val otpCodeDao: OtpCodeDao
    val passwordHasher: PasswordHasher

    val accountRepository: AccountRepository
    val authRepository: AuthRepository
    val transactionRepository: TransactionRepository
    val simulatorRepository: SimulatorRepository
    val branchNavigationRepository: BranchNavigationRepository
    val chatbotRepository: ChatbotRepository
    val lifestyleRepository: LifestyleRepository
    val cardRepository: CardRepository
    val notificationRepository: NotificationRepository
    val wealthRepository: WealthRepository
    val savingsRepository: SavingsRepository
    val loyaltyRepository: LoyaltyRepository
    val securityRepository: SecurityRepository
    val beneficiaryRepository: BeneficiaryRepository
    val scheduledTransferRepository: ScheduledTransferRepository
    val splitBillRepository: SplitBillRepository

    val sessionManager: SessionManager
    val authService: AuthService
    val officerCustomerService: OfficerCustomerService
    val accountService: AccountService
    val faceRecognitionService: FaceRecognitionService
    val transactionService: TransactionService
    val simulatorService: SimulatorService
    val chatbotService: ChatbotService
    val authenticationPolicy: TransactionAuthenticationPolicy
    val otpService: com.urbank.app.domain.service.OtpService
    val cloudSyncService: FirebaseCloudSyncService
    val securityPolicyEngine: SecurityPolicyEngine
    val coreBankingOperations: CoreBankingOperations

    val viewModelFactory: ViewModelProvider.Factory
}
