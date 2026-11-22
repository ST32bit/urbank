package com.mebanking.app.data.local.entity.lifestyle

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mebanking.app.data.local.entity.UserEntity

@Entity(tableName = "hotels")
data class HotelEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val city: String,
    val address: String,
    @ColumnInfo(name = "star_rating")
    val starRating: Double = 4.5,
    @ColumnInfo(name = "price_per_night")
    val pricePerNight: Long,
    val amenities: String = "Wifi miễn phí, Hồ bơi, Bữa sáng, Phòng tập Gym",
    val description: String = "",
)

@Entity(
    tableName = "hotel_bookings",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = HotelEntity::class,
            parentColumns = ["id"],
            childColumns = ["hotel_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("user_id"),
        Index("hotel_id"),
        Index(value = ["booking_code"], unique = true),
    ],
)
data class HotelBookingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "user_id")
    val userId: Long,
    @ColumnInfo(name = "hotel_id")
    val hotelId: Long,
    @ColumnInfo(name = "guest_name")
    val guestName: String,
    @ColumnInfo(name = "room_type")
    val roomType: String = "Deluxe King",
    @ColumnInfo(name = "check_in_date")
    val checkInDate: String,
    @ColumnInfo(name = "check_out_date")
    val checkOutDate: String,
    val nights: Int = 1,
    @ColumnInfo(name = "total_amount")
    val totalAmount: Long,
    @ColumnInfo(name = "booking_code")
    val bookingCode: String,
    val status: String = "CONFIRMED",
    val timestamp: Long = System.currentTimeMillis(),
)
