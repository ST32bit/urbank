package com.mebanking.app.data.local.entity.lifestyle

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mebanking.app.data.local.entity.UserEntity

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val genre: String,
    @ColumnInfo(name = "duration_minutes")
    val durationMinutes: Int,
    @ColumnInfo(name = "poster_emoji")
    val posterEmoji: String = "🎬",
    val rating: Double = 8.5,
    @ColumnInfo(name = "release_status")
    val releaseStatus: String = "NOW_SHOWING", // NOW_SHOWING, COMING_SOON
    val description: String = "",
)

@Entity(tableName = "cinemas")
data class CinemaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val address: String,
    @ColumnInfo(name = "showtimes")
    val showtimes: String = "10:00, 13:30, 16:45, 19:30, 21:45",
    @ColumnInfo(name = "price_per_seat")
    val pricePerSeat: Long = 110_000L,
)

@Entity(
    tableName = "cinema_bookings",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = MovieEntity::class,
            parentColumns = ["id"],
            childColumns = ["movie_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = CinemaEntity::class,
            parentColumns = ["id"],
            childColumns = ["cinema_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("user_id"),
        Index("movie_id"),
        Index("cinema_id"),
        Index(value = ["booking_code"], unique = true),
    ],
)
data class CinemaBookingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "user_id")
    val userId: Long,
    @ColumnInfo(name = "movie_id")
    val movieId: Long,
    @ColumnInfo(name = "cinema_id")
    val cinemaId: Long,
    @ColumnInfo(name = "movie_title")
    val movieTitle: String,
    @ColumnInfo(name = "cinema_name")
    val cinemaName: String,
    val showtime: String,
    val seats: String, // Comma-separated: "A3, A4"
    @ColumnInfo(name = "total_amount")
    val totalAmount: Long,
    @ColumnInfo(name = "booking_code")
    val bookingCode: String,
    val status: String = "CONFIRMED",
    val timestamp: Long = System.currentTimeMillis(),
)
