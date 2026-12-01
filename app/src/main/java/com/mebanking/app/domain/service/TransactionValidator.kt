package com.mebanking.app.domain.service

import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.DomainError
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DailyLimitSnapshot(
    val dailyTransferredAmount: Long,
    val dailyTransferLimit: Long,
    val lastTransactionDate: String,
)

/**
 * Strict 4-stage Core Banking Transaction Validator executed before OTP verification or debit:
 * 1. Account freeze / Panic Freeze status check
 * 2. Amount > 0, target account existence & non-self-transfer check
 * 3. Available balance check (with optional minimum checking balance reserve)
 * 4. Daily transfer limit check with automatic daily reset when crossing into a new calendar day
 */
object TransactionValidator {

    const val DEFAULT_MIN_CHECKING_BALANCE: Long = 0L
    const val RECOMMENDED_MIN_CHECKING_BALANCE: Long = 50_000L

    fun currentDayKey(nowMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))

    /**
     * Automatically resets [DailyLimitSnapshot.dailyTransferredAmount] to 0 when
     * [DailyLimitSnapshot.lastTransactionDate] differs from today's date.
     */
    fun resolveEffectiveDailyAmount(
        snapshot: DailyLimitSnapshot,
        todayKey: String = currentDayKey(),
    ): Long {
        return if (snapshot.lastTransactionDate == todayKey) {
            snapshot.dailyTransferredAmount.coerceAtLeast(0L)
        } else {
            0L
        }
    }

    fun validateTransfer(
        sourceAccount: Account?,
        targetAccount: Account?,
        amount: Long,
        isFrozen: Boolean,
        dailySnapshot: DailyLimitSnapshot,
        isInternalTransfer: Boolean = true,
        minimumCheckingBalance: Long = DEFAULT_MIN_CHECKING_BALANCE,
        nowMillis: Long = System.currentTimeMillis(),
    ): Result<Unit> {
        // 1. Account / Panic Freeze check
        if (isFrozen || sourceAccount?.status != "ACTIVE") {
            return Result.failure(
                DomainError.AccountInactive("Tài khoản/Thẻ đang tạm khóa giao dịch"),
            )
        }
        if (sourceAccount == null) {
            return Result.failure(DomainError.NotFound("Không tìm thấy tài khoản nguồn"))
        }

        // 2. Amount & Target account validity
        if (amount <= 0L) {
            return Result.failure(DomainError.InvalidData("Số tiền giao dịch phải lớn hơn 0"))
        }
        if (isInternalTransfer) {
            if (targetAccount == null) {
                return Result.failure(DomainError.NotFound("Số tài khoản nhận không tồn tại trong hệ thống"))
            }
            if (targetAccount.id == sourceAccount.id) {
                return Result.failure(DomainError.InvalidData("Không thể chuyển tiền đến cùng tài khoản nguồn"))
            }
            if (targetAccount.status != "ACTIVE") {
                return Result.failure(DomainError.AccountInactive("Tài khoản đích đang tạm khóa giao dịch"))
            }
        }

        // 3. Available balance check (with optional minimum balance for CHECKING)
        val requiredReserve = if (sourceAccount.accountType == AccountType.CHECKING) {
            minimumCheckingBalance.coerceAtLeast(0L)
        } else {
            0L
        }
        if (sourceAccount.balance < amount || (sourceAccount.balance - amount) < requiredReserve) {
            return Result.failure(DomainError.InsufficientFunds("Số dư khả dụng không đủ để thực hiện giao dịch"))
        }

        // 4. Daily transfer limit check (auto-reset on new day)
        val effectiveDailySpent = resolveEffectiveDailyAmount(dailySnapshot, currentDayKey(nowMillis))
        if (effectiveDailySpent + amount > dailySnapshot.dailyTransferLimit) {
            return Result.failure(
                DomainError.InvalidData("Giao dịch vượt quá hạn mức chuyển khoản trong ngày"),
            )
        }

        return Result.success(Unit)
    }
}
