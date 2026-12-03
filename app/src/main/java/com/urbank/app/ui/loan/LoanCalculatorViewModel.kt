package com.urbank.app.ui.loan

import androidx.lifecycle.ViewModel
import com.urbank.app.domain.model.LoanCalculationResult
import com.urbank.app.domain.model.LoanInterestMethod
import com.urbank.app.domain.model.LoanPreset
import com.urbank.app.domain.util.LoanCalculatorEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LoanCalculatorUiState(
    val amountInput: String = "1000000000",
    val termMonths: Int = 120,
    val annualRatePercent: Double = 7.5,
    val rateInput: String = "7.5",
    val rateErrorMessage: String? = null,
    val method: LoanInterestMethod = LoanInterestMethod.REDUCING_BALANCE,
    val selectedPresetId: String? = "home",
    val showFullScheduleDialog: Boolean = false,
    val presets: List<LoanPreset> = defaultPresets(),
    val result: LoanCalculationResult = LoanCalculatorEngine.calculate(
        principalAmount = 1_000_000_000L,
        termMonths = 120,
        annualRatePercent = 7.5,
        method = LoanInterestMethod.REDUCING_BALANCE,
    ),
) {
    val parsedAmount: Long
        get() = amountInput.toLongOrNull() ?: 0L

    companion object {
        fun defaultPresets(): List<LoanPreset> = listOf(
            LoanPreset(
                id = "home",
                title = "Mua nhà / BĐS",
                emoji = "🏡",
                amount = 1_000_000_000L,
                termMonths = 120,
                annualRatePercent = 7.5,
            ),
            LoanPreset(
                id = "car",
                title = "Mua ô tô",
                emoji = "🚗",
                amount = 600_000_000L,
                termMonths = 60,
                annualRatePercent = 8.9,
            ),
            LoanPreset(
                id = "personal",
                title = "Tiêu dùng",
                emoji = "🛍️",
                amount = 100_000_000L,
                termMonths = 24,
                annualRatePercent = 12.5,
            ),
            LoanPreset(
                id = "business",
                title = "Kinh doanh",
                emoji = "💼",
                amount = 500_000_000L,
                termMonths = 36,
                annualRatePercent = 9.2,
            ),
        )
    }
}

class LoanCalculatorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoanCalculatorUiState())
    val uiState: StateFlow<LoanCalculatorUiState> = _uiState.asStateFlow()

    fun onAmountChanged(input: String) {
        val digits = input.filter(Char::isDigit).take(11)
        updateAndRecalculate {
            it.copy(amountInput = digits, selectedPresetId = null)
        }
    }

    fun onAmountSliderChanged(millions: Float) {
        val amount = (millions.toLong().coerceIn(10L, 5_000L)) * 1_000_000L
        updateAndRecalculate {
            it.copy(amountInput = amount.toString(), selectedPresetId = null)
        }
    }

    fun onTermMonthsChanged(months: Int) {
        val clamped = months.coerceIn(3, 300)
        updateAndRecalculate {
            it.copy(termMonths = clamped, selectedPresetId = null)
        }
    }

    fun onAnnualRateChanged(rate: Double) {
        val rounded = (Math.round(rate * 10.0) / 10.0).coerceIn(2.0, 20.0)
        updateAndRecalculate {
            it.copy(
                annualRatePercent = rounded,
                rateInput = rounded.toString(),
                rateErrorMessage = null,
                selectedPresetId = null,
            )
        }
    }

    fun onRateInputChanged(raw: String) {
        val cleaned = raw.replace(',', '.').filter { it.isDigit() || it == '.' }.take(5)
        val parsed = cleaned.toDoubleOrNull()
        if (cleaned.isBlank()) {
            _uiState.update { it.copy(rateInput = "", rateErrorMessage = "Vui lòng nhập lãi suất từ 2.0% đến 20.0%/năm") }
            return
        }
        if (parsed == null || parsed < 2.0 || parsed > 20.0) {
            _uiState.update {
                it.copy(
                    rateInput = cleaned,
                    rateErrorMessage = "Lãi suất chỉ hỗ trợ từ 2.0% đến 20.0%/năm",
                )
            }
            return
        }
        val rounded = Math.round(parsed * 10.0) / 10.0
        updateAndRecalculate {
            it.copy(
                rateInput = cleaned,
                annualRatePercent = rounded,
                rateErrorMessage = null,
                selectedPresetId = null,
            )
        }
    }

    fun onMethodSelected(method: LoanInterestMethod) {
        updateAndRecalculate {
            it.copy(method = method)
        }
    }

    fun onPresetSelected(preset: LoanPreset) {
        updateAndRecalculate {
            it.copy(
                amountInput = preset.amount.toString(),
                termMonths = preset.termMonths,
                annualRatePercent = preset.annualRatePercent,
                rateInput = preset.annualRatePercent.toString(),
                rateErrorMessage = null,
                selectedPresetId = preset.id,
            )
        }
    }

    fun onShowFullScheduleDialog(show: Boolean) {
        _uiState.update { it.copy(showFullScheduleDialog = show) }
    }

    private fun updateAndRecalculate(transform: (LoanCalculatorUiState) -> LoanCalculatorUiState) {
        _uiState.update { current ->
            val updated = transform(current)
            val newResult = LoanCalculatorEngine.calculate(
                principalAmount = updated.parsedAmount,
                termMonths = updated.termMonths,
                annualRatePercent = updated.annualRatePercent,
                method = updated.method,
            )
            updated.copy(result = newResult)
        }
    }
}
