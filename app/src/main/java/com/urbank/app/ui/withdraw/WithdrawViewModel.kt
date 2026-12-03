package com.urbank.app.ui.withdraw

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.data.repository.CardRepository
import com.urbank.app.data.repository.SecurityRepository
import com.urbank.app.data.repository.TransactionRepository
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.UserSession
import com.urbank.app.domain.model.UserState
import com.urbank.app.domain.model.toDomainError
import com.urbank.app.domain.service.OtpService
import com.urbank.app.domain.service.SessionManager
import com.urbank.app.domain.service.TransactionService
import com.urbank.app.ui.common.CoreBankingAuthSupport
import com.urbank.app.ui.common.TransactionReceipt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class WithdrawUiState(
    val isLoading: Boolean = true,
    val accounts: List<Account> = emptyList(),
    val selectedAccountId: Long? = null,
    val amountInput: String = "",
    val note: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isAtmMode: Boolean = true,
    val atmCode: String? = null,
    val atmExpiresAt: Long? = null,
    val isAtmCodeActive: Boolean = false,
    val counterCode: String? = null,
    val counterExpiresAt: Long? = null,
    val isCounterTicketActive: Boolean = false,
    val showOtpDialog: Boolean = false,
    val simulatedOtpCode: String = "123456",
    val isVerifyingOtp: Boolean = false,
    val otpErrorMessage: String? = null,
    val showFaceDialog: Boolean = false,
    val isVerifyingFace: Boolean = false,
    val faceErrorMessage: String? = null,
    val faceReasonMessage: String? = null,
    val pendingAmount: Long = 0L,
    val completedReceipt: TransactionReceipt? = null,
) {
    val selectedAccount: Account?
        get() = accounts.firstOrNull { it.id == selectedAccountId }

    val parsedAmount: Long?
        get() = amountInput.toLongOrNull()

    val exceedsBalance: Boolean
        get() {
            val amount = parsedAmount ?: return false
            val balance = selectedAccount?.balance ?: return false
            return amount > balance
        }

    val canSubmit: Boolean
        get() = !isSubmitting &&
            selectedAccountId != null &&
            (parsedAmount ?: 0L) > 0L &&
            !exceedsBalance

    val hasActiveVoucher: Boolean
        get() = (isAtmMode && isAtmCodeActive && atmCode != null) ||
            (!isAtmMode && isCounterTicketActive && counterCode != null)

    companion object {
        const val MIN_WITHDRAW_AMOUNT = 10_000L
    }
}

