package com.urbank.app.ui.qr

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.data.repository.SecurityRepository
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.service.SessionManager
import com.urbank.app.domain.util.VietQrPayload
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MyQrUiState(
    val isLoading: Boolean = true,
    val fullName: String = "",
    val accounts: List<Account> = emptyList(),
    val selectedAccountId: Long? = null,
    val requestedAmountInput: String = "",
    val accountAlias: String? = null,
    val useAliasMode: Boolean = false,
    val copiedMessage: String? = null,
) {
    val selectedAccount: Account?
        get() = accounts.firstOrNull { it.id == selectedAccountId }

    val displayIdentifier: String
        get() = if (useAliasMode && !accountAlias.isNullOrBlank()) {
            "@$accountAlias"
        } else {
            selectedAccount?.accountNumber.orEmpty()
        }

    /** Standard NAPAS/VietQR EMVCo payload for the selected account. */
    val qrPayload: String
        get() {
            val acc = selectedAccount?.accountNumber ?: return ""
            val amount = requestedAmountInput.toLongOrNull()?.takeIf { it > 0L }
            val purposeText = if (useAliasMode && !accountAlias.isNullOrBlank()) {
                "Alias $accountAlias"
            } else {
                null
            }
            return runCatching {
                VietQrPayload.build(accountNumber = acc, amount = amount, purpose = purposeText)
            }.getOrDefault("")
        }
}

class MyQrViewModel(
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
    private val securityRepository: SecurityRepository? = null,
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
                    .filter { it.status == "ACTIVE" && it.accountType == AccountType.CHECKING }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        fullName = session.fullName,
                        accounts = accounts,
                        selectedAccountId = accounts.firstOrNull()?.id,
                    )
                }
                if (securityRepository != null) {
                    launch {
                        securityRepository.observeSettings(session.userId)
                            .catch { /* optional alias feed */ }
                            .collect { settings ->
                                _uiState.update { cur ->
                                    cur.copy(accountAlias = settings.accountAlias?.takeIf { it.isNotBlank() })
                                }
                            }
                    }
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onToggleAliasMode(useAlias: Boolean) {
        _uiState.update { it.copy(useAliasMode = useAlias && !it.accountAlias.isNullOrBlank()) }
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
