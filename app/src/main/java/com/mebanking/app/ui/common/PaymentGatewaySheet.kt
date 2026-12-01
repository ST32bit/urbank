package com.mebanking.app.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.IceMist
import com.mebanking.app.ui.theme.SapphireGlow
import com.mebanking.app.ui.theme.StellarCyan
import com.mebanking.app.ui.theme.rememberIsDarkTheme
import kotlinx.coroutines.delay

enum class SandboxGatewayMode(val label: String) {
    VNPAY_QR("VNPay QR"),
    STRIPE_CARD("Thẻ Quốc tế Stripe"),
}

/**
 * Interactive VNPay QR & Stripe International Card Sandbox BottomSheet.
 * Verifies payment method details before routing to 2FA Smart OTP / saving the transaction.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentGatewaySheet(
    amount: Long,
    orderDescription: String,
    initialMode: SandboxGatewayMode = SandboxGatewayMode.VNPAY_QR,
    onDismiss: () -> Unit,
    onGatewayConfirmed: (SandboxGatewayMode, String) -> Unit,
) {
    val isDark = rememberIsDarkTheme()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedMode by remember(initialMode) { mutableStateOf(initialMode) }
    var cardNumber by remember { mutableStateOf("4242 4242 4242 4242") }
    var cardExpiry by remember { mutableStateOf("12/28") }
    var cardCvv by remember { mutableStateOf("888") }
    var cardHolder by remember { mutableStateOf("PHAM MINH QUAN") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var qrSecondsLeft by remember { mutableIntStateOf(180) }

    LaunchedEffect(selectedMode) {
        if (selectedMode == SandboxGatewayMode.VNPAY_QR) {
            qrSecondsLeft = 180
            while (qrSecondsLeft > 0) {
                delay(1000L)
                qrSecondsLeft--
            }
        }
    }

    val containerBg = if (isDark) CosmicCardSolid else Color.White
    val primaryInk = if (isDark) Color.White else Color(0xFF0F172A)
    val mutedInk = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val accent = if (isDark) StellarCyan else Color(0xFF1E3A8A)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = containerBg,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cổng Thanh Toán Sandbox",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryInk,
                    )
                    Text(
                        text = orderDescription,
                        fontSize = 12.sp,
                        color = mutedInk,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isDark) Color(0xFF064E3B).copy(alpha = 0.45f) else Color(0xFFECFDF5),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "PCI-DSS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981),
                        )
                    }
                }
            }

            // Amount summary banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isDark) CosmicControlBg else Color(0xFFEFF6FF),
                border = BorderStroke(0.8.dp, if (isDark) SapphireGlow.copy(alpha = 0.25f) else Color(0xFFBFDBFE)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Tổng thanh toán", fontSize = 13.sp, color = mutedInk)
                    Text(
                        text = CurrencyFormatter.formatVnd(amount),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) IceMist else Color(0xFF1E3A8A),
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }
            }

            // Gateway Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SandboxGatewayMode.entries.forEach { mode ->
                    val selected = selectedMode == mode
                    Surface(
                        onClick = {
                            selectedMode = mode
                            errorText = null
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) {
                            if (isDark) Color(0xFF1E3A8A).copy(alpha = 0.55f) else Color(0xFFEFF6FF)
                        } else {
                            if (isDark) CosmicControlBg.copy(alpha = 0.5f) else Color(0xFFF8FAFC)
                        },
                        border = BorderStroke(
                            width = if (selected) 1.4.dp else 0.8.dp,
                            color = if (selected) accent else mutedInk.copy(alpha = 0.3f),
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (mode == SandboxGatewayMode.VNPAY_QR) Icons.Rounded.QrCode2 else Icons.Rounded.CreditCard,
                                contentDescription = null,
                                tint = if (selected) accent else mutedInk,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = mode.label,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) primaryInk else mutedInk,
                            )
                        }
                    }
                }
            }

            if (selectedMode == SandboxGatewayMode.VNPAY_QR) {
                // VNPay QR Sandbox card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isDark) Color(0xFF0C1631) else Color(0xFFF8FAFC),
                    border = BorderStroke(0.8.dp, mutedInk.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(136.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .border(1.5.dp, Color(0xFF1D4ED8), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Rounded.QrCode2,
                                    contentDescription = "VNPay QR",
                                    tint = Color(0xFF0F172A),
                                    modifier = Modifier.size(88.dp),
                                )
                                Text(
                                    text = "VNPAY-QR",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1D4ED8),
                                )
                            }
                        }
                        Text(
                            text = "Quét mã bằng ứng dụng ngân hàng hoặc bấm xác nhận bên dưới (hết hạn sau ${qrSecondsLeft}s)",
                            fontSize = 11.5.sp,
                            color = mutedInk,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                // Stripe Card Sandbox Form
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = cardNumber,
                        onValueChange = { cardNumber = it.take(19); errorText = null },
                        label = { Text("Số thẻ quốc tế (Visa / Mastercard)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontFamily = FontFamily.Monospace),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = cardExpiry,
                            onValueChange = { cardExpiry = it.take(5); errorText = null },
                            label = { Text("MM/YY") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = cardCvv,
                            onValueChange = { cardCvv = it.filter(Char::isDigit).take(4); errorText = null },
                            label = { Text("CVV") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    OutlinedTextField(
                        value = cardHolder,
                        onValueChange = { cardHolder = it.uppercase(); errorText = null },
                        label = { Text("Tên in trên thẻ") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            errorText?.let { err ->
                Text(err, color = Color(0xFFEF4444), fontSize = 12.sp)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Text("Hủy")
                }
                Button(
                    onClick = {
                        if (selectedMode == SandboxGatewayMode.STRIPE_CARD) {
                            val digits = cardNumber.filter(Char::isDigit)
                            if (digits.length < 12 || cardExpiry.length < 4 || cardCvv.length < 3 || cardHolder.isBlank()) {
                                errorText = "Vui lòng nhập đầy đủ thông tin thẻ Stripe hợp lệ"
                                return@Button
                            }
                            onGatewayConfirmed(
                                selectedMode,
                                "Stripe •••• ${digits.takeLast(4)}",
                            )
                        } else {
                            onGatewayConfirmed(selectedMode, "VNPay QR Sandbox")
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) Color(0xFF2563EB) else Color(0xFF1E3A8A),
                    ),
                    modifier = Modifier.weight(1.4f).height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (selectedMode == SandboxGatewayMode.VNPAY_QR) "Xác nhận VNPay" else "Thanh toán Stripe",
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
