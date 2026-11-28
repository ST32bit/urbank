package com.mebanking.app.ui.profile

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TabletMac
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.theme.ChampagneMetallicStart
import com.mebanking.app.ui.theme.ChampagneRose
import com.mebanking.app.ui.theme.CosmicAmberGold
import com.mebanking.app.ui.theme.CosmicBorderActive
import com.mebanking.app.ui.theme.CosmicBorderSubtle
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicCardSurface
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicEmeraldBg
import com.mebanking.app.ui.theme.CosmicEmeraldText
import com.mebanking.app.ui.theme.CosmicNebulaBackground
import com.mebanking.app.ui.theme.CosmicTopBar
import com.mebanking.app.ui.theme.CosmicTwilightTop
import com.mebanking.app.ui.theme.NebulaCelestialBlue
import com.mebanking.app.ui.theme.NebulaDustyViolet
import com.mebanking.app.ui.theme.TextOnChampagne
import com.mebanking.app.ui.theme.TextSecondaryDark
import com.mebanking.app.ui.theme.ThemeMode
import com.mebanking.app.ui.theme.cosmicOutlinedTextFieldColors
import com.mebanking.app.ui.theme.cosmicSwitchColors
import kotlin.math.PI
import kotlin.math.sin

private val MidnightNavy = Color(0xFF0F172A)
private val RoyalBlue = Color(0xFF1E3A8A)
private val ActiveBlue = Color(0xFF2563EB)
private val ChampagneGold = Color(0xFFD97706)
private val ChampagneGoldLight = Color(0xFFFCD34D)
private val ChampagneGoldCream = Color(0xFFFEF3C7)
private val EmeraldMint = Color(0xFF10B981)
private val EmeraldSoftText = Color(0xFFA7F3D0)

private data class ProfilePalette(
    val isDark: Boolean,
    val backdrop: Color,
    val guilloche: Color,
    val cardSurface: Color,
    val cardBorder: Color,
    val divider: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val sectionTitle: Color,
    val actionAccent: Color,
    val pillBorder: Color,
    val chipUnselectedBg: Color,
    val chipSelectedBg: Color,
    val switchOffTrack: Color,
    val logoutBg: Color,
    val logoutText: Color,
)

private val LightProfilePalette = ProfilePalette(
    isDark = false,
    backdrop = Color(0xFFF1F5F9),
    guilloche = Color(0xFFE2E8F0),
    cardSurface = Color.White,
    cardBorder = Color(0xFFE2E8F0),
    divider = Color(0xFFF1F5F9),
    primaryText = MidnightNavy,
    secondaryText = Color(0xFF64748B),
    sectionTitle = RoyalBlue,
    actionAccent = RoyalBlue,
    pillBorder = Color(0xFFCBD5E1),
    chipUnselectedBg = Color(0xFFF8FAFC),
    chipSelectedBg = Color(0xFFEFF6FF),
    switchOffTrack = Color(0xFFCBD5E1),
    logoutBg = Color(0xFFFEE2E2),
    logoutText = Color(0xFFDC2626),
)

private val DarkProfilePalette = ProfilePalette(
    isDark = true,
    backdrop = CosmicTwilightTop,
    guilloche = ChampagneRose.copy(alpha = 0.08f),
    cardSurface = CosmicCardSurface,
    cardBorder = CosmicBorderSubtle,
    divider = Color.White.copy(alpha = 0.06f),
    primaryText = Color.White,
    secondaryText = TextSecondaryDark,
    sectionTitle = ChampagneRose,
    actionAccent = ChampagneRose,
    pillBorder = CosmicBorderSubtle,
    chipUnselectedBg = CosmicCardSolid,
    chipSelectedBg = ChampagneRose.copy(alpha = 0.18f),
    switchOffTrack = CosmicControlBg,
    logoutBg = Color(0xFF450A0A).copy(alpha = 0.55f),
    logoutText = Color(0xFFFCA5A5),
)

