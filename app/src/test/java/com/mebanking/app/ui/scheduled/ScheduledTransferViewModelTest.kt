package com.mebanking.app.ui.scheduled

import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.DefaultBeneficiaryRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.model.RecurrenceFrequency
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.SessionState
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.service.SessionManager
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ScheduledTransferViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): ScheduledTransferViewModel {
        val accountRepo = FakeAccountRepository()
        val beneficiaryRepo = DefaultBeneficiaryRepository()
        val sessionManager = FakeSessionManager(
            UserSession(userId = 1L, username = "customer1", fullName = "Nguyễn Văn A", role = Role.CUSTOMER)
        )
        return ScheduledTransferViewModel(accountRepo, beneficiaryRepo, sessionManager)
    }

    @Test
    fun initialState_loadsSeedSchedulesAndBeneficiaries() = runTest {
        val vm = createViewModel()
        advanceUntilIdle()
        val state = vm.uiState.value

        assertEquals(3, state.schedules.size)
        assertEquals(2, state.activeCount)
        assertTrue(state.beneficiaries.isNotEmpty())
        assertTrue(state.totalMonthlyCommitmentVnd > 0L)
    }

    @Test
    fun createSchedule_addsNewActiveScheduleAndClearsDraft() = runTest {
        val vm = createViewModel()
        advanceUntilIdle()

        vm.onShowCreateDialog(true)
        vm.onDraftTitleChanged("Đóng học phí")
        vm.onDraftAccountChanged("200123456789")
        vm.onDraftRecipientNameChanged("TRẦN VĂN B")
        vm.onDraftAmountChanged("3500000")
        vm.onDraftFrequencySelected(RecurrenceFrequency.MONTHLY)

        vm.createSchedule()
        val state = vm.uiState.value

        assertFalse(state.showCreateDialog)
        assertEquals(4, state.schedules.size)
        assertEquals("Đóng học phí", state.schedules.first().title)
        assertEquals(3_500_000L, state.schedules.first().amountVnd)
        assertNotNull(state.successMessage)
    }

    @Test
    fun toggleScheduleActive_updatesActiveCount() = runTest {
        val vm = createViewModel()
        advanceUntilIdle()

        vm.toggleScheduleActive("sch-1")
        assertEquals(1, vm.uiState.value.activeCount)
    }

    @Test
    fun runNow_incrementsExecutionCountAndShowsMessage() = runTest {
        val vm = createViewModel()
        advanceUntilIdle()
        val beforeCount = vm.uiState.value.schedules.first { it.id == "sch-1" }.executionCount

        vm.runNow("sch-1")
        val afterCount = vm.uiState.value.schedules.first { it.id == "sch-1" }.executionCount

        assertEquals(beforeCount + 1, afterCount)
        assertNotNull(vm.uiState.value.successMessage)
    }

    private class FakeAccountRepository : AccountRepository {
        private val sample = Account(1L, 1L, "100123456789", AccountType.CHECKING, 50_000_000L, "ACTIVE")
        override fun observeAccountsByUserId(userId: Long): Flow<List<Account>> = flowOf(listOf(sample))
        override fun observeAllAccounts(): Flow<List<Account>> = flowOf(listOf(sample))
        override suspend fun getAccountsByUserIdSync(userId: Long): List<Account> = listOf(sample)
        override suspend fun getAccountById(id: Long): Account = sample
        override suspend fun getAccountByNumber(accountNumber: String): Account = sample
        override suspend fun getAllAccountsSync(): List<Account> = listOf(sample)
        override suspend fun createAccount(account: Account): Long = 1L
        override suspend fun updateAccount(account: Account): Int = 1
        override suspend fun count(): Int = 1
        override suspend fun getAccounts(): List<com.mebanking.app.data.model.Account> = emptyList()
        override suspend fun getAccount(id: String): com.mebanking.app.data.model.Account =
            throw NoSuchElementException("Not used")
    }

    private class FakeSessionManager(private val session: UserSession?) : SessionManager {
        private val _state = MutableStateFlow<SessionState>(
            if (session != null) SessionState.Authenticated(session) else SessionState.Unauthenticated
        )
        override val sessionState: StateFlow<SessionState> = _state.asStateFlow()
        override val currentSession: UserSession? get() = session
        override suspend fun login(username: String, password: CharSequence): Result<UserSession> =
            Result.failure(DomainError.Unauthorized())
        override fun startSession(session: UserSession) = Unit
        override fun expireSession() = Unit
        override fun logout() = Unit
        override fun reset() = Unit
    }
}
