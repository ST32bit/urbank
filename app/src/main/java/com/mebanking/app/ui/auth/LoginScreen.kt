package com.mebanking.app.ui.auth

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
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
import com.mebanking.app.ui.home.MEBankingIcons
import com.mebanking.app.ui.theme.MEbankingTheme
import com.mebanking.app.ui.theme.ThemeManager
import com.mebanking.app.ui.theme.ThemeMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Luxury Pearl, Sapphire & Champagne Gold Palette
private val SapphireDeep = Color(0xFF1E3A8A)
private val SapphireRoyal = Color(0xFF2563EB)
private val IndigoVibrant = Color(0xFF4338CA)
private val ChampagneGold = Color(0xFFD97706)
private val ChampagneGoldLight = Color(0xFFFDE68A)
private val MidnightSlate = Color(0xFF0F172A)
private val CoolGray = Color(0xFF64748B)
private val PearlWhite = Color(0xFFFCFCFA)
private val SoftSapphireMist = Color(0xFFEAF1FF)
private val ChampagneCream = Color(0xFFFDF3DE)
private val InputBorderLight = Color(0xFFCBD5E1)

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

    val primaryText = if (isDark) Color(0xFFF8FAFC) else MidnightSlate
    val secondaryText = if (isDark) Color(0xFF94A3B8) else CoolGray
    val accentBlue = if (isDark) Color(0xFF60A5FA) else SapphireRoyal
    val frostedCardBg = if (isDark) Color(0xFF111A2E).copy(alpha = 0.86f) else Color.White.copy(alpha = 0.82f)
    val frostedInputBg = if (isDark) Color(0xFF0B1222).copy(alpha = 0.88f) else Color.White.copy(alpha = 0.90f)
    val unfocusedBorderColor = if (isDark) Color(0xFF334155) else InputBorderLight

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Luxury Pearl -> Sapphire -> Champagne Gold Backdrop + Ultra-thin Guilloche Curves
        PearlSapphireGoldBackdrop(isDark = isDark)

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                // Minimal Frosted Theme Toggle Button (Top-Right)
                Surface(
                    shape = CircleShape,
                    color = if (isDark) Color(0xFF1E293B).copy(alpha = 0.82f) else Color.White.copy(alpha = 0.82f),
                    border = BorderStroke(
                        1.dp,
                        Brush.linearGradient(
                            listOf(
                                ChampagneGoldLight.copy(alpha = 0.7f),
                                if (isDark) Color(0xFF3B82F6).copy(alpha = 0.4f) else Color(0xFFBFDBFE),
                            ),
                        ),
                    ),
                    shadowElevation = if (isDark) 0.dp else 4.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 14.dp, end = 20.dp),
                ) {
                    IconButton(
                        onClick = { ThemeManager.toggleTheme(isDark) },
                        modifier = Modifier.size(38.dp),
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Đổi giao diện",
                            tint = if (isDark) Color(0xFFFBBF24) else SapphireDeep,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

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

                    // 2. Royal Brand Header: 3D Sapphire Glass Shield + Gold/Sapphire Subtitle + Frosted Offline Badge
                    BrandHeader(
                        primaryText = primaryText,
                        isDark = isDark,
                    )

                    Spacer(Modifier.height(18.dp))

                    // 3. Frosted Glass Login Form Card
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = frostedCardBg,
                        border = BorderStroke(
                            width = 1.2.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = if (isDark) 0.22f else 0.95f),
                                    Color(0xFFBFDBFE).copy(alpha = if (isDark) 0.30f else 0.75f),
                                    ChampagneGoldLight.copy(alpha = if (isDark) 0.35f else 0.80f),
                                    Color.White.copy(alpha = if (isDark) 0.18f else 0.90f),
                                ),
                            ),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = if (isDark) 12.dp else 20.dp,
                                shape = RoundedCornerShape(24.dp),
                                ambientColor = SapphireDeep.copy(alpha = 0.10f),
                                spotColor = ChampagneGold.copy(alpha = 0.08f),
                            ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                        ) {
                            Text(
                                text = "Đăng nhập",
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFFF8FAFC) else SapphireDeep,
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "Truy cập tài khoản MEbanking của bạn",
                                fontSize = 12.5.sp,
                                color = secondaryText,
                            )

                            Spacer(Modifier.height(16.dp))

                            // Input 1: Username (16dp rounded, Sapphire-Gold focused gradient border)
                            LuxuryGlassInputField(
                                label = "Tên đăng nhập",
                                value = uiState.username,
                                onValueChange = onUsernameChanged,
                                placeholder = "Nhập tên đăng nhập",
                                leadingIcon = Icons.Rounded.Person,
                                enabled = !uiState.isSubmitting,
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next,
                                isDark = isDark,
                                containerBg = frostedInputBg,
                                unfocusedBorderColor = unfocusedBorderColor,
                                primaryText = primaryText,
                                secondaryText = secondaryText,
                                accentBlue = accentBlue,
                            )

                            Spacer(Modifier.height(12.dp))

                            // Input 2: Password
                            LuxuryGlassInputField(
                                label = "Mật khẩu",
                                value = uiState.password,
                                onValueChange = onPasswordChanged,
                                placeholder = "Nhập mật khẩu",
                                leadingIcon = Icons.Rounded.Lock,
                                enabled = !uiState.isSubmitting,
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done,
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (passwordVisible) "Ẩn mật khẩu" else "Hiện mật khẩu",
                                            tint = accentBlue,
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                },
                                isDark = isDark,
                                containerBg = frostedInputBg,
                                unfocusedBorderColor = unfocusedBorderColor,
                                primaryText = primaryText,
                                secondaryText = secondaryText,
                                accentBlue = accentBlue,
                            )

                            if (uiState.errorMessage != null) {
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
                                            text = uiState.errorMessage,
                                            color = if (isDark) Color(0xFFFEE2E2) else Color(0xFF991B1B),
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            // Action Row: Vibrant Sapphire/Indigo Gradient CTA + Frosted Glass Biometric Button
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
                                        disabledContainerColor = SapphireRoyal.copy(alpha = 0.35f),
                                        disabledContentColor = Color.White.copy(alpha = 0.85f),
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .then(
                                            if (uiState.canSubmit) {
                                                Modifier.shadow(
                                                    elevation = 10.dp,
                                                    shape = RoundedCornerShape(16.dp),
                                                    ambientColor = SapphireRoyal.copy(alpha = 0.35f),
                                                    spotColor = IndigoVibrant.copy(alpha = 0.35f),
                                                )
                                            } else {
                                                Modifier
                                            },
                                        ),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .then(
                                                if (uiState.canSubmit) {
                                                    Modifier.background(
                                                        Brush.horizontalGradient(
                                                            listOf(SapphireDeep, SapphireRoyal, IndigoVibrant),
                                                        ),
                                                    )
                                                } else {
                                                    Modifier
                                                },
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (uiState.isSubmitting) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(21.dp),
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

                                // Frosted Glass Fingerprint Button
                                Surface(
                                    onClick = onBiometricLogin,
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isDark) Color(0xFF1E293B).copy(alpha = 0.82f) else Color.White.copy(alpha = 0.85f),
                                    border = BorderStroke(
                                        1.dp,
                                        Brush.linearGradient(
                                            listOf(
                                                accentBlue.copy(alpha = 0.55f),
                                                ChampagneGold.copy(alpha = 0.45f),
                                            ),
                                        ),
                                    ),
                                    shadowElevation = if (isDark) 0.dp else 4.dp,
                                    modifier = Modifier.size(50.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Fingerprint,
                                            contentDescription = "Đăng nhập bằng vân tay",
                                            tint = accentBlue,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // 4. Dark Glassmorphism "Tài khoản dùng thử" Card
                    DarkGlassDemoCredentialsCard(
                        currentUsername = uiState.username,
                        onFillDemoCredentials = onFillDemoCredentials,
                    )

                    Spacer(Modifier.height(14.dp))

                    // 5. Refined Balanced VIP Footer (never wraps awkwardly)
                    LoginFooter(isDark = isDark)

                    Spacer(Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun PearlSapphireGoldBackdrop(isDark: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = if (isDark) {
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF060A17), Color(0xFF0D152C), Color(0xFF151E38)),
                        start = Offset(0f, 0f),
                        end = Offset(1000f, 2200f),
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(PearlWhite, SoftSapphireMist, ChampagneCream),
                        start = Offset(0f, 0f),
                        end = Offset(1000f, 2200f),
                    )
                },
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft Sapphire & Champagne Gold ambient glows
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF3B82F6).copy(alpha = if (isDark) 0.16f else 0.14f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.18f, h * 0.14f),
                    radius = w * 0.72f,
                ),
                center = Offset(w * 0.18f, h * 0.14f),
                radius = w * 0.72f,
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFF59E0B).copy(alpha = if (isDark) 0.10f else 0.13f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.86f, h * 0.78f),
                    radius = w * 0.75f,
                ),
                center = Offset(w * 0.86f, h * 0.78f),
                radius = w * 0.75f,
            )

            // Ultra-thin layered Guilloche security wave lines (Navy & Champagne Gold)
            val navyStroke = Stroke(width = 0.85.dp.toPx(), cap = StrokeCap.Round)
            val goldStroke = Stroke(width = 0.75.dp.toPx(), cap = StrokeCap.Round)

            for (i in 0 until 7) {
                val baseY = h * (0.12f + i * 0.125f)
                val amp = h * (0.028f + (i % 3) * 0.008f)
                val phase = i * 0.65f
                val path = Path()
                val steps = 48
                for (s in 0..steps) {
                    val t = s.toFloat() / steps
                    val x = w * t
                    val y = baseY +
                        sin(t * 2f * PI.toFloat() + phase) * amp +
                        cos(t * 4f * PI.toFloat() - phase * 0.5f) * (amp * 0.35f)
                    if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }

                val isGoldLine = i % 2 == 1
                drawPath(
                    path = path,
                    color = if (isGoldLine) {
                        ChampagneGold.copy(alpha = if (isDark) 0.13f else 0.11f)
                    } else {
                        SapphireDeep.copy(alpha = if (isDark) 0.18f else 0.075f)
                    },
                    style = if (isGoldLine) goldStroke else navyStroke,
                )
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
        // 3D Bank Building inside a Sapphire Glassmorphism Shield with Gold Sparkling Rim
        Box(
            modifier = Modifier.size(width = 66.dp, height = 74.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = SapphireDeep.copy(alpha = 0.35f),
                        spotColor = ChampagneGold.copy(alpha = 0.25f),
                    ),
            ) {
                val w = size.width
                val h = size.height

                val shieldPath = Path().apply {
                    moveTo(w * 0.5f, h * 0.04f)
                    cubicTo(w * 0.72f, h * 0.04f, w * 0.89f, h * 0.10f, w * 0.94f, h * 0.15f)
                    lineTo(w * 0.94f, h * 0.52f)
                    cubicTo(w * 0.94f, h * 0.74f, w * 0.70f, h * 0.90f, w * 0.50f, h * 0.96f)
                    cubicTo(w * 0.30f, h * 0.90f, w * 0.06f, h * 0.74f, w * 0.06f, h * 0.52f)
                    lineTo(w * 0.06f, h * 0.15f)
                    cubicTo(w * 0.11f, h * 0.10f, w * 0.28f, h * 0.04f, w * 0.50f, h * 0.04f)
                    close()
                }

                // Sapphire frosted glass fill
                drawPath(
                    path = shieldPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1E3A8A),
                            Color(0xFF2563EB).copy(alpha = 0.94f),
                            Color(0xFF172554),
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(w, h),
                    ),
                )

                // Diagonal light reflection across glass shield
                drawPath(
                    path = shieldPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.32f),
                            Color.White.copy(alpha = 0.06f),
                            Color.Transparent,
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(w * 0.75f, h * 0.65f),
                    ),
                )

                // Champagne Gold sparkling border
                drawPath(
                    path = shieldPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            ChampagneGoldLight,
                            ChampagneGold,
                            Color(0xFFFEF3C7),
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(w, h),
                    ),
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            // 3D depth shadow behind bank emblem
            Icon(
                imageVector = Icons.Rounded.AccountBalance,
                contentDescription = null,
                tint = Color(0xFF0B1120).copy(alpha = 0.35f),
                modifier = Modifier
                    .padding(top = 3.dp, start = 2.dp)
                    .size(30.dp),
            )
            Icon(
                imageVector = Icons.Rounded.AccountBalance,
                contentDescription = "MEbanking",
                tint = Color.White,
                modifier = Modifier
                    .padding(bottom = 2.dp)
                    .size(30.dp),
            )
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = "MEbanking",
            fontSize = 27.sp,
            fontWeight = FontWeight.ExtraBold,
            color = primaryText,
            letterSpacing = (-0.5).sp,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(2.dp))

        Text(
            text = "PRIVATE WEALTH & DIGITAL BANKING",
            style = TextStyle(
                brush = Brush.horizontalGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF93C5FD), Color(0xFFFDE68A), Color(0xFFFBBF24))
                    } else {
                        listOf(SapphireDeep, SapphireRoyal, ChampagneGold)
                    },
                ),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
            ),
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(10.dp))

        // Frosted Glass Offline Security Badge with Gold Rim & Glowing Dot
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = if (isDark) Color(0xFF1E293B).copy(alpha = 0.78f) else Color.White.copy(alpha = 0.78f),
            border = BorderStroke(
                1.dp,
                Brush.horizontalGradient(
                    listOf(
                        ChampagneGold.copy(alpha = 0.55f),
                        ChampagneGoldLight.copy(alpha = 0.75f),
                    ),
                ),
            ),
            shadowElevation = if (isDark) 0.dp else 2.dp,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981).copy(alpha = 0.25f)),
                    )
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981)),
                    )
                }
                Text(
                    text = "Hệ thống Ngoại tuyến 100% • Bảo mật Ngân hàng",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isDark) Color(0xFFE2E8F0) else MidnightSlate,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun LuxuryGlassInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    enabled: Boolean,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    isDark: Boolean,
    containerBg: Color,
    unfocusedBorderColor: Color,
    primaryText: Color,
    secondaryText: Color,
    accentBlue: Color,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val iconColor by animateColorAsState(
        targetValue = if (isFocused) accentBlue else secondaryText,
        label = "inputIconTint",
    )

    val borderModifier = if (isFocused) {
        Modifier.border(
            width = 1.5.dp,
            brush = Brush.horizontalGradient(
                listOf(SapphireRoyal, ChampagneGold),
            ),
            shape = RoundedCornerShape(16.dp),
        )
    } else {
        Modifier.border(
            width = 1.dp,
            color = unfocusedBorderColor,
            shape = RoundedCornerShape(16.dp),
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = primaryText,
        )
        Spacer(Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(containerBg)
                .then(borderModifier),
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                interactionSource = interactionSource,
                placeholder = {
                    Text(
                        text = placeholder,
                        color = secondaryText.copy(alpha = 0.7f),
                        fontSize = 14.sp,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(19.dp),
                    )
                },
                trailingIcon = trailingIcon,
                singleLine = true,
                enabled = enabled,
                shape = RoundedCornerShape(16.dp),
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
                    cursorColor = accentBlue,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 50.dp),
            )
        }
    }
}