private val LocalProfilePalette = staticCompositionLocalOf { LightProfilePalette }

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val avatarBitmap by AvatarManager.avatarBitmap.collectAsStateWithLifecycle()

    val isDark = when (uiState.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val palette = if (isDark) DarkProfilePalette else LightProfilePalette

    LaunchedEffect(Unit) {
        AvatarManager.loadAvatar(context)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            AvatarManager.saveAvatar(context, uri)
        }
    }

    LaunchedEffect(uiState.successMessage) {
        if (uiState.successMessage != null) {
            viewModel.dismissMessages()
        }
    }

    CompositionLocalProvider(LocalProfilePalette provides palette) {
        Box(modifier = modifier.fillMaxSize()) {
            if (isDark) {
                CosmicNebulaBackground(modifier = Modifier.fillMaxSize())
            }
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = if (isDark) Color.Transparent else palette.backdrop,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    ProfileSecurityTopBar(onBack = onBack)
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .then(if (isDark) Modifier else Modifier.background(palette.backdrop)),
                ) {
                    if (!isDark) {
                        ProfileGuillocheBackdrop(
                            lineColor = palette.guilloche,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // 1. Thẻ Khách Hàng Đặc Quyền (VIP Profile Card)
                    item {
                        VipProfileCard(
                            uiState = uiState,
                            avatarBitmap = avatarBitmap,
                            onPickAvatar = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }

                    // 2. Thẻ "Thông tin tài khoản" (Account Info Card)
                    item {
                        AccountInfoCard(
                            uiState = uiState,
                            onEditProfile = viewModel::openEditProfileDialog,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }

                    // 3. Thẻ "Trung tâm Bảo mật & Xác thực" (Security & Auth Card)
                    item {
                        SecurityAuthCard(
                            uiState = uiState,
                            onChangePin = viewModel::openChangePinDialog,
                            onToggleBiometrics = viewModel::toggleBiometrics,
                            onOpenLimit = viewModel::openLimitDialog,
                            onTogglePrivacy = viewModel::togglePrivacyMode,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }

                    // 4. Thẻ "Cài đặt Diện mạo & Giao diện" (Sáng / Tối / Hệ thống)
                    item {
                        ThemeSettingsCard(
                            selectedMode = uiState.themeMode,
                            onSelectMode = viewModel::setThemeMode,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }

                    // 5. Thiết bị tin cậy
                    item {
                        LuxuryWhiteSectionCard(
                            title = "Thiết bị đăng nhập (${uiState.trustedDevices.size})",
                            modifier = Modifier.padding(horizontal = 16.dp),
                        ) {
                            uiState.trustedDevices.forEachIndexed { index, device ->
                                TrustedDeviceRow(
                                    device = device,
                                    onRemove = { viewModel.removeTrustedDevice(device.id) },
                                )
                                if (index < uiState.trustedDevices.size - 1) {
                                    HorizontalDivider(color = palette.divider, thickness = 1.dp)
                                }
                            }
                        }
                    }

                    // 6. Hỗ trợ & Thông tin
                    item {
                        LuxuryWhiteSectionCard(
                            title = "Hỗ trợ & Thông tin",
                            modifier = Modifier.padding(horizontal = 16.dp),
                        ) {
                            AccountInfoRow(label = "Hotline 24/7", value = "1900 8888 (Miễn phí)")
                            HorizontalDivider(color = palette.divider, thickness = 1.dp)
                            AccountInfoRow(label = "Phiên bản ứng dụng", value = "v2.4.0 SwiftBank Edition")
                            HorizontalDivider(color = palette.divider, thickness = 1.dp)
                            AccountInfoRow(label = "Tiêu chuẩn bảo mật", value = "AES-256 & QĐ 2345/QĐ-NHNN")
                        }
                    }

                    // 7. Nút Đăng xuất an toàn
                    item {
                        Button(
                            onClick = viewModel::openLogoutDialog,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.logoutBg,
                                contentColor = palette.logoutText,
                            ),
                            shape = RoundedCornerShape(16.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(52.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Đăng xuất khỏi tài khoản",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            )
                        }
                    }
                }
            }
        }
        }

        if (uiState.showChangePinDialog) {
            ChangePinDialog(
                errorMessage = uiState.errorMessage,
                onDismiss = viewModel::dismissChangePinDialog,
                onSubmit = viewModel::changeSmartOtpPin,
            )
        }

        if (uiState.showLimitDialog) {
            DailyLimitDialog(
                currentLimit = uiState.dailyTransferLimit,
                onDismiss = viewModel::dismissLimitDialog,
                onSelectLimit = viewModel::updateDailyLimit,
            )
        }

        if (uiState.showEditProfileDialog) {
            EditProfileDialog(
                initialFullName = uiState.fullName,
                initialEmail = uiState.email,
                initialPhone = uiState.phone,
                errorMessage = uiState.errorMessage,
                onDismiss = viewModel::dismissEditProfileDialog,
                onConfirm = viewModel::updateProfileInfo,
            )
        }

        if (uiState.showLogoutConfirmDialog) {
            AlertDialog(
                onDismissRequest = viewModel::dismissLogoutDialog,
                containerColor = if (palette.isDark) CosmicCardSolid else palette.cardSurface,
                titleContentColor = palette.primaryText,
                textContentColor = palette.secondaryText,
                title = { Text("Xác nhận đăng xuất", fontWeight = FontWeight.Bold) },
                text = { Text("Bạn có chắc chắn muốn đăng xuất khỏi ứng dụng MEbanking?") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.dismissLogoutDialog()
                            onLogout()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Đăng xuất", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = viewModel::dismissLogoutDialog,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, palette.pillBorder),
                    ) {
                        Text("Hủy", color = palette.primaryText)
                    }
                },
            )
        }
    }
}

@Composable
private fun ProfileGuillocheBackdrop(
    lineColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val lineCount = 12
        val baseY = height * 0.18f
        val strokeColor = lineColor.copy(alpha = 0.5f)

        for (i in 0 until lineCount) {
            val path = Path()
            val offsetY = baseY + i * 24f
            val amplitude = 28f + (i % 4) * 8f
            val phase = i * 0.35f
            path.moveTo(0f, offsetY)
            val steps = 36
            for (s in 1..steps) {
                val x = (s.toFloat() / steps) * width
                val angle = (s.toFloat() / steps) * (2.2f * PI.toFloat()) + phase
                val y = offsetY + sin(angle) * amplitude
                path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = strokeColor,
                style = Stroke(width = 1.2f),
            )
        }

        val lowerBaseY = height * 0.72f
        for (i in 0 until 8) {
            val path = Path()
            val offsetY = lowerBaseY + i * 22f
            val amplitude = 22f + (i % 3) * 7f
            val phase = i * 0.42f + 1.2f
            path.moveTo(0f, offsetY)
            val steps = 32
            for (s in 1..steps) {
                val x = (s.toFloat() / steps) * width
                val angle = (s.toFloat() / steps) * (2.0f * PI.toFloat()) + phase
                val y = offsetY + sin(angle) * amplitude
                path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = strokeColor,
                style = Stroke(width = 1.0f),
            )
        }
    }
}

@Composable
fun ProfileSecurityTopBar(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalProfilePalette.current
    if (palette.isDark) {
        CosmicTopBar(
            title = "Hồ sơ & Bảo mật",
            onBack = onBack,
            modifier = modifier,
        )
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            color = MidnightNavy,
            shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
            shadowElevation = 4.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = Color.White,
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Hồ sơ & Bảo mật",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
fun VipProfileCard(
    uiState: ProfileUiState,
    avatarBitmap: Bitmap?,
    onPickAvatar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalProfilePalette.current
    val cardShape = RoundedCornerShape(24.dp)
    val cardBgColors = if (palette.isDark) {
        listOf(CosmicCardSolid, NebulaCelestialBlue.copy(alpha = 0.72f), NebulaDustyViolet.copy(alpha = 0.65f))
    } else {
        listOf(MidnightNavy, RoyalBlue)
    }
    Card(
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = if (palette.isDark) 0.dp else 6.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (palette.isDark) ChampagneRose.copy(alpha = 0.45f) else ChampagneGold.copy(alpha = 0.6f),
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = cardBgColors,
                        start = Offset(0f, 0f),
                        end = Offset(1000f, 900f),
                    ),
                ),
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.12f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.12f),
                        radius = size.width * 0.55f,
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.12f),
                    radius = size.width * 0.55f,
                )
                for (i in 0..4) {
                    val path = Path()
                    val yBase = size.height * (0.45f + i * 0.08f)
                    path.moveTo(0f, yBase)
                    path.cubicTo(
                        size.width * 0.3f,
                        yBase - 36f,
                        size.width * 0.7f,
                        yBase + 36f,
                        size.width,
                        yBase - 12f,
                    )
                    drawPath(
                        path = path,
                        color = ChampagneGoldLight.copy(alpha = 0.07f),
                        style = Stroke(width = 1.2f),
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
            ) {
                Box(
                    contentAlignment = Alignment.BottomEnd,
                    modifier = Modifier
                        .size(88.dp)
                        .clickable(onClick = onPickAvatar),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(84.dp)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(ChampagneGoldCream, ChampagneGoldLight, ChampagneGold),
                                ),
                            )
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B)),
                    ) {
                        if (avatarBitmap != null) {
                            Image(
                                bitmap = avatarBitmap.asImageBitmap(),
                                contentDescription = "Ảnh đại diện",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            val displayName = uiState.fullName.ifBlank { "Phạm Minh Quân" }
                            val initial = displayName.trim().split(" ").lastOrNull()?.take(1) ?: "Q"
                            Text(
                                text = initial.uppercase(),
                                fontSize = 30.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ChampagneGoldCream,
                            )
                        }
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(RoyalBlue)
                            .border(1.5.dp, ChampagneGoldLight, CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = "Đổi ảnh đại diện",
                            tint = ChampagneGoldLight,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = uiState.fullName.ifBlank { "Phạm Minh Quân" },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )

                Spacer(Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    ChampagneGoldCream,
                                    ChampagneGoldLight,
                                    Color(0xFFF59E0B),
                                ),
                            ),
                        )
                        .border(0.8.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Diamond,
                            contentDescription = null,
                            tint = MidnightNavy,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = uiState.membershipTier.replace("👑", "").trim().uppercase(),
                            fontSize = 12.sp,
                            letterSpacing = 0.6.sp,
                            fontWeight = FontWeight.Bold,
                            color = MidnightNavy,
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldMint,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "eKYC Cấp độ 2 • QĐ 2345/QĐ-NHNN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = EmeraldSoftText,
                    )
                }
            }
        }
    }
}

