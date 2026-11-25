package com.mebanking.app.ui.fx

import com.mebanking.app.domain.model.FxTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FxRateViewModelTest {

    @Test
    fun initialState_converts100UsdToVnd() {
        val vm = FxRateViewModel()
        val state = vm.uiState.value

        assertEquals("USD", state.fromCurrencyCode)
        assertEquals("VND", state.toCurrencyCode)
        assertEquals(2_521_000.0, state.convertedAmount, 0.1) // 100 * 25,210 (Mua CK)
    }

    @Test
    fun onSwapCurrencies_convertsVndToUsdUsingSellRate() {
        val vm = FxRateViewModel()
        vm.onAmountChanged("2545000")
        vm.onSwapCurrencies()

        val state = vm.uiState.value
        assertEquals("VND", state.fromCurrencyCode)
        assertEquals("USD", state.toCurrencyCode)
        assertEquals(100.0, state.convertedAmount, 0.01) // 2,545,000 / 25,450 (Ban ra)
    }

    @Test
    fun onCrossCurrencyConversion_usdToEurCalculatesViaVnd() {
        val vm = FxRateViewModel()
        vm.onAmountChanged("1000")
        vm.onFromCurrencySelected("USD")
        vm.onToCurrencySelected("EUR")

        val state = vm.uiState.value
        assertEquals("USD", state.fromCurrencyCode)
        assertEquals("EUR", state.toCurrencyCode)
        assertTrue(state.convertedAmount in 900.0..950.0)
    }

    @Test
    fun onSearchQueryChanged_filtersCurrencyList() {
        val vm = FxRateViewModel()
        vm.onSearchQueryChanged("jpy")

        val filtered = vm.uiState.value.filteredRates
        assertEquals(1, filtered.size)
        assertEquals("JPY", filtered.first().code)
    }

    @Test
    fun onTabSelected_switchesBetweenCurrencyAndGold() {
        val vm = FxRateViewModel()
        assertEquals(FxTab.CURRENCY, vm.uiState.value.selectedTab)

        vm.onTabSelected(FxTab.GOLD)
        assertEquals(FxTab.GOLD, vm.uiState.value.selectedTab)
        assertTrue(vm.uiState.value.goldRates.isNotEmpty())
    }
}
