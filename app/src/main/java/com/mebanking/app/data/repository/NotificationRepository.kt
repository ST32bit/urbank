package com.mebanking.app.data.repository

import com.mebanking.app.domain.model.BankNotification
import com.mebanking.app.domain.model.NotificationType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

interface NotificationRepository {
    fun observeNotifications(userId: Long): Flow<List<BankNotification>>
    fun observeUnreadCount(userId: Long): Flow<Int>
    suspend fun markAsRead(notificationId: Long)
    suspend fun markAllAsRead(userId: Long)
    suspend fun addNotification(notification: BankNotification)
    suspend fun deleteNotification(notificationId: Long) {}
    suspend fun clearReadNotifications(userId: Long) {}
    suspend fun seedDefaultsIfEmpty(userId: Long = 1L) {}
}

class DefaultNotificationRepository(
    private val notificationDao: com.mebanking.app.data.local.dao.NotificationDao? = null,
    private val cloudSyncService: com.mebanking.app.data.remote.FirebaseCloudSyncService? = null,
) : NotificationRepository {

    private val _notifications = MutableStateFlow<List<BankNotification>>(seedNotifications())
    val notifications: Flow<List<BankNotification>> = _notifications.asStateFlow()

    override fun observeNotifications(userId: Long): Flow<List<BankNotification>> {
        if (notificationDao != null) {
            return notificationDao.observeByUserId(userId).map { list ->
                list.map { it.toDomainModel() }
            }
        }
        return _notifications.map { list ->
            list.filter { it.userId == userId }.sortedByDescending { it.timestamp }
        }
    }

    override fun observeUnreadCount(userId: Long): Flow<Int> {
        if (notificationDao != null) {
            return notificationDao.observeUnreadCount(userId)
        }
        return _notifications.map { list ->
            list.count { it.userId == userId && !it.isRead }
        }
    }

    override suspend fun markAsRead(notificationId: Long) {
        if (notificationDao != null) {
            notificationDao.markAsRead(notificationId)
            return
        }
        _notifications.update { list ->
            list.map { if (it.id == notificationId) it.copy(isRead = true) else it }
        }
    }

    override suspend fun markAllAsRead(userId: Long) {
        if (notificationDao != null) {
            notificationDao.markAllAsRead(userId)
            return
        }
        _notifications.update { list ->
            list.map { if (it.userId == userId) it.copy(isRead = true) else it }
        }
    }

    override suspend fun addNotification(notification: BankNotification) {
        if (notificationDao != null) {
            val entity = com.mebanking.app.data.local.entity.NotificationEntity.fromDomainModel(
                notification.copy(id = 0L),
            )
            val newId = notificationDao.insert(entity)
            cloudSyncService?.pushNotificationAsync(entity.copy(id = newId))
            return
        }
        _notifications.update { listOf(notification) + it }
    }

    override suspend fun deleteNotification(notificationId: Long) {
        if (notificationDao != null) {
            notificationDao.deleteById(notificationId)
            return
        }
        _notifications.update { list -> list.filterNot { it.id == notificationId } }
    }

    override suspend fun clearReadNotifications(userId: Long) {
        if (notificationDao != null) {
            notificationDao.clearReadByUserId(userId)
            return
        }
        _notifications.update { list -> list.filterNot { it.userId == userId && it.isRead } }
    }

    override suspend fun seedDefaultsIfEmpty(userId: Long) {
        if (notificationDao != null && notificationDao.countByUserId(userId) == 0) {
            notificationDao.insertAllIfAbsent(
                seedNotifications()
                    .filter { it.userId == userId }
                    .map {
                        com.mebanking.app.data.local.entity.NotificationEntity.fromDomainModel(
                            it.copy(id = 0L),
                        )
                    },
            )
        }
    }

    private companion object {
        fun seedNotifications(): List<BankNotification> {
            val now = System.currentTimeMillis()
            return listOf(
                BankNotification(
                    id = 1L,
                    userId = 1L,
                    title = "Biến động số dư",
                    message = "Tài khoản 100123456789 +5.000.000 VND từ CÔNG TY TNHH CÔNG NGHỆ. Số dư hiện tại: 50.000.000 VND",
                    type = NotificationType.BALANCE_FLUCTUATION,
                    amountChange = 5_000_000L,
                    timestamp = now - 15 * 60 * 1000L, // 15 mins ago
                    isRead = false,
                ),
                BankNotification(
                    id = 2L,
                    userId = 1L,
                    title = "Ưu đãi Đặt vé máy bay",
                    message = "Nhận ngay voucher giảm 100.000đ cho chuyến bay nội địa khi thanh toán trực tiếp qua ME Lifestyle!",
                    type = NotificationType.PROMOTION,
                    timestamp = now - 2 * 3600 * 1000L, // 2 hours ago
                    isRead = false,
                ),
                BankNotification(
                    id = 3L,
                    userId = 1L,
                    title = "Cảnh báo bảo mật",
                    message = "Đăng nhập thành công từ thiết bị mới. Nếu không phải bạn, vui lòng liên hệ hotline 1900 8888 ngay.",
                    type = NotificationType.SECURITY,
                    timestamp = now - 5 * 3600 * 1000L, // 5 hours ago
                    isRead = true,
                ),
                BankNotification(
                    id = 4L,
                    userId = 1L,
                    title = "Thanh toán hóa đơn thành công",
                    message = "Hóa đơn điện lực EVN tháng 11 -250.000 VND đã được thanh toán thành công.",
                    type = NotificationType.BALANCE_FLUCTUATION,
                    amountChange = -250_000L,
                    timestamp = now - 24 * 3600 * 1000L, // 1 day ago
                    isRead = true,
                ),
            )
        }
    }
}
