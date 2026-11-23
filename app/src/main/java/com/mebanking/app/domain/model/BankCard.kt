package com.mebanking.app.domain.model

enum class CardType(val displayName: String, val badge: String) {
    NAPAS_DEBIT("Thẻ Ghi nợ Napas", "NAPAS"),
    VISA_PLATINUM("Visa Platinum VIP", "VISA"),
    MASTERCARD_VIRTUAL("Mastercard Ảo", "MASTERCARD"),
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
    val startGradientHex: Long = 0xFF1E3A8AL,
    val endGradientHex: Long = 0xFF0D9488L,
) {
    val maskedNumber: String
        get() {
            val clean = cardNumber.replace(" ", "")
            if (clean.length < 8) return cardNumber
            val first4 = clean.take(4)
            val last4 = clean.takeLast(4)
            return "$first4 •••• •••• $last4"
        }
}
