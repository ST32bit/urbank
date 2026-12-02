package com.urbank.app.ui.auth

import android.app.Activity
import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.urbank.app.UrBankApplication
import com.urbank.app.data.local.security.PasswordHasher
import com.urbank.app.ui.profile.AvatarManager
import com.urbank.app.ui.theme.UrBankTheme
import com.urbank.app.ui.theme.ThemeManager
import com.urbank.app.ui.theme.ThemeMode
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ── Royal Sapphire & White (Light Mode) / Universe Sapphire & Ice (Dark Mode) ──
private val CosmicBgTop = Color(0xFF060B19)
private val CosmicBgBottom = Color(0xFF0C1631)
private val CosmicNebulaMist = Color(0xFF1D4ED8)
private val SapphireAccent = Color(0xFF38BDF8)
private val RoyalBluePrimary = Color(0xFF2563EB)
private val GalaxyBlue = Color(0xFF1E3A8A)
private val SkyBlueEnd = Color(0xFF0284C7)
private val NebulaCardBg = Color(0xFF111C38).copy(alpha = 0.88f)
private val NebulaInputBg = Color(0xFF0C1631).copy(alpha = 0.78f)
private val LogoGradStart = Color(0xFF0F172A)
private val LogoGradMid = Color(0xFF1E3A8A)
private val LogoGradEnd = Color(0xFF2563EB)

private val LightBgTop = Color(0xFFF8FAFC)
private val LightBgMid = Color(0xFFEFF6FF)
private val LightBgBottom = Color(0xFFFFFFFF)
private val LightInk = Color(0xFF0F172A)
private val LightMuted = Color(0xFF64748B)
private val LightInputBg = Color(0xFFF8FAFC)

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    sessionNotice: String? = null,
    onClearSessionNotice: () -> Unit = {},
    viewModel: LoginViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as UrBankApplication).container.viewModelFactory,
    ),
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val biometricHelper = remember(activity) { activity?.let { DeviceBiometricHelper(it) } }
    val coroutineScope = rememberCoroutineScope()
    var biometricNotice by remember { mutableStateOf<String?>(null) }

    val selectedRole = if (
        uiState.username.equals("officer1", ignoreCase = true) ||
        uiState.username.equals("admin1", ignoreCase = true)
    ) {
        "OFFICER"
    } else {
        "CUSTOMER"
    }

    val triggerBiometricLogin: () -> Unit = {
        biometricNotice = null
        val helper = biometricHelper
        if (helper != null && helper.canAuthenticate()) {
            coroutineScope.launch {
                when (val result = helper.authenticate(
                    title = "Đăng nhập sinh trắc học UrBank",
                    subtitle = "Quét vân tay hoặc Face ID để truy cập nhanh",
                )) {
                    DeviceAuthenticationResult.Authenticated -> {
                        viewModel.loginWithBiometrics(selectedRole)
                    }
                    is DeviceAuthenticationResult.Unavailable -> {
                        biometricNotice = "Thiết bị chưa bật hoặc chưa hỗ trợ sinh trắc học. Vui lòng đăng nhập bằng mật khẩu."
                    }
                    DeviceAuthenticationResult.Cancelled -> Unit
                    DeviceAuthenticationResult.TemporarilyLocked -> {
                        biometricNotice = "Sinh trắc học tạm khóa do thử quá nhiều lần. Vui lòng dùng mật khẩu."
                    }
                    is DeviceAuthenticationResult.Failed -> {
                        biometricNotice = result.reason.ifBlank { "Xác thực sinh trắc học chưa thành công" }
                    }
                }
            }
        } else {
            biometricNotice = "Thiết bị chưa cài đặt khóa sinh trắc học (vân tay/Face ID). Vui lòng nhập mật khẩu để đăng nhập."
        }
    }

    LoginContent(
        uiState = uiState,
        biometricNotice = biometricNotice ?: sessionNotice,
        onUsernameChanged = {
            biometricNotice = null
            onClearSessionNotice()
            viewModel.onUsernameChanged(it)
        },
        onPasswordChanged = {
            biometricNotice = null
            onClearSessionNotice()
            viewModel.onPasswordChanged(it)
        },
        onBiometricLogin = {
            onClearSessionNotice()
            triggerBiometricLogin()
        },
        onLogin = {
            biometricNotice = null
            onClearSessionNotice()
            viewModel.login()
        },
        modifier = modifier,
    )
}

