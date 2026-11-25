package com.mebanking.app.ui.splitbill

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.repository.BeneficiaryRepository
import com.mebanking.app.domain.model.Beneficiary
import com.mebanking.app.domain.model.SplitBillGroup
import com.mebanking.app.domain.model.SplitMode
import com.mebanking.app.domain.model.SplitParticipant
import com.mebanking.app.domain.service.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class SplitBillUiState(
    val bills: List<SplitBillGroup> = seedBills(),
    val savedBeneficiaries: List<Beneficiary> = emptyList(),
    val showCreateDialog: Boolean = false,
    val draftTitle: String = "",
    val draftAmountInput: String = "",
    val selectedParticipantIds: Set<String> = emptySet(),
    val includeSelf: Boolean = true,
    val errorMessage: String? = null,
) {
    val totalPendingToCollectVnd: Long
        get() = bills.sumOf { bill ->
            bill.participants.filter { !it.isPaid && !it.isCurrentUser }.sumOf { it.amountVnd }
        }

    val activeBillsCount: Int
        get() = bills.count { !it.isFullySettled }

    companion object {
        fun seedBills(): List<SplitBillGroup> = listOf(
            SplitBillGroup(
                id = "sb-1",
                title = "Ăn tối team dự án",
                totalAmountVnd = 1_200_000L,
                splitMode = SplitMode.EQUAL,
                participants = listOf(
                    SplitParticipant("self", "Tôi (Chủ chi)", null, "😎", 400_000L, isPaid = true, isCurrentUser = true),
                    SplitParticipant("ben-1", "TRẦN VĂN B", "200123456789", "🧑‍💻", 400_000L, isPaid = true),
                    SplitParticipant("ben-4", "HOÀNG MINH QUÂN", "1903668899", "🚀", 400_000L, isPaid = false),
                ),
            ),
            SplitBillGroup(
                id = "sb-2",
                title = "Tiền điện & Internet tháng 11",
                totalAmountVnd = 900_000L,
                splitMode = SplitMode.EQUAL,
                participants = listOf(
                    SplitParticipant("self", "Tôi (Chủ chi)", null, "😎", 450_000L, isPaid = true, isCurrentUser = true),
                    SplitParticipant("ben-3", "NGUYỄN THỊ MAI", "001100223344", "🏡", 450_000L, isPaid = false),
                ),
            ),
        )
    }
}

class SplitBillViewModel(
    private val beneficiaryRepository: BeneficiaryRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SplitBillUiState())
    val uiState: StateFlow<SplitBillUiState> = _uiState.asStateFlow()

    init {
        loadBeneficiaries()
    }

    private fun loadBeneficiaries() {
        val userId = sessionManager.currentSession?.userId ?: 1L
        viewModelScope.launch {
            beneficiaryRepository.observeBeneficiaries(userId).collect { list ->
                _uiState.update { it.copy(savedBeneficiaries = list) }
            }
        }
    }

    fun onShowCreateDialog(show: Boolean) {
        _uiState.update {
            it.copy(
                showCreateDialog = show,
                errorMessage = null,
                draftTitle = if (!show) "" else it.draftTitle,
                draftAmountInput = if (!show) "" else it.draftAmountInput,
                selectedParticipantIds = if (!show) emptySet() else it.selectedParticipantIds,
            )
        }
    }

    fun onDraftTitleChanged(title: String) {
        _uiState.update { it.copy(draftTitle = title.take(60), errorMessage = null) }
    }

    fun onDraftAmountChanged(input: String) {
        _uiState.update { it.copy(draftAmountInput = input.filter(Char::isDigit).take(10), errorMessage = null) }
    }

    fun onToggleIncludeSelf() {
        _uiState.update { it.copy(includeSelf = !it.includeSelf, errorMessage = null) }
    }

    fun onToggleBeneficiarySelection(beneficiaryId: String) {
        _uiState.update { state ->
            val updated = state.selectedParticipantIds.toMutableSet()
            if (!updated.add(beneficiaryId)) {
                updated.remove(beneficiaryId)
            }
            state.copy(selectedParticipantIds = updated, errorMessage = null)
        }
    }

    fun createSplitBill() {
        val state = _uiState.value
        val title = state.draftTitle.trim()
        val totalAmount = state.draftAmountInput.toLongOrNull() ?: 0L

        if (title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập tên hóa đơn") }
            return
        }
        if (totalAmount <= 0L) {
            _uiState.update { it.copy(errorMessage = "Số tiền hóa đơn phải lớn hơn 0") }
            return
        }
        val selectedFriends = state.savedBeneficiaries.filter { it.id in state.selectedParticipantIds }
        val totalParticipants = selectedFriends.size + if (state.includeSelf) 1 else 0
        if (totalParticipants < 2) {
            _uiState.update { it.copy(errorMessage = "Cần ít nhất 2 thành viên để chia hóa đơn") }
            return
        }

        val baseShare = totalAmount / totalParticipants
        val remainder = totalAmount % totalParticipants

        val participants = buildList {
            if (state.includeSelf) {
                add(
                    SplitParticipant(
                        id = "self",
                        name = "Tôi (Chủ chi)",
                        accountNumber = null,
                        avatarEmoji = "😎",
                        amountVnd = baseShare + remainder,
                        isPaid = true,
                        isCurrentUser = true,
                    )
                )
            }
            selectedFriends.forEachIndexed { index, ben ->
                val extra = if (!state.includeSelf && index == 0) remainder else 0L
                add(
                    SplitParticipant(
                        id = ben.id,
                        name = ben.nickname.ifBlank { ben.recipientName },
                        accountNumber = ben.accountNumber,
                        avatarEmoji = ben.avatarEmoji,
                        amountVnd = baseShare + extra,
                        isPaid = false,
                        isCurrentUser = false,
                    )
                )
            }
        }

        val newGroup = SplitBillGroup(
            id = "sb-${UUID.randomUUID().toString().take(8)}",
            title = title,
            totalAmountVnd = totalAmount,
            splitMode = SplitMode.EQUAL,
            participants = participants,
        )

        _uiState.update {
            it.copy(
                bills = listOf(newGroup) + it.bills,
                showCreateDialog = false,
                draftTitle = "",
                draftAmountInput = "",
                selectedParticipantIds = emptySet(),
                errorMessage = null,
            )
        }
    }

    fun toggleParticipantPaid(billId: String, participantId: String) {
        _uiState.update { state ->
            val updatedBills = state.bills.map { bill ->
                if (bill.id != billId) bill
                else {
                    bill.copy(
                        participants = bill.participants.map { p ->
                            if (p.id == participantId && !p.isCurrentUser) p.copy(isPaid = !p.isPaid)
                            else p
                        }
                    )
                }
            }
            state.copy(bills = updatedBills)
        }
    }

    fun deleteBill(billId: String) {
        _uiState.update { state ->
            state.copy(bills = state.bills.filterNot { it.id == billId })
        }
    }
}
