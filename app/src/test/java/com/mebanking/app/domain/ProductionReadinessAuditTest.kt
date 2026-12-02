package com.mebanking.app.domain

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import com.mebanking.app.data.local.entity.TransactionEntity
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.TransactionRepository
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
import com.mebanking.app.domain.service.SessionSecurityGuard
import com.mebanking.app.domain.service.TransactionAuthenticationPolicy
import com.mebanking.app.domain.service.TransactionService
import com.mebanking.app.domain.util.VietQrParser
import com.mebanking.app.ui.analytics.SpendingAnalyticsViewModel
import com.mebanking.app.ui.transfer.TransferViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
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
class ProductionReadinessAuditTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // 1. VietQrParser EMVCo
    @Test
    fun vietQrParser_parsesStandardAndRejectsTamperedCrc() {
        val payload = VietQrParser.build(
            accountNumber = "100123456789",
            amount = 250_000L,
            merchantName = "PHAM MINH QUAN",
            purpose = "Thanh toan cafe",
        )
        val parsed = VietQrParser.parse(payload)
        assertNotNull(parsed)
        assertEquals(VietQrParser.MEBANK_BIN, parsed!!.bankBin)
        assertEquals("100123456789", parsed.accountNumber)
        assertEquals(250_000L, parsed.amount)
        assertEquals("THANH TOAN CAFE", parsed.purpose)

        val tampered = payload.dropLast(1) + if (payload.last() == '0') '1' else '0'
        assertNull(VietQrParser.parse(tampered))
    }

    // 2. Auto-Lookup with 500ms debounce & validation
    @Test
    fun transferAutoLookup_debounces500ms_andValidatesNapasAndErrors() = runTest {
        val vm = TransferViewModel(
            transactionService = StubTransactionService(),
            accountRepository = StubAccountRepository(
                listOf(Account(1L, 1L, "100123456789", AccountType.CHECKING, 50_000_000L)),
            ),
            sessionManager = StubSessionManager(),
        )
        advanceUntilIdle()

        vm.setInterbankMode(true)
        vm.onAmountChanged("100000")
        vm.onToAccountNumberChanged("9999888877")

        assertTrue(vm.uiState.value.isLookingUpBeneficiary)
        assertNull(vm.uiState.value.beneficiaryName)

        advanceTimeBy(500L)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.isLookingUpBeneficiary)
        assertEquals("PHAM THANH THAO • Vietcombank", vm.uiState.value.beneficiaryName)
        assertTrue(vm.uiState.value.canSubmit)

        vm.onToAccountNumberChanged("1903556677")
        advanceTimeBy(500L)
        advanceUntilIdle()
        assertEquals("PHAM THANH THAO • Vietcombank", vm.uiState.value.beneficiaryName)

        vm.onToAccountNumberChanged("00000000")
        advanceTimeBy(500L)
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.beneficiaryLookupError)
        assertFalse(vm.uiState.value.canSubmit)

        vm.onToAccountNumberChanged("12345")
        assertNotNull(vm.uiState.value.beneficiaryLookupError)
        assertFalse(vm.uiState.value.canSubmit)
    }

    // 3. SessionSecurityGuard (Privacy Shield + 3-minute timeout)
    @Test
    fun sessionSecurityGuard_activatesPrivacyShieldAndLogsOutAfter3Minutes() {
        var nowMs = 1_000_000L
        var authenticated = true
        val privacyEnabled = true
        var logoutCount = 0

        val guard = SessionSecurityGuard(
            timeoutMs = 180_000L,
            clockMs = { nowMs },
            isAuthenticated = { authenticated },
            isPrivacyShieldEnabled = { privacyEnabled },
            onSessionTimeout = {
                logoutCount++
                authenticated = false
            },
        )
        val owner = object : LifecycleOwner {
            override val lifecycle: Lifecycle = LifecycleRegistry.createUnsafe(this)
        }

        guard.onPause(owner)
        assertTrue(guard.isPrivacyShieldActive.value)

        nowMs += 120_000L
        guard.onResume(owner)
        assertFalse(guard.isPrivacyShieldActive.value)
        assertEquals(0, logoutCount)
        assertNull(guard.sessionExpiredMessage.value)

        guard.onStop(owner)
        assertTrue(guard.isPrivacyShieldActive.value)
        nowMs += 181_000L
        guard.onStart(owner)
        assertEquals(1, logoutCount)
        assertEquals(SessionSecurityGuard.TIMEOUT_MESSAGE, guard.sessionExpiredMessage.value)
        assertFalse(guard.isPrivacyShieldActive.value)
    }

    // 4. Analytics Empty State for newly created customer (0 transactions -> no NaN, 0 ₫)
    @Test
    fun spendingAnalytics_newCustomerZeroTransactions_returnsCleanEmptyState() = runTest {
        val vm = SpendingAnalyticsViewModel(
            transactionRepository = EmptyTransactionRepository(),
            accountRepository = StubAccountRepository(
                listOf(Account(10L, 99L, "100199998888", AccountType.CHECKING, 1_000_000L)),
            ),
            sessionManager = StubSessionManager(userId = 99L),
        )
        advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.isLoading)
        assertEquals(0L, state.totalIncome)
        assertEquals(0L, state.totalExpense)
        assertEquals(0L, state.netSavings)
        assertTrue(state.categories.isEmpty())
        assertFalse(state.budgetProgress.isNaN())
    }

    // ── Minimal Fakes ─────────────────────────────────────────
    private class StubSessionManager(userId: Long = 1L) : SessionManager {
        private val session = UserSession(userId, "customer1", Role.CUSTOMER, "Phạm Minh Quân")
        private val _state = MutableStateFlow<SessionState>(SessionState.Authenticated(session))
        override val sessionState: StateFlow<SessionState> = _state.asStateFlow()
        override val currentSession: UserSession = session
        override suspend fun login(username: String, password: CharSequence) = Result.success(session)
        override fun startSession(session: UserSession) = Unit
        override fun expireSession() { _state.value = SessionState.Unauthenticated }
        override fun logout() { _state.value = SessionState.Unauthenticated }
        override fun reset() { _state.value = SessionState.Unauthenticated }
    }

    private class StubAccountRepository(private val list: List<Account>) : AccountRepository {
        override fun observeAccountsByUserId(userId: Long) = flowOf(list)
        override fun observeAllAccounts() = flowOf(list)
        override suspend fun getAccountById(id: Long) = list.firstOrNull { it.id == id }
        override suspend fun getAccountByNumber(accountNumber: String) = list.firstOrNull { it.accountNumber == accountNumber }
        override suspend fun getAccountsByUserIdSync(userId: Long) = list
        override suspend fun getAllAccountsSync() = list
        override suspend fun createAccount(account: Account) = account.id
        override suspend fun updateAccount(account: Account) = 1
        override suspend fun count() = list.size
        override suspend fun getAccounts(): List<com.mebanking.app.data.model.Account> = emptyList()
        override suspend fun getAccount(id: String): com.mebanking.app.data.model.Account =
            com.mebanking.app.data.model.Account("1", "test", "ACC", 0L, "VND")
    }

    private class StubTransactionService : TransactionService {
        override var authenticationPolicy: TransactionAuthenticationPolicy = DefaultTransactionAuthenticationPolicy()
        override suspend fun executeTransfer(request: TransferRequest, session: UserSession) = Result.success(
            TransactionResult(1L, request.fromAccountId, request.toAccountId, request.amount, TransactionStatus.SUCCESS, 1000L, request.note),
        )
        override suspend fun executeDeposit(accountId: Long, amount: Long, idempotencyKey: String, session: UserSession) = Result.failure<TransactionResult>(DomainError.InvalidData())
        override suspend fun executeWithdrawal(accountId: Long, amount: Long, idempotencyKey: String, session: UserSession) = Result.failure<TransactionResult>(DomainError.InvalidData())
        override suspend fun reconcileLedger(accountId: Long) = Result.failure<ReconciliationReport>(DomainError.InvalidData())
    }

    private class EmptyTransactionRepository : TransactionRepository {
        override fun getTransactionsForAccount(accountId: Long): Flow<List<TransactionEntity>> = flowOf(emptyList())
        override fun getTransactionsForUser(userId: Long): Flow<List<TransactionEntity>> = flowOf(emptyList())
        override suspend fun getTransactionsForAccountSync(accountId: Long) = emptyList<TransactionEntity>()
        override suspend fun getTransactionById(id: Long): TransactionEntity? = null
        override fun getAllTransactions(): Flow<List<TransactionEntity>> = flowOf(emptyList())
        override suspend fun insertTransaction(transaction: TransactionEntity) = 1L
        override suspend fun executeTransfer(request: TransferRequest) = Result.failure<TransactionResult>(DomainError.InvalidData())
        override suspend fun executeDeposit(accountId: Long, amount: Long, note: String?, idempotencyKey: String?) = Result.failure<TransactionResult>(DomainError.InvalidData())
        override suspend fun executeWithdrawal(accountId: Long, amount: Long, note: String?, idempotencyKey: String?) = Result.failure<TransactionResult>(DomainError.InvalidData())
        override suspend fun count() = 0
    }
}
