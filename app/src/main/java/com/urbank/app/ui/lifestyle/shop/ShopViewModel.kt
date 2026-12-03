package com.urbank.app.ui.lifestyle.shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.local.entity.lifestyle.OrderEntity
import com.urbank.app.data.local.entity.lifestyle.ProductEntity
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.data.repository.SecurityRepository
import com.urbank.app.data.repository.TransactionRepository
import com.urbank.app.data.repository.lifestyle.LifestyleRepository
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.DomainError
import com.urbank.app.domain.model.UserState
import com.urbank.app.domain.service.OtpService
import com.urbank.app.domain.service.SessionManager
import com.urbank.app.ui.common.CoreBankingAuthSupport
import com.urbank.app.ui.common.TransactionReceipt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ShopUiState(
    val products: List<ProductEntity> = emptyList(),
    val orderHistory: List<OrderEntity> = emptyList(),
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
    val showOtpDialog: Boolean = false,
    val simulatedOtpCode: String = "123456",
    val isVerifyingOtp: Boolean = false,
    val otpErrorMessage: String? = null,
    val showFaceDialog: Boolean = false,
    val isVerifyingFace: Boolean = false,
    val faceErrorMessage: String? = null,
    val faceReasonMessage: String? = null,
    val pendingAmount: Long = 0L,
    val completedReceipt: TransactionReceipt? = null,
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
    private val otpService: OtpService? = null,
    private val securityRepository: SecurityRepository? = null,
    private val transactionRepository: TransactionRepository? = null,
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

        viewModelScope.launch {
            lifestyleRepository.getOrders(session.userId).collect { list ->
                _uiState.update { it.copy(orderHistory = list) }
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
            val nextQty = (existing?.second ?: 0) + 1
            if (nextQty > product.stock) {
                return@update state.copy(errorMessage = "Sản phẩm ${product.name} chỉ còn ${product.stock} chiếc trong kho")
            }
            current[product.id] = Pair(product, nextQty)
            state.copy(cartItems = current, errorMessage = null)
        }
    }

    fun updateQuantity(productId: Long, delta: Int) {
        _uiState.update { state ->
            val current = state.cartItems.toMutableMap()
            val existing = current[productId] ?: return@update state
            val newQty = existing.second + delta
            if (newQty <= 0) {
                current.remove(productId)
                state.copy(cartItems = current, errorMessage = null)
            } else if (newQty > existing.first.stock) {
                state.copy(errorMessage = "Sản phẩm ${existing.first.name} chỉ còn ${existing.first.stock} chiếc trong kho")
            } else {
                current[productId] = Pair(existing.first, newQty)
                state.copy(cartItems = current, errorMessage = null)
            }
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

    fun requestAuthAndCheckout() {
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
        val total = state.totalCartAmount
        if (account.balance < total) {
            _uiState.update { it.copy(errorMessage = "Số dư không đủ để thanh toán đơn hàng") }
            return
        }

        viewModelScope.launch {
            val challenge = CoreBankingAuthSupport.evaluateAuthChallenge(
                userId = session.userId,
                amount = total,
                accounts = state.accounts,
                otpService = otpService,
                securityRepository = securityRepository,
                transactionRepository = transactionRepository,
            )
            if (challenge.requiresAuth) {
                _uiState.update {
                    it.copy(
                        pendingAmount = total,
                        simulatedOtpCode = challenge.simulatedOtpCode,
                        showFaceDialog = challenge.requiresBiometricFirst,
                        showOtpDialog = !challenge.requiresBiometricFirst,
                        faceReasonMessage = challenge.reasonText,
                        otpErrorMessage = null,
                        faceErrorMessage = null,
                    )
                }
            } else {
                checkout()
            }
        }
    }

    fun onVerifyOtp(code: String) {
        val session = sessionManager.currentSession ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingOtp = true, otpErrorMessage = null) }
            if (CoreBankingAuthSupport.verifySmartOtpOrPin(session.userId, code, otpService, securityRepository)) {
                _uiState.update { it.copy(isVerifyingOtp = false, showOtpDialog = false) }
                checkout()
            } else {
                _uiState.update {
                    it.copy(
                        isVerifyingOtp = false,
                        otpErrorMessage = "Mã PIN Smart OTP không chính xác hoặc đã hết hạn",
                    )
                }
            }
        }
    }

    fun onVerifyFaceWithPin(code: String) {
        val session = sessionManager.currentSession ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingFace = true, faceErrorMessage = null, otpErrorMessage = null) }
            if (CoreBankingAuthSupport.verifySmartOtpOrPin(session.userId, code, otpService, securityRepository)) {
                _uiState.update { it.copy(isVerifyingFace = false, showFaceDialog = false) }
                checkout()
            } else {
                _uiState.update {
                    it.copy(
                        isVerifyingFace = false,
                        otpErrorMessage = "Mã PIN Smart OTP không chính xác hoặc đã hết hạn",
                    )
                }
            }
        }
    }

    fun onResendOtp() {
        val session = sessionManager.currentSession ?: return
        viewModelScope.launch {
            CoreBankingAuthSupport.resendOtp(session.userId, otpService)?.let { code ->
                _uiState.update { it.copy(simulatedOtpCode = code, otpErrorMessage = null) }
            }
        }
    }

    fun dismissOtpDialog() {
        _uiState.update { it.copy(showOtpDialog = false, isVerifyingOtp = false, otpErrorMessage = null) }
    }

    fun dismissFaceDialog() {
        _uiState.update { it.copy(showFaceDialog = false, isVerifyingFace = false, faceErrorMessage = null, otpErrorMessage = null) }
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
                val receipt = TransactionReceipt(
                    transactionId = order.id.takeIf { it > 0L } ?: (System.currentTimeMillis() % 1_000_000L),
                    amount = order.totalAmount,
                    transactionType = "Thanh toán Ur-Shop",
                    fromAccountNumber = account.accountNumber,
                    fromAccountName = session.fullName.ifBlank { UserState.DEFAULT_HOLDER_NAME },
                    toAccountNumber = order.orderCode,
                    toAccountName = "Ur-Shop (${order.itemCount} sản phẩm)",
                    bankName = "Ur-Shop • Luxury Store",
                    timestamp = System.currentTimeMillis(),
                    note = "Đơn ${order.orderCode} • ${order.itemCount} món • Giao tới ${order.shippingAddress}",
                )
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isCartOpen = false,
                        cartItems = emptyMap(),
                        successOrder = order,
                        completedReceipt = receipt,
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
        _uiState.update { it.copy(successOrder = null, completedReceipt = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
