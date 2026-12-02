package com.urbank.app.ui.officer

import com.urbank.app.data.local.dao.UserDao
import com.urbank.app.data.local.entity.AccountEntity
import com.urbank.app.data.local.entity.UserEntity
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.model.DomainError
import com.urbank.app.domain.model.MortgageAccountDetails
import com.urbank.app.domain.model.Role
import com.urbank.app.domain.model.SessionState
import com.urbank.app.domain.model.UserSession
import com.urbank.app.domain.service.AccountService
import com.urbank.app.domain.service.OfficerCustomerService
import com.urbank.app.domain.service.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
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
class OfficerViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val officerSession = UserSession(
        userId = 2L,
        username = "officer1",
        role = Role.OFFICER,
        fullName = "Trần Thị Cán Bộ",
    )

    private val sampleUsers = listOf(
        UserEntity(
            id = 1L,
            username = "customer1",
            passwordHash = "hash1",
            fullName = "Nguyễn Văn Khách",
            email = "khach@test.com",
            phone = "0901234567",
            role = Role.CUSTOMER,
            kycVerified = true,
        ),
        UserEntity(
            id = 2L,
            username = "officer1",
            passwordHash = "hash2",
            fullName = "Trần Thị Cán Bộ",
            email = "canbo@test.com",
            phone = "0987654321",
            role = Role.OFFICER,
        ),
        UserEntity(
            id = 3L,
            username = "customer2",
            passwordHash = "hash3",
            fullName = "Lê Thị Lan",
            email = "lan@test.com",
            phone = "0912345678",
            role = Role.CUSTOMER,
            kycVerified = false,
        ),
    )

    private val sampleAccounts = listOf(
        Account(
            id = 10L,
            userId = 1L,
            accountNumber = "1000000001",
            accountType = AccountType.CHECKING,
            balance = 5_000_000L,
        ),
        Account(
            id = 11L,
            userId = 1L,
            accountNumber = "2000000001",
            accountType = AccountType.SAVING,
            balance = 20_000_000L,
            interestRate = 5.5,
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
        override suspend fun login(username: String, password: CharSequence): Result<UserSession> = Result.failure(DomainError.Unauthorized())
        override fun startSession(session: UserSession) = Unit
        override fun expireSession() = Unit
        override fun logout() = Unit
        override fun reset() = Unit
    }

    private class FakeUserDao(private val users: List<UserEntity>) : UserDao {
        override suspend fun insert(user: UserEntity): Long = 100L
        override suspend fun insertAll(users: List<UserEntity>): List<Long> = emptyList()
        override suspend fun upsert(user: UserEntity) = Unit
        override suspend fun getById(id: Long): UserEntity? = users.firstOrNull { it.id == id }
        override suspend fun getByUsername(username: String): UserEntity? = users.firstOrNull { it.username == username }
        override fun getAll(): Flow<List<UserEntity>> = flowOf(users)
        override fun getAllCustomers(): Flow<List<UserEntity>> = flowOf(users.filter { it.role == Role.CUSTOMER })
        override suspend fun count(): Int = users.size
        override suspend fun update(user: UserEntity): Int = 1
        override suspend fun delete(user: UserEntity): Int = 1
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

    private class FakeOfficerCustomerService : OfficerCustomerService {
        var createdUser: String? = null
        var updatedProfile: Pair<Long, String>? = null

        override suspend fun createCustomer(
            username: String,
            rawPassword: String,
            fullName: String,
            email: String,
            phone: String,
            kycVerified: Boolean,
            cccd: String,
            dateOfBirth: String,
        ): Result<Long> {
            createdUser = username
            return Result.success(99L)
        }

        override suspend fun updateCustomerProfile(
            targetUserId: Long,
            fullName: String,
            email: String,
            phone: String,
            kycVerified: Boolean?,
            cccd: String?,
            dateOfBirth: String?,
        ): Result<Unit> {
            updatedProfile = targetUserId to fullName
            return Result.success(Unit)
        }
    }

    private class FakeAccountService : AccountService {
        var modifiedRate: Pair<Long, Double>? = null

        override fun observeAccounts(session: UserSession): Flow<List<Account>> = emptyFlow()
        override fun getAccountsForUser(userId: Long): Flow<List<Account>> = emptyFlow()
        override suspend fun getAccountById(accountId: Long, session: UserSession): Result<Account> = Result.failure(DomainError.NotFound())
        override suspend fun calculateMonthlySavingProfit(accountId: Long, session: UserSession): Result<Long> = Result.failure(DomainError.InvalidData())
        override suspend fun calculateMonthlySavingProfit(accountId: Long): Result<Long> = Result.failure(DomainError.InvalidData())
        override suspend fun modifySavingInterestRate(accountId: Long, newRate: Double, officerSession: UserSession): Result<Account> {
            modifiedRate = accountId to newRate
            return Result.success(
                Account(
                    id = accountId,
                    userId = 1L,
                    accountNumber = "2000000001",
                    accountType = AccountType.SAVING,
                    balance = 20_000_000L,
                    interestRate = newRate,
                ),
            )
        }
        override suspend fun updateSavingInterestRate(accountId: Long, newRate: Double, session: UserSession): Result<Unit> = Result.success(Unit)
        override suspend fun getMortgageDetails(accountId: Long, session: UserSession): Result<MortgageAccountDetails> = Result.failure(DomainError.InvalidData())
        override suspend fun getMortgageDetails(accountId: Long): Result<MortgageAccountDetails> = Result.failure(DomainError.InvalidData())
    }

    @Test
    fun loadCustomers_filtersCustomersOnly() = runTest {
        val viewModel = OfficerViewModel(
            officerCustomerService = FakeOfficerCustomerService(),
            accountService = FakeAccountService(),
            accountRepository = FakeAccountRepository(sampleAccounts),
            userDao = FakeUserDao(sampleUsers),
            sessionManager = FakeSessionManager(officerSession),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        // sampleUsers has 2 customers and 1 officer -> only 2 customers should be present
        assertEquals(2, state.customers.size)
        assertTrue(state.customers.all { it.role == Role.CUSTOMER })
    }

    @Test
    fun searchCustomer_filtersCorrectly() = runTest {
        val viewModel = OfficerViewModel(
            officerCustomerService = FakeOfficerCustomerService(),
            accountService = FakeAccountService(),
            accountRepository = FakeAccountRepository(sampleAccounts),
            userDao = FakeUserDao(sampleUsers),
            sessionManager = FakeSessionManager(officerSession),
        )
        advanceUntilIdle()

        viewModel.onSearchQueryChanged("Lan")
        val filtered = viewModel.uiState.value.filteredCustomers
        assertEquals(1, filtered.size)
        assertEquals("Lê Thị Lan", filtered.first().fullName)
    }

    @Test
    fun createCustomer_callsServiceAndSetsSuccess() = runTest {
        val fakeOfficerService = FakeOfficerCustomerService()
        val viewModel = OfficerViewModel(
            officerCustomerService = fakeOfficerService,
            accountService = FakeAccountService(),
            accountRepository = FakeAccountRepository(sampleAccounts),
            userDao = FakeUserDao(sampleUsers),
            sessionManager = FakeSessionManager(officerSession),
        )
        advanceUntilIdle()

        viewModel.onNewFullNameChanged("Khách Hàng Mới")
        viewModel.onNewUsernameChanged("newcustomer")
        viewModel.onNewPasswordChanged("Password@123")
        viewModel.onNewEmailChanged("new@test.com")
        viewModel.onNewPhoneChanged("0909999999")
        viewModel.createCustomer()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isSubmitting)
        assertNotNull(state.successMessage)
        assertTrue(state.successMessage!!.contains("#99"))
        assertEquals("newcustomer", fakeOfficerService.createdUser)
    }

    @Test
    fun modifyInterestRate_callsServiceAndUpdatesState() = runTest {
        val fakeAccountService = FakeAccountService()
        val viewModel = OfficerViewModel(
            officerCustomerService = FakeOfficerCustomerService(),
            accountService = fakeAccountService,
            accountRepository = FakeAccountRepository(sampleAccounts),
            userDao = FakeUserDao(sampleUsers),
            sessionManager = FakeSessionManager(officerSession),
        )
        advanceUntilIdle()

        val savingAcc = sampleAccounts.first { it.accountType == AccountType.SAVING }
        viewModel.openModifyInterestDialog(savingAcc)
        viewModel.onInterestRateInputChanged("6.8")
        viewModel.saveInterestRate()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.showInterestDialog)
        assertNotNull(state.successMessage)
        assertTrue(state.successMessage!!.contains("6.8"))
        assertEquals(11L, fakeAccountService.modifiedRate?.first)
        assertEquals(6.8, fakeAccountService.modifiedRate?.second ?: 0.0, 0.001)
    }

    @Test
    fun saveInterestRate_rejectsRateAbove20Percent() = runTest {
        val fakeAccountService = FakeAccountService()
        val viewModel = OfficerViewModel(
            officerCustomerService = FakeOfficerCustomerService(),
            accountService = fakeAccountService,
            accountRepository = FakeAccountRepository(sampleAccounts),
            userDao = FakeUserDao(sampleUsers),
            sessionManager = FakeSessionManager(officerSession),
        )
        advanceUntilIdle()

        val savingAcc = sampleAccounts.first { it.accountType == AccountType.SAVING }
        viewModel.openModifyInterestDialog(savingAcc)
        viewModel.onInterestRateInputChanged("20.1")
        viewModel.saveInterestRate()
        advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.errorMessage)
        assertNull(fakeAccountService.modifiedRate)
    }

    @Test
    fun applyGlobalSavingRate_accepts20PercentAndNotifiesAllUsers() = runTest {
        val fakeAccountService = FakeAccountService()
        val notifications = com.urbank.app.data.repository.DefaultNotificationRepository()
        val viewModel = OfficerViewModel(
            officerCustomerService = FakeOfficerCustomerService(),
            accountService = fakeAccountService,
            accountRepository = FakeAccountRepository(sampleAccounts),
            userDao = FakeUserDao(sampleUsers),
            sessionManager = FakeSessionManager(officerSession),
            notificationRepository = notifications,
        )
        advanceUntilIdle()

        viewModel.onGlobalSavingRateChanged("20.0")
        viewModel.applyGlobalSavingRate()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals(20.0, fakeAccountService.modifiedRate?.second ?: 0.0, 0.001)
        listOf(1L, 2L, 3L).forEach { userId ->
            val received = notifications.observeNotifications(userId).first()
            assertTrue(received.any { it.title == "Lãi suất tiết kiệm đã được đồng bộ" })
        }
    }
}
