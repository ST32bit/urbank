package com.mebanking.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mebanking.app.data.local.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {

    @Query("SELECT * FROM notifications WHERE user_id = :userId ORDER BY timestamp DESC, id DESC")
    fun observeByUserId(userId: Long): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE user_id = :userId AND is_read = 0")
    fun observeUnreadCount(userId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM notifications WHERE user_id = :userId")
    suspend fun countByUserId(userId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: NotificationEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIfAbsent(items: List<NotificationEntity>): List<Long>

    @Query("UPDATE notifications SET is_read = 1 WHERE id = :id")
    suspend fun markAsRead(id: Long): Int

    @Query("UPDATE notifications SET is_read = 1 WHERE user_id = :userId")
    suspend fun markAllAsRead(userId: Long): Int

    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM notifications WHERE user_id = :userId AND is_read = 1")
    suspend fun clearReadByUserId(userId: Long): Int
}
