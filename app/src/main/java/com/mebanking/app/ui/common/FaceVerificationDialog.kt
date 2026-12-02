package com.mebanking.app.ui.common

import androidx.compose.runtime.Composable
import com.mebanking.app.domain.service.SecurityGatekeeper

/**
 * Backward-compatible wrapper delegating to [FaceLivenessScannerSheet]
 * (CameraX Front Oval + ML Kit FaceDetection + Soft Cosmic Rose-Nebula theme + Emulator fallback).
 */
@Composable
fun FaceVerificationDialog(
    amountText: String,
    isVerifying: Boolean,
    errorMessage: String? = null,
    reasonText: String? = null,
    enrollMode: Boolean = false,
    targetUserId: Long? = null,
    onConfirmScan: () -> Unit,
    onDismiss: () -> Unit,
) {
    FaceLivenessScannerSheet(
        title = "Xác thực khuôn mặt chính chủ",
        subtitle = reasonText
            ?: "Giao dịch giá trị cao ($amountText) vượt hạn mức 10.000.000 ₫ theo QĐ 2345/QĐ-NHNN. Đưa khuôn mặt vào khung hình bầu dục.",
        isVerifying = isVerifying,
        errorMessage = errorMessage,
        enrollMode = enrollMode,
        targetUserId = targetUserId,
        onAuthenticated = {
            SecurityGatekeeper.markEkycVerified()
            onConfirmScan()
        },
        onDismiss = onDismiss,
    )
}
