package com.urbank.app.domain.service

import com.urbank.app.domain.model.AuthenticationDecision
import com.urbank.app.domain.model.TransferRequest
import com.urbank.app.domain.model.UserSession
import java.util.concurrent.ConcurrentHashMap

interface TransactionAuthenticationPolicy {
    suspend fun evaluate(request: TransferRequest, session: UserSession): AuthenticationDecision
    fun preAuthorize(idempotencyKey: String) {}
    fun isAuthorized(idempotencyKey: String): Boolean = false
}

class DefaultTransactionAuthenticationPolicy(
    private val faceRecognitionService: FaceRecognitionService? = null,
    val highValueThreshold: Long = HIGH_VALUE_THRESHOLD,
    private val dailyCumulativeSpentProvider: (suspend (Long) -> Long)? = null,
) : TransactionAuthenticationPolicy {

    companion object {
        const val HIGH_VALUE_THRESHOLD: Long = 10_000_000L
        const val DAILY_CUMULATIVE_THRESHOLD: Long = 20_000_000L
        private const val AUTHORIZATION_TTL_MS: Long = 5 * 60 * 1000L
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

    private suspend fun requiresFaceVerification(request: TransferRequest, userId: Long): Boolean {
        if (request.amount > highValueThreshold) return true
        val spentToday = dailyCumulativeSpentProvider?.invoke(userId) ?: 0L
        return (spentToday + request.amount) > DAILY_CUMULATIVE_THRESHOLD
    }

    override suspend fun evaluate(request: TransferRequest, session: UserSession): AuthenticationDecision {
        if (isAuthorized(request.idempotencyKey)) {
            return AuthenticationDecision.Approved
        }

        if (!requiresFaceVerification(request, session.userId)) {
            return if (session.userId > 0L) {
                AuthenticationDecision.Approved
            } else {
                AuthenticationDecision.Rejected("Người dùng chưa được xác thực")
            }
        }

        val faceService = faceRecognitionService ?: return AuthenticationDecision.Unavailable

        val hasEnrolled = faceService.hasEnrolledFace(session.userId)
        if (!hasEnrolled) {
            return AuthenticationDecision.Unavailable
        }

        return AuthenticationDecision.PendingPolicy
    }

    suspend fun evaluateWithBiometrics(
        request: TransferRequest,
        session: UserSession,
        imageBytes: ByteArray?,
        template: FloatArray? = null,
    ): AuthenticationDecision {
        if (!requiresFaceVerification(request, session.userId)) {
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
