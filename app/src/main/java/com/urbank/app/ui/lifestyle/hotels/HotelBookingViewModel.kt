package com.urbank.app.ui.lifestyle.hotels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.local.entity.lifestyle.HotelBookingEntity
import com.urbank.app.data.local.entity.lifestyle.HotelEntity
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.data.repository.SecurityRepository
import com.urbank.app.data.repository.TransactionRepository
import com.urbank.app.data.repository.lifestyle.LifestyleRepository
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.model.DomainError
import com.urbank.app.domain.model.TransactionStatus
import com.urbank.app.domain.model.TransactionType
import com.urbank.app.domain.model.UserState
import com.urbank.app.domain.service.DefaultTransactionAuthenticationPolicy
import com.urbank.app.domain.service.OtpService
import com.urbank.app.domain.service.SessionManager
import com.urbank.app.ui.common.TransactionReceipt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HotelBookingUiState(
    val hotels: List<HotelEntity> = emptyList(),
    val bookingHistory: List<HotelBookingEntity> = emptyList(),
    val selectedCity: String = "Tất cả",
    val selectedHotel: HotelEntity? = null,
    val guestName: String = "",
    val nights: Int = 1,
    val roomType: String = "Deluxe King",
    val checkInLabel: String = "Hôm nay",
    val accounts: List<Account> = emptyList(),
    val selectedAccount: Account? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val successBooking: HotelBookingEntity? = null,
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
)

