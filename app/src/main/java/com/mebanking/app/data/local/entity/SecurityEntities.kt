package com.mebanking.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mebanking.app.domain.model.LoginAuditLog
import com.mebanking.app.domain.model.SecuritySettings
import com.mebanking.app.domain.model.TransactionLimits
import com.mebanking.app.domain.model.TrustedDevice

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
