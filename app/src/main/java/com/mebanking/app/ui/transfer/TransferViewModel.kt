package com.mebanking.app.ui.transfer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.local.dao.ExternalBankDao
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.BeneficiaryRepository
import com.mebanking.app.data.repository.SecurityRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.Beneficiary
import com.mebanking.app.domain.model.ExternalBank
import com.mebanking.app.domain.model.TransferRequest
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.model.toDomainError
import com.mebanking.app.domain.service.DefaultTransactionAuthenticationPolicy
import com.mebanking.app.domain.service.OtpService
import com.mebanking.app.domain.service.SessionManager
import com.mebanking.app.domain.service.TransactionService
import com.mebanking.app.ui.common.TransactionReceipt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class TransferUiState(
    val isLoading: Boolean = true,
    val accounts: List<Account> = emptyList(),
    val selectedFromAccountId: Long? = null,
    val toAccountNumber: String = "",
    val amountInput: String = "",
    val note: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,

    // Interbank Napas 24/7 & Smart Beneficiary Directory
    val isInterbankMode: Boolean = false,
    val supportedBanks: List<ExternalBank> = emptyList(),
    val selectedBankCode: String? = null,
    val beneficiaryName: String? = null,
    val isLookingUpBeneficiary: Boolean = false,
    val saveToBeneficiaryBook: Boolean = false,
    val savedBeneficiaries: List<Beneficiary> = emptyList(),

    // 2FA Security states
    val showOtpDialog: Boolean = false,
    val simulatedOtpCode: String = "",
    val isVerifyingOtp: Boolean = false,
    val otpErrorMessage: String? = null,

    val showFaceDialog: Boolean = false,
    val isVerifyingFace: Boolean = false,
    val faceErrorMessage: String? = null,

    // Receipt and QR states
    val completedReceipt: TransactionReceipt? = null,
    val showQrScanner: Boolean = false,
) {
    val selectedFromAccount: Account?
        get() = accounts.firstOrNull { it.id == selectedFromAccountId }

    val selectedBank: ExternalBank?
        get() = supportedBanks.firstOrNull { it.bankCode == selectedBankCode }

    val parsedAmount: Long?
        get() = amountInput.toLongOrNull()

    val canSubmit: Boolean
        get() = !isSubmitting &&
            selectedFromAccountId != null &&
            toAccountNumber.isNotBlank() &&
            (!isInterbankMode || selectedBankCode != null) &&
            (parsedAmount ?: 0L) > 0L
}

/**
 * ViewModel for the internal & interbank Napas 24/7 transfer flow.
 */
