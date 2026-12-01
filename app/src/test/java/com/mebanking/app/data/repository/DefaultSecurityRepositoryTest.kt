package com.mebanking.app.data.repository

import com.mebanking.app.domain.model.BankNotification
import com.mebanking.app.domain.model.DomainError
import com.mebanking.app.domain.model.NotificationType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DefaultSecurityRepositoryTest {

    private lateinit var fakeNotificationRepo: FakeNotificationRepository
    private lateinit var repository: DefaultSecurityRepository

    @Before
    fun setUp() {
        fakeNotificationRepo = FakeNotificationRepository()
        repository = DefaultSecurityRepository(
            notificationRepository = fakeNotificationRepo,
        )
    }

    @Test
    fun observeLimits_returnsDefaultLimits() = runTest {
        val limits = repository.observeLimits(1L).first()
        assertEquals(100_000_000L, limits.perTransactionLimit)
        assertEquals(300_000_000L, limits.dailyTransferLimit)
        assertEquals(50_000_000L, limits.dailyBillLimit)
        assertEquals(15_250_000L, limits.dailySpentToday)
        assertEquals(300_000_000L - 15_250_000L, limits.remainingDailyLimit)
    }

    @Test
    fun updateLimits_failsWhenPerTxExceedsDaily() = runTest {
        val result = repository.updateLimits(
            userId = 1L,
            perTx = 500_000_000L,
            dailyTransfer = 100_000_000L,
            dailyBill = 50_000_000L,
        )
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is DomainError.InvalidData)
    }

    @Test
    fun updateLimits_successUpdatesStateAndSendsNotification() = runTest {
        val result = repository.updateLimits(
            userId = 1L,
            perTx = 50_000_000L,
            dailyTransfer = 200_000_000L,
            dailyBill = 30_000_000L,
        )
        assertTrue(result.isSuccess)

        val updated = repository.observeLimits(1L).first()
        assertEquals(50_000_000L, updated.perTransactionLimit)
        assertEquals(200_000_000L, updated.dailyTransferLimit)

        val notifs = fakeNotificationRepo.observeNotifications(1L).first()
        assertTrue(notifs.any { it.type == NotificationType.SECURITY })
    }

    @Test
    fun toggleBiometrics_updatesSettings() = runTest {
        val result = repository.toggleBiometricLogin(1L, false)
        assertTrue(result.isSuccess)
        assertFalse(result.getOrNull()!!)

        val settings = repository.observeSettings(1L).first()
        assertFalse(settings.biometricLoginEnabled)

        val notifs = fakeNotificationRepo.observeNotifications(1L).first()
        assertTrue(notifs.any { it.type == NotificationType.SECURITY })
    }

    @Test
    fun setAccountAlias_validatesFormatAndSaves() = runTest {
        // Alias chứa ký tự đặc biệt không hợp lệ
        val invalid = repository.setAccountAlias(1L, "abc!@#")
        assertTrue(invalid.isFailure)

        // Alias quá ngắn
        val tooShort = repository.setAccountAlias(1L, "ab")
        assertTrue(tooShort.isFailure)

        // Alias hợp lệ
        val success = repository.setAccountAlias(1L, "anh.duc88")
        assertTrue(success.isSuccess)
        assertEquals("anh.duc88", success.getOrNull())

        val settings = repository.observeSettings(1L).first()
        assertEquals("anh.duc88", settings.accountAlias)
    }

    @Test
    fun removeTrustedDevice_cannotRemoveCurrentDevice() = runTest {
        val result = repository.removeTrustedDevice(1L, "dev-pixel")
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is DomainError.InvalidData)
    }

    @Test
    fun removeTrustedDevice_removesOtherDevice() = runTest {
        val result = repository.removeTrustedDevice(1L, "dev-iphone")
        assertTrue(result.isSuccess)

        val devices = repository.observeTrustedDevices(1L).first()
        assertFalse(devices.any { it.id == "dev-iphone" })
    }

    @Test
    fun changeSmartOtpPin_validatesPinRequirements() = runTest {
        // Sai mã PIN cũ
        val wrongOld = repository.changeSmartOtpPin(1L, "999999", "654321")
        assertTrue(wrongOld.isFailure)

        // Mã PIN mới không đủ 6 số
        val invalidLen = repository.changeSmartOtpPin(1L, "123456", "1234")
        assertTrue(invalidLen.isFailure)

        // Thành công
        val success = repository.changeSmartOtpPin(1L, "123456", "654321")
        assertTrue(success.isSuccess)
    }

    @Test
    fun emergencyLock_togglesEmergencyStatus() = runTest {
        repository.triggerEmergencyLock(1L)
        assertTrue(repository.observeSettings(1L).first().isEmergencyLocked)

        repository.unlockEmergency(1L)
        assertFalse(repository.observeSettings(1L).first().isEmergencyLocked)
    }

    @Test
    fun verifySmartOtpPin_rejects000000_and_locksAfterFiveFailures() = runTest {
        assertFalse(repository.verifySmartOtpPin(1L, "000000"))
        assertFalse(repository.isSmartOtpLocked(1L))
        // 4 more consecutive failures -> total 5 -> locks Smart OTP
        repeat(4) {
            assertFalse(repository.verifySmartOtpPin(1L, "999999"))
        }
        assertTrue(repository.isSmartOtpLocked(1L))
        // Even default 123456 is rejected while locked
        assertFalse(repository.verifySmartOtpPin(1L, "123456"))
        // Unlocking restores access
        repository.unlockSmartOtp(1L)
        assertFalse(repository.isSmartOtpLocked(1L))
        assertTrue(repository.verifySmartOtpPin(1L, "123456"))
    }

    // --- Double ---

    private class FakeNotificationRepository : NotificationRepository {
        private val _notifications = MutableStateFlow<List<BankNotification>>(emptyList())

        override fun observeNotifications(userId: Long): Flow<List<BankNotification>> =
            _notifications.map { list -> list.filter { it.userId == userId } }

        override fun observeUnreadCount(userId: Long): Flow<Int> =
            _notifications.map { list -> list.count { it.userId == userId && !it.isRead } }

        override suspend fun addNotification(notification: BankNotification) {
            _notifications.update { listOf(notification) + it }
        }

        override suspend fun markAsRead(notificationId: Long) {
            _notifications.update { list ->
                list.map { if (it.id == notificationId) it.copy(isRead = true) else it }
            }
        }

        override suspend fun markAllAsRead(userId: Long) {
            _notifications.update { list ->
                list.map { if (it.userId == userId) it.copy(isRead = true) else it }
            }
        }
    }
}
