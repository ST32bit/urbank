package com.mebanking.app.ui.transfer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.TransferRequest
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.model.toDomainError
import com.mebanking.app.domain.service.DefaultTransactionAuthenticationPolicy
import com.mebanking.app.domain.service.OtpService
import com.mebanking.app.domain.service.SessionManager
import com.mebanking.app.domain.service.TransactionService
import com.mebanking.app.ui.common.TransactionReceipt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class TransferUiState(
    val isLoading: Boolean = true,
    val accounts: List<Account> = emptyList(),
    val selectedFromAccountId: Long? = null,
    val toAccountNumber: String = "",
    val amountInput: String = "",
    val note: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,

    // 2FA Security states
    val showOtpDialog: Boolean = false,
    val simulatedOtpCode: String = "",
    val isVerifyingOtp: Boolean = false,
    val otpErrorMessage: String? = null,

    val showFaceDialog: Boolean = false,
    val isVerifyingFace: Boolean = false,
    val faceErrorMessage: String? = null,

    // Receipt and QR states
    val completedReceipt: TransactionReceipt? = null,
    val showQrScanner: Boolean = false,
) {
    val selectedFromAccount: Account?
        get() = accounts.firstOrNull { it.id == selectedFromAccountId }

    val parsedAmount: Long?
        get() = amountInput.toLongOrNull()

    val canSubmit: Boolean
        get() = !isSubmitting &&
            selectedFromAccountId != null &&
            toAccountNumber.isNotBlank() &&
            (parsedAmount ?: 0L) > 0L
}

/**
 * ViewModel for the internal transfer flow.
 *
 * Business validation stays in [TransactionService]; this ViewModel only
 * performs form-level validation, generates the idempotency key and maps the
 * domain result into UI state. Repeated taps reuse the same idempotency key
 * until the form changes, so a double confirmation cannot debit twice.
 */
