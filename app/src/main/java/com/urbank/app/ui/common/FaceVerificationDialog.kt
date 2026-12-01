package com.urbank.app.ui.common

import androidx.compose.runtime.Composable
import com.urbank.app.domain.service.SecurityGatekeeper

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
        title = "Quét gương mặt xác thực",
        subtitle = reasonText
            ?: "Giao dịch giá trị cao ($amountText) vượt ngưỡng 10.000.000 ₫ theo quy định của nhà nước. Vui lòng mở camera quét gương mặt.",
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
