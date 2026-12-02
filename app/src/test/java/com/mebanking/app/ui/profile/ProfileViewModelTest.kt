package com.mebanking.app.ui.profile

import com.mebanking.app.data.repository.DefaultNotificationRepository
import com.mebanking.app.data.repository.DefaultSecurityRepository
import com.mebanking.app.domain.model.LimitRequestStatus
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.SessionState
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.service.SessionManager
import com.mebanking.app.ui.theme.ThemeManager
import com.mebanking.app.ui.theme.ThemeMode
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
class ProfileViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val testSession = UserSession(
        userId = 1L,
        username = "customer1",
        role = Role.CUSTOMER,
        fullName = "Nguyễn Văn Khách",
    )

    private lateinit var fakeSessionManager: FakeSessionManager
    private lateinit var securityRepository: DefaultSecurityRepository
    private lateinit var viewModel: ProfileViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeSessionManager = FakeSessionManager(testSession)
        securityRepository = DefaultSecurityRepository(DefaultNotificationRepository())
        viewModel = ProfileViewModel(
            sessionManager = fakeSessionManager,
            userDao = null,
            securityRepository = securityRepository,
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
        assertEquals(3, state.trustedDevices.size)
    }

    @Test
    fun toggleBiometrics_requiresConfirmToDisableAndUpdatesFlag() = runTest {
        advanceUntilIdle()

        viewModel.toggleBiometrics(false)
        assertTrue(viewModel.uiState.value.isBiometricsEnabled)
        assertTrue(viewModel.uiState.value.showDisableBiometricConfirmDialog)

        viewModel.confirmDisableBiometrics()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isBiometricsEnabled)
        assertFalse(viewModel.uiState.value.showDisableBiometricConfirmDialog)
        assertNotNull(viewModel.uiState.value.successMessage)

        viewModel.toggleBiometrics(true)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isBiometricsEnabled)
    }

    @Test
    fun togglePrivacyMode_updatesFlag() = runTest {
        advanceUntilIdle()

        viewModel.togglePrivacyMode(true)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isPrivacyModeEnabled)

        viewModel.togglePrivacyMode(false)
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isPrivacyModeEnabled)
    }

    @Test
    fun updateDailyLimit_submitsPendingRequestForOfficerApproval() = runTest {
        advanceUntilIdle()

        viewModel.updateDailyLimit(250_000_000L)
        advanceUntilIdle()
        val state = viewModel.uiState.value

        assertEquals(300_000_000L, state.dailyTransferLimit)
        assertNotNull(state.pendingLimitRequest)
        assertEquals(LimitRequestStatus.PENDING, state.pendingLimitRequest?.status)
        assertEquals(250_000_000L, state.pendingLimitRequest?.requestedDailyTransferLimit)
        assertFalse(state.showLimitDialog)
        assertNotNull(state.successMessage)
    }

    @Test
    fun changeSmartOtpPin_validatesIncorrectOldPin() = runTest {
        advanceUntilIdle()

        viewModel.changeSmartOtpPin("000000", "654321", "654321")
        advanceUntilIdle()
        val state = viewModel.uiState.value

        assertEquals("123456", state.smartOtpPin)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun changeSmartOtpPin_validatesMismatchedConfirmPin() = runTest {
        advanceUntilIdle()

        viewModel.changeSmartOtpPin("123456", "654321", "111111")
        advanceUntilIdle()
        val state = viewModel.uiState.value

        assertEquals("123456", state.smartOtpPin)
        assertEquals("Xác nhận mã PIN không trùng khớp", state.errorMessage)
    }

    @Test
    fun changeSmartOtpPin_successUpdatesPin() = runTest {
        advanceUntilIdle()

        viewModel.changeSmartOtpPin("123456", "654321", "654321")
        advanceUntilIdle()
        val state = viewModel.uiState.value

        assertEquals("654321", state.smartOtpPin)
        assertNull(state.errorMessage)
        assertNotNull(state.successMessage)
    }

    @Test
    fun removeTrustedDevice_removesDeviceFromList() = runTest {
        advanceUntilIdle()

        viewModel.removeTrustedDevice("dev-ipad")
        advanceUntilIdle()
        val state = viewModel.uiState.value

        assertEquals(2, state.trustedDevices.size)
        assertTrue(state.trustedDevices.none { it.id == "dev-ipad" })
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

    // --- Double ---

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
