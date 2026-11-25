package com.mebanking.app.ui.splitbill

import com.mebanking.app.data.repository.DefaultBeneficiaryRepository
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.SessionState
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.service.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
class SplitBillViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): SplitBillViewModel {
        val repo = DefaultBeneficiaryRepository()
        val sessionManager = FakeSessionManager(
            UserSession(userId = 1L, username = "customer1", fullName = "Nguyễn Văn A", role = Role.CUSTOMER)
        )
        return SplitBillViewModel(repo, sessionManager)
    }

    @Test
    fun initialState_loadsSeedBillsAndPendingAmount() = runTest {
        val vm = createViewModel()
        advanceUntilIdle()
        val state = vm.uiState.value

        assertEquals(2, state.bills.size)
        assertTrue(state.totalPendingToCollectVnd > 0L)
        assertEquals(2, state.activeBillsCount)
        assertTrue(state.savedBeneficiaries.isNotEmpty())
    }

    @Test
    fun createSplitBill_splitsEquallyAndAddsToTop() = runTest {
        val vm = createViewModel()
        advanceUntilIdle()

        vm.onShowCreateDialog(true)
        vm.onDraftTitleChanged("Cà phê sáng")
        vm.onDraftAmountChanged("300000")
        vm.onToggleBeneficiarySelection("ben-1")
        vm.onToggleBeneficiarySelection("ben-3")

        vm.createSplitBill()
        val state = vm.uiState.value

        assertFalse(state.showCreateDialog)
        assertNull(state.errorMessage)
        assertEquals(3, state.bills.size)
        val created = state.bills.first()
        assertEquals("Cà phê sáng", created.title)
        assertEquals(3, created.participants.size)
        assertEquals(100_000L, created.participants[0].amountVnd)
        assertEquals(100_000L, created.participants[1].amountVnd)
        assertEquals(100_000L, created.participants[2].amountVnd)
    }

    @Test
    fun createSplitBill_withLessThanTwoParticipants_showsValidationError() = runTest {
        val vm = createViewModel()
        advanceUntilIdle()

        vm.onShowCreateDialog(true)
        vm.onDraftTitleChanged("Test")
        vm.onDraftAmountChanged("100000")
        vm.createSplitBill()

        assertNotNull(vm.uiState.value.errorMessage)
        assertTrue(vm.uiState.value.showCreateDialog)
    }

    @Test
    fun toggleParticipantPaid_updatesPendingTotalAndSettledState() = runTest {
        val vm = createViewModel()
        advanceUntilIdle()
        val beforePending = vm.uiState.value.totalPendingToCollectVnd

        vm.toggleParticipantPaid("sb-2", "ben-3")
        val state = vm.uiState.value

        assertEquals(beforePending - 450_000L, state.totalPendingToCollectVnd)
        assertTrue(state.bills.first { it.id == "sb-2" }.isFullySettled)
    }

    @Test
    fun deleteBill_removesBillFromList() = runTest {
        val vm = createViewModel()
        advanceUntilIdle()
        vm.deleteBill("sb-1")
        assertEquals(1, vm.uiState.value.bills.size)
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
