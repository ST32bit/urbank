package com.mebanking.app.ui

import com.mebanking.app.data.local.entity.TransactionEntity
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.DefaultBeneficiaryRepository
import com.mebanking.app.data.repository.DefaultNotificationRepository
import com.mebanking.app.data.repository.DefaultSavingsRepository
import com.mebanking.app.data.repository.DefaultSecurityRepository
import com.mebanking.app.data.repository.TransactionRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.Bill
import com.mebanking.app.domain.model.BillPaymentResult
import com.mebanking.app.domain.model.BillStatus
import com.mebanking.app.domain.model.BillType
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.model.ExternalBank
import com.mebanking.app.domain.model.MortgageAccountDetails
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.RolloverOption
import com.mebanking.app.domain.model.SessionState
import com.mebanking.app.domain.model.SimulatorState
import com.mebanking.app.domain.model.SplitMode
import com.mebanking.app.domain.model.TransactionResult
import com.mebanking.app.domain.model.TransactionStatus
import com.mebanking.app.domain.model.TransactionType
import com.mebanking.app.domain.model.TransferRequest
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.service.AccountService
import com.mebanking.app.domain.service.DefaultAccountService
import com.mebanking.app.domain.service.SessionManager
import com.mebanking.app.domain.service.SimulatorService
import com.mebanking.app.domain.util.VietQrPayload
import com.mebanking.app.ui.account.AccountDetailViewModel
import com.mebanking.app.ui.bills.BillPaymentViewModel
import com.mebanking.app.ui.home.HomeViewModel
import com.mebanking.app.ui.qr.MyQrViewModel
import com.mebanking.app.ui.savings.SavingsViewModel
import com.mebanking.app.ui.security.SecurityCenterViewModel
import com.mebanking.app.ui.splitbill.SplitBillViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CoreUpgradeVerificationTest {

    private val testDispatcher = StandardTestDispatcher()

    private val sampleAccounts = listOf(
        Account(
            id = 1L,
            userId = 1L,
            accountNumber = "100123456789",
            accountType = AccountType.CHECKING,
            balance = 50_000_000L,
            status = "ACTIVE",
        ),
        Account(
            id = 2L,
            userId = 1L,
            accountNumber = "200123456789",
            accountType = AccountType.SAVING,
            balance = 100_000_000L,
            interestRate = 5.8,
            status = "ACTIVE",
        ),
    )

    private val sampleSession = UserSession(
        userId = 1L,
        username = "customer1",
        role = Role.CUSTOMER,
        fullName = "Phạm Minh Quân",
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeSessionManager(initial: UserSession) : SessionManager {
        private val state = MutableStateFlow<SessionState>(SessionState.Authenticated(initial))
        override val sessionState: StateFlow<SessionState> = state.asStateFlow()
        override val currentSession: UserSession?
            get() = (state.value as? SessionState.Authenticated)?.user

        override suspend fun login(username: String, password: CharSequence): Result<UserSession> =
            Result.failure(DomainError.Unauthorized())

        override fun startSession(session: UserSession) {
            state.value = SessionState.Authenticated(session)
        }

        override fun updateSessionFullName(fullName: String) {
            val cur = (state.value as? SessionState.Authenticated)?.user ?: return
            state.value = SessionState.Authenticated(cur.copy(fullName = fullName))
        }

        override fun expireSession() = Unit
        override fun logout() = Unit
        override fun reset() = Unit
    }

    private class InMemoryAccountRepo(initial: List<Account>) : AccountRepository {
        private val flow = MutableStateFlow(initial)
        override fun observeAccountsByUserId(userId: Long): Flow<List<Account>> =
            flowOf(flow.value.filter { it.userId == userId })
        override fun observeAllAccounts(): Flow<List<Account>> = flow
        override suspend fun getAccountById(id: Long): Account? = flow.value.firstOrNull { it.id == id }
        override suspend fun getAccountByNumber(accountNumber: String): Account? =
            flow.value.firstOrNull { it.accountNumber == accountNumber }
        override suspend fun getAccountsByUserIdSync(userId: Long): List<Account> =
            flow.value.filter { it.userId == userId }
        override suspend fun getAllAccountsSync(): List<Account> = flow.value
        override suspend fun createAccount(account: Account): Long = 1L
        override suspend fun updateAccount(account: Account): Int {
            flow.value = flow.value.map { if (it.id == account.id) account else it }
            return 1
        }
        override suspend fun count(): Int = flow.value.size
        override suspend fun getAccounts(): List<com.mebanking.app.data.model.Account> = emptyList()
        override suspend fun getAccount(id: String): com.mebanking.app.data.model.Account =
            com.mebanking.app.data.model.Account("1", "1", "100123456789", 0L, "VND")
    }

    private class InMemoryTransactionRepo(private val list: List<TransactionEntity>) : TransactionRepository {
        override suspend fun executeTransfer(request: TransferRequest): Result<TransactionResult> =
            Result.failure(DomainError.SystemError())
        override suspend fun executeDeposit(accountId: Long, amount: Long, note: String?, idempotencyKey: String?): Result<TransactionResult> =
            Result.failure(DomainError.SystemError())
        override suspend fun executeWithdrawal(accountId: Long, amount: Long, note: String?, idempotencyKey: String?): Result<TransactionResult> =
            Result.failure(DomainError.SystemError())
        override fun getTransactionsForAccount(accountId: Long): Flow<List<TransactionEntity>> = flowOf(list)
        override fun getTransactionsForUser(userId: Long): Flow<List<TransactionEntity>> = flowOf(list)
        override suspend fun getTransactionsForAccountSync(accountId: Long): List<TransactionEntity> = list
        override suspend fun count(): Int = list.size
        override suspend fun getTransactionById(id: Long): TransactionEntity? = list.firstOrNull { it.id == id }
        override fun getAllTransactions(): Flow<List<TransactionEntity>> = flowOf(list)
        override suspend fun insertTransaction(transaction: TransactionEntity): Long = 1L
    }

    @Test
    fun accountDetail_syncsUserNameCashflowAndDailyLimit() = runTest {
        val accountRepo = InMemoryAccountRepo(sampleAccounts)
        val accountService: AccountService = DefaultAccountService(accountRepo)
        val notifRepo = DefaultNotificationRepository()
        val secRepo = DefaultSecurityRepository(notifRepo)
        val txRepo = InMemoryTransactionRepo(
            listOf(
                TransactionEntity(
                    id = 1L,
                    fromAccountId = null,
                    toAccountId = 1L,
                    amount = 500_000L,
                    type = TransactionType.DEPOSIT,
                    status = TransactionStatus.SUCCESS,
                    note = "Lương",
                ),
                TransactionEntity(
                    id = 2L,
                    fromAccountId = 1L,
                    toAccountId = null,
                    amount = 2_347_000L,
                    type = TransactionType.BILL_PAYMENT,
                    status = TransactionStatus.SUCCESS,
                    note = "Hóa đơn điện",
                ),
            ),
        )
        val sessionMgr = FakeSessionManager(sampleSession)
        val vm = AccountDetailViewModel(
            accountService = accountService,
            sessionManager = sessionMgr,
            transactionRepository = txRepo,
            securityRepository = secRepo,
        )

        vm.load(1L)
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals("Phạm Minh Quân", state.accountHolderName)
        assertEquals(300_000_000L, state.dailyTransferLimitVnd)
        assertEquals(500_000L, state.monthlyIncomeVnd)
        assertEquals(2_347_000L, state.monthlyExpenseVnd)

        sessionMgr.updateSessionFullName("Phạm Minh Quân VIP")
        advanceUntilIdle()
        assertEquals("Phạm Minh Quân VIP", vm.uiState.value.accountHolderName)
    }

    @Test
    fun billPayment_supportsApartmentFeeAutoDebitAndQd2345() = runTest {
        val accountRepo = InMemoryAccountRepo(sampleAccounts)
        val notifRepo = DefaultNotificationRepository()
        val secRepo = DefaultSecurityRepository(notifRepo)
        val highBill = Bill(
            id = 99L,
            userId = 1L,
            provider = "Ban QL Chung cư • VHM-P1208",
            billType = BillType.APARTMENT,
            amount = 12_000_000L,
            dueDate = System.currentTimeMillis() + 86400000L,
            status = BillStatus.UNPAID,
        )
        val fakeSim = object : SimulatorService {
            override suspend fun simulateInterbankTransfer(
                fromAccountId: Long,
                bankCode: String,
                toAccountNo: String,
                amount: Long,
                idempotencyKey: String,
                session: UserSession,
            ): Result<TransactionResult> = Result.failure(DomainError.SystemError())

            override suspend fun payBill(
                billId: Long,
                fromAccountId: Long,
                idempotencyKey: String,
                session: UserSession,
            ): Result<BillPaymentResult> = Result.success(
                BillPaymentResult(
                    billId = billId,
                    transactionId = 1L,
                    amount = 12_000_000L,
                    paidAt = System.currentTimeMillis(),
                    status = SimulatorState.Completed,
                ),
            )

            override fun getSupportedBanks(): Flow<List<ExternalBank>> = emptyFlow()
            override fun getUnpaidBills(userId: Long): Flow<List<Bill>> = flowOf(listOf(highBill))
            override fun getBillsByUserId(userId: Long): Flow<List<Bill>> = flowOf(listOf(highBill))
        }

        val vm = BillPaymentViewModel(
            simulatorService = fakeSim,
            accountRepository = accountRepo,
            sessionManager = FakeSessionManager(sampleSession),
            securityRepository = secRepo,
        )
        advanceUntilIdle()

        vm.onSearchCategoryChanged(BillType.APARTMENT)
        vm.onSearchCustomerCodeChanged("VHM-999")
        vm.onLookupBill()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.savedCustomerCodes.any { it.code == "VHM-999" && it.type == BillType.APARTMENT })

        val codeToToggle = vm.uiState.value.savedCustomerCodes.first().code
        val before = vm.uiState.value.savedCustomerCodes.first().autoDebitEnabled
        vm.onToggleAutoDebit(codeToToggle)
        assertEquals(!before, vm.uiState.value.savedCustomerCodes.first().autoDebitEnabled)

        vm.onBillSelected(99L)
        vm.initiateBillPayment()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.showFaceDialog)
    }

    @Test
    fun savingsRepository_eighteenMonthDepositUsesSixPointEightPercent() = runTest {
        val accountRepo = InMemoryAccountRepo(sampleAccounts)
        val notifRepo = DefaultNotificationRepository()
        val savingsRepo = DefaultSavingsRepository(accountRepo, notifRepo)

        val res = savingsRepo.openTermDeposit(
            userId = 1L,
            sourceAccountId = 1L,
            principalAmount = 10_000_000L,
            termMonths = 18,
            rolloverOption = RolloverOption.PRINCIPAL_AND_INTEREST,
        )
        assertTrue(res.isSuccess)
        assertEquals(6.8, res.getOrThrow().interestRate, 0.001)
    }

    @Test
    fun splitBill_customSplitValidatesTotalAndGeneratesParticipantVietQr() = runTest {
        val vm = SplitBillViewModel(
            beneficiaryRepository = DefaultBeneficiaryRepository(),
            sessionManager = FakeSessionManager(sampleSession),
            accountRepository = InMemoryAccountRepo(sampleAccounts),
        )
        advanceUntilIdle()

        vm.onShowCreateDialog(true)
        vm.onDraftTitleChanged("Tiệc cuối năm")
        vm.onDraftAmountChanged("500000")
        vm.onSplitModeChanged(SplitMode.CUSTOM)
        vm.onToggleBeneficiarySelection("ben-1")
        vm.onCustomAmountChanged("self", "200000")
        vm.onCustomAmountChanged("ben-1", "100000")
        vm.createSplitBill()
        assertNotNull(vm.uiState.value.errorMessage)

        vm.onCustomAmountChanged("ben-1", "300000")
        vm.createSplitBill()
        assertNull(vm.uiState.value.errorMessage)
        assertFalse(vm.uiState.value.showCreateDialog)

        val created = vm.uiState.value.bills.first()
        assertEquals(SplitMode.CUSTOM, created.splitMode)
        val unpaid = created.participants.first { !it.isCurrentUser }
        vm.openParticipantQr(created, unpaid)
        val qrReq = vm.uiState.value.activeQrRequest
        assertNotNull(qrReq)
        val parsed = VietQrPayload.parse(qrReq!!.qrPayload)
        assertNotNull(parsed)
        assertEquals(300_000L, parsed!!.amount)
    }

    @Test
    fun securityCenterAndMyQr_integrateAccountAlias() = runTest {
        val notifRepo = DefaultNotificationRepository()
        val secRepo = DefaultSecurityRepository(notifRepo)
        val secVm = SecurityCenterViewModel(
            securityRepository = secRepo,
            cardRepository = com.mebanking.app.data.repository.DefaultCardRepository(),
            notificationRepository = notifRepo,
            sessionManager = FakeSessionManager(sampleSession),
        )
        val qrVm = MyQrViewModel(
            accountRepository = InMemoryAccountRepo(sampleAccounts),
            sessionManager = FakeSessionManager(sampleSession),
            securityRepository = secRepo,
        )
        advanceUntilIdle()

        secVm.updateAccountAlias("ME.MINHQUAN")
        advanceUntilIdle()

        assertEquals("me.minhquan", secVm.uiState.value.settings.accountAlias)
        assertEquals("me.minhquan", qrVm.uiState.value.accountAlias)

        qrVm.onToggleAliasMode(true)
        assertTrue(qrVm.uiState.value.useAliasMode)
        assertEquals("@me.minhquan", qrVm.uiState.value.displayIdentifier)
    }

    @Test
    fun billPayment_onVerifyFaceWithPin_validatesSmartOtpAndEmitsUnifiedReceipt() = runTest {
        val accountRepo = InMemoryAccountRepo(sampleAccounts)
        val notifRepo = DefaultNotificationRepository()
        val secRepo = DefaultSecurityRepository(notifRepo)
        val highBill = Bill(
            id = 99L,
            userId = 1L,
            provider = "EVN HCMC • PE020084512",
            billType = BillType.ELECTRICITY,
            amount = 12_000_000L,
            dueDate = System.currentTimeMillis() + 86400000L,
            status = BillStatus.UNPAID,
        )
        val fakeSim = object : SimulatorService {
            override suspend fun simulateInterbankTransfer(
                fromAccountId: Long,
                bankCode: String,
                toAccountNo: String,
                amount: Long,
                idempotencyKey: String,
                session: UserSession,
            ): Result<TransactionResult> = Result.failure(DomainError.SystemError())

            override suspend fun payBill(
                billId: Long,
                fromAccountId: Long,
                idempotencyKey: String,
                session: UserSession,
            ): Result<BillPaymentResult> = Result.success(
                BillPaymentResult(
                    billId = billId,
                    transactionId = 888L,
                    amount = 12_000_000L,
                    paidAt = System.currentTimeMillis(),
                    status = SimulatorState.Completed,
                ),
            )

            override fun getSupportedBanks(): Flow<List<ExternalBank>> = emptyFlow()
            override fun getUnpaidBills(userId: Long): Flow<List<Bill>> = flowOf(listOf(highBill))
            override fun getBillsByUserId(userId: Long): Flow<List<Bill>> = flowOf(listOf(highBill))
        }

        val vm = BillPaymentViewModel(
            simulatorService = fakeSim,
            accountRepository = accountRepo,
            sessionManager = FakeSessionManager(sampleSession),
            securityRepository = secRepo,
        )
        advanceUntilIdle()

        vm.onBillSelected(99L)
        vm.initiateBillPayment()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.showFaceDialog)
        assertEquals(12_000_000L, vm.uiState.value.facePendingAmount)

        vm.onVerifyFaceWithPin("999999")
        advanceUntilIdle()
        assertTrue(vm.uiState.value.showFaceDialog)
        assertNotNull(vm.uiState.value.otpErrorMessage)

        vm.onVerifyFaceWithPin("123456")
        advanceUntilIdle()
        assertFalse(vm.uiState.value.showFaceDialog)
        assertNotNull(vm.uiState.value.completedReceipt)
        assertTrue(vm.uiState.value.completedReceipt!!.referenceCode.startsWith("FT"))
    }

    @Test
    fun savingsViewModel_qd2345AuthMinAmountAndSyncsHomeSavingsExtra() = runTest {
        val accountRepo = InMemoryAccountRepo(sampleAccounts)
        val notifRepo = DefaultNotificationRepository()
        val secRepo = DefaultSecurityRepository(notifRepo)
        val savingsRepo = DefaultSavingsRepository(accountRepo, notifRepo)
        val txRepo = InMemoryTransactionRepo(emptyList())
        val sessionMgr = FakeSessionManager(sampleSession)

        val homeVm = HomeViewModel(
            repository = accountRepo,
            sessionManager = sessionMgr,
            transactionRepository = txRepo,
            notificationRepository = notifRepo,
            securityRepository = secRepo,
            savingsRepository = savingsRepo,
        )
        val savingsVm = SavingsViewModel(
            savingsRepository = savingsRepo,
            accountRepository = accountRepo,
            sessionManager = sessionMgr,
            securityRepository = secRepo,
            transactionRepository = txRepo,
        )
        advanceUntilIdle()

        // Enforces min 1M VND
        savingsVm.initiateOpenTermDeposit(1L, 500_000L, 6, RolloverOption.PRINCIPAL_AND_INTEREST)
        assertNotNull(savingsVm.uiState.value.errorMessage)
        assertFalse(savingsVm.uiState.value.showOtpDialog)

        // >10M requires QĐ 2345 Face + Smart OTP PIN
        savingsVm.clearMessages()
        savingsVm.initiateOpenTermDeposit(1L, 15_000_000L, 6, RolloverOption.PRINCIPAL_AND_INTEREST)
        advanceUntilIdle()
        assertTrue(savingsVm.uiState.value.showFaceDialog)
        assertEquals(15_000_000L, savingsVm.uiState.value.pendingAuthAmount)

        savingsVm.onVerifyFaceWithPin("999999")
        advanceUntilIdle()
        assertTrue(savingsVm.uiState.value.showFaceDialog)
        assertNotNull(savingsVm.uiState.value.otpErrorMessage)

        savingsVm.onVerifyFaceWithPin("123456")
        advanceUntilIdle()
        assertFalse(savingsVm.uiState.value.showFaceDialog)
        assertNotNull(savingsVm.uiState.value.completedReceipt)
        assertTrue(savingsVm.uiState.value.completedReceipt!!.referenceCode.startsWith("FT"))
        assertEquals(35_000_000L, accountRepo.getAccountById(1L)?.balance)
        assertEquals(15_000_000L, homeVm.uiState.value.savingsExtraVnd)
    }
}