@Composable
fun AccountInfoCard(
    uiState: ProfileUiState,
    onEditProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalProfilePalette.current
    LuxuryWhiteSectionCard(
        title = "Thông tin tài khoản",
        modifier = modifier,
    ) {
        AccountInfoRow(
            label = "Tên đăng nhập",
            value = "@${uiState.username.ifBlank { "customer1" }}",
        )
        HorizontalDivider(color = palette.divider, thickness = 1.dp)
        AccountInfoRow(
            label = "Số điện thoại",
            value = uiState.phone.ifBlank { "0901234567" },
        )
        HorizontalDivider(color = palette.divider, thickness = 1.dp)
        AccountInfoRow(
            label = "Email liên hệ",
            value = uiState.email.ifBlank { "khach.nguyen@example.com" },
        )
        HorizontalDivider(color = palette.divider, thickness = 1.dp)
        AccountInfoRow(
            label = "CCCD định danh",
            value = uiState.idNumberMasked,
        )

        Spacer(Modifier.height(14.dp))

        OutlinedButton(
            onClick = onEditProfile,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, palette.pillBorder),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.Transparent,
                contentColor = palette.primaryText,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = null,
                tint = palette.secondaryText,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Chỉnh sửa thông tin cá nhân",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = palette.primaryText,
            )
        }
    }
}

