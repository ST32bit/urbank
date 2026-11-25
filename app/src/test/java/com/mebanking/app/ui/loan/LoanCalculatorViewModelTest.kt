package com.mebanking.app.ui.loan

import com.mebanking.app.domain.model.LoanInterestMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoanCalculatorViewModelTest {

    @Test
    fun initialState_computesDefaultHomeLoanSchedule() {
        val vm = LoanCalculatorViewModel()
        val state = vm.uiState.value

        assertEquals(1_000_000_000L, state.parsedAmount)
        assertEquals(120, state.termMonths)
        assertEquals(120, state.result.schedule.size)
        assertEquals("home", state.selectedPresetId)
    }

    @Test
    fun onPresetSelected_updatesFieldsAndRecalculates() {
        val vm = LoanCalculatorViewModel()
        val carPreset = vm.uiState.value.presets.first { it.id == "car" }

        vm.onPresetSelected(carPreset)
        val state = vm.uiState.value

        assertEquals("car", state.selectedPresetId)
        assertEquals(600_000_000L, state.parsedAmount)
        assertEquals(60, state.termMonths)
        assertEquals(8.9, state.annualRatePercent, 0.01)
        assertEquals(60, state.result.schedule.size)
    }

    @Test
    fun onMethodSelected_flatRateIncreasesTotalInterestComparedToReducingBalance() {
        val vm = LoanCalculatorViewModel()
        val reducingInterest = vm.uiState.value.result.totalInterest

        vm.onMethodSelected(LoanInterestMethod.FLAT_RATE)
        val flatInterest = vm.uiState.value.result.totalInterest

        assertEquals(LoanInterestMethod.FLAT_RATE, vm.uiState.value.method)
        assertTrue(flatInterest > reducingInterest)
    }

    @Test
    fun onAmountChanged_clearsPresetAndClampsNonDigits() {
        val vm = LoanCalculatorViewModel()
        vm.onAmountChanged("500abc000000")

        val state = vm.uiState.value
        assertNull(state.selectedPresetId)
        assertEquals(500_000_000L, state.parsedAmount)
        assertEquals(500_000_000L, state.result.principalAmount)
    }

    @Test
    fun onShowFullScheduleDialog_togglesVisibility() {
        val vm = LoanCalculatorViewModel()
        assertFalse(vm.uiState.value.showFullScheduleDialog)

        vm.onShowFullScheduleDialog(true)
        assertTrue(vm.uiState.value.showFullScheduleDialog)

        vm.onShowFullScheduleDialog(false)
        assertFalse(vm.uiState.value.showFullScheduleDialog)
    }
}
