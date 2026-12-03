package com.urbank.app.ui.profile

import android.app.Activity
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TabletMac
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.urbank.app.UrBankApplication
import com.urbank.app.domain.util.CurrencyFormatter
import com.urbank.app.ui.auth.DeviceAuthenticationResult
import com.urbank.app.ui.auth.DeviceBiometricHelper
import kotlinx.coroutines.launch
import com.urbank.app.ui.theme.ChampagneMetallicStart
import com.urbank.app.ui.theme.ChampagneRose
import com.urbank.app.ui.theme.CosmicBorderSubtle
import com.urbank.app.ui.theme.CosmicCardSolid
import com.urbank.app.ui.theme.CosmicCardSurface
import com.urbank.app.ui.theme.CosmicControlBg
import com.urbank.app.ui.theme.CosmicNebulaBackground
import com.urbank.app.ui.theme.CosmicTopBar
import com.urbank.app.ui.theme.CosmicTwilightTop
import com.urbank.app.ui.theme.HairlineBorder
import com.urbank.app.ui.theme.IceMist
import com.urbank.app.ui.theme.PlatinumIce
import com.urbank.app.ui.theme.StellarCyan
import com.urbank.app.ui.theme.TextOnChampagne
import com.urbank.app.ui.theme.TextSecondaryDark
import com.urbank.app.ui.theme.ThemeMode
import com.urbank.app.ui.theme.cosmicSwitchColors

private val MidnightNavy = Color(0xFF0F172A)
private val RoyalBlue = Color(0xFF1E3A8A)
private val LightBackdrop = Color(0xFFF1F5F9)
private val LightBorder = Color(0xFFE2E8F0)

private data class ProfilePalette(
    val isDark: Boolean,
    val backdrop: Color,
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
    backdrop = LightBackdrop,
    cardSurface = Color.White,
    cardBorder = LightBorder,
    divider = Color(0xFFF1F5F9),
    primaryText = MidnightNavy,
    secondaryText = Color(0xFF64748B),
    sectionTitle = MidnightNavy,
    actionAccent = RoyalBlue,
    pillBorder = Color(0xFFCBD5E1),
    chipUnselectedBg = Color(0xFFF8FAFC),
    chipSelectedBg = Color(0xFFEFF6FF),
    switchOffTrack = Color(0xFFCBD5E1),
    logoutBg = Color(0xFFFEF2F2),
    logoutText = Color(0xFFDC2626),
)

