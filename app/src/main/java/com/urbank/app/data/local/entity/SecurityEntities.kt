package com.urbank.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.urbank.app.domain.model.LoginAuditLog
import com.urbank.app.domain.model.SecuritySettings
import com.urbank.app.domain.model.TransactionLimits
import com.urbank.app.domain.model.TrustedDevice

@Entity(tableName = "security_profiles")
data class SecurityProfileEntity(
    @PrimaryKey
    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "per_transaction_limit")
    val perTransactionLimit: Long,

    @ColumnInfo(name = "daily_transfer_limit")
    val dailyTransferLimit: Long,

    @ColumnInfo(name = "daily_bill_limit")
    val dailyBillLimit: Long,

    @ColumnInfo(name = "daily_spent_today")
    val dailySpentToday: Long,

    @ColumnInfo(name = "prev_per_transaction_limit")
    val prevPerTransactionLimit: Long?,

    @ColumnInfo(name = "prev_daily_transfer_limit")
    val prevDailyTransferLimit: Long?,

    @ColumnInfo(name = "prev_daily_bill_limit")
    val prevDailyBillLimit: Long?,

    @ColumnInfo(name = "biometric_login_enabled")
    val biometricLoginEnabled: Boolean,

    @ColumnInfo(name = "biometric_transaction_enabled")
    val biometricTransactionEnabled: Boolean,

    @ColumnInfo(name = "smart_otp_enabled")
    val smartOtpEnabled: Boolean,

    @ColumnInfo(name = "smart_otp_pin_length")
    val smartOtpPinLength: Int,

    @ColumnInfo(name = "smart_otp_pin_hash")
    val smartOtpPinHash: String?,

    @ColumnInfo(name = "account_alias")
    val accountAlias: String?,

    @ColumnInfo(name = "is_emergency_locked")
    val isEmergencyLocked: Boolean,

    @ColumnInfo(name = "privacy_shield_enabled")
    val privacyShieldEnabled: Boolean,

    @ColumnInfo(name = "monthly_budget_vnd")
    val monthlyBudgetVnd: Long,

    @ColumnInfo(name = "last_lock_action_at_millis")
    val lastLockActionAtMillis: Long = 0L,
) {
    fun toTransactionLimits(): TransactionLimits = TransactionLimits(
        userId = userId,
        perTransactionLimit = perTransactionLimit,
        dailyTransferLimit = dailyTransferLimit,
        dailyBillLimit = dailyBillLimit,
        dailySpentToday = dailySpentToday,
    )

    fun toSecuritySettings(): SecuritySettings = SecuritySettings(
        userId = userId,
        biometricLoginEnabled = biometricLoginEnabled,
        biometricTransactionEnabled = biometricTransactionEnabled,
        smartOtpEnabled = smartOtpEnabled,
        smartOtpPinLength = smartOtpPinLength,
        accountAlias = accountAlias,
        isEmergencyLocked = isEmergencyLocked,
        lastLockActionAtMillis = lastLockActionAtMillis,
    )
}

@Entity(
    tableName = "trusted_devices",
    indices = [Index(value = ["user_id"])],
)
data class TrustedDeviceEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "device_name")
    val deviceName: String,

    @ColumnInfo(name = "os_version")
    val osVersion: String,

    @ColumnInfo(name = "ip_address")
    val ipAddress: String,

    @ColumnInfo(name = "location")
    val location: String,

    @ColumnInfo(name = "last_active")
    val lastActive: Long,

    @ColumnInfo(name = "is_current_device")
    val isCurrentDevice: Boolean,
) {
    fun toDomainModel(): TrustedDevice = TrustedDevice(
        id = id,
        deviceName = deviceName,
        osVersion = osVersion,
        ipAddress = ipAddress,
        location = location,
        lastActive = lastActive,
        isCurrentDevice = isCurrentDevice,
    )

    companion object {
        fun fromDomainModel(userId: Long, item: TrustedDevice): TrustedDeviceEntity = TrustedDeviceEntity(
            id = item.id,
            userId = userId,
            deviceName = item.deviceName,
            osVersion = item.osVersion,
            ipAddress = item.ipAddress,
            location = item.location,
            lastActive = item.lastActive,
            isCurrentDevice = item.isCurrentDevice,
        )
    }
}

