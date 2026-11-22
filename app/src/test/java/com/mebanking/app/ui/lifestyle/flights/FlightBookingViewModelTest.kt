package com.mebanking.app.ui.lifestyle.flights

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
class FlightBookingViewModelTest {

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

    private val testFlight = FlightEntity(
        id = 1L,
        flightNumber = "VN128",
        airline = "Vietnam Airlines",
        departureCity = "TP. Hồ Chí Minh (SGN)",
        arrivalCity = "Hà Nội (HAN)",
        departureTime = "07:30",
        arrivalTime = "09:40",
        price = 2_000_000L,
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
        private val flights: List<FlightEntity> = emptyList(),
        var bookFlightResult: Result<FlightBookingEntity>? = null,
    ) : LifestyleRepository {
        override fun getAllFlights(): Flow<List<FlightEntity>> = flowOf(flights)
        override fun searchFlights(origin: String, destination: String): Flow<List<FlightEntity>> =
            flowOf(flights.filter { it.departureCity == origin && it.arrivalCity == destination })
        override suspend fun getFlightById(id: Long): FlightEntity? = flights.firstOrNull { it.id == id }
        override suspend fun bookFlight(
            userId: Long,
            fromAccountId: Long,
            flightId: Long,
            passengerName: String,
            seatNumber: String,
        ): Result<FlightBookingEntity> {
            return bookFlightResult ?: Result.success(
                FlightBookingEntity(
                    id = 10L,
                    userId = userId,
                    flightId = flightId,
                    passengerName = passengerName,
                    seatNumber = seatNumber,
                    totalAmount = 2_000_000L,
                    bookingCode = "FL-99999",
                ),
            )
        }
        override fun getFlightBookings(userId: Long): Flow<List<FlightBookingEntity>> = flowOf(emptyList())

        override fun getAllHotels(): Flow<List<HotelEntity>> = flowOf(emptyList())
        override fun searchHotelsByCity(city: String): Flow<List<HotelEntity>> = flowOf(emptyList())
        override suspend fun getHotelById(id: Long): HotelEntity? = null
        override suspend fun bookHotel(userId: Long, fromAccountId: Long, hotelId: Long, guestName: String, roomType: String, checkIn: String, checkOut: String, nights: Int): Result<HotelBookingEntity> = Result.failure(DomainError.InvalidData())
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
    fun loadData_populatesFlightsAndAccounts() = runTest {
        val repo = FakeLifestyleRepository(flights = listOf(testFlight))
        val accRepo = FakeAccountRepository(listOf(testAccount))
        val session = FakeSessionManager(testSession)

        val viewModel = FlightBookingViewModel(repo, accRepo, session)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.flights.size)
        assertEquals("VN128", state.flights[0].flightNumber)
        assertEquals(1, state.accounts.size)
        assertEquals(testAccount, state.selectedAccount)
    }

    @Test
    fun bookFlight_success_setsSuccessBooking() = runTest {
        val repo = FakeLifestyleRepository(flights = listOf(testFlight))
        val accRepo = FakeAccountRepository(listOf(testAccount))
        val session = FakeSessionManager(testSession)

        val viewModel = FlightBookingViewModel(repo, accRepo, session)
        advanceUntilIdle()

        viewModel.onFlightSelected(testFlight)
        viewModel.onSeatSelected("14B")
        viewModel.bookFlight()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.successBooking)
        assertEquals("FL-99999", state.successBooking?.bookingCode)
        assertEquals("14B", state.successBooking?.seatNumber)
        assertNull(state.errorMessage)
    }

    @Test
    fun bookFlight_whenBalanceInsufficient_showsErrorMessage() = runTest {
        val brokeAccount = testAccount.copy(balance = 500_000L)
        val repo = FakeLifestyleRepository(flights = listOf(testFlight))
        val accRepo = FakeAccountRepository(listOf(brokeAccount))
        val session = FakeSessionManager(testSession)

        val viewModel = FlightBookingViewModel(repo, accRepo, session)
        advanceUntilIdle()

        viewModel.onFlightSelected(testFlight)
        viewModel.bookFlight()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.successBooking)
        assertTrue(state.errorMessage?.contains("Số dư") == true)
    }
}
