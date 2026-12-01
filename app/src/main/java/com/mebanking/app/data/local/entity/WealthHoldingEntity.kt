package com.mebanking.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mebanking.app.domain.model.AssetCategory
import com.mebanking.app.domain.model.WealthHolding

@Entity(
    tableName = "wealth_holdings",
    indices = [Index(value = ["user_id"])],
)
data class WealthHoldingEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "product_id")
    val productId: String,

    @ColumnInfo(name = "product_name")
    val productName: String,

    @ColumnInfo(name = "ticker")
    val ticker: String,

    @ColumnInfo(name = "category")
    val category: String,

    @ColumnInfo(name = "invested_amount")
    val investedAmount: Long,

    @ColumnInfo(name = "current_value")
    val currentValue: Long,

    @ColumnInfo(name = "expected_annual_return")
    val expectedAnnualReturn: Double,

    @ColumnInfo(name = "purchased_at")
    val purchasedAt: Long,
) {
    fun toDomainModel(): WealthHolding = WealthHolding(
        id = id,
        userId = userId,
        productId = productId,
        productName = productName,
        ticker = ticker,
        category = AssetCategory.entries.firstOrNull { it.name == category } ?: AssetCategory.FUND_EQUITY,
        investedAmount = investedAmount,
        currentValue = currentValue,
        expectedAnnualReturn = expectedAnnualReturn,
        purchasedAt = purchasedAt,
    )

    companion object {
        fun fromDomainModel(item: WealthHolding): WealthHoldingEntity = WealthHoldingEntity(
            id = item.id,
            userId = item.userId,
            productId = item.productId,
            productName = item.productName,
            ticker = item.ticker,
            category = item.category.name,
            investedAmount = item.investedAmount,
            currentValue = item.currentValue,
            expectedAnnualReturn = item.expectedAnnualReturn,
            purchasedAt = item.purchasedAt,
        )
    }
}
