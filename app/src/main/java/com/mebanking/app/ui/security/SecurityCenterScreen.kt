package com.mebanking.app.ui.security

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.model.BankNotification
import com.mebanking.app.domain.model.SecurityHealthScore
import com.mebanking.app.domain.model.SecurityLevel
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.theme.ForestDark
import com.mebanking.app.ui.theme.ForestPrimary
import com.mebanking.app.ui.theme.MintNeon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DeepBg = Color(0xFF1B2340)
private val CardBg = Color(0xFF253058)
private val CardBorder = Color(0xFF425088)
private val DividerColor = Color(0xFF364270)
private val DangerRed = Color(0xFFEF4444)
private val DangerSoft = Color(0xFFFCA5A5)
private val WarningAmber = Color(0xFFF59E0B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityCenterScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SecurityCenterViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissMessages()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        if (!uiState.showUnfreezeDialog) {
            uiState.errorMessage?.let {
                snackbarHostState.showSnackbar(it)
                viewModel.dismissMessages()
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeepBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Trung Tâm Bảo Mật VIP",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = MintNeon,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "Zero-Trust · AES-256 · FIDO2",
                                fontSize = 11.sp,
                                color = MintNeon,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepBg,
                ),
            )
        },
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = MintNeon)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // 1. Panic Freeze Banner / 1-Tap Emergency Freeze
                item {
                    PanicFreezeBanner(
                        isActive = uiState.isPanicFreezeActive,
                        lockedCards = uiState.lockedCardCount,
                        totalCards = uiState.totalCardCount,
                        onTriggerFreeze = viewModel::openPanicFreezeConfirm,
                        onOpenUnfreeze = viewModel::openUnfreezeDialog,
                    )
                }

                // 2. Security Health Score Widget (0-100%)
                item {
                    SecurityHealthScoreCard(healthScore = uiState.healthScore)
                }

                // 3. Trạng thái bảo mật & Bảo vệ đa tầng
                item {
                    MultiLayerProtectionCard(
                        uiState = uiState,
                        onToggleBiometricLogin = viewModel::toggleBiometricLogin,
                        onToggleBiometricTx = viewModel::toggleBiometricTransaction,
                    )
                }

                // 4. Lịch sử sự kiện bảo mật (Top 3 gần nhất)
                item {
                    SecurityAuditEventsCard(events = uiState.recentSecurityEvents)
                }
            }
        }
    }

    if (uiState.showPanicFreezeConfirmDialog) {
        PanicFreezeConfirmDialog(
            totalCards = uiState.totalCardCount,
            onDismiss = viewModel::dismissPanicFreezeConfirm,
            onConfirm = viewModel::triggerPanicFreeze,
        )
    }

    if (uiState.showUnfreezeDialog) {
        UnfreezeAccountDialog(
            errorMessage = uiState.errorMessage,
            onDismiss = viewModel::dismissUnfreezeDialog,
            onConfirm = viewModel::deactivatePanicFreeze,
        )
    }
}

