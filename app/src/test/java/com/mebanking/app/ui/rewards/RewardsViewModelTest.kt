package com.mebanking.app.ui.rewards

import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.LoyaltyRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.LoyaltyProfile
import com.mebanking.app.domain.model.LoyaltyTier
import com.mebanking.app.domain.model.PointTransaction
import com.mebanking.app.domain.model.PointTransactionType
import com.mebanking.app.domain.model.RedeemedVoucher
import com.mebanking.app.domain.model.RewardCategory
import com.mebanking.app.domain.model.RewardVoucher
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.SessionState
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.model.VoucherStatus
import com.mebanking.app.domain.service.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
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
class RewardsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val testSession = UserSession(
        userId = 1L,
        username = "customer1",
        role = Role.CUSTOMER,
        fullName = "Nguyễn Văn Khách",
    )

    private val testAccounts = listOf(
        Account(
            id = 1L,
            userId = 1L,
            accountNumber = "1000000001",
            accountType = AccountType.CHECKING,
            balance = 10_000_000L,
            status = "ACTIVE",
        )
    )

    private val initialVouchers = listOf(
        RewardVoucher(
            id = "v-hl-30k",
            title = "Voucher Highlands Coffee 30.000đ",
            brand = "Highlands Coffee",
            category = RewardCategory.FOOD_BEVERAGE,
            pointsRequired = 250,
            originalValueVnd = 30_000L,
            brandIcon = "☕",
            description = "Áp dụng cho mọi đồ uống",
        ),
        RewardVoucher(
            id = "v-cash-50k",
            title = "Hoàn tiền mặt 50.000đ",
            brand = "MEbanking Cashback",
            category = RewardCategory.CASHBACK,
            pointsRequired = 480,
            originalValueVnd = 50_000L,
            brandIcon = "💰",
            description = "Hoàn tiền vào tài khoản",
        ),
    )

    private lateinit var fakeLoyaltyRepo: FakeLoyaltyRepository
    private lateinit var fakeAccountRepo: FakeAccountRepository
    private lateinit var fakeSessionManager: FakeSessionManager
    private lateinit var viewModel: RewardsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeLoyaltyRepo = FakeLoyaltyRepository(initialVouchers)
        fakeAccountRepo = FakeAccountRepository(testAccounts)
        fakeSessionManager = FakeSessionManager(testSession)

        viewModel = RewardsViewModel(
            loyaltyRepository = fakeLoyaltyRepo,
            accountRepository = fakeAccountRepo,
            sessionManager = fakeSessionManager,
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_loadsProfileAndVouchersCorrectly() = runTest {
        advanceUntilIdle()
        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertEquals(3_850, state.profile.pointsBalance)
        assertEquals(LoyaltyTier.SILVER, state.profile.tier)
        assertEquals(2, state.availableVouchers.size)
        assertEquals(2, state.filteredVouchers.size)
        assertEquals(RewardsTab.VOUCHERS, state.selectedTab)
    }

    @Test
    fun selectTab_updatesSelectedTab() = runTest {
        advanceUntilIdle()

        viewModel.selectTab(RewardsTab.TIER_BENEFITS)
        assertEquals(RewardsTab.TIER_BENEFITS, viewModel.uiState.value.selectedTab)

        viewModel.selectTab(RewardsTab.MY_VOUCHERS)
        assertEquals(RewardsTab.MY_VOUCHERS, viewModel.uiState.value.selectedTab)
    }

    @Test
    fun selectCategory_filtersVouchers() = runTest {
        advanceUntilIdle()

        viewModel.selectCategory(RewardCategory.CASHBACK)
        val state = viewModel.uiState.value
        assertEquals(RewardCategory.CASHBACK, state.selectedCategory)
        assertEquals(1, state.filteredVouchers.size)
        assertEquals("v-cash-50k", state.filteredVouchers[0].id)
    }

    @Test
    fun redeemDialog_openCloseWorks() = runTest {
        advanceUntilIdle()
        val voucher = initialVouchers[0]

        viewModel.openRedeemDialog(voucher)
        assertEquals(voucher, viewModel.uiState.value.selectedVoucherForRedeem)

        viewModel.closeRedeemDialog()
        assertNull(viewModel.uiState.value.selectedVoucherForRedeem)
    }

    @Test
    fun confirmRedeem_deductsPointsAndDisplaysSuccess() = runTest {
        advanceUntilIdle()
        val voucher = initialVouchers[0]

        viewModel.openRedeemDialog(voucher)
        viewModel.confirmRedeem()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.selectedVoucherForRedeem)
        assertNotNull(state.viewingVoucher)
        assertEquals("v-hl-30k", state.viewingVoucher?.voucherId)
        assertNotNull(state.successMessage)
        assertEquals(3_850 - 250, state.profile.pointsBalance)
    }

    @Test
    fun markVoucherUsed_updatesStatus() = runTest {
        advanceUntilIdle()
        viewModel.openRedeemDialog(initialVouchers[0])
        viewModel.confirmRedeem()
        advanceUntilIdle()

        val voucher = viewModel.uiState.value.viewingVoucher!!
        viewModel.markVoucherUsed(voucher.id)
        advanceUntilIdle()

        assertEquals(VoucherStatus.USED, viewModel.uiState.value.viewingVoucher?.status)
    }

    // --- Doubles ---

    private class FakeLoyaltyRepository(
        private val vouchers: List<RewardVoucher>,
    ) : LoyaltyRepository {
        private val _profile = MutableStateFlow(
            LoyaltyProfile(
                userId = 1L,
                pointsBalance = 3_850,
                totalPointsEarned = 3_850,
                tier = LoyaltyTier.SILVER,
            )
        )
        private val _redeemed = MutableStateFlow<List<RedeemedVoucher>>(emptyList())
        private val _txs = MutableStateFlow<List<PointTransaction>>(emptyList())

        override fun observeProfile(userId: Long): Flow<LoyaltyProfile> = _profile
        override fun observeAvailableVouchers(): Flow<List<RewardVoucher>> = MutableStateFlow(vouchers)
        override fun observeRedeemedVouchers(userId: Long): Flow<List<RedeemedVoucher>> = _redeemed
        override fun observePointTransactions(userId: Long): Flow<List<PointTransaction>> = _txs

        override suspend fun earnPoints(userId: Long, basePoints: Int, description: String): Result<Int> {
            val earned = (basePoints * 1.2).toInt()
            _profile.update { it.copy(pointsBalance = it.pointsBalance + earned) }
            return Result.success(earned)
        }

        override suspend fun redeemVoucher(
            userId: Long,
            voucherId: String,
            targetAccountId: Long?,
        ): Result<RedeemedVoucher> {
            val v = vouchers.first { it.id == voucherId }
            _profile.update { it.copy(pointsBalance = it.pointsBalance - v.pointsRequired) }
            val redeemed = RedeemedVoucher(
                id = "red-123",
                voucherId = v.id,
                title = v.title,
                brand = v.brand,
                code = "ME-TEST123",
                category = v.category,
                valueVnd = v.originalValueVnd,
                redeemedAt = System.currentTimeMillis(),
                expiresAt = System.currentTimeMillis() + 86400000L,
            )
            _redeemed.update { listOf(redeemed) + it }
            return Result.success(redeemed)
        }

        override suspend fun markVoucherUsed(redeemedVoucherId: String): Result<Unit> {
            _redeemed.update { list ->
                list.map { if (it.id == redeemedVoucherId) it.copy(status = VoucherStatus.USED) else it }
            }
            return Result.success(Unit)
        }
    }

    private class FakeAccountRepository(
        accounts: List<Account>,
    ) : AccountRepository {
        private val _accounts = MutableStateFlow(accounts)
        override fun observeAccountsByUserId(userId: Long): Flow<List<Account>> = _accounts
        override fun observeAllAccounts(): Flow<List<Account>> = _accounts
        override suspend fun getAccountById(id: Long): Account? = _accounts.value.firstOrNull { it.id == id }
        override suspend fun getAccountByNumber(accountNumber: String): Account? = null
        override suspend fun getAccountsByUserIdSync(userId: Long): List<Account> = _accounts.value
        override suspend fun getAllAccountsSync(): List<Account> = _accounts.value
        override suspend fun createAccount(account: Account): Long = account.id
        override suspend fun updateAccount(account: Account): Int = 1
        override suspend fun count(): Int = _accounts.value.size
        override suspend fun getAccounts(): List<com.mebanking.app.data.model.Account> = emptyList()
        override suspend fun getAccount(id: String): com.mebanking.app.data.model.Account =
            throw NotImplementedError()
    }

    private class FakeSessionManager(
        private var session: UserSession?,
    ) : SessionManager {
        private val _sessionState = MutableStateFlow<SessionState>(
            if (session != null) SessionState.Authenticated(session!!) else SessionState.Unauthenticated
        )
        override val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()
        override val currentSession: UserSession? get() = session

        override suspend fun login(username: String, password: CharSequence): Result<UserSession> =
            Result.failure(com.mebanking.app.domain.model.DomainError.Unauthorized())

        override fun startSession(session: UserSession) {
            this.session = session
            _sessionState.value = SessionState.Authenticated(session)
        }

        override fun expireSession() {
            session = null
            _sessionState.value = SessionState.Expired
        }

        override fun logout() {
            session = null
            _sessionState.value = SessionState.Unauthenticated
        }

        override fun reset() {
            session = null
            _sessionState.value = SessionState.Unauthenticated
        }
    }
}
