package com.mebanking.app

import android.Manifest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import com.mebanking.app.data.local.seed.DatabaseSeeder.TestFixtures.CUSTOMER_USERNAME
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Phase 5.1 instrumented smoke tests running on a real Android runtime.
 *
 * They exercise the same Room database, seed data and ViewModels as a user,
 * which catches runtime-only defects (Compose navigation, QR bitmap rendering,
 * CameraX/ML Kit dialog wiring) that JVM unit tests cannot cover.
 */
@RunWith(AndroidJUnit4::class)
class MebankingUiFlowTest {

    @get:Rule
    val cameraPermission: GrantPermissionRule =
        GrantPermissionRule.grant(Manifest.permission.CAMERA)

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val app: MEbankingApplication
        get() = InstrumentationRegistry.getInstrumentation()
            .targetContext.applicationContext as MEbankingApplication

    @Before
    fun resetSessionAndWaitForSeedData() {
        runBlocking { app.container.databaseReady.await() }
        app.container.sessionManager.reset()
        composeRule.waitUntil(TIMEOUT_MS) {
            composeRule.onAllNodesWithText(LOGIN_BUTTON)
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun invalidCredentials_showInlineError() {
        composeRule.onNodeWithText("Tên đăng nhập")
            .performTextInput(CUSTOMER_USERNAME)
        composeRule.onNodeWithText("Mật khẩu")
            .performTextInput("wrong-password")
        composeRule.onNodeWithText(LOGIN_BUTTON)
            .performScrollTo()
            .performClick()

        composeRule.waitUntil(TIMEOUT_MS) {
            composeRule.onAllNodesWithText("Invalid username or password", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun demoCredentials_loginReachesHome() {
        loginAsCustomer()

        composeRule.onNodeWithText("Xin chào 👋").assertIsDisplayed()
        scrollUntilVisible("Dịch vụ tài chính")
        composeRule.onNodeWithText("Dịch vụ tài chính").assertIsDisplayed()
    }

    @Test
    fun qrManualEntry_fillsTransferDestinationAccount() {
        loginAsCustomer()

        scrollUntilVisible("Napas 24/7")
        composeRule.onNodeWithText("Napas 24/7")
            .performClick()
        composeRule.waitUntil(TIMEOUT_MS) {
            composeRule.onAllNodesWithText("Chuyển tiền nội bộ")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("Quét QR", substring = true)
            .performClick()
        composeRule.waitUntil(TIMEOUT_MS) {
            composeRule.onAllNodesWithText("Quét mã VietQR")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Manual path avoids depending on a physical/emulated camera frame.
        composeRule.onNodeWithText("Nhập tay").performClick()
        composeRule.onNodeWithText("Số tài khoản hoặc nội dung mã VietQR")
            .performTextInput(TARGET_ACCOUNT)
        composeRule.onNodeWithText("Áp dụng").performClick()

        composeRule.waitUntil(TIMEOUT_MS) {
            composeRule.onAllNodesWithText("Quét mã VietQR")
                .fetchSemanticsNodes().isEmpty()
        }
        val filled = composeRule.onAllNodesWithText(TARGET_ACCOUNT).fetchSemanticsNodes()
        assertTrue("Destination account should be filled from the scanned code", filled.isNotEmpty())
    }

    @Test
    fun myQrScreen_rendersScannableVietQrBitmap() {
        loginAsCustomer()

        scrollUntilVisible("Nhận tiền VietQR")
        composeRule.onNodeWithText("Nhận tiền VietQR")
            .performClick()
        composeRule.waitUntil(TIMEOUT_MS) {
            composeRule.onAllNodesWithText("Mã QR của tôi")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("NAPAS 247 • VIETQR").assertIsDisplayed()
        // Present only when the ZXing bitmap was generated successfully.
        composeRule.onNodeWithContentDescription("Mã VietQR nhận tiền").assertIsDisplayed()
    }

    private fun loginAsCustomer() {
        composeRule.onNodeWithText("Nguyễn Văn Khách")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithText(LOGIN_BUTTON)
            .performScrollTo()
            .performClick()
        composeRule.waitUntil(TIMEOUT_MS) {
            composeRule.onAllNodesWithText("Xin chào 👋")
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    /**
     * The Home dashboard is a LazyColumn; quick actions may start below the
     * viewport, so swipe until the target text is composed and visible.
     */
    private fun scrollUntilVisible(text: String) {
        repeat(8) {
            if (composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()) return
            composeRule.onRoot().performTouchInput { swipeUp() }
            composeRule.waitForIdle()
        }
        throw AssertionError("Could not scroll home to '$text'")
    }

    private companion object {
        // Generous timeout: CI/emulator cold start + CameraX binding can take
        // several seconds on software-rendered devices.
        const val TIMEOUT_MS = 60_000L
        const val LOGIN_BUTTON = "ĐĂNG NHẬP NGÂN HÀNG"
        const val TARGET_ACCOUNT = "200123456789"
    }
}
