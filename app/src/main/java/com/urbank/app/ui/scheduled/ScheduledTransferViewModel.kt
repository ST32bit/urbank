package com.urbank.app.ui.scheduled

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.data.repository.BeneficiaryRepository
import com.urbank.app.data.repository.ScheduledTransferRepository
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.Beneficiary
import com.urbank.app.domain.model.RecurrenceFrequency
import com.urbank.app.domain.model.ScheduledTransfer
import com.urbank.app.domain.model.TransferRequest
import com.urbank.app.domain.service.SessionManager
import com.urbank.app.domain.service.SimulatorService
import com.urbank.app.domain.service.TransactionService
import com.urbank.app.domain.util.CurrencyFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ScheduledTransferUiState(
    val schedules: List<ScheduledTransfer> = seedSchedules(),
    val accounts: List<Account> = emptyList(),
    val selectedSourceAccountId: Long? = null,
    val editingScheduleId: String? = null,
    val showCreateDialog: Boolean = false,
    val draftTitle: String = "",
    val draftAccountNumber: String = "",
    val draftRecipientName: String = "",
    val draftAmountInput: String = "",
    val draftFrequency: RecurrenceFrequency = RecurrenceFrequency.MONTHLY,
    val draftDayInput: String = "Ngày 05 hàng tháng",
    val beneficiaries: List<Beneficiary> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null,
) {
    val activeCount: Int
        get() = schedules.count { it.isActive }

    val totalMonthlyCommitmentVnd: Long
        get() = schedules.filter { it.isActive }.sumOf {
            when (it.frequency) {
                RecurrenceFrequency.ONCE -> it.amountVnd
                RecurrenceFrequency.DAILY -> it.amountVnd * 30
                RecurrenceFrequency.WEEKLY -> it.amountVnd * 4
                RecurrenceFrequency.MONTHLY -> it.amountVnd
                RecurrenceFrequency.QUARTERLY -> it.amountVnd / 3
                RecurrenceFrequency.YEARLY -> it.amountVnd / 12
            }
        }

    companion object {
        fun seedSchedules(): List<ScheduledTransfer> = listOf(
            ScheduledTransfer(
                id = "sch-1",
                title = "Tiền thuê nhà hàng tháng",
                recipientName = "NGUYỄN THỊ MAI",
                toAccountNumber = "001100223344",
                bankName = "Vietcombank",
                amountVnd = 6_500_000L,
                frequency = RecurrenceFrequency.MONTHLY,
                executionDayLabel = "Ngày 05 hàng tháng",
                nextRunDateLabel = "05/12/2026",
                isActive = true,
                executionCount = 4,
            ),
            ScheduledTransfer(
                id = "sch-2",
                title = "Gửi tiết kiệm cho gia đình",
                recipientName = "TRẦN VĂN B",
                toAccountNumber = "200123456789",
                bankName = "UrBank Nội bộ",
                amountVnd = 2_000_000L,
                frequency = RecurrenceFrequency.WEEKLY,
                executionDayLabel = "Thứ Hai hàng tuần",
                nextRunDateLabel = "30/11/2026",
                isActive = true,
                executionCount = 12,
            ),
            ScheduledTransfer(
                id = "sch-3",
                title = "Phí quản lý chung cư",
                recipientName = "LÊ CÁN BỘ",
                toAccountNumber = "999123456789",
                bankName = "UrBank Nội bộ",
                amountVnd = 1_800_000L,
                frequency = RecurrenceFrequency.QUARTERLY,
                executionDayLabel = "Ngày 01 đầu quý",
                nextRunDateLabel = "01/01/2027",
                isActive = false,
                executionCount = 2,
            ),
        )
    }
}

