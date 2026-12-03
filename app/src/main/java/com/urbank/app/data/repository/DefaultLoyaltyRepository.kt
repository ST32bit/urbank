package com.urbank.app.data.repository

import com.urbank.app.domain.model.BankNotification
import com.urbank.app.domain.model.DomainError
import com.urbank.app.domain.model.LoyaltyProfile
import com.urbank.app.domain.model.LoyaltyTier
import com.urbank.app.domain.model.NotificationType
import com.urbank.app.domain.model.PointTransaction
import com.urbank.app.domain.model.PointTransactionType
import com.urbank.app.domain.model.RedeemedVoucher
import com.urbank.app.domain.model.RewardCategory
import com.urbank.app.domain.model.RewardVoucher
import com.urbank.app.domain.model.VoucherStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.UUID

class DefaultLoyaltyRepository(
    private val accountRepository: AccountRepository,
    private val notificationRepository: NotificationRepository,
    private val loyaltyDao: com.urbank.app.data.local.dao.LoyaltyDao? = null,
    private val transactionDao: com.urbank.app.data.local.dao.TransactionDao? = null,
    private val database: com.urbank.app.data.local.AppDatabase? = null,
) : LoyaltyRepository {

    private val profiles = MutableStateFlow<Map<Long, LoyaltyProfile>>(
        mapOf(
            1L to LoyaltyProfile(
                userId = 1L,
                pointsBalance = 3_850,
                totalPointsEarned = 3_850,
                tier = LoyaltyTier.SILVER,
            )
        )
    )

    private val availableVouchers = MutableStateFlow<List<RewardVoucher>>(
        listOf(
            RewardVoucher(
                id = "v-cash-20k",
                title = "Hoàn tiền vào tài khoản 20.000đ",
                brand = "Ur-Reward Cashback",
                category = RewardCategory.CASHBACK,
                pointsRequired = 200,
                originalValueVnd = 20_000L,
                brandIcon = "💸",
                description = "Hoàn tiền mặt trực tiếp 20.000đ vào tài khoản thanh toán UrBank của bạn.",
            ),
            RewardVoucher(
                id = "v-cash-50k",
                title = "Hoàn tiền vào tài khoản 50.000đ",
                brand = "Ur-Reward Cashback",
                category = RewardCategory.CASHBACK,
                pointsRequired = 480,
                originalValueVnd = 50_000L,
                brandIcon = "💰",
                description = "Hoàn tiền mặt trực tiếp 50.000đ vào tài khoản thanh toán UrBank của bạn.",
            ),
            RewardVoucher(
                id = "v-cash-200k",
                title = "Hoàn tiền VIP vào tài khoản 200.000đ",
                brand = "Ur-Reward VIP Cashback",
                category = RewardCategory.CASHBACK,
                pointsRequired = 1_800,
                originalValueVnd = 200_000L,
                brandIcon = "💎",
                description = "Hoàn tiền mặt trực tiếp 200.000đ vào tài khoản thanh toán UrBank của bạn.",
            ),
            RewardVoucher(
                id = "v-bill-cashback-30k",
                title = "Hoàn tiền thanh toán hóa đơn 30.000đ",
                brand = "Ur-Reward Bill Cashback",
                category = RewardCategory.CASHBACK,
                pointsRequired = 260,
                originalValueVnd = 30_000L,
                brandIcon = "⚡",
                description = "Mã ưu đãi đối tác bên ngoài giảm/hoàn 30.000đ cho hóa đơn dịch vụ liên kết.",
            ),
            RewardVoucher(
                id = "v-hl-30k",
                title = "Voucher Highlands Coffee 30.000đ",
                brand = "Highlands Coffee",
                category = RewardCategory.FOOD_BEVERAGE,
                pointsRequired = 250,
                originalValueVnd = 30_000L,
                brandIcon = "☕",
                description = "Áp dụng cho mọi hóa đơn đồ uống tại toàn bộ hệ thống Highlands Coffee toàn quốc.",
            ),
            RewardVoucher(
                id = "v-pl-50k",
                title = "E-Voucher Phúc Long 50.000đ",
                brand = "Phúc Long Tea & Coffee",
                category = RewardCategory.FOOD_BEVERAGE,
                pointsRequired = 450,
                originalValueVnd = 50_000L,
                brandIcon = "🍵",
                description = "Giảm 50.000đ khi thưởng thức Trà & Cà phê đậm vị tại Phúc Long.",
            ),
            RewardVoucher(
                id = "v-grab-50k",
                title = "Mã giảm 50.000đ GrabFood",
                brand = "Grab",
                category = RewardCategory.FOOD_BEVERAGE,
                pointsRequired = 400,
                originalValueVnd = 50_000L,
                brandIcon = "🍔",
                description = "Thỏa sức đặt món ngon giao tận nơi, áp dụng cho đơn từ 100.000đ.",
            ),
            RewardVoucher(
                id = "v-shp-100k",
                title = "Voucher Shopee 100.000đ",
                brand = "Shopee",
                category = RewardCategory.SHOPPING,
                pointsRequired = 850,
                originalValueVnd = 100_000L,
                brandIcon = "🛍️",
                description = "Giảm ngay 100.000đ cho đơn mua sắm trực tuyến trên sàn Shopee.",
            ),
            RewardVoucher(
                id = "v-vna-200k",
                title = "Ưu đãi vé bay VNA 200.000đ",
                brand = "Vietnam Airlines",
                category = RewardCategory.TRAVEL,
                pointsRequired = 1_600,
                originalValueVnd = 200_000L,
                brandIcon = "✈️",
                description = "Giảm trực tiếp 200.000đ khi đặt vé máy bay chặng nội địa & quốc tế.",
            ),
            RewardVoucher(
                id = "v-data-5gb",
                title = "Gói Data Tốc độ cao 5GB",
                brand = "Viettel / VinaPhone",
                category = RewardCategory.TELCO,
                pointsRequired = 300,
                originalValueVnd = 35_000L,
                brandIcon = "📶",
                description = "5GB dữ liệu data 4G/5G tốc độ cao sử dụng trong vòng 7 ngày.",
            ),
        )
    )

    private val redeemedVouchers = MutableStateFlow<List<RedeemedVoucher>>(
        listOf(
            RedeemedVoucher(
                id = "red-sample-1",
                voucherId = "v-hl-30k",
                title = "Voucher Highlands Coffee 30.000đ",
                brand = "Highlands Coffee",
                code = "HL-ME89234K",
                category = RewardCategory.FOOD_BEVERAGE,
                valueVnd = 30_000L,
                redeemedAt = System.currentTimeMillis() - 86400000L * 2,
                expiresAt = System.currentTimeMillis() + 86400000L * 28,
                status = VoucherStatus.ACTIVE,
            )
        )
    )

    private val pointTransactions = MutableStateFlow<List<PointTransaction>>(
        listOf(
            PointTransaction(
                id = "pt-3",
                userId = 1L,
                type = PointTransactionType.REDEEM,
                points = -250,
                description = "Đổi Voucher Highlands Coffee 30.000đ",
                timestamp = System.currentTimeMillis() - 86400000L * 2,
            ),
            PointTransaction(
                id = "pt-2",
                userId = 1L,
                type = PointTransactionType.EARN,
                points = 1_500,
                description = "Mở sổ tiết kiệm trực tuyến 20.000.000đ",
                timestamp = System.currentTimeMillis() - 86400000L * 5,
            ),
            PointTransaction(
                id = "pt-1",
                userId = 1L,
                type = PointTransactionType.EARN,
                points = 2_600,
                description = "Thanh toán hóa đơn & Chuyển khoản Napas 247",
                timestamp = System.currentTimeMillis() - 86400000L * 10,
            ),
        )
    )

    override fun observeProfile(userId: Long): Flow<LoyaltyProfile> {
        if (loyaltyDao != null) {
            return loyaltyDao.observeProfile(userId).map { entity ->
                entity?.toDomainModel() ?: LoyaltyProfile(
                    userId = userId,
                    pointsBalance = 0,
                    totalPointsEarned = 0,
                    tier = LoyaltyTier.STANDARD,
                )
            }
        }
        return profiles.map { map ->
            map[userId] ?: LoyaltyProfile(
                userId = userId,
                pointsBalance = 0,
                totalPointsEarned = 0,
                tier = LoyaltyTier.STANDARD,
            )
        }
    }

    override fun observeAvailableVouchers(): Flow<List<RewardVoucher>> = availableVouchers

    override fun observeRedeemedVouchers(userId: Long): Flow<List<RedeemedVoucher>> {
        val now = System.currentTimeMillis()
        if (loyaltyDao != null) {
            return loyaltyDao.observeRedeemedVouchers(userId).map { list ->
                list.map {
                    val model = it.toDomainModel()
                    if (model.status == VoucherStatus.ACTIVE && model.expiresAt < now) {
                        model.copy(status = VoucherStatus.EXPIRED)
                    } else {
                        model
                    }
                }
            }
        }
        return redeemedVouchers.map { list ->
            list.map { v ->
                if (v.status == VoucherStatus.ACTIVE && v.expiresAt < now) {
                    v.copy(status = VoucherStatus.EXPIRED)
                } else {
                    v
                }
            }
        }
    }

    override fun observePointTransactions(userId: Long): Flow<List<PointTransaction>> {
        if (loyaltyDao != null) {
            return loyaltyDao.observePointTransactions(userId).map { list -> list.map { it.toDomainModel() } }
        }
        return pointTransactions.map { list -> list.filter { it.userId == userId } }
    }

    override suspend fun earnPoints(userId: Long, basePoints: Int, description: String): Result<Int> {
        val currentProfile = if (loyaltyDao != null) {
            loyaltyDao.getProfile(userId)?.toDomainModel() ?: profiles.value[userId]
        } else {
            profiles.value[userId]
        } ?: LoyaltyProfile(
            userId = userId,
            pointsBalance = 0,
            totalPointsEarned = 0,
            tier = LoyaltyTier.STANDARD,
        )

        val multiplier = currentProfile.tier.multiplier
        val earned = (basePoints * multiplier).toInt()
        val newTotal = currentProfile.totalPointsEarned + earned
        val newBalance = currentProfile.pointsBalance + earned

        val newTier = when {
            newTotal >= LoyaltyTier.DIAMOND.minPoints -> LoyaltyTier.DIAMOND
            newTotal >= LoyaltyTier.GOLD.minPoints -> LoyaltyTier.GOLD
            newTotal >= LoyaltyTier.SILVER.minPoints -> LoyaltyTier.SILVER
            else -> LoyaltyTier.STANDARD
        }

        val updatedProfile = currentProfile.copy(
            pointsBalance = newBalance,
            totalPointsEarned = newTotal,
            tier = newTier,
        )
        val tx = PointTransaction(
            id = "pt-${UUID.randomUUID().toString().take(8)}",
            userId = userId,
            type = PointTransactionType.EARN,
            points = earned,
            description = description,
        )

        if (loyaltyDao != null) {
            loyaltyDao.upsertProfile(com.urbank.app.data.local.entity.LoyaltyProfileEntity.fromDomainModel(updatedProfile))
            loyaltyDao.insertPointTransaction(com.urbank.app.data.local.entity.PointTransactionEntity.fromDomainModel(tx))
        } else {
            profiles.update { map -> map + (userId to updatedProfile) }
            pointTransactions.update { listOf(tx) + it }
        }

        return Result.success(earned)
    }

    override suspend fun redeemVoucher(
        userId: Long,
        voucherId: String,
        targetAccountId: Long?,
    ): Result<RedeemedVoucher> {
        val voucher = availableVouchers.value.firstOrNull { it.id == voucherId }
            ?: return Result.failure(DomainError.InvalidData("Voucher không tồn tại"))

        val currentProfile = if (loyaltyDao != null) {
            loyaltyDao.getProfile(userId)?.toDomainModel() ?: profiles.value[userId]
        } else {
            profiles.value[userId]
        } ?: return Result.failure(DomainError.InvalidData("Hồ sơ hội viên không tồn tại"))

        if (currentProfile.pointsBalance < voucher.pointsRequired) {
            return Result.failure(DomainError.InvalidData("Điểm thưởng không đủ (Cần ${voucher.pointsRequired} điểm)"))
        }

        val updatedProfile = currentProfile.copy(
            pointsBalance = currentProfile.pointsBalance - voucher.pointsRequired,
        )
        val tx = PointTransaction(
            id = "pt-${UUID.randomUUID().toString().take(8)}",
            userId = userId,
            type = PointTransactionType.REDEEM,
            points = -voucher.pointsRequired,
            description = "Đổi ${voucher.title}",
        )

        val randomSuffix = UUID.randomUUID().toString().take(6).uppercase()
        val voucherCode = "UR-$randomSuffix"
        val now = System.currentTimeMillis()
        val expiresAt = now + (voucher.expiryDays * 86400000L)

        var creditedAccountNumber: String? = null
        if (voucher.category == RewardCategory.CASHBACK && voucher.originalValueVnd > 0L) {
            val destAccount = if (targetAccountId != null) {
                accountRepository.getAccountById(targetAccountId)
            } else {
                accountRepository.getAccountsByUserIdSync(userId)
                    .firstOrNull { it.accountType == com.urbank.app.domain.model.AccountType.CHECKING && it.status == "ACTIVE" }
            }
            if (destAccount != null) {
                creditedAccountNumber = destAccount.accountNumber
                accountRepository.updateAccount(destAccount.copy(balance = destAccount.balance + voucher.originalValueVnd))
                transactionDao?.insert(
                    com.urbank.app.data.local.entity.TransactionEntity(
                        fromAccountId = null,
                        toAccountId = destAccount.id,
                        amount = voucher.originalValueVnd,
                        type = com.urbank.app.domain.model.TransactionType.DEPOSIT,
                        status = com.urbank.app.domain.model.TransactionStatus.SUCCESS,
                        note = "Hoàn tiền Ur-Rewards: ${voucher.title}",
                        idempotencyKey = "reward_cb_${userId}_${voucherCode}",
                        timestamp = now,
                    ),
                )
            }
        }

        val redeemed = RedeemedVoucher(
            id = "red-${UUID.randomUUID().toString().take(8)}",
            voucherId = voucher.id,
            title = voucher.title,
            brand = voucher.brand,
            code = voucherCode,
            category = voucher.category,
            valueVnd = voucher.originalValueVnd,
            redeemedAt = now,
            expiresAt = expiresAt,
            status = if (creditedAccountNumber != null) VoucherStatus.USED else VoucherStatus.ACTIVE,
        )

        if (loyaltyDao != null) {
            loyaltyDao.upsertProfile(com.urbank.app.data.local.entity.LoyaltyProfileEntity.fromDomainModel(updatedProfile))
            loyaltyDao.insertPointTransaction(com.urbank.app.data.local.entity.PointTransactionEntity.fromDomainModel(tx))
            loyaltyDao.upsertRedeemedVoucher(com.urbank.app.data.local.entity.RedeemedVoucherEntity.fromDomainModel(userId, redeemed))
        } else {
            profiles.update { map -> map + (userId to updatedProfile) }
            pointTransactions.update { listOf(tx) + it }
            redeemedVouchers.update { listOf(redeemed) + it }
        }

        val notifMsg = if (creditedAccountNumber != null) {
            "Đã cộng ${com.urbank.app.domain.util.CurrencyFormatter.formatVnd(voucher.originalValueVnd)} vào tài khoản $creditedAccountNumber từ ưu đãi ${voucher.title}."
        } else {
            "Đã đổi ${voucher.title} (mã $voucherCode). Xuất trình mã khi sử dụng ngoài đối tác."
        }
        notificationRepository.addNotification(
            BankNotification(
                userId = userId,
                title = "Đổi ưu đãi Ur-Rewards thành công",
                message = notifMsg,
                type = NotificationType.PROMOTION,
                amountChange = if (creditedAccountNumber != null) voucher.originalValueVnd else null,
            )
        )

        return Result.success(redeemed)
    }

    override suspend fun seedDefaultsIfEmpty(userId: Long) {
        if (loyaltyDao != null && loyaltyDao.getProfile(userId) == null) {
            val defaultProfile = profiles.value[userId] ?: LoyaltyProfile(
                userId = userId,
                pointsBalance = 0,
                totalPointsEarned = 0,
                tier = LoyaltyTier.STANDARD,
            )
            loyaltyDao.insertProfileIfAbsent(
                com.urbank.app.data.local.entity.LoyaltyProfileEntity.fromDomainModel(defaultProfile),
            )
            loyaltyDao.insertRedeemedVouchersIfAbsent(
                redeemedVouchers.value.map {
                    com.urbank.app.data.local.entity.RedeemedVoucherEntity.fromDomainModel(userId, it)
                },
            )
            loyaltyDao.insertPointTransactionsIfAbsent(
                pointTransactions.value
                    .filter { it.userId == userId }
                    .map { com.urbank.app.data.local.entity.PointTransactionEntity.fromDomainModel(it) },
            )
        }
    }

    override suspend fun markVoucherUsed(redeemedVoucherId: String): Result<Unit> {
        if (loyaltyDao != null) {
            loyaltyDao.getRedeemedVoucherById(redeemedVoucherId)
                ?: return Result.failure(DomainError.NotFound("Không tìm thấy voucher đã đổi"))
            loyaltyDao.deleteRedeemedVoucherById(redeemedVoucherId)
            return Result.success(Unit)
        }
        redeemedVouchers.update { list ->
            list.filterNot { it.id == redeemedVoucherId }
        }
        return Result.success(Unit)
    }
}
