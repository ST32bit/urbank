package com.mebanking.app.ui.profile

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.theme.ForestDark
import com.mebanking.app.ui.theme.ForestPrimary
import com.mebanking.app.ui.theme.MintLight
import com.mebanking.app.ui.theme.MintNeon
import com.mebanking.app.ui.theme.ThemeMode
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

@OptIn(ExperimentalMaterial3Api::class)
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
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val avatarBitmap by AvatarManager.avatarBitmap.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        AvatarManager.loadAvatar(context)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            val saved = AvatarManager.saveAvatar(context, uri)
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    if (saved) "Đã cập nhật ảnh đại diện!" else "Không thể đọc ảnh đã chọn.",
                )
            }
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissMessages()
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissMessages()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Hồ sơ & Bảo mật",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ForestPrimary,
                ),
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Hero Card: Thông tin người dùng & Định danh eKYC
            item {
                ProfileHeroCard(
                    uiState = uiState,
                    avatarBitmap = avatarBitmap,
                    onPickAvatar = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                )
            }

            // 2. Nhóm: Thông tin liên hệ & Tài khoản
            item {
                SectionCard(title = "Thông tin tài khoản") {
                    ProfileInfoRow(label = "Tên đăng nhập", value = "@${uiState.username}")
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                    ProfileInfoRow(label = "Số điện thoại", value = uiState.phone)
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                    ProfileInfoRow(label = "Email liên hệ", value = uiState.email)
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                    ProfileInfoRow(label = "CCCD định danh", value = uiState.idNumberMasked)
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = viewModel::openEditProfileDialog,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Chỉnh sửa thông tin cá nhân", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // 3. Nhóm: Trung tâm Bảo mật & Giao dịch
            item {
                SectionCard(title = "Trung tâm Bảo mật & Xác thực") {
                    // Đổi mã Smart OTP
                    SettingActionRow(
                        icon = Icons.Rounded.Lock,
                        iconTint = Color(0xFFF59E0B),
                        title = "Mã PIN Smart OTP (6 số)",
                        subtitle = "Xác thực duyệt giao dịch tài chính",
                        actionText = "Đổi PIN",
                        onClick = viewModel::openChangePinDialog,
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    // Bật/tắt sinh trắc học
                    SettingSwitchRow(
                        icon = Icons.Rounded.Fingerprint,
                        iconTint = Color(0xFF10B981),
                        title = "Sinh trắc học Face ID / Vân tay",
                        subtitle = "Đăng nhập và xác thực không cần nhập mật khẩu",
                        checked = uiState.isBiometricsEnabled,
                        onCheckedChange = viewModel::toggleBiometrics,
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    // Cài đặt hạn mức giao dịch
                    SettingActionRow(
                        icon = Icons.Rounded.Speed,
                        iconTint = Color(0xFF3B82F6),
                        title = "Hạn mức chuyển khoản / ngày",
                        subtitle = CurrencyFormatter.formatVnd(uiState.dailyTransferLimit),
                        actionText = "Cài đặt",
                        onClick = viewModel::openLimitDialog,
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    // Chế độ riêng tư
                    SettingSwitchRow(
                        icon = Icons.Rounded.VisibilityOff,
                        iconTint = Color(0xFF8B5CF6),
                        title = "Chế độ riêng tư (Privacy Shield)",
                        subtitle = "Tự động che số dư tài khoản khi mở ứng dụng",
                        checked = uiState.isPrivacyModeEnabled,
                        onCheckedChange = viewModel::togglePrivacyMode,
                    )
                }
            }

            // 4. Nhóm: Cài đặt Diện mạo & Giao diện (Theme Engine)
            item {
                SectionCard(title = "Cài đặt Diện mạo & Giao diện") {
                    Text(
                        text = "Chế độ hiển thị ứng dụng",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Chọn giao diện sáng/tối hoặc đồng bộ tự động theo cài đặt hệ điều hành:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            val isSelected = uiState.themeMode == mode
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { viewModel.setThemeMode(mode) },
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
                                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = mode.displayName,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Nhóm: Thiết bị tin cậy
            item {
                SectionCard(title = "Thiết bị đăng nhập (${uiState.trustedDevices.size})") {
                    uiState.trustedDevices.forEachIndexed { index, device ->
                        TrustedDeviceRow(
                            device = device,
                            onRemove = { viewModel.removeTrustedDevice(device.id) },
                        )
                        if (index < uiState.trustedDevices.size - 1) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                }
            }

            // 5. Nhóm: Hỗ trợ & Ứng dụng
            item {
                SectionCard(title = "Hỗ trợ & Thông tin") {
                    ProfileInfoRow(label = "Hotline 24/7", value = "1900 8888 (Miễn phí)")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    ProfileInfoRow(label = "Phiên bản ứng dụng", value = "v2.4.0 SwiftBank Edition")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    ProfileInfoRow(label = "Tiêu chuẩn bảo mật", value = "AES-256 & QĐ 2345/QĐ-NHNN")
                }
            }

            // 6. Nút Đăng xuất an toàn
            item {
                Button(
                    onClick = viewModel::openLogoutDialog,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFEE2E2),
                        contentColor = Color(0xFFDC2626),
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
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
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Dialog Đổi mã PIN Smart OTP
    if (uiState.showChangePinDialog) {
        ChangePinDialog(
            onDismiss = viewModel::dismissChangePinDialog,
            onSubmit = viewModel::changeSmartOtpPin,
        )
    }

    // Dialog Cài đặt hạn mức ngày
    if (uiState.showLimitDialog) {
        DailyLimitDialog(
            currentLimit = uiState.dailyTransferLimit,
            onDismiss = viewModel::dismissLimitDialog,
            onSelectLimit = viewModel::updateDailyLimit,
        )
    }

    // Dialog Xác nhận đăng xuất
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
            title = { Text("Xác nhận đăng xuất", fontWeight = FontWeight.Bold) },
            text = { Text("Bạn có chắc chắn muốn đăng xuất khỏi ứng dụng MEbanking?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.dismissLogoutDialog()
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                ) {
                    Text("Đăng xuất", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = viewModel::dismissLogoutDialog) {
                    Text("Hủy")
                }
            },
        )
    }
}

@Composable
private fun ProfileHeroCard(
    uiState: ProfileUiState,
    avatarBitmap: Bitmap?,
    onPickAvatar: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.linearGradient(
                        listOf(ForestPrimary, ForestDark),
                    ),
                )
                .padding(20.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                // Avatar with Neon border + Camera upload badge
                Box(
                    contentAlignment = Alignment.BottomEnd,
                    modifier = Modifier
                        .size(84.dp)
                        .clickable(onClick = onPickAvatar),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(80.dp)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f))
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(MintNeon),
                    ) {
                        if (avatarBitmap != null) {
                            Image(
                                bitmap = avatarBitmap.asImageBitmap(),
                                contentDescription = "Ảnh đại diện",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            val initial = uiState.fullName.trim().split(" ").lastOrNull()?.take(1) ?: "U"
                            Text(
                                text = initial,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ForestDark,
                            )
                        }
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(ForestPrimary)
                            .border(1.5.dp, Color.White, CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = "Đổi ảnh đại diện",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = uiState.fullName.ifBlank { "Khách hàng MEbanking" },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )

                Spacer(Modifier.height(8.dp))

                // Membership Badge — Luxury Diamond Gold Pill
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFFF59E0B).copy(alpha = 0.22f),
                                    Color(0xFFFBBF24).copy(alpha = 0.12f),
                                ),
                            ),
                        )
                        .border(0.8.dp, Color(0xFFFCD34D).copy(alpha = 0.65f), CircleShape)
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Diamond,
                            contentDescription = null,
                            tint = Color(0xFFFCD34D),
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = uiState.membershipTier.replace("👑", "").trim().uppercase(),
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFEF3C7),
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // eKYC verified subtle status line (no heavy gray box)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF34D399),
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "eKYC Cấp độ 2 • QĐ 2345/QĐ-NHNN",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp),
            )
            content()
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun SettingActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    actionText: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = iconTint.copy(alpha = 0.13f),
                border = BorderStroke(0.8.dp, iconTint.copy(alpha = 0.28f)),
                modifier = Modifier.size(38.dp),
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
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        TextButton(onClick = onClick) {
            Text(actionText, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = iconTint.copy(alpha = 0.13f),
                border = BorderStroke(0.8.dp, iconTint.copy(alpha = 0.28f)),
                modifier = Modifier.size(38.dp),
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
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MintNeon,
            ),
        )
    }
}

