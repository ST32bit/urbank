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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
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
import com.mebanking.app.domain.service.SecurityGatekeeper
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.theme.ChampagneMetallicStart
import com.mebanking.app.ui.theme.ChampagneRose
import com.mebanking.app.ui.theme.CosmicAmberGold
import com.mebanking.app.ui.theme.CosmicBorderSubtle
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicCrimsonAlert
import com.mebanking.app.ui.theme.CosmicEmeraldBg
import com.mebanking.app.ui.theme.CosmicEmeraldText
import com.mebanking.app.ui.theme.CosmicNebulaScaffold
import com.mebanking.app.ui.theme.CosmicTopBar
import com.mebanking.app.ui.theme.SoftNebulaCard
import com.mebanking.app.ui.theme.TextOnChampagne
import com.mebanking.app.ui.theme.TextPrimaryDark
import com.mebanking.app.ui.theme.TextSecondaryDark
import com.mebanking.app.ui.theme.cosmicOutlinedTextFieldColors
import com.mebanking.app.ui.theme.cosmicSwitchColors
import com.mebanking.app.ui.theme.rememberIsDarkTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val LightBg = Color(0xFFF1F5F9)
private val LightCardBg = Color.White
private val LightBorder = Color(0xFFE2E8F0)
private val LightMidnight = Color(0xFF0F172A)
private val LightRoyal = Color(0xFF1E3A8A)
private val LightCoolGray = Color(0xFF64748B)
private val WarningAmber = Color(0xFFD97706)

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
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var showFaceEkycDialog by remember { mutableStateOf(false) }
    val isDark = rememberIsDarkTheme()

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

    val topBarContent: @Composable () -> Unit = {
        if (isDark) {
            CosmicTopBar(
                title = "Trung tâm Bảo mật VIP",
                subtitle = "Bảo mật đa lớp YourBank",
                onBack = onBack,
            )
        } else {
            Surface(
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = LightBg,
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Quay lại",
                                tint = LightMidnight,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Trung tâm Bảo mật VIP",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = LightMidnight,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = LightRoyal,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "Bảo mật đa lớp YourBank",
                                fontSize = 12.sp,
                                color = LightRoyal,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }
    }

    val bodyContent: @Composable (PaddingValues) -> Unit = { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = if (isDark) ChampagneRose else LightRoyal)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    PanicFreezeBanner(
                        isDark = isDark,
                        isActive = uiState.isPanicFreezeActive,
                        lockedCards = uiState.lockedCardCount,
                        totalCards = uiState.totalCardCount,
                        onTriggerFreeze = viewModel::openPanicFreezeConfirm,
                        onOpenUnfreeze = viewModel::openUnfreezeDialog,
                    )
                }

                item {
                    SecurityHealthScoreCard(
                        isDark = isDark,
                        healthScore = uiState.healthScore,
                    )
                }

                item {
                    MultiLayerProtectionCard(
                        isDark = isDark,
                        uiState = uiState,
                        onToggleBiometricLogin = viewModel::toggleBiometricLogin,
                        onOpenAliasDialog = viewModel::openAliasDialog,
                        onOpenFaceScan = { showFaceEkycDialog = true },
                    )
                }

                item {
                    SecurityAuditEventsCard(
                        isDark = isDark,
                        events = uiState.recentSecurityEvents,
                    )
                }
            }
        }
    }

    if (isDark) {
        CosmicNebulaScaffold(
            modifier = modifier,
            topBar = topBarContent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            content = bodyContent,
        )
    } else {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = LightBg,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = topBarContent,
            content = bodyContent,
        )
    }

    if (uiState.showPanicFreezeConfirmDialog) {
        PanicFreezeConfirmDialog(
            isDark = isDark,
            totalCards = uiState.totalCardCount,
            onDismiss = viewModel::dismissPanicFreezeConfirm,
            onConfirm = viewModel::triggerPanicFreeze,
        )
    }

    if (uiState.showUnfreezeDialog) {
        UnfreezeAccountDialog(
            isDark = isDark,
            errorMessage = uiState.errorMessage,
            onDismiss = viewModel::dismissUnfreezeDialog,
            onConfirm = viewModel::deactivatePanicFreeze,
        )
    }

    if (uiState.showAliasDialog) {
        AccountAliasDialog(
            isDark = isDark,
            currentAlias = uiState.settings.accountAlias,
            errorMessage = uiState.errorMessage,
            onDismiss = viewModel::dismissAliasDialog,
            onConfirm = viewModel::updateAccountAlias,
        )
    }

    if (showFaceEkycDialog) {
        com.mebanking.app.ui.common.FaceLivenessScannerSheet(
            title = "Quét gương mặt bảo mật",
            subtitle = "Mở camera để cập nhật thông tin gương mặt theo quy định của nhà nước.",
            enrollMode = true,
            onAuthenticated = {
                val stamp = SecurityGatekeeper.markEkycVerified()
                showFaceEkycDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Đã xác thực gương mặt thành công ($stamp)")
                }
            },
            onDismiss = { showFaceEkycDialog = false },
        )
    }

    if (uiState.showDisableBiometricConfirmDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissDisableBiometricDialog,
            containerColor = if (isDark) CosmicCardSolid else LightCardBg,
            title = {
                Text(
                    text = "Xác nhận tắt Vân tay / Gương mặt?",
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) TextPrimaryDark else LightMidnight,
                )
            },
            text = {
                Text(
                    text = "Nếu tắt, dữ liệu vân tay/gương mặt dùng để đăng nhập sẽ bị xóa. Giao dịch trên 10.000.000 đ vẫn bắt buộc xác thực khuôn mặt theo quy định của nhà nước.",
                    fontSize = 13.sp,
                    color = if (isDark) TextSecondaryDark else LightCoolGray,
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmDisableBiometrics(context) },
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicCrimsonAlert),
                ) {
                    Text("Tắt & Xóa dữ liệu", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = viewModel::dismissDisableBiometricDialog) {
                    Text("Hủy")
                }
            },
        )
    }
}

