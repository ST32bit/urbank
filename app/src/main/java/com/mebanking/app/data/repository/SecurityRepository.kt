package com.mebanking.app.data.repository

import com.mebanking.app.domain.model.LoginAuditLog
import com.mebanking.app.domain.model.SecuritySettings
import com.mebanking.app.domain.model.TransactionLimits
import com.mebanking.app.domain.model.TrustedDevice
import kotlinx.coroutines.flow.Flow

interface SecurityRepository {
    fun observeLimits(userId: Long): Flow<TransactionLimits>
    fun observeSettings(userId: Long): Flow<SecuritySettings>
    fun observeTrustedDevices(userId: Long): Flow<List<TrustedDevice>>
    fun observeAuditLogs(userId: Long): Flow<List<LoginAuditLog>>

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
}