@Composable
fun SecurityAuthCard(
    uiState: ProfileUiState,
    onChangePin: () -> Unit,
    onToggleBiometrics: (Boolean) -> Unit,
    onOpenLimit: () -> Unit,
    onTogglePrivacy: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalProfilePalette.current
    LuxuryWhiteSectionCard(
        title = "Trung tâm Bảo mật & Xác thực",
        modifier = modifier,
    ) {
        SecurityActionRow(
            icon = Icons.Rounded.Lock,
            iconBg = if (palette.isDark) CosmicControlBg.copy(alpha = 0.75f) else Color(0xFFFEF3C7),
            iconTint = if (palette.isDark) CosmicAmberGold else ChampagneGold,
            title = "Mã PIN Smart OTP (6 số)",
            subtitle = "Xác thực duyệt giao dịch tài chính",
            actionText = "Đổi PIN",
            onClick = onChangePin,
        )
        HorizontalDivider(color = palette.divider, thickness = 1.dp)

        SecuritySwitchRow(
            icon = Icons.Rounded.Fingerprint,
            iconBg = if (palette.isDark) CosmicControlBg.copy(alpha = 0.75f) else Color(0xFFD1FAE5),
            iconTint = if (palette.isDark) CosmicEmeraldText else Color(0xFF059669),
            title = "Sinh trắc học Face ID / Vân tay",
            subtitle = "Đăng nhập và xác thực không cần nhập mật khẩu",
            checked = uiState.isBiometricsEnabled,
            onCheckedChange = onToggleBiometrics,
        )
        HorizontalDivider(color = palette.divider, thickness = 1.dp)

        SecurityActionRow(
            icon = Icons.Rounded.Speed,
            iconBg = if (palette.isDark) CosmicControlBg.copy(alpha = 0.75f) else Color(0xFFEFF6FF),
            iconTint = if (palette.isDark) ChampagneRose else ActiveBlue,
            title = "Hạn mức chuyển khoản / ngày",
            subtitle = CurrencyFormatter.formatVnd(uiState.dailyTransferLimit),
            subtitleTabular = true,
            actionText = "Cài đặt",
            onClick = onOpenLimit,
        )
        HorizontalDivider(color = palette.divider, thickness = 1.dp)

        SecuritySwitchRow(
            icon = Icons.Rounded.VisibilityOff,
            iconBg = if (palette.isDark) CosmicControlBg.copy(alpha = 0.75f) else Color(0xFFF3E8FF),
            iconTint = if (palette.isDark) ChampagneMetallicStart else Color(0xFF7C3AED),
            title = "Chế độ riêng tư (Privacy Shield)",
            subtitle = "Tự động che số dư tài khoản khi mở ứng dụng",
            checked = uiState.isPrivacyModeEnabled,
            onCheckedChange = onTogglePrivacy,
        )
    }
}