@Composable
private fun SecuritySectionCard(
    isDark: Boolean,
    content: @Composable () -> Unit,
) {
    if (isDark) {
        SoftNebulaCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
        ) {
            content()
        }
    } else {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = LightCardBg,
            border = BorderStroke(1.dp, LightBorder),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            content()
        }
    }
}

@Composable
private fun PanicFreezeBanner(
    isDark: Boolean,
    isActive: Boolean,
    lockedCards: Int,
    totalCards: Int,
    onTriggerFreeze: () -> Unit,
    onOpenUnfreeze: () -> Unit,
) {
    val bgColor = when {
        isDark && isActive -> Color(0xFF331420).copy(alpha = 0.90f)
        isDark -> Color(0xFF231626).copy(alpha = 0.88f)
        isActive -> Color(0xFFFEF2F2)
        else -> Color(0xFFFFF7F7)
    }
    val borderColor = CosmicCrimsonAlert.copy(alpha = if (isActive) 0.65f else 0.35f)
    val titleColor = if (isDark) TextPrimaryDark else LightMidnight
    val subColor = if (isDark) Color(0xFFFCA5A5).copy(alpha = 0.90f) else Color(0xFFB91C1C)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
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
                        .clip(RoundedCornerShape(12.dp))
                        .background(CosmicCrimsonAlert.copy(alpha = 0.16f))
                        .border(1.dp, CosmicCrimsonAlert.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                ) {
                    Icon(
                        imageVector = if (isActive) Icons.Rounded.Lock else Icons.Rounded.ReportProblem,
                        contentDescription = null,
                        tint = if (isDark) Color(0xFFFCA5A5) else CosmicCrimsonAlert,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isActive) {
                            "Tài khoản đang bị khóa (tạm ngừng giao dịch)"
                        } else {
                            "Khóa tài khoản ngân hàng"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = titleColor,
                    )
                    Text(
                        text = if (isActive) {
                            "Đã đóng băng $lockedCards/$totalCards thẻ & tạm ngưng quyền giao dịch. Số dư và hạn mức được giữ nguyên. Chờ 48h để request lại hoặc gọi 1900 8888 (miễn phí)."
                        } else {
                            "Tạm ngưng quyền giao dịch (nạp tiền, chuyển tiền, rút tiền, thanh toán, giải ngân) và đóng băng thẻ liên kết; số dư và hạn mức được giữ nguyên. Có thể do bạn chủ động hoặc ngân hàng khóa theo quy định pháp luật."
                        },
                        fontSize = 12.sp,
                        color = subColor,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }
            }

            if (isActive) {
                Surface(
                    onClick = onOpenUnfreeze,
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDark) CosmicEmeraldBg else Color(0xFFECFDF5),
                    border = BorderStroke(1.dp, CosmicEmeraldText.copy(alpha = 0.45f)),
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
                            tint = if (isDark) CosmicEmeraldText else Color(0xFF059669),
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Nhập PIN Smart OTP để mở khóa",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = if (isDark) CosmicEmeraldText else Color(0xFF059669),
                        )
                    }
                }
            } else {
                Surface(
                    onClick = onTriggerFreeze,
                    shape = RoundedCornerShape(12.dp),
                    color = CosmicCrimsonAlert.copy(alpha = if (isDark) 0.22f else 0.12f),
                    border = BorderStroke(1.dp, CosmicCrimsonAlert.copy(alpha = 0.48f)),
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
                            tint = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Khóa tài khoản ngay",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SecurityHealthScoreCard(
    isDark: Boolean,
    healthScore: SecurityHealthScore,
) {
    val scoreColor = when (healthScore.level) {
        SecurityLevel.EXCELLENT -> if (isDark) ChampagneRose else LightRoyal
        SecurityLevel.GOOD -> if (isDark) CosmicEmeraldText else Color(0xFF059669)
        SecurityLevel.FAIR -> if (isDark) CosmicAmberGold else WarningAmber
        SecurityLevel.AT_RISK -> CosmicCrimsonAlert
    }
    val trackColor = if (isDark) CosmicControlBg else LightBg
    val dividerColor = if (isDark) Color.White.copy(alpha = 0.06f) else LightBorder
    val primaryText = if (isDark) TextPrimaryDark else LightMidnight
    val secondaryText = if (isDark) TextSecondaryDark else LightCoolGray

    SecuritySectionCard(isDark = isDark) {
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
                            color = trackColor,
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
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                        Text(
                            text = "SCORE",
                            fontSize = 9.sp,
                            color = secondaryText,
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
                        color = primaryText,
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
                        color = secondaryText,
                    )
                }
            }

            HorizontalDivider(color = dividerColor)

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
                                tint = when {
                                    item.isCompleted && isDark -> CosmicEmeraldText
                                    item.isCompleted -> Color(0xFF059669)
                                    isDark -> CosmicAmberGold
                                    else -> WarningAmber
                                },
                                modifier = Modifier.size(18.dp),
                            )
                            Column {
                                Text(
                                    text = item.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = when {
                                        item.isCompleted -> primaryText
                                        isDark -> CosmicAmberGold
                                        else -> WarningAmber
                                    },
                                )
                                Text(
                                    text = item.description,
                                    fontSize = 11.sp,
                                    color = secondaryText,
                                )
                            }
                        }
                        Text(
                            text = "+${item.pointsGain}đ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                item.isCompleted && isDark -> ChampagneRose
                                item.isCompleted -> LightRoyal
                                isDark -> CosmicAmberGold
                                else -> WarningAmber
                            },
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MultiLayerProtectionCard(
    isDark: Boolean,
    uiState: SecurityCenterUiState,
    onToggleBiometricLogin: (Boolean) -> Unit,
    onOpenAliasDialog: () -> Unit = {},
    onOpenFaceScan: () -> Unit = {},
) {
    val primaryText = if (isDark) TextPrimaryDark else LightMidnight
    val secondaryText = if (isDark) TextSecondaryDark else LightCoolGray
    val dividerColor = if (isDark) Color.White.copy(alpha = 0.06f) else LightBorder
    val titleColor = if (isDark) ChampagneRose else LightRoyal

    SecuritySectionCard(isDark = isDark) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Trạng thái Bảo vệ Đa tầng",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sinh trắc học Đăng nhập",
                        color = primaryText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                    )
                    Text("Vân tay / Khuôn mặt thiết bị", color = secondaryText, fontSize = 11.sp)
                }
                Switch(
                    checked = uiState.settings.biometricLoginEnabled,
                    onCheckedChange = onToggleBiometricLogin,
                    colors = if (isDark) {
                        cosmicSwitchColors()
                    } else {
                        SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = LightRoyal,
                        )
                    },
                )
            }

            HorizontalDivider(color = dividerColor)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Xác thực khuôn mặt (> 10 triệu đ)",
                        color = primaryText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                    )
                    Text(
                        "Bắt buộc theo quy định • Không thể tắt",
                        color = if (isDark) CosmicEmeraldText else Color(0xFF059669),
                        fontSize = 11.sp,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (isDark) CosmicEmeraldText else Color(0xFF059669),
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Bắt buộc",
                        color = if (isDark) CosmicEmeraldText else Color(0xFF059669),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            HorizontalDivider(color = dividerColor)

            val ekycVerifiedAt by SecurityGatekeeper.ekycVerifiedAt.collectAsStateWithLifecycle()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Face,
                        contentDescription = null,
                        tint = if (isDark) com.mebanking.app.ui.theme.StellarCyan else LightRoyal,
                        modifier = Modifier.size(18.dp),
                    )
                    Column {
                        Text(
                            text = "Cập nhật sinh trắc học eKYC",
                            color = primaryText,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                        )
                        Text(
                            text = if (ekycVerifiedAt != null) {
                                "Đã xác thực khuôn mặt eKYC Cấp độ 2 • $ekycVerifiedAt"
                            } else {
                                "Đã xác thực khuôn mặt eKYC Cấp độ 2"
                            },
                            color = if (ekycVerifiedAt != null) CosmicEmeraldText else secondaryText,
                            fontSize = 11.sp,
                        )
                    }
                }
                TextButton(onClick = onOpenFaceScan) {
                    Text(
                        text = "Cập nhật",
                        color = if (isDark) com.mebanking.app.ui.theme.StellarCyan else LightRoyal,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                    )
                }
            }

            HorizontalDivider(color = dividerColor)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AlternateEmail,
                        contentDescription = null,
                        tint = titleColor,
                        modifier = Modifier.size(18.dp),
                    )
                    Column {
                        Text(
                            text = "Biệt danh tài khoản (Alias)",
                            color = primaryText,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                        )
                        Text(
                            text = uiState.settings.accountAlias?.let { "@$it" } ?: "Chưa thiết lập (VD: me.minhquan)",
                            color = secondaryText,
                            fontSize = 11.5.sp,
                        )
                    }
                }
                OutlinedButton(
                    onClick = onOpenAliasDialog,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    border = BorderStroke(1.dp, titleColor.copy(alpha = 0.55f)),
                ) {
                    Icon(Icons.Rounded.Edit, null, tint = titleColor, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (uiState.settings.accountAlias.isNullOrBlank()) "Thiết lập" else "Đổi",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = titleColor,
                    )
                }
            }

            HorizontalDivider(color = dividerColor)

            StatusMetricRow(
                isDark = isDark,
                label = "Hạn mức chuyển tiền / ngày",
                value = CurrencyFormatter.formatVnd(uiState.limits.dailyTransferLimit),
                highlight = uiState.isPanicFreezeActive,
            )
            StatusMetricRow(
                isDark = isDark,
                label = "Thẻ ATM & Visa đang khóa",
                value = "${uiState.lockedCardCount} / ${uiState.totalCardCount} thẻ",
                highlight = uiState.lockedCardCount > 0,
            )
            StatusMetricRow(
                isDark = isDark,
                label = "Thiết bị tin cậy đang liên kết",
                value = "${uiState.trustedDevices.size} thiết bị",
                highlight = false,
            )
        }
    }
}

