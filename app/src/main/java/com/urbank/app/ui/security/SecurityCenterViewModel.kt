package com.urbank.app.ui.security

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.data.repository.CardRepository
import com.urbank.app.data.repository.NotificationRepository
import com.urbank.app.data.repository.SecurityRepository
import com.urbank.app.domain.model.BankCard
import com.urbank.app.domain.model.BankNotification
import com.urbank.app.domain.model.NotificationType
import com.urbank.app.domain.model.SecurityHealthScore
import com.urbank.app.domain.model.SecurityLevel
import com.urbank.app.domain.model.SecurityRecommendation
import com.urbank.app.domain.model.SecuritySettings
import com.urbank.app.domain.model.TransactionLimits
import com.urbank.app.domain.model.TrustedDevice
import com.urbank.app.domain.service.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SecurityCenterUiState(
    val isLoading: Boolean = true,
    val isPanicFreezeActive: Boolean = false,
    val settings: SecuritySettings = SecuritySettings(userId = 0L),
    val limits: TransactionLimits = TransactionLimits(userId = 0L),
    val cards: List<BankCard> = emptyList(),
    val trustedDevices: List<TrustedDevice> = emptyList(),
    val recentSecurityEvents: List<BankNotification> = emptyList(),
    val healthScore: SecurityHealthScore = SecurityHealthScore(
        score = 0,
        level = SecurityLevel.FAIR,
        recommendations = emptyList(),
    ),
    val showPanicFreezeConfirmDialog: Boolean = false,
    val showUnfreezeDialog: Boolean = false,
    val showAliasDialog: Boolean = false,
    val showDisableBiometricConfirmDialog: Boolean = false,
    val userMessage: String? = null,
    val errorMessage: String? = null,
) {
    val lockedCardCount: Int get() = cards.count { it.isLocked }
    val totalCardCount: Int get() = cards.size
}

