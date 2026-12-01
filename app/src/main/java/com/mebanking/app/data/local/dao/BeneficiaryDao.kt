package com.mebanking.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mebanking.app.data.local.entity.BeneficiaryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BeneficiaryDao {

    @Query("SELECT * FROM beneficiaries WHERE user_id = :userId ORDER BY is_favorite DESC, created_at DESC")
    fun observeByUserId(userId: Long): Flow<List<BeneficiaryEntity>>

    @Query("SELECT * FROM beneficiaries WHERE user_id = :userId ORDER BY is_favorite DESC, created_at DESC")
    suspend fun getByUserId(userId: Long): List<BeneficiaryEntity>

    @Query("SELECT * FROM beneficiaries WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): BeneficiaryEntity?

    @Query("UPDATE beneficiaries SET nickname = :nickname WHERE id = :id")
    suspend fun updateNickname(id: String, nickname: String): Int

    @Query("SELECT COUNT(*) FROM beneficiaries WHERE user_id = :userId")
    suspend fun countByUserId(userId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: BeneficiaryEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(items: List<BeneficiaryEntity>)

    @Query("UPDATE beneficiaries SET is_favorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: String, isFavorite: Boolean): Int

    @Query("DELETE FROM beneficiaries WHERE id = :id")
    suspend fun deleteById(id: String): Int
}