@Composable
private fun TrustedDeviceRow(
    device: TrustedDevice,
    onRemove: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    val isTablet = device.deviceName.contains("iPad", ignoreCase = true) ||
                        device.deviceName.contains("Tablet", ignoreCase = true)
                    Icon(
                        imageVector = if (isTablet) Icons.Rounded.TabletMac else Icons.Rounded.PhoneAndroid,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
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
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (device.isCurrent) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MintNeon.copy(alpha = 0.14f),
                            border = BorderStroke(0.8.dp, MintNeon.copy(alpha = 0.45f)),
                        ) {
                            Text(
                                text = "Thiết bị này",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MintNeon,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = "${device.osInfo} • ${device.lastActive}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (!device.isCurrent) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.10f),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onRemove),
            ) {
                Text(
                    text = "Gỡ bỏ",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
    onDismiss: () -> Unit,
    onSubmit: (oldPin: String, newPin: String, confirmPin: String) -> Unit,
) {
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Đổi mã PIN Smart OTP", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Mã PIN gồm đúng 6 chữ số dùng để xác thực nhanh chuyển khoản và giao dịch.",
                    fontSize = 13.sp,
                    color = Color(0xFF64748B),
                )
                OutlinedTextField(
                    value = oldPin,
                    onValueChange = { if (it.length <= 6) oldPin = it },
                    label = { Text("Mã PIN hiện tại") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 6) newPin = it },
                    label = { Text("Mã PIN mới (6 chữ số)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { if (it.length <= 6) confirmPin = it },
                    label = { Text("Xác nhận mã PIN mới") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(oldPin, newPin, confirmPin) },
                enabled = oldPin.isNotEmpty() && newPin.length == 6 && confirmPin.length == 6,
                colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
            ) {
                Text("Lưu PIN mới")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Hủy")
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
    val limits = listOf(
        50_000_000L to "50 triệu ₫ (Cơ bản)",
        100_000_000L to "100 triệu ₫ (Tiêu chuẩn)",
        300_000_000L to "300 triệu ₫ (Nâng cao)",
        500_000_000L to "500 triệu ₫ (Doanh nhân)",
        2_000_000_000L to "2 tỷ ₫ (ME-Priority Diamond)",
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cài đặt hạn mức giao dịch / ngày", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Giao dịch trên 10 triệu đồng hoặc tổng ngày trên 20 triệu đồng sẽ yêu cầu sinh trắc học khuôn mặt theo QĐ 2345/QĐ-NHNN.",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                )
                Spacer(Modifier.height(4.dp))
                limits.forEach { (limit, label) ->
                    val isSelected = limit == currentLimit
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) Color(0xFFE0E7FF) else Color(0xFFF8FAFC),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) MintNeon else Color(0xFFE2E8F0),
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
                                color = if (isSelected) ForestPrimary else Color(0xFF0F172A),
                            )
                            if (isSelected) {
                                Text("✓", color = ForestPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
            ) {
                Text("Đóng")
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
    var fullName by remember(initialFullName) { mutableStateOf(initialFullName) }
    var email by remember(initialEmail) { mutableStateOf(initialEmail) }
    var phone by remember(initialPhone) { mutableStateOf(initialPhone) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chỉnh sửa thông tin cá nhân", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Họ và tên") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter(Char::isDigit).take(15) },
                    label = { Text("Số điện thoại") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email liên hệ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(fullName, email, phone) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestPrimary,
                    contentColor = Color.White,
                ),
            ) {
                Text("Lưu thay đổi", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Hủy")
            }
        },
    )
}