class ScheduledTransferViewModel(
    private val accountRepository: AccountRepository,
    private val beneficiaryRepository: BeneficiaryRepository,
    private val sessionManager: SessionManager,
    private val scheduledTransferRepository: ScheduledTransferRepository? = null,
    private val transactionService: TransactionService? = null,
    private val simulatorService: SimulatorService? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduledTransferUiState())
    val uiState: StateFlow<ScheduledTransferUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        val userId = sessionManager.currentSession?.userId ?: 1L
        viewModelScope.launch {
            val accs = accountRepository.getAccountsByUserIdSync(userId).filter { it.status == "ACTIVE" }
            _uiState.update { state ->
                val defaultSrc = state.selectedSourceAccountId
                    ?.takeIf { id -> accs.any { it.id == id } }
                    ?: accs.firstOrNull { it.accountType == com.urbank.app.domain.model.AccountType.CHECKING }?.id
                    ?: accs.firstOrNull()?.id
                state.copy(accounts = accs, selectedSourceAccountId = defaultSrc)
            }
        }
        viewModelScope.launch {
            beneficiaryRepository.observeBeneficiaries(userId).collect { list ->
                _uiState.update { it.copy(beneficiaries = list) }
            }
        }
        if (scheduledTransferRepository != null) {
            viewModelScope.launch {
                val dueCheckList = scheduledTransferRepository.getScheduledTransfers(userId)
                processDueSchedules(dueCheckList)
                scheduledTransferRepository.observeScheduledTransfers(userId).collect { list ->
                    _uiState.update { it.copy(schedules = list) }
                }
            }
        }
    }

    private suspend fun processDueSchedules(list: List<ScheduledTransfer>) {
        val session = sessionManager.currentSession ?: return
        val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
        val todayCal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 23)
            set(java.util.Calendar.MINUTE, 59)
            set(java.util.Calendar.SECOND, 59)
        }
        val todayEnd = todayCal.timeInMillis
        for (item in list) {
            if (!item.isActive || item.executionCount > 0) continue
            val dueMillis = runCatching { sdf.parse(item.nextRunDateLabel)?.time }.getOrNull() ?: continue
            if (dueMillis <= todayEnd && (transactionService != null || simulatorService != null)) {
                val activeAccounts = accountRepository.getAccountsByUserIdSync(session.userId).filter { it.status == "ACTIVE" }
                val sourceAcc = activeAccounts.firstOrNull { it.accountType == com.urbank.app.domain.model.AccountType.CHECKING }
                    ?: activeAccounts.firstOrNull()
                    ?: continue
                if (sourceAcc.balance < item.amountVnd) continue
                val key = "sched_auto_${item.id}_${item.executionCount}"
                val targetAcc = accountRepository.getAccountByNumber(item.toAccountNumber)
                val execResult = when {
                    targetAcc != null && transactionService != null && targetAcc.id != sourceAcc.id -> {
                        transactionService.executeTransfer(
                            TransferRequest(
                                fromAccountId = sourceAcc.id,
                                toAccountId = targetAcc.id,
                                amount = item.amountVnd,
                                idempotencyKey = key,
                                note = "Tự động chuyển định kỳ: ${item.title}",
                            ),
                            session,
                        )
                    }
                    simulatorService != null -> {
                        simulatorService.simulateInterbankTransfer(
                            fromAccountId = sourceAcc.id,
                            bankCode = resolveBankCode(item.bankName),
                            toAccountNo = item.toAccountNumber,
                            amount = item.amountVnd,
                            idempotencyKey = key,
                            session = session,
                        )
                    }
                    else -> continue
                }
                if (execResult.isSuccess) {
                    scheduledTransferRepository?.recordExecution(session.userId, item.id)
                }
            }
        }
    }

    fun onSelectSourceAccount(accountId: Long) {
        _uiState.update { it.copy(selectedSourceAccountId = accountId, errorMessage = null) }
    }

    fun onShowCreateDialog(show: Boolean) {
        _uiState.update {
            it.copy(
                showCreateDialog = show,
                editingScheduleId = if (!show) null else it.editingScheduleId,
                errorMessage = null,
                draftTitle = if (!show) "" else it.draftTitle,
                draftAccountNumber = if (!show) "" else it.draftAccountNumber,
                draftRecipientName = if (!show) "" else it.draftRecipientName,
                draftAmountInput = if (!show) "" else it.draftAmountInput,
            )
        }
    }

    fun onEditSchedule(schedule: ScheduledTransfer) {
        _uiState.update {
            it.copy(
                showCreateDialog = true,
                editingScheduleId = schedule.id,
                draftTitle = schedule.title,
                draftAccountNumber = schedule.toAccountNumber,
                draftRecipientName = schedule.recipientName,
                draftAmountInput = schedule.amountVnd.toString(),
                draftFrequency = schedule.frequency,
                draftDayInput = schedule.executionDayLabel,
                errorMessage = null,
            )
        }
    }

    fun onDraftTitleChanged(value: String) {
        _uiState.update { it.copy(draftTitle = value.take(60), errorMessage = null) }
    }

    fun onDraftAccountChanged(value: String) {
        _uiState.update { it.copy(draftAccountNumber = value.filter(Char::isDigit).take(20), errorMessage = null) }
    }

    fun onDraftRecipientNameChanged(value: String) {
        _uiState.update { it.copy(draftRecipientName = value.take(50), errorMessage = null) }
    }

    fun onDraftAmountChanged(value: String) {
        _uiState.update { it.copy(draftAmountInput = value.filter(Char::isDigit).take(10), errorMessage = null) }
    }

    fun onDraftFrequencySelected(frequency: RecurrenceFrequency) {
        val defaultDay = when (frequency) {
            RecurrenceFrequency.ONCE -> "Thực hiện 1 lần"
            RecurrenceFrequency.DAILY -> "Hằng ngày lúc 08:00"
            RecurrenceFrequency.WEEKLY -> "Thứ Hai hàng tuần"
            RecurrenceFrequency.MONTHLY -> "Ngày 05 hàng tháng"
            RecurrenceFrequency.QUARTERLY -> "Ngày 01 đầu quý"
            RecurrenceFrequency.YEARLY -> "Ngày 01/01 hằng năm"
        }
        _uiState.update { it.copy(draftFrequency = frequency, draftDayInput = defaultDay) }
    }

    fun onSelectBeneficiaryForDraft(beneficiary: Beneficiary) {
        _uiState.update {
            it.copy(
                draftAccountNumber = beneficiary.accountNumber,
                draftRecipientName = beneficiary.nickname.ifBlank { beneficiary.recipientName },
                errorMessage = null,
            )
        }
    }

    fun createSchedule() {
        val state = _uiState.value
        val title = state.draftTitle.trim()
        val accNo = state.draftAccountNumber.trim()
        val recipient = state.draftRecipientName.trim().ifBlank { "Người nhận $accNo" }
        val amount = state.draftAmountInput.toLongOrNull() ?: 0L

        if (title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập tên lịch chuyển tiền") }
            return
        }
        if (accNo.length < 6) {
            _uiState.update { it.copy(errorMessage = "Số tài khoản nhận phải có ít nhất 6 chữ số") }
            return
        }
        if (amount <= 0L) {
            _uiState.update { it.copy(errorMessage = "Số tiền phải lớn hơn 0") }
            return
        }

        val bankName = state.beneficiaries.firstOrNull { it.accountNumber == accNo }?.bankName ?: "UrBank / Napas 24/7"
        val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
        val cal = java.util.Calendar.getInstance()
        when (state.draftFrequency) {
            RecurrenceFrequency.ONCE -> Unit
            RecurrenceFrequency.DAILY -> cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
            RecurrenceFrequency.WEEKLY -> cal.add(java.util.Calendar.DAY_OF_YEAR, 7)
            RecurrenceFrequency.MONTHLY -> cal.add(java.util.Calendar.MONTH, 1)
            RecurrenceFrequency.QUARTERLY -> cal.add(java.util.Calendar.MONTH, 3)
            RecurrenceFrequency.YEARLY -> cal.add(java.util.Calendar.YEAR, 1)
        }
        val nextRun = sdf.format(cal.time)
        val userId = sessionManager.currentSession?.userId ?: 1L
        val editingId = state.editingScheduleId

        if (editingId != null) {
            val existing = state.schedules.firstOrNull { it.id == editingId }
            val updated = (existing ?: ScheduledTransfer(
                id = editingId,
                title = title,
                recipientName = recipient.uppercase(),
                toAccountNumber = accNo,
                bankName = bankName,
                amountVnd = amount,
                frequency = state.draftFrequency,
                executionDayLabel = state.draftDayInput,
                nextRunDateLabel = nextRun,
                isActive = true,
                executionCount = 0,
            )).copy(
                title = title,
                recipientName = recipient.uppercase(),
                toAccountNumber = accNo,
                bankName = bankName,
                amountVnd = amount,
                frequency = state.draftFrequency,
                executionDayLabel = state.draftDayInput,
                nextRunDateLabel = nextRun,
            )
            _uiState.update {
                it.copy(
                    schedules = it.schedules.map { s -> if (s.id == editingId) updated else s },
                    showCreateDialog = false,
                    editingScheduleId = null,
                    draftTitle = "",
                    draftAccountNumber = "",
                    draftRecipientName = "",
                    draftAmountInput = "",
                    errorMessage = null,
                    successMessage = "Đã cập nhật lịch chuyển tiền \"$title\"",
                )
            }
            if (scheduledTransferRepository != null) {
                viewModelScope.launch {
                    scheduledTransferRepository.updateSchedule(userId, updated)
                }
            }
            return
        }

        val created = ScheduledTransfer(
            id = "sch-${UUID.randomUUID().toString().take(8)}",
            title = title,
            recipientName = recipient.uppercase(),
            toAccountNumber = accNo,
            bankName = bankName,
            amountVnd = amount,
            frequency = state.draftFrequency,
            executionDayLabel = state.draftDayInput,
            nextRunDateLabel = nextRun,
            isActive = true,
            executionCount = 0,
        )

        _uiState.update {
            it.copy(
                schedules = listOf(created) + it.schedules,
                showCreateDialog = false,
                editingScheduleId = null,
                draftTitle = "",
                draftAccountNumber = "",
                draftRecipientName = "",
                draftAmountInput = "",
                errorMessage = null,
                successMessage = "Đã tạo lịch chuyển tiền định kỳ \"$title\"",
            )
        }
        if (scheduledTransferRepository != null) {
            viewModelScope.launch {
                scheduledTransferRepository.createSchedule(userId, created)
            }
        }
    }

    fun toggleScheduleActive(scheduleId: String) {
        val userId = sessionManager.currentSession?.userId ?: 1L
        _uiState.update { state ->
            state.copy(
                schedules = state.schedules.map {
                    if (it.id == scheduleId) it.copy(isActive = !it.isActive) else it
                }
            )
        }
        if (scheduledTransferRepository != null) {
            viewModelScope.launch {
                scheduledTransferRepository.toggleActive(userId, scheduleId)
            }
        }
    }

    fun runNow(scheduleId: String) {
        val target = _uiState.value.schedules.firstOrNull { it.id == scheduleId } ?: return
        if (!target.isActive) {
            _uiState.update { it.copy(errorMessage = "Lịch chuyển tiền đang tạm tắt. Vui lòng bật lại trước khi thực hiện.") }
            return
        }
        val session = sessionManager.currentSession
        if ((transactionService != null || simulatorService != null) && session != null) {
            viewModelScope.launch {
                val activeAccounts = accountRepository.getAccountsByUserIdSync(session.userId)
                    .filter { it.status == "ACTIVE" }
                val preferredId = _uiState.value.selectedSourceAccountId
                val sourceAcc = preferredId?.let { id -> activeAccounts.firstOrNull { it.id == id } }
                    ?: activeAccounts.firstOrNull {
                        it.accountType == com.urbank.app.domain.model.AccountType.CHECKING
                    }
                    ?: activeAccounts.firstOrNull()
                if (sourceAcc == null) {
                    _uiState.update { it.copy(errorMessage = "Không tìm thấy tài khoản thanh toán khả dụng") }
                    return@launch
                }
                if (sourceAcc.balance < target.amountVnd) {
                    _uiState.update { it.copy(errorMessage = "Số dư khả dụng không đủ để thực hiện lệnh định kỳ") }
                    return@launch
                }

                val targetAcc = accountRepository.getAccountByNumber(target.toAccountNumber)
                val key = "sched_${target.id}_${UUID.randomUUID()}"
                val execResult = when {
                    targetAcc != null && transactionService != null && targetAcc.id != sourceAcc.id -> {
                        transactionService.executeTransfer(
                            TransferRequest(
                                fromAccountId = sourceAcc.id,
                                toAccountId = targetAcc.id,
                                amount = target.amountVnd,
                                idempotencyKey = key,
                                note = "Chuyển định kỳ: ${target.title}",
                            ),
                            session,
                        )
                    }
                    simulatorService != null -> {
                        val bankCode = resolveBankCode(target.bankName)
                        simulatorService.simulateInterbankTransfer(
                            fromAccountId = sourceAcc.id,
                            bankCode = bankCode,
                            toAccountNo = target.toAccountNumber,
                            amount = target.amountVnd,
                            idempotencyKey = key,
                            session = session,
                        )
                    }
                    else -> Result.failure(IllegalStateException("Không thể định tuyến tài khoản nhận"))
                }

                execResult
                    .onSuccess {
                        scheduledTransferRepository?.recordExecution(session.userId, scheduleId)
                        val refreshedAccs = accountRepository.getAccountsByUserIdSync(session.userId)
                            .filter { it.status == "ACTIVE" }
                        _uiState.update { state ->
                            state.copy(
                                accounts = refreshedAccs,
                                schedules = if (scheduledTransferRepository == null) {
                                    state.schedules.map {
                                        if (it.id == scheduleId) it.copy(executionCount = it.executionCount + 1) else it
                                    }
                                } else state.schedules,
                                errorMessage = null,
                                successMessage = "Đã chuyển ${CurrencyFormatter.formatVnd(target.amountVnd)} cho \"${target.title}\" thành công!",
                            )
                        }
                    }
                    .onFailure { err ->
                        _uiState.update {
                            it.copy(errorMessage = err.message ?: "Thực hiện lịch chuyển tiền thất bại")
                        }
                    }
            }
            return
        }

        _uiState.update { state ->
            state.copy(
                schedules = state.schedules.map {
                    if (it.id == scheduleId) it.copy(executionCount = it.executionCount + 1) else it
                },
                successMessage = "Đã thực hiện kỳ chuyển khoản \"${target.title}\" (${target.amountVnd} đ) thành công!",
            )
        }
    }

    private fun resolveBankCode(bankName: String): String {
        return when {
            bankName.contains("Techcombank", ignoreCase = true) -> "TCB"
            bankName.contains("BIDV", ignoreCase = true) -> "BIDV"
            bankName.contains("Vietin", ignoreCase = true) -> "CTG"
            bankName.contains("MB", ignoreCase = true) -> "MB"
            bankName.contains("ACB", ignoreCase = true) -> "ACB"
            else -> "VCB"
        }
    }

    fun deleteSchedule(scheduleId: String) {
        val userId = sessionManager.currentSession?.userId ?: 1L
        _uiState.update { state ->
            state.copy(schedules = state.schedules.filterNot { it.id == scheduleId })
        }
        if (scheduledTransferRepository != null) {
            viewModelScope.launch {
                scheduledTransferRepository.deleteSchedule(userId, scheduleId)
            }
        }
    }

    fun clearSuccessMessage() {
        _uiState.update { it.copy(successMessage = null, errorMessage = null) }
    }
}