private val DarkProfilePalette = ProfilePalette(
    isDark = true,
    backdrop = CosmicTwilightTop,
    cardSurface = CosmicCardSurface,
    cardBorder = CosmicBorderSubtle,
    divider = Color.White.copy(alpha = 0.07f),
    primaryText = Color.White,
    secondaryText = TextSecondaryDark,
    sectionTitle = Color.White,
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
        factory = (LocalContext.current.applicationContext as UrBankApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val coroutineScope = rememberCoroutineScope()
    var showFaceEkycDialog by remember { mutableStateOf(false) }
    var showAvatarSourceDialog by remember { mutableStateOf(false) }
    val view = LocalView.current
    val avatarBitmap by AvatarManager.avatarBitmap.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null && uiState.userId > 0L) {
            if (AvatarManager.saveAvatar(context, uri, uiState.userId)) {
                AvatarManager.getAvatarBytes(context, uiState.userId)?.let(viewModel::uploadAvatarToCloud)
            }
        }
    }
    val cameraAvatarLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        if (bitmap != null && uiState.userId > 0L) {
            if (AvatarManager.saveAvatarBitmap(context, bitmap, uiState.userId)) {
                AvatarManager.getAvatarBytes(context, uiState.userId)?.let(viewModel::uploadAvatarToCloud)
            }
        }
    }

    val isDark = when (uiState.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val palette = if (isDark) DarkProfilePalette else LightProfilePalette

    if (!view.isInEditMode) {
        DisposableEffect(isDark) {
            val window = (view.context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            controller?.isAppearanceLightStatusBars = !isDark
            onDispose {}
        }
    }

    LaunchedEffect(uiState.userId) {
        if (uiState.userId > 0L) {
            AvatarManager.loadAvatar(context, uiState.userId)
        }
    }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        val msg = uiState.successMessage ?: uiState.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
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
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item {
                        VipProfileCard(
                            uiState = uiState,
                            avatarBitmap = avatarBitmap,
                            onPickAvatar = { showAvatarSourceDialog = true },
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }

                    item {
                        AccountInfoCard(
                            uiState = uiState,
                            onEditProfile = viewModel::openEditProfileDialog,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }

                    item {
                        SecurityAuthCard(
                            uiState = uiState,
                            onChangePin = {
                                val helper = activity?.let { DeviceBiometricHelper(it) }
                                if (!uiState.isBiometricsEnabled || helper == null || !helper.canAuthenticate()) {
                                    viewModel.openChangePinDialog()
                                } else {
                                    coroutineScope.launch {
                                        when (
                                            helper.authenticate(
                                                title = "Xác thực đổi mã PIN Smart OTP",
                                                subtitle = "Xác thực vân tay hoặc khuôn mặt trước khi đổi PIN",
                                            )
                                        ) {
                                            DeviceAuthenticationResult.Authenticated,
                                            is DeviceAuthenticationResult.Unavailable -> viewModel.openChangePinDialog()
                                            else -> android.widget.Toast.makeText(
                                                context,
                                                "Cần xác thực sinh trắc học để đổi mã PIN.",
                                                android.widget.Toast.LENGTH_SHORT,
                                            ).show()
                                        }
                                    }
                                }
                            },
                            onToggleBiometrics = viewModel::toggleBiometrics,
                            onChangePassword = viewModel::openChangePasswordDialog,
                            onContactOfficer = viewModel::openContactOfficerDialog,
                            onOpenSupportRequests = viewModel::openSupportRequestsDialog,
                            onOpenFaceScan = { showFaceEkycDialog = true },
                            onOpenLimit = {
                                val helper = activity?.let { DeviceBiometricHelper(it) }
                                if (!uiState.isBiometricsEnabled || helper == null || !helper.canAuthenticate()) {
                                    viewModel.openLimitDialog()
                                } else {
                                    coroutineScope.launch {
                                        when (
                                            helper.authenticate(
                                                title = "Xác thực yêu cầu đổi hạn mức",
                                                subtitle = "Xác thực trước khi gửi yêu cầu thay đổi hạn mức ngày",
                                            )
                                        ) {
                                            DeviceAuthenticationResult.Authenticated,
                                            is DeviceAuthenticationResult.Unavailable -> viewModel.openLimitDialog()
                                            else -> android.widget.Toast.makeText(
                                                context,
                                                "Cần xác thực sinh trắc học để gửi yêu cầu hạn mức.",
                                                android.widget.Toast.LENGTH_SHORT,
                                            ).show()
                                        }
                                    }
                                }
                            },
                            onTogglePrivacy = viewModel::togglePrivacyMode,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }

                    item {
                        ThemeSettingsCard(
                            selectedMode = uiState.themeMode,
                            onSelectMode = viewModel::setThemeMode,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }

                    item {
                        val displayDevices = if (uiState.trustedDevices.isEmpty()) {
                            listOf(
                                TrustedDevice(
                                    id = "current-fallback",
                                    deviceName = "Thiết bị hiện tại",
                                    osInfo = "Đang hoạt động",
                                    lastActive = "Đang hoạt động",
                                    isCurrent = true,
                                ),
                            )
                        } else {
                            uiState.trustedDevices
                        }
                        LuxuryWhiteSectionCard(
                            title = "Thiết bị đăng nhập (${displayDevices.size})",
                            modifier = Modifier.padding(horizontal = 16.dp),
                        ) {
                            displayDevices.forEachIndexed { index, device ->
                                TrustedDeviceRow(
                                    device = device,
                                    onRemove = { viewModel.removeTrustedDevice(device.id) },
                                )
                                if (index < displayDevices.size - 1) {
                                    HorizontalDivider(color = palette.divider, thickness = 1.dp)
                                }
                            }
                        }
                    }

                    item {
                        LuxuryWhiteSectionCard(
                            title = "Hỗ trợ & Thông tin",
                            modifier = Modifier.padding(horizontal = 16.dp),
                        ) {
                            AccountInfoRow(label = "Hotline 24/7", value = "1900 8888 (Miễn phí)")
                            HorizontalDivider(color = palette.divider, thickness = 1.dp)
                            AccountInfoRow(label = "Phiên bản ứng dụng", value = "v2.5.0 UrBank Edition")
                        }
                    }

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

        if (showFaceEkycDialog) {
            com.urbank.app.ui.common.FaceVerificationDialog(
                amountText = "Xác thực gương mặt",
                isVerifying = false,
                reasonText = "Mở camera để cập nhật thông tin gương mặt theo quy định của nhà nước.",
                enrollMode = true,
                onConfirmScan = {
                    showFaceEkycDialog = false
                    android.widget.Toast.makeText(
                        context,
                        "Quét gương mặt thành công!",
                        android.widget.Toast.LENGTH_SHORT,
                    ).show()
                },
                onDismiss = { showFaceEkycDialog = false },
            )
        }

        if (uiState.showDisableBiometricConfirmDialog) {
            AlertDialog(
                onDismissRequest = viewModel::dismissDisableBiometricDialog,
                containerColor = if (palette.isDark) CosmicCardSolid else palette.cardSurface,
                titleContentColor = palette.primaryText,
                textContentColor = palette.secondaryText,
                title = { Text("Tắt sinh trắc học thiết bị?", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "Tắt đăng nhập & xác thực nhanh bằng Vân tay / Face ID cài trên thiết bị. Xác thực khuôn mặt bắt buộc của app cho giao dịch trên 10.000.000 đ vẫn luôn được áp dụng.",
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.confirmDisableBiometrics(context) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Đồng ý tắt", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = viewModel::dismissDisableBiometricDialog,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, palette.pillBorder),
                    ) {
                        Text("Giữ lại", color = palette.primaryText)
                    }
                },
            )
        }

        if (uiState.showChangePasswordDialog) {
            ChangeAccountPasswordDialog(
                errorMessage = uiState.errorMessage,
                onDismiss = viewModel::dismissChangePasswordDialog,
                onSwitchToContactOfficer = {
                    viewModel.dismissChangePasswordDialog()
                    viewModel.openContactOfficerDialog()
                },
                onConfirm = viewModel::changeAccountPassword,
            )
        }

        if (uiState.showContactOfficerDialog) {
            ContactOfficerProfileDialog(
                errorMessage = uiState.errorMessage,
                onDismiss = viewModel::dismissContactOfficerDialog,
                onConfirm = viewModel::submitSupportRequest,
            )
        }

        if (uiState.showSupportRequestsDialog) {
            SubmittedSupportRequestsDialog(
                requests = uiState.supportRequests,
                onDismiss = viewModel::dismissSupportRequestsDialog,
            )
        }

        if (showAvatarSourceDialog) {
            AlertDialog(
                onDismissRequest = { showAvatarSourceDialog = false },
                containerColor = if (palette.isDark) CosmicCardSolid else palette.cardSurface,
                titleContentColor = palette.primaryText,
                textContentColor = palette.secondaryText,
                title = { Text("Chọn ảnh đại diện", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                showAvatarSourceDialog = false
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Chọn từ Thư viện ảnh")
                        }
                        OutlinedButton(
                            onClick = {
                                showAvatarSourceDialog = false
                                cameraAvatarLauncher.launch(null)
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, palette.pillBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Chụp ảnh bằng Máy ảnh", color = palette.primaryText)
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showAvatarSourceDialog = false }) {
                        Text("Đóng", color = palette.secondaryText)
                    }
                },
            )
        }

        if (uiState.showLogoutConfirmDialog) {
            AlertDialog(
                onDismissRequest = viewModel::dismissLogoutDialog,
                containerColor = if (palette.isDark) CosmicCardSolid else palette.cardSurface,
                titleContentColor = palette.primaryText,
                textContentColor = palette.secondaryText,
                title = { Text("Xác nhận đăng xuất", fontWeight = FontWeight.Bold) },
                text = { Text("Bạn có chắc chắn muốn đăng xuất khỏi ứng dụng UrBank?") },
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
fun ProfileSecurityTopBar(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalProfilePalette.current
    if (palette.isDark) {
        CosmicTopBar(
            title = "Hồ sơ & Bảo mật",
            subtitle = "Tài khoản Private Wealth",
            onBack = onBack,
            modifier = modifier,
        )
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            color = LightBackdrop,
            shadowElevation = 0.dp,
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
                    color = Color.White,
                    border = BorderStroke(1.dp, LightBorder),
                    modifier = Modifier.size(38.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Quay lại",
                            tint = MidnightNavy,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column {
                    Text(
                        text = "Hồ sơ & Bảo mật",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MidnightNavy,
                    )
                    Text(
                        text = "Tài khoản Private Wealth",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.secondaryText,
                    )
                }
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
        listOf(Color(0xFF0A142D), Color(0xFF132550), Color(0xFF1B3573))
    } else {
        listOf(Color(0xFF09132C), Color(0xFF132654), Color(0xFF1E3A8A))
    }
    val cardBorder = if (palette.isDark) {
        BorderStroke(1.dp, HairlineBorder)
    } else {
        BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.24f))
    }

    Card(
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = cardBorder,
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (palette.isDark) {
                    Modifier
                } else {
                    Modifier.shadow(
                        elevation = 10.dp,
                        shape = cardShape,
                        ambientColor = RoyalBlue.copy(alpha = 0.16f),
                        spotColor = RoyalBlue.copy(alpha = 0.18f),
                    )
                },
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = cardBgColors,
                        start = Offset(0f, 0f),
                        end = Offset(1100f, 700f),
                    ),
                ),
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF38BDF8).copy(alpha = 0.16f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.90f, size.height * 0.12f),
                        radius = size.width * 0.52f,
                    ),
                    center = Offset(size.width * 0.90f, size.height * 0.12f),
                    radius = size.width * 0.52f,
                )
                val upperArc = Path().apply {
                    moveTo(size.width * 0.22f, size.height)
                    cubicTo(
                        size.width * 0.45f,
                        size.height * 0.52f,
                        size.width * 0.72f,
                        size.height * 0.68f,
                        size.width,
                        size.height * 0.22f,
                    )
                }
                drawPath(
                    path = upperArc,
                    color = Color(0xFF7DD3FC).copy(alpha = 0.09f),
                    style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
                )
                val subtleWave = Path().apply {
                    moveTo(0f, size.height * 0.78f)
                    cubicTo(
                        size.width * 0.34f,
                        size.height * 0.58f,
                        size.width * 0.68f,
                        size.height * 0.96f,
                        size.width,
                        size.height * 0.62f,
                    )
                }
                drawPath(
                    path = subtleWave,
                    color = Color.White.copy(alpha = 0.055f),
                    style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        contentAlignment = Alignment.BottomEnd,
                        modifier = Modifier
                            .size(72.dp)
                            .clickable(onClick = onPickAvatar),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(68.dp)
                                .align(Alignment.Center)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.55f),
                                            Color(0xFF7DD3FC).copy(alpha = 0.45f),
                                        ),
                                    ),
                                )
                                .padding(1.5.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF172D5C), Color(0xFF0D1836)),
                                    ),
                                ),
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
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PlatinumIce,
                                )
                            }
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0B142E))
                                .border(1.dp, IceMist.copy(alpha = 0.72f), CircleShape),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = "Đổi ảnh đại diện",
                                tint = IceMist,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "URBANK PRIVATE WEALTH",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.1.sp,
                            color = Color(0xFF93C5FD),
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = uiState.fullName.ifBlank { "Phạm Minh Quân" },
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.14f),
                                            Color(0xFF38BDF8).copy(alpha = 0.18f),
                                        ),
                                    ),
                                )
                                .border(0.9.dp, IceMist.copy(alpha = 0.45f), CircleShape)
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Diamond,
                                    contentDescription = null,
                                    tint = IceMist,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = uiState.membershipTier.replace("👑", "").trim().uppercase(),
                                    fontSize = 11.sp,
                                    letterSpacing = 0.7.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF0F9FF),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.10f), thickness = 1.dp)
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF0284C7).copy(alpha = 0.24f),
                        border = BorderStroke(0.8.dp, StellarCyan.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = Color(0xFF7DD3FC),
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "eKYC Cấp độ 2",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFE0F2FE),
                            )
                        }
                    }
                    Text(
                        text = "Xác thực sinh trắc học",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFCBD5E1),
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
    var showFullCccd by remember { mutableStateOf(false) }
    val hasCccd = uiState.cccd.isNotBlank()
    val cccdDisplay = when {
        !hasCccd -> "Chưa cập nhật"
        showFullCccd -> uiState.cccd
        else -> uiState.idNumberMasked.ifBlank { uiState.cccd.take(6) + "******" }
    }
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
            value = uiState.email.ifBlank { "Chưa cập nhật" },
        )
        HorizontalDivider(color = palette.divider, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "CCCD định danh",
                fontSize = 13.sp,
                color = palette.secondaryText,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = cccdDisplay,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (hasCccd) {
                    IconButton(
                        onClick = { showFullCccd = !showFullCccd },
                        modifier = Modifier.size(30.dp),
                    ) {
                        Icon(
                            imageVector = if (showFullCccd) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (showFullCccd) "Ẩn số CCCD" else "Hiển thị đầy đủ số CCCD",
                            tint = palette.actionAccent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = palette.divider, thickness = 1.dp)
        AccountInfoRow(
            label = "Ngày sinh",
            value = uiState.dateOfBirth.ifBlank { "Chưa cập nhật" },
        )

        Spacer(Modifier.height(14.dp))

        if (uiState.role == com.urbank.app.domain.model.Role.OFFICER) {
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
        } else {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.chipUnselectedBg,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Thông tin cá nhân được bảo vệ. Vui lòng liên hệ nhân viên ngân hàng (Officer) khi cần thay đổi.",
                    fontSize = 12.sp,
                    color = palette.secondaryText,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
    }
}

@Composable
fun SecurityAuthCard(
    uiState: ProfileUiState,
    onChangePin: () -> Unit,
    onToggleBiometrics: (Boolean) -> Unit,
    onChangePassword: () -> Unit = {},
    onContactOfficer: () -> Unit = {},
    onOpenSupportRequests: () -> Unit = {},
    onOpenFaceScan: () -> Unit = {},
    onOpenLimit: () -> Unit,
    onTogglePrivacy: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalProfilePalette.current
    val unifiedIconBg = if (palette.isDark) CosmicControlBg.copy(alpha = 0.75f) else Color(0xFFEFF6FF)
    val unifiedIconTint = if (palette.isDark) PlatinumIce else RoyalBlue
    LuxuryWhiteSectionCard(
        title = "Trung tâm Bảo mật & Xác thực",
        modifier = modifier,
    ) {
        SecurityActionRow(
            icon = Icons.Rounded.Lock,
            iconBg = unifiedIconBg,
            iconTint = unifiedIconTint,
            title = "Đổi mật khẩu tài khoản",
            subtitle = "Thay đổi mật khẩu đăng nhập tài khoản",
            actionText = "Đổi MK",
            onClick = onChangePassword,
        )
        HorizontalDivider(color = palette.divider, thickness = 1.dp)

        SecurityActionRow(
            icon = Icons.Rounded.Edit,
            iconBg = unifiedIconBg,
            iconTint = unifiedIconTint,
            title = "Liên hệ Officer hỗ trợ",
            subtitle = "Gửi yêu cầu mở khóa, cấp lại MK hoặc cập nhật thông tin",
            actionText = "Liên hệ",
            onClick = onContactOfficer,
        )
        HorizontalDivider(color = palette.divider, thickness = 1.dp)

        SecurityActionRow(
            icon = Icons.Rounded.VerifiedUser,
            iconBg = unifiedIconBg,
            iconTint = unifiedIconTint,
            title = "Yêu cầu hỗ trợ đã gửi (${uiState.supportRequests.size})",
            subtitle = "Theo dõi trạng thái xử lý & phản hồi từ Officer",
            actionText = "Xem",
            onClick = onOpenSupportRequests,
        )
        HorizontalDivider(color = palette.divider, thickness = 1.dp)

        SecurityActionRow(
            icon = Icons.Rounded.Lock,
            iconBg = unifiedIconBg,
            iconTint = unifiedIconTint,
            title = "Mã PIN Smart OTP (6 số)",
            subtitle = "Xác thực duyệt giao dịch tài chính",
            actionText = "Đổi PIN",
            onClick = onChangePin,
        )
        HorizontalDivider(color = palette.divider, thickness = 1.dp)

        SecuritySwitchRow(
            icon = Icons.Rounded.Fingerprint,
            iconBg = unifiedIconBg,
            iconTint = unifiedIconTint,
            title = "Sinh trắc học thiết bị (Vân tay / Face ID)",
            subtitle = "Dùng khóa sinh trắc học của máy; khác với quét mặt >10tr bắt buộc",
            checked = uiState.isBiometricsEnabled,
            onCheckedChange = onToggleBiometrics,
        )
        HorizontalDivider(color = palette.divider, thickness = 1.dp)

        SecurityActionRow(
            icon = Icons.Rounded.Face,
            iconBg = unifiedIconBg,
            iconTint = unifiedIconTint,
            title = "Quét gương mặt & Cập nhật thông tin",
            subtitle = "Mở camera quét gương mặt theo quy định của nhà nước",
            actionText = "Quét mặt",
            onClick = onOpenFaceScan,
        )
        HorizontalDivider(color = palette.divider, thickness = 1.dp)

        if (uiState.role == com.urbank.app.domain.model.Role.OFFICER) {
            val cloudApp = LocalContext.current.applicationContext as com.urbank.app.UrBankApplication
            val cloudStatus by cloudApp.container.cloudSyncService.status.collectAsStateWithLifecycle()
            SecurityActionRow(
                icon = Icons.Rounded.VerifiedUser,
                iconBg = unifiedIconBg,
                iconTint = unifiedIconTint,
                title = "Đồng bộ Cloud (Google Firebase)",
                subtitle = if (cloudStatus.isFirebaseConfigured) {
                    "Đã kết nối Firestore" + (cloudStatus.lastSyncedAt?.let { " • Đồng bộ $it" } ?: "")
                } else {
                    "Offline-First Room SQLite • Chờ google-services.json"
                },
                actionText = if (cloudStatus.isFirebaseConfigured) "Đã bật" else "Cấu hình",
                onClick = {
                    val msg = if (cloudStatus.isFirebaseConfigured) {
                        "Firebase Auth, Cloud Firestore & Storage đang hoạt động."
                    } else {
                        "Thêm file google-services.json vào app/ để kích hoạt đồng bộ Google Firebase."
                    }
                    android.widget.Toast.makeText(cloudApp, msg, android.widget.Toast.LENGTH_LONG).show()
                },
            )
            HorizontalDivider(color = palette.divider, thickness = 1.dp)
        }

        val pendingReq = uiState.pendingLimitRequest
        val limitSubtitle = buildString {
            append(CurrencyFormatter.formatVnd(uiState.dailyTransferLimit))
            if (pendingReq != null) {
                append(" • Đang chờ Officer duyệt đổi sang ")
                append(CurrencyFormatter.formatVnd(pendingReq.requestedDailyTransferLimit))
            }
        }
        SecurityActionRow(
            icon = Icons.Rounded.Speed,
            iconBg = unifiedIconBg,
            iconTint = unifiedIconTint,
            title = "Hạn mức chuyển khoản / ngày",
            subtitle = limitSubtitle,
            subtitleTabular = true,
            actionText = if (pendingReq != null) "Chờ duyệt" else "Đổi hạn mức",
            onClick = onOpenLimit,
        )
        HorizontalDivider(color = palette.divider, thickness = 1.dp)

        SecuritySwitchRow(
            icon = Icons.Rounded.VisibilityOff,
            iconBg = unifiedIconBg,
            iconTint = unifiedIconTint,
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
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (palette.isDark) {
                    Modifier
                } else {
                    Modifier.shadow(
                        elevation = 3.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = MidnightNavy.copy(alpha = 0.05f),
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
                    checkedTrackColor = RoyalBlue,
                    checkedBorderColor = RoyalBlue,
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
                            color = if (palette.isDark) Color(0xFF0284C7).copy(alpha = 0.22f) else Color(0xFFEFF6FF),
                            border = BorderStroke(
                                0.8.dp,
                                if (palette.isDark) StellarCyan.copy(alpha = 0.45f) else RoyalBlue.copy(alpha = 0.25f),
                            ),
                        ) {
                            Text(
                                text = "Thiết bị này",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (palette.isDark) Color(0xFFE0F2FE) else RoyalBlue,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = device.lastActive,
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
        2_000_000_000L to "2 tỷ ₫ (Ur-Priority Diamond)",
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (palette.isDark) CosmicCardSolid else palette.cardSurface,
        titleContentColor = palette.primaryText,
        title = { Text("Yêu cầu đổi hạn mức chuyển khoản", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Giao dịch trên 10.000.000 đ sẽ yêu cầu quét gương mặt theo quy định của nhà nước. Yêu cầu đổi hạn mức giới hạn 1 lần mỗi 24 giờ và cần Officer duyệt.",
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
                    onValueChange = { phone = it.filter(Char::isDigit).take(10) },
                    label = { Text("Số điện thoại (đủ 10 số)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email liên hệ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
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

@Composable
private fun ChangeAccountPasswordDialog(
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSwitchToContactOfficer: () -> Unit,
    onConfirm: (
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
    ) -> Unit,
) {
    val palette = LocalProfilePalette.current
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showCurrent by remember { mutableStateOf(false) }
    var showNew by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }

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
        title = { Text("Đổi mật khẩu tài khoản", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Vui lòng nhập mật khẩu cũ, mật khẩu mới và xác nhận lại mật khẩu mới.",
                    color = palette.secondaryText,
                    fontSize = 12.sp,
                )
                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = { currentPassword = it },
                    label = { Text("Mật khẩu cũ") },
                    visualTransformation = if (showCurrent) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showCurrent = !showCurrent }) {
                            Icon(
                                imageVector = if (showCurrent) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = palette.secondaryText,
                            )
                        }
                    },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("Mật khẩu mới (>= 6 ký tự)") },
                    visualTransformation = if (showNew) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showNew = !showNew }) {
                            Icon(
                                imageVector = if (showNew) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = palette.secondaryText,
                            )
                        }
                    },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Xác nhận lại mật khẩu mới") },
                    visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showConfirm = !showConfirm }) {
                            Icon(
                                imageVector = if (showConfirm) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = palette.secondaryText,
                            )
                        }
                    },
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
                    OutlinedButton(
                        onClick = onSwitchToContactOfficer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, palette.pillBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Liên hệ Officer hỗ trợ", color = palette.actionAccent, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(currentPassword, newPassword, confirmPassword) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (palette.isDark) ChampagneMetallicStart else RoyalBlue,
                    contentColor = if (palette.isDark) TextOnChampagne else Color.White,
                ),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Đổi mật khẩu", fontWeight = FontWeight.Bold)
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
private fun ContactOfficerProfileDialog(
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: (requestType: String, message: String) -> Unit,
) {
    val palette = LocalProfilePalette.current
    var requestType by remember { mutableStateOf("GENERAL_SUPPORT") }
    var message by remember { mutableStateOf("") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.actionAccent,
        unfocusedBorderColor = palette.pillBorder,
        focusedLabelColor = palette.actionAccent,
        unfocusedLabelColor = palette.secondaryText,
        focusedTextColor = palette.primaryText,
        unfocusedTextColor = palette.primaryText,
    )

    val requestTypes = listOf(
        "FORGOT_PASSWORD" to "Cấp lại mật khẩu",
        "UNLOCK_ACCOUNT" to "Mở khóa tài khoản",
        "GENERAL_SUPPORT" to "Cập nhật hồ sơ / Hỗ trợ khác",
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (palette.isDark) CosmicCardSolid else palette.cardSurface,
        titleContentColor = palette.primaryText,
        title = { Text("Gửi yêu cầu lên Officer", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                requestTypes.forEach { (code, label) ->
                    FilterChip(
                        selected = requestType == code,
                        onClick = { requestType = code },
                        label = { Text(label) },
                    )
                }
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Nội dung yêu cầu gửi Officer") },
                    placeholder = { Text("Nhập nội dung cần nhân viên ngân hàng xử lý...") },
                    minLines = 3,
                    maxLines = 5,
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
                onClick = { onConfirm(requestType, message) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (palette.isDark) ChampagneMetallicStart else RoyalBlue,
                    contentColor = if (palette.isDark) TextOnChampagne else Color.White,
                ),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Gửi yêu cầu", fontWeight = FontWeight.Bold)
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
private fun SubmittedSupportRequestsDialog(
    requests: List<com.urbank.app.domain.model.OfficerSupportRequest>,
    onDismiss: () -> Unit,
) {
    val palette = LocalProfilePalette.current
    val fmt = remember { java.text.SimpleDateFormat("HH:mm dd/MM/yyyy", java.util.Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (palette.isDark) CosmicCardSolid else palette.cardSurface,
        titleContentColor = palette.primaryText,
        title = { Text("Yêu cầu hỗ trợ đã gửi", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (requests.isEmpty()) {
                    Text(
                        text = "Bạn chưa gửi yêu cầu hỗ trợ nào.",
                        color = palette.secondaryText,
                        fontSize = 13.sp,
                    )
                } else {
                    requests.forEach { req ->
                        val (statusText, statusColor) = when (req.status.uppercase()) {
                            "APPROVED" -> "Đã duyệt" to Color(0xFF059669)
                            "REJECTED" -> "Từ chối" to Color(0xFFDC2626)
                            else -> "Chờ xử lý" to Color(0xFFD97706)
                        }
                        val typeLabel = when (req.requestType) {
                            "FORGOT_PASSWORD" -> "Cấp lại mật khẩu"
                            "UNLOCK_ACCOUNT" -> "Mở khóa tài khoản"
                            else -> "Cập nhật hồ sơ / Hỗ trợ khác"
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.chipUnselectedBg,
                            border = BorderStroke(1.dp, palette.pillBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = typeLabel,
                                        color = palette.primaryText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                    )
                                    Text(
                                        text = statusText,
                                        color = statusColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                    )
                                }
                                Text(
                                    text = req.message,
                                    color = palette.secondaryText,
                                    fontSize = 12.sp,
                                )
                                Text(
                                    text = "Gửi lúc: ${fmt.format(java.util.Date(req.createdAt))}",
                                    color = palette.secondaryText,
                                    fontSize = 11.sp,
                                )
                                req.officerReply?.takeIf { it.isNotBlank() }?.let { reply ->
                                    Text(
                                        text = "Phản hồi: $reply",
                                        color = palette.actionAccent,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Đóng")
            }
        },
    )
}
