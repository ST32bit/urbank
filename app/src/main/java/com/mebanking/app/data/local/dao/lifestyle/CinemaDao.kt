package com.mebanking.app.data.local.dao.lifestyle

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mebanking.app.data.local.entity.lifestyle.CinemaBookingEntity
import com.mebanking.app.data.local.entity.lifestyle.CinemaEntity
import com.mebanking.app.data.local.entity.lifestyle.MovieEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CinemaDao {
    @Query("SELECT * FROM movies ORDER BY rating DESC")
    fun getAllMovies(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE release_status = :status ORDER BY rating DESC")
    fun getMoviesByStatus(status: String): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE id = :id LIMIT 1")
    suspend fun getMovieById(id: Long): MovieEntity?

    @Query("SELECT * FROM cinemas")
    fun getAllCinemas(): Flow<List<CinemaEntity>>

    @Query("SELECT * FROM cinemas WHERE id = :id LIMIT 1")
    suspend fun getCinemaById(id: Long): CinemaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovies(movies: List<MovieEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCinemas(cinemas: List<CinemaEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertBooking(booking: CinemaBookingEntity): Long

    @Query("SELECT * FROM cinema_bookings WHERE user_id = :userId ORDER BY timestamp DESC")
    fun getBookingsForUser(userId: Long): Flow<List<CinemaBookingEntity>>

    @Query("SELECT seats FROM cinema_bookings WHERE movie_id = :movieId AND cinema_id = :cinemaId AND showtime = :showtime")
    suspend fun getBookedSeats(movieId: Long, cinemaId: Long, showtime: String): List<String>

    @Query("SELECT COUNT(*) FROM movies")
    suspend fun countMovies(): Int
}
