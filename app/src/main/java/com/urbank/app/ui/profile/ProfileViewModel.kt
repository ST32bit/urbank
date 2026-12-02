package com.urbank.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.local.dao.UserDao
import com.urbank.app.data.local.security.PasswordHasher
import com.urbank.app.data.repository.SecurityRepository
import com.urbank.app.domain.model.LimitChangeRequest
import com.urbank.app.domain.model.LimitRequestStatus
import com.urbank.app.domain.model.Role
import com.urbank.app.domain.model.UserSession
import com.urbank.app.domain.service.SessionManager
import com.urbank.app.ui.theme.ThemeManager
import com.urbank.app.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TrustedDevice(
    val id: String,
    val deviceName: String,
    val osInfo: String,
    val lastActive: String,
    val isCurrent: Boolean = false,
)

data class ProfileUiState(
    val isLoading: Boolean = false,
    val userId: Long = 0L,
    val fullName: String = "",
    val username: String = "",
    val email: String = "",
    val phone: String = "",
    val idNumberMasked: String = "",
    val cccd: String = "",
    val dateOfBirth: String = "",
    val isKycVerified: Boolean = true,
    val membershipTier: String = "Ur-Priority Diamond",
    val role: Role = Role.CUSTOMER,
    val isBiometricsEnabled: Boolean = true,
    val isPrivacyModeEnabled: Boolean = false,
    val dailyTransferLimit: Long = com.urbank.app.domain.model.UserState.DEFAULT_DAILY_LIMIT_VND,
    val smartOtpPin: String = "123456",
    val trustedDevices: List<TrustedDevice> = emptyList(),
    val limitRequests: List<LimitChangeRequest> = emptyList(),
    val showChangePinDialog: Boolean = false,
    val showChangePasswordDialog: Boolean = false,
    val showContactOfficerDialog: Boolean = false,
    val showLimitDialog: Boolean = false,
    val showEditProfileDialog: Boolean = false,
    val showLogoutConfirmDialog: Boolean = false,
    val showDisableBiometricConfirmDialog: Boolean = false,
    val themeMode: ThemeMode = ThemeManager.themeMode.value,
    val errorMessage: String? = null,
    val successMessage: String? = null,
) {
    val pendingLimitRequest: LimitChangeRequest?
        get() = limitRequests.firstOrNull { it.status == LimitRequestStatus.PENDING }
}

