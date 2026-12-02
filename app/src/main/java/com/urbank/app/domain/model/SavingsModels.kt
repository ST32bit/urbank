package com.urbank.app.domain.model

import java.util.UUID
import kotlin.math.roundToLong

enum class RolloverOption(val title: String) {
    PRINCIPAL_AND_INTEREST("Tự động quay vòng cả gốc và lãi"),
    PRINCIPAL_ONLY("Quay vòng gốc, chuyển lãi về tài khoản"),
    CLOSE_ON_MATURITY("Tất toán khi đáo hạn"),
}

enum class TermDepositStatus {
    ACTIVE,
    SETTLED,
}

data class SavingsGoal(
    val id: String = UUID.randomUUID().toString(),
    val userId: Long,
    val name: String,
    val targetAmount: Long,
    val currentAmount: Long = 0L,
    val categoryIcon: String = "🎯",
    val targetDate: Long,
    val interestRate: Double = 3.8,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val progressPercent: Float
        get() = if (targetAmount > 0) (currentAmount.toFloat() / targetAmount).coerceIn(0f, 1f) else 0f

    val isCompleted: Boolean
        get() = currentAmount >= targetAmount

    val remainingAmount: Long
        get() = (targetAmount - currentAmount).coerceAtLeast(0L)

    val estimatedMonthlyInterest: Long
        get() = (currentAmount * (interestRate / 100.0) / 12.0).roundToLong()
}

data class TermDeposit(
    val id: String = UUID.randomUUID().toString(),
    val depositNumber: String,
    val userId: Long,
    val sourceAccountId: Long,
    val principalAmount: Long,
    val termMonths: Int,
    val interestRate: Double,
    val startDate: Long,
    val maturityDate: Long,
    val rolloverOption: RolloverOption = RolloverOption.PRINCIPAL_AND_INTEREST,
    val status: TermDepositStatus = TermDepositStatus.ACTIVE,
) {
    val projectedInterestAtMaturity: Long
        get() = (principalAmount * (interestRate / 100.0) * (termMonths / 12.0)).roundToLong()
}
