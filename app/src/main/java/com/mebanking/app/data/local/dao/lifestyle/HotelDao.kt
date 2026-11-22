package com.mebanking.app.data.local.dao.lifestyle

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mebanking.app.data.local.entity.lifestyle.HotelBookingEntity
import com.mebanking.app.data.local.entity.lifestyle.HotelEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HotelDao {
    @Query("SELECT * FROM hotels ORDER BY star_rating DESC")
    fun getAllHotels(): Flow<List<HotelEntity>>

    @Query("SELECT * FROM hotels WHERE city = :city ORDER BY star_rating DESC")
    fun searchHotelsByCity(city: String): Flow<List<HotelEntity>>

    @Query("SELECT * FROM hotels WHERE id = :id LIMIT 1")
    suspend fun getHotelById(id: Long): HotelEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHotels(hotels: List<HotelEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHotel(hotel: HotelEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertBooking(booking: HotelBookingEntity): Long

    @Query("SELECT * FROM hotel_bookings WHERE user_id = :userId ORDER BY timestamp DESC")
    fun getBookingsForUser(userId: Long): Flow<List<HotelBookingEntity>>

    @Query("SELECT COUNT(*) FROM hotels")
    suspend fun count(): Int
}