class TransferViewModel(
    private val transactionService: TransactionService,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
    private val otpService: OtpService? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransferUiState())
    val uiState: StateFlow<TransferUiState> = _uiState.asStateFlow()

    private var idempotencyKey: String? = null

    init {
        loadAccounts()
    }

    fun loadAccounts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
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
                    val selected = state.selectedFromAccountId
                        ?.takeIf { id -> accounts.any { account -> account.id == id } }
                        ?: accounts.firstOrNull()?.id
                    state.copy(isLoading = false, accounts = accounts, selectedFromAccountId = selected)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.toDomainError().message) }
            }
        }
    }

    fun onFromAccountSelected(accountId: Long) {
        resetIdempotency()
        _uiState.update { it.copy(selectedFromAccountId = accountId, errorMessage = null, successMessage = null) }
    }

    fun onToAccountNumberChanged(value: String) {
        resetIdempotency()
        _uiState.update { it.copy(toAccountNumber = value, errorMessage = null, successMessage = null) }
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

    fun onNoteChanged(value: String) {
        resetIdempotency()
        _uiState.update { it.copy(note = value.take(120)) }
    }

    /**
     * Entry point from the UI to start a transfer.
     * Enforces the 2FA Orchestrator:
     * - If amount <= 10,000,000 VND: requires OTP Challenge Dialog.
     * - If amount > 10,000,000 VND: requires Biometric Face Verification Dialog.
     */
    fun initiateTransfer() {
        val state = _uiState.value
        if (state.isSubmitting) return

        val session = sessionManager.currentSession
        if (session == null) {
            _uiState.update { it.copy(errorMessage = "Phiên đăng nhập đã hết hạn") }
            return
        }
        val fromAccountId = state.selectedFromAccountId
        if (fromAccountId == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản nguồn") }
            return
        }
        val amount = state.parsedAmount
        if (amount == null || amount <= 0L) {
            _uiState.update { it.copy(errorMessage = "Số tiền chuyển phải lớn hơn 0") }
            return
        }
        if (state.toAccountNumber.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập số tài khoản đích") }
            return
        }

        // Branch authorization by threshold
        if (amount > DefaultTransactionAuthenticationPolicy.HIGH_VALUE_THRESHOLD) {
            _uiState.update { it.copy(showFaceDialog = true, faceErrorMessage = null) }
        } else {
            val otp = otpService
            if (otp != null) {
                viewModelScope.launch {
                    val challengeResult = otp.generateOtp(session.userId)
                    challengeResult
                        .onSuccess { challenge ->
                            _uiState.update {
                                it.copy(
                                    showOtpDialog = true,
                                    simulatedOtpCode = challenge.code,
                                    otpErrorMessage = null,
                                )
                            }
                        }
                        .onFailure { err ->
                            _uiState.update { it.copy(errorMessage = err.toDomainError().message) }
                        }
                }
            } else {
                submit()
            }
        }
    }

    fun onVerifyOtp(code: String) {
        val session = sessionManager.currentSession ?: return
        val otp = otpService ?: run {
            _uiState.update { it.copy(showOtpDialog = false) }
            submit()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingOtp = true, otpErrorMessage = null) }
            val verifyResult = otp.verifyOtp(session.userId, code)
            verifyResult
                .onSuccess {
                    _uiState.update { it.copy(isVerifyingOtp = false, showOtpDialog = false) }
                    val key = idempotencyKey ?: UUID.randomUUID().toString().also { idempotencyKey = it }
                    transactionService.authenticationPolicy.preAuthorize(key)
                    submit()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isVerifyingOtp = false,
                            otpErrorMessage = err.toDomainError().message ?: "Mã OTP không chính xác",
                        )
                    }
                }
        }
    }

    fun onResendOtp() {
        val session = sessionManager.currentSession ?: return
        val otp = otpService ?: return
        viewModelScope.launch {
            val challenge = otp.generateOtp(session.userId).getOrNull()
            if (challenge != null) {
                _uiState.update {
                    it.copy(
                        simulatedOtpCode = challenge.code,
                        otpErrorMessage = null,
                    )
                }
            }
        }
    }

    fun onDismissOtpDialog() {
        _uiState.update { it.copy(showOtpDialog = false, otpErrorMessage = null) }
    }

    fun onVerifyFace() {
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingFace = true, faceErrorMessage = null) }
            val key = idempotencyKey ?: UUID.randomUUID().toString().also { idempotencyKey = it }
            transactionService.authenticationPolicy.preAuthorize(key)
            _uiState.update { it.copy(isVerifyingFace = false, showFaceDialog = false) }
            submit()
        }
    }

    fun onDismissFaceDialog() {
        _uiState.update { it.copy(showFaceDialog = false, faceErrorMessage = null) }
    }

    fun onDismissReceipt() {
        _uiState.update { it.copy(completedReceipt = null) }
    }

    fun onShowQrScanner(show: Boolean) {
        _uiState.update { it.copy(showQrScanner = show) }
    }

    fun onApplyQrCode(accountNumber: String, amount: Long? = null, note: String? = null) {
        _uiState.update { state ->
            state.copy(
                toAccountNumber = accountNumber,
                amountInput = amount?.toString() ?: state.amountInput,
                note = note ?: state.note,
                showQrScanner = false,
                errorMessage = null,
            )
        }
    }

    fun submit() {
        val state = _uiState.value
        if (state.isSubmitting) return

        val session = sessionManager.currentSession
        if (session == null) {
            _uiState.update { it.copy(errorMessage = "Phiên đăng nhập đã hết hạn") }
            return
        }
        val fromAccountId = state.selectedFromAccountId
        if (fromAccountId == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản nguồn") }
            return
        }
        val amount = state.parsedAmount
        if (amount == null || amount <= 0L) {
            _uiState.update { it.copy(errorMessage = "Số tiền chuyển phải lớn hơn 0") }
            return
        }
        if (state.toAccountNumber.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập số tài khoản đích") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                val destination = accountRepository.getAccountByNumber(state.toAccountNumber.trim())
                if (destination == null) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = "Không tìm thấy tài khoản đích trong hệ thống MEbanking",
                        )
                    }
                    return@launch
                }

                val key = idempotencyKey ?: UUID.randomUUID().toString().also { idempotencyKey = it }
                val request = TransferRequest(
                    fromAccountId = fromAccountId,
                    toAccountId = destination.id,
                    amount = amount,
                    idempotencyKey = key,
                    note = state.note.trim().ifBlank { "Chuyển tiền nội bộ M.Ebanking" },
                )
                val result = transactionService.executeTransfer(request, session)
                result
                    .onSuccess { tx ->
                        idempotencyKey = null
                        val receipt = TransactionReceipt(
                            transactionId = tx.transactionId,
                            amount = amount,
                            transactionType = "Chuyển tiền nội bộ MEbanking",
                            fromAccountNumber = state.selectedFromAccount?.accountNumber ?: "",
                            fromAccountName = session.fullName,
                            toAccountNumber = destination.accountNumber,
                            toAccountName = destination.accountNumber,
                            bankName = "ME Banking",
                            timestamp = tx.timestamp,
                            note = request.note ?: "Chuyển tiền",
                        )
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                completedReceipt = receipt,
                                successMessage = "Chuyển khoản thành công. Mã giao dịch #${tx.transactionId}",
                                toAccountNumber = "",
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
                                errorMessage = throwable.toDomainError().message ?: "Chuyển khoản thất bại",
                            )
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = e.toDomainError().message ?: "Chuyển khoản thất bại")
                }
            }
        }
    }

    private suspend fun refreshBalances(session: UserSession) {
        try {
            val accounts = accountRepository.getAccountsByUserIdSync(session.userId)
                .filter { it.status == "ACTIVE" }
            _uiState.update { state ->
                val selected = state.selectedFromAccountId
                    ?.takeIf { id -> accounts.any { account -> account.id == id } }
                    ?: accounts.firstOrNull()?.id
                state.copy(accounts = accounts, selectedFromAccountId = selected)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Balance refresh is best-effort; the transaction already succeeded.
        }
    }

    private fun resetIdempotency() {
        idempotencyKey = null
    }
}
