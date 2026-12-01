package com.mebanking.app.ui.common

import com.mebanking.app.data.repository.SecurityRepository
import com.mebanking.app.data.repository.TransactionRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.TransactionStatus
import com.mebanking.app.domain.model.TransactionType
import com.mebanking.app.domain.service.DefaultTransactionAuthenticationPolicy
import com.mebanking.app.domain.service.OtpService
import com.mebanking.app.domain.service.SecurityGatekeeper
import kotlinx.coroutines.flow.firstOrNull
import java.util.Calendar

data class CoreAuthChallenge(
    val requiresAuth: Boolean,
    val requiresBiometricFirst: Boolean,
    val simulatedOtpCode: String,
    val reasonText: String?,
)

/**
 * Shared Core Banking authentication helper (Smart OTP <= 10M, QĐ 2345 Face + Smart OTP > 10M)
 * reused across lifestyle, withdrawal, and wealth transaction flows.
 */
object CoreBankingAuthSupport {

    suspend fun evaluateAuthChallenge(
        userId: Long,
        amount: Long,
        accounts: List<Account>,
        otpService: OtpService?,
        securityRepository: SecurityRepository?,
        transactionRepository: TransactionRepository?,
        defaultReasonAbove10M: String = "Giao dịch vượt ngưỡng 10.000.000 ₫ theo QĐ 2345/QĐ-NHNN. Vui lòng quét khuôn mặt và nhập Smart OTP.",
    ): CoreAuthChallenge {
        val settings = securityRepository?.observeSettings(userId)?.firstOrNull()
        val biometricEnabled = settings?.biometricTransactionEnabled ?: true
        val todayTotal = computeTodayOutgoingTotal(userId, accounts, transactionRepository)
        SecurityGatekeeper.syncDailyCumulativeFromHistory(todayTotal)
        val requirement = SecurityGatekeeper.evaluateTransactionRequirement(
            amount = amount,
            biometricEnabled = biometricEnabled,
            externalTodayTotal = todayTotal,
        )
        val code = otpService?.generateOtp(userId)?.getOrNull()?.code ?: "123456"

        return when {
            requirement.requiresFaceLiveness -> CoreAuthChallenge(
                requiresAuth = true,
                requiresBiometricFirst = true,
                simulatedOtpCode = code,
                reasonText = if (amount > DefaultTransactionAuthenticationPolicy.HIGH_VALUE_THRESHOLD) {
                    defaultReasonAbove10M
                } else {
                    requirement.reasonText
                },
            )
            otpService != null || securityRepository != null -> CoreAuthChallenge(
                requiresAuth = true,
                requiresBiometricFirst = false,
                simulatedOtpCode = code,
                reasonText = null,
            )
            else -> CoreAuthChallenge(
                requiresAuth = false,
                requiresBiometricFirst = false,
                simulatedOtpCode = code,
                reasonText = null,
            )
        }
    }

    suspend fun verifySmartOtpOrPin(
        userId: Long,
        code: String,
        otpService: OtpService?,
        securityRepository: SecurityRepository?,
    ): Boolean {
        val trimmed = code.trim()
        if (securityRepository?.isSmartOtpLocked(userId) == true) return false
        val otpValid = otpService?.verifyOtp(userId, trimmed)?.getOrNull() == true
        if (otpValid) {
            securityRepository?.unlockSmartOtp(userId)
            return true
        }
        val pinValid = securityRepository?.verifySmartOtpPin(userId, trimmed) == true
        val fallbackValid = otpService == null && securityRepository == null && trimmed.length == 6
        return pinValid || fallbackValid
    }

    suspend fun resendOtp(userId: Long, otpService: OtpService?): String? =
        otpService?.generateOtp(userId)?.getOrNull()?.code

    private suspend fun computeTodayOutgoingTotal(
        userId: Long,
        accounts: List<Account>,
        transactionRepository: TransactionRepository?,
    ): Long {
        val repo = transactionRepository ?: return 0L
        val ownedIds = accounts.map { it.id }.toSet()
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val list = repo.getTransactionsForUser(userId).firstOrNull().orEmpty()
        return list.filter { tx ->
            tx.timestamp >= cal.timeInMillis &&
                tx.status == TransactionStatus.SUCCESS &&
                (
                    tx.type == TransactionType.INTERBANK_TRANSFER ||
                        tx.type == TransactionType.BILL_PAYMENT ||
                        tx.type == TransactionType.WITHDRAWAL ||
                        (tx.type == TransactionType.INTERNAL_TRANSFER && tx.fromAccountId in ownedIds && tx.toAccountId !in ownedIds)
                    )
        }.sumOf { it.amount }
    }
}
