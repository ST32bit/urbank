package com.urbank.app.domain.model

data class OtpCode(
    val id: Long = 0,
    val userId: Long,
    val codeHash: String,
    val expiresAt: Long,
    val isUsed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)
