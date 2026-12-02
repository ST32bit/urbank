package com.mebanking.app.domain.service

import com.mebanking.app.data.repository.ChatbotRepository
import com.mebanking.app.domain.model.ActionChip
import com.mebanking.app.domain.model.ChatResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Default offline implementation of [ChatbotService].
 * Uses keyword pattern matching against seeded [ChatIntent] data from Room,
 * complemented with smart offline digital banking intents (Savings, Analytics, Security, Rewards, Cardless ATM).
 * Falls back to unknown_intent when no pattern matches.
 */
class DefaultChatbotService(
    private val chatbotRepository: ChatbotRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ChatbotService {

    private data class ExtendedIntent(
        val intentCode: String,
        val patterns: List<String>,
        val responseText: String,
        val targetScreen: String,
        val chipLabel: String,
    )

    private val extendedIntents = listOf(
        ExtendedIntent(
            intentCode = "change_pin_security",
            patterns = listOf("đổi pin", "doi pin", "mã pin", "ma pin", "smart otp", "bảo mật", "bao mat", "khóa thẻ", "khoa the"),
            responseText = "Để đổi mã PIN Smart OTP, khóa thẻ khẩn cấp hoặc cấu hình xác thực bảo mật tài khoản, bạn vui lòng truy cập Trung tâm Hồ sơ & Bảo mật của MEbanking.",
            targetScreen = "profile",
            chipLabel = "Hồ sơ & Bảo mật",
        ),
        ExtendedIntent(
            intentCode = "transaction_limit_biometric",
            patterns = listOf("hạn mức", "han muc", "sinh trắc học", "sinh trac hoc", "khuôn mặt", "khuon mat", "vân tay", "van tay", "2345"),
            responseText = "MEbanking hỗ trợ cài đặt hạn mức giao dịch mỗi ngày và kích hoạt xác thực sinh trắc học khuôn mặt theo Quyết định 2345/QĐ-NHNN để đảm bảo an toàn tối đa.",
            targetScreen = "profile",
            chipLabel = "Cài đặt bảo mật",
        ),
        ExtendedIntent(
            intentCode = "savings_online",
            patterns = listOf("tiết kiệm", "tiet kiem", "heo đất", "heo dat", "sổ tiết kiệm", "so tiet kiem", "gửi tiết kiệm", "gui tiet kiem", "lãi suất", "lai suat"),
            responseText = "MEbanking cung cấp Sổ tiết kiệm trực tuyến lãi suất ưu đãi lên đến 6.8%/năm và Nuôi Heo Đất tích lũy mục tiêu thông minh linh hoạt.",
            targetScreen = "savings",
            chipLabel = "Tiết kiệm Online",
        ),
        ExtendedIntent(
            intentCode = "spending_analytics",
            patterns = listOf("chi tiêu", "chi tieu", "quản lý chi tiêu", "quan ly chi tieu", "ngân sách", "ngan sach", "pfm", "biểu đồ chi tiêu", "bieu do chi tieu"),
            responseText = "Bạn có thể theo dõi biểu đồ cơ cấu chi tiêu trực quan, phân loại danh mục (Ăn uống, Hóa đơn, Mua sắm) và cảnh báo vượt hạn mức tại Trung tâm Quản lý Chi tiêu.",
            targetScreen = "analytics",
            chipLabel = "Quản lý chi tiêu",
        ),
        ExtendedIntent(
            intentCode = "me_rewards",
            patterns = listOf("điểm thưởng", "diem thuong", "rewards", "voucher", "đổi quà", "doi qua", "hoàn tiền", "hoan tien", "ưu đãi", "uu dai"),
            responseText = "Chương trình ME-Rewards tích điểm không giới hạn cho mọi giao dịch thanh toán. Bạn có thể quy đổi điểm lấy Voucher mua sắm, vé máy bay hoặc hoàn tiền trực tiếp vào tài khoản.",
            targetScreen = "rewards",
            chipLabel = "Đổi quà ME-Rewards",
        ),
        ExtendedIntent(
            intentCode = "cardless_atm_withdraw",
            patterns = listOf("rút tiền không thẻ", "rut tien khong the", "mã rút tiền", "ma rut tien", "rút tiền atm", "rut tien atm", "rút tiền tại quầy"),
            responseText = "Rút tiền ATM trên YourBank hỗ trợ tạo mã/QR nhanh, còn rút tiền tại Quầy sẽ lập phiếu chờ Giao dịch viên kiểm tra CCCD và xác nhận chi tiền trên hệ thống.",
            targetScreen = "withdraw",
            chipLabel = "Rút tiền",
        ),
        ExtendedIntent(
            intentCode = "transaction_history",
            patterns = listOf("lịch sử", "lich su", "sao kê", "sao ke", "giao dịch gần đây", "giao dich gan day", "biến động số dư", "bien dong so du"),
            responseText = "Bạn có thể tra cứu toàn bộ lịch sử giao dịch, xuất sao kê PDF/CSV có mộc điện tử YourBank Verified ngay tại mục Lịch sử giao dịch.",
            targetScreen = "history",
            chipLabel = "Lịch sử giao dịch",
        ),
    )

    override suspend fun processQuery(query: String): ChatResponse = withContext(ioDispatcher) {
        val q = query.lowercase().trim()
        val intents = chatbotRepository.getAllIntentsSync()

        // 1. Check primary intents in database
        for (intent in intents.sortedByDescending { it.priority }) {
            val patterns = intent.patterns.map { it.trim().lowercase() }
            if (patterns.any { pattern -> pattern.isNotBlank() && q.contains(pattern) }) {
                return@withContext ChatResponse(
                    query = query,
                    intentCode = intent.intentCode,
                    responseText = intent.responseTemplate,
                    targetScreen = intent.targetScreen,
                    confidence = 1.0,
                    actionChips = if (intent.targetScreen.isNotBlank()) {
                        listOf(ActionChip(label = intent.intentCode, targetScreen = intent.targetScreen))
                    } else emptyList(),
                )
            }
        }

        // 2. Check extended digital banking intents
        for (extended in extendedIntents) {
            if (extended.patterns.any { pattern -> pattern.isNotBlank() && q.contains(pattern) }) {
                return@withContext ChatResponse(
                    query = query,
                    intentCode = extended.intentCode,
                    responseText = extended.responseText,
                    targetScreen = extended.targetScreen,
                    confidence = 0.95,
                    actionChips = listOf(ActionChip(label = extended.chipLabel, targetScreen = extended.targetScreen)),
                )
            }
        }

        // 3. Fallback for unrecognized queries
        ChatResponse(
            query = query,
            intentCode = "unknown_intent",
            responseText = "Xin lỗi, tôi chưa hiểu yêu cầu của bạn. Bạn có thể thử hỏi về: số dư, chuyển tiền, hóa đơn, tiết kiệm, chi tiêu, đổi PIN hoặc ATM gần nhất.",
            targetScreen = "home",
            confidence = 0.0,
        )
    }
}
