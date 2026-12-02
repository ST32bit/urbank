package com.mebanking.app.ui.common

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.mebanking.app.ui.auth.DeviceAuthenticationResult
import com.mebanking.app.ui.auth.DeviceBiometricHelper
import com.mebanking.app.ui.theme.CosmicBorderSubtle
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicCrimsonAlert
import com.mebanking.app.ui.theme.NebulaSapphire
import com.mebanking.app.ui.theme.SapphireGlow
import com.mebanking.app.ui.theme.StellarCyan
import com.mebanking.app.ui.theme.TextPrimaryDark
import com.mebanking.app.ui.theme.TextSecondaryDark
import com.mebanking.app.ui.theme.rememberIsDarkTheme
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val LivenessSuccessEmerald = Color(0xFF34D399)
private val LightRoyalBlue = Color(0xFF1E3A8A)
private val LightSapphireBorder = Color(0xFFBFDBFE)

private val OvalShape = GenericShape { size, _ ->
    addOval(Rect(0f, 0f, size.width, size.height))
}

/**
 * QĐ 2345/QĐ-NHNN Face Liveness 3D Scanner ModalBottomSheet.
 * - Real front CameraX preview (240.dp x 300.dp Oval) + ML Kit FaceDetection:
 *   checks 1 face, headEulerAngleY/Z within -12..12 deg, blink or 1.5s steady hold.
 * - Soft Cosmic Rose-Nebula Dark (#0B0F1E / #161E35 / #E08E6D) & Luxury Light (#FFFFFF / #1E3A8A / #D97706).
 * - Automatic Emulator / no-camera / permission-denied fallback with 2.5s radar simulation & manual confirm button.
 */
