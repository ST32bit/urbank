package com.urbank.app.domain.service

import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.model.DomainError
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DailyLimitSnapshot(
    val dailyTransferredAmount: Long,
    val dailyTransferLimit: Long,
    val lastTransactionDate: String,
)

object TransactionValidator {

    const val DEFAULT_MIN_CHECKING_BALANCE: Long = 0L
    const val RECOMMENDED_MIN_CHECKING_BALANCE: Long = 50_000L

    fun currentDayKey(nowMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))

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
        if (isFrozen || sourceAccount?.status != "ACTIVE") {
            return Result.failure(
                DomainError.AccountInactive("Tài khoản/Thẻ đang tạm khóa giao dịch"),
            )
        }
        if (sourceAccount == null) {
            return Result.failure(DomainError.NotFound("Không tìm thấy tài khoản nguồn"))
        }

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

        val requiredReserve = if (sourceAccount.accountType == AccountType.CHECKING) {
            minimumCheckingBalance.coerceAtLeast(0L)
        } else {
            0L
        }
        if (sourceAccount.balance < amount || (sourceAccount.balance - amount) < requiredReserve) {
            return Result.failure(DomainError.InsufficientFunds("Số dư khả dụng không đủ để thực hiện giao dịch"))
        }

        val effectiveDailySpent = resolveEffectiveDailyAmount(dailySnapshot, currentDayKey(nowMillis))
        if (effectiveDailySpent + amount > dailySnapshot.dailyTransferLimit) {
            return Result.failure(
                DomainError.InvalidData("Giao dịch vượt quá hạn mức chuyển khoản trong ngày"),
            )
        }

        return Result.success(Unit)
    }
}
