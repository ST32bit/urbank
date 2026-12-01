package com.mebanking.app.ui.savings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.SavingsRepository
import com.mebanking.app.data.repository.SecurityRepository
import com.mebanking.app.data.repository.TransactionRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.RolloverOption
import com.mebanking.app.domain.model.SavingsGoal
import com.mebanking.app.domain.model.TermDeposit
import com.mebanking.app.domain.model.TermDepositStatus
import com.mebanking.app.domain.model.TransactionStatus
import com.mebanking.app.domain.model.TransactionType
import com.mebanking.app.domain.model.UserState
import com.mebanking.app.domain.service.DefaultTransactionAuthenticationPolicy
import com.mebanking.app.domain.service.OtpService
import com.mebanking.app.domain.service.SessionManager
import com.mebanking.app.ui.common.TransactionReceipt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SavingsTab(val title: String) {
    GOALS("Heo đất mục tiêu"),
    TERM_DEPOSIT("Sổ tiết kiệm Online"),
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
    val showOtpDialog: Boolean = false,
    val simulatedOtpCode: String = "123456",
    val isVerifyingOtp: Boolean = false,
    val otpErrorMessage: String? = null,
    val showFaceDialog: Boolean = false,
    val isVerifyingFace: Boolean = false,
    val faceErrorMessage: String? = null,
    val faceReasonMessage: String? = null,
    val pendingAuthAmount: Long = 0L,
    val pendingAuthTitle: String = "Xác thực Tiết kiệm Online",
    val completedReceipt: TransactionReceipt? = null,
)

private sealed interface PendingSavingsAuthAction {
    data class OpenTermDeposit(
        val sourceAccountId: Long,
        val principal: Long,
        val termMonths: Int,
        val rollover: RolloverOption,
    ) : PendingSavingsAuthAction

    data class DepositGoal(
        val goalId: String,
        val goalName: String,
        val sourceAccountId: Long,
        val amount: Long,
    ) : PendingSavingsAuthAction
}

