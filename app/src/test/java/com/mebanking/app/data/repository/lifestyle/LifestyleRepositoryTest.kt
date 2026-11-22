package com.mebanking.app.data.repository.lifestyle

import androidx.test.core.app.ApplicationProvider
import com.mebanking.app.data.local.AppDatabase
import com.mebanking.app.data.local.entity.AccountEntity
import com.mebanking.app.data.local.entity.UserEntity
import com.mebanking.app.data.local.entity.lifestyle.CinemaEntity
import com.mebanking.app.data.local.entity.lifestyle.FlightEntity
import com.mebanking.app.data.local.entity.lifestyle.HotelEntity
import com.mebanking.app.data.local.entity.lifestyle.MovieEntity
import com.mebanking.app.data.local.entity.lifestyle.ProductEntity
import com.mebanking.app.data.local.security.PasswordHasher
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.model.Role
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LifestyleRepositoryTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: DefaultLifestyleRepository
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = runTest {
        db = AppDatabase.buildInMemoryDatabase(ApplicationProvider.getApplicationContext())
        repository = DefaultLifestyleRepository(
            flightDao = db.flightDao(),
            hotelDao = db.hotelDao(),
            cinemaDao = db.cinemaDao(),
            shopDao = db.shopDao(),
            accountDao = db.accountDao(),
            transactionDao = db.transactionDao(),
            ioDispatcher = testDispatcher,
        )

        // Seed basic user & account
        db.userDao().insert(
            UserEntity(
                id = 1L,
                username = "testcustomer",
                passwordHash = PasswordHasher.hashPassword("Password@123"),
                fullName = "Nguyễn Văn Test",
                email = "test@example.com",
                phone = "0901234567",
                role = Role.CUSTOMER,
                kycVerified = true,
                createdAt = 1000L,
            ),
        )

        db.accountDao().insert(
            AccountEntity(
                id = 1L,
                userId = 1L,
                accountNumber = "10000001",
                accountType = AccountType.CHECKING,
                balance = 20_000_000L,
                currency = "VND",
                interestRate = 0.0,
                status = "ACTIVE",
                createdAt = 1000L,
            ),
        )

        // Seed lifestyle catalog
        db.flightDao().insertFlight(
            FlightEntity(
                id = 1L,
                flightNumber = "VN128",
                airline = "Vietnam Airlines",
                departureCity = "TP. Hồ Chí Minh",
                arrivalCity = "Hà Nội",
                departureTime = "07:30",
                arrivalTime = "09:40",
                price = 2_000_000L,
            ),
        )

        db.hotelDao().insertHotel(
            HotelEntity(
                id = 1L,
                name = "Saigon Grand Hotel",
                city = "TP. Hồ Chí Minh",
                address = "123 Đồng Khởi",
                pricePerNight = 1_500_000L,
            ),
        )

        db.cinemaDao().insertMovies(
            listOf(
                MovieEntity(
                    id = 1L,
                    title = "Avengers Secret Wars",
                    genre = "Action",
                    durationMinutes = 150,
                    rating = 9.0,
                ),
            ),
        )

        db.cinemaDao().insertCinemas(
            listOf(
                CinemaEntity(
                    id = 1L,
                    name = "CGV Landmark 81",
                    address = "Bình Thạnh",
                    showtimes = "10:00, 14:00",
                    pricePerSeat = 100_000L,
                ),
            ),
        )

        db.shopDao().insertProducts(
            listOf(
                ProductEntity(
                    id = 1L,
                    name = "AirPods Pro 2",
                    category = "Audio",
                    price = 5_000_000L,
                ),
            ),
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun bookFlight_success_debitsAccountAndSavesBooking() = runTest(testDispatcher) {
        val result = repository.bookFlight(
            userId = 1L,
            fromAccountId = 1L,
            flightId = 1L,
            passengerName = "Nguyễn Văn Test",
            seatNumber = "12A",
        )

        assertTrue(result.isSuccess)
        val booking = result.getOrThrow()
        assertEquals("VN128", db.flightDao().getFlightById(1L)?.flightNumber)
        assertEquals("12A", booking.seatNumber)
        assertEquals(2_000_000L, booking.totalAmount)

        // Check account balance deducted: 20M - 2M = 18M
        val account = db.accountDao().getById(1L)
        assertNotNull(account)
        assertEquals(18_000_000L, account!!.balance)

        // Verify transaction logged
        val txs = db.transactionDao().getTransactionsForAccount(1L).first()
        assertTrue(txs.any { it.note?.contains("VN128") == true && it.amount == 2_000_000L })
    }

    @Test
    fun bookHotel_multiNights_calculatesTotalPriceAndDebits() = runTest(testDispatcher) {
        // 3 nights * 1.5M = 4.5M
        val result = repository.bookHotel(
            userId = 1L,
            fromAccountId = 1L,
            hotelId = 1L,
            guestName = "Nguyễn Văn Test",
            roomType = "Deluxe King",
            checkIn = "2026-12-01",
            checkOut = "2026-12-04",
            nights = 3,
        )

        assertTrue(result.isSuccess)
        val booking = result.getOrThrow()
        assertEquals(4_500_000L, booking.totalAmount)
        assertEquals(3, booking.nights)

        val account = db.accountDao().getById(1L)
        assertEquals(15_500_000L, account!!.balance)
    }

    @Test
    fun bookCinema_withSeatCollision_rejectsSecondBooking() = runTest(testDispatcher) {
        // First booking: seats A1, A2 (2 * 100k = 200k)
        val result1 = repository.bookCinema(
            userId = 1L,
            fromAccountId = 1L,
            movieId = 1L,
            cinemaId = 1L,
            showtime = "10:00",
            seats = listOf("A1", "A2"),
        )
        assertTrue(result1.isSuccess)

        // Second booking trying to book A2 should fail with conflict
        val result2 = repository.bookCinema(
            userId = 1L,
            fromAccountId = 1L,
            movieId = 1L,
            cinemaId = 1L,
            showtime = "10:00",
            seats = listOf("A2", "A3"),
        )
        assertTrue(result2.isFailure)
        assertTrue(result2.exceptionOrNull() is DomainError.DuplicateTransaction)
    }

    @Test
    fun checkoutOrder_multiItems_persistsOrderAndOrderItems() = runTest(testDispatcher) {
        val product = db.shopDao().getProductById(1L)!!
        val items = listOf(Pair(product, 2)) // 2 * 5M = 10M

        val result = repository.checkoutOrder(
            userId = 1L,
            fromAccountId = 1L,
            items = items,
            shippingAddress = "19 Nguyễn Hữu Thọ, Q7",
            contactPhone = "0901234567",
        )

        assertTrue(result.isSuccess)
        val order = result.getOrThrow()
        assertEquals(10_000_000L, order.totalAmount)
        assertEquals(2, order.itemCount)

        val account = db.accountDao().getById(1L)
        assertEquals(10_000_000L, account!!.balance)

        val orderItems = repository.getOrderItems(order.id)
        assertEquals(1, orderItems.size)
        assertEquals(2, orderItems[0].quantity)
        assertEquals(10_000_000L, orderItems[0].totalPrice)
    }

    @Test
    fun bookFlight_insufficientFunds_failsWithoutDebiting() = runTest(testDispatcher) {
        // Set account balance to 500k (less than 2M)
        val acc = db.accountDao().getById(1L)!!
        db.accountDao().update(acc.copy(balance = 500_000L))

        val result = repository.bookFlight(
            userId = 1L,
            fromAccountId = 1L,
            flightId = 1L,
            passengerName = "Test",
            seatNumber = "1A",
        )

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is DomainError.InsufficientFunds)

        // Balance remains unchanged
        assertEquals(500_000L, db.accountDao().getById(1L)?.balance)
    }
}
