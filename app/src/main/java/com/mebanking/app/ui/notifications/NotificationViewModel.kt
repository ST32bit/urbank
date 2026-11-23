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

enum class NotificationFilter(val label: String) {
    ALL("Tất cả"),
    BALANCE("Biến động số dư"),
    PROMOTION("Khuyến mãi"),
    SECURITY("Bảo mật"),
}

data class NotificationUiState(
    val isLoading: Boolean = true,
    val notifications: List<BankNotification> = emptyList(),
    val selectedFilter: NotificationFilter = NotificationFilter.ALL,
    val unreadCount: Int = 0,
) {
    val filteredNotifications: List<BankNotification>
        get() = when (selectedFilter) {
            NotificationFilter.ALL -> notifications
            NotificationFilter.BALANCE -> notifications.filter { it.type == NotificationType.BALANCE_FLUCTUATION }
            NotificationFilter.PROMOTION -> notifications.filter { it.type == NotificationType.PROMOTION }
            NotificationFilter.SECURITY -> notifications.filter { it.type == NotificationType.SECURITY }
        }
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
        }
    }
}
