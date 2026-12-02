package com.urbank.app.domain.model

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
    val biometricTransactionEnabled: Boolean = true, // >10tr theo quy định nhà nước
    val smartOtpEnabled: Boolean = true,
    val smartOtpPinLength: Int = 6,
    val accountAlias: String? = "hoangnam.pro",
    val isEmergencyLocked: Boolean = false,
    val lastLockActionAtMillis: Long = 0L,
)

enum class LimitRequestStatus {
    PENDING,
    APPROVED,
    REJECTED;

    companion object {
        fun fromString(raw: String?): LimitRequestStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

data class LimitChangeRequest(
    val id: String,
    val userId: Long,
    val username: String,
    val fullName: String,
    val requestedPerTxLimit: Long,
    val requestedDailyTransferLimit: Long,
    val requestedDailyBillLimit: Long,
    val status: LimitRequestStatus,
    val reviewerNote: String? = null,
    val createdAt: Long,
    val reviewedAt: Long? = null,
)

data class CounterWithdrawalTicket(
    val ticketCode: String,
    val userId: Long,
    val accountId: Long,
    val accountNumber: String,
    val customerName: String,
    val branchName: String,
    val amount: Long,
    val status: String,
    val createdAt: Long,
    val dispensedAt: Long? = null,
)

data class OfficerSupportRequest(
    val id: String,
    val userId: Long,
    val username: String,
    val fullName: String,
    val requestType: String, // UNLOCK_ACCOUNT, FORGOT_PASSWORD, GENERAL_SUPPORT
    val message: String,
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val officerReply: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val reviewedAt: Long? = null,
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

enum class SecurityLevel(val label: String) {
    EXCELLENT("AN TOÀN TUYỆT ĐỐI"),
    GOOD("BẢO MẬT TỐT"),
    FAIR("CẦN CẢI THIỆN"),
    AT_RISK("NGUY CƠ CAO"),
}

data class SecurityRecommendation(
    val id: String,
    val title: String,
    val description: String,
    val pointsGain: Int,
    val isCompleted: Boolean,
)

data class SecurityHealthScore(
    val score: Int,
    val maxScore: Int = 100,
    val level: SecurityLevel,
    val recommendations: List<SecurityRecommendation>,
)
