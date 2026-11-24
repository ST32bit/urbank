package com.mebanking.app.ui.savings

import com.mebanking.app.data.local.entity.AccountEntity
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.SavingsRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.RolloverOption
import com.mebanking.app.domain.model.SavingsGoal
import com.mebanking.app.domain.model.SessionState
import com.mebanking.app.domain.model.TermDeposit
import com.mebanking.app.domain.model.TermDepositStatus
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.service.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SavingsViewModelTest {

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
            accountNumber = "1000000001",
            accountType = AccountType.CHECKING,
            balance = 50_000_000L,
            status = "ACTIVE",
        ),
    )

    private val initialGoals = listOf(
        SavingsGoal(
            id = "goal-1",
            userId = 1L,
            name = "Du lịch Nhật Bản",
            targetAmount = 30_000_000L,
            currentAmount = 10_000_000L,
            categoryIcon = "✈️",
            targetDate = System.currentTimeMillis() + 1000000L,
        )
    )

    private val initialDeposits = listOf(
        TermDeposit(
            id = "td-1",
            depositNumber = "STK-123456",
            userId = 1L,
            sourceAccountId = 1L,
            principalAmount = 20_000_000L,
            termMonths = 6,
            interestRate = 5.6,
            startDate = System.currentTimeMillis(),
            maturityDate = System.currentTimeMillis() + 1000000L,
            status = TermDepositStatus.ACTIVE,
        )
    )

    private lateinit var fakeSavingsRepo: FakeSavingsRepository
    private lateinit var fakeAccountRepo: FakeAccountRepository
    private lateinit var fakeSessionManager: FakeSessionManager
    private lateinit var viewModel: SavingsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeSavingsRepo = FakeSavingsRepository(initialGoals, initialDeposits)
        fakeAccountRepo = FakeAccountRepository(testAccounts)
        fakeSessionManager = FakeSessionManager(testSession)

        viewModel = SavingsViewModel(
            savingsRepository = fakeSavingsRepo,
            accountRepository = fakeAccountRepo,
            sessionManager = fakeSessionManager,
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_loadsGoalsAndDepositsCorrectly() = runTest {
        advanceUntilIdle()
        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertEquals(1, state.goals.size)
        assertEquals("Du lịch Nhật Bản", state.goals[0].name)
        assertEquals(1, state.termDeposits.size)
        assertEquals("STK-123456", state.termDeposits[0].depositNumber)
        // 10tr in goals + 20tr in term deposits = 30tr
        assertEquals(30_000_000L, state.totalSavingsAmount)
    }

    @Test
    fun selectTab_updatesSelectedTab() = runTest {
        advanceUntilIdle()
        assertEquals(SavingsTab.GOALS, viewModel.uiState.value.selectedTab)

        viewModel.selectTab(SavingsTab.TERM_DEPOSIT)
        assertEquals(SavingsTab.TERM_DEPOSIT, viewModel.uiState.value.selectedTab)
    }

    @Test
    fun createSavingsGoal_addsGoalAndShowsSuccess() = runTest {
        advanceUntilIdle()

        viewModel.createSavingsGoal(
            name = "Mua Macbook M3",
            targetAmount = 40_000_000L,
            targetDate = System.currentTimeMillis() + 5000000L,
            icon = "💻",
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.goals.size)
        assertNotNull(state.successMessage)
    }

    @Test
    fun depositToGoal_increasesCurrentAmountAndTotal() = runTest {
        advanceUntilIdle()

        viewModel.depositToGoal("goal-1", 1L, 5_000_000L)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        val goal = state.goals.first { it.id == "goal-1" }
        assertEquals(15_000_000L, goal.currentAmount)
        assertEquals(35_000_000L, state.totalSavingsAmount)
        assertNotNull(state.successMessage)
    }

    @Test
    fun withdrawFromGoal_decreasesCurrentAmountAndTotal() = runTest {
        advanceUntilIdle()

        viewModel.withdrawFromGoal("goal-1", 1L, 4_000_000L)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        val goal = state.goals.first { it.id == "goal-1" }
        assertEquals(6_000_000L, goal.currentAmount)
        assertEquals(26_000_000L, state.totalSavingsAmount)
        assertNotNull(state.successMessage)
    }

    @Test
    fun openTermDeposit_addsDepositAndUpdatesTotal() = runTest {
        advanceUntilIdle()

        viewModel.openTermDeposit(1L, 10_000_000L, 12, RolloverOption.PRINCIPAL_AND_INTEREST)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.termDeposits.size)
        // 10tr (goal) + 20tr (td-1) + 10tr (td-2) = 40tr
        assertEquals(40_000_000L, state.totalSavingsAmount)
        assertNotNull(state.successMessage)
    }

    @Test
    fun settleTermDeposit_marksStatusSettledAndDeductsFromTotal() = runTest {
        advanceUntilIdle()

        viewModel.settleTermDeposit("td-1", 1L)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        val td = state.termDeposits.first { it.id == "td-1" }
        assertEquals(TermDepositStatus.SETTLED, td.status)
        // Only 10tr in goals remain active
        assertEquals(10_000_000L, state.totalSavingsAmount)
        assertNotNull(state.successMessage)
    }

    @Test
    fun deleteGoal_removesGoal() = runTest {
        advanceUntilIdle()

        viewModel.deleteGoal("goal-1")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.goals.isEmpty())
        assertEquals(20_000_000L, state.totalSavingsAmount)
    }

    // --- Test Doubles ---

    private class FakeSavingsRepository(
        initialGoals: List<SavingsGoal>,
        initialDeposits: List<TermDeposit>,
    ) : SavingsRepository {
        private val _goals = MutableStateFlow(initialGoals)
        private val _deposits = MutableStateFlow(initialDeposits)

        override fun observeSavingsGoals(userId: Long): Flow<List<SavingsGoal>> =
            _goals.map { list -> list.filter { it.userId == userId } }

        override fun observeTermDeposits(userId: Long): Flow<List<TermDeposit>> =
            _deposits.map { list -> list.filter { it.userId == userId } }

        override suspend fun createSavingsGoal(
            userId: Long,
            name: String,
            targetAmount: Long,
            targetDate: Long,
            categoryIcon: String,
        ): Result<SavingsGoal> {
            val goal = SavingsGoal(
                userId = userId,
                name = name,
                targetAmount = targetAmount,
                targetDate = targetDate,
                categoryIcon = categoryIcon,
            )
            _goals.update { listOf(goal) + it }
            return Result.success(goal)
        }

        override suspend fun depositToGoal(goalId: String, sourceAccountId: Long, amount: Long): Result<Unit> {
            _goals.update { list ->
                list.map { if (it.id == goalId) it.copy(currentAmount = it.currentAmount + amount) else it }
            }
            return Result.success(Unit)
        }

        override suspend fun withdrawFromGoal(goalId: String, destAccountId: Long, amount: Long): Result<Unit> {
            _goals.update { list ->
                list.map { if (it.id == goalId) it.copy(currentAmount = it.currentAmount - amount) else it }
            }
            return Result.success(Unit)
        }

        override suspend fun deleteGoal(goalId: String): Result<Unit> {
            _goals.update { list -> list.filter { it.id != goalId } }
            return Result.success(Unit)
        }

        override suspend fun openTermDeposit(
            userId: Long,
            sourceAccountId: Long,
            principalAmount: Long,
            termMonths: Int,
            rolloverOption: RolloverOption,
        ): Result<TermDeposit> {
            val deposit = TermDeposit(
                depositNumber = "STK-999999",
                userId = userId,
                sourceAccountId = sourceAccountId,
                principalAmount = principalAmount,
                termMonths = termMonths,
                interestRate = 6.5,
                startDate = System.currentTimeMillis(),
                maturityDate = System.currentTimeMillis() + 1000000L,
                rolloverOption = rolloverOption,
            )
            _deposits.update { listOf(deposit) + it }
            return Result.success(deposit)
        }

        override suspend fun settleTermDeposit(depositId: String, destAccountId: Long): Result<Unit> {
            _deposits.update { list ->
                list.map { if (it.id == depositId) it.copy(status = TermDepositStatus.SETTLED) else it }
            }
            return Result.success(Unit)
        }
    }

    private class FakeAccountRepository(
        accounts: List<Account>,
    ) : AccountRepository {
        private val _accounts = MutableStateFlow(accounts)

        override fun observeAccountsByUserId(userId: Long): Flow<List<Account>> =
            _accounts.map { it.filter { acc -> acc.userId == userId } }

        override fun observeAllAccounts(): Flow<List<Account>> = _accounts.asStateFlow()

        override suspend fun getAccountById(id: Long): Account? =
            _accounts.value.firstOrNull { it.id == id }

        override suspend fun getAccountByNumber(accountNumber: String): Account? =
            _accounts.value.firstOrNull { it.accountNumber == accountNumber }

        override suspend fun getAccountsByUserIdSync(userId: Long): List<Account> =
            _accounts.value.filter { it.userId == userId }

        override suspend fun getAllAccountsSync(): List<Account> = _accounts.value

        override suspend fun createAccount(account: Account): Long {
            _accounts.update { it + account }
            return account.id
        }

        override suspend fun updateAccount(account: Account): Int {
            _accounts.update { list -> list.map { if (it.id == account.id) account else it } }
            return 1
        }

        override suspend fun count(): Int = _accounts.value.size

        override suspend fun getAccounts(): List<com.mebanking.app.data.model.Account> = emptyList()
        override suspend fun getAccount(id: String): com.mebanking.app.data.model.Account =
            throw NotImplementedError()
    }

    private class FakeSessionManager(
        private var session: UserSession?,
    ) : SessionManager {
        private val _sessionState = MutableStateFlow<SessionState>(
            if (session != null) SessionState.Authenticated(session!!) else SessionState.Unauthenticated
        )
        override val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()
        override val currentSession: UserSession? get() = session

        override suspend fun login(username: String, password: CharSequence): Result<UserSession> =
            Result.failure(com.mebanking.app.domain.model.DomainError.Unauthorized())

        override fun startSession(session: UserSession) {
            this.session = session
            _sessionState.value = SessionState.Authenticated(session)
        }

        override fun expireSession() {
            session = null
            _sessionState.value = SessionState.SessionExpired
        }

        override fun logout() {
            session = null
            _sessionState.value = SessionState.Unauthenticated
        }

        override fun reset() {
            session = null
            _sessionState.value = SessionState.Unauthenticated
        }
    }
}
package com.mebanking.app.ui.savings