@Composable
private fun StatusMetricRow(
    isDark: Boolean,
    label: String,
    value: String,
    highlight: Boolean,
) {
    val primaryText = if (isDark) TextPrimaryDark else LightMidnight
    val secondaryText = if (isDark) TextSecondaryDark else LightCoolGray
    val highlightColor = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, color = secondaryText, fontSize = 12.sp)
        Text(
            text = value,
            color = if (highlight) highlightColor else primaryText,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            style = TextStyle(fontFeatureSettings = "tnum"),
        )
    }
}

@Composable
private fun SecurityAuditEventsCard(
    isDark: Boolean,
    events: List<BankNotification>,
) {
    val formatter = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }
    val primaryText = if (isDark) TextPrimaryDark else LightMidnight
    val secondaryText = if (isDark) TextSecondaryDark else LightCoolGray
    val bodyText = if (isDark) Color(0xFFCBD5E1) else Color(0xFF475569)
    val dividerColor = if (isDark) Color.White.copy(alpha = 0.06f) else LightBorder
    val titleColor = if (isDark) ChampagneRose else LightRoyal

    SecuritySectionCard(isDark = isDark) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Sự kiện Bảo mật gần đây",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor,
            )
            if (events.isEmpty()) {
                Text(
                    text = "Chưa ghi nhận cảnh báo bảo mật bất thường nào.",
                    fontSize = 12.sp,
                    color = secondaryText,
                )
            } else {
                events.forEachIndexed { index, event ->
                    if (index > 0) {
                        HorizontalDivider(color = dividerColor)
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
                                color = primaryText,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = formatter.format(Date(event.timestamp)),
                                fontSize = 11.sp,
                                color = secondaryText,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                        Text(
                            text = event.message,
                            fontSize = 12.sp,
                            color = bodyText,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PanicFreezeConfirmDialog(
    isDark: Boolean,
    totalCards: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CosmicCardSolid else LightCardBg,
        title = {
            Text(
                text = "Xác nhận Khóa tài khoản?",
                fontWeight = FontWeight.ExtraBold,
                color = if (isDark) Color(0xFFFEE2E2) else Color(0xFF991B1B),
            )
        },
        text = {
            val detailColor = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Khóa tài khoản sẽ tạm ngừng toàn bộ giao dịch (chuyển tiền, rút tiền, thanh toán trực tuyến, nhận tiền):",
                    color = if (isDark) TextPrimaryDark else LightMidnight,
                    fontSize = 13.sp,
                )
                Text("• Đóng băng toàn bộ $totalCards thẻ & tạm ngưng quyền giao dịch (giữ nguyên số dư, hạn mức)", color = detailColor, fontSize = 12.sp)
                Text("• Tránh request liên tục: Vui lòng chờ 48 giờ để gửi yêu cầu lại", color = detailColor, fontSize = 12.sp)
                Text("• Liên hệ hotline 1900 8888 (miễn phí) để khóa tài khoản gấp nếu bạn đổi ý", color = detailColor, fontSize = 12.sp)
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CosmicCrimsonAlert,
                    contentColor = Color.White,
                ),
            ) {
                Text("XÁC NHẬN KHÓA", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else LightBorder),
            ) {
                Text("Hủy", color = if (isDark) TextPrimaryDark else LightMidnight)
            }
        },
    )
}

