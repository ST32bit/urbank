package com.urbank.app.domain.service

import com.urbank.app.data.local.dao.OtpCodeDao
import com.urbank.app.data.local.entity.OtpCodeEntity
import com.urbank.app.data.local.security.PasswordHasher
import com.urbank.app.domain.model.DomainError
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.SecureRandom

data class OtpChallenge(
    val code: String, // Plaintext code delivered to caller UI for display/simulation
    val expiresAt: Long,
    val validForSeconds: Int = 60,
)

interface OtpService {
    suspend fun generateOtp(userId: Long): Result<OtpChallenge>
    suspend fun verifyOtp(userId: Long, code: String): Result<Boolean>
    suspend fun getRemainingSeconds(userId: Long): Int
}

class DefaultOtpService(
    private val otpCodeDao: OtpCodeDao,
    private val passwordHasher: PasswordHasher = PasswordHasher,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : OtpService {

    private val secureRandom = SecureRandom()
    private val failedOtpAttempts = java.util.concurrent.ConcurrentHashMap<Long, Int>()
    private val otpLockedUntil = java.util.concurrent.ConcurrentHashMap<Long, Long>()
    private val maxOtpAttempts = 5
    private val otpLockDurationMs = 5 * 60 * 1000L

    override suspend fun generateOtp(userId: Long): Result<OtpChallenge> = withContext(ioDispatcher) {
        try {
            val now = System.currentTimeMillis()
            val lockedUntil = otpLockedUntil[userId] ?: 0L
            if (now < lockedUntil) {
                val remMin = (((lockedUntil - now) / 60_000L) + 1L).coerceAtLeast(1L)
                return@withContext Result.failure(
                    DomainError.InvalidData("Smart OTP đang tạm khóa do nhập sai 5 lần. Vui lòng thử lại sau $remMin phút."),
                )
            }
            // Generate cryptographically secure 6-digit code: 100000 - 999999
            val numericCode = 100_000 + secureRandom.nextInt(900_000)
            val codeStr = numericCode.toString()

            val expiresAt = now + 60_000L // 60 seconds validity
            val hash = passwordHasher.hashPassword(codeStr)

            val entity = OtpCodeEntity(
                userId = userId,
                codeHash = hash,
                expiresAt = expiresAt,
                isUsed = false,
                createdAt = now,
            )
            otpCodeDao.insert(entity)

            Result.success(
                OtpChallenge(
                    code = codeStr,
                    expiresAt = expiresAt,
                    validForSeconds = 60,
                ),
            )
        } catch (e: Exception) {
            Result.failure(DomainError.InvalidData("Không thể tạo mã OTP: ${e.message}"))
        }
    }

    override suspend fun verifyOtp(userId: Long, code: String): Result<Boolean> = withContext(ioDispatcher) {
        val now = System.currentTimeMillis()
        val lockedUntil = otpLockedUntil[userId] ?: 0L
        if (now < lockedUntil) {
            val remMin = (((lockedUntil - now) / 60_000L) + 1L).coerceAtLeast(1L)
            return@withContext Result.failure(
                DomainError.InvalidData("Xác thực OTP tạm khóa do nhập sai 5 lần. Thử lại sau $remMin phút."),
            )
        }
        val validOtp = otpCodeDao.getValidOtp(userId, now)
            ?: return@withContext Result.failure(DomainError.InvalidData("Mã OTP đã hết hạn hoặc không tồn tại. Vui lòng lấy mã mới."))

        val trimmedCode = code.trim().filter(Char::isDigit)
        if (trimmedCode.length != 6) {
            return@withContext Result.failure(DomainError.InvalidData("Mã OTP phải gồm 6 chữ số."))
        }

        val matches = passwordHasher.verifyPassword(trimmedCode, validOtp.codeHash)
        if (!matches) {
            val attempts = (failedOtpAttempts[userId] ?: 0) + 1
            if (attempts >= maxOtpAttempts) {
                otpLockedUntil[userId] = now + otpLockDurationMs
                failedOtpAttempts.remove(userId)
                otpCodeDao.markUsed(validOtp.id)
                return@withContext Result.failure(
                    DomainError.InvalidData("Nhập sai OTP 5 lần! Tạm khóa xác thực 5 phút."),
                )
            }
            failedOtpAttempts[userId] = attempts
            return@withContext Result.failure(
                DomainError.InvalidData("Mã OTP không chính xác (còn ${maxOtpAttempts - attempts} lần thử)."),
            )
        }

        // Mark OTP as used to prevent replay attacks
        failedOtpAttempts.remove(userId)
        otpLockedUntil.remove(userId)
        otpCodeDao.markUsed(validOtp.id)
        Result.success(true)
    }

    override suspend fun getRemainingSeconds(userId: Long): Int = withContext(ioDispatcher) {
        val now = System.currentTimeMillis()
        val validOtp = otpCodeDao.getValidOtp(userId, now) ?: return@withContext 0
        val remainingMs = validOtp.expiresAt - now
        return@withContext if (remainingMs > 0) (remainingMs / 1000).toInt() else 0
    }
}
