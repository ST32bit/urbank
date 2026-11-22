package com.mebanking.app.ui.lifestyle.shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.local.entity.lifestyle.OrderEntity
import com.mebanking.app.data.local.entity.lifestyle.ProductEntity
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.data.repository.lifestyle.LifestyleRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.service.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ShopUiState(
    val products: List<ProductEntity> = emptyList(),
    val selectedCategory: String = "Tất cả",
    val cartItems: Map<Long, Pair<ProductEntity, Int>> = emptyMap(),
    val shippingAddress: String = "Số 19 Nguyễn Hữu Thọ, Phường Tân Phong, Quận 7, TP.HCM",
    val contactPhone: String = "0901234567",
    val accounts: List<Account> = emptyList(),
    val selectedAccount: Account? = null,
    val isCartOpen: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successOrder: OrderEntity? = null,
) {
    val totalCartAmount: Long
        get() = cartItems.values.sumOf { (prod, qty) -> prod.price * qty }

    val totalItemCount: Int
        get() = cartItems.values.sumOf { it.second }
}

class ShopViewModel(
    private val lifestyleRepository: LifestyleRepository,
    private val accountRepository: AccountRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ShopUiState())
    val uiState: StateFlow<ShopUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        val session = sessionManager.currentSession ?: return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                accountRepository.observeAccountsByUserId(session.userId).collect { accs ->
                    _uiState.update { state ->
                        state.copy(
                            accounts = accs,
                            selectedAccount = state.selectedAccount ?: accs.firstOrNull(),
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }

        viewModelScope.launch {
            lifestyleRepository.getProducts().collect { allProducts ->
                _uiState.update { state ->
                    val filtered = if (state.selectedCategory == "Tất cả") {
                        allProducts
                    } else {
                        allProducts.filter { it.category == state.selectedCategory }
                    }
                    state.copy(products = filtered, isLoading = false)
                }
            }
        }
    }

    fun onCategorySelected(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
        loadData()
    }

    fun addToCart(product: ProductEntity) {
        _uiState.update { state ->
            val current = state.cartItems.toMutableMap()
            val existing = current[product.id]
            val newQty = (existing?.second ?: 0) + 1
            current[product.id] = Pair(product, newQty)
            state.copy(cartItems = current)
        }
    }

    fun updateQuantity(productId: Long, delta: Int) {
        _uiState.update { state ->
            val current = state.cartItems.toMutableMap()
            val existing = current[productId] ?: return@update state
            val newQty = existing.second + delta
            if (newQty <= 0) {
                current.remove(productId)
            } else {
                current[productId] = Pair(existing.first, newQty)
            }
            state.copy(cartItems = current)
        }
    }

    fun openCart() {
        _uiState.update { it.copy(isCartOpen = true) }
    }

    fun closeCart() {
        _uiState.update { it.copy(isCartOpen = false) }
    }

    fun onAddressChanged(address: String) {
        _uiState.update { it.copy(shippingAddress = address) }
    }

    fun onPhoneChanged(phone: String) {
        _uiState.update { it.copy(contactPhone = phone) }
    }

    fun onAccountSelected(account: Account) {
        _uiState.update { it.copy(selectedAccount = account) }
    }

    fun checkout() {
        val state = _uiState.value
        val items = state.cartItems.values.toList()
        val account = state.selectedAccount
        val session = sessionManager.currentSession

        if (items.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Giỏ hàng đang trống") }
            return
        }

        if (account == null || session == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn tài khoản thanh toán") }
            return
        }

        if (account.balance < state.totalCartAmount) {
            _uiState.update { it.copy(errorMessage = "Số dư không đủ để thanh toán đơn hàng") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = lifestyleRepository.checkoutOrder(
                userId = session.userId,
                fromAccountId = account.id,
                items = items,
                shippingAddress = state.shippingAddress.trim(),
                contactPhone = state.contactPhone.trim(),
            )

            result.onSuccess { order ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isCartOpen = false,
                        cartItems = emptyMap(),
                        successOrder = order,
                    )
                }
            }.onFailure { error ->
                val msg = when (error) {
                    is DomainError.InsufficientFunds -> "Số dư tài khoản không đủ"
                    else -> error.message ?: "Thanh toán đơn hàng thất bại"
                }
                _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
            }
        }
    }

    fun dismissSuccess() {
        _uiState.update { it.copy(successOrder = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
