package com.mebanking.app.domain.model

enum class LoanInterestMethod(val displayName: String, val subtitle: String) {
    REDUCING_BALANCE(
        displayName = "Dư nợ giảm dần (EMI)",
        subtitle = "Lãi tính trên số dư nợ thực tế còn lại",
    ),
    FLAT_RATE(
        displayName = "Dư nợ gốc ban đầu",
        subtitle = "Lãi tính cố định trên số tiền vay ban đầu",
    ),
}

data class LoanPreset(
    val id: String,
    val title: String,
    val emoji: String,
    val amount: Long,
    val termMonths: Int,
    val annualRatePercent: Double,
)

data class AmortizationRow(
    val month: Int,
    val principalPayment: Long,
    val interestPayment: Long,
    val totalPayment: Long,
    val remainingBalance: Long,
)

data class LoanCalculationResult(
    val principalAmount: Long,
    val totalInterest: Long,
    val totalPayment: Long,
    val firstMonthPayment: Long,
    val monthlyPaymentAvg: Long,
    val principalRatio: Float,
    val interestRatio: Float,
    val schedule: List<AmortizationRow>,
)
