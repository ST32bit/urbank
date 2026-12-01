package com.mebanking.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.mebanking.app.domain.model.SplitBillGroup
import com.mebanking.app.domain.model.SplitMode
import com.mebanking.app.domain.model.SplitParticipant

@Entity(
    tableName = "split_bill_groups",
    indices = [Index(value = ["user_id"])],
)
data class SplitBillGroupEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "total_amount_vnd")
    val totalAmountVnd: Long,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    @ColumnInfo(name = "split_mode")
    val splitMode: String,
)

@Entity(
    tableName = "split_participants",
    foreignKeys = [
        ForeignKey(
            entity = SplitBillGroupEntity::class,
            parentColumns = ["id"],
            childColumns = ["group_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["group_id"])],
)
data class SplitParticipantEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "group_id")
    val groupId: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "account_number")
    val accountNumber: String?,

    @ColumnInfo(name = "avatar_emoji")
    val avatarEmoji: String,

    @ColumnInfo(name = "amount_vnd")
    val amountVnd: Long,

    @ColumnInfo(name = "is_paid")
    val isPaid: Boolean,

    @ColumnInfo(name = "is_current_user")
    val isCurrentUser: Boolean,
) {
    fun toDomainModel(): SplitParticipant = SplitParticipant(
        id = id,
        name = name,
        accountNumber = accountNumber,
        avatarEmoji = avatarEmoji,
        amountVnd = amountVnd,
        isPaid = isPaid,
        isCurrentUser = isCurrentUser,
    )

    companion object {
        fun fromDomainModel(groupId: String, item: SplitParticipant): SplitParticipantEntity =
            SplitParticipantEntity(
                id = item.id,
                groupId = groupId,
                name = item.name,
                accountNumber = item.accountNumber,
                avatarEmoji = item.avatarEmoji,
                amountVnd = item.amountVnd,
                isPaid = item.isPaid,
                isCurrentUser = item.isCurrentUser,
            )
    }
}

data class SplitBillGroupWithParticipants(
    @Embedded val group: SplitBillGroupEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "group_id",
    )
    val participants: List<SplitParticipantEntity>,
) {
    fun toDomainModel(): SplitBillGroup = SplitBillGroup(
        id = group.id,
        title = group.title,
        totalAmountVnd = group.totalAmountVnd,
        createdAt = group.createdAt,
        splitMode = SplitMode.entries.firstOrNull { it.name == group.splitMode } ?: SplitMode.EQUAL,
        participants = participants.map { it.toDomainModel() },
    )
}
