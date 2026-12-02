package com.urbank.app.data.repository

import com.urbank.app.domain.model.ChatIntent
import kotlinx.coroutines.flow.Flow

interface ChatbotRepository {
    fun getAllIntentsOrderedByPriority(): Flow<List<ChatIntent>>
    suspend fun getAllIntentsSync(): List<ChatIntent>
    suspend fun getIntentByCode(intentCode: String): ChatIntent?
    suspend fun insertIntent(intent: ChatIntent): Long
    suspend fun count(): Int
}
