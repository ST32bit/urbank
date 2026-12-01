package com.mebanking.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mebanking.app.data.local.entity.SavingsGoalEntity
import com.mebanking.app.data.local.entity.TermDepositEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingsDao {

    @Query("SELECT * FROM savings_goals WHERE user_id = :userId ORDER BY created_at ASC")
    fun observeGoalsByUserId(userId: Long): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals WHERE user_id = :userId ORDER BY created_at ASC")
    suspend fun getGoalsByUserId(userId: Long): List<SavingsGoalEntity>

    @Query("SELECT * FROM savings_goals WHERE id = :goalId LIMIT 1")
    suspend fun getGoalById(goalId: String): SavingsGoalEntity?

    @Query("SELECT COUNT(*) FROM savings_goals WHERE user_id = :userId")
    suspend fun countGoalsByUserId(userId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGoal(goal: SavingsGoalEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGoalsIfAbsent(goals: List<SavingsGoalEntity>)

    @Query("DELETE FROM savings_goals WHERE id = :goalId")
    suspend fun deleteGoalById(goalId: String): Int

    @Query("SELECT * FROM term_deposits WHERE user_id = :userId ORDER BY start_date DESC")
    fun observeDepositsByUserId(userId: Long): Flow<List<TermDepositEntity>>

    @Query("SELECT * FROM term_deposits WHERE user_id = :userId ORDER BY start_date DESC")
    suspend fun getDepositsByUserId(userId: Long): List<TermDepositEntity>

    @Query("SELECT * FROM term_deposits WHERE id = :depositId LIMIT 1")
    suspend fun getDepositById(depositId: String): TermDepositEntity?

    @Query("SELECT COUNT(*) FROM term_deposits WHERE user_id = :userId")
    suspend fun countDepositsByUserId(userId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDeposit(deposit: TermDepositEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDepositsIfAbsent(deposits: List<TermDepositEntity>)
}
