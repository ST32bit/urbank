package com.mebanking.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mebanking.app.domain.model.RecurrenceFrequency
import com.mebanking.app.domain.model.ScheduledTransfer

@Entity(
    tableName = "scheduled_transfers",
    indices = [Index(value = ["user_id"])],
)
data class ScheduledTransferEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "recipient_name")
    val recipientName: String,

    @ColumnInfo(name = "to_account_number")
    val toAccountNumber: String,

    @ColumnInfo(name = "bank_name")
    val bankName: String,

    @ColumnInfo(name = "amount_vnd")
    val amountVnd: Long,

    @ColumnInfo(name = "frequency")
    val frequency: String,

    @ColumnInfo(name = "execution_day_label")
    val executionDayLabel: String,

    @ColumnInfo(name = "next_run_date_label")
    val nextRunDateLabel: String,

    @ColumnInfo(name = "is_active")
    val isActive: Boolean,

    @ColumnInfo(name = "execution_count")
    val executionCount: Int,
) {
    fun toDomainModel(): ScheduledTransfer = ScheduledTransfer(
        id = id,
        title = title,
        recipientName = recipientName,
        toAccountNumber = toAccountNumber,
        bankName = bankName,
        amountVnd = amountVnd,
        frequency = RecurrenceFrequency.entries.firstOrNull { it.name == frequency }
            ?: RecurrenceFrequency.MONTHLY,
        executionDayLabel = executionDayLabel,
        nextRunDateLabel = nextRunDateLabel,
        isActive = isActive,
        executionCount = executionCount,
    )

    companion object {
        fun fromDomainModel(userId: Long, item: ScheduledTransfer): ScheduledTransferEntity =
            ScheduledTransferEntity(
                id = item.id,
                userId = userId,
                title = item.title,
                recipientName = item.recipientName,
                toAccountNumber = item.toAccountNumber,
                bankName = item.bankName,
                amountVnd = item.amountVnd,
                frequency = item.frequency.name,
                executionDayLabel = item.executionDayLabel,
                nextRunDateLabel = item.nextRunDateLabel,
                isActive = item.isActive,
                executionCount = item.executionCount,
            )
    }
}
