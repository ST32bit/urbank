package com.urbank.app.ui.fx

import androidx.lifecycle.ViewModel
import com.urbank.app.domain.model.FxCurrencyRate
import com.urbank.app.domain.model.FxTab
import com.urbank.app.domain.model.GoldRateItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class FxRateUiState(
    val selectedTab: FxTab = FxTab.CURRENCY,
    val amountInput: String = "100",
    val fromCurrencyCode: String = "USD",
    val toCurrencyCode: String = "VND",
    val convertedAmount: Double = 2_545_000.0,
    val appliedRateLabel: String = "1 USD = 25,450 VND (Bán ra)",
    val searchQuery: String = "",
    val rates: List<FxCurrencyRate> = defaultRates(),
    val goldRates: List<GoldRateItem> = defaultGoldRates(),
    val lastUpdatedText: String = SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.getDefault()).format(Date()),
    val rateSourceLabel: String = "Tỷ giá niêm yết tham khảo UrBank",
) {
    val availableCurrencyCodes: List<String>
        get() = listOf("VND") + rates.map { it.code }

    val filteredRates: List<FxCurrencyRate>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) return rates
            return rates.filter {
                it.code.lowercase().contains(q) || it.name.lowercase().contains(q)
            }
        }

    companion object {
        fun defaultRates(): List<FxCurrencyRate> = listOf(
            FxCurrencyRate("USD", "Đô la Mỹ", "🇺🇸", 25_180.0, 25_210.0, 25_450.0, 0.12),
            FxCurrencyRate("EUR", "Euro Châu Âu", "🇪🇺", 26_750.0, 26_830.0, 27_420.0, -0.08),
            FxCurrencyRate("JPY", "Yên Nhật", "🇯🇵", 162.4, 164.1, 170.8, 0.25),
            FxCurrencyRate("GBP", "Bảng Anh", "🇬🇧", 31_680.0, 31_850.0, 32_540.0, 0.05),
            FxCurrencyRate("SGD", "Đô la Singapore", "🇸🇬", 18_590.0, 18_710.0, 19_180.0, -0.04),
            FxCurrencyRate("AUD", "Đô la Úc", "🇦🇺", 16_250.0, 16_390.0, 16_820.0, 0.18),
            FxCurrencyRate("KRW", "Won Hàn Quốc", "🇰🇷", 16.95, 17.55, 18.85, -0.15),
            FxCurrencyRate("CNY", "Nhân dân tệ", "🇨🇳", 3_460.0, 3_495.0, 3_590.0, 0.02),
            FxCurrencyRate("THB", "Baht Thái Lan", "🇹🇭", 685.0, 712.0, 765.0, 0.09),
        )

        fun defaultGoldRates(): List<GoldRateItem> = listOf(
            GoldRateItem("sjc-1l", "SJC 1L - 10L", "Vàng miếng SJC toàn quốc", "Lượng", 82_500_000L, 85_000_000L, 500_000L),
            GoldRateItem("sjc-ring", "Nhẫn tròn SJC 99.99", "Vàng nhẫn 1 chỉ, 2 chỉ, 5 chỉ", "Lượng", 81_200_000L, 83_700_000L, 300_000L),
            GoldRateItem("pnj-24k", "PNJ 24K (999.9)", "Vàng trang sức & nhẫn trơn", "Lượng", 81_400_000L, 83_600_000L, 250_000L),
            GoldRateItem("doji-hn", "DOJI AVPL Hà Nội", "Vàng miếng & ép vỉ Hưng Thịnh", "Lượng", 82_500_000L, 85_000_000L, 450_000L),
            GoldRateItem("btmc-vr", "Bảo Tín Minh Châu", "Vàng Rồng Thăng Long 999.9", "Lượng", 81_680_000L, 83_980_000L, -150_000L),
        )
    }
}

class FxRateViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(FxRateUiState())
    val uiState: StateFlow<FxRateUiState> = _uiState.asStateFlow()

    init {
        recalculate()
    }

    fun onTabSelected(tab: FxTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun onAmountChanged(input: String) {
        val cleaned = input.filter { it.isDigit() || it == '.' }
        val parts = cleaned.split('.')
        val normalized = if (parts.size > 2) {
            parts[0] + "." + parts.drop(1).joinToString("")
        } else {
            cleaned
        }
        _uiState.update { it.copy(amountInput = normalized.take(15)) }
        recalculate()
    }

    fun onFromCurrencySelected(code: String) {
        _uiState.update { current ->
            val target = if (code == current.toCurrencyCode) {
                if (code == "VND") "USD" else "VND"
            } else {
                current.toCurrencyCode
            }
            current.copy(fromCurrencyCode = code, toCurrencyCode = target)
        }
        recalculate()
    }

    fun onToCurrencySelected(code: String) {
        _uiState.update { current ->
            val source = if (code == current.fromCurrencyCode) {
                if (code == "VND") "USD" else "VND"
            } else {
                current.fromCurrencyCode
            }
            current.copy(fromCurrencyCode = source, toCurrencyCode = code)
        }
        recalculate()
    }

    fun onSwapCurrencies() {
        _uiState.update { current ->
            current.copy(
                fromCurrencyCode = current.toCurrencyCode,
                toCurrencyCode = current.fromCurrencyCode,
            )
        }
        recalculate()
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun refreshRates() {
        val nowText = SimpleDateFormat("HH:mm:ss dd/MM/yyyy", Locale.getDefault()).format(Date())
        val baseRates = FxRateUiState.defaultRates()
        val updatedRates = baseRates.mapIndexed { idx, r ->
            val deltaRatio = ((System.currentTimeMillis() / 1000L + idx) % 5 - 2) * 0.0005
            val factor = 1.0 + deltaRatio
            r.copy(
                buyCashVnd = kotlin.math.round(r.buyCashVnd * factor * 100.0) / 100.0,
                buyTransferVnd = kotlin.math.round(r.buyTransferVnd * factor * 100.0) / 100.0,
                sellVnd = kotlin.math.round(r.sellVnd * factor * 100.0) / 100.0,
            )
        }
        _uiState.update {
            it.copy(
                rates = updatedRates,
                lastUpdatedText = nowText,
                rateSourceLabel = "Đã làm mới tỷ giá tham khảo lúc $nowText",
            )
        }
        recalculate()
    }

    private fun recalculate() {
        _uiState.update { state ->
            val inputAmount = state.amountInput.toDoubleOrNull() ?: 0.0
            val from = state.fromCurrencyCode
            val to = state.toCurrencyCode

            if (from == to) {
                return@update state.copy(
                    convertedAmount = inputAmount,
                    appliedRateLabel = "1 $from = 1 $to",
                )
            }

            val fromRate = state.rates.firstOrNull { it.code == from }
            val toRate = state.rates.firstOrNull { it.code == to }

            val (result, label) = when {
                from != "VND" && to == "VND" && fromRate != null -> {
                    val vnd = inputAmount * fromRate.buyTransferVnd
                    vnd to String.format(Locale.US, "1 %s = %,.2f VND (Mua CK)", from, fromRate.buyTransferVnd)
                }
                from == "VND" && to != "VND" && toRate != null -> {
                    val foreign = if (toRate.sellVnd > 0) inputAmount / toRate.sellVnd else 0.0
                    foreign to String.format(Locale.US, "1 %s = %,.2f VND (Bán ra)", to, toRate.sellVnd)
                }
                fromRate != null && toRate != null -> {
                    val inVnd = inputAmount * fromRate.buyTransferVnd
                    val out = if (toRate.sellVnd > 0) inVnd / toRate.sellVnd else 0.0
                    val cross = if (toRate.sellVnd > 0) fromRate.buyTransferVnd / toRate.sellVnd else 0.0
                    out to String.format(Locale.US, "1 %s = %.4f %s (Quy đổi chéo)", from, cross, to)
                }
                else -> 0.0 to ""
            }

            state.copy(
                convertedAmount = result,
                appliedRateLabel = label,
            )
        }
    }
}
