package com.urbank.app.ui.common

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import com.urbank.app.UrBankApplication
import com.urbank.app.domain.model.SecuritySettings
import com.urbank.app.domain.service.SecurityGatekeeper
import com.urbank.app.domain.util.CurrencyFormatter
import com.urbank.app.ui.auth.DeviceAuthenticationResult
import com.urbank.app.ui.auth.DeviceBiometricHelper
import com.urbank.app.ui.theme.CosmicActionBlue
import com.urbank.app.ui.theme.CosmicBorderActive
import com.urbank.app.ui.theme.CosmicBorderSubtle
import com.urbank.app.ui.theme.CosmicCardSolid
import com.urbank.app.ui.theme.CosmicControlBg
import com.urbank.app.ui.theme.CosmicCrimsonAlert
import com.urbank.app.ui.theme.CosmicEmeraldBg
import com.urbank.app.ui.theme.CosmicEmeraldText
import com.urbank.app.ui.theme.CosmicInputBg
import com.urbank.app.ui.theme.IceMist
import com.urbank.app.ui.theme.NebulaSapphire
import com.urbank.app.ui.theme.SapphireGlow
import com.urbank.app.ui.theme.StellarCyan
import com.urbank.app.ui.theme.TextPrimaryDark
import com.urbank.app.ui.theme.TextSecondaryDark
import com.urbank.app.ui.theme.rememberIsDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

