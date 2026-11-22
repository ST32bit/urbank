package com.mebanking.app.ui.lifestyle.hotels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.local.entity.lifestyle.HotelBookingEntity
import com.mebanking.app.data.local.entity.lifestyle.HotelEntity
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

data class HotelBookingUiState(
    val hotels: List<HotelEntity> = emptyList(),
    val selectedCity: String = "Tất cả",
    val selectedHotel: HotelEntity? = null,
    val guestName: String = "",
    val nights: Int = 1,
    val roomType: String = "Deluxe King",
    val accounts: List<Account> = emptyList(),
    val selectedAccount: Account? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successBooking: HotelBookingEntity? = null,
)

class HotelBookingViewModel(
    private val lifestyleRepository: LifestyleRepository,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HotelBookingUiState())
    val uiState: StateFlow<HotelBookingUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        val session = sessionManager.currentSession ?: return
        _uiState.update { it.copy(isLoading = true, errorMessage = null, guestName = session.fullName) }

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

    fun onAccountSelected(account: Account) {
        _uiState.update { it.copy(selectedAccount = account) }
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

        val totalAmount = hotel.pricePerNight * state.nights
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
                checkIn = "Hôm nay",
                checkOut = "Sau ${state.nights} đêm",
                nights = state.nights,
            )

            result.onSuccess { booking ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        successBooking = booking,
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

    fun dismissSuccess() {
        _uiState.update { it.copy(successBooking = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
