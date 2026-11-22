package com.mebanking.app.ui.lifestyle.cinema

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.local.entity.lifestyle.CinemaBookingEntity
import com.mebanking.app.data.local.entity.lifestyle.CinemaEntity
import com.mebanking.app.data.local.entity.lifestyle.MovieEntity
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.lifestyle.LifestyleRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.service.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CinemaBookingUiState(
    val movies: List<MovieEntity> = emptyList(),
    val cinemas: List<CinemaEntity> = emptyList(),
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
)

class CinemaBookingViewModel(
    private val lifestyleRepository: LifestyleRepository,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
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
            // Sample fixed booked seats for realism if empty
            val defaultBooked = if (booked.isEmpty()) setOf("B3", "B4", "C5", "C6") else booked
            _uiState.update { it.copy(bookedSeats = defaultBooked) }
        }
    }

    fun toggleSeat(seatId: String) {
        val state = _uiState.value
        if (seatId in state.bookedSeats) return // Cannot select already booked seat

        _uiState.update { s ->
            val current = s.selectedSeats.toMutableSet()
            if (seatId in current) {
                current.remove(seatId)
            } else {
                if (current.size < 6) { // Max 6 seats per transaction
                    current.add(seatId)
                }
            }
            s.copy(selectedSeats = current)
        }
    }

    fun onAccountSelected(account: Account) {
        _uiState.update { it.copy(selectedAccount = account) }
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
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        successBooking = booking,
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
        _uiState.update { it.copy(successBooking = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
