package com.urbank.app.ui.transfer

import com.urbank.app.data.local.entity.AccountEntity
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.data.repository.BeneficiaryRepository
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.model.Beneficiary
import com.urbank.app.domain.model.Bill
import com.urbank.app.domain.model.BillPaymentResult
import com.urbank.app.domain.model.DomainError
import com.urbank.app.domain.model.ExternalBank
import com.urbank.app.domain.model.ReconciliationReport
import com.urbank.app.domain.model.Role
import com.urbank.app.domain.model.SessionState
import com.urbank.app.domain.model.TransactionResult
import com.urbank.app.domain.model.TransactionStatus
import com.urbank.app.domain.model.TransferRequest
import com.urbank.app.domain.model.UserSession
import com.urbank.app.domain.service.DefaultTransactionAuthenticationPolicy
import com.urbank.app.domain.service.OtpChallenge
import com.urbank.app.domain.service.OtpService
import com.urbank.app.domain.service.SessionManager
import com.urbank.app.domain.service.SimulatorService
import com.urbank.app.domain.service.TransactionAuthenticationPolicy
import com.urbank.app.domain.service.TransactionService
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
class TransferViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val session = UserSession(
        userId = 1L,
        username = "customer1",
        role = Role.CUSTOMER,
        fullName = "Nguyễn Văn Khách",
    )

    private val accounts = listOf(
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
            userId = 2L,
            accountNumber = "200123456789",
            accountType = AccountType.CHECKING,
            balance = 10_000_000L,
            status = "ACTIVE",
        ),
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeSessionManager(private val session: UserSession?) : SessionManager {
        private val state = MutableStateFlow<SessionState>(
            session?.let { SessionState.Authenticated(it) } ?: SessionState.Unauthenticated,
        )
        override val sessionState: StateFlow<SessionState> = state.asStateFlow()
        override val currentSession: UserSession? get() = session
        override suspend fun login(username: String, password: CharSequence): Result<UserSession> = Result.failure(DomainError.Unauthorized())
        override fun startSession(session: UserSession) = Unit
        override fun expireSession() = Unit
        override fun logout() = Unit
        override fun reset() = Unit
    }

    private class FakeAccountRepository(private val accountList: List<Account>) : AccountRepository {
        override fun observeAccountsByUserId(userId: Long): Flow<List<Account>> = flowOf(accountList.filter { it.userId == userId })
        override fun observeAllAccounts(): Flow<List<Account>> = flowOf(accountList)
        override suspend fun getAccountById(id: Long): Account? = accountList.firstOrNull { it.id == id }
        override suspend fun getAccountByNumber(accountNumber: String): Account? = accountList.firstOrNull { it.accountNumber == accountNumber }
        override suspend fun getAccountsByUserIdSync(userId: Long): List<Account> = accountList.filter { it.userId == userId }
        override suspend fun getAllAccountsSync(): List<Account> = accountList
        override suspend fun createAccount(account: Account): Long = 1L
        override suspend fun updateAccount(account: Account): Int = 1
        override suspend fun count(): Int = accountList.size
        override suspend fun getAccounts(): List<com.urbank.app.data.model.Account> = emptyList()
        override suspend fun getAccount(id: String): com.urbank.app.data.model.Account =
            com.urbank.app.data.model.Account("1", "test", "ACC", 0L, "VND")
    }

    private class FakeOtpService(
        var generateResult: Result<OtpChallenge> = Result.success(OtpChallenge("123456", System.currentTimeMillis() + 60000L)),
        var verifyResult: Result<Boolean> = Result.success(true),
    ) : OtpService {
        override suspend fun generateOtp(userId: Long): Result<OtpChallenge> = generateResult
        override suspend fun verifyOtp(userId: Long, code: String): Result<Boolean> = verifyResult
        override suspend fun getRemainingSeconds(userId: Long): Int = 60
    }

    private class FakeBeneficiaryRepository : BeneficiaryRepository {
        val beneficiariesList = mutableListOf<Beneficiary>()
        override fun observeBeneficiaries(userId: Long): Flow<List<Beneficiary>> = flowOf(beneficiariesList)
        override suspend fun getBeneficiaries(userId: Long): List<Beneficiary> = beneficiariesList
        override suspend fun addBeneficiary(beneficiary: Beneficiary): Result<Unit> {
            beneficiariesList.add(beneficiary)
            return Result.success(Unit)
        }
        override suspend fun updateNickname(id: String, newNickname: String): Result<Unit> = Result.success(Unit)
        override suspend fun deleteBeneficiary(id: String): Result<Unit> = Result.success(Unit)
    }

    private class FakeTransactionService : TransactionService {
        override var authenticationPolicy: TransactionAuthenticationPolicy = DefaultTransactionAuthenticationPolicy()
        var lastTransferRequest: TransferRequest? = null

        override suspend fun executeTransfer(request: TransferRequest, session: UserSession): Result<TransactionResult> {
            lastTransferRequest = request
            return Result.success(
                TransactionResult(
                    transactionId = 777L,
                    fromAccountId = request.fromAccountId,
                    toAccountId = request.toAccountId,
                    amount = request.amount,
                    status = TransactionStatus.SUCCESS,
                    timestamp = System.currentTimeMillis(),
                    note = request.note,
                ),
            )
        }

        override suspend fun executeDeposit(accountId: Long, amount: Long, idempotencyKey: String, session: UserSession): Result<TransactionResult> = Result.failure(DomainError.InvalidData())
        override suspend fun executeWithdrawal(accountId: Long, amount: Long, idempotencyKey: String, session: UserSession): Result<TransactionResult> = Result.failure(DomainError.InvalidData())
        override suspend fun reconcileLedger(accountId: Long): Result<ReconciliationReport> = Result.failure(DomainError.InvalidData())
    }

    private class FakeSimulatorService : SimulatorService {
        override suspend fun simulateInterbankTransfer(
            fromAccountId: Long,
            bankCode: String,
            toAccountNo: String,
            amount: Long,
            idempotencyKey: String,
            session: UserSession,
        ): Result<TransactionResult> {
            return Result.success(
                TransactionResult(
                    transactionId = 888L,
                    fromAccountId = fromAccountId,
                    toAccountId = null,
                    amount = amount,
                    status = TransactionStatus.SUCCESS,
                    timestamp = System.currentTimeMillis(),
                    note = "Chuyen lien ngan hang $bankCode",
                ),
            )
        }

        override suspend fun payBill(
            billId: Long,
            fromAccountId: Long,
            idempotencyKey: String,
            session: UserSession,
        ): Result<BillPaymentResult> = Result.failure(DomainError.InvalidData())

        override fun getSupportedBanks(): Flow<List<ExternalBank>> = emptyFlow()
        override fun getUnpaidBills(userId: Long): Flow<List<Bill>> = emptyFlow()
        override fun getBillsByUserId(userId: Long): Flow<List<Bill>> = emptyFlow()
    }

    @Test
    fun initiateTransfer_amountUnderThreshold_triggersOtpChallenge() = runTest {
        val fakeOtp = FakeOtpService()
        val viewModel = TransferViewModel(
            transactionService = FakeTransactionService(),
            accountRepository = FakeAccountRepository(accounts),
            sessionManager = FakeSessionManager(session),
            otpService = fakeOtp,
        )
        advanceUntilIdle()

        viewModel.onToAccountNumberChanged("200123456789")
        viewModel.onAmountChanged("5000000") // 5M <= 10M threshold
        viewModel.initiateTransfer()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.showOtpDialog)
        assertFalse(state.showFaceDialog)
        assertEquals("123456", state.simulatedOtpCode)
    }

    @Test
    fun onVerifyOtp_validCode_submitsTransferSuccessfully() = runTest {
        val fakeService = FakeTransactionService()
        val fakeOtp = FakeOtpService()
        val viewModel = TransferViewModel(
            transactionService = fakeService,
            accountRepository = FakeAccountRepository(accounts),
            sessionManager = FakeSessionManager(session),
            otpService = fakeOtp,
        )
        advanceUntilIdle()

        viewModel.onToAccountNumberChanged("200123456789")
        viewModel.onAmountChanged("5000000")
        viewModel.initiateTransfer()
        advanceUntilIdle()

        viewModel.onVerifyOtp("123456")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.showOtpDialog)
        assertNotNull(state.successMessage)
        assertTrue(state.successMessage!!.contains("#777"))
        assertEquals(5_000_000L, fakeService.lastTransferRequest?.amount)
    }

    @Test
    fun initiateTransfer_amountOverThreshold_triggersFaceVerification() = runTest {
        val fakeService = FakeTransactionService()
        val fakeOtp = FakeOtpService()
        val viewModel = TransferViewModel(
            transactionService = fakeService,
            accountRepository = FakeAccountRepository(accounts),
            sessionManager = FakeSessionManager(session),
            otpService = fakeOtp,
        )
        advanceUntilIdle()

        viewModel.onToAccountNumberChanged("200123456789")
        viewModel.onAmountChanged("15000000") // 15M > 10M threshold
        viewModel.initiateTransfer()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.showOtpDialog)
        assertTrue(state.showFaceDialog)

        // Confirm face scan
        viewModel.onVerifyFace()
        advanceUntilIdle()

        val afterState = viewModel.uiState.value
        assertFalse(afterState.showFaceDialog)
        assertNotNull(afterState.successMessage)
        assertNotNull(afterState.completedReceipt)
        assertEquals(15_000_000L, afterState.completedReceipt?.amount)
        assertEquals(15_000_000L, fakeService.lastTransferRequest?.amount)

        // Dismiss receipt
        viewModel.onDismissReceipt()
        assertNull(viewModel.uiState.value.completedReceipt)
    }

    @Test
    fun onApplyQrCode_populatesFieldsAndDismissesScanner() = runTest {
        val fakeService = FakeTransactionService()
        val fakeOtp = FakeOtpService()
        val viewModel = TransferViewModel(
            transactionService = fakeService,
            accountRepository = FakeAccountRepository(accounts),
            sessionManager = FakeSessionManager(session),
            otpService = fakeOtp,
        )
        advanceUntilIdle()

        viewModel.onShowQrScanner(true)
        assertTrue(viewModel.uiState.value.showQrScanner)

        viewModel.onApplyQrCode(
            accountNumber = "200123456789",
            amount = 2_500_000L,
            note = "Thanh toan tien ca phe",
        )

        val state = viewModel.uiState.value
        assertFalse(state.showQrScanner)
        assertEquals("200123456789", state.toAccountNumber)
        assertEquals("2500000", state.amountInput)
        assertEquals("Thanh toan tien ca phe", state.note)
    }

    @Test
    fun onApplyQrCode_withExternalAndInternalBin_switchesTransferModeCorrectly() = runTest {
        val viewModel = TransferViewModel(
            transactionService = FakeTransactionService(),
            accountRepository = FakeAccountRepository(accounts),
            sessionManager = FakeSessionManager(session),
        )
        advanceUntilIdle()

        viewModel.onApplyQrCode(
            accountNumber = "9876543210",
            amount = 500_000L,
            purpose = "Coffee Vietcombank",
            bankBin = "970436",
            merchantName = "THE COFFEE HOUSE",
        )
        advanceUntilIdle()
        val interbank = viewModel.uiState.value
        assertTrue(interbank.isInterbankMode)
        assertEquals("VCB", interbank.selectedBankCode)
        assertEquals("THE COFFEE HOUSE", interbank.beneficiaryName)
        assertEquals("500000", interbank.amountInput)

        viewModel.onApplyQrCode(
            accountNumber = "200123456789",
            amount = 100_000L,
            bankBin = "970999",
        )
        advanceUntilIdle()
        val internal = viewModel.uiState.value
        assertFalse(internal.isInterbankMode)
        assertEquals("KHÁCH HÀNG URBANK • 6789", internal.beneficiaryName)
    }

    @Test
    fun setInterbankMode_and_onBankSelected_updatesStateAndLookup() = runTest {
        val viewModel = TransferViewModel(
            transactionService = FakeTransactionService(),
            accountRepository = FakeAccountRepository(accounts),
            sessionManager = FakeSessionManager(session),
        )
        advanceUntilIdle()

        viewModel.setInterbankMode(true)
        assertTrue(viewModel.uiState.value.isInterbankMode)

        viewModel.onBankSelected("BIDV")
        assertEquals("BIDV", viewModel.uiState.value.selectedBankCode)

        viewModel.onToAccountNumberChanged("12345678901234")
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertNotNull(state.beneficiaryName)
        assertTrue(state.beneficiaryName!!.contains("BIDV"))
    }

    @Test
    fun onSelectBeneficiary_populatesFieldsAndBankInfo() = runTest {
        val viewModel = TransferViewModel(
            transactionService = FakeTransactionService(),
            accountRepository = FakeAccountRepository(accounts),
            sessionManager = FakeSessionManager(session),
        )
        advanceUntilIdle()

        val ben = Beneficiary(
            id = "test-ben-1",
            userId = 1L,
            accountNumber = "9876543210",
            recipientName = "NGUYEN VAN THU HUONG",
            nickname = "Đối tác KD",
            bankName = "Vietcombank",
            bankBin = "970436",
        )

        viewModel.onSelectBeneficiary(ben)
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals("9876543210", state.toAccountNumber)
        assertTrue(state.isInterbankMode)
        assertEquals("VCB", state.selectedBankCode)
        assertEquals("NGUYEN VAN THU HUONG", state.beneficiaryName)
    }

    @Test
    fun transferWithSaveToBeneficiaryBook_savesBeneficiaryToRepository() = runTest {
        val fakeRepo = FakeBeneficiaryRepository()
        val fakeService = FakeTransactionService()
        val viewModel = TransferViewModel(
            transactionService = fakeService,
            accountRepository = FakeAccountRepository(accounts),
            sessionManager = FakeSessionManager(session),
            beneficiaryRepository = fakeRepo,
            simulatorService = FakeSimulatorService(),
        )
        advanceUntilIdle()

        viewModel.setInterbankMode(true)
        viewModel.onBankSelected("MB")
        viewModel.onToAccountNumberChanged("0987654321")
        viewModel.onAmountChanged("1000000")
        viewModel.onToggleSaveBeneficiary(true)

        viewModel.initiateTransfer()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.completedReceipt)
        assertEquals(1, fakeRepo.beneficiariesList.size)
        val saved = fakeRepo.beneficiariesList.first()
        assertEquals("0987654321", saved.accountNumber)
        assertEquals("MBBank", saved.bankName)
    }
}
