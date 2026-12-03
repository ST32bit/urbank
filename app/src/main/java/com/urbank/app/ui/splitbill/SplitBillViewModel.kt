package com.urbank.app.ui.splitbill

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.local.entity.TransactionEntity
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.data.repository.BeneficiaryRepository
import com.urbank.app.data.repository.NotificationRepository
import com.urbank.app.data.repository.SplitBillRepository
import com.urbank.app.data.repository.TransactionRepository
import com.urbank.app.domain.model.BankNotification
import com.urbank.app.domain.model.Beneficiary
import com.urbank.app.domain.model.NotificationType
import com.urbank.app.domain.model.SplitBillGroup
import com.urbank.app.domain.model.SplitMode
import com.urbank.app.domain.model.SplitParticipant
import com.urbank.app.domain.model.TransactionType
import com.urbank.app.domain.service.SessionManager
import com.urbank.app.domain.util.CurrencyFormatter
import com.urbank.app.domain.util.VietQrPayload
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class SplitQrRequest(
    val billTitle: String,
    val participant: SplitParticipant,
    val receiveAccountNumber: String,
    val qrPayload: String,
)

data class SplitBillUiState(
    val bills: List<SplitBillGroup> = seedBills(),
    val savedBeneficiaries: List<Beneficiary> = emptyList(),
    val recentExpenses: List<TransactionEntity> = emptyList(),
    val receiveAccountNumber: String = "100123456789",
    val showCreateDialog: Boolean = false,
    val draftTitle: String = "",
    val draftAmountInput: String = "",
    val draftSplitMode: SplitMode = SplitMode.EQUAL,
    val draftCustomAmounts: Map<String, String> = emptyMap(),
    val selectedParticipantIds: Set<String> = emptySet(),
    val includeSelf: Boolean = true,
    val activeQrRequest: SplitQrRequest? = null,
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
    private val splitBillRepository: SplitBillRepository? = null,
    private val notificationRepository: NotificationRepository? = null,
    private val transactionRepository: TransactionRepository? = null,
    private val accountRepository: AccountRepository? = null,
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
        if (splitBillRepository != null) {
            viewModelScope.launch {
                splitBillRepository.observeSplitBills(userId).collect { groups ->
                    _uiState.update { it.copy(bills = groups) }
                }
            }
        }
        if (transactionRepository != null) {
            viewModelScope.launch {
                transactionRepository.getTransactionsForUser(userId)
                    .catch { }
                    .collect { txs ->
                        val outgoing = txs.filter {
                            it.type != TransactionType.DEPOSIT && it.amount > 0L
                        }.take(6)
                        _uiState.update { it.copy(recentExpenses = outgoing) }
                    }
            }
        }
        if (accountRepository != null) {
            viewModelScope.launch {
                runCatching { accountRepository.getAccountsByUserIdSync(userId) }
                    .getOrNull()
                    ?.firstOrNull()
                    ?.accountNumber
                    ?.let { accNo ->
                        _uiState.update { it.copy(receiveAccountNumber = accNo) }
                    }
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
                draftSplitMode = if (!show) SplitMode.EQUAL else it.draftSplitMode,
                draftCustomAmounts = if (!show) emptyMap() else it.draftCustomAmounts,
                selectedParticipantIds = if (!show) emptySet() else it.selectedParticipantIds,
            )
        }
    }

    fun onPickRecentTransaction(tx: TransactionEntity) {
        val title = (tx.note?.takeIf { it.isNotBlank() } ?: "Chia tiền giao dịch #${tx.id}").take(55)
        _uiState.update {
            it.copy(
                draftTitle = title,
                draftAmountInput = tx.amount.toString(),
                errorMessage = null,
            )
        }
    }

    fun onSplitModeChanged(mode: SplitMode) {
        _uiState.update { it.copy(draftSplitMode = mode, errorMessage = null) }
    }

    fun onCustomAmountChanged(participantId: String, amountInput: String) {
        val digits = amountInput.filter(Char::isDigit).take(10)
        _uiState.update { state ->
            state.copy(
                draftCustomAmounts = state.draftCustomAmounts + (participantId to digits),
                errorMessage = null,
            )
        }
    }

    fun openParticipantQr(group: SplitBillGroup, participant: SplitParticipant) {
        val accNo = _uiState.value.receiveAccountNumber.ifBlank { "100123456789" }
        val payload = runCatching {
            VietQrPayload.build(
                accountNumber = accNo,
                amount = participant.amountVnd,
                purpose = "Chia bill ${group.title.take(16)}",
            )
        }.getOrDefault("")
        _uiState.update {
            it.copy(
                activeQrRequest = SplitQrRequest(
                    billTitle = group.title,
                    participant = participant,
                    receiveAccountNumber = accNo,
                    qrPayload = payload,
                ),
            )
        }
    }

    fun dismissParticipantQr() {
        _uiState.update { it.copy(activeQrRequest = null) }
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

        val participants = when (state.draftSplitMode) {
            SplitMode.CUSTOM -> {
                val built = buildList {
                    if (state.includeSelf) {
                        val amt = state.draftCustomAmounts["self"]?.toLongOrNull() ?: 0L
                        add(
                            SplitParticipant(
                                id = "self",
                                name = "Tôi (Chủ chi)",
                                accountNumber = null,
                                avatarEmoji = "😎",
                                amountVnd = amt,
                                isPaid = true,
                                isCurrentUser = true,
                            )
                        )
                    }
                    selectedFriends.forEach { ben ->
                        val amt = state.draftCustomAmounts[ben.id]?.toLongOrNull() ?: 0L
                        add(
                            SplitParticipant(
                                id = ben.id,
                                name = ben.nickname.ifBlank { ben.recipientName },
                                accountNumber = ben.accountNumber,
                                avatarEmoji = ben.avatarEmoji,
                                amountVnd = amt,
                                isPaid = false,
                                isCurrentUser = false,
                            )
                        )
                    }
                }
                if (built.any { it.amountVnd <= 0L }) {
                    _uiState.update { it.copy(errorMessage = "Mỗi thành viên cần có số tiền lớn hơn 0 ₫") }
                    return
                }
                val allocated = built.sumOf { it.amountVnd }
                if (allocated != totalAmount) {
                    _uiState.update {
                        it.copy(
                            errorMessage = "Tổng tiền từng người (${CurrencyFormatter.formatVnd(allocated)}) chưa khớp tổng bill (${CurrencyFormatter.formatVnd(totalAmount)})",
                        )
                    }
                    return
                }
                built
            }
            SplitMode.PERCENTAGE -> {
                val entries = buildList {
                    if (state.includeSelf) add("self" to (state.draftCustomAmounts["self"]?.toLongOrNull() ?: 0L))
                    selectedFriends.forEach { ben ->
                        add(ben.id to (state.draftCustomAmounts[ben.id]?.toLongOrNull() ?: 0L))
                    }
                }
                if (entries.any { it.second <= 0L }) {
                    _uiState.update { it.copy(errorMessage = "Mỗi thành viên cần có tỷ lệ phần trăm lớn hơn 0%") }
                    return
                }
                val totalPct = entries.sumOf { it.second }
                if (totalPct != 100L) {
                    _uiState.update {
                        it.copy(errorMessage = "Tổng tỷ lệ phần trăm ($totalPct%) phải bằng đúng 100%")
                    }
                    return
                }
                val rawAmounts = entries.map { (id, pct) -> id to (totalAmount * pct) / 100L }.toMap()
                val diff = totalAmount - rawAmounts.values.sum()
                buildList {
                    if (state.includeSelf) {
                        add(
                            SplitParticipant(
                                id = "self",
                                name = "Tôi (Chủ chi)",
                                accountNumber = null,
                                avatarEmoji = "😎",
                                amountVnd = (rawAmounts["self"] ?: 0L) + diff,
                                isPaid = true,
                                isCurrentUser = true,
                            )
                        )
                    }
                    selectedFriends.forEachIndexed { index, ben ->
                        val extra = if (!state.includeSelf && index == 0) diff else 0L
                        add(
                            SplitParticipant(
                                id = ben.id,
                                name = ben.nickname.ifBlank { ben.recipientName },
                                accountNumber = ben.accountNumber,
                                avatarEmoji = ben.avatarEmoji,
                                amountVnd = (rawAmounts[ben.id] ?: 0L) + extra,
                                isPaid = false,
                                isCurrentUser = false,
                            )
                        )
                    }
                }
            }
            SplitMode.EQUAL -> {
                val baseShare = totalAmount / totalParticipants
                val remainder = totalAmount % totalParticipants
                buildList {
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
            }
        }

        val newGroup = SplitBillGroup(
            id = "sb-${UUID.randomUUID().toString().take(8)}",
            title = title,
            totalAmountVnd = totalAmount,
            splitMode = state.draftSplitMode,
            participants = participants,
        )

        val userId = sessionManager.currentSession?.userId ?: 1L
        _uiState.update {
            it.copy(
                bills = listOf(newGroup) + it.bills,
                showCreateDialog = false,
                draftTitle = "",
                draftAmountInput = "",
                draftSplitMode = SplitMode.EQUAL,
                draftCustomAmounts = emptyMap(),
                selectedParticipantIds = emptySet(),
                errorMessage = null,
            )
        }
        if (splitBillRepository != null || notificationRepository != null) {
            val senderName = sessionManager.currentSession?.fullName?.takeIf { it.isNotBlank() } ?: "Bạn bè"
            viewModelScope.launch {
                splitBillRepository?.createSplitBill(userId, newGroup)
                notificationRepository?.addNotification(
                    BankNotification(
                        userId = userId,
                        title = "Tạo nhóm chia hóa đơn \"$title\"",
                        message = "Đã chia ${CurrencyFormatter.formatVnd(totalAmount)} cho $totalParticipants thành viên.",
                        type = NotificationType.SYSTEM,
                    ),
                )
                if (accountRepository != null && notificationRepository != null) {
                    participants.filter { !it.isCurrentUser && !it.accountNumber.isNullOrBlank() }.forEach { member ->
                        val memberAcc = member.accountNumber?.let { accNo -> accountRepository.getAccountByNumber(accNo) }
                        if (memberAcc != null && memberAcc.userId != userId) {
                            notificationRepository.addNotification(
                                BankNotification(
                                    userId = memberAcc.userId,
                                    title = "Lời mời chia tiền: $title",
                                    message = "$senderName mời bạn thanh toán phần ${CurrencyFormatter.formatVnd(member.amountVnd)} cho hóa đơn \"$title\".",
                                    type = NotificationType.BALANCE_FLUCTUATION,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }

    fun toggleParticipantPaid(billId: String, participantId: String) {
        val userId = sessionManager.currentSession?.userId ?: 1L
        var settledBillTitle: String? = null
        _uiState.update { state ->
            val updatedBills = state.bills.map { bill ->
                if (bill.id != billId) bill
                else {
                    val updated = bill.copy(
                        participants = bill.participants.map { p ->
                            if (p.id == participantId && !p.isCurrentUser) p.copy(isPaid = !p.isPaid)
                            else p
                        }
                    )
                    if (updated.isFullySettled) {
                        settledBillTitle = updated.title
                    }
                    updated
                }
            }
            state.copy(bills = updatedBills)
        }
        if (splitBillRepository != null || notificationRepository != null) {
            viewModelScope.launch {
                splitBillRepository?.toggleParticipantPaid(billId, participantId)
                settledBillTitle?.let { title ->
                    notificationRepository?.addNotification(
                        BankNotification(
                            userId = userId,
                            title = "Nhóm \"$title\" đã thanh toán đủ",
                            message = "Tất cả thành viên trong nhóm chia tiền \"$title\" đã hoàn tất đóng góp.",
                            type = NotificationType.SYSTEM,
                        ),
                    )
                }
            }
        }
    }

    fun deleteBill(billId: String) {
        _uiState.update { state ->
            state.copy(bills = state.bills.filterNot { it.id == billId })
        }
        if (splitBillRepository != null) {
            viewModelScope.launch {
                splitBillRepository.deleteSplitBill(billId)
            }
        }
    }
}
