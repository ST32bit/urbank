package com.mebanking.app.ui.officer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.local.dao.UserDao
import com.mebanking.app.data.local.entity.UserEntity
import com.mebanking.app.data.repository.AccountRepository
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.toDomainError
import com.mebanking.app.domain.service.AccountService
import com.mebanking.app.domain.service.FaceRecognitionService
import com.mebanking.app.domain.service.OfficerCustomerService
import com.mebanking.app.domain.service.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OfficerUiState(
    val isLoading: Boolean = true,
    val customers: List<UserEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedCustomer: UserEntity? = null,
    val customerAccounts: List<Account> = emptyList(),
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,

    // New customer form
    val newUsername: String = "",
    val newPassword: String = "",
    val newFullName: String = "",
    val newEmail: String = "",
    val newPhone: String = "",
    val isNewCustomerKycVerified: Boolean = false,

    // Edit customer dialog
    val showEditCustomerDialog: Boolean = false,
    val editFullName: String = "",
    val editEmail: String = "",
    val editPhone: String = "",
    val editKycVerified: Boolean = false,

    // Modify interest rate dialog
    val showInterestDialog: Boolean = false,
    val selectedSavingAccount: Account? = null,
    val interestRateInput: String = "",
) {
    val filteredCustomers: List<UserEntity>
        get() = if (searchQuery.isBlank()) {
            customers
        } else {
            customers.filter {
                it.fullName.contains(searchQuery, ignoreCase = true) ||
                    it.username.contains(searchQuery, ignoreCase = true) ||
                    it.phone.contains(searchQuery) ||
                    it.email.contains(searchQuery, ignoreCase = true)
            }
        }
}

class OfficerViewModel(
    private val officerCustomerService: OfficerCustomerService,
    private val accountService: AccountService,
    private val accountRepository: AccountRepository,
    private val userDao: UserDao,
    private val sessionManager: SessionManager,
    private val faceRecognitionService: FaceRecognitionService? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OfficerUiState())
    val uiState: StateFlow<OfficerUiState> = _uiState.asStateFlow()

    init {
        loadCustomers()
    }

    fun loadCustomers() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                userDao.getAll().collect { allUsers ->
                    val customersOnly = allUsers.filter { it.role == Role.CUSTOMER }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            customers = customersOnly,
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.toDomainError().message) }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onCustomerSelected(customer: UserEntity) {
        viewModelScope.launch {
            try {
                val accounts = accountRepository.getAccountsByUserIdSync(customer.id)
                _uiState.update {
                    it.copy(
                        selectedCustomer = customer,
                        customerAccounts = accounts,
                        editFullName = customer.fullName,
                        editEmail = customer.email,
                        editPhone = customer.phone,
                        editKycVerified = customer.kycVerified,
                    )
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(selectedCustomer = customer, customerAccounts = emptyList()) }
            }
        }
    }

    // New Customer form handlers
    fun onNewUsernameChanged(v: String) = _uiState.update { it.copy(newUsername = v) }
    fun onNewPasswordChanged(v: String) = _uiState.update { it.copy(newPassword = v) }
    fun onNewFullNameChanged(v: String) = _uiState.update { it.copy(newFullName = v) }
    fun onNewEmailChanged(v: String) = _uiState.update { it.copy(newEmail = v) }
    fun onNewPhoneChanged(v: String) = _uiState.update { it.copy(newPhone = v) }
    fun onNewKycChanged(v: Boolean) = _uiState.update { it.copy(isNewCustomerKycVerified = v) }

    fun createCustomer() {
        val s = _uiState.value
        if (s.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            val result = officerCustomerService.createCustomer(
                username = s.newUsername,
                rawPassword = s.newPassword,
                fullName = s.newFullName,
                email = s.newEmail,
                phone = s.newPhone,
                kycVerified = s.isNewCustomerKycVerified,
            )
            result
                .onSuccess { newUserId ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = "Tạo tài khoản khách hàng thành công (Mã KH #$newUserId)",
                            newUsername = "",
                            newPassword = "",
                            newFullName = "",
                            newEmail = "",
                            newPhone = "",
                            isNewCustomerKycVerified = false,
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.toDomainError().message ?: "Không thể tạo tài khoản",
                        )
                    }
                }
        }
    }

    // Edit Customer
    fun openEditCustomerDialog() = _uiState.update { it.copy(showEditCustomerDialog = true) }
    fun closeEditCustomerDialog() = _uiState.update { it.copy(showEditCustomerDialog = false) }
    fun onEditFullNameChanged(v: String) = _uiState.update { it.copy(editFullName = v) }
    fun onEditEmailChanged(v: String) = _uiState.update { it.copy(editEmail = v) }
    fun onEditPhoneChanged(v: String) = _uiState.update { it.copy(editPhone = v) }
    fun onEditKycChanged(v: Boolean) = _uiState.update { it.copy(editKycVerified = v) }

    fun saveCustomerProfile() {
        val customer = _uiState.value.selectedCustomer ?: return
        val s = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            val result = officerCustomerService.updateCustomerProfile(
                targetUserId = customer.id,
                fullName = s.editFullName,
                email = s.editEmail,
                phone = s.editPhone,
                kycVerified = s.editKycVerified,
            )
            result
                .onSuccess {
                    val updated = customer.copy(
                        fullName = s.editFullName,
                        email = s.editEmail,
                        phone = s.editPhone,
                        kycVerified = s.editKycVerified,
                    )
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showEditCustomerDialog = false,
                            selectedCustomer = updated,
                            successMessage = "Cập nhật hồ sơ khách hàng thành công",
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.toDomainError().message ?: "Cập nhật thất bại",
                        )
                    }
                }
        }
    }

    // Modify Saving Interest Rate
    fun openModifyInterestDialog(account: Account) {
        _uiState.update {
            it.copy(
                showInterestDialog = true,
                selectedSavingAccount = account,
                interestRateInput = account.interestRate.toString(),
            )
        }
    }

    fun closeModifyInterestDialog() {
        _uiState.update { it.copy(showInterestDialog = false, selectedSavingAccount = null) }
    }

    fun onInterestRateInputChanged(v: String) = _uiState.update { it.copy(interestRateInput = v) }

    fun saveInterestRate() {
        val account = _uiState.value.selectedSavingAccount ?: return
        val session = sessionManager.currentSession ?: return
        val rate = _uiState.value.interestRateInput.toDoubleOrNull()
        if (rate == null || rate < 0.0 || rate > 25.0) {
            _uiState.update { it.copy(errorMessage = "Lãi suất không hợp lệ (0% - 25%/năm)") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            val result = accountService.modifySavingInterestRate(
                accountId = account.id,
                newRate = rate,
                officerSession = session,
            )
            result
                .onSuccess { updatedAccount ->
                    val updatedAccounts = _uiState.value.customerAccounts.map {
                        if (it.id == updatedAccount.id) updatedAccount else it
                    }
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showInterestDialog = false,
                            customerAccounts = updatedAccounts,
                            successMessage = "Điều chỉnh lãi suất thành công: ${rate}%/năm",
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.toDomainError().message ?: "Không thể sửa lãi suất",
                        )
                    }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
