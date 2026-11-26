package com.mebanking.app.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.mebanking.app.ui.theme.AppAmbientBackground
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.ui.theme.MEbankingTheme
import com.mebanking.app.ui.theme.ThemeManager
import com.mebanking.app.ui.theme.ThemeMode

// Bioluminescent Peony Color Palette
private val ForestPrimary = Color(0xFF5B5FE9)
private val DeepForest = Color(0xFF0B1228)
private val MintNeon = Color(0xFF7DD3FC)
private val GoldAccent = Color(0xFFF59E0B)
private val GlassCardBg = Color(0xFF101730).copy(alpha = 0.95f)
private val DarkBg = Color(0xFF070B1A)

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

    val cardBg = if (isDark) GlassCardBg.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.90f)
    val cardBorder = if (isDark) MintNeon.copy(alpha = 0.35f) else ForestPrimary.copy(alpha = 0.18f)
    val accentColor = if (isDark) MintNeon else ForestPrimary
    val fieldTextColor = if (isDark) Color.White else Color(0xFF06281C)
    val fieldUnfocusedBorder = if (isDark) Color(0xFF1E3A34) else Color(0xFFCBD5E1)
    val labelTextColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)

    AppAmbientBackground(isHero = true, modifier = modifier) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
            // Quick Theme Switcher (Dark / Light) in Login Screen
            Surface(
                shape = CircleShape,
                color = if (isDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                shadowElevation = if (isDark) 0.dp else 2.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),
            ) {
                IconButton(
                    onClick = { ThemeManager.toggleTheme(isDark) },
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = "Đổi giao diện",
                        tint = if (isDark) Color(0xFFFBBF24) else ForestPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                // SwiftBank Luxury Brand Header
                BrandHeader(isDark = isDark)

                Spacer(Modifier.height(28.dp))

                // VIP Credentials Form Card
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = BorderStroke(1.dp, cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 8.dp else 4.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(accentColor),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "ĐĂNG NHẬP BẢO MẬT",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor,
                                    letterSpacing = 1.2.sp,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = accentColor.copy(alpha = 0.12f),
                            ) {
                                Text(
                                    text = "FIDO2 • 256-bit",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = accentColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        OutlinedTextField(
                            value = uiState.username,
                            onValueChange = onUsernameChanged,
                            label = { Text("Tên đăng nhập", color = labelTextColor) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = accentColor,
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
                                focusedBorderColor = accentColor,
                                unfocusedBorderColor = fieldUnfocusedBorder,
                                focusedTextColor = fieldTextColor,
                                unfocusedTextColor = fieldTextColor,
                                cursorColor = accentColor,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = uiState.password,
                            onValueChange = onPasswordChanged,
                            label = { Text("Mật khẩu", color = labelTextColor) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = accentColor,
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
                                        tint = accentColor,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentColor,
                                unfocusedBorderColor = fieldUnfocusedBorder,
                                focusedTextColor = fieldTextColor,
                                unfocusedTextColor = fieldTextColor,
                                cursorColor = accentColor,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        if (uiState.errorMessage != null) {
                            Spacer(Modifier.height(12.dp))
                            Surface(
                                color = Color(0xFF7F1D1D).copy(alpha = 0.8f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color(0xFFF87171)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "⚠️ ${uiState.errorMessage}",
                                    color = Color(0xFFFEE2E2),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        Button(
                            onClick = onLogin,
                            enabled = uiState.canSubmit,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MintNeon,
                                contentColor = DeepForest,
                                disabledContainerColor = Color(0xFF1E3A34),
                                disabledContentColor = Color(0xFF64748B),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                        ) {
                            if (uiState.isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp,
                                    color = DeepForest,
                                )
                            } else {
                                Text(
                                    text = "ĐĂNG NHẬP NGÂN HÀNG",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = onBiometricLogin,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = accentColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fingerprint,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Đăng nhập 1-chạm Sinh trắc học VIP",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // VIP Demo Credentials Card
                DemoCredentialsCard(
                    currentUsername = uiState.username,
                    onFillDemoCredentials = onFillDemoCredentials,
                )

                Spacer(Modifier.height(24.dp))

                // Footer Quick Info
                FooterQuickInfo()
            }
        }
    }
    }
}

@Composable
private fun BrandHeader(isDark: Boolean = true) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
    ) {
        // Logo Crest with Glow & Radial Forest Gradient
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFA855F7).copy(alpha = 0.35f),
                            Color(0xFF1A1B4B),
                            Color(0xFF0B1228),
                        )
                    )
                )
                .border(2.5.dp, if (isDark) MintNeon else ForestPrimary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.AccountBalance,
                contentDescription = "ME Banking",
                tint = Color.White,
                modifier = Modifier.size(40.dp),
            )
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = "M.Ebanking",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = if (isDark) Color.White else ForestPrimary,
            letterSpacing = (-0.5).sp,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "PRIVATE WEALTH & DIGITAL SUPER BANKING",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
            textAlign = TextAlign.Center,
            color = if (isDark) MintNeon else Color(0xFF5B5FE9),
        )

        Spacer(Modifier.height(10.dp))

        // Security Status Pill
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isDark) Color(0xFF5B5FE9).copy(alpha = 0.45f) else Color.White.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, (if (isDark) MintNeon else ForestPrimary).copy(alpha = 0.35f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isDark) MintNeon else Color(0xFF059669))
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Hệ thống Ngoại tuyến 100% • Bảo mật Cấp độ Ngân hàng",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF4338CA),
                )
            }
        }
    }
}

