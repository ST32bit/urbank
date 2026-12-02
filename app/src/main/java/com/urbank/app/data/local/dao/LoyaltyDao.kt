package com.urbank.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.urbank.app.data.local.entity.LoyaltyProfileEntity
import com.urbank.app.data.local.entity.PointTransactionEntity
import com.urbank.app.data.local.entity.RedeemedVoucherEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LoyaltyDao {

    @Query("SELECT * FROM loyalty_profiles WHERE user_id = :userId LIMIT 1")
    fun observeProfile(userId: Long): Flow<LoyaltyProfileEntity?>

    @Query("SELECT * FROM loyalty_profiles WHERE user_id = :userId LIMIT 1")
    suspend fun getProfile(userId: Long): LoyaltyProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: LoyaltyProfileEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProfileIfAbsent(profile: LoyaltyProfileEntity)

    @Query("SELECT * FROM redeemed_vouchers WHERE user_id = :userId ORDER BY redeemed_at DESC")
    fun observeRedeemedVouchers(userId: Long): Flow<List<RedeemedVoucherEntity>>

    @Query("SELECT * FROM redeemed_vouchers WHERE id = :id LIMIT 1")
    suspend fun getRedeemedVoucherById(id: String): RedeemedVoucherEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRedeemedVoucher(voucher: RedeemedVoucherEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRedeemedVouchersIfAbsent(vouchers: List<RedeemedVoucherEntity>)

    @Query("DELETE FROM redeemed_vouchers WHERE id = :id")
    suspend fun deleteRedeemedVoucherById(id: String)

    @Query("SELECT * FROM point_transactions WHERE user_id = :userId ORDER BY timestamp DESC")
    fun observePointTransactions(userId: Long): Flow<List<PointTransactionEntity>>

    @Query("SELECT COUNT(*) FROM point_transactions WHERE user_id = :userId")
    suspend fun countPointTransactions(userId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPointTransaction(tx: PointTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPointTransactionsIfAbsent(txs: List<PointTransactionEntity>)
}
