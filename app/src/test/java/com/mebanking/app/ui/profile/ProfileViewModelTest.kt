package com.mebanking.app.ui.profile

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
        assertEquals(2, state.trustedDevices.size)
    }

    @Test
    fun toggleBiometrics_updatesFlagAndShowsSuccess() = runTest {
        advanceUntilIdle()

        viewModel.toggleBiometrics(false)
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
    fun updateDailyLimit_updatesState() = runTest {
        advanceUntilIdle()

        viewModel.updateDailyLimit(250_000_000L)
        val state = viewModel.uiState.value

        assertEquals(250_000_000L, state.dailyTransferLimit)
        assertFalse(state.showLimitDialog)
        assertNotNull(state.successMessage)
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

        assertEquals(1, state.trustedDevices.size)
        assertEquals("dev-1", state.trustedDevices[0].id)
        assertNotNull(state.successMessage)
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
package com.mebanking.app.ui.profile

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
        assertEquals(2, state.trustedDevices.size)
    }

    @Test
    fun toggleBiometrics_updatesFlagAndShowsSuccess() = runTest {
        advanceUntilIdle()

        viewModel.toggleBiometrics(false)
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
    fun updateDailyLimit_updatesState() = runTest {
        advanceUntilIdle()

        viewModel.updateDailyLimit(250_000_000L)
        val state = viewModel.uiState.value

        assertEquals(250_000_000L, state.dailyTransferLimit)
        assertFalse(state.showLimitDialog)
        assertNotNull(state.successMessage)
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

        assertEquals(1, state.trustedDevices.size)
        assertEquals("dev-1", state.trustedDevices[0].id)
        assertNotNull(state.successMessage)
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