@Composable
private fun DemoCredentialsCard(
    currentUsername: String,
    onFillDemoCredentials: (String) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = GlassCardBg),
        border = BorderStroke(1.dp, Color(0xFF2D3566)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Tài khoản Trải nghiệm Đặc quyền",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
                Text(
                    text = "Chạm để điền",
                    style = MaterialTheme.typography.labelSmall,
                    color = MintNeon,
                )
            }

            Spacer(Modifier.height(12.dp))

            // Customer Demo Profile Card
            DemoProfileRow(
                roleLabel = "Khách hàng Cá nhân",
                username = "customer1",
                displayName = "Nguyễn Văn Khách",
                badgeText = "VIP PLATINUM",
                badgeColor = Color(0xFFFBBF24),
                icon = Icons.Rounded.Person,
                badgeIcon = Icons.Rounded.WorkspacePremium,
                isSelected = currentUsername.equals("customer1", ignoreCase = true),
                onClick = { onFillDemoCredentials("CUSTOMER") },
            )

            Spacer(Modifier.height(10.dp))

            // Officer Demo Profile Card
            DemoProfileRow(
                roleLabel = "Cán bộ Quản trị Ngân hàng",
                username = "officer1",
                displayName = "Trần Thị Cán Bộ",
                badgeText = "ADMIN OFFICER",
                badgeColor = MintNeon,
                icon = Icons.Rounded.AdminPanelSettings,
                badgeIcon = Icons.Rounded.AdminPanelSettings,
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
    badgeColor: Color,
    icon: ImageVector,
    badgeIcon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) Color(0xFF1A1B4B).copy(alpha = 0.78f) else Color(0xFF101730),
        border = BorderStroke(
            1.5.dp,
            if (isSelected) MintNeon else Color(0xFF2D3566),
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
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) Brush.radialGradient(listOf(Color(0xFFA855F7), ForestPrimary))
                        else Brush.radialGradient(listOf(Color(0xFF243063), DeepForest))
                    )
                    .border(
                        width = 1.dp,
                        color = if (isSelected) MintNeon else Color(0xFF33417A),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeColor.copy(alpha = 0.16f),
                        border = BorderStroke(0.8.dp, badgeColor.copy(alpha = 0.7f)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        ) {
                            Icon(
                                imageVector = badgeIcon,
                                contentDescription = null,
                                tint = badgeColor,
                                modifier = Modifier.size(11.dp),
                            )
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeColor,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                    Text(
                        text = "• $username",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFC4B5FD),
                        maxLines = 1,
                    )
                }
                Text(
                    text = roleLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(8.dp))

            if (isSelected) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MintNeon,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "Đã chọn",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MintNeon,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            } else {
                Text(
                    text = "Chọn",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF94A3B8),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun FooterQuickInfo() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "📞 Hotline VIP 1900 8888",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF94A3B8),
        )
        Text("•", color = Color(0xFF334155))
        Text(
            text = "📍 Chi nhánh & ATM SwiftBank",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF94A3B8),
        )
        Text("•", color = Color(0xFF334155))
        Text(
            text = "🛡️ Chuẩn NHNN TT50",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF94A3B8),
        )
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
