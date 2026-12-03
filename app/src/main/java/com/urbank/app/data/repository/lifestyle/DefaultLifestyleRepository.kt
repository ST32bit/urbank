package com.urbank.app.data.repository.lifestyle

import com.urbank.app.data.local.dao.AccountDao
import com.urbank.app.data.local.dao.TransactionDao
import com.urbank.app.data.local.dao.lifestyle.CinemaDao
import com.urbank.app.data.local.dao.lifestyle.FlightDao
import com.urbank.app.data.local.dao.lifestyle.HotelDao
import com.urbank.app.data.local.dao.lifestyle.ShopDao
import com.urbank.app.data.local.entity.TransactionEntity
import com.urbank.app.data.local.entity.lifestyle.CinemaBookingEntity
import com.urbank.app.data.local.entity.lifestyle.CinemaEntity
import com.urbank.app.data.local.entity.lifestyle.FlightBookingEntity
import com.urbank.app.data.local.entity.lifestyle.FlightEntity
import com.urbank.app.data.local.entity.lifestyle.HotelBookingEntity
import com.urbank.app.data.local.entity.lifestyle.HotelEntity
import com.urbank.app.data.local.entity.lifestyle.MovieEntity
import com.urbank.app.data.local.entity.lifestyle.OrderEntity
import com.urbank.app.data.local.entity.lifestyle.OrderItemEntity
import com.urbank.app.data.local.entity.lifestyle.ProductEntity
import com.urbank.app.domain.model.DomainError
import com.urbank.app.domain.model.TransactionStatus
import com.urbank.app.domain.model.TransactionType
import com.urbank.app.domain.util.SafeMoneyMath
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.security.SecureRandom
import java.util.UUID

