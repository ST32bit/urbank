package com.mebanking.app.domain.service

import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.TypedAccount
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.model.toTypedAccount
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AccountServiceTest {

    private lateinit var accountRepository: FakeAccountRepository
    private lateinit var accountService: AccountService

    private val customer1Session = UserSession(
        userId = 100L,
        username = "customer1",
        role = Role.CUSTOMER,
        fullName = "Nguyen Van A",
    )

    private val customer2Session = UserSession(
        userId = 200L,
        username = "customer2",
        role = Role.CUSTOMER,
        fullName = "Tran Van B",
    )

    private val officerSession = UserSession(
        userId = 999L,
        username = "officer1",
        role = Role.OFFICER,
        fullName = "Le Officer",
    )

    private val initialAccounts = listOf(
        Account(
            id = 1L,
            userId = 100L,
            accountNumber = "1001-CHK",
            accountType = AccountType.CHECKING,
            balance = 50_000_000L,
            currency = "VND",
            interestRate = 0.0,
        ),
        Account(
            id = 2L,
            userId = 100L,
            accountNumber = "1002-SAV",
            accountType = AccountType.SAVING,
            balance = 100_000_000L,
            currency = "VND",
            interestRate = 5.8,
        ),
        Account(
            id = 3L,
            userId = 100L,
            accountNumber = "1003-MTG",
            accountType = AccountType.MORTGAGE,
            balance = 0L,
            currency = "VND",
            interestRate = 8.5,
            loanAmount = 500_000_000L,
            monthlyPayment = 15_000_000L,
            payCycle = "MONTHLY",
        ),
        Account(
            id = 4L,
            userId = 200L,
            accountNumber = "2001-CHK",
            accountType = AccountType.CHECKING,
            balance = 20_000_000L,
            currency = "VND",
        ),
    )

    private class FakeAccountRepository(initial: List<Account>) : AccountRepository {
        private val list = initial.toMutableList()

        override fun observeAccountsByUserId(userId: Long): Flow<List<Account>> =
            flowOf(list.filter { it.userId == userId })

        override fun observeAllAccounts(): Flow<List<Account>> = flowOf(list.toList())

        override suspend fun getAccountById(id: Long): Account? =
            list.firstOrNull { it.id == id }

        override suspend fun getAccountByNumber(accountNumber: String): Account? =
            list.firstOrNull { it.accountNumber == accountNumber }

        override suspend fun getAccountsByUserIdSync(userId: Long): List<Account> =
            list.filter { it.userId == userId }

        override suspend fun getAllAccountsSync(): List<Account> = list.toList()

        override suspend fun createAccount(account: Account): Long {
            list.add(account)
            return account.id
        }

        override suspend fun updateAccount(account: Account): Int {
            val idx = list.indexOfFirst { it.id == account.id }
            return if (idx >= 0) {
                list[idx] = account
                1
            } else 0
        }

        override suspend fun count(): Int = list.size

        override suspend fun getAccounts(): List<com.mebanking.app.data.model.Account> = emptyList()

        override suspend fun getAccount(id: String): com.mebanking.app.data.model.Account =
            com.mebanking.app.data.model.Account("1", "test", "ACC", 0L, "VND")
    }

    @Before
    fun setUp() {
        accountRepository = FakeAccountRepository(initialAccounts)
        accountService = DefaultAccountService(accountRepository)
    }

    @Test
    fun observeAccounts_returnsAuthenticatedUserAccountsOnly() = runTest {
        val accounts = accountService.observeAccounts(customer1Session).first()
        assertEquals(3, accounts.size)
        assertTrue(accounts.all { it.userId == 100L })
    }

    @Test
    fun getAccountsForUser_returnsAccountsForRequestedUserId() = runTest {
        val accounts = accountService.getAccountsForUser(200L).first()
        assertEquals(1, accounts.size)
        assertEquals("2001-CHK", accounts[0].accountNumber)
    }

    @Test
    fun getAccountById_customerViewsOwnAccount_succeeds() = runTest {
        val result = accountService.getAccountById(1L, customer1Session)
        assertTrue(result.isSuccess)
        assertEquals(50_000_000L, result.getOrThrow().balance)
    }

    @Test
    fun getAccountById_customerViewsOthersAccount_failsWithForbidden() = runTest {
        val result = accountService.getAccountById(4L, customer1Session)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is DomainError.Forbidden)
    }

    @Test
    fun getAccountById_officerViewsAnyAccount_succeeds() = runTest {
        val result = accountService.getAccountById(4L, officerSession)
        assertTrue(result.isSuccess)
        assertEquals(20_000_000L, result.getOrThrow().balance)
    }

    @Test
    fun getAccountById_nonExistentAccount_failsWithNotFound() = runTest {
        val result = accountService.getAccountById(9999L, customer1Session)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is DomainError.NotFound)
    }

    @Test
    fun calculateMonthlySavingProfit_strictlyBlocksUnapprovedFormulaPerR4() = runTest {
        val result = accountService.calculateMonthlySavingProfit(2L, customer1Session)
        assertTrue("R4 invariant: Unapproved formula must be BLOCKED", result.isFailure)
        assertTrue(result.exceptionOrNull() is DomainError.UnapprovedFormula)
    }

    @Test
    fun calculateMonthlySavingProfit_customerCannotAccessOthersAccount() = runTest {
        val result = accountService.calculateMonthlySavingProfit(4L, customer1Session)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is DomainError.Forbidden)
    }

    @Test
    fun modifySavingInterestRate_officerSucceedsWithinAllowedBounds() = runTest {
        val result = accountService.modifySavingInterestRate(2L, 6.5, officerSession)
        assertTrue(result.isSuccess)
        val updated = result.getOrThrow()
        assertEquals(6.5, updated.interestRate, 0.001)

        // Verify persisted in DB
        val fromDb = accountRepository.getAccountById(2L)
        assertNotNull(fromDb)
        assertEquals(6.5, fromDb!!.interestRate, 0.001)
    }

    @Test
    fun modifySavingInterestRate_customerForbidden() = runTest {
        val result = accountService.modifySavingInterestRate(2L, 7.0, customer1Session)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is DomainError.Forbidden)
    }

    @Test
    fun modifySavingInterestRate_negativeRateRejected() = runTest {
        val result = accountService.modifySavingInterestRate(2L, -1.5, officerSession)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is DomainError.InvalidData)
    }

    @Test
    fun modifySavingInterestRate_rateExceedingMaxRejected() = runTest {
        val result = accountService.modifySavingInterestRate(2L, 16.0, officerSession)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is DomainError.InvalidData)
    }

    @Test
    fun modifySavingInterestRate_mortgageAccountRejected() = runTest {
        val result = accountService.modifySavingInterestRate(3L, 7.5, officerSession)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is DomainError.InvalidData)
    }

    @Test
    fun updateSavingInterestRate_returnsUnitOnSuccess() = runTest {
        val result = accountService.updateSavingInterestRate(2L, 6.0, officerSession)
        assertTrue(result.isSuccess)
    }

    @Test
    fun getMortgageDetails_returnsLoanScheduleForMortgageAccount() = runTest {
        val result = accountService.getMortgageDetails(3L, customer1Session)
        assertTrue(result.isSuccess)
        val details = result.getOrThrow()
        assertEquals(3L, details.accountId)
        assertEquals("1003-MTG", details.accountNumber)
        assertEquals(500_000_000L, details.loanAmount)
        assertEquals(15_000_000L, details.monthlyPayment)
        assertEquals("MONTHLY", details.payCycle)
        assertEquals(0L, details.remainingBalance)
    }

    @Test
    fun getMortgageDetails_customerForbiddenForOthersMortgage() = runTest {
        val result = accountService.getMortgageDetails(3L, customer2Session)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is DomainError.Forbidden)
    }

    @Test
    fun getMortgageDetails_nonMortgageAccountRejected() = runTest {
        val result = accountService.getMortgageDetails(1L, customer1Session)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is DomainError.InvalidData)
    }

    @Test
    fun toTypedAccount_mapsAccountTypesCorrectly() = runTest {
        val checking = accountRepository.getAccountById(1L)!!.toTypedAccount()
        assertTrue(checking is TypedAccount.Checking)
        val checkingTyped = checking as TypedAccount.Checking
        assertEquals(50_000_000L, checkingTyped.availableBalance)

        val saving = accountRepository.getAccountById(2L)!!.toTypedAccount()
        assertTrue(saving is TypedAccount.Saving)
        val savingTyped = saving as TypedAccount.Saving
        assertEquals(100_000_000L, savingTyped.principalBalance)
        assertEquals(5.8, savingTyped.interestRate, 0.001)

        val mortgage = accountRepository.getAccountById(3L)!!.toTypedAccount()
        assertTrue(mortgage is TypedAccount.Mortgage)
        val mortgageTyped = mortgage as TypedAccount.Mortgage
        assertEquals(500_000_000L, mortgageTyped.loanAmount)
        assertEquals(15_000_000L, mortgageTyped.monthlyPayment)
    }
}
