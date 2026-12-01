package com.mebanking.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mebanking.app.domain.model.Beneficiary

@Entity(
    tableName = "beneficiaries",
    indices = [Index(value = ["user_id"])],
)
data class BeneficiaryEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "account_number")
    val accountNumber: String,

    @ColumnInfo(name = "recipient_name")
    val recipientName: String,

    @ColumnInfo(name = "nickname")
    val nickname: String,

    @ColumnInfo(name = "bank_name")
    val bankName: String,

    @ColumnInfo(name = "bank_bin")
    val bankBin: String,

    @ColumnInfo(name = "avatar_emoji")
    val avatarEmoji: String,

    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,
) {
    fun toDomainModel(): Beneficiary = Beneficiary(
        id = id,
        userId = userId,
        accountNumber = accountNumber,
        recipientName = recipientName,
        nickname = nickname,
        bankName = bankName,
        bankBin = bankBin,
        avatarEmoji = avatarEmoji,
        isFavorite = isFavorite,
        createdAt = createdAt,
    )

    companion object {
        fun fromDomainModel(item: Beneficiary): BeneficiaryEntity = BeneficiaryEntity(
            id = item.id,
            userId = item.userId,
            accountNumber = item.accountNumber,
            recipientName = item.recipientName,
            nickname = item.nickname,
            bankName = item.bankName,
            bankBin = item.bankBin,
            avatarEmoji = item.avatarEmoji,
            isFavorite = item.isFavorite,
            createdAt = item.createdAt,
        )
    }
}
