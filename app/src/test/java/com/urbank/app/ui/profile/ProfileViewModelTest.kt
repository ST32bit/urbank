package com.urbank.app.ui.profile

import com.urbank.app.data.local.dao.UserDao
import com.urbank.app.data.local.entity.UserEntity
import com.urbank.app.data.local.security.PasswordHasher
import com.urbank.app.domain.model.Role
import com.urbank.app.domain.model.SessionState
import com.urbank.app.domain.model.UserSession
import com.urbank.app.domain.service.SessionManager
import com.urbank.app.ui.theme.ThemeManager
import com.urbank.app.ui.theme.ThemeMode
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
class ProfileViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val testSession = UserSession(
        userId = 1L,
        username = "customer1",
        role = Role.CUSTOMER,
        fullName = "Nguyễn Văn Khách",
    )

    private lateinit var fakeSessionManager: FakeSessionManager
    private lateinit var viewModel: ProfileViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeSessionManager = FakeSessionManager(testSession)
        viewModel = ProfileViewModel(
            sessionManager = fakeSessionManager,
            userDao = null,
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_loadsUserDataFromSession() = runTest {
        advanceUntilIdle()
        val state = viewModel.uiState.value

        assertEquals(1L, state.userId)
        assertEquals("customer1", state.username)
        assertEquals("Nguyễn Văn Khách", state.fullName)
        assertEquals(Role.CUSTOMER, state.role)
        assertTrue(state.isKycVerified)
        assertTrue(state.isBiometricsEnabled)
        assertEquals(0, state.trustedDevices.size)
    }

    @Test
    fun toggleBiometrics_updatesFlagAndShowsSuccess() = runTest {
        advanceUntilIdle()

        viewModel.toggleBiometrics(false)
        assertTrue(viewModel.uiState.value.showDisableBiometricConfirmDialog)
        viewModel.confirmDisableBiometrics()
        assertFalse(viewModel.uiState.value.isBiometricsEnabled)
        assertNotNull(viewModel.uiState.value.successMessage)

        viewModel.toggleBiometrics(true)
        assertTrue(viewModel.uiState.value.isBiometricsEnabled)
    }

    @Test
    fun togglePrivacyMode_updatesFlag() = runTest {
        advanceUntilIdle()

        viewModel.togglePrivacyMode(true)
        assertTrue(viewModel.uiState.value.isPrivacyModeEnabled)

        viewModel.togglePrivacyMode(false)
        assertFalse(viewModel.uiState.value.isPrivacyModeEnabled)
    }

    @Test
    fun updateDailyLimit_requiresSecurityRepositoryForOfficerApproval() = runTest {
        advanceUntilIdle()

        viewModel.updateDailyLimit(250_000_000L)
        val state = viewModel.uiState.value

        assertEquals(300_000_000L, state.dailyTransferLimit)
        assertFalse(state.showLimitDialog)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun changeSmartOtpPin_validatesIncorrectOldPin() = runTest {
        advanceUntilIdle()

        viewModel.changeSmartOtpPin("000000", "654321", "654321")
        val state = viewModel.uiState.value

        assertEquals("123456", state.smartOtpPin)
        assertEquals("Mã PIN cũ không chính xác", state.errorMessage)
    }

    @Test
    fun changeSmartOtpPin_validatesMismatchedConfirmPin() = runTest {
        advanceUntilIdle()

        viewModel.changeSmartOtpPin("123456", "654321", "111111")
        val state = viewModel.uiState.value

        assertEquals("123456", state.smartOtpPin)
        assertEquals("Xác nhận mã PIN không trùng khớp", state.errorMessage)
    }

    @Test
    fun changeSmartOtpPin_successUpdatesPin() = runTest {
        advanceUntilIdle()

        viewModel.changeSmartOtpPin("123456", "654321", "654321")
        val state = viewModel.uiState.value

        assertEquals("654321", state.smartOtpPin)
        assertNull(state.errorMessage)
        assertNotNull(state.successMessage)
    }

    @Test
    fun removeTrustedDevice_removesDeviceFromList() = runTest {
        advanceUntilIdle()

        viewModel.removeTrustedDevice("dev-2")
        val state = viewModel.uiState.value

        assertTrue(state.trustedDevices.isEmpty())
        assertNotNull(state.successMessage)
    }

    @Test
    fun setThemeMode_updatesThemeAndState() = runTest {
        advanceUntilIdle()

        viewModel.setThemeMode(ThemeMode.LIGHT)
        advanceUntilIdle()

        assertEquals(ThemeMode.LIGHT, viewModel.uiState.value.themeMode)
        assertEquals(ThemeMode.LIGHT, ThemeManager.themeMode.value)
        assertNotNull(viewModel.uiState.value.successMessage)

        viewModel.setThemeMode(ThemeMode.DARK)
        advanceUntilIdle()

        assertEquals(ThemeMode.DARK, viewModel.uiState.value.themeMode)
        assertEquals(ThemeMode.DARK, ThemeManager.themeMode.value)
    }

    @Test
    fun changeAccountPassword_rejectsWrongCurrentPassword() = runTest {
        val dao = InMemoryUserDao(
            UserEntity(
                id = 1L,
                username = "customer1",
                passwordHash = PasswordHasher.hashPasswordV1("OldPass123"),
                fullName = "Nguyễn Văn Khách",
                email = "khach@urbank.vn",
                phone = "0901234567",
                role = Role.CUSTOMER,
            ),
        )
        val vm = ProfileViewModel(sessionManager = fakeSessionManager, userDao = dao)
        advanceUntilIdle()

        vm.changeAccountPassword("WrongPass", "NewPass123", "NewPass123")
        advanceUntilIdle()

        assertEquals("Mật khẩu hiện tại không chính xác.", vm.uiState.value.errorMessage)
        assertTrue(PasswordHasher.verifyPassword("OldPass123", dao.stored!!.passwordHash))
    }

    @Test
    fun changeAccountPassword_rejectsMismatchedConfirmPassword() = runTest {
        val dao = InMemoryUserDao(
            UserEntity(
                id = 1L,
                username = "customer1",
                passwordHash = PasswordHasher.hashPasswordV1("OldPass123"),
                fullName = "Nguyễn Văn Khách",
                email = "khach@urbank.vn",
                phone = "0901234567",
                role = Role.CUSTOMER,
            ),
        )
        val vm = ProfileViewModel(sessionManager = fakeSessionManager, userDao = dao)
        advanceUntilIdle()

        vm.changeAccountPassword("OldPass123", "NewPass123", "DifferentPass")
        advanceUntilIdle()

        assertEquals("Mật khẩu xác nhận không khớp.", vm.uiState.value.errorMessage)
    }

    @Test
    fun changeAccountPassword_updatesPasswordWithOnlyThreePasswordFields() = runTest {
        val dao = InMemoryUserDao(
            UserEntity(
                id = 1L,
                username = "customer1",
                passwordHash = PasswordHasher.hashPasswordV1("OldPass123"),
                fullName = "Nguyễn Văn Khách",
                email = "khach@urbank.vn",
                phone = "0901234567",
                role = Role.CUSTOMER,
            ),
        )
        val vm = ProfileViewModel(sessionManager = fakeSessionManager, userDao = dao)
        advanceUntilIdle()

        vm.changeAccountPassword("OldPass123", "NewPass123", "NewPass123")
        advanceUntilIdle()

        assertNull(vm.uiState.value.errorMessage)
        assertFalse(vm.uiState.value.showChangePasswordDialog)
        assertEquals("Đổi mật khẩu tài khoản thành công.", vm.uiState.value.successMessage)
        assertTrue(PasswordHasher.verifyPassword("NewPass123", dao.stored!!.passwordHash))
    }

    private class InMemoryUserDao(initial: UserEntity?) : UserDao {
        var stored: UserEntity? = initial

        override suspend fun insert(user: UserEntity): Long {
            stored = user
            return user.id
        }

        override suspend fun insertAll(users: List<UserEntity>): List<Long> = emptyList()

        override suspend fun upsert(user: UserEntity) {
            stored = user
        }

        override suspend fun getById(id: Long): UserEntity? = stored?.takeIf { it.id == id }

        override suspend fun getByUsername(username: String): UserEntity? = stored?.takeIf { it.username == username }

        override fun getAll(): Flow<List<UserEntity>> = flowOf(listOfNotNull(stored))

        override fun getAllCustomers(): Flow<List<UserEntity>> =
            flowOf(listOfNotNull(stored?.takeIf { it.role == Role.CUSTOMER }))

        override suspend fun count(): Int = if (stored != null) 1 else 0

        override suspend fun update(user: UserEntity): Int {
            stored = user
            return 1
        }

        override suspend fun delete(user: UserEntity): Int = 0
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
            Result.failure(com.urbank.app.domain.model.DomainError.Unauthorized())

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
