package com.mebanking.app.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mebanking.app.ui.theme.CosmicActionBlue
import com.mebanking.app.ui.theme.CosmicBorderActive
import com.mebanking.app.ui.theme.CosmicBorderSubtle
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicCrimsonAlert
import com.mebanking.app.ui.theme.CosmicInputBg
import com.mebanking.app.ui.theme.IceMist
import com.mebanking.app.ui.theme.NebulaSapphire
import com.mebanking.app.ui.theme.SapphireGlow
import com.mebanking.app.ui.theme.StellarCyan
import com.mebanking.app.ui.theme.TextPrimaryDark
import com.mebanking.app.ui.theme.TextSecondaryDark
import com.mebanking.app.ui.theme.rememberIsDarkTheme
import kotlinx.coroutines.delay

@Composable
fun OtpVerificationDialog(
    simulatedOtpCode: String,
    isVerifying: Boolean,
    errorMessage: String? = null,
    onConfirm: (String) -> Unit,
    onResend: () -> Unit,
    onDismiss: () -> Unit,
) {
    val isDark = rememberIsDarkTheme()
    var inputCode by remember { mutableStateOf("") }
    var maskDigits by remember { mutableStateOf(false) }
    var secondsRemaining by remember(simulatedOtpCode) { mutableIntStateOf(60) }

    LaunchedEffect(simulatedOtpCode) {
        secondsRemaining = 60
        while (secondsRemaining > 0) {
            delay(1000L)
            secondsRemaining -= 1
        }
    }

    val containerBg = if (isDark) CosmicCardSolid else Color.White
    val primaryInk = if (isDark) TextPrimaryDark else Color(0xFF0F172A)
    val secondaryInk = if (isDark) TextSecondaryDark else Color(0xFF64748B)
    val accentBlue = if (isDark) StellarCyan else CosmicActionBlue
    val keyBg = if (isDark) CosmicControlBg else Color(0xFFF1F5F9)
    val keyBorder = if (isDark) SapphireGlow.copy(alpha = 0.25f) else Color(0xFFE2E8F0)

    Dialog(
        onDismissRequest = { if (!isVerifying) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = containerBg),
            border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 12.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (isDark) CosmicControlBg else Color(0xFFEFF6FF))
                            .border(1.dp, if (isDark) SapphireGlow.copy(alpha = 0.35f) else Color(0xFFBFDBFE), CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = accentBlue,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Xác thực Smart OTP",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryInk,
                        )
                        Text(
                            text = "Bàn phím bảo mật độc lập 6 chữ số",
                            fontSize = 11.5.sp,
                            color = secondaryInk,
                        )
                    }
                    IconButton(
                        onClick = { maskDigits = !maskDigits },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = if (maskDigits) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = "Ẩn/Hiện mã",
                            tint = secondaryInk,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                // Simulated In-App OTP Notification Banner (Offline constraint)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isDark) CosmicInputBg else Color(0xFFEFF6FF),
                    border = BorderStroke(1.dp, if (isDark) CosmicBorderActive else Color(0xFFBFDBFE)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { inputCode = simulatedOtpCode.take(6) },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = "MÃ SMART OTP (CHẠM ĐIỀN NHANH)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentBlue,
                            )
                            Text(
                                text = simulatedOtpCode.chunked(3).joinToString(" "),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 2.sp,
                                color = primaryInk,
                            )
                        }
                        OutlinedButton(
                            onClick = { inputCode = simulatedOtpCode.take(6) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, accentBlue.copy(alpha = 0.55f)),
                        ) {
                            Text("Điền nhanh", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = accentBlue)
                        }
                    }
                }

                // 6-digit visual PIN boxes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    repeat(6) { index ->
                        val char = inputCode.getOrNull(index)
                        val isCurrent = index == inputCode.length && inputCode.length < 6
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDark) CosmicInputBg else Color(0xFFF8FAFC),
                            border = BorderStroke(
                                width = if (isCurrent || char != null) 1.5.dp else 1.dp,
                                color = when {
                                    errorMessage != null -> CosmicCrimsonAlert
                                    isCurrent -> accentBlue
                                    char != null -> if (isDark) SapphireGlow else CosmicActionBlue
                                    else -> keyBorder
                                },
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = when {
                                        char == null -> if (isCurrent) "_" else ""
                                        maskDigits -> "●"
                                        else -> char.toString()
                                    },
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = primaryInk,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }

                // Countdown timer
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Hiệu lực mã OTP:",
                            fontSize = 11.sp,
                            color = secondaryInk,
                        )
                        Text(
                            text = "${secondsRemaining}s",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (secondsRemaining <= 10) CosmicCrimsonAlert else accentBlue,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { secondsRemaining / 60f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = if (secondsRemaining <= 10) CosmicCrimsonAlert else accentBlue,
                        trackColor = if (isDark) CosmicControlBg else Color(0xFFE2E8F0),
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = CosmicCrimsonAlert,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                    )
                }

                if (secondsRemaining == 0) {
                    TextButton(onClick = onResend) {
                        Text("Mã đã hết hạn • Bấm lấy mã mới", color = accentBlue, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Custom In-App Secure Numeric Keypad
                val keypadRows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("CLEAR", "0", "BACK"),
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    keypadRows.forEach { rowKeys ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowKeys.forEach { key ->
                                Surface(
                                    onClick = {
                                        if (isVerifying) return@Surface
                                        when (key) {
                                            "CLEAR" -> inputCode = ""
                                            "BACK" -> if (inputCode.isNotEmpty()) inputCode = inputCode.dropLast(1)
                                            else -> if (inputCode.length < 6) inputCode += key
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = keyBg,
                                    border = BorderStroke(0.8.dp, keyBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        when (key) {
                                            "CLEAR" -> Text(
                                                text = "Xóa hết",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = secondaryInk,
                                            )
                                            "BACK" -> Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                                contentDescription = "Xóa số",
                                                tint = primaryInk,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            else -> Text(
                                                text = key,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = primaryInk,
                                                style = TextStyle(fontFeatureSettings = "tnum"),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Confirm / Cancel actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isVerifying,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, keyBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                    ) {
                        Text("Hủy", color = secondaryInk, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = { onConfirm(inputCode) },
                        enabled = inputCode.length == 6 && !isVerifying && secondsRemaining > 0,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDark) NebulaSapphire else CosmicActionBlue,
                            contentColor = Color.White,
                            disabledContainerColor = if (isDark) CosmicControlBg else Color(0xFFCBD5E1),
                            disabledContentColor = if (isDark) IceMist.copy(alpha = 0.45f) else Color.White,
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(46.dp),
                    ) {
                        if (isVerifying) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Text("Xác thực giao dịch", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
