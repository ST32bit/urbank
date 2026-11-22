package com.mebanking.app.ui.lifestyle.flights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.local.entity.lifestyle.FlightBookingEntity
import com.mebanking.app.data.local.entity.lifestyle.FlightEntity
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

data class FlightBookingUiState(
    val flights: List<FlightEntity> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val selectedAccount: Account? = null,
    val originCity: String = "TP. Hồ Chí Minh (SGN)",
    val destinationCity: String = "Hà Nội (HAN)",
    val passengerName: String = "",
    val selectedFlight: FlightEntity? = null,
    val selectedSeat: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successBooking: FlightBookingEntity? = null,
)

class FlightBookingViewModel(
    private val lifestyleRepository: LifestyleRepository,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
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

    fun onAccountSelected(account: Account) {
        _uiState.update { it.copy(selectedAccount = account) }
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

        if (account.balance < flight.price) {
            _uiState.update { it.copy(errorMessage = "Số dư tài khoản không đủ để thanh toán vé máy bay") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = lifestyleRepository.bookFlight(
                userId = session.userId,
                fromAccountId = account.id,
                flightId = flight.id,
                passengerName = state.passengerName.trim(),
                seatNumber = seat,
            )
            result.onSuccess { booking ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        successBooking = booking,
                        selectedFlight = null,
                        selectedSeat = null,
                    )
                }
            }.onFailure { error ->
                val msg = when (error) {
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
