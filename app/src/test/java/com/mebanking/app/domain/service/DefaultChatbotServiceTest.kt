package com.mebanking.app.domain.service

import com.mebanking.app.data.repository.ChatbotRepository
import com.mebanking.app.domain.model.ChatIntent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultChatbotServiceTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeChatbotRepository(private val intents: List<ChatIntent> = emptyList()) : ChatbotRepository {
        override fun getAllIntentsOrderedByPriority(): Flow<List<ChatIntent>> = flowOf(intents)
        override suspend fun getAllIntentsSync(): List<ChatIntent> = intents
        override suspend fun getIntentByCode(intentCode: String): ChatIntent? = intents.firstOrNull { it.intentCode == intentCode }
        override suspend fun insertIntent(intent: ChatIntent): Long = 1L
        override suspend fun count(): Int = intents.size
    }

    @Test
    fun processQuery_matchesChangePinSecurityIntent() = runTest(testDispatcher) {
        val service = DefaultChatbotService(FakeChatbotRepository(), testDispatcher)
        val response = service.processQuery("tôi muốn đổi pin Smart OTP và bảo mật")

        assertEquals("change_pin_security", response.intentCode)
        assertEquals("profile", response.targetScreen)
        assertTrue(response.responseText.contains("Trung tâm Hồ sơ & Bảo mật"))
        assertEquals("Hồ sơ & Bảo mật", response.actionChips.first().label)
    }

    @Test
    fun processQuery_matchesTransactionLimitBiometricIntent() = runTest(testDispatcher) {
        val service = DefaultChatbotService(FakeChatbotRepository(), testDispatcher)
        val response = service.processQuery("cài đặt hạn mức giao dịch và sinh trắc học 2345")

        assertEquals("transaction_limit_biometric", response.intentCode)
        assertEquals("profile", response.targetScreen)
        assertTrue(response.responseText.contains("2345/QĐ-NHNN"))
        assertEquals("Cài đặt bảo mật", response.actionChips.first().label)
    }

    @Test
    fun processQuery_matchesSavingsOnlineIntent() = runTest(testDispatcher) {
        val service = DefaultChatbotService(FakeChatbotRepository(), testDispatcher)
        val response = service.processQuery("tôi muốn gửi tiết kiệm online và nuôi heo đất")

        assertEquals("savings_online", response.intentCode)
        assertEquals("savings", response.targetScreen)
        assertTrue(response.responseText.contains("Sổ tiết kiệm trực tuyến"))
        assertEquals("Tiết kiệm Online", response.actionChips.first().label)
    }

    @Test
    fun processQuery_matchesSpendingAnalyticsIntent() = runTest(testDispatcher) {
        val service = DefaultChatbotService(FakeChatbotRepository(), testDispatcher)
        val response = service.processQuery("xem biểu đồ quản lý chi tiêu ngân sách pfm")

        assertEquals("spending_analytics", response.intentCode)
        assertEquals("analytics", response.targetScreen)
        assertTrue(response.responseText.contains("Trung tâm Quản lý Chi tiêu"))
        assertEquals("Quản lý chi tiêu", response.actionChips.first().label)
    }

    @Test
    fun processQuery_matchesMeRewardsIntent() = runTest(testDispatcher) {
        val service = DefaultChatbotService(FakeChatbotRepository(), testDispatcher)
        val response = service.processQuery("xem điểm thưởng rewards đổi voucher")

        assertEquals("me_rewards", response.intentCode)
        assertEquals("rewards", response.targetScreen)
        assertTrue(response.responseText.contains("ME-Rewards"))
        assertEquals("Đổi quà ME-Rewards", response.actionChips.first().label)
    }

    @Test
    fun processQuery_matchesCardlessAtmWithdrawIntent() = runTest(testDispatcher) {
        val service = DefaultChatbotService(FakeChatbotRepository(), testDispatcher)
        val response = service.processQuery("rút tiền atm không thẻ mã rút tiền")

        assertEquals("cardless_atm_withdraw", response.intentCode)
        assertEquals("withdraw", response.targetScreen)
        assertTrue(response.responseText.contains("tạo mã/QR nhanh"))
        assertTrue(response.responseText.contains("rút tiền tại Quầy"))
        assertEquals("Rút tiền", response.actionChips.first().label)
    }

    @Test
    fun processQuery_primaryDbIntentTakesPrecedence() = runTest(testDispatcher) {
        val primaryIntents = listOf(
            ChatIntent(
                id = 1L,
                intentCode = "transfer_money",
                patterns = listOf("chuyển tiền"),
                responseTemplate = "Bạn muốn chuyển tiền nội bộ hay liên ngân hàng?",
                targetScreen = "transfer",
                priority = 10,
            ),
        )
        val service = DefaultChatbotService(FakeChatbotRepository(primaryIntents), testDispatcher)
        val response = service.processQuery("chuyển tiền gấp")

        assertEquals("transfer_money", response.intentCode)
        assertEquals("transfer", response.targetScreen)
    }

    @Test
    fun processQuery_unknownQueryFallsBack() = runTest(testDispatcher) {
        val service = DefaultChatbotService(FakeChatbotRepository(), testDispatcher)
        val response = service.processQuery("hôm nay ăn gì nhỉ")

        assertEquals("unknown_intent", response.intentCode)
        assertEquals("home", response.targetScreen)
        assertFalse(response.responseText.isBlank())
    }
}
