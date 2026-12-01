package com.mebanking.app.domain.service

import com.mebanking.app.domain.model.AuthenticationDecision
import com.mebanking.app.domain.model.TransferRequest
import com.mebanking.app.domain.model.UserSession
import java.util.concurrent.ConcurrentHashMap

/**
 * Interface contract for transaction authentication policy (Requirement R6).
 */
interface TransactionAuthenticationPolicy {
    suspend fun evaluate(request: TransferRequest, session: UserSession): AuthenticationDecision
    fun preAuthorize(idempotencyKey: String) {}
    fun isAuthorized(idempotencyKey: String): Boolean = false
}

/**
 * Production implementation of [TransactionAuthenticationPolicy].
 * Ordinary transactions (amount <= 10,000,000 VND) require device authentication / OTP.
 * High-value transactions (amount > 10,000,000 VND) require biometric face authentication.
 */
class DefaultTransactionAuthenticationPolicy(
    private val faceRecognitionService: FaceRecognitionService? = null,
    val highValueThreshold: Long = HIGH_VALUE_THRESHOLD,
) : TransactionAuthenticationPolicy {

    companion object {
        const val HIGH_VALUE_THRESHOLD: Long = 10_000_000L
        const val DAILY_CUMULATIVE_THRESHOLD: Long = 20_000_000L
        private const val AUTHORIZATION_TTL_MS: Long = 5 * 60 * 1000L // 5 minutes validity
    }

    private val authorizedKeys = ConcurrentHashMap<String, Long>()

    override fun preAuthorize(idempotencyKey: String) {
        authorizedKeys[idempotencyKey] = System.currentTimeMillis()
    }

    override fun isAuthorized(idempotencyKey: String): Boolean {
        val timestamp = authorizedKeys[idempotencyKey] ?: return false
        val valid = (System.currentTimeMillis() - timestamp) <= AUTHORIZATION_TTL_MS
        if (!valid) {
            authorizedKeys.remove(idempotencyKey)
        }
        return valid
    }

    override suspend fun evaluate(request: TransferRequest, session: UserSession): AuthenticationDecision {
        if (isAuthorized(request.idempotencyKey)) {
            return AuthenticationDecision.Approved
        }

        // Ordinary transaction (amount <= highValueThreshold)
        if (request.amount <= highValueThreshold) {
            return if (session.userId > 0L) {
                AuthenticationDecision.Approved
            } else {
                AuthenticationDecision.Rejected("Người dùng chưa được xác thực")
            }
        }

        // High-value transaction (amount > highValueThreshold)
        val faceService = faceRecognitionService ?: return AuthenticationDecision.Unavailable

        val hasEnrolled = faceService.hasEnrolledFace(session.userId)
        if (!hasEnrolled) {
            return AuthenticationDecision.Unavailable
        }

        // Enrolled but requires biometric probe frame to verify -> returns PendingPolicy
        return AuthenticationDecision.PendingPolicy
    }

    suspend fun evaluateWithBiometrics(
        request: TransferRequest,
        session: UserSession,
        imageBytes: ByteArray?,
        template: FloatArray? = null,
    ): AuthenticationDecision {
        if (request.amount <= highValueThreshold) {
            return evaluate(request, session)
        }
        val faceService = faceRecognitionService ?: return AuthenticationDecision.Unavailable
        if (!faceService.hasEnrolledFace(session.userId)) {
            return AuthenticationDecision.Unavailable
        }
        val decision = faceService.verifyFace(imageBytes, template)
        if (decision is AuthenticationDecision.Approved) {
            preAuthorize(request.idempotencyKey)
        }
        return decision
    }
}
