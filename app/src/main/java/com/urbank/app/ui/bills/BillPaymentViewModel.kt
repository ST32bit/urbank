package com.urbank.app.ui.bills

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.local.dao.BillDao
import com.urbank.app.data.local.entity.BillEntity
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.data.repository.SecurityRepository
import com.urbank.app.data.repository.TransactionRepository
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.Bill
import com.urbank.app.domain.model.BillStatus
import com.urbank.app.domain.model.BillType
import com.urbank.app.domain.model.TransactionStatus
import com.urbank.app.domain.model.TransactionType
import com.urbank.app.domain.model.toDomainError
import com.urbank.app.domain.service.DefaultTransactionAuthenticationPolicy
import com.urbank.app.domain.service.OtpService
import com.urbank.app.domain.service.SessionManager
import com.urbank.app.domain.service.SimulatorService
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
    UTILITIES("Hóa đơn dịch vụ"),
    TOPUP("Nạp tiền ĐT"),
    HISTORY("Lịch sử đã đóng"),
}

enum class BillPaymentMethod(val label: String) {
    URBANK_ACCOUNT("Tài khoản UrBank"),
    VNPAY_SANDBOX("VNPay Sandbox QR"),
}

data class SavedBillCode(
    val code: String,
    val type: BillType,
    val label: String,
    val autoDebitEnabled: Boolean = false,
)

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

    // Bill Quick Search & Auto-Debit
    val searchCustomerCode: String = "",
    val searchCategory: BillType = BillType.ELECTRICITY,
    val isSearchingBill: Boolean = false,
    val savedCustomerCodes: List<SavedBillCode> = listOf(
        SavedBillCode("PE020084512", BillType.ELECTRICITY, "EVN Miền Nam", autoDebitEnabled = true),
        SavedBillCode("PE010029384", BillType.WATER, "Nước SAWACO", autoDebitEnabled = false),
        SavedBillCode("VHM-P1208", BillType.APARTMENT, "Chung cư Vinhomes", autoDebitEnabled = false),
    ),

    // 2FA Smart OTP & QĐ 2345 Face Auth
    val showOtpDialog: Boolean = false,
    val simulatedOtpCode: String = "",
    val isVerifyingOtp: Boolean = false,
    val otpErrorMessage: String? = null,
    val showFaceDialog: Boolean = false,
    val isVerifyingFace: Boolean = false,
    val faceErrorMessage: String? = null,
    val faceReasonMessage: String? = null,
    val facePendingAmount: Long = 0L,

    // Payment method (Direct UrBank Account vs VNPay Sandbox)
    val paymentMethod: BillPaymentMethod = BillPaymentMethod.URBANK_ACCOUNT,
    val showVnPaySandboxSheet: Boolean = false,
    val vnPaySandboxRef: String? = null,

    // Digital Receipt
    val receipt: BillReceiptData? = null,
    val completedReceipt: com.urbank.app.ui.common.TransactionReceipt? = null,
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
            phoneNumber.length == 10 &&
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
    private val transactionRepository: TransactionRepository? = null,
    private val cardRepository: com.urbank.app.data.repository.CardRepository? = null,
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
        val sanitized = phone.filter { it.isDigit() }.take(10)
        val detectedIndex = detectCarrierIndex(sanitized)
        _uiState.update { state ->
            state.copy(
                phoneNumber = sanitized,
                selectedTelcoIndex = detectedIndex?.coerceIn(0, state.telcoProviders.lastIndex) ?: state.selectedTelcoIndex,
                phoneErrorMessage = if (sanitized.length == 10 && sanitized.startsWith("0")) null else "Số điện thoại bắt buộc phải gồm đúng 10 chữ số",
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
                BillType.PHONE -> "Học phí / Cước ĐT • $code"
                BillType.APARTMENT -> "Ban QL Chung cư • Căn hộ $code"
            }
            val mockAmount = when (state.searchCategory) {
                BillType.ELECTRICITY -> 680_000L
                BillType.WATER -> 145_000L
                BillType.INTERNET -> 275_000L
                BillType.PHONE -> 200_000L
                BillType.APARTMENT -> 1_650_000L
            }

            val shortTitle = providerName.substringBefore(" •")
            _uiState.update { cur ->
                val exists = cur.savedCustomerCodes.any { it.code.equals(code, ignoreCase = true) }
                val updatedSaved = if (exists) cur.savedCustomerCodes else {
                    listOf(SavedBillCode(code, state.searchCategory, shortTitle)) + cur.savedCustomerCodes
                }
                cur.copy(savedCustomerCodes = updatedSaved)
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
                        successMessage = "Đã tìm thấy hóa đơn: $providerName (đã lưu mã)",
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

    fun onSelectSavedCode(saved: SavedBillCode) {
        _uiState.update {
            it.copy(
                searchCategory = saved.type,
                searchCustomerCode = saved.code,
                errorMessage = null,
            )
        }
        onLookupBill()
    }

    fun onToggleAutoDebit(code: String) {
        var nextEnabled = false
        _uiState.update { state ->
            val updated = state.savedCustomerCodes.map { item ->
                if (item.code == code) {
                    nextEnabled = !item.autoDebitEnabled
                    item.copy(autoDebitEnabled = nextEnabled)
                } else {
                    item
                }
            }
            state.copy(
                savedCustomerCodes = updated,
                successMessage = if (nextEnabled) {
                    "Đã bật Auto-Debit tự động thanh toán hàng tháng cho mã $code"
                } else {
                    "Đã tắt Auto-Debit cho mã $code"
                },
            )
        }
    }

    fun onPaymentMethodSelected(method: BillPaymentMethod) {
        _uiState.update { it.copy(paymentMethod = method, errorMessage = null) }
    }

    fun dismissVnPaySandboxSheet() {
        _uiState.update { it.copy(showVnPaySandboxSheet = false) }
    }

    fun onVnPaySandboxConfirmed(reference: String) {
        val state = _uiState.value
        val amount = if (state.selectedTab == BillHubTab.TOPUP) {
            state.topupFinalAmount
        } else {
            state.selectedBill?.amount ?: 0L
        }
        _uiState.update {
            it.copy(
                showVnPaySandboxSheet = false,
                vnPaySandboxRef = reference,
            )
        }
        viewModelScope.launch {
            proceedWithSecurityCheck(
                amount = amount,
                onDirectExecute = if (state.selectedTab == BillHubTab.TOPUP) ::executeTopup else ::paySelectedBill,
            )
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

        viewModelScope.launch {
            val session = sessionManager.currentSession
            if (session != null && securityRepository?.observeSettings(session.userId)?.firstOrNull()?.isEmergencyLocked == true) {
                _uiState.update {
                    it.copy(errorMessage = "Tài khoản đang bị khóa, mọi giao dịch thanh toán trực tuyến tạm ngừng. Vui lòng kiểm tra Trung tâm Bảo mật.")
                }
                return@launch
            }
            if (state.paymentMethod == BillPaymentMethod.VNPAY_SANDBOX) {
                _uiState.update {
                    it.copy(
                        showVnPaySandboxSheet = true,
                        facePendingAmount = bill.amount,
                        errorMessage = null,
                    )
                }
                return@launch
            }
            proceedWithSecurityCheck(
                amount = bill.amount,
                onDirectExecute = ::paySelectedBill,
            )
        }
    }

    fun initiateTopup() {
        val state = _uiState.value
        val session = sessionManager.currentSession
        if (session == null) {
            _uiState.update { it.copy(errorMessage = "Phiên đăng nhập đã hết hạn") }
            return
        }
        if (state.phoneNumber.length != 10 || !state.phoneNumber.startsWith("0")) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập số điện thoại hợp lệ (đủ 10 chữ số, bắt đầu bằng 0)") }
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

        viewModelScope.launch {
            if (securityRepository?.observeSettings(session.userId)?.firstOrNull()?.isEmergencyLocked == true) {
                _uiState.update {
                    it.copy(errorMessage = "Tài khoản đang bị khóa, mọi giao dịch thanh toán trực tuyến tạm ngừng. Vui lòng kiểm tra Trung tâm Bảo mật.")
                }
                return@launch
            }
            if (state.paymentMethod == BillPaymentMethod.VNPAY_SANDBOX) {
                _uiState.update {
                    it.copy(
                        showVnPaySandboxSheet = true,
                        facePendingAmount = state.topupFinalAmount,
                        errorMessage = null,
                    )
                }
                return@launch
            }
            proceedWithSecurityCheck(
                amount = state.topupFinalAmount,
                onDirectExecute = ::executeTopup,
            )
        }
    }

    private suspend fun proceedWithSecurityCheck(
        amount: Long,
        onDirectExecute: () -> Unit,
    ) {
        val session = sessionManager.currentSession
        if (session != null) {
            if (securityRepository?.observeSettings(session.userId)?.firstOrNull()?.isEmergencyLocked == true) {
                _uiState.update {
                    it.copy(errorMessage = "Tài khoản đang bị khóa, mọi giao dịch thanh toán trực tuyến tạm ngừng. Vui lòng kiểm tra Trung tâm Bảo mật.")
                }
                return
            }
        }
        val challenge = session?.let {
            com.urbank.app.ui.common.CoreBankingAuthSupport.evaluateAuthChallenge(
                userId = it.userId,
                amount = amount,
                accounts = _uiState.value.accounts,
                otpService = otpService,
                securityRepository = securityRepository,
                transactionRepository = transactionRepository,
                defaultReasonAbove10M = "Giao dịch hóa đơn vượt 10.000.000 ₫ theo QĐ 2345/QĐ-NHNN. Vui lòng quét khuôn mặt và nhập Smart OTP.",
            )
        }

        if (challenge?.requiresBiometricFirst == true) {
            _uiState.update {
                it.copy(
                    showFaceDialog = true,
                    simulatedOtpCode = challenge.simulatedOtpCode.takeIf { otpService != null }.orEmpty(),
                    faceErrorMessage = null,
                    otpErrorMessage = null,
                    faceReasonMessage = challenge.reasonText,
                    facePendingAmount = amount,
                )
            }
            return
        }

        val otp = otpService
        if (otp != null && session != null && challenge != null) {
            _uiState.update {
                it.copy(
                    showOtpDialog = true,
                    simulatedOtpCode = challenge.simulatedOtpCode,
                    facePendingAmount = amount,
                    otpErrorMessage = null,
                )
            }
        } else {
            onDirectExecute()
        }
    }

    fun onVerifyFace() {
        _uiState.update { it.copy(showFaceDialog = false, isVerifyingFace = false, faceErrorMessage = null) }
        if (_uiState.value.selectedTab == BillHubTab.TOPUP) {
            executeTopup()
        } else {
            paySelectedBill()
        }
    }

    fun onVerifyFaceWithPin(code: String) {
        val session = sessionManager.currentSession ?: return
        val trimmed = code.trim()
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingFace = true, faceErrorMessage = null, otpErrorMessage = null) }
            val otpValid = otpService?.verifyOtp(session.userId, trimmed)?.getOrNull() == true
            if (otpValid) {
                securityRepository?.unlockSmartOtp(session.userId)
                _uiState.update { it.copy(showFaceDialog = false, isVerifyingFace = false, faceErrorMessage = null) }
                if (_uiState.value.selectedTab == BillHubTab.TOPUP) executeTopup() else paySelectedBill()
                return@launch
            }
            if (securityRepository?.isSmartOtpLocked(session.userId) == true) {
                _uiState.update {
                    it.copy(
                        isVerifyingFace = false,
                        otpErrorMessage = "Smart OTP đã bị khóa tạm thời do nhập sai PIN 5 lần liên tiếp.",
                    )
                }
                return@launch
            }
            val pinValid = securityRepository?.verifySmartOtpPin(session.userId, trimmed) == true
            val fallbackValid = otpService == null && securityRepository == null && trimmed.length == 6
            if (pinValid || fallbackValid) {
                _uiState.update { it.copy(showFaceDialog = false, isVerifyingFace = false, faceErrorMessage = null) }
                if (_uiState.value.selectedTab == BillHubTab.TOPUP) {
                    executeTopup()
                } else {
                    paySelectedBill()
                }
            } else {
                val lockedNow = securityRepository?.isSmartOtpLocked(session.userId) == true
                _uiState.update {
                    it.copy(
                        isVerifyingFace = false,
                        otpErrorMessage = if (lockedNow) {
                            "Smart OTP đã bị khóa tạm thời do nhập sai PIN 5 lần liên tiếp."
                        } else {
                            "Mã PIN Smart OTP không chính xác hoặc đã hết hạn"
                        },
                    )
                }
            }
        }
    }

    fun dismissFaceDialog() {
        _uiState.update { it.copy(showFaceDialog = false, isVerifyingFace = false, faceErrorMessage = null) }
    }

    fun onVerifyOtp(code: String) {
        val session = sessionManager.currentSession ?: return
        val otp = otpService
        val trimmed = code.trim()
        if (otp == null && securityRepository == null) {
            _uiState.update { it.copy(showOtpDialog = false) }
            if (_uiState.value.selectedTab == BillHubTab.TOPUP) executeTopup() else paySelectedBill()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingOtp = true, otpErrorMessage = null) }
            val otpValid = otp?.verifyOtp(session.userId, trimmed)?.getOrNull() == true
            if (otpValid) {
                securityRepository?.unlockSmartOtp(session.userId)
                _uiState.update { it.copy(isVerifyingOtp = false, showOtpDialog = false) }
                if (_uiState.value.selectedTab == BillHubTab.TOPUP) executeTopup() else paySelectedBill()
                return@launch
            }
            if (securityRepository?.isSmartOtpLocked(session.userId) == true) {
                _uiState.update {
                    it.copy(
                        isVerifyingOtp = false,
                        otpErrorMessage = "Smart OTP đã bị khóa tạm thời do nhập sai PIN 5 lần liên tiếp.",
                    )
                }
                return@launch
            }
            val pinValid = securityRepository?.verifySmartOtpPin(session.userId, trimmed) == true
            if (pinValid) {
                _uiState.update { it.copy(isVerifyingOtp = false, showOtpDialog = false) }
                if (_uiState.value.selectedTab == BillHubTab.TOPUP) {
                    executeTopup()
                } else {
                    paySelectedBill()
                }
            } else {
                val lockedNow = securityRepository?.isSmartOtpLocked(session.userId) == true
                _uiState.update {
                    it.copy(
                        isVerifyingOtp = false,
                        otpErrorMessage = if (lockedNow) {
                            "Smart OTP đã bị khóa tạm thời do nhập sai PIN 5 lần liên tiếp."
                        } else {
                            "Mã PIN Smart OTP không chính xác hoặc đã hết hạn"
                        },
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
        _uiState.update { it.copy(receipt = null, completedReceipt = null) }
    }

    fun saveTemplateFromReceipt() {
        val state = _uiState.value
        val receipt = state.completedReceipt ?: return
        val codeToSave = receipt.toAccountNumber.trim().ifBlank { state.phoneNumber }
        if (codeToSave.isBlank()) return
        val typeToSave = if (receipt.transactionType.contains("Nạp tiền")) BillType.PHONE else state.searchCategory
        val labelToSave = receipt.toAccountName.trim().ifBlank { codeToSave }
        _uiState.update { current ->
            val exists = current.savedCustomerCodes.any { it.code.equals(codeToSave, ignoreCase = true) }
            val updated = if (exists) {
                current.savedCustomerCodes
            } else {
                listOf(SavedBillCode(codeToSave, typeToSave, labelToSave, autoDebitEnabled = false)) + current.savedCustomerCodes
            }
            current.copy(
                savedCustomerCodes = updated,
                successMessage = "Đã lưu mẫu $labelToSave ($codeToSave) vào danh sách thanh toán nhanh",
            )
        }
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
                            errorMessage = "Tài khoản đang ở chế độ Khóa Khẩn Cấp (Panic Freeze). Vui lòng mở khóa tại Trung tâm Bảo mật VIP trước khi nạp tiền.",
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
                    com.urbank.app.domain.service.SecurityGatekeeper.recordCompletedTransaction(finalAmount)
                    val vnPayTag = state.vnPaySandboxRef?.let { " • [$it]" }.orEmpty()
                    val newBalance = (account.balance - finalAmount).coerceAtLeast(0L)
                    val receiptData = BillReceiptData(
                        transactionId = result.transactionId,
                        title = "Nạp tiền ĐT thành công",
                        subtitle = providerTitle + vnPayTag,
                        originalAmount = originalAmount,
                        discountAmount = discount,
                        finalAmount = finalAmount,
                        fromAccountNumber = account.accountNumber,
                        newBalance = newBalance,
                    )
                    val unifiedReceipt = com.urbank.app.ui.common.TransactionReceipt(
                        transactionId = result.transactionId,
                        referenceCode = receiptData.referenceCode,
                        amount = finalAmount,
                        transactionType = if (state.vnPaySandboxRef != null) "Nạp ĐT qua VNPay Sandbox" else "Nạp tiền điện thoại",
                        fromAccountNumber = account.accountNumber,
                        fromAccountName = session.fullName,
                        toAccountNumber = state.phoneNumber,
                        toAccountName = state.selectedTelco.name,
                        bankName = state.vnPaySandboxRef ?: state.selectedTelco.shortName,
                        timestamp = receiptData.timestamp,
                        note = providerTitle + vnPayTag,
                    )
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            vnPaySandboxRef = null,
                            successMessage = "Nạp tiền điện thoại thành công! Mã giao dịch #${result.transactionId}",
                            receipt = receiptData,
                            completedReceipt = unifiedReceipt,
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
                            errorMessage = "Tài khoản đang ở chế độ Khóa Khẩn Cấp (Panic Freeze). Vui lòng mở khóa tại Trung tâm Bảo mật VIP trước khi thanh toán.",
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
                        com.urbank.app.domain.service.SecurityGatekeeper.recordCompletedTransaction(bill.amount)
                        val vnPayTag = state.vnPaySandboxRef?.let { " • [$it]" }.orEmpty()
                        val newBal = if (account != null) (account.balance - bill.amount).coerceAtLeast(0L) else 0L
                        val receiptData = BillReceiptData(
                            transactionId = result.transactionId,
                            title = "Thanh toán hóa đơn thành công",
                            subtitle = "${bill.billType.name} • ${bill.provider}$vnPayTag",
                            originalAmount = bill.amount,
                            discountAmount = 0L,
                            finalAmount = bill.amount,
                            fromAccountNumber = account?.accountNumber ?: "—",
                            newBalance = newBal,
                        )
                        val unifiedReceipt = com.urbank.app.ui.common.TransactionReceipt(
                            transactionId = result.transactionId,
                            referenceCode = receiptData.referenceCode,
                            amount = bill.amount,
                            transactionType = if (state.vnPaySandboxRef != null) "Thanh toán hóa đơn (VNPay Sandbox)" else "Thanh toán hóa đơn",
                            fromAccountNumber = account?.accountNumber ?: "—",
                            fromAccountName = session.fullName,
                            toAccountNumber = bill.provider,
                            toAccountName = bill.provider,
                            bankName = state.vnPaySandboxRef ?: bill.billType.name,
                            timestamp = receiptData.timestamp,
                            note = "Thanh toán ${bill.provider}$vnPayTag",
                        )
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                vnPaySandboxRef = null,
                                successMessage = "Đã thanh toán ${bill.provider}. Mã giao dịch #${result.transactionId}",
                                receipt = receiptData,
                                completedReceipt = unifiedReceipt,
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
