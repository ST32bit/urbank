package com.mebanking.app.data.repository.lifestyle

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
import kotlinx.coroutines.flow.Flow

interface LifestyleRepository {
    // Flights
    fun getAllFlights(): Flow<List<FlightEntity>>
    fun searchFlights(origin: String, destination: String): Flow<List<FlightEntity>>
    suspend fun getFlightById(id: Long): FlightEntity?
    suspend fun bookFlight(
        userId: Long,
        fromAccountId: Long,
        flightId: Long,
        passengerName: String,
        seatNumber: String,
    ): Result<FlightBookingEntity>
    fun getFlightBookings(userId: Long): Flow<List<FlightBookingEntity>>

    // Hotels
    fun getAllHotels(): Flow<List<HotelEntity>>
    fun searchHotelsByCity(city: String): Flow<List<HotelEntity>>
    suspend fun getHotelById(id: Long): HotelEntity?
    suspend fun bookHotel(
        userId: Long,
        fromAccountId: Long,
        hotelId: Long,
        guestName: String,
        roomType: String,
        checkIn: String,
        checkOut: String,
        nights: Int,
    ): Result<HotelBookingEntity>
    fun getHotelBookings(userId: Long): Flow<List<HotelBookingEntity>>

    // Cinema
    fun getMovies(status: String? = null): Flow<List<MovieEntity>>
    fun getCinemas(): Flow<List<CinemaEntity>>
    suspend fun getBookedSeats(movieId: Long, cinemaId: Long, showtime: String): List<String>
    suspend fun bookCinema(
        userId: Long,
        fromAccountId: Long,
        movieId: Long,
        cinemaId: Long,
        showtime: String,
        seats: List<String>,
    ): Result<CinemaBookingEntity>
    fun getCinemaBookings(userId: Long): Flow<List<CinemaBookingEntity>>

    // Shop
    fun getProducts(category: String? = null): Flow<List<ProductEntity>>
    suspend fun getProductById(id: Long): ProductEntity?
    suspend fun checkoutOrder(
        userId: Long,
        fromAccountId: Long,
        items: List<Pair<ProductEntity, Int>>,
        shippingAddress: String,
        contactPhone: String,
    ): Result<OrderEntity>
    fun getOrders(userId: Long): Flow<List<OrderEntity>>
    suspend fun getOrderItems(orderId: Long): List<OrderItemEntity>
}
