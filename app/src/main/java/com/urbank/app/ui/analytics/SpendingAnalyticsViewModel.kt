package com.urbank.app.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.local.entity.TransactionEntity
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.data.repository.SavingsRepository
import com.urbank.app.data.repository.SecurityRepository
import com.urbank.app.data.repository.TransactionRepository
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.TransactionType
import com.urbank.app.domain.model.toDomainError
import com.urbank.app.domain.service.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SpendingCategory(
    val id: String,
    val name: String,
    val emoji: String,
    val totalAmount: Long,
    val percentage: Float,
    val colorHex: Long,
    val transactionCount: Int,
)

data class SavingsGoal(
    val id: String,
    val title: String,
    val targetAmount: Long,
    val currentAmount: Long,
    val emoji: String,
    val deadline: String,
) {
    val progress: Float
        get() = if (targetAmount > 0) (currentAmount.toFloat() / targetAmount.toFloat()).coerceIn(0f, 1f) else 0f

    val isCompleted: Boolean
        get() = currentAmount >= targetAmount
}

enum class AnalyticsPeriod(val label: String) {
    THIS_MONTH("Tháng này"),
    LAST_MONTH("Tháng trước"),
    ALL_TIME("Tất cả"),
}

enum class BudgetStatus(val label: String, val colorHex: Long) {
    SAFE("An toàn", 0xFF00C853),
    WARNING("Cảnh báo", 0xFFD97706),
    DANGER("Vượt mức", 0xFFDC2626),
}

data class EStatementData(
    val statementCode: String,
    val accountHolder: String,
    val accountNumber: String,
    val periodLabel: String,
    val openingBalance: Long,
    val totalIncome: Long,
    val totalExpense: Long,
    val closingBalance: Long,
    val transactionCount: Int,
    val generatedAt: Long = System.currentTimeMillis(),
    val digitalVerificationCode: String = "UR-STMT-" + System.currentTimeMillis().toString().takeLast(8),
)

data class SpendingAnalyticsUiState(
    val isLoading: Boolean = true,
    val period: AnalyticsPeriod = AnalyticsPeriod.THIS_MONTH,
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val netSavings: Long = 0L,
    val categories: List<SpendingCategory> = emptyList(),
    val savingsGoals: List<SavingsGoal> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val activeDepositGoal: SavingsGoal? = null,

    val monthlyBudget: Long = 20_000_000L,
    val isUpdatingBudget: Boolean = false,

    val statementPreview: EStatementData? = null,
    val isExportingStatement: Boolean = false,
    val periodTransactions: List<TransactionEntity> = emptyList(),
) {
    val budgetProgress: Float
        get() = if (monthlyBudget > 0) (totalExpense.toFloat() / monthlyBudget.toFloat()).coerceIn(0f, 1f) else 0f

    val budgetRemaining: Long
        get() = (monthlyBudget - totalExpense).coerceAtLeast(0L)

    val budgetStatus: BudgetStatus
        get() = when {
            totalExpense > monthlyBudget -> BudgetStatus.DANGER
            budgetProgress >= 0.75f -> BudgetStatus.WARNING
            else -> BudgetStatus.SAFE
        }
}