@Entity(
    tableName = "login_audit_logs",
    indices = [Index(value = ["user_id"])],
)
data class LoginAuditLogEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "device_name")
    val deviceName: String,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long,

    @ColumnInfo(name = "location")
    val location: String,

    @ColumnInfo(name = "ip_address")
    val ipAddress: String,

    @ColumnInfo(name = "is_success")
    val isSuccess: Boolean,

    @ColumnInfo(name = "failure_reason")
    val failureReason: String?,
) {
    fun toDomainModel(): LoginAuditLog = LoginAuditLog(
        id = id,
        deviceName = deviceName,
        timestamp = timestamp,
        location = location,
        ipAddress = ipAddress,
        isSuccess = isSuccess,
        failureReason = failureReason,
    )

    companion object {
        fun fromDomainModel(userId: Long, item: LoginAuditLog): LoginAuditLogEntity = LoginAuditLogEntity(
            id = item.id,
            userId = userId,
            deviceName = item.deviceName,
            timestamp = item.timestamp,
            location = item.location,
            ipAddress = item.ipAddress,
            isSuccess = item.isSuccess,
            failureReason = item.failureReason,
        )
    }
}

@Entity(
    tableName = "limit_change_requests",
    indices = [Index(value = ["user_id"])],
)
data class LimitChangeRequestEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "username")
    val username: String,

    @ColumnInfo(name = "full_name")
    val fullName: String,

    @ColumnInfo(name = "requested_per_tx_limit")
    val requestedPerTxLimit: Long,

    @ColumnInfo(name = "requested_daily_transfer_limit")
    val requestedDailyTransferLimit: Long,

    @ColumnInfo(name = "requested_daily_bill_limit")
    val requestedDailyBillLimit: Long,

    @ColumnInfo(name = "status")
    val status: String, // PENDING, APPROVED, REJECTED

    @ColumnInfo(name = "reviewer_note")
    val reviewerNote: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    @ColumnInfo(name = "reviewed_at")
    val reviewedAt: Long? = null,
) {
    fun toDomainModel(): com.urbank.app.domain.model.LimitChangeRequest =
        com.urbank.app.domain.model.LimitChangeRequest(
            id = id,
            userId = userId,
            username = username,
            fullName = fullName,
            requestedPerTxLimit = requestedPerTxLimit,
            requestedDailyTransferLimit = requestedDailyTransferLimit,
            requestedDailyBillLimit = requestedDailyBillLimit,
            status = com.urbank.app.domain.model.LimitRequestStatus.fromString(status),
            reviewerNote = reviewerNote,
            createdAt = createdAt,
            reviewedAt = reviewedAt,
        )
}

@Entity(
    tableName = "counter_withdrawals",
    indices = [Index(value = ["user_id"])],
)
data class CounterWithdrawalEntity(
    @PrimaryKey
    @ColumnInfo(name = "ticket_code")
    val ticketCode: String,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "account_id")
    val accountId: Long,

    @ColumnInfo(name = "account_number")
    val accountNumber: String,

    @ColumnInfo(name = "customer_name")
    val customerName: String,

    @ColumnInfo(name = "branch_name")
    val branchName: String,

    @ColumnInfo(name = "amount")
    val amount: Long,

    @ColumnInfo(name = "status")
    val status: String, // PENDING, DISPENSED, REJECTED

    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    @ColumnInfo(name = "dispensed_at")
    val dispensedAt: Long? = null,
) {
    fun toDomainModel(): com.urbank.app.domain.model.CounterWithdrawalTicket =
        com.urbank.app.domain.model.CounterWithdrawalTicket(
            ticketCode = ticketCode,
            userId = userId,
            accountId = accountId,
            accountNumber = accountNumber,
            customerName = customerName,
            branchName = branchName,
            amount = amount,
            status = status,
            createdAt = createdAt,
            dispensedAt = dispensedAt,
        )
}

@Entity(
    tableName = "officer_support_requests",
    indices = [Index(value = ["user_id"])],
)
data class OfficerSupportRequestEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "username")
    val username: String,

    @ColumnInfo(name = "full_name")
    val fullName: String,

    @ColumnInfo(name = "request_type")
    val requestType: String,

    @ColumnInfo(name = "message")
    val message: String,

    @ColumnInfo(name = "status")
    val status: String,

    @ColumnInfo(name = "officer_reply")
    val officerReply: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    @ColumnInfo(name = "reviewed_at")
    val reviewedAt: Long? = null,
) {
    fun toDomainModel(): com.urbank.app.domain.model.OfficerSupportRequest =
        com.urbank.app.domain.model.OfficerSupportRequest(
            id = id,
            userId = userId,
            username = username,
            fullName = fullName,
            requestType = requestType,
            message = message,
            status = status,
            officerReply = officerReply,
            createdAt = createdAt,
            reviewedAt = reviewedAt,
        )
}
