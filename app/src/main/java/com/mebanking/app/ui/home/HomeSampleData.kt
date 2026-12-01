package com.mebanking.app.ui.home

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class HomeCardSample(
    val id: String,
    val title: String,
    val accountLabel: String,
    val accountNumber: String,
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
            title = "YOURBANK",
            accountLabel = "Tài khoản thanh toán",
            accountNumber = "1903 8829 1024",
            tierBadge = "SWIFT VIP • 24/7",
            fullNumber = "9704 2289 4510 6789",
            last4 = "6789",
            expiry = "12/29",
            cvv = "842",
            gradientColors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF172554)),
            balanceOverride = 48_250_000L,
        ),
        HomeCardSample(
            id = "emerald_saving",
            title = "ME SAVINGS+",
            accountLabel = "Tài khoản tiết kiệm",
            accountNumber = "1903 8829 2026",
            tierBadge = "LÃI SUẤT 6.8%",
            fullNumber = "9704 8810 3304 2026",
            last4 = "2026",
            expiry = "08/30",
            cvv = "319",
            gradientColors = listOf(Color(0xFF064E3B), Color(0xFF065F46), Color(0xFF0F172A)),
            balanceOverride = 101_000_000L,
        ),
        HomeCardSample(
            id = "sapphire_mortgage",
            title = "ME MORTGAGE",
            accountLabel = "Tài khoản vay thế chấp",
            accountNumber = "3001 2345 6789",
            tierBadge = "DƯ NỢ 8.5%/NĂM",
            fullNumber = "9704 3300 8821 6789",
            last4 = "6789",
            expiry = "12/35",
            cvv = "518",
            gradientColors = listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF0F172A)),
            balanceOverride = 500_000_000L,
        ),
    )

    val promos = listOf(
        PromoBannerSample(
            id = "rewards",
            tag = "VIP REWARDS",
            title = "Đặc quyền YourBank Rewards",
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
            title = "NGUYEN THI LAN ANH",
            category = "Chuyển tiền nhanh 24/7",
            dateTime = "27/11, 01:12",
            amount = 2_500_000L,
            isIncome = false,
            icon = MEBankingIcons.Transfer,
        ),
        RecentTransactionSample(
            id = "tx2",
            title = "CONG TY TNHH ME TECH",
            category = "Nhận lương tháng 11",
            dateTime = "25/11, 09:00",
            amount = 28_500_000L,
            isIncome = true,
            icon = MEBankingIcons.Banknote,
        ),
        RecentTransactionSample(
            id = "tx3",
            title = "EVN HCMC",
            category = "Thanh toán hóa đơn điện",
            dateTime = "24/11, 19:45",
            amount = 847_000L,
            isIncome = false,
            icon = MEBankingIcons.Zap,
        ),
        RecentTransactionSample(
            id = "tx4",
            title = "HIGHLANDS COFFEE",
            category = "Ăn uống & Giải trí",
            dateTime = "24/11, 14:20",
            amount = 115_000L,
            isIncome = false,
            icon = MEBankingIcons.Coffee,
        ),
        RecentTransactionSample(
            id = "tx5",
            title = "GRAB VIETNAM",
            category = "Di chuyển",
            dateTime = "23/11, 18:05",
            amount = 165_000L,
            isIncome = false,
            icon = MEBankingIcons.Car,
        ),
    )

    // Unified single primary Royal Blue (#1E3A8A) across all 8 compact utility tiles; zero loud badges
    private val UtilityRoyalBlue = Color(0xFF1E3A8A)

    // 2 rows x 4 columns: 7 high-frequency features + 8th "Xem thêm" tile
    val defaultServices = listOf(
        ServiceTileConfig("savings", "Tiết kiệm", MEBankingIcons.Savings, accentColor = UtilityRoyalBlue),
        ServiceTileConfig("cards", "Quản lý thẻ", MEBankingIcons.CreditCard, accentColor = UtilityRoyalBlue),
        ServiceTileConfig("analytics", "Thống kê", MEBankingIcons.Analytics, accentColor = UtilityRoyalBlue),
        ServiceTileConfig("scheduled", "Định kỳ", MEBankingIcons.CalendarClock, accentColor = UtilityRoyalBlue),
        ServiceTileConfig("split", "Chia bill", MEBankingIcons.Split, accentColor = UtilityRoyalBlue),
        ServiceTileConfig("withdraw", "Rút ATM", MEBankingIcons.Banknote, accentColor = UtilityRoyalBlue),
        ServiceTileConfig("fx", "Tỷ giá & Vàng", MEBankingIcons.CurrencyExchange, accentColor = UtilityRoyalBlue),
        ServiceTileConfig("more", "Xem thêm", MEBankingIcons.LayoutGrid, accentColor = UtilityRoyalBlue),
    )

    // Extra utilities grouped neatly inside the "Xem thêm" bottom sheet
    val moreServices = listOf(
        ServiceTileConfig("beneficiaries", "Danh bạ thụ hưởng", MEBankingIcons.Users, accentColor = UtilityRoyalBlue),
        ServiceTileConfig("loan", "Tính lãi vay", MEBankingIcons.Calculator, accentColor = UtilityRoyalBlue),
        ServiceTileConfig("branch", "Chi nhánh & ATM", MEBankingIcons.MapPin, accentColor = UtilityRoyalBlue),
        ServiceTileConfig("rewards", "ME-Rewards", MEBankingIcons.Gift, accentColor = UtilityRoyalBlue),
        ServiceTileConfig("flights", "Vé máy bay", MEBankingIcons.Plane, accentColor = UtilityRoyalBlue),
        ServiceTileConfig("hotels", "Đặt khách sạn", MEBankingIcons.Hotel, accentColor = UtilityRoyalBlue),
        ServiceTileConfig("cinema", "Vé xem phim", MEBankingIcons.Film, accentColor = UtilityRoyalBlue),
        ServiceTileConfig("shop", "ME-Shop", MEBankingIcons.ShoppingBag, accentColor = UtilityRoyalBlue),
    )

    val aiSuggestions = listOf(
        "Phân tích chi tiêu tháng 11 của tôi",
        "Gợi ý gói tiết kiệm lãi suất tốt nhất",
        "Kiểm tra lịch sử giao dịch gần đây",
        "Tính lãi vay mua nhà 1 tỷ trong 10 năm",
    )
}
