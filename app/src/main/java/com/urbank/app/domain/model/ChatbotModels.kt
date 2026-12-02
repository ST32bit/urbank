package com.urbank.app.domain.model

data class ActionChip(
    val label: String,
    val targetScreen: String,
    val deepLink: String? = null,
)

data class ChatResponse(
    val query: String,
    val intentCode: String,
    val responseText: String,
    val targetScreen: String,
    val confidence: Double = 1.0,
    val actionChips: List<ActionChip> = emptyList(),
)
