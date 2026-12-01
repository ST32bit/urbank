package com.mebanking.app.data.repository

import com.mebanking.app.domain.model.AssetCategory
import com.mebanking.app.domain.model.BankNotification
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.model.NotificationType
import com.mebanking.app.domain.model.RiskLevel
import com.mebanking.app.domain.model.WealthHolding
import com.mebanking.app.domain.model.WealthProduct
import com.mebanking.app.domain.util.CurrencyFormatter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.UUID

interface WealthRepository {
    fun observeProducts(): Flow<List<WealthProduct>>
    fun observeHoldings(userId: Long): Flow<List<WealthHolding>>
    suspend fun invest(userId: Long, productId: String, amount: Long): Result<WealthHolding>
    suspend fun redeem(userId: Long, holdingId: String): Result<Long>
    suspend fun seedDefaultsIfEmpty(userId: Long = 1L) {}
}

class DefaultWealthRepository(
    private val notificationRepository: NotificationRepository,
    private val wealthDao: com.mebanking.app.data.local.dao.WealthDao? = null,
) : WealthRepository {

    private val _products = MutableStateFlow(seedProducts())
    private val _holdings = MutableStateFlow(seedHoldings())

    override fun observeProducts(): Flow<List<WealthProduct>> = _products.asStateFlow()

    override fun observeHoldings(userId: Long): Flow<List<WealthHolding>> {
        if (wealthDao != null) {
            return wealthDao.observeHoldingsByUserId(userId).map { list ->
                list.map { it.toDomainModel() }.sortedByDescending { it.purchasedAt }
            }
        }
        return _holdings.map { list -> list.filter { it.userId == userId }.sortedByDescending { it.purchasedAt } }
    }

    override suspend fun invest(userId: Long, productId: String, amount: Long): Result<WealthHolding> {
        val product = _products.value.firstOrNull { it.id == productId }
            ?: return Result.failure(DomainError.NotFound("Không tìm thấy sản phẩm đầu tư"))

        if (amount < product.minInvestment) {
            return Result.failure(
                DomainError.InvalidData("Số tiền đầu tư tối thiểu là ${CurrencyFormatter.formatVnd(product.minInvestment)}"),
            )
        }

        val holding = WealthHolding(
            id = "wh-${UUID.randomUUID().toString().take(8)}",
            userId = userId,
            productId = product.id,
            productName = product.name,
            ticker = product.ticker,
            category = product.category,
            investedAmount = amount,
            currentValue = amount,
            expectedAnnualReturn = product.expectedAnnualReturn,
            purchasedAt = System.currentTimeMillis(),
        )
        if (wealthDao != null) {
            wealthDao.upsertHolding(com.mebanking.app.data.local.entity.WealthHoldingEntity.fromDomainModel(holding))
        } else {
            _holdings.update { it + holding }
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Khớp lệnh Đầu tư ${product.ticker} 📈",
                message = "Đầu tư thành công ${CurrencyFormatter.formatVnd(amount)} vào ${product.name} (Lợi suất kỳ vọng ${product.expectedAnnualReturn}%/năm).",
                type = NotificationType.BALANCE_FLUCTUATION,
                amountChange = -amount,
            ),
        )

        return Result.success(holding)
    }

    override suspend fun redeem(userId: Long, holdingId: String): Result<Long> {
        val holding = if (wealthDao != null) {
            wealthDao.getHoldingById(holdingId)?.toDomainModel()?.takeIf { it.userId == userId }
        } else {
            _holdings.value.firstOrNull { it.id == holdingId && it.userId == userId }
        } ?: return Result.failure(DomainError.NotFound("Không tìm thấy khoản đầu tư"))

        if (wealthDao != null) {
            wealthDao.deleteHoldingById(holdingId)
        } else {
            _holdings.update { list -> list.filterNot { it.id == holdingId } }
        }

        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Tất toán Danh mục ${holding.ticker} 💎",
                message = "Đã tất toán ${holding.productName} và hoàn ${CurrencyFormatter.formatVnd(holding.currentValue)} về tài khoản thanh toán.",
                type = NotificationType.BALANCE_FLUCTUATION,
                amountChange = holding.currentValue,
            ),
        )

        return Result.success(holding.currentValue)
    }

    override suspend fun seedDefaultsIfEmpty(userId: Long) {
        if (wealthDao != null && wealthDao.countHoldingsByUserId(userId) == 0) {
            wealthDao.insertHoldingsIfAbsent(
                seedHoldings()
                    .filter { it.userId == userId }
                    .map { com.mebanking.app.data.local.entity.WealthHoldingEntity.fromDomainModel(it) },
            )
        }
    }

    private companion object {
        fun seedProducts(): List<WealthProduct> = listOf(
            WealthProduct(
                id = "prod-vn30",
                name = "Quỹ Cổ phiếu Tăng trưởng ME-VN30",
                ticker = "MEVN30",
                category = AssetCategory.FUND_EQUITY,
                expectedAnnualReturn = 14.5,
                riskLevel = RiskLevel.HIGH,
                minInvestment = 1_000_000L,
                description = "Đầu tư vào rổ 30 cổ phiếu vốn hóa lớn nhất sàn HOSE, tối ưu tăng trưởng dài hạn.",
            ),
            WealthProduct(
                id = "prod-bond-safe",
                name = "Quỹ Trái phiếu Bảo toàn ME-Bond",
                ticker = "MEBOND",
                category = AssetCategory.FUND_BOND,
                expectedAnnualReturn = 7.4,
                riskLevel = RiskLevel.LOW,
                minInvestment = 500_000L,
                description = "Thanh khoản linh hoạt T+1, danh mục trái phiếu chính phủ và ngân hàng đầu ngành.",
            ),
            WealthProduct(
                id = "prod-corp-vip",
                name = "Trái phiếu Doanh nghiệp Priority",
                ticker = "VHBOND",
                category = AssetCategory.CORPORATE_BOND,
                expectedAnnualReturn = 9.2,
                riskLevel = RiskLevel.MEDIUM,
                minInvestment = 5_000_000L,
                description = "Trái phiếu có tài sản đảm bảo, trả lãi định kỳ hàng quý dành riêng cho ME-Priority.",
            ),
            WealthProduct(
                id = "prod-gold",
                name = "Tích lũy Vàng SJC 9999 Điện tử",
                ticker = "SJC9999",
                category = AssetCategory.DIGITAL_GOLD,
                expectedAnnualReturn = 11.8,
                riskLevel = RiskLevel.MEDIUM,
                minInvestment = 1_000_000L,
                description = "Mua bán vàng 24K trực tuyến 24/7, lưu ký bảo hiểm an toàn tại kho MEbanking.",
            ),
        )

        fun seedHoldings(): List<WealthHolding> {
            val now = System.currentTimeMillis()
            return listOf(
                WealthHolding(
                    id = "wh-seed-1",
                    userId = 1L,
                    productId = "prod-vn30",
                    productName = "Quỹ Cổ phiếu Tăng trưởng ME-VN30",
                    ticker = "MEVN30",
                    category = AssetCategory.FUND_EQUITY,
                    investedAmount = 25_000_000L,
                    currentValue = 27_125_000L,
                    expectedAnnualReturn = 14.5,
                    purchasedAt = now - 86_400_000L * 45,
                ),
                WealthHolding(
                    id = "wh-seed-2",
                    userId = 1L,
                    productId = "prod-bond-safe",
                    productName = "Quỹ Trái phiếu Bảo toàn ME-Bond",
                    ticker = "MEBOND",
                    category = AssetCategory.FUND_BOND,
                    investedAmount = 15_000_000L,
                    currentValue = 15_450_000L,
                    expectedAnnualReturn = 7.4,
                    purchasedAt = now - 86_400_000L * 20,
                ),
            )
        }
    }
}
