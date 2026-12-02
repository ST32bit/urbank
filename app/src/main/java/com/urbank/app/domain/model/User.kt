package com.urbank.app.domain.model

data class User(
    val id: Long = 0,
    val username: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val role: Role,
    val kycVerified: Boolean = false,
    val faceImagePath: String? = null,
    val cccd: String = "",
    val dateOfBirth: String = "",
    val isLoginLocked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)
