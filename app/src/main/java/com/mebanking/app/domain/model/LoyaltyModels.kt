package com.mebanking.app.domain.model

enum class LoyaltyTier(
    val label: String,
    val badgeIcon: String,
    val minPoints: Int,
    val multiplier: Double,
    val privileges: List<String>,
) {
    STANDARD(
        label = "Chuẩn",
        badgeIcon = "🥉",
        minPoints = 0,
        multiplier = 1.0,
        privileges = listOf("Miễn phí mọi chuyển khoản", "Tích điểm cơ bản x1.0"),
    ),
    SILVER(
        label = "Bạc",
        badgeIcon = "🥈",
        minPoints = 1_000,
        multiplier = 1.2,
        privileges = listOf("Tích điểm x1.2", "Ưu tiên phục vụ quầy", "Voucher sinh nhật 100k"),
    ),
    GOLD(
        label = "Vàng",
        badgeIcon = "🥇",
        minPoints = 5_000,
        multiplier = 1.5,
        privileges = listOf("Tích điểm x1.5", "+0.2% lãi suất tiết kiệm", "Hotline 24/7 riêng"),
    ),
    DIAMOND(
        label = "Kim Cương",
        badgeIcon = "💎",
        minPoints = 15_000,
        multiplier = 2.0,
        privileges = listOf("Tích điểm x2.0", "+0.5% lãi suất tiết kiệm", "Phòng chờ sân bay hạng VIP", "Chuyên viên tư vấn riêng"),
    );

    val nextTier: LoyaltyTier?
        get() = when (this) {
            STANDARD -> SILVER
            SILVER -> GOLD
            GOLD -> DIAMOND
            DIAMOND -> null
        }
}

enum class RewardCategory(val label: String, val icon: String) {
    ALL(label = "Tất cả", icon = "🎁"),
    CASHBACK(label = "Tiền mặt", icon = "💸"),
    FOOD_BEVERAGE(label = "Ẩm thực", icon = "☕"),
    SHOPPING(label = "Mua sắm", icon = "🛍️"),
    TRAVEL(label = "Du lịch", icon = "✈️"),
    TELCO(label = "Data & Thẻ", icon = "📱"),
}

data class LoyaltyProfile(
    val userId: Long,
    val pointsBalance: Int,
    val totalPointsEarned: Int,
    val tier: LoyaltyTier,
) {
    val pointsToNextTier: Int
        get() = tier.nextTier?.let { maxOf(0, it.minPoints - totalPointsEarned) } ?: 0

    val tierProgressFraction: Float
        get() {
            val next = tier.nextTier ?: return 1.0f
            val currentBase = tier.minPoints
            val target = next.minPoints - currentBase
            val current = maxOf(0, totalPointsEarned - currentBase)
            return (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)
        }
}

data class RewardVoucher(
    val id: String,
    val title: String,
    val brand: String,
    val category: RewardCategory,
    val pointsRequired: Int,
    val originalValueVnd: Long,
    val brandIcon: String,
    val description: String,
    val expiryDays: Int = 30,
)

enum class VoucherStatus {
    ACTIVE,
    USED,
    EXPIRED,
}

data class RedeemedVoucher(
    val id: String,
    val voucherId: String,
    val title: String,
    val brand: String,
    val code: String,
    val category: RewardCategory,
    val valueVnd: Long,
    val redeemedAt: Long,
    val expiresAt: Long,
    val status: VoucherStatus = VoucherStatus.ACTIVE,
)

enum class PointTransactionType {
    EARN,
    REDEEM,
}

data class PointTransaction(
    val id: String,
    val userId: Long,
    val type: PointTransactionType,
    val points: Int,
    val description: String,
    val timestamp: Long = System.currentTimeMillis(),
)
