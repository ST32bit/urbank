package com.urbank.app.ui.security

import com.urbank.app.data.repository.DefaultCardRepository
import com.urbank.app.data.repository.DefaultNotificationRepository
import com.urbank.app.data.repository.DefaultSecurityRepository
import com.urbank.app.domain.model.Role
import com.urbank.app.domain.model.SecurityLevel
import com.urbank.app.domain.model.SecuritySettings
import com.urbank.app.domain.model.SessionState
import com.urbank.app.domain.model.TrustedDevice
import com.urbank.app.domain.model.UserSession
import com.urbank.app.domain.service.SessionManager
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SecurityCenterViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val testSession = UserSession(
        userId = 1L,
        username = "customer1",
        role = Role.CUSTOMER,
        fullName = "Nguyễn Văn Khách",
    )

    private lateinit var notificationRepository: DefaultNotificationRepository
    private lateinit var securityRepository: DefaultSecurityRepository
    private lateinit var cardRepository: DefaultCardRepository
    private lateinit var sessionManager: FakeSessionManager
    private lateinit var viewModel: SecurityCenterViewModel

    private var fakeClock = 1_700_000_000_000L

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeClock = 1_700_000_000_000L
        notificationRepository = DefaultNotificationRepository()
        cardRepository = DefaultCardRepository()
        securityRepository = DefaultSecurityRepository(
            notificationRepository = notificationRepository,
            cardRepository = cardRepository,
            clockMs = { fakeClock },
        )
        sessionManager = FakeSessionManager(testSession)
        viewModel = SecurityCenterViewModel(
            securityRepository = securityRepository,
            cardRepository = cardRepository,
            notificationRepository = notificationRepository,
            sessionManager = sessionManager,
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun triggerPanicFreeze_activatesFreezeLocksCardsAndPreservesLimits() = runTest {
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isPanicFreezeActive)
        assertEquals(0, viewModel.uiState.value.lockedCardCount)

        viewModel.triggerPanicFreeze()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isPanicFreezeActive)
        assertEquals(2, state.lockedCardCount)
        assertEquals(300_000_000L, state.limits.dailyTransferLimit)
        assertEquals(100_000_000L, state.limits.perTransactionLimit)
        assertFalse(state.showPanicFreezeConfirmDialog)
        assertNotNull(state.userMessage)
    }

    @Test
    fun deactivatePanicFreeze_withCorrectPin_deactivatesAndRestores() = runTest {
        advanceUntilIdle()
        viewModel.triggerPanicFreeze()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isPanicFreezeActive)

        fakeClock += DefaultSecurityRepository.LOCK_COOLDOWN_MILLIS + 60_000L
        viewModel.openUnfreezeDialog()
        viewModel.deactivatePanicFreeze("123456")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isPanicFreezeActive)
        assertFalse(state.showUnfreezeDialog)
        assertEquals(0, state.lockedCardCount)
        assertEquals(300_000_000L, state.limits.dailyTransferLimit)
    }

    @Test
    fun deactivatePanicFreeze_withWrongPin_failsAndRemainsLocked() = runTest {
        advanceUntilIdle()
        viewModel.triggerPanicFreeze()
        advanceUntilIdle()

        fakeClock += DefaultSecurityRepository.LOCK_COOLDOWN_MILLIS + 60_000L
        viewModel.openUnfreezeDialog()
        viewModel.deactivatePanicFreeze("999999")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isPanicFreezeActive)
        assertTrue(state.showUnfreezeDialog)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun computeSecurityHealthScore_allFactorsEnabled_returns100Excellent() {
        val settings = SecuritySettings(
            userId = 1L,
            biometricLoginEnabled = true,
            biometricTransactionEnabled = true,
            smartOtpEnabled = true,
            smartOtpPinLength = 6,
            accountAlias = "vip.user",
        )
        val devices = listOf(
            TrustedDevice("1", "Pixel 8", "Android 14", "1.1.1.1", "HCM", 0L, true),
        )

        val score = SecurityCenterViewModel.computeSecurityHealthScore(settings, devices)
        assertEquals(100, score.score)
        assertEquals(SecurityLevel.EXCELLENT, score.level)
        assertTrue(score.recommendations.all { it.isCompleted })
    }

    @Test
    fun computeSecurityHealthScore_noOptionalFactorsEnabled_keepsMandatoryFacePoints() {
        val settings = SecuritySettings(
            userId = 1L,
            biometricLoginEnabled = false,
            biometricTransactionEnabled = false,
            smartOtpEnabled = false,
            smartOtpPinLength = 4,
            accountAlias = null,
        )
        val devices = (1..5).map {
            TrustedDevice("$it", "Dev $it", "OS", "1.1.1.1", "VN", 0L, false)
        }

        val score = SecurityCenterViewModel.computeSecurityHealthScore(settings, devices)
        assertEquals(25, score.score)
        assertEquals(SecurityLevel.AT_RISK, score.level)
        assertTrue(score.recommendations.single { it.id == "biometric_tx" }.isCompleted)
    }

    @Test
    fun toggleBiometricLogin_updatesScoreDynamically() = runTest {
        advanceUntilIdle()
        assertEquals(100, viewModel.uiState.value.healthScore.score)

        viewModel.toggleBiometricLogin(false)
        advanceUntilIdle()
        assertEquals(100, viewModel.uiState.value.healthScore.score)
        assertTrue(viewModel.uiState.value.showDisableBiometricConfirmDialog)

        viewModel.confirmDisableBiometrics()
        advanceUntilIdle()
        assertEquals(80, viewModel.uiState.value.healthScore.score)
        assertEquals(SecurityLevel.GOOD, viewModel.uiState.value.healthScore.level)

        viewModel.toggleBiometricLogin(true)
        advanceUntilIdle()
        assertEquals(100, viewModel.uiState.value.healthScore.score)
        assertEquals(SecurityLevel.EXCELLENT, viewModel.uiState.value.healthScore.level)
    }

    @Test
    fun showConfirmDialog_andDismiss_updatesFlags() = runTest {
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.showPanicFreezeConfirmDialog)

        viewModel.openPanicFreezeConfirm()
        assertTrue(viewModel.uiState.value.showPanicFreezeConfirmDialog)

        viewModel.dismissPanicFreezeConfirm()
        assertFalse(viewModel.uiState.value.showPanicFreezeConfirmDialog)
    }

    private class FakeSessionManager(initialSession: UserSession?) : SessionManager {
        private val _sessionState = MutableStateFlow<SessionState>(
            if (initialSession != null) SessionState.Authenticated(initialSession)
            else SessionState.Unauthenticated,
        )
        override val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()
        override val currentSession: UserSession?
            get() = (_sessionState.value as? SessionState.Authenticated)?.user

        override suspend fun login(username: String, password: CharSequence): Result<UserSession> =
            Result.failure(UnsupportedOperationException("Not used"))

        override fun startSession(session: UserSession) {
            _sessionState.value = SessionState.Authenticated(session)
        }

        override fun expireSession() {
            _sessionState.value = SessionState.Unauthenticated
        }

        override fun logout() {
            _sessionState.value = SessionState.Unauthenticated
        }

        override fun reset() {
            _sessionState.value = SessionState.Unauthenticated
        }
    }
}
