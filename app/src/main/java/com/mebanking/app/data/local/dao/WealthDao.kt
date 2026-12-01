package com.mebanking.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mebanking.app.data.local.entity.WealthHoldingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WealthDao {

    @Query("SELECT * FROM wealth_holdings WHERE user_id = :userId ORDER BY purchased_at DESC")
    fun observeHoldingsByUserId(userId: Long): Flow<List<WealthHoldingEntity>>

    @Query("SELECT * FROM wealth_holdings WHERE user_id = :userId ORDER BY purchased_at DESC")
    suspend fun getHoldingsByUserId(userId: Long): List<WealthHoldingEntity>

    @Query("SELECT * FROM wealth_holdings WHERE id = :holdingId LIMIT 1")
    suspend fun getHoldingById(holdingId: String): WealthHoldingEntity?

    @Query("SELECT COUNT(*) FROM wealth_holdings WHERE user_id = :userId")
    suspend fun countHoldingsByUserId(userId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHolding(holding: WealthHoldingEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertHoldingsIfAbsent(holdings: List<WealthHoldingEntity>)

    @Query("DELETE FROM wealth_holdings WHERE id = :holdingId")
    suspend fun deleteHoldingById(holdingId: String): Int
}
