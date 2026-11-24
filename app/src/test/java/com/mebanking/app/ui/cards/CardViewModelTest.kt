package com.mebanking.app.ui.cards

import com.mebanking.app.data.local.entity.AccountEntity
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.CardRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.BankCard
import com.mebanking.app.domain.model.CardSkin
import com.mebanking.app.domain.model.CardType
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.SessionState
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.service.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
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
class CardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val testSession = UserSession(
        userId = 1L,
        username = "customer1",
        role = Role.CUSTOMER,
        fullName = "Nguyễn Văn Khách",
    )

    private val testAccounts = listOf(
        Account(
            id = 10L,
            userId = 1L,
            accountNumber = "100123456789",
            accountType = AccountType.CHECKING,
            balance = 50_000_000L,
            status = "ACTIVE",
        ),
    )

    private val testCards = listOf(
        BankCard(
            id = 101L,
            userId = 1L,
            accountId = 10L,
            cardNumber = "9704 2201 8888 1234",
            cardHolderName = "NGUYEN VAN KHACH",
            expiryDate = "08/29",
            cvv = "886",
            cardType = CardType.NAPAS_DEBIT,
            isLocked = false,
            isOnlinePaymentEnabled = true,
            isInternationalPaymentEnabled = false,
            dailyLimit = 50_000_000L,
        ),
        BankCard(
            id = 102L,
            userId = 1L,
            accountId = 10L,
            cardNumber = "4532 0188 9922 4321",
            cardHolderName = "NGUYEN VAN KHACH",
            expiryDate = "11/30",
            cvv = "359",
            cardType = CardType.VISA_PLATINUM,
            isLocked = false,
            isOnlinePaymentEnabled = true,
            isInternationalPaymentEnabled = true,
            dailyLimit = 100_000_000L,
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
        override suspend fun login(username: String, password: CharSequence): Result<UserSession> =
            Result.failure(DomainError.Unauthorized())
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
        override suspend fun getAccounts(): List<com.mebanking.app.data.model.Account> = emptyList()
        override suspend fun getAccount(id: String): com.mebanking.app.data.model.Account =
            com.mebanking.app.data.model.Account("1", "test", "ACC", 0L, "VND")
    }

    private class FakeCardRepository(initialCards: List<BankCard>) : CardRepository {
        private val _cards = MutableStateFlow(initialCards)

        override fun observeCardsByUserId(userId: Long): Flow<List<BankCard>> {
            return _cards.map { list -> list.filter { it.userId == userId } }
        }

        override suspend fun toggleCardLock(cardId: Long): Result<Boolean> {
            var updated: Boolean? = null
            _cards.update { list ->
                list.map { card ->
                    if (card.id == cardId) {
                        val next = !card.isLocked
                        updated = next
                        card.copy(isLocked = next)
                    } else card
                }
            }
            return updated?.let { Result.success(it) } ?: Result.failure(DomainError.NotFound())
        }

        override suspend fun toggleOnlinePayment(cardId: Long): Result<Boolean> {
            var updated: Boolean? = null
            _cards.update { list ->
                list.map { card ->
                    if (card.id == cardId) {
                        val next = !card.isOnlinePaymentEnabled
                        updated = next
                        card.copy(isOnlinePaymentEnabled = next)
                    } else card
                }
            }
            return updated?.let { Result.success(it) } ?: Result.failure(DomainError.NotFound())
        }

        override suspend fun toggleInternationalPayment(cardId: Long): Result<Boolean> {
            var updated: Boolean? = null
            _cards.update { list ->
                list.map { card ->
                    if (card.id == cardId) {
                        val next = !card.isInternationalPaymentEnabled
                        updated = next
                        card.copy(isInternationalPaymentEnabled = next)
                    } else card
                }
            }
            return updated?.let { Result.success(it) } ?: Result.failure(DomainError.NotFound())
        }

        override suspend fun updateDailyLimit(cardId: Long, newLimit: Long): Result<Unit> {
            _cards.update { list ->
                list.map { if (it.id == cardId) it.copy(dailyLimit = newLimit) else it }
            }
            return Result.success(Unit)
        }

        override suspend fun updateCardSkin(cardId: Long, skin: CardSkin): Result<Unit> {
            _cards.update { list ->
                list.map {
                    if (it.id == cardId) {
                        it.copy(
                            startGradientHex = skin.startGradientHex,
                            endGradientHex = skin.endGradientHex,
                        )
                    } else it
                }
            }
            return Result.success(Unit)
        }

        override suspend fun issueVirtualCard(userId: Long, accountId: Long, holderName: String): Result<BankCard> {
            val newCard = BankCard(
                id = 999L,
                userId = userId,
                accountId = accountId,
                cardNumber = "5300 1111 2222 3333",
                cardHolderName = holderName,
                expiryDate = "12/31",
                cvv = "999",
                cardType = CardType.MASTERCARD_VIRTUAL,
            )
            _cards.update { it + newCard }
            return Result.success(newCard)
        }
    }

    @Test
    fun loadData_populatesCardsAndAccounts() = runTest {
        val viewModel = CardViewModel(
            cardRepository = FakeCardRepository(testCards),
            accountRepository = FakeAccountRepository(testAccounts),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(2, state.cards.size)
        assertEquals(1, state.accounts.size)
        assertEquals(101L, state.selectedCard?.id)
    }

    @Test
    fun onSelectCard_updatesSelectionAndResetsVisibility() = runTest {
        val viewModel = CardViewModel(
            cardRepository = FakeCardRepository(testCards),
            accountRepository = FakeAccountRepository(testAccounts),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        viewModel.toggleCvvVisibility()
        viewModel.toggleCardNumberVisibility()
        assertTrue(viewModel.uiState.value.isCvvVisible)
        assertTrue(viewModel.uiState.value.isCardNumberVisible)

        viewModel.onSelectCard(1)
        val state = viewModel.uiState.value
        assertEquals(1, state.selectedCardIndex)
        assertEquals(102L, state.selectedCard?.id)
        assertFalse(state.isCvvVisible)
        assertFalse(state.isCardNumberVisible)
    }

    @Test
    fun toggleCardLock_updatesLockState() = runTest {
        val viewModel = CardViewModel(
            cardRepository = FakeCardRepository(testCards),
            accountRepository = FakeAccountRepository(testAccounts),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        viewModel.toggleCardLock(101L)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.cards.first { it.id == 101L }.isLocked)
        assertNotNull(state.successMessage)
    }

    @Test
    fun updateDailyLimit_updatesCardLimit() = runTest {
        val viewModel = CardViewModel(
            cardRepository = FakeCardRepository(testCards),
            accountRepository = FakeAccountRepository(testAccounts),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        viewModel.updateDailyLimit(101L, 20_000_000L)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(20_000_000L, state.cards.first { it.id == 101L }.dailyLimit)
        assertFalse(state.showLimitDialog)
    }

    @Test
    fun issueVirtualCard_addsCardToState() = runTest {
        val viewModel = CardViewModel(
            cardRepository = FakeCardRepository(testCards),
            accountRepository = FakeAccountRepository(testAccounts),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        viewModel.issueVirtualCard(10L)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(3, state.cards.size)
        assertTrue(state.cards.any { it.cardType == CardType.MASTERCARD_VIRTUAL })
        assertNotNull(state.successMessage)
    }

    @Test
    fun applyCardSkin_updatesSkinAndDialogState() = runTest {
        val viewModel = CardViewModel(
            cardRepository = FakeCardRepository(testCards),
            accountRepository = FakeAccountRepository(testAccounts),
            sessionManager = FakeSessionManager(testSession),
        )
        advanceUntilIdle()

        viewModel.showSkinPicker(true)
        assertTrue(viewModel.uiState.value.showSkinDialog)

        viewModel.applyCardSkin(101L, CardSkin.ROYAL_GOLD)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.showSkinDialog)
        val updatedCard = state.cards.first { it.id == 101L }
        assertEquals(CardSkin.ROYAL_GOLD.startGradientHex, updatedCard.startGradientHex)
        assertEquals(CardSkin.ROYAL_GOLD.endGradientHex, updatedCard.endGradientHex)
        assertEquals(CardSkin.ROYAL_GOLD, updatedCard.currentSkin)
        assertNotNull(state.successMessage)
    }
}
