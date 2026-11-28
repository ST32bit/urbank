package com.mebanking.app.ui.bills

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.local.dao.BillDao
import com.mebanking.app.data.local.entity.BillEntity
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.SecurityRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.Bill
import com.mebanking.app.domain.model.BillStatus
import com.mebanking.app.domain.model.BillType
import com.mebanking.app.domain.model.toDomainError
import com.mebanking.app.domain.service.OtpService
import com.mebanking.app.domain.service.SessionManager
import com.mebanking.app.domain.service.SimulatorService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class BillHubTab(val title: String) {
    UTILITIES("⚡ Hóa đơn dịch vụ"),
    TOPUP("📱 Nạp tiền ĐT"),
    HISTORY("📜 Lịch sử đã đóng"),
}

data class TelcoProvider(
    val id: String,
    val name: String,
    val shortName: String,
    val discountPercent: Double,
    val discountLabel: String,
)

data class BillReceiptData(
    val transactionId: Long,
    val title: String,
    val subtitle: String,
    val originalAmount: Long,
    val discountAmount: Long = 0L,
    val finalAmount: Long,
    val fromAccountNumber: String,
    val newBalance: Long,
    val timestamp: Long = System.currentTimeMillis(),
    val referenceCode: String = "FT" + System.currentTimeMillis().toString().takeLast(9),
)

data class BillPaymentUiState(
    val isLoading: Boolean = true,
    val selectedTab: BillHubTab = BillHubTab.UTILITIES,
    val unpaidBills: List<Bill> = emptyList(),
    val paidBills: List<Bill> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val selectedBillId: Long? = null,
    val selectedAccountId: Long? = null,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,

    // Mobile Topup fields
    val telcoProviders: List<TelcoProvider> = listOf(
        TelcoProvider("viettel", "Viettel Telecom", "VIETTEL", 0.03, "Hoàn 3%"),
        TelcoProvider("mobifone", "MobiFone", "MOBIFONE", 0.035, "Hoàn 3.5%"),
        TelcoProvider("vinaphone", "VNPT VinaPhone", "VINAPHONE", 0.035, "Hoàn 3.5%"),
    ),
    val selectedTelcoIndex: Int = 0,
    val phoneNumber: String = "0988123456",
    val phoneErrorMessage: String? = null,
    val denominationPresets: List<Long> = listOf(
        10_000L,
        20_000L,
        50_000L,
        100_000L,
        200_000L,
        500_000L,
    ),
    val selectedDenomination: Long = 100_000L,

    // Bill Quick Search
    val searchCustomerCode: String = "",
    val searchCategory: BillType = BillType.ELECTRICITY,
    val isSearchingBill: Boolean = false,

    // 2FA Smart OTP
    val showOtpDialog: Boolean = false,
    val simulatedOtpCode: String = "123456",
    val isVerifyingOtp: Boolean = false,
    val otpErrorMessage: String? = null,

    // Digital Receipt
    val receipt: BillReceiptData? = null,
) {
    val selectedBill: Bill?
        get() = unpaidBills.firstOrNull { it.id == selectedBillId }

    val selectedAccount: Account?
        get() = accounts.firstOrNull { it.id == selectedAccountId }

    val canPay: Boolean
        get() = !isSubmitting && selectedBill != null && selectedAccount != null

    val selectedTelco: TelcoProvider
        get() = telcoProviders.getOrElse(selectedTelcoIndex) { telcoProviders.first() }

    val topupDiscountAmount: Long
        get() = (selectedDenomination * selectedTelco.discountPercent).toLong()

    val topupFinalAmount: Long
        get() = selectedDenomination - topupDiscountAmount

    val canTopup: Boolean
        get() = !isSubmitting &&
            phoneNumber.length >= 10 &&
            selectedAccount != null &&
            (selectedAccount?.balance ?: 0L) >= topupFinalAmount
}

/**
 * ViewModel for offline utility bill payment and instant mobile topup hub.
 */
