package com.urbank.app.ui.cards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.data.repository.CardRepository
import com.urbank.app.data.repository.SecurityRepository
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.BankCard
import com.urbank.app.domain.model.CardSkin
import com.urbank.app.domain.service.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CardUiState(
    val isLoading: Boolean = true,
    val cards: List<BankCard> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val selectedCardIndex: Int = 0,
    val isCvvVisible: Boolean = false,
    val isCardNumberVisible: Boolean = false,
    val isIssuingCard: Boolean = false,
    val isBiometricsEnabled: Boolean = true,
    val successMessage: String? = null,
    val errorMessage: String? = null,
    val showLimitDialog: Boolean = false,
    val showPinDialog: Boolean = false,
    val showIssueDialog: Boolean = false,
    val showSkinDialog: Boolean = false,
) {
    val selectedCard: BankCard?
        get() = cards.getOrNull(selectedCardIndex)
}

class CardViewModel(
    private val cardRepository: CardRepository,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
    private val securityRepository: SecurityRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CardUiState())
    val uiState: StateFlow<CardUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        val session = sessionManager.currentSession
        if (session == null) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Phiên đăng nhập đã hết hạn") }
            return
        }

        if (securityRepository != null) {
            viewModelScope.launch {
                securityRepository.observeSettings(session.userId).collect { settings ->
                    _uiState.update { it.copy(isBiometricsEnabled = settings.biometricLoginEnabled) }
                }
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            runCatching { cardRepository.seedDefaultsIfEmpty(session.userId) }
            val accounts = accountRepository.getAccountsByUserIdSync(session.userId)
            cardRepository.observeCardsByUserId(session.userId).collect { cards ->
                _uiState.update { current ->
                    val nextIndex = if (current.selectedCardIndex >= cards.size) 0 else current.selectedCardIndex
                    cards.getOrNull(nextIndex)?.let { active ->
                        cardRepository.setSelectedCardForUser(session.userId, active.id)
                    }
                    current.copy(
                        isLoading = false,
                        cards = cards,
                        accounts = accounts,
                        selectedCardIndex = nextIndex,
                    )
                }
            }
        }
    }

    fun onSelectCard(index: Int) {
        if (index in _uiState.value.cards.indices) {
            val session = sessionManager.currentSession
            val card = _uiState.value.cards[index]
            if (session != null) {
                cardRepository.setSelectedCardForUser(session.userId, card.id)
            }
            _uiState.update { it.copy(selectedCardIndex = index, isCvvVisible = false, isCardNumberVisible = false) }
        }
    }

    suspend fun verifyAppPin(pin: String): Boolean {
        val session = sessionManager.currentSession ?: return false
        return securityRepository?.verifySmartOtpPin(session.userId, pin.trim()) ?: false
    }

    fun toggleCvvVisibility() {
        _uiState.update { it.copy(isCvvVisible = !it.isCvvVisible) }
    }

    fun toggleCardNumberVisibility() {
        _uiState.update { it.copy(isCardNumberVisible = !it.isCardNumberVisible) }
    }

    fun toggleCardLock(cardId: Long) {
        viewModelScope.launch {
            val result = cardRepository.toggleCardLock(cardId)
            result.onSuccess { isLocked ->
                val msg = if (isLocked) "Đã khóa thẻ an toàn thành công" else "Đã mở khóa thẻ thành công"
                _uiState.update { it.copy(successMessage = msg, errorMessage = null) }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Không thể đổi trạng thái khóa thẻ") }
            }
        }
    }

    fun toggleOnlinePayment(cardId: Long) {
        viewModelScope.launch {
            val result = cardRepository.toggleOnlinePayment(cardId)
            result.onSuccess { enabled ->
                val msg = if (enabled) "Đã bật thanh toán trực tuyến" else "Đã tắt thanh toán trực tuyến"
                _uiState.update { it.copy(successMessage = msg, errorMessage = null) }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun toggleInternationalPayment(cardId: Long) {
        viewModelScope.launch {
            val result = cardRepository.toggleInternationalPayment(cardId)
            result.onSuccess { enabled ->
                val msg = if (enabled) "Đã bật thanh toán quốc tế" else "Đã tắt thanh toán quốc tế"
                _uiState.update { it.copy(successMessage = msg, errorMessage = null) }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun updateDailyLimit(cardId: Long, limit: Long) {
        viewModelScope.launch {
            val result = cardRepository.updateDailyLimit(cardId, limit)
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        showLimitDialog = false,
                        successMessage = "Đã cập nhật hạn mức chi tiêu thành công",
                        errorMessage = null,
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun issueVirtualCard(accountId: Long) {
        issueInternationalCard(accountId, com.urbank.app.domain.model.CardType.MASTERCARD_VIRTUAL)
    }

    fun issueInternationalCard(
        accountId: Long,
        cardType: com.urbank.app.domain.model.CardType,
    ) {
        val session = sessionManager.currentSession ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isIssuingCard = true) }
            val result = if (cardType == com.urbank.app.domain.model.CardType.MASTERCARD_VIRTUAL) {
                cardRepository.issueVirtualCard(session.userId, accountId, session.fullName)
            } else {
                cardRepository.issueInternationalCard(session.userId, accountId, session.fullName, cardType)
            }
            val label = if (cardType == com.urbank.app.domain.model.CardType.VISA_PLATINUM) {
                "Visa Platinum Quốc tế"
            } else {
                "Mastercard Quốc tế"
            }
            result.onSuccess {
                _uiState.update { state ->
                    state.copy(
                        isIssuingCard = false,
                        showIssueDialog = false,
                        successMessage = "Phát hành thẻ $label thành công!",
                        errorMessage = null,
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isIssuingCard = false,
                        errorMessage = err.message ?: "Phát hành thẻ thất bại",
                    )
                }
            }
        }
    }

    fun showLimitDialog(show: Boolean) {
        _uiState.update { it.copy(showLimitDialog = show) }
    }

    fun showPinDialog(show: Boolean) {
        _uiState.update { it.copy(showPinDialog = show) }
    }

    fun showIssueDialog(show: Boolean) {
        _uiState.update { it.copy(showIssueDialog = show) }
    }

    fun showSkinPicker(show: Boolean) {
        _uiState.update { it.copy(showSkinDialog = show) }
    }

    fun applyCardSkin(cardId: Long, skin: CardSkin) {
        viewModelScope.launch {
            val result = cardRepository.updateCardSkin(cardId, skin)
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        showSkinDialog = false,
                        successMessage = "Đã cập nhật diện mạo thẻ sang phong cách ${skin.title}",
                        errorMessage = null,
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Không thể đổi diện mạo thẻ") }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(successMessage = null, errorMessage = null) }
    }
}
