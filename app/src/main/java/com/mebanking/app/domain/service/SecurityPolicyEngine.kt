package com.mebanking.app.domain.service

import com.mebanking.app.data.local.dao.SecurityDao
import com.mebanking.app.data.local.dao.UserDao
import com.mebanking.app.domain.model.DomainError
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

enum class SensitiveActionType {
    UPDATE_DAILY_LIMIT,
    DISABLE_PANIC_FREEZE,
    CHANGE_SMART_OTP_PIN,
}

data class UserSecurityPolicyState(
    val userId: Long,
    val kycVerified: Boolean = true,
    val kycLevel: Int = 2,
    val faceImageUri: String? = null,
    val kycUpdatedAt: Long = 0L,
    val smartOtpPinHash: String = SecurityPolicyEngine.sha256("123456"),
    val otpFailedAttempts: Int = 0,
    val isOtpLocked: Boolean = false,
    val dailyTransferredAmount: Long = 0L,
    val lastTransactionDate: String = TransactionValidator.currentDayKey(),
)

data class TwoFactorDecision(
    val requiresFaceLiveness: Boolean,
    val requiresSmartOtp: Boolean = true,
    val reason: String? = null,
)

sealed interface OtpVerificationOutcome {
    data object Verified : OtpVerificationOutcome
    data class WrongPin(val attemptsUsed: Int, val remainingAttempts: Int) : OtpVerificationOutcome
    data object LockedAfterMaxAttempts : OtpVerificationOutcome
}

/**
 * Centralized Core Banking Security Policy Engine (QĐ 2345/QĐ-NHNN):
 * - Manages eKYC identity lifecycle (kycVerified, kycLevel, faceImageUri, kycUpdatedAt)
 * - Blocks > 10,000,000 VND transactions when user has not completed eKYC
 * - Evaluates Layer 1 (Face Liveness 3D / BiometricPrompt) & Layer 2 (Smart OTP PIN hash)
 * - Locks Smart OTP after 5 consecutive failed attempts until Face Liveness unlock
 */
