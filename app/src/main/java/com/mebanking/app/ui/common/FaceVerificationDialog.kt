package com.mebanking.app.ui.common

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.mebanking.app.ui.auth.DeviceAuthenticationResult
import com.mebanking.app.ui.auth.DeviceAuthenticator
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FaceVerificationDialog(
    amountText: String,
    isVerifying: Boolean,
    errorMessage: String? = null,
    onConfirmScan: () -> Unit,
    onDismiss: () -> Unit,
) {
    var hasStartedScan by remember { mutableStateOf(false) }
    var deviceAuthError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val scope = rememberCoroutineScope()

    val infiniteTransition = rememberInfiniteTransition(label = "faceScan")
    val scanAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "scanAlpha",
    )

    LaunchedEffect(hasStartedScan) {
        if (hasStartedScan) {
            delay(1200L) // Simulate biometric sensor reading and embedding extraction
            onConfirmScan()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Xác thực sinh trắc học (eKYC Face)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Giao dịch giá trị cao ($amountText) vượt hạn mức 10.000.000 VND. Yêu cầu xác thực khuôn mặt chính chủ để tiếp tục.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                // Biometric Face Frame
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .border(
                            width = 3.dp,
                            color = if (hasStartedScan || isVerifying) MaterialTheme.colorScheme.primary.copy(alpha = scanAlpha) else MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isVerifying || hasStartedScan) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(90.dp),
                            strokeWidth = 3.dp,
                        )
                    }
                    Text(
                        text = "👤",
                        style = MaterialTheme.typography.displaySmall,
                        modifier = Modifier.alpha(if (isVerifying || hasStartedScan) scanAlpha else 0.8f),
                    )
                }

                if (isVerifying || hasStartedScan) {
                    Text(
                        text = "Đang quét khuôn mặt và so khớp vector 128-d...",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                val displayError = deviceAuthError ?: errorMessage
                if (displayError != null) {
                    Text(
                        text = displayError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                    )
                }

                if (activity != null && !isVerifying && !hasStartedScan) {
                    OutlinedButton(
                        onClick = {
                            deviceAuthError = null
                            scope.launch {
                                when (val res = DeviceAuthenticator(activity).authenticate()) {
                                    DeviceAuthenticationResult.Authenticated -> onConfirmScan()
                                    DeviceAuthenticationResult.Cancelled -> deviceAuthError = "Đã hủy xác thực thiết bị."
                                    DeviceAuthenticationResult.TemporarilyLocked -> deviceAuthError = "Xác thực sinh trắc học tạm bị khóa. Vui lòng thử lại sau."
                                    is DeviceAuthenticationResult.Unavailable -> deviceAuthError = res.reason
                                    is DeviceAuthenticationResult.Failed -> deviceAuthError = res.reason
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("🔐 Dùng Vân tay / Khóa thiết bị")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { hasStartedScan = true },
                enabled = !isVerifying && !hasStartedScan,
            ) {
                Text(if (isVerifying || hasStartedScan) "Đang xác thực..." else "Bắt đầu quét khuôn mặt")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isVerifying && !hasStartedScan,
            ) {
                Text("Hủy")
            }
        },
    )
}
