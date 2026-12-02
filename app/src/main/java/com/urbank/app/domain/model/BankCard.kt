package com.urbank.app.domain.model

enum class CardType(val displayName: String, val badge: String) {
    NAPAS_DEBIT("Thẻ Ghi nợ Nội địa Napas", "NAPAS"),
    VISA_PLATINUM("Tài khoản Thẻ Quốc tế Visa", "VISA"),
    MASTERCARD_VIRTUAL("Tài khoản Thẻ Quốc tế Mastercard", "MASTERCARD");

    val supportsInternational: Boolean
        get() = this == VISA_PLATINUM || this == MASTERCARD_VIRTUAL
}

enum class CardSkin(
    val title: String,
    val subtitle: String,
    val startGradientHex: Long,
    val endGradientHex: Long,
) {
    EMERALD(
        title = "Peony Indigo",
        subtitle = "Midnight Navy kết hợp Royal Blue sang trọng",
        startGradientHex = 0xFF0F172AL,
        endGradientHex = 0xFF1E3A8AL,
    ),
    OBSIDIAN(
        title = "Obsidian Midnight",
        subtitle = "Đen tuyền bóng đêm huyền bí",
        startGradientHex = 0xFF0F172AL,
        endGradientHex = 0xFF334155L,
    ),
    ROYAL_GOLD(
        title = "Royal Luxury Gold",
        subtitle = "Vàng kim hoàng gia thượng lưu",
        startGradientHex = 0xFF78350FL,
        endGradientHex = 0xFFD97706L,
    ),
    CYBER_NEON(
        title = "Cyberpunk Mint",
        subtitle = "Sắc tím neon công nghệ cao",
        startGradientHex = 0xFF1E1B4BL,
        endGradientHex = 0xFF06B6D4L,
    ),
    ROSE_GOLD(
        title = "Rose Gold VIP",
        subtitle = "Hồng thạch anh quý phái",
        startGradientHex = 0xFF831843L,
        endGradientHex = 0xFFF43F5EL,
    ),
    AURORA_PURPLE(
        title = "Aurora Cosmic",
        subtitle = "Cực quang tím ngân hà",
        startGradientHex = 0xFF3B0764L,
        endGradientHex = 0xFF7C3AEDL,
    );

    companion object {
        fun fromGradients(startHex: Long, endHex: Long): CardSkin {
            return entries.firstOrNull { it.startGradientHex == startHex && it.endGradientHex == endHex }
                ?: EMERALD
        }
    }
}

data class BankCard(
    val id: Long,
    val userId: Long,
    val accountId: Long,
    val cardNumber: String,
    val cardHolderName: String,
    val expiryDate: String,
    val cvv: String,
    val cardType: CardType,
    val isLocked: Boolean = false,
    val isOnlinePaymentEnabled: Boolean = true,
    val isInternationalPaymentEnabled: Boolean = true,
    val dailyLimit: Long = 50_000_000L,
    val startGradientHex: Long = 0xFF0F172AL,
    val endGradientHex: Long = 0xFF1E3A8AL,
) {
    val currentSkin: CardSkin
        get() = CardSkin.fromGradients(startGradientHex, endGradientHex)

    val maskedNumber: String
        get() {
            val clean = cardNumber.replace(" ", "")
            if (clean.length < 8) return cardNumber
            val first4 = clean.take(4)
            val last4 = clean.takeLast(4)
            return "$first4 •••• •••• $last4"
        }
}
