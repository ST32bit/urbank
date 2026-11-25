package com.mebanking.app.ui.notifications

import com.mebanking.app.data.repository.NotificationRepository
import com.mebanking.app.domain.model.BankNotification
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.model.NotificationType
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
class NotificationViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val testSession = UserSession(
        userId = 1L,
        username = "customer1",
        role = Role.CUSTOMER,
        fullName = "Nguyễn Văn Khách",
    )

    private val testNotifications = listOf(
        BankNotification(
            id = 1L,
            userId = 1L,
            title = "Biến động số dư",
            message = "+5.000.000 VND từ CÔNG TY ABC",
            type = NotificationType.BALANCE_FLUCTUATION,
            amountChange = 5_000_000L,
            isRead = false,
        ),
        BankNotification(
            id = 2L,
            userId = 1L,
            title = "Khuyến mãi",
            message = "Giảm 50% vé xem phim",
            type = NotificationType.PROMOTION,
            isRead = false,
        ),
        BankNotification(
            id = 3L,
            userId = 1L,
            title = "Bảo mật",
            message = "Đăng nhập mới từ Android",
            type = NotificationType.SECURITY,
            isRead = true,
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

    private class FakeNotificationRepository(initial: List<BankNotification>) : NotificationRepository {
        private val _list = MutableStateFlow(initial)

        override fun observeNotifications(userId: Long): Flow<List<BankNotification>> {
            return _list.map { it.filter { n -> n.userId == userId } }
        }

        override fun observeUnreadCount(userId: Long): Flow<Int> {
            return _list.map { it.count { n -> n.userId == userId && !n.isRead } }
        }

        override suspend fun markAsRead(notificationId: Long) {
            _list.update { list ->
                list.map { if (it.id == notificationId) it.copy(isRead = true) else it }
            }
        }

        override suspend fun markAllAsRead(userId: Long) {
            _list.update { list ->
                list.map { if (it.userId == userId) it.copy(isRead = true) else it }
            }
        }

        override suspend fun addNotification(notification: BankNotification) {
            _list.update { listOf(notification) + it }
        }

        override suspend fun deleteNotification(notificationId: Long) {
            _list.update { list -> list.filterNot { it.id == notificationId } }
        }

        override suspend fun clearReadNotifications(userId: Long) {
            _list.update { list -> list.filterNot { it.userId == userId && it.isRead } }
        }
    }

    @Test
    fun loadData_populatesNotificationsAndUnreadCount() = runTest {
        val viewModel = NotificationViewModel(
            notificationRepository = FakeNotificationRepository(testNotifications),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(3, state.notifications.size)
        assertEquals(2, state.unreadCount)
        assertEquals(3, state.countAll)
        assertEquals(1, state.countBalance)
        assertEquals(1, state.countPromotion)
        assertEquals(1, state.countSecurity)
    }

    @Test
    fun selectFilter_filtersCorrectNotifications() = runTest {
        val viewModel = NotificationViewModel(
            notificationRepository = FakeNotificationRepository(testNotifications),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        viewModel.selectFilter(NotificationFilter.BALANCE)
        val balanceList = viewModel.uiState.value.filteredNotifications
        assertEquals(1, balanceList.size)
        assertEquals(NotificationType.BALANCE_FLUCTUATION, balanceList[0].type)

        viewModel.selectFilter(NotificationFilter.PROMOTION)
        val promoList = viewModel.uiState.value.filteredNotifications
        assertEquals(1, promoList.size)
        assertEquals(NotificationType.PROMOTION, promoList[0].type)
    }

    @Test
    fun markAsRead_updatesIsReadStatus() = runTest {
        val viewModel = NotificationViewModel(
            notificationRepository = FakeNotificationRepository(testNotifications),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        viewModel.markAsRead(1L)
        advanceUntilIdle()

        val updated = viewModel.uiState.value.notifications.first { it.id == 1L }
        assertTrue(updated.isRead)
        assertEquals(1, viewModel.uiState.value.unreadCount)
    }

    @Test
    fun markAllAsRead_marksEveryNotificationAsRead() = runTest {
        val viewModel = NotificationViewModel(
            notificationRepository = FakeNotificationRepository(testNotifications),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        viewModel.markAllAsRead()
        advanceUntilIdle()

        val allRead = viewModel.uiState.value.notifications.all { it.isRead }
        assertTrue(allRead)
        assertEquals(0, viewModel.uiState.value.unreadCount)
    }

    @Test
    fun openNotificationDetail_and_dismissDetail() = runTest {
        val viewModel = NotificationViewModel(
            notificationRepository = FakeNotificationRepository(testNotifications),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        val target = testNotifications[0]
        viewModel.openNotificationDetail(target)
        advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.selectedNotification)
        assertEquals(target.id, viewModel.uiState.value.selectedNotification?.id)
        assertTrue(viewModel.uiState.value.selectedNotification?.isRead == true)

        viewModel.dismissNotificationDetail()
        assertNull(viewModel.uiState.value.selectedNotification)
    }

    @Test
    fun simulateRealtimePush_addsNotificationSuccessfully() = runTest {
        val viewModel = NotificationViewModel(
            notificationRepository = FakeNotificationRepository(testNotifications),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        val initialCount = viewModel.uiState.value.notifications.size
        viewModel.simulateRealtimePush()
        advanceUntilIdle()

        val newCount = viewModel.uiState.value.notifications.size
        assertEquals(initialCount + 1, newCount)
        assertNotNull(viewModel.uiState.value.userMessage)
    }

    @Test
    fun deleteNotification_removesFromList() = runTest {
        val viewModel = NotificationViewModel(
            notificationRepository = FakeNotificationRepository(testNotifications),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        viewModel.deleteNotification(1L)
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.notifications.size)
        assertTrue(viewModel.uiState.value.notifications.none { it.id == 1L })
    }

    @Test
    fun clearReadNotifications_removesOnlyReadItems() = runTest {
        val viewModel = NotificationViewModel(
            notificationRepository = FakeNotificationRepository(testNotifications),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        viewModel.clearReadNotifications()
        advanceUntilIdle()

        // 1 read item (id=3) was removed, leaving 2 unread items
        assertEquals(2, viewModel.uiState.value.notifications.size)
        assertTrue(viewModel.uiState.value.notifications.all { !it.isRead })
    }
}
