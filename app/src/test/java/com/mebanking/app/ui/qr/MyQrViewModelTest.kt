package com.mebanking.app.ui.qr

import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.SessionState
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.service.SessionManager
import com.mebanking.app.domain.util.VietQrPayload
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MyQrViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val testSession = UserSession(
        userId = 1L,
        username = "customer1",
        role = Role.CUSTOMER,
        fullName = "Nguyễn Văn Khách",
    )

    private val testAccounts = listOf(
        Account(
            id = 10L,
            userId = 1L,
            accountNumber = "100123456789",
            accountType = AccountType.CHECKING,
            balance = 25_000_000L,
            status = "ACTIVE",
        ),
        Account(
            id = 20L,
            userId = 1L,
            accountNumber = "100987654321",
            accountType = AccountType.SAVING,
            balance = 50_000_000L,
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
        override fun observeAccountsByUserId(userId: Long): Flow<List<Account>> =
            flowOf(accountList.filter { it.userId == userId })
        override fun observeAllAccounts(): Flow<List<Account>> = flowOf(accountList)
        override suspend fun getAccountById(id: Long): Account? = accountList.firstOrNull { it.id == id }
        override suspend fun getAccountByNumber(accountNumber: String): Account? =
            accountList.firstOrNull { it.accountNumber == accountNumber }
        override suspend fun getAccountsByUserIdSync(userId: Long): List<Account> =
            accountList.filter { it.userId == userId }
        override suspend fun getAllAccountsSync(): List<Account> = accountList
        override suspend fun createAccount(account: Account): Long = 1L
        override suspend fun updateAccount(account: Account): Int = 1
        override suspend fun count(): Int = accountList.size
        override suspend fun getAccounts(): List<com.mebanking.app.data.model.Account> = emptyList()
        override suspend fun getAccount(id: String): com.mebanking.app.data.model.Account =
            com.mebanking.app.data.model.Account("1", "test", "ACC", 0L, "VND")
    }

    @Test
    fun loadData_populatesAccountsAndInitialQrPayload() = runTest {
        val viewModel = MyQrViewModel(
            accountRepository = FakeAccountRepository(testAccounts),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(2, state.accounts.size)
        assertEquals(10L, state.selectedAccountId)
        assertEquals("Nguyễn Văn Khách", state.fullName)
        val payload = VietQrPayload.parse(state.qrPayload) ?: error("QR payload must be valid EMVCo")
        assertEquals(VietQrPayload.MEBANK_BIN, payload.bankBin)
        assertEquals("100123456789", payload.accountNumber)
        assertNull(payload.amount)
    }

    @Test
    fun onAmountInputChanged_updatesQrPayloadWithAmount() = runTest {
        val viewModel = MyQrViewModel(
            accountRepository = FakeAccountRepository(testAccounts),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        viewModel.onAmountInputChanged("500000")
        val state = viewModel.uiState.value
        assertEquals("500000", state.requestedAmountInput)
        val payload = VietQrPayload.parse(state.qrPayload) ?: error("QR payload must be valid EMVCo")
        assertEquals(500_000L, payload.amount)
        assertTrue(payload.isDynamic)
    }

    @Test
    fun onSelectAccount_updatesSelectedAccountAndQrPayload() = runTest {
        val viewModel = MyQrViewModel(
            accountRepository = FakeAccountRepository(testAccounts),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        viewModel.onSelectAccount(20L)
        val state = viewModel.uiState.value
        assertEquals(20L, state.selectedAccountId)
        val payload = VietQrPayload.parse(state.qrPayload) ?: error("QR payload must be valid EMVCo")
        assertEquals("100987654321", payload.accountNumber)
    }

    @Test
    fun onCopied_andDismissCopiedMessage() = runTest {
        val viewModel = MyQrViewModel(
            accountRepository = FakeAccountRepository(testAccounts),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        viewModel.onCopied("Đã sao chép số tài khoản")
        assertEquals("Đã sao chép số tài khoản", viewModel.uiState.value.copiedMessage)

        viewModel.onDismissCopiedMessage()
        assertNull(viewModel.uiState.value.copiedMessage)
    }
}
