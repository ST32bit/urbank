package com.mebanking.app.domain.model

enum class RecurrenceFrequency(val displayName: String, val badge: String) {
    WEEKLY("Hàng tuần", "7 ngày/lần"),
    MONTHLY("Hàng tháng", "Mỗi tháng"),
    QUARTERLY("Hàng quý", "3 tháng/lần"),
}

data class ScheduledTransfer(
    val id: String,
    val title: String,
    val recipientName: String,
    val toAccountNumber: String,
    val bankName: String,
    val amountVnd: Long,
    val frequency: RecurrenceFrequency,
    val executionDayLabel: String,
    val nextRunDateLabel: String,
    val isActive: Boolean = true,
    val executionCount: Int = 0,
)
