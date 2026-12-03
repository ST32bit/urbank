package com.urbank.app.domain.util

import com.urbank.app.domain.model.AmortizationRow
import com.urbank.app.domain.model.LoanCalculationResult
import com.urbank.app.domain.model.LoanInterestMethod
import kotlin.math.pow
import kotlin.math.roundToLong

object LoanCalculatorEngine {

    fun calculate(
        principalAmount: Long,
        termMonths: Int,
        annualRatePercent: Double,
        method: LoanInterestMethod,
    ): LoanCalculationResult {
        val safePrincipal = principalAmount.coerceAtLeast(0L)
        val safeTerm = termMonths.coerceIn(1, 360)
        val safeRate = annualRatePercent.coerceAtLeast(0.0)

        if (safePrincipal == 0L) {
            return LoanCalculationResult(
                principalAmount = 0L,
                totalInterest = 0L,
                totalPayment = 0L,
                firstMonthPayment = 0L,
                monthlyPaymentAvg = 0L,
                principalRatio = 1f,
                interestRatio = 0f,
                schedule = emptyList(),
            )
        }

        val monthlyRate = safeRate / 12.0 / 100.0
        val schedule = ArrayList<AmortizationRow>(safeTerm)
        var remaining = safePrincipal
        var totalInterestSum = 0L

        when (method) {
            LoanInterestMethod.REDUCING_BALANCE -> {
                val emiDouble = if (monthlyRate == 0.0) {
                    safePrincipal.toDouble() / safeTerm
                } else {
                    val factor = (1.0 + monthlyRate).pow(safeTerm)
                    safePrincipal.toDouble() * monthlyRate * factor / (factor - 1.0)
                }
                val targetEmi = emiDouble.roundToLong()

                for (month in 1..safeTerm) {
                    val interest = (remaining * monthlyRate).roundToLong()
                    val principalPay = if (month == safeTerm) {
                        remaining
                    } else {
                        (targetEmi - interest).coerceIn(0L, remaining)
                    }
                    val totalPay = principalPay + interest
                    remaining = (remaining - principalPay).coerceAtLeast(0L)
                    totalInterestSum += interest

                    schedule.add(
                        AmortizationRow(
                            month = month,
                            principalPayment = principalPay,
                            interestPayment = interest,
                            totalPayment = totalPay,
                            remainingBalance = remaining,
                        )
                    )
                }
            }

            LoanInterestMethod.EQUAL_PRINCIPAL_DECLINING -> {
                val baseMonthlyPrincipal = safePrincipal / safeTerm
                for (month in 1..safeTerm) {
                    val interest = (remaining * monthlyRate).roundToLong()
                    val principalPay = if (month == safeTerm) remaining else baseMonthlyPrincipal
                    val totalPay = principalPay + interest
                    remaining = (remaining - principalPay).coerceAtLeast(0L)
                    totalInterestSum += interest

                    schedule.add(
                        AmortizationRow(
                            month = month,
                            principalPayment = principalPay,
                            interestPayment = interest,
                            totalPayment = totalPay,
                            remainingBalance = remaining,
                        )
                    )
                }
            }

            LoanInterestMethod.FLAT_RATE -> {
                val baseMonthlyPrincipal = safePrincipal / safeTerm
                val monthlyInterest = (safePrincipal * monthlyRate).roundToLong()

                for (month in 1..safeTerm) {
                    val principalPay = if (month == safeTerm) remaining else baseMonthlyPrincipal
                    val totalPay = principalPay + monthlyInterest
                    remaining = (remaining - principalPay).coerceAtLeast(0L)
                    totalInterestSum += monthlyInterest

                    schedule.add(
                        AmortizationRow(
                            month = month,
                            principalPayment = principalPay,
                            interestPayment = monthlyInterest,
                            totalPayment = totalPay,
                            remainingBalance = remaining,
                        )
                    )
                }
            }
        }

        val totalPayment = safePrincipal + totalInterestSum
        val firstMonthPayment = schedule.firstOrNull()?.totalPayment ?: 0L
        val avgPayment = totalPayment / safeTerm
        val principalRatio = if (totalPayment > 0L) safePrincipal.toFloat() / totalPayment.toFloat() else 1f
        val interestRatio = if (totalPayment > 0L) totalInterestSum.toFloat() / totalPayment.toFloat() else 0f

        return LoanCalculationResult(
            principalAmount = safePrincipal,
            totalInterest = totalInterestSum,
            totalPayment = totalPayment,
            firstMonthPayment = firstMonthPayment,
            monthlyPaymentAvg = avgPayment,
            principalRatio = principalRatio,
            interestRatio = interestRatio,
            schedule = schedule,
        )
    }
}
