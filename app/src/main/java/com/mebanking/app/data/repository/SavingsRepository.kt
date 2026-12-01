package com.mebanking.app.data.repository

import com.mebanking.app.domain.model.RolloverOption
import com.mebanking.app.domain.model.SavingsGoal
import com.mebanking.app.domain.model.TermDeposit
import kotlinx.coroutines.flow.Flow

interface SavingsRepository {
    fun observeSavingsGoals(userId: Long): Flow<List<SavingsGoal>>
    fun observeTermDeposits(userId: Long): Flow<List<TermDeposit>>

    suspend fun createSavingsGoal(
        userId: Long,
        name: String,
        targetAmount: Long,
        targetDate: Long,
        categoryIcon: String,
    ): Result<SavingsGoal>

    suspend fun depositToGoal(
        goalId: String,
        sourceAccountId: Long,
        amount: Long,
    ): Result<Unit>

    suspend fun withdrawFromGoal(
        goalId: String,
        destAccountId: Long,
        amount: Long,
    ): Result<Unit>

    suspend fun deleteGoal(goalId: String): Result<Unit>

    suspend fun openTermDeposit(
        userId: Long,
        sourceAccountId: Long,
        principalAmount: Long,
        termMonths: Int,
        rolloverOption: RolloverOption,
    ): Result<TermDeposit>

    suspend fun settleTermDeposit(
        depositId: String,
        destAccountId: Long,
    ): Result<Unit>

    suspend fun seedDefaultsIfEmpty(userId: Long = 1L) {}
}