@Composable
fun ThemeSettingsCard(
    selectedMode: ThemeMode,
    onSelectMode: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalProfilePalette.current
    LuxuryWhiteSectionCard(
        title = "Cài đặt Diện mạo & Giao diện",
        modifier = modifier,
    ) {
        Text(
            text = "Chế độ hiển thị ứng dụng",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = palette.primaryText,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Chọn giao diện sáng, tối hoặc đồng bộ tự động theo hệ điều hành:",
            fontSize = 12.sp,
            color = palette.secondaryText,
        )
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ThemeMode.entries.forEach { mode ->
                val isSelected = selectedMode == mode
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) palette.chipSelectedBg else palette.chipUnselectedBg,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) palette.actionAccent else palette.cardBorder,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectMode(mode) },
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                    ) {
                        val modeIcon = when (mode) {
                            ThemeMode.LIGHT -> Icons.Rounded.LightMode
                            ThemeMode.DARK -> Icons.Rounded.DarkMode
                            ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                        }
                        Icon(
                            imageVector = modeIcon,
                            contentDescription = mode.displayName,
                            tint = if (isSelected) palette.actionAccent else palette.secondaryText,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = mode.displayName,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) palette.actionAccent else palette.primaryText,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LuxuryWhiteSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val palette = LocalProfilePalette.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = palette.cardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (palette.isDark) 0.dp else 3.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (palette.isDark) {
                    Modifier
                } else {
                    Modifier.shadow(
                        elevation = 2.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = MidnightNavy.copy(alpha = 0.06f),
                        spotColor = MidnightNavy.copy(alpha = 0.06f),
                    )
                },
            ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = palette.sectionTitle,
                modifier = Modifier.padding(bottom = 10.dp),
            )
            content()
        }
    }
}

