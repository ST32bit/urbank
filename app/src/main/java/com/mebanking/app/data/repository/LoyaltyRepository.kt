package com.mebanking.app.data.repository

import com.mebanking.app.domain.model.LoyaltyProfile
import com.mebanking.app.domain.model.PointTransaction
import com.mebanking.app.domain.model.RedeemedVoucher
import com.mebanking.app.domain.model.RewardVoucher
import kotlinx.coroutines.flow.Flow

interface LoyaltyRepository {
    fun observeProfile(userId: Long): Flow<LoyaltyProfile>
    fun observeAvailableVouchers(): Flow<List<RewardVoucher>>
    fun observeRedeemedVouchers(userId: Long): Flow<List<RedeemedVoucher>>
    fun observePointTransactions(userId: Long): Flow<List<PointTransaction>>

    suspend fun earnPoints(userId: Long, basePoints: Int, description: String): Result<Int>
    suspend fun redeemVoucher(userId: Long, voucherId: String, targetAccountId: Long? = null): Result<RedeemedVoucher>
    suspend fun markVoucherUsed(redeemedVoucherId: String): Result<Unit>
    suspend fun seedDefaultsIfEmpty(userId: Long = 1L) {}
}
