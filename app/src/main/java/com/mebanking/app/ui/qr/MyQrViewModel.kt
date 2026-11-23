package com.mebanking.app.ui.qr

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.service.SessionManager
import com.mebanking.app.domain.util.VietQrPayload
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MyQrUiState(
    val isLoading: Boolean = true,
    val fullName: String = "",
    val accounts: List<Account> = emptyList(),
    val selectedAccountId: Long? = null,
    val requestedAmountInput: String = "",
    val copiedMessage: String? = null,
) {
    val selectedAccount: Account?
        get() = accounts.firstOrNull { it.id == selectedAccountId }

    /** Standard NAPAS/VietQR EMVCo payload for the selected account. */
    val qrPayload: String
        get() {
            val acc = selectedAccount?.accountNumber ?: return ""
            val amount = requestedAmountInput.toLongOrNull()?.takeIf { it > 0L }
            return runCatching {
                VietQrPayload.build(accountNumber = acc, amount = amount)
            }.getOrDefault("")
        }
}

class MyQrViewModel(
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyQrUiState())
    val uiState: StateFlow<MyQrUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val session = sessionManager.currentSession
            if (session != null) {
                val accounts = accountRepository.getAccountsByUserIdSync(session.userId)
                    .filter { it.status == "ACTIVE" }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        fullName = session.fullName,
                        accounts = accounts,
                        selectedAccountId = accounts.firstOrNull()?.id,
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onSelectAccount(accountId: Long) {
        _uiState.update { it.copy(selectedAccountId = accountId) }
    }

    fun onAmountInputChanged(amount: String) {
        _uiState.update { it.copy(requestedAmountInput = amount) }
    }

    fun onCopied(message: String) {
        _uiState.update { it.copy(copiedMessage = message) }
    }

    fun onDismissCopiedMessage() {
        _uiState.update { it.copy(copiedMessage = null) }
    }
}
