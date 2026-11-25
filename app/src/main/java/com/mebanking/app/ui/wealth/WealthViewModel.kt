package com.mebanking.app.ui.wealth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.SecurityRepository
import com.mebanking.app.data.repository.WealthRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.WealthHolding
import com.mebanking.app.domain.model.WealthProduct
import com.mebanking.app.domain.service.SessionManager
import com.mebanking.app.domain.service.TransactionService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class WealthTab(val title: String) {
    PORTFOLIO("💼 Danh mục của tôi"),
    MARKET("📈 Thị trường VIP"),
}

data class WealthUiState(
    val isLoading: Boolean = true,
    val selectedTab: WealthTab = WealthTab.PORTFOLIO,
    val products: List<WealthProduct> = emptyList(),
    val holdings: List<WealthHolding> = emptyList(),
    val checkingAccount: Account? = null,
    val totalCashAndSavings: Long = 0L,
    val selectedProductForInvest: WealthProduct? = null,
    val investAmountInput: String = "",
    val isSubmitting: Boolean = false,
    val userMessage: String? = null,
    val errorMessage: String? = null,
) {
    val totalPortfolioValue: Long get() = holdings.sumOf { it.currentValue }
    val totalInvested: Long get() = holdings.sumOf { it.investedAmount }
    val totalProfit: Long get() = totalPortfolioValue - totalInvested
    val totalNetWorth: Long get() = totalCashAndSavings + totalPortfolioValue
    val parsedInvestAmount: Long? get() = investAmountInput.toLongOrNull()
}

class WealthViewModel(
    private val wealthRepository: WealthRepository,
    private val accountRepository: AccountRepository,
    private val transactionService: TransactionService,
    private val sessionManager: SessionManager,
    private val securityRepository: SecurityRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(WealthUiState())
    val uiState: StateFlow<WealthUiState> = _uiState.asStateFlow()

    init {
        observeWealth()
    }

    private fun observeWealth() {
        val session = sessionManager.currentSession
        if (session == null) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Phiên đăng nhập đã hết hạn") }
            return
        }
        val userId = session.userId

        viewModelScope.launch {
            combine(
                wealthRepository.observeProducts(),
                wealthRepository.observeHoldings(userId),
                accountRepository.observeAccountsByUserId(userId),
            ) { products, holdings, accounts ->
                val activeAccounts = accounts.filter { it.status == "ACTIVE" && it.accountType != AccountType.MORTGAGE }
                val checking = activeAccounts.firstOrNull { it.accountType == AccountType.CHECKING }
                    ?: activeAccounts.firstOrNull()
                val cashAndSavings = activeAccounts.sumOf { it.balance }
                Triple(products, holdings, Triple(checking, cashAndSavings, Unit))
            }.collect { (products, holdings, accountSummary) ->
                val (checking, cashAndSavings, _) = accountSummary
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        products = products,
                        holdings = holdings,
                        checkingAccount = checking,
                        totalCashAndSavings = cashAndSavings,
                    )
                }
            }
        }
    }

    fun selectTab(tab: WealthTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun openInvestDialog(product: WealthProduct) {
        _uiState.update {
            it.copy(
                selectedProductForInvest = product,
                investAmountInput = product.minInvestment.toString(),
                errorMessage = null,
            )
        }
    }

    fun dismissInvestDialog() {
        _uiState.update { it.copy(selectedProductForInvest = null, errorMessage = null) }
    }

    fun onInvestAmountChanged(value: String) {
        _uiState.update { it.copy(investAmountInput = value.filter(Char::isDigit), errorMessage = null) }
    }

    fun confirmInvest() {
        val state = _uiState.value
        val product = state.selectedProductForInvest ?: return
        val session = sessionManager.currentSession ?: return
        val checking = state.checkingAccount
        if (checking == null) {
            _uiState.update { it.copy(errorMessage = "Không tìm thấy tài khoản thanh toán") }
            return
        }
        val amount = state.parsedInvestAmount
        if (amount == null || amount < product.minInvestment) {
            _uiState.update {
                it.copy(errorMessage = "Số tiền đầu tư tối thiểu là %,d đ".format(product.minInvestment))
            }
            return
        }
        if (amount > checking.balance) {
            _uiState.update { it.copy(errorMessage = "Số dư tài khoản thanh toán không đủ") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            if (securityRepository?.observeSettings(session.userId)?.firstOrNull()?.isEmergencyLocked == true) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = "🚨 Tài khoản đang ở chế độ Khóa Khẩn Cấp (Panic Freeze). Không thể đặt lệnh đầu tư.",
                    )
                }
                return@launch
            }

            val txResult = transactionService.executeWithdrawal(
                accountId = checking.id,
                amount = amount,
                idempotencyKey = UUID.randomUUID().toString(),
                session = session,
            )
            if (txResult.isFailure) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = txResult.exceptionOrNull()?.message ?: "Không thể trích tiền từ tài khoản",
                    )
                }
                return@launch
            }

            wealthRepository.invest(session.userId, product.id, amount)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedProductForInvest = null,
                            selectedTab = WealthTab.PORTFOLIO,
                            userMessage = "📈 Đã khớp lệnh đầu tư ${product.ticker} thành công!",
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun redeemHolding(holding: WealthHolding) {
        val session = sessionManager.currentSession ?: return
        val checking = _uiState.value.checkingAccount ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            wealthRepository.redeem(session.userId, holding.id)
                .onSuccess { payout ->
                    transactionService.executeDeposit(
                        accountId = checking.id,
                        amount = payout,
                        idempotencyKey = UUID.randomUUID().toString(),
                        session = session,
                    )
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            userMessage = "💎 Đã tất toán ${holding.ticker} và hoàn %,d đ về tài khoản!".format(payout),
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun dismissMessages() {
        _uiState.update { it.copy(userMessage = null, errorMessage = null) }
    }
}
