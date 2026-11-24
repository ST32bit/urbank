package com.mebanking.app.ui.savings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.SavingsRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.RolloverOption
import com.mebanking.app.domain.model.SavingsGoal
import com.mebanking.app.domain.model.TermDeposit
import com.mebanking.app.domain.model.TermDepositStatus
import com.mebanking.app.domain.service.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SavingsTab(val title: String) {
    GOALS("Heo đất mục tiêu 🐷"),
    TERM_DEPOSIT("Sổ tiết kiệm Online 📈"),
}

data class SavingsUiState(
    val isLoading: Boolean = true,
    val selectedTab: SavingsTab = SavingsTab.GOALS,
    val goals: List<SavingsGoal> = emptyList(),
    val termDeposits: List<TermDeposit> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val totalSavingsAmount: Long = 0L,
    val showCreateGoalDialog: Boolean = false,
    val showDepositGoalDialog: Boolean = false,
    val selectedGoalForDeposit: SavingsGoal? = null,
    val showWithdrawGoalDialog: Boolean = false,
    val selectedGoalForWithdraw: SavingsGoal? = null,
    val showOpenDepositDialog: Boolean = false,
    val showSettleDepositDialog: Boolean = false,
    val selectedDepositForSettle: TermDeposit? = null,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
)

class SavingsViewModel(
    private val savingsRepository: SavingsRepository,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavingsUiState())
    val uiState: StateFlow<SavingsUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        val session = sessionManager.currentSession
        val userId = session?.userId ?: 1L

        viewModelScope.launch {
            // Load checking accounts for funding / receiving funds
            accountRepository.observeAccountsByUserId(userId).collect { accList ->
                _uiState.update { it.copy(accounts = accList) }
            }
        }

        viewModelScope.launch {
            combine(
                savingsRepository.observeSavingsGoals(userId),
                savingsRepository.observeTermDeposits(userId),
            ) { goals, deposits ->
                val totalGoals = goals.sumOf { it.currentAmount }
                val totalDeposits = deposits.filter { it.status == TermDepositStatus.ACTIVE }.sumOf { it.principalAmount }
                Triple(goals, deposits, totalGoals + totalDeposits)
            }.collect { (goals, deposits, total) ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        goals = goals,
                        termDeposits = deposits,
                        totalSavingsAmount = total,
                    )
                }
            }
        }
    }

    fun selectTab(tab: SavingsTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun showCreateGoalDialog(show: Boolean) {
        _uiState.update { it.copy(showCreateGoalDialog = show) }
    }

    fun createSavingsGoal(name: String, targetAmount: Long, targetDate: Long, icon: String) {
        val session = sessionManager.currentSession
        val userId = session?.userId ?: 1L

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = savingsRepository.createSavingsGoal(
                userId = userId,
                name = name,
                targetAmount = targetAmount,
                targetDate = targetDate,
                categoryIcon = icon,
            )
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    showCreateGoalDialog = false,
                    successMessage = if (result.isSuccess) "Đã tạo mục tiêu tiết kiệm mới!" else null,
                    errorMessage = result.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun showDepositGoalDialog(goal: SavingsGoal?, show: Boolean) {
        _uiState.update {
            it.copy(
                showDepositGoalDialog = show,
                selectedGoalForDeposit = goal,
            )
        }
    }

    fun depositToGoal(goalId: String, sourceAccountId: Long, amount: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = savingsRepository.depositToGoal(goalId, sourceAccountId, amount)
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    showDepositGoalDialog = false,
                    successMessage = if (result.isSuccess) "Tích lũy heo đất thành công!" else null,
                    errorMessage = result.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun showWithdrawGoalDialog(goal: SavingsGoal?, show: Boolean) {
        _uiState.update {
            it.copy(
                showWithdrawGoalDialog = show,
                selectedGoalForWithdraw = goal,
            )
        }
    }

    fun withdrawFromGoal(goalId: String, destAccountId: Long, amount: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = savingsRepository.withdrawFromGoal(goalId, destAccountId, amount)
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    showWithdrawGoalDialog = false,
                    successMessage = if (result.isSuccess) "Rút tiền về tài khoản thành công!" else null,
                    errorMessage = result.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun deleteGoal(goalId: String) {
        viewModelScope.launch {
            savingsRepository.deleteGoal(goalId)
            _uiState.update { it.copy(successMessage = "Đã xóa mục tiêu tiết kiệm") }
        }
    }

    fun showOpenDepositDialog(show: Boolean) {
        _uiState.update { it.copy(showOpenDepositDialog = show) }
    }

    fun openTermDeposit(sourceAccountId: Long, principal: Long, termMonths: Int, rollover: RolloverOption) {
        val session = sessionManager.currentSession
        val userId = session?.userId ?: 1L

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = savingsRepository.openTermDeposit(
                userId = userId,
                sourceAccountId = sourceAccountId,
                principalAmount = principal,
                termMonths = termMonths,
                rolloverOption = rollover,
            )
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    showOpenDepositDialog = false,
                    successMessage = if (result.isSuccess) "Mở sổ tiết kiệm trực tuyến thành công!" else null,
                    errorMessage = result.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun showSettleDepositDialog(deposit: TermDeposit?, show: Boolean) {
        _uiState.update {
            it.copy(
                showSettleDepositDialog = show,
                selectedDepositForSettle = deposit,
            )
        }
    }

    fun settleTermDeposit(depositId: String, destAccountId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = savingsRepository.settleTermDeposit(depositId, destAccountId)
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    showSettleDepositDialog = false,
                    successMessage = if (result.isSuccess) "Tất toán sổ tiết kiệm thành công!" else null,
                    errorMessage = result.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
