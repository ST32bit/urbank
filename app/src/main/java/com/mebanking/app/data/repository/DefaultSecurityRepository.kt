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
) : SecurityRepository {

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
                    osVersion = "Android 14 (MEbanking v2.4)",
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

    override fun observeLimits(userId: Long): Flow<TransactionLimits> =
        limitsMap.map { it[userId] ?: TransactionLimits(userId = userId) }

    override fun observeSettings(userId: Long): Flow<SecuritySettings> =
        settingsMap.map { it[userId] ?: SecuritySettings(userId = userId) }

    override fun observeTrustedDevices(userId: Long): Flow<List<TrustedDevice>> =
        devicesMap.map { it[userId] ?: emptyList() }

    override fun observeAuditLogs(userId: Long): Flow<List<LoginAuditLog>> =
        auditLogsMap.map { it[userId] ?: emptyList() }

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

        val current = limitsMap.value[userId] ?: TransactionLimits(userId = userId)
        val updated = current.copy(
            perTransactionLimit = perTx,
            dailyTransferLimit = dailyTransfer,
            dailyBillLimit = dailyBill,
        )

        limitsMap.update { it + (userId to updated) }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Cập nhật hạn mức giao dịch 🛡️",
                message = "Hạn mức chuyển tiền mới: %,dđ/lần, %,dđ/ngày.".format(perTx, dailyTransfer),
                type = NotificationType.SECURITY,
            )
        )

        return Result.success(updated)
    }

    override suspend fun toggleBiometricLogin(userId: Long, enabled: Boolean): Result<Boolean> {
        val current = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
        val updated = current.copy(biometricLoginEnabled = enabled)
        settingsMap.update { it + (userId to updated) }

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
        val current = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
        val updated = current.copy(biometricTransactionEnabled = enabled)
        settingsMap.update { it + (userId to updated) }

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

        val current = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
        val updated = current.copy(accountAlias = cleaned)
        settingsMap.update { it + (userId to updated) }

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
        val currentList = devicesMap.value[userId] ?: emptyList()
        val deviceToRemove = currentList.firstOrNull { it.id == deviceId }
            ?: return Result.failure(DomainError.InvalidData("Thiết bị không tồn tại"))

        if (deviceToRemove.isCurrentDevice) {
            return Result.failure(DomainError.InvalidData("Không thể hủy liên kết thiết bị bạn đang sử dụng"))
        }

        devicesMap.update { map ->
            map + (userId to currentList.filter { it.id != deviceId })
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Đăng xuất thiết bị từ xa 📱",
                message = "Đã thu hồi quyền truy cập của thiết bị ${deviceToRemove.deviceName}.",
                type = NotificationType.SECURITY,
            )
        )

        return Result.success(Unit)
    }

    override suspend fun changeSmartOtpPin(userId: Long, oldPin: String, newPin: String): Result<Unit> {
        if (oldPin != "123456" && oldPin != "000000") {
            return Result.failure(DomainError.InvalidData("Mã PIN Smart OTP hiện tại không chính xác"))
        }
        if (newPin.length != 6 || !newPin.all { it.isDigit() }) {
            return Result.failure(DomainError.InvalidData("Mã PIN mới phải gồm đúng 6 chữ số"))
        }
        if (newPin == oldPin) {
            return Result.failure(DomainError.InvalidData("Mã PIN mới không được trùng với mã PIN cũ"))
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Đổi mã PIN Smart OTP thành công 🔐",
                message = "Mã PIN xác thực giao dịch Smart OTP của bạn đã được cập nhật thành công.",
                type = NotificationType.SECURITY,
            )
        )

        return Result.success(Unit)
    }

    private val previousLimitsMap = MutableStateFlow<Map<Long, TransactionLimits>>(emptyMap())

    override suspend fun triggerEmergencyLock(userId: Long): Result<Unit> {
        val current = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
        val updated = current.copy(isEmergencyLocked = true)
        settingsMap.update { it + (userId to updated) }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "⚠️ KHÓA KHẨN CẤP TÀI KHOẢN VÀ THẺ",
                message = "Bạn vừa kích hoạt tính năng khóa khẩn cấp. Mọi giao dịch chuyển tiền và thanh toán thẻ tạm thời bị vô hiệu hóa để bảo vệ an toàn tài sản.",
                type = NotificationType.SECURITY,
            )
        )

        return Result.success(Unit)
    }

    override suspend fun unlockEmergency(userId: Long): Result<Unit> {
        val current = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
        val updated = current.copy(isEmergencyLocked = false)
        settingsMap.update { it + (userId to updated) }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Mở khóa an toàn tài khoản ✅",
                message = "Tài khoản của bạn đã được mở khóa bình thường sau khi xác thực danh tính.",
                type = NotificationType.SECURITY,
            )
        )

        return Result.success(Unit)
    }

    override suspend fun activatePanicFreeze(userId: Long): Result<Unit> {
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

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "🚨 KHÓA KHẨN CẤP (PANIC FREEZE)",
                message = "Đã đóng băng toàn bộ thẻ ATM/Visa và hạ hạn mức giao dịch về 0đ theo yêu cầu bảo mật 1-chạm.",
                type = NotificationType.SECURITY,
            )
        )
        return Result.success(Unit)
    }

    override suspend fun deactivatePanicFreeze(userId: Long, pin: String): Result<Boolean> {
        if (pin != "123456" && pin != "000000") {
            return Result.failure(DomainError.InvalidData("Mã PIN Smart OTP không chính xác"))
        }
        val currentSettings = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
        val restoredLimits = previousLimitsMap.value[userId] ?: TransactionLimits(userId = userId)
        limitsMap.update { it + (userId to restoredLimits) }
        settingsMap.update { it + (userId to currentSettings.copy(isEmergencyLocked = false)) }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "🔓 Đã gỡ Khóa Khẩn Cấp",
                message = "Tài khoản, thẻ và hạn mức giao dịch đã được khôi phục an toàn bằng mã PIN Smart OTP.",
                type = NotificationType.SECURITY,
            )
        )
        return Result.success(true)
    }
}
