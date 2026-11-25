package com.mebanking.app.ui.beneficiary

import com.mebanking.app.data.repository.BeneficiaryRepository
import com.mebanking.app.domain.model.Beneficiary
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BeneficiaryViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val testSession = UserSession(
        userId = 1L,
        username = "customer1",
        role = Role.CUSTOMER,
        fullName = "Nguyễn Văn Khách",
    )

    private val sampleBeneficiaries = listOf(
        Beneficiary(
            id = "ben-1",
            userId = 1L,
            accountNumber = "200123456789",
            recipientName = "TRẦN VĂN B",
            nickname = "Bạn thân Đại học",
            bankName = "MEbanking Nội bộ",
        ),
        Beneficiary(
            id = "ben-2",
            userId = 1L,
            accountNumber = "001100223344",
            recipientName = "NGUYỄN THỊ MAI",
            nickname = "Tiền phòng trọ",
            bankName = "Vietcombank",
        ),
    )

    private lateinit var fakeRepo: FakeBeneficiaryRepository
    private lateinit var fakeSession: FakeSessionManager
    private lateinit var viewModel: BeneficiaryViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepo = FakeBeneficiaryRepository(sampleBeneficiaries)
        fakeSession = FakeSessionManager(testSession)
        viewModel = BeneficiaryViewModel(fakeRepo, fakeSession)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadData_populatesBeneficiaries() = runTest {
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(2, state.allBeneficiaries.size)
        assertEquals(2, state.filteredBeneficiaries.size)
    }

    @Test
    fun onSearchQueryChanged_filtersCorrectly() = runTest {
        advanceUntilIdle()

        viewModel.onSearchQueryChanged("phòng trọ")
        assertEquals(1, viewModel.uiState.value.filteredBeneficiaries.size)
        assertEquals("ben-2", viewModel.uiState.value.filteredBeneficiaries.first().id)

        viewModel.onSearchQueryChanged("200123")
        assertEquals(1, viewModel.uiState.value.filteredBeneficiaries.size)
        assertEquals("ben-1", viewModel.uiState.value.filteredBeneficiaries.first().id)

        viewModel.onSearchQueryChanged("")
        assertEquals(2, viewModel.uiState.value.filteredBeneficiaries.size)
    }

    @Test
    fun addBeneficiary_addsToRepoAndUpdatesState() = runTest {
        advanceUntilIdle()

        viewModel.addBeneficiary("55667788", "LE HOANG NAM", "Đồng nghiệp", "Techcombank")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(3, state.allBeneficiaries.size)
        assertFalse(state.showAddDialog)
        assertNotNull(state.successMessage)
    }

    @Test
    fun updateNickname_updatesItem() = runTest {
        advanceUntilIdle()

        viewModel.updateNickname("ben-1", "Bạn thân chí cốt")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Bạn thân chí cốt", state.allBeneficiaries.first { it.id == "ben-1" }.nickname)
        assertNull(state.editingBeneficiary)
        assertNotNull(state.successMessage)
    }

    @Test
    fun deleteBeneficiary_removesItem() = runTest {
        advanceUntilIdle()

        viewModel.deleteBeneficiary("ben-1")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.allBeneficiaries.size)
        assertFalse(state.allBeneficiaries.any { it.id == "ben-1" })
        assertNotNull(state.successMessage)
    }

    // --- Fakes ---

    private class FakeBeneficiaryRepository(initial: List<Beneficiary>) : BeneficiaryRepository {
        private val _flow = MutableStateFlow(initial)

        override fun observeBeneficiaries(userId: Long): Flow<List<Beneficiary>> {
            return _flow.map { list -> list.filter { it.userId == userId } }
        }

        override suspend fun getBeneficiaries(userId: Long): List<Beneficiary> {
            return _flow.value.filter { it.userId == userId }
        }

        override suspend fun addBeneficiary(beneficiary: Beneficiary): Result<Unit> {
            _flow.update { listOf(beneficiary) + it }
            return Result.success(Unit)
        }

        override suspend fun updateNickname(id: String, newNickname: String): Result<Unit> {
            _flow.update { list ->
                list.map { if (it.id == id) it.copy(nickname = newNickname) else it }
            }
            return Result.success(Unit)
        }

        override suspend fun deleteBeneficiary(id: String): Result<Unit> {
            _flow.update { list -> list.filter { it.id != id } }
            return Result.success(Unit)
        }
    }

    private class FakeSessionManager(private val session: UserSession?) : SessionManager {
        private val _state = MutableStateFlow<SessionState>(
            if (session != null) SessionState.Authenticated(session) else SessionState.Unauthenticated
        )
        override val sessionState: StateFlow<SessionState> = _state.asStateFlow()
        override val currentSession: UserSession? get() = session
        override suspend fun login(username: String, password: CharSequence): Result<UserSession> =
            Result.failure(com.mebanking.app.domain.model.DomainError.Unauthorized())
        override fun startSession(session: UserSession) = Unit
        override fun expireSession() = Unit
        override fun logout() = Unit
        override fun reset() = Unit
    }
}
