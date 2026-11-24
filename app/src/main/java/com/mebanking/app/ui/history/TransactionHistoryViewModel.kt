package com.mebanking.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.local.entity.TransactionEntity
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.TransactionRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.TransactionType
import com.mebanking.app.domain.model.toDomainError
import com.mebanking.app.domain.service.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class TransactionFilter(val label: String) {
    ALL("Tất cả"),
    TRANSFERS("Chuyển tiền"),
    DEPOSITS("Nạp tiền"),
    WITHDRAWALS("Rút tiền"),
    BILLS("Hóa đơn"),
}

data class TransactionHistoryUiState(
    val isLoading: Boolean = true,
    val accounts: List<Account> = emptyList(),
    val selectedAccountId: Long? = null,
    val selectedFilter: TransactionFilter = TransactionFilter.ALL,
    val searchQuery: String = "",
    val allTransactions: List<TransactionEntity> = emptyList(),
    val errorMessage: String? = null,
) {
    val filteredTransactions: List<TransactionEntity>
        get() {
            var list = allTransactions
            if (selectedAccountId != null) {
                list = list.filter { it.fromAccountId == selectedAccountId || it.toAccountId == selectedAccountId }
            }
            list = when (selectedFilter) {
                TransactionFilter.ALL -> list
                TransactionFilter.TRANSFERS -> list.filter {
                    it.type == TransactionType.INTERNAL_TRANSFER || it.type == TransactionType.INTERBANK_TRANSFER
                }
                TransactionFilter.DEPOSITS -> list.filter { it.type == TransactionType.DEPOSIT }
                TransactionFilter.WITHDRAWALS -> list.filter { it.type == TransactionType.WITHDRAWAL }
                TransactionFilter.BILLS -> list.filter { it.type == TransactionType.BILL_PAYMENT }
            }
            if (searchQuery.isNotBlank()) {
                val q = searchQuery.trim().lowercase()
                list = list.filter { tx ->
                    (tx.note?.lowercase()?.contains(q) == true) ||
                    (tx.toAccountNo?.lowercase()?.contains(q) == true) ||
                    tx.amount.toString().contains(q) ||
                    tx.id.toString().contains(q) ||
                    (tx.fromAccountId?.toString()?.contains(q) == true) ||
                    (tx.toAccountId?.toString()?.contains(q) == true)
                }
            }
            return list
        }

    val totalIncome: Long
        get() {
            val userAccountIds = accounts.map { it.id }.toSet()
            return filteredTransactions
                .filter { tx ->
                    tx.type == TransactionType.DEPOSIT ||
                        (tx.toAccountId != null && tx.toAccountId in userAccountIds && tx.fromAccountId !in userAccountIds)
                }
                .sumOf { it.amount }
        }

    val totalExpense: Long
        get() {
            val userAccountIds = accounts.map { it.id }.toSet()
            return filteredTransactions
                .filter { tx ->
                    tx.type == TransactionType.WITHDRAWAL ||
                        tx.type == TransactionType.BILL_PAYMENT ||
                        (tx.fromAccountId in userAccountIds && (tx.toAccountId == null || tx.toAccountId !in userAccountIds))
                }
                .sumOf { it.amount }
        }
}

class TransactionHistoryViewModel(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionHistoryUiState())
    val uiState: StateFlow<TransactionHistoryUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null

    init {
        loadData()
    }

    fun loadData() {
        val session = sessionManager.currentSession
        if (session == null) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Phiên đăng nhập đã hết hạn") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val accounts = accountRepository.getAccountsByUserIdSync(session.userId)
                _uiState.update { it.copy(accounts = accounts) }

                observeJob?.cancel()
                observeJob = viewModelScope.launch {
                    transactionRepository.getTransactionsForUser(session.userId)
                        .catch { e ->
                            _uiState.update {
                                it.copy(isLoading = false, errorMessage = e.toDomainError().message)
                            }
                        }
                        .collect { transactions ->
                            _uiState.update {
                                it.copy(isLoading = false, allTransactions = transactions, errorMessage = null)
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

    fun onAccountFilterSelected(accountId: Long?) {
        _uiState.update { it.copy(selectedAccountId = accountId) }
    }

    fun onFilterSelected(filter: TransactionFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }
}
