package com.mebanking.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mebanking.app.data.local.entity.LoginAuditLogEntity
import com.mebanking.app.data.local.entity.SecurityProfileEntity
import com.mebanking.app.data.local.entity.TrustedDeviceEntity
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

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTrustedDevicesIfAbsent(devices: List<TrustedDeviceEntity>)

    @Query("DELETE FROM trusted_devices WHERE user_id = :userId AND id = :deviceId")
    suspend fun deleteTrustedDevice(userId: Long, deviceId: String): Int

    @Query("SELECT * FROM login_audit_logs WHERE user_id = :userId ORDER BY timestamp DESC")
    fun observeLoginAuditLogs(userId: Long): Flow<List<LoginAuditLogEntity>>

    @Query("SELECT COUNT(*) FROM login_audit_logs WHERE user_id = :userId")
    suspend fun countLoginAuditLogs(userId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoginAuditLog(log: LoginAuditLogEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLoginAuditLogsIfAbsent(logs: List<LoginAuditLogEntity>)
}
