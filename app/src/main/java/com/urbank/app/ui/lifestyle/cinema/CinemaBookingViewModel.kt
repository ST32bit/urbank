package com.urbank.app.ui.lifestyle.cinema

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.local.entity.lifestyle.CinemaBookingEntity
import com.urbank.app.data.local.entity.lifestyle.CinemaEntity
import com.urbank.app.data.local.entity.lifestyle.MovieEntity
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

data class CinemaBookingUiState(
    val movies: List<MovieEntity> = emptyList(),
    val cinemas: List<CinemaEntity> = emptyList(),
    val bookingHistory: List<CinemaBookingEntity> = emptyList(),
    val selectedMovie: MovieEntity? = null,
    val selectedCinema: CinemaEntity? = null,
    val selectedShowtime: String? = null,
    val bookedSeats: Set<String> = emptySet(),
    val selectedSeats: Set<String> = emptySet(),
    val accounts: List<Account> = emptyList(),
    val selectedAccount: Account? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successBooking: CinemaBookingEntity? = null,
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

class CinemaBookingViewModel(
    private val lifestyleRepository: LifestyleRepository,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
    private val otpService: OtpService? = null,
    private val securityRepository: SecurityRepository? = null,
    private val transactionRepository: TransactionRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CinemaBookingUiState())
    val uiState: StateFlow<CinemaBookingUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        val session = sessionManager.currentSession ?: return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                accountRepository.observeAccountsByUserId(session.userId).collect { accs ->
                    _uiState.update { state ->
                        state.copy(
                            accounts = accs,
                            selectedAccount = state.selectedAccount ?: accs.firstOrNull(),
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }

        viewModelScope.launch {
            lifestyleRepository.getMovies().collect { movies ->
                _uiState.update { it.copy(movies = movies, isLoading = false) }
            }
        }

        viewModelScope.launch {
            lifestyleRepository.getCinemas().collect { cinemas ->
                _uiState.update { state ->
                    state.copy(
                        cinemas = cinemas,
                        selectedCinema = state.selectedCinema ?: cinemas.firstOrNull(),
                    )
                }
            }
        }

        viewModelScope.launch {
            lifestyleRepository.getCinemaBookings(session.userId).collect { list ->
                _uiState.update { it.copy(bookingHistory = list) }
            }
        }
    }

    fun onMovieSelected(movie: MovieEntity?) {
        _uiState.update { state ->
            val firstShowtime = state.selectedCinema?.showtimes?.split(",")?.firstOrNull()?.trim()
            state.copy(
                selectedMovie = movie,
                selectedShowtime = firstShowtime,
                selectedSeats = emptySet(),
            )
        }
        refreshBookedSeats()
    }

    fun onCinemaSelected(cinema: CinemaEntity) {
        _uiState.update { state ->
            val firstShowtime = cinema.showtimes.split(",").firstOrNull()?.trim()
            state.copy(
                selectedCinema = cinema,
                selectedShowtime = firstShowtime,
                selectedSeats = emptySet(),
            )
        }
        refreshBookedSeats()
    }

    fun onShowtimeSelected(showtime: String) {
        _uiState.update { it.copy(selectedShowtime = showtime, selectedSeats = emptySet()) }
        refreshBookedSeats()
    }

    private fun refreshBookedSeats() {
        val movie = _uiState.value.selectedMovie ?: return
        val cinema = _uiState.value.selectedCinema ?: return
        val showtime = _uiState.value.selectedShowtime ?: return

        viewModelScope.launch {
            val booked = lifestyleRepository.getBookedSeats(movie.id, cinema.id, showtime).toSet()
            val defaultBooked = if (booked.isEmpty()) setOf("B3", "B4", "C5", "C6") else booked
            _uiState.update { it.copy(bookedSeats = defaultBooked) }
        }
    }

    fun toggleSeat(seatId: String) {
        val state = _uiState.value
        if (seatId in state.bookedSeats) return

        _uiState.update { s ->
            val current = s.selectedSeats.toMutableSet()
            if (seatId in current) {
                current.remove(seatId)
            } else {
                if (current.size < 6) {
                    current.add(seatId)
                }
            }
            val isolated = findSingleIsolatedSeats(current, s.bookedSeats)
            val seatWarning = if (isolated.isNotEmpty()) {
                "Không được để trống 1 ghế đơn lẻ (${isolated.joinToString(", ")}). Vui lòng chọn thêm hoặc đổi ghế."
            } else {
                null
            }
            s.copy(selectedSeats = current, errorMessage = seatWarning)
        }
    }

    private fun findSingleIsolatedSeats(
        selectedSeats: Set<String>,
        bookedSeats: Set<String>,
    ): List<String> {
        if (selectedSeats.isEmpty()) return emptyList()
        val rows = listOf("A", "B", "C", "D", "E")
        val cols = 1..8
        val isolated = mutableListOf<String>()
        for (row in rows) {
            val rowSelectedCols = selectedSeats.mapNotNull { id ->
                if (id.startsWith(row)) id.removePrefix(row).toIntOrNull() else null
            }
            if (rowSelectedCols.isEmpty()) continue
            for (c in cols) {
                val id = "$row$c"
                val occupiedNow = id in bookedSeats || id in selectedSeats
                if (occupiedNow) continue
                val leftBlockedNow = c == 1 || ("$row${c - 1}" in bookedSeats || "$row${c - 1}" in selectedSeats)
                val rightBlockedNow = c == 8 || ("$row${c + 1}" in bookedSeats || "$row${c + 1}" in selectedSeats)
                if (leftBlockedNow && rightBlockedNow) {
                    val leftBlockedBefore = c == 1 || ("$row${c - 1}" in bookedSeats)
                    val rightBlockedBefore = c == 8 || ("$row${c + 1}" in bookedSeats)
                    if (!(leftBlockedBefore && rightBlockedBefore)) {
                        isolated.add(id)
                    }
                }
            }
        }
        return isolated
    }

    fun onAccountSelected(account: Account) {
        _uiState.update { it.copy(selectedAccount = account) }
    }

    fun requestAuthAndBook() {
        val state = _uiState.value
        val cinema = state.selectedCinema ?: return
        val seats = state.selectedSeats.toList()
        val account = state.selectedAccount
        val session = sessionManager.currentSession

        if (seats.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn ít nhất 1 ghế") }
            return
        }
        val isolated = findSingleIsolatedSeats(state.selectedSeats, state.bookedSeats)
        if (isolated.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    errorMessage = "Quy tắc rạp: Không được để trống 1 ghế đơn lẻ (${isolated.joinToString(", ")}). Vui lòng chọn thêm hoặc đổi ghế.",
                )
            }
            return
        }
        if (account == null || session == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản thanh toán") }
            return
        }
        val totalAmount = cinema.pricePerSeat * seats.size
        if (account.balance < totalAmount) {
            _uiState.update { it.copy(errorMessage = "Số dư không đủ để thanh toán vé xem phim") }
            return
        }

        viewModelScope.launch {
            val challenge = CoreBankingAuthSupport.evaluateAuthChallenge(
                userId = session.userId,
                amount = totalAmount,
                accounts = state.accounts,
                otpService = otpService,
                securityRepository = securityRepository,
                transactionRepository = transactionRepository,
            )
            if (challenge.requiresAuth) {
                _uiState.update {
                    it.copy(
                        pendingAmount = totalAmount,
                        simulatedOtpCode = challenge.simulatedOtpCode,
                        showFaceDialog = challenge.requiresBiometricFirst,
                        showOtpDialog = !challenge.requiresBiometricFirst,
                        faceReasonMessage = challenge.reasonText,
                        otpErrorMessage = null,
                        faceErrorMessage = null,
                    )
                }
            } else {
                bookTickets()
            }
        }
    }

    fun onVerifyOtp(code: String) {
        val session = sessionManager.currentSession ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingOtp = true, otpErrorMessage = null) }
            if (CoreBankingAuthSupport.verifySmartOtpOrPin(session.userId, code, otpService, securityRepository)) {
                _uiState.update { it.copy(isVerifyingOtp = false, showOtpDialog = false) }
                bookTickets()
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
                bookTickets()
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

    fun bookTickets() {
        val state = _uiState.value
        val movie = state.selectedMovie ?: return
        val cinema = state.selectedCinema ?: return
        val showtime = state.selectedShowtime ?: return
        val seats = state.selectedSeats.toList()
        val account = state.selectedAccount
        val session = sessionManager.currentSession

        if (seats.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn ít nhất 1 ghế") }
            return
        }

        if (account == null || session == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản thanh toán") }
            return
        }

        val totalAmount = cinema.pricePerSeat * seats.size
        if (account.balance < totalAmount) {
            _uiState.update { it.copy(errorMessage = "Số dư không đủ để thanh toán vé xem phim") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = lifestyleRepository.bookCinema(
                userId = session.userId,
                fromAccountId = account.id,
                movieId = movie.id,
                cinemaId = cinema.id,
                showtime = showtime,
                seats = seats,
            )

            result.onSuccess { booking ->
                val receipt = TransactionReceipt(
                    transactionId = booking.id.takeIf { it > 0L } ?: (System.currentTimeMillis() % 1_000_000L),
                    amount = booking.totalAmount,
                    transactionType = "Đặt vé xem phim",
                    fromAccountNumber = account.accountNumber,
                    fromAccountName = session.fullName.ifBlank { UserState.DEFAULT_HOLDER_NAME },
                    toAccountNumber = booking.bookingCode,
                    toAccountName = "${movie.title} • ${cinema.name}",
                    bankName = "Ur Cinema • E-Ticket",
                    timestamp = System.currentTimeMillis(),
                    note = "${movie.title} • Suất ${booking.showtime} • Ghế ${booking.seats}",
                )
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        successBooking = booking,
                        completedReceipt = receipt,
                        selectedMovie = null,
                        selectedSeats = emptySet(),
                    )
                }
            }.onFailure { error ->
                val msg = when (error) {
                    is DomainError.DuplicateTransaction -> error.message ?: "Ghế đã có người đặt trước"
                    is DomainError.InsufficientFunds -> "Số dư tài khoản không đủ"
                    else -> error.message ?: "Đặt vé không thành công"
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
