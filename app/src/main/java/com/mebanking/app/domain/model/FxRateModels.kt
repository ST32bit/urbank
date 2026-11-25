package com.mebanking.app.domain.model

data class FxCurrencyRate(
    val code: String,
    val name: String,
    val flagEmoji: String,
    val buyCashVnd: Double,
    val buyTransferVnd: Double,
    val sellVnd: Double,
    val changePercent24h: Double,
)

data class GoldRateItem(
    val id: String,
    val brand: String,
    val description: String,
    val unit: String,
    val buyVnd: Long,
    val sellVnd: Long,
    val changeVnd: Long,
)

enum class FxTab(val title: String) {
    CURRENCY("Ngoại tệ & Quy đổi"),
    GOLD("Giá vàng SJC / 9999"),
}
