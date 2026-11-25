package com.mebanking.app.domain.model

enum class AssetCategory(val label: String, val icon: String) {
    FUND_EQUITY("Quỹ Cổ phiếu", "📈"),
    FUND_BOND("Quỹ Trái phiếu", "🛡️"),
    CORPORATE_BOND("Trái phiếu VIP", "🏛️"),
    DIGITAL_GOLD("Vàng SJC 9999", "🪙"),
}

enum class RiskLevel(val label: String) {
    LOW("An toàn"),
    MEDIUM("Cân bằng"),
    HIGH("Tăng trưởng"),
}

data class WealthProduct(
    val id: String,
    val name: String,
    val ticker: String,
    val category: AssetCategory,
    val expectedAnnualReturn: Double,
    val riskLevel: RiskLevel,
    val minInvestment: Long,
    val description: String,
)

data class WealthHolding(
    val id: String,
    val userId: Long,
    val productId: String,
    val productName: String,
    val ticker: String,
    val category: AssetCategory,
    val investedAmount: Long,
    val currentValue: Long,
    val expectedAnnualReturn: Double,
    val purchasedAt: Long,
) {
    val profitAmount: Long get() = currentValue - investedAmount
    val profitPercent: Double
        get() = if (investedAmount > 0L) (profitAmount.toDouble() / investedAmount.toDouble()) * 100.0 else 0.0
}