class WithdrawViewModel(
    private val transactionService: TransactionService,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
    private val securityRepository: SecurityRepository? = null,
    private val otpService: OtpService? = null,
    private val transactionRepository: TransactionRepository? = null,
    private val cardRepository: CardRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(WithdrawUiState())
    val uiState: StateFlow<WithdrawUiState> = _uiState.asStateFlow()

    private var idempotencyKey: String? = null
    private var activeCounterTicket: com.urbank.app.domain.model.CounterWithdrawalTicket? = null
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
                    .filter { it.status == "ACTIVE" && it.accountType != com.urbank.app.domain.model.AccountType.MORTGAGE }
                _uiState.update { state ->
                    val selected = preferredAccountId
                        ?.takeIf { id -> accounts.any { it.id == id } }
                        ?: state.selectedAccountId
                            ?.takeIf { id -> accounts.any { it.id == id } }
                        ?: accounts.firstOrNull()?.id
                    state.copy(isLoading = false, accounts = accounts, selectedAccountId = selected)
                }
                if (securityRepository != null) {
                    launch {
                        securityRepository.observeCounterWithdrawals(session.userId).collect { tickets ->
                            val pendingTicket = tickets.firstOrNull { it.status == "PENDING" }
                            activeCounterTicket = pendingTicket
                            _uiState.update { state ->
                                if (pendingTicket != null) {
                                    state.copy(
                                        counterCode = pendingTicket.ticketCode,
                                        counterExpiresAt = pendingTicket.createdAt + 60 * 60 * 1000L,
                                        isCounterTicketActive = true,
                                        amountInput = if (state.amountInput.isBlank()) pendingTicket.amount.toString() else state.amountInput,
                                    )
                                } else {
                                    state.copy(
                                        counterCode = null,
                                        counterExpiresAt = null,
                                        isCounterTicketActive = false,
                                    )
                                }
                            }
                        }
                    }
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

    fun onNoteChanged(value: String) {
        resetIdempotency()
        _uiState.update { it.copy(note = value.take(120)) }
    }

    fun setAtmMode(isAtm: Boolean) {
        _uiState.update { it.copy(isAtmMode = isAtm, errorMessage = null) }
    }

    fun generateAtmCode() {
        val state = _uiState.value
        val amount = state.parsedAmount
        if (amount == null || amount < WithdrawUiState.MIN_WITHDRAW_AMOUNT) {
            _uiState.update { it.copy(errorMessage = "Số tiền rút tối thiểu là 10.000 đồng") }
            return
        }
        val account = state.selectedAccount
        if (account != null && amount > account.balance) {
            _uiState.update { it.copy(errorMessage = "Số dư không đủ để tạo mã rút tiền ATM") }
            return
        }

        val randomCode = (100000..999999).random().toString()
        val formattedCode = "${randomCode.take(3)} ${randomCode.takeLast(3)}"
        val expiresAt = System.currentTimeMillis() + 15 * 60 * 1000L

        _uiState.update {
            it.copy(
                atmCode = formattedCode,
                atmExpiresAt = expiresAt,
                isAtmCodeActive = true,
                errorMessage = null,
                successMessage = "Mã rút tiền ATM đã sẵn sàng! Có hiệu lực trong 15 phút.",
            )
        }
    }

    fun initiateAtmAutoWithdrawal() {
        val session = sessionManager.currentSession
        val accountId = _uiState.value.selectedAccountId
        viewModelScope.launch {
            if (session != null) {
                if (securityRepository?.observeSettings(session.userId)?.firstOrNull()?.isEmergencyLocked == true) {
                    _uiState.update {
                        it.copy(errorMessage = "Tài khoản đang bị tạm khóa. Vui lòng mở khóa trước khi tạo mã rút tiền.")
                    }
                    return@launch
                }
                if (accountId != null) {
                    cardRepository?.checkAccountCardActive(session.userId, accountId)?.onFailure { err ->
                        _uiState.update {
                            it.copy(errorMessage = err.message ?: "Thẻ liên kết với tài khoản đang tạm khóa")
                        }
                        return@launch
                    }
                }
            }
            generateAtmCode()
        }
    }

    fun cancelAtmCode() {
        _uiState.update {
            it.copy(
                atmCode = null,
                atmExpiresAt = null,
                isAtmCodeActive = false,
                errorMessage = null,
                successMessage = "Đã hủy mã rút tiền ATM.",
            )
        }
    }

    fun generateCounterTicket() {
        val state = _uiState.value
        val session = sessionManager.currentSession
        if (session == null) {
            _uiState.update { it.copy(errorMessage = "Phiên đăng nhập đã hết hạn") }
            return
        }
        val amount = state.parsedAmount
        if (amount == null || amount < WithdrawUiState.MIN_WITHDRAW_AMOUNT) {
            _uiState.update { it.copy(errorMessage = "Số tiền rút tối thiểu là 10.000 đồng") }
            return
        }
        val account = state.selectedAccount
        if (account == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản nguồn") }
            return
        }
        if (amount > account.balance) {
            _uiState.update { it.copy(errorMessage = "Số dư không đủ để lập phiếu rút tiền tại quầy") }
            return
        }

        viewModelScope.launch {
            if (securityRepository?.observeSettings(session.userId)?.firstOrNull()?.isEmergencyLocked == true) {
                _uiState.update {
                    it.copy(
                        errorMessage = "Tài khoản đang ở chế độ Khóa tài khoản. Vui lòng mở khóa trước khi lập phiếu rút tiền.",
                    )
                }
                return@launch
            }
            val ticketCode = "UR-CNT-${(100000..999999).random()}"
            val now = System.currentTimeMillis()
            val expiresAt = now + 60 * 60 * 1000L
            val ticket = com.urbank.app.domain.model.CounterWithdrawalTicket(
                ticketCode = ticketCode,
                userId = session.userId,
                accountId = account.id,
                accountNumber = account.accountNumber,
                customerName = session.fullName.ifBlank { UserState.DEFAULT_HOLDER_NAME },
                branchName = "Quầy giao dịch UrBank",
                amount = amount,
                status = "PENDING",
                createdAt = now,
            )
            securityRepository?.saveCounterWithdrawalTicket(ticket)
            _uiState.update {
                it.copy(
                    counterCode = ticketCode,
                    counterExpiresAt = expiresAt,
                    isCounterTicketActive = true,
                    errorMessage = null,
                    successMessage = "Đã gửi lệnh rút tiền tại quầy ($ticketCode) đến Giao dịch viên. Số dư CHƯA bị trừ.",
                )
            }
        }
    }

    fun cancelCounterTicket() {
        val currentTicket = activeCounterTicket
        if (currentTicket != null && securityRepository != null) {
            viewModelScope.launch {
                securityRepository.saveCounterWithdrawalTicket(currentTicket.copy(status = "CANCELLED"))
            }
        }
        activeCounterTicket = null
        _uiState.update {
            it.copy(
                counterCode = null,
                counterExpiresAt = null,
                isCounterTicketActive = false,
                errorMessage = null,
                successMessage = "Đã hủy phiếu hẹn rút tiền tại quầy.",
            )
        }
    }

    fun requestAuthAndSubmit() {
        val state = _uiState.value
        if (state.isSubmitting) return
        val session = sessionManager.currentSession
        if (session == null) {
            _uiState.update { it.copy(errorMessage = "Phiên đăng nhập đã hết hạn") }
            return
        }
        val accountId = state.selectedAccountId
        if (accountId == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản nguồn") }
            return
        }
        val amount = state.parsedAmount
        if (amount == null || amount < WithdrawUiState.MIN_WITHDRAW_AMOUNT) {
            _uiState.update { it.copy(errorMessage = "Số tiền rút tối thiểu là 10.000 đồng") }
            return
        }
        val account = state.selectedAccount
        if (account != null && amount > account.balance) {
            _uiState.update { it.copy(errorMessage = "Số dư không đủ để rút tiền") }
            return
        }

        viewModelScope.launch {
            cardRepository?.checkAccountCardActive(session.userId, accountId)?.onFailure { err ->
                _uiState.update {
                    it.copy(errorMessage = err.message ?: "Thẻ liên kết với tài khoản đang tạm khóa")
                }
                return@launch
            }
            val challenge = CoreBankingAuthSupport.evaluateAuthChallenge(
                userId = session.userId,
                amount = amount,
                accounts = state.accounts,
                otpService = otpService,
                securityRepository = securityRepository,
                transactionRepository = transactionRepository,
            )
            if (challenge.requiresAuth) {
                _uiState.update {
                    it.copy(
                        pendingAmount = amount,
                        simulatedOtpCode = challenge.simulatedOtpCode,
                        showFaceDialog = challenge.requiresBiometricFirst,
                        showOtpDialog = !challenge.requiresBiometricFirst,
                        faceReasonMessage = challenge.reasonText,
                        otpErrorMessage = null,
                        faceErrorMessage = null,
                    )
                }
            } else {
                submit()
            }
        }
    }

    fun onVerifyOtp(code: String) {
        val session = sessionManager.currentSession ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingOtp = true, otpErrorMessage = null) }
            if (CoreBankingAuthSupport.verifySmartOtpOrPin(session.userId, code, otpService, securityRepository)) {
                _uiState.update { it.copy(isVerifyingOtp = false, showOtpDialog = false) }
                submit()
            } else {
                _uiState.update {
                    it.copy(
                        isVerifyingOtp = false,
                        otpErrorMessage = "Mã PIN Smart OTP không chính xác hoặc đã hết hạn",
                    )
                }
            }
        }
    }

    fun onVerifyFaceWithPin(code: String) {
        val session = sessionManager.currentSession ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingFace = true, faceErrorMessage = null, otpErrorMessage = null) }
            if (CoreBankingAuthSupport.verifySmartOtpOrPin(session.userId, code, otpService, securityRepository)) {
                _uiState.update { it.copy(isVerifyingFace = false, showFaceDialog = false) }
                submit()
            } else {
                _uiState.update {
                    it.copy(
                        isVerifyingFace = false,
                        otpErrorMessage = "Mã PIN Smart OTP không chính xác hoặc đã hết hạn",
                    )
                }
            }
        }
    }

    fun onResendOtp() {
        val session = sessionManager.currentSession ?: return
        viewModelScope.launch {
            CoreBankingAuthSupport.resendOtp(session.userId, otpService)?.let { code ->
                _uiState.update { it.copy(simulatedOtpCode = code, otpErrorMessage = null) }
            }
        }
    }

    fun dismissOtpDialog() {
        _uiState.update { it.copy(showOtpDialog = false, isVerifyingOtp = false, otpErrorMessage = null) }
    }

    fun dismissFaceDialog() {
        _uiState.update { it.copy(showFaceDialog = false, isVerifyingFace = false, faceErrorMessage = null, otpErrorMessage = null) }
    }

    fun dismissReceipt() {
        _uiState.update { it.copy(completedReceipt = null) }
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
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản nguồn") }
            return
        }
        val amount = state.parsedAmount
        if (amount == null || amount < WithdrawUiState.MIN_WITHDRAW_AMOUNT) {
            _uiState.update { it.copy(errorMessage = "Số tiền rút tối thiểu là 10.000 đồng") }
            return
        }
        val account = state.selectedAccount
        if (account != null && amount > account.balance) {
            _uiState.update { it.copy(errorMessage = "Số dư không đủ để rút tiền") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                if (securityRepository?.observeSettings(session.userId)?.firstOrNull()?.isEmergencyLocked == true) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = "Tài khoản đang ở chế độ Khóa Khẩn Cấp (Panic Freeze). Vui lòng mở khóa tại Trung tâm Bảo mật VIP trước khi rút tiền.",
                        )
                    }
                    return@launch
                }
                cardRepository?.checkAccountCardActive(session.userId, accountId)?.onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Thẻ liên kết với tài khoản đang tạm khóa",
                        )
                    }
                    return@launch
                }
                val key = idempotencyKey ?: UUID.randomUUID().toString().also { idempotencyKey = it }
                val result = transactionService.executeWithdrawal(
                    accountId = accountId,
                    amount = amount,
                    idempotencyKey = key,
                    session = session,
                )
                result
                    .onSuccess { tx ->
                        idempotencyKey = null
                        val receipt = TransactionReceipt(
                            transactionId = tx.transactionId,
                            amount = amount,
                            transactionType = if (state.isAtmMode) "Rút tiền ATM không thẻ" else "Rút tiền tại quầy",
                            fromAccountNumber = account?.accountNumber.orEmpty(),
                            fromAccountName = session.fullName.ifBlank { UserState.DEFAULT_HOLDER_NAME },
                            toAccountNumber = if (state.isAtmMode) (state.atmCode ?: "ATM UrBank") else (state.counterCode ?: "Quầy UrBank"),
                            toAccountName = if (state.isAtmMode) "Cây ATM UrBank 24/7" else "Quầy giao dịch UrBank",
                            bankName = "UrBank • Cash Service",
                            timestamp = System.currentTimeMillis(),
                            note = state.note.ifBlank { "Rút tiền mặt ${if (state.isAtmMode) "ATM" else "Quầy"}" },
                        )
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                successMessage = "Rút tiền thành công! Mã giao dịch #${tx.transactionId}",
                                completedReceipt = receipt,
                                atmCode = null,
                                atmExpiresAt = null,
                                isAtmCodeActive = false,
                                counterCode = null,
                                counterExpiresAt = null,
                                isCounterTicketActive = false,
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
                                errorMessage = throwable.toDomainError().message ?: "Rút tiền thất bại",
                            )
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = e.toDomainError().message ?: "Rút tiền thất bại")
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
