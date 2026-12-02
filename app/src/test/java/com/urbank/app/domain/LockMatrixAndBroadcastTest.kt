package com.urbank.app.domain

import com.urbank.app.data.local.dao.AccountDao
import com.urbank.app.data.local.dao.BankCardDao
import com.urbank.app.data.local.entity.AccountEntity
import com.urbank.app.data.local.entity.BankCardEntity
import com.urbank.app.data.repository.DefaultCardRepository
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.model.CardType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class LockMatrixAndBroadcastTest {

    private fun makeCardEntity(
        id: Long = 1L,
        userId: Long = 1L,
        accountId: Long = 10L,
        isLocked: Boolean = false,
        isOnline: Boolean = true,
        isIntl: Boolean = true,
    ) = BankCardEntity(
        id = id,
        userId = userId,
        accountId = accountId,
        cardNumber = "4214990011223344",
        cardHolderName = "PHAM MINH QUAN",
        expiryDate = "12/29",
        cvv = "888",
        cardType = CardType.VISA_PLATINUM.name,
        isLocked = isLocked,
        isOnlinePaymentEnabled = isOnline,
        isInternationalPaymentEnabled = isIntl,
        dailyLimit = 50_000_000L,
        startGradientHex = 0xFF0F172AL,
        endGradientHex = 0xFF1E3A8AL,
    )

    private fun makeAccountEntity(
        id: Long = 10L,
        status: String = "ACTIVE",
    ) = AccountEntity(
        id = id,
        userId = 1L,
        accountNumber = "100123456789",
        accountType = AccountType.CHECKING,
        balance = 50_000_000L,
        currency = "VND",
        interestRate = 0.0,
        status = status,
        createdAt = 1000L,
    )

    @Test
    fun offlineOnlinePayment_blocksOnlineOnly_allowsPosAndAtm() = runTest {
        val repo = DefaultCardRepository(
            bankCardDao = FakeBankCardDao(listOf(makeCardEntity(isOnline = false, isLocked = false))),
            accountDao = FakeAccountDao(listOf(makeAccountEntity(status = "ACTIVE"))),
        )

        assertTrue(repo.checkOnlinePaymentAllowed(1L).isFailure)
        assertTrue(repo.checkPosOrAtmAllowed(1L, 10L).isSuccess)
    }

    @Test
    fun lockedCard_blocksOnlinePosAtmAndInternational() = runTest {
        val repo = DefaultCardRepository(
            bankCardDao = FakeBankCardDao(listOf(makeCardEntity(isLocked = true, isOnline = true, isIntl = true))),
            accountDao = FakeAccountDao(listOf(makeAccountEntity(status = "ACTIVE"))),
        )

        assertTrue(repo.checkOnlinePaymentAllowed(1L).isFailure)
        assertTrue(repo.checkPosOrAtmAllowed(1L, 10L).isFailure)
        assertTrue(repo.checkInternationalPaymentAllowed(1L).isFailure)
    }

    @Test
    fun lockedAccount_blocksAllLinkedCardChannels() = runTest {
        val repo = DefaultCardRepository(
            bankCardDao = FakeBankCardDao(listOf(makeCardEntity(isLocked = false, isOnline = true, isIntl = true))),
            accountDao = FakeAccountDao(listOf(makeAccountEntity(status = "LOCKED"))),
        )

        assertTrue(repo.checkOnlinePaymentAllowed(1L).isFailure)
        assertTrue(repo.checkPosOrAtmAllowed(1L, 10L).isFailure)
        assertTrue(repo.checkInternationalPaymentAllowed(1L).isFailure)
    }

    @Test
    fun internationalPaymentDisabled_blocksInternationalFlightCheck() = runTest {
        val repo = DefaultCardRepository(
            bankCardDao = FakeBankCardDao(listOf(makeCardEntity(isLocked = false, isOnline = true, isIntl = false))),
            accountDao = FakeAccountDao(listOf(makeAccountEntity(status = "ACTIVE"))),
        )

        assertTrue(repo.checkOnlinePaymentAllowed(1L).isSuccess)
        assertTrue(repo.checkInternationalPaymentAllowed(1L).isFailure)
    }

    @Test
    fun internationalCheck_skipsNapasAndUsesActiveVisaOrMastercard_andRejectsNapasOnly() = runTest {
        val napasCard = makeCardEntity(id = 1L, isLocked = false, isOnline = true, isIntl = false)
            .copy(cardType = CardType.NAPAS_DEBIT.name, cardNumber = "9704220188881234")
        val visaCard = makeCardEntity(id = 2L, isLocked = false, isOnline = true, isIntl = true)
            .copy(cardType = CardType.VISA_PLATINUM.name, cardNumber = "4532018899224321")
        val dao = FakeBankCardDao(listOf(napasCard, visaCard))
        val repo = DefaultCardRepository(
            bankCardDao = dao,
            accountDao = FakeAccountDao(listOf(makeAccountEntity(status = "ACTIVE"))),
        )
        repo.setSelectedCardForUser(1L, 1L)

        // Even when Napas card is selected, international payment resolves user's active Visa card
        assertTrue(repo.checkInternationalPaymentAllowed(1L).isSuccess)
        // Toggling international flag on Napas card is rejected
        assertTrue(repo.toggleInternationalPayment(1L).isFailure)
        // Issuing Visa Platinum & seeding new user works cleanly
        assertTrue(repo.issueInternationalCard(2L, 10L, "Nguyen Van B", CardType.VISA_PLATINUM).isSuccess)
        repo.seedDefaultsIfEmpty(99L)
        val seededForNewUser = dao.getByUserId(99L)
        assertTrue(seededForNewUser.any { it.cardType == CardType.NAPAS_DEBIT.name })
        assertTrue(seededForNewUser.any { it.cardType == CardType.VISA_PLATINUM.name })
    }

    private class FakeBankCardDao(initial: List<BankCardEntity>) : BankCardDao {
        private val flow = MutableStateFlow(initial)
        override fun observeByUserId(userId: Long): Flow<List<BankCardEntity>> =
            flow.map { it.filter { c -> c.userId == userId } }
        override suspend fun getByUserId(userId: Long): List<BankCardEntity> =
            flow.value.filter { it.userId == userId }
        override suspend fun getById(cardId: Long): BankCardEntity? =
            flow.value.firstOrNull { it.id == cardId }
        override suspend fun countByUserId(userId: Long): Int =
            flow.value.count { it.userId == userId }
        override suspend fun insert(card: BankCardEntity): Long {
            val nextId = if (card.id > 0L) card.id else ((flow.value.maxOfOrNull { it.id } ?: 0L) + 1L)
            flow.value = flow.value + card.copy(id = nextId)
            return nextId
        }
        override suspend fun insertAllIfAbsent(cards: List<BankCardEntity>): List<Long> {
            val ids = mutableListOf<Long>()
            for (card in cards) {
                val nextId = if (card.id > 0L) card.id else ((flow.value.maxOfOrNull { it.id } ?: 0L) + 1L)
                flow.value = flow.value + card.copy(id = nextId)
                ids.add(nextId)
            }
            return ids
        }
        override suspend fun update(card: BankCardEntity): Int {
            flow.value = flow.value.map { if (it.id == card.id) card else it }
            return 1
        }
        override suspend fun setAllLockedForUser(userId: Long, locked: Boolean): Int = 1
    }

    private class FakeAccountDao(private val initial: List<AccountEntity>) : AccountDao {
        override suspend fun insert(account: AccountEntity): Long = account.id
        override suspend fun upsert(account: AccountEntity) = Unit
        override suspend fun insertAll(accounts: List<AccountEntity>): List<Long> = accounts.map { it.id }
        override suspend fun getById(id: Long): AccountEntity? = initial.firstOrNull { it.id == id }
        override suspend fun getByAccountNumber(accountNumber: String): AccountEntity? =
            initial.firstOrNull { it.accountNumber == accountNumber }
        override fun getAccountsByUserId(userId: Long): Flow<List<AccountEntity>> =
            MutableStateFlow(initial.filter { it.userId == userId })
        override suspend fun getAccountsByUserIdSync(userId: Long): List<AccountEntity> =
            initial.filter { it.userId == userId }
        override fun getAll(): Flow<List<AccountEntity>> = MutableStateFlow(initial)
        override suspend fun count(): Int = initial.size
        override suspend fun update(account: AccountEntity): Int = 1
        override suspend fun credit(accountId: Long, amount: Long): Int = 1
        override suspend fun conditionalDebit(accountId: Long, amount: Long): Int = 1
    }
}
