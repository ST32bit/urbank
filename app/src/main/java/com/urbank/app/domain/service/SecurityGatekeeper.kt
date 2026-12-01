package com.urbank.app.domain.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SecurityGateRequirement(
    val requiresFaceLiveness: Boolean,
    val reasonText: String?,
)

/**
 * Central Security Gatekeeper coordinating transaction verification compliance across all app flows:
 * 1. Financial transactions > 10.000.000 VND -> Face scan + Smart OTP
 * 2. Quick biometric login
 * 3. Daily limit / Smart OTP PIN / Account lock changes
 * 4. Card number & CVV reveal
 * 5. VIP Security Center face scan verification timestamp tracking
 */
object SecurityGatekeeper {
    const val SINGLE_TX_THRESHOLD: Long = DefaultTransactionAuthenticationPolicy.HIGH_VALUE_THRESHOLD
    const val DAILY_CUMULATIVE_THRESHOLD: Long = DefaultTransactionAuthenticationPolicy.DAILY_CUMULATIVE_THRESHOLD

    private val _dailyCumulativeTransferAmount = MutableStateFlow(0L)
    val dailyCumulativeTransferAmount: StateFlow<Long> = _dailyCumulativeTransferAmount.asStateFlow()

    private val _isEkycVerified = MutableStateFlow(true)
    val isEkycVerified: StateFlow<Boolean> = _isEkycVerified.asStateFlow()

    private val _ekycVerifiedAt = MutableStateFlow<String?>(null)
    val ekycVerifiedAt: StateFlow<String?> = _ekycVerifiedAt.asStateFlow()

    fun syncDailyCumulativeFromHistory(todayHistoryTotal: Long) {
        if (todayHistoryTotal > _dailyCumulativeTransferAmount.value) {
            _dailyCumulativeTransferAmount.value = todayHistoryTotal
        }
    }

    fun recordCompletedTransaction(amount: Long) {
        if (amount > 0L) {
            _dailyCumulativeTransferAmount.value = _dailyCumulativeTransferAmount.value + amount
        }
    }

    fun evaluateTransactionRequirement(
        amount: Long,
        biometricEnabled: Boolean,
        externalTodayTotal: Long = 0L,
    ): SecurityGateRequirement {
        val isSingleHigh = amount > SINGLE_TX_THRESHOLD
        return if (isSingleHigh) {
            SecurityGateRequirement(
                requiresFaceLiveness = true,
                reasonText = "Giao dịch vượt ngưỡng 10.000.000 ₫ theo quy định của nhà nước. Vui lòng mở camera quét gương mặt và nhập Smart OTP.",
            )
        } else {
            SecurityGateRequirement(
                requiresFaceLiveness = false,
                reasonText = null,
            )
        }
    }

    fun markEkycVerified(): String {
        val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val stamp = formatter.format(Date())
        _isEkycVerified.value = true
        _ekycVerifiedAt.value = stamp
        return stamp
    }
}
