package com.urbank.app.domain

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.urbank.app.data.local.AppDatabase
import com.urbank.app.data.local.entity.AccountEntity
import com.urbank.app.data.local.entity.UserEntity
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.model.DomainError
import com.urbank.app.domain.model.Role
import com.urbank.app.domain.model.UserSession
import com.urbank.app.domain.service.CoreBankingOperations
import com.urbank.app.domain.service.DailyLimitSnapshot
import com.urbank.app.domain.service.OtpVerificationOutcome
import com.urbank.app.domain.service.SecurityPolicyEngine
import com.urbank.app.domain.service.TransactionValidator
import com.urbank.app.domain.service.UserSecurityPolicyState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CoreBankingBackendEngineTest {

    private lateinit var database: AppDatabase
    private lateinit var securityPolicyEngine: SecurityPolicyEngine
    private lateinit var operations: CoreBankingOperations

    private val customerSession = UserSession(
        userId = 1L,
        username = "customer1",
        fullName = "Phạm Minh Quân",
        role = Role.CUSTOMER,
    )

    private val officerSession = UserSession(
        userId = 2L,
        username = "officer1",
        fullName = "Trần Thị Cán Bộ",
        role = Role.OFFICER,
    )

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        securityPolicyEngine = SecurityPolicyEngine(
            userDao = database.userDao(),
            securityDao = database.securityDao(),
        )
        operations = CoreBankingOperations(
            database = database,
            accountDao = database.accountDao(),
            transactionDao = database.transactionDao(),
            notificationDao = database.notificationDao(),
            userDao = database.userDao(),
            securityPolicyEngine = securityPolicyEngine,
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun testTransferRejectedWhenInsufficientFundsOrPanicFreeze() {
        val source = Account(
            id = 1L,
            userId = 1L,
            accountNumber = "100100000001",
            accountType = AccountType.CHECKING,
            balance = 5_000_000L,
            status = "ACTIVE",
        )
        val target = Account(
            id = 2L,
            userId = 99L,
            accountNumber = "100100000099",
            accountType = AccountType.CHECKING,
            balance = 1_000_000L,
            status = "ACTIVE",
        )
        val limitSnapshot = DailyLimitSnapshot(
            dailyTransferredAmount = 0L,
            dailyTransferLimit = 50_000_000L,
            lastTransactionDate = TransactionValidator.currentDayKey(),
        )

        // 1. Insufficient funds
        val insufficientResult = TransactionValidator.validateTransfer(
            sourceAccount = source,
            targetAccount = target,
            amount = 6_000_000L,
            isFrozen = false,
            dailySnapshot = limitSnapshot,
        )
        assertTrue(insufficientResult.isFailure)
        assertTrue(insufficientResult.exceptionOrNull() is DomainError.InsufficientFunds)

        // 2. Panic Freeze blocks even valid amount
        val frozenResult = TransactionValidator.validateTransfer(
            sourceAccount = source,
            targetAccount = target,
            amount = 1_000_000L,
            isFrozen = true,
            dailySnapshot = limitSnapshot,
        )
        assertTrue(frozenResult.isFailure)
        assertTrue(frozenResult.exceptionOrNull() is DomainError.AccountInactive)
        assertEquals(
            "Tài khoản/Thẻ đang tạm khóa giao dịch",
            frozenResult.exceptionOrNull()?.message,
        )

        // 3. New calendar day resets dailyTransferredAmount to 0
        val yesterdaySnapshot = DailyLimitSnapshot(
            dailyTransferredAmount = 49_000_000L,
            dailyTransferLimit = 50_000_000L,
            lastTransactionDate = "1999-01-01",
        )
        val resetResult = TransactionValidator.validateTransfer(
            sourceAccount = source,
            targetAccount = target,
            amount = 2_000_000L,
            isFrozen = false,
            dailySnapshot = yesterdaySnapshot,
        )
        assertTrue(resetResult.isSuccess)
    }

    @Test
    fun testQd2345Policy_8MOnlyOtp_12MAndCumulativeOver20MRequireFaceLiveness() = runTest {
        securityPolicyEngine.setStateForTest(
            UserSecurityPolicyState(
                userId = 1L,
                kycVerified = true,
                dailyTransferredAmount = 0L,
            ),
        )

        // 8,000,000 -> Smart OTP only
        val decision8M = securityPolicyEngine.evaluateTransactionPolicy(1L, 8_000_000L).getOrThrow()
        assertFalse(decision8M.requiresFaceLiveness)
        assertTrue(decision8M.requiresSmartOtp)

        // 12,000,000 -> FaceLiveness required before Smart OTP
        val decision12M = securityPolicyEngine.evaluateTransactionPolicy(1L, 12_000_000L).getOrThrow()
        assertTrue(decision12M.requiresFaceLiveness)

        // Simulate 15M already transferred today -> 2nd tx of 6M makes total 21M (> 20M) -> FaceLiveness required
        securityPolicyEngine.recordDailyTransfer(1L, 15_000_000L)
        val decisionSecondTx = securityPolicyEngine.evaluateTransactionPolicy(1L, 6_000_000L).getOrThrow()
        assertTrue(decisionSecondTx.requiresFaceLiveness)

        // Unverified eKYC user blocked on > 10M transaction
        securityPolicyEngine.setStateForTest(
            UserSecurityPolicyState(userId = 77L, kycVerified = false),
        )
        val unverifiedHighTx = securityPolicyEngine.evaluateTransactionPolicy(77L, 12_000_000L)
        assertTrue(unverifiedHighTx.isFailure)
        assertTrue(unverifiedHighTx.exceptionOrNull() is DomainError.Forbidden)
    }

    @Test
    fun testSmartOtpLocksAfterFiveWrongAttemptsAndUnlocksWithFaceLiveness() = runTest {
        securityPolicyEngine.setStateForTest(
            UserSecurityPolicyState(
                userId = 1L,
                kycVerified = true,
                smartOtpPinHash = SecurityPolicyEngine.sha256("123456"),
            ),
        )

        repeat(4) { idx ->
            val outcome = securityPolicyEngine.verifySmartOtpPin(1L, "999999")
            assertTrue(outcome is OtpVerificationOutcome.WrongPin)
            assertEquals(idx + 1, (outcome as OtpVerificationOutcome.WrongPin).attemptsUsed)
        }

        // 5th consecutive wrong attempt locks Smart OTP
        val fifthOutcome = securityPolicyEngine.verifySmartOtpPin(1L, "999999")
        assertTrue(fifthOutcome is OtpVerificationOutcome.LockedAfterMaxAttempts)
        assertTrue(securityPolicyEngine.getOrLoadState(1L).isOtpLocked)

        // Even correct PIN is rejected while locked
        val whileLocked = securityPolicyEngine.verifySmartOtpPin(1L, "123456")
        assertTrue(whileLocked is OtpVerificationOutcome.LockedAfterMaxAttempts)

        // Unlock with Face Liveness 3D -> correct PIN succeeds again
        securityPolicyEngine.unlockOtpWithFaceLiveness(1L)
        val afterUnlock = securityPolicyEngine.verifySmartOtpPin(1L, "123456")
        assertTrue(afterUnlock is OtpVerificationOutcome.Verified)
    }

    @Test
    fun testOfficerUpdatesSavingRateFrom5_5To6_5AndCustomerProfitMatchesFormula() = runTest {
        val uid = database.userDao().insert(
            UserEntity(
                username = "customer1",
                passwordHash = "hash",
                fullName = "Phạm Minh Quân",
                email = "quan@urbank.vn",
                phone = "0901234567",
                role = Role.CUSTOMER,
                kycVerified = true,
            ),
        )
        val savingId = database.accountDao().insert(
            AccountEntity(
                userId = uid,
                accountNumber = "200100000001",
                accountType = AccountType.SAVING,
                balance = 120_000_000L,
                interestRate = 5.5,
                status = "ACTIVE",
            ),
        )

        // Customer cannot modify saving rate (RBAC enforced)
        val customerAttempt = operations.updateGlobalSavingInterestRate(customerSession, 6.5)
        assertTrue(customerAttempt.isFailure)
        assertTrue(customerAttempt.exceptionOrNull() is DomainError.Forbidden)

        // Officer updates global saving interest rate from 5.5% to 6.5%
        val officerResult = operations.updateGlobalSavingInterestRate(officerSession, 6.5)
        assertTrue(officerResult.isSuccess)

        val updatedAccount = database.accountDao().getById(savingId)!!
        assertEquals(6.5, updatedAccount.interestRate, 0.001)

        // monthlyProfit = (balance * (interestRate / 100.0)) / 12.0
        val breakdown = operations.calculateSavingProfit(
            balance = updatedAccount.balance,
            interestRate = updatedAccount.interestRate,
        )
        assertEquals(650_000.0, breakdown.monthlyProfit, 0.01)
        assertEquals(7_800_000.0, breakdown.annualProfit, 0.01)
    }

    @Test
    fun testPayMortgageInstallmentReducesCheckingBalanceAndMortgagePrincipal() = runTest {
        val uid = database.userDao().insert(
            UserEntity(
                username = "customer1",
                passwordHash = "hash",
                fullName = "Phạm Minh Quân",
                email = "quan@urbank.vn",
                phone = "0901234567",
                role = Role.CUSTOMER,
                kycVerified = true,
            ),
        )
        val checkingId = database.accountDao().insert(
            AccountEntity(
                userId = uid,
                accountNumber = "100100000001",
                accountType = AccountType.CHECKING,
                balance = 50_000_000L,
                status = "ACTIVE",
            ),
        )
        val mortgageId = database.accountDao().insert(
            AccountEntity(
                userId = uid,
                accountNumber = "300100000001",
                accountType = AccountType.MORTGAGE,
                balance = 500_000_000L,
                interestRate = 8.5,
                loanAmount = 500_000_000L,
                monthlyPayment = 6_200_000L,
                payCycle = "MONTHLY",
                status = "ACTIVE",
            ),
        )
        val customSession = customerSession.copy(userId = uid)

        val paymentResult = operations.payMortgageInstallment(
            customerSession = customSession,
            checkingAccountId = checkingId,
            mortgageAccountId = mortgageId,
            installmentAmount = 6_200_000L,
            isBiWeekly = false,
            idempotencyKey = "MTG_TEST_001",
        )
        assertTrue(paymentResult.isSuccess)
        val payload = paymentResult.getOrThrow()

        assertEquals(43_800_000L, payload.updatedCheckingBalance)
        assertEquals(493_800_000L, payload.remainingMortgagePrincipal)
        assertEquals(43_800_000L, database.accountDao().getById(checkingId)?.balance)
        assertEquals(493_800_000L, database.accountDao().getById(mortgageId)?.balance)
        assertEquals(1, database.notificationDao().observeByUserId(uid).first().size)
    }

    @Test
    fun testMortgageCreationIncludesInterestEmi_andSavingRateAllowsUpTo20Percent() = runTest {
        val uid = database.userDao().insert(
            UserEntity(
                username = "customer_emi",
                passwordHash = "hash",
                fullName = "Tran Van Loan",
                email = "loan@urbank.vn",
                phone = "0901234999",
                role = Role.CUSTOMER,
                kycVerified = true,
            ),
        )
        val createdMortgage = operations.createCustomerAccount(
            officerSession = officerSession,
            customerUserId = uid,
            accountType = AccountType.MORTGAGE,
            initialBalance = 1_200_000_000L,
            interestRate = 8.5,
        ).getOrThrow()

        // Must be amortized with 8.5%/year (> flat zero-interest 1.2B / 120 = 10M)
        assertTrue((createdMortgage.monthlyPayment ?: 0L) > 14_000_000L)

        // Saving global interest rate cap is 20.0%
        assertTrue(operations.updateGlobalSavingInterestRate(officerSession, 20.0).isSuccess)
        assertTrue(operations.updateGlobalSavingInterestRate(officerSession, 20.5).isFailure)
    }
}
