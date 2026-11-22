package com.mebanking.app.data.local.entity.lifestyle

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mebanking.app.data.local.entity.UserEntity

@Entity(tableName = "flights")
data class FlightEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "flight_number")
    val flightNumber: String,
    val airline: String,
    @ColumnInfo(name = "departure_city")
    val departureCity: String,
    @ColumnInfo(name = "arrival_city")
    val arrivalCity: String,
    @ColumnInfo(name = "departure_time")
    val departureTime: String,
    @ColumnInfo(name = "arrival_time")
    val arrivalTime: String,
    val price: Long,
    @ColumnInfo(name = "total_seats")
    val totalSeats: Int = 60,
    @ColumnInfo(name = "available_seats")
    val availableSeats: Int = 45,
)

@Entity(
    tableName = "flight_bookings",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = FlightEntity::class,
            parentColumns = ["id"],
            childColumns = ["flight_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("user_id"),
        Index("flight_id"),
        Index(value = ["booking_code"], unique = true),
    ],
)
data class FlightBookingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "user_id")
    val userId: Long,
    @ColumnInfo(name = "flight_id")
    val flightId: Long,
    @ColumnInfo(name = "passenger_name")
    val passengerName: String,
    @ColumnInfo(name = "seat_number")
    val seatNumber: String,
    @ColumnInfo(name = "total_amount")
    val totalAmount: Long,
    @ColumnInfo(name = "booking_code")
    val bookingCode: String,
    val status: String = "CONFIRMED",
    val timestamp: Long = System.currentTimeMillis(),
)
