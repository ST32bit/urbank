package com.mebanking.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mebanking.app.domain.model.BankNotification
import com.mebanking.app.domain.model.NotificationType

@Entity(
    tableName = "notifications",
    indices = [Index(value = ["user_id"])],
)
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "message")
    val message: String,

    @ColumnInfo(name = "type")
    val type: String,

    @ColumnInfo(name = "amount_change")
    val amountChange: Long?,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long,

    @ColumnInfo(name = "is_read")
    val isRead: Boolean,
) {
    fun toDomainModel(): BankNotification = BankNotification(
        id = id,
        userId = userId,
        title = title,
        message = message,
        type = NotificationType.entries.firstOrNull { it.name == type } ?: NotificationType.SYSTEM,
        amountChange = amountChange,
        timestamp = timestamp,
        isRead = isRead,
    )

    companion object {
        fun fromDomainModel(item: BankNotification): NotificationEntity = NotificationEntity(
            id = if (item.id > 0L) item.id else 0L,
            userId = item.userId,
            title = item.title,
            message = item.message,
            type = item.type.name,
            amountChange = item.amountChange,
            timestamp = item.timestamp,
            isRead = item.isRead,
        )
    }
}
