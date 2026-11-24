package com.mebanking.app.domain.model

enum class NotificationType(val icon: String, val label: String) {
    BALANCE_FLUCTUATION("💰", "Biến động số dư"),
    PROMOTION("🎁", "Khuyến mãi"),
    SECURITY("🛡️", "Bảo mật"),
    SYSTEM("🔔", "Hệ thống"),
}

data class BankNotification(
    val id: Long = System.currentTimeMillis(),
    val userId: Long,
    val title: String,
    val message: String,
    val type: NotificationType,
    val amountChange: Long? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
)
