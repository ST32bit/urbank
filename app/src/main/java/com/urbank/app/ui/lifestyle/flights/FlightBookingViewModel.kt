package com.urbank.app.ui.lifestyle.flights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.local.entity.lifestyle.FlightBookingEntity
import com.urbank.app.data.local.entity.lifestyle.FlightEntity
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.data.repository.SecurityRepository
import com.urbank.app.data.repository.TransactionRepository
import com.urbank.app.data.repository.lifestyle.LifestyleRepository
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.DomainError
import com.urbank.app.domain.model.UserState
import com.urbank.app.domain.service.OtpService
import com.urbank.app.domain.service.SessionManager
import com.urbank.app.ui.common.CoreBankingAuthSupport
import com.urbank.app.ui.common.TransactionReceipt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FlightBookingUiState(
    val flights: List<FlightEntity> = emptyList(),
    val bookingHistory: List<FlightBookingEntity> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val selectedAccount: Account? = null,
    val originCity: String = "TP. Hồ Chí Minh (SGN)",
    val destinationCity: String = "Hà Nội (HAN)",
    val passengerName: String = "",
    val passengerCount: Int = 1,
    val selectedFlight: FlightEntity? = null,
    val selectedSeat: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successBooking: FlightBookingEntity? = null,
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

class FlightBookingViewModel(
    private val lifestyleRepository: LifestyleRepository,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
    private val otpService: OtpService? = null,
    private val securityRepository: SecurityRepository? = null,
    private val transactionRepository: TransactionRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FlightBookingUiState())
    val uiState: StateFlow<FlightBookingUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        val session = sessionManager.currentSession ?: return
        _uiState.update { it.copy(isLoading = true, errorMessage = null, passengerName = session.fullName) }

        viewModelScope.launch {
            try {
                val accs = accountRepository.getAccountsByUserIdSync(session.userId)
                accountRepository.observeAccountsByUserId(session.userId).collect { updatedAccs ->
                    _uiState.update { state ->
                        state.copy(
                            accounts = updatedAccs,
                            selectedAccount = state.selectedAccount ?: updatedAccs.firstOrNull(),
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message ?: "Không tải được tài khoản") }
            }
        }

        viewModelScope.launch {
            lifestyleRepository.getAllFlights().collect { allFlights ->
                _uiState.update { state ->
                    val filtered = allFlights.filter {
                        it.departureCity == state.originCity && it.arrivalCity == state.destinationCity
                    }
                    state.copy(
                        flights = if (filtered.isNotEmpty()) filtered else allFlights,
                        isLoading = false,
                    )
                }
            }
        }

        viewModelScope.launch {
            lifestyleRepository.getFlightBookings(session.userId).collect { list ->
                _uiState.update { it.copy(bookingHistory = list) }
            }
        }
    }

    fun onOriginChanged(origin: String) {
        _uiState.update { it.copy(originCity = origin) }
        loadData()
    }

    fun onDestinationChanged(destination: String) {
        _uiState.update { it.copy(destinationCity = destination) }
        loadData()
    }

    fun onFlightSelected(flight: FlightEntity?) {
        _uiState.update { it.copy(selectedFlight = flight, selectedSeat = null) }
    }

    fun onSeatSelected(seat: String) {
        _uiState.update { it.copy(selectedSeat = seat) }
    }

    fun onPassengerNameChanged(name: String) {
        _uiState.update { it.copy(passengerName = name) }
    }

    fun onPassengerCountChanged(count: Int) {
        _uiState.update { it.copy(passengerCount = count.coerceIn(1, 5)) }
    }

    fun onAccountSelected(account: Account) {
        _uiState.update { it.copy(selectedAccount = account) }
    }

    fun requestAuthAndBook() {
        val state = _uiState.value
        val flight = state.selectedFlight ?: return
        val account = state.selectedAccount
        val session = sessionManager.currentSession

        if (account == null || session == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản thanh toán") }
            return
        }
        if (state.passengerName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập tên hành khách") }
            return
        }
        val totalCost = flight.price * state.passengerCount
        if (account.balance < totalCost) {
            _uiState.update { it.copy(errorMessage = "Số dư tài khoản không đủ để thanh toán ${state.passengerCount} vé máy bay") }
            return
        }

        viewModelScope.launch {
            val challenge = CoreBankingAuthSupport.evaluateAuthChallenge(
                userId = session.userId,
                amount = totalCost,
                accounts = state.accounts,
                otpService = otpService,
                securityRepository = securityRepository,
                transactionRepository = transactionRepository,
            )
            if (challenge.requiresAuth) {
                _uiState.update {
                    it.copy(
                        pendingAmount = totalCost,
                        simulatedOtpCode = challenge.simulatedOtpCode,
                        showFaceDialog = challenge.requiresBiometricFirst,
                        showOtpDialog = !challenge.requiresBiometricFirst,
                        faceReasonMessage = challenge.reasonText,
                        otpErrorMessage = null,
                        faceErrorMessage = null,
                    )
                }
            } else {
                bookFlight()
            }
        }
    }

    fun onVerifyOtp(code: String) {
        val session = sessionManager.currentSession ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingOtp = true, otpErrorMessage = null) }
            if (CoreBankingAuthSupport.verifySmartOtpOrPin(session.userId, code, otpService, securityRepository)) {
                _uiState.update { it.copy(isVerifyingOtp = false, showOtpDialog = false) }
                bookFlight()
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
                bookFlight()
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

    fun bookFlight() {
        val state = _uiState.value
        val flight = state.selectedFlight ?: return
        val seat = state.selectedSeat ?: "12A"
        val account = state.selectedAccount
        val session = sessionManager.currentSession

        if (account == null || session == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản thanh toán") }
            return
        }

        if (state.passengerName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập tên hành khách") }
            return
        }

        val totalCost = flight.price * state.passengerCount
        if (account.balance < totalCost) {
            _uiState.update { it.copy(errorMessage = "Số dư tài khoản không đủ để thanh toán vé máy bay") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val seatsToBook = if (state.passengerCount == 1) {
                listOf(seat)
            } else {
                val baseRow = seat.dropLast(1).toIntOrNull() ?: 12
                val baseCol = seat.lastOrNull() ?: 'A'
                (0 until state.passengerCount).map { offset ->
                    val colChar = ('A'.code + ((baseCol.code - 'A'.code + offset) % 6)).toChar()
                    val rowNum = baseRow + ((baseCol.code - 'A'.code + offset) / 6)
                    "$rowNum$colChar"
                }
            }
            var lastBooking: FlightBookingEntity? = null
            var bookingError: Throwable? = null
            for ((idx, seatCode) in seatsToBook.withIndex()) {
                val res = lifestyleRepository.bookFlight(
                    userId = session.userId,
                    fromAccountId = account.id,
                    flightId = flight.id,
                    passengerName = if (idx == 0) state.passengerName.trim() else "${state.passengerName.trim()} (#${idx + 1})",
                    seatNumber = seatCode,
                )
                res.onSuccess { lastBooking = it }.onFailure { err ->
                    bookingError = err
                }
                if (bookingError != null) break
            }
            if (bookingError == null && lastBooking != null) {
                val booking = lastBooking!!
                val receipt = TransactionReceipt(
                    transactionId = booking.id.takeIf { it > 0L } ?: (System.currentTimeMillis() % 1_000_000L),
                    amount = totalCost,
                    transactionType = "Đặt vé máy bay",
                    fromAccountNumber = account.accountNumber,
                    fromAccountName = session.fullName.ifBlank { UserState.DEFAULT_HOLDER_NAME },
                    toAccountNumber = booking.bookingCode,
                    toAccountName = "${flight.airline} (${flight.departureCity} → ${flight.arrivalCity})",
                    bankName = "Ur Travel • Aviation",
                    timestamp = System.currentTimeMillis(),
                    note = "PNR ${booking.bookingCode} • Ghế ${seatsToBook.joinToString(", ")} • ${state.passengerCount} hành khách",
                )
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        successBooking = booking.copy(totalAmount = totalCost, seatNumber = seatsToBook.joinToString(", ")),
                        completedReceipt = receipt,
                        selectedFlight = null,
                        selectedSeat = null,
                        passengerCount = 1,
                    )
                }
            } else {
                val error = bookingError
                val msg = when (error) {
                    is DomainError.InsufficientFunds -> "Số dư tài khoản không đủ"
                    else -> error?.message ?: "Đặt vé không thành công"
                }
                _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
            }
        }
    }

    fun dismissSuccess() {
        _uiState.update { it.copy(successBooking = null, completedReceipt = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
