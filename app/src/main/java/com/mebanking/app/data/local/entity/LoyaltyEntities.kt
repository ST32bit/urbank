package com.mebanking.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mebanking.app.domain.model.LoyaltyProfile
import com.mebanking.app.domain.model.LoyaltyTier
import com.mebanking.app.domain.model.PointTransaction
import com.mebanking.app.domain.model.PointTransactionType
import com.mebanking.app.domain.model.RedeemedVoucher
import com.mebanking.app.domain.model.RewardCategory
import com.mebanking.app.domain.model.VoucherStatus

@Entity(tableName = "loyalty_profiles")
data class LoyaltyProfileEntity(
    @PrimaryKey
    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "points_balance")
    val pointsBalance: Int,

    @ColumnInfo(name = "total_points_earned")
    val totalPointsEarned: Int,

    @ColumnInfo(name = "tier")
    val tier: String,
) {
    fun toDomainModel(): LoyaltyProfile = LoyaltyProfile(
        userId = userId,
        pointsBalance = pointsBalance,
        totalPointsEarned = totalPointsEarned,
        tier = LoyaltyTier.entries.firstOrNull { it.name == tier }
            ?: LoyaltyTier.entries.lastOrNull { totalPointsEarned >= it.minPoints }
            ?: LoyaltyTier.STANDARD,
    )

    companion object {
        fun fromDomainModel(profile: LoyaltyProfile): LoyaltyProfileEntity = LoyaltyProfileEntity(
            userId = profile.userId,
            pointsBalance = profile.pointsBalance,
            totalPointsEarned = profile.totalPointsEarned,
            tier = profile.tier.name,
        )
    }
}

@Entity(
    tableName = "redeemed_vouchers",
    indices = [Index(value = ["user_id"])],
)
data class RedeemedVoucherEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "voucher_id")
    val voucherId: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "brand")
    val brand: String,

    @ColumnInfo(name = "code")
    val code: String,

    @ColumnInfo(name = "category")
    val category: String,

    @ColumnInfo(name = "value_vnd")
    val valueVnd: Long,

    @ColumnInfo(name = "redeemed_at")
    val redeemedAt: Long,

    @ColumnInfo(name = "expires_at")
    val expiresAt: Long,

    @ColumnInfo(name = "status")
    val status: String,
) {
    fun toDomainModel(): RedeemedVoucher = RedeemedVoucher(
        id = id,
        voucherId = voucherId,
        title = title,
        brand = brand,
        code = code,
        category = RewardCategory.entries.firstOrNull { it.name == category } ?: RewardCategory.CASHBACK,
        valueVnd = valueVnd,
        redeemedAt = redeemedAt,
        expiresAt = expiresAt,
        status = VoucherStatus.entries.firstOrNull { it.name == status } ?: VoucherStatus.ACTIVE,
    )

    companion object {
        fun fromDomainModel(userId: Long, item: RedeemedVoucher): RedeemedVoucherEntity = RedeemedVoucherEntity(
            id = item.id,
            userId = userId,
            voucherId = item.voucherId,
            title = item.title,
            brand = item.brand,
            code = item.code,
            category = item.category.name,
            valueVnd = item.valueVnd,
            redeemedAt = item.redeemedAt,
            expiresAt = item.expiresAt,
            status = item.status.name,
        )
    }
}

@Entity(
    tableName = "point_transactions",
    indices = [Index(value = ["user_id"])],
)
data class PointTransactionEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "type")
    val type: String,

    @ColumnInfo(name = "points")
    val points: Int,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long,
) {
    fun toDomainModel(): PointTransaction = PointTransaction(
        id = id,
        userId = userId,
        type = PointTransactionType.entries.firstOrNull { it.name == type } ?: PointTransactionType.EARN,
        points = points,
        description = description,
        timestamp = timestamp,
    )

    companion object {
        fun fromDomainModel(item: PointTransaction): PointTransactionEntity = PointTransactionEntity(
            id = item.id,
            userId = item.userId,
            type = item.type.name,
            points = item.points,
            description = item.description,
            timestamp = item.timestamp,
        )
    }
}