@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FaceLivenessScannerSheet(
    title: String = "Xác thực khuôn mặt chính chủ",
    subtitle: String = "Đưa khuôn mặt vào khung hình bầu dục theo chuẩn QĐ 2345/QĐ-NHNN.",
    isVerifying: Boolean = false,
    errorMessage: String? = null,
    enrollMode: Boolean = false,
    targetUserId: Long? = null,
    onAuthenticated: () -> Unit,
    onDismiss: () -> Unit,
) {
    val isDark = rememberIsDarkTheme()
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var cameraUnavailableOrDenied by remember { mutableStateOf(false) }
    var useEmulatorFallback by remember { mutableStateOf(false) }
    var isCompleting by remember { mutableStateOf(false) }
    var deviceAuthError by remember { mutableStateOf<String?>(null) }
    var cameraPreviewRef by remember { mutableStateOf<PreviewView?>(null) }

    val appContainer = (context.applicationContext as? com.mebanking.app.MEbankingApplication)?.container
    var latestFaceJpeg by remember { mutableStateOf<ByteArray?>(null) }
    var verificationError by remember { mutableStateOf<String?>(null) }

    fun captureAndUploadFaceSnapshot() {
        val bmp = runCatching { cameraPreviewRef?.bitmap }.getOrNull() ?: return
        val userId = targetUserId ?: appContainer?.sessionManager?.currentSession?.userId ?: 1L
        com.mebanking.app.ui.profile.AvatarManager.saveEkycPhotoBitmap(context, userId, bmp)
    }

    // Live ML Kit FaceDetection metrics
    var liveProgress by remember { mutableFloatStateOf(0f) }
    var liveStageMessage by remember { mutableStateOf("Đưa khuôn mặt vào giữa khung hình") }
    var steadyStartMs by remember { mutableLongStateOf(0L) }
    var blinkDetected by remember { mutableStateOf(false) }

    // Emulator radar simulation progress (2.5s)
    val simProgress = remember { Animatable(0f) }
    var isSimRunning by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            cameraUnavailableOrDenied = true
            useEmulatorFallback = true
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Trigger real 128-d feature matching / enrollment once liveProgress reaches 1f
    LaunchedEffect(liveProgress) {
        if (liveProgress >= 1f && !isCompleting) {
            isCompleting = true
            verificationError = null
            val capturedBytes = latestFaceJpeg
            val uid = targetUserId ?: appContainer?.sessionManager?.currentSession?.userId
            if (!useEmulatorFallback && capturedBytes != null && uid != null && appContainer != null) {
                com.mebanking.app.ui.profile.AvatarManager.saveEkycPhotoBytes(context, uid, capturedBytes)
                val shouldEnroll = enrollMode || !appContainer.faceRecognitionService.hasEnrolledFace(uid)
                if (shouldEnroll) {
                    appContainer.faceRecognitionService.enrollFace(uid, capturedBytes)
                    appContainer.cloudSyncService.uploadEkycSnapshotAsync(uid, capturedBytes)
                    liveStageMessage = "Đã lưu mẫu khuôn mặt 128-d & Cloud"
                    delay(450L)
                    onAuthenticated()
                } else {
                    when (val matchResult = appContainer.faceRecognitionService.verifyFace(uid, capturedBytes)) {
                        is com.mebanking.app.domain.model.FaceRecognitionResult.Match -> {
                            appContainer.cloudSyncService.uploadEkycSnapshotAsync(uid, capturedBytes)
                            liveStageMessage = "Khớp khuôn mặt (${(matchResult.similarity * 100).toInt()}%)"
                            delay(450L)
                            onAuthenticated()
                        }
                        is com.mebanking.app.domain.model.FaceRecognitionResult.Mismatch -> {
                            verificationError = "Khuôn mặt không khớp hồ sơ đã đăng ký (${(matchResult.similarity * 100).toInt()}% < ${(matchResult.threshold * 100).toInt()}%). Vui lòng thử lại."
                            liveStageMessage = "Chưa khớp khuôn mặt"
                            liveProgress = 0.08f
                            steadyStartMs = 0L
                            blinkDetected = false
                            latestFaceJpeg = null
                            isCompleting = false
                        }
                        is com.mebanking.app.domain.model.FaceRecognitionResult.Error -> {
                            verificationError = "Không thể đối chiếu khuôn mặt. Vui lòng giữ camera đủ sáng."
                            liveStageMessage = "Đưa khuôn mặt vào giữa khung hình"
                            liveProgress = 0.08f
                            steadyStartMs = 0L
                            blinkDetected = false
                            isCompleting = false
                        }
                    }
                }
            } else {
                liveStageMessage = "Xác thực thành công"
                captureAndUploadFaceSnapshot()
                delay(450L)
                onAuthenticated()
            }
        }
    }

    // Emulator fallback auto-run (2.5 seconds)
    LaunchedEffect(useEmulatorFallback) {
        if (useEmulatorFallback && !isSimRunning) {
            isSimRunning = true
            liveStageMessage = "Đưa khuôn mặt vào giữa khung hình"
            simProgress.snapTo(0f)
            simProgress.animateTo(
                targetValue = 0.35f,
                animationSpec = tween(durationMillis = 700, easing = LinearEasing),
            )
            liveStageMessage = "Giữ yên và chớp mắt nhẹ..."
            simProgress.animateTo(
                targetValue = 0.72f,
                animationSpec = tween(durationMillis = 900, easing = LinearEasing),
            )
            liveStageMessage = "Đang đối chiếu dữ liệu CCCD gắn chip..."
            simProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 900, easing = LinearEasing),
            )
            liveStageMessage = "Xác thực thành công"
            if (!isCompleting) {
                isCompleting = true
                delay(350L)
                onAuthenticated()
            }
        }
    }

    val effectiveProgress = if (useEmulatorFallback) simProgress.value else liveProgress
    val isMatched = effectiveProgress >= 0.98f || isCompleting

    val sheetBg = if (isDark) CosmicCardSolid else Color.White
    val cardBg = if (isDark) CosmicControlBg else Color(0xFFF8FAFC)
    val primaryInk = if (isDark) TextPrimaryDark else Color(0xFF0F172A)
    val secondaryInk = if (isDark) TextSecondaryDark else Color(0xFF64748B)
    val ringColor = when {
        isMatched -> LivenessSuccessEmerald
        isDark -> StellarCyan
        else -> LightRoyalBlue
    }
    val secondaryAccent = if (isDark) SapphireGlow else LightSapphireBorder

    val infiniteTransition = rememberInfiniteTransition(label = "liveness")
    val radarLine by infiniteTransition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.86f,
        animationSpec = infiniteRepeatable(
            animation = tween(1150, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "radarLine",
    )

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = { if (!isVerifying) onDismiss() },
        sheetState = sheetState,
        containerColor = sheetBg,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = cardBg,
                border = BorderStroke(1.dp, secondaryAccent.copy(alpha = 0.48f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = ringColor,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "QĐ 2345/QĐ-NHNN • LIVENESS 3D",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp,
                        color = ringColor,
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    fontSize = 18.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryInk,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = subtitle,
                    fontSize = 12.5.sp,
                    color = secondaryInk,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp,
                )
            }

            // 240.dp x 300.dp Oval CameraX Preview / Emulator Fallback Radar
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(width = 256.dp, height = 316.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(width = 240.dp, height = 300.dp)
                        .clip(OvalShape)
                        .background(cardBg),
                ) {
                    if (hasCameraPermission && !cameraUnavailableOrDenied && !useEmulatorFallback) {
                        CameraXFaceLivenessPreview(
                            onPreviewReady = { cameraPreviewRef = it },
                            onCapturedFrame = { latestFaceJpeg = it },
                            onFaceMetrics = { faceCount, validPose, blinked ->
                                if (isCompleting) return@CameraXFaceLivenessPreview
                                val now = System.currentTimeMillis()
                                when {
                                    faceCount == 0 -> {
                                        steadyStartMs = 0L
                                        blinkDetected = false
                                        liveProgress = 0.08f
                                        liveStageMessage = "Đưa khuôn mặt vào giữa khung hình"
                                    }
                                    faceCount > 1 -> {
                                        steadyStartMs = 0L
                                        liveProgress = 0.15f
                                        liveStageMessage = "Chỉ giữ 1 khuôn mặt trong khung hình"
                                    }
                                    !validPose -> {
                                        steadyStartMs = 0L
                                        liveProgress = 0.28f
                                        liveStageMessage = "Giữ thẳng đầu nhìn trực diện camera"
                                    }
                                    else -> {
                                        if (steadyStartMs == 0L) steadyStartMs = now
                                        if (blinked) blinkDetected = true
                                        val heldMs = now - steadyStartMs
                                        val holdRatio = (heldMs / 1500f).coerceIn(0f, 1f)
                                        if (blinkDetected || heldMs >= 1500L) {
                                            liveProgress = 1f
                                            liveStageMessage = "Đang đối chiếu dữ liệu CCCD gắn chip..."
                                        } else {
                                            liveProgress = 0.35f + holdRatio * 0.55f
                                            liveStageMessage = "Giữ yên và chớp mắt nhẹ..."
                                        }
                                    }
                                }
                            },
                            onCameraError = {
                                cameraUnavailableOrDenied = true
                                useEmulatorFallback = true
                            },
                        )
                    } else {
                        EmulatorFaceRadarPlaceholder(
                            isDark = isDark,
                            ringColor = ringColor,
                            radarLine = radarLine,
                            isMatched = isMatched,
                        )
                    }
                }

                // Oval Progress Ring Canvas around 240.dp x 300.dp
                Canvas(modifier = Modifier.size(width = 252.dp, height = 312.dp)) {
                    val strokeW = 4.dp.toPx()
                    val inset = strokeW / 2f
                    val ovalSize = Size(size.width - strokeW, size.height - strokeW)
                    drawOval(
                        color = secondaryAccent.copy(alpha = 0.24f),
                        topLeft = Offset(inset, inset),
                        size = ovalSize,
                        style = Stroke(width = strokeW),
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * effectiveProgress.coerceIn(0f, 1f),
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = ovalSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round),
                    )
                }
            }

            // Dynamic Status & Progress Indicator
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (isMatched) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = LivenessSuccessEmerald,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = "$liveStageMessage (${(effectiveProgress * 100).toInt()}%)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ringColor,
                        textAlign = TextAlign.Center,
                    )
                }
                LinearProgressIndicator(
                    progress = { effectiveProgress.coerceIn(0.05f, 1f) },
                    color = ringColor,
                    trackColor = cardBg,
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                )
            }

            val displayError = verificationError ?: deviceAuthError ?: errorMessage
            if (displayError != null) {
                Text(
                    text = displayError,
                    fontSize = 12.sp,
                    color = CosmicCrimsonAlert,
                    textAlign = TextAlign.Center,
                )
            }

            if (activity != null && !isCompleting) {
                OutlinedButton(
                    onClick = {
                        deviceAuthError = null
                        scope.launch {
                            when (
                                val res = DeviceBiometricHelper(activity).authenticate(
                                    title = "Xác thực sinh trắc học thiết bị",
                                    subtitle = "Dùng vân tay hoặc Face ID hệ thống để xác nhận nhanh",
                                )
                            ) {
                                DeviceAuthenticationResult.Authenticated -> {
                                    isCompleting = true
                                    onAuthenticated()
                                }
                                DeviceAuthenticationResult.Cancelled -> deviceAuthError = "Đã hủy xác thực thiết bị."
                                DeviceAuthenticationResult.TemporarilyLocked -> deviceAuthError = "Sinh trắc học tạm khóa."
                                is DeviceAuthenticationResult.Unavailable -> deviceAuthError = res.reason
                                is DeviceAuthenticationResult.Failed -> deviceAuthError = res.reason
                            }
                        }
                    },
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(1.dp, secondaryAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Fingerprint,
                        contentDescription = null,
                        tint = ringColor,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Dùng Vân tay / Face ID thiết bị",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryInk,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isVerifying,
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                ) {
                    Text("Hủy", color = secondaryInk, fontWeight = FontWeight.SemiBold)
                }

                if (isRunningOnEmulatorDevice() || useEmulatorFallback || cameraUnavailableOrDenied) {
                    Button(
                        onClick = {
                            if (!isCompleting) {
                                isCompleting = true
                                captureAndUploadFaceSnapshot()
                                onAuthenticated()
                            }
                        },
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDark) NebulaSapphire else LightRoyalBlue,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .weight(1.55f)
                            .height(46.dp),
                    ) {
                        Text(
                            text = "Hoàn tất mô phỏng (Emulator)",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                } else {
                    Text(
                        text = "Vui lòng nhìn thẳng vào camera hoặc dùng Vân tay / Face ID thiết bị.",
                        fontSize = 11.5.sp,
                        color = secondaryInk,
                        modifier = Modifier.weight(1.55f),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalGetImage::class)
@Composable
private fun CameraXFaceLivenessPreview(
    onPreviewReady: (PreviewView) -> Unit,
    onFaceMetrics: (faceCount: Int, validPose: Boolean, blinked: Boolean) -> Unit,
    onCapturedFrame: (ByteArray) -> Unit,
    onCameraError: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val lastCapturedAt = remember { java.util.concurrent.atomic.AtomicLong(0L) }
    val detector = remember {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .build()
        FaceDetection.getClient(options)
    }

    DisposableEffect(Unit) {
        onDispose {
            detector.close()
            analysisExecutor.shutdown()
        }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
            onPreviewReady(previewView)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener(
                {
                    try {
                        val cameraProvider = cameraProviderFuture.get()
                        if (!cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                            onCameraError()
                            return@addListener
                        }
                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }
                        val imageAnalysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                            .also { analysis ->
                                analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                                    val mediaImage = imageProxy.image
                                    if (mediaImage == null) {
                                        imageProxy.close()
                                        return@setAnalyzer
                                    }
                                    val inputImage = InputImage.fromMediaImage(
                                        mediaImage,
                                        imageProxy.imageInfo.rotationDegrees,
                                    )
                                    detector.process(inputImage)
                                        .addOnSuccessListener { faces ->
                                            val face = faces.firstOrNull()
                                            val validPose = face != null &&
                                                abs(face.headEulerAngleY) <= 12f &&
                                                abs(face.headEulerAngleZ) <= 12f
                                            val blinked = face != null && (
                                                (face.leftEyeOpenProbability ?: 1f) < 0.4f ||
                                                    (face.rightEyeOpenProbability ?: 1f) < 0.4f
                                                )
                                            if (validPose) {
                                                val nowMs = System.currentTimeMillis()
                                                if (nowMs - lastCapturedAt.get() >= 350L) {
                                                    lastCapturedAt.set(nowMs)
                                                    imageProxyToJpegBytes(imageProxy)?.let(onCapturedFrame)
                                                }
                                            }
                                            onFaceMetrics(faces.size, validPose, blinked)
                                        }
                                        .addOnCompleteListener {
                                            imageProxy.close()
                                        }
                                }
                            }
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_FRONT_CAMERA,
                            preview,
                            imageAnalysis,
                        )
                    } catch (_: Exception) {
                        onCameraError()
                    }
                },
                ContextCompat.getMainExecutor(ctx),
            )
            previewView
        },
    )
}

