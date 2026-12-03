package com.urbank.app.data.repository

import com.urbank.app.data.local.security.PasswordHasher
import com.urbank.app.domain.model.BankNotification
import com.urbank.app.domain.model.CounterWithdrawalTicket
import com.urbank.app.domain.model.DomainError
import com.urbank.app.domain.model.LimitChangeRequest
import com.urbank.app.domain.model.LimitRequestStatus
import com.urbank.app.domain.model.LoginAuditLog
import com.urbank.app.domain.model.NotificationType
import com.urbank.app.domain.model.OfficerSupportRequest
import com.urbank.app.domain.model.SecuritySettings
import com.urbank.app.domain.model.TransactionLimits
import com.urbank.app.domain.model.TrustedDevice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.UUID

class DefaultSecurityRepository(
    private val notificationRepository: NotificationRepository,
    private val securityDao: com.urbank.app.data.local.dao.SecurityDao? = null,
    private val cardRepository: CardRepository? = null,
    private val cloudSyncService: com.urbank.app.data.remote.FirebaseCloudSyncService? = null,
    private val faceRecognitionService: com.urbank.app.domain.service.FaceRecognitionService? = null,
    private val userDao: com.urbank.app.data.local.dao.UserDao? = null,
    private val transactionDao: com.urbank.app.data.local.dao.TransactionDao? = null,
    private val accountDao: com.urbank.app.data.local.dao.AccountDao? = null,
    private val clockMs: () -> Long = { System.currentTimeMillis() },
) : SecurityRepository {

    companion object {
        const val LIMIT_REQUEST_COOLDOWN_MILLIS: Long = 24L * 60 * 60 * 1000L
        const val LOCK_COOLDOWN_MILLIS: Long = 48L * 60 * 60 * 1000L
        const val HOTLINE_SUPPORT = "1900 8888 (miễn phí)"
    }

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

    private val devicesMap = MutableStateFlow<Map<Long, List<TrustedDevice>>>(emptyMap())

    private val auditLogsMap = MutableStateFlow<Map<Long, List<LoginAuditLog>>>(emptyMap())

    private val limitRequestsMap = MutableStateFlow<List<LimitChangeRequest>>(emptyList())
    private val counterWithdrawalsMap = MutableStateFlow<List<CounterWithdrawalTicket>>(emptyList())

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
            val updated = current.copy(privacyShieldEnabled = enabled)
            securityDao.upsertProfile(updated)
            cloudSyncService?.pushSecurityProfileAsync(updated)
        }
        return Result.success(enabled)
    }

    override suspend fun setMonthlyBudget(userId: Long, budgetVnd: Long): Result<Long> {
        val safe = budgetVnd.coerceAtLeast(1_000_000L)
        monthlyBudgetMap.update { it + (userId to safe) }
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            val updated = current.copy(monthlyBudgetVnd = safe)
            securityDao.upsertProfile(updated)
            cloudSyncService?.pushSecurityProfileAsync(updated)
        }
        return Result.success(safe)
    }

    override suspend fun recordDailySpend(userId: Long, amount: Long) {
        if (amount <= 0L) return
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            val updated = current.copy(dailySpentToday = current.dailySpentToday + amount)
            securityDao.upsertProfile(updated)
            cloudSyncService?.pushSecurityProfileAsync(updated)
            checkMonthlyBudgetOverrunAndNotify(userId, updated.monthlyBudgetVnd)
            return
        }
        val current = limitsMap.value[userId] ?: TransactionLimits(userId = userId)
        limitsMap.update { it + (userId to current.copy(dailySpentToday = current.dailySpentToday + amount)) }
    }

    private suspend fun checkMonthlyBudgetOverrunAndNotify(userId: Long, budgetVnd: Long) {
        val txDao = transactionDao ?: return
        val accDao = accountDao ?: return
        if (budgetVnd <= 0L) return
        val cal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.DAY_OF_MONTH, 1)
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val monthStart = cal.timeInMillis
        val ownedIds = runCatching { accDao.getAccountsByUserIdSync(userId).map { it.id }.toSet() }
            .getOrDefault(emptySet())
        val txs = runCatching { txDao.getTransactionsForUserSync(userId, 500) }
            .getOrDefault(emptyList())
        val monthlyExpense = txs.filter { tx ->
            if (tx.timestamp < monthStart) return@filter false
            val isUserSource = tx.fromAccountId != null && tx.fromAccountId in ownedIds
            val isUserDestination = tx.toAccountId != null && tx.toAccountId in ownedIds
            tx.type == com.urbank.app.domain.model.TransactionType.WITHDRAWAL ||
                tx.type == com.urbank.app.domain.model.TransactionType.BILL_PAYMENT ||
                (isUserSource && !isUserDestination)
        }.sumOf { it.amount }
        if (monthlyExpense > budgetVnd) {
            val over = monthlyExpense - budgetVnd
            notificationRepository.addNotification(
                BankNotification(
                    userId = userId,
                    title = "⚠️ Cảnh báo vượt hạn mức ngân sách tháng",
                    message = "Tổng chi tiêu tháng (${com.urbank.app.domain.util.CurrencyFormatter.formatVnd(monthlyExpense)}) đã vượt ${com.urbank.app.domain.util.CurrencyFormatter.formatVnd(over)} so với ngân sách ${com.urbank.app.domain.util.CurrencyFormatter.formatVnd(budgetVnd)}.",
                    type = NotificationType.SECURITY,
                ),
            )
        }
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
                DomainError.InvalidData("Số tiền vượt quá hạn mức mỗi giao dịch (${com.urbank.app.domain.util.CurrencyFormatter.formatVnd(limits.perTransactionLimit)})"),
            )
        }
        if (limits.dailySpentToday + amount > limits.dailyTransferLimit) {
            return Result.failure(
                DomainError.InvalidData("Giao dịch vượt quá hạn mức chuyển tiền còn lại trong ngày"),
            )
        }
        return Result.success(Unit)
    }

    private val pinFailedAttemptsMap = java.util.concurrent.ConcurrentHashMap<Long, Int>()
    private val pinLockedUntilMap = java.util.concurrent.ConcurrentHashMap<Long, Long>()

    override suspend fun verifySmartOtpPin(userId: Long, pin: String): Boolean {
        val nowTs = System.currentTimeMillis()
        val lockedUntil = pinLockedUntilMap[userId] ?: 0L
        if (nowTs < lockedUntil) {
            return false
        }
        val entity = if (securityDao != null) securityDao.getProfile(userId) else null
        val customHash = entity?.smartOtpPinHash ?: pinHashMap.value[userId]
        val matched = if (customHash != null) {
            if (customHash.startsWith("${PasswordHasher.CURRENT_VERSION}:") || customHash.count { it == ':' } >= 2) {
                PasswordHasher.verifyPassword(pin, customHash)
            } else {
                java.security.MessageDigest.isEqual(
                    sha256(pin).toByteArray(Charsets.UTF_8),
                    customHash.toByteArray(Charsets.UTF_8),
                )
            }
        } else {
            pin == "123456"
        }
        if (matched) {
            pinFailedAttemptsMap.remove(userId)
            pinLockedUntilMap.remove(userId)
            return true
        }
        val nextAttempts = (pinFailedAttemptsMap[userId] ?: 0) + 1
        if (nextAttempts >= 5) {
            pinLockedUntilMap[userId] = nowTs + 5 * 60 * 1000L
            pinFailedAttemptsMap.remove(userId)
            notificationRepository.addNotification(
                BankNotification(
                    userId = userId,
                    title = "Cảnh báo khóa mã PIN Smart OTP",
                    message = "Nhập sai mã PIN Smart OTP 5 lần liên tiếp. Xác thực PIN tạm khóa 5 phút để bảo vệ tài khoản.",
                    type = NotificationType.SECURITY,
                ),
            )
        } else {
            pinFailedAttemptsMap[userId] = nextAttempts
        }
        return false
    }

    override suspend fun getPinLockoutMessage(userId: Long): String? {
        val nowTs = System.currentTimeMillis()
        val lockedUntil = pinLockedUntilMap[userId] ?: 0L
        if (nowTs < lockedUntil) {
            val remMin = (((lockedUntil - nowTs) / 60_000L) + 1L).coerceAtLeast(1L)
            return "Nhập sai mã PIN 5 lần! Xác thực PIN tạm khóa $remMin phút."
        }
        return null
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
            cloudSyncService?.pushSecurityProfileAsync(saved)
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
                message = "Hạn mức chuyển tiền mới: ${com.urbank.app.domain.util.CurrencyFormatter.formatVnd(perTx)}/lần, ${com.urbank.app.domain.util.CurrencyFormatter.formatVnd(dailyTransfer)}/ngày.",
                type = NotificationType.SECURITY,
            )
        )

        return Result.success(updated)
    }

    override suspend fun toggleBiometricLogin(userId: Long, enabled: Boolean): Result<Boolean> {
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            val saved = current.copy(
                biometricLoginEnabled = enabled,
                biometricTransactionEnabled = enabled,
            )
            securityDao.upsertProfile(saved)
            cloudSyncService?.pushSecurityProfileAsync(saved)
        } else {
            val current = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
            settingsMap.update {
                it + (userId to current.copy(biometricLoginEnabled = enabled, biometricTransactionEnabled = enabled))
            }
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = if (enabled) "Đã bật sinh trắc học thiết bị" else "Đã tắt sinh trắc học thiết bị",
                message = if (enabled) {
                    "Đã bật đăng nhập bằng vân tay / Face ID trên thiết bị."
                } else {
                    "Đã tắt đăng nhập bằng vân tay / Face ID thiết bị. Quét gương mặt giao dịch trên 10.000.000 đ vẫn bắt buộc."
                },
                type = NotificationType.SECURITY,
            )
        )

        return Result.success(enabled)
    }

    override suspend fun toggleBiometricTransaction(userId: Long, enabled: Boolean): Result<Boolean> {
        if (!enabled) {
            return disableAllBiometricsAndDeleteData(userId).map { false }
        }
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            val saved = current.copy(biometricTransactionEnabled = true)
            securityDao.upsertProfile(saved)
            cloudSyncService?.pushSecurityProfileAsync(saved)
        } else {
            val current = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
            settingsMap.update { it + (userId to current.copy(biometricTransactionEnabled = true)) }
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Xác thực sinh trắc học theo quy định nhà nước",
                message = "Đã kích hoạt xác thực khuôn mặt cho mọi giao dịch trên 10.000.000 đ.",
                type = NotificationType.SECURITY,
            )
        )

        return Result.success(true)
    }

    override suspend fun disableAllBiometricsAndDeleteData(userId: Long): Result<Unit> {
        faceRecognitionService?.deleteFaceTemplate(userId)
        userDao?.getById(userId)?.let { u ->
            val cleared = u.copy(faceImagePath = null)
            userDao.update(cleared)
            cloudSyncService?.pushUserAsync(cleared.toDomainModel())
        }
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            val saved = current.copy(
                biometricLoginEnabled = false,
                biometricTransactionEnabled = false,
            )
            securityDao.upsertProfile(saved)
            cloudSyncService?.pushSecurityProfileAsync(saved)
        } else {
            val current = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
            settingsMap.update {
                it + (userId to current.copy(biometricLoginEnabled = false, biometricTransactionEnabled = false))
            }
        }
        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Đã tắt đăng nhập bằng Vân tay / Khuôn mặt",
                message = "Dữ liệu sinh trắc học đăng nhập đã được xóa. Giao dịch trên 10.000.000 đ vẫn bắt buộc xác thực khuôn mặt theo quy định của nhà nước.",
                type = NotificationType.SECURITY,
            )
        )
        return Result.success(Unit)
    }

    override suspend fun recordCurrentLoginSession(
        userId: Long,
        locationLabel: String?,
        isSuccess: Boolean,
        failureReason: String?,
    ) {
        val safeLocation = locationLabel?.trim()?.takeIf { it.isNotBlank() } ?: "Thiết bị hiện tại"
        val nowTs = System.currentTimeMillis()
        val deviceId = "session_device_$userId"
        if (securityDao != null) {
            if (isSuccess) {
                securityDao.markOtherDevicesInactive(userId, deviceId)
                val deviceEntity = com.urbank.app.data.local.entity.TrustedDeviceEntity(
                    id = deviceId,
                    userId = userId,
                    deviceName = safeLocation,
                    osVersion = "",
                    ipAddress = "",
                    location = safeLocation,
                    lastActive = nowTs,
                    isCurrentDevice = true,
                )
                securityDao.upsertTrustedDevice(deviceEntity)
                cloudSyncService?.pushTrustedDeviceAsync(deviceEntity)
            }
            val auditEntity = com.urbank.app.data.local.entity.LoginAuditLogEntity(
                id = "log-${UUID.randomUUID()}",
                userId = userId,
                deviceName = safeLocation,
                timestamp = nowTs,
                location = safeLocation,
                ipAddress = "",
                isSuccess = isSuccess,
                failureReason = failureReason,
            )
            securityDao.insertLoginAuditLog(auditEntity)
            cloudSyncService?.pushLoginAuditLogAsync(auditEntity)
        } else {
            if (isSuccess) {
                val device = TrustedDevice(
                    id = deviceId,
                    deviceName = safeLocation,
                    osVersion = "",
                    ipAddress = "",
                    location = safeLocation,
                    lastActive = nowTs,
                    isCurrentDevice = true,
                )
                devicesMap.update { map ->
                    val others = (map[userId] ?: emptyList())
                        .filter { it.id != deviceId }
                        .map { it.copy(isCurrentDevice = false) }
                    map + (userId to (listOf(device) + others))
                }
            }
            val audit = LoginAuditLog(
                id = "log-${UUID.randomUUID()}",
                deviceName = safeLocation,
                timestamp = nowTs,
                location = safeLocation,
                ipAddress = "",
                isSuccess = isSuccess,
                failureReason = failureReason,
            )
            auditLogsMap.update { map ->
                val list = listOf(audit) + (map[userId] ?: emptyList())
                map + (userId to list)
            }
        }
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
            cloudSyncService?.deleteTrustedDeviceAsync(userId, deviceId)
        } else {
            devicesMap.update { map ->
                map + (userId to currentList.filter { it.id != deviceId })
            }
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Đăng xuất thiết bị từ xa",
                message = "Đã thu hồi quyền truy cập tại ${deviceToRemove.location.ifBlank { "Thiết bị hiện tại" }}.",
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

        val hashedNew = PasswordHasher.hashPasswordV1(newPin)
        pinHashMap.update { it + (userId to hashedNew) }
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            val saved = current.copy(smartOtpPinHash = hashedNew)
            securityDao.upsertProfile(saved)
            cloudSyncService?.pushSecurityProfileAsync(saved)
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

    override fun observeLimitRequests(userId: Long): Flow<List<LimitChangeRequest>> {
        if (securityDao != null) {
            return securityDao.observeLimitRequestsByUser(userId).map { list -> list.map { it.toDomainModel() } }
        }
        return limitRequestsMap.map { list -> list.filter { it.userId == userId } }
    }

    override fun observeAllLimitRequests(): Flow<List<LimitChangeRequest>> {
        if (securityDao != null) {
            return securityDao.observeAllLimitRequests().map { list -> list.map { it.toDomainModel() } }
        }
        return limitRequestsMap
    }

    override suspend fun submitLimitChangeRequest(
        userId: Long,
        username: String,
        fullName: String,
        perTx: Long,
        dailyTransfer: Long,
        dailyBill: Long,
    ): Result<LimitChangeRequest> {
        val nowTs = System.currentTimeMillis()
        if (perTx <= 0 || dailyTransfer <= 0 || dailyBill <= 0 || perTx > dailyTransfer) {
            val errMsg = if (perTx > dailyTransfer) {
                "Yêu cầu đổi hạn mức không thành công: Hạn mức từng lần không được lớn hơn hạn mức ngày."
            } else {
                "Yêu cầu đổi hạn mức không thành công: Giá trị hạn mức phải lớn hơn 0."
            }
            notificationRepository.addNotification(
                BankNotification(
                    userId = userId,
                    title = "Yêu cầu đổi hạn mức bị từ chối",
                    message = errMsg,
                    type = NotificationType.SECURITY,
                ),
            )
            return Result.failure(DomainError.InvalidData(errMsg))
        }

        val pendingReq = if (securityDao != null) {
            securityDao.getPendingLimitRequest(userId)?.toDomainModel()
        } else {
            limitRequestsMap.value.firstOrNull { it.userId == userId && it.status == LimitRequestStatus.PENDING }
        }
        if (pendingReq != null) {
            val msg = "Bạn đã có yêu cầu đổi hạn mức đang chờ Officer duyệt. Vui lòng chờ Officer phê duyệt trước khi gửi yêu cầu tiếp."
            notificationRepository.addNotification(
                BankNotification(
                    userId = userId,
                    title = "Yêu cầu đổi hạn mức chưa được gửi",
                    message = msg,
                    type = NotificationType.SECURITY,
                ),
            )
            return Result.failure(DomainError.InvalidData(msg))
        }

        val latestReq = if (securityDao != null) {
            securityDao.getLatestLimitRequest(userId)?.toDomainModel()
        } else {
            limitRequestsMap.value.filter { it.userId == userId }.maxByOrNull { it.createdAt }
        }
        if (latestReq != null && (nowTs - latestReq.createdAt) < LIMIT_REQUEST_COOLDOWN_MILLIS) {
            val remMillis = LIMIT_REQUEST_COOLDOWN_MILLIS - (nowTs - latestReq.createdAt)
            val remHours = remMillis / 3_600_000L
            val remMins = (remMillis % 3_600_000L) / 60_000L
            val msg = "Mỗi 24 giờ chỉ được gửi tối đa 1 yêu cầu đổi hạn mức (vui lòng chờ còn $remHours giờ $remMins phút)."
            notificationRepository.addNotification(
                BankNotification(
                    userId = userId,
                    title = "Chưa thể gửi lại yêu cầu đổi hạn mức",
                    message = msg,
                    type = NotificationType.SECURITY,
                ),
            )
            return Result.failure(DomainError.InvalidData(msg))
        }

        val reqId = "LMT-${UUID.randomUUID().toString().take(8).uppercase()}"
        val entity = com.urbank.app.data.local.entity.LimitChangeRequestEntity(
            id = reqId,
            userId = userId,
            username = username,
            fullName = fullName,
            requestedPerTxLimit = perTx,
            requestedDailyTransferLimit = dailyTransfer,
            requestedDailyBillLimit = dailyBill,
            status = LimitRequestStatus.PENDING.name,
            reviewerNote = null,
            createdAt = nowTs,
            reviewedAt = null,
        )
        if (securityDao != null) {
            securityDao.upsertLimitRequest(entity)
            cloudSyncService?.pushLimitChangeRequestAsync(entity)
        } else {
            limitRequestsMap.update { listOf(entity.toDomainModel()) + it }
        }

        val fmt = com.urbank.app.domain.util.CurrencyFormatter
        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Đã gửi yêu cầu đổi hạn mức (#$reqId)",
                message = "Yêu cầu nâng hạn mức (${fmt.formatVnd(perTx)}/lần, ${fmt.formatVnd(dailyTransfer)}/ngày) đang chờ Officer phê duyệt. Lưu ý mỗi 24h chỉ gửi 1 yêu cầu.",
                type = NotificationType.SECURITY,
            ),
        )
        return Result.success(entity.toDomainModel())
    }

    override suspend fun reviewLimitChangeRequest(
        requestId: String,
        approve: Boolean,
        reviewerNote: String?,
    ): Result<LimitChangeRequest> {
        val nowTs = System.currentTimeMillis()
        val existingEntity = if (securityDao != null) {
            securityDao.getLimitRequestById(requestId)
        } else {
            limitRequestsMap.value.firstOrNull { it.id == requestId }?.let {
                com.urbank.app.data.local.entity.LimitChangeRequestEntity(
                    id = it.id,
                    userId = it.userId,
                    username = it.username,
                    fullName = it.fullName,
                    requestedPerTxLimit = it.requestedPerTxLimit,
                    requestedDailyTransferLimit = it.requestedDailyTransferLimit,
                    requestedDailyBillLimit = it.requestedDailyBillLimit,
                    status = it.status.name,
                    reviewerNote = it.reviewerNote,
                    createdAt = it.createdAt,
                    reviewedAt = it.reviewedAt,
                )
            }
        } ?: return Result.failure(DomainError.NotFound("Không tìm thấy yêu cầu đổi hạn mức"))

        if (existingEntity.status != LimitRequestStatus.PENDING.name) {
            return Result.failure(DomainError.InvalidData("Yêu cầu này đã được xử lý trước đó"))
        }

        val newStatus = if (approve) LimitRequestStatus.APPROVED.name else LimitRequestStatus.REJECTED.name
        val updatedEntity = existingEntity.copy(
            status = newStatus,
            reviewerNote = reviewerNote?.trim()?.takeIf { it.isNotBlank() },
            reviewedAt = nowTs,
        )
        if (securityDao != null) {
            securityDao.upsertLimitRequest(updatedEntity)
            cloudSyncService?.pushLimitChangeRequestAsync(updatedEntity)
        } else {
            limitRequestsMap.update { list ->
                list.map { if (it.id == requestId) updatedEntity.toDomainModel() else it }
            }
        }

        if (approve) {
            updateLimits(
                userId = updatedEntity.userId,
                perTx = updatedEntity.requestedPerTxLimit,
                dailyTransfer = updatedEntity.requestedDailyTransferLimit,
                dailyBill = updatedEntity.requestedDailyBillLimit,
            )
            notificationRepository.addNotification(
                BankNotification(
                    userId = updatedEntity.userId,
                    title = "Yêu cầu đổi hạn mức ĐÃ ĐƯỢC DUYỆT",
                    message = "Nhân viên ngân hàng đã phê duyệt yêu cầu đổi hạn mức #$requestId của bạn.",
                    type = NotificationType.SECURITY,
                ),
            )
        } else {
            notificationRepository.addNotification(
                BankNotification(
                    userId = updatedEntity.userId,
                    title = "Yêu cầu đổi hạn mức BỊ TỪ CHỐI",
                    message = "Yêu cầu #$requestId chưa được phê duyệt. ${updatedEntity.reviewerNote ?: "Vui lòng liên hệ nhân viên ngân hàng."}",
                    type = NotificationType.SECURITY,
                ),
            )
        }
        return Result.success(updatedEntity.toDomainModel())
    }

    override fun observeCounterWithdrawals(userId: Long): Flow<List<CounterWithdrawalTicket>> {
        if (securityDao != null) {
            return securityDao.observeCounterWithdrawalsByUser(userId).map { list -> list.map { it.toDomainModel() } }
        }
        return counterWithdrawalsMap.map { list -> list.filter { it.userId == userId } }
    }

    override fun observeAllCounterWithdrawals(): Flow<List<CounterWithdrawalTicket>> {
        if (securityDao != null) {
            return securityDao.observeAllCounterWithdrawals().map { list -> list.map { it.toDomainModel() } }
        }
        return counterWithdrawalsMap
    }

    override suspend fun saveCounterWithdrawalTicket(ticket: CounterWithdrawalTicket): Result<Unit> {
        val entity = com.urbank.app.data.local.entity.CounterWithdrawalEntity(
            ticketCode = ticket.ticketCode,
            userId = ticket.userId,
            accountId = ticket.accountId,
            accountNumber = ticket.accountNumber,
            customerName = ticket.customerName,
            branchName = ticket.branchName,
            amount = ticket.amount,
            status = ticket.status,
            createdAt = ticket.createdAt,
            dispensedAt = ticket.dispensedAt,
        )
        if (securityDao != null) {
            securityDao.upsertCounterWithdrawal(entity)
            cloudSyncService?.pushCounterWithdrawalAsync(entity)
        } else {
            counterWithdrawalsMap.update { listOf(ticket) + it }
        }
        return Result.success(Unit)
    }

    override suspend fun markCounterWithdrawalDispensed(ticketCode: String): Result<CounterWithdrawalTicket> {
        val nowTs = clockMs()
        if (securityDao != null) {
            val existing = securityDao.getCounterWithdrawalByCode(ticketCode)
                ?: return Result.failure(DomainError.NotFound("Không tìm thấy phiếu rút tiền tại quầy"))
            val updated = existing.copy(status = "DISPENSED", dispensedAt = nowTs)
            securityDao.upsertCounterWithdrawal(updated)
            cloudSyncService?.pushCounterWithdrawalAsync(updated)
            return Result.success(updated.toDomainModel())
        }
        val existing = counterWithdrawalsMap.value.firstOrNull { it.ticketCode == ticketCode }
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy phiếu rút tiền tại quầy"))
        val updated = existing.copy(status = "DISPENSED", dispensedAt = nowTs)
        counterWithdrawalsMap.update { list -> list.map { if (it.ticketCode == ticketCode) updated else it } }
        return Result.success(updated)
    }

    private val supportRequestsMap = MutableStateFlow<List<OfficerSupportRequest>>(emptyList())

    override fun observeAllSupportRequests(): Flow<List<OfficerSupportRequest>> {
        if (securityDao != null) {
            return securityDao.observeAllSupportRequests().map { list -> list.map { it.toDomainModel() } }
        }
        return supportRequestsMap
    }

    override fun observeSupportRequests(userId: Long): Flow<List<OfficerSupportRequest>> {
        if (securityDao != null) {
            return securityDao.observeSupportRequestsByUser(userId).map { list -> list.map { it.toDomainModel() } }
        }
        return supportRequestsMap.map { list -> list.filter { it.userId == userId } }
    }

    override suspend fun submitSupportRequest(
        userId: Long,
        username: String,
        fullName: String,
        requestType: String,
        message: String,
    ): Result<OfficerSupportRequest> {
        val cleaned = message.trim()
        if (cleaned.isBlank()) {
            return Result.failure(DomainError.InvalidData("Vui lòng nhập nội dung gửi lên Officer"))
        }
        val now = System.currentTimeMillis()
        val reqId = "SUP-${(100000..999999).random()}"
        val entity = com.urbank.app.data.local.entity.OfficerSupportRequestEntity(
            id = reqId,
            userId = userId,
            username = username.trim(),
            fullName = fullName.trim().ifBlank { username.trim() },
            requestType = requestType,
            message = cleaned,
            status = "PENDING",
            createdAt = now,
        )
        if (securityDao != null) {
            securityDao.upsertSupportRequest(entity)
        } else {
            supportRequestsMap.update { listOf(entity.toDomainModel()) + it }
        }
        cloudSyncService?.pushSupportRequestAsync(entity)
        return Result.success(entity.toDomainModel())
    }

    override suspend fun reviewSupportRequest(
        requestId: String,
        approve: Boolean,
        replyNote: String?,
    ): Result<OfficerSupportRequest> {
        val existing = if (securityDao != null) {
            securityDao.getSupportRequestById(requestId)
        } else {
            supportRequestsMap.value.firstOrNull { it.id == requestId }?.let {
                com.urbank.app.data.local.entity.OfficerSupportRequestEntity(
                    id = it.id,
                    userId = it.userId,
                    username = it.username,
                    fullName = it.fullName,
                    requestType = it.requestType,
                    message = it.message,
                    status = it.status,
                    officerReply = it.officerReply,
                    createdAt = it.createdAt,
                    reviewedAt = it.reviewedAt,
                )
            }
        } ?: return Result.failure(DomainError.NotFound("Không tìm thấy yêu cầu #$requestId"))

        val updated = existing.copy(
            status = if (approve) "APPROVED" else "REJECTED",
            officerReply = replyNote?.trim()?.takeIf { it.isNotBlank() }
                ?: if (approve) "Officer đã xử lý yêu cầu." else "Officer chưa thể phê duyệt yêu cầu.",
            reviewedAt = System.currentTimeMillis(),
        )
        if (securityDao != null) {
            securityDao.upsertSupportRequest(updated)
        } else {
            supportRequestsMap.update { list -> list.map { if (it.id == requestId) updated.toDomainModel() else it } }
        }
        cloudSyncService?.pushSupportRequestAsync(updated)
        if (existing.userId > 0L) {
            notificationRepository.addNotification(
                BankNotification(
                    userId = existing.userId,
                    title = if (approve) "Yêu cầu hỗ trợ #$requestId đã được xử lý" else "Yêu cầu #$requestId bị từ chối",
                    message = updated.officerReply ?: "",
                    type = NotificationType.SECURITY,
                ),
            )
        }
        return Result.success(updated.toDomainModel())
    }

    override suspend fun triggerEmergencyLock(userId: Long): Result<Unit> {
        val nowTs = clockMs()
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            val err = checkLockCooldownMessage(current.lastLockActionAtMillis, nowTs)
            if (err != null) return Result.failure(DomainError.InvalidData(err))
            val saved = current.copy(isEmergencyLocked = true, lastLockActionAtMillis = nowTs)
            securityDao.upsertProfile(saved)
            cloudSyncService?.pushSecurityProfileAsync(saved)
        } else {
            val current = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
            val err = checkLockCooldownMessage(current.lastLockActionAtMillis, nowTs)
            if (err != null) return Result.failure(DomainError.InvalidData(err))
            settingsMap.update { it + (userId to current.copy(isEmergencyLocked = true, lastLockActionAtMillis = nowTs)) }
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Đã khóa tài khoản thành công",
                message = "Tài khoản đã tạm ngừng quyền giao dịch (nạp tiền, chuyển tiền, rút tiền, thanh toán, giải ngân). Số dư và hạn mức hiện tại được giữ nguyên. Để tránh thao tác liên tục, vui lòng chờ 48 giờ nếu muốn mở khóa lại, hoặc gọi hotline $HOTLINE_SUPPORT khi cần hỗ trợ khẩn cấp.",
                type = NotificationType.SECURITY,
            )
        )

        return Result.success(Unit)
    }

    override suspend fun unlockEmergency(userId: Long): Result<Unit> {
        val nowTs = clockMs()
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            val err = checkLockCooldownMessage(current.lastLockActionAtMillis, nowTs)
            if (err != null) return Result.failure(DomainError.InvalidData(err))
            val saved = current.copy(isEmergencyLocked = false, lastLockActionAtMillis = nowTs)
            securityDao.upsertProfile(saved)
            cloudSyncService?.pushSecurityProfileAsync(saved)
        } else {
            val current = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
            val err = checkLockCooldownMessage(current.lastLockActionAtMillis, nowTs)
            if (err != null) return Result.failure(DomainError.InvalidData(err))
            settingsMap.update { it + (userId to current.copy(isEmergencyLocked = false, lastLockActionAtMillis = nowTs)) }
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Đã mở khóa tài khoản",
                message = "Tài khoản đã được mở khóa. Vui lòng chờ 48 giờ trước khi gửi yêu cầu khóa mới trên ứng dụng; nếu đổi ý cần khóa gấp hãy gọi hotline $HOTLINE_SUPPORT.",
                type = NotificationType.SECURITY,
            )
        )

        return Result.success(Unit)
    }

    override suspend fun activatePanicFreeze(userId: Long): Result<Unit> {
        val nowTs = clockMs()
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            val err = checkLockCooldownMessage(current.lastLockActionAtMillis, nowTs)
            if (err != null) return Result.failure(DomainError.InvalidData(err))
            val saved = if (!current.isEmergencyLocked) {
                current.copy(
                    prevPerTransactionLimit = current.perTransactionLimit,
                    prevDailyTransferLimit = current.dailyTransferLimit,
                    prevDailyBillLimit = current.dailyBillLimit,
                    isEmergencyLocked = true,
                    lastLockActionAtMillis = nowTs,
                )
            } else {
                current.copy(
                    isEmergencyLocked = true,
                    lastLockActionAtMillis = nowTs,
                )
            }
            securityDao.upsertProfile(saved)
            cloudSyncService?.pushSecurityProfileAsync(saved)
        } else {
            val currentSettings = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
            val err = checkLockCooldownMessage(currentSettings.lastLockActionAtMillis, nowTs)
            if (err != null) return Result.failure(DomainError.InvalidData(err))
            val currentLimits = limitsMap.value[userId] ?: TransactionLimits(userId = userId)
            if (!currentSettings.isEmergencyLocked) {
                previousLimitsMap.update { it + (userId to currentLimits) }
            }
            settingsMap.update { it + (userId to currentSettings.copy(isEmergencyLocked = true, lastLockActionAtMillis = nowTs)) }
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Khóa tài khoản an toàn thành công",
                message = "Đã tạm ngừng quyền giao dịch (nạp tiền, chuyển tiền, rút tiền, thanh toán, giải ngân) và tạm dừng giao dịch thẻ liên kết. Số dư và hạn mức được giữ nguyên. Vui lòng chờ 48 giờ để gửi yêu cầu lại; nếu đổi ý cần hỗ trợ gấp hãy liên hệ hotline $HOTLINE_SUPPORT.",
                type = NotificationType.SECURITY,
            )
        )
        cardRepository?.lockAllCardsForUser(userId)
        return Result.success(Unit)
    }

    override suspend fun deactivatePanicFreeze(userId: Long, pin: String): Result<Boolean> {
        val lockout = getPinLockoutMessage(userId)
        if (lockout != null) {
            return Result.failure(DomainError.InvalidData(lockout))
        }
        if (!verifySmartOtpPin(userId, pin)) {
            val updatedLock = getPinLockoutMessage(userId)
            return Result.failure(DomainError.InvalidData(updatedLock ?: "Mã PIN Smart OTP không chính xác"))
        }
        val nowTs = clockMs()
        if (securityDao != null) {
            val current = getOrBuildProfileEntity(userId)
            val err = checkLockCooldownMessage(current.lastLockActionAtMillis, nowTs)
            if (err != null) return Result.failure(DomainError.InvalidData(err))
            val fallback = limitsMap.value[userId] ?: TransactionLimits(userId = userId)
            val saved = current.copy(
                perTransactionLimit = current.prevPerTransactionLimit ?: fallback.perTransactionLimit,
                dailyTransferLimit = current.prevDailyTransferLimit ?: fallback.dailyTransferLimit,
                dailyBillLimit = current.prevDailyBillLimit ?: fallback.dailyBillLimit,
                isEmergencyLocked = false,
                lastLockActionAtMillis = nowTs,
            )
            securityDao.upsertProfile(saved)
            cloudSyncService?.pushSecurityProfileAsync(saved)
        } else {
            val currentSettings = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
            val err = checkLockCooldownMessage(currentSettings.lastLockActionAtMillis, nowTs)
            if (err != null) return Result.failure(DomainError.InvalidData(err))
            val restoredLimits = previousLimitsMap.value[userId] ?: TransactionLimits(userId = userId)
            limitsMap.update { it + (userId to restoredLimits) }
            settingsMap.update { it + (userId to currentSettings.copy(isEmergencyLocked = false, lastLockActionAtMillis = nowTs)) }
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Đã mở khóa tài khoản thành công",
                message = "Tài khoản và thẻ đã hoạt động trở lại. Vui lòng chờ 48 giờ để gửi yêu cầu khóa tiếp theo; nếu đổi ý cần khóa tài khoản gấp, hãy gọi hotline $HOTLINE_SUPPORT.",
                type = NotificationType.SECURITY,
            )
        )
        cardRepository?.unlockAllCardsForUser(userId)
        return Result.success(true)
    }

    private fun checkLockCooldownMessage(lastActionAt: Long, nowTs: Long): String? {
        if (lastActionAt <= 0L) return null
        val elapsed = nowTs - lastActionAt
        if (elapsed >= LOCK_COOLDOWN_MILLIS) return null
        val rem = LOCK_COOLDOWN_MILLIS - elapsed
        val hours = rem / 3_600_000L
        val mins = (rem % 3_600_000L) / 60_000L
        return "Tránh gửi yêu cầu liên tục: Vui lòng chờ 48 giờ để gửi yêu cầu lại (còn $hours giờ $mins phút). Liên hệ hotline $HOTLINE_SUPPORT để khóa tài khoản gấp nếu bạn đổi ý."
    }

    override suspend fun seedDefaultsIfEmpty(userId: Long) {
        if (securityDao != null) {
            if (securityDao.getProfile(userId) == null) {
                securityDao.insertProfileIfAbsent(buildDefaultProfileEntity(userId))
            }
            listOf("dev-pixel", "dev-iphone", "dev-ipad").forEach { legacyId ->
                securityDao.deleteTrustedDevice(userId, legacyId)
            }
        }
    }

    private suspend fun getOrBuildProfileEntity(userId: Long): com.urbank.app.data.local.entity.SecurityProfileEntity {
        return securityDao?.getProfile(userId) ?: buildDefaultProfileEntity(userId)
    }

    private fun buildDefaultProfileEntity(userId: Long): com.urbank.app.data.local.entity.SecurityProfileEntity {
        val limits = limitsMap.value[userId] ?: TransactionLimits(userId = userId)
        val settings = settingsMap.value[userId] ?: SecuritySettings(userId = userId)
        return com.urbank.app.data.local.entity.SecurityProfileEntity(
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