class SavingsViewModel(
    private val savingsRepository: SavingsRepository,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
    private val otpService: OtpService? = null,
    private val securityRepository: SecurityRepository? = null,
    private val transactionRepository: TransactionRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavingsUiState())
    val uiState: StateFlow<SavingsUiState> = _uiState.asStateFlow()

    private var pendingAuthAction: PendingSavingsAuthAction? = null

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

    fun initiateDepositGoal(goal: SavingsGoal, sourceAccountId: Long, amount: Long) {
        if (amount <= 0L) {
            _uiState.update { it.copy(errorMessage = "Số tiền tích lũy phải lớn hơn 0") }
            return
        }
        val sourceAcc = _uiState.value.accounts.firstOrNull { it.id == sourceAccountId }
        if (sourceAcc != null && sourceAcc.balance < amount) {
            _uiState.update { it.copy(errorMessage = "Số dư tài khoản nguồn không đủ") }
            return
        }
        _uiState.update { it.copy(showDepositGoalDialog = false) }
        launchWithAuth(
            amount = amount,
            title = "Nạp tiền Heo đất: ${goal.name}",
            action = PendingSavingsAuthAction.DepositGoal(goal.id, goal.name, sourceAccountId, amount),
        ) {
            depositToGoal(goal.id, sourceAccountId, amount)
        }
    }

    fun initiateOpenTermDeposit(
        sourceAccountId: Long,
        principal: Long,
        termMonths: Int,
        rollover: RolloverOption,
    ) {
        if (principal < 1_000_000L) {
            _uiState.update { it.copy(errorMessage = "Số tiền mở sổ tối thiểu là 1.000.000 ₫") }
            return
        }
        val sourceAcc = _uiState.value.accounts.firstOrNull { it.id == sourceAccountId }
        if (sourceAcc != null && sourceAcc.balance < principal) {
            _uiState.update { it.copy(errorMessage = "Số dư tài khoản nguồn không đủ để mở sổ") }
            return
        }
        _uiState.update { it.copy(showOpenDepositDialog = false) }
        launchWithAuth(
            amount = principal,
            title = "Mở sổ tiết kiệm ($termMonths tháng)",
            action = PendingSavingsAuthAction.OpenTermDeposit(sourceAccountId, principal, termMonths, rollover),
        ) {
            openTermDeposit(sourceAccountId, principal, termMonths, rollover)
        }
    }

    private fun launchWithAuth(
        amount: Long,
        title: String,
        action: PendingSavingsAuthAction,
        directExecute: () -> Unit,
    ) {
        val session = sessionManager.currentSession
        val userId = session?.userId ?: 1L
        viewModelScope.launch {
            if (securityRepository?.observeSettings(userId)?.firstOrNull()?.isEmergencyLocked == true) {
                _uiState.update {
                    it.copy(errorMessage = "Tài khoản đang ở chế độ Khóa Khẩn Cấp (Panic Freeze). Vui lòng mở khóa tại Trung tâm Bảo mật VIP.")
                }
                return@launch
            }
            val biometricEnabled = securityRepository?.observeSettings(userId)
                ?.firstOrNull()?.biometricTransactionEnabled ?: true
            val isSingleHigh = amount > DefaultTransactionAuthenticationPolicy.HIGH_VALUE_THRESHOLD
            val todayTotal = computeTodayOutgoingTotal(userId)
            val isDailyCumulativeHigh =
                (todayTotal + amount) > DefaultTransactionAuthenticationPolicy.DAILY_CUMULATIVE_THRESHOLD

            pendingAuthAction = action
            if (biometricEnabled && (isSingleHigh || isDailyCumulativeHigh)) {
                val reason = if (isSingleHigh) {
                    "Giao dịch tiết kiệm vượt 10.000.000 ₫ theo QĐ 2345/QĐ-NHNN. Vui lòng quét khuôn mặt và nhập Smart OTP."
                } else {
                    "Tổng giao dịch trong ngày vượt 20.000.000 ₫ theo QĐ 2345/QĐ-NHNN. Yêu cầu xác thực khuôn mặt và Smart OTP."
                }
                val challenge = otpService?.generateOtp(userId)?.getOrNull()
                _uiState.update {
                    it.copy(
                        showFaceDialog = true,
                        simulatedOtpCode = challenge?.code ?: "123456",
                        pendingAuthAmount = amount,
                        pendingAuthTitle = title,
                        faceErrorMessage = null,
                        otpErrorMessage = null,
                        faceReasonMessage = reason,
                    )
                }
                return@launch
            }

            if (otpService != null || securityRepository != null) {
                val challenge = otpService?.generateOtp(userId)?.getOrNull()
                _uiState.update {
                    it.copy(
                        showOtpDialog = true,
                        simulatedOtpCode = challenge?.code ?: "123456",
                        pendingAuthAmount = amount,
                        pendingAuthTitle = title,
                        otpErrorMessage = null,
                    )
                }
            } else {
                pendingAuthAction = null
                directExecute()
            }
        }
    }

    private suspend fun computeTodayOutgoingTotal(userId: Long): Long {
        val repo = transactionRepository ?: return 0L
        val ownedIds = _uiState.value.accounts.map { it.id }.toSet()
        val cal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val list = repo.getTransactionsForUser(userId).firstOrNull().orEmpty()
        return list.filter { tx ->
            tx.timestamp >= cal.timeInMillis &&
                tx.status == TransactionStatus.SUCCESS &&
                (
                    tx.type == TransactionType.INTERBANK_TRANSFER ||
                        tx.type == TransactionType.BILL_PAYMENT ||
                        tx.type == TransactionType.WITHDRAWAL ||
                        (tx.type == TransactionType.INTERNAL_TRANSFER && tx.fromAccountId in ownedIds && tx.toAccountId !in ownedIds)
                    )
        }.sumOf { it.amount }
    }

    fun onVerifyOtp(code: String) {
        val userId = sessionManager.currentSession?.userId ?: 1L
        val trimmed = code.trim()
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingOtp = true, otpErrorMessage = null) }
            val pinValid = securityRepository?.verifySmartOtpPin(userId, trimmed) == true
            val otpValid = otpService?.verifyOtp(userId, trimmed)?.getOrNull() == true
            val fallbackValid = otpService == null && securityRepository == null && trimmed.length == 6
            if (pinValid || otpValid || fallbackValid) {
                val action = pendingAuthAction
                pendingAuthAction = null
                _uiState.update { it.copy(isVerifyingOtp = false, showOtpDialog = false) }
                executePendingSavingsAction(action)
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
        val userId = sessionManager.currentSession?.userId ?: 1L
        val trimmed = code.trim()
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingFace = true, faceErrorMessage = null, otpErrorMessage = null) }
            val pinValid = securityRepository?.verifySmartOtpPin(userId, trimmed) == true
            val otpValid = otpService?.verifyOtp(userId, trimmed)?.getOrNull() == true
            val fallbackValid = otpService == null && securityRepository == null && trimmed.length == 6
            if (pinValid || otpValid || fallbackValid) {
                val action = pendingAuthAction
                pendingAuthAction = null
                _uiState.update { it.copy(isVerifyingFace = false, showFaceDialog = false) }
                executePendingSavingsAction(action)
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

    private fun executePendingSavingsAction(action: PendingSavingsAuthAction?) {
        when (action) {
            is PendingSavingsAuthAction.DepositGoal -> {
                depositToGoal(action.goalId, action.sourceAccountId, action.amount)
            }
            is PendingSavingsAuthAction.OpenTermDeposit -> {
                openTermDeposit(action.sourceAccountId, action.principal, action.termMonths, action.rollover)
            }
            null -> Unit
        }
    }

    fun onResendOtp() {
        val userId = sessionManager.currentSession?.userId ?: 1L
        val otp = otpService ?: return
        viewModelScope.launch {
            otp.generateOtp(userId).getOrNull()?.let { challenge ->
                _uiState.update { it.copy(simulatedOtpCode = challenge.code, otpErrorMessage = null) }
            }
        }
    }

    fun dismissOtpDialog() {
        pendingAuthAction = null
        _uiState.update { it.copy(showOtpDialog = false, isVerifyingOtp = false, otpErrorMessage = null) }
    }

    fun dismissFaceDialog() {
        pendingAuthAction = null
        _uiState.update { it.copy(showFaceDialog = false, isVerifyingFace = false, faceErrorMessage = null, otpErrorMessage = null) }
    }

    fun dismissReceipt() {
        _uiState.update { it.copy(completedReceipt = null) }
    }

    fun saveTemplateFromReceipt() {
        _uiState.update { it.copy(successMessage = "Đã lưu thông tin giao dịch tiết kiệm vào danh mục nhanh") }
    }

    fun depositToGoal(goalId: String, sourceAccountId: Long, amount: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = savingsRepository.depositToGoal(goalId, sourceAccountId, amount)
            val goalName = _uiState.value.goals.firstOrNull { it.id == goalId }?.name ?: "Heo đất mục tiêu"
            val sourceAcc = _uiState.value.accounts.firstOrNull { it.id == sourceAccountId }
            val holderName = sessionManager.currentSession?.fullName?.ifBlank { UserState.DEFAULT_HOLDER_NAME }
                ?: UserState.DEFAULT_HOLDER_NAME
            val receipt = if (result.isSuccess) {
                TransactionReceipt(
                    transactionId = System.currentTimeMillis() % 1_000_000L,
                    amount = amount,
                    transactionType = "Nạp tiền Heo đất mục tiêu",
                    fromAccountNumber = sourceAcc?.accountNumber.orEmpty(),
                    fromAccountName = holderName,
                    toAccountNumber = goalId,
                    toAccountName = goalName,
                    bankName = "ME Banking Savings",
                    timestamp = System.currentTimeMillis(),
                    note = "Tích lũy mục tiêu: $goalName",
                )
            } else null
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    showDepositGoalDialog = false,
                    successMessage = if (result.isSuccess) "Tích lũy heo đất thành công!" else null,
                    errorMessage = result.exceptionOrNull()?.message,
                    completedReceipt = receipt,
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
            val deposit = result.getOrNull()
            val sourceAcc = _uiState.value.accounts.firstOrNull { it.id == sourceAccountId }
            val holderName = session?.fullName?.ifBlank { UserState.DEFAULT_HOLDER_NAME }
                ?: UserState.DEFAULT_HOLDER_NAME
            val receipt = if (deposit != null) {
                TransactionReceipt(
                    transactionId = System.currentTimeMillis() % 1_000_000L,
                    amount = principal,
                    transactionType = "Mở sổ tiết kiệm Online",
                    fromAccountNumber = sourceAcc?.accountNumber.orEmpty(),
                    fromAccountName = holderName,
                    toAccountNumber = deposit.depositNumber,
                    toAccountName = "Kỳ hạn $termMonths tháng (${deposit.interestRate}%/năm)",
                    bankName = "ME Banking Savings",
                    timestamp = System.currentTimeMillis(),
                    note = "Mở sổ ${deposit.depositNumber} • $termMonths tháng • ${rollover.title}",
                )
            } else null
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    showOpenDepositDialog = false,
                    successMessage = if (result.isSuccess) "Mở sổ tiết kiệm trực tuyến thành công!" else null,
                    errorMessage = result.exceptionOrNull()?.message,
                    completedReceipt = receipt,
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
