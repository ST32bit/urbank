package com.urbank.app.ui.deposit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.data.repository.CardRepository
import com.urbank.app.data.repository.SecurityRepository
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.UserSession
import com.urbank.app.domain.model.toDomainError
import com.urbank.app.domain.service.SessionManager
import com.urbank.app.domain.service.TransactionService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class PaymentGateway(val displayName: String, val iconEmoji: String) {
    VNPAY("Cổng VNPAY QR", "🔵"),
    STRIPE("Thẻ Quốc tế Stripe", "💳"),
    INTERNAL("Quầy UrBank", "🏦"),
}

data class DepositUiState(
    val isLoading: Boolean = true,
    val accounts: List<Account> = emptyList(),
    val selectedAccountId: Long? = null,
    val selectedGateway: PaymentGateway = PaymentGateway.VNPAY,
    val amountInput: String = "",
    val note: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val otpErrorMessage: String? = null,
    val simulatedOtpCode: String = "",
    val requiresBiometricFirst: Boolean = false,
    val authReasonText: String? = null,
) {
    val selectedAccount: Account?
        get() = accounts.firstOrNull { it.id == selectedAccountId }

    val parsedAmount: Long?
        get() = amountInput.toLongOrNull()

    val canSubmit: Boolean
        get() = !isSubmitting &&
            selectedAccountId != null &&
            (parsedAmount ?: 0L) >= MIN_DEPOSIT_AMOUNT

    companion object {
        const val MIN_DEPOSIT_AMOUNT = 10_000L
    }
}