@Composable
private fun DarkGlassDemoCredentialsCard(
    currentUsername: String,
    onFillDemoCredentials: (String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.linearGradient(
                listOf(
                    ChampagneGold.copy(alpha = 0.65f),
                    SapphireRoyal.copy(alpha = 0.55f),
                    ChampagneGoldLight.copy(alpha = 0.60f),
                ),
            ),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color(0xFF020617).copy(alpha = 0.35f),
                spotColor = SapphireDeep.copy(alpha = 0.30f),
            )
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0A1022).copy(alpha = 0.94f),
                        Color(0xFF141E3B).copy(alpha = 0.92f),
                        Color(0xFF0F172A).copy(alpha = 0.96f),
                    ),
                ),
            ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Tài khoản dùng thử",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    text = "Chạm để điền nhanh",
                    fontSize = 11.5.sp,
                    color = Color(0xFF94A3B8),
                )
            }

            Spacer(Modifier.height(10.dp))

            // Account 1: Phạm Minh Quân (Portrait Avatar)
            DarkDemoProfileRow(
                roleLabel = "Khách hàng cá nhân",
                username = "customer1",
                displayName = "Phạm Minh Quân",
                badgeText = "Khách hàng",
                badgeTint = Color(0xFF93C5FD),
                badgeBg = SapphireRoyal.copy(alpha = 0.24f),
                badgeBorder = Color(0xFF60A5FA).copy(alpha = 0.45f),
                isSelected = currentUsername.equals("customer1", ignoreCase = true),
                onClick = { onFillDemoCredentials("CUSTOMER") },
                avatar = { PortraitAvatarBadge() },
            )

            Spacer(Modifier.height(9.dp))

            // Account 2: Trần Thị Cán Bộ (Metallic Gold Shield Avatar)
            DarkDemoProfileRow(
                roleLabel = "Cán bộ quản trị",
                username = "officer1",
                displayName = "Trần Thị Cán Bộ",
                badgeText = "Quản trị",
                badgeTint = ChampagneGoldLight,
                badgeBg = ChampagneGold.copy(alpha = 0.24f),
                badgeBorder = ChampagneGold.copy(alpha = 0.55f),
                isSelected = currentUsername.equals("officer1", ignoreCase = true),
                onClick = { onFillDemoCredentials("OFFICER") },
                avatar = { GoldShieldAvatarBadge() },
            )
        }
    }
}

