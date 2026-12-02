package com.mebanking.app.ui.withdraw

import com.mebanking.app.data.local.entity.AccountEntity
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.model.ReconciliationReport
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.SessionState
import com.mebanking.app.domain.model.TransactionResult
import com.mebanking.app.domain.model.TransactionStatus
import com.mebanking.app.domain.model.TransferRequest
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.service.DefaultTransactionAuthenticationPolicy
import com.mebanking.app.domain.service.SessionManager
import com.mebanking.app.domain.service.TransactionAuthenticationPolicy
import com.mebanking.app.domain.service.TransactionService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WithdrawViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val session = UserSession(
        userId = 1L,
        username = "customer1",
        role = Role.CUSTOMER,
        fullName = "Nguyễn Văn Khách",
    )

    private val accounts = listOf(
        Account(
            id = 1L,
            userId = 1L,
            accountNumber = "100123456789",
            accountType = AccountType.CHECKING,
            balance = 2_000_000L,
            status = "ACTIVE",
        ),
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeSessionManager(private val session: UserSession?) : SessionManager {
        private val state = MutableStateFlow<SessionState>(
            session?.let { SessionState.Authenticated(it) } ?: SessionState.Unauthenticated,
        )
        override val sessionState: StateFlow<SessionState> = state.asStateFlow()
        override val currentSession: UserSession? get() = session
        override suspend fun login(username: String, password: CharSequence): Result<UserSession> =
            Result.failure(DomainError.Unauthorized())
        override fun startSession(session: UserSession) = Unit
        override fun expireSession() = Unit
        override fun logout() = Unit
        override fun reset() = Unit
    }

    private class FakeAccountRepository(private val accountList: List<Account>) : AccountRepository {
        override fun observeAccountsByUserId(userId: Long): Flow<List<Account>> = flowOf(accountList.filter { it.userId == userId })
        override fun observeAllAccounts(): Flow<List<Account>> = flowOf(accountList)
        override suspend fun getAccountById(id: Long): Account? = accountList.firstOrNull { it.id == id }
        override suspend fun getAccountByNumber(accountNumber: String): Account? = accountList.firstOrNull { it.accountNumber == accountNumber }
        override suspend fun getAccountsByUserIdSync(userId: Long): List<Account> = accountList.filter { it.userId == userId }
        override suspend fun getAllAccountsSync(): List<Account> = accountList
        override suspend fun createAccount(account: Account): Long = 1L
        override suspend fun updateAccount(account: Account): Int = 1
        override suspend fun count(): Int = accountList.size
        override suspend fun getAccounts(): List<com.mebanking.app.data.model.Account> = emptyList()
        override suspend fun getAccount(id: String): com.mebanking.app.data.model.Account =
            com.mebanking.app.data.model.Account("1", "test", "ACC", 0L, "VND")
    }

    private class FakeTransactionService(
        var withdrawResult: Result<TransactionResult> = Result.success(
            TransactionResult(
                transactionId = 888L,
                fromAccountId = 1L,
                toAccountId = null,
                amount = 500_000L,
                status = TransactionStatus.SUCCESS,
                timestamp = System.currentTimeMillis(),
                note = "Withdraw test",
            ),
        ),
    ) : TransactionService {
        override var authenticationPolicy: TransactionAuthenticationPolicy = DefaultTransactionAuthenticationPolicy()
        var lastWithdrawAccountId: Long? = null
        var lastWithdrawAmount: Long? = null
        var lastWithdrawKey: String? = null

        override suspend fun executeTransfer(request: TransferRequest, session: UserSession): Result<TransactionResult> =
            Result.failure(DomainError.InvalidData())

        override suspend fun executeDeposit(
            accountId: Long,
            amount: Long,
            idempotencyKey: String,
            session: UserSession,
        ): Result<TransactionResult> = Result.failure(DomainError.InvalidData())

        override suspend fun executeWithdrawal(
            accountId: Long,
            amount: Long,
            idempotencyKey: String,
            session: UserSession,
        ): Result<TransactionResult> {
            lastWithdrawAccountId = accountId
            lastWithdrawAmount = amount
            lastWithdrawKey = idempotencyKey
            return withdrawResult
        }

        override suspend fun reconcileLedger(accountId: Long): Result<ReconciliationReport> =
            Result.failure(DomainError.InvalidData())
    }

    @Test
    fun amountExceedingBalance_disablesCanSubmit() = runTest {
        val viewModel = WithdrawViewModel(
            transactionService = FakeTransactionService(),
            accountRepository = FakeAccountRepository(accounts),
            sessionManager = FakeSessionManager(session),
        )
        advanceUntilIdle()

        viewModel.onAmountChanged("3000000") // balance is 2M
        val state = viewModel.uiState.value
        assertTrue(state.exceedsBalance)
        assertFalse(state.canSubmit)
    }

    @Test
    fun submit_validAmount_executesWithdrawal() = runTest {
        val fakeService = FakeTransactionService()
        val viewModel = WithdrawViewModel(
            transactionService = fakeService,
            accountRepository = FakeAccountRepository(accounts),
            sessionManager = FakeSessionManager(session),
        )
        advanceUntilIdle()

        viewModel.onAmountChanged("500000")
        assertTrue(viewModel.uiState.value.canSubmit)

        viewModel.submit()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isSubmitting)
        assertNotNull(state.successMessage)
        assertTrue(state.successMessage!!.contains("#888"))
        assertEquals(1L, fakeService.lastWithdrawAccountId)
        assertEquals(500_000L, fakeService.lastWithdrawAmount)
    }

    @Test
    fun setAtmMode_togglesModeState() = runTest {
        val viewModel = WithdrawViewModel(
            transactionService = FakeTransactionService(),
            accountRepository = FakeAccountRepository(accounts),
            sessionManager = FakeSessionManager(session),
        )
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isAtmMode)

        viewModel.setAtmMode(false)
        assertFalse(viewModel.uiState.value.isAtmMode)

        viewModel.setAtmMode(true)
        assertTrue(viewModel.uiState.value.isAtmMode)
    }

    @Test
    fun generateAtmCode_validAmount_generatesSixDigitCodeAndActive() = runTest {
        val viewModel = WithdrawViewModel(
            transactionService = FakeTransactionService(),
            accountRepository = FakeAccountRepository(accounts),
            sessionManager = FakeSessionManager(session),
        )
        advanceUntilIdle()

        viewModel.onAmountChanged("500000")
        viewModel.generateAtmCode()

        val state = viewModel.uiState.value
        assertTrue(state.isAtmCodeActive)
        assertNotNull(state.atmCode)
        assertEquals(7, state.atmCode!!.length) // "XXX YYY" format
        assertNotNull(state.atmExpiresAt)
        assertTrue(state.atmExpiresAt!! > System.currentTimeMillis())
        assertNotNull(state.successMessage)
    }

    @Test
    fun generateAtmCode_invalidAmount_setsErrorMessage() = runTest {
        val viewModel = WithdrawViewModel(
            transactionService = FakeTransactionService(),
            accountRepository = FakeAccountRepository(accounts),
            sessionManager = FakeSessionManager(session),
        )
        advanceUntilIdle()

        viewModel.generateAtmCode() // empty amount
        val state = viewModel.uiState.value
        assertFalse(state.isAtmCodeActive)
        assertNull(state.atmCode)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun cancelAtmCode_resetsAtmState() = runTest {
        val viewModel = WithdrawViewModel(
            transactionService = FakeTransactionService(),
            accountRepository = FakeAccountRepository(accounts),
            sessionManager = FakeSessionManager(session),
        )
        advanceUntilIdle()

        viewModel.onAmountChanged("200000")
        viewModel.generateAtmCode()
        assertTrue(viewModel.uiState.value.isAtmCodeActive)

        viewModel.cancelAtmCode()
        val state = viewModel.uiState.value
        assertFalse(state.isAtmCodeActive)
        assertNull(state.atmCode)
        assertNull(state.atmExpiresAt)
    }

    @Test
    fun generateCounterTicket_reservesWithoutDebitingUntilConfirmed() = runTest {
        val fakeService = FakeTransactionService()
        val viewModel = WithdrawViewModel(
            transactionService = fakeService,
            accountRepository = FakeAccountRepository(accounts),
            sessionManager = FakeSessionManager(session),
        )
        advanceUntilIdle()

        viewModel.setAtmMode(false)
        viewModel.onAmountChanged("600000")
        viewModel.generateCounterTicket()
        advanceUntilIdle()

        val ticketState = viewModel.uiState.value
        assertTrue(ticketState.isCounterTicketActive)
        assertNotNull(ticketState.counterCode)
        assertTrue(ticketState.counterCode!!.startsWith("YB-CNT-"))
        assertTrue(ticketState.counterExpiresAt!! > System.currentTimeMillis())
        // Must NOT call executeWithdrawal just by creating a counter reservation ticket
        assertNull(fakeService.lastWithdrawAccountId)

        // Cancel leaves balance untouched
        viewModel.cancelCounterTicket()
        val canceled = viewModel.uiState.value
        assertFalse(canceled.isCounterTicketActive)
        assertNull(canceled.counterCode)
        assertNull(fakeService.lastWithdrawAccountId)
    }
}