@Composable
private fun AccountInfoRow(
    label: String,
    value: String,
) {
    val palette = LocalProfilePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = palette.secondaryText,
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = palette.primaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SecurityActionRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    actionText: String,
    subtitleTabular: Boolean = false,
    onClick: () -> Unit,
) {
    val palette = LocalProfilePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = iconBg,
                border = if (palette.isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.primaryText,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = palette.secondaryText,
                    style = if (subtitleTabular) {
                        TextStyle(fontFeatureSettings = "tnum")
                    } else {
                        TextStyle.Default
                    },
                )
            }
        }
        TextButton(onClick = onClick) {
            Text(
                text = actionText,
                color = palette.actionAccent,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun SecuritySwitchRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val palette = LocalProfilePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = iconBg,
                border = if (palette.isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.padding(end = 8.dp)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.primaryText,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = palette.secondaryText,
                    lineHeight = 16.sp,
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = if (palette.isDark) {
                cosmicSwitchColors()
            } else {
                SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = ActiveBlue,
                    checkedBorderColor = ActiveBlue,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = palette.switchOffTrack,
                    uncheckedBorderColor = palette.switchOffTrack,
                )
            },
        )
    }
}

@Composable
private fun TrustedDeviceRow(
    device: TrustedDevice,
    onRemove: () -> Unit,
) {
    val palette = LocalProfilePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (palette.isDark) CosmicControlBg.copy(alpha = 0.75f) else Color(0xFFEFF6FF),
                border = if (palette.isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    val isTablet = device.deviceName.contains("iPad", ignoreCase = true) ||
                        device.deviceName.contains("Tablet", ignoreCase = true)
                    Icon(
                        imageVector = if (isTablet) Icons.Rounded.TabletMac else Icons.Rounded.PhoneAndroid,
                        contentDescription = null,
                        tint = palette.actionAccent,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = device.deviceName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.primaryText,
                    )
                    if (device.isCurrent) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (palette.isDark) Color(0xFF10B981).copy(alpha = 0.2f) else Color(0xFFD1FAE5),
                        ) {
                            Text(
                                text = "Thiết bị này",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (palette.isDark) Color(0xFF34D399) else Color(0xFF059669),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${device.osInfo} • ${device.lastActive}",
                    fontSize = 12.sp,
                    color = palette.secondaryText,
                )
            }
        }

        if (!device.isCurrent) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = palette.chipUnselectedBg,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onRemove),
            ) {
                Text(
                    text = "Gỡ bỏ",
                    color = palette.secondaryText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }
    }
}

