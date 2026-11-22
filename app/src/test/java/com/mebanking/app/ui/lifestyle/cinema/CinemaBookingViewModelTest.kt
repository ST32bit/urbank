package com.mebanking.app.ui.lifestyle.cinema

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
class CinemaBookingViewModelTest {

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

    private val testMovie = MovieEntity(
        id = 1L,
        title = "Avengers Secret Wars",
        genre = "Action",
        durationMinutes = 150,
        rating = 9.0,
    )

    private val testCinema = CinemaEntity(
        id = 1L,
        name = "CGV Landmark 81",
        address = "Bình Thạnh",
        showtimes = "10:00, 14:00",
        pricePerSeat = 100_000L,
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
        private val movies: List<MovieEntity> = emptyList(),
        private val cinemas: List<CinemaEntity> = emptyList(),
    ) : LifestyleRepository {
        override fun getAllFlights(): Flow<List<FlightEntity>> = flowOf(emptyList())
        override fun searchFlights(origin: String, destination: String): Flow<List<FlightEntity>> = flowOf(emptyList())
        override suspend fun getFlightById(id: Long): FlightEntity? = null
        override suspend fun bookFlight(userId: Long, fromAccountId: Long, flightId: Long, passengerName: String, seatNumber: String): Result<FlightBookingEntity> = Result.failure(DomainError.InvalidData())
        override fun getFlightBookings(userId: Long): Flow<List<FlightBookingEntity>> = flowOf(emptyList())

        override fun getAllHotels(): Flow<List<HotelEntity>> = flowOf(emptyList())
        override fun searchHotelsByCity(city: String): Flow<List<HotelEntity>> = flowOf(emptyList())
        override suspend fun getHotelById(id: Long): HotelEntity? = null
        override suspend fun bookHotel(userId: Long, fromAccountId: Long, hotelId: Long, guestName: String, roomType: String, checkIn: String, checkOut: String, nights: Int): Result<HotelBookingEntity> = Result.failure(DomainError.InvalidData())
        override fun getHotelBookings(userId: Long): Flow<List<HotelBookingEntity>> = flowOf(emptyList())

        override fun getMovies(status: String?): Flow<List<MovieEntity>> = flowOf(movies)
        override fun getCinemas(): Flow<List<CinemaEntity>> = flowOf(cinemas)
        override suspend fun getBookedSeats(movieId: Long, cinemaId: Long, showtime: String): List<String> = listOf("B3", "B4")
        override suspend fun bookCinema(
            userId: Long,
            fromAccountId: Long,
            movieId: Long,
            cinemaId: Long,
            showtime: String,
            seats: List<String>,
        ): Result<CinemaBookingEntity> {
            return Result.success(
                CinemaBookingEntity(
                    id = 30L,
                    userId = userId,
                    movieId = movieId,
                    cinemaId = cinemaId,
                    movieTitle = "Avengers Secret Wars",
                    cinemaName = "CGV Landmark 81",
                    showtime = showtime,
                    seats = seats.joinToString(", "),
                    totalAmount = 100_000L * seats.size,
                    bookingCode = "CN-99999",
                ),
            )
        }
        override fun getCinemaBookings(userId: Long): Flow<List<CinemaBookingEntity>> = flowOf(emptyList())

        override fun getProducts(category: String?): Flow<List<ProductEntity>> = flowOf(emptyList())
        override suspend fun getProductById(id: Long): ProductEntity? = null
        override suspend fun checkoutOrder(userId: Long, fromAccountId: Long, items: List<Pair<ProductEntity, Int>>, shippingAddress: String, contactPhone: String): Result<OrderEntity> = Result.failure(DomainError.InvalidData())
        override fun getOrders(userId: Long): Flow<List<OrderEntity>> = flowOf(emptyList())
        override suspend fun getOrderItems(orderId: Long): List<OrderItemEntity> = emptyList()
    }

    @Test
    fun seatSelection_togglesSeatsAndIgnoresBookedSeats() = runTest {
        val repo = FakeLifestyleRepository(movies = listOf(testMovie), cinemas = listOf(testCinema))
        val accRepo = FakeAccountRepository(listOf(testAccount))
        val session = FakeSessionManager(testSession)

        val viewModel = CinemaBookingViewModel(repo, accRepo, session)
        advanceUntilIdle()

        viewModel.onMovieSelected(testMovie)
        advanceUntilIdle()

        // B3 is booked, toggle should do nothing
        viewModel.toggleSeat("B3")
        assertEquals(0, viewModel.uiState.value.selectedSeats.size)

        // A1 is free, toggle should add
        viewModel.toggleSeat("A1")
        assertEquals(1, viewModel.uiState.value.selectedSeats.size)
        assertTrue("A1" in viewModel.uiState.value.selectedSeats)

        // A1 toggle again removes
        viewModel.toggleSeat("A1")
        assertEquals(0, viewModel.uiState.value.selectedSeats.size)
    }

    @Test
    fun bookTickets_success_setsSuccessBooking() = runTest {
        val repo = FakeLifestyleRepository(movies = listOf(testMovie), cinemas = listOf(testCinema))
        val accRepo = FakeAccountRepository(listOf(testAccount))
        val session = FakeSessionManager(testSession)

        val viewModel = CinemaBookingViewModel(repo, accRepo, session)
        advanceUntilIdle()

        viewModel.onMovieSelected(testMovie)
        advanceUntilIdle()

        viewModel.toggleSeat("A1")
        viewModel.toggleSeat("A2")
        viewModel.bookTickets()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.successBooking)
        assertEquals("CN-99999", state.successBooking?.bookingCode)
        assertEquals(200_000L, state.successBooking?.totalAmount)
        assertEquals("A1, A2", state.successBooking?.seats)
    }
}