class BillPaymentViewModel(
    private val simulatorService: SimulatorService,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
    private val otpService: OtpService? = null,
    private val billDao: BillDao? = null,
    private val securityRepository: SecurityRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BillPaymentUiState())
    val uiState: StateFlow<BillPaymentUiState> = _uiState.asStateFlow()

    private var billJob: Job? = null
    private var historyJob: Job? = null
    private var idempotencyKey: String? = null

    init {
        observeData()
    }

    fun observeData() {
        val session = sessionManager.currentSession
        if (session == null) {
            _uiState.update {
                it.copy(isLoading = false, errorMessage = "Phiên đăng nhập đã hết hạn")
            }
            return
        }

        viewModelScope.launch {
            try {
                val accounts = accountRepository.getAccountsByUserIdSync(session.userId)
                    .filter { it.status == "ACTIVE" }
                _uiState.update { state ->
                    val selected = state.selectedAccountId
                        ?.takeIf { id -> accounts.any { it.id == id } }
                        ?: accounts.firstOrNull()?.id
                    state.copy(accounts = accounts, selectedAccountId = selected)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.toDomainError().message) }
            }
        }

        billJob?.cancel()
        billJob = viewModelScope.launch {
            try {
                simulatorService.getUnpaidBills(session.userId).collect { bills ->
                    _uiState.update { state ->
                        val selected = state.selectedBillId
                            ?.takeIf { id -> bills.any { it.id == id } }
                            ?: bills.firstOrNull()?.id
                        state.copy(isLoading = false, unpaidBills = bills, selectedBillId = selected)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.toDomainError().message) }
            }
        }

        historyJob?.cancel()
        historyJob = viewModelScope.launch {
            try {
                simulatorService.getBillsByUserId(session.userId).collect { bills ->
                    _uiState.update {
                        it.copy(paidBills = bills.filter { bill -> bill.status == BillStatus.PAID })
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // History is secondary; do not replace the main error state.
            }
        }
    }

    fun onTabSelected(tab: BillHubTab) {
        _uiState.update { it.copy(selectedTab = tab, errorMessage = null) }
    }

    fun onBillSelected(billId: Long) {
        idempotencyKey = null
        _uiState.update { it.copy(selectedBillId = billId, errorMessage = null, successMessage = null) }
    }

    fun onAccountSelected(accountId: Long) {
        idempotencyKey = null
        _uiState.update { it.copy(selectedAccountId = accountId, errorMessage = null, successMessage = null) }
    }

    fun onTelcoSelected(index: Int) {
        _uiState.update { it.copy(selectedTelcoIndex = index.coerceIn(0, it.telcoProviders.lastIndex)) }
    }

    fun onDenominationSelected(amount: Long) {
        _uiState.update { it.copy(selectedDenomination = amount) }
    }

    fun onPhoneNumberChanged(phone: String) {
        val sanitized = phone.filter { it.isDigit() }.take(11)
        val detectedIndex = detectCarrierIndex(sanitized)
        _uiState.update { state ->
            state.copy(
                phoneNumber = sanitized,
                selectedTelcoIndex = detectedIndex?.coerceIn(0, state.telcoProviders.lastIndex) ?: state.selectedTelcoIndex,
                phoneErrorMessage = if (sanitized.length in 10..11) null else "Số điện thoại phải từ 10 - 11 chữ số",
            )
        }
    }

    private fun detectCarrierIndex(phone: String): Int? {
        if (phone.length < 3) return null
        val prefix = phone.take(3)
        return when (prefix) {
            "098", "097", "096", "086", "032", "033", "034", "035", "036", "037", "038", "039" -> 0 // VIETTEL
            "090", "093", "089", "070", "076", "077", "078", "079" -> 1 // MOBIFONE
            "091", "094", "088", "081", "082", "083", "084", "085" -> 2 // VINAPHONE
            else -> null
        }
    }

    fun onFillMyPhone() {
        onPhoneNumberChanged("0988123456")
    }

    fun onSearchCustomerCodeChanged(code: String) {
        _uiState.update { it.copy(searchCustomerCode = code.trim().uppercase()) }
    }

    fun onSearchCategoryChanged(type: BillType) {
        _uiState.update { it.copy(searchCategory = type) }
    }

    fun onLookupBill() {
        val state = _uiState.value
        val session = sessionManager.currentSession ?: return
        val code = state.searchCustomerCode
        if (code.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập mã khách hàng để tra cứu") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSearchingBill = true, errorMessage = null) }
            val providerName = when (state.searchCategory) {
                BillType.ELECTRICITY -> "EVN Miền Nam • Mã $code"
                BillType.WATER -> "SAWACO • Mã $code"
                BillType.INTERNET -> "FPT Telecom • HĐ $code"
                BillType.PHONE -> "Viettel Postpaid • $code"
            }
            val mockAmount = when (state.searchCategory) {
                BillType.ELECTRICITY -> 680_000L
                BillType.WATER -> 145_000L
                BillType.INTERNET -> 275_000L
                BillType.PHONE -> 200_000L
            }

            if (billDao != null) {
                val newBillId = billDao.insert(
                    BillEntity(
                        userId = session.userId,
                        provider = providerName,
                        billType = state.searchCategory,
                        amount = mockAmount,
                        dueDate = System.currentTimeMillis() + 86400000L * 15,
                        status = BillStatus.UNPAID,
                    )
                )
                _uiState.update {
                    it.copy(
                        isSearchingBill = false,
                        searchCustomerCode = "",
                        selectedBillId = newBillId,
                        successMessage = "Đã tìm thấy hóa đơn: $providerName",
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isSearchingBill = false,
                        successMessage = "Đã tra cứu thành công hóa đơn $providerName",
                    )
                }
            }
        }
    }

    fun initiateBillPayment() {
        val state = _uiState.value
        val bill = state.selectedBill
        if (bill == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn hóa đơn cần thanh toán") }
            return
        }
        val account = state.selectedAccount
        if (account == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản thanh toán") }
            return
        }
        if (account.balance < bill.amount) {
            _uiState.update { it.copy(errorMessage = "Số dư không đủ thanh toán hóa đơn") }
            return
        }

        val otp = otpService
        val session = sessionManager.currentSession
        if (otp != null && session != null) {
            viewModelScope.launch {
                val challenge = otp.generateOtp(session.userId).getOrNull()
                _uiState.update {
                    it.copy(
                        showOtpDialog = true,
                        simulatedOtpCode = challenge?.code ?: "123456",
                        otpErrorMessage = null,
                    )
                }
            }
        } else {
            paySelectedBill()
        }
    }

    fun initiateTopup() {
        val state = _uiState.value
        val session = sessionManager.currentSession
        if (session == null) {
            _uiState.update { it.copy(errorMessage = "Phiên đăng nhập đã hết hạn") }
            return
        }
        if (state.phoneNumber.length < 10) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập số điện thoại hợp lệ (10-11 số)") }
            return
        }
        val account = state.selectedAccount
        if (account == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản thanh toán") }
            return
        }
        if (account.balance < state.topupFinalAmount) {
            _uiState.update { it.copy(errorMessage = "Số dư tài khoản không đủ để nạp tiền") }
            return
        }

        val otp = otpService
        if (otp != null) {
            viewModelScope.launch {
                val challenge = otp.generateOtp(session.userId).getOrNull()
                _uiState.update {
                    it.copy(
                        showOtpDialog = true,
                        simulatedOtpCode = challenge?.code ?: "123456",
                        otpErrorMessage = null,
                    )
                }
            }
        } else {
            executeTopup()
        }
    }

    fun onVerifyOtp(code: String) {
        val session = sessionManager.currentSession ?: return
        val otp = otpService
        if (otp == null) {
            _uiState.update { it.copy(showOtpDialog = false) }
            if (_uiState.value.selectedTab == BillHubTab.TOPUP) executeTopup() else paySelectedBill()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingOtp = true, otpErrorMessage = null) }
            val result = otp.verifyOtp(session.userId, code.trim())
            if (result.isSuccess && result.getOrNull() == true) {
                _uiState.update { it.copy(isVerifyingOtp = false, showOtpDialog = false) }
                if (_uiState.value.selectedTab == BillHubTab.TOPUP) {
                    executeTopup()
                } else {
                    paySelectedBill()
                }
            } else {
                _uiState.update {
                    it.copy(
                        isVerifyingOtp = false,
                        otpErrorMessage = "Mã Smart OTP không chính xác hoặc đã hết hạn",
                    )
                }
            }
        }
    }

    fun onResendOtp() {
        val session = sessionManager.currentSession ?: return
        val otp = otpService ?: return
        viewModelScope.launch {
            val challenge = otp.generateOtp(session.userId).getOrNull()
            if (challenge != null) {
                _uiState.update {
                    it.copy(
                        simulatedOtpCode = challenge.code,
                        otpErrorMessage = null,
                    )
                }
            }
        }
    }

    fun dismissOtpDialog() {
        _uiState.update { it.copy(showOtpDialog = false, otpErrorMessage = null) }
    }

    fun dismissReceipt() {
        _uiState.update { it.copy(receipt = null) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    private fun executeTopup() {
        val state = _uiState.value
        val session = sessionManager.currentSession ?: return
        val account = state.selectedAccount ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            try {
                if (securityRepository?.observeSettings(session.userId)?.firstOrNull()?.isEmergencyLocked == true) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = "🚨 Tài khoản đang ở chế độ Khóa Khẩn Cấp (Panic Freeze). Vui lòng mở khóa tại Trung tâm Bảo mật VIP trước khi nạp tiền.",
                        )
                    }
                    return@launch
                }
                val providerTitle = "Nạp ĐT ${state.selectedTelco.name} • ${state.phoneNumber}"
                val finalAmount = state.topupFinalAmount
                val originalAmount = state.selectedDenomination
                val discount = state.topupDiscountAmount

                // Create a phone bill entity
                val targetBillId = if (billDao != null) {
                    billDao.insert(
                        BillEntity(
                            userId = session.userId,
                            provider = providerTitle,
                            billType = BillType.PHONE,
                            amount = finalAmount,
                            dueDate = System.currentTimeMillis() + 86400000L,
                            status = BillStatus.UNPAID,
                        )
                    )
                } else {
                    state.unpaidBills.firstOrNull()?.id ?: 1L
                }

                val key = UUID.randomUUID().toString()
                simulatorService.payBill(
                    billId = targetBillId,
                    fromAccountId = account.id,
                    idempotencyKey = key,
                    session = session,
                ).onSuccess { result ->
                    val newBalance = (account.balance - finalAmount).coerceAtLeast(0L)
                    val receiptData = BillReceiptData(
                        transactionId = result.transactionId,
                        title = "Nạp tiền ĐT thành công",
                        subtitle = providerTitle,
                        originalAmount = originalAmount,
                        discountAmount = discount,
                        finalAmount = finalAmount,
                        fromAccountNumber = account.accountNumber,
                        newBalance = newBalance,
                    )
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = "Nạp tiền điện thoại thành công! Mã giao dịch #${result.transactionId}",
                            receipt = receiptData,
                        )
                    }
                    refreshAccounts(session.userId)
                }.onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = throwable.toDomainError().message ?: "Nạp tiền thất bại",
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = e.toDomainError().message ?: "Nạp tiền thất bại")
                }
            }
        }
    }

    /**
     * Preserves exact contract for existing tests and utility bill payments.
     */
    fun paySelectedBill() {
        val state = _uiState.value
        if (state.isSubmitting) return

        val bill = state.selectedBill
        val accountId = state.selectedAccountId
        if (bill == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn hóa đơn cần thanh toán") }
            return
        }
        if (accountId == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản thanh toán") }
            return
        }
        val session = sessionManager.currentSession
        if (session == null) {
            _uiState.update { it.copy(errorMessage = "Phiên đăng nhập đã hết hạn") }
            return
        }

        val account = state.selectedAccount

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                if (securityRepository?.observeSettings(session.userId)?.firstOrNull()?.isEmergencyLocked == true) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = "🚨 Tài khoản đang ở chế độ Khóa Khẩn Cấp (Panic Freeze). Vui lòng mở khóa tại Trung tâm Bảo mật VIP trước khi thanh toán.",
                        )
                    }
                    return@launch
                }
                val key = idempotencyKey ?: UUID.randomUUID().toString().also { idempotencyKey = it }
                simulatorService.payBill(
                    billId = bill.id,
                    fromAccountId = accountId,
                    idempotencyKey = key,
                    session = session,
                )
                    .onSuccess { result ->
                        idempotencyKey = null
                        val newBal = if (account != null) (account.balance - bill.amount).coerceAtLeast(0L) else 0L
                        val receiptData = BillReceiptData(
                            transactionId = result.transactionId,
                            title = "Thanh toán hóa đơn thành công",
                            subtitle = "${bill.billType.name} • ${bill.provider}",
                            originalAmount = bill.amount,
                            discountAmount = 0L,
                            finalAmount = bill.amount,
                            fromAccountNumber = account?.accountNumber ?: "—",
                            newBalance = newBal,
                        )
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                successMessage = "Đã thanh toán ${bill.provider}. Mã giao dịch #${result.transactionId}",
                                receipt = receiptData,
                            )
                        }
                        refreshAccounts(session.userId)
                    }
                    .onFailure { throwable ->
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                errorMessage = throwable.toDomainError().message ?: "Thanh toán thất bại",
                            )
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = e.toDomainError().message ?: "Thanh toán thất bại")
                }
            }
        }
    }

    private suspend fun refreshAccounts(userId: Long) {
        try {
            val accounts = accountRepository.getAccountsByUserIdSync(userId)
                .filter { it.status == "ACTIVE" }
            _uiState.update { state ->
                val selected = state.selectedAccountId
                    ?.takeIf { id -> accounts.any { it.id == id } }
                    ?: accounts.firstOrNull()?.id
                state.copy(accounts = accounts, selectedAccountId = selected)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Best-effort refresh after a successful payment.
        }
    }
}
