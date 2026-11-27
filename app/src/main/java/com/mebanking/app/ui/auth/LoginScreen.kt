package com.mebanking.app.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.ui.theme.MEbankingTheme
import com.mebanking.app.ui.theme.ThemeManager
import com.mebanking.app.ui.theme.ThemeMode

// Private-Wealth Light-First Palette
private val RoyalBlueDark = Color(0xFF1E40AF)
private val RoyalBlue = Color(0xFF2563EB)
private val ChampagneGold = Color(0xFFD97706)
private val MidnightSlate = Color(0xFF0F172A)
private val CoolGray = Color(0xFF64748B)
private val IceBlueBottom = Color(0xFFF1F5F9)
private val CardBorderLight = Color(0xFFE2E8F0)
private val InputBgLight = Color(0xFFF8FAFC)
private val InputBorderLight = Color(0xFFCBD5E1)
private val SelectedRowLight = Color(0xFFEFF6FF)

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LoginContent(
        uiState = uiState,
        onUsernameChanged = viewModel::onUsernameChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onFillDemoCredentials = viewModel::fillDemoCredentials,
        onBiometricLogin = { viewModel.loginWithBiometrics("CUSTOMER") },
        onLogin = viewModel::login,
        modifier = modifier,
    )
}

@Composable
fun LoginContent(
    uiState: LoginUiState,
    onUsernameChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onFillDemoCredentials: (String) -> Unit,
    onLogin: () -> Unit,
    onBiometricLogin: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val currentThemeMode by ThemeManager.themeMode.collectAsState()
    val isDark = when (currentThemeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val bgBrush = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF0B1120), Color(0xFF111827)))
    } else {
        Brush.verticalGradient(listOf(Color.White, IceBlueBottom))
    }
    val cardBg = if (isDark) Color(0xFF161F33) else Color.White
    val cardBorder = if (isDark) Color(0xFF28354F) else CardBorderLight
    val primaryText = if (isDark) Color(0xFFF8FAFC) else MidnightSlate
    val secondaryText = if (isDark) Color(0xFF94A3B8) else CoolGray
    val inputBg = if (isDark) Color(0xFF0F172A) else InputBgLight
    val inputBorder = if (isDark) Color(0xFF334155) else InputBorderLight
    val accentBlue = if (isDark) Color(0xFF60A5FA) else RoyalBlue

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush),
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                // Minimal Circular Theme Toggle Button (Top-Right)
                Surface(
                    shape = CircleShape,
                    color = if (isDark) Color(0xFF1E293B) else Color.White,
                    border = BorderStroke(1.dp, cardBorder),
                    shadowElevation = if (isDark) 0.dp else 2.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 16.dp, end = 20.dp),
                ) {
                    IconButton(
                        onClick = { ThemeManager.toggleTheme(isDark) },
                        modifier = Modifier.size(38.dp),
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Đổi giao diện",
                            tint = if (isDark) Color(0xFFFBBF24) else ChampagneGold,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .padding(horizontal = 22.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Spacer(Modifier.height(18.dp))

                    // Minimal & Clean Top Brand Header
                    BrandHeader(
                        primaryText = primaryText,
                        isDark = isDark,
                    )

                    Spacer(Modifier.height(28.dp))

                    // Main Login Card (24dp radius, 1dp #E2E8F0 border, soft ambient shadow)
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        border = BorderStroke(1.dp, cardBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isDark) {
                                    Modifier
                                } else {
                                    Modifier.shadow(
                                        elevation = 16.dp,
                                        shape = RoundedCornerShape(24.dp),
                                        ambientColor = MidnightSlate.copy(alpha = 0.05f),
                                        spotColor = MidnightSlate.copy(alpha = 0.05f),
                                    )
                                }
                            ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            // Strictly Centered Header
                            Text(
                                text = "Đăng nhập",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Truy cập tài khoản MEbanking của bạn",
                                fontSize = 13.sp,
                                color = secondaryText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )

                            Spacer(Modifier.height(22.dp))

                            // Top-aligned Label + Clean Outlined Input: Username
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Tên đăng nhập",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = primaryText,
                                )
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = uiState.username,
                                    onValueChange = onUsernameChanged,
                                    placeholder = {
                                        Text(
                                            text = "Nhập tên đăng nhập",
                                            color = secondaryText.copy(alpha = 0.7f),
                                            fontSize = 14.sp,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Person,
                                            contentDescription = null,
                                            tint = secondaryText,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    },
                                    singleLine = true,
                                    enabled = !uiState.isSubmitting,
                                    shape = RoundedCornerShape(14.dp),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Text,
                                        imeAction = ImeAction.Next,
                                    ),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = inputBg,
                                        unfocusedContainerColor = inputBg,
                                        disabledContainerColor = inputBg,
                                        focusedBorderColor = accentBlue,
                                        unfocusedBorderColor = inputBorder,
                                        focusedTextColor = primaryText,
                                        unfocusedTextColor = primaryText,
                                        cursorColor = accentBlue,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 52.dp),
                                )
                            }

                            Spacer(Modifier.height(14.dp))

                            // Top-aligned Label + Clean Outlined Input: Password
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Mật khẩu",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = primaryText,
                                )
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = uiState.password,
                                    onValueChange = onPasswordChanged,
                                    placeholder = {
                                        Text(
                                            text = "Nhập mật khẩu",
                                            color = secondaryText.copy(alpha = 0.7f),
                                            fontSize = 14.sp,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = secondaryText,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    },
                                    singleLine = true,
                                    enabled = !uiState.isSubmitting,
                                    shape = RoundedCornerShape(14.dp),
                                    visualTransformation = if (passwordVisible) {
                                        VisualTransformation.None
                                    } else {
                                        PasswordVisualTransformation()
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Done,
                                    ),
                                    trailingIcon = {
                                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                            Icon(
                                                imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                contentDescription = if (passwordVisible) "Ẩn mật khẩu" else "Hiện mật khẩu",
                                                tint = secondaryText,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = inputBg,
                                        unfocusedContainerColor = inputBg,
                                        disabledContainerColor = inputBg,
                                        focusedBorderColor = accentBlue,
                                        unfocusedBorderColor = inputBorder,
                                        focusedTextColor = primaryText,
                                        unfocusedTextColor = primaryText,
                                        cursorColor = accentBlue,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 52.dp),
                                )
                            }

                            if (uiState.errorMessage != null) {
                                Spacer(Modifier.height(12.dp))
                                Surface(
                                    color = if (isDark) Color(0xFF7F1D1D).copy(alpha = 0.85f) else Color(0xFFFEF2F2),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, if (isDark) Color(0xFFF87171) else Color(0xFFFECACA)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ErrorOutline,
                                            contentDescription = null,
                                            tint = if (isDark) Color(0xFFFEE2E2) else Color(0xFFDC2626),
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = uiState.errorMessage,
                                            color = if (isDark) Color(0xFFFEE2E2) else Color(0xFF991B1B),
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(20.dp))

                            // Action Row: Primary Royal Blue Gradient Button + Square Biometric Fingerprint Button
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Button(
                                    onClick = onLogin,
                                    enabled = uiState.canSubmit,
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(0.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.Transparent,
                                        contentColor = Color.White,
                                        disabledContainerColor = RoyalBlue.copy(alpha = 0.35f),
                                        disabledContentColor = Color.White.copy(alpha = 0.75f),
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .then(
                                                if (uiState.canSubmit) {
                                                    Modifier.background(
                                                        Brush.horizontalGradient(
                                                            listOf(RoyalBlueDark, RoyalBlue)
                                                        )
                                                    )
                                                } else {
                                                    Modifier
                                                }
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
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White,
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    onClick = onBiometricLogin,
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isDark) Color(0xFF1E293B) else Color.White,
                                    border = BorderStroke(1.dp, inputBorder),
                                    modifier = Modifier.size(52.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Fingerprint,
                                            contentDescription = "Đăng nhập bằng vân tay",
                                            tint = accentBlue,
                                            modifier = Modifier.size(25.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // Bottom Card: Quick-Fill Demo Accounts
                    DemoCredentialsCard(
                        currentUsername = uiState.username,
                        isDark = isDark,
                        cardBg = cardBg,
                        cardBorder = cardBorder,
                        primaryText = primaryText,
                        secondaryText = secondaryText,
                        onFillDemoCredentials = onFillDemoCredentials,
                    )

                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun BrandHeader(
    primaryText: Color,
    isDark: Boolean,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
    ) {
        // Sleek 3D Glassmorphic Bank Emblem in Royal Blue & Champagne Gold (64x64dp)
        Box(
            modifier = Modifier
                .size(64.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(18.dp),
                    ambientColor = RoyalBlueDark.copy(alpha = 0.25f),
                    spotColor = RoyalBlue.copy(alpha = 0.25f),
                )
                .clip(RoundedCornerShape(18.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(RoyalBlueDark, RoyalBlue)
                    )
                )
                .border(
                    width = 1.4.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFDE68A).copy(alpha = 0.85f),
                            ChampagneGold.copy(alpha = 0.45f),
                        )
                    ),
                    shape = RoundedCornerShape(18.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.AccountBalance,
                contentDescription = "MEbanking",
                tint = Color.White,
                modifier = Modifier.size(30.dp),
            )
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = "MEbanking",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = primaryText,
            letterSpacing = (-0.5).sp,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "PRIVATE WEALTH & DIGITAL BANKING",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.5.sp,
            textAlign = TextAlign.Center,
            color = if (isDark) Color(0xFFFBBF24).copy(alpha = 0.85f) else Color(0xFFB45309).copy(alpha = 0.85f),
        )
    }
}

@Composable
private fun DemoCredentialsCard(
    currentUsername: String,
    isDark: Boolean,
    cardBg: Color,
    cardBorder: Color,
    primaryText: Color,
    secondaryText: Color,
    onFillDemoCredentials: (String) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isDark) {
                    Modifier
                } else {
                    Modifier.shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = MidnightSlate.copy(alpha = 0.05f),
                        spotColor = MidnightSlate.copy(alpha = 0.05f),
                    )
                }
            ),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Tài khoản dùng thử",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = primaryText,
                )
                Text(
                    text = "Chạm để điền nhanh",
                    fontSize = 12.sp,
                    color = secondaryText,
                )
            }

            Spacer(Modifier.height(12.dp))

            // Account Item 1: Customer
            DemoProfileRow(
                roleLabel = "Khách hàng cá nhân",
                username = "customer1",
                displayName = "Nguyễn Văn Khách",
                badgeText = "Khách hàng",
                badgeTint = if (isDark) Color(0xFF60A5FA) else RoyalBlue,
                badgeBg = if (isDark) RoyalBlue.copy(alpha = 0.18f) else Color(0xFFDBEAFE),
                icon = Icons.Rounded.Person,
                isDark = isDark,
                primaryText = primaryText,
                secondaryText = secondaryText,
                isSelected = currentUsername.equals("customer1", ignoreCase = true),
                onClick = { onFillDemoCredentials("CUSTOMER") },
            )

            Spacer(Modifier.height(10.dp))

            // Account Item 2: Officer
            DemoProfileRow(
                roleLabel = "Cán bộ quản trị",
                username = "officer1",
                displayName = "Trần Thị Cán Bộ",
                badgeText = "Quản trị",
                badgeTint = if (isDark) Color(0xFFFBBF24) else ChampagneGold,
                badgeBg = if (isDark) ChampagneGold.copy(alpha = 0.18f) else Color(0xFFFEF3C7),
                icon = Icons.Rounded.AdminPanelSettings,
                isDark = isDark,
                primaryText = primaryText,
                secondaryText = secondaryText,
                isSelected = currentUsername.equals("officer1", ignoreCase = true),
                onClick = { onFillDemoCredentials("OFFICER") },
            )
        }
    }
}

