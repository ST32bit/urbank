package com.urbank.app.ui.chatbot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.urbank.app.domain.model.ActionChip
import com.urbank.app.domain.model.toDomainError
import com.urbank.app.domain.service.ChatbotService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: Long,
    val fromUser: Boolean,
    val text: String,
    val chips: List<ActionChip> = emptyList(),
)

data class ChatbotUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isSending: Boolean = false,
    val errorMessage: String? = null,
)

class ChatbotViewModel(
    private val chatbotService: ChatbotService,
    private val sessionManager: com.urbank.app.domain.service.SessionManager? = null,
    private val chatPrefs: android.content.SharedPreferences? = null,
) : ViewModel() {

    private var nextMessageId = 0L

    private val _uiState = MutableStateFlow(ChatbotUiState())
    val uiState: StateFlow<ChatbotUiState> = _uiState.asStateFlow()

    init {
        val restored = loadSavedMessages()
        if (restored.isNotEmpty()) {
            nextMessageId = (restored.maxOfOrNull { it.id } ?: 0L) + 1L
            _uiState.update { it.copy(messages = restored) }
        } else {
            appendBotMessage(
                text = "Xin chào! Tôi là trợ lý ảo UrBank. Bạn có thể hỏi về số dư, chuyển tiền, hóa đơn, lịch sử giao dịch hoặc chi nhánh gần nhất.",
            )
        }
    }

    private fun historyPrefKey(): String {
        val uid = sessionManager?.currentSession?.userId ?: 0L
        return "chat_history_$uid"
    }

    private fun loadSavedMessages(): List<ChatMessage> {
        val raw = chatPrefs?.getString(historyPrefKey(), null) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split("\n---\n").mapNotNull { entry ->
            val parts = entry.split("\t|\t")
            if (parts.size < 3) return@mapNotNull null
            val id = parts[0].toLongOrNull() ?: return@mapNotNull null
            val fromUser = parts[1].toBooleanStrictOrNull() ?: false
            val text = parts[2].replace("\\n", "\n")
            ChatMessage(id = id, fromUser = fromUser, text = text)
        }
    }

    private fun persistMessages(messages: List<ChatMessage>) {
        val serialized = messages.takeLast(40).joinToString("\n---\n") { msg ->
            listOf(
                msg.id.toString(),
                msg.fromUser.toString(),
                msg.text.replace("\t|\t", " ").replace("\n---\n", "\n").replace("\n", "\\n"),
            ).joinToString("\t|\t")
        }
        chatPrefs?.edit()?.putString(historyPrefKey(), serialized)?.apply()
    }

    fun send(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty() || _uiState.value.isSending) return

        _uiState.update { state ->
            state.copy(
                messages = state.messages + ChatMessage(
                    id = nextMessageId++,
                    fromUser = true,
                    text = trimmed,
                ),
                isSending = true,
                errorMessage = null,
            )
        }

        viewModelScope.launch {
            try {
                val response = chatbotService.processQuery(trimmed)
                _uiState.update { state ->
                    val nextMsgs = state.messages + ChatMessage(
                        id = nextMessageId++,
                        fromUser = false,
                        text = response.responseText,
                        chips = response.actionChips.map { it.withDisplayLabel() },
                    )
                    persistMessages(nextMsgs)
                    state.copy(
                        isSending = false,
                        messages = nextMsgs,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSending = false,
                        errorMessage = e.toDomainError().message ?: "Trợ lý ảo tạm thời không phản hồi",
                    )
                }
            }
        }
    }

    private fun appendBotMessage(text: String) {
        _uiState.update { state ->
            state.copy(
                messages = state.messages + ChatMessage(
                    id = nextMessageId++,
                    fromUser = false,
                    text = text,
                ),
            )
        }
    }

    private fun ActionChip.withDisplayLabel(): ActionChip = copy(
        label = when (targetScreen) {
            "transfer" -> "Chuyển tiền"
            "bills" -> "Thanh toán hóa đơn"
            "branches" -> "Tìm chi nhánh / ATM"
            "home" -> "Về trang chủ"
            "savings" -> "Tiết kiệm Online"
            "analytics" -> "Quản lý chi tiêu"
            "profile" -> "Hồ sơ & Bảo mật"
            "rewards" -> "Đổi quà Ur-Rewards"
            "withdraw" -> "Rút tiền ATM"
            "history" -> "Lịch sử giao dịch"
            "hotels" -> "Đặt phòng khách sạn"
            "flights" -> "Đặt vé máy bay"
            "cinema" -> "Đặt vé xem phim"
            "shop" -> "Mua sắm Ur-Shop"
            "fx" -> "Tỷ giá & Giá vàng"
            "loancalc" -> "Ước tính khoản vay"
            else -> label
        },
    )
}