class SecurityCenterViewModel(
    private val securityRepository: SecurityRepository,
    private val cardRepository: CardRepository,
    private val notificationRepository: NotificationRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SecurityCenterUiState())
    val uiState: StateFlow<SecurityCenterUiState> = _uiState.asStateFlow()

    init {
        observeSecurityState()
    }

    private fun observeSecurityState() {
        val session = sessionManager.currentSession
        if (session == null) {
            _uiState.update {
                it.copy(isLoading = false, errorMessage = "Phiên đăng nhập đã hết hạn")
            }
            return
        }
        val userId = session.userId

        viewModelScope.launch {
            combine(
                securityRepository.observeSettings(userId),
                securityRepository.observeLimits(userId),
                cardRepository.observeCardsByUserId(userId),
                securityRepository.observeTrustedDevices(userId),
                notificationRepository.observeNotifications(userId),
            ) { settings, limits, cards, devices, notifications ->
                val securityEvents = notifications
                    .filter { it.type == NotificationType.SECURITY }
                    .take(3)
                val computedScore = computeSecurityHealthScore(
                    settings = settings,
                    trustedDevices = devices,
                )
                SecurityCenterUiState(
                    isLoading = false,
                    isPanicFreezeActive = settings.isEmergencyLocked,
                    settings = settings,
                    limits = limits,
                    cards = cards,
                    trustedDevices = devices,
                    recentSecurityEvents = securityEvents,
                    healthScore = computedScore,
                    showPanicFreezeConfirmDialog = _uiState.value.showPanicFreezeConfirmDialog,
                    showUnfreezeDialog = _uiState.value.showUnfreezeDialog,
                    showAliasDialog = _uiState.value.showAliasDialog,
                    showDisableBiometricConfirmDialog = _uiState.value.showDisableBiometricConfirmDialog,
                    userMessage = _uiState.value.userMessage,
                    errorMessage = _uiState.value.errorMessage,
                )
            }.collect { nextState ->
                _uiState.value = nextState
            }
        }
    }

    fun openPanicFreezeConfirm() {
        _uiState.update { it.copy(showPanicFreezeConfirmDialog = true, errorMessage = null) }
    }

    fun dismissPanicFreezeConfirm() {
        _uiState.update { it.copy(showPanicFreezeConfirmDialog = false) }
    }

    fun triggerPanicFreeze() {
        val userId = sessionManager.currentSession?.userId ?: return
        viewModelScope.launch {
            val lockResult = securityRepository.activatePanicFreeze(userId)
            if (lockResult.isSuccess) {
                val cardResult = cardRepository.lockAllCardsForUser(userId)
                val lockedCount = cardResult.getOrDefault(0)
                _uiState.update {
                    it.copy(
                        showPanicFreezeConfirmDialog = false,
                        isPanicFreezeActive = true,
                        userMessage = "Đã khóa tài khoản & $lockedCount thẻ. Chờ 48 giờ để gửi yêu cầu lại hoặc gọi 1900 8888 (miễn phí) khi cần hỗ trợ gấp.",
                        errorMessage = null,
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        showPanicFreezeConfirmDialog = false,
                        errorMessage = lockResult.exceptionOrNull()?.message ?: "Không thể khóa tài khoản lúc này",
                    )
                }
            }
        }
    }

    fun openUnfreezeDialog() {
        _uiState.update { it.copy(showUnfreezeDialog = true, errorMessage = null) }
    }

    fun dismissUnfreezeDialog() {
        _uiState.update { it.copy(showUnfreezeDialog = false, errorMessage = null) }
    }

    fun deactivatePanicFreeze(pin: String) {
        val userId = sessionManager.currentSession?.userId ?: return
        viewModelScope.launch {
            val result = securityRepository.deactivatePanicFreeze(userId, pin)
            result
                .onSuccess {
                    cardRepository.unlockAllCardsForUser(userId)
                    _uiState.update {
                        it.copy(
                            showUnfreezeDialog = false,
                            isPanicFreezeActive = false,
                            userMessage = "Đã mở khóa tài khoản & giữ nguyên hạn mức! (Chờ 48h cho lần khóa tiếp theo hoặc gọi 1900 8888 miễn phí)",
                            errorMessage = null,
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            showUnfreezeDialog = false,
                            errorMessage = throwable.message ?: "Không thể mở khóa tài khoản",
                        )
                    }
                }
        }
    }

    fun toggleBiometricLogin(enabled: Boolean) {
        if (!enabled) {
            _uiState.update { it.copy(showDisableBiometricConfirmDialog = true, errorMessage = null) }
            return
        }
        val userId = sessionManager.currentSession?.userId ?: return
        viewModelScope.launch {
            securityRepository.toggleBiometricLogin(userId, true)
                .onSuccess {
                    _uiState.update {
                        it.copy(userMessage = "Đã bật xác thực sinh trắc học khi đăng nhập (+20đ an toàn)")
                    }
                }
        }
    }

    fun toggleBiometricTransaction(enabled: Boolean) {
        // Mandatory transaction authentication cannot be disabled from the UI.
        val userId = sessionManager.currentSession?.userId ?: return
        viewModelScope.launch {
            securityRepository.toggleBiometricTransaction(userId, true)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            userMessage = if (enabled) {
                                "Đã bật xác thực khuôn mặt > 10.000.000 đ (+25đ an toàn)"
                            } else {
                                "Xác thực khuôn mặt giao dịch trên 10.000.000 đ là bắt buộc theo quy định."
                            },
                        )
                    }
                }
        }
    }

    fun dismissDisableBiometricDialog() {
        _uiState.update { it.copy(showDisableBiometricConfirmDialog = false) }
    }

    fun confirmDisableBiometrics(context: android.content.Context? = null) {
        val userId = sessionManager.currentSession?.userId ?: return
        if (context != null) {
            context.getSharedPreferences("urbank_auth_prefs", android.content.Context.MODE_PRIVATE)
                .edit()
                .putBoolean("biometric_login_enabled", false)
                .remove("biometric_enrolled_user_$userId")
                .apply()
        }
        viewModelScope.launch {
            securityRepository.disableAllBiometricsAndDeleteData(userId)
            _uiState.update {
                it.copy(
                    showDisableBiometricConfirmDialog = false,
                    userMessage = "Đã tắt đăng nhập bằng vân tay / khuôn mặt. Giao dịch trên 10 triệu vẫn bắt buộc quét gương mặt.",
                )
            }
        }
    }

    fun openAliasDialog() {
        _uiState.update { it.copy(showAliasDialog = true, errorMessage = null) }
    }

    fun dismissAliasDialog() {
        _uiState.update { it.copy(showAliasDialog = false, errorMessage = null) }
    }

    fun updateAccountAlias(rawAlias: String) {
        val userId = sessionManager.currentSession?.userId ?: return
        viewModelScope.launch {
            securityRepository.setAccountAlias(userId, rawAlias)
                .onSuccess { savedAlias ->
                    _uiState.update {
                        it.copy(
                            showAliasDialog = false,
                            errorMessage = null,
                            userMessage = "Đã thiết lập biệt danh @$savedAlias thành công",
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(errorMessage = err.message ?: "Biệt danh không hợp lệ")
                    }
                }
        }
    }

    fun dismissMessages() {
        _uiState.update { it.copy(userMessage = null, errorMessage = null) }
    }

    companion object {
        fun computeSecurityHealthScore(
            settings: SecuritySettings,
            trustedDevices: List<TrustedDevice>,
        ): SecurityHealthScore {
            val recommendations = listOf(
                SecurityRecommendation(
                    id = "biometric_login",
                    title = "Đăng nhập Sinh trắc học (Face ID / Vân tay)",
                    description = "Bảo vệ truy cập ứng dụng bằng sinh trắc học thiết bị",
                    pointsGain = 20,
                    isCompleted = settings.biometricLoginEnabled,
                ),
                SecurityRecommendation(
                    id = "biometric_tx",
                    title = "Xác thực theo quy định nhà nước (> 10 triệu)",
                    description = "Bắt buộc đối chiếu khuôn mặt với mọi giao dịch giá trị lớn",
                    pointsGain = 25,
                    // Mandatory by regulation: always treated as completed, with no disable switch.
                    isCompleted = true,
                ),
                SecurityRecommendation(
                    id = "smart_otp",
                    title = "Smart OTP 6 chữ số độc lập",
                    description = "Mã hóa token xác thực giao dịch theo chuẩn ngân hàng",
                    pointsGain = 20,
                    isCompleted = settings.smartOtpEnabled && settings.smartOtpPinLength >= 6,
                ),
                SecurityRecommendation(
                    id = "alias",
                    title = "Biệt danh tài khoản bảo mật",
                    description = "Hạn chế lộ số tài khoản gốc khi chia sẻ nhận tiền",
                    pointsGain = 15,
                    isCompleted = !settings.accountAlias.isNullOrBlank(),
                ),
                SecurityRecommendation(
                    id = "device_hygiene",
                    title = "Kiểm soát thiết bị tin cậy (≤ 3 thiết bị)",
                    description = "Giới hạn số thiết bị được phép truy cập tài khoản VIP",
                    pointsGain = 20,
                    isCompleted = trustedDevices.size <= 3,
                ),
            )

            val rawScore = recommendations.filter { it.isCompleted }.sumOf { it.pointsGain }.coerceIn(0, 100)
            val level = when {
                rawScore >= 85 -> SecurityLevel.EXCELLENT
                rawScore >= 65 -> SecurityLevel.GOOD
                rawScore >= 40 -> SecurityLevel.FAIR
                else -> SecurityLevel.AT_RISK
            }

            return SecurityHealthScore(
                score = rawScore,
                maxScore = 100,
                level = level,
                recommendations = recommendations,
            )
        }
    }
}
