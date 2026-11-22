package com.mebanking.app.ui.auth

import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.SessionState
import com.mebanking.app.domain.model.User
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.service.AuthService
import com.mebanking.app.domain.service.CreateCustomerRequest
import com.mebanking.app.domain.service.UpdateProfileRequest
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeAuthService: FakeAuthService
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeAuthService = FakeAuthService()
        viewModel = LoginViewModel(
            authService = fakeAuthService,
            awaitDatabaseReady = {},
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_hasEmptyFieldsAndCannotSubmit() {
        val state = viewModel.uiState.value
        assertEquals("", state.username)
        assertEquals("", state.password)
        assertFalse(state.isSubmitting)
        assertFalse(state.canSubmit)
    }

    @Test
    fun onUsernameChanged_updatesState() {
        viewModel.onUsernameChanged("customer1")
        assertEquals("customer1", viewModel.uiState.value.username)
        assertFalse(viewModel.uiState.value.canSubmit)
    }

    @Test
    fun onPasswordChanged_updatesState() {
        viewModel.onPasswordChanged("Password@123")
        assertEquals("Password@123", viewModel.uiState.value.password)
        assertFalse(viewModel.uiState.value.canSubmit)
    }

    @Test
    fun whenBothFilled_canSubmitIsTrue() {
        viewModel.onUsernameChanged("customer1")
        viewModel.onPasswordChanged("Password@123")
        assertTrue(viewModel.uiState.value.canSubmit)
    }

    @Test
    fun fillDemoCredentials_customer_populatesCustomerCredentials() {
        viewModel.fillDemoCredentials("CUSTOMER")
        val state = viewModel.uiState.value
        assertEquals("customer1", state.username)
        assertEquals("Password@123", state.password)
        assertTrue(state.canSubmit)
    }

    @Test
    fun fillDemoCredentials_officer_populatesOfficerCredentials() {
        viewModel.fillDemoCredentials("OFFICER")
        val state = viewModel.uiState.value
        assertEquals("officer1", state.username)
        assertEquals("Password@123", state.password)
        assertTrue(state.canSubmit)
    }

    @Test
    fun login_successful_triggersAuthServiceLogin() = runTest(testDispatcher) {
        viewModel.fillDemoCredentials("CUSTOMER")
        viewModel.login()
        advanceUntilIdle()

        assertEquals("customer1", fakeAuthService.lastLoginUsername)
    }

    private class FakeAuthService : AuthService {
        private val _sessionState = MutableStateFlow<SessionState>(SessionState.Unauthenticated)
        override val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

        var lastLoginUsername: String? = null

        override suspend fun login(username: String, password: CharSequence): Result<UserSession> {
            lastLoginUsername = username
            val session = UserSession(1L, username, Role.CUSTOMER, "Demo User")
            _sessionState.value = SessionState.Authenticated(session)
            return Result.success(session)
        }

        override suspend fun logout(): Result<Unit> {
            _sessionState.value = SessionState.Unauthenticated
            return Result.success(Unit)
        }

        override fun requireRole(requiredRole: Role): Result<UserSession> = Result.failure(UnsupportedOperationException())
        override fun requireCustomer(): Result<UserSession> = Result.failure(UnsupportedOperationException())
        override fun requireOfficer(): Result<UserSession> = Result.failure(UnsupportedOperationException())
        override suspend fun getCustomerProfile(userId: Long, callerSession: UserSession): Result<User> = Result.failure(UnsupportedOperationException())
        override suspend fun getOfficerProfile(callerSession: UserSession): Result<User> = Result.failure(UnsupportedOperationException())
        override suspend fun updateOwnProfile(callerSession: UserSession, request: UpdateProfileRequest): Result<User> = Result.failure(UnsupportedOperationException())
        override suspend fun createCustomerByOfficer(officerSession: UserSession, request: CreateCustomerRequest): Result<User> = Result.failure(UnsupportedOperationException())
        override suspend fun updateCustomerByOfficer(officerSession: UserSession, targetUserId: Long, request: UpdateProfileRequest): Result<User> = Result.failure(UnsupportedOperationException())
    }
}
