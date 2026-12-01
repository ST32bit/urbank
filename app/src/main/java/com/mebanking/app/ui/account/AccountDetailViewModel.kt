package com.mebanking.app.ui.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.local.dao.UserDao
import com.mebanking.app.data.repository.SecurityRepository
import com.mebanking.app.data.repository.TransactionRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.model.MortgageAccountDetails
import com.mebanking.app.domain.model.SessionState
import com.mebanking.app.domain.model.TransactionType
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.model.UserState
import com.mebanking.app.domain.model.toDomainError
import com.mebanking.app.domain.service.AccountService
import com.mebanking.app.domain.service.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AccountDetailUiState(
    val isLoading: Boolean = true,
    val account: Account? = null,
    val mortgageDetails: MortgageAccountDetails? = null,
    val savingProfit: Long? = null,
    val formulaNotice: String? = null,
    val errorMessage: String? = null,
    val accountHolderName: String = UserState.DEFAULT_HOLDER_NAME,
    val dailyTransferLimitVnd: Long = UserState.DEFAULT_DAILY_LIMIT_VND,
    val monthlyIncomeVnd: Long? = null,
    val monthlyExpenseVnd: Long? = null,
)

/**
 * State holder for a single account detail screen.
 *
 * Mortgage schedule fields come straight from the persisted account. Saving
 * profit is requested from [AccountService] but remains blocked while the
 * formula is unapproved, so the UI only ever shows the blocked notice instead
 * of a locally invented calculation.
 */
class AccountDetailViewModel(
    private val accountService: AccountService,
    private val sessionManager: SessionManager,
    private val transactionRepository: TransactionRepository? = null,
    private val securityRepository: SecurityRepository? = null,
    private val userDao: UserDao? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AccountDetailUiState())
    val uiState: StateFlow<AccountDetailUiState> = _uiState.asStateFlow()

    private var metadataJob: Job? = null

    fun load(accountId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, formulaNotice = null) }
            val session = sessionManager.currentSession
            if (session == null) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Phiên đăng nhập đã hết hạn")
                }
                return@launch
            }

            _uiState.update {
                it.copy(
                    accountHolderName = session.fullName.trim().ifBlank { UserState.DEFAULT_HOLDER_NAME },
                )
            }
            observeUserAndCashflow(session)

            try {
                accountService.getAccountById(accountId, session)
                    .onSuccess { account ->
                        val mortgage = if (account.accountType == AccountType.MORTGAGE) {
                            accountService.getMortgageDetails(accountId, session).getOrNull()
                        } else {
                            null
                        }
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                account = account,
                                mortgageDetails = mortgage,
                                errorMessage = null,
                            )
                        }
                        loadSavingProfit(accountId, account, session)
                    }
                    .onFailure { throwable ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                account = null,
                                errorMessage = throwable.toDomainError().message ?: "Không tải được tài khoản",
                            )
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.toDomainError().message ?: "Không tải được tài khoản",
                    )
                }
            }
        }
    }

    private fun observeUserAndCashflow(session: UserSession) {
        metadataJob?.cancel()
        metadataJob = viewModelScope.launch {
            launch {
                sessionManager.sessionState.collect { state ->
                    if (state is SessionState.Authenticated && state.user.fullName.isNotBlank()) {
                        _uiState.update { it.copy(accountHolderName = state.user.fullName) }
                    }
                }
            }
            launch {
                try {
                    userDao?.getById(session.userId)?.let { user ->
                        if (user.fullName.isNotBlank()) {
                            _uiState.update { it.copy(accountHolderName = user.fullName) }
                        }
                    }
                } catch (_: Exception) {
                }
            }
            if (securityRepository != null) {
                launch {
                    securityRepository.observeLimits(session.userId)
                        .catch { /* keep default limit */ }
                        .collect { limits ->
                            _uiState.update { it.copy(dailyTransferLimitVnd = limits.dailyTransferLimit) }
                        }
                }
            }
            if (transactionRepository != null) {
                launch {
                    val userAccountIds = runCatching {
                        accountService.observeAccounts(session).firstOrNull()
                    }.getOrNull()?.map { it.id }?.toSet().orEmpty()
                    transactionRepository.getTransactionsForUser(session.userId)
                        .catch { /* keep null to fall back cleanly */ }
                        .collect { txs ->
                            val totalIncome = txs
                                .filter { tx ->
                                    tx.type == TransactionType.DEPOSIT ||
                                        (tx.toAccountId != null && tx.toAccountId in userAccountIds && tx.fromAccountId !in userAccountIds)
                                }
                                .sumOf { it.amount }
                            val totalExpense = txs
                                .filter { tx ->
                                    val isUserSource = tx.fromAccountId != null && tx.fromAccountId in userAccountIds
                                    val isUserDestination = tx.toAccountId != null && tx.toAccountId in userAccountIds
                                    tx.type == TransactionType.WITHDRAWAL ||
                                        tx.type == TransactionType.BILL_PAYMENT ||
                                        tx.type == TransactionType.INTERBANK_TRANSFER ||
                                        (isUserSource && !isUserDestination)
                                }
                                .sumOf { it.amount }
                            _uiState.update {
                                it.copy(
                                    monthlyIncomeVnd = totalIncome,
                                    monthlyExpenseVnd = totalExpense,
                                )
                            }
                        }
                }
            }
        }
    }

    private suspend fun loadSavingProfit(
        accountId: Long,
        account: Account,
        session: UserSession,
    ) {
        if (account.accountType != AccountType.SAVING) return
        try {
            accountService.calculateMonthlySavingProfit(accountId, session)
                .onSuccess { profit ->
                    _uiState.update { it.copy(savingProfit = profit, formulaNotice = null) }
                }
                .onFailure { throwable ->
                    val error = throwable.toDomainError()
                    _uiState.update {
                        it.copy(
                            savingProfit = null,
                            formulaNotice = if (error is DomainError.UnapprovedFormula) {
                                error.message
                            } else {
                                error.message ?: "Không thể tính lợi nhuận tiết kiệm"
                            },
                        )
                    }
                }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiState.update {
                it.copy(formulaNotice = e.toDomainError().message)
            }
        }
    }
}
