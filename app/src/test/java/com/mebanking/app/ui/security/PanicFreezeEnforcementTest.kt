package com.mebanking.app.ui.security

import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.DefaultNotificationRepository
import com.mebanking.app.data.repository.DefaultSecurityRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.ReconciliationReport
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.SessionState
import com.mebanking.app.domain.model.TransactionResult
import com.mebanking.app.domain.model.TransferRequest
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.service.SessionManager
import com.mebanking.app.domain.service.TransactionAuthenticationPolicy
import com.mebanking.app.domain.service.TransactionService
import com.mebanking.app.ui.transfer.TransferViewModel
import com.mebanking.app.ui.withdraw.WithdrawViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PanicFreezeEnforcementTest {

    private val testDispatcher = StandardTestDispatcher()
    private val testSession = UserSession(
        userId = 1L,
        username = "customer1",
        role = Role.CUSTOMER,
        fullName = "Nguyễn Văn Khách",
    )

    private lateinit var securityRepository: DefaultSecurityRepository
    private lateinit var accountRepository: FakeAccountRepository
    private lateinit var transactionService: RecordingTransactionService
    private lateinit var sessionManager: FakeSessionManager

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        securityRepository = DefaultSecurityRepository(DefaultNotificationRepository())
        accountRepository = FakeAccountRepository()
        transactionService = RecordingTransactionService()
        sessionManager = FakeSessionManager(testSession)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun transferSubmit_whenPanicFreezeActive_blocksTransaction() = runTest {
        securityRepository.activatePanicFreeze(testSession.userId)
        val viewModel = TransferViewModel(
            transactionService = transactionService,
            accountRepository = accountRepository,
            sessionManager = sessionManager,
            securityRepository = securityRepository,
        )
        advanceUntilIdle()

        viewModel.onToAccountNumberChanged("100123456790")
        viewModel.onAmountChanged("500000")
        viewModel.submit()
        advanceUntilIdle()

        val error = viewModel.uiState.value.errorMessage
        assertNotNull(error)
        assertTrue(error!!.contains("Panic Freeze"))
        assertFalse(transactionService.transferCalled)
    }

    @Test
    fun withdrawSubmit_whenPanicFreezeActive_blocksTransaction() = runTest {
        securityRepository.activatePanicFreeze(testSession.userId)
        val viewModel = WithdrawViewModel(
            transactionService = transactionService,
            accountRepository = accountRepository,
            sessionManager = sessionManager,
            securityRepository = securityRepository,
        )
        advanceUntilIdle()

        viewModel.onAmountChanged("500000")
        viewModel.submit()
        advanceUntilIdle()

        val error = viewModel.uiState.value.errorMessage
        assertNotNull(error)
        assertTrue(error!!.contains("Panic Freeze"))
        assertFalse(transactionService.withdrawCalled)
    }

    private class FakeAccountRepository : AccountRepository {
        private val accounts = listOf(
            Account(
                id = 1L,
                userId = 1L,
                accountNumber = "100123456789",
                accountType = AccountType.CHECKING,
                balance = 50_000_000L,
                status = "ACTIVE",
            ),
            Account(
                id = 2L,
                userId = 2L,
                accountNumber = "100123456790",
                accountType = AccountType.CHECKING,
                balance = 10_000_000L,
                status = "ACTIVE",
            ),
        )

        override fun observeAccountsByUserId(userId: Long): Flow<List<Account>> =
            flowOf(accounts.filter { it.userId == userId })

        override fun observeAllAccounts(): Flow<List<Account>> = flowOf(accounts)
        override suspend fun getAccountById(id: Long): Account? = accounts.firstOrNull { it.id == id }
        override suspend fun getAccountByNumber(accountNumber: String): Account? =
            accounts.firstOrNull { it.accountNumber == accountNumber }
        override suspend fun getAccountsByUserIdSync(userId: Long): List<Account> =
            accounts.filter { it.userId == userId }
        override suspend fun getAllAccountsSync(): List<Account> = accounts
        override suspend fun createAccount(account: Account): Long = 0L
        override suspend fun updateAccount(account: Account): Int = 0
        override suspend fun count(): Int = accounts.size
        override suspend fun getAccounts(): List<com.mebanking.app.data.model.Account> = emptyList()
        override suspend fun getAccount(id: String): com.mebanking.app.data.model.Account =
            throw UnsupportedOperationException("Not used")
    }

    private class RecordingTransactionService : TransactionService {
        var transferCalled = false
        var withdrawCalled = false

        override var authenticationPolicy: TransactionAuthenticationPolicy
            get() = throw UnsupportedOperationException("Not used")
            set(_) {}

        override suspend fun executeTransfer(request: TransferRequest, session: UserSession): Result<TransactionResult> {
            transferCalled = true
            return Result.failure(UnsupportedOperationException("Should not be reached"))
        }

        override suspend fun executeDeposit(
            accountId: Long,
            amount: Long,
            idempotencyKey: String,
            session: UserSession,
        ): Result<TransactionResult> = Result.failure(UnsupportedOperationException("Not used"))

        override suspend fun executeWithdrawal(
            accountId: Long,
            amount: Long,
            idempotencyKey: String,
            session: UserSession,
        ): Result<TransactionResult> {
            withdrawCalled = true
            return Result.failure(UnsupportedOperationException("Should not be reached"))
        }

        override suspend fun reconcileLedger(accountId: Long): Result<ReconciliationReport> =
            Result.failure(UnsupportedOperationException("Not used"))
    }

    private class FakeSessionManager(initialSession: UserSession?) : SessionManager {
        private val _sessionState = MutableStateFlow<SessionState>(
            if (initialSession != null) SessionState.Authenticated(initialSession)
            else SessionState.Unauthenticated,
        )
        override val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()
        override val currentSession: UserSession?
            get() = (_sessionState.value as? SessionState.Authenticated)?.user

        override suspend fun login(username: String, password: CharSequence): Result<UserSession> =
            Result.failure(UnsupportedOperationException("Not used"))
        override fun startSession(session: UserSession) {
            _sessionState.value = SessionState.Authenticated(session)
        }
        override fun expireSession() {
            _sessionState.value = SessionState.Unauthenticated
        }
        override fun logout() {
            _sessionState.value = SessionState.Unauthenticated
        }
        override fun reset() {
            _sessionState.value = SessionState.Unauthenticated
        }
    }
}
