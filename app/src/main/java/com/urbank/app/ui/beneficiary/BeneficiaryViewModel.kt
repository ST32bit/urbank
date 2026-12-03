package com.urbank.app.ui.beneficiary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.repository.BeneficiaryRepository
import com.urbank.app.domain.model.Beneficiary
import com.urbank.app.domain.service.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class BeneficiaryUiState(
    val isLoading: Boolean = true,
    val allBeneficiaries: List<Beneficiary> = emptyList(),
    val searchQuery: String = "",
    val showAddDialog: Boolean = false,
    val editingBeneficiary: Beneficiary? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
) {
    val filteredBeneficiaries: List<Beneficiary>
        get() {
            if (searchQuery.isBlank()) return allBeneficiaries
            val q = searchQuery.trim().lowercase()
            return allBeneficiaries.filter { b ->
                b.recipientName.lowercase().contains(q) ||
                b.nickname.lowercase().contains(q) ||
                b.accountNumber.lowercase().contains(q) ||
                b.bankName.lowercase().contains(q)
            }
        }
}

class BeneficiaryViewModel(
    private val beneficiaryRepository: BeneficiaryRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BeneficiaryUiState())
    val uiState: StateFlow<BeneficiaryUiState> = _uiState.asStateFlow()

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
            _uiState.update { it.copy(isLoading = true) }
            beneficiaryRepository.observeBeneficiaries(session.userId).collect { list ->
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        allBeneficiaries = list,
                    )
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openAddDialog() {
        _uiState.update { it.copy(showAddDialog = true, errorMessage = null) }
    }

    fun dismissAddDialog() {
        _uiState.update { it.copy(showAddDialog = false, errorMessage = null) }
    }

    fun openEditNicknameDialog(beneficiary: Beneficiary) {
        _uiState.update { it.copy(editingBeneficiary = beneficiary, errorMessage = null) }
    }

    fun dismissEditNicknameDialog() {
        _uiState.update { it.copy(editingBeneficiary = null, errorMessage = null) }
    }

    fun addBeneficiary(
        accountNumber: String,
        recipientName: String,
        nickname: String,
        bankName: String,
    ) {
        val session = sessionManager.currentSession ?: return
        if (accountNumber.isBlank() || recipientName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập đầy đủ số tài khoản và tên người nhận") }
            return
        }

        viewModelScope.launch {
            val emoji = when {
                nickname.contains("bạn", ignoreCase = true) || nickname.contains("thân", ignoreCase = true) -> "🧑‍💻"
                nickname.contains("nhà", ignoreCase = true) || nickname.contains("trọ", ignoreCase = true) -> "🏡"
                nickname.contains("công", ignoreCase = true) || nickname.contains("việc", ignoreCase = true) -> "💼"
                else -> "👤"
            }
            val binMap = mapOf(
                "UrBank Nội bộ" to "970422",
                "Vietcombank" to "970436",
                "Techcombank" to "970407",
                "MBBank" to "970422",
                "BIDV" to "970418",
                "VietinBank" to "970415",
            )
            val resolvedBankName = bankName.ifBlank { "UrBank Nội bộ" }
            val resolvedBin = binMap[resolvedBankName] ?: "970422"
            val newBeneficiary = Beneficiary(
                id = UUID.randomUUID().toString(),
                userId = session.userId,
                accountNumber = accountNumber.trim(),
                recipientName = recipientName.trim(),
                nickname = nickname.trim().ifBlank { recipientName.trim() },
                bankName = resolvedBankName,
                bankBin = resolvedBin,
                avatarEmoji = emoji,
                isFavorite = true,
            )

            val result = beneficiaryRepository.addBeneficiary(newBeneficiary)
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        showAddDialog = false,
                        successMessage = "Đã lưu '${newBeneficiary.nickname}' vào danh bạ thụ hưởng",
                        errorMessage = null,
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Không thể thêm người thụ hưởng") }
            }
        }
    }

    fun updateNickname(id: String, newNickname: String) {
        if (newNickname.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Biệt danh không được để trống") }
            return
        }
        viewModelScope.launch {
            val result = beneficiaryRepository.updateNickname(id, newNickname)
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        editingBeneficiary = null,
                        successMessage = "Đã cập nhật biệt danh người thụ hưởng",
                        errorMessage = null,
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Không thể cập nhật biệt danh") }
            }
        }
    }

    fun updateBeneficiary(
        id: String,
        accountNumber: String,
        recipientName: String,
        nickname: String,
        bankName: String,
    ) {
        if (accountNumber.isBlank() || recipientName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập đầy đủ số tài khoản và tên người nhận") }
            return
        }
        val binMap = mapOf(
            "UrBank Nội bộ" to "970422",
            "Vietcombank" to "970436",
            "Techcombank" to "970407",
            "MBBank" to "970422",
            "BIDV" to "970418",
            "VietinBank" to "970415",
        )
        val resolvedBank = bankName.ifBlank { "UrBank Nội bộ" }
        viewModelScope.launch {
            val result = beneficiaryRepository.updateBeneficiary(
                id = id,
                accountNumber = accountNumber,
                recipientName = recipientName,
                nickname = nickname,
                bankName = resolvedBank,
                bankBin = binMap[resolvedBank] ?: "970422",
            )
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        editingBeneficiary = null,
                        successMessage = "Đã cập nhật thông tin người thụ hưởng",
                        errorMessage = null,
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Không thể cập nhật thông tin") }
            }
        }
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch {
            beneficiaryRepository.toggleFavorite(id)
                .onSuccess { fav ->
                    _uiState.update {
                        it.copy(
                            successMessage = if (fav) "Đã ghim lên đầu danh bạ yêu thích" else "Đã bỏ ghim khỏi yêu thích",
                            errorMessage = null,
                        )
                    }
                }
        }
    }

    fun deleteBeneficiary(id: String) {
        viewModelScope.launch {
            val result = beneficiaryRepository.deleteBeneficiary(id)
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        successMessage = "Đã xóa người thụ hưởng khỏi danh bạ",
                        errorMessage = null,
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Không thể xóa người thụ hưởng") }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
