package com.mebanking.app.ui.scheduled

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.BeneficiaryRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.Beneficiary
import com.mebanking.app.domain.model.RecurrenceFrequency
import com.mebanking.app.domain.model.ScheduledTransfer
import com.mebanking.app.domain.service.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ScheduledTransferUiState(
    val schedules: List<ScheduledTransfer> = seedSchedules(),
    val accounts: List<Account> = emptyList(),
    val beneficiaries: List<Beneficiary> = emptyList(),
    val showCreateDialog: Boolean = false,
    val draftTitle: String = "",
    val draftAccountNumber: String = "",
    val draftRecipientName: String = "",
    val draftAmountInput: String = "",
    val draftFrequency: RecurrenceFrequency = RecurrenceFrequency.MONTHLY,
    val draftDayInput: String = "Ngày 05 hàng tháng",
    val errorMessage: String? = null,
    val successMessage: String? = null,
) {
    val activeCount: Int
        get() = schedules.count { it.isActive }

    val totalMonthlyCommitmentVnd: Long
        get() = schedules.filter { it.isActive }.sumOf {
            when (it.frequency) {
                RecurrenceFrequency.WEEKLY -> it.amountVnd * 4
                RecurrenceFrequency.MONTHLY -> it.amountVnd
                RecurrenceFrequency.QUARTERLY -> it.amountVnd / 3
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
                bankName = "MEbanking Nội bộ",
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
                bankName = "MEbanking Nội bộ",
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
            _uiState.update { it.copy(accounts = accs) }
        }
        viewModelScope.launch {
            beneficiaryRepository.observeBeneficiaries(userId).collect { list ->
                _uiState.update { it.copy(beneficiaries = list) }
            }
        }
    }

    fun onShowCreateDialog(show: Boolean) {
        _uiState.update {
            it.copy(
                showCreateDialog = show,
                errorMessage = null,
                draftTitle = if (!show) "" else it.draftTitle,
                draftAccountNumber = if (!show) "" else it.draftAccountNumber,
                draftRecipientName = if (!show) "" else it.draftRecipientName,
                draftAmountInput = if (!show) "" else it.draftAmountInput,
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
            RecurrenceFrequency.WEEKLY -> "Thứ Hai hàng tuần"
            RecurrenceFrequency.MONTHLY -> "Ngày 05 hàng tháng"
            RecurrenceFrequency.QUARTERLY -> "Ngày 01 đầu quý"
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

        val bankName = state.beneficiaries.firstOrNull { it.accountNumber == accNo }?.bankName ?: "MEbanking / Napas 24/7"
        val nextRun = when (state.draftFrequency) {
            RecurrenceFrequency.WEEKLY -> "02/12/2026"
            RecurrenceFrequency.MONTHLY -> "05/12/2026"
            RecurrenceFrequency.QUARTERLY -> "01/01/2027"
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
                draftTitle = "",
                draftAccountNumber = "",
                draftRecipientName = "",
                draftAmountInput = "",
                errorMessage = null,
                successMessage = "Đã tạo lịch chuyển tiền định kỳ \"$title\"",
            )
        }
    }

    fun toggleScheduleActive(scheduleId: String) {
        _uiState.update { state ->
            state.copy(
                schedules = state.schedules.map {
                    if (it.id == scheduleId) it.copy(isActive = !it.isActive) else it
                }
            )
        }
    }

    fun runNow(scheduleId: String) {
        _uiState.update { state ->
            val target = state.schedules.firstOrNull { it.id == scheduleId } ?: return@update state
            state.copy(
                schedules = state.schedules.map {
                    if (it.id == scheduleId) it.copy(executionCount = it.executionCount + 1) else it
                },
                successMessage = "Đã thực hiện kỳ chuyển khoản \"${target.title}\" (${target.amountVnd} đ) thành công!",
            )
        }
    }

    fun deleteSchedule(scheduleId: String) {
        _uiState.update { state ->
            state.copy(schedules = state.schedules.filterNot { it.id == scheduleId })
        }
    }

    fun clearSuccessMessage() {
        _uiState.update { it.copy(successMessage = null) }
    }
}
