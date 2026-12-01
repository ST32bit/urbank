package com.mebanking.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mebanking.app.domain.model.RolloverOption
import com.mebanking.app.domain.model.SavingsGoal
import com.mebanking.app.domain.model.TermDeposit
import com.mebanking.app.domain.model.TermDepositStatus

@Entity(
    tableName = "savings_goals",
    indices = [Index(value = ["user_id"])],
)
data class SavingsGoalEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "target_amount")
    val targetAmount: Long,

    @ColumnInfo(name = "current_amount")
    val currentAmount: Long,

    @ColumnInfo(name = "category_icon")
    val categoryIcon: String,

    @ColumnInfo(name = "target_date")
    val targetDate: Long,

    @ColumnInfo(name = "interest_rate")
    val interestRate: Double,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,
) {
    fun toDomainModel(): SavingsGoal = SavingsGoal(
        id = id,
        userId = userId,
        name = name,
        targetAmount = targetAmount,
        currentAmount = currentAmount,
        categoryIcon = categoryIcon,
        targetDate = targetDate,
        interestRate = interestRate,
        createdAt = createdAt,
    )

    companion object {
        fun fromDomainModel(goal: SavingsGoal): SavingsGoalEntity = SavingsGoalEntity(
            id = goal.id,
            userId = goal.userId,
            name = goal.name,
            targetAmount = goal.targetAmount,
            currentAmount = goal.currentAmount,
            categoryIcon = goal.categoryIcon,
            targetDate = goal.targetDate,
            interestRate = goal.interestRate,
            createdAt = goal.createdAt,
        )
    }
}

@Entity(
    tableName = "term_deposits",
    indices = [Index(value = ["user_id"])],
)
data class TermDepositEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "deposit_number")
    val depositNumber: String,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "source_account_id")
    val sourceAccountId: Long,

    @ColumnInfo(name = "principal_amount")
    val principalAmount: Long,

    @ColumnInfo(name = "term_months")
    val termMonths: Int,

    @ColumnInfo(name = "interest_rate")
    val interestRate: Double,

    @ColumnInfo(name = "start_date")
    val startDate: Long,

    @ColumnInfo(name = "maturity_date")
    val maturityDate: Long,

    @ColumnInfo(name = "rollover_option")
    val rolloverOption: String,

    @ColumnInfo(name = "status")
    val status: String,
) {
    fun toDomainModel(): TermDeposit = TermDeposit(
        id = id,
        depositNumber = depositNumber,
        userId = userId,
        sourceAccountId = sourceAccountId,
        principalAmount = principalAmount,
        termMonths = termMonths,
        interestRate = interestRate,
        startDate = startDate,
        maturityDate = maturityDate,
        rolloverOption = RolloverOption.entries.firstOrNull { it.name == rolloverOption }
            ?: RolloverOption.PRINCIPAL_AND_INTEREST,
        status = TermDepositStatus.entries.firstOrNull { it.name == status }
            ?: TermDepositStatus.ACTIVE,
    )

    companion object {
        fun fromDomainModel(deposit: TermDeposit): TermDepositEntity = TermDepositEntity(
            id = deposit.id,
            depositNumber = deposit.depositNumber,
            userId = deposit.userId,
            sourceAccountId = deposit.sourceAccountId,
            principalAmount = deposit.principalAmount,
            termMonths = deposit.termMonths,
            interestRate = deposit.interestRate,
            startDate = deposit.startDate,
            maturityDate = deposit.maturityDate,
            rolloverOption = deposit.rolloverOption.name,
            status = deposit.status.name,
        )
    }
}