class ProfileViewModel(
    private val sessionManager: SessionManager,
    private val userDao: UserDao? = null,
    private val securityRepository: SecurityRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadUserProfile()
        observeTheme()
        observeSecurityPersistence()
    }

    private fun observeSecurityPersistence() {
        val repo = securityRepository ?: return
        val userId = sessionManager.currentSession?.userId ?: return
        val fmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        viewModelScope.launch {
            repo.observeSettings(userId).collect { settings ->
                _uiState.update {
                    it.copy(isBiometricsEnabled = settings.biometricLoginEnabled)
                }
            }
        }
        viewModelScope.launch {
            repo.observeLimits(userId).collect { limits ->
                _uiState.update { it.copy(dailyTransferLimit = limits.dailyTransferLimit) }
            }
        }
        viewModelScope.launch {
            repo.observePrivacyShield(userId).collect { enabled ->
                _uiState.update { it.copy(isPrivacyModeEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            repo.observeTrustedDevices(userId).collect { devices ->
                val mapped = devices.map { d ->
                    val locationOnly = d.location.trim().ifBlank { "Thiết bị hiện tại" }
                    TrustedDevice(
                        id = d.id,
                        deviceName = locationOnly,
                        osInfo = if (d.isCurrentDevice) "Đang hoạt động" else fmt.format(Date(d.lastActive)),
                        lastActive = if (d.isCurrentDevice) "Đang hoạt động" else fmt.format(Date(d.lastActive)),
                        isCurrent = d.isCurrentDevice,
                    )
                }
                _uiState.update { it.copy(trustedDevices = mapped) }
            }
        }
        viewModelScope.launch {
            repo.observeLimitRequests(userId).collect { requests ->
                _uiState.update { it.copy(limitRequests = requests) }
            }
        }
    }

    private fun observeTheme() {
        viewModelScope.launch {
            ThemeManager.themeMode.collect { mode ->
                _uiState.update { it.copy(themeMode = mode) }
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        ThemeManager.setThemeMode(mode)
        _uiState.update {
            it.copy(
                themeMode = mode,
                successMessage = "Đã áp dụng giao diện: ${mode.displayName}",
                errorMessage = null,
            )
        }
    }

    fun loadUserProfile() {
        val session = sessionManager.currentSession
        if (session == null) {
            _uiState.update { it.copy(errorMessage = "Phiên làm việc đã kết thúc") }
            return
        }

        _uiState.update {
            it.copy(
                userId = session.userId,
                username = session.username,
                fullName = session.fullName.ifBlank { com.urbank.app.domain.model.UserState.DEFAULT_HOLDER_NAME },
                role = session.role,
                phone = "0901234567",
                email = "quan.pham@urbanking.vn",
            )
        }

        viewModelScope.launch {
            try {
                userDao?.getById(session.userId)?.let { loaded ->
                    val healedCccd = when {
                        loaded.cccd.isNotBlank() -> loaded.cccd
                        loaded.username == "customer1" -> "079200012345"
                        loaded.username == "officer1" -> "079090054321"
                        else -> ""
                    }
                    val healedDob = when {
                        loaded.dateOfBirth.isNotBlank() -> loaded.dateOfBirth
                        loaded.username == "customer1" -> "15/05/1995"
                        loaded.username == "officer1" -> "10/10/1990"
                        else -> ""
                    }
                    val entity = if (healedCccd != loaded.cccd || healedDob != loaded.dateOfBirth) {
                        val updated = loaded.copy(cccd = healedCccd, dateOfBirth = healedDob)
                        userDao.update(updated)
                        updated
                    } else {
                        loaded
                    }
                    val maskedCccd = when {
                        entity.cccd.length >= 6 -> entity.cccd.take(6) + "*".repeat((entity.cccd.length - 6).coerceAtLeast(3))
                        entity.cccd.isNotBlank() -> entity.cccd
                        else -> "Chưa cập nhật"
                    }
                    _uiState.update { state ->
                        state.copy(
                            fullName = entity.fullName.ifBlank { state.fullName },
                            email = entity.email.ifBlank { state.email },
                            phone = entity.phone.ifBlank { state.phone },
                            cccd = entity.cccd,
                            dateOfBirth = entity.dateOfBirth,
                            idNumberMasked = maskedCccd,
                            isKycVerified = entity.kycVerified,
                        )
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    fun toggleBiometrics(enabled: Boolean) {
        if (!enabled) {
            _uiState.update { it.copy(showDisableBiometricConfirmDialog = true, errorMessage = null) }
            return
        }
        val userId = sessionManager.currentSession?.userId
        _uiState.update {
            it.copy(
                isBiometricsEnabled = true,
                successMessage = "Đã bật xác thực sinh trắc học thiết bị",
                errorMessage = null,
            )
        }
        if (securityRepository != null && userId != null) {
            viewModelScope.launch {
                securityRepository.toggleBiometricLogin(userId, true)
            }
        }
    }

    fun dismissDisableBiometricDialog() {
        _uiState.update { it.copy(showDisableBiometricConfirmDialog = false) }
    }

    fun confirmDisableBiometrics(context: android.content.Context? = null) {
        val userId = sessionManager.currentSession?.userId
        if (context != null && userId != null) {
            context.getSharedPreferences("urbank_auth_prefs", android.content.Context.MODE_PRIVATE)
                .edit()
                .putBoolean("biometric_login_enabled", false)
                .remove("biometric_enrolled_user_$userId")
                .apply()
        }
        _uiState.update {
            it.copy(
                isBiometricsEnabled = false,
                showDisableBiometricConfirmDialog = false,
                successMessage = "Đã tắt sinh trắc học thiết bị. Giao dịch trên 10 triệu vẫn bắt buộc quét gương mặt",
                errorMessage = null,
            )
        }
        if (securityRepository != null && userId != null) {
            viewModelScope.launch {
                securityRepository.toggleBiometricLogin(userId, false)
            }
        }
    }

    fun togglePrivacyMode(enabled: Boolean) {
        val userId = sessionManager.currentSession?.userId
        _uiState.update {
            it.copy(
                isPrivacyModeEnabled = enabled,
                successMessage = if (enabled) "Chế độ riêng tư: Đã bật che số dư mặc định" else "Chế độ riêng tư: Đã tắt",
                errorMessage = null,
            )
        }
        if (securityRepository != null && userId != null) {
            viewModelScope.launch {
                securityRepository.setPrivacyShield(userId, enabled)
            }
        }
    }

    fun updateDailyLimit(newLimit: Long) {
        if (newLimit <= 0) return
        val session = sessionManager.currentSession
        val userId = session?.userId ?: return
        if (securityRepository != null) {
            viewModelScope.launch {
                val perTx = newLimit.coerceAtMost(100_000_000L)
                val dailyBill = (newLimit / 2).coerceAtLeast(10_000_000L)
                val res = securityRepository.submitLimitChangeRequest(
                    userId = userId,
                    username = session.username,
                    fullName = _uiState.value.fullName.ifBlank { session.fullName },
                    perTx = perTx,
                    dailyTransfer = newLimit,
                    dailyBill = dailyBill,
                )
                res.onSuccess {
                    _uiState.update {
                        it.copy(
                            showLimitDialog = false,
                            successMessage = "Đã gửi yêu cầu đổi hạn mức thành công! Chờ Officer xét duyệt (giới hạn 1 lần / 24h).",
                            errorMessage = null,
                        )
                    }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(
                            showLimitDialog = false,
                            errorMessage = err.message ?: "Không thể gửi yêu cầu đổi hạn mức",
                        )
                    }
                }
            }
            return
        }
        _uiState.update {
            it.copy(
                showLimitDialog = false,
                errorMessage = "Không thể gửi yêu cầu lúc này",
            )
        }
    }

    fun changeSmartOtpPin(oldPin: String, newPin: String, confirmPin: String) {
        if (newPin.length != 6 || !newPin.all { it.isDigit() }) {
            _uiState.update { it.copy(errorMessage = "Mã PIN mới phải gồm đúng 6 chữ số") }
            return
        }
        if (newPin != confirmPin) {
            _uiState.update { it.copy(errorMessage = "Xác nhận mã PIN không trùng khớp") }
            return
        }
        val userId = sessionManager.currentSession?.userId
        if (securityRepository != null && userId != null) {
            viewModelScope.launch {
                securityRepository.changeSmartOtpPin(userId, oldPin, newPin)
                    .onSuccess {
                        _uiState.update {
                            it.copy(
                                smartOtpPin = newPin,
                                showChangePinDialog = false,
                                errorMessage = null,
                                successMessage = "Đổi mã PIN Smart OTP thành công",
                            )
                        }
                    }
                    .onFailure { err ->
                        _uiState.update {
                            it.copy(errorMessage = err.message ?: "Mã PIN cũ không chính xác")
                        }
                    }
            }
            return
        }

        val currentPin = _uiState.value.smartOtpPin
        if (oldPin != currentPin) {
            _uiState.update { it.copy(errorMessage = "Mã PIN cũ không chính xác") }
            return
        }

        _uiState.update {
            it.copy(
                smartOtpPin = newPin,
                showChangePinDialog = false,
                errorMessage = null,
                successMessage = "Đổi mã PIN Smart OTP thành công",
            )
        }
    }

    fun removeTrustedDevice(deviceId: String) {
        val userId = sessionManager.currentSession?.userId
        if (securityRepository != null && userId != null) {
            viewModelScope.launch {
                securityRepository.removeTrustedDevice(userId, deviceId)
                    .onSuccess {
                        _uiState.update {
                            it.copy(
                                successMessage = "Đã thu hồi quyền truy cập của thiết bị",
                                errorMessage = null,
                            )
                        }
                    }
                    .onFailure { err ->
                        _uiState.update { it.copy(errorMessage = err.message) }
                    }
            }
            return
        }
        _uiState.update { state ->
            val updated = state.trustedDevices.filter { it.id != deviceId }
            state.copy(
                trustedDevices = updated,
                successMessage = "Đã thu hồi quyền truy cập của thiết bị",
                errorMessage = null,
            )
        }
    }

    fun openChangePinDialog() {
        _uiState.update { it.copy(showChangePinDialog = true, errorMessage = null) }
    }

    fun dismissChangePinDialog() {
        _uiState.update { it.copy(showChangePinDialog = false, errorMessage = null) }
    }

    fun openChangePasswordDialog() {
        _uiState.update { it.copy(showChangePasswordDialog = true, errorMessage = null) }
    }

    fun dismissChangePasswordDialog() {
        _uiState.update { it.copy(showChangePasswordDialog = false, errorMessage = null) }
    }

    fun openContactOfficerDialog() {
        _uiState.update { it.copy(showContactOfficerDialog = true, errorMessage = null) }
    }

    fun dismissContactOfficerDialog() {
        _uiState.update { it.copy(showContactOfficerDialog = false, errorMessage = null) }
    }

    fun changeAccountPassword(
        cccdInput: String,
        fullNameInput: String,
        dobInput: String,
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
    ) {
        when {
            cccdInput.isBlank() || fullNameInput.isBlank() || dobInput.isBlank() -> {
                _uiState.update {
                    it.copy(errorMessage = "Vui lòng nhập đầy đủ CCCD, Họ và tên và Ngày sinh để xác minh.")
                }
                return
            }
            currentPassword.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Vui lòng nhập mật khẩu hiện tại.") }
                return
            }
            newPassword.length < 6 -> {
                _uiState.update { it.copy(errorMessage = "Mật khẩu mới phải có ít nhất 6 ký tự.") }
                return
            }
            newPassword != confirmPassword -> {
                _uiState.update { it.copy(errorMessage = "Mật khẩu xác nhận không khớp.") }
                return
            }
        }
        val userId = sessionManager.currentSession?.userId ?: _uiState.value.userId
        val dao = userDao
        if (dao == null || userId <= 0L) {
            _uiState.update { it.copy(errorMessage = "Không thể truy cập hồ sơ người dùng hiện tại.") }
            return
        }
        viewModelScope.launch {
            val entity = dao.getById(userId)
            if (entity == null) {
                _uiState.update { it.copy(errorMessage = "Không tìm thấy hồ sơ người dùng.") }
                return@launch
            }
            if (!PasswordHasher.verifyPassword(currentPassword, entity.passwordHash)) {
                _uiState.update { it.copy(errorMessage = "Mật khẩu hiện tại không chính xác.") }
                return@launch
            }
            if (entity.cccd.isBlank() || entity.dateOfBirth.isBlank()) {
                _uiState.update {
                    it.copy(errorMessage = "Hồ sơ chưa có CCCD hoặc Ngày sinh. Vui lòng chọn 'Liên hệ Officer' để hỗ trợ.")
                }
                return@launch
            }
            val matchesIdentity =
                entity.cccd.trim().equals(cccdInput.trim(), ignoreCase = true) &&
                    entity.fullName.trim().equals(fullNameInput.trim(), ignoreCase = true) &&
                    entity.dateOfBirth.trim().equals(dobInput.trim(), ignoreCase = true)
            if (!matchesIdentity) {
                _uiState.update {
                    it.copy(
                        errorMessage = "Số CCCD, Họ và tên hoặc Ngày sinh không khớp hồ sơ ngân hàng. Vui lòng chọn 'Liên hệ Officer' nếu cần chỉnh sửa hồ sơ.",
                    )
                }
                return@launch
            }
            dao.update(entity.copy(passwordHash = PasswordHasher.hashPasswordV1(newPassword)))
            _uiState.update {
                it.copy(
                    showChangePasswordDialog = false,
                    errorMessage = null,
                    successMessage = "Đổi mật khẩu tài khoản thành công.",
                )
            }
        }
    }

    fun submitSupportRequest(requestType: String, message: String) {
        val cleanMsg = message.trim()
        if (cleanMsg.length < 5) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập nội dung yêu cầu (ít nhất 5 ký tự).") }
            return
        }
        val repo = securityRepository
        if (repo == null) {
            _uiState.update { it.copy(errorMessage = "Không thể kết nối dịch vụ hỗ trợ Officer.") }
            return
        }
        val session = sessionManager.currentSession
        val userId = session?.userId ?: _uiState.value.userId
        val username = session?.username ?: _uiState.value.username
        val fullName = session?.fullName ?: _uiState.value.fullName
        viewModelScope.launch {
            repo.submitSupportRequest(
                userId = userId,
                username = username,
                fullName = fullName,
                requestType = requestType,
                message = cleanMsg,
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        showContactOfficerDialog = false,
                        errorMessage = null,
                        successMessage = "Đã gửi yêu cầu hỗ trợ lên Officer thành công.",
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Gửi yêu cầu thất bại.") }
            }
        }
    }

    fun openLimitDialog() {
        _uiState.update { it.copy(showLimitDialog = true, errorMessage = null) }
    }

    fun dismissLimitDialog() {
        _uiState.update { it.copy(showLimitDialog = false, errorMessage = null) }
    }

    fun openEditProfileDialog() {
        val role = sessionManager.currentSession?.role ?: _uiState.value.role
        if (role != Role.OFFICER) {
            _uiState.update {
                it.copy(
                    errorMessage = "Thông tin cá nhân được bảo vệ. Khách hàng vui lòng liên hệ nhân viên ngân hàng (Officer) để hỗ trợ cập nhật.",
                )
            }
            return
        }
        _uiState.update { it.copy(showEditProfileDialog = true, errorMessage = null) }
    }

    fun dismissEditProfileDialog() {
        _uiState.update { it.copy(showEditProfileDialog = false, errorMessage = null) }
    }

    fun updateProfileInfo(newFullName: String, newEmail: String, newPhone: String) {
        val role = sessionManager.currentSession?.role ?: _uiState.value.role
        if (role != Role.OFFICER) {
            _uiState.update {
                it.copy(
                    showEditProfileDialog = false,
                    errorMessage = "Chỉ nhân viên ngân hàng (Officer) mới có quyền chỉnh sửa thông tin cá nhân.",
                )
            }
            return
        }
        val cleanName = newFullName.trim()
        val cleanEmail = newEmail.trim()
        val cleanPhone = newPhone.trim()

        if (cleanName.length < 2) {
            _uiState.update { it.copy(errorMessage = "Họ và tên phải có ít nhất 2 ký tự") }
            return
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            _uiState.update { it.copy(errorMessage = "Địa chỉ email không hợp lệ") }
            return
        }
        if (cleanPhone.length != 10 || !cleanPhone.startsWith("0") || !cleanPhone.all { it.isDigit() }) {
            _uiState.update { it.copy(errorMessage = "Số điện thoại bắt buộc phải gồm đúng 10 chữ số (bắt đầu bằng 0)") }
            return
        }

        val currentUserId = _uiState.value.userId
        viewModelScope.launch {
            try {
                val dao = userDao
                if (dao != null && currentUserId > 0L) {
                    val existing = dao.getById(currentUserId)
                    if (existing != null) {
                        dao.update(
                            existing.copy(
                                fullName = cleanName,
                                email = cleanEmail,
                                phone = cleanPhone,
                            )
                        )
                    }
                }
                sessionManager.updateSessionFullName(cleanName)
                _uiState.update {
                    it.copy(
                        fullName = cleanName,
                        email = cleanEmail,
                        phone = cleanPhone,
                        showEditProfileDialog = false,
                        errorMessage = null,
                        successMessage = "Cập nhật thông tin cá nhân thành công",
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "Không thể lưu thông tin: ${e.message}")
                }
            }
        }
    }

    fun openLogoutDialog() {
        _uiState.update { it.copy(showLogoutConfirmDialog = true) }
    }

    fun dismissLogoutDialog() {
        _uiState.update { it.copy(showLogoutConfirmDialog = false) }
    }

    fun dismissMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