import com.mebanking.app.data.local.entity.AccountEntity
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.SavingsRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.RolloverOption
import com.mebanking.app.domain.model.SavingsGoal
import com.mebanking.app.domain.model.SessionState
import com.mebanking.app.domain.model.TermDeposit
import com.mebanking.app.domain.model.TermDepositStatus
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.service.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SavingsViewModelTest {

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
            accountNumber = "1000000001",
            accountType = AccountType.CHECKING,
            balance = 50_000_000L,
            status = "ACTIVE",
        ),
    )

    private val initialGoals = listOf(
        SavingsGoal(
            id = "goal-1",
            userId = 1L,
            name = "Du lịch Nhật Bản",
            targetAmount = 30_000_000L,
            currentAmount = 10_000_000L,
            categoryIcon = "✈️",
            targetDate = System.currentTimeMillis() + 1000000L,
        )
    )

    private val initialDeposits = listOf(
        TermDeposit(
            id = "td-1",
            depositNumber = "STK-123456",
            userId = 1L,
            sourceAccountId = 1L,
            principalAmount = 20_000_000L,
            termMonths = 6,
            interestRate = 5.6,
            startDate = System.currentTimeMillis(),
            maturityDate = System.currentTimeMillis() + 1000000L,
            status = TermDepositStatus.ACTIVE,
        )
    )

    private lateinit var fakeSavingsRepo: FakeSavingsRepository
    private lateinit var fakeAccountRepo: FakeAccountRepository
    private lateinit var fakeSessionManager: FakeSessionManager
    private lateinit var viewModel: SavingsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeSavingsRepo = FakeSavingsRepository(initialGoals, initialDeposits)
        fakeAccountRepo = FakeAccountRepository(testAccounts)
        fakeSessionManager = FakeSessionManager(testSession)

        viewModel = SavingsViewModel(
            savingsRepository = fakeSavingsRepo,
            accountRepository = fakeAccountRepo,
            sessionManager = fakeSessionManager,
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_loadsGoalsAndDepositsCorrectly() = runTest {
        advanceUntilIdle()
        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertEquals(1, state.goals.size)
        assertEquals("Du lịch Nhật Bản", state.goals[0].name)
        assertEquals(1, state.termDeposits.size)
        assertEquals("STK-123456", state.termDeposits[0].depositNumber)
        // 10tr in goals + 20tr in term deposits = 30tr
        assertEquals(30_000_000L, state.totalSavingsAmount)
    }

    @Test
    fun selectTab_updatesSelectedTab() = runTest {
        advanceUntilIdle()
        assertEquals(SavingsTab.GOALS, viewModel.uiState.value.selectedTab)

        viewModel.selectTab(SavingsTab.TERM_DEPOSIT)
        assertEquals(SavingsTab.TERM_DEPOSIT, viewModel.uiState.value.selectedTab)
    }

    @Test
    fun createSavingsGoal_addsGoalAndShowsSuccess() = runTest {
        advanceUntilIdle()

        viewModel.createSavingsGoal(
            name = "Mua Macbook M3",
            targetAmount = 40_000_000L,
            targetDate = System.currentTimeMillis() + 5000000L,
            icon = "💻",
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.goals.size)
        assertNotNull(state.successMessage)
    }

    @Test
    fun depositToGoal_increasesCurrentAmountAndTotal() = runTest {
        advanceUntilIdle()

        viewModel.depositToGoal("goal-1", 1L, 5_000_000L)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        val goal = state.goals.first { it.id == "goal-1" }
        assertEquals(15_000_000L, goal.currentAmount)
        assertEquals(35_000_000L, state.totalSavingsAmount)
        assertNotNull(state.successMessage)
    }

    @Test
    fun withdrawFromGoal_decreasesCurrentAmountAndTotal() = runTest {
        advanceUntilIdle()

        viewModel.withdrawFromGoal("goal-1", 1L, 4_000_000L)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        val goal = state.goals.first { it.id == "goal-1" }
        assertEquals(6_000_000L, goal.currentAmount)
        assertEquals(26_000_000L, state.totalSavingsAmount)
        assertNotNull(state.successMessage)
    }

    @Test
    fun openTermDeposit_addsDepositAndUpdatesTotal() = runTest {
        advanceUntilIdle()

        viewModel.openTermDeposit(1L, 10_000_000L, 12, RolloverOption.PRINCIPAL_AND_INTEREST)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.termDeposits.size)
        // 10tr (goal) + 20tr (td-1) + 10tr (td-2) = 40tr
        assertEquals(40_000_000L, state.totalSavingsAmount)
        assertNotNull(state.successMessage)
    }

    @Test
    fun settleTermDeposit_marksStatusSettledAndDeductsFromTotal() = runTest {
        advanceUntilIdle()

        viewModel.settleTermDeposit("td-1", 1L)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        val td = state.termDeposits.first { it.id == "td-1" }
        assertEquals(TermDepositStatus.SETTLED, td.status)
        // Only 10tr in goals remain active
        assertEquals(10_000_000L, state.totalSavingsAmount)
        assertNotNull(state.successMessage)
    }

    @Test
    fun deleteGoal_removesGoal() = runTest {
        advanceUntilIdle()

        viewModel.deleteGoal("goal-1")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.goals.isEmpty())
        assertEquals(20_000_000L, state.totalSavingsAmount)
    }

    // --- Test Doubles ---

    private class FakeSavingsRepository(
        initialGoals: List<SavingsGoal>,
        initialDeposits: List<TermDeposit>,
    ) : SavingsRepository {
        private val _goals = MutableStateFlow(initialGoals)
        private val _deposits = MutableStateFlow(initialDeposits)

        override fun observeSavingsGoals(userId: Long): Flow<List<SavingsGoal>> =
            _goals.map { list -> list.filter { it.userId == userId } }

        override fun observeTermDeposits(userId: Long): Flow<List<TermDeposit>> =
            _deposits.map { list -> list.filter { it.userId == userId } }

        override suspend fun createSavingsGoal(
            userId: Long,
            name: String,
            targetAmount: Long,
            targetDate: Long,
            categoryIcon: String,
        ): Result<SavingsGoal> {
            val goal = SavingsGoal(
                userId = userId,
                name = name,
                targetAmount = targetAmount,
                targetDate = targetDate,
                categoryIcon = categoryIcon,
            )
            _goals.update { listOf(goal) + it }
            return Result.success(goal)
        }

        override suspend fun depositToGoal(goalId: String, sourceAccountId: Long, amount: Long): Result<Unit> {
            _goals.update { list ->
                list.map { if (it.id == goalId) it.copy(currentAmount = it.currentAmount + amount) else it }
            }
            return Result.success(Unit)
        }

        override suspend fun withdrawFromGoal(goalId: String, destAccountId: Long, amount: Long): Result<Unit> {
            _goals.update { list ->
                list.map { if (it.id == goalId) it.copy(currentAmount = it.currentAmount - amount) else it }
            }
            return Result.success(Unit)
        }

        override suspend fun deleteGoal(goalId: String): Result<Unit> {
            _goals.update { list -> list.filter { it.id != goalId } }
            return Result.success(Unit)
        }

        override suspend fun openTermDeposit(
            userId: Long,
            sourceAccountId: Long,
            principalAmount: Long,
            termMonths: Int,
            rolloverOption: RolloverOption,
        ): Result<TermDeposit> {
            val deposit = TermDeposit(
                depositNumber = "STK-999999",
                userId = userId,
                sourceAccountId = sourceAccountId,
                principalAmount = principalAmount,
                termMonths = termMonths,
                interestRate = 6.5,
                startDate = System.currentTimeMillis(),
                maturityDate = System.currentTimeMillis() + 1000000L,
                rolloverOption = rolloverOption,
            )
            _deposits.update { listOf(deposit) + it }
            return Result.success(deposit)
        }

        override suspend fun settleTermDeposit(depositId: String, destAccountId: Long): Result<Unit> {
            _deposits.update { list ->
                list.map { if (it.id == depositId) it.copy(status = TermDepositStatus.SETTLED) else it }
            }
            return Result.success(Unit)
        }
    }

    private class FakeAccountRepository(
        accounts: List<Account>,
    ) : AccountRepository {
        private val _accounts = MutableStateFlow(accounts)

        override fun observeAccountsByUserId(userId: Long): Flow<List<Account>> =
            _accounts.map { it.filter { acc -> acc.userId == userId } }

        override fun observeAllAccounts(): Flow<List<Account>> = _accounts.asStateFlow()

        override suspend fun getAccountById(id: Long): Account? =
            _accounts.value.firstOrNull { it.id == id }

        override suspend fun getAccountByNumber(accountNumber: String): Account? =
            _accounts.value.firstOrNull { it.accountNumber == accountNumber }

        override suspend fun getAccountsByUserIdSync(userId: Long): List<Account> =
            _accounts.value.filter { it.userId == userId }

        override suspend fun getAllAccountsSync(): List<Account> = _accounts.value

        override suspend fun createAccount(account: Account): Long {
            _accounts.update { it + account }
            return account.id
        }

        override suspend fun updateAccount(account: Account): Int {
            _accounts.update { list -> list.map { if (it.id == account.id) account else it } }
            return 1
        }

        override suspend fun count(): Int = _accounts.value.size

        override suspend fun getAccounts(): List<com.mebanking.app.data.model.Account> = emptyList()
        override suspend fun getAccount(id: String): com.mebanking.app.data.model.Account =
            throw NotImplementedError()
    }

    private class FakeSessionManager(
        private var session: UserSession?,
    ) : SessionManager {
        private val _sessionState = MutableStateFlow<SessionState>(
            if (session != null) SessionState.Authenticated(session!!) else SessionState.Unauthenticated
        )
        override val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()
        override val currentSession: UserSession? get() = session

        override suspend fun login(username: String, password: CharSequence): Result<UserSession> =
            Result.failure(com.mebanking.app.domain.model.DomainError.Unauthorized())

        override fun startSession(session: UserSession) {
            this.session = session
            _sessionState.value = SessionState.Authenticated(session)
        }

        override fun expireSession() {
            session = null
            _sessionState.value = SessionState.Expired
        }

        override fun logout() {
            session = null
            _sessionState.value = SessionState.Unauthenticated
        }

        override fun reset() {
            session = null
            _sessionState.value = SessionState.Unauthenticated
        }
    }
}
