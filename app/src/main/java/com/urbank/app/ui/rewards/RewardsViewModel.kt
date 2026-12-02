package com.urbank.app.ui.rewards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.data.repository.LoyaltyRepository
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.LoyaltyProfile
import com.urbank.app.domain.model.LoyaltyTier
import com.urbank.app.domain.model.PointTransaction
import com.urbank.app.domain.model.RedeemedVoucher
import com.urbank.app.domain.model.RewardCategory
import com.urbank.app.domain.model.RewardVoucher
import com.urbank.app.domain.service.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RewardsTab(val label: String, val icon: String) {
    VOUCHERS(label = "Đổi Quà", icon = "🎁"),
    MY_VOUCHERS(label = "Quà Của Tôi", icon = "🎫"),
    TIER_BENEFITS(label = "Hạng Hội Viên", icon = "👑"),
    HISTORY(label = "Lịch Sử Điểm", icon = "📜"),
}

data class RewardsUiState(
    val profile: LoyaltyProfile = LoyaltyProfile(
        userId = 1L,
        pointsBalance = 0,
        totalPointsEarned = 0,
        tier = LoyaltyTier.STANDARD,
    ),
    val availableVouchers: List<RewardVoucher> = emptyList(),
    val filteredVouchers: List<RewardVoucher> = emptyList(),
    val redeemedVouchers: List<RedeemedVoucher> = emptyList(),
    val pointTransactions: List<PointTransaction> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val selectedTab: RewardsTab = RewardsTab.VOUCHERS,
    val selectedCategory: RewardCategory = RewardCategory.ALL,
    val selectedVoucherForRedeem: RewardVoucher? = null,
    val selectedCashbackAccountId: Long? = null,
    val viewingVoucher: RedeemedVoucher? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
)

class RewardsViewModel(
    private val loyaltyRepository: LoyaltyRepository,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val currentUserId: Long
        get() = sessionManager.currentSession?.userId ?: 1L

    private val _uiState = MutableStateFlow(RewardsUiState(isLoading = true))
    val uiState: StateFlow<RewardsUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val userId = currentUserId

            combine(
                loyaltyRepository.observeProfile(userId),
                loyaltyRepository.observeAvailableVouchers(),
                loyaltyRepository.observeRedeemedVouchers(userId),
                loyaltyRepository.observePointTransactions(userId),
                accountRepository.observeAccountsByUserId(userId),
            ) { profile, vouchers, redeemed, transactions, accounts ->
                val currentCategory = _uiState.value.selectedCategory
                val filtered = if (currentCategory == RewardCategory.ALL) {
                    vouchers
                } else {
                    vouchers.filter { it.category == currentCategory }
                }

                _uiState.update { current ->
                    current.copy(
                        profile = profile,
                        availableVouchers = vouchers,
                        filteredVouchers = filtered,
                        redeemedVouchers = redeemed,
                        pointTransactions = transactions,
                        accounts = accounts,
                        selectedCashbackAccountId = current.selectedCashbackAccountId ?: accounts.firstOrNull()?.id,
                        isLoading = false,
                    )
                }
            }.collect {}
        }
    }

    fun selectTab(tab: RewardsTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectCategory(category: RewardCategory) {
        _uiState.update { current ->
            val filtered = if (category == RewardCategory.ALL) {
                current.availableVouchers
            } else {
                current.availableVouchers.filter { it.category == category }
            }
            current.copy(selectedCategory = category, filteredVouchers = filtered)
        }
    }

    fun openRedeemDialog(voucher: RewardVoucher) {
        _uiState.update {
            it.copy(
                selectedVoucherForRedeem = voucher,
                selectedCashbackAccountId = it.selectedCashbackAccountId ?: it.accounts.firstOrNull()?.id,
                errorMessage = null,
            )
        }
    }

    fun closeRedeemDialog() {
        _uiState.update { it.copy(selectedVoucherForRedeem = null) }
    }

    fun selectCashbackAccount(accountId: Long) {
        _uiState.update { it.copy(selectedCashbackAccountId = accountId) }
    }

    fun confirmRedeem() {
        val voucher = _uiState.value.selectedVoucherForRedeem ?: return
        val targetAccountId = if (voucher.category == RewardCategory.CASHBACK) {
            _uiState.value.selectedCashbackAccountId ?: _uiState.value.accounts.firstOrNull()?.id
        } else null

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = loyaltyRepository.redeemVoucher(
                userId = currentUserId,
                voucherId = voucher.id,
                targetAccountId = targetAccountId,
            )

            result.fold(
                onSuccess = { redeemed ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedVoucherForRedeem = null,
                            viewingVoucher = redeemed,
                            successMessage = "Đổi voucher \"${voucher.title}\" thành công!",
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Đổi quà thất bại. Vui lòng thử lại.",
                        )
                    }
                }
            )
        }
    }

    fun openVoucherDetails(voucher: RedeemedVoucher) {
        _uiState.update { it.copy(viewingVoucher = voucher) }
    }

    fun closeVoucherDetails() {
        _uiState.update { it.copy(viewingVoucher = null) }
    }

    fun markVoucherUsed(id: String) {
        viewModelScope.launch {
            loyaltyRepository.markVoucherUsed(id)
                .onSuccess {
                    _uiState.update { current ->
                        current.copy(
                            viewingVoucher = if (current.viewingVoucher?.id == id) null else current.viewingVoucher,
                            successMessage = "Đã xác nhận sử dụng & xóa voucher khỏi danh sách!",
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(errorMessage = err.message ?: "Không thể xóa voucher") }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
