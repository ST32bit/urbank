package com.mebanking.app.ui.common

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.mebanking.app.domain.service.SecurityGatekeeper
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.auth.DeviceAuthenticationResult
import com.mebanking.app.ui.auth.DeviceAuthenticator
import com.mebanking.app.ui.auth.DeviceBiometricHelper
import com.mebanking.app.ui.theme.ChampagneRose
import com.mebanking.app.ui.theme.CosmicActionBlue
import com.mebanking.app.ui.theme.CosmicBorderActive
import com.mebanking.app.ui.theme.CosmicBorderSubtle
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicCrimsonAlert
import com.mebanking.app.ui.theme.CosmicEmeraldBg
import com.mebanking.app.ui.theme.CosmicEmeraldText
import com.mebanking.app.ui.theme.CosmicInputBg
import com.mebanking.app.ui.theme.IceMist
import com.mebanking.app.ui.theme.NebulaSapphire
import com.mebanking.app.ui.theme.SapphireGlow
import com.mebanking.app.ui.theme.StellarCyan
import com.mebanking.app.ui.theme.TextPrimaryDark
import com.mebanking.app.ui.theme.TextSecondaryDark
import com.mebanking.app.ui.theme.rememberIsDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Multi-layer Core Banking Transaction Authentication Sheet:
 * - Amount <= 10.000.000 đ: 6-digit Smart OTP PIN (custom in-app keypad + Forgot PIN helper).
 * - Amount > 10.000.000 đ (or daily cumulative > 20.000.000 đ per QĐ 2345/QĐ-NHNN):
 *     Step 1: Biometric Face Auth (camera frame scanner + device biometric fallback)
 *     Step 2: 6-digit Smart OTP PIN verification.
 * Includes a compact corner "Xác thực nhanh (Demo)" pill for uninterrupted testing.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionAuthSheet(
    transactionTitle: String,
    amount: Long,
    requiresBiometricFirst: Boolean,
    simulatedOtpCode: String,
    isVerifying: Boolean,
    errorMessage: String? = null,
    reasonText: String? = null,
    onResendOtp: () -> Unit = {},
    onVerifyPinOrOtp: (String) -> Unit,
    onVerifyBiometricAndPin: (String) -> Unit = onVerifyPinOrOtp,
    onDemoQuickAuth: () -> Unit = {
        if (requiresBiometricFirst) {
            onVerifyBiometricAndPin(simulatedOtpCode.ifBlank { "123456" })
        } else {
            onVerifyPinOrOtp(simulatedOtpCode.ifBlank { "123456" })
        }
    },
    onDismiss: () -> Unit,
) {
    val isDark = rememberIsDarkTheme()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val transactionRequestId = remember(transactionTitle, amount) { java.util.UUID.randomUUID().toString() }
    var isSubmitting by remember(transactionRequestId) { mutableStateOf(false) }
    var submitAttempt by remember(transactionRequestId) { mutableIntStateOf(0) }
    LaunchedEffect(submitAttempt, isVerifying, errorMessage) {
        if (!isVerifying && errorMessage != null) {
            isSubmitting = false
        } else if (submitAttempt > 0 && !isVerifying) {
            delay(500L)
            if (!isVerifying) isSubmitting = false
        }
    }
    val effectiveBusy = isVerifying || isSubmitting
    var currentStep by remember(requiresBiometricFirst) {
        mutableIntStateOf(if (requiresBiometricFirst) 1 else 2)
    }
    var faceVerified by remember(requiresBiometricFirst) { mutableStateOf(false) }
    var showCameraLivenessSheet by remember { mutableStateOf(false) }

    val primaryInk = if (isDark) TextPrimaryDark else Color(0xFF0F172A)
    val secondaryInk = if (isDark) TextSecondaryDark else Color(0xFF64748B)
    val accentBlue = if (isDark) StellarCyan else CosmicActionBlue

    ModalBottomSheet(
        onDismissRequest = { if (!effectiveBusy) onDismiss() },
        sheetState = sheetState,
        containerColor = if (isDark) CosmicCardSolid else Color.White,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar: Title + Subtle corner Demo Quick-Auth pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isDark) CosmicControlBg else Color(0xFFEFF6FF))
                            .border(
                                1.dp,
                                if (isDark) SapphireGlow.copy(alpha = 0.35f) else Color(0xFFBFDBFE),
                                CircleShape,
                            ),
                    ) {
                        Icon(
                            imageVector = if (currentStep == 1) Icons.Rounded.VerifiedUser else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = accentBlue,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "Xác thực giao dịch",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryInk,
                        )
                        Text(
                            text = "$transactionTitle • ${CurrencyFormatter.formatVnd(amount)}",
                            fontSize = 11.5.sp,
                            color = secondaryInk,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                    }
                }

                Surface(
                    onClick = {
                        if (!effectiveBusy) {
                            isSubmitting = true
                            onDemoQuickAuth()
                        }
                    },
                    shape = RoundedCornerShape(50),
                    color = if (isDark) CosmicControlBg else Color(0xFFF1F5F9),
                    border = BorderStroke(
                        0.8.dp,
                        if (isDark) ChampagneRose.copy(alpha = 0.45f) else CosmicActionBlue.copy(alpha = 0.35f),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = if (isDark) ChampagneRose else CosmicActionBlue,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = "Xác thực nhanh (Demo)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) ChampagneRose else CosmicActionBlue,
                        )
                    }
                }
            }

            // Two-step indicator when QĐ 2345 biometric + Smart OTP is required
            if (requiresBiometricFirst) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StepPillBadge(
                        label = "Bước 1/2: Khuôn mặt (QĐ 2345)",
                        active = currentStep == 1,
                        completed = faceVerified,
                        isDark = isDark,
                        accentBlue = accentBlue,
                        modifier = Modifier.weight(1f),
                    )
                    StepPillBadge(
                        label = "Bước 2/2: PIN Smart OTP",
                        active = currentStep == 2,
                        completed = false,
                        isDark = isDark,
                        accentBlue = accentBlue,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            AnimatedContent(
                targetState = currentStep,
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                label = "authStepTransition",
            ) { step ->
                if (step == 1) {
                    FaceScanStepBody(
                        amount = amount,
                        reasonText = reasonText,
                        isVerifying = effectiveBusy,
                        errorMessage = errorMessage,
                        isDark = isDark,
                        primaryInk = primaryInk,
                        secondaryInk = secondaryInk,
                        accentBlue = accentBlue,
                        onOpenCameraLiveness = { showCameraLivenessSheet = true },
                        onFaceScanSucceeded = {
                            faceVerified = true
                            currentStep = 2
                        },
                        onDismiss = onDismiss,
                    )
                } else {
                    PinKeypadStepBody(
                        simulatedOtpCode = simulatedOtpCode,
                        isVerifying = effectiveBusy,
                        errorMessage = errorMessage,
                        faceVerified = faceVerified,
                        isDark = isDark,
                        primaryInk = primaryInk,
                        secondaryInk = secondaryInk,
                        accentBlue = accentBlue,
                        onResendOtp = onResendOtp,
                        onConfirmPin = { enteredCode ->
                            if (effectiveBusy) return@PinKeypadStepBody
                            isSubmitting = true
                            submitAttempt++
                            if (requiresBiometricFirst) {
                                onVerifyBiometricAndPin(enteredCode)
                            } else {
                                onVerifyPinOrOtp(enteredCode)
                            }
                        },
                        onDismiss = onDismiss,
                    )
                }
            }
        }
    }

    if (showCameraLivenessSheet) {
        FaceLivenessScannerSheet(
            title = "Xác thực khuôn mặt QĐ 2345",
            subtitle = reasonText ?: "Giao dịch ${CurrencyFormatter.formatVnd(amount)} yêu cầu quét khuôn mặt Liveness 3D trước khi nhập Smart OTP.",
            isVerifying = isVerifying,
            errorMessage = errorMessage,
            onAuthenticated = {
                SecurityGatekeeper.markEkycVerified()
                showCameraLivenessSheet = false
                faceVerified = true
                currentStep = 2
            },
            onDismiss = { showCameraLivenessSheet = false },
        )
    }
}