class TransferViewModel(
    private val transactionService: TransactionService,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
    private val otpService: OtpService? = null,
    private val beneficiaryRepository: BeneficiaryRepository? = null,
    private val externalBankDao: ExternalBankDao? = null,
    private val securityRepository: SecurityRepository? = null,
) : ViewModel() {

    private val defaultNapasBanks = listOf(
        ExternalBank(1L, "VCB", "Ngân hàng Ngoại thương Việt Nam", "Vietcombank", "970436", true),
        ExternalBank(2L, "BIDV", "Ngân hàng Đầu tư và Phát triển VN", "BIDV", "970418", true),
        ExternalBank(3L, "CTG", "Ngân hàng Công thương Việt Nam", "VietinBank", "970415", true),
        ExternalBank(4L, "TCB", "Ngân hàng Kỹ thương Việt Nam", "Techcombank", "970407", true),
        ExternalBank(5L, "MB", "Ngân hàng Quân đội", "MBBank", "970422", true),
        ExternalBank(6L, "ACB", "Ngân hàng Á Châu", "ACB", "970416", true),
    )

    private val _uiState = MutableStateFlow(
        TransferUiState(
            supportedBanks = defaultNapasBanks,
            selectedBankCode = "VCB",
        )
    )
    val uiState: StateFlow<TransferUiState> = _uiState.asStateFlow()

    private var idempotencyKey: String? = null

    init {
        loadAccounts()
        loadBeneficiaries()
        loadSupportedBanks()
    }

    fun loadAccounts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val session = sessionManager.currentSession
                if (session == null) {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = "Phiên đăng nhập đã hết hạn")
                    }
                    return@launch
                }
                val accounts = accountRepository.getAccountsByUserIdSync(session.userId)
                    .filter { it.status == "ACTIVE" }
                _uiState.update { state ->
                    val selected = state.selectedFromAccountId
                        ?.takeIf { id -> accounts.any { account -> account.id == id } }
                        ?: accounts.firstOrNull()?.id
                    state.copy(isLoading = false, accounts = accounts, selectedFromAccountId = selected)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.toDomainError().message) }
            }
        }
    }

    private fun loadBeneficiaries() {
        val session = sessionManager.currentSession ?: return
        viewModelScope.launch {
            try {
                beneficiaryRepository?.observeBeneficiaries(session.userId)?.collect { list ->
                    _uiState.update { it.copy(savedBeneficiaries = list) }
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun loadSupportedBanks() {
        viewModelScope.launch {
            try {
                externalBankDao?.getSupportedBanks()?.collect { entities ->
                    if (entities.isNotEmpty()) {
                        val banks = entities.map {
                            ExternalBank(
                                id = it.id,
                                bankCode = it.bankCode,
                                bankName = it.bankName,
                                shortName = it.shortName,
                                bin = it.bin,
                                isSupported = it.isSupported,
                            )
                        }
                        _uiState.update {
                            it.copy(
                                supportedBanks = banks,
                                selectedBankCode = it.selectedBankCode ?: banks.firstOrNull()?.bankCode,
                            )
                        }
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    fun setInterbankMode(isInterbank: Boolean) {
        resetIdempotency()
        _uiState.update {
            it.copy(
                isInterbankMode = isInterbank,
                errorMessage = null,
                successMessage = null,
            )
        }
        lookupBeneficiaryName(_uiState.value.toAccountNumber)
    }

    fun onBankSelected(bankCode: String) {
        resetIdempotency()
        _uiState.update { it.copy(selectedBankCode = bankCode, errorMessage = null) }
        lookupBeneficiaryName(_uiState.value.toAccountNumber)
    }

    fun onToggleSaveBeneficiary(save: Boolean) {
        _uiState.update { it.copy(saveToBeneficiaryBook = save) }
    }

    fun onSelectBeneficiary(beneficiary: Beneficiary) {
        resetIdempotency()
        val isInterbank = beneficiary.bankName != "MEbanking Nội bộ"
        val matchedBank = _uiState.value.supportedBanks.firstOrNull {
            it.shortName.equals(beneficiary.bankName, ignoreCase = true) ||
            it.bankName.equals(beneficiary.bankName, ignoreCase = true)
        }
        _uiState.update {
            it.copy(
                toAccountNumber = beneficiary.accountNumber,
                isInterbankMode = isInterbank,
                selectedBankCode = matchedBank?.bankCode ?: if (isInterbank) "VCB" else it.selectedBankCode,
                beneficiaryName = beneficiary.recipientName,
                errorMessage = null,
                successMessage = null,
            )
        }
    }

    fun onFromAccountSelected(accountId: Long) {
        resetIdempotency()
        _uiState.update { it.copy(selectedFromAccountId = accountId, errorMessage = null, successMessage = null) }
    }

    fun onToAccountNumberChanged(value: String) {
        resetIdempotency()
        val clean = value.filter { it.isDigit() || it.isLetter() || it == '-' }
        _uiState.update { it.copy(toAccountNumber = clean, errorMessage = null, successMessage = null) }
        lookupBeneficiaryName(clean)
    }

    private fun lookupBeneficiaryName(
        accountNumber: String,
        preferredMerchantName: String? = null,
    ) {
        val trimmed = accountNumber.trim()
        if (trimmed.length < 5) {
            _uiState.update { it.copy(beneficiaryName = null, isLookingUpBeneficiary = false) }
            return
        }

        // 1. Check in saved beneficiaries
        val saved = _uiState.value.savedBeneficiaries.firstOrNull {
            it.accountNumber.equals(trimmed, ignoreCase = true)
        }
        if (saved != null) {
            _uiState.update { it.copy(beneficiaryName = saved.recipientName, isLookingUpBeneficiary = false) }
            return
        }

        // 2. Simulated Auto-Lookup via Napas 24/7 or Internal Directory
        val state = _uiState.value
        val merchantFallback = preferredMerchantName?.trim()?.takeIf { it.isNotEmpty() }
        val name = when {
            trimmed == "100123456789" -> "PHẠM MINH QUÂN"
            trimmed == "200123456789" -> "TRẦN VĂN B"
            trimmed == "999123456789" || trimmed == "9991-CHK" -> "LÊ CÁN BỘ"
            trimmed == "300123456789" || trimmed == "3001-CHK" -> "ME STORE TIỆN ÍCH"
            merchantFallback != null -> merchantFallback
            state.isInterbankMode -> {
                val bank = state.selectedBank?.shortName ?: "NAPAS 24/7"
                "CHỦ TK THỤ HƯỞNG • $bank"
            }
            else -> "NGUYỄN VĂN A • MEBANKING"
        }

        _uiState.update { it.copy(beneficiaryName = name, isLookingUpBeneficiary = false) }
    }

    fun onAmountChanged(value: String) {
        resetIdempotency()
        _uiState.update {
            it.copy(
                amountInput = value.filter(Char::isDigit),
                errorMessage = null,
                successMessage = null,
            )
        }
    }

    fun onNoteChanged(value: String) {
        resetIdempotency()
        _uiState.update { it.copy(note = value.take(120)) }
    }

    fun onShowQrScanner(show: Boolean) {
        _uiState.update { it.copy(showQrScanner = show) }
    }

    fun onApplyQrCode(
        accountNumber: String,
        amount: Long? = null,
        purpose: String? = null,
        note: String? = null,
        bankBin: String? = null,
        merchantName: String? = null,
    ) {
        resetIdempotency()
        val noteContent = (purpose ?: note)?.trim()?.takeIf { it.isNotEmpty() }
        val normalizedBin = bankBin?.trim()?.takeIf { it.isNotEmpty() }
        val currentState = _uiState.value
        val matchedExternalBank = normalizedBin
            ?.takeIf { it != com.mebanking.app.domain.util.VietQrPayload.MEBANK_BIN }
            ?.let { bin -> currentState.supportedBanks.firstOrNull { it.bin == bin } }
        val targetInterbankMode = when {
            normalizedBin == com.mebanking.app.domain.util.VietQrPayload.MEBANK_BIN -> false
            matchedExternalBank != null -> true
            else -> currentState.isInterbankMode
        }
        val targetBankCode = matchedExternalBank?.bankCode ?: currentState.selectedBankCode
        _uiState.update {
            it.copy(
                toAccountNumber = accountNumber.trim(),
                amountInput = amount?.takeIf { amt -> amt > 0L }?.toString() ?: it.amountInput,
                note = noteContent ?: it.note,
                isInterbankMode = targetInterbankMode,
                selectedBankCode = targetBankCode,
                showQrScanner = false,
                errorMessage = null,
                successMessage = null,
            )
        }
        lookupBeneficiaryName(accountNumber, preferredMerchantName = merchantName)
    }

    fun onDismissReceipt() {
        _uiState.update { it.copy(completedReceipt = null) }
    }

    fun onDismissOtpDialog() {
        _uiState.update { it.copy(showOtpDialog = false, isVerifyingOtp = false, otpErrorMessage = null) }
    }

    fun onDismissFaceDialog() {
        _uiState.update { it.copy(showFaceDialog = false, isVerifyingFace = false, faceErrorMessage = null) }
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

    fun initiateTransfer() {
        val state = _uiState.value
        if (state.isSubmitting) return

        val session = sessionManager.currentSession
        if (session == null) {
            _uiState.update { it.copy(errorMessage = "Phiên đăng nhập đã hết hạn") }
            return
        }
        val fromId = state.selectedFromAccountId
        if (fromId == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản nguồn") }
            return
        }
        val amount = state.parsedAmount
        if (amount == null || amount <= 0L) {
            _uiState.update { it.copy(errorMessage = "Số tiền chuyển phải lớn hơn 0") }
            return
        }
        if (state.toAccountNumber.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập số tài khoản đích") }
            return
        }
        val fromAccount = state.selectedFromAccount
        if (fromAccount != null && amount > fromAccount.balance) {
            _uiState.update { it.copy(errorMessage = "Số dư tài khoản nguồn không đủ") }
            return
        }

        // Apply 2FA Security policy by threshold
        if (amount > DefaultTransactionAuthenticationPolicy.HIGH_VALUE_THRESHOLD) {
            _uiState.update { it.copy(showFaceDialog = true, faceErrorMessage = null) }
        } else {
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
                submit()
            }
        }
    }

    fun onVerifyOtp(code: String) {
        val session = sessionManager.currentSession ?: return
        val otp = otpService
        if (otp == null) {
            _uiState.update { it.copy(showOtpDialog = false) }
            submit()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingOtp = true, otpErrorMessage = null) }
            val result = otp.verifyOtp(session.userId, code.trim())
            if (result.isSuccess && result.getOrNull() == true) {
                val key = idempotencyKey ?: UUID.randomUUID().toString().also { idempotencyKey = it }
                transactionService.authenticationPolicy.preAuthorize(key)
                _uiState.update { it.copy(isVerifyingOtp = false, showOtpDialog = false) }
                submit()
            } else {
                _uiState.update {
                    it.copy(
                        isVerifyingOtp = false,
                        otpErrorMessage = "Mã OTP không chính xác hoặc đã hết hạn",
                    )
                }
            }
        }
    }

    fun onVerifyFace() {
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingFace = true, faceErrorMessage = null) }
            val key = idempotencyKey ?: UUID.randomUUID().toString().also { idempotencyKey = it }
            transactionService.authenticationPolicy.preAuthorize(key)
            _uiState.update { it.copy(isVerifyingFace = false, showFaceDialog = false) }
            submit()
        }
    }

    fun submit() {
        val state = _uiState.value
        if (state.isSubmitting) return

        val session = sessionManager.currentSession
        if (session == null) {
            _uiState.update { it.copy(errorMessage = "Phiên đăng nhập đã hết hạn") }
            return
        }
        val fromId = state.selectedFromAccountId
        if (fromId == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản nguồn") }
            return
        }
        val amount = state.parsedAmount
        if (amount == null || amount <= 0L) {
            _uiState.update { it.copy(errorMessage = "Số tiền chuyển phải lớn hơn 0") }
            return
        }
        if (state.toAccountNumber.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập số tài khoản đích") }
            return
        }
        val fromAccount = state.selectedFromAccount
        if (fromAccount != null && amount > fromAccount.balance) {
            _uiState.update { it.copy(errorMessage = "Số dư tài khoản nguồn không đủ") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                if (securityRepository?.observeSettings(session.userId)?.firstOrNull()?.isEmergencyLocked == true) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = "🚨 Tài khoản đang ở chế độ Khóa Khẩn Cấp (Panic Freeze). Vui lòng mở khóa tại Trung tâm Bảo mật VIP trước khi chuyển tiền.",
                        )
                    }
                    return@launch
                }
                // Find or map target account ID
                val targetAccount = accountRepository.getAccountByNumber(state.toAccountNumber.trim())
                if (!state.isInterbankMode && targetAccount == null) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = "Không tìm thấy tài khoản đích trong hệ thống MEbanking",
                        )
                    }
                    return@launch
                }
                val targetId = targetAccount?.id ?: 2L // Default to account 2 if interbank or demo

                val key = idempotencyKey ?: UUID.randomUUID().toString().also { idempotencyKey = it }
                val noteText = if (state.isInterbankMode) {
                    val bank = state.selectedBank?.shortName ?: "NAPAS"
                    "[Napas 24/7 - $bank] ${state.note.ifBlank { "Chuyển tiền nhanh liên ngân hàng" }}"
                } else {
                    state.note.ifBlank { "Chuyển tiền nội bộ MEbanking" }
                }

                val request = TransferRequest(
                    fromAccountId = fromId,
                    toAccountId = targetId,
                    amount = amount,
                    idempotencyKey = key,
                    note = noteText,
                )

                val result = transactionService.executeTransfer(request, session)
                result
                    .onSuccess { tx ->
                        idempotencyKey = null
                        val receipt = TransactionReceipt(
                            transactionId = tx.transactionId,
                            amount = amount,
                            transactionType = if (state.isInterbankMode) "Chuyển tiền Napas 24/7" else "Chuyển tiền nội bộ MEbanking",
                            fromAccountNumber = state.selectedFromAccount?.accountNumber ?: "",
                            fromAccountName = session.fullName,
                            toAccountNumber = state.toAccountNumber,
                            toAccountName = state.beneficiaryName ?: state.toAccountNumber,
                            bankName = if (state.isInterbankMode) (state.selectedBank?.shortName ?: "Liên ngân hàng") else "ME Banking",
                            timestamp = tx.timestamp,
                            note = noteText,
                        )

                        // Auto-save to Beneficiary Directory if checked
                        if (state.saveToBeneficiaryBook) {
                            val name = state.beneficiaryName ?: "Người nhận ${state.toAccountNumber.takeLast(4)}"
                            val bankName = if (state.isInterbankMode) state.selectedBank?.shortName ?: "Liên ngân hàng" else "MEbanking Nội bộ"
                            val bin = state.selectedBank?.bin ?: "970422"
                            val newBen = Beneficiary(
                                id = UUID.randomUUID().toString(),
                                userId = session.userId,
                                accountNumber = state.toAccountNumber,
                                recipientName = name,
                                nickname = name,
                                bankName = bankName,
                                bankBin = bin,
                                avatarEmoji = "👤",
                                isFavorite = true,
                            )
                            beneficiaryRepository?.addBeneficiary(newBen)
                        }

                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                completedReceipt = receipt,
                                successMessage = "Chuyển khoản thành công. Mã giao dịch #${tx.transactionId}",
                                toAccountNumber = "",
                                amountInput = "",
                                note = "",
                            )
                        }
                        refreshBalances(session)
                    }
                    .onFailure { throwable ->
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                errorMessage = throwable.toDomainError().message ?: "Chuyển khoản thất bại",
                            )
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = e.toDomainError().message ?: "Chuyển khoản thất bại",
                    )
                }
            }
        }
    }

    private suspend fun refreshBalances(session: UserSession) {
        try {
            val accounts = accountRepository.getAccountsByUserIdSync(session.userId)
                .filter { it.status == "ACTIVE" }
            _uiState.update { state ->
                val selected = state.selectedFromAccountId
                    ?.takeIf { id -> accounts.any { account -> account.id == id } }
                    ?: accounts.firstOrNull()?.id
                state.copy(accounts = accounts, selectedFromAccountId = selected)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Balance refresh is best-effort; the transaction already succeeded.
        }
    }

    private fun resetIdempotency() {
        idempotencyKey = null
    }
}