@Composable
private fun ChangePinDialog(
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (oldPin: String, newPin: String, confirmPin: String) -> Unit,
) {
    val palette = LocalProfilePalette.current
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.actionAccent,
        unfocusedBorderColor = palette.pillBorder,
        focusedLabelColor = palette.actionAccent,
        unfocusedLabelColor = palette.secondaryText,
        focusedTextColor = palette.primaryText,
        unfocusedTextColor = palette.primaryText,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (palette.isDark) CosmicCardSolid else palette.cardSurface,
        titleContentColor = palette.primaryText,
        title = { Text("Đổi mã PIN Smart OTP", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Mã PIN gồm đúng 6 chữ số dùng để xác thực nhanh chuyển khoản và giao dịch.",
                    fontSize = 13.sp,
                    color = palette.secondaryText,
                )
                OutlinedTextField(
                    value = oldPin,
                    onValueChange = { if (it.length <= 6) oldPin = it },
                    label = { Text("Mã PIN hiện tại") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 6) newPin = it },
                    label = { Text("Mã PIN mới (6 chữ số)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { if (it.length <= 6) confirmPin = it },
                    label = { Text("Xác nhận mã PIN mới") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFDC2626),
                        fontSize = 12.sp,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(oldPin, newPin, confirmPin) },
                enabled = oldPin.isNotEmpty() && newPin.length == 6 && confirmPin.length == 6,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (palette.isDark) ChampagneMetallicStart else RoyalBlue,
                    contentColor = if (palette.isDark) TextOnChampagne else Color.White,
                ),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Lưu PIN mới", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.pillBorder),
            ) {
                Text("Hủy", color = palette.primaryText)
            }
        },
    )
}

@Composable
private fun DailyLimitDialog(
    currentLimit: Long,
    onDismiss: () -> Unit,
    onSelectLimit: (Long) -> Unit,
) {
    val palette = LocalProfilePalette.current
    val limits = listOf(
        50_000_000L to "50 triệu ₫ (Cơ bản)",
        100_000_000L to "100 triệu ₫ (Tiêu chuẩn)",
        300_000_000L to "300 triệu ₫ (Nâng cao)",
        500_000_000L to "500 triệu ₫ (Doanh nhân)",
        2_000_000_000L to "2 tỷ ₫ (ME-Priority Diamond)",
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (palette.isDark) CosmicCardSolid else palette.cardSurface,
        titleContentColor = palette.primaryText,
        title = { Text("Cài đặt hạn mức giao dịch / ngày", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Giao dịch trên 10 triệu đồng hoặc tổng ngày trên 20 triệu đồng sẽ yêu cầu sinh trắc học khuôn mặt theo QĐ 2345/QĐ-NHNN.",
                    fontSize = 12.sp,
                    color = palette.secondaryText,
                )
                Spacer(Modifier.height(4.dp))
                limits.forEach { (limit, label) ->
                    val isSelected = limit == currentLimit
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) palette.chipSelectedBg else palette.chipUnselectedBg,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) palette.actionAccent else palette.cardBorder,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectLimit(limit) },
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) palette.actionAccent else palette.primaryText,
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Đã chọn",
                                    tint = palette.actionAccent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (palette.isDark) ChampagneMetallicStart else RoyalBlue,
                    contentColor = if (palette.isDark) TextOnChampagne else Color.White,
                ),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Đóng", fontWeight = FontWeight.Bold)
            }
        },
    )
}

@Composable
private fun EditProfileDialog(
    initialFullName: String,
    initialEmail: String,
    initialPhone: String,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit,
) {
    val palette = LocalProfilePalette.current
    var fullName by remember(initialFullName) { mutableStateOf(initialFullName) }
    var email by remember(initialEmail) { mutableStateOf(initialEmail) }
    var phone by remember(initialPhone) { mutableStateOf(initialPhone) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.actionAccent,
        unfocusedBorderColor = palette.pillBorder,
        focusedLabelColor = palette.actionAccent,
        unfocusedLabelColor = palette.secondaryText,
        focusedTextColor = palette.primaryText,
        unfocusedTextColor = palette.primaryText,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (palette.isDark) CosmicCardSolid else palette.cardSurface,
        titleContentColor = palette.primaryText,
        title = { Text("Chỉnh sửa thông tin cá nhân", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Họ và tên") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter(Char::isDigit).take(15) },
                    label = { Text("Số điện thoại") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email liên hệ") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFDC2626),
                        fontSize = 12.sp,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(fullName, email, phone) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (palette.isDark) ChampagneMetallicStart else RoyalBlue,
                    contentColor = if (palette.isDark) TextOnChampagne else Color.White,
                ),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Lưu thay đổi", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.pillBorder),
            ) {
                Text("Hủy", color = palette.primaryText)
            }
        },
    )
}
