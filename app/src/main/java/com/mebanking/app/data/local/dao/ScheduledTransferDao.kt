package com.mebanking.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mebanking.app.data.local.entity.ScheduledTransferEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduledTransferDao {

    @Query("SELECT * FROM scheduled_transfers WHERE user_id = :userId ORDER BY id ASC")
    fun observeByUserId(userId: Long): Flow<List<ScheduledTransferEntity>>

    @Query("SELECT * FROM scheduled_transfers WHERE user_id = :userId ORDER BY id ASC")
    suspend fun getByUserId(userId: Long): List<ScheduledTransferEntity>

    @Query("SELECT * FROM scheduled_transfers WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ScheduledTransferEntity?

    @Query("SELECT COUNT(*) FROM scheduled_transfers WHERE user_id = :userId")
    suspend fun countByUserId(userId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ScheduledTransferEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(items: List<ScheduledTransferEntity>)

    @Query("DELETE FROM scheduled_transfers WHERE id = :id")
    suspend fun deleteById(id: String): Int
}