@Composable
private fun PanicFreezeBanner(
    isActive: Boolean,
    lockedCards: Int,
    totalCards: Int,
    onTriggerFreeze: () -> Unit,
    onOpenUnfreeze: () -> Unit,
) {
    val borderColor = if (isActive) DangerRed.copy(alpha = 0.7f) else DangerRed.copy(alpha = 0.35f)
    val bgColor = if (isActive) Color(0xFF3B1522) else Color(0xFF23182D)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        border = BorderStroke(if (isActive) 1.2.dp else 0.9.dp, borderColor),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(DangerRed.copy(alpha = 0.16f))
                        .border(0.8.dp, DangerRed.copy(alpha = 0.4f), CircleShape),
                ) {
                    Icon(
                        imageVector = if (isActive) Icons.Rounded.Lock else Icons.Rounded.ReportProblem,
                        contentDescription = null,
                        tint = DangerSoft,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isActive) {
                            "Tài khoản đang bị khóa khẩn cấp"
                        } else {
                            "Khóa khẩn cấp 1-chạm (Panic Freeze)"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (isActive) Color(0xFFFEE2E2) else Color.White,
                    )
                    Text(
                        text = if (isActive) {
                            "Đã đóng băng $lockedCards/$totalCards thẻ & hạ hạn mức về 0đ"
                        } else {
                            "Đóng băng ngay toàn bộ thẻ ATM/Visa & hạ hạn mức về 0đ khi nghi ngờ lộ lọt"
                        },
                        fontSize = 12.sp,
                        color = DangerSoft.copy(alpha = 0.9f),
                    )
                }
            }

            if (isActive) {
                Surface(
                    onClick = onOpenUnfreeze,
                    shape = RoundedCornerShape(12.dp),
                    color = MintNeon.copy(alpha = 0.16f),
                    border = BorderStroke(0.9.dp, MintNeon.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LockOpen,
                            contentDescription = null,
                            tint = MintNeon,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Nhập PIN Smart OTP để mở khóa",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = MintNeon,
                        )
                    }
                }
            } else {
                Surface(
                    onClick = onTriggerFreeze,
                    shape = RoundedCornerShape(12.dp),
                    color = DangerRed.copy(alpha = 0.22f),
                    border = BorderStroke(0.9.dp, DangerRed.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = DangerSoft,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Khóa khẩn cấp (Panic Freeze)",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = DangerSoft,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SecurityHealthScoreCard(healthScore: SecurityHealthScore) {
    val scoreColor = when (healthScore.level) {
        SecurityLevel.EXCELLENT -> MintNeon
        SecurityLevel.GOOD -> Color(0xFF34D399)
        SecurityLevel.FAIR -> WarningAmber
        SecurityLevel.AT_RISK -> DangerRed
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        border = BorderStroke(0.9.dp, CardBorder),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(92.dp),
                ) {
                    Canvas(modifier = Modifier.size(84.dp)) {
                        drawArc(
                            color = DividerColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round),
                        )
                        drawArc(
                            color = scoreColor,
                            startAngle = -90f,
                            sweepAngle = 360f * (healthScore.score / 100f),
                            useCenter = false,
                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${healthScore.score}%",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = scoreColor,
                        )
                        Text(
                            text = "SCORE",
                            fontSize = 9.sp,
                            color = Color(0xFF94A3B8),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Điểm An Toàn Tài Khoản",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = scoreColor.copy(alpha = 0.14f),
                        border = BorderStroke(0.8.dp, scoreColor.copy(alpha = 0.35f)),
                    ) {
                        Text(
                            text = healthScore.level.label,
                            color = scoreColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }
                    Text(
                        text = "Đánh giá đa tầng theo chuẩn bảo mật ngân hàng & QĐ 2345.",
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8),
                    )
                }
            }

            HorizontalDivider(color = DividerColor)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                healthScore.recommendations.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (item.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = if (item.isCompleted) Color(0xFF34D399) else WarningAmber,
                                modifier = Modifier.size(18.dp),
                            )
                            Column {
                                Text(
                                    text = item.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (item.isCompleted) Color.White else Color(0xFFFDE68A),
                                )
                                Text(
                                    text = item.description,
                                    fontSize = 11.sp,
                                    color = Color(0xFF94A3B8),
                                )
                            }
                        }
                        Text(
                            text = "+${item.pointsGain}đ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (item.isCompleted) MintNeon else WarningAmber,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MultiLayerProtectionCard(
    uiState: SecurityCenterUiState,
    onToggleBiometricLogin: (Boolean) -> Unit,
    onToggleBiometricTx: (Boolean) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        border = BorderStroke(0.9.dp, CardBorder),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Trạng thái Bảo vệ Đa tầng",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MintNeon,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Sinh trắc học Đăng nhập", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("Face ID / Vân tay FIDO2", color = Color(0xFF94A3B8), fontSize = 11.sp)
                }
                Switch(
                    checked = uiState.settings.biometricLoginEnabled,
                    onCheckedChange = onToggleBiometricLogin,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = ForestDark,
                        checkedTrackColor = MintNeon,
                    ),
                )
            }

            HorizontalDivider(color = DividerColor)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Bảo vệ QĐ 2345 (>10 triệu)", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("Xác thực khuôn mặt giao dịch lớn", color = Color(0xFF94A3B8), fontSize = 11.sp)
                }
                Switch(
                    checked = uiState.settings.biometricTransactionEnabled,
                    onCheckedChange = onToggleBiometricTx,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = ForestDark,
                        checkedTrackColor = MintNeon,
                    ),
                )
            }

            HorizontalDivider(color = DividerColor)

            StatusMetricRow(
                label = "Hạn mức chuyển tiền / ngày",
                value = CurrencyFormatter.formatVnd(uiState.limits.dailyTransferLimit),
                highlight = uiState.isPanicFreezeActive,
            )
            StatusMetricRow(
                label = "Thẻ ATM & Visa đang khóa",
                value = "${uiState.lockedCardCount} / ${uiState.totalCardCount} thẻ",
                highlight = uiState.lockedCardCount > 0,
            )
            StatusMetricRow(
                label = "Thiết bị tin cậy đang liên kết",
                value = "${uiState.trustedDevices.size} thiết bị",
                highlight = false,
            )
        }
    }
}

