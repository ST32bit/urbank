package com.urbank.app.domain.service

import com.urbank.app.domain.model.ChatResponse

interface ChatbotService {
    suspend fun processQuery(query: String): ChatResponse
}
