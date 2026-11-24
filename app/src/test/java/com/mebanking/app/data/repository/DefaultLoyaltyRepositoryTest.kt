package com.mebanking.app.data.repository

import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.BankNotification
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.model.LoyaltyTier
import com.mebanking.app.domain.model.NotificationType
import com.mebanking.app.domain.model.RewardCategory
import com.mebanking.app.domain.model.VoucherStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DefaultLoyaltyRepositoryTest {

    private lateinit var fakeAccountRepo: FakeAccountRepository
    private lateinit var fakeNotificationRepo: FakeNotificationRepository
    private lateinit var repository: DefaultLoyaltyRepository

    private val testAccount = Account(
        id = 1L,
        userId = 1L,
        accountNumber = "1000000001",
        accountType = AccountType.CHECKING,
        balance = 5_000_000L,
        status = "ACTIVE",
    )

    @Before
    fun setUp() {
        fakeAccountRepo = FakeAccountRepository(listOf(testAccount))
        fakeNotificationRepo = FakeNotificationRepository()
        repository = DefaultLoyaltyRepository(
            accountRepository = fakeAccountRepo,
            notificationRepository = fakeNotificationRepo,
        )
    }

    @Test
    fun observeProfile_returnsInitialSilverProfile() = runTest {
        val profile = repository.observeProfile(1L).first()
        assertEquals(3_850, profile.pointsBalance)
        assertEquals(3_850, profile.totalPointsEarned)
        assertEquals(LoyaltyTier.SILVER, profile.tier)
        // Cần 5000 - 3850 = 1150 điểm để lên GOLD
        assertEquals(1_150, profile.pointsToNextTier)
    }

    @Test
    fun earnPoints_appliesTierMultiplierAndRecordsTransaction() = runTest {
        // Hạng SILVER có multiplier = 1.2. 100 điểm * 1.2 = 120 điểm
        val result = repository.earnPoints(1L, 100, "Thanh toán hóa đơn tiền điện")
        assertTrue(result.isSuccess)
        assertEquals(120, result.getOrNull())

        val profile = repository.observeProfile(1L).first()
        assertEquals(3_850 + 120, profile.pointsBalance)
        assertEquals(3_850 + 120, profile.totalPointsEarned)

        val txs = repository.observePointTransactions(1L).first()
        val latestTx = txs.first()
        assertEquals(120, latestTx.points)
        assertEquals("Thanh toán hóa đơn tiền điện", latestTx.description)
    }

    @Test
    fun earnPoints_upgradesTierWhenReachingMinPoints() = runTest {
        // Cần 1150 điểm để đạt 5000 điểm (GOLD). Base 1000 * 1.2 = 1200 -> total = 5050 -> GOLD
        val result = repository.earnPoints(1L, 1_000, "Mở sổ tiết kiệm lớn")
        assertTrue(result.isSuccess)

        val profile = repository.observeProfile(1L).first()
        assertEquals(LoyaltyTier.GOLD, profile.tier)
    }

    @Test
    fun redeemVoucher_failsWhenInsufficientPoints() = runTest {
        // Profile có 3850 điểm, thử đổi voucher cần nhiều hơn (ví dụ điểm cần > balance)
        // Giả sử trừ điểm hết rồi đổi tiếp
        repository.earnPoints(1L, -3_500, "Giảm điểm thử nghiệm")

        // Voucher Shopee cần 850 điểm
        val result = repository.redeemVoucher(1L, "v-shp-100k")
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is DomainError.InvalidData)
    }

    @Test
    fun redeemVoucher_success_deductsPointsAndCreatesVoucher() = runTest {
        // Highlands coffee cần 250 điểm
        val result = repository.redeemVoucher(1L, "v-hl-30k")
        assertTrue(result.isSuccess)
        val voucher = result.getOrNull()
        assertNotNull(voucher)
        assertEquals("v-hl-30k", voucher!!.voucherId)
        assertTrue(voucher.code.startsWith("ME-"))
        assertEquals(VoucherStatus.ACTIVE, voucher.status)

        val profile = repository.observeProfile(1L).first()
        assertEquals(3_850 - 250, profile.pointsBalance)

        val redeemedList = repository.observeRedeemedVouchers(1L).first()
        assertTrue(redeemedList.any { it.id == voucher.id })

        val notifs = fakeNotificationRepo.observeNotifications(1L).first()
        assertTrue(notifs.any { it.type == NotificationType.PROMOTION })
    }

    @Test
    fun redeemVoucher_cashback_creditsAccountAndSendsNotification() = runTest {
        // v-cash-50k cần 480 điểm, hoàn 50.000đ
        val result = repository.redeemVoucher(1L, "v-cash-50k", targetAccountId = 1L)
        assertTrue(result.isSuccess)

        val updatedAccount = fakeAccountRepo.getAccountById(1L)
        assertNotNull(updatedAccount)
        // 5.000.000 + 50.000 = 5.050.000
        assertEquals(5_050_000L, updatedAccount!!.balance)

        val notifs = fakeNotificationRepo.observeNotifications(1L).first()
        assertTrue(notifs.any { it.type == NotificationType.BALANCE_FLUCTUATION })
    }

    @Test
    fun markVoucherUsed_updatesStatusToUsed() = runTest {
        val result = repository.redeemVoucher(1L, "v-hl-30k")
        val voucher = result.getOrNull()!!

        val markResult = repository.markVoucherUsed(voucher.id)
        assertTrue(markResult.isSuccess)

        val redeemed = repository.observeRedeemedVouchers(1L).first()
        val updated = redeemed.first { it.id == voucher.id }
        assertEquals(VoucherStatus.USED, updated.status)
    }

    // --- Fake doubles ---

    private class FakeAccountRepository(
        accounts: List<Account>,
    ) : AccountRepository {
        private val _accounts = MutableStateFlow(accounts)

        override fun observeAccountsByUserId(userId: Long): Flow<List<Account>> =
            _accounts.map { it.filter { acc -> acc.userId == userId } }

        override fun observeAllAccounts(): Flow<List<Account>> = _accounts

        override suspend fun getAccountById(id: Long): Account? =
            _accounts.value.firstOrNull { it.id == id }

        override suspend fun getAccountByNumber(accountNumber: String): Account? =
            _accounts.value.firstOrNull { it.accountNumber == accountNumber }

        override suspend fun getAccountsByUserIdSync(userId: Long): List<Account> =
            _accounts.value.filter { it.userId == userId }

        override suspend fun getAllAccountsSync(): List<Account> = _accounts.value

        override suspend fun createAccount(account: Account): Long {
            _accounts.update { it + account }
            return account.id
        }

        override suspend fun updateAccount(account: Account): Int {
            _accounts.update { list -> list.map { if (it.id == account.id) account else it } }
            return 1
        }

        override suspend fun count(): Int = _accounts.value.size
        override suspend fun getAccounts(): List<com.mebanking.app.data.model.Account> = emptyList()
        override suspend fun getAccount(id: String): com.mebanking.app.data.model.Account =
            throw NotImplementedError()
    }

    private class FakeNotificationRepository : NotificationRepository {
        private val _notifications = MutableStateFlow<List<BankNotification>>(emptyList())

        override fun observeNotifications(userId: Long): Flow<List<BankNotification>> =
            _notifications.map { list -> list.filter { it.userId == userId } }

        override fun observeUnreadCount(userId: Long): Flow<Int> =
            _notifications.map { list -> list.count { it.userId == userId && !it.isRead } }

        override suspend fun addNotification(notification: BankNotification) {
            _notifications.update { listOf(notification) + it }
        }

        override suspend fun markAsRead(notificationId: Long) {
            _notifications.update { list ->
                list.map { if (it.id == notificationId) it.copy(isRead = true) else it }
            }
        }

        override suspend fun markAllAsRead(userId: Long) {
            _notifications.update { list ->
                list.map { if (it.userId == userId) it.copy(isRead = true) else it }
            }
        }
    }
}
