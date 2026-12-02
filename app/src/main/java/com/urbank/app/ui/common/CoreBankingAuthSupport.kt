package com.urbank.app.ui.common

import com.urbank.app.data.repository.SecurityRepository
import com.urbank.app.data.repository.TransactionRepository
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.TransactionStatus
import com.urbank.app.domain.model.TransactionType
import com.urbank.app.domain.service.DefaultTransactionAuthenticationPolicy
import com.urbank.app.domain.service.OtpService
import com.urbank.app.domain.service.SecurityGatekeeper
import kotlinx.coroutines.flow.firstOrNull
import java.util.Calendar

data class CoreAuthChallenge(
    val requiresAuth: Boolean,
    val requiresBiometricFirst: Boolean,
    val simulatedOtpCode: String,
    val reasonText: String?,
)

/**
 * Shared Core Banking authentication helper (Fingerprint/PIN + Smart OTP <= 10M, Face Scan + Smart OTP > 10M)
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
        defaultReasonAbove10M: String = "Giao dịch vượt ngưỡng 10.000.000 ₫ theo quy định của nhà nước. Vui lòng mở camera quét gương mặt và nhập Smart OTP.",
    ): CoreAuthChallenge {
        val isHighValue = amount > DefaultTransactionAuthenticationPolicy.HIGH_VALUE_THRESHOLD
        val todayOutgoing = computeTodayOutgoingTotal(userId, accounts, transactionRepository)
        val exceedsCumulative20M = (todayOutgoing + amount) > DefaultTransactionAuthenticationPolicy.DAILY_CUMULATIVE_THRESHOLD
        val requiresFace = isHighValue || exceedsCumulative20M
        val code = otpService?.generateOtp(userId)?.getOrNull()?.code
            ?: ((100_000 + java.security.SecureRandom().nextInt(900_000)).toString())
        val effectiveReason = when {
            isHighValue -> defaultReasonAbove10M
            exceedsCumulative20M -> "Tổng giao dịch tích lũy trong ngày vượt 20.000.000 ₫ (đã chuyển ${com.urbank.app.domain.util.CurrencyFormatter.formatVnd(todayOutgoing)}). Vui lòng mở camera quét gương mặt và nhập Smart OTP."
            else -> null
        }

        return when {
            requiresFace -> CoreAuthChallenge(
                requiresAuth = true,
                requiresBiometricFirst = true,
                simulatedOtpCode = code,
                reasonText = effectiveReason,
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
        val pinValid = securityRepository?.verifySmartOtpPin(userId, trimmed) == true
        val otpValid = otpService?.verifyOtp(userId, trimmed)?.getOrNull() == true
        val fallbackValid = otpService == null && securityRepository == null && trimmed.length == 6
        return pinValid || otpValid || fallbackValid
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
