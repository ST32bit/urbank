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
import com.mebanking.app.ui.theme.ChampagneMetallicEnd
import com.mebanking.app.ui.theme.ChampagneMetallicGradient
import com.mebanking.app.ui.theme.ChampagneMetallicStart
import com.mebanking.app.ui.theme.ChampagneRose
import com.mebanking.app.ui.theme.CosmicActionBlue
import com.mebanking.app.ui.theme.CosmicActionCopper
import com.mebanking.app.ui.theme.CosmicActionGradient
import com.mebanking.app.ui.theme.CosmicBorderSubtle
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicCardSurface
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicEmeraldBg
import com.mebanking.app.ui.theme.CosmicEmeraldText
import com.mebanking.app.ui.theme.CosmicNebulaBackground
import com.mebanking.app.ui.theme.CosmicTopBar
import com.mebanking.app.ui.theme.TextOnChampagne
import com.mebanking.app.ui.theme.TextPlaceholderDark
import com.mebanking.app.ui.theme.TextPrimaryDark
import com.mebanking.app.ui.theme.TextSecondaryDark
import com.mebanking.app.ui.theme.rememberIsDarkTheme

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
        onToggleAliasMode = viewModel::onToggleAliasMode,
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
    onToggleAliasMode: (Boolean) -> Unit = {},
    onCopied: (String) -> Unit,
    onDismissCopiedMessage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val isDark = rememberIsDarkTheme()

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
        containerColor = if (isDark) Color.Transparent else IceSlateBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (isDark) Modifier else Modifier.background(IceSlateBg))
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                if (isDark) CosmicNebulaBackground(modifier = Modifier.fillMaxSize())
                CircularProgressIndicator(color = if (isDark) ChampagneRose else RoyalBlue)
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (isDark) Modifier else Modifier.background(IceSlateBg)),
            ) {
                if (isDark) {
                    CosmicNebulaBackground(modifier = Modifier.fillMaxSize())
                } else {
                    // Top Gradient Backdrop (#0F172A -> #1E3A8A, 220.dp, bottom radius 28.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(MidnightNavy, RoyalBlue),
                                ),
                            ),
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = innerPadding.calculateBottomPadding() + 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (isDark) {
                        CosmicTopBar(
                            title = "Mã QR của tôi",
                            subtitle = "Nhận chuyển khoản nhanh VietQR",
                            onBack = onBack,
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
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
                    }

                    Spacer(Modifier.height(6.dp))

                    // VietQR Card (SoftNebulaCard in Dark Mode, White Floating Card in Light Mode)
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDark) CosmicCardSurface else Color.White,
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isDark) CosmicBorderSubtle else CardBorder,
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .then(
                                if (isDark) {
                                    Modifier
                                } else {
                                    Modifier.shadow(
                                        elevation = 8.dp,
                                        shape = RoundedCornerShape(24.dp),
                                        ambientColor = MidnightNavy.copy(alpha = 0.08f),
                                        spotColor = MidnightNavy.copy(alpha = 0.08f),
                                    )
                                },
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
                                        color = if (isDark) {
                                            ChampagneRose.copy(alpha = if (i % 2 == 0) 0.08f else 0.04f)
                                        } else if (i % 2 == 0) {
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
                                            withStyle(
                                                SpanStyle(
                                                    color = if (isDark) ChampagneRose else RoyalBlue,
                                                    fontWeight = FontWeight.ExtraBold,
                                                ),
                                            ) {
                                                append("ME")
                                            }
                                            withStyle(
                                                SpanStyle(
                                                    color = if (isDark) TextPrimaryDark else MidnightNavy,
                                                    fontWeight = FontWeight.SemiBold,
                                                ),
                                            ) {
                                                append("banking")
                                            }
                                        },
                                        fontSize = 18.sp,
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isDark) CosmicControlBg else SoftBlueTint,
                                        border = if (isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
                                    ) {
                                        Text(
                                            text = "NAPAS 247 • VIETQR",
                                            color = if (isDark) ChampagneMetallicStart else RoyalBlue,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        )
                                    }
                                }

                                Spacer(Modifier.height(16.dp))

                                // Center QR Frame with Corner Brackets & Center Emblem (QR box always white for scannability)
                                val bracketColor = if (isDark) ChampagneRose else RoyalBlue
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
                                            color = bracketColor,
                                            style = bracketStyle,
                                        )
                                        // Top-Right
                                        drawPath(
                                            path = Path().apply {
                                                moveTo(w - cornerLen, strokeW / 2f)
                                                lineTo(w - strokeW / 2f, strokeW / 2f)
                                                lineTo(w - strokeW / 2f, cornerLen)
                                            },
                                            color = bracketColor,
                                            style = bracketStyle,
                                        )
                                        // Bottom-Left
                                        drawPath(
                                            path = Path().apply {
                                                moveTo(strokeW / 2f, h - cornerLen)
                                                lineTo(strokeW / 2f, h - strokeW / 2f)
                                                lineTo(cornerLen, h - strokeW / 2f)
                                            },
                                            color = bracketColor,
                                            style = bracketStyle,
                                        )
                                        // Bottom-Right
                                        drawPath(
                                            path = Path().apply {
                                                moveTo(w - cornerLen, h - strokeW / 2f)
                                                lineTo(w - strokeW / 2f, h - strokeW / 2f)
                                                lineTo(w - strokeW / 2f, h - cornerLen)
                                            },
                                            color = bracketColor,
                                            style = bracketStyle,
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(192.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White)
                                            .padding(4.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        VietQrImage(
                                            payload = uiState.qrPayload,
                                            modifier = Modifier.fillMaxSize(),
                                        )

                                        Surface(
                                            shape = CircleShape,
                                            color = Color.White,
                                            border = BorderStroke(
                                                2.dp,
                                                if (isDark) ChampagneRose else ChampagneGold,
                                            ),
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
                                    color = if (isDark) TextPrimaryDark else MidnightNavy,
                                    letterSpacing = 0.4.sp,
                                )

                                val acc = uiState.selectedAccount
                                if (acc != null) {
                                    Spacer(Modifier.height(6.dp))
                                    val formattedNumber = acc.accountNumber.chunked(4).joinToString(" ")
                                    val usingAlias = uiState.useAliasMode && !uiState.accountAlias.isNullOrBlank()
                                    val idText = if (usingAlias) {
                                        "Biệt danh: @${uiState.accountAlias}"
                                    } else {
                                        "STK: $formattedNumber"
                                    }
                                    val copyValue = if (usingAlias) {
                                        "@${uiState.accountAlias}"
                                    } else {
                                        acc.accountNumber
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = idText,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (isDark) TextSecondaryDark else Color(0xFF475569),
                                            style = TextStyle(fontFeatureSettings = "tnum"),
                                        )
                                        Surface(
                                            onClick = {
                                                copyToClipboard(context, copyValue)
                                                onCopied(
                                                    if (usingAlias) "Đã sao chép biệt danh: $copyValue"
                                                    else "Đã sao chép số tài khoản: ${acc.accountNumber}",
                                                )
                                            },
                                            shape = RoundedCornerShape(50),
                                            color = if (isDark) ChampagneRose.copy(alpha = 0.18f) else SoftBlueTint,
                                            border = if (isDark) BorderStroke(0.8.dp, ChampagneRose.copy(alpha = 0.4f)) else null,
                                        ) {
                                            Text(
                                                text = "Sao chép",
                                                color = if (isDark) ChampagneRose else RoyalBlue,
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
                                        color = if (isDark) CosmicEmeraldBg else SoftBlueTint,
                                        border = BorderStroke(
                                            0.8.dp,
                                            if (isDark) CosmicEmeraldText.copy(alpha = 0.45f) else RoyalBlue.copy(alpha = 0.25f),
                                        ),
                                    ) {
                                        Text(
                                            text = "Số tiền: ${CurrencyFormatter.formatVnd(amt)}",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) CosmicEmeraldText else RoyalBlue,
                                            style = TextStyle(fontFeatureSettings = "tnum"),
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
                        if (!uiState.accountAlias.isNullOrBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                val aliasOptions = listOf(false to "Số tài khoản", true to "Biệt danh @${uiState.accountAlias}")
                                aliasOptions.forEach { (isAliasOpt, optLabel) ->
                                    val isSel = uiState.useAliasMode == isAliasOpt
                                    Surface(
                                        onClick = { onToggleAliasMode(isAliasOpt) },
                                        shape = RoundedCornerShape(50),
                                        color = when {
                                            isDark && isSel -> CosmicControlBg
                                            isDark -> CosmicCardSolid
                                            isSel -> SoftBlueTint
                                            else -> Color.White
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSel) {
                                                if (isDark) ChampagneMetallicStart else RoyalBlue
                                            } else {
                                                if (isDark) CosmicBorderSubtle else CardBorder
                                            },
                                        ),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = optLabel,
                                                fontSize = 11.5.sp,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                color = when {
                                                    isDark && isSel -> ChampagneRose
                                                    isDark -> TextSecondaryDark
                                                    isSel -> RoyalBlue
                                                    else -> CoolGray
                                                },
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (receivingAccounts.isNotEmpty()) {
                            Text(
                                text = "Chọn tài khoản nhận:",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark) TextPrimaryDark else MidnightNavy,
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
                                        color = when {
                                            isDark && isSelected -> Color.Transparent
                                            isDark -> CosmicCardSolid
                                            isSelected -> MidnightNavy
                                            else -> Color.White
                                        },
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = when {
                                                isDark && isSelected -> ChampagneMetallicStart
                                                isDark -> CosmicBorderSubtle
                                                isSelected -> MidnightNavy
                                                else -> CardBorder
                                            },
                                        ),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .then(
                                                    if (isDark && isSelected) {
                                                        Modifier.background(ChampagneMetallicGradient)
                                                    } else {
                                                        Modifier
                                                    },
                                                )
                                                .padding(vertical = 10.dp, horizontal = 10.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = "$labelPrefix (••${account.accountNumber.takeLast(4)})",
                                                fontSize = 12.5.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = when {
                                                    isDark && isSelected -> TextOnChampagne
                                                    isDark -> TextSecondaryDark
                                                    isSelected -> Color.White
                                                    else -> Color(0xFF475569)
                                                },
                                                style = TextStyle(fontFeatureSettings = "tnum"),
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Optional Dynamic Amount Field
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isDark) CosmicCardSurface else Color.White,
                            border = BorderStroke(1.dp, if (isDark) ChampagneRose.copy(alpha = 0.25f) else CardBorder),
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
                                            color = if (isDark) TextPlaceholderDark else CoolGray,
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
                                            color = if (isDark) TextPrimaryDark else MidnightNavy,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        cursorBrush = SolidColor(if (isDark) ChampagneMetallicStart else RoyalBlue),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                VerticalDivider(
                                    modifier = Modifier
                                        .height(22.dp)
                                        .padding(horizontal = 12.dp),
                                    color = if (isDark) CosmicBorderSubtle else CardBorder,
                                )
                                Text(
                                    text = "VND",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDark) ChampagneRose else CoolGray,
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
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isDark) CosmicBorderSubtle else Color(0xFFCBD5E1),
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isDark) CosmicControlBg.copy(alpha = 0.75f) else Color.White,
                                    contentColor = if (isDark) TextPrimaryDark else MidnightNavy,
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = null,
                                    tint = if (isDark) ChampagneRose else MidnightNavy,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = "Lưu ảnh QR",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDark) TextPrimaryDark else MidnightNavy,
                                )
                            }

                            Button(
                                onClick = { shareQrInfo(context, uiState) },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDark) Color.Transparent else RoyalBlue,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(16.dp))
                                        .then(
                                            if (isDark) {
                                                Modifier.background(CosmicActionGradient)
                                            } else {
                                                Modifier.background(RoyalBlue)
                                            },
                                        )
                                        .padding(horizontal = 12.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(7.dp))
                                        Text(
                                            text = "Chia sẻ QR",
                                            fontSize = 14.sp,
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
    val aliasLine = if (!state.accountAlias.isNullOrBlank()) "Biệt danh: @${state.accountAlias}\n" else ""
    val amt = state.requestedAmountInput.toLongOrNull()
    val amtText = if (amt != null && amt > 0) "Số tiền: ${CurrencyFormatter.formatVnd(amt)}\n" else ""
    val text = """
        ══════════════════════════════
               VIETQR - ME BANKING
        ══════════════════════════════
        Ngân hàng: TMCP ME Banking
        Chủ tài khoản: ${state.fullName.ifBlank { "PHẠM MINH QUÂN" }.uppercase()}
        Số tài khoản: $acc
        $aliasLine${amtText}Mã liên kết VietQR: ${state.qrPayload}
        ══════════════════════════════
    """.trimIndent()

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Thông tin chuyển khoản VietQR - ME Banking")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Chia sẻ mã VietQR"))
}
