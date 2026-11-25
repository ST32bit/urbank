package com.mebanking.app.domain.model

data class Beneficiary(
    val id: String,
    val userId: Long,
    val accountNumber: String,
    val recipientName: String,
    val nickname: String,
    val bankName: String = "MEbanking Nội bộ",
    val bankBin: String = "970422",
    val avatarEmoji: String = "👤",
    val isFavorite: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)
