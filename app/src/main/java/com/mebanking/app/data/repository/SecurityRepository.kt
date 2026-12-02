package com.mebanking.app.data.repository

import com.mebanking.app.domain.model.CounterWithdrawalTicket
import com.mebanking.app.domain.model.LimitChangeRequest
import com.mebanking.app.domain.model.LoginAuditLog
import com.mebanking.app.domain.model.SecuritySettings
import com.mebanking.app.domain.model.TransactionLimits
import com.mebanking.app.domain.model.TrustedDevice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface SecurityRepository {
    fun observeLimits(userId: Long): Flow<TransactionLimits>
    fun observeSettings(userId: Long): Flow<SecuritySettings>
    fun observeTrustedDevices(userId: Long): Flow<List<TrustedDevice>>
    fun observeAuditLogs(userId: Long): Flow<List<LoginAuditLog>>

    fun observeLimitRequests(userId: Long): Flow<List<LimitChangeRequest>> = flowOf(emptyList())
    fun observeAllLimitRequests(): Flow<List<LimitChangeRequest>> = flowOf(emptyList())
    suspend fun submitLimitChangeRequest(
        userId: Long,
        username: String,
        fullName: String,
        perTx: Long,
        dailyTransfer: Long,
        dailyBill: Long,
    ): Result<LimitChangeRequest> = Result.failure(UnsupportedOperationException())

    suspend fun reviewLimitChangeRequest(
        requestId: String,
        approve: Boolean,
        reviewerNote: String? = null,
    ): Result<LimitChangeRequest> = Result.failure(UnsupportedOperationException())

    suspend fun disableAllBiometricsAndDeleteData(userId: Long): Result<Unit> = Result.success(Unit)
    suspend fun recordCurrentLoginSession(
        userId: Long,
        locationLabel: String?,
        isSuccess: Boolean,
        failureReason: String? = null,
    ) {}

    fun observeCounterWithdrawals(userId: Long): Flow<List<CounterWithdrawalTicket>> = flowOf(emptyList())
    fun observeAllCounterWithdrawals(): Flow<List<CounterWithdrawalTicket>> = flowOf(emptyList())
    suspend fun saveCounterWithdrawalTicket(ticket: CounterWithdrawalTicket): Result<Unit> = Result.success(Unit)
    suspend fun markCounterWithdrawalDispensed(ticketCode: String): Result<CounterWithdrawalTicket> =
        Result.failure(UnsupportedOperationException())

    suspend fun updateLimits(
        userId: Long,
        perTx: Long,
        dailyTransfer: Long,
        dailyBill: Long,
    ): Result<TransactionLimits>

    suspend fun toggleBiometricLogin(userId: Long, enabled: Boolean): Result<Boolean>
    suspend fun toggleBiometricTransaction(userId: Long, enabled: Boolean): Result<Boolean>
    suspend fun setAccountAlias(userId: Long, alias: String): Result<String>
    suspend fun removeTrustedDevice(userId: Long, deviceId: String): Result<Unit>
    suspend fun changeSmartOtpPin(userId: Long, oldPin: String, newPin: String): Result<Unit>
    suspend fun triggerEmergencyLock(userId: Long): Result<Unit>
    suspend fun unlockEmergency(userId: Long): Result<Unit>
    suspend fun activatePanicFreeze(userId: Long): Result<Unit>
    suspend fun deactivatePanicFreeze(userId: Long, pin: String): Result<Boolean>

    fun observePrivacyShield(userId: Long): Flow<Boolean> = kotlinx.coroutines.flow.flowOf(false)
    fun observeMonthlyBudget(userId: Long): Flow<Long> = kotlinx.coroutines.flow.flowOf(20_000_000L)
    suspend fun setPrivacyShield(userId: Long, enabled: Boolean): Result<Boolean> = Result.success(enabled)
    suspend fun setMonthlyBudget(userId: Long, budgetVnd: Long): Result<Long> = Result.success(budgetVnd)
    suspend fun recordDailySpend(userId: Long, amount: Long) {}
    suspend fun checkTransferAllowed(userId: Long, amount: Long): Result<Unit> = Result.success(Unit)
    suspend fun verifySmartOtpPin(userId: Long, pin: String): Boolean = (pin == "123456")
    suspend fun isSmartOtpLocked(userId: Long): Boolean = false
    suspend fun unlockSmartOtp(userId: Long) {}
    suspend fun seedDefaultsIfEmpty(userId: Long = 1L) {}
}
