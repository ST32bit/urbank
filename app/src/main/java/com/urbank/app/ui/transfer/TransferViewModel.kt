package com.urbank.app.ui.transfer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.local.dao.ExternalBankDao
import com.urbank.app.data.local.dao.UserDao
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.data.repository.BeneficiaryRepository
import com.urbank.app.data.repository.CardRepository
import com.urbank.app.data.repository.LoyaltyRepository
import com.urbank.app.data.repository.SecurityRepository
import com.urbank.app.data.repository.TransactionRepository
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.Beneficiary
import com.urbank.app.domain.model.ExternalBank
import com.urbank.app.domain.model.TransactionStatus
import com.urbank.app.domain.model.TransactionType
import com.urbank.app.domain.model.TransferRequest
import com.urbank.app.domain.model.UserSession
import com.urbank.app.domain.model.toDomainError
import com.urbank.app.domain.service.DefaultTransactionAuthenticationPolicy
import com.urbank.app.domain.service.OtpService
import com.urbank.app.domain.service.SessionManager
import com.urbank.app.domain.service.TransactionService
import com.urbank.app.domain.util.VietQrPayload
import com.urbank.app.ui.common.TransactionReceipt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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

    val isInterbankMode: Boolean = false,
    val supportedBanks: List<ExternalBank> = emptyList(),
    val selectedBankCode: String? = "URBANK",
    val beneficiaryName: String? = null,
    val isLookingUpBeneficiary: Boolean = false,
    val beneficiaryLookupError: String? = null,
    val saveToBeneficiaryBook: Boolean = false,
    val savedBeneficiaries: List<Beneficiary> = emptyList(),
    val isMerchantQrPayment: Boolean = false,
    val useVnPaySandbox: Boolean = false,
    val showVnPaySheet: Boolean = false,
    val vnPayReference: String? = null,

    val showOtpDialog: Boolean = false,
    val simulatedOtpCode: String = "",
    val isVerifyingOtp: Boolean = false,
    val otpErrorMessage: String? = null,

    val showFaceDialog: Boolean = false,
    val isVerifyingFace: Boolean = false,
    val faceErrorMessage: String? = null,
    val faceReasonMessage: String? = null,

    val completedReceipt: TransactionReceipt? = null,
    val showQrScanner: Boolean = false,
) {
    val selectedFromAccount: Account?
        get() = accounts.firstOrNull { it.id == selectedFromAccountId }

    val selectedBank: ExternalBank?
        get() = supportedBanks.firstOrNull { it.bankCode == selectedBankCode }

    val parsedAmount: Long?
        get() = amountInput.toLongOrNull()

    val requiredDigitsForSelectedBank: Int
        get() = requiredDigitsForBank(selectedBankCode)

    val canSubmit: Boolean
        get() = !isSubmitting &&
            !isLookingUpBeneficiary &&
            beneficiaryLookupError == null &&
            selectedFromAccountId != null &&
            toAccountNumber.isNotBlank() &&
            selectedBankCode != null &&
            (parsedAmount ?: 0L) > MIN_TRANSFER_AMOUNT

    companion object {
        const val MIN_TRANSFER_AMOUNT = 2_000L
        const val URBANK_BANK_CODE = "URBANK"

        fun requiredDigitsForBank(bankCode: String?): Int = when (bankCode?.uppercase()) {
            "URBANK", null -> 12
            "VCB" -> 10
            "BIDV" -> 14
            "CTG" -> 12
            "TCB" -> 10
            "MB" -> 10
            "ACB" -> 9
            else -> 10
        }
    }
}

