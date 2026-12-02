package com.mebanking.app.phase5

import com.mebanking.app.data.local.AppDatabase
import com.mebanking.app.data.local.security.PasswordHasher
import com.mebanking.app.data.local.seed.DatabaseSeeder
import com.mebanking.app.data.repository.DefaultAccountRepository
import com.mebanking.app.data.repository.DefaultAuthRepository
import com.mebanking.app.data.repository.DefaultBeneficiaryRepository
import com.mebanking.app.data.repository.DefaultCardRepository
import com.mebanking.app.data.repository.DefaultLoyaltyRepository
import com.mebanking.app.data.repository.DefaultNotificationRepository
import com.mebanking.app.data.repository.DefaultSavingsRepository
import com.mebanking.app.data.repository.DefaultScheduledTransferRepository
import com.mebanking.app.data.repository.DefaultSecurityRepository
import com.mebanking.app.data.repository.DefaultSimulatorRepository
import com.mebanking.app.data.repository.DefaultSplitBillRepository
import com.mebanking.app.data.repository.DefaultTransactionRepository
import com.mebanking.app.data.repository.DefaultWealthRepository
import com.mebanking.app.domain.model.AuthenticationDecision
import com.mebanking.app.domain.model.RewardCategory
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.RolloverOption
import com.mebanking.app.domain.model.TransferRequest
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.service.DefaultSessionManager
import com.mebanking.app.domain.service.DefaultSimulatorService
import com.mebanking.app.domain.service.DefaultTransactionService
import com.mebanking.app.domain.service.TransactionAuthenticationPolicy
import com.mebanking.app.e2e.E2ETestHelper
import com.mebanking.app.ui.scheduled.ScheduledTransferViewModel
import com.mebanking.app.ui.splitbill.SplitBillViewModel
import com.mebanking.app.ui.transfer.TransferViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Phase5BackendIntegrityTest {

    private lateinit var db: AppDatabase
    private lateinit var accountRepo: DefaultAccountRepository
    private lateinit var txRepo: DefaultTransactionRepository
    private lateinit var simRepo: DefaultSimulatorRepository
    private lateinit var notifRepo: DefaultNotificationRepository
    private lateinit var cardRepo: DefaultCardRepository
    private lateinit var secRepo: DefaultSecurityRepository
    private lateinit var loyaltyRepo: DefaultLoyaltyRepository
    private lateinit var savingsRepo: DefaultSavingsRepository
    private lateinit var wealthRepo: DefaultWealthRepository
    private lateinit var benRepo: DefaultBeneficiaryRepository
    private lateinit var schedRepo: DefaultScheduledTransferRepository
    private lateinit var splitRepo: DefaultSplitBillRepository
    private lateinit var sessionManager: DefaultSessionManager
    private lateinit var txService: DefaultTransactionService
    private lateinit var simService: DefaultSimulatorService

    private val approvedPolicy = object : TransactionAuthenticationPolicy {
        override suspend fun evaluate(request: TransferRequest, session: UserSession): AuthenticationDecision {
            return AuthenticationDecision.Approved
        }
    }

    private val customerSession = UserSession(
        userId = 1L,
        username = "customer1",
        role = Role.CUSTOMER,
        fullName = "Phạm Minh Quân",
    )

    @Before
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        db = E2ETestHelper.createInMemoryDatabase()
        accountRepo = DefaultAccountRepository(db.accountDao())
        txRepo = DefaultTransactionRepository(db.transactionDao(), db.accountDao(), db)
        simRepo = DefaultSimulatorRepository(db.externalBankDao(), db.billDao(), db.accountDao(), db.transactionDao(), db)
        notifRepo = DefaultNotificationRepository(db.notificationDao())
        cardRepo = DefaultCardRepository(db.bankCardDao(), notifRepo)
        secRepo = DefaultSecurityRepository(notifRepo, db.securityDao(), cardRepo)
        loyaltyRepo = DefaultLoyaltyRepository(accountRepo, notifRepo, db.loyaltyDao(), db.transactionDao(), db)
        savingsRepo = DefaultSavingsRepository(accountRepo, notifRepo, db.savingsDao(), db.transactionDao(), db)
        wealthRepo = DefaultWealthRepository(notifRepo, db.wealthDao())
        benRepo = DefaultBeneficiaryRepository(db.beneficiaryDao())
        schedRepo = DefaultScheduledTransferRepository(db.scheduledTransferDao())
        splitRepo = DefaultSplitBillRepository(db.splitBillDao())
        sessionManager = DefaultSessionManager(DefaultAuthRepository(db.userDao()), PasswordHasher)
        sessionManager.startSession(customerSession)

        txService = DefaultTransactionService(
            transactionRepository = txRepo,
            accountRepository = accountRepo,
            accountDao = db.accountDao(),
            transactionDao = db.transactionDao(),
            authenticationPolicy = approvedPolicy,
            sessionManager = sessionManager,
            notificationRepository = notifRepo,
            loyaltyRepository = loyaltyRepo,
            securityRepository = secRepo,
        )
        simService = DefaultSimulatorService(
            simulatorRepository = simRepo,
            accountRepository = accountRepo,
            authenticationPolicy = approvedPolicy,
            sessionManager = sessionManager,
            notificationRepository = notifRepo,
            loyaltyRepository = loyaltyRepo,
            securityRepository = secRepo,
        )

        runBlocking {
            DatabaseSeeder.seed(db)
            benRepo.seedDefaultsIfEmpty(1L)
            cardRepo.seedDefaultsIfEmpty(1L)
            notifRepo.seedDefaultsIfEmpty(1L)
            savingsRepo.seedDefaultsIfEmpty(1L)
            wealthRepo.seedDefaultsIfEmpty(1L)
            loyaltyRepo.seedDefaultsIfEmpty(1L)
            schedRepo.seedDefaultsIfEmpty(1L)
            splitRepo.seedDefaultsIfEmpty(1L)
            secRepo.seedDefaultsIfEmpty(1L)
        }
    }

    @After
    fun tearDown() {
        db.close()
        Dispatchers.resetMain()
    }

    private suspend fun awaitCondition(timeoutMs: Long = 5000L, predicate: suspend () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (predicate()) return
            delay(15L)
        }
        throw AssertionError("Timed out after ${timeoutMs}ms waiting for condition")
    }

    @Test
    fun savingsDepositAndTermDeposit_persistAcrossRepoInstances_andReconcileLedger() = runBlocking {
        val goals = savingsRepo.observeSavingsGoals(1L).first()
        val firstGoal = goals.first()
        val beforeAmount = firstGoal.currentAmount

        val depRes = savingsRepo.depositToGoal(firstGoal.id, 1L, 2_000_000L)
        assertTrue(depRes.isSuccess)

        val tdRes = savingsRepo.openTermDeposit(1L, 1L, 5_000_000L, 6, RolloverOption.PRINCIPAL_AND_INTEREST)
        assertTrue(tdRes.isSuccess)

        // Fresh repository reading same Room DAOs simulates app restart
        val reloadedRepo = DefaultSavingsRepository(accountRepo, notifRepo, db.savingsDao(), db.transactionDao(), db)
        val reloadedGoal = reloadedRepo.observeSavingsGoals(1L).first().first { it.id == firstGoal.id }
        assertEquals(beforeAmount + 2_000_000L, reloadedGoal.currentAmount)

        val report = txService.reconcileLedger(1L).getOrThrow()
        assertTrue(report.isReconciled)
        assertEquals(0L, report.delta)
        assertEquals(43_000_000L, report.currentBalance)
    }

    @Test
    fun loyaltyCashback_persistsVoucherAndCreditsLedgerCleanly() = runBlocking {
        val cashbackVoucher = loyaltyRepo.observeAvailableVouchers().first()
            .first { it.category == RewardCategory.CASHBACK }
        val profileBefore = loyaltyRepo.observeProfile(1L).first()
        val accBefore = accountRepo.getAccountById(1L)!!

        val redeemed = loyaltyRepo.redeemVoucher(1L, cashbackVoucher.id, targetAccountId = 1L).getOrThrow()
        assertNotNull(redeemed.code)

        val reloadedLoyalty = DefaultLoyaltyRepository(accountRepo, notifRepo, db.loyaltyDao(), db.transactionDao(), db)
        val profileAfter = reloadedLoyalty.observeProfile(1L).first()
        assertEquals(profileBefore.pointsBalance - cashbackVoucher.pointsRequired, profileAfter.pointsBalance)

        val accAfter = accountRepo.getAccountById(1L)!!
        assertEquals(accBefore.balance + cashbackVoucher.originalValueVnd, accAfter.balance)

        val report = txService.reconcileLedger(1L).getOrThrow()
        assertTrue(report.isReconciled)
        assertEquals(0L, report.delta)
    }

    @Test
    fun transferViewModel_interbankMode_usesSimulatorService_andNeverCreditsOwnSavingAccount() = runBlocking {
        val banks = simService.getSupportedBanks().first()
        val bank = banks.first()
        val vm = TransferViewModel(
            transactionService = txService,
            accountRepository = accountRepo,
            sessionManager = sessionManager,
            beneficiaryRepository = benRepo,
            externalBankDao = db.externalBankDao(),
            securityRepository = secRepo,
            simulatorService = simService,
        )
        awaitCondition { vm.uiState.value.accounts.isNotEmpty() }

        val checking = accountRepo.getAccountById(1L)!!
        val savingBefore = accountRepo.getAccountById(2L)!!.balance

        vm.setInterbankMode(true)
        vm.onFromAccountSelected(checking.id)
        vm.onBankSelected(bank.bankCode)
        val validTargetNo = "9988776655".padEnd(
            com.mebanking.app.ui.transfer.TransferUiState.requiredDigitsForBank(bank.bankCode),
            '4',
        )
        vm.onToAccountNumberChanged(validTargetNo)
        vm.onAmountChanged("1500000")
        vm.onNoteChanged("Chuyen lien ngan hang demo")
        vm.submit()
        awaitCondition { !vm.uiState.value.isSubmitting && (vm.uiState.value.completedReceipt != null || vm.uiState.value.errorMessage != null) }

        assertNull(vm.uiState.value.errorMessage)
        assertNotNull(vm.uiState.value.completedReceipt)
        val savingAfter = accountRepo.getAccountById(2L)!!.balance
        assertEquals(savingBefore, savingAfter)
        assertEquals(checking.balance - 1_500_000L, accountRepo.getAccountById(1L)!!.balance)
        assertTrue(txService.reconcileLedger(1L).getOrThrow().isReconciled)
    }

    @Test
    fun securityPinChange_hashedInRoom_panicFreezeLocksCardsAndPrivacyPersists() = runBlocking {
        val changeRes = secRepo.changeSmartOtpPin(1L, "123456", "654321")
        assertTrue(changeRes.isSuccess)

        val entity = db.securityDao().getProfile(1L)!!
        assertNotNull(entity.smartOtpPinHash)
        assertNotEquals("654321", entity.smartOtpPinHash)

        secRepo.activatePanicFreeze(1L).getOrThrow()
        val lockedCards = cardRepo.observeCardsByUserId(1L).first()
        assertTrue(lockedCards.isNotEmpty() && lockedCards.all { it.isLocked })

        val failUnlock = secRepo.deactivatePanicFreeze(1L, "123456")
        assertTrue(failUnlock.isFailure)

        val okUnlock = secRepo.deactivatePanicFreeze(1L, "654321")
        assertTrue(okUnlock.isSuccess)
        val unlockedCards = cardRepo.observeCardsByUserId(1L).first()
        assertTrue(unlockedCards.all { !it.isLocked })

        secRepo.setPrivacyShield(1L, true)
        secRepo.setMonthlyBudget(1L, 35_000_000L)
        assertTrue(secRepo.observePrivacyShield(1L).first())
        assertEquals(35_000_000L, secRepo.observeMonthlyBudget(1L).first())
    }

    @Test
    fun scheduledTransferRunNow_andSplitBill_persistToRoom() = runBlocking {
        val schedVm = ScheduledTransferViewModel(
            accountRepository = accountRepo,
            beneficiaryRepository = benRepo,
            sessionManager = sessionManager,
            scheduledTransferRepository = schedRepo,
            transactionService = txService,
            simulatorService = simService,
        )
        awaitCondition { schedVm.uiState.value.schedules.firstOrNull()?.amountVnd == 8_500_000L }

        val firstSchedule = schedVm.uiState.value.schedules.first()
        val checkingBefore = accountRepo.getAccountById(1L)!!.balance
        schedVm.runNow(firstSchedule.id)
        awaitCondition {
            schedVm.uiState.value.errorMessage != null ||
                (schedRepo.getScheduledTransfers(1L).first { it.id == firstSchedule.id }.executionCount > firstSchedule.executionCount)
        }
        assertNull(schedVm.uiState.value.errorMessage)

        val checkingAfter = accountRepo.getAccountById(1L)!!.balance
        assertEquals(checkingBefore - firstSchedule.amountVnd, checkingAfter)
        val updatedSchedule = schedRepo.getScheduledTransfers(1L).first { it.id == firstSchedule.id }
        assertEquals(firstSchedule.executionCount + 1, updatedSchedule.executionCount)

        val splitVm = SplitBillViewModel(
            beneficiaryRepository = benRepo,
            sessionManager = sessionManager,
            splitBillRepository = splitRepo,
            notificationRepository = notifRepo,
        )
        awaitCondition { splitVm.uiState.value.bills.any { bill -> bill.participants.any { it.id == "p-3" } } }
        val firstBill = splitVm.uiState.value.bills.first { bill -> bill.participants.any { it.id == "p-3" } }
        val unpaidMember = firstBill.participants.first { !it.isPaid && !it.isCurrentUser }
        splitVm.toggleParticipantPaid(firstBill.id, unpaidMember.id)
        awaitCondition {
            val reloaded = DefaultSplitBillRepository(db.splitBillDao()).observeSplitBills(1L).first()
            reloaded.firstOrNull { it.id == firstBill.id }
                ?.participants
                ?.firstOrNull { it.id == unpaidMember.id }
                ?.isPaid == true
        }
    }
}