@Composable
private fun UnfreezeAccountDialog(
    isDark: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var pin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CosmicCardSolid else LightCardBg,
        title = {
            Text(
                text = "Mở khóa Tài khoản & Thẻ",
                fontWeight = FontWeight.Bold,
                color = if (isDark) TextPrimaryDark else LightMidnight,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Nhập mã PIN Smart OTP 6 chữ số để xác thực mở khóa tài khoản (lưu ý chờ 48h cho yêu cầu khóa tiếp theo; gọi hotline 1900 8888 miễn phí nếu cần khóa gấp).",
                    fontSize = 12.sp,
                    color = if (isDark) TextSecondaryDark else LightCoolGray,
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 6) pin = it.filter(Char::isDigit) },
                    label = { Text("Mã PIN Smart OTP (6 số)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = if (isDark) {
                        cosmicOutlinedTextFieldColors()
                    } else {
                        androidx.compose.material3.OutlinedTextFieldDefaults.colors()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = CosmicCrimsonAlert,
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
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) ChampagneMetallicStart else LightRoyal,
                    contentColor = if (isDark) TextOnChampagne else Color.White,
                ),
            ) {
                Text("Mở khóa ngay", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else LightBorder),
            ) {
                Text("Đóng", color = if (isDark) TextPrimaryDark else LightMidnight)
            }
        },
    )
}

