package com.mebanking.app.ui.common

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.mebanking.app.domain.util.VietQrPayload
import com.mebanking.app.ui.theme.CosmicBorderSubtle
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicCrimsonAlert
import com.mebanking.app.ui.theme.CosmicEmeraldText
import com.mebanking.app.ui.theme.IceMist
import com.mebanking.app.ui.theme.PlatinumIce
import com.mebanking.app.ui.theme.SapphireGlow
import com.mebanking.app.ui.theme.SpaceNavyTop
import com.mebanking.app.ui.theme.StellarCyan
import java.util.concurrent.Executors

private val ScannerMidnightBg = SpaceNavyTop
private val ScannerCardBg = CosmicCardSolid
private val ScannerRoyalBlue = Color(0xFF1E3A8A)
private val ScannerSapphireGlow = SapphireGlow
private val ScannerIceAccent = IceMist
private val ScannerCrimson = CosmicCrimsonAlert

/**
 * Full-screen Luxury Fintech QR scanner backed by CameraX and the bundled
 * offline ML Kit barcode model, plus gallery image decoding, torch toggle,
 * manual entry (with quick VietQR sample presets), and optional switch to My QR.
 *
 * [onScanned] receives the raw QR text and returns an error message to show
 * inline while keeping the scanner open, or `null` when accepted.
 */