@Composable
fun LoginContent(
    uiState: LoginUiState,
    onUsernameChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onLogin: () -> Unit,
    onBiometricLogin: () -> Unit = {},
    modifier: Modifier = Modifier,
    biometricNotice: String? = null,
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val appContext = androidx.compose.ui.platform.LocalContext.current.applicationContext
    val appContainer = (appContext as? com.urbank.app.UrBankApplication)?.container
    val authPrefs = remember(appContext) {
        appContext.getSharedPreferences("urbank_auth_prefs", android.content.Context.MODE_PRIVATE)
    }
    var localBioError by remember { mutableStateOf<String?>(null) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var showContactOfficerDialog by remember { mutableStateOf(false) }
    var contactDefaultType by remember { mutableStateOf("UNLOCK_ACCOUNT") }
    var contactDefaultMessage by remember { mutableStateOf("") }
    var authNoticeMessage by remember { mutableStateOf<String?>(null) }
    val bioScope = androidx.compose.runtime.rememberCoroutineScope()
    val currentThemeMode by ThemeManager.themeMode.collectAsState()
    val isDark = when (currentThemeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    LaunchedEffect(appContainer) {
        appContainer?.sessionManager?.sessionState?.collect { s ->
            if (s is com.urbank.app.domain.model.SessionState.Authenticated) {
                authPrefs.edit()
                    .putString("last_username_${s.user.role.name}", s.user.username)
                    .putString("last_username_ANY", s.user.username)
                    .apply()
            }
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        DisposableEffect(isDark) {
            val window = (view.context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            controller?.isAppearanceLightStatusBars = !isDark
            onDispose {}
        }
    }

    val primaryText = if (isDark) Color.White else LightInk
    val labelText = if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155)
    val secondaryText = if (isDark) Color(0xFF94A3B8) else LightMuted
    val displayedError = uiState.errorMessage ?: localBioError ?: biometricNotice

    CosmicNebulaScaffold(isDark = isDark, modifier = modifier) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Spacer(Modifier.height(10.dp))

                // 1. Cụm Logo Thương Hiệu
                BrandCrestHeader(isDark = isDark, primaryText = primaryText)

                Spacer(Modifier.height(20.dp))

                // 2. Thẻ Form Đăng Nhập Chính (SoftNebulaCard)
                SoftNebulaCard(isDark = isDark, padding = 20.dp) {
                    Text(
                        text = "Đăng nhập",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryText,
                    )

                    Spacer(Modifier.height(16.dp))

                    NebulaInputField(
                        label = "Tên đăng nhập",
                        value = uiState.username,
                        onValueChange = onUsernameChanged,
                        placeholder = "Nhập tên đăng nhập",
                        leadingIcon = Icons.Outlined.Person,
                        enabled = !uiState.isSubmitting,
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                        isDark = isDark,
                        labelColor = labelText,
                        primaryText = primaryText,
                        secondaryText = secondaryText,
                    )

                    Spacer(Modifier.height(12.dp))

                    NebulaInputField(
                        label = "Mật khẩu",
                        value = uiState.password,
                        onValueChange = onPasswordChanged,
                        placeholder = "Nhập mật khẩu",
                        leadingIcon = Icons.Outlined.Lock,
                        enabled = !uiState.isSubmitting,
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = if (passwordVisible) "Ẩn mật khẩu" else "Hiện mật khẩu",
                                    tint = if (isDark) SapphireAccent else RoyalBluePrimary,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        },
                        isDark = isDark,
                        labelColor = labelText,
                        primaryText = primaryText,
                        secondaryText = secondaryText,
                    )

                    if (displayedError != null) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = if (isDark) Color(0xFF7F1D1D).copy(alpha = 0.85f) else Color(0xFFFEF2F2),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (isDark) Color(0xFFF87171) else Color(0xFFFECACA)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (isDark) Color(0xFFFEE2E2) else Color(0xFFDC2626),
                                    modifier = Modifier.size(17.dp),
                                )
                                Text(
                                    text = displayedError,
                                    color = if (isDark) Color(0xFFFEE2E2) else Color(0xFF991B1B),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // Hàng nút hành động: "Đăng nhập" gradient xanh chủ đạo + Nút Vân tay
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = onLogin,
                            enabled = uiState.canSubmit,
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = Color.White,
                                disabledContainerColor = Color.Transparent,
                                disabledContentColor = Color.White.copy(alpha = 0.72f),
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .then(
                                    if (uiState.canSubmit) {
                                        Modifier.shadow(
                                            elevation = 10.dp,
                                            shape = RoundedCornerShape(16.dp),
                                            ambientColor = RoyalBluePrimary.copy(alpha = 0.35f),
                                            spotColor = GalaxyBlue.copy(alpha = 0.40f),
                                        )
                                    } else {
                                        Modifier
                                    },
                                ),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        brush = Brush.linearGradient(
                                            colors = if (uiState.canSubmit) {
                                                listOf(GalaxyBlue, RoyalBluePrimary, SkyBlueEnd)
                                            } else {
                                                listOf(
                                                    GalaxyBlue.copy(alpha = 0.45f),
                                                    RoyalBluePrimary.copy(alpha = 0.40f),
                                                )
                                            },
                                            start = Offset(0f, 0f),
                                            end = Offset(700f, 180f),
                                        ),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (uiState.isSubmitting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White,
                                    )
                                } else {
                                    Text(
                                        text = "Đăng nhập",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (uiState.canSubmit) Color.White else Color.White.copy(alpha = 0.85f),
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = {
                                localBioError = null
                                authNoticeMessage = null
                                val fallbackUser = authPrefs.getString("last_username_ANY", null) ?: "customer1"
                                val candidateUsername = uiState.username.trim().ifBlank { fallbackUser }
                                bioScope.launch {
                                    val user = appContainer?.userDao?.getByUsername(candidateUsername)
                                    val profile = user?.let { appContainer.database.securityDao().getProfile(it.id) }
                                    if (user?.isLoginLocked == true) {
                                        localBioError = "Tài khoản $candidateUsername đã bị khóa do nhập sai mật khẩu quá giới hạn. Vui lòng chọn 'Liên hệ Officer' để mở khóa."
                                    } else if (profile != null && !profile.biometricLoginEnabled) {
                                        localBioError = "Đăng nhập sinh trắc học đã tắt trong Trung tâm Bảo mật của tài khoản $candidateUsername. Vui lòng nhập mật khẩu."
                                    } else {
                                        if (uiState.username.isBlank() && candidateUsername != "customer1") {
                                            onUsernameChanged(candidateUsername)
                                        }
                                        onBiometricLogin()
                                    }
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isDark) Color(0xFF172547).copy(alpha = 0.90f) else Color(0xFFEFF6FF),
                            border = BorderStroke(
                                1.5.dp,
                                if (isDark) SapphireAccent.copy(alpha = 0.65f) else RoyalBluePrimary.copy(alpha = 0.55f),
                            ),
                            shadowElevation = if (isDark) 0.dp else 2.dp,
                            modifier = Modifier.size(52.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Fingerprint,
                                    contentDescription = "Đăng nhập bằng vân tay",
                                    tint = if (isDark) SapphireAccent else GalaxyBlue,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                        }
                    }

                    if (authNoticeMessage != null) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = if (isDark) Color(0xFF064E3B).copy(alpha = 0.85f) else Color(0xFFECFDF5),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (isDark) Color(0xFF34D399) else Color(0xFFA7F3D0)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = if (isDark) Color(0xFF6EE7B7) else Color(0xFF059669),
                                    modifier = Modifier.size(17.dp),
                                )
                                Text(
                                    text = authNoticeMessage!!,
                                    color = if (isDark) Color(0xFFD1FAE5) else Color(0xFF065F46),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Hàng 2 nút: Đổi mật khẩu (Quên MK / xác minh CCCD) và Liên hệ Officer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                authNoticeMessage = null
                                showForgotPasswordDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isDark) SapphireAccent.copy(alpha = 0.45f) else Color(0xFFBFDBFE),
                            ),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = "Quên / Đổi mật khẩu",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark) SapphireAccent else RoyalBluePrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                authNoticeMessage = null
                                contactDefaultType = "UNLOCK_ACCOUNT"
                                contactDefaultMessage = ""
                                showContactOfficerDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isDark) SapphireAccent.copy(alpha = 0.45f) else Color(0xFFBFDBFE),
                            ),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = "Liên hệ Officer",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark) SapphireAccent else RoyalBluePrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                if (showForgotPasswordDialog && appContainer != null) {
                    ForgotPasswordDialog(
                        initialUsername = uiState.username.trim().ifBlank {
                            authPrefs.getString("last_username_ANY", null) ?: ""
                        },
                        onDismiss = { showForgotPasswordDialog = false },
                        onVerifyAndReset = { username, cccd, fullName, dob, newPassword ->
                            val user = appContainer.userDao.getByUsername(username.trim())
                            if (user == null) {
                                Result.failure(IllegalArgumentException("Không tìm thấy tài khoản \"$username\"."))
                            } else if (user.isLoginLocked) {
                                Result.failure(
                                    IllegalStateException("Tài khoản đã bị khóa vĩnh viễn sau nhiều lần nhập sai. Vui lòng gửi yêu cầu mở khóa lên Officer."),
                                )
                            } else if (user.cccd.isBlank() || user.dateOfBirth.isBlank()) {
                                Result.failure(
                                    IllegalStateException("Hồ sơ tài khoản chưa đầy đủ CCCD/Ngày sinh. Vui lòng gửi yêu cầu hỗ trợ lên Officer."),
                                )
                            } else if (
                                !user.cccd.trim().equals(cccd.trim(), ignoreCase = true) ||
                                !user.fullName.trim().equals(fullName.trim(), ignoreCase = true) ||
                                !user.dateOfBirth.trim().equals(dob.trim(), ignoreCase = true)
                            ) {
                                Result.failure(
                                    IllegalArgumentException("CCCD, Họ và tên hoặc Ngày sinh không khớp thông tin đã đăng ký."),
                                )
                            } else {
                                appContainer.userDao.update(
                                    user.copy(passwordHash = PasswordHasher.hashPasswordV1(newPassword)),
                                )
                                appContainer.sessionManager.clearLoginLockout(user.username)
                                Result.success(Unit)
                            }
                        },
                        onSuccess = { username ->
                            showForgotPasswordDialog = false
                            localBioError = null
                            onUsernameChanged(username)
                            onPasswordChanged("")
                            authNoticeMessage = "Đã đổi mật khẩu cho $username. Bạn có thể đăng nhập bằng mật khẩu mới."
                        },
                        onEscalateToOfficer = { username, presetNote ->
                            showForgotPasswordDialog = false
                            if (username.isNotBlank()) onUsernameChanged(username)
                            contactDefaultType = "FORGOT_PASSWORD"
                            contactDefaultMessage = presetNote
                            showContactOfficerDialog = true
                        },
                    )
                }

                if (showContactOfficerDialog && appContainer != null) {
                    ContactOfficerLoginDialog(
                        initialUsername = uiState.username.trim().ifBlank {
                            authPrefs.getString("last_username_ANY", null) ?: ""
                        },
                        initialRequestType = contactDefaultType,
                        initialMessage = contactDefaultMessage,
                        onDismiss = { showContactOfficerDialog = false },
                        onSubmit = { username, requestType, message ->
                            val cleanUser = username.trim()
                            val user = appContainer.userDao.getByUsername(cleanUser)
                            appContainer.securityRepository.submitSupportRequest(
                                userId = user?.id ?: 0L,
                                username = cleanUser,
                                fullName = user?.fullName ?: cleanUser,
                                requestType = requestType,
                                message = message.trim(),
                            )
                        },
                        onSuccess = {
                            showContactOfficerDialog = false
                            localBioError = null
                            authNoticeMessage = "Đã gửi yêu cầu hỗ trợ lên Officer. Vui lòng chờ Officer kiểm tra và xử lý."
                        },
                    )
                }

                Spacer(Modifier.height(20.dp))

                // 3. Chân trang bảo mật chuẩn ngân hàng số
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = if (isDark) SapphireAccent.copy(alpha = 0.85f) else RoyalBluePrimary,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "Bảo mật chuẩn ngân hàng • Xác thực 2 lớp & eKYC",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = secondaryText,
                    )
                }

                Spacer(Modifier.height(12.dp))
            }

            // Nút chuyển giao diện góc trên phải
            Surface(
                onClick = { ThemeManager.toggleTheme(isDark) },
                shape = CircleShape,
                color = if (isDark) Color(0xFF111C38) else Color.White.copy(alpha = 0.96f),
                border = BorderStroke(
                    1.dp,
                    if (isDark) SapphireAccent.copy(alpha = 0.35f) else Color(0xFFDBEAFE),
                ),
                shadowElevation = if (isDark) 0.dp else 4.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 14.dp, end = 20.dp)
                    .size(40.dp)
                    .zIndex(2f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = "Đổi giao diện",
                        tint = if (isDark) SapphireAccent else GalaxyBlue,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CosmicNebulaScaffold(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = if (isDark) {
                    Brush.verticalGradient(listOf(CosmicBgTop, CosmicBgBottom))
                } else {
                    Brush.verticalGradient(listOf(LightBgTop, LightBgMid, LightBgBottom))
                },
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Quầng sương tinh vân mờ màu Hồng đồng (#C26D53, alpha = 0.13f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CosmicNebulaMist.copy(alpha = if (isDark) 0.13f else 0.08f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.50f, h * 0.18f),
                    radius = w * 0.68f,
                ),
                center = Offset(w * 0.50f, h * 0.18f),
                radius = w * 0.68f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CosmicNebulaMist.copy(alpha = if (isDark) 0.10f else 0.06f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.85f, h * 0.78f),
                    radius = w * 0.58f,
                ),
                center = Offset(w * 0.85f, h * 0.78f),
                radius = w * 0.58f,
            )

            // Đường quỹ đạo cong siêu mảnh (alpha = 0.08f)
            val orbitStroke = Stroke(width = 0.8.dp.toPx(), cap = StrokeCap.Round)
            for (i in 0 until 5) {
                val baseY = h * (0.12f + i * 0.18f)
                val amp = h * (0.024f + (i % 2) * 0.012f)
                val phase = i * 0.7f
                val path = Path()
                val steps = 44
                for (s in 0..steps) {
                    val t = s.toFloat() / steps
                    val x = w * t
                    val y = baseY +
                        sin(t * 2f * PI.toFloat() + phase) * amp +
                        cos(t * 3f * PI.toFloat() - phase) * (amp * 0.3f)
                    if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = (if (i % 2 == 0) RoyalBluePrimary else Color(0xFF94A3B8)).copy(
                        alpha = if (isDark) 0.12f else 0.07f,
                    ),
                    style = orbitStroke,
                )
            }

            // Hạt bụi sao li ti (alpha = 0.15f..0.40f)
            if (isDark) {
                val stars = listOf(
                    Triple(0.12f, 0.09f, 0.32f),
                    Triple(0.28f, 0.15f, 0.18f),
                    Triple(0.76f, 0.11f, 0.28f),
                    Triple(0.89f, 0.22f, 0.40f),
                    Triple(0.16f, 0.34f, 0.22f),
                    Triple(0.84f, 0.42f, 0.16f),
                    Triple(0.08f, 0.61f, 0.30f),
                    Triple(0.92f, 0.68f, 0.35f),
                    Triple(0.24f, 0.88f, 0.20f),
                    Triple(0.72f, 0.92f, 0.38f),
                    Triple(0.45f, 0.06f, 0.15f),
                    Triple(0.58f, 0.95f, 0.25f),
                )
                stars.forEachIndexed { idx, (px, py, alpha) ->
                    drawCircle(
                        color = (if (idx % 3 == 0) SapphireAccent else Color.White).copy(alpha = alpha),
                        radius = (if (idx % 2 == 0) 1.4.dp else 1.0.dp).toPx(),
                        center = Offset(w * px, h * py),
                    )
                }
            }
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            content = content,
        )
    }
}

