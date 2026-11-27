package com.mebanking.app.ui.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallSplit
import androidx.compose.material.icons.automirrored.rounded.ScheduleSend
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocalAtm
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class HomeCardSample(
    val id: String,
    val title: String,
    val tierBadge: String,
    val fullNumber: String,
    val last4: String,
    val expiry: String,
    val cvv: String,
    val gradientColors: List<Color>,
    val balanceOverride: Long? = null,
)

data class PromoBannerSample(
    val id: String,
    val tag: String,
    val title: String,
    val subtitle: String,
    val accent: Color,
)

data class RecentTransactionSample(
    val id: String,
    val title: String,
    val category: String,
    val dateTime: String,
    val amount: Long,
    val isIncome: Boolean,
    val icon: ImageVector,
)

data class ServiceTileConfig(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val badge: String? = null,
    val accentColor: Color = Color(0xFF2563EB),
)

object HomeSampleData {

    val cards = listOf(
        HomeCardSample(
            id = "obsidian_vip",
            title = "ME BANKING",
            tierBadge = "SWIFT VIP • 24/7",
            fullNumber = "9704 2289 4510 6789",
            last4 = "6789",
            expiry = "12/29",
            cvv = "842",
            gradientColors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF172554)),
        ),
        HomeCardSample(
            id = "emerald_saving",
            title = "ME SAVINGS+",
            tierBadge = "LÃI SUẤT 6.8%",
            fullNumber = "9704 8810 3304 2026",
            last4 = "2026",
            expiry = "08/30",
            cvv = "319",
            gradientColors = listOf(Color(0xFF064E3B), Color(0xFF065F46), Color(0xFF0F172A)),
            balanceOverride = 101_000_000L,
        ),
    )

    val promos = listOf(
        PromoBannerSample(
            id = "rewards",
            tag = "VIP REWARDS",
            title = "Đặc quyền ME Banking Rewards",
            subtitle = "Hoàn tiền 10% nạp tiền & hóa đơn • Miễn phí chuyển khoản 24/7",
            accent = Color(0xFFF59E0B),
        ),
        PromoBannerSample(
            id = "savings",
            tag = "TIẾT KIỆM ONLINE",
            title = "Gửi tiết kiệm lãi suất ưu đãi 6.8%/năm",
            subtitle = "Kỳ hạn linh hoạt 6 - 12 tháng · Tất toán trực tuyến tức thì",
            accent = Color(0xFF10B981),
        ),
        PromoBannerSample(
            id = "fx",
            tag = "NGOẠI HỐI 24/7",
            title = "Miễn phí chuyển đổi ngoại tệ quốc tế",
            subtitle = "Tỷ giá cạnh tranh · Cập nhật theo thời gian thực",
            accent = Color(0xFF3B82F6),
        ),
    )

    val monthlySparkline = listOf(0.42f, 0.58f, 0.35f, 0.72f, 0.64f, 0.48f, 0.85f)
    const val monthlySpentAmount = 12_450_000L
    const val monthlyBudgetAmount = 20_000_000L

    val recentTransactions = listOf(
        RecentTransactionSample(
            id = "tx1",
            title = "Chuyển khoản • Nguyễn Thị Mai",
            category = "Chuyển tiền nhanh 24/7",
            dateTime = "27/11/2026 · 01:12",
            amount = 2_500_000L,
            isIncome = false,
            icon = Icons.Rounded.SwapHoriz,
        ),
        RecentTransactionSample(
            id = "tx2",
            title = "Nhận lương tháng 11",
            category = "Thu nhập định kỳ",
            dateTime = "25/11/2026 · 09:00",
            amount = 28_500_000L,
            isIncome = true,
            icon = Icons.Rounded.Payments,
        ),
        RecentTransactionSample(
            id = "tx3",
            title = "Điện lực EVN HCMC",
            category = "Thanh toán hóa đơn",
            dateTime = "24/11/2026 · 19:45",
            amount = 847_000L,
            isIncome = false,
            icon = Icons.Rounded.Bolt,
        ),
        RecentTransactionSample(
            id = "tx4",
            title = "Highlands Coffee",
            category = "Ăn uống & Giải trí",
            dateTime = "24/11/2026 · 14:20",
            amount = 115_000L,
            isIncome = false,
            icon = Icons.Rounded.Coffee,
        ),
        RecentTransactionSample(
            id = "tx5",
            title = "GrabCar",
            category = "Di chuyển",
            dateTime = "23/11/2026 · 18:05",
            amount = 165_000L,
            isIncome = false,
            icon = Icons.Rounded.DirectionsCar,
        ),
    )

    // Vibrant, clean Private Banking jewel tones (automatically brightened on dark mode)
    private val JewelSapphire = Color(0xFF2563EB)
    private val JewelTeal = Color(0xFF059669)
    private val JewelGold = Color(0xFFD97706)
    private val JewelViolet = Color(0xFF7C3AED)

    val defaultServices = listOf(
        ServiceTileConfig("withdraw", "Rút ATM", Icons.Rounded.LocalAtm, accentColor = JewelTeal),
        ServiceTileConfig("bills", "Hóa đơn", Icons.Rounded.Bolt, accentColor = JewelGold),
        ServiceTileConfig("savings", "Tiết kiệm", Icons.Rounded.Savings, badge = "Hot", accentColor = JewelSapphire),
        ServiceTileConfig("cards", "Quản lý thẻ", Icons.Rounded.CreditCard, accentColor = JewelViolet),
        ServiceTileConfig("analytics", "Thống kê", Icons.Rounded.Analytics, badge = "Mới", accentColor = JewelSapphire),
        ServiceTileConfig("rewards", "ME-Rewards", Icons.Rounded.CardGiftcard, badge = "Hot", accentColor = JewelGold),
        ServiceTileConfig("beneficiaries", "Danh bạ", Icons.Rounded.Contacts, accentColor = JewelViolet),
        ServiceTileConfig("loan", "Tính lãi vay", Icons.Rounded.Calculate, accentColor = JewelTeal),
        ServiceTileConfig("fx", "Tỷ giá & Vàng", Icons.Rounded.CurrencyExchange, accentColor = JewelGold),
        ServiceTileConfig("split", "Chia bill", Icons.AutoMirrored.Rounded.CallSplit, accentColor = JewelViolet),
        ServiceTileConfig("scheduled", "Định kỳ", Icons.AutoMirrored.Rounded.ScheduleSend, accentColor = JewelSapphire),
        ServiceTileConfig("branch", "Chi nhánh", Icons.Rounded.LocationOn, accentColor = JewelTeal),
    )

    val aiSuggestions = listOf(
        "Phân tích chi tiêu tháng 11 của tôi",
        "Gợi ý gói tiết kiệm lãi suất tốt nhất",
        "Kiểm tra lịch sử giao dịch gần đây",
        "Tính lãi vay mua nhà 1 tỷ trong 10 năm",
    )
}
