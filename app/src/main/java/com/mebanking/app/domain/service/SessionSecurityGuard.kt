package com.mebanking.app.domain.service

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Process-level security observer implementing:
 * 1. Privacy Shield overlay on ON_PAUSE / ON_STOP when the user has enabled Privacy Shield.
 * 2. Automatic session timeout logout if backgrounded for more than [timeoutMs] (default 3 minutes).
 */
class SessionSecurityGuard(
    private val timeoutMs: Long = DEFAULT_TIMEOUT_MS,
    private val clockMs: () -> Long = { System.currentTimeMillis() },
    private val isAuthenticated: () -> Boolean = { false },
    private val isPrivacyShieldEnabled: () -> Boolean = { false },
    private val onSessionTimeout: () -> Unit = {},
) : DefaultLifecycleObserver {

    companion object {
        const val DEFAULT_TIMEOUT_MS: Long = 180_000L // 3 minutes
        const val TIMEOUT_MESSAGE: String =
            "Phiên đăng nhập đã hết hạn để bảo vệ tài khoản của bạn"
    }

    private val _isPrivacyShieldActive = MutableStateFlow(false)
    val isPrivacyShieldActive: StateFlow<Boolean> = _isPrivacyShieldActive.asStateFlow()

    private val _sessionExpiredMessage = MutableStateFlow<String?>(null)
    val sessionExpiredMessage: StateFlow<String?> = _sessionExpiredMessage.asStateFlow()

    var backgroundTimestamp: Long? = null
        private set

    override fun onPause(owner: LifecycleOwner) {
        handleBackgrounded()
    }

    override fun onStop(owner: LifecycleOwner) {
        handleBackgrounded()
    }

    override fun onStart(owner: LifecycleOwner) {
        checkTimeoutOnForeground()
    }

    override fun onResume(owner: LifecycleOwner) {
        _isPrivacyShieldActive.value = false
        checkTimeoutOnForeground()
        backgroundTimestamp = null
    }

    private fun handleBackgrounded() {
        if (!isAuthenticated()) {
            _isPrivacyShieldActive.value = false
            return
        }
        if (backgroundTimestamp == null) {
            backgroundTimestamp = clockMs()
        }
        if (isPrivacyShieldEnabled()) {
            _isPrivacyShieldActive.value = true
        }
    }

    private fun checkTimeoutOnForeground() {
        val bgTs = backgroundTimestamp ?: return
        if (!isAuthenticated()) {
            backgroundTimestamp = null
            _isPrivacyShieldActive.value = false
            return
        }
        if ((clockMs() - bgTs) > timeoutMs) {
            backgroundTimestamp = null
            _isPrivacyShieldActive.value = false
            _sessionExpiredMessage.value = TIMEOUT_MESSAGE
            onSessionTimeout()
        }
    }

    fun clearSessionExpiredMessage() {
        _sessionExpiredMessage.value = null
    }
}