class DefaultLifestyleRepository(
    private val flightDao: FlightDao,
    private val hotelDao: HotelDao,
    private val cinemaDao: CinemaDao,
    private val shopDao: ShopDao,
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val notificationRepository: com.urbank.app.data.repository.NotificationRepository? = null,
    private val loyaltyRepository: com.urbank.app.data.repository.LoyaltyRepository? = null,
    private val securityRepository: com.urbank.app.data.repository.SecurityRepository? = null,
    private val cardRepository: com.urbank.app.data.repository.CardRepository? = null,
) : LifestyleRepository {

    private suspend fun checkPaymentPreconditions(userId: Long): Result<Unit>? {
        if (securityRepository?.observeSettings(userId)?.firstOrNull()?.isEmergencyLocked == true) {
            return Result.failure(DomainError.InvalidData("Tài khoản đang ở chế độ Khóa tài khoản. Vui lòng mở khóa trước khi thanh toán."))
        }
        return null
    }

    private val domesticAirportCodes = setOf(
        "SGN", "HAN", "DAD", "CXR", "PQC", "VII", "HPH", "DLI", "UIH", "VCA", "PXU", "BMV", "TBB", "VDH", "VDO", "VKG",
    )

    private fun isInternationalFlight(flight: FlightEntity): Boolean {
        val codes = Regex("\\(([A-Z]{3})\\)").findAll("${flight.departureCity} ${flight.arrivalCity}")
            .map { it.groupValues[1] }
            .toList()
        return codes.any { it !in domesticAirportCodes }
    }

    private val random = SecureRandom()

    private fun generateCode(prefix: String): String {
        val num = 10000 + random.nextInt(90000)
        return "$prefix-$num"
    }

    override fun getAllFlights(): Flow<List<FlightEntity>> = flightDao.getAllFlights()

    override fun searchFlights(origin: String, destination: String): Flow<List<FlightEntity>> =
        flightDao.searchFlights(origin, destination)

    override suspend fun getFlightById(id: Long): FlightEntity? = withContext(ioDispatcher) {
        flightDao.getFlightById(id)
    }

    override suspend fun bookFlight(
        userId: Long,
        fromAccountId: Long,
        flightId: Long,
        passengerName: String,
        seatNumber: String,
    ): Result<FlightBookingEntity> = withContext(ioDispatcher) {
        checkPaymentPreconditions(userId)?.let { return@withContext Result.failure(it.exceptionOrNull()!!) }
        val flight = flightDao.getFlightById(flightId)
            ?: return@withContext Result.failure(DomainError.NotFound("Không tìm thấy chuyến bay"))

        if (isInternationalFlight(flight)) {
            val intlCheck = cardRepository?.checkInternationalPaymentAllowed(userId)
            if (intlCheck?.isFailure == true) {
                return@withContext Result.failure(
                    DomainError.InvalidData(
                        intlCheck.exceptionOrNull()?.message
                            ?: "Thanh toán quốc tế đang tắt. Vui lòng bật trong Quản lý thẻ.",
                    ),
                )
            }
        }

        val bookedSeats = flightDao.getBookingsForFlight(flightId).map { it.seatNumber.trim() }
        if (seatNumber.trim() in bookedSeats) {
            return@withContext Result.failure(DomainError.DuplicateTransaction("Ghế $seatNumber đã được đặt trên chuyến bay này"))
        }
        val seatReserved = flightDao.decrementAvailableSeats(flightId)
        if (seatReserved != 1) {
            return@withContext Result.failure(DomainError.InvalidData("Chuyến bay ${flight.flightNumber} đã hết ghế trống"))
        }

        val debitCount = accountDao.conditionalDebit(fromAccountId, flight.price)
        if (debitCount != 1) {
            return@withContext Result.failure(DomainError.InsufficientFunds())
        }

        val idempotencyKey = "flight_${flightId}_${UUID.randomUUID()}"
        val tx = TransactionEntity(
            fromAccountId = fromAccountId,
            toAccountId = null,
            amount = flight.price,
            type = TransactionType.WITHDRAWAL,
            status = TransactionStatus.SUCCESS,
            note = "Thanh toán vé máy bay ${flight.flightNumber} ($seatNumber)",
            idempotencyKey = idempotencyKey,
            timestamp = System.currentTimeMillis(),
        )
        transactionDao.insert(tx)

        val booking = FlightBookingEntity(
            userId = userId,
            flightId = flightId,
            passengerName = passengerName,
            seatNumber = seatNumber,
            totalAmount = flight.price,
            bookingCode = generateCode("FL"),
            status = "CONFIRMED",
            timestamp = System.currentTimeMillis(),
        )
        val bookingId = flightDao.insertBooking(booking)
        recordLifestyleSideEffects(
            userId = userId,
            amount = flight.price,
            title = "Đặt vé máy bay ${flight.flightNumber}",
            message = "Đã thanh toán ${com.urbank.app.domain.util.CurrencyFormatter.formatVnd(flight.price)} cho chuyến bay ${flight.flightNumber} (Ghế $seatNumber).",
            pointsDescription = "Đặt vé máy bay ${flight.flightNumber}",
            awardLoyaltyPoints = true,
        )
        Result.success(booking.copy(id = bookingId))
    }

    override fun getFlightBookings(userId: Long): Flow<List<FlightBookingEntity>> =
        flightDao.getBookingsForUser(userId)

    override fun getAllHotels(): Flow<List<HotelEntity>> = hotelDao.getAllHotels()

    override fun searchHotelsByCity(city: String): Flow<List<HotelEntity>> =
        hotelDao.searchHotelsByCity(city)

    override suspend fun getHotelById(id: Long): HotelEntity? = withContext(ioDispatcher) {
        hotelDao.getHotelById(id)
    }

    override suspend fun bookHotel(
        userId: Long,
        fromAccountId: Long,
        hotelId: Long,
        guestName: String,
        roomType: String,
        checkIn: String,
        checkOut: String,
        nights: Int,
    ): Result<HotelBookingEntity> = withContext(ioDispatcher) {
        checkPaymentPreconditions(userId)?.let { return@withContext Result.failure(it.exceptionOrNull()!!) }
        val hotel = hotelDao.getHotelById(hotelId)
            ?: return@withContext Result.failure(DomainError.NotFound("Không tìm thấy khách sạn"))

        val unitPrice = when {
            roomType.contains("+30%") -> SafeMoneyMath.safeMultiply(hotel.pricePerNight, 13L) / 10L
            roomType.contains("+15%") -> SafeMoneyMath.safeMultiply(hotel.pricePerNight, 115L) / 100L
            else -> hotel.pricePerNight
        }
        val totalAmount = SafeMoneyMath.safeMultiply(unitPrice, nights.toLong())
        val debitCount = accountDao.conditionalDebit(fromAccountId, totalAmount)
        if (debitCount != 1) {
            return@withContext Result.failure(DomainError.InsufficientFunds())
        }

        val idempotencyKey = "hotel_${hotelId}_${UUID.randomUUID()}"
        val tx = TransactionEntity(
            fromAccountId = fromAccountId,
            toAccountId = null,
            amount = totalAmount,
            type = TransactionType.WITHDRAWAL,
            status = TransactionStatus.SUCCESS,
            note = "Đặt phòng khách sạn ${hotel.name} ($nights đêm)",
            idempotencyKey = idempotencyKey,
            timestamp = System.currentTimeMillis(),
        )
        transactionDao.insert(tx)

        val booking = HotelBookingEntity(
            userId = userId,
            hotelId = hotelId,
            guestName = guestName,
            roomType = roomType,
            checkInDate = checkIn,
            checkOutDate = checkOut,
            nights = nights,
            totalAmount = totalAmount,
            bookingCode = generateCode("HT"),
            status = "CONFIRMED",
            timestamp = System.currentTimeMillis(),
        )
        val bookingId = hotelDao.insertBooking(booking)
        recordLifestyleSideEffects(
            userId = userId,
            amount = totalAmount,
            title = "Đặt phòng ${hotel.name}",
            message = "Đã thanh toán ${com.urbank.app.domain.util.CurrencyFormatter.formatVnd(totalAmount)} cho $nights đêm ($roomType).",
            pointsDescription = "Đặt phòng ${hotel.name}",
        )
        Result.success(booking.copy(id = bookingId))
    }

    override fun getHotelBookings(userId: Long): Flow<List<HotelBookingEntity>> =
        hotelDao.getBookingsForUser(userId)

    override fun getMovies(status: String?): Flow<List<MovieEntity>> =
        if (status != null) cinemaDao.getMoviesByStatus(status) else cinemaDao.getAllMovies()

    override fun getCinemas(): Flow<List<CinemaEntity>> = cinemaDao.getAllCinemas()

    override suspend fun getBookedSeats(
        movieId: Long,
        cinemaId: Long,
        showtime: String,
    ): List<String> = withContext(ioDispatcher) {
        val seatStrings = cinemaDao.getBookedSeats(movieId, cinemaId, showtime)
        seatStrings.flatMap { it.split(",").map { s -> s.trim() } }
    }

    override suspend fun bookCinema(
        userId: Long,
        fromAccountId: Long,
        movieId: Long,
        cinemaId: Long,
        showtime: String,
        seats: List<String>,
    ): Result<CinemaBookingEntity> = withContext(ioDispatcher) {
        if (seats.isEmpty()) {
            return@withContext Result.failure(DomainError.InvalidData())
        }
        checkPaymentPreconditions(userId)?.let { return@withContext Result.failure(it.exceptionOrNull()!!) }

        val movie = cinemaDao.getMovieById(movieId)
            ?: return@withContext Result.failure(DomainError.NotFound("Không tìm thấy phim"))
        val cinema = cinemaDao.getCinemaById(cinemaId)
            ?: return@withContext Result.failure(DomainError.NotFound("Không tìm thấy rạp"))

        val alreadyBooked = getBookedSeats(movieId, cinemaId, showtime)
        val collision = seats.firstOrNull { it in alreadyBooked }
        if (collision != null) {
            return@withContext Result.failure(DomainError.DuplicateTransaction("Ghế $collision đã được người khác đặt"))
        }

        val totalAmount = SafeMoneyMath.safeMultiply(cinema.pricePerSeat, seats.size.toLong())
        val debitCount = accountDao.conditionalDebit(fromAccountId, totalAmount)
        if (debitCount != 1) {
            return@withContext Result.failure(DomainError.InsufficientFunds())
        }

        val idempotencyKey = "cinema_${movieId}_${cinemaId}_${UUID.randomUUID()}"
        val tx = TransactionEntity(
            fromAccountId = fromAccountId,
            toAccountId = null,
            amount = totalAmount,
            type = TransactionType.WITHDRAWAL,
            status = TransactionStatus.SUCCESS,
            note = "Mua vé phim ${movie.title} tại ${cinema.name} (${seats.joinToString(", ")})",
            idempotencyKey = idempotencyKey,
            timestamp = System.currentTimeMillis(),
        )
        transactionDao.insert(tx)

        val booking = CinemaBookingEntity(
            userId = userId,
            movieId = movieId,
            cinemaId = cinemaId,
            movieTitle = movie.title,
            cinemaName = cinema.name,
            showtime = showtime,
            seats = seats.joinToString(", "),
            totalAmount = totalAmount,
            bookingCode = generateCode("CN"),
            status = "CONFIRMED",
            timestamp = System.currentTimeMillis(),
        )
        val bookingId = cinemaDao.insertBooking(booking)
        recordLifestyleSideEffects(
            userId = userId,
            amount = totalAmount,
            title = "Đặt vé xem phim ${movie.title}",
            message = "Đã thanh toán ${com.urbank.app.domain.util.CurrencyFormatter.formatVnd(totalAmount)} cho ${seats.size} ghế tại ${cinema.name}.",
            pointsDescription = "Đặt vé xem phim ${movie.title}",
        )
        Result.success(booking.copy(id = bookingId))
    }

    override fun getCinemaBookings(userId: Long): Flow<List<CinemaBookingEntity>> =
        cinemaDao.getBookingsForUser(userId)

    override fun getProducts(category: String?): Flow<List<ProductEntity>> =
        if (category != null) shopDao.getProductsByCategory(category) else shopDao.getAllProducts()

    override suspend fun getProductById(id: Long): ProductEntity? = withContext(ioDispatcher) {
        shopDao.getProductById(id)
    }

    override suspend fun checkoutOrder(
        userId: Long,
        fromAccountId: Long,
        items: List<Pair<ProductEntity, Int>>,
        shippingAddress: String,
        contactPhone: String,
    ): Result<OrderEntity> = withContext(ioDispatcher) {
        if (items.isEmpty()) {
            return@withContext Result.failure(DomainError.InvalidData())
        }
        checkPaymentPreconditions(userId)?.let { return@withContext Result.failure(it.exceptionOrNull()!!) }

        var totalAmount = 0L
        for ((prod, qty) in items) {
            if (qty <= 0) {
                return@withContext Result.failure(DomainError.InvalidData("Số lượng sản phẩm phải lớn hơn 0"))
            }
            val latestProd = shopDao.getProductById(prod.id)
                ?: return@withContext Result.failure(DomainError.NotFound("Không tìm thấy sản phẩm ${prod.name}"))
            if (latestProd.stock < qty) {
                return@withContext Result.failure(DomainError.InvalidData("Sản phẩm ${latestProd.name} chỉ còn ${latestProd.stock} chiếc trong kho"))
            }
            val lineTotal = SafeMoneyMath.safeMultiply(prod.price, qty.toLong())
            totalAmount = SafeMoneyMath.safeAdd(totalAmount, lineTotal)
        }

        val debitCount = accountDao.conditionalDebit(fromAccountId, totalAmount)
        if (debitCount != 1) {
            return@withContext Result.failure(DomainError.InsufficientFunds())
        }
        for ((prod, qty) in items) {
            shopDao.decrementStock(prod.id, qty)
        }

        val orderCode = generateCode("ORD")
        val idempotencyKey = "shop_${orderCode}_${UUID.randomUUID()}"
        val tx = TransactionEntity(
            fromAccountId = fromAccountId,
            toAccountId = null,
            amount = totalAmount,
            type = TransactionType.WITHDRAWAL,
            status = TransactionStatus.SUCCESS,
            note = "Thanh toán đơn hàng Ur-Shop $orderCode",
            idempotencyKey = idempotencyKey,
            timestamp = System.currentTimeMillis(),
        )
        transactionDao.insert(tx)

        val totalItemCount = items.sumOf { it.second }
        val order = OrderEntity(
            userId = userId,
            totalAmount = totalAmount,
            shippingAddress = shippingAddress,
            contactPhone = contactPhone,
            itemCount = totalItemCount,
            orderCode = orderCode,
            status = "PROCESSING",
            timestamp = System.currentTimeMillis(),
        )
        val orderId = shopDao.insertOrder(order)

        val orderItems = items.map { (prod, qty) ->
            OrderItemEntity(
                orderId = orderId,
                productId = prod.id,
                productName = prod.name,
                unitPrice = prod.price,
                quantity = qty,
                totalPrice = SafeMoneyMath.safeMultiply(prod.price, qty.toLong()),
            )
        }
        shopDao.insertOrderItems(orderItems)
        recordLifestyleSideEffects(
            userId = userId,
            amount = totalAmount,
            title = "Thanh toán đơn hàng Ur-Shop $orderCode",
            message = "Đã thanh toán ${com.urbank.app.domain.util.CurrencyFormatter.formatVnd(totalAmount)} cho $totalItemCount sản phẩm.",
            pointsDescription = "Mua sắm Ur-Shop $orderCode",
        )

        Result.success(order.copy(id = orderId))
    }

    override fun getOrders(userId: Long): Flow<List<OrderEntity>> =
        shopDao.getOrdersForUser(userId)

    override suspend fun getOrderItems(orderId: Long): List<OrderItemEntity> =
        withContext(ioDispatcher) {
            shopDao.getItemsForOrder(orderId)
        }

    private suspend fun recordLifestyleSideEffects(
        userId: Long,
        amount: Long,
        title: String,
        message: String,
        pointsDescription: String,
        awardLoyaltyPoints: Boolean = true,
    ) {
        securityRepository?.recordDailySpend(userId, amount)
        notificationRepository?.addNotification(
            com.urbank.app.domain.model.BankNotification(
                userId = userId,
                title = title,
                message = message,
                type = com.urbank.app.domain.model.NotificationType.BALANCE_FLUCTUATION,
                amountChange = -amount,
            ),
        )
        if (awardLoyaltyPoints) {
            val pts = (amount / 10_000L).toInt().coerceIn(5, 500)
            loyaltyRepository?.earnPoints(userId, pts, pointsDescription)
        }
    }
}
