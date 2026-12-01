package com.mebanking.app.ui.security

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mebanking.app.data.repository.CardRepository
import com.mebanking.app.data.repository.NotificationRepository
import com.mebanking.app.data.repository.SecurityRepository
import com.mebanking.app.domain.model.BankCard
import com.mebanking.app.domain.model.BankNotification
import com.mebanking.app.domain.model.NotificationType
import com.mebanking.app.domain.model.SecurityHealthScore
import com.mebanking.app.domain.model.SecurityLevel
import com.mebanking.app.domain.model.SecurityRecommendation
import com.mebanking.app.domain.model.SecuritySettings
import com.mebanking.app.domain.model.TransactionLimits
import com.mebanking.app.domain.model.TrustedDevice
import com.mebanking.app.domain.service.SessionManager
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
            val cardResult = cardRepository.lockAllCardsForUser(userId)
            if (lockResult.isSuccess) {
                val lockedCount = cardResult.getOrDefault(0)
                _uiState.update {
                    it.copy(
                        showPanicFreezeConfirmDialog = false,
                        isPanicFreezeActive = true,
                        userMessage = "Đã kích hoạt Khóa Khẩn Cấp: Đóng băng $lockedCount thẻ & hạ hạn mức về 0 ₫!",
                        errorMessage = null,
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        showPanicFreezeConfirmDialog = false,
                        errorMessage = lockResult.exceptionOrNull()?.message ?: "Không thể kích hoạt khóa khẩn cấp",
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
                            userMessage = "Đã mở khóa an toàn tài khoản, thẻ và khôi phục hạn mức!",
                            errorMessage = null,
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            errorMessage = throwable.message ?: "Mã PIN Smart OTP không chính xác",
                        )
                    }
                }
        }
    }

    fun toggleBiometricLogin(enabled: Boolean) {
        val userId = sessionManager.currentSession?.userId ?: return
        viewModelScope.launch {
            securityRepository.toggleBiometricLogin(userId, enabled)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            userMessage = if (enabled) {
                                "Đã bật xác thực sinh trắc học khi đăng nhập (+20đ an toàn)"
                            } else {
                                "Đã tắt sinh trắc học khi đăng nhập"
                            },
                        )
                    }
                }
        }
    }

    fun toggleBiometricTransaction(enabled: Boolean) {
        val userId = sessionManager.currentSession?.userId ?: return
        viewModelScope.launch {
            securityRepository.toggleBiometricTransaction(userId, enabled)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            userMessage = if (enabled) {
                                "Đã bật bảo vệ QĐ 2345 cho giao dịch > 10 triệu (+25đ an toàn)"
                            } else {
                                "Đã tạm tắt bảo vệ QĐ 2345 cho giao dịch lớn"
                            },
                        )
                    }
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
                    description = "Bảo vệ truy cập ứng dụng bằng sinh trắc học FIDO2",
                    pointsGain = 20,
                    isCompleted = settings.biometricLoginEnabled,
                ),
                SecurityRecommendation(
                    id = "biometric_tx",
                    title = "Xác thực QĐ 2345/QĐ-NHNN (> 10 triệu)",
                    description = "Yêu cầu đối chiếu khuôn mặt với giao dịch giá trị lớn",
                    pointsGain = 25,
                    isCompleted = settings.biometricTransactionEnabled,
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