@Composable
private fun StepPillBadge(
    label: String,
    active: Boolean,
    completed: Boolean,
    isDark: Boolean,
    accentBlue: Color,
    modifier: Modifier = Modifier,
) {
    val bgColor = when {
        completed -> if (isDark) CosmicEmeraldBg else Color(0xFFD1FAE5)
        active -> if (isDark) CosmicInputBg else Color(0xFFEFF6FF)
        else -> if (isDark) CosmicControlBg.copy(alpha = 0.55f) else Color(0xFFF8FAFC)
    }
    val borderColor = when {
        completed -> if (isDark) CosmicEmeraldText else Color(0xFF059669)
        active -> accentBlue
        else -> if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)
    }
    val textColor = when {
        completed -> if (isDark) CosmicEmeraldText else Color(0xFF065F46)
        active -> accentBlue
        else -> if (isDark) TextSecondaryDark else Color(0xFF64748B)
    }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor.copy(alpha = if (active || completed) 0.7f else 1f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (completed) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = if (active || completed) FontWeight.Bold else FontWeight.Medium,
                color = textColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun FaceScanStepBody(
    amount: Long,
    reasonText: String?,
    isVerifying: Boolean,
    errorMessage: String?,
    isDark: Boolean,
    primaryInk: Color,
    secondaryInk: Color,
    accentBlue: Color,
    onOpenCameraLiveness: () -> Unit,
    onFaceScanSucceeded: () -> Unit,
    onDismiss: () -> Unit,
) {
    var hasStartedScan by remember { mutableStateOf(false) }
    var deviceAuthError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val scope = rememberCoroutineScope()

    val infiniteTransition = rememberInfiniteTransition(label = "faceCameraScan")
    val sweepFraction by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "sweep",
    )

    LaunchedEffect(hasStartedScan) {
        if (hasStartedScan) {
            delay(1100L)
            hasStartedScan = false
            onFaceScanSucceeded()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Xác thực khuôn mặt chính chủ",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = primaryInk,
        )
        Text(
            text = reasonText
                ?: "Giao dịch ${CurrencyFormatter.formatVnd(amount)} vượt ngưỡng 10.000.000 ₫ (hoặc tổng ngày > 20.000.000 ₫) theo QĐ 2345/QĐ-NHNN. Vui lòng hoàn thành bước 1 trước khi nhập Smart OTP.",
            fontSize = 12.sp,
            color = secondaryInk,
            textAlign = TextAlign.Center,
            lineHeight = 17.sp,
        )

        // Biometric Camera Viewfinder Frame
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(164.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(if (isDark) CosmicInputBg else Color(0xFF0F172A).copy(alpha = 0.05f)),
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                val cornerLen = 22.dp.toPx()
                val strokeW = 3.dp.toPx()
                val frameColor = if (hasStartedScan) accentBlue else accentBlue.copy(alpha = 0.72f)
                // Four camera L-brackets
                drawLine(frameColor, Offset(0f, 0f), Offset(cornerLen, 0f), strokeW, StrokeCap.Round)
                drawLine(frameColor, Offset(0f, 0f), Offset(0f, cornerLen), strokeW, StrokeCap.Round)
                drawLine(frameColor, Offset(size.width, 0f), Offset(size.width - cornerLen, 0f), strokeW, StrokeCap.Round)
                drawLine(frameColor, Offset(size.width, 0f), Offset(size.width, cornerLen), strokeW, StrokeCap.Round)
                drawLine(frameColor, Offset(0f, size.height), Offset(cornerLen, size.height), strokeW, StrokeCap.Round)
                drawLine(frameColor, Offset(0f, size.height), Offset(0f, size.height - cornerLen), strokeW, StrokeCap.Round)
                drawLine(frameColor, Offset(size.width, size.height), Offset(size.width - cornerLen, size.height), strokeW, StrokeCap.Round)
                drawLine(frameColor, Offset(size.width, size.height), Offset(size.width, size.height - cornerLen), strokeW, StrokeCap.Round)

                if (hasStartedScan || isVerifying) {
                    val scanY = size.height * sweepFraction
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, accentBlue, Color.White, accentBlue, Color.Transparent),
                        ),
                        start = Offset(4.dp.toPx(), scanY),
                        end = Offset(size.width - 4.dp.toPx(), scanY),
                        strokeWidth = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.5.dp,
                        color = accentBlue.copy(alpha = if (hasStartedScan) 0.9f else 0.35f),
                        shape = CircleShape,
                    ),
            ) {
                if (hasStartedScan) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(94.dp),
                        strokeWidth = 2.5.dp,
                        color = accentBlue,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Face,
                    contentDescription = "Khung nhận diện khuôn mặt",
                    tint = accentBlue,
                    modifier = Modifier.size(54.dp),
                )
            }
        }

        Text(
            text = if (hasStartedScan) "Đang đối chiếu sinh trắc học 128-d CSDL dân cư..." else "Đưa khuôn mặt vào chính giữa khung camera",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (hasStartedScan) accentBlue else secondaryInk,
            textAlign = TextAlign.Center,
        )

        val displayError = deviceAuthError ?: errorMessage
        if (displayError != null) {
            Text(
                text = displayError,
                fontSize = 12.sp,
                color = CosmicCrimsonAlert,
                textAlign = TextAlign.Center,
            )
        }

        if (activity != null && !hasStartedScan && !isVerifying) {
            OutlinedButton(
                onClick = {
                    deviceAuthError = null
                    scope.launch {
                        when (val res = DeviceAuthenticator(activity).authenticate()) {
                            DeviceAuthenticationResult.Authenticated -> onFaceScanSucceeded()
                            DeviceAuthenticationResult.Cancelled -> deviceAuthError = "Đã hủy xác thực thiết bị."
                            DeviceAuthenticationResult.TemporarilyLocked -> deviceAuthError = "Sinh trắc học tạm khóa."
                            is DeviceAuthenticationResult.Unavailable -> deviceAuthError = res.reason
                            is DeviceAuthenticationResult.Failed -> deviceAuthError = res.reason
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, accentBlue.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Fingerprint, null, tint = accentBlue, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Dùng Vân tay / Khóa thiết bị", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = primaryInk)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !hasStartedScan && !isVerifying,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)),
                modifier = Modifier.weight(1f).height(46.dp),
            ) {
                Text("Hủy", color = secondaryInk, fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = onOpenCameraLiveness,
                enabled = !hasStartedScan && !isVerifying,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) NebulaSapphire else CosmicActionBlue,
                    contentColor = Color.White,
                ),
                modifier = Modifier.weight(1.4f).height(46.dp),
            ) {
                Text(
                    text = if (hasStartedScan) "Đang quét..." else "Mở Camera Liveness 3D",
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun PinKeypadStepBody(
    simulatedOtpCode: String,
    isVerifying: Boolean,
    errorMessage: String?,
    faceVerified: Boolean,
    isDark: Boolean,
    primaryInk: Color,
    secondaryInk: Color,
    accentBlue: Color,
    onResendOtp: () -> Unit,
    onConfirmPin: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var inputCode by remember { mutableStateOf("") }
    var maskDigits by remember { mutableStateOf(true) }
    var showForgotPinHelp by remember { mutableStateOf(false) }
    var secondsRemaining by remember(simulatedOtpCode) { mutableIntStateOf(60) }

    LaunchedEffect(simulatedOtpCode) {
        secondsRemaining = 60
        while (secondsRemaining > 0) {
            delay(1000L)
            secondsRemaining -= 1
        }
    }

    val keyBg = if (isDark) CosmicControlBg else Color(0xFFF1F5F9)
    val keyBorder = if (isDark) SapphireGlow.copy(alpha = 0.25f) else Color(0xFFE2E8F0)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (faceVerified) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isDark) CosmicEmeraldBg else Color(0xFFECFDF5),
                border = BorderStroke(0.8.dp, if (isDark) CosmicEmeraldText.copy(alpha = 0.5f) else Color(0xFF10B981)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (isDark) CosmicEmeraldText else Color(0xFF059669),
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Đã đối chiếu khuôn mặt QĐ 2345. Vui lòng nhập Smart OTP 6 số.",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) CosmicEmeraldText else Color(0xFF065F46),
                    )
                }
            }
        }

        // Smart OTP quick banner
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isDark) CosmicInputBg else Color(0xFFEFF6FF),
            border = BorderStroke(1.dp, if (isDark) CosmicBorderActive else Color(0xFFBFDBFE)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { inputCode = simulatedOtpCode.take(6) },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "MÃ SMART OTP (PIN MẶC ĐỊNH: 123456)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentBlue,
                    )
                    Text(
                        text = simulatedOtpCode.chunked(3).joinToString(" "),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 2.sp,
                        color = primaryInk,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    val step2Context = LocalContext.current
                    val step2Activity = step2Context as? FragmentActivity
                    val step2Scope = rememberCoroutineScope()
                    if (step2Activity != null) {
                        IconButton(
                            onClick = {
                                step2Scope.launch {
                                    when (
                                        DeviceBiometricHelper(step2Activity).authenticate(
                                            title = "Điền nhanh Smart OTP",
                                            subtitle = "Xác thực vân tay / Face ID để tự động điền mã Smart OTP",
                                        )
                                    ) {
                                        DeviceAuthenticationResult.Authenticated,
                                        is DeviceAuthenticationResult.Unavailable -> {
                                            inputCode = simulatedOtpCode.ifBlank { "123456" }.take(6)
                                        }
                                        else -> Unit
                                    }
                                }
                            },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fingerprint,
                                contentDescription = "Điền nhanh bằng vân tay",
                                tint = accentBlue,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                    IconButton(
                        onClick = { maskDigits = !maskDigits },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = if (maskDigits) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = "Ẩn/Hiện mã",
                            tint = secondaryInk,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    OutlinedButton(
                        onClick = { inputCode = simulatedOtpCode.take(6) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        border = BorderStroke(1.dp, accentBlue.copy(alpha = 0.55f)),
                    ) {
                        Text("Điền nhanh", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = accentBlue)
                    }
                }
            }
        }

        // 6-digit visual PIN boxes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            repeat(6) { index ->
                val char = inputCode.getOrNull(index)
                val isCurrent = index == inputCode.length && inputCode.length < 6
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDark) CosmicInputBg else Color(0xFFF8FAFC),
                    border = BorderStroke(
                        width = if (isCurrent || char != null) 1.5.dp else 1.dp,
                        color = when {
                            errorMessage != null -> CosmicCrimsonAlert
                            isCurrent -> accentBlue
                            char != null -> if (isDark) SapphireGlow else CosmicActionBlue
                            else -> keyBorder
                        },
                    ),
                    modifier = Modifier.weight(1f).height(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = when {
                                char == null -> if (isCurrent) "_" else ""
                                maskDigits -> "•"
                                else -> char.toString()
                            },
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = primaryInk,
                        )
                    }
                }
            }
        }

        // Countdown & Forgot PIN row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Hiệu lực OTP: ${secondsRemaining}s",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (secondsRemaining <= 10) CosmicCrimsonAlert else secondaryInk,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { showForgotPinHelp = !showForgotPinHelp }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            ) {
                Icon(Icons.Rounded.HelpOutline, null, tint = accentBlue, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(4.dp))
                Text("Quên mã PIN?", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = accentBlue)
            }
        }
        LinearProgressIndicator(
            progress = { secondsRemaining / 60f },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.5.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = if (secondsRemaining <= 10) CosmicCrimsonAlert else accentBlue,
            trackColor = if (isDark) CosmicControlBg else Color(0xFFE2E8F0),
        )

        if (showForgotPinHelp) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isDark) CosmicControlBg else Color(0xFFF8FAFC),
                border = BorderStroke(0.8.dp, if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Mã PIN mặc định: 123456. Có thể đổi tại Hồ sơ & Bảo mật.",
                        fontSize = 11.sp,
                        color = secondaryInk,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { inputCode = "123456" }) {
                        Text("Dùng 123456", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accentBlue)
                    }
                }
            }
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = CosmicCrimsonAlert,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            )
        }

        if (secondsRemaining == 0) {
            TextButton(onClick = onResendOtp) {
                Text("Mã đã hết hạn • Bấm lấy mã mới", color = accentBlue, fontWeight = FontWeight.SemiBold)
            }
        }

        // Custom In-App Secure 3x4 Numeric Keypad
        val keypadRows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("CLEAR", "0", "BACK"),
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            keypadRows.forEach { rowKeys ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    rowKeys.forEach { key ->
                        Surface(
                            onClick = {
                                if (isVerifying) return@Surface
                                when (key) {
                                    "CLEAR" -> inputCode = ""
                                    "BACK" -> if (inputCode.isNotEmpty()) inputCode = inputCode.dropLast(1)
                                    else -> if (inputCode.length < 6) inputCode += key
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = keyBg,
                            border = BorderStroke(0.8.dp, keyBorder),
                            modifier = Modifier.weight(1f).height(42.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                when (key) {
                                    "CLEAR" -> Text("Xóa hết", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = secondaryInk)
                                    "BACK" -> Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                        contentDescription = "Xóa số",
                                        tint = primaryInk,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    else -> Text(
                                        text = key,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = primaryInk,
                                        style = TextStyle(fontFeatureSettings = "tnum"),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isVerifying,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, keyBorder),
                modifier = Modifier.weight(1f).height(46.dp),
            ) {
                Text("Hủy", color = secondaryInk, fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = { onConfirmPin(inputCode) },
                enabled = inputCode.length == 6 && !isVerifying && secondsRemaining > 0,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) NebulaSapphire else CosmicActionBlue,
                    contentColor = Color.White,
                    disabledContainerColor = if (isDark) CosmicControlBg else Color(0xFFCBD5E1),
                    disabledContentColor = if (isDark) IceMist.copy(alpha = 0.45f) else Color.White,
                ),
                modifier = Modifier.weight(1.4f).height(46.dp),
            ) {
                if (isVerifying) {
                    CircularProgressIndicator(strokeWidth = 2.dp, color = Color.White, modifier = Modifier.size(18.dp))
                } else {
                    Text("Xác thực giao dịch", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