class TransferViewModel(
    private val transactionService: TransactionService,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
    private val otpService: OtpService? = null,
    private val beneficiaryRepository: BeneficiaryRepository? = null,
    private val externalBankDao: ExternalBankDao? = null,
    private val securityRepository: SecurityRepository? = null,
    private val simulatorService: com.urbank.app.domain.service.SimulatorService? = null,
    private val transactionRepository: TransactionRepository? = null,
    private val userDao: UserDao? = null,
    private val cardRepository: CardRepository? = null,
    private val loyaltyRepository: LoyaltyRepository? = null,
) : ViewModel() {

    private val urBankOption = ExternalBank(
        id = 0L,
        bankCode = TransferUiState.URBANK_BANK_CODE,
        bankName = "Ngân hàng số UrBank",
        shortName = "UrBank",
        bin = VietQrPayload.URBANK_BIN,
        isSupported = true,
    )

    private val defaultNapasBanks = listOf(
        urBankOption,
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
            selectedBankCode = TransferUiState.URBANK_BANK_CODE,
            isInterbankMode = false,
        )
    )
    val uiState: StateFlow<TransferUiState> = _uiState.asStateFlow()

    private var idempotencyKey: String? = null
    private var lookupJob: Job? = null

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
                    .filter { it.status == "ACTIVE" && it.accountType != com.urbank.app.domain.model.AccountType.MORTGAGE }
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
                    val externalBanks = entities
                        .filterNot { it.bankCode.equals(TransferUiState.URBANK_BANK_CODE, ignoreCase = true) }
                        .map {
                            ExternalBank(
                                id = it.id,
                                bankCode = it.bankCode,
                                bankName = it.bankName,
                                shortName = it.shortName,
                                bin = it.bin,
                                isSupported = it.isSupported,
                            )
                        }
                    val unifiedBanks = listOf(urBankOption) + externalBanks
                    _uiState.update { state ->
                        val nextSelected = state.selectedBankCode
                            ?.takeIf { code -> unifiedBanks.any { it.bankCode.equals(code, ignoreCase = true) } }
                            ?: TransferUiState.URBANK_BANK_CODE
                        state.copy(
                            supportedBanks = unifiedBanks,
                            selectedBankCode = nextSelected,
                            isInterbankMode = !nextSelected.equals(TransferUiState.URBANK_BANK_CODE, ignoreCase = true),
                        )
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    fun setInterbankMode(isInterbank: Boolean) {
        val nextBank = if (isInterbank) {
            _uiState.value.supportedBanks
                .firstOrNull { !it.bankCode.equals(TransferUiState.URBANK_BANK_CODE, ignoreCase = true) }
                ?.bankCode
                ?: "VCB"
        } else {
            TransferUiState.URBANK_BANK_CODE
        }
        onBankSelected(nextBank)
    }

    fun onBankSelected(bankCode: String) {
        resetIdempotency()
        val isInterbank = !bankCode.equals(TransferUiState.URBANK_BANK_CODE, ignoreCase = true)
        _uiState.update {
            it.copy(
                selectedBankCode = bankCode,
                isInterbankMode = isInterbank,
                errorMessage = null,
            )
        }
        lookupBeneficiaryName(_uiState.value.toAccountNumber)
    }

    fun onToggleSaveBeneficiary(save: Boolean) {
        _uiState.update { it.copy(saveToBeneficiaryBook = save) }
    }

    fun onSelectBeneficiary(beneficiary: Beneficiary) {
        resetIdempotency()
        val isUrBankTarget = beneficiary.bankBin == VietQrPayload.URBANK_BIN ||
            beneficiary.bankName.contains("UrBank", ignoreCase = true)
        val matchedBank = if (isUrBankTarget) {
            urBankOption
        } else {
            _uiState.value.supportedBanks.firstOrNull {
                it.shortName.equals(beneficiary.bankName, ignoreCase = true) ||
                    it.bankName.equals(beneficiary.bankName, ignoreCase = true) ||
                    it.bin == beneficiary.bankBin
            }
        }
        val targetCode = matchedBank?.bankCode ?: if (isUrBankTarget) TransferUiState.URBANK_BANK_CODE else "VCB"
        val isInterbank = !targetCode.equals(TransferUiState.URBANK_BANK_CODE, ignoreCase = true)
        _uiState.update {
            it.copy(
                toAccountNumber = beneficiary.accountNumber.filter(Char::isDigit),
                isInterbankMode = isInterbank,
                selectedBankCode = targetCode,
                beneficiaryName = null,
                beneficiaryLookupError = null,
                isMerchantQrPayment = false,
                errorMessage = null,
                successMessage = null,
            )
        }
        lookupBeneficiaryName(beneficiary.accountNumber.filter(Char::isDigit), preferredMerchantName = beneficiary.recipientName)
    }

    fun onFromAccountSelected(accountId: Long) {
        resetIdempotency()
        _uiState.update { it.copy(selectedFromAccountId = accountId, errorMessage = null, successMessage = null) }
        if (_uiState.value.toAccountNumber.isNotBlank()) {
            lookupBeneficiaryName(_uiState.value.toAccountNumber)
        }
    }

    fun onToAccountNumberChanged(value: String) {
        resetIdempotency()
        val clean = value.filter { it.isDigit() }.take(19)
        _uiState.update {
            it.copy(
                toAccountNumber = clean,
                isMerchantQrPayment = false,
                errorMessage = null,
                successMessage = null,
            )
        }
        lookupBeneficiaryName(clean)
    }

    private fun lookupBeneficiaryName(
        accountNumber: String,
        preferredMerchantName: String? = null,
    ) {
        lookupJob?.cancel()
        val trimmed = accountNumber.trim()
        if (trimmed.isEmpty()) {
            _uiState.update {
                it.copy(
                    beneficiaryName = null,
                    beneficiaryLookupError = null,
                    isLookingUpBeneficiary = false,
                )
            }
            return
        }

        val currentState = _uiState.value
        val activeBankCode = currentState.selectedBankCode ?: TransferUiState.URBANK_BANK_CODE
        val isUrBank = activeBankCode.equals(TransferUiState.URBANK_BANK_CODE, ignoreCase = true)
        val bankLabel = currentState.selectedBank?.shortName ?: if (isUrBank) "UrBank" else activeBankCode
        val expectedDigits = TransferUiState.requiredDigitsForBank(activeBankCode)

        if (!trimmed.all { it.isDigit() } || trimmed.length != expectedDigits) {
            _uiState.update {
                it.copy(
                    beneficiaryName = null,
                    isLookingUpBeneficiary = false,
                    beneficiaryLookupError = "Số tài khoản không đúng ($bankLabel yêu cầu đúng $expectedDigits chữ số)",
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                beneficiaryName = null,
                beneficiaryLookupError = null,
                isLookingUpBeneficiary = true,
            )
        }

        lookupJob = viewModelScope.launch {
            delay(350L)
            val state = _uiState.value
            val merchantFallback = preferredMerchantName?.trim()?.takeIf { it.isNotEmpty() }

            if (isUrBank) {
                val roomAccount = runCatching { accountRepository.getAccountByNumber(trimmed) }.getOrNull()
                if (roomAccount == null) {
                    _uiState.update {
                        it.copy(
                            beneficiaryName = null,
                            beneficiaryLookupError = "Tài khoản ngân hàng không hợp lệ",
                            isLookingUpBeneficiary = false,
                        )
                    }
                    return@launch
                }
                if (roomAccount.id == state.selectedFromAccountId) {
                    _uiState.update {
                        it.copy(
                            beneficiaryName = null,
                            beneficiaryLookupError = "Không thể chuyển khoản vào chính tài khoản nguồn",
                            isLookingUpBeneficiary = false,
                        )
                    }
                    return@launch
                }
                if (!roomAccount.status.equals("ACTIVE", ignoreCase = true)) {
                    _uiState.update {
                        it.copy(
                            beneficiaryName = null,
                            beneficiaryLookupError = "Tài khoản thụ hưởng đang bị khóa hoặc chưa kích hoạt",
                            isLookingUpBeneficiary = false,
                        )
                    }
                    return@launch
                }
                val ownerName = runCatching { userDao?.getById(roomAccount.userId)?.fullName }.getOrNull()
                val saved = state.savedBeneficiaries.firstOrNull {
                    it.accountNumber.equals(trimmed, ignoreCase = true)
                }
                val resolvedName = when {
                    state.isMerchantQrPayment && merchantFallback != null -> normalizeUpperAscii(merchantFallback)
                    !ownerName.isNullOrBlank() -> normalizeUpperAscii(ownerName)
                    !saved?.recipientName.isNullOrBlank() -> normalizeUpperAscii(saved!!.recipientName)
                    merchantFallback != null -> normalizeUpperAscii(merchantFallback)
                    else -> "KHÁCH HÀNG URBANK • ${roomAccount.accountNumber.takeLast(4)}"
                }
                _uiState.update {
                    it.copy(
                        beneficiaryName = resolvedName,
                        beneficiaryLookupError = null,
                        isLookingUpBeneficiary = false,
                    )
                }
            } else {
                val isBlockedDummy = trimmed.startsWith("0000") || trimmed.all { ch -> ch == trimmed.first() }
                if (isBlockedDummy) {
                    _uiState.update {
                        it.copy(
                            beneficiaryName = null,
                            beneficiaryLookupError = "Tài khoản ngân hàng không hợp lệ",
                            isLookingUpBeneficiary = false,
                        )
                    }
                    return@launch
                }
                val saved = state.savedBeneficiaries.firstOrNull {
                    it.accountNumber.equals(trimmed, ignoreCase = true)
                }
                val resolvedName = when {
                    merchantFallback != null -> normalizeUpperAscii(merchantFallback)
                    !saved?.recipientName.isNullOrBlank() -> normalizeUpperAscii(saved!!.recipientName)
                    else -> {
                        val mapped = mapNapasPrefixName(trimmed, activeBankCode)
                        "$mapped • $bankLabel"
                    }
                }
                _uiState.update {
                    it.copy(
                        beneficiaryName = resolvedName,
                        beneficiaryLookupError = null,
                        isLookingUpBeneficiary = false,
                    )
                }
            }
        }
    }

    private fun mapNapasPrefixName(accountNumber: String, bankCode: String?): String {
        val prefix = accountNumber.take(2)
        return when (bankCode?.uppercase()) {
            "VCB" -> if (prefix == "01" || prefix == "10") "NGUYEN QUOC HUY" else "PHAM THANH THAO"
            "BIDV" -> if (prefix == "12" || prefix == "21") "TRAN DUC ANH" else "NGUYEN MINH DUC"
            "TCB" -> "LE HOANG BAO"
            "MB" -> "VO MINH KHOA"
            "CTG" -> "DANG THI MAI"
            "ACB" -> "HOANG GIA BAO"
            else -> "CHỦ TK THỤ HƯỞNG"
        }
    }

    private fun normalizeUpperAscii(input: String): String {
        val normalized = java.text.Normalizer.normalize(input.trim(), java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .replace('đ', 'd')
            .replace('Đ', 'D')
        return normalized.uppercase(java.util.Locale.US)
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

    fun onAddQuickAmount(delta: Long) {
        val current = _uiState.value.parsedAmount ?: 0L
        val next = (current + delta).coerceAtMost(999_999_999_999L)
        onAmountChanged(next.toString())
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
        isMerchantPayment: Boolean = false,
    ) {
        resetIdempotency()
        val cleanAccount = accountNumber.trim().filter(Char::isDigit)
        val noteContent = (purpose ?: note)?.trim()?.takeIf { it.isNotEmpty() }
        val normalizedBin = bankBin?.trim()?.takeIf { it.isNotEmpty() }
        val currentState = _uiState.value
        val matchedExternalBank = normalizedBin
            ?.takeIf { it != VietQrPayload.URBANK_BIN }
            ?.let { bin -> currentState.supportedBanks.firstOrNull { it.bin == bin } }
        val targetBankCode = when {
            normalizedBin == null || normalizedBin == VietQrPayload.URBANK_BIN -> TransferUiState.URBANK_BANK_CODE
            matchedExternalBank != null -> matchedExternalBank.bankCode
            else -> currentState.selectedBankCode ?: TransferUiState.URBANK_BANK_CODE
        }
        val targetInterbankMode = !targetBankCode.equals(TransferUiState.URBANK_BANK_CODE, ignoreCase = true)
        _uiState.update {
            it.copy(
                toAccountNumber = cleanAccount,
                amountInput = amount?.takeIf { amt -> amt > 0L }?.toString() ?: it.amountInput,
                note = noteContent ?: it.note,
                isInterbankMode = targetInterbankMode,
                selectedBankCode = targetBankCode,
                isMerchantQrPayment = isMerchantPayment,
                showQrScanner = false,
                errorMessage = null,
                successMessage = null,
            )
        }
        lookupBeneficiaryName(cleanAccount, preferredMerchantName = merchantName)
    }

    fun onDismissReceipt() {
        _uiState.update { it.copy(completedReceipt = null) }
    }

    fun startNewTransactionAfterReceipt() {
        resetIdempotency()
        _uiState.update {
            it.copy(
                completedReceipt = null,
                toAccountNumber = "",
                beneficiaryName = null,
                amountInput = "",
                note = "",
                errorMessage = null,
                successMessage = null,
            )
        }
    }

    fun saveTemplateFromReceipt(receipt: TransactionReceipt) {
        val session = sessionManager.currentSession ?: return
        val targetAcc = receipt.toAccountNumber.trim()
        if (targetAcc.isBlank()) return
        val repo = beneficiaryRepository ?: return
        viewModelScope.launch {
            val alreadyExists = _uiState.value.savedBeneficiaries.any { it.accountNumber == targetAcc }
            if (!alreadyExists) {
                val displayName = receipt.toAccountName.trim()
                    .ifBlank { "Mẫu chuyển $targetAcc" }
                repo.addBeneficiary(
                    Beneficiary(
                        id = UUID.randomUUID().toString(),
                        userId = session.userId,
                        accountNumber = targetAcc,
                        recipientName = displayName,
                        nickname = displayName,
                        bankName = if (receipt.bankName == "UrBank" || receipt.bankName == "UrBank") "UrBank Nội bộ" else receipt.bankName,
                        bankBin = com.urbank.app.domain.util.VietQrPayload.URBANK_BIN,
                        avatarEmoji = "⭐",
                        isFavorite = true,
                    )
                )
            }
            _uiState.update {
                it.copy(successMessage = "Đã lưu mẫu chuyển tiền $targetAcc vào Danh bạ")
            }
        }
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

    private suspend fun validateTransferBeforeExecution(
        state: TransferUiState,
        session: UserSession,
    ): String? {
        if (state.selectedFromAccountId == null) {
            return "Vui lòng chọn tài khoản nguồn"
        }
        val toNumber = state.toAccountNumber.trim()
        if (toNumber.isBlank()) {
            return "Vui lòng nhập số tài khoản nhận tiền"
        }
        val activeBankCode = state.selectedBankCode ?: TransferUiState.URBANK_BANK_CODE
        val isUrBank = activeBankCode.equals(TransferUiState.URBANK_BANK_CODE, ignoreCase = true)
        val bankLabel = state.selectedBank?.shortName ?: if (isUrBank) "UrBank" else activeBankCode
        val expectedDigits = TransferUiState.requiredDigitsForBank(activeBankCode)
        if (!toNumber.all { it.isDigit() } || toNumber.length != expectedDigits) {
            return "Số tài khoản không đúng ($bankLabel yêu cầu đúng $expectedDigits chữ số)"
        }
        if (isUrBank) {
            val targetAccount = runCatching { accountRepository.getAccountByNumber(toNumber) }.getOrNull()
                ?: return "Tài khoản ngân hàng không hợp lệ"
            if (targetAccount.id == state.selectedFromAccountId) {
                return "Không thể chuyển khoản vào chính tài khoản nguồn"
            }
            if (!targetAccount.status.equals("ACTIVE", ignoreCase = true)) {
                return "Tài khoản thụ hưởng đang bị khóa hoặc chưa kích hoạt"
            }
        } else {
            val isBlockedDummy = toNumber.startsWith("0000") || toNumber.all { ch -> ch == toNumber.first() }
            if (isBlockedDummy) {
                return "Tài khoản ngân hàng không hợp lệ"
            }
        }
        val amount = state.parsedAmount
        if (amount == null || amount <= TransferUiState.MIN_TRANSFER_AMOUNT) {
            return "Số tiền chuyển tối thiểu phải trên 2.000 đồng"
        }
        val fromAccount = state.selectedFromAccount
        if (fromAccount != null && amount > fromAccount.balance) {
            return "Số dư tài khoản nguồn không đủ"
        }
        if (securityRepository?.observeSettings(session.userId)?.firstOrNull()?.isEmergencyLocked == true) {
            return "Tài khoản đang ở chế độ Khóa Khẩn Cấp (Panic Freeze). Vui lòng mở khóa trước khi giao dịch."
        }
        val fromId = state.selectedFromAccountId
        if (fromId != null) {
            val cardLockCheck = cardRepository?.checkAccountCardActive(session.userId, fromId)
            if (cardLockCheck?.isFailure == true) {
                return cardLockCheck.exceptionOrNull()?.message ?: "Thẻ liên kết với tài khoản đang tạm khóa"
            }
        }
        val limitCheck = securityRepository?.checkTransferAllowed(session.userId, amount)
        if (limitCheck?.isFailure == true) {
            return limitCheck.exceptionOrNull()?.message ?: "Giao dịch vượt hạn mức cho phép"
        }
        return null
    }

    fun onToggleVnPaySandbox(enabled: Boolean) {
        _uiState.update {
            it.copy(
                useVnPaySandbox = enabled,
                showVnPaySheet = false,
                vnPayReference = null,
                errorMessage = null,
            )
        }
    }

    fun dismissVnPaySheet() {
        _uiState.update { it.copy(showVnPaySheet = false) }
    }

    fun onVnPayFailed(message: String) {
        _uiState.update { it.copy(showVnPaySheet = false, errorMessage = message) }
    }

    fun onVnPayConfirmed(gatewayDetail: String) {
        val session = sessionManager.currentSession ?: return
        val amount = _uiState.value.parsedAmount ?: return
        _uiState.update {
            it.copy(
                showVnPaySheet = false,
                vnPayReference = gatewayDetail,
                errorMessage = null,
            )
        }
        viewModelScope.launch {
            startTransferAuthChallenge(session, amount)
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

        viewModelScope.launch {
            val validationError = validateTransferBeforeExecution(state, session)
            if (validationError != null) {
                _uiState.update { it.copy(errorMessage = validationError) }
                return@launch
            }
            val amount = state.parsedAmount ?: return@launch
            if (state.useVnPaySandbox && state.vnPayReference == null) {
                _uiState.update { it.copy(showVnPaySheet = true, errorMessage = null) }
                return@launch
            }
            startTransferAuthChallenge(session, amount)
        }
    }

    private suspend fun startTransferAuthChallenge(session: UserSession, amount: Long) {
        val state = _uiState.value
        val challenge = com.urbank.app.ui.common.CoreBankingAuthSupport.evaluateAuthChallenge(
            userId = session.userId,
            amount = amount,
            accounts = state.accounts,
            otpService = otpService,
            securityRepository = securityRepository,
            transactionRepository = transactionRepository,
            defaultReasonAbove10M = "Giao dịch vượt 10.000.000 ₫. Vui lòng quét gương mặt và nhập mã Smart OTP để xác thực.",
        )

        if (challenge.requiresBiometricFirst) {
            _uiState.update {
                it.copy(
                    showFaceDialog = true,
                    simulatedOtpCode = challenge.simulatedOtpCode,
                    faceErrorMessage = null,
                    otpErrorMessage = null,
                    faceReasonMessage = challenge.reasonText
                        ?: "Giao dịch vượt 10.000.000 ₫. Vui lòng quét gương mặt và nhập mã Smart OTP để xác thực.",
                )
            }
        } else {
            val otp = otpService
            if (otp != null) {
                _uiState.update {
                    it.copy(
                        showOtpDialog = true,
                        simulatedOtpCode = challenge.simulatedOtpCode,
                        otpErrorMessage = null,
                    )
                }
            } else {
                submit()
            }
        }
    }

    fun onVerifyOtp(code: String) {
        val session = sessionManager.currentSession ?: return
        val otp = otpService
        val trimmed = code.trim()
        if (otp == null && securityRepository == null) {
            _uiState.update { it.copy(showOtpDialog = false) }
            submit()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingOtp = true, otpErrorMessage = null) }
            val lockoutMsg = securityRepository?.getPinLockoutMessage(session.userId)
            if (lockoutMsg != null) {
                _uiState.update { it.copy(isVerifyingOtp = false, otpErrorMessage = lockoutMsg) }
                return@launch
            }
            val pinValid = securityRepository?.verifySmartOtpPin(session.userId, trimmed) == true
            val otpValid = otp?.verifyOtp(session.userId, trimmed)?.getOrNull() == true
            if (pinValid || otpValid) {
                val key = idempotencyKey ?: UUID.randomUUID().toString().also { idempotencyKey = it }
                transactionService.authenticationPolicy.preAuthorize(key)
                _uiState.update { it.copy(isVerifyingOtp = false, showOtpDialog = false) }
                submit()
            } else {
                val updatedLock = securityRepository?.getPinLockoutMessage(session.userId)
                _uiState.update {
                    it.copy(
                        isVerifyingOtp = false,
                        otpErrorMessage = updatedLock ?: "Mã Smart OTP không chính xác hoặc đã hết hạn",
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

    fun onVerifyFaceWithPin(code: String) {
        val session = sessionManager.currentSession ?: return
        val trimmed = code.trim()
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingFace = true, faceErrorMessage = null, otpErrorMessage = null) }
            val pinValid = securityRepository?.verifySmartOtpPin(session.userId, trimmed) == true
            val otpValid = otpService?.verifyOtp(session.userId, trimmed)?.getOrNull() == true
            val fallbackValid = otpService == null && securityRepository == null && trimmed.length == 6
            if (pinValid || otpValid || fallbackValid) {
                val key = idempotencyKey ?: UUID.randomUUID().toString().also { idempotencyKey = it }
                transactionService.authenticationPolicy.preAuthorize(key)
                _uiState.update { it.copy(isVerifyingFace = false, showFaceDialog = false) }
                submit()
            } else {
                _uiState.update {
                    it.copy(
                        isVerifyingFace = false,
                        otpErrorMessage = "Mã Smart OTP không chính xác hoặc đã hết hạn",
                    )
                }
            }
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
        val fromId = state.selectedFromAccountId ?: run {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản nguồn") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                val validationError = validateTransferBeforeExecution(state, session)
                if (validationError != null) {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = validationError) }
                    return@launch
                }

                val amount = state.parsedAmount ?: return@launch
                val toNumber = state.toAccountNumber.trim()
                val isUrBank = (state.selectedBankCode ?: TransferUiState.URBANK_BANK_CODE)
                    .equals(TransferUiState.URBANK_BANK_CODE, ignoreCase = true)

                val key = idempotencyKey ?: UUID.randomUUID().toString().also { idempotencyKey = it }
                val baseNote = when {
                    state.isMerchantQrPayment -> "[Thanh toán QR cửa hàng] ${state.note.ifBlank { state.beneficiaryName ?: toNumber }}"
                    !isUrBank -> {
                        val bank = state.selectedBank?.shortName ?: "NAPAS"
                        "[Napas 24/7 - $bank] ${state.note.ifBlank { "Chuyển tiền nhanh liên ngân hàng" }}"
                    }
                    else -> state.note.ifBlank { "Chuyển tiền nội bộ UrBank" }
                }
                val noteText = state.vnPayReference?.let { ref -> "[$ref] $baseNote" } ?: baseNote

                val result = if (!isUrBank && simulatorService != null) {
                    simulatorService.simulateInterbankTransfer(
                        fromAccountId = fromId,
                        bankCode = state.selectedBankCode ?: "VCB",
                        toAccountNo = toNumber,
                        amount = amount,
                        idempotencyKey = key,
                        session = session,
                    )
                } else {
                    val targetAccount = accountRepository.getAccountByNumber(toNumber)
                    if (targetAccount == null) {
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                errorMessage = "Tài khoản ngân hàng không hợp lệ",
                            )
                        }
                        return@launch
                    }
                    val request = TransferRequest(
                        fromAccountId = fromId,
                        toAccountId = targetAccount.id,
                        amount = amount,
                        idempotencyKey = key,
                        note = noteText,
                    )
                    transactionService.executeTransfer(request, session)
                }
                result
                    .onSuccess { tx ->
                        idempotencyKey = null
                        val txLabel = when {
                            state.vnPayReference != null -> "Chuyển tiền qua VNPAY Sandbox"
                            state.isMerchantQrPayment -> "Thanh toán QR cửa hàng"
                            !isUrBank -> "Chuyển tiền Napas 24/7"
                            else -> "Chuyển tiền nội bộ UrBank"
                        }
                        val receipt = TransactionReceipt(
                            transactionId = tx.transactionId,
                            amount = amount,
                            transactionType = txLabel,
                            fromAccountNumber = state.selectedFromAccount?.accountNumber ?: "",
                            fromAccountName = session.fullName,
                            toAccountNumber = toNumber,
                            toAccountName = state.beneficiaryName ?: toNumber,
                            bankName = if (!isUrBank) (state.selectedBank?.shortName ?: "Liên ngân hàng") else "UrBank",
                            timestamp = tx.timestamp,
                            note = noteText,
                        )

                        if (state.isMerchantQrPayment) {
                            val points = (amount / 10_000L).toInt().coerceIn(5, 500)
                            loyaltyRepository?.earnPoints(
                                session.userId,
                                points,
                                "Thanh toán QR cửa hàng ${state.beneficiaryName ?: toNumber}",
                            )
                        }

                        if (state.saveToBeneficiaryBook) {
                            val name = state.beneficiaryName ?: "Người nhận ${toNumber.takeLast(4)}"
                            val bankName = if (!isUrBank) state.selectedBank?.shortName ?: "Liên ngân hàng" else "UrBank Nội bộ"
                            val bin = state.selectedBank?.bin ?: VietQrPayload.URBANK_BIN
                            val newBen = Beneficiary(
                                id = UUID.randomUUID().toString(),
                                userId = session.userId,
                                accountNumber = toNumber,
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
                                isMerchantQrPayment = false,
                                vnPayReference = null,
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
        }
    }

    private fun resetIdempotency() {
        idempotencyKey = null
    }
}
