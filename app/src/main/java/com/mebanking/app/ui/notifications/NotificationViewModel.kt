package com.mebanking.app.ui.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.repository.NotificationRepository
import com.mebanking.app.domain.model.BankNotification
import com.mebanking.app.domain.model.NotificationType
import com.mebanking.app.domain.service.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class NotificationFilter(val label: String, val icon: String) {
    ALL("Tất cả", "🔔"),
    BALANCE("Biến động", "💰"),
    PROMOTION("Khuyến mãi", "🎁"),
    SECURITY("Bảo mật", "🛡️"),
}

data class NotificationUiState(
    val isLoading: Boolean = true,
    val notifications: List<BankNotification> = emptyList(),
    val selectedFilter: NotificationFilter = NotificationFilter.ALL,
    val unreadCount: Int = 0,
    val selectedNotification: BankNotification? = null,
    val userMessage: String? = null,
) {
    val filteredNotifications: List<BankNotification>
        get() = when (selectedFilter) {
            NotificationFilter.ALL -> notifications
            NotificationFilter.BALANCE -> notifications.filter { it.type == NotificationType.BALANCE_FLUCTUATION }
            NotificationFilter.PROMOTION -> notifications.filter { it.type == NotificationType.PROMOTION }
            NotificationFilter.SECURITY -> notifications.filter { it.type == NotificationType.SECURITY }
        }

    val countAll: Int get() = notifications.size
    val countBalance: Int get() = notifications.count { it.type == NotificationType.BALANCE_FLUCTUATION }
    val countPromotion: Int get() = notifications.count { it.type == NotificationType.PROMOTION }
    val countSecurity: Int get() = notifications.count { it.type == NotificationType.SECURITY }
}

class NotificationViewModel(
    private val notificationRepository: NotificationRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        val session = sessionManager.currentSession ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            notificationRepository.observeNotifications(session.userId).collect { list ->
                _uiState.update { it.copy(isLoading = false, notifications = list) }
            }
        }
        viewModelScope.launch {
            notificationRepository.observeUnreadCount(session.userId).collect { count ->
                _uiState.update { it.copy(unreadCount = count) }
            }
        }
    }

    fun selectFilter(filter: NotificationFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun markAsRead(notificationId: Long) {
        viewModelScope.launch {
            notificationRepository.markAsRead(notificationId)
        }
    }

    fun markAllAsRead() {
        val session = sessionManager.currentSession ?: return
        viewModelScope.launch {
            notificationRepository.markAllAsRead(session.userId)
            _uiState.update { it.copy(userMessage = "Đã đánh dấu đã đọc tất cả thông báo") }
        }
    }

    fun openNotificationDetail(notification: BankNotification) {
        markAsRead(notification.id)
        _uiState.update { it.copy(selectedNotification = notification.copy(isRead = true)) }
    }

    fun dismissNotificationDetail() {
        _uiState.update { it.copy(selectedNotification = null) }
    }

    fun deleteNotification(notificationId: Long) {
        viewModelScope.launch {
            notificationRepository.deleteNotification(notificationId)
            _uiState.update { current ->
                val nextSelected = if (current.selectedNotification?.id == notificationId) null else current.selectedNotification
                current.copy(selectedNotification = nextSelected, userMessage = "Đã xóa thông báo")
            }
        }
    }

    fun clearReadNotifications() {
        val session = sessionManager.currentSession ?: return
        viewModelScope.launch {
            notificationRepository.clearReadNotifications(session.userId)
            _uiState.update { it.copy(userMessage = "Đã dọn dẹp các thông báo đã đọc") }
        }
    }

    fun simulateRealtimePush() {
        val session = sessionManager.currentSession ?: return
        val now = System.currentTimeMillis()
        val isIncome = (now % 2 == 0L)
        val amount = if (isIncome) 2_500_000L else -180_000L
        val simulatedNotification = BankNotification(
            id = now,
            userId = session.userId,
            title = if (isIncome) "Biến động số dư (+)" else "Biến động số dư (-)",
            message = if (isIncome) {
                "Tài khoản 100123456789 +2.500.000 VND từ VIETQR NAPAS 24/7 (Thanh toán nhuận bút dự án VIP). Số dư khả dụng: 50.153.000 VND."
            } else {
                "Tài khoản 100123456789 -180.000 VND tại Highland Coffee Roastery. Số dư khả dụng: 47.473.000 VND."
            },
            type = NotificationType.BALANCE_FLUCTUATION,
            amountChange = amount,
            timestamp = now,
            isRead = false,
        )

        viewModelScope.launch {
            notificationRepository.addNotification(simulatedNotification)
            _uiState.update {
                it.copy(
                    userMessage = if (isIncome) "⚡ Nhận thông báo tiền vào +2.500.000 VND!" else "⚡ Nhận thông báo chi tiêu -180.000 VND!",
                )
            }
        }
    }

    fun dismissMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }
}