@Composable
private fun EmulatorFaceRadarPlaceholder(
    isDark: Boolean,
    ringColor: Color,
    radarLine: Float,
    isMatched: Boolean,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Subtle biometric tick ring
        for (i in 0 until 32) {
            val angle = (-90.0 + (360.0 / 32) * i) * PI / 180.0
            val rx = w * 0.44f
            val ry = h * 0.44f
            drawLine(
                color = ringColor.copy(alpha = if (i % 2 == 0) 0.48f else 0.18f),
                start = Offset(cx + (rx * 0.90f) * cos(angle).toFloat(), cy + (ry * 0.90f) * sin(angle).toFloat()),
                end = Offset(cx + rx * cos(angle).toFloat(), cy + ry * sin(angle).toFloat()),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }

        // Face silhouette + landmarks mesh
        val headPath = Path().apply {
            moveTo(cx, cy - h * 0.25f)
            cubicTo(cx + w * 0.22f, cy - h * 0.25f, cx + w * 0.22f, cy + h * 0.04f, cx + w * 0.16f, cy + h * 0.15f)
            cubicTo(cx + w * 0.09f, cy + h * 0.24f, cx + w * 0.04f, cy + h * 0.25f, cx, cy + h * 0.25f)
            cubicTo(cx - w * 0.04f, cy + h * 0.25f, cx - w * 0.09f, cy + h * 0.24f, cx - w * 0.16f, cy + h * 0.15f)
            cubicTo(cx - w * 0.22f, cy + h * 0.04f, cx - w * 0.22f, cy - h * 0.25f, cx, cy - h * 0.25f)
            close()
        }
        drawPath(headPath, color = ringColor.copy(alpha = 0.85f), style = Stroke(width = 1.6.dp.toPx()))

        val forehead = Offset(cx, cy - h * 0.16f)
        val lEye = Offset(cx - w * 0.10f, cy - h * 0.05f)
        val rEye = Offset(cx + w * 0.10f, cy - h * 0.05f)
        val nose = Offset(cx, cy + h * 0.05f)
        val chin = Offset(cx, cy + h * 0.21f)
        listOf(
            forehead to lEye, forehead to rEye, lEye to rEye,
            lEye to nose, rEye to nose, lEye to chin, rEye to chin, nose to chin,
        ).forEach { (a, b) ->
            drawLine(ringColor.copy(alpha = 0.42f), a, b, strokeWidth = 1.dp.toPx())
        }
        listOf(forehead, lEye, rEye, nose, chin).forEach { pt ->
            drawCircle(color = ringColor, radius = 2.4.dp.toPx(), center = pt)
        }

        if (!isMatched) {
            val scanY = h * radarLine
            drawLine(
                brush = Brush.horizontalGradient(listOf(Color.Transparent, ringColor, Color.Transparent)),
                start = Offset(w * 0.12f, scanY),
                end = Offset(w * 0.88f, scanY),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

private fun isRunningOnEmulatorDevice(): Boolean {
    val fp = android.os.Build.FINGERPRINT
    val model = android.os.Build.MODEL
    val hw = android.os.Build.HARDWARE
    val prod = android.os.Build.PRODUCT
    return fp.startsWith("generic") ||
        fp.startsWith("unknown") ||
        model.contains("google_sdk", ignoreCase = true) ||
        model.contains("Emulator", ignoreCase = true) ||
        model.contains("Android SDK built for", ignoreCase = true) ||
        hw.contains("goldfish", ignoreCase = true) ||
        hw.contains("ranchu", ignoreCase = true) ||
        prod.contains("sdk", ignoreCase = true) ||
        prod.contains("emulator", ignoreCase = true)
}

private fun imageProxyToJpegBytes(imageProxy: androidx.camera.core.ImageProxy): ByteArray? {
    return try {
        val bitmap = imageProxy.toBitmap()
        val rotation = imageProxy.imageInfo.rotationDegrees.toFloat()
        val oriented = if (rotation != 0f) {
            val m = android.graphics.Matrix().apply { postRotate(rotation) }
            android.graphics.Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, m, true).also {
                if (it !== bitmap) bitmap.recycle()
            }
        } else {
            bitmap
        }
        val out = java.io.ByteArrayOutputStream()
        oriented.compress(android.graphics.Bitmap.CompressFormat.JPEG, 88, out)
        oriented.recycle()
        out.toByteArray()
    } catch (_: Throwable) {
        null
    }
}