@Composable
fun QrScannerDialog(
    onDismiss: () -> Unit,
    onScanned: (String) -> String?,
    onOpenMyQr: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var scanError by remember { mutableStateOf<String?>(null) }
    var manualMode by remember { mutableStateOf(false) }
    var manualInput by remember { mutableStateOf("") }
    var torchEnabled by remember { mutableStateOf(false) }
    var isZoomed2x by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
        if (!granted) {
            scanError = "Chưa có quyền camera. Bạn có thể chọn ảnh QR từ thư viện hoặc nhập tay."
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            decodeQrFromUri(
                context = context,
                uri = uri,
                onResult = { raw ->
                    scanError = onScanned(raw)
                },
                onError = { message ->
                    scanError = message
                },
            )
        }
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(torchEnabled, boundCamera, manualMode) {
        val cam = boundCamera ?: return@LaunchedEffect
        val shouldTurnOn = torchEnabled && !manualMode && cam.cameraInfo.hasFlashUnit()
        runCatching { cam.cameraControl.enableTorch(shouldTurnOn) }
    }

    LaunchedEffect(isZoomed2x, boundCamera, manualMode) {
        val cam = boundCamera ?: return@LaunchedEffect
        if (!manualMode) {
            runCatching { cam.cameraControl.setLinearZoom(if (isZoomed2x) 0.45f else 0f) }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { boundCamera?.cameraControl?.enableTorch(false) }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = ScannerMidnightBg,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Full-screen Camera / Fallback / Manual workspace
                when {
                    manualMode -> {
                        ManualQrEntryPane(
                            manualInput = manualInput,
                            onInputChange = {
                                manualInput = it
                                scanError = null
                            },
                            onApply = { scanError = onScanned(manualInput.trim()) },
                            onSelectPreset = { preset ->
                                manualInput = preset
                                scanError = null
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .padding(top = 76.dp, bottom = 128.dp),
                        )
                    }

                    hasPermission -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            CameraPreview(
                                onQrCode = { raw ->
                                    scanError = onScanned(raw)
                                },
                                onCameraBound = { camera ->
                                    boundCamera = camera
                                },
                                modifier = Modifier.fillMaxSize(),
                            )
                            LuxuryScannerOverlay(
                                isZoomed2x = isZoomed2x,
                                onSelectZoom = { zoomed -> isZoomed2x = zoomed },
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }

                    else -> {
                        CameraPermissionPromptPane(
                            onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            onPickGallery = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                            onSwitchManual = {
                                manualMode = true
                                scanError = null
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .padding(top = 76.dp, bottom = 128.dp),
                        )
                    }
                }

                // Seamless Top Gradient Scrim + Frosted Header
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xD9030712),
                                    Color(0x73030712),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                ) {
                    ScannerTopBar(
                        onDismiss = onDismiss,
                        onOpenMyQr = onOpenMyQr,
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                }

                // Seamless Bottom Gradient Control Dock
                ScannerBottomDock(
                    scanError = scanError,
                    manualMode = manualMode,
                    torchEnabled = torchEnabled,
                    hasFlashUnit = boundCamera?.cameraInfo?.hasFlashUnit() == true,
                    onPickGallery = {
                        scanError = null
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    onToggleTorch = {
                        if (manualMode) return@ScannerBottomDock
                        val hasFlash = boundCamera?.cameraInfo?.hasFlashUnit() == true
                        if (!hasFlash) {
                            scanError = "Thiết bị này không hỗ trợ đèn pin cho camera sau."
                        } else {
                            scanError = null
                            torchEnabled = !torchEnabled
                        }
                    },
                    onToggleManual = {
                        manualMode = !manualMode
                        scanError = null
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ScannerTopBar(
    onDismiss: () -> Unit,
    onOpenMyQr: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            onClick = onDismiss,
            shape = CircleShape,
            color = Color(0x88081124),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
            modifier = Modifier.size(42.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = if (onOpenMyQr != null) Alignment.CenterHorizontally else Alignment.Start,
        ) {
            Text(
                text = "Quét mã QR",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(CosmicEmeraldText),
                )
                Text(
                    text = "VietQR • NAPAS 24/7",
                    color = PlatinumIce,
                    style = TextStyle(
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.3.sp,
                    ),
                )
            }
        }

        if (onOpenMyQr != null) {
            Surface(
                onClick = onOpenMyQr,
                shape = RoundedCornerShape(999.dp),
                color = Color(0x880B1429),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.26f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "QR của tôi",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun LuxuryScannerOverlay(
    isZoomed2x: Boolean,
    onSelectZoom: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "qrScanBeam")
    val beamProgress by transition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "beamProgress",
    )

    BoxWithConstraints(modifier = modifier) {
        val boxSizeDp = (minOf(maxWidth, maxHeight) * 0.67f).coerceAtMost(276.dp)
        val topOffsetDp = (maxHeight - boxSizeDp) * 0.41f

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
        ) {
            // Clean obsidian dark vignette outside scan cutout
            drawRect(color = Color(0xA6030712))

            val boxSize = boxSizeDp.toPx()
            val left = (size.width - boxSize) / 2f
            val top = topOffsetDp.toPx()
            val cornerRadius = 22.dp.toPx()

            // Crystal clear unobstructed camera window
            drawRoundRect(
                color = Color.Transparent,
                topLeft = Offset(left, top),
                size = Size(boxSize, boxSize),
                cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                blendMode = BlendMode.Clear,
            )

            // Precision hairline inner glass frame
            drawRoundRect(
                color = Color.White.copy(alpha = 0.24f),
                topLeft = Offset(left, top),
                size = Size(boxSize, boxSize),
                cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                style = Stroke(width = 0.8.dp.toPx()),
            )

            // Crisp optical laser sweep (ice-white core + subtle crystal sky halo)
            val beamY = top + boxSize * beamProgress
            val beamInset = 18.dp.toPx()
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        StellarCyan.copy(alpha = 0.14f),
                        Color.Transparent,
                    ),
                    startY = beamY - 9.dp.toPx(),
                    endY = beamY + 9.dp.toPx(),
                ),
                topLeft = Offset(left + beamInset, beamY - 9.dp.toPx()),
                size = Size(boxSize - beamInset * 2f, 18.dp.toPx()),
            )
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        IceMist.copy(alpha = 0.82f),
                        Color.White.copy(alpha = 0.96f),
                        IceMist.copy(alpha = 0.82f),
                        Color.Transparent,
                    ),
                    startX = left + beamInset,
                    endX = left + boxSize - beamInset,
                ),
                start = Offset(left + beamInset, beamY),
                end = Offset(left + boxSize - beamInset, beamY),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round,
            )

            // Authentic Pure White L-shaped corner brackets
            val arm = 26.dp.toPx()
            val stroke = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            val bracketColor = Color.White
            val r = cornerRadius

            val tl = Path().apply {
                moveTo(left, top + arm)
                lineTo(left, top + r)
                quadraticTo(left, top, left + r, top)
                lineTo(left + arm, top)
            }
            val tr = Path().apply {
                moveTo(left + boxSize - arm, top)
                lineTo(left + boxSize - r, top)
                quadraticTo(left + boxSize, top, left + boxSize, top + r)
                lineTo(left + boxSize, top + arm)
            }
            val br = Path().apply {
                moveTo(left + boxSize, top + boxSize - arm)
                lineTo(left + boxSize, top + boxSize - r)
                quadraticTo(left + boxSize, top + boxSize, left + boxSize - r, top + boxSize)
                lineTo(left + boxSize - arm, top + boxSize)
            }
            val bl = Path().apply {
                moveTo(left + arm, top + boxSize)
                lineTo(left + r, top + boxSize)
                quadraticTo(left, top + boxSize, left, top + boxSize - r)
                lineTo(left, top + boxSize - arm)
            }

            drawPath(tl, bracketColor, style = stroke)
            drawPath(tr, bracketColor, style = stroke)
            drawPath(br, bracketColor, style = stroke)
            drawPath(bl, bracketColor, style = stroke)
        }

        // Prompt caption, compact 1x/2x zoom toggle, and supported rails neatly anchored below scan window
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = topOffsetDp + boxSizeDp + 16.dp)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0x88060B18),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.16f)),
            ) {
                Text(
                    text = "Đưa mã VietQR hoặc STK vào khung hình",
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                )
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0x8A050A14),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
            ) {
                Row(
                    modifier = Modifier.padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ZoomOptionChip(
                        label = "1x",
                        selected = !isZoomed2x,
                        onClick = { onSelectZoom(false) },
                    )
                    ZoomOptionChip(
                        label = "2x",
                        selected = isZoomed2x,
                        onClick = { onSelectZoom(true) },
                    )
                }
            }

            Text(
                text = "Chuyển nhanh 24/7  •  VietQR  •  EMVCo",
                color = PlatinumIce.copy(alpha = 0.72f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ZoomOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) Color.White.copy(alpha = 0.94f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 4.dp),
    ) {
        Text(
            text = label,
            color = if (selected) Color(0xFF0F172A) else Color.White.copy(alpha = 0.85f),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ManualQrEntryPane(
    manualInput: String,
    onInputChange: (String) -> Unit,
    onApply: () -> Unit,
    onSelectPreset: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val samplePersonalVietQr = remember {
        VietQrPayload.build(
            accountNumber = "200123456789",
            amount = 150_000L,
            merchantName = "PHAM MINH QUAN",
            purpose = "Chuyen khoan ca nhan",
            serviceCode = VietQrPayload.SERVICE_CODE,
        )
    }
    val sampleMerchantStoreQr = remember {
        VietQrPayload.build(
            accountNumber = "300123456789",
            amount = 250_000L,
            merchantName = "YOURBANK STORE TIEN ICH",
            purpose = "Thanh toan cua hang",
            serviceCode = VietQrPayload.MERCHANT_SERVICE_CODE,
        )
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ScannerCardBg,
            border = BorderStroke(1.dp, CosmicBorderSubtle),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = CosmicControlBg,
                        border = BorderStroke(1.dp, ScannerSapphireGlow.copy(alpha = 0.35f)),
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.QrCodeScanner,
                                contentDescription = null,
                                tint = ScannerIceAccent,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Nhập mã VietQR / Số tài khoản",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Hỗ trợ chuỗi EMVCo chuẩn NAPAS hoặc STK 6–19 chữ số",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp,
                        )
                    }
                }

                OutlinedTextField(
                    value = manualInput,
                    onValueChange = onInputChange,
                    label = { Text("Nội dung VietQR hoặc Số tài khoản") },
                    placeholder = { Text("Ví dụ: 200123456789 hoặc 00020101...") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = ScannerIceAccent,
                        focusedBorderColor = ScannerSapphireGlow,
                        unfocusedBorderColor = CosmicBorderSubtle,
                        focusedLabelColor = ScannerIceAccent,
                        unfocusedLabelColor = Color(0xFF94A3B8),
                        focusedPlaceholderColor = Color(0xFF64748B),
                        unfocusedPlaceholderColor = Color(0xFF64748B),
                        focusedContainerColor = Color(0xFF0B1325),
                        unfocusedContainerColor = Color(0xFF0B1325),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = "Mẫu VietQR thử nhanh:",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SampleQrChip(
                        label = "STK 200123456789",
                        onClick = { onSelectPreset("200123456789") },
                        modifier = Modifier.weight(1f),
                    )
                    SampleQrChip(
                        label = "QR Cá nhân 150k",
                        onClick = { onSelectPreset(samplePersonalVietQr) },
                        modifier = Modifier.weight(1f),
                    )
                }
                SampleQrChip(
                    label = "QR Cửa hàng (Thanh toán & Tích điểm 250.000 ₫)",
                    onClick = { onSelectPreset(sampleMerchantStoreQr) },
                    modifier = Modifier.fillMaxWidth(),
                )

                Button(
                    onClick = onApply,
                    enabled = manualInput.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ScannerRoyalBlue,
                        contentColor = Color.White,
                        disabledContainerColor = ScannerRoyalBlue.copy(alpha = 0.35f),
                        disabledContentColor = Color.White.copy(alpha = 0.5f),
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Áp dụng & Tiếp tục",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun SampleQrChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = CosmicControlBg,
        border = BorderStroke(1.dp, ScannerSapphireGlow.copy(alpha = 0.30f)),
        modifier = modifier,
    ) {
        Text(
            text = label,
            color = PlatinumIce,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
        )
    }
}

@Composable
private fun CameraPermissionPromptPane(
    onRequestPermission: () -> Unit,
    onPickGallery: () -> Unit,
    onSwitchManual: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = CircleShape,
            color = CosmicControlBg,
            border = BorderStroke(1.dp, ScannerSapphireGlow.copy(alpha = 0.35f)),
            modifier = Modifier.size(68.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.QrCodeScanner,
                    contentDescription = null,
                    tint = ScannerIceAccent,
                    modifier = Modifier.size(32.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Cần quyền Camera để quét mã QR",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Bạn có thể cấp quyền camera, chọn ảnh QR có sẵn trong máy hoặc nhập trực tiếp số tài khoản / mã VietQR.",
            color = Color(0xFF94A3B8),
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onRequestPermission,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ScannerRoyalBlue),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Cấp quyền Camera", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SampleQrChip(
                label = "Chọn ảnh QR",
                onClick = onPickGallery,
                modifier = Modifier.weight(1f),
            )
            SampleQrChip(
                label = "Nhập tay mã",
                onClick = onSwitchManual,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ScannerBottomDock(
    scanError: String?,
    manualMode: Boolean,
    torchEnabled: Boolean,
    hasFlashUnit: Boolean,
    onPickGallery: () -> Unit,
    onToggleTorch: () -> Unit,
    onToggleManual: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.26f to Color(0xCC040914),
                    1.0f to Color(0xF7040914),
                ),
            ),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (!scanError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ScannerCrimson.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, ScannerCrimson.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = scanError,
                        color = Color(0xFFFCA5A5),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ScannerDockActionButton(
                    icon = Icons.Rounded.PhotoLibrary,
                    label = "Chọn ảnh QR",
                    highlighted = false,
                    onClick = onPickGallery,
                )

                ScannerDockActionButton(
                    icon = if (torchEnabled) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    label = if (torchEnabled) "Tắt đèn pin" else "Đèn pin",
                    highlighted = torchEnabled && !manualMode && hasFlashUnit,
                    enabled = !manualMode,
                    onClick = onToggleTorch,
                )

                ScannerDockActionButton(
                    icon = if (manualMode) Icons.Rounded.QrCodeScanner else Icons.Rounded.Keyboard,
                    label = if (manualMode) "Quét camera" else "Nhập tay",
                    highlighted = manualMode,
                    onClick = onToggleManual,
                )
            }
        }
    }
}

