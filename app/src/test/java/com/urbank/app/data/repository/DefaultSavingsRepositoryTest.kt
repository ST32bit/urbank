package com.urbank.app.data.repository

import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.model.BankNotification
import com.urbank.app.domain.model.DomainError
import com.urbank.app.domain.model.RolloverOption
import com.urbank.app.domain.model.TermDepositStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DefaultSavingsRepositoryTest {

    private lateinit var accountRepo: FakeAccountRepository
    private lateinit var notificationRepo: FakeNotificationRepository
    private lateinit var repository: DefaultSavingsRepository

    private val initialAccount = Account(
        id = 1L,
        userId = 1L,
        accountNumber = "1000000001",
        accountType = AccountType.CHECKING,
        balance = 50_000_000L,
        status = "ACTIVE",
    )

    @Before
    fun setUp() {
        accountRepo = FakeAccountRepository(listOf(initialAccount))
        notificationRepo = FakeNotificationRepository()
        repository = DefaultSavingsRepository(accountRepo, notificationRepo)
    }

    @Test
    fun observeSavingsGoals_returnsSeededGoalsForUser() = runTest {
        val goals = repository.observeSavingsGoals(1L).first()
        assertTrue(goals.isNotEmpty())
    }

    @Test
    fun createSavingsGoal_withValidData_addsGoal() = runTest {
        val result = repository.createSavingsGoal(
            userId = 1L,
            name = "Mua xe SH",
            targetAmount = 80_000_000L,
            targetDate = System.currentTimeMillis() + 1000000L,
            categoryIcon = "🛵",
        )
        assertTrue(result.isSuccess)
        val created = result.getOrNull()
        assertNotNull(created)
        assertEquals("Mua xe SH", created!!.name)

        val goals = repository.observeSavingsGoals(1L).first()
        assertTrue(goals.any { it.name == "Mua xe SH" })
    }

    @Test
    fun createSavingsGoal_withZeroOrNegativeTarget_fails() = runTest {
        val result = repository.createSavingsGoal(
            userId = 1L,
            name = "Lỗi",
            targetAmount = 0L,
            targetDate = System.currentTimeMillis(),
            categoryIcon = "❌",
        )
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is DomainError.InvalidData)
    }

    @Test
    fun depositToGoal_deductsFromAccountAndAddsNotification() = runTest {
        val goals = repository.observeSavingsGoals(1L).first()
        val targetGoal = goals.first()
        val initialGoalAmt = targetGoal.currentAmount

        val result = repository.depositToGoal(targetGoal.id, 1L, 5_000_000L)
        assertTrue(result.isSuccess)

        // Account balance deducted
        val updatedAccount = accountRepo.getAccountById(1L)
        assertEquals(45_000_000L, updatedAccount!!.balance)

        // Goal current amount increased
        val updatedGoal = repository.observeSavingsGoals(1L).first().first { it.id == targetGoal.id }
        assertEquals(initialGoalAmt + 5_000_000L, updatedGoal.currentAmount)

        // Notification added
        val notifications = notificationRepo.observeNotifications(1L).first()
        assertTrue(notifications.any { it.message.contains(targetGoal.name) })
    }

    @Test
    fun depositToGoal_withInsufficientFunds_fails() = runTest {
        val goals = repository.observeSavingsGoals(1L).first()
        val targetGoal = goals.first()

        val result = repository.depositToGoal(targetGoal.id, 1L, 100_000_000L)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is DomainError.InsufficientFunds)
    }

    @Test
    fun withdrawFromGoal_creditsAccountAndUpdatesGoal() = runTest {
        val goals = repository.observeSavingsGoals(1L).first()
        val targetGoal = goals.first()
        val initialGoalAmt = targetGoal.currentAmount

        val result = repository.withdrawFromGoal(targetGoal.id, 1L, 2_000_000L)
        assertTrue(result.isSuccess)

        // Account balance credited
        val updatedAccount = accountRepo.getAccountById(1L)
        assertEquals(52_000_000L, updatedAccount!!.balance)

        // Goal amount deducted
        val updatedGoal = repository.observeSavingsGoals(1L).first().first { it.id == targetGoal.id }
        assertEquals(initialGoalAmt - 2_000_000L, updatedGoal.currentAmount)
    }

    @Test
    fun openTermDeposit_deductsPrincipalAndCreatesDeposit() = runTest {
        val result = repository.openTermDeposit(
            userId = 1L,
            sourceAccountId = 1L,
            principalAmount = 20_000_000L,
            termMonths = 12,
            rolloverOption = RolloverOption.PRINCIPAL_AND_INTEREST,
        )
        assertTrue(result.isSuccess)
        val deposit = result.getOrNull()
        assertNotNull(deposit)
        assertEquals(20_000_000L, deposit!!.principalAmount)
        assertEquals(6.5, deposit.interestRate, 0.01)

        val updatedAccount = accountRepo.getAccountById(1L)
        assertEquals(30_000_000L, updatedAccount!!.balance)
    }

    @Test
    fun settleTermDeposit_creditsPrincipalPlusEarlyDemandInterest() = runTest {
        val deposits = repository.observeTermDeposits(1L).first()
        val targetDeposit = deposits.first()
        val now = System.currentTimeMillis()
        val elapsedDays = ((now - targetDeposit.startDate) / 86_400_000L).coerceAtLeast(1L)
        val expectedInterest = if (now < targetDeposit.maturityDate) {
            (targetDeposit.principalAmount * 0.002 * elapsedDays / 365.0).toLong()
        } else {
            targetDeposit.projectedInterestAtMaturity
        }
        val expectedPayout = targetDeposit.principalAmount + expectedInterest

        val result = repository.settleTermDeposit(targetDeposit.id, 1L)
        assertTrue(result.isSuccess)

        val updatedAccount = accountRepo.getAccountById(1L)
        assertEquals(50_000_000L + expectedPayout, updatedAccount!!.balance)

        val updatedDeposit = repository.observeTermDeposits(1L).first().first { it.id == targetDeposit.id }
        assertEquals(TermDepositStatus.SETTLED, updatedDeposit.status)
    }

    // --- Fake doubles ---

    private class FakeAccountRepository(
        accounts: List<Account>,
    ) : AccountRepository {
        private val _accounts = MutableStateFlow(accounts)

        override fun observeAccountsByUserId(userId: Long): Flow<List<Account>> =
            _accounts.map { it.filter { acc -> acc.userId == userId } }

        override fun observeAllAccounts(): Flow<List<Account>> = _accounts.asStateFlow()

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
        override suspend fun getAccounts(): List<com.urbank.app.data.model.Account> = emptyList()
        override suspend fun getAccount(id: String): com.urbank.app.data.model.Account = throw NotImplementedError()
    }

    private class FakeNotificationRepository : NotificationRepository {
        private val _notifications = MutableStateFlow<List<BankNotification>>(emptyList())

        override fun observeNotifications(userId: Long): Flow<List<BankNotification>> =
            _notifications.map { list -> list.filter { it.userId == userId } }

        override fun observeUnreadCount(userId: Long): Flow<Int> =
            _notifications.map { list -> list.count { it.userId == userId && !it.isRead } }

        override suspend fun markAsRead(notificationId: Long) {
            _notifications.update { list -> list.map { if (it.id == notificationId) it.copy(isRead = true) else it } }
        }

        override suspend fun markAllAsRead(userId: Long) {
            _notifications.update { list -> list.map { if (it.userId == userId) it.copy(isRead = true) else it } }
        }

        override suspend fun addNotification(notification: BankNotification) {
            _notifications.update { listOf(notification) + it }
        }
    }
}
