package com.mebanking.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mebanking.app.data.local.entity.BankCardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BankCardDao {

    @Query("SELECT * FROM bank_cards WHERE user_id = :userId ORDER BY id ASC")
    fun observeByUserId(userId: Long): Flow<List<BankCardEntity>>

    @Query("SELECT * FROM bank_cards WHERE user_id = :userId ORDER BY id ASC")
    suspend fun getByUserId(userId: Long): List<BankCardEntity>

    @Query("SELECT * FROM bank_cards WHERE id = :cardId LIMIT 1")
    suspend fun getById(cardId: Long): BankCardEntity?

    @Query("SELECT COUNT(*) FROM bank_cards WHERE user_id = :userId")
    suspend fun countByUserId(userId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: BankCardEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIfAbsent(cards: List<BankCardEntity>): List<Long>

    @Update
    suspend fun update(card: BankCardEntity): Int

    @Query("UPDATE bank_cards SET is_locked = :locked WHERE user_id = :userId")
    suspend fun setAllLockedForUser(userId: Long, locked: Boolean): Int
}
