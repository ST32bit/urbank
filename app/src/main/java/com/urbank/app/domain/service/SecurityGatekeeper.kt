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
 * Central Security Gatekeeper coordinating QĐ 2345/QĐ-NHNN compliance across all 5 app flows:
 * 1. Financial transactions (tracks dailyCumulativeTransferAmount > 20M or single > 10M)
 * 2. Quick biometric login
 * 3. Daily limit / Smart OTP PIN / Panic Freeze changes
 * 4. Card number & CVV reveal
 * 5. VIP Security Center eKYC Level 2 timestamp tracking
 */
object SecurityGatekeeper {
    const val SINGLE_TX_THRESHOLD: Long = DefaultTransactionAuthenticationPolicy.HIGH_VALUE_THRESHOLD
    const val DAILY_CUMULATIVE_THRESHOLD: Long = DefaultTransactionAuthenticationPolicy.DAILY_CUMULATIVE_THRESHOLD

    private val _dailyCumulativeTransferAmount = MutableStateFlow(0L)
    val dailyCumulativeTransferAmount: StateFlow<Long> = _dailyCumulativeTransferAmount.asStateFlow()

    @Volatile
    private var lastTrackedDayKey: String = TransactionValidator.currentDayKey()

    private fun ensureCurrentCalendarDay() {
        val today = TransactionValidator.currentDayKey()
        if (lastTrackedDayKey != today) {
            lastTrackedDayKey = today
            _dailyCumulativeTransferAmount.value = 0L
        }
    }

    private val _isEkycVerified = MutableStateFlow(true)
    val isEkycVerified: StateFlow<Boolean> = _isEkycVerified.asStateFlow()

    private val _ekycVerifiedAt = MutableStateFlow<String?>(null)
    val ekycVerifiedAt: StateFlow<String?> = _ekycVerifiedAt.asStateFlow()

    fun syncDailyCumulativeFromHistory(todayHistoryTotal: Long) {
        ensureCurrentCalendarDay()
        if (todayHistoryTotal > _dailyCumulativeTransferAmount.value) {
            _dailyCumulativeTransferAmount.value = todayHistoryTotal
        }
    }

    fun recordCompletedTransaction(amount: Long) {
        ensureCurrentCalendarDay()
        if (amount > 0L) {
            _dailyCumulativeTransferAmount.value = _dailyCumulativeTransferAmount.value + amount
        }
    }

    fun evaluateTransactionRequirement(
        amount: Long,
        biometricEnabled: Boolean,
        externalTodayTotal: Long = 0L,
    ): SecurityGateRequirement {
        ensureCurrentCalendarDay()
        val effectiveDailyTotal = maxOf(_dailyCumulativeTransferAmount.value, externalTodayTotal)
        val isSingleHigh = amount > SINGLE_TX_THRESHOLD
        val isDailyHigh = (effectiveDailyTotal + amount) > DAILY_CUMULATIVE_THRESHOLD
        return if (biometricEnabled && (isSingleHigh || isDailyHigh)) {
            SecurityGateRequirement(
                requiresFaceLiveness = true,
                reasonText = if (isSingleHigh) {
                    "Giao dịch vượt ngưỡng 10.000.000 ₫ theo QĐ 2345/QĐ-NHNN. Vui lòng quét khuôn mặt Liveness 3D và nhập Smart OTP."
                } else {
                    "Tổng giao dịch trong ngày vượt 20.000.000 ₫ theo QĐ 2345/QĐ-NHNN. Yêu cầu quét khuôn mặt Liveness 3D và Smart OTP."
                },
            )
        } else {
            SecurityGateRequirement(
                requiresFaceLiveness = false,
                reasonText = null,
            )
        }
    }

    fun resetForSession() {
        _dailyCumulativeTransferAmount.value = 0L
        _ekycVerifiedAt.value = null
    }

    fun markEkycVerified(): String {
        val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val stamp = formatter.format(Date())
        _isEkycVerified.value = true
        _ekycVerifiedAt.value = stamp
        return stamp
    }
}
