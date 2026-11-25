package com.mebanking.app.domain.util

import com.mebanking.app.domain.model.LoanInterestMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoanCalculatorEngineTest {

    @Test
    fun calculate_reducingBalance_reachesZeroRemainingAndMatchesTotals() {
        val principal = 1_000_000_000L
        val termMonths = 120
        val annualRate = 7.5

        val result = LoanCalculatorEngine.calculate(
            principalAmount = principal,
            termMonths = termMonths,
            annualRatePercent = annualRate,
            method = LoanInterestMethod.REDUCING_BALANCE,
        )

        assertEquals(principal, result.principalAmount)
        assertEquals(termMonths, result.schedule.size)
        assertEquals(0L, result.schedule.last().remainingBalance)
        assertEquals(principal + result.totalInterest, result.totalPayment)
        assertTrue(result.totalInterest > 0L)
        assertTrue(result.firstMonthPayment in 11_800_000L..12_000_000L) // ~11.87M VND/month
        assertEquals(principal, result.schedule.sumOf { it.principalPayment })
        assertEquals(result.totalInterest, result.schedule.sumOf { it.interestPayment })
    }

    @Test
    fun calculate_flatRate_hasConstantMonthlyInterestAndZeroFinalBalance() {
        val principal = 120_000_000L
        val termMonths = 12
        val annualRate = 12.0 // 1% per month = 1,200,000 VND interest/month

        val result = LoanCalculatorEngine.calculate(
            principalAmount = principal,
            termMonths = termMonths,
            annualRatePercent = annualRate,
            method = LoanInterestMethod.FLAT_RATE,
        )

        assertEquals(termMonths, result.schedule.size)
        assertEquals(0L, result.schedule.last().remainingBalance)
        assertEquals(1_200_000L, result.schedule.first().interestPayment)
        assertEquals(1_200_000L * 12, result.totalInterest)
        assertEquals(principal + 14_400_000L, result.totalPayment)
        assertEquals(11_200_000L, result.firstMonthPayment)
    }

    @Test
    fun calculate_zeroPrincipal_returnsEmptySchedule() {
        val result = LoanCalculatorEngine.calculate(
            principalAmount = 0L,
            termMonths = 12,
            annualRatePercent = 8.0,
            method = LoanInterestMethod.REDUCING_BALANCE,
        )

        assertEquals(0L, result.totalPayment)
        assertEquals(0L, result.totalInterest)
        assertTrue(result.schedule.isEmpty())
    }

    @Test
    fun calculate_zeroInterestRate_hasZeroInterest() {
        val principal = 120_000_000L
        val result = LoanCalculatorEngine.calculate(
            principalAmount = principal,
            termMonths = 12,
            annualRatePercent = 0.0,
            method = LoanInterestMethod.REDUCING_BALANCE,
        )

        assertEquals(0L, result.totalInterest)
        assertEquals(principal, result.totalPayment)
        assertEquals(10_000_000L, result.firstMonthPayment)
        assertEquals(0L, result.schedule.last().remainingBalance)
    }
}