/**
 * Unified 2-step Transaction Authentication Sheet:
 * - Amount > 10.000.000 đ: Step 1 = Camera Face Scan -> Step 2 = Smart OTP.
 * - Amount <= 10.000.000 đ: Step 1 = Fingerprint (if enabled & enrolled) OR App PIN -> Step 2 = Smart OTP.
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
    isBiometricEnabledOverride: Boolean? = null,
    onVerifyPinStep: (suspend (String) -> Boolean)? = null,
    onDismiss: () -> Unit,
) {
    val isDark = rememberIsDarkTheme()
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val scope = rememberCoroutineScope()
    val appContainer = (context.applicationContext as? UrBankApplication)?.container
    val currentUserId = appContainer?.sessionManager?.currentSession?.userId

    val secSettings by remember(appContainer, currentUserId) {
        if (appContainer != null && currentUserId != null) {
            appContainer.securityRepository.observeSettings(currentUserId)
        } else {
            flowOf(SecuritySettings(userId = 0L))
        }
    }.collectAsState(initial = SecuritySettings(userId = currentUserId ?: 0L))

    val biometricHelper = remember(activity) { activity?.let { DeviceBiometricHelper(it) } }
    val accountBioEnabled = isBiometricEnabledOverride
        ?: (secSettings.biometricLoginEnabled || secSettings.biometricTransactionEnabled)
    val canUseDeviceFingerprint = accountBioEnabled && (biometricHelper?.canAuthenticate() == true)

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val transactionRequestId = remember(transactionTitle, amount, requiresBiometricFirst) {
        java.util.UUID.randomUUID().toString()
    }
    var isSubmitting by remember(transactionRequestId) { mutableStateOf(false) }
    LaunchedEffect(isVerifying, errorMessage) {
        if (!isVerifying && errorMessage != null) {
            isSubmitting = false
        }
    }
    val effectiveBusy = isVerifying || isSubmitting

    // Always start at Step 1:
    // >10M -> Camera Face Scan
    // <=10M -> Fingerprint (if active & enrolled) else App PIN
    var currentStep by remember(transactionRequestId) { mutableIntStateOf(1) }
    var step1Completed by remember(transactionRequestId) { mutableStateOf(false) }
    var forcePinFallback by remember(transactionRequestId) { mutableStateOf(false) }
    var showCameraFaceSheet by remember { mutableStateOf(false) }
    var localStep1Error by remember(transactionRequestId) { mutableStateOf<String?>(null) }

    val primaryInk = if (isDark) TextPrimaryDark else Color(0xFF0F172A)
    val secondaryInk = if (isDark) TextSecondaryDark else Color(0xFF64748B)
    val accentBlue = if (isDark) StellarCyan else CosmicActionBlue

    val step1Label = when {
        requiresBiometricFirst -> "Bước 1/2: Quét gương mặt"
        canUseDeviceFingerprint && !forcePinFallback -> "Bước 1/2: Vân tay"
        else -> "Bước 1/2: Nhập mã PIN"
    }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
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
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StepPillBadge(
                    label = step1Label,
                    active = currentStep == 1,
                    completed = step1Completed,
                    isDark = isDark,
                    accentBlue = accentBlue,
                    modifier = Modifier.weight(1f),
                )
                StepPillBadge(
                    label = "Bước 2/2: Smart OTP",
                    active = currentStep == 2,
                    completed = false,
                    isDark = isDark,
                    accentBlue = accentBlue,
                    modifier = Modifier.weight(1f),
                )
            }

            AnimatedContent(
                targetState = currentStep,
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                label = "authStepTransition",
            ) { step ->
                if (step == 1) {
                    when {
                        requiresBiometricFirst -> {
                            FaceScanStepBody(
                                amount = amount,
                                reasonText = reasonText,
                                isVerifying = effectiveBusy,
                                errorMessage = localStep1Error ?: errorMessage,
                                isDark = isDark,
                                primaryInk = primaryInk,
                                secondaryInk = secondaryInk,
                                accentBlue = accentBlue,
                                onOpenCameraFace = { showCameraFaceSheet = true },
                                onDismiss = onDismiss,
                            )
                        }

                        canUseDeviceFingerprint && !forcePinFallback -> {
                            FingerprintStepBody(
                                isVerifying = effectiveBusy,
                                errorMessage = localStep1Error ?: errorMessage,
                                isDark = isDark,
                                primaryInk = primaryInk,
                                secondaryInk = secondaryInk,
                                accentBlue = accentBlue,
                                onAuthenticateFingerprint = {
                                    val helper = biometricHelper
                                    if (helper == null || !helper.canAuthenticate()) {
                                        forcePinFallback = true
                                        localStep1Error = "Thiết bị chưa cài đặt vân tay. Vui lòng nhập mã PIN."
                                    } else {
                                        localStep1Error = null
                                        scope.launch {
                                            when (
                                                val authRes = helper.authenticate(
                                                    title = "Xác thực vân tay giao dịch",
                                                    subtitle = "Chạm vân tay trước khi nhập Smart OTP",
                                                )
                                            ) {
                                                DeviceAuthenticationResult.Authenticated -> {
                                                    step1Completed = true
                                                    currentStep = 2
                                                }
                                                is DeviceAuthenticationResult.Unavailable -> {
                                                    forcePinFallback = true
                                                    localStep1Error = "Thiết bị chưa cài vân tay. Vui lòng nhập mã PIN."
                                                }
                                                is DeviceAuthenticationResult.Failed -> {
                                                    localStep1Error = authRes.reason.ifBlank { "Xác thực vân tay chưa thành công" }
                                                }
                                                is DeviceAuthenticationResult.TemporarilyLocked -> {
                                                    forcePinFallback = true
                                                    localStep1Error = "Vân tay tạm bị khóa. Vui lòng nhập mã PIN."
                                                }
                                                DeviceAuthenticationResult.Cancelled -> Unit
                                            }
                                        }
                                    }
                                },
                                onDismiss = onDismiss,
                            )
                        }

                        else -> {
                            PinKeypadStepBody(
                                headerTitle = "Nhập mã PIN bảo mật (6 số)",
                                infoBannerTitle = null,
                                infoBannerValue = null,
                                confirmButtonText = "Xác nhận mã PIN",
                                stepCompletedNotice = null,
                                simulatedOtpCode = "",
                                showCountdown = false,
                                isVerifying = effectiveBusy,
                                errorMessage = localStep1Error ?: errorMessage,
                                isDark = isDark,
                                primaryInk = primaryInk,
                                secondaryInk = secondaryInk,
                                accentBlue = accentBlue,
                                onResendOtp = {},
                                onConfirmCode = { enteredPin ->
                                    scope.launch {
                                        localStep1Error = null
                                        val ok = when {
                                            onVerifyPinStep != null -> onVerifyPinStep.invoke(enteredPin)
                                            appContainer != null && currentUserId != null ->
                                                appContainer.securityRepository.verifySmartOtpPin(currentUserId, enteredPin)
                                            else -> enteredPin == "123456" || enteredPin == "000000"
                                        }
                                        if (ok) {
                                            step1Completed = true
                                            currentStep = 2
                                        } else {
                                            localStep1Error = "Mã PIN xác thực không chính xác"
                                        }
                                    }
                                },
                                onDismiss = onDismiss,
                            )
                        }
                    }
                } else {
                    val step2Notice = when {
                        requiresBiometricFirst -> "Đã quét gương mặt thành công. Vui lòng nhập Smart OTP 6 số."
                        canUseDeviceFingerprint && !forcePinFallback -> "Đã xác thực vân tay. Vui lòng nhập Smart OTP 6 số."
                        else -> "Đã xác thực mã PIN. Vui lòng nhập Smart OTP 6 số."
                    }
                    PinKeypadStepBody(
                        headerTitle = "Nhập mã Smart OTP (6 số)",
                        infoBannerTitle = "MÃ SMART OTP XÁC THỰC",
                        infoBannerValue = simulatedOtpCode,
                        confirmButtonText = "Xác thực giao dịch",
                        stepCompletedNotice = step2Notice,
                        simulatedOtpCode = simulatedOtpCode,
                        showCountdown = true,
                        isVerifying = effectiveBusy,
                        errorMessage = errorMessage,
                        isDark = isDark,
                        primaryInk = primaryInk,
                        secondaryInk = secondaryInk,
                        accentBlue = accentBlue,
                        onResendOtp = onResendOtp,
                        onConfirmCode = { enteredCode ->
                            if (effectiveBusy) return@PinKeypadStepBody
                            isSubmitting = true
                            SecurityGatekeeper.recordCompletedTransaction(amount)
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

    if (showCameraFaceSheet) {
        FaceLivenessScannerSheet(
            title = "Quét gương mặt xác thực",
            subtitle = reasonText ?: "Giao dịch ${CurrencyFormatter.formatVnd(amount)} vượt 10.000.000 đ theo quy định của nhà nước. Vui lòng mở camera quét gương mặt.",
            isVerifying = isVerifying,
            errorMessage = errorMessage,
            onAuthenticated = {
                SecurityGatekeeper.markEkycVerified()
                showCameraFaceSheet = false
                step1Completed = true
                currentStep = 2
            },
            onDismiss = { showCameraFaceSheet = false },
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
private fun FingerprintStepBody(
    isVerifying: Boolean,
    errorMessage: String?,
    isDark: Boolean,
    primaryInk: Color,
    secondaryInk: Color,
    accentBlue: Color,
    onAuthenticateFingerprint: () -> Unit,
    onDismiss: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Xác thực vân tay",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = primaryInk,
        )
        Text(
            text = "Vui lòng xác thực vân tay trên thiết bị trước khi chuyển sang bước nhập mã Smart OTP.",
            fontSize = 12.sp,
            color = secondaryInk,
            textAlign = TextAlign.Center,
        )

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(if (isDark) CosmicInputBg else Color(0xFFEFF6FF))
                .border(1.5.dp, accentBlue.copy(alpha = 0.55f), CircleShape),
        ) {
            Icon(
                imageVector = Icons.Rounded.Fingerprint,
                contentDescription = "Xác thực vân tay",
                tint = accentBlue,
                modifier = Modifier.size(56.dp),
            )
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                fontSize = 12.sp,
                color = CosmicCrimsonAlert,
                textAlign = TextAlign.Center,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isVerifying,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)),
                modifier = Modifier.weight(1f).height(46.dp),
            ) {
                Text("Hủy", color = secondaryInk, fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = onAuthenticateFingerprint,
                enabled = !isVerifying,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) NebulaSapphire else CosmicActionBlue,
                    contentColor = Color.White,
                ),
                modifier = Modifier.weight(1.4f).height(46.dp),
            ) {
                Text("Bấm xác thực vân tay", fontWeight = FontWeight.Bold)
            }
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
    onOpenCameraFace: () -> Unit,
    onDismiss: () -> Unit,
) {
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

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Quét gương mặt xác thực",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = primaryInk,
        )
        Text(
            text = reasonText
                ?: "Giao dịch ${CurrencyFormatter.formatVnd(amount)} vượt 10.000.000 ₫ theo quy định của nhà nước. Vui lòng mở camera quét gương mặt trước khi nhập Smart OTP.",
            fontSize = 12.sp,
            color = secondaryInk,
            textAlign = TextAlign.Center,
            lineHeight = 17.sp,
        )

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
                val frameColor = accentBlue.copy(alpha = 0.72f)
                drawLine(frameColor, Offset(0f, 0f), Offset(cornerLen, 0f), strokeW, StrokeCap.Round)
                drawLine(frameColor, Offset(0f, 0f), Offset(0f, cornerLen), strokeW, StrokeCap.Round)
                drawLine(frameColor, Offset(size.width, 0f), Offset(size.width - cornerLen, 0f), strokeW, StrokeCap.Round)
                drawLine(frameColor, Offset(size.width, 0f), Offset(size.width, cornerLen), strokeW, StrokeCap.Round)
                drawLine(frameColor, Offset(0f, size.height), Offset(cornerLen, size.height), strokeW, StrokeCap.Round)
                drawLine(frameColor, Offset(0f, size.height), Offset(0f, size.height - cornerLen), strokeW, StrokeCap.Round)
                drawLine(frameColor, Offset(size.width, size.height), Offset(size.width - cornerLen, size.height), strokeW, StrokeCap.Round)
                drawLine(frameColor, Offset(size.width, size.height), Offset(size.width, size.height - cornerLen), strokeW, StrokeCap.Round)

                val lineY = size.height * sweepFraction
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, accentBlue, Color.Transparent),
                    ),
                    start = Offset(8f, lineY),
                    end = Offset(size.width - 8f, lineY),
                    strokeWidth = 2.5.dp.toPx(),
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.5.dp,
                        color = accentBlue.copy(alpha = 0.35f),
                        shape = CircleShape,
                    ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Face,
                    contentDescription = "Khung nhận diện gương mặt",
                    tint = accentBlue,
                    modifier = Modifier.size(54.dp),
                )
            }
        }

        Text(
            text = "Đưa gương mặt vào chính giữa khung camera",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = secondaryInk,
            textAlign = TextAlign.Center,
        )

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                fontSize = 12.sp,
                color = CosmicCrimsonAlert,
                textAlign = TextAlign.Center,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isVerifying,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)),
                modifier = Modifier.weight(1f).height(46.dp),
            ) {
                Text("Hủy", color = secondaryInk, fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = onOpenCameraFace,
                enabled = !isVerifying,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) NebulaSapphire else CosmicActionBlue,
                    contentColor = Color.White,
                ),
                modifier = Modifier.weight(1.4f).height(46.dp),
            ) {
                Text(text = "Mở camera", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PinKeypadStepBody(
    headerTitle: String,
    infoBannerTitle: String?,
    infoBannerValue: String?,
    confirmButtonText: String,
    stepCompletedNotice: String?,
    simulatedOtpCode: String,
    showCountdown: Boolean,
    isVerifying: Boolean,
    errorMessage: String?,
    isDark: Boolean,
    primaryInk: Color,
    secondaryInk: Color,
    accentBlue: Color,
    onResendOtp: () -> Unit,
    onConfirmCode: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var inputCode by remember(headerTitle) { mutableStateOf("") }
    var secondsRemaining by remember(simulatedOtpCode, showCountdown) { mutableIntStateOf(60) }

    if (showCountdown) {
        LaunchedEffect(simulatedOtpCode) {
            secondsRemaining = 60
            while (secondsRemaining > 0) {
                delay(1000L)
                secondsRemaining -= 1
            }
        }
    }

    val keyBg = if (isDark) CosmicControlBg else Color(0xFFF1F5F9)
    val keyBorder = if (isDark) SapphireGlow.copy(alpha = 0.25f) else Color(0xFFE2E8F0)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (stepCompletedNotice != null) {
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
                        text = stepCompletedNotice,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) CosmicEmeraldText else Color(0xFF065F46),
                    )
                }
            }
        }

        Text(
            text = headerTitle,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = primaryInk,
        )

        if (!infoBannerTitle.isNullOrBlank() && !infoBannerValue.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isDark) CosmicInputBg else Color(0xFFEFF6FF),
                border = BorderStroke(1.dp, if (isDark) CosmicBorderActive else Color(0xFFBFDBFE)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = infoBannerTitle,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentBlue,
                    )
                    Text(
                        text = infoBannerValue.chunked(3).joinToString(" "),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 2.sp,
                        color = primaryInk,
                    )
                }
            }
        }

        // Always masked 6-digit boxes (no reveal toggle)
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
                                else -> "•"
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

        if (showCountdown) {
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

        if (showCountdown && secondsRemaining == 0) {
            TextButton(onClick = onResendOtp) {
                Text("Mã đã hết hạn • Bấm lấy mã mới", color = accentBlue, fontWeight = FontWeight.SemiBold)
            }
        }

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
                onClick = { onConfirmCode(inputCode) },
                enabled = inputCode.length == 6 && !isVerifying && (!showCountdown || secondsRemaining > 0),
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
                    Text(confirmButtonText, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
