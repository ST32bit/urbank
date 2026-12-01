package com.urbank.app.domain.service

import com.urbank.app.data.repository.ChatbotRepository
import com.urbank.app.domain.model.ActionChip
import com.urbank.app.domain.model.ChatResponse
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
            patterns = listOf("đổi pin", "doi pin", "mã pin", "ma pin", "smart otp", "bảo mật", "bao mat", "khóa thẻ", "khoa the", "khóa tài khoản", "khoa tai khoan", "1900"),
            responseText = "Để đổi mã PIN, khóa thẻ hoặc gửi yêu cầu khóa/mở khóa tài khoản (chờ 48 giờ giữa mỗi lần đổi trạng thái; cần hỗ trợ khẩn cấp vui lòng gọi hotline 1900 8888 miễn phí), hãy mở Trung tâm Bảo mật / Hồ sơ.",
            targetScreen = "profile",
            chipLabel = "Hồ sơ & Bảo mật",
        ),
        ExtendedIntent(
            intentCode = "transaction_limit_biometric",
            patterns = listOf("hạn mức", "han muc", "sinh trắc học", "sinh trac hoc", "khuôn mặt", "khuon mat", "vân tay", "van tay"),
            responseText = "Khách hàng có thể gửi yêu cầu đổi hạn mức chuyển khoản (tối đa 1 lần / 24 giờ, cần Officer phê duyệt). Giao dịch trên 10.000.000 ₫ yêu cầu quét gương mặt + Smart OTP; giao dịch từ 10.000.000 ₫ trở xuống dùng vân tay (hoặc mã PIN nếu chưa bật vân tay) và Smart OTP.",
            targetScreen = "profile",
            chipLabel = "Cài đặt bảo mật",
        ),
        ExtendedIntent(
            intentCode = "savings_online",
            patterns = listOf("tiết kiệm", "tiet kiem", "heo đất", "heo dat", "sổ tiết kiệm", "so tiet kiem", "gửi tiết kiệm", "gui tiet kiem", "lãi suất", "lai suat"),
            responseText = "UrBank cung cấp Sổ tiết kiệm trực tuyến lãi suất ưu đãi lên đến 6.8%/năm và Nuôi Heo Đất tích lũy mục tiêu thông minh linh hoạt.",
            targetScreen = "savings",
            chipLabel = "Tiết kiệm Online",
        ),
        ExtendedIntent(
            intentCode = "spending_analytics",
            patterns = listOf("chi tiêu", "chi tieu", "quản lý chi tiêu", "quan ly chi tieu", "ngân sách", "ngan sach", "pfm", "biểu đồ chi tiêu", "bieu do chi tieu"),
            responseText = "Bạn có thể theo dõi biểu đồ cơ cấu chi tiêu, kiểm soát ngân sách tháng và nhận cảnh báo tự động khi chi vượt hạn mức tại Trung tâm Quản lý Chi tiêu.",
            targetScreen = "analytics",
            chipLabel = "Quản lý chi tiêu",
        ),
        ExtendedIntent(
            intentCode = "me_rewards",
            patterns = listOf("điểm thưởng", "diem thuong", "rewards", "voucher", "đổi quà", "doi qua", "hoàn tiền", "hoan tien", "ưu đãi", "uu dai"),
            responseText = "Chương trình Ur-Rewards tích điểm cho các giao dịch: Nạp điện thoại, Thanh toán hóa đơn Điện/Nước/Internet, Đặt vé máy bay và Thanh toán mã QR tại cửa hàng. Bạn có thể quy đổi điểm lấy Voucher hoặc hoàn tiền trực tiếp.",
            targetScreen = "rewards",
            chipLabel = "Đổi quà Ur-Rewards",
        ),
        ExtendedIntent(
            intentCode = "cardless_atm_withdraw",
            patterns = listOf("rút tiền không thẻ", "rut tien khong the", "mã rút tiền", "ma rut tien", "rút tiền atm", "rut tien atm", "rút tiền tại quầy"),
            responseText = "Rút tiền ATM trên UrBank tự động đối soát hoàn tất 100%, còn rút tiền tại Quầy sẽ lập phiếu chờ Giao dịch viên kiểm tra CCCD và xác nhận chi tiền trên hệ thống.",
            targetScreen = "withdraw",
            chipLabel = "Rút tiền",
        ),
        ExtendedIntent(
            intentCode = "transaction_history",
            patterns = listOf("lịch sử", "lich su", "sao kê", "sao ke", "giao dịch gần đây", "giao dich gan day", "biến động số dư", "bien dong so du"),
            responseText = "Bạn có thể tra cứu toàn bộ lịch sử giao dịch, xuất sao kê PDF/CSV có mộc điện tử UrBank Verified ngay tại mục Lịch sử giao dịch.",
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
