package com.mebanking.app.domain.model

import com.mebanking.app.domain.service.SessionManager

/**
 * Shared immutable snapshot of the authenticated customer's profile & limit metadata,
 * used to keep Home, Profile, Security Center, QR, and Account Details consistent.
 */
data class UserState(
    val userId: Long = 0L,
    val username: String = "",
    val fullName: String = DEFAULT_HOLDER_NAME,
    val email: String = "",
    val phone: String = "",
    val membershipTier: String = "ME-Priority Diamond",
    val dailyTransferLimitVnd: Long = DEFAULT_DAILY_LIMIT_VND,
    val accountAlias: String? = null,
    val role: Role = Role.CUSTOMER,
) {
    val displayName: String
        get() = fullName.trim().ifBlank { DEFAULT_HOLDER_NAME }

    val avatarInitial: String
        get() = displayName.trim().split(" ").lastOrNull()?.take(1)?.uppercase() ?: "Q"

    companion object {
        const val DEFAULT_HOLDER_NAME: String = "Phạm Minh Quân"
        const val DEFAULT_DAILY_LIMIT_VND: Long = 300_000_000L

        fun fromSession(
            session: UserSession?,
            dailyTransferLimitVnd: Long = DEFAULT_DAILY_LIMIT_VND,
            accountAlias: String? = null,
        ): UserState = UserState(
            userId = session?.userId ?: 0L,
            username = session?.username.orEmpty(),
            fullName = session?.fullName?.trim()?.ifBlank { DEFAULT_HOLDER_NAME } ?: DEFAULT_HOLDER_NAME,
            dailyTransferLimitVnd = dailyTransferLimitVnd,
            accountAlias = accountAlias,
            role = session?.role ?: Role.CUSTOMER,
        )
    }
}

fun SessionManager?.currentDisplayName(): String =
    this?.currentSession?.fullName?.trim()?.ifBlank { UserState.DEFAULT_HOLDER_NAME }
        ?: UserState.DEFAULT_HOLDER_NAME
