package com.urbank.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.urbank.app.data.local.entity.CounterWithdrawalEntity
import com.urbank.app.data.local.entity.LimitChangeRequestEntity
import com.urbank.app.data.local.entity.LoginAuditLogEntity
import com.urbank.app.data.local.entity.OfficerSupportRequestEntity
import com.urbank.app.data.local.entity.SecurityProfileEntity
import com.urbank.app.data.local.entity.TrustedDeviceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SecurityDao {

    @Query("SELECT * FROM security_profiles WHERE user_id = :userId LIMIT 1")
    fun observeProfile(userId: Long): Flow<SecurityProfileEntity?>

    @Query("SELECT * FROM security_profiles WHERE user_id = :userId LIMIT 1")
    suspend fun getProfile(userId: Long): SecurityProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: SecurityProfileEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProfileIfAbsent(profile: SecurityProfileEntity)

    @Query("UPDATE security_profiles SET privacy_shield_enabled = :enabled WHERE user_id = :userId")
    suspend fun updatePrivacyShield(userId: Long, enabled: Boolean): Int

    @Query("UPDATE security_profiles SET monthly_budget_vnd = :budgetVnd WHERE user_id = :userId")
    suspend fun updateMonthlyBudget(userId: Long, budgetVnd: Long): Int

    @Query("SELECT * FROM trusted_devices WHERE user_id = :userId ORDER BY last_active DESC")
    fun observeTrustedDevices(userId: Long): Flow<List<TrustedDeviceEntity>>

    @Query("SELECT * FROM trusted_devices WHERE user_id = :userId ORDER BY last_active DESC")
    suspend fun getTrustedDevices(userId: Long): List<TrustedDeviceEntity>

    @Query("SELECT COUNT(*) FROM trusted_devices WHERE user_id = :userId")
    suspend fun countTrustedDevices(userId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrustedDevice(device: TrustedDeviceEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTrustedDevicesIfAbsent(devices: List<TrustedDeviceEntity>)

    @Query("UPDATE trusted_devices SET is_current_device = 0 WHERE user_id = :userId AND id != :activeDeviceId")
    suspend fun markOtherDevicesInactive(userId: Long, activeDeviceId: String): Int

    @Query("DELETE FROM trusted_devices WHERE user_id = :userId AND id = :deviceId")
    suspend fun deleteTrustedDevice(userId: Long, deviceId: String): Int

    @Query("DELETE FROM trusted_devices WHERE user_id = :userId")
    suspend fun deleteAllTrustedDevicesForUser(userId: Long): Int

    @Query("SELECT * FROM login_audit_logs WHERE user_id = :userId ORDER BY timestamp DESC")
    fun observeLoginAuditLogs(userId: Long): Flow<List<LoginAuditLogEntity>>

    @Query("SELECT * FROM login_audit_logs WHERE user_id = :userId ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getLoginAuditLogs(userId: Long, limit: Int = 50): List<LoginAuditLogEntity>

    @Query("SELECT COUNT(*) FROM login_audit_logs WHERE user_id = :userId")
    suspend fun countLoginAuditLogs(userId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoginAuditLog(log: LoginAuditLogEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLoginAuditLogsIfAbsent(logs: List<LoginAuditLogEntity>)

    @Query("DELETE FROM login_audit_logs WHERE user_id = :userId")
    suspend fun deleteAllLoginAuditLogsForUser(userId: Long): Int

    // Transfer Limit Change Requests (24h Cooldown + Officer Approval)
    @Query("SELECT * FROM limit_change_requests WHERE user_id = :userId ORDER BY created_at DESC")
    fun observeLimitRequestsByUser(userId: Long): Flow<List<LimitChangeRequestEntity>>

    @Query("SELECT * FROM limit_change_requests ORDER BY created_at DESC")
    fun observeAllLimitRequests(): Flow<List<LimitChangeRequestEntity>>

    @Query("SELECT * FROM limit_change_requests WHERE user_id = :userId ORDER BY created_at DESC LIMIT 1")
    suspend fun getLatestLimitRequest(userId: Long): LimitChangeRequestEntity?

    @Query("SELECT * FROM limit_change_requests WHERE user_id = :userId AND status = 'PENDING' ORDER BY created_at DESC LIMIT 1")
    suspend fun getPendingLimitRequest(userId: Long): LimitChangeRequestEntity?

    @Query("SELECT * FROM limit_change_requests WHERE id = :requestId LIMIT 1")
    suspend fun getLimitRequestById(requestId: String): LimitChangeRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLimitRequest(request: LimitChangeRequestEntity)

    // Counter Withdrawals (Officer Confirmation Queue)
    @Query("SELECT * FROM counter_withdrawals WHERE user_id = :userId ORDER BY created_at DESC")
    fun observeCounterWithdrawalsByUser(userId: Long): Flow<List<CounterWithdrawalEntity>>

    @Query("SELECT * FROM counter_withdrawals ORDER BY created_at DESC")
    fun observeAllCounterWithdrawals(): Flow<List<CounterWithdrawalEntity>>

    @Query("SELECT * FROM counter_withdrawals WHERE ticket_code = :ticketCode LIMIT 1")
    suspend fun getCounterWithdrawalByCode(ticketCode: String): CounterWithdrawalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCounterWithdrawal(ticket: CounterWithdrawalEntity)

    // Officer Support / Unlock / Password Reset Requests
    @Query("SELECT * FROM officer_support_requests ORDER BY created_at DESC")
    fun observeAllSupportRequests(): Flow<List<OfficerSupportRequestEntity>>

    @Query("SELECT * FROM officer_support_requests WHERE user_id = :userId ORDER BY created_at DESC")
    fun observeSupportRequestsByUser(userId: Long): Flow<List<OfficerSupportRequestEntity>>

    @Query("SELECT * FROM officer_support_requests WHERE id = :requestId LIMIT 1")
    suspend fun getSupportRequestById(requestId: String): OfficerSupportRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSupportRequest(request: OfficerSupportRequestEntity)
}
