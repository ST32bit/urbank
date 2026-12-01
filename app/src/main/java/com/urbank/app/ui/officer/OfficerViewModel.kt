package com.urbank.app.ui.officer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.local.dao.UserDao
import com.urbank.app.data.local.entity.UserEntity
import com.urbank.app.data.remote.FirebaseCloudSyncService
import com.urbank.app.data.repository.AccountRepository
import com.urbank.app.data.repository.NotificationRepository
import com.urbank.app.data.repository.SecurityRepository
import com.urbank.app.data.repository.TransactionRepository
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.model.BankNotification
import com.urbank.app.domain.model.CounterWithdrawalTicket
import com.urbank.app.domain.model.LimitChangeRequest
import com.urbank.app.domain.model.LimitRequestStatus
import com.urbank.app.domain.model.NotificationType
import com.urbank.app.domain.model.Role
import com.urbank.app.domain.model.toDomainError
import com.urbank.app.domain.service.AccountService
import com.urbank.app.domain.service.FaceRecognitionService
import com.urbank.app.domain.service.OfficerCustomerService
import com.urbank.app.domain.service.SessionManager
import com.urbank.app.domain.util.CurrencyFormatter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OfficerUiState(
    val isLoading: Boolean = true,
    val customers: List<UserEntity> = emptyList(),
    val pendingAccounts: List<Account> = emptyList(),
    val pendingLimitRequests: List<LimitChangeRequest> = emptyList(),
    val pendingCounterWithdrawals: List<CounterWithdrawalTicket> = emptyList(),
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
    val globalSavingRateInput: String = "5.8",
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
    private val securityRepository: SecurityRepository? = null,
    private val transactionRepository: TransactionRepository? = null,
    private val notificationRepository: NotificationRepository? = null,
    private val cloudSyncService: FirebaseCloudSyncService? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OfficerUiState())
    val uiState: StateFlow<OfficerUiState> = _uiState.asStateFlow()

    init {
        loadCustomers()
        observePendingApprovals()
        observeLimitRequestsAndCounterWithdrawals()
    }

    private fun observeLimitRequestsAndCounterWithdrawals() {
        val secRepo = securityRepository ?: return
        viewModelScope.launch {
            try {
                secRepo.observeAllLimitRequests().collect { list ->
                    _uiState.update {
                        it.copy(pendingLimitRequests = list.filter { req -> req.status == LimitRequestStatus.PENDING })
                    }
                }
            } catch (_: Exception) {
            }
        }
        viewModelScope.launch {
            try {
                secRepo.observeAllCounterWithdrawals().collect { tickets ->
                    _uiState.update {
                        it.copy(pendingCounterWithdrawals = tickets.filter { t -> t.status == "PENDING" })
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    fun reviewLimitRequest(request: LimitChangeRequest, approve: Boolean) {
        val secRepo = securityRepository ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            val result = secRepo.reviewLimitChangeRequest(
                requestId = request.id,
                approve = approve,
                reviewerNote = if (approve) "Đã duyệt bởi nhân viên ngân hàng" else "Chưa đáp ứng điều kiện nâng hạn mức",
            )
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        successMessage = if (approve) {
                            "Đã phê duyệt đổi hạn mức cho ${request.fullName} & gửi thông báo!"
                        } else {
                            "Đã từ chối yêu cầu đổi hạn mức của ${request.fullName} & gửi thông báo!"
                        },
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = err.message ?: "Không thể xử lý yêu cầu hạn mức")
                }
            }
        }
    }

    fun confirmCounterWithdrawal(ticket: CounterWithdrawalTicket) {
        val secRepo = securityRepository ?: return
        val txRepo = transactionRepository ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                val acc = accountRepository.getAccountById(ticket.accountId)
                if (acc == null || acc.balance < ticket.amount) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = "Số dư tài khoản ${ticket.accountNumber} không đủ để chi tiền tại quầy!",
                        )
                    }
                    return@launch
                }
                val idemKey = "cw_dispense_${ticket.ticketCode}"
                val txRes = txRepo.executeWithdrawal(
                    accountId = ticket.accountId,
                    amount = ticket.amount,
                    note = "Rút tiền mặt tại quầy (${ticket.branchName}) • Mã ${ticket.ticketCode}",
                    idempotencyKey = idemKey,
                )
                txRes.onSuccess { res ->
                    secRepo.markCounterWithdrawalDispensed(ticket.ticketCode)
                    secRepo.recordDailySpend(ticket.userId, ticket.amount)
                    notificationRepository?.addNotification(
                        BankNotification(
                            userId = ticket.userId,
                            title = "Quầy đã chi tiền thành công",
                            message = "Giao dịch viên đã chi ${CurrencyFormatter.formatVnd(ticket.amount)} cho phiếu ${ticket.ticketCode} tại ${ticket.branchName}.",
                            type = NotificationType.BALANCE_FLUCTUATION,
                            amountChange = -ticket.amount,
                        ),
                    )
                    accountRepository.getAccountById(ticket.accountId)?.let { updatedAcc ->
                        cloudSyncService?.pushAccountAsync(updatedAcc)
                    }
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = "Đã chi ${CurrencyFormatter.formatVnd(ticket.amount)} cho phiếu ${ticket.ticketCode} (#${res.transactionId})",
                        )
                    }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(isSubmitting = false, errorMessage = err.message ?: "Chi tiền tại quầy thất bại")
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = e.toDomainError().message ?: "Chi tiền tại quầy thất bại")
                }
            }
        }
    }

    private fun observePendingApprovals() {
        viewModelScope.launch {
            try {
                accountRepository.observeAllAccounts().collect { all ->
                    _uiState.update {
                        it.copy(pendingAccounts = all.filter { acc -> acc.status.equals("PENDING_APPROVAL", ignoreCase = true) })
                    }
                }
            } catch (_: Exception) {
                // Keep existing list
            }
        }
    }

    fun approvePendingAccount(account: Account) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                accountRepository.updateAccount(account.copy(status = "ACTIVE"))
                val owner = _uiState.value.customers.firstOrNull { it.id == account.userId }
                if (owner != null && !owner.kycVerified) {
                    officerCustomerService.updateCustomerProfile(
                        targetUserId = owner.id,
                        fullName = owner.fullName,
                        email = owner.email,
                        phone = owner.phone,
                        kycVerified = true,
                    )
                }
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        successMessage = "Đã phê duyệt & kích hoạt tài khoản ${account.accountNumber}!",
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = e.toDomainError().message ?: "Phê duyệt thất bại")
                }
            }
        }
    }

    fun rejectPendingAccount(account: Account) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                accountRepository.updateAccount(account.copy(status = "REJECTED"))
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        successMessage = "Đã từ chối hồ sơ mở tài khoản ${account.accountNumber}",
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = e.toDomainError().message ?: "Từ chối thất bại")
                }
            }
        }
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
    fun onNewPhoneChanged(v: String) = _uiState.update { it.copy(newPhone = v.filter(Char::isDigit).take(10)) }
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
    fun onEditPhoneChanged(v: String) = _uiState.update { it.copy(editPhone = v.filter(Char::isDigit).take(10)) }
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

    fun onGlobalSavingRateChanged(v: String) = _uiState.update { it.copy(globalSavingRateInput = v) }

    fun applyGlobalSavingRate() {
        val session = sessionManager.currentSession ?: return
        val rate = _uiState.value.globalSavingRateInput.toDoubleOrNull()
        if (rate == null || rate < 0.0 || rate > 20.0) {
            _uiState.update { it.copy(errorMessage = "Lãi suất chính sách không hợp lệ (0% - 20%/năm)") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            try {
                var updatedCount = 0
                for (cust in _uiState.value.customers) {
                    val accs = accountRepository.getAccountsByUserIdSync(cust.id)
                    for (acc in accs) {
                        if (acc.accountType == AccountType.SAVING) {
                            val res = accountService.modifySavingInterestRate(acc.id, rate, session)
                            if (res.isSuccess) updatedCount++
                        }
                    }
                }
                // Broadcast: every user is informed once the rate synchronisation completes.
                val notificationRepo = notificationRepository
                if (notificationRepo != null) {
                    val allUserIds = runCatching {
                        userDao.getAll().firstOrNull().orEmpty().map { it.id }
                    }.getOrDefault(emptyList())
                    (allUserIds + _uiState.value.customers.map { it.id })
                        .distinct()
                        .forEach { customerId ->
                            notificationRepo.addNotification(
                                BankNotification(
                                    userId = customerId,
                                    title = "Lãi suất tiết kiệm đã được đồng bộ",
                                    message = "UrBank đã cập nhật lãi suất tiết kiệm mới ${rate}%/năm cho các sổ tiết kiệm. Vui lòng kiểm tra chi tiết trong ứng dụng.",
                                    type = NotificationType.SYSTEM,
                                ),
                            )
                        }
                }
                val refreshed = _uiState.value.selectedCustomer?.let {
                    accountRepository.getAccountsByUserIdSync(it.id)
                } ?: _uiState.value.customerAccounts
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        customerAccounts = refreshed,
                        successMessage = "Đã đồng bộ lãi suất tiết kiệm ${rate}%/năm cho $updatedCount sổ tiết kiệm!",
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = e.toDomainError().message ?: "Đồng bộ lãi suất thất bại")
                }
            }
        }
    }

    fun markCustomerEkycVerified(customer: UserEntity) {
        val session = sessionManager.currentSession ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = officerCustomerService.updateCustomerProfile(
                targetUserId = customer.id,
                fullName = customer.fullName,
                email = customer.email,
                phone = customer.phone,
                kycVerified = true,
            )
            result.onSuccess {
                val updated = customer.copy(kycVerified = true)
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        selectedCustomer = updated,
                        successMessage = "Đã lưu ảnh khuôn mặt eKYC & xác thực sinh trắc học cho ${customer.fullName}",
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = err.toDomainError().message ?: "Cập nhật eKYC thất bại")
                }
            }
        }
    }

    fun saveInterestRate() {
        val account = _uiState.value.selectedSavingAccount ?: return
        val session = sessionManager.currentSession ?: return
        val rate = _uiState.value.interestRateInput.toDoubleOrNull()
        if (rate == null || rate < 0.0 || rate > 20.0) {
            _uiState.update { it.copy(errorMessage = "Lãi suất không hợp lệ (0% - 20%/năm)") }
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
