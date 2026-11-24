package com.mebanking.app.domain.model

data class TransactionLimits(
    val userId: Long,
    val perTransactionLimit: Long = 100_000_000L,
    val dailyTransferLimit: Long = 300_000_000L,
    val dailyBillLimit: Long = 50_000_000L,
    val dailySpentToday: Long = 15_250_000L,
) {
    val remainingDailyLimit: Long
        get() = maxOf(0L, dailyTransferLimit - dailySpentToday)

    val dailyUsagePercentage: Float
        get() = if (dailyTransferLimit > 0) {
            (dailySpentToday.toFloat() / dailyTransferLimit.toFloat()).coerceIn(0f, 1f)
        } else 0f
}

data class SecuritySettings(
    val userId: Long,
    val biometricLoginEnabled: Boolean = true,
    val biometricTransactionEnabled: Boolean = true, // QĐ 2345/QĐ-NHNN (>10tr)
    val smartOtpEnabled: Boolean = true,
    val smartOtpPinLength: Int = 6,
    val accountAlias: String? = "hoangnam.pro",
    val isEmergencyLocked: Boolean = false,
)

data class TrustedDevice(
    val id: String,
    val deviceName: String,
    val osVersion: String,
    val ipAddress: String,
    val location: String,
    val lastActive: Long,
    val isCurrentDevice: Boolean = false,
)

data class LoginAuditLog(
    val id: String,
    val deviceName: String,
    val timestamp: Long,
    val location: String,
    val ipAddress: String,
    val isSuccess: Boolean,
    val failureReason: String? = null,
)
