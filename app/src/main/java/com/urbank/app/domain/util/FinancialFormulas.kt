package com.urbank.app.domain.util

enum class FormulaStatus {
    OPEN,
    BLOCKED,
    APPROVED,
}

object FinancialFormulas {

    fun calculateSimpleMonthlyProfit(balance: Long, annualRatePercent: Double): Long {
        require(balance >= 0L) { "Balance cannot be negative: $balance" }
        require(annualRatePercent >= 0.0) { "Annual interest rate cannot be negative: $annualRatePercent" }
        if (balance == 0L || annualRatePercent == 0.0) return 0L

        val annualProfit = (balance.toDouble() * (annualRatePercent / 100.0)).toLong()
        return annualProfit / 12L
    }
}