@Composable
private fun DarkDemoProfileRow(
    roleLabel: String,
    username: String,
    displayName: String,
    badgeText: String,
    badgeTint: Color,
    badgeBg: Color,
    badgeBorder: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    avatar: @Composable () -> Unit,
) {
    val rowBg = if (isSelected) {
        Color(0xFF1E3A8A).copy(alpha = 0.42f)
    } else {
        Color.White.copy(alpha = 0.05f)
    }
    val rowBorder = if (isSelected) {
        Brush.horizontalGradient(listOf(Color(0xFF60A5FA), ChampagneGoldLight.copy(alpha = 0.8f)))
    } else {
        Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.08f)))
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = rowBg,
        border = BorderStroke(if (isSelected) 1.4.dp else 1.dp, rowBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            avatar()

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Text(
                        text = displayName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeBg,
                        border = BorderStroke(0.8.dp, badgeBorder),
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
                    fontSize = 11.5.sp,
                    color = Color(0xFFCBD5E1),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(10.dp))

            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Đã chọn",
                    tint = Color(0xFF60A5FA),
                    modifier = Modifier.size(21.dp),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .border(
                            width = 1.4.dp,
                            color = Color.White.copy(alpha = 0.28f),
                            shape = CircleShape,
                        ),
                )
            }
        }
    }
}

