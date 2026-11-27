package com.mebanking.app.ui.qr

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.provider.MediaStore
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.common.label

// Light-First Modern & Luxury Fintech Palette
private val MidnightNavy = Color(0xFF0F172A)
private val RoyalBlue = Color(0xFF1E3A8A)
private val IceSlateBg = Color(0xFFF1F5F9)
private val SoftBlueTint = Color(0xFFEFF6FF)
private val ChampagneGold = Color(0xFFD97706)
private val CardBorder = Color(0xFFE2E8F0)
private val CoolGray = Color(0xFF64748B)

@Composable
fun MyQrScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MyQrViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MyQrContent(
        uiState = uiState,
        onBack = onBack,
        onSelectAccount = viewModel::onSelectAccount,
        onAmountChanged = viewModel::onAmountInputChanged,
        onCopied = viewModel::onCopied,
        onDismissCopiedMessage = viewModel::onDismissCopiedMessage,
        modifier = modifier,
    )
}

@Composable
fun MyQrContent(
    uiState: MyQrUiState,
    onBack: () -> Unit,
    onSelectAccount: (Long) -> Unit,
    onAmountChanged: (String) -> Unit,
    onCopied: (String) -> Unit,
    onDismissCopiedMessage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.copiedMessage) {
        uiState.copiedMessage?.let {
            snackbarHostState.showSnackbar(it)
            onDismissCopiedMessage()
        }
    }

    // Only keep up to 2 eligible receiving accounts (exclude MORTGAGE)
    val receivingAccounts = remember(uiState.accounts) {
        val eligible = uiState.accounts.filter { it.accountType != AccountType.MORTGAGE }
        (eligible.ifEmpty { uiState.accounts }).take(2)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = IceSlateBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = RoyalBlue)
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(IceSlateBg),
            ) {
                // Top Gradient Backdrop (#0F172A -> #1E3A8A, 220.dp, bottom radius 28.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(MidnightNavy, RoyalBlue)
                            )
                        ),
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .statusBarsPadding()
                        .padding(bottom = innerPadding.calculateBottomPadding() + 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Custom Transparent Header over Gradient
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Quay lại",
                                tint = Color.White,
                            )
                        }
                        Text(
                            text = "Mã QR của tôi",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    // Overlapping White VietQR Card
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, CardBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(24.dp),
                                ambientColor = MidnightNavy.copy(alpha = 0.08f),
                                spotColor = MidnightNavy.copy(alpha = 0.08f),
                            ),
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            // Subtle Guilloche Security Waves inside Card
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val w = size.width
                                val h = size.height
                                for (i in 0..4) {
                                    val yBase = h * (0.40f + i * 0.08f)
                                    val wave = Path().apply {
                                        moveTo(0f, yBase)
                                        cubicTo(
                                            w * 0.25f, yBase - h * 0.07f,
                                            w * 0.72f, yBase + h * 0.08f,
                                            w, yBase - h * 0.03f,
                                        )
                                    }
                                    drawPath(
                                        path = wave,
                                        color = if (i % 2 == 0) {
                                            Color(0xFF94A3B8).copy(alpha = 0.14f)
                                        } else {
                                            ChampagneGold.copy(alpha = 0.10f)
                                        },
                                        style = Stroke(width = 0.9.dp.toPx()),
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                // Top Row inside Card: MEbanking + NAPAS 247 • VIETQR
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(SpanStyle(color = RoyalBlue, fontWeight = FontWeight.ExtraBold)) {
                                                append("ME")
                                            }
                                            withStyle(SpanStyle(color = MidnightNavy, fontWeight = FontWeight.SemiBold)) {
                                                append("banking")
                                            }
                                        },
                                        fontSize = 18.sp,
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = SoftBlueTint,
                                    ) {
                                        Text(
                                            text = "NAPAS 247 • VIETQR",
                                            color = RoyalBlue,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        )
                                    }
                                }

                                Spacer(Modifier.height(16.dp))

                                // Center QR Frame with 4 Royal Blue Corner Brackets & Champagne Gold Center Badge
                                Box(
                                    modifier = Modifier.size(216.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val cornerLen = 22.dp.toPx()
                                        val strokeW = 3.5.dp.toPx()
                                        val w = size.width
                                        val h = size.height
                                        val bracketStyle = Stroke(
                                            width = strokeW,
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round,
                                        )

                                        // Top-Left
                                        drawPath(
                                            path = Path().apply {
                                                moveTo(strokeW / 2f, cornerLen)
                                                lineTo(strokeW / 2f, strokeW / 2f)
                                                lineTo(cornerLen, strokeW / 2f)
                                            },
                                            color = RoyalBlue,
                                            style = bracketStyle,
                                        )
                                        // Top-Right
                                        drawPath(
                                            path = Path().apply {
                                                moveTo(w - cornerLen, strokeW / 2f)
                                                lineTo(w - strokeW / 2f, strokeW / 2f)
                                                lineTo(w - strokeW / 2f, cornerLen)
                                            },
                                            color = RoyalBlue,
                                            style = bracketStyle,
                                        )
                                        // Bottom-Left
                                        drawPath(
                                            path = Path().apply {
                                                moveTo(strokeW / 2f, h - cornerLen)
                                                lineTo(strokeW / 2f, h - strokeW / 2f)
                                                lineTo(cornerLen, h - strokeW / 2f)
                                            },
                                            color = RoyalBlue,
                                            style = bracketStyle,
                                        )
                                        // Bottom-Right
                                        drawPath(
                                            path = Path().apply {
                                                moveTo(w - cornerLen, h - strokeW / 2f)
                                                lineTo(w - strokeW / 2f, h - strokeW / 2f)
                                                lineTo(w - strokeW / 2f, h - cornerLen)
                                            },
                                            color = RoyalBlue,
                                            style = bracketStyle,
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(192.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color.White),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        VietQrImage(
                                            payload = uiState.qrPayload,
                                            modifier = Modifier.fillMaxSize(),
                                        )

                                        // Center Bank Emblem Badge with Champagne Gold Border
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.White,
                                            border = BorderStroke(2.dp, ChampagneGold),
                                            shadowElevation = 2.dp,
                                            modifier = Modifier.size(38.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.AccountBalance,
                                                    contentDescription = null,
                                                    tint = MidnightNavy,
                                                    modifier = Modifier.size(19.dp),
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(16.dp))

                                val displayName = uiState.fullName.ifBlank { "PHẠM MINH QUÂN" }.uppercase()
                                Text(
                                    text = displayName,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MidnightNavy,
                                    letterSpacing = 0.4.sp,
                                )

                                val acc = uiState.selectedAccount
                                if (acc != null) {
                                    Spacer(Modifier.height(6.dp))
                                    val formattedNumber = acc.accountNumber.chunked(4).joinToString(" ")
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = "STK: $formattedNumber",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF475569),
                                        )
                                        Surface(
                                            onClick = {
                                                copyToClipboard(context, acc.accountNumber)
                                                onCopied("Đã sao chép số tài khoản: ${acc.accountNumber}")
                                            },
                                            shape = RoundedCornerShape(50),
                                            color = SoftBlueTint,
                                        ) {
                                            Text(
                                                text = "Sao chép",
                                                color = RoyalBlue,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            )
                                        }
                                    }
                                }

                                val amt = uiState.requestedAmountInput.toLongOrNull()
                                if (amt != null && amt > 0L) {
                                    Spacer(Modifier.height(10.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = SoftBlueTint,
                                        border = BorderStroke(0.8.dp, RoyalBlue.copy(alpha = 0.25f)),
                                    ) {
                                        Text(
                                            text = "Số tiền: ${CurrencyFormatter.formatVnd(amt)}",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = RoyalBlue,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Receiving Account Selection (50%-50% balanced on 1 row)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (receivingAccounts.isNotEmpty()) {
                            Text(
                                text = "Chọn tài khoản nhận:",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MidnightNavy,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                receivingAccounts.forEachIndexed { idx, account ->
                                    val isSelected = uiState.selectedAccountId == account.id
                                    val labelPrefix = if (idx == 0 && account.accountType == AccountType.CHECKING) {
                                        "Thanh toán"
                                    } else if (idx == 1) {
                                        "Tài khoản phụ"
                                    } else {
                                        account.accountType.label()
                                    }
                                    Surface(
                                        onClick = { onSelectAccount(account.id) },
                                        shape = RoundedCornerShape(50),
                                        color = if (isSelected) MidnightNavy else Color.White,
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (isSelected) MidnightNavy else CardBorder,
                                        ),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 10.dp, horizontal = 10.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = "$labelPrefix (••${account.accountNumber.takeLast(4)})",
                                                fontSize = 12.5.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) Color.White else Color(0xFF475569),
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Optional Dynamic Amount Field (White, 16.dp radius, #E2E8F0 border, VND suffix)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    if (uiState.requestedAmountInput.isEmpty()) {
                                        Text(
                                            text = "Số tiền muốn nhận (Tùy chọn)",
                                            fontSize = 13.5.sp,
                                            color = CoolGray,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    BasicTextField(
                                        value = uiState.requestedAmountInput,
                                        onValueChange = onAmountChanged,
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        textStyle = TextStyle(
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MidnightNavy,
                                        ),
                                        cursorBrush = SolidColor(RoyalBlue),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                VerticalDivider(
                                    modifier = Modifier
                                        .height(22.dp)
                                        .padding(horizontal = 12.dp),
                                    color = CardBorder,
                                )
                                Text(
                                    text = "VND",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CoolGray,
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))

                        // Action Buttons Row: Save QR & Share QR
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val saved = saveQrBitmapToGallery(context, uiState.qrPayload, uiState.selectedAccount?.accountNumber)
                                    if (saved) {
                                        onCopied("Đã lưu ảnh mã QR vào thư viện!")
                                    } else {
                                        onCopied("Không thể lưu ảnh mã QR lúc này.")
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White,
                                    contentColor = MidnightNavy,
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = null,
                                    tint = MidnightNavy,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = "Lưu ảnh QR",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MidnightNavy,
                                )
                            }

                            Button(
                                onClick = { shareQrInfo(context, uiState) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoyalBlue,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = "Chia sẻ QR",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private const val QR_BITMAP_SIZE = 1024

/**
 * Renders a real, standards-compliant QR bitmap from an EMVCo/VietQR payload.
 * Encoding is local (ZXing core) and does not require any network access.
 */
@Composable
fun VietQrImage(
    payload: String,
    modifier: Modifier = Modifier,
) {
    val bitmap = remember(payload) {
        payload.takeIf { it.isNotBlank() }
            ?.let { runCatching { createQrBitmap(it, QR_BITMAP_SIZE) }.getOrNull() }
    }

    if (bitmap == null) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = "Chưa có mã QR",
                fontSize = 13.sp,
                color = CoolGray,
            )
        }
    } else {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Mã VietQR nhận tiền",
            modifier = modifier,
            contentScale = ContentScale.Fit,
        )
    }
}

private fun createQrBitmap(payload: String, size: Int): Bitmap {
    val hints = mapOf(
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
        EncodeHintType.MARGIN to 1,
        EncodeHintType.CHARACTER_SET to "UTF-8",
    )
    val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, size, size, hints)
    val pixels = IntArray(size * size)
    val dark = 0xFF000000.toInt()
    val light = 0xFFFFFFFF.toInt()
    for (y in 0 until size) {
        val rowOffset = y * size
        for (x in 0 until size) {
            pixels[rowOffset + x] = if (matrix.get(x, y)) dark else light
        }
    }
    return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
}

private fun saveQrBitmapToGallery(
    context: Context,
    payload: String,
    accountNumber: String?,
): Boolean {
    if (payload.isBlank()) return false
    return runCatching {
        val bitmap = createQrBitmap(payload, QR_BITMAP_SIZE)
        val fileName = "MEbanking_VietQR_${accountNumber ?: "account"}_${System.currentTimeMillis()}.png"
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/MEbanking")
            }
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues) ?: return false
        resolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        } ?: return false
        true
    }.getOrDefault(false)
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("ME Banking", text)
    clipboard.setPrimaryClip(clip)
}

private fun shareQrInfo(context: Context, state: MyQrUiState) {
    val acc = state.selectedAccount?.accountNumber ?: ""
    val amt = state.requestedAmountInput.toLongOrNull()
    val amtText = if (amt != null && amt > 0) "Số tiền: ${CurrencyFormatter.formatVnd(amt)}\n" else ""
    val text = """
        ══════════════════════════════
               VIETQR - ME BANKING
        ══════════════════════════════
        Ngân hàng: TMCP ME Banking
        Chủ tài khoản: ${state.fullName.ifBlank { "PHẠM MINH QUÂN" }.uppercase()}
        Số tài khoản: $acc
        ${amtText}Mã liên kết VietQR: ${state.qrPayload}
        ══════════════════════════════
    """.trimIndent()

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Thông tin chuyển khoản VietQR - ME Banking")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Chia sẻ mã VietQR"))
}