@Composable
private fun AccountAliasDialog(
    isDark: Boolean,
    currentAlias: String?,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var aliasInput by remember(currentAlias) { mutableStateOf(currentAlias.orEmpty()) }
    val suggestions = listOf("me.minhquan", "quan.pham88", "0988123456")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CosmicCardSolid else LightCardBg,
        title = {
            Text(
                text = "Biệt danh tài khoản bảo mật",
                fontWeight = FontWeight.Bold,
                color = if (isDark) TextPrimaryDark else LightMidnight,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Dùng biệt danh dễ nhớ (VD: ME.MINHQUAN hoặc SĐT) để nhận tiền trên mã QR mà không lộ số tài khoản gốc.",
                    fontSize = 12.sp,
                    color = if (isDark) TextSecondaryDark else LightCoolGray,
                )
                OutlinedTextField(
                    value = aliasInput,
                    onValueChange = { aliasInput = it.take(20) },
                    label = { Text("Biệt danh (3-20 ký tự)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = if (isDark) {
                        cosmicOutlinedTextFieldColors()
                    } else {
                        androidx.compose.material3.OutlinedTextFieldDefaults.colors()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    suggestions.forEach { sample ->
                        SuggestionChip(
                            onClick = { aliasInput = sample },
                            label = { Text("@$sample", fontSize = 10.5.sp) },
                        )
                    }
                }
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = CosmicCrimsonAlert,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(aliasInput) },
                enabled = aliasInput.trim().length >= 3,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) ChampagneMetallicStart else LightRoyal,
                    contentColor = if (isDark) TextOnChampagne else Color.White,
                ),
            ) {
                Text("Lưu biệt danh", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = if (isDark) TextSecondaryDark else LightCoolGray)
            }
        },
    )
}