@Composable
private fun ScannerDockActionButton(
    icon: ImageVector,
    label: String,
    highlighted: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val alpha = if (enabled) 1f else 0.45f
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .graphicsLayer { this.alpha = alpha },
    ) {
        Surface(
            shape = CircleShape,
            color = if (highlighted) Color.White else Color(0x28FFFFFF),
            border = BorderStroke(
                width = 1.dp,
                color = if (highlighted) Color.White else Color(0x3DFFFFFF),
            ),
            modifier = Modifier.size(50.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (highlighted) Color(0xFF0F172A) else Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Text(
            text = label,
            color = if (highlighted) Color.White else PlatinumIce,
            fontSize = 11.5.sp,
            fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

private fun decodeQrFromUri(
    context: Context,
    uri: Uri,
    onResult: (String) -> Unit,
    onError: (String) -> Unit,
) {
    val image = runCatching { InputImage.fromFilePath(context, uri) }.getOrElse {
        onError("Không thể đọc ảnh vừa chọn.")
        return
    }
    val scanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build(),
    )
    scanner.process(image)
        .addOnSuccessListener { barcodes ->
            val raw = barcodes.firstOrNull()?.rawValue
            if (raw.isNullOrBlank()) {
                onError("Không tìm thấy mã QR hợp lệ trong ảnh đã chọn.")
            } else {
                onResult(raw)
            }
        }
        .addOnFailureListener {
            onError("Không thể phân tích mã QR từ ảnh đã chọn.")
        }
        .addOnCompleteListener {
            runCatching { scanner.close() }
        }
}

@Composable
private fun CameraPreview(
    onQrCode: (String) -> Unit,
    onCameraBound: (Camera?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val mainExecutor = remember { ContextCompat.getMainExecutor(context) }
    val throttle = remember { ScanThrottle() }
    val scanner = remember {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .build(),
        )
    }
    var cameraError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener(
            {
                val provider = runCatching { providerFuture.get() }.getOrElse { error ->
                    cameraError = "Không khởi động được camera: ${error.message}"
                    return@addListener
                }
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                val analyzer = MlKitAnalyzer(
                    listOf(scanner),
                    ImageAnalysis.COORDINATE_SYSTEM_VIEW_REFERENCED,
                    analysisExecutor,
                ) { result ->
                    val raw = result?.getValue(scanner)?.firstOrNull()?.rawValue ?: return@MlKitAnalyzer
                    if (throttle.shouldEmit(raw, SystemClock.elapsedRealtime())) {
                        mainExecutor.execute { onQrCode(raw) }
                    }
                }
                analysis.setAnalyzer(analysisExecutor, analyzer)

                val bindResult = runCatching {
                    provider.unbindAll()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        analysis,
                    )
                }
                bindResult
                    .onSuccess { camera -> onCameraBound(camera) }
                    .onFailure { error ->
                        onCameraBound(null)
                        cameraError = "Không mở được camera: ${error.message}"
                    }
            },
            mainExecutor,
        )

        onDispose {
            onCameraBound(null)
            runCatching {
                if (providerFuture.isDone) providerFuture.get().unbindAll()
            }
            runCatching { scanner.close() }
            analysisExecutor.shutdown()
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize(),
        )
        cameraError?.let { message ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xCC060D1A))
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = message,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

private class ScanThrottle {
    private var lastValue: String? = null
    private var lastAt: Long = 0L

    fun shouldEmit(value: String, now: Long): Boolean {
        val isSameCode = value == lastValue && now - lastAt < 2_000L
        if (isSameCode) return false
        lastValue = value
        lastAt = now
        return true
    }
}
