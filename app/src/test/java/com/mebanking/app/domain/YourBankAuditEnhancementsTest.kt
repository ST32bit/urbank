package com.mebanking.app.domain

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import com.mebanking.app.domain.model.FaceRecognitionResult
import com.mebanking.app.domain.service.DefaultFaceRecognitionService
import com.mebanking.app.ui.common.VnPaySandboxSigner
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class YourBankAuditEnhancementsTest {

    @Test
    fun vnPaySandboxSigner_signsAndDetectsTampering() {
        val req = VnPaySandboxSigner.buildSignedPaymentRequest(
            amountVnd = 500_000L,
            orderInfo = "Nap tien YourBank",
            txnRef = "YB12345678",
        )
        assertTrue(req.paymentUrl.startsWith("https://sandbox.vnpayment.vn/paymentv2/vpcpay.html?"))
        assertTrue(req.paymentUrl.contains("vnp_Amount=50000000"))
        assertTrue(req.secureHash.length == 128)

        val validUri = Uri.parse(req.paymentUrl)
        assertTrue(VnPaySandboxSigner.verifyReturnUri(validUri))

        val tamperedUri = Uri.parse(req.paymentUrl.replace("vnp_Amount=50000000", "vnp_Amount=100"))
        assertFalse(VnPaySandboxSigner.verifyReturnUri(tamperedUri))
    }

    @Test
    fun faceRecognitionService_matchesSameVisualBitmapAndRejectsContrastingBitmap() = runTest {
        val service = DefaultFaceRecognitionService()
        val sampleA1 = createSyntheticFaceJpeg(skinColor = Color.rgb(228, 186, 152), eyeShade = Color.DKGRAY, shirtColor = Color.BLUE)
        val sampleA2 = createSyntheticFaceJpeg(skinColor = Color.rgb(225, 183, 150), eyeShade = Color.DKGRAY, shirtColor = Color.BLUE)
        val sampleB = createSyntheticFaceJpeg(skinColor = Color.rgb(40, 210, 80), eyeShade = Color.YELLOW, shirtColor = Color.RED)

        assertTrue(service.enrollFace(42L, sampleA1).isSuccess)

        val sameResult = service.verifyFace(42L, sampleA2)
        assertTrue("Similar visual face frame must match", sameResult is FaceRecognitionResult.Match)

        val diffResult = service.verifyFace(42L, sampleB)
        assertTrue("Contrasting visual frame must be rejected", diffResult is FaceRecognitionResult.Mismatch)
    }

    private fun createSyntheticFaceJpeg(skinColor: Int, eyeShade: Int, shirtColor: Int): ByteArray {
        val bmp = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        val p = Paint()
        p.color = shirtColor
        canvas.drawRect(16f, 92f, 112f, 128f, p)
        p.color = skinColor
        canvas.drawOval(32f, 20f, 96f, 96f, p)
        p.color = eyeShade
        canvas.drawCircle(50f, 48f, 6f, p)
        canvas.drawCircle(78f, 48f, 6f, p)
        canvas.drawRect(54f, 74f, 74f, 79f, p)
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
        bmp.recycle()
        return out.toByteArray()
    }
}