@Composable
private fun DemoProfileRow(
    roleLabel: String,
    username: String,
    displayName: String,
    badgeText: String,
    badgeTint: Color,
    badgeBg: Color,
    icon: ImageVector,
    isDark: Boolean,
    primaryText: Color,
    secondaryText: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val activeBlue = if (isDark) Color(0xFF60A5FA) else RoyalBlue
    val rowBg = when {
        isSelected && isDark -> Color(0xFF1E293B)
        isSelected -> SelectedRowLight
        isDark -> Color(0xFF0F172A)
        else -> InputBgLight
    }
    val rowBorderColor = when {
        isSelected -> activeBlue
        isDark -> Color(0xFF334155)
        else -> CardBorderLight
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = rowBg,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = rowBorderColor,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeTint,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = displayName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeBg,
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 10.sp,
                            color = badgeTint,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = "@$username • $roleLabel",
                    fontSize = 12.sp,
                    color = secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(10.dp))

            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Đã chọn",
                    tint = activeBlue,
                    modifier = Modifier.size(22.dp),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .border(
                            width = 1.5.dp,
                            color = if (isDark) Color(0xFF475569) else InputBorderLight,
                            shape = CircleShape,
                        ),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginPreview() {
    MEbankingTheme {
        LoginContent(
            uiState = LoginUiState(username = "customer1", password = "Password@123"),
            onUsernameChanged = {},
            onPasswordChanged = {},
            onFillDemoCredentials = {},
            onLogin = {},
            onBiometricLogin = {},
        )
    }
}