@Composable
private fun StatusMetricRow(
    label: String,
    value: String,
    highlight: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, color = Color(0xFF94A3B8), fontSize = 12.sp)
        Text(
            text = value,
            color = if (highlight) Color(0xFFFCA5A5) else Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
        )
    }
}

@Composable
private fun SecurityAuditEventsCard(events: List<BankNotification>) {
    val formatter = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        border = BorderStroke(0.9.dp, CardBorder),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Sự kiện Bảo mật gần đây",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MintNeon,
            )
            if (events.isEmpty()) {
                Text(
                    text = "Chưa ghi nhận cảnh báo bảo mật bất thường nào.",
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8),
                )
            } else {
                events.forEachIndexed { index, event ->
                    if (index > 0) {
                        HorizontalDivider(color = DividerColor)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = event.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = formatter.format(Date(event.timestamp)),
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8),
                            )
                        }
                        Text(
                            text = event.message,
                            fontSize = 12.sp,
                            color = Color(0xFFCBD5E1),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PanicFreezeConfirmDialog(
    totalCards: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1A1012),
        title = {
            Text(
                text = "🚨 Xác nhận Khóa Khẩn Cấp?",
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFFEE2E2),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Hành động này sẽ kích hoạt chế độ phong tỏa khẩn cấp tức thì:",
                    color = Color.White,
                    fontSize = 13.sp,
                )
                Text("• Đóng băng toàn bộ $totalCards thẻ ATM & Visa", color = Color(0xFFFCA5A5), fontSize = 12.sp)
                Text("• Hạ hạn mức chuyển khoản & thanh toán về 0 đ", color = Color(0xFFFCA5A5), fontSize = 12.sp)
                Text("• Ghi nhận nhật ký bảo mật Zero-Trust", color = Color(0xFFFCA5A5), fontSize = 12.sp)
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = Color.White),
            ) {
                Text("🚨 XÁC NHẬN KHÓA", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Hủy", color = Color.White)
            }
        },
    )
}

@Composable
private fun UnfreezeAccountDialog(
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var pin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBg,
        title = {
            Text(
                text = "🔓 Mở khóa Tài khoản & Thẻ",
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Nhập mã PIN Smart OTP 6 chữ số để xác thực mở khóa khẩn cấp (Demo PIN: 123456).",
                    fontSize = 12.sp,
                    color = Color(0xFFCBD5E1),
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 6) pin = it.filter(Char::isDigit) },
                    label = { Text("Mã PIN Smart OTP (6 số)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = DangerRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(pin) },
                enabled = pin.length == 6,
                colors = ButtonDefaults.buttonColors(containerColor = MintNeon, contentColor = ForestDark),
            ) {
                Text("Mở khóa ngay", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Đóng", color = Color.White)
            }
        },
    )
}
