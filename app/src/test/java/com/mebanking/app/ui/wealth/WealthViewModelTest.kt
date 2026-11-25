package com.mebanking.app.ui.wealth

import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.DefaultNotificationRepository
import com.mebanking.app.data.repository.DefaultSecurityRepository
import com.mebanking.app.data.repository.DefaultWealthRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.ReconciliationReport
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.SessionState
import com.mebanking.app.domain.model.TransactionResult
import com.mebanking.app.domain.model.TransactionStatus
import com.mebanking.app.domain.model.TransferRequest
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.service.SessionManager
import com.mebanking.app.domain.service.TransactionAuthenticationPolicy
import com.mebanking.app.domain.service.TransactionService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WealthViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val testSession = UserSession(
        userId = 1L,
        username = "customer1",
        role = Role.CUSTOMER,
        fullName = "Nguyễn Văn Khách",
    )

    private lateinit var wealthRepository: DefaultWealthRepository
    private lateinit var accountRepository: FakeAccountRepository
    private lateinit var transactionService: FakeTransactionService
    private lateinit var securityRepository: DefaultSecurityRepository
    private lateinit var viewModel: WealthViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val notifRepo = DefaultNotificationRepository()
        wealthRepository = DefaultWealthRepository(notifRepo)
        accountRepository = FakeAccountRepository()
        transactionService = FakeTransactionService(accountRepository)
        securityRepository = DefaultSecurityRepository(notifRepo)
        viewModel = WealthViewModel(
            wealthRepository = wealthRepository,
            accountRepository = accountRepository,
            transactionService = transactionService,
            sessionManager = FakeSessionManager(testSession),
            securityRepository = securityRepository,
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_computesNetWorthAndSeedHoldings() = runTest {
        advanceUntilIdle()
        val state = viewModel.uiState.value
        // Checking 50M + Saving 100M = 150M; Seed holdings: 27.125M + 15.45M = 42.575M
        assertEquals(150_000_000L, state.totalCashAndSavings)
        assertEquals(42_575_000L, state.totalPortfolioValue)
        assertEquals(192_575_000L, state.totalNetWorth)
        assertEquals(2_575_000L, state.totalProfit)
        assertEquals(4, state.products.size)
    }

    @Test
    fun confirmInvest_validAmount_addsHoldingAndDebitsChecking() = runTest {
        advanceUntilIdle()
        val product = viewModel.uiState.value.products.first { it.ticker == "SJC9999" }

        viewModel.openInvestDialog(product)
        viewModel.onInvestAmountChanged("5000000")
        viewModel.confirmInvest()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.selectedProductForInvest)
        assertEquals(3, state.holdings.size)
        assertEquals(45_000_000L, state.checkingAccount?.balance)
        assertNotNull(state.userMessage)
    }

    @Test
    fun confirmInvest_whenPanicFreezeActive_blocksInvestment() = runTest {
        advanceUntilIdle()
        securityRepository.activatePanicFreeze(testSession.userId)
        val product = viewModel.uiState.value.products.first()

        viewModel.openInvestDialog(product)
        viewModel.onInvestAmountChanged("5000000")
        viewModel.confirmInvest()
        advanceUntilIdle()

        val error = viewModel.uiState.value.errorMessage
        assertNotNull(error)
        assertTrue(error!!.contains("Panic Freeze"))
        assertEquals(2, viewModel.uiState.value.holdings.size)
    }

    @Test
    fun redeemHolding_creditsCheckingAndRemovesHolding() = runTest {
        advanceUntilIdle()
        val holding = viewModel.uiState.value.holdings.first()
        val expectedPayout = holding.currentValue

        viewModel.redeemHolding(holding)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.holdings.size)
        assertEquals(50_000_000L + expectedPayout, state.checkingAccount?.balance)
        assertNotNull(state.userMessage)
    }

    private class FakeAccountRepository : AccountRepository {
        private val accountsFlow = MutableStateFlow(
            listOf(
                Account(1L, 1L, "100123456789", AccountType.CHECKING, 50_000_000L, status = "ACTIVE"),
                Account(2L, 1L, "200123456789", AccountType.SAVING, 100_000_000L, status = "ACTIVE"),
            )
        )

        override fun observeAccountsByUserId(userId: Long): Flow<List<Account>> =
            accountsFlow.map { list -> list.filter { it.userId == userId } }

        override fun observeAllAccounts(): Flow<List<Account>> = accountsFlow
        override suspend fun getAccountById(id: Long): Account? = accountsFlow.value.firstOrNull { it.id == id }
        override suspend fun getAccountByNumber(accountNumber: String): Account? =
            accountsFlow.value.firstOrNull { it.accountNumber == accountNumber }
        override suspend fun getAccountsByUserIdSync(userId: Long): List<Account> =
            accountsFlow.value.filter { it.userId == userId }
        override suspend fun getAllAccountsSync(): List<Account> = accountsFlow.value
        override suspend fun createAccount(account: Account): Long = 0L
        override suspend fun updateAccount(account: Account): Int {
            accountsFlow.update { list -> list.map { if (it.id == account.id) account else it } }
            return 1
        }
        override suspend fun count(): Int = accountsFlow.value.size
        override suspend fun getAccounts(): List<com.mebanking.app.data.model.Account> = emptyList()
        override suspend fun getAccount(id: String): com.mebanking.app.data.model.Account =
            throw UnsupportedOperationException("Not used")
    }

    private class FakeTransactionService(
        private val accountRepository: FakeAccountRepository,
    ) : TransactionService {
        override var authenticationPolicy: TransactionAuthenticationPolicy
            get() = throw UnsupportedOperationException("Not used")
            set(_) {}

        override suspend fun executeTransfer(request: TransferRequest, session: UserSession): Result<TransactionResult> =
            Result.failure(UnsupportedOperationException("Not used"))

        override suspend fun executeDeposit(
            accountId: Long,
            amount: Long,
            idempotencyKey: String,
            session: UserSession,
        ): Result<TransactionResult> {
            val acc = accountRepository.getAccountById(accountId)!!
            val updated = acc.copy(balance = acc.balance + amount)
            accountRepository.updateAccount(updated)
            return Result.success(
                TransactionResult(
                    transactionId = 100L,
                    fromAccountId = null,
                    toAccountId = accountId,
                    amount = amount,
                    status = TransactionStatus.SUCCESS,
                    timestamp = System.currentTimeMillis(),
                    note = idempotencyKey,
                ),
            )
        }

        override suspend fun executeWithdrawal(
            accountId: Long,
            amount: Long,
            idempotencyKey: String,
            session: UserSession,
        ): Result<TransactionResult> {
            val acc = accountRepository.getAccountById(accountId)!!
            val updated = acc.copy(balance = acc.balance - amount)
            accountRepository.updateAccount(updated)
            return Result.success(
                TransactionResult(
                    transactionId = 101L,
                    fromAccountId = accountId,
                    toAccountId = null,
                    amount = amount,
                    status = TransactionStatus.SUCCESS,
                    timestamp = System.currentTimeMillis(),
                    note = idempotencyKey,
                ),
            )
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