@Composable
private fun PortraitAvatarBadge() {
    Canvas(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF1E3A8A), Color(0xFF3B82F6)),
                ),
            )
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(listOf(Color(0xFF93C5FD), ChampagneGoldLight)),
                shape = CircleShape,
            ),
    ) {
        val w = size.width
        val h = size.height

        // Tailored dark navy suit shoulders
        val shoulders = Path().apply {
            moveTo(w * 0.14f, h * 1.02f)
            cubicTo(w * 0.18f, h * 0.72f, w * 0.34f, h * 0.65f, w * 0.50f, h * 0.65f)
            cubicTo(w * 0.66f, h * 0.65f, w * 0.82f, h * 0.72f, w * 0.86f, h * 1.02f)
            close()
        }
        drawPath(shoulders, color = Color(0xFF0F172A))

        // Crisp white shirt collar V
        val collar = Path().apply {
            moveTo(w * 0.40f, h * 0.66f)
            lineTo(w * 0.50f, h * 0.84f)
            lineTo(w * 0.60f, h * 0.66f)
            close()
        }
        drawPath(collar, color = Color.White.copy(alpha = 0.92f))

        // Realistic warm portrait head & subtle highlight
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFF6D5BE), Color(0xFFD9A382)),
                center = Offset(w * 0.46f, h * 0.36f),
                radius = w * 0.22f,
            ),
            radius = w * 0.175f,
            center = Offset(w * 0.50f, h * 0.40f),
        )

        // Hair cap
        val hair = Path().apply {
            moveTo(w * 0.32f, h * 0.38f)
            cubicTo(w * 0.32f, h * 0.21f, w * 0.68f, h * 0.21f, w * 0.68f, h * 0.38f)
            cubicTo(w * 0.62f, h * 0.30f, w * 0.42f, h * 0.28f, w * 0.32f, h * 0.38f)
            close()
        }
        drawPath(hair, color = Color(0xFF1E293B))
    }
}

