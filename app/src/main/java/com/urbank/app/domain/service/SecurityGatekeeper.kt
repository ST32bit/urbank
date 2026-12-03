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

    fun resetSession() {
        _dailyCumulativeTransferAmount.value = 0L
        _isEkycVerified.value = true
        _ekycVerifiedAt.value = null
    }

    fun evaluateTransactionRequirement(
        amount: Long,
        biometricEnabled: Boolean,
        externalTodayTotal: Long = 0L,
    ): SecurityGateRequirement {
        val isSingleHigh = amount > SINGLE_TX_THRESHOLD
        val effectiveTodayTotal = maxOf(_dailyCumulativeTransferAmount.value, externalTodayTotal)
        val exceedsDaily20M = (effectiveTodayTotal + amount) > DAILY_CUMULATIVE_THRESHOLD
        return when {
            isSingleHigh -> SecurityGateRequirement(
                requiresFaceLiveness = true,
                reasonText = "Giao dịch trên 10.000.000 ₫ cần xác thực khuôn mặt và mã Smart OTP.",
            )
            exceedsDaily20M -> SecurityGateRequirement(
                requiresFaceLiveness = true,
                reasonText = "Tổng giao dịch trong ngày vượt 20.000.000 ₫. Vui lòng quét khuôn mặt và nhập Smart OTP.",
            )
            else -> SecurityGateRequirement(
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
