package com.mebanking.app.data.repository

import com.mebanking.app.domain.model.BankNotification
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.model.LoginAuditLog
import com.mebanking.app.domain.model.NotificationType
import com.mebanking.app.domain.model.SecuritySettings
import com.mebanking.app.domain.model.TransactionLimits
import com.mebanking.app.domain.model.TrustedDevice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.UUID

class DefaultSecurityRepository(
    private val notificationRepository: NotificationRepository,
    private val securityDao: com.mebanking.app.data.local.dao.SecurityDao? = null,
    private val cardRepository: CardRepository? = null,
) : SecurityRepository {

    private val otpFailedAttemptsMap = MutableStateFlow<Map<Long, Int>>(emptyMap())
    private val otpLockedUsers = MutableStateFlow<Set<Long>>(emptySet())

    private val limitsMap = MutableStateFlow<Map<Long, TransactionLimits>>(
        mapOf(
            1L to TransactionLimits(
                userId = 1L,
                perTransactionLimit = 100_000_000L,
                dailyTransferLimit = 300_000_000L,
                dailyBillLimit = 50_000_000L,
                dailySpentToday = 15_250_000L,
            )
        )
    )

    private val settingsMap = MutableStateFlow<Map<Long, SecuritySettings>>(
        mapOf(
            1L to SecuritySettings(
                userId = 1L,
                biometricLoginEnabled = true,
                biometricTransactionEnabled = true,
                smartOtpEnabled = true,
                smartOtpPinLength = 6,
                accountAlias = "hoangnam.pro",
                isEmergencyLocked = false,
            )
        )
    )

    private val now = System.currentTimeMillis()

    private val devicesMap = MutableStateFlow<Map<Long, List<TrustedDevice>>>(
        mapOf(
            1L to listOf(
                TrustedDevice(
                    id = "dev-pixel",
                    deviceName = "Google Pixel 8 Pro",
                    osVersion = "Android 14 (YourBank v2.4)",
                    ipAddress = "14.161.42.108",
                    location = "TP. Hồ Chí Minh, VN",
                    lastActive = now,
                    isCurrentDevice = true,
                ),
                TrustedDevice(
                    id = "dev-iphone",
                    deviceName = "iPhone 15 Pro Max",
                    osVersion = "iOS 17.5.1",
                    ipAddress = "113.190.23.45",
                    location = "Hà Nội, VN",
                    lastActive = now - 86400000L * 2,
                    isCurrentDevice = false,
                ),
                TrustedDevice(
                    id = "dev-ipad",
                    deviceName = "iPad Air 5th Gen",
                    osVersion = "iPadOS 17.4",
                    ipAddress = "171.244.18.90",
                    location = "Đà Nẵng, VN",
                    lastActive = now - 86400000L * 7,
                    isCurrentDevice = false,
                ),
            )
        )
    )

    private val auditLogsMap = MutableStateFlow<Map<Long, List<LoginAuditLog>>>(
        mapOf(
            1L to listOf(
                LoginAuditLog(
                    id = "log-1",
                    deviceName = "Google Pixel 8 Pro",
                    timestamp = now - 3600000L * 2,
                    location = "TP. Hồ Chí Minh, VN",
                    ipAddress = "14.161.42.108",
                    isSuccess = true,
                ),
                LoginAuditLog(
                    id = "log-2",
                    deviceName = "Google Pixel 8 Pro",
                    timestamp = now - 86400000L,
                    location = "TP. Hồ Chí Minh, VN",
                    ipAddress = "14.161.42.108",
                    isSuccess = true,
                ),
                LoginAuditLog(
                    id = "log-3",
                    deviceName = "iPhone 15 Pro Max",
                    timestamp = now - 86400000L * 2,
                    location = "Hà Nội, VN",
                    ipAddress = "113.190.23.45",
                    isSuccess = true,
                ),
                LoginAuditLog(
                    id = "log-4",
                    deviceName = "Chrome trên Windows 11",
                    timestamp = now - 86400000L * 5,
                    location = "Singapore (Cảnh báo IP lạ)",
                    ipAddress = "128.199.200.12",
                    isSuccess = false,
                    failureReason = "Sai mã OTP xác thực lần 2",
                ),
            )
        )
    )

    override fun observeLimits(userId: Long): Flow<TransactionLimits> {
        if (securityDao != null) {
            return securityDao.observeProfile(userId).map { entity ->
                entity?.toTransactionLimits() ?: TransactionLimits(userId = userId)
            }
        }
        return limitsMap.map { it[userId] ?: TransactionLimits(userId = userId) }
    }

    override fun observeSettings(userId: Long): Flow<SecuritySettings> {
        if (securityDao != null) {
            return securityDao.observeProfile(userId).map { entity ->
                entity?.toSecuritySettings() ?: SecuritySettings(userId = userId)
            }
        }
        return settingsMap.map { it[userId] ?: SecuritySettings(userId = userId) }
    }

    override fun observeTrustedDevices(userId: Long): Flow<List<TrustedDevice>> {
        if (securityDao != null) {
            return securityDao.observeTrustedDevices(userId).map { list -> list.map { it.toDomainModel() } }
        }
        return devicesMap.map { it[userId] ?: emptyList() }
    }

    override fun observeAuditLogs(userId: Long): Flow<List<LoginAuditLog>> {
        if (securityDao != null) {
            return securityDao.observeLoginAuditLogs(userId).map { list -> list.map { it.toDomainModel() } }
        }
        return auditLogsMap.map { it[userId] ?: emptyList() }
    }

    override fun observePrivacyShield(userId: Long): Flow<Boolean> {
        if (securityDao != null) {
            return securityDao.observeProfile(userId).map { it?.privacyShieldEnabled ?: false }
        }
        return privacyShieldMap.map { it[userId] ?: false }
    }

    override fun observeMonthlyBudget(userId: Long): Flow<Long> {
        if (securityDao != null) {
            return securityDao.observeProfile(userId).map { it?.monthlyBudgetVnd ?: 20_000_000L }
        }
        return monthlyBudgetMap.map { it[userId] ?: 20_000_000L }
    }

    override suspend fun setPrivacyShield(userId: Long, enabled: Boolean): Result<Boolean> {
        privacyShieldMap.update { it + (userId to enabled) }
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            securityDao.upsertProfile(current.copy(privacyShieldEnabled = enabled))
        }
        return Result.success(enabled)
    }

    override suspend fun setMonthlyBudget(userId: Long, budgetVnd: Long): Result<Long> {
        val safe = budgetVnd.coerceAtLeast(1_000_000L)
        monthlyBudgetMap.update { it + (userId to safe) }
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            securityDao.upsertProfile(current.copy(monthlyBudgetVnd = safe))
        }
        return Result.success(safe)
    }

    override suspend fun recordDailySpend(userId: Long, amount: Long) {
        if (amount <= 0L) return
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            securityDao.upsertProfile(current.copy(dailySpentToday = current.dailySpentToday + amount))
            return
        }
        val current = limitsMap.value[userId] ?: TransactionLimits(userId = userId)
        limitsMap.update { it + (userId to current.copy(dailySpentToday = current.dailySpentToday + amount)) }
    }

    override suspend fun checkTransferAllowed(userId: Long, amount: Long): Result<Unit> {
        val entity = if (securityDao != null) getOrBuildProfileEntity(userId) else null
        val isLocked = entity?.isEmergencyLocked ?: (settingsMap.value[userId]?.isEmergencyLocked ?: false)
        if (isLocked) {
            return Result.failure(DomainError.InvalidData("Tài khoản đang trong trạng thái Khóa khẩn cấp. Vui lòng mở khóa trước khi giao dịch."))
        }
        val limits = entity?.toTransactionLimits() ?: (limitsMap.value[userId] ?: TransactionLimits(userId = userId))
        if (amount > limits.perTransactionLimit) {
            return Result.failure(
                DomainError.InvalidData("Số tiền vượt quá hạn mức mỗi giao dịch (${com.mebanking.app.domain.util.CurrencyFormatter.formatVnd(limits.perTransactionLimit)})"),
            )
        }
        if (limits.dailySpentToday + amount > limits.dailyTransferLimit) {
            return Result.failure(
                DomainError.InvalidData("Giao dịch vượt quá hạn mức chuyển tiền còn lại trong ngày"),
            )
        }
        return Result.success(Unit)
    }

    override suspend fun isSmartOtpLocked(userId: Long): Boolean =
        userId in otpLockedUsers.value

    override suspend fun unlockSmartOtp(userId: Long) {
        otpFailedAttemptsMap.update { it + (userId to 0) }
        otpLockedUsers.update { it - userId }
    }

    override suspend fun verifySmartOtpPin(userId: Long, pin: String): Boolean {
        if (userId in otpLockedUsers.value) return false
        val entity = if (securityDao != null) securityDao.getProfile(userId) else null
        val customHash = entity?.smartOtpPinHash ?: pinHashMap.value[userId]
        val valid = if (customHash != null) {
            sha256(pin) == customHash
        } else {
            pin == "123456"
        }
        if (valid) {
            otpFailedAttemptsMap.update { it + (userId to 0) }
            return true
        }
        val nextFails = (otpFailedAttemptsMap.value[userId] ?: 0) + 1
        otpFailedAttemptsMap.update { it + (userId to nextFails) }
        if (nextFails >= 5) {
            otpLockedUsers.update { it + userId }
            notificationRepository.addNotification(
                BankNotification(
                    userId = userId,
                    title = "Khóa tạm thời Smart OTP",
                    message = "Smart OTP đã bị khóa do nhập sai mã PIN 5 lần liên tiếp. Vui lòng xác thực khuôn mặt eKYC để mở khóa.",
                    type = NotificationType.SECURITY,
                )
            )
        }
        return false
    }

    override suspend fun updateLimits(
        userId: Long,
        perTx: Long,
        dailyTransfer: Long,
        dailyBill: Long,
    ): Result<TransactionLimits> {
        if (perTx <= 0 || dailyTransfer <= 0 || dailyBill <= 0) {
            return Result.failure(DomainError.InvalidData("Hạn mức phải lớn hơn 0"))
        }
        if (perTx > dailyTransfer) {
            return Result.failure(DomainError.InvalidData("Hạn mức từng lần không được vượt quá hạn mức ngày"))
        }

        val updated = if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            val saved = current.copy(
                perTransactionLimit = perTx,
                dailyTransferLimit = dailyTransfer,
                dailyBillLimit = dailyBill,
            )
            securityDao.upsertProfile(saved)
            saved.toTransactionLimits()
        } else {
            val current = limitsMap.value[userId] ?: TransactionLimits(userId = userId)
            val next = current.copy(
                perTransactionLimit = perTx,
                dailyTransferLimit = dailyTransfer,
                dailyBillLimit = dailyBill,
            )
            limitsMap.update { it + (userId to next) }
            next
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Cập nhật hạn mức giao dịch",
                message = "Hạn mức chuyển tiền mới: ${com.mebanking.app.domain.util.CurrencyFormatter.formatVnd(perTx)}/lần, ${com.mebanking.app.domain.util.CurrencyFormatter.formatVnd(dailyTransfer)}/ngày.",
                type = NotificationType.SECURITY,
            )
        )

        return Result.success(updated)
    }

    override suspend fun toggleBiometricLogin(userId: Long, enabled: Boolean): Result<Boolean> {
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            securityDao.upsertProfile(current.copy(biometricLoginEnabled = enabled))
        } else {
            val current = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
            settingsMap.update { it + (userId to current.copy(biometricLoginEnabled = enabled)) }
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = if (enabled) "Đã kích hoạt Sinh trắc học" else "Đã tắt Sinh trắc học",
                message = "Cài đặt đăng nhập sinh trắc học Face ID/Vân tay đã được cập nhật.",
                type = NotificationType.SECURITY,
            )
        )

        return Result.success(enabled)
    }

    override suspend fun toggleBiometricTransaction(userId: Long, enabled: Boolean): Result<Boolean> {
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            securityDao.upsertProfile(current.copy(biometricTransactionEnabled = enabled))
        } else {
            val current = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
            settingsMap.update { it + (userId to current.copy(biometricTransactionEnabled = enabled)) }
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Quy chuẩn QĐ 2345/QĐ-NHNN 🛡️",
                message = if (enabled) {
                    "Đã kích hoạt xác thực sinh trắc học khuôn mặt cho mọi giao dịch trên 10 triệu đồng."
                } else {
                    "Đã tạm tắt xác thực sinh trắc học khuôn mặt cho giao dịch giá trị cao."
                },
                type = NotificationType.SECURITY,
            )
        )

        return Result.success(enabled)
    }

    override suspend fun setAccountAlias(userId: Long, alias: String): Result<String> {
        val cleaned = alias.trim().lowercase()
        if (cleaned.length < 3 || cleaned.length > 20) {
            return Result.failure(DomainError.InvalidData("Biệt danh tài khoản phải từ 3 đến 20 ký tự"))
        }
        if (!cleaned.matches(Regex("^[a-z0-9_.]+$"))) {
            return Result.failure(DomainError.InvalidData("Biệt danh chỉ gồm chữ thường, số, dấu chấm và gạch dưới"))
        }

        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            securityDao.upsertProfile(current.copy(accountAlias = cleaned))
        } else {
            val current = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
            settingsMap.update { it + (userId to current.copy(accountAlias = cleaned)) }
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Biệt danh tài khoản mới ✨",
                message = "Tài khoản của bạn đã được gắn biệt danh @$cleaned. Bạn có thể nhận tiền qua biệt danh này.",
                type = NotificationType.SECURITY,
            )
        )

        return Result.success(cleaned)
    }

    override suspend fun removeTrustedDevice(userId: Long, deviceId: String): Result<Unit> {
        val currentList = if (securityDao != null) {
            securityDao.getTrustedDevices(userId).map { it.toDomainModel() }
        } else {
            devicesMap.value[userId] ?: emptyList()
        }
        val deviceToRemove = currentList.firstOrNull { it.id == deviceId }
            ?: return Result.failure(DomainError.InvalidData("Thiết bị không tồn tại"))

        if (deviceToRemove.isCurrentDevice) {
            return Result.failure(DomainError.InvalidData("Không thể hủy liên kết thiết bị bạn đang sử dụng"))
        }

        if (securityDao != null) {
            securityDao.deleteTrustedDevice(userId, deviceId)
        } else {
            devicesMap.update { map ->
                map + (userId to currentList.filter { it.id != deviceId })
            }
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Đăng xuất thiết bị từ xa",
                message = "Đã thu hồi quyền truy cập của thiết bị ${deviceToRemove.deviceName}.",
                type = NotificationType.SECURITY,
            )
        )

        return Result.success(Unit)
    }

    override suspend fun changeSmartOtpPin(userId: Long, oldPin: String, newPin: String): Result<Unit> {
        if (!verifySmartOtpPin(userId, oldPin)) {
            return Result.failure(DomainError.InvalidData("Mã PIN Smart OTP hiện tại không chính xác"))
        }
        if (newPin.length != 6 || !newPin.all { it.isDigit() }) {
            return Result.failure(DomainError.InvalidData("Mã PIN mới phải gồm đúng 6 chữ số"))
        }
        if (newPin == oldPin) {
            return Result.failure(DomainError.InvalidData("Mã PIN mới không được trùng với mã PIN cũ"))
        }

        val hashedNew = sha256(newPin)
        pinHashMap.update { it + (userId to hashedNew) }
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            securityDao.upsertProfile(current.copy(smartOtpPinHash = hashedNew))
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Đổi mã PIN Smart OTP thành công",
                message = "Mã PIN xác thực giao dịch Smart OTP của bạn đã được cập nhật thành công.",
                type = NotificationType.SECURITY,
            )
        )

        return Result.success(Unit)
    }

    private val previousLimitsMap = MutableStateFlow<Map<Long, TransactionLimits>>(emptyMap())
    private val privacyShieldMap = MutableStateFlow<Map<Long, Boolean>>(emptyMap())
    private val monthlyBudgetMap = MutableStateFlow<Map<Long, Long>>(emptyMap())
    private val pinHashMap = MutableStateFlow<Map<Long, String>>(emptyMap())

    override suspend fun triggerEmergencyLock(userId: Long): Result<Unit> {
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            securityDao.upsertProfile(current.copy(isEmergencyLocked = true))
        } else {
            val current = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
            settingsMap.update { it + (userId to current.copy(isEmergencyLocked = true)) }
        }
        cardRepository?.lockAllCardsForUser(userId)

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "KHÓA KHẨN CẤP TÀI KHOẢN VÀ THẺ",
                message = "Bạn vừa kích hoạt tính năng khóa khẩn cấp. Mọi giao dịch chuyển tiền và thanh toán thẻ tạm thời bị vô hiệu hóa để bảo vệ an toàn tài sản.",
                type = NotificationType.SECURITY,
            )
        )

        return Result.success(Unit)
    }

    override suspend fun unlockEmergency(userId: Long): Result<Unit> {
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            securityDao.upsertProfile(current.copy(isEmergencyLocked = false))
        } else {
            val current = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
            settingsMap.update { it + (userId to current.copy(isEmergencyLocked = false)) }
        }
        cardRepository?.unlockAllCardsForUser(userId)

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Mở khóa an toàn tài khoản",
                message = "Tài khoản của bạn đã được mở khóa bình thường sau khi xác thực danh tính.",
                type = NotificationType.SECURITY,
            )
        )

        return Result.success(Unit)
    }

    override suspend fun activatePanicFreeze(userId: Long): Result<Unit> {
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            securityDao.upsertProfile(
                if (!current.isEmergencyLocked) {
                    current.copy(
                        prevPerTransactionLimit = current.perTransactionLimit,
                        prevDailyTransferLimit = current.dailyTransferLimit,
                        prevDailyBillLimit = current.dailyBillLimit,
                        perTransactionLimit = 0L,
                        dailyTransferLimit = 0L,
                        dailyBillLimit = 0L,
                        isEmergencyLocked = true,
                    )
                } else {
                    current.copy(
                        perTransactionLimit = 0L,
                        dailyTransferLimit = 0L,
                        dailyBillLimit = 0L,
                        isEmergencyLocked = true,
                    )
                },
            )
        } else {
            val currentSettings = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
            val currentLimits = limitsMap.value[userId] ?: TransactionLimits(userId = userId)
            if (!currentSettings.isEmergencyLocked) {
                previousLimitsMap.update { it + (userId to currentLimits) }
            }
            limitsMap.update {
                it + (
                    userId to currentLimits.copy(
                        perTransactionLimit = 0L,
                        dailyTransferLimit = 0L,
                        dailyBillLimit = 0L,
                    )
                )
            }
            settingsMap.update { it + (userId to currentSettings.copy(isEmergencyLocked = true)) }
        }
        cardRepository?.lockAllCardsForUser(userId)

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "KHÓA KHẨN CẤP (PANIC FREEZE)",
                message = "Đã đóng băng toàn bộ thẻ ATM/Visa và hạ hạn mức giao dịch về 0 ₫ theo yêu cầu bảo mật 1-chạm.",
                type = NotificationType.SECURITY,
            )
        )
        return Result.success(Unit)
    }

    override suspend fun deactivatePanicFreeze(userId: Long, pin: String): Result<Boolean> {
        if (!verifySmartOtpPin(userId, pin)) {
            return Result.failure(DomainError.InvalidData("Mã PIN Smart OTP không chính xác"))
        }
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            val fallback = limitsMap.value[userId] ?: TransactionLimits(userId = userId)
            securityDao.upsertProfile(
                current.copy(
                    perTransactionLimit = current.prevPerTransactionLimit ?: fallback.perTransactionLimit,
                    dailyTransferLimit = current.prevDailyTransferLimit ?: fallback.dailyTransferLimit,
                    dailyBillLimit = current.prevDailyBillLimit ?: fallback.dailyBillLimit,
                    isEmergencyLocked = false,
                ),
            )
        } else {
            val currentSettings = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
            val restoredLimits = previousLimitsMap.value[userId] ?: TransactionLimits(userId = userId)
            limitsMap.update { it + (userId to restoredLimits) }
            settingsMap.update { it + (userId to currentSettings.copy(isEmergencyLocked = false)) }
        }
        cardRepository?.unlockAllCardsForUser(userId)

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Đã gỡ Khóa Khẩn Cấp",
                message = "Tài khoản, thẻ và hạn mức giao dịch đã được khôi phục an toàn bằng mã PIN Smart OTP.",
                type = NotificationType.SECURITY,
            )
        )
        return Result.success(true)
    }

    override suspend fun seedDefaultsIfEmpty(userId: Long) {
        if (securityDao != null) {
            if (securityDao.getProfile(userId) == null) {
                securityDao.insertProfileIfAbsent(buildDefaultProfileEntity(userId))
            }
            if (securityDao.countTrustedDevices(userId) == 0) {
                securityDao.insertTrustedDevicesIfAbsent(
                    (devicesMap.value[userId] ?: emptyList()).map {
                        com.mebanking.app.data.local.entity.TrustedDeviceEntity.fromDomainModel(userId, it)
                    },
                )
            }
            if (securityDao.countLoginAuditLogs(userId) == 0) {
                securityDao.insertLoginAuditLogsIfAbsent(
                    (auditLogsMap.value[userId] ?: emptyList()).map {
                        com.mebanking.app.data.local.entity.LoginAuditLogEntity.fromDomainModel(userId, it)
                    },
                )
            }
        }
    }

    private suspend fun getOrBuildProfileEntity(userId: Long): com.mebanking.app.data.local.entity.SecurityProfileEntity {
        return securityDao?.getProfile(userId) ?: buildDefaultProfileEntity(userId)
    }

    private fun buildDefaultProfileEntity(userId: Long): com.mebanking.app.data.local.entity.SecurityProfileEntity {
        val limits = limitsMap.value[userId] ?: TransactionLimits(userId = userId)
        val settings = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
        return com.mebanking.app.data.local.entity.SecurityProfileEntity(
            userId = userId,
            perTransactionLimit = limits.perTransactionLimit,
            dailyTransferLimit = limits.dailyTransferLimit,
            dailyBillLimit = limits.dailyBillLimit,
            dailySpentToday = limits.dailySpentToday,
            prevPerTransactionLimit = null,
            prevDailyTransferLimit = null,
            prevDailyBillLimit = null,
            biometricLoginEnabled = settings.biometricLoginEnabled,
            biometricTransactionEnabled = settings.biometricTransactionEnabled,
            smartOtpEnabled = settings.smartOtpEnabled,
            smartOtpPinLength = settings.smartOtpPinLength,
            smartOtpPinHash = pinHashMap.value[userId],
            accountAlias = settings.accountAlias,
            isEmergencyLocked = settings.isEmergencyLocked,
            privacyShieldEnabled = privacyShieldMap.value[userId] ?: false,
            monthlyBudgetVnd = monthlyBudgetMap.value[userId] ?: 20_000_000L,
        )
    }

    private fun sha256(input: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
