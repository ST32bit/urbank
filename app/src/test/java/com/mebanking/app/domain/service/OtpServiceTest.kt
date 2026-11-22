package com.mebanking.app.domain.service

import androidx.test.core.app.ApplicationProvider
import com.mebanking.app.data.local.AppDatabase
import com.mebanking.app.data.local.dao.OtpCodeDao
import com.mebanking.app.data.local.entity.UserEntity
import com.mebanking.app.data.local.security.PasswordHasher
import com.mebanking.app.domain.model.Role
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OtpServiceTest {

    private lateinit var db: AppDatabase
    private lateinit var otpCodeDao: OtpCodeDao
    private lateinit var otpService: DefaultOtpService
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = runTest {
        db = AppDatabase.buildInMemoryDatabase(ApplicationProvider.getApplicationContext())
        otpCodeDao = db.otpCodeDao()
        otpService = DefaultOtpService(
            otpCodeDao = otpCodeDao,
            passwordHasher = PasswordHasher,
            ioDispatcher = testDispatcher,
        )

        // Seed test user for foreign key constraint
        db.userDao().insert(
            UserEntity(
                id = 1L,
                username = "testcustomer",
                passwordHash = "hash",
                fullName = "Khách Hàng Test",
                email = "khach@test.com",
                phone = "0900000000",
                role = Role.CUSTOMER,
            ),
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun generateOtp_createsValid6DigitCodeAndHashesIt() = runTest(testDispatcher) {
        val result = otpService.generateOtp(1L)
        assertTrue(result.isSuccess)

        val challenge = result.getOrThrow()
        assertEquals(6, challenge.code.length)
        assertTrue(challenge.code.all(Char::isDigit))
        assertTrue(challenge.expiresAt > System.currentTimeMillis())

        val stored = otpCodeDao.getValidOtp(1L)
        assertNotNull(stored)
        assertFalse(stored!!.isUsed)
        // Code is stored hashed, NOT plaintext!
        assertTrue(stored.codeHash.contains(":"))
        assertTrue(PasswordHasher.verifyPassword(challenge.code, stored.codeHash))
    }

    @Test
    fun verifyOtp_matchingCode_returnsTrueAndMarksUsed() = runTest(testDispatcher) {
        val challenge = otpService.generateOtp(1L).getOrThrow()

        val verifyResult = otpService.verifyOtp(1L, challenge.code)
        assertTrue(verifyResult.isSuccess)
        assertTrue(verifyResult.getOrThrow())

        // Ensure marked as used (re-use / replay attack prevented)
        val validOtpAfter = otpCodeDao.getValidOtp(1L)
        assertNull(validOtpAfter)

        val replayResult = otpService.verifyOtp(1L, challenge.code)
        assertTrue(replayResult.isFailure)
    }

    @Test
    fun verifyOtp_wrongCode_returnsFailure() = runTest(testDispatcher) {
        val challenge = otpService.generateOtp(1L).getOrThrow()
        val wrongCode = if (challenge.code == "123456") "654321" else "123456"

        val verifyResult = otpService.verifyOtp(1L, wrongCode)
        assertTrue(verifyResult.isFailure)
        assertTrue(verifyResult.exceptionOrNull()!!.message!!.contains("không chính xác"))

        // Original valid OTP is still valid (not yet marked used)
        val stillValid = otpCodeDao.getValidOtp(1L)
        assertNotNull(stillValid)
    }
}
