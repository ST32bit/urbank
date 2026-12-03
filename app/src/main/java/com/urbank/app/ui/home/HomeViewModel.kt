package com.urbank.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.local.dao.UserDao
import com.urbank.app.data.local.entity.TransactionEntity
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
        _uiState.update { it.copy(userId = userId, userFullName = sessionName) }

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
                    .catch { }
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
            viewModelScope.launch {
                runCatching { savingsRepository.processMaturedTermDeposits(userId) }
            }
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
                    .catch { }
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
        chosenAccountNumber: String = "",
        sourceCheckingAccountId: Long? = null,
        termMonths: Int = 6,
        payoutMethod: String = "Cuối kỳ",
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
                val cleanCustom = chosenAccountNumber.trim()
                if (cleanCustom.isNotEmpty()) {
                    if (cleanCustom.length != 12 || !cleanCustom.all { it.isDigit() } || !cleanCustom.startsWith(prefix)) {
                        _uiState.update {
                            it.copy(errorMessage = "Số tài khoản UrBank không hợp lệ (bắt buộc đúng 12 chữ số bắt đầu bằng $prefix)")
                        }
                        return@launch
                    }
                    if (repository.getAccountByNumber(cleanCustom) != null) {
                        _uiState.update {
                            it.copy(errorMessage = "Số tài khoản $cleanCustom đã tồn tại, vui lòng chọn số khác")
                        }
                        return@launch
                    }
                }
                val finalAccountNumber = cleanCustom.ifEmpty {
                    var candidate = "$prefix${(10000000..99999999).random()}"
                    var attempts = 0
                    while (repository.getAccountByNumber(candidate) != null && attempts < 20) {
                        candidate = "$prefix${(10000000..99999999).random()}"
                        attempts++
                    }
                    candidate
                }

                var finalBalance = 0L
                var finalRate = 0.0
                var finalLoanAmount = 0L
                var finalMonthly = 0L
                var finalPayCycle = "NONE"

                when (accountType) {
                    AccountType.CHECKING -> {
                        finalBalance = 0L
                        finalRate = 0.0
                        finalPayCycle = "NONE"
                    }
                    AccountType.SAVING -> {
                        val sourceAcc = sourceCheckingAccountId?.let { repository.getAccountById(it) }
                        if (sourceAcc == null || sourceAcc.accountType != AccountType.CHECKING || sourceAcc.status != "ACTIVE") {
                            _uiState.update {
                                it.copy(errorMessage = "Cần có tài khoản thanh toán đang hoạt động để mở tiết kiệm online")
                            }
                            return@launch
                        }
                        if (initialDeposit < 100_000L) {
                            _uiState.update {
                                it.copy(errorMessage = "Số tiền gửi tiết kiệm online tối thiểu là 100.000 đồng")
                            }
                            return@launch
                        }
                        if (sourceAcc.balance < initialDeposit) {
                            _uiState.update {
                                it.copy(errorMessage = "Số dư tài khoản thanh toán nguồn không đủ")
                            }
                            return@launch
                        }
                        finalBalance = initialDeposit
                        finalRate = when (termMonths) {
                            1 -> 4.0
                            3 -> 4.6
                            6 -> 5.6
                            12 -> 6.5
                            18 -> 6.8
                            else -> 5.8
                        }
                        finalPayCycle = "SRC_${sourceAcc.id}|${termMonths}M|$payoutMethod"
                    }
                    AccountType.MORTGAGE -> {
                        val requestedLoan = initialDeposit.coerceAtLeast(0L)
                        if (requestedLoan < 10_000_000L) {
                            _uiState.update {
                                it.copy(errorMessage = "Hạn mức vay thế chấp đề xuất tối thiểu 10.000.000 đồng")
                            }
                            return@launch
                        }
                        finalBalance = requestedLoan
                        finalRate = 8.5
                        finalLoanAmount = requestedLoan
                        val safeTerm = termMonths.coerceAtLeast(12)
                        finalMonthly = com.urbank.app.domain.util.LoanCalculatorEngine.calculate(
                            principalAmount = requestedLoan,
                            termMonths = safeTerm,
                            annualRatePercent = finalRate,
                            method = com.urbank.app.domain.model.LoanInterestMethod.REDUCING_BALANCE,
                        ).firstMonthPayment.coerceAtLeast(1L)
                        finalPayCycle = "MORTGAGE_${safeTerm}M"
                    }
                }

                val newAccount = Account(
                    userId = session.userId,
                    accountNumber = finalAccountNumber,
                    accountType = accountType,
                    balance = finalBalance,
                    currency = "VND",
                    interestRate = finalRate,
                    status = "PENDING_APPROVAL",
                    loanAmount = finalLoanAmount,
                    monthlyPayment = finalMonthly,
                    payCycle = finalPayCycle,
                    createdAt = System.currentTimeMillis(),
                )
                repository.createAccount(newAccount)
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