@Composable
private fun SoftNebulaCard(
    isDark: Boolean,
    padding: Dp,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (isDark) NebulaCardBg else Color.White.copy(alpha = 0.98f),
        border = BorderStroke(
            width = 1.dp,
            color = if (isDark) SapphireAccent.copy(alpha = 0.22f) else Color(0xFFE2E8F0),
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isDark) {
                    Modifier
                } else {
                    Modifier.shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(22.dp),
                        ambientColor = GalaxyBlue.copy(alpha = 0.08f),
                        spotColor = RoyalBluePrimary.copy(alpha = 0.08f),
                    )
                },
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding),
            content = content,
        )
    }
}

@Composable
private fun BrandCrestHeader(
    isDark: Boolean,
    primaryText: Color,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .shadow(
                    elevation = if (isDark) 14.dp else 10.dp,
                    shape = RoundedCornerShape(18.dp),
                    ambientColor = RoyalBluePrimary.copy(alpha = 0.30f),
                    spotColor = GalaxyBlue.copy(alpha = 0.35f),
                )
                .clip(RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val radius = CornerRadius(18.dp.toPx(), 18.dp.toPx())

                // Nền gradient chéo xanh hoàng gia chủ đạo
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(LogoGradStart, LogoGradMid, LogoGradEnd),
                        start = Offset(0f, 0f),
                        end = Offset(w, h),
                    ),
                    cornerRadius = radius,
                )

                // Viền ánh xanh băng (#93C5FD, 1.2.dp)
                drawRoundRect(
                    color = Color(0xFF93C5FD).copy(alpha = 0.70f),
                    cornerRadius = radius,
                    style = Stroke(width = 1.2.dp.toPx()),
                )

                // Chữ Y hình học màu trắng phối điểm nhấn xanh băng #38BDF8
                fun sx(v: Float) = w * (v / 64f)
                fun sy(v: Float) = h * (v / 64f)

                val leftArm = Path().apply {
                    moveTo(sx(17f), sy(17f))
                    lineTo(sx(24.5f), sy(17f))
                    lineTo(sx(32f), sy(31f))
                    lineTo(sx(29f), sy(37f))
                    close()
                }
                drawPath(path = leftArm, color = Color.White)

                val rightArm = Path().apply {
                    moveTo(sx(47f), sy(17f))
                    lineTo(sx(39.5f), sy(17f))
                    lineTo(sx(32f), sy(31f))
                    lineTo(sx(35f), sy(37f))
                    close()
                }
                drawPath(path = rightArm, color = Color.White.copy(alpha = 0.94f))

                val stem = Path().apply {
                    moveTo(sx(28.5f), sy(32f))
                    lineTo(sx(35.5f), sy(32f))
                    lineTo(sx(35.5f), sy(48f))
                    lineTo(sx(28.5f), sy(48f))
                    close()
                }
                drawPath(path = stem, color = Color.White)

                // Điểm nhấn kim cương xanh băng ở tâm chữ Y
                val skyKeystone = Path().apply {
                    moveTo(sx(32f), sy(25f))
                    lineTo(sx(36f), sy(31f))
                    lineTo(sx(32f), sy(37f))
                    lineTo(sx(28f), sy(31f))
                    close()
                }
                drawPath(path = skyKeystone, color = SapphireAccent)
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = "UrBank",
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = primaryText,
            letterSpacing = (-0.5).sp,
        )

        Spacer(Modifier.height(2.dp))

        Text(
            text = "PRIVATE WEALTH",
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 2.sp,
            color = if (isDark) SapphireAccent else RoyalBluePrimary,
        )
    }
}

