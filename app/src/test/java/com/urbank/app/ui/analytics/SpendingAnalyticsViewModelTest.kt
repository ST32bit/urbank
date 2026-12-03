package com.urbank.app.ui.analytics

import com.urbank.app.data.local.entity.TransactionEntity
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.data.repository.TransactionRepository
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.model.DomainError
import com.urbank.app.domain.model.Role
import com.urbank.app.domain.model.SessionState
import com.urbank.app.domain.model.TransactionResult
import com.urbank.app.domain.model.TransactionStatus
import com.urbank.app.domain.model.TransactionType
import com.urbank.app.domain.model.TransferRequest
import com.urbank.app.domain.model.UserSession
import com.urbank.app.domain.service.SessionManager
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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SpendingAnalyticsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val testSession = UserSession(
        userId = 1L,
        username = "customer1",
        role = Role.CUSTOMER,
        fullName = "Nguyễn Văn Khách",
    )

    private val testAccounts = listOf(
        Account(
            id = 1L,
            userId = 1L,
            accountNumber = "100123456789",
            accountType = AccountType.CHECKING,
            balance = 50_000_000L,
            status = "ACTIVE",
        ),
    )

    private val nowTs = System.currentTimeMillis()

    private val sampleTransactions = listOf(
        TransactionEntity(
            id = 101L,
            fromAccountId = null,
            toAccountId = 1L,
            amount = 10_000_000L,
            type = TransactionType.DEPOSIT,
            status = TransactionStatus.SUCCESS,
            note = "Lương tháng",
            timestamp = nowTs - 60_000L,
        ),
        TransactionEntity(
            id = 102L,
            fromAccountId = 1L,
            toAccountId = null,
            amount = 2_000_000L,
            type = TransactionType.WITHDRAWAL,
            status = TransactionStatus.SUCCESS,
            note = "Rút tiền ATM",
            timestamp = nowTs - 50_000L,
        ),
        TransactionEntity(
            id = 103L,
            fromAccountId = 1L,
            toAccountId = null,
            amount = 1_000_000L,
            type = TransactionType.BILL_PAYMENT,
            status = TransactionStatus.SUCCESS,
            note = "Tiền điện EVN",
            timestamp = nowTs - 40_000L,
        ),
        TransactionEntity(
            id = 104L,
            fromAccountId = 1L,
            toAccountId = 3L,
            amount = 500_000L,
            type = TransactionType.INTERNAL_TRANSFER,
            status = TransactionStatus.SUCCESS,
            note = "Ăn trưa & coffee Highland",
            timestamp = nowTs - 30_000L,
        ),
        TransactionEntity(
            id = 105L,
            fromAccountId = 1L,
            toAccountId = 3L,
            amount = 800_000L,
            type = TransactionType.INTERNAL_TRANSFER,
            status = TransactionStatus.SUCCESS,
            note = "Mua sắm siêu thị WinMart",
            timestamp = nowTs - 20_000L,
        ),
        TransactionEntity(
            id = 106L,
            fromAccountId = 1L,
            toAccountId = 3L,
            amount = 700_000L,
            type = TransactionType.INTERNAL_TRANSFER,
            status = TransactionStatus.SUCCESS,
            note = "Chuyển tiền bạn bè",
            timestamp = nowTs - 10_000L,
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
        override suspend fun getAccounts(): List<com.urbank.app.data.model.Account> = emptyList()
        override suspend fun getAccount(id: String): com.urbank.app.data.model.Account =
            com.urbank.app.data.model.Account("1", "test", "ACC", 0L, "VND")
    }

    private class FakeTransactionRepository(private val txs: List<TransactionEntity>) : TransactionRepository {
        override suspend fun executeTransfer(request: TransferRequest): Result<TransactionResult> = Result.failure(DomainError.InvalidData())
        override suspend fun executeDeposit(accountId: Long, amount: Long, note: String?, idempotencyKey: String?): Result<TransactionResult> = Result.failure(DomainError.InvalidData())
        override suspend fun executeWithdrawal(accountId: Long, amount: Long, note: String?, idempotencyKey: String?): Result<TransactionResult> = Result.failure(DomainError.InvalidData())
        override fun getTransactionsForAccount(accountId: Long): Flow<List<TransactionEntity>> =
            flowOf(txs.filter { it.fromAccountId == accountId || it.toAccountId == accountId })
        override suspend fun getTransactionsForAccountSync(accountId: Long): List<TransactionEntity> =
            txs.filter { it.fromAccountId == accountId || it.toAccountId == accountId }
        override fun getTransactionsForUser(userId: Long): Flow<List<TransactionEntity>> = flowOf(txs)
        override suspend fun count(): Int = txs.size
        override suspend fun getTransactionById(id: Long): TransactionEntity? = txs.firstOrNull { it.id == id }
        override fun getAllTransactions(): Flow<List<TransactionEntity>> = flowOf(txs)
        override suspend fun insertTransaction(transaction: TransactionEntity): Long = 1L
    }

    @Test
    fun loadData_populatesAccountsAndCalculatesSpending() = runTest {
        val viewModel = SpendingAnalyticsViewModel(
            transactionRepository = FakeTransactionRepository(sampleTransactions),
            accountRepository = FakeAccountRepository(testAccounts),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals(1, state.accounts.size)
        assertEquals(10_000_000L, state.totalIncome)
        // Expense = 2M (cash) + 1M (bill) + 500k (food) + 800k (shop) + 700k (transfer) = 5_000_000L
        assertEquals(5_000_000L, state.totalExpense)
        assertEquals(5_000_000L, state.netSavings)
        assertTrue(state.categories.isNotEmpty())
    }

    @Test
    fun onPeriodSelected_updatesPeriodAndRecalculates() = runTest {
        val viewModel = SpendingAnalyticsViewModel(
            transactionRepository = FakeTransactionRepository(sampleTransactions),
            accountRepository = FakeAccountRepository(testAccounts),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        viewModel.onPeriodSelected(AnalyticsPeriod.LAST_MONTH)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(AnalyticsPeriod.LAST_MONTH, state.period)
    }

    @Test
    fun openAndDismissDepositDialog_updatesActiveGoal() = runTest {
        val viewModel = SpendingAnalyticsViewModel(
            transactionRepository = FakeTransactionRepository(sampleTransactions),
            accountRepository = FakeAccountRepository(testAccounts),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        val goal = viewModel.uiState.value.savingsGoals.first()
        viewModel.openDepositDialog(goal)
        assertEquals(goal.id, viewModel.uiState.value.activeDepositGoal?.id)

        viewModel.dismissDepositDialog()
        assertNull(viewModel.uiState.value.activeDepositGoal)
    }

    @Test
    fun contributeToGoal_increasesCurrentAmountAndSetsSuccess() = runTest {
        val viewModel = SpendingAnalyticsViewModel(
            transactionRepository = FakeTransactionRepository(sampleTransactions),
            accountRepository = FakeAccountRepository(testAccounts),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        val initialGoal = viewModel.uiState.value.savingsGoals.first { it.id == "g1" }
        val initialAmount = initialGoal.currentAmount

        viewModel.contributeToGoal("g1", 2_000_000L)
        advanceUntilIdle()

        val updatedGoal = viewModel.uiState.value.savingsGoals.first { it.id == "g1" }
        assertEquals(initialAmount + 2_000_000L, updatedGoal.currentAmount)
        assertNotNull(viewModel.uiState.value.successMessage)
        assertNull(viewModel.uiState.value.activeDepositGoal)

        viewModel.dismissSuccessMessage()
        assertNull(viewModel.uiState.value.successMessage)
    }

    @Test
    fun contributeToGoal_insufficientBalance_setsErrorMessage() = runTest {
        val poorAccount = listOf(
            Account(
                id = 1L,
                userId = 1L,
                accountNumber = "100123456789",
                accountType = AccountType.CHECKING,
                balance = 100_000L,
                status = "ACTIVE",
            )
        )
        val viewModel = SpendingAnalyticsViewModel(
            transactionRepository = FakeTransactionRepository(sampleTransactions),
            accountRepository = FakeAccountRepository(poorAccount),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        viewModel.contributeToGoal("g1", 5_000_000L)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Số dư tài khoản không đủ để tích lũy", state.errorMessage)
    }

    @Test
    fun unauthenticated_setsErrorMessage() = runTest {
        val viewModel = SpendingAnalyticsViewModel(
            transactionRepository = FakeTransactionRepository(sampleTransactions),
            accountRepository = FakeAccountRepository(testAccounts),
            sessionManager = FakeSessionManager(null),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Phiên đăng nhập đã hết hạn", state.errorMessage)
    }

    @Test
    fun updateMonthlyBudget_updatesStateAndCalculatesProgress() = runTest {
        val viewModel = SpendingAnalyticsViewModel(
            transactionRepository = FakeTransactionRepository(sampleTransactions),
            accountRepository = FakeAccountRepository(testAccounts),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        viewModel.updateMonthlyBudget(20_000_000L)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(20_000_000L, state.monthlyBudget)
        assertEquals(15_000_000L, state.budgetRemaining) // 20M - 5M = 15M
        assertEquals(BudgetStatus.SAFE, state.budgetStatus)
    }

    @Test
    fun eStatement_generationAndDismissal() = runTest {
        val viewModel = SpendingAnalyticsViewModel(
            transactionRepository = FakeTransactionRepository(sampleTransactions),
            accountRepository = FakeAccountRepository(testAccounts),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        viewModel.generateEStatement()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.statementPreview)
        assertEquals("Nguyễn Văn Khách", state.statementPreview?.accountHolder)
        assertEquals(10_000_000L, state.statementPreview?.totalIncome)
        assertEquals(5_000_000L, state.statementPreview?.totalExpense)

        viewModel.dismissEStatement()
        assertNull(viewModel.uiState.value.statementPreview)
    }
}
