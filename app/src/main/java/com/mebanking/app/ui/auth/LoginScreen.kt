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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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

// SwiftBank Pro VIP Color Palette
private val ForestPrimary = Color(0xFF064E3B)
private val DeepForest = Color(0xFF022C22)
private val MintNeon = Color(0xFF00D09C)
private val GoldAccent = Color(0xFFF59E0B)
private val GlassCardBg = Color(0xFF132A24).copy(alpha = 0.95f)
private val DarkBg = Color(0xFF0A1815)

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

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DarkBg,
                            DeepForest,
                            Color(0xFF041E17),
                        )
                    )
                )
                .padding(innerPadding),
        ) {
            // Quick Theme Switcher (Dark / Light) in Login Screen
            val currentThemeMode by ThemeManager.themeMode.collectAsState()
            val isDark = when (currentThemeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.25f),
                border = BorderStroke(1.dp, MintNeon.copy(alpha = 0.35f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),
            ) {
                IconButton(
                    onClick = { ThemeManager.toggleTheme(isDark) },
                    modifier = Modifier.size(40.dp),
                ) {
                    Text(if (isDark) "☀️" else "🌙", fontSize = 18.sp)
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
                BrandHeader()

                Spacer(Modifier.height(28.dp))

                // VIP Credentials Form Card
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = GlassCardBg),
                    border = BorderStroke(1.dp, MintNeon.copy(alpha = 0.35f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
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
                                        .background(MintNeon),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "ĐĂNG NHẬP BẢO MẬT",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MintNeon,
                                    letterSpacing = 1.2.sp,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MintNeon.copy(alpha = 0.15f),
                            ) {
                                Text(
                                    text = "FIDO2 • 256-bit",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MintNeon,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        OutlinedTextField(
                            value = uiState.username,
                            onValueChange = onUsernameChanged,
                            label = { Text("Tên đăng nhập", color = Color(0xFF94A3B8)) },
                            leadingIcon = {
                                Text("👤", modifier = Modifier.padding(start = 6.dp))
                            },
                            singleLine = true,
                            enabled = !uiState.isSubmitting,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next,
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MintNeon,
                                unfocusedBorderColor = Color(0xFF1E3A34),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                cursorColor = MintNeon,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = uiState.password,
                            onValueChange = onPasswordChanged,
                            label = { Text("Mật khẩu", color = Color(0xFF94A3B8)) },
                            leadingIcon = {
                                Text("🔒", modifier = Modifier.padding(start = 6.dp))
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
                                TextButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Text(
                                        if (passwordVisible) "🙈 Ẩn" else "👁️ Hiện",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MintNeon,
                                    )
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MintNeon,
                                unfocusedBorderColor = Color(0xFF1E3A34),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                cursorColor = MintNeon,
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
                            border = BorderStroke(1.dp, MintNeon.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MintNeon),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Text(
                                text = "🧬 Đăng nhập 1-chạm Sinh trắc học VIP",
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

@Composable
private fun BrandHeader() {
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
                            Color(0xFF00D09C).copy(alpha = 0.3f),
                            Color(0xFF064E3B),
                            Color(0xFF022C22),
                        )
                    )
                )
                .border(2.5.dp, MintNeon, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "🏛️",
                style = MaterialTheme.typography.headlineLarge,
                fontSize = 38.sp,
            )
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = "M.Ebanking",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            letterSpacing = (-0.5).sp,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "PRIVATE WEALTH & DIGITAL SUPER BANKING",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
            textAlign = TextAlign.Center,
            color = MintNeon,
        )

        Spacer(Modifier.height(10.dp))

        // Security Status Pill
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF064E3B).copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MintNeon.copy(alpha = 0.4f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MintNeon)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Hệ thống Ngoại tuyến 100% • Bảo mật Cấp độ Ngân hàng",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFE2E8F0),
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
        border = BorderStroke(1.dp, Color(0xFF1E3A34)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("👑", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.width(8.dp))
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
                badgeText = "VIP Platinum 👑",
                badgeColor = GoldAccent,
                emoji = "👤",
                isSelected = currentUsername.equals("customer1", ignoreCase = true),
                onClick = { onFillDemoCredentials("CUSTOMER") },
            )

            Spacer(Modifier.height(10.dp))

            // Officer Demo Profile Card
            DemoProfileRow(
                roleLabel = "Cán bộ Quản trị Ngân hàng",
                username = "officer1",
                displayName = "Trần Thị Cán Bộ",
                badgeText = "Admin Officer 🛡️",
                badgeColor = MintNeon,
                emoji = "🛡️",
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
    emoji: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) Color(0xFF064E3B).copy(alpha = 0.6f) else Color(0xFF0F2620),
        border = BorderStroke(
            1.5.dp,
            if (isSelected) MintNeon else Color(0xFF1E3A34),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) Brush.radialGradient(listOf(MintNeon, ForestPrimary))
                        else Brush.radialGradient(listOf(Color(0xFF1E3A34), DeepForest))
                    )
                    .border(1.dp, if (isSelected) MintNeon else Color.Transparent, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(emoji, style = MaterialTheme.typography.titleMedium)
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = badgeColor.copy(alpha = 0.2f),
                        border = BorderStroke(0.8.dp, badgeColor),
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$roleLabel • $username",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8),
                )
            }

            Text(
                text = if (isSelected) "✓ Đã chọn" else "Chọn",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) MintNeon else Color(0xFF64748B),
            )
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
