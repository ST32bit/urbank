package com.mebanking.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mebanking.app.domain.model.BankCard
import com.mebanking.app.domain.model.CardType

@Entity(
    tableName = "bank_cards",
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["account_id"]),
    ],
)
data class BankCardEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "account_id")
    val accountId: Long,

    @ColumnInfo(name = "card_number")
    val cardNumber: String,

    @ColumnInfo(name = "card_holder_name")
    val cardHolderName: String,

    @ColumnInfo(name = "expiry_date")
    val expiryDate: String,

    @ColumnInfo(name = "cvv")
    val cvv: String,

    @ColumnInfo(name = "card_type")
    val cardType: String,

    @ColumnInfo(name = "is_locked")
    val isLocked: Boolean,

    @ColumnInfo(name = "is_online_payment_enabled")
    val isOnlinePaymentEnabled: Boolean,

    @ColumnInfo(name = "is_international_payment_enabled")
    val isInternationalPaymentEnabled: Boolean,

    @ColumnInfo(name = "daily_limit")
    val dailyLimit: Long,

    @ColumnInfo(name = "start_gradient_hex")
    val startGradientHex: Long,

    @ColumnInfo(name = "end_gradient_hex")
    val endGradientHex: Long,
) {
    fun toDomainModel(): BankCard = BankCard(
        id = id,
        userId = userId,
        accountId = accountId,
        cardNumber = cardNumber,
        cardHolderName = cardHolderName,
        expiryDate = expiryDate,
        cvv = cvv,
        cardType = CardType.entries.firstOrNull { it.name == cardType } ?: CardType.NAPAS_DEBIT,
        isLocked = isLocked,
        isOnlinePaymentEnabled = isOnlinePaymentEnabled,
        isInternationalPaymentEnabled = isInternationalPaymentEnabled,
        dailyLimit = dailyLimit,
        startGradientHex = startGradientHex,
        endGradientHex = endGradientHex,
    )

    companion object {
        fun fromDomainModel(card: BankCard): BankCardEntity = BankCardEntity(
            id = card.id,
            userId = card.userId,
            accountId = card.accountId,
            cardNumber = card.cardNumber,
            cardHolderName = card.cardHolderName,
            expiryDate = card.expiryDate,
            cvv = card.cvv,
            cardType = card.cardType.name,
            isLocked = card.isLocked,
            isOnlinePaymentEnabled = card.isOnlinePaymentEnabled,
            isInternationalPaymentEnabled = card.isInternationalPaymentEnabled,
            dailyLimit = card.dailyLimit,
            startGradientHex = card.startGradientHex,
            endGradientHex = card.endGradientHex,
        )
    }
}
