package com.urbank.app.data.local.dao.lifestyle

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.urbank.app.data.local.entity.lifestyle.FlightBookingEntity
import com.urbank.app.data.local.entity.lifestyle.FlightEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FlightDao {
    @Query("SELECT * FROM flights ORDER BY price ASC")
    fun getAllFlights(): Flow<List<FlightEntity>>

    @Query("SELECT * FROM flights WHERE departure_city = :departureCity AND arrival_city = :arrivalCity ORDER BY price ASC")
    fun searchFlights(departureCity: String, arrivalCity: String): Flow<List<FlightEntity>>

    @Query("SELECT * FROM flights WHERE id = :id LIMIT 1")
    suspend fun getFlightById(id: Long): FlightEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlights(flights: List<FlightEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlight(flight: FlightEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertBooking(booking: FlightBookingEntity): Long

    @Query("SELECT * FROM flight_bookings WHERE user_id = :userId ORDER BY timestamp DESC")
    fun getBookingsForUser(userId: Long): Flow<List<FlightBookingEntity>>

    @Query("SELECT * FROM flight_bookings WHERE flight_id = :flightId")
    suspend fun getBookingsForFlight(flightId: Long): List<FlightBookingEntity>

    @Query("SELECT COUNT(*) FROM flights")
    suspend fun count(): Int

    @Query("UPDATE flights SET available_seats = available_seats - 1 WHERE id = :flightId AND available_seats > 0")
    suspend fun decrementAvailableSeats(flightId: Long): Int
}
