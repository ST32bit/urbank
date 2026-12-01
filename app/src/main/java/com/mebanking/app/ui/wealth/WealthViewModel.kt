package com.mebanking.app.ui.wealth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.SecurityRepository
import com.mebanking.app.data.repository.TransactionRepository
import com.mebanking.app.data.repository.WealthRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.UserState
import com.mebanking.app.domain.model.WealthHolding
import com.mebanking.app.domain.model.WealthProduct
import com.mebanking.app.domain.service.OtpService
import com.mebanking.app.domain.service.SessionManager
import com.mebanking.app.domain.service.TransactionService
import com.mebanking.app.ui.common.CoreBankingAuthSupport
import com.mebanking.app.ui.common.TransactionReceipt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class WealthTab(val title: String) {
    PORTFOLIO("Danh mục của tôi"),
    MARKET("Thị trường VIP"),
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
    val showOtpDialog: Boolean = false,
    val simulatedOtpCode: String = "123456",
    val isVerifyingOtp: Boolean = false,
    val otpErrorMessage: String? = null,
    val showFaceDialog: Boolean = false,
    val isVerifyingFace: Boolean = false,
    val faceErrorMessage: String? = null,
    val faceReasonMessage: String? = null,
    val pendingAmount: Long = 0L,
    val completedReceipt: TransactionReceipt? = null,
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
    private val otpService: OtpService? = null,
    private val transactionRepository: TransactionRepository? = null,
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

    fun requestAuthAndInvest() {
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
                it.copy(errorMessage = "Số tiền đầu tư tối thiểu là ${com.mebanking.app.domain.util.CurrencyFormatter.formatVnd(product.minInvestment)}")
            }
            return
        }
        if (amount > checking.balance) {
            _uiState.update { it.copy(errorMessage = "Số dư tài khoản thanh toán không đủ") }
            return
        }

        viewModelScope.launch {
            val challenge = CoreBankingAuthSupport.evaluateAuthChallenge(
                userId = session.userId,
                amount = amount,
                accounts = listOf(checking),
                otpService = otpService,
                securityRepository = securityRepository,
                transactionRepository = transactionRepository,
            )
            if (challenge.requiresAuth) {
                _uiState.update {
                    it.copy(
                        pendingAmount = amount,
                        simulatedOtpCode = challenge.simulatedOtpCode,
                        showFaceDialog = challenge.requiresBiometricFirst,
                        showOtpDialog = !challenge.requiresBiometricFirst,
                        faceReasonMessage = challenge.reasonText,
                        otpErrorMessage = null,
                        faceErrorMessage = null,
                    )
                }
            } else {
                confirmInvest()
            }
        }
    }

    fun onVerifyOtp(code: String) {
        val session = sessionManager.currentSession ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingOtp = true, otpErrorMessage = null) }
            if (CoreBankingAuthSupport.verifySmartOtpOrPin(session.userId, code, otpService, securityRepository)) {
                _uiState.update { it.copy(isVerifyingOtp = false, showOtpDialog = false) }
                confirmInvest()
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
        val session = sessionManager.currentSession ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingFace = true, faceErrorMessage = null, otpErrorMessage = null) }
            if (CoreBankingAuthSupport.verifySmartOtpOrPin(session.userId, code, otpService, securityRepository)) {
                _uiState.update { it.copy(isVerifyingFace = false, showFaceDialog = false) }
                confirmInvest()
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

    fun onResendOtp() {
        val session = sessionManager.currentSession ?: return
        viewModelScope.launch {
            CoreBankingAuthSupport.resendOtp(session.userId, otpService)?.let { code ->
                _uiState.update { it.copy(simulatedOtpCode = code, otpErrorMessage = null) }
            }
        }
    }

    fun dismissOtpDialog() {
        _uiState.update { it.copy(showOtpDialog = false, isVerifyingOtp = false, otpErrorMessage = null) }
    }

    fun dismissFaceDialog() {
        _uiState.update { it.copy(showFaceDialog = false, isVerifyingFace = false, faceErrorMessage = null, otpErrorMessage = null) }
    }

    fun dismissReceipt() {
        _uiState.update { it.copy(completedReceipt = null) }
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
                it.copy(errorMessage = "Số tiền đầu tư tối thiểu là ${com.mebanking.app.domain.util.CurrencyFormatter.formatVnd(product.minInvestment)}")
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
                        errorMessage = "Tài khoản đang ở chế độ Khóa Khẩn Cấp (Panic Freeze). Không thể đặt lệnh đầu tư.",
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
                    val receipt = TransactionReceipt(
                        transactionId = txResult.getOrNull()?.transactionId ?: (System.currentTimeMillis() % 1_000_000L),
                        amount = amount,
                        transactionType = "Đầu tư ${product.ticker}",
                        fromAccountNumber = checking.accountNumber,
                        fromAccountName = session.fullName.ifBlank { UserState.DEFAULT_HOLDER_NAME },
                        toAccountNumber = product.ticker,
                        toAccountName = product.name,
                        bankName = "ME Wealth • Asset Management",
                        timestamp = System.currentTimeMillis(),
                        note = "Khớp lệnh đầu tư ${product.ticker} (${product.name})",
                    )
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedProductForInvest = null,
                            selectedTab = WealthTab.PORTFOLIO,
                            completedReceipt = receipt,
                            userMessage = "Đã khớp lệnh đầu tư ${product.ticker} thành công!",
                        )
                    }
                }
                .onFailure { err ->
                    // Refund debited funds if holding creation fails so customer balance stays consistent
                    transactionService.executeDeposit(
                        accountId = checking.id,
                        amount = amount,
                        idempotencyKey = "refund_wealth_${UUID.randomUUID()}",
                        session = session,
                    )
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
                            userMessage = "Đã tất toán ${holding.ticker} và hoàn ${com.mebanking.app.domain.util.CurrencyFormatter.formatVnd(payout)} về tài khoản!",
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