@Composable
private fun GoldShieldAvatarBadge() {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF78350F).copy(alpha = 0.55f), Color(0xFFB45309).copy(alpha = 0.35f)),
                ),
            )
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(listOf(ChampagneGoldLight, ChampagneGold)),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(22.dp)) {
            val w = size.width
            val h = size.height
            val shield = Path().apply {
                moveTo(w * 0.50f, h * 0.06f)
                lineTo(w * 0.88f, h * 0.22f)
                lineTo(w * 0.88f, h * 0.52f)
                cubicTo(w * 0.88f, h * 0.74f, w * 0.68f, h * 0.89f, w * 0.50f, h * 0.95f)
                cubicTo(w * 0.32f, h * 0.89f, w * 0.12f, h * 0.74f, w * 0.12f, h * 0.52f)
                lineTo(w * 0.12f, h * 0.22f)
                close()
            }
            drawPath(
                path = shield,
                brush = Brush.linearGradient(
                    listOf(ChampagneGoldLight, Color(0xFFF59E0B), Color(0xFFB45309)),
                ),
            )
            // Inner crisp check/star emblem
            val star = Path().apply {
                moveTo(w * 0.36f, h * 0.52f)
                lineTo(w * 0.46f, h * 0.62f)
                lineTo(w * 0.66f, h * 0.40f)
            }
            drawPath(
                path = star,
                color = Color(0xFF451A03),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
        }
    }
}

@Composable
private fun LoginFooter(isDark: Boolean) {
    val textColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val goldIcon = if (isDark) ChampagneGoldLight else ChampagneGold
    val sapphireIcon = if (isDark) Color(0xFF60A5FA) else SapphireDeep

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = MEBankingIcons.Phone,
                    contentDescription = null,
                    tint = goldIcon,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = "Hotline VIP 1900 8888",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = textColor,
                )
            }

            Text(text = "•", fontSize = 11.sp, color = textColor.copy(alpha = 0.6f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = MEBankingIcons.MapPin,
                    contentDescription = null,
                    tint = sapphireIcon,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = "Chi nhánh & ATM MEbanking",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = textColor,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = MEBankingIcons.ShieldCheck,
                contentDescription = null,
                tint = goldIcon,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = "Bảo mật chuẩn NHNN TT50",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = textColor,
            )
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
