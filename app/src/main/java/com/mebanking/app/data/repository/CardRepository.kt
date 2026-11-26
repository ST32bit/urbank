package com.mebanking.app.data.repository

import com.mebanking.app.domain.model.BankCard
import com.mebanking.app.domain.model.CardSkin
import com.mebanking.app.domain.model.CardType
import com.mebanking.app.domain.model.DomainError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.Random

interface CardRepository {
    fun observeCardsByUserId(userId: Long): Flow<List<BankCard>>
    suspend fun toggleCardLock(cardId: Long): Result<Boolean>
    suspend fun toggleOnlinePayment(cardId: Long): Result<Boolean>
    suspend fun toggleInternationalPayment(cardId: Long): Result<Boolean>
    suspend fun updateDailyLimit(cardId: Long, newLimit: Long): Result<Unit>
    suspend fun updateCardSkin(cardId: Long, skin: CardSkin): Result<Unit>
    suspend fun issueVirtualCard(userId: Long, accountId: Long, holderName: String): Result<BankCard>
    suspend fun lockAllCardsForUser(userId: Long): Result<Int> = Result.success(0)
    suspend fun unlockAllCardsForUser(userId: Long): Result<Int> = Result.success(0)
}

class DefaultCardRepository : CardRepository {

    private val _cards = MutableStateFlow<List<BankCard>>(seedCards())
    val cards: Flow<List<BankCard>> = _cards.asStateFlow()

    override fun observeCardsByUserId(userId: Long): Flow<List<BankCard>> {
        return _cards.map { list -> list.filter { it.userId == userId } }
    }

    override suspend fun toggleCardLock(cardId: Long): Result<Boolean> {
        var updatedStatus: Boolean? = null
        _cards.update { list ->
            list.map { card ->
                if (card.id == cardId) {
                    val next = !card.isLocked
                    updatedStatus = next
                    card.copy(isLocked = next)
                } else card
            }
        }
        return updatedStatus?.let { Result.success(it) }
            ?: Result.failure(DomainError.NotFound("Không tìm thấy thông tin thẻ"))
    }

    override suspend fun toggleOnlinePayment(cardId: Long): Result<Boolean> {
        var updatedStatus: Boolean? = null
        _cards.update { list ->
            list.map { card ->
                if (card.id == cardId) {
                    val next = !card.isOnlinePaymentEnabled
                    updatedStatus = next
                    card.copy(isOnlinePaymentEnabled = next)
                } else card
            }
        }
        return updatedStatus?.let { Result.success(it) }
            ?: Result.failure(DomainError.NotFound("Không tìm thấy thông tin thẻ"))
    }

    override suspend fun toggleInternationalPayment(cardId: Long): Result<Boolean> {
        var updatedStatus: Boolean? = null
        _cards.update { list ->
            list.map { card ->
                if (card.id == cardId) {
                    val next = !card.isInternationalPaymentEnabled
                    updatedStatus = next
                    card.copy(isInternationalPaymentEnabled = next)
                } else card
            }
        }
        return updatedStatus?.let { Result.success(it) }
            ?: Result.failure(DomainError.NotFound("Không tìm thấy thông tin thẻ"))
    }

    override suspend fun updateDailyLimit(cardId: Long, newLimit: Long): Result<Unit> {
        if (newLimit < 1_000_000L || newLimit > 500_000_000L) {
            return Result.failure(DomainError.InvalidData("Hạn mức phải từ 1.000.000đ đến 500.000.000đ"))
        }
        var found = false
        _cards.update { list ->
            list.map { card ->
                if (card.id == cardId) {
                    found = true
                    card.copy(dailyLimit = newLimit)
                } else card
            }
        }
        return if (found) Result.success(Unit)
        else Result.failure(DomainError.NotFound("Không tìm thấy thẻ"))
    }

    override suspend fun updateCardSkin(cardId: Long, skin: CardSkin): Result<Unit> {
        var found = false
        _cards.update { list ->
            list.map { card ->
                if (card.id == cardId) {
                    found = true
                    card.copy(
                        startGradientHex = skin.startGradientHex,
                        endGradientHex = skin.endGradientHex,
                    )
                } else card
            }
        }
        return if (found) Result.success(Unit)
        else Result.failure(DomainError.NotFound("Không tìm thấy thẻ"))
    }

    override suspend fun issueVirtualCard(
        userId: Long,
        accountId: Long,
        holderName: String,
    ): Result<BankCard> {
        val random = Random()
        val randomDigits = String.format("%04d %04d", random.nextInt(10000), random.nextInt(10000))
        val newCard = BankCard(
            id = System.currentTimeMillis(),
            userId = userId,
            accountId = accountId,
            cardNumber = "5300 8822 $randomDigits",
            cardHolderName = holderName.uppercase().ifBlank { "NGUYEN VAN KHACH" },
            expiryDate = "12/31",
            cvv = String.format("%03d", random.nextInt(900) + 100),
            cardType = CardType.MASTERCARD_VIRTUAL,
            isLocked = false,
            isOnlinePaymentEnabled = true,
            isInternationalPaymentEnabled = true,
            dailyLimit = 20_000_000L,
            startGradientHex = 0xFF4338CAL,
            endGradientHex = 0xFF6D28D9L,
        )
        _cards.update { it + newCard }
        return Result.success(newCard)
    }

    override suspend fun lockAllCardsForUser(userId: Long): Result<Int> {
        var lockedCount = 0
        _cards.update { list ->
            list.map { card ->
                if (card.userId == userId) {
                    lockedCount++
                    card.copy(isLocked = true)
                } else card
            }
        }
        return Result.success(lockedCount)
    }

    override suspend fun unlockAllCardsForUser(userId: Long): Result<Int> {
        var unlockedCount = 0
        _cards.update { list ->
            list.map { card ->
                if (card.userId == userId) {
                    unlockedCount++
                    card.copy(isLocked = false)
                } else card
            }
        }
        return Result.success(unlockedCount)
    }

    private companion object {
        fun seedCards(): List<BankCard> {
            return listOf(
                BankCard(
                    id = 101L,
                    userId = 1L, // Customer 1
                    accountId = 1L,
                    cardNumber = "9704 2201 8888 1234",
                    cardHolderName = "NGUYEN VAN KHACH",
                    expiryDate = "08/29",
                    cvv = "886",
                    cardType = CardType.NAPAS_DEBIT,
                    isLocked = false,
                    isOnlinePaymentEnabled = true,
                    isInternationalPaymentEnabled = false,
                    dailyLimit = 50_000_000L,
                    startGradientHex = 0xFF0B1228L,
                    endGradientHex = 0xFF5B5FE9L,
                ),
                BankCard(
                    id = 102L,
                    userId = 1L, // Customer 1
                    accountId = 1L,
                    cardNumber = "4532 0188 9922 4321",
                    cardHolderName = "NGUYEN VAN KHACH",
                    expiryDate = "11/30",
                    cvv = "359",
                    cardType = CardType.VISA_PLATINUM,
                    isLocked = false,
                    isOnlinePaymentEnabled = true,
                    isInternationalPaymentEnabled = true,
                    dailyLimit = 100_000_000L,
                    startGradientHex = 0xFF1E293BL,
                    endGradientHex = 0xFF475569L,
                ),
            )
        }
    }
}