class DepositViewModel(
    private val transactionService: TransactionService,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
    private val securityRepository: SecurityRepository? = null,
    private val cardRepository: CardRepository? = null,
    private val otpService: com.urbank.app.domain.service.OtpService? = null,
    private val transactionRepository: com.urbank.app.data.repository.TransactionRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DepositUiState())
    val uiState: StateFlow<DepositUiState> = _uiState.asStateFlow()

    private var idempotencyKey: String? = null
    private var preferredAccountId: Long? = null

    init {
        loadAccounts()
    }

    fun preselectAccount(accountId: Long) {
        preferredAccountId = accountId
        _uiState.update { state ->
            if (state.accounts.any { it.id == accountId }) {
                state.copy(selectedAccountId = accountId)
            } else {
                state
            }
        }
    }

    fun loadAccounts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val session = sessionManager.currentSession
                if (session == null) {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = "Phiên đăng nhập đã hết hạn")
                    }
                    return@launch
                }
                val accounts = accountRepository.getAccountsByUserIdSync(session.userId)
                    .filter { it.status == "ACTIVE" }
                _uiState.update { state ->
                    val selected = preferredAccountId
                        ?.takeIf { id -> accounts.any { it.id == id } }
                        ?: state.selectedAccountId
                            ?.takeIf { id -> accounts.any { it.id == id } }
                        ?: accounts.firstOrNull()?.id
                    state.copy(isLoading = false, accounts = accounts, selectedAccountId = selected)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.toDomainError().message) }
            }
        }
    }

    fun onAccountSelected(accountId: Long) {
        resetIdempotency()
        _uiState.update { it.copy(selectedAccountId = accountId, errorMessage = null, successMessage = null) }
    }

    fun onGatewaySelected(gateway: PaymentGateway) {
        _uiState.update { it.copy(selectedGateway = gateway, errorMessage = null, successMessage = null) }
    }

    fun onAmountChanged(value: String) {
        resetIdempotency()
        _uiState.update {
            it.copy(
                amountInput = value.filter(Char::isDigit),
                errorMessage = null,
                successMessage = null,
            )
        }
    }

    fun onQuickAmountSelected(amount: Long) {
        val current = _uiState.value.parsedAmount ?: 0L
        val next = (current + amount).coerceAtMost(999_999_999_999L)
        onAmountChanged(next.toString())
    }

    fun clearOtpError() {
        _uiState.update { it.copy(otpErrorMessage = null) }
    }

    fun verifyDepositOtp(enteredCode: String, onSuccess: () -> Unit) {
        val session = sessionManager.currentSession
        if (session == null) {
            _uiState.update { it.copy(otpErrorMessage = "Phiên đăng nhập đã hết hạn") }
            return
        }
        val trimmed = enteredCode.trim()
        viewModelScope.launch {
            val secRepo = securityRepository
            val otpValid = otpService?.verifyOtp(session.userId, trimmed)?.getOrNull() == true
            if (otpValid) {
                secRepo?.unlockSmartOtp(session.userId)
                _uiState.update { it.copy(otpErrorMessage = null) }
                onSuccess()
                return@launch
            }
            if (secRepo != null) {
                if (secRepo.isSmartOtpLocked(session.userId)) {
                    _uiState.update {
                        it.copy(otpErrorMessage = "Smart OTP đã bị tạm khóa do nhập sai nhiều lần. Vui lòng dùng mã OTP ngẫu nhiên hoặc xác thực eKYC.")
                    }
                    return@launch
                }
                val valid = secRepo.verifySmartOtpPin(session.userId, trimmed)
                if (valid) {
                    _uiState.update { it.copy(otpErrorMessage = null) }
                    onSuccess()
                } else {
                    val isLockedNow = secRepo.isSmartOtpLocked(session.userId)
                    _uiState.update {
                        it.copy(
                            otpErrorMessage = if (isLockedNow) {
                                "Smart OTP đã bị khóa tạm thời do nhập sai 5 lần liên tiếp."
                            } else {
                                "Mã PIN Smart OTP hoặc OTP không chính xác. Vui lòng thử lại."
                            },
                        )
                    }
                }
            } else {
                if (otpService == null && trimmed.length == 6 && trimmed.all { it.isDigit() }) {
                    _uiState.update { it.copy(otpErrorMessage = null) }
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(otpErrorMessage = "Mã OTP không chính xác. Vui lòng thử lại.")
                    }
                }
            }
        }
    }

    fun resendDepositOtp() {
        val session = sessionManager.currentSession ?: return
        val otp = otpService ?: return
        viewModelScope.launch {
            otp.generateOtp(session.userId).getOrNull()?.let { challenge ->
                _uiState.update { it.copy(simulatedOtpCode = challenge.code, otpErrorMessage = null) }
            }
        }
    }

    fun validateAndStartDeposit(onProceed: () -> Unit) {
        val state = _uiState.value
        if (state.isSubmitting) return
        val session = sessionManager.currentSession
        if (session == null) {
            _uiState.update { it.copy(errorMessage = "Phiên đăng nhập đã hết hạn") }
            return
        }
        val accountId = state.selectedAccountId
        if (accountId == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản đích") }
            return
        }
        val amount = state.parsedAmount
        if (amount == null || amount < DepositUiState.MIN_DEPOSIT_AMOUNT) {
            _uiState.update { it.copy(errorMessage = "Số tiền nạp tối thiểu là 10.000 đồng") }
            return
        }
        viewModelScope.launch {
            if (securityRepository?.observeSettings(session.userId)?.firstOrNull()?.isEmergencyLocked == true) {
                _uiState.update {
                    it.copy(errorMessage = "Tài khoản đang ở chế độ Khóa Khẩn Cấp. Vui lòng mở khóa trước khi nạp tiền.")
                }
                return@launch
            }
            if (state.selectedGateway == PaymentGateway.STRIPE) {
                cardRepository?.checkOnlinePaymentAllowed(session.userId)?.onFailure { err ->
                    _uiState.update { it.copy(errorMessage = err.message ?: "Thanh toán trực tuyến đang tắt") }
                    return@launch
                }
                cardRepository?.checkInternationalPaymentAllowed(session.userId)?.onFailure { err ->
                    _uiState.update { it.copy(errorMessage = err.message ?: "Thanh toán quốc tế đang tắt") }
                    return@launch
                }
            }
            val challenge = com.urbank.app.ui.common.CoreBankingAuthSupport.evaluateAuthChallenge(
                userId = session.userId,
                amount = amount,
                accounts = state.accounts,
                otpService = otpService,
                securityRepository = securityRepository,
                transactionRepository = transactionRepository,
                defaultReasonAbove10M = "Nạp tiền vượt ngưỡng 10.000.000 ₫ theo QĐ 2345/QĐ-NHNN. Vui lòng quét khuôn mặt và nhập Smart OTP.",
            )
            val otpCode = if (otpService != null) challenge.simulatedOtpCode else ""
            _uiState.update {
                it.copy(
                    errorMessage = null,
                    otpErrorMessage = null,
                    simulatedOtpCode = otpCode,
                    requiresBiometricFirst = challenge.requiresBiometricFirst,
                    authReasonText = challenge.reasonText,
                )
            }
            onProceed()
        }
    }

    fun onNoteChanged(value: String) {
        resetIdempotency()
        _uiState.update { it.copy(note = value.take(120)) }
    }

    fun submit() {
        val state = _uiState.value
        if (state.isSubmitting) return

        val session = sessionManager.currentSession
        if (session == null) {
            _uiState.update { it.copy(errorMessage = "Phiên đăng nhập đã hết hạn") }
            return
        }
        val accountId = state.selectedAccountId
        if (accountId == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản đích") }
            return
        }
        val amount = state.parsedAmount
        if (amount == null || amount < DepositUiState.MIN_DEPOSIT_AMOUNT) {
            _uiState.update { it.copy(errorMessage = "Số tiền nạp tối thiểu là 10.000 đồng") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                if (securityRepository?.observeSettings(session.userId)?.firstOrNull()?.isEmergencyLocked == true) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = "Tài khoản đang ở chế độ Khóa Khẩn Cấp. Vui lòng mở khóa trước khi nạp tiền.",
                        )
                    }
                    return@launch
                }
                if (state.selectedGateway == PaymentGateway.STRIPE) {
                    cardRepository?.checkOnlinePaymentAllowed(session.userId)?.onFailure { err ->
                        _uiState.update {
                            it.copy(isSubmitting = false, errorMessage = err.message ?: "Thanh toán trực tuyến đang tắt")
                        }
                        return@launch
                    }
                    cardRepository?.checkInternationalPaymentAllowed(session.userId)?.onFailure { err ->
                        _uiState.update {
                            it.copy(isSubmitting = false, errorMessage = err.message ?: "Thanh toán quốc tế đang tắt")
                        }
                        return@launch
                    }
                }
                val key = idempotencyKey ?: UUID.randomUUID().toString().also { idempotencyKey = it }
                val result = transactionService.executeDeposit(
                    accountId = accountId,
                    amount = amount,
                    idempotencyKey = key,
                    session = session,
                )
                result
                    .onSuccess { tx ->
                        idempotencyKey = null
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                successMessage = "Nạp tiền thành công qua ${state.selectedGateway.displayName}! Mã giao dịch #${tx.transactionId}",
                                amountInput = "",
                                note = "",
                            )
                        }
                        refreshBalances(session)
                    }
                    .onFailure { throwable ->
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                errorMessage = throwable.toDomainError().message ?: "Nạp tiền thất bại",
                            )
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = e.toDomainError().message ?: "Nạp tiền thất bại")
                }
            }
        }
    }

    private suspend fun refreshBalances(session: UserSession) {
        try {
            val accounts = accountRepository.getAccountsByUserIdSync(session.userId)
                .filter { it.status == "ACTIVE" }
            _uiState.update { state ->
                val selected = state.selectedAccountId
                    ?.takeIf { id -> accounts.any { it.id == id } }
                    ?: accounts.firstOrNull()?.id
                state.copy(accounts = accounts, selectedAccountId = selected)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    private fun resetIdempotency() {
        idempotencyKey = null
    }
}