class HotelBookingViewModel(
    private val lifestyleRepository: LifestyleRepository,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
    private val otpService: OtpService? = null,
    private val securityRepository: SecurityRepository? = null,
    private val transactionRepository: TransactionRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HotelBookingUiState())
    val uiState: StateFlow<HotelBookingUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        val session = sessionManager.currentSession ?: return
        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null,
                guestName = session.fullName.ifBlank { UserState.DEFAULT_HOLDER_NAME },
            )
        }

        viewModelScope.launch {
            try {
                accountRepository.observeAccountsByUserId(session.userId).collect { accs ->
                    _uiState.update { state ->
                        val checkingAcc = accs.firstOrNull { it.accountType == AccountType.CHECKING }
                            ?: accs.firstOrNull()
                        val preserved = state.selectedAccount?.let { cur -> accs.firstOrNull { it.id == cur.id } }
                        state.copy(
                            accounts = accs,
                            selectedAccount = preserved ?: checkingAcc,
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message ?: "Lỗi tải tài khoản") }
            }
        }

        viewModelScope.launch {
            lifestyleRepository.getAllHotels().collect { allHotels ->
                _uiState.update { state ->
                    val filtered = if (state.selectedCity == "Tất cả") {
                        allHotels
                    } else {
                        allHotels.filter { it.city.contains(state.selectedCity) }
                    }
                    state.copy(hotels = filtered, isLoading = false)
                }
            }
        }

        viewModelScope.launch {
            lifestyleRepository.getHotelBookings(session.userId).collect { list ->
                _uiState.update { it.copy(bookingHistory = list) }
            }
        }
    }

    fun onCitySelected(city: String) {
        _uiState.update { it.copy(selectedCity = city) }
        loadData()
    }

    fun onHotelSelected(hotel: HotelEntity?) {
        _uiState.update { it.copy(selectedHotel = hotel, nights = 1) }
    }

    fun onGuestNameChanged(name: String) {
        _uiState.update { it.copy(guestName = name) }
    }

    fun onNightsChanged(nights: Int) {
        if (nights in 1..30) {
            _uiState.update { it.copy(nights = nights) }
        }
    }

    fun onRoomTypeChanged(roomType: String) {
        _uiState.update { it.copy(roomType = roomType) }
    }

    fun onCheckInLabelChanged(label: String) {
        _uiState.update { it.copy(checkInLabel = label) }
    }

    fun onAccountSelected(account: Account) {
        _uiState.update { it.copy(selectedAccount = account) }
    }

    private fun computeTotalAmount(hotel: HotelEntity, roomType: String, nights: Int): Long {
        val unitPrice = when {
            roomType.contains("+30%") -> (hotel.pricePerNight * 1.3).toLong()
            roomType.contains("+15%") -> (hotel.pricePerNight * 1.15).toLong()
            else -> hotel.pricePerNight
        }
        return unitPrice * nights
    }

    fun initiateBookHotel() {
        val state = _uiState.value
        val hotel = state.selectedHotel ?: return
        val account = state.selectedAccount
        val session = sessionManager.currentSession

        if (account == null || session == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản thanh toán") }
            return
        }
        if (state.guestName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập họ tên khách lưu trú") }
            return
        }

        val totalAmount = computeTotalAmount(hotel, state.roomType, state.nights)
        if (account.balance < totalAmount) {
            _uiState.update { it.copy(errorMessage = "Số dư không đủ để thanh toán đặt phòng") }
            return
        }

        viewModelScope.launch {
            if (securityRepository?.observeSettings(session.userId)?.firstOrNull()?.isEmergencyLocked == true) {
                _uiState.update {
                    it.copy(errorMessage = "Tài khoản đang ở chế độ Khóa Khẩn Cấp (Panic Freeze). Vui lòng mở khóa tại Trung tâm Bảo mật VIP.")
                }
                return@launch
            }
            val isSingleHigh = totalAmount > DefaultTransactionAuthenticationPolicy.HIGH_VALUE_THRESHOLD
            val todayOutgoing = computeTodayOutgoingTotal(session.userId, state.accounts)
            val exceedsCumulative20M = (todayOutgoing + totalAmount) > DefaultTransactionAuthenticationPolicy.DAILY_CUMULATIVE_THRESHOLD

            if (isSingleHigh || exceedsCumulative20M) {
                val reason = if (isSingleHigh) {
                    "Giao dịch đặt phòng vượt 10.000.000 ₫. Vui lòng quét khuôn mặt và nhập mã Smart OTP."
                } else {
                    "Tổng chi tiêu trong ngày vượt 20.000.000 ₫. Vui lòng quét khuôn mặt và nhập mã Smart OTP."
                }
                val challenge = otpService?.generateOtp(session.userId)?.getOrNull()
                _uiState.update {
                    it.copy(
                        showFaceDialog = true,
                        simulatedOtpCode = challenge?.code ?: "123456",
                        pendingAmount = totalAmount,
                        faceErrorMessage = null,
                        otpErrorMessage = null,
                        faceReasonMessage = reason,
                    )
                }
                return@launch
            }

            if (otpService != null || securityRepository != null) {
                val challenge = otpService?.generateOtp(session.userId)?.getOrNull()
                _uiState.update {
                    it.copy(
                        showOtpDialog = true,
                        simulatedOtpCode = challenge?.code ?: "123456",
                        pendingAmount = totalAmount,
                        otpErrorMessage = null,
                    )
                }
            } else {
                bookHotel()
            }
        }
    }

    private suspend fun computeTodayOutgoingTotal(userId: Long, accounts: List<Account>): Long {
        val repo = transactionRepository ?: return 0L
        val ownedIds = accounts.map { it.id }.toSet()
        val cal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val list = repo.getTransactionsForUser(userId).firstOrNull().orEmpty()
        return list.filter { tx ->
            tx.timestamp >= cal.timeInMillis &&
                tx.status == TransactionStatus.SUCCESS &&
                (
                    tx.type == TransactionType.INTERBANK_TRANSFER ||
                        tx.type == TransactionType.BILL_PAYMENT ||
                        tx.type == TransactionType.WITHDRAWAL ||
                        (tx.type == TransactionType.INTERNAL_TRANSFER && tx.fromAccountId in ownedIds && tx.toAccountId !in ownedIds)
                    )
        }.sumOf { it.amount }
    }

    fun onVerifyOtp(code: String) {
        val session = sessionManager.currentSession ?: return
        val trimmed = code.trim()
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingOtp = true, otpErrorMessage = null) }
            val pinValid = securityRepository?.verifySmartOtpPin(session.userId, trimmed) == true
            val otpValid = otpService?.verifyOtp(session.userId, trimmed)?.getOrNull() == true
            val fallbackValid = otpService == null && securityRepository == null && trimmed.length == 6
            if (pinValid || otpValid || fallbackValid) {
                _uiState.update { it.copy(isVerifyingOtp = false, showOtpDialog = false) }
                bookHotel()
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
        val trimmed = code.trim()
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingFace = true, faceErrorMessage = null, otpErrorMessage = null) }
            val pinValid = securityRepository?.verifySmartOtpPin(session.userId, trimmed) == true
            val otpValid = otpService?.verifyOtp(session.userId, trimmed)?.getOrNull() == true
            val fallbackValid = otpService == null && securityRepository == null && trimmed.length == 6
            if (pinValid || otpValid || fallbackValid) {
                _uiState.update { it.copy(isVerifyingFace = false, showFaceDialog = false) }
                bookHotel()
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
        val otp = otpService ?: return
        viewModelScope.launch {
            otp.generateOtp(session.userId).getOrNull()?.let { challenge ->
                _uiState.update { it.copy(simulatedOtpCode = challenge.code, otpErrorMessage = null) }
            }
        }
    }

    fun dismissOtpDialog() {
        _uiState.update { it.copy(showOtpDialog = false, isVerifyingOtp = false, otpErrorMessage = null) }
    }

    fun dismissFaceDialog() {
        _uiState.update { it.copy(showFaceDialog = false, isVerifyingFace = false, faceErrorMessage = null, otpErrorMessage = null) }
    }

    fun bookHotel() {
        val state = _uiState.value
        val hotel = state.selectedHotel ?: return
        val account = state.selectedAccount
        val session = sessionManager.currentSession

        if (account == null || session == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản thanh toán") }
            return
        }

        val totalAmount = computeTotalAmount(hotel, state.roomType, state.nights)
        if (account.balance < totalAmount) {
            _uiState.update { it.copy(errorMessage = "Số dư không đủ để thanh toán đặt phòng") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = lifestyleRepository.bookHotel(
                userId = session.userId,
                fromAccountId = account.id,
                hotelId = hotel.id,
                guestName = state.guestName.trim(),
                roomType = state.roomType,
                checkIn = state.checkInLabel,
                checkOut = "${state.checkInLabel} + ${state.nights} đêm",
                nights = state.nights,
            )

            result.onSuccess { booking ->
                val receipt = TransactionReceipt(
                    transactionId = booking.id.takeIf { it > 0L } ?: (System.currentTimeMillis() % 1_000_000L),
                    amount = booking.totalAmount,
                    transactionType = "Đặt phòng khách sạn",
                    fromAccountNumber = account.accountNumber,
                    fromAccountName = session.fullName.ifBlank { UserState.DEFAULT_HOLDER_NAME },
                    toAccountNumber = booking.bookingCode,
                    toAccountName = hotel.name,
                    bankName = "Ur Travel • Luxury Resorts",
                    timestamp = System.currentTimeMillis(),
                    note = "${hotel.name} • ${booking.roomType} • ${booking.nights} đêm • Mã ${booking.bookingCode}",
                )
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        successBooking = booking,
                        completedReceipt = receipt,
                        selectedHotel = null,
                    )
                }
            }.onFailure { error ->
                val msg = when (error) {
                    is DomainError.InsufficientFunds -> "Số dư tài khoản không đủ"
                    else -> error.message ?: "Đặt phòng thất bại"
                }
                _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
            }
        }
    }

    fun saveTemplateFromReceipt() {
        _uiState.update { it.copy(infoMessage = "Đã lưu thông tin khách sạn & ưu đãi VIP vào danh sách yêu thích") }
    }

    fun clearInfoMessage() {
        _uiState.update { it.copy(infoMessage = null) }
    }

    fun dismissSuccess() {
        _uiState.update { it.copy(successBooking = null, completedReceipt = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