@Composable
private fun NebulaInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    enabled: Boolean,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    isDark: Boolean,
    labelColor: Color,
    primaryText: Color,
    secondaryText: Color,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val focusAccent = if (isDark) SapphireAccent else RoyalBluePrimary
    val borderColor = when {
        isFocused -> focusAccent
        isDark -> SapphireAccent.copy(alpha = 0.22f)
        else -> Color(0xFFCBD5E1)
    }
    val containerBg = if (isDark) NebulaInputBg else LightInputBg

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = labelColor,
        )
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(containerBg)
                .border(
                    width = if (isFocused) 1.3.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(14.dp),
                ),
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                interactionSource = interactionSource,
                placeholder = {
                    Text(
                        text = placeholder,
                        color = secondaryText.copy(alpha = 0.72f),
                        fontSize = 14.sp,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (isFocused) focusAccent else Color(0xFF94A3B8),
                        modifier = Modifier.size(19.dp),
                    )
                },
                trailingIcon = trailingIcon,
                singleLine = true,
                enabled = enabled,
                shape = RoundedCornerShape(14.dp),
                visualTransformation = visualTransformation,
                keyboardOptions = KeyboardOptions(
                    keyboardType = keyboardType,
                    imeAction = imeAction,
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    disabledBorderColor = Color.Transparent,
                    focusedTextColor = primaryText,
                    unfocusedTextColor = primaryText,
                    cursorColor = focusAccent,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 50.dp),
            )
        }
    }
}