class SpendingAnalyticsViewModel(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
    private val savingsRepository: SavingsRepository? = null,
    private val securityRepository: SecurityRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SpendingAnalyticsUiState(
            savingsGoals = listOf(
                SavingsGoal(
                    id = "g1",
                    title = "Quỹ dự phòng khẩn cấp",
                    targetAmount = 30_000_000L,
                    currentAmount = 18_500_000L,
                    emoji = "🛡️",
                    deadline = "12/2026",
                ),
                SavingsGoal(
                    id = "g2",
                    title = "Nâng cấp Laptop & Công nghệ",
                    targetAmount = 25_000_000L,
                    currentAmount = 20_000_000L,
                    emoji = "💻",
                    deadline = "06/2027",
                ),
                SavingsGoal(
                    id = "g3",
                    title = "Chuyến đi Du lịch Mùa Hè",
                    targetAmount = 15_000_000L,
                    currentAmount = 12_000_000L,
                    emoji = "✈️",
                    deadline = "08/2027",
                ),
            )
        )
    )
    val uiState: StateFlow<SpendingAnalyticsUiState> = _uiState.asStateFlow()

    private var rawTransactions: List<TransactionEntity> = emptyList()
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

                viewModelScope.launch {
                    accountRepository.observeAccountsByUserId(session.userId)
                        .catch { }
                        .collect { liveAccounts ->
                            _uiState.update { it.copy(accounts = liveAccounts) }
                        }
                }

                if (savingsRepository != null) {
                    val dateFmt = SimpleDateFormat("MM/yyyy", Locale.getDefault())
                    viewModelScope.launch {
                        savingsRepository.observeSavingsGoals(session.userId)
                            .catch { }
                            .collect { repoGoals ->
                                if (repoGoals.isNotEmpty()) {
                                    val mapped = repoGoals.map { g ->
                                        SavingsGoal(
                                            id = g.id,
                                            title = g.name,
                                            targetAmount = g.targetAmount,
                                            currentAmount = g.currentAmount,
                                            emoji = g.categoryIcon,
                                            deadline = dateFmt.format(Date(g.targetDate)),
                                        )
                                    }
                                    _uiState.update { it.copy(savingsGoals = mapped) }
                                }
                            }
                    }
                }

                if (securityRepository != null) {
                    viewModelScope.launch {
                        securityRepository.observeMonthlyBudget(session.userId)
                            .catch { }
                            .collect { savedBudget ->
                                _uiState.update { it.copy(monthlyBudget = savedBudget) }
                            }
                    }
                }

                observeJob?.cancel()
                observeJob = viewModelScope.launch {
                    transactionRepository.getTransactionsForUser(session.userId)
                        .catch { e ->
                            _uiState.update {
                                it.copy(isLoading = false, errorMessage = e.toDomainError().message)
                            }
                        }
                        .collect { transactions ->
                            rawTransactions = transactions
                            recalculateAnalytics()
                        }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.toDomainError().message) }
            }
        }
    }

    fun onPeriodSelected(period: AnalyticsPeriod) {
        _uiState.update { it.copy(period = period) }
        recalculateAnalytics()
    }

    fun openDepositDialog(goal: SavingsGoal) {
        _uiState.update { it.copy(activeDepositGoal = goal, successMessage = null, errorMessage = null) }
    }

    fun dismissDepositDialog() {
        _uiState.update { it.copy(activeDepositGoal = null) }
    }

    fun contributeToGoal(goalId: String, amount: Long) {
        if (amount <= 0) return

        val state = _uiState.value
        val checkingAccount = state.accounts.firstOrNull {
            it.accountType == com.urbank.app.domain.model.AccountType.CHECKING
        } ?: state.accounts.firstOrNull()

        if (checkingAccount != null && checkingAccount.balance < amount) {
            _uiState.update { it.copy(errorMessage = "Số dư tài khoản không đủ để tích lũy") }
            return
        }

        val targetGoal = state.savingsGoals.firstOrNull { it.id == goalId }
        val goalName = targetGoal?.title ?: "mục tiêu"

        if (savingsRepository != null && checkingAccount != null) {
            viewModelScope.launch {
                savingsRepository.depositToGoal(
                    goalId = goalId,
                    sourceAccountId = checkingAccount.id,
                    amount = amount,
                ).onSuccess {
                    _uiState.update {
                        it.copy(
                            activeDepositGoal = null,
                            errorMessage = null,
                            successMessage = "Đã tích lũy thành công vào \"$goalName\"!",
                        )
                    }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(errorMessage = err.message ?: "Không thể tích lũy vào mục tiêu")
                    }
                }
            }
            return
        }

        val updatedGoals = state.savingsGoals.map { goal ->
            if (goal.id == goalId) {
                goal.copy(currentAmount = goal.currentAmount + amount)
            } else {
                goal
            }
        }

        _uiState.update {
            it.copy(
                savingsGoals = updatedGoals,
                activeDepositGoal = null,
                errorMessage = null,
                successMessage = "Đã tích lũy thành công vào \"$goalName\"!",
            )
        }
    }

    fun updateMonthlyBudget(newBudget: Long) {
        if (newBudget <= 0L) return
        val totalExp = _uiState.value.totalExpense
        val feedback = if (totalExp > newBudget) {
            "Đã cập nhật ngân sách. ⚠️ Cảnh báo: Chi tiêu hiện tại đã vượt hạn mức!"
        } else {
            "Đã cập nhật hạn mức ngân sách tháng!"
        }
        _uiState.update {
            it.copy(
                monthlyBudget = newBudget,
                successMessage = feedback,
            )
        }
        val userId = sessionManager.currentSession?.userId
        if (securityRepository != null && userId != null) {
            viewModelScope.launch {
                securityRepository.setMonthlyBudget(userId, newBudget)
            }
        }
    }

    fun generateEStatement() {
        val state = _uiState.value
        val session = sessionManager.currentSession
        val account = state.accounts.firstOrNull()

        val statement = EStatementData(
            statementCode = "STM-2026-" + (1000..9999).random(),
            accountHolder = session?.fullName ?: "Phạm Minh Quân",
            accountNumber = account?.accountNumber ?: "100123456789",
            periodLabel = state.period.label,
            openingBalance = (account?.balance ?: 50_000_000L) - state.netSavings,
            totalIncome = state.totalIncome,
            totalExpense = state.totalExpense,
            closingBalance = account?.balance ?: 50_000_000L,
            transactionCount = rawTransactions.size.coerceAtLeast(12),
        )

        _uiState.update {
            it.copy(
                statementPreview = statement,
                successMessage = "Đã xuất sao kê điện tử thành công!",
            )
        }
    }

    fun dismissEStatement() {
        _uiState.update { it.copy(statementPreview = null) }
    }

    fun dismissSuccessMessage() {
        _uiState.update { it.copy(successMessage = null) }
    }

    private fun recalculateAnalytics() {
        val state = _uiState.value
        val userAccountIds = state.accounts.map { it.id }.toSet()

        val nowCal = java.util.Calendar.getInstance()
        val curYear = nowCal.get(java.util.Calendar.YEAR)
        val curMonth = nowCal.get(java.util.Calendar.MONTH)
        val prevCal = java.util.Calendar.getInstance().apply { add(java.util.Calendar.MONTH, -1) }
        val prevYear = prevCal.get(java.util.Calendar.YEAR)
        val prevMonth = prevCal.get(java.util.Calendar.MONTH)

        val periodTransactions = when (state.period) {
            AnalyticsPeriod.THIS_MONTH -> rawTransactions.filter { tx ->
                val c = java.util.Calendar.getInstance().apply { timeInMillis = tx.timestamp }
                c.get(java.util.Calendar.YEAR) == curYear && c.get(java.util.Calendar.MONTH) == curMonth
            }
            AnalyticsPeriod.LAST_MONTH -> rawTransactions.filter { tx ->
                val c = java.util.Calendar.getInstance().apply { timeInMillis = tx.timestamp }
                c.get(java.util.Calendar.YEAR) == prevYear && c.get(java.util.Calendar.MONTH) == prevMonth
            }
            AnalyticsPeriod.ALL_TIME -> rawTransactions
        }

        val totalIncome = periodTransactions
            .filter { tx ->
                tx.type == TransactionType.DEPOSIT ||
                    (tx.toAccountId != null && tx.toAccountId in userAccountIds && tx.fromAccountId !in userAccountIds)
            }
            .sumOf { it.amount }

        var billAmount = 0L
        var billCount = 0
        var foodAmount = 0L
        var foodCount = 0
        var shopAmount = 0L
        var shopCount = 0
        var cashAmount = 0L
        var cashCount = 0
        var transferAmount = 0L
        var transferCount = 0

        periodTransactions.forEach { tx ->
            val isUserSource = tx.fromAccountId != null && tx.fromAccountId in userAccountIds
            val isUserDestination = tx.toAccountId != null && tx.toAccountId in userAccountIds
            val isExpense = tx.type == TransactionType.WITHDRAWAL ||
                tx.type == TransactionType.BILL_PAYMENT ||
                (isUserSource && !isUserDestination)

            if (isExpense) {
                val noteLower = (tx.note ?: "").lowercase()
                when {
                    tx.type == TransactionType.BILL_PAYMENT || noteLower.contains("điện") || noteLower.contains("nước") || noteLower.contains("internet") || noteLower.contains("học phí") || noteLower.contains("hóa đơn") -> {
                        billAmount += tx.amount
                        billCount++
                    }
                    noteLower.contains("ăn") || noteLower.contains("coffee") || noteLower.contains("cà phê") || noteLower.contains("trưa") || noteLower.contains("tối") || noteLower.contains("cinema") || noteLower.contains("phim") || noteLower.contains("rạp") || noteLower.contains("hotel") || noteLower.contains("khách sạn") || noteLower.contains("phòng") || noteLower.contains("flight") || noteLower.contains("máy bay") || noteLower.contains("chuyến bay") -> {
                        foodAmount += tx.amount
                        foodCount++
                    }
                    noteLower.contains("mua") || noteLower.contains("shop") || noteLower.contains("store") || noteLower.contains("hàng") || noteLower.contains("đơn hàng") || noteLower.contains("siêu thị") -> {
                        shopAmount += tx.amount
                        shopCount++
                    }
                    tx.type == TransactionType.WITHDRAWAL -> {
                        cashAmount += tx.amount
                        cashCount++
                    }
                    else -> {
                        transferAmount += tx.amount
                        transferCount++
                    }
                }
            }
        }

        val totalExpense = billAmount + foodAmount + shopAmount + cashAmount + transferAmount
        val netSavings = totalIncome - totalExpense

        val categories = mutableListOf<SpendingCategory>()
        if (totalExpense > 0L) {
            if (foodAmount > 0L) {
                categories.add(
                    SpendingCategory("cat_food", "Ăn uống & Giải trí", "🍔", foodAmount, foodAmount.toFloat() / totalExpense, 0xFFF59E0B, foodCount)
                )
            }
            if (billAmount > 0L) {
                categories.add(
                    SpendingCategory("cat_bills", "Hóa đơn & Tiện ích", "💡", billAmount, billAmount.toFloat() / totalExpense, 0xFF0284C7, billCount)
                )
            }
            if (shopAmount > 0L) {
                categories.add(
                    SpendingCategory("cat_shop", "Mua sắm & Tiêu dùng", "🛍️", shopAmount, shopAmount.toFloat() / totalExpense, 0xFFEC4899, shopCount)
                )
            }
            if (transferAmount > 0L) {
                categories.add(
                    SpendingCategory("cat_transfer", "Chuyển tiền cá nhân", "↗️", transferAmount, transferAmount.toFloat() / totalExpense, 0xFF00B4CC, transferCount)
                )
            }
            if (cashAmount > 0L) {
                categories.add(
                    SpendingCategory("cat_cash", "Rút tiền mặt", "🏧", cashAmount, cashAmount.toFloat() / totalExpense, 0xFF8B5CF6, cashCount)
                )
            }
        }

        _uiState.update {
            it.copy(
                isLoading = false,
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                netSavings = netSavings,
                categories = categories.sortedByDescending { c -> c.totalAmount },
                periodTransactions = periodTransactions,
                errorMessage = null,
            )
        }
    }
}
