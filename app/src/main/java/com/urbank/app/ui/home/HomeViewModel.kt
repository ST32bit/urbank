package com.urbank.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.local.dao.UserDao
import com.urbank.app.data.local.entity.TransactionEntity
import com.urbank.app.data.remote.FirebaseCloudSyncService
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.data.repository.NotificationRepository
import com.urbank.app.data.repository.SavingsRepository
import com.urbank.app.data.repository.SecurityRepository
import com.urbank.app.data.repository.TransactionRepository
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.model.BankNotification
import com.urbank.app.domain.model.NotificationType
import com.urbank.app.domain.model.SessionState
import com.urbank.app.domain.model.TermDepositStatus
import com.urbank.app.domain.model.TransactionStatus
import com.urbank.app.domain.model.TransactionType
import com.urbank.app.domain.model.UserState
import com.urbank.app.domain.model.toDomainError
import com.urbank.app.domain.service.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: AccountRepository,
    private val sessionManager: SessionManager? = null,
    private val transactionRepository: TransactionRepository? = null,
    private val notificationRepository: NotificationRepository? = null,
    private val securityRepository: SecurityRepository? = null,
    private val userDao: UserDao? = null,
    private val savingsRepository: SavingsRepository? = null,
    private val cloudSyncService: FirebaseCloudSyncService? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var observationJob: Job? = null

    init {
        refresh()
        observeDashboardStreams()
    }

    private fun observeDashboardStreams() {
        val manager = sessionManager ?: return
        val userId = manager.currentSession?.userId ?: return
        val sessionName = manager.currentSession?.fullName?.trim()
            ?.ifBlank { UserState.DEFAULT_HOLDER_NAME }
            ?: UserState.DEFAULT_HOLDER_NAME
        _uiState.update { it.copy(userFullName = sessionName) }

        viewModelScope.launch {
            manager.sessionState.collect { state ->
                if (state is SessionState.Authenticated && state.user.fullName.isNotBlank()) {
                    _uiState.update { it.copy(userFullName = state.user.fullName) }
                }
            }
        }

        viewModelScope.launch {
            try {
                userDao?.getById(userId)?.let { entity ->
                    if (entity.fullName.isNotBlank()) {
                        _uiState.update { it.copy(userFullName = entity.fullName) }
                    }
                }
            } catch (_: Exception) {
            }
        }

        if (transactionRepository != null) {
            viewModelScope.launch {
                combine(
                    repository.observeAccountsByUserId(userId),
                    transactionRepository.getTransactionsForUser(userId),
                ) { domainAccounts, txs ->
                    val activeAccounts = domainAccounts.filter { !it.status.equals("PENDING_APPROVAL", ignoreCase = true) && !it.status.equals("REJECTED", ignoreCase = true) }
                    val pendingAccounts = domainAccounts.filter { it.status.equals("PENDING_APPROVAL", ignoreCase = true) }
                    val mappedAccounts = activeAccounts.map { acc -> acc.toLegacyAccount() }
                    val ownedIds = domainAccounts.map { it.id }.toSet()
                    val (expense, income) = computeMonthlyTotals(txs, ownedIds)
                    Triple(mappedAccounts to pendingAccounts, txs, expense to income)
                }
                    .catch { /* keep existing state */ }
                    .collect { (accountPair, txs, totals) ->
                        val (mappedAccounts, pendingAccounts) = accountPair
                        val (expense, income) = totals
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                accounts = mappedAccounts,
                                pendingApprovalAccounts = pendingAccounts,
                                recentTransactions = txs.take(5),
                                monthlyExpenseVnd = expense,
                                monthlyIncomeVnd = income,
                            )
                        }
                    }
            }
        }

        if (notificationRepository != null) {
            viewModelScope.launch {
                notificationRepository.observeUnreadCount(userId).collect { count ->
                    _uiState.update { it.copy(unreadNotificationCount = count) }
                }
            }
        }

        if (securityRepository != null) {
            viewModelScope.launch {
                securityRepository.observePrivacyShield(userId).collect { hidden ->
                    _uiState.update { it.copy(isPrivacyModeEnabled = hidden) }
                }
            }
            viewModelScope.launch {
                securityRepository.observeMonthlyBudget(userId).collect { budget ->
                    _uiState.update { it.copy(monthlyBudgetVnd = budget) }
                }
            }
        }

        if (savingsRepository != null) {
            val seededGoalBaselines = mapOf(
                "goal-japan" to 18_500_000L,
                "goal-iphone" to 28_000_000L,
                "goal-emergency" to 42_000_000L,
            )
            val seededDepositIds = setOf("td-1", "td-2")
            viewModelScope.launch {
                combine(
                    savingsRepository.observeTermDeposits(userId),
                    savingsRepository.observeSavingsGoals(userId),
                ) { deposits, goals ->
                    val newDepositsTotal = deposits
                        .filter { it.status == TermDepositStatus.ACTIVE && it.id !in seededDepositIds }
                        .sumOf { it.principalAmount }
                    val newGoalsDelta = goals.sumOf { goal ->
                        val base = seededGoalBaselines[goal.id] ?: 0L
                        (goal.currentAmount - base).coerceAtLeast(0L)
                    }
                    newDepositsTotal + newGoalsDelta
                }
                    .catch { /* keep existing */ }
                    .collect { extra ->
                        _uiState.update { it.copy(savingsExtraVnd = extra) }
                    }
            }
        }
    }

    fun togglePrivacyMode() {
        val next = !_uiState.value.isPrivacyModeEnabled
        _uiState.update { it.copy(isPrivacyModeEnabled = next) }
        val userId = sessionManager?.currentSession?.userId ?: return
        if (securityRepository != null) {
            viewModelScope.launch {
                securityRepository.setPrivacyShield(userId, next)
            }
        }
    }

    private fun computeMonthlyTotals(
        txs: List<TransactionEntity>,
        ownedAccountIds: Set<Long>,
    ): Pair<Long, Long> {
        var expense = 0L
        var income = 0L
        for (tx in txs) {
            if (tx.status != TransactionStatus.SUCCESS) continue
            when (tx.type) {
                TransactionType.DEPOSIT -> income += tx.amount
                TransactionType.WITHDRAWAL, TransactionType.BILL_PAYMENT, TransactionType.INTERBANK_TRANSFER -> {
                    expense += tx.amount
                }
                TransactionType.INTERNAL_TRANSFER -> {
                    val fromOwned = tx.fromAccountId != null && (ownedAccountIds.isEmpty() || tx.fromAccountId in ownedAccountIds)
                    val toOwned = tx.toAccountId != null && (ownedAccountIds.isEmpty() || tx.toAccountId in ownedAccountIds)
                    if (fromOwned && !toOwned) {
                        expense += tx.amount
                    } else if (!fromOwned && toOwned) {
                        income += tx.amount
                    }
                }
            }
        }
        return expense to income
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val session = sessionManager?.currentSession
                if (sessionManager != null && session == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            accounts = emptyList(),
                            errorMessage = "Phiên đăng nhập đã hết hạn",
                        )
                    }
                    return@launch
                }
                val accounts = if (session != null) {
                    repository.getAccountsByUserIdSync(session.userId)
                        .map { account -> account.toLegacyAccount() }
                } else {
                    repository.getAccounts()
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        accounts = accounts,
                        errorMessage = null,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val domainError = e.toDomainError()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = domainError.message,
                    )
                }
            }
        }
    }

    fun observeAccounts(userId: Long? = null) {
        observationJob?.cancel()
        observationJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val flow = if (userId != null) {
                repository.observeAccountsByUserId(userId)
            } else {
                repository.observeAllAccounts()
            }
            flow
                .catch { throwable ->
                    if (throwable is CancellationException) throw throwable
                    val domainError = throwable.toDomainError()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = domainError.message,
                        )
                    }
                }
                .collect { domainAccounts ->
                    val activeAccounts = domainAccounts.filter { !it.status.equals("PENDING_APPROVAL", ignoreCase = true) && !it.status.equals("REJECTED", ignoreCase = true) }
                    val pendingAccounts = domainAccounts.filter { it.status.equals("PENDING_APPROVAL", ignoreCase = true) }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            accounts = activeAccounts.map { acc -> acc.toLegacyAccount() },
                            pendingApprovalAccounts = pendingAccounts,
                            errorMessage = null,
                        )
                    }
                }
        }
    }

    fun submitEkycAccountRequest(
        accountType: AccountType,
        initialDeposit: Long,
        faceVerified: Boolean,
    ) {
        val session = sessionManager?.currentSession ?: return
        if (!faceVerified) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chụp/quét ảnh khuôn mặt eKYC trước khi gửi hồ sơ") }
            return
        }
        viewModelScope.launch {
            try {
                val prefix = when (accountType) {
                    AccountType.CHECKING -> "1001"
                    AccountType.SAVING -> "2001"
                    AccountType.MORTGAGE -> "3001"
                }
                val suffix = (10000000..99999999).random().toString()
                val loanPrincipal = if (accountType == AccountType.MORTGAGE) initialDeposit.coerceAtLeast(100_000_000L) else 0L
                val newAccount = Account(
                    userId = session.userId,
                    accountNumber = "$prefix$suffix",
                    accountType = accountType,
                    balance = initialDeposit.coerceAtLeast(0L),
                    currency = "VND",
                    interestRate = when (accountType) {
                        AccountType.SAVING -> 5.8
                        AccountType.MORTGAGE -> 8.5
                        AccountType.CHECKING -> 0.0
                    },
                    status = "PENDING_APPROVAL",
                    loanAmount = loanPrincipal,
                    monthlyPayment = if (accountType == AccountType.MORTGAGE) {
                        com.urbank.app.domain.util.LoanCalculatorEngine.calculate(
                            principalAmount = loanPrincipal,
                            termMonths = 120,
                            annualRatePercent = 8.5,
                            method = com.urbank.app.domain.model.LoanInterestMethod.REDUCING_BALANCE,
                        ).firstMonthPayment
                    } else {
                        0L
                    },
                    payCycle = if (accountType == AccountType.MORTGAGE) "MONTHLY" else "NONE",
                    createdAt = System.currentTimeMillis(),
                )
                val createdId = repository.createAccount(newAccount)
                cloudSyncService?.pushAccountAsync(newAccount.copy(id = createdId))
                notificationRepository?.addNotification(
                    BankNotification(
                        userId = session.userId,
                        title = "Hồ sơ mở tài khoản chờ duyệt eKYC",
                        message = "Yêu cầu mở ${newAccount.accountNumber} (${accountType.name}) đã gửi tới Nhân viên kiểm duyệt.",
                        type = NotificationType.SECURITY,
                        timestamp = System.currentTimeMillis(),
                    ),
                )
                _uiState.update {
                    it.copy(
                        accountOpenMessage = "Đã gửi hồ sơ mở tài khoản ${newAccount.accountNumber} cùng ảnh eKYC. Vui lòng chờ Nhân viên ngân hàng phê duyệt!",
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.toDomainError().message ?: "Không thể gửi yêu cầu mở tài khoản") }
            }
        }
    }

    fun clearAccountOpenMessage() {
        _uiState.update { it.copy(accountOpenMessage = null, errorMessage = null) }
    }
}
