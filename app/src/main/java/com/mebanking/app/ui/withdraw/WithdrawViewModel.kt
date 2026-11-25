package com.mebanking.app.ui.withdraw

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.SecurityRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.model.toDomainError
import com.mebanking.app.domain.service.SessionManager
import com.mebanking.app.domain.service.TransactionService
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
}

class WithdrawViewModel(
    private val transactionService: TransactionService,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
    private val securityRepository: SecurityRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(WithdrawUiState())
    val uiState: StateFlow<WithdrawUiState> = _uiState.asStateFlow()

    private var idempotencyKey: String? = null

    init {
        loadAccounts()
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
                    val selected = state.selectedAccountId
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
        onAmountChanged(amount.toString())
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
        if (amount == null || amount <= 0L) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập số tiền rút hợp lệ") }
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
        if (amount == null || amount <= 0L) {
            _uiState.update { it.copy(errorMessage = "Số tiền rút phải lớn hơn 0") }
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
                            errorMessage = "🚨 Tài khoản đang ở chế độ Khóa Khẩn Cấp (Panic Freeze). Vui lòng mở khóa tại Trung tâm Bảo mật VIP trước khi rút tiền.",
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
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                successMessage = "Rút tiền thành công! Mã giao dịch #${tx.transactionId}",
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