class SecurityPolicyEngine(
    private val userDao: UserDao? = null,
    private val securityDao: SecurityDao? = null,
) {
    private val states = ConcurrentHashMap<Long, UserSecurityPolicyState>()

    companion object {
        const val MAX_OTP_FAILED_ATTEMPTS: Int = 5
        const val HIGH_VALUE_TX_LIMIT: Long = 10_000_000L
        const val DAILY_CUMULATIVE_LIMIT: Long = 20_000_000L

        fun sha256(raw: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { "%02x".format(it) }
        }
    }

    suspend fun getOrLoadState(userId: Long): UserSecurityPolicyState {
        states[userId]?.let { existing ->
            val today = TransactionValidator.currentDayKey()
            return if (existing.lastTransactionDate != today) {
                val reset = existing.copy(dailyTransferredAmount = 0L, lastTransactionDate = today)
                states[userId] = reset
                reset
            } else {
                existing
            }
        }
        val user = userDao?.getById(userId)
        val secProfile = securityDao?.getProfile(userId)
        val initial = UserSecurityPolicyState(
            userId = userId,
            kycVerified = user?.kycVerified ?: true,
            kycLevel = if (user?.kycVerified == false) 1 else 2,
            faceImageUri = user?.faceImagePath,
            kycUpdatedAt = user?.createdAt ?: System.currentTimeMillis(),
            smartOtpPinHash = secProfile?.smartOtpPinHash ?: sha256("123456"),
            otpFailedAttempts = 0,
            isOtpLocked = false,
            dailyTransferredAmount = secProfile?.dailySpentToday ?: 0L,
            lastTransactionDate = TransactionValidator.currentDayKey(),
        )
        states[userId] = initial
        return initial
    }

    fun setStateForTest(state: UserSecurityPolicyState) {
        states[state.userId] = state
    }

    suspend fun registerEkycVerification(
        userId: Long,
        faceImageUri: String?,
        nowMillis: Long = System.currentTimeMillis(),
    ): UserSecurityPolicyState {
        val current = getOrLoadState(userId)
        val updated = current.copy(
            kycVerified = true,
            kycLevel = 2,
            faceImageUri = faceImageUri ?: current.faceImageUri,
            kycUpdatedAt = nowMillis,
        )
        states[userId] = updated
        val user = userDao?.getById(userId)
        if (user != null) {
            userDao.update(
                user.copy(
                    kycVerified = true,
                    faceImagePath = updated.faceImageUri ?: user.faceImagePath,
                ),
            )
        }
        return updated
    }

    /**
     * Layer 1 evaluation per QĐ 2345/QĐ-NHNN.
     * Blocks > 10M transactions if eKYC has not been completed.
     */
    suspend fun evaluateTransactionPolicy(
        userId: Long,
        amount: Long,
    ): Result<TwoFactorDecision> {
        val state = getOrLoadState(userId)
        if (amount > HIGH_VALUE_TX_LIMIT && !state.kycVerified) {
            return Result.failure(
                DomainError.Forbidden("Khách hàng chưa hoàn tất định danh khuôn mặt eKYC. Vui lòng xác thực eKYC trước khi giao dịch trên 10.000.000 ₫."),
            )
        }
        val requiresFace = amount > HIGH_VALUE_TX_LIMIT ||
            (state.dailyTransferredAmount + amount) > DAILY_CUMULATIVE_LIMIT
        val reason = when {
            amount > HIGH_VALUE_TX_LIMIT ->
                "Giao dịch > 10.000.000 ₫ bắt buộc quét khuôn mặt Liveness 3D theo QĐ 2345/QĐ-NHNN."
            (state.dailyTransferredAmount + amount) > DAILY_CUMULATIVE_LIMIT ->
                "Tổng giao dịch cộng dồn trong ngày vượt 20.000.000 ₫ bắt buộc quét khuôn mặt Liveness 3D theo QĐ 2345/QĐ-NHNN."
            else -> null
        }
        return Result.success(
            TwoFactorDecision(
                requiresFaceLiveness = requiresFace,
                requiresSmartOtp = true,
                reason = reason,
            ),
        )
    }

    fun requiresBiometricForAction(action: SensitiveActionType): Boolean = when (action) {
        SensitiveActionType.UPDATE_DAILY_LIMIT,
        SensitiveActionType.DISABLE_PANIC_FREEZE,
        SensitiveActionType.CHANGE_SMART_OTP_PIN -> true
    }

    /**
     * Layer 2: Verifies 6-digit Smart OTP PIN against stored [UserSecurityPolicyState.smartOtpPinHash].
     * Locks Smart OTP after 5 consecutive failures.
     */
    suspend fun verifySmartOtpPin(userId: Long, enteredPin: String): OtpVerificationOutcome {
        val state = getOrLoadState(userId)
        if (state.isOtpLocked) {
            return OtpVerificationOutcome.LockedAfterMaxAttempts
        }
        val trimmed = enteredPin.trim()
        val isValidFormat = trimmed.length == 6 && trimmed.all { it.isDigit() }
        if (isValidFormat && sha256(trimmed) == state.smartOtpPinHash) {
            states[userId] = state.copy(otpFailedAttempts = 0, isOtpLocked = false)
            return OtpVerificationOutcome.Verified
        }
        val nextFailures = state.otpFailedAttempts + 1
        val locked = nextFailures >= MAX_OTP_FAILED_ATTEMPTS
        states[userId] = state.copy(
            otpFailedAttempts = nextFailures,
            isOtpLocked = locked,
        )
        return if (locked) {
            OtpVerificationOutcome.LockedAfterMaxAttempts
        } else {
            OtpVerificationOutcome.WrongPin(
                attemptsUsed = nextFailures,
                remainingAttempts = (MAX_OTP_FAILED_ATTEMPTS - nextFailures).coerceAtLeast(0),
            )
        }
    }

    suspend fun unlockOtpWithFaceLiveness(userId: Long): UserSecurityPolicyState {
        val state = getOrLoadState(userId)
        val unlocked = state.copy(otpFailedAttempts = 0, isOtpLocked = false)
        states[userId] = unlocked
        return unlocked
    }

    suspend fun changeSmartOtpPin(
        userId: Long,
        newPin: String,
        biometricVerified: Boolean,
    ): Result<Unit> {
        if (!biometricVerified) {
            return Result.failure(DomainError.Unauthorized("Cần xác thực sinh trắc học trước khi đổi mã PIN Smart OTP"))
        }
        val trimmed = newPin.trim()
        if (trimmed.length != 6 || !trimmed.all { it.isDigit() }) {
            return Result.failure(DomainError.InvalidData("Mã PIN Smart OTP phải gồm đúng 6 chữ số"))
        }
        val state = getOrLoadState(userId)
        val newHash = sha256(trimmed)
        states[userId] = state.copy(smartOtpPinHash = newHash, otpFailedAttempts = 0, isOtpLocked = false)
        val secProfile = securityDao?.getProfile(userId)
        if (secProfile != null) {
            securityDao.upsertProfile(secProfile.copy(smartOtpPinHash = newHash))
        }
        return Result.success(Unit)
    }

    suspend fun recordDailyTransfer(userId: Long, amount: Long) {
        if (amount <= 0L) return
        val state = getOrLoadState(userId)
        states[userId] = state.copy(
            dailyTransferredAmount = state.dailyTransferredAmount + amount,
            lastTransactionDate = TransactionValidator.currentDayKey(),
        )
    }
}
