package com.mebanking.app.ui.lifestyle.hotels

import com.mebanking.app.data.local.entity.lifestyle.CinemaBookingEntity
import com.mebanking.app.data.local.entity.lifestyle.CinemaEntity
import com.mebanking.app.data.local.entity.lifestyle.FlightBookingEntity
import com.mebanking.app.data.local.entity.lifestyle.FlightEntity
import com.mebanking.app.data.local.entity.lifestyle.HotelBookingEntity
import com.mebanking.app.data.local.entity.lifestyle.HotelEntity
import com.mebanking.app.data.local.entity.lifestyle.MovieEntity
import com.mebanking.app.data.local.entity.lifestyle.OrderEntity
import com.mebanking.app.data.local.entity.lifestyle.OrderItemEntity
import com.mebanking.app.data.local.entity.lifestyle.ProductEntity
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.DefaultNotificationRepository
import com.mebanking.app.data.repository.DefaultSecurityRepository
import com.mebanking.app.data.repository.lifestyle.LifestyleRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.SessionState
import com.mebanking.app.domain.model.User
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.service.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HotelBookingViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val testSession = UserSession(
        userId = 1L,
        username = "customer1",
        role = Role.CUSTOMER,
        fullName = "Nguyễn Văn Khách",
    )

    private val testAccount = Account(
        id = 1L,
        userId = 1L,
        accountNumber = "10000001",
        accountType = AccountType.CHECKING,
        balance = 10_000_000L,
        currency = "VND",
        interestRate = 0.0,
        status = "ACTIVE",
    )

    private val testHotel = HotelEntity(
        id = 1L,
        name = "Saigon Grand Hotel",
        city = "TP. Hồ Chí Minh",
        address = "123 Đồng Khởi",
        pricePerNight = 1_500_000L,
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeSessionManager(private val session: UserSession?) : SessionManager {
        private val state = MutableStateFlow<SessionState>(
            session?.let { SessionState.Authenticated(it) } ?: SessionState.Unauthenticated,
        )
        override val sessionState: StateFlow<SessionState> = state.asStateFlow()
        override val currentSession: UserSession? get() = session
        override suspend fun login(username: String, password: CharSequence): Result<UserSession> = Result.failure(DomainError.Unauthorized())
        override fun startSession(session: UserSession) = Unit
        override fun expireSession() = Unit
        override fun logout() = Unit
        override fun reset() = Unit
    }

    private class FakeAccountRepository(private val accountList: List<Account>) : AccountRepository {
        override fun observeAccountsByUserId(userId: Long): Flow<List<Account>> = flowOf(accountList.filter { it.userId == userId })
        override fun observeAllAccounts(): Flow<List<Account>> = flowOf(accountList)
        override suspend fun getAccountById(id: Long): Account? = accountList.firstOrNull { it.id == id }
        override suspend fun getAccountByNumber(accountNumber: String): Account? = accountList.firstOrNull { it.accountNumber == accountNumber }
        override suspend fun getAccountsByUserIdSync(userId: Long): List<Account> = accountList.filter { it.userId == userId }
        override suspend fun getAllAccountsSync(): List<Account> = accountList
        override suspend fun createAccount(account: Account): Long = 1L
        override suspend fun updateAccount(account: Account): Int = 1
        override suspend fun count(): Int = accountList.size
        override suspend fun getAccounts(): List<com.mebanking.app.data.model.Account> = emptyList()
        override suspend fun getAccount(id: String): com.mebanking.app.data.model.Account =
            com.mebanking.app.data.model.Account("1", "test", "ACC", 0L, "VND")
    }

    private class FakeLifestyleRepository(
        private val hotels: List<HotelEntity> = emptyList(),
        var bookHotelResult: Result<HotelBookingEntity>? = null,
    ) : LifestyleRepository {
        override fun getAllFlights(): Flow<List<FlightEntity>> = flowOf(emptyList())
        override fun searchFlights(origin: String, destination: String): Flow<List<FlightEntity>> = flowOf(emptyList())
        override suspend fun getFlightById(id: Long): FlightEntity? = null
        override suspend fun bookFlight(userId: Long, fromAccountId: Long, flightId: Long, passengerName: String, seatNumber: String): Result<FlightBookingEntity> = Result.failure(DomainError.InvalidData())
        override fun getFlightBookings(userId: Long): Flow<List<FlightBookingEntity>> = flowOf(emptyList())

        override fun getAllHotels(): Flow<List<HotelEntity>> = flowOf(hotels)
        override fun searchHotelsByCity(city: String): Flow<List<HotelEntity>> =
            flowOf(hotels.filter { it.city.contains(city) })
        override suspend fun getHotelById(id: Long): HotelEntity? = hotels.firstOrNull { it.id == id }
        override suspend fun bookHotel(
            userId: Long,
            fromAccountId: Long,
            hotelId: Long,
            guestName: String,
            roomType: String,
            checkIn: String,
            checkOut: String,
            nights: Int,
        ): Result<HotelBookingEntity> {
            return bookHotelResult ?: Result.success(
                HotelBookingEntity(
                    id = 20L,
                    userId = userId,
                    hotelId = hotelId,
                    guestName = guestName,
                    roomType = roomType,
                    checkInDate = checkIn,
                    checkOutDate = checkOut,
                    nights = nights,
                    totalAmount = 1_500_000L * nights,
                    bookingCode = "HT-99999",
                ),
            )
        }
        override fun getHotelBookings(userId: Long): Flow<List<HotelBookingEntity>> = flowOf(emptyList())

        override fun getMovies(status: String?): Flow<List<MovieEntity>> = flowOf(emptyList())
        override fun getCinemas(): Flow<List<CinemaEntity>> = flowOf(emptyList())
        override suspend fun getBookedSeats(movieId: Long, cinemaId: Long, showtime: String): List<String> = emptyList()
        override suspend fun bookCinema(userId: Long, fromAccountId: Long, movieId: Long, cinemaId: Long, showtime: String, seats: List<String>): Result<CinemaBookingEntity> = Result.failure(DomainError.InvalidData())
        override fun getCinemaBookings(userId: Long): Flow<List<CinemaBookingEntity>> = flowOf(emptyList())

        override fun getProducts(category: String?): Flow<List<ProductEntity>> = flowOf(emptyList())
        override suspend fun getProductById(id: Long): ProductEntity? = null
        override suspend fun checkoutOrder(userId: Long, fromAccountId: Long, items: List<Pair<ProductEntity, Int>>, shippingAddress: String, contactPhone: String): Result<OrderEntity> = Result.failure(DomainError.InvalidData())
        override fun getOrders(userId: Long): Flow<List<OrderEntity>> = flowOf(emptyList())
        override suspend fun getOrderItems(orderId: Long): List<OrderItemEntity> = emptyList()
    }

    @Test
    fun bookHotel_multiNights_updatesSuccessBooking() = runTest {
        val repo = FakeLifestyleRepository(hotels = listOf(testHotel))
        val accRepo = FakeAccountRepository(listOf(testAccount))
        val session = FakeSessionManager(testSession)

        val viewModel = HotelBookingViewModel(repo, accRepo, session)
        advanceUntilIdle()

        viewModel.onHotelSelected(testHotel)
        viewModel.onNightsChanged(3)
        viewModel.bookHotel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.successBooking)
        assertEquals("HT-99999", state.successBooking?.bookingCode)
        assertEquals(3, state.successBooking?.nights)
        assertEquals(4_500_000L, state.successBooking?.totalAmount)
    }

    @Test
    fun initiateBookHotel_lowValueRequiresSmartOtp_presidentialSuiteHighValueRequiresQd2345() = runTest {
        val vipHotel = testHotel.copy(id = 2L, pricePerNight = 3_000_000L)
        val repo = FakeLifestyleRepository(hotels = listOf(testHotel, vipHotel))
        val richAccount = testAccount.copy(balance = 40_000_000L)
        val accRepo = FakeAccountRepository(listOf(richAccount))
        val session = FakeSessionManager(testSession)
        val secRepo = DefaultSecurityRepository(DefaultNotificationRepository())

        val viewModel = HotelBookingViewModel(
            lifestyleRepository = repo,
            accountRepository = accRepo,
            sessionManager = session,
            securityRepository = secRepo,
        )
        advanceUntilIdle()

        // Low value: 1.5M * 2 = 3M -> Smart OTP PIN
        viewModel.onHotelSelected(testHotel)
        viewModel.onNightsChanged(2)
        viewModel.initiateBookHotel()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.showOtpDialog)
        assertEquals(3_000_000L, viewModel.uiState.value.pendingAmount)

        viewModel.onVerifyOtp("999999")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.showOtpDialog)

        viewModel.onVerifyOtp("123456")
        advanceUntilIdle()
        assertTrue(!viewModel.uiState.value.showOtpDialog)
        assertNotNull(viewModel.uiState.value.completedReceipt)
        viewModel.dismissSuccess()

        // High value Presidential Suite (+30%): 3M * 1.3 * 3 = 11.7M -> QĐ 2345 Face + Smart OTP
        viewModel.onHotelSelected(vipHotel)
        viewModel.onNightsChanged(3)
        viewModel.onRoomTypeChanged("Presidential Suite (+30%)")
        viewModel.initiateBookHotel()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.showFaceDialog)
        assertEquals(11_700_000L, viewModel.uiState.value.pendingAmount)

        viewModel.onVerifyFaceWithPin("123456")
        advanceUntilIdle()
        assertTrue(!viewModel.uiState.value.showFaceDialog)
        assertNotNull(viewModel.uiState.value.completedReceipt)
        assertNotNull(viewModel.uiState.value.successBooking)
    }
}
