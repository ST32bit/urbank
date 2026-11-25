package com.mebanking.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.local.dao.UserDao
import com.mebanking.app.domain.model.Role
import com.mebanking.app.domain.model.UserSession
import com.mebanking.app.domain.service.SessionManager
import com.mebanking.app.ui.theme.ThemeManager
import com.mebanking.app.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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
    val idNumberMasked: String = "079201******",
    val isKycVerified: Boolean = true,
    val membershipTier: String = "👑 ME-Priority Diamond",
    val role: Role = Role.CUSTOMER,
    val isBiometricsEnabled: Boolean = true,
    val isPrivacyModeEnabled: Boolean = false,
    val dailyTransferLimit: Long = 100_000_000L,
    val smartOtpPin: String = "123456",
    val trustedDevices: List<TrustedDevice> = listOf(
        TrustedDevice(
            id = "dev-1",
            deviceName = "Google Pixel 8 Pro",
            osInfo = "Android 14 (Hà Nội, VN)",
            lastActive = "Đang hoạt động",
            isCurrent = true,
        ),
        TrustedDevice(
            id = "dev-2",
            deviceName = "iPad Pro M2",
            osInfo = "iPadOS 17.5 (TP.HCM, VN)",
            lastActive = "20/11/2026 14:20",
            isCurrent = false,
        ),
    ),
    val showChangePinDialog: Boolean = false,
    val showLimitDialog: Boolean = false,
    val showEditProfileDialog: Boolean = false,
    val showLogoutConfirmDialog: Boolean = false,
    val themeMode: ThemeMode = ThemeManager.themeMode.value,
    val errorMessage: String? = null,
    val successMessage: String? = null,
)

class ProfileViewModel(
    private val sessionManager: SessionManager,
    private val userDao: UserDao? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadUserProfile()
        observeTheme()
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
                fullName = session.fullName,
                role = session.role,
                phone = "0987 *** 888",
                email = "${session.username.lowercase()}@mebanking.vn",
            )
        }

        viewModelScope.launch {
            try {
                userDao?.getById(session.userId)?.let { entity ->
                    _uiState.update { state ->
                        state.copy(
                            fullName = entity.fullName.ifBlank { state.fullName },
                            email = entity.email.ifBlank { state.email },
                            phone = entity.phone.ifBlank { state.phone },
                            isKycVerified = entity.kycVerified,
                        )
                    }
                }
            } catch (_: Exception) {
                // Giữ fallback từ UserSession
            }
        }
    }

    fun toggleBiometrics(enabled: Boolean) {
        _uiState.update {
            it.copy(
                isBiometricsEnabled = enabled,
                successMessage = if (enabled) "Đã bật đăng nhập & xác thực sinh trắc học" else "Đã tắt sinh trắc học",
                errorMessage = null,
            )
        }
    }

    fun togglePrivacyMode(enabled: Boolean) {
        _uiState.update {
            it.copy(
                isPrivacyModeEnabled = enabled,
                successMessage = if (enabled) "Chế độ riêng tư: Đã bật che số dư mặc định" else "Chế độ riêng tư: Đã tắt",
                errorMessage = null,
            )
        }
    }

    fun updateDailyLimit(newLimit: Long) {
        if (newLimit <= 0) return
        _uiState.update {
            it.copy(
                dailyTransferLimit = newLimit,
                showLimitDialog = false,
                successMessage = "Cập nhật hạn mức giao dịch thành công",
                errorMessage = null,
            )
        }
    }

    fun changeSmartOtpPin(oldPin: String, newPin: String, confirmPin: String) {
        val currentPin = _uiState.value.smartOtpPin
        if (oldPin != currentPin) {
            _uiState.update { it.copy(errorMessage = "Mã PIN cũ không chính xác") }
            return
        }
        if (newPin.length != 6 || !newPin.all { it.isDigit() }) {
            _uiState.update { it.copy(errorMessage = "Mã PIN mới phải gồm đúng 6 chữ số") }
            return
        }
        if (newPin != confirmPin) {
            _uiState.update { it.copy(errorMessage = "Xác nhận mã PIN không trùng khớp") }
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

    fun openLimitDialog() {
        _uiState.update { it.copy(showLimitDialog = true, errorMessage = null) }
    }

    fun dismissLimitDialog() {
        _uiState.update { it.copy(showLimitDialog = false, errorMessage = null) }
    }

    fun openEditProfileDialog() {
        _uiState.update { it.copy(showEditProfileDialog = true, errorMessage = null) }
    }

    fun dismissEditProfileDialog() {
        _uiState.update { it.copy(showEditProfileDialog = false, errorMessage = null) }
    }

    fun updateProfileInfo(newFullName: String, newEmail: String, newPhone: String) {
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
        if (cleanPhone.length < 9 || !cleanPhone.all { it.isDigit() }) {
            _uiState.update { it.copy(errorMessage = "Số điện thoại phải gồm ít nhất 9 chữ số") }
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