@Composable
private fun ForgotPasswordDialog(
    initialUsername: String,
    onDismiss: () -> Unit,
    onVerifyAndReset: suspend (
        username: String,
        cccd: String,
        fullName: String,
        dob: String,
        newPassword: String,
    ) -> Result<Unit>,
    onSuccess: (String) -> Unit,
    onEscalateToOfficer: (username: String, presetNote: String) -> Unit,
) {
    var username by remember { mutableStateOf(initialUsername) }
    var cccd by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var canEscalate by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = {
            Text(
                text = "Xác minh đổi / khôi phục mật khẩu",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Nhập đúng số CCCD, Họ và tên và Ngày sinh (dd/MM/yyyy) trùng với hồ sơ để tự đặt lại mật khẩu. Nếu sai thông tin hoặc tài khoản đã bị khóa, vui lòng gửi yêu cầu lên Officer.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it; errorMsg = null },
                    label = { Text("Tên đăng nhập") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = cccd,
                    onValueChange = { cccd = it; errorMsg = null },
                    label = { Text("Số CCCD") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it; errorMsg = null },
                    label = { Text("Họ và tên") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = dob,
                    onValueChange = { dob = it; errorMsg = null },
                    label = { Text("Ngày sinh (dd/MM/yyyy)") },
                    placeholder = { Text("VD: 15/05/1995") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it; errorMsg = null },
                    label = { Text("Mật khẩu mới (>= 6 ký tự)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; errorMsg = null },
                    label = { Text("Xác nhận mật khẩu mới") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                if (canEscalate) {
                    OutlinedButton(
                        onClick = {
                            val note = "Yêu cầu cấp lại mật khẩu / xác minh hồ sơ cho tài khoản ${username.trim()} (CCCD nhập: ${cccd.trim()}, Họ tên: ${fullName.trim()}, Ngày sinh: ${dob.trim()})."
                            onEscalateToOfficer(username.trim(), note)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Gửi yêu cầu lên Officer")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    errorMsg = null
                    when {
                        username.isBlank() || cccd.isBlank() || fullName.isBlank() || dob.isBlank() -> {
                            errorMsg = "Vui lòng nhập đầy đủ Tên đăng nhập, CCCD, Họ tên và Ngày sinh."
                        }
                        newPassword.length < 6 -> {
                            errorMsg = "Mật khẩu mới phải có ít nhất 6 ký tự."
                        }
                        newPassword != confirmPassword -> {
                            errorMsg = "Mật khẩu xác nhận không khớp."
                        }
                        else -> {
                            isSubmitting = true
                            scope.launch {
                                val res = onVerifyAndReset(username, cccd, fullName, dob, newPassword)
                                isSubmitting = false
                                res.onSuccess {
                                    onSuccess(username.trim())
                                }.onFailure { err ->
                                    canEscalate = true
                                    errorMsg = err.message ?: "Không thể xác minh thông tin cá nhân."
                                }
                            }
                        }
                    }
                },
            ) {
                Text(if (isSubmitting) "Đang kiểm tra..." else "Xác nhận đổi MK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Đóng")
            }
        },
    )
}

@Composable
private fun ContactOfficerLoginDialog(
    initialUsername: String,
    initialRequestType: String,
    initialMessage: String,
    onDismiss: () -> Unit,
    onSubmit: suspend (username: String, requestType: String, message: String) -> Result<*>,
    onSuccess: () -> Unit,
) {
    var username by remember { mutableStateOf(initialUsername) }
    var requestType by remember { mutableStateOf(initialRequestType) }
    var message by remember { mutableStateOf(initialMessage) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val requestTypes = listOf(
        "UNLOCK_ACCOUNT" to "Mở khóa tài khoản",
        "FORGOT_PASSWORD" to "Cấp lại mật khẩu",
        "GENERAL_SUPPORT" to "Hỗ trợ khác",
    )

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = {
            Text(
                text = "Liên hệ Officer hỗ trợ",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it; errorMsg = null },
                    label = { Text("Tên đăng nhập cần hỗ trợ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Loại yêu cầu:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    requestTypes.forEach { (code, label) ->
                        FilterChip(
                            selected = requestType == code,
                            onClick = { requestType = code },
                            label = { Text(label) },
                        )
                    }
                }
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it; errorMsg = null },
                    label = { Text("Nội dung gửi lên Officer") },
                    placeholder = { Text("Mô tả lý do khóa tài khoản, thông tin đối chiếu hoặc yêu cầu cấp lại mật khẩu...") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    if (username.isBlank()) {
                        errorMsg = "Vui lòng nhập Tên đăng nhập."
                        return@Button
                    }
                    if (message.trim().length < 5) {
                        errorMsg = "Vui lòng nhập nội dung yêu cầu (ít nhất 5 ký tự)."
                        return@Button
                    }
                    isSubmitting = true
                    scope.launch {
                        val res = onSubmit(username, requestType, message)
                        isSubmitting = false
                        res.onSuccess {
                            onSuccess()
                        }.onFailure { err ->
                            errorMsg = err.message ?: "Gửi yêu cầu thất bại."
                        }
                    }
                },
            ) {
                Text(if (isSubmitting) "Đang gửi..." else "Gửi yêu cầu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Đóng")
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun LoginPreview() {
    UrBankTheme {
        LoginContent(
            uiState = LoginUiState(username = "", password = ""),
            onUsernameChanged = {},
            onPasswordChanged = {},
            onLogin = {},
            onBiometricLogin = {},
        )
    }
}
