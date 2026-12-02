package com.urbank.app.data.repository

import com.urbank.app.domain.model.BankCard
import com.urbank.app.domain.model.CardSkin
import com.urbank.app.domain.model.CardType
import com.urbank.app.domain.model.DomainError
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
    suspend fun issueInternationalCard(
        userId: Long,
        accountId: Long,
        holderName: String,
        cardType: CardType = CardType.VISA_PLATINUM,
    ): Result<BankCard> = issueVirtualCard(userId, accountId, holderName)
    suspend fun lockAllCardsForUser(userId: Long): Result<Int> = Result.success(0)
    suspend fun unlockAllCardsForUser(userId: Long): Result<Int> = Result.success(0)
    suspend fun seedDefaultsIfEmpty(userId: Long = 1L) {}
    fun setSelectedCardForUser(userId: Long, cardId: Long) {}
    suspend fun checkOnlinePaymentAllowed(userId: Long): Result<Unit> = Result.success(Unit)
    suspend fun checkInternationalPaymentAllowed(userId: Long): Result<Unit> = Result.success(Unit)
    suspend fun checkPosOrAtmAllowed(userId: Long, accountId: Long? = null): Result<Unit> = Result.success(Unit)
}

class DefaultCardRepository(
    private val bankCardDao: com.urbank.app.data.local.dao.BankCardDao? = null,
    private val notificationRepository: NotificationRepository? = null,
    private val cloudSyncService: com.urbank.app.data.remote.FirebaseCloudSyncService? = null,
    private val accountDao: com.urbank.app.data.local.dao.AccountDao? = null,
    private val userDao: com.urbank.app.data.local.dao.UserDao? = null,
) : CardRepository {

    private val _selectedCardIdByUser = MutableStateFlow<Map<Long, Long>>(emptyMap())

    private val _cards = MutableStateFlow<List<BankCard>>(seedCards())
    val cards: Flow<List<BankCard>> = _cards.asStateFlow()

    override fun observeCardsByUserId(userId: Long): Flow<List<BankCard>> {
        if (bankCardDao != null) {
            return bankCardDao.observeByUserId(userId).map { list -> list.map { it.toDomainModel() } }
        }
        return _cards.map { list -> list.filter { it.userId == userId } }
    }

    override suspend fun toggleCardLock(cardId: Long): Result<Boolean> {
        if (bankCardDao != null) {
            val existing = bankCardDao.getById(cardId)
                ?: return Result.failure(DomainError.NotFound("Không tìm thấy thông tin thẻ"))
            val next = !existing.isLocked
            val updated = existing.copy(isLocked = next)
            bankCardDao.update(updated)
            cloudSyncService?.pushCardAsync(updated)
            notificationRepository?.addNotification(
                com.urbank.app.domain.model.BankNotification(
                    userId = existing.userId,
                    title = if (next) "🔒 Đã khóa thẻ tạm thời" else "🔓 Đã mở khóa thẻ",
                    message = "Thẻ ${existing.toDomainModel().maskedNumber} đã được ${if (next) "tạm khóa" else "mở khóa lại"} thành công.",
                    type = com.urbank.app.domain.model.NotificationType.SECURITY,
                ),
            )
            return Result.success(next)
        }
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
        if (bankCardDao != null) {
            val existing = bankCardDao.getById(cardId)
                ?: return Result.failure(DomainError.NotFound("Không tìm thấy thông tin thẻ"))
            val next = !existing.isOnlinePaymentEnabled
            val updated = existing.copy(isOnlinePaymentEnabled = next)
            bankCardDao.update(updated)
            cloudSyncService?.pushCardAsync(updated)
            return Result.success(next)
        }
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
        if (bankCardDao != null) {
            val existing = bankCardDao.getById(cardId)
                ?: return Result.failure(DomainError.NotFound("Không tìm thấy thông tin thẻ"))
            if (!existing.toDomainModel().cardType.supportsInternational) {
                return Result.failure(
                    DomainError.InvalidData("Thẻ nội địa Napas không hỗ trợ thanh toán quốc tế. Vui lòng dùng thẻ Visa hoặc Mastercard."),
                )
            }
            val next = !existing.isInternationalPaymentEnabled
            val updated = existing.copy(isInternationalPaymentEnabled = next)
            bankCardDao.update(updated)
            cloudSyncService?.pushCardAsync(updated)
            return Result.success(next)
        }
        val targetInMemory = _cards.value.firstOrNull { it.id == cardId }
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy thông tin thẻ"))
        if (!targetInMemory.cardType.supportsInternational) {
            return Result.failure(
                DomainError.InvalidData("Thẻ nội địa Napas không hỗ trợ thanh toán quốc tế. Vui lòng dùng thẻ Visa hoặc Mastercard."),
            )
        }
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
            return Result.failure(DomainError.InvalidData("Hạn mức phải từ 1.000.000 ₫ đến 500.000.000 ₫"))
        }
        if (bankCardDao != null) {
            val existing = bankCardDao.getById(cardId)
                ?: return Result.failure(DomainError.NotFound("Không tìm thấy thẻ"))
            bankCardDao.update(existing.copy(dailyLimit = newLimit))
            return Result.success(Unit)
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
        if (bankCardDao != null) {
            val existing = bankCardDao.getById(cardId)
                ?: return Result.failure(DomainError.NotFound("Không tìm thấy thẻ"))
            val updated = existing.copy(
                startGradientHex = skin.startGradientHex,
                endGradientHex = skin.endGradientHex,
            )
            bankCardDao.update(updated)
            cloudSyncService?.pushCardAsync(updated)
            return Result.success(Unit)
        }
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
    ): Result<BankCard> = issueInternationalCard(
        userId = userId,
        accountId = accountId,
        holderName = holderName,
        cardType = CardType.MASTERCARD_VIRTUAL,
    )

    override suspend fun issueInternationalCard(
        userId: Long,
        accountId: Long,
        holderName: String,
        cardType: CardType,
    ): Result<BankCard> {
        val random = Random()
        val normalizedType = if (cardType.supportsInternational) cardType else CardType.VISA_PLATINUM
        val randomMid = String.format("%04d %04d", random.nextInt(10000), random.nextInt(10000))
        val cardNum = when (normalizedType) {
            CardType.VISA_PLATINUM -> "4532 89${random.nextInt(90) + 10} $randomMid"
            else -> "5300 8822 $randomMid"
        }
        val (startHex, endHex, limitVnd) = when (normalizedType) {
            CardType.VISA_PLATINUM -> Triple(0xFF0F172AL, 0xFF334155L, 100_000_000L)
            else -> Triple(0xFF4338CAL, 0xFF6D28D9L, 50_000_000L)
        }
        val newCard = BankCard(
            id = System.currentTimeMillis(),
            userId = userId,
            accountId = accountId,
            cardNumber = cardNum,
            cardHolderName = holderName.uppercase().ifBlank { "URBANK CUSTOMER" },
            expiryDate = "12/31",
            cvv = String.format("%03d", random.nextInt(900) + 100),
            cardType = normalizedType,
            isLocked = false,
            isOnlinePaymentEnabled = true,
            isInternationalPaymentEnabled = true,
            dailyLimit = limitVnd,
            startGradientHex = startHex,
            endGradientHex = endHex,
        )
        val typeLabel = if (normalizedType == CardType.VISA_PLATINUM) "Visa Platinum Quốc tế" else "Mastercard Quốc tế"
        if (bankCardDao != null) {
            val insertedId = bankCardDao.insert(
                com.urbank.app.data.local.entity.BankCardEntity.fromDomainModel(newCard.copy(id = 0L)),
            )
            val savedCard = newCard.copy(id = insertedId)
            cloudSyncService?.pushCardAsync(
                com.urbank.app.data.local.entity.BankCardEntity.fromDomainModel(savedCard),
            )
            notificationRepository?.addNotification(
                com.urbank.app.domain.model.BankNotification(
                    userId = userId,
                    title = "💳 Phát hành thẻ $typeLabel thành công",
                    message = "Tài khoản thẻ $typeLabel ${savedCard.maskedNumber} đã sẵn sàng thanh toán trực tuyến và quốc tế.",
                    type = com.urbank.app.domain.model.NotificationType.SYSTEM,
                ),
            )
            return Result.success(savedCard)
        }
        _cards.update { it + newCard }
        return Result.success(newCard)
    }

    override suspend fun lockAllCardsForUser(userId: Long): Result<Int> {
        if (bankCardDao != null) {
            return Result.success(bankCardDao.setAllLockedForUser(userId, true))
        }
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
        if (bankCardDao != null) {
            return Result.success(bankCardDao.setAllLockedForUser(userId, false))
        }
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

    override fun setSelectedCardForUser(userId: Long, cardId: Long) {
        _selectedCardIdByUser.update { it + (userId to cardId) }
    }

    private suspend fun checkLinkedAccountActive(card: BankCard): Result<Unit>? {
        val dao = accountDao ?: return null
        val linkedAccount = dao.getById(card.accountId) ?: return null
        if (linkedAccount.status != "ACTIVE") {
            return Result.failure(
                DomainError.AccountInactive(
                    "Tài khoản liên kết với thẻ ${card.maskedNumber} đang bị khóa. Mọi giao dịch qua thẻ tạm thời bị gián đoạn.",
                ),
            )
        }
        return null
    }

    override suspend fun checkOnlinePaymentAllowed(userId: Long): Result<Unit> {
        val cards = if (bankCardDao != null) {
            bankCardDao.getByUserId(userId).map { it.toDomainModel() }
        } else {
            _cards.value.filter { it.userId == userId }
        }
        if (cards.isEmpty()) return Result.success(Unit)
        val selectedId = _selectedCardIdByUser.value[userId]
        val activeCard = cards.firstOrNull { it.id == selectedId } ?: cards.first()
        checkLinkedAccountActive(activeCard)?.let { return it }
        if (activeCard.isLocked) {
            return Result.failure(
                DomainError.InvalidData("Thẻ ${activeCard.maskedNumber} đang tạm khóa. Vui lòng mở khóa thẻ trước khi thanh toán trực tuyến."),
            )
        }
        if (!activeCard.isOnlinePaymentEnabled) {
            return Result.failure(
                DomainError.InvalidData("Tính năng Thanh toán trực tuyến trên thẻ ${activeCard.maskedNumber} đang tắt. Vui lòng bật trong Quản lý thẻ."),
            )
        }
        return Result.success(Unit)
    }

    override suspend fun checkInternationalPaymentAllowed(userId: Long): Result<Unit> {
        val cards = if (bankCardDao != null) {
            bankCardDao.getByUserId(userId).map { it.toDomainModel() }
        } else {
            _cards.value.filter { it.userId == userId }
        }
        if (cards.isEmpty()) return Result.success(Unit)
        val intlCards = cards.filter { it.cardType.supportsInternational }
        if (intlCards.isEmpty()) {
            return Result.failure(
                DomainError.InvalidData("Chưa có tài khoản thẻ quốc tế (Visa / Mastercard). Vui lòng mở thẻ quốc tế trong Quản lý thẻ."),
            )
        }
        val selectedId = _selectedCardIdByUser.value[userId]
        val targetCard = intlCards.firstOrNull { it.id == selectedId }
            ?: intlCards.firstOrNull { !it.isLocked && it.isOnlinePaymentEnabled && it.isInternationalPaymentEnabled }
            ?: intlCards.first()
        checkLinkedAccountActive(targetCard)?.let { return it }
        if (targetCard.isLocked) {
            return Result.failure(
                DomainError.InvalidData("Thẻ ${targetCard.maskedNumber} đang tạm khóa. Vui lòng mở khóa để thanh toán quốc tế."),
            )
        }
        if (!targetCard.isOnlinePaymentEnabled) {
            return Result.failure(
                DomainError.InvalidData("Thanh toán trực tuyến trên thẻ quốc tế ${targetCard.maskedNumber} đang tắt. Vui lòng bật trong Quản lý thẻ."),
            )
        }
        if (!targetCard.isInternationalPaymentEnabled) {
            return Result.failure(
                DomainError.InvalidData("Thanh toán quốc tế trên thẻ ${targetCard.maskedNumber} đang tắt. Vui lòng bật trong Quản lý thẻ."),
            )
        }
        return Result.success(Unit)
    }

    override suspend fun checkPosOrAtmAllowed(userId: Long, accountId: Long?): Result<Unit> {
        val cards = if (bankCardDao != null) {
            bankCardDao.getByUserId(userId).map { it.toDomainModel() }
        } else {
            _cards.value.filter { it.userId == userId }
        }
        if (cards.isEmpty()) return Result.success(Unit)
        val selectedId = _selectedCardIdByUser.value[userId]
        val targetCard = (accountId?.let { accId -> cards.firstOrNull { it.accountId == accId && it.id == selectedId } ?: cards.firstOrNull { it.accountId == accId } })
            ?: cards.firstOrNull { it.id == selectedId }
            ?: cards.first()
        checkLinkedAccountActive(targetCard)?.let { return it }
        if (targetCard.isLocked) {
            return Result.failure(
                DomainError.InvalidData("Thẻ ${targetCard.maskedNumber} đang bị khóa. Giao dịch POS/ATM bị từ chối (tài khoản ngân hàng vẫn chuyển khoản bình thường)."),
            )
        }
        return Result.success(Unit)
    }

    override suspend fun seedDefaultsIfEmpty(userId: Long) {
        if (bankCardDao != null && bankCardDao.countByUserId(userId) == 0) {
            val presetCards = seedCards().filter { it.userId == userId }
            val cardsToInsert = if (presetCards.isNotEmpty()) {
                presetCards
            } else {
                val userName = runCatching { userDao?.getById(userId)?.fullName }.getOrNull()
                    ?.trim()?.uppercase()?.ifBlank { "URBANK CUSTOMER" } ?: "URBANK CUSTOMER"
                val linkedAccId = runCatching {
                    val userAccounts = accountDao?.getAccountsByUserIdSync(userId).orEmpty()
                    (userAccounts.firstOrNull { it.accountType == com.urbank.app.domain.model.AccountType.CHECKING }
                        ?: userAccounts.firstOrNull())?.id
                }.getOrNull() ?: userId
                val random = Random()
                val nTail = String.format("%04d", 1000 + random.nextInt(9000))
                val vTail = String.format("%04d", 1000 + random.nextInt(9000))
                listOf(
                    BankCard(
                        id = 0L,
                        userId = userId,
                        accountId = linkedAccId,
                        cardNumber = "9704 2201 8888 $nTail",
                        cardHolderName = userName,
                        expiryDate = "08/29",
                        cvv = String.format("%03d", 100 + random.nextInt(900)),
                        cardType = CardType.NAPAS_DEBIT,
                        isLocked = false,
                        isOnlinePaymentEnabled = true,
                        isInternationalPaymentEnabled = false,
                        dailyLimit = 50_000_000L,
                        startGradientHex = 0xFF0F172AL,
                        endGradientHex = 0xFF1E3A8AL,
                    ),
                    BankCard(
                        id = 0L,
                        userId = userId,
                        accountId = linkedAccId,
                        cardNumber = "4532 0188 9922 $vTail",
                        cardHolderName = userName,
                        expiryDate = "11/30",
                        cvv = String.format("%03d", 100 + random.nextInt(900)),
                        cardType = CardType.VISA_PLATINUM,
                        isLocked = false,
                        isOnlinePaymentEnabled = true,
                        isInternationalPaymentEnabled = true,
                        dailyLimit = 100_000_000L,
                        startGradientHex = 0xFF0F172AL,
                        endGradientHex = 0xFF334155L,
                    ),
                )
            }
            bankCardDao.insertAllIfAbsent(
                cardsToInsert.map { com.urbank.app.data.local.entity.BankCardEntity.fromDomainModel(it) },
            )
        }
    }

    private companion object {
        fun seedCards(): List<BankCard> {
            return listOf(
                BankCard(
                    id = 101L,
                    userId = 1L, // Customer 1
                    accountId = 1L,
                    cardNumber = "9704 2201 8888 1234",
                    cardHolderName = "PHAM MINH QUAN",
                    expiryDate = "08/29",
                    cvv = "886",
                    cardType = CardType.NAPAS_DEBIT,
                    isLocked = false,
                    isOnlinePaymentEnabled = true,
                    isInternationalPaymentEnabled = false,
                    dailyLimit = 50_000_000L,
                    startGradientHex = 0xFF0F172AL,
                    endGradientHex = 0xFF1E3A8AL,
                ),
                BankCard(
                    id = 102L,
                    userId = 1L, // Customer 1
                    accountId = 1L,
                    cardNumber = "4532 0188 9922 4321",
                    cardHolderName = "PHAM MINH QUAN",
                    expiryDate = "11/30",
                    cvv = "359",
                    cardType = CardType.VISA_PLATINUM,
                    isLocked = false,
                    isOnlinePaymentEnabled = true,
                    isInternationalPaymentEnabled = true,
                    dailyLimit = 100_000_000L,
                    startGradientHex = 0xFF0F172AL,
                    endGradientHex = 0xFF334155L,
                ),
            )
        }
    }
}
