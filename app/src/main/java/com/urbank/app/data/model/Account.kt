package com.urbank.app.data.model

data class Account(
    val id: String,
    val name: String,
    val iban: String,
    val balance: Long,
    val currency: String = "VND",
)
