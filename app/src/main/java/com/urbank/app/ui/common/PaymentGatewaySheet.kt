package com.urbank.app.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urbank.app.UrBankApplication
import com.urbank.app.domain.util.CurrencyFormatter
import com.urbank.app.ui.theme.CosmicCardSolid
import com.urbank.app.ui.theme.CosmicControlBg
import com.urbank.app.ui.theme.IceMist
import com.urbank.app.ui.theme.SapphireGlow
import com.urbank.app.ui.theme.StellarCyan
import com.urbank.app.ui.theme.rememberIsDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    orderType: String = "topup",
    onDismiss: () -> Unit,
    onGatewayConfirmed: (SandboxGatewayMode, String) -> Unit,
) {
    val isDark = rememberIsDarkTheme()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appContainer = (context.applicationContext as? UrBankApplication)?.container
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedMode by remember(initialMode) { mutableStateOf(initialMode) }
    var cardNumber by remember { mutableStateOf("4242 4242 4242 4242") }
    var cardExpiry by remember { mutableStateOf("12/28") }
    var cardCvv by remember { mutableStateOf("888") }
    var cardHolder by remember { mutableStateOf("PHAM MINH QUAN") }
    var intlCards by remember { mutableStateOf<List<com.urbank.app.domain.model.BankCard>>(emptyList()) }
    var selectedIntlCardId by remember { mutableStateOf<Long?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var qrSecondsLeft by remember { mutableIntStateOf(180) }

    LaunchedEffect(appContainer) {
        val uid = appContainer?.sessionManager?.currentSession?.userId ?: return@LaunchedEffect
        runCatching { appContainer.cardRepository.seedDefaultsIfEmpty(uid) }
        val loaded = runCatching {
            appContainer.cardRepository.observeCardsByUserId(uid).let { flow ->
                var result = emptyList<com.urbank.app.domain.model.BankCard>()
                kotlinx.coroutines.withTimeoutOrNull(500L) {
                    flow.collect { list ->
                        result = list.filter { it.cardType.supportsInternational }
                        throw kotlinx.coroutines.CancellationException("done")
                    }
                }
                result
            }
        }.getOrDefault(emptyList())
        if (loaded.isNotEmpty()) {
            intlCards = loaded
            val preferred = loaded.firstOrNull { !it.isLocked && it.isInternationalPaymentEnabled } ?: loaded.first()
            selectedIntlCardId = preferred.id
            cardNumber = preferred.cardNumber
            cardExpiry = preferred.expiryDate
            cardCvv = preferred.cvv
            cardHolder = preferred.cardHolderName
        }
    }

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
                val txnRef = remember(amount, orderDescription) {
                    "UB${System.currentTimeMillis().toString().takeLast(8)}"
                }
                val signedRequest = remember(amount, orderDescription, txnRef, orderType) {
                    VnPaySandboxSigner.buildSignedPaymentRequest(
                        amountVnd = amount,
                        orderInfo = orderDescription,
                        txnRef = txnRef,
                        orderType = orderType,
                    )
                }
                val qrBitmap = remember(signedRequest.paymentUrl) {
                    renderSandboxQrBitmap(signedRequest.paymentUrl, 320)
                }
                var showWebViewSandbox by remember { mutableStateOf(false) }

                // VNPay 2.1.0 Sandbox QR + HMAC-SHA512 WebView card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isDark) Color(0xFF0C1631) else Color(0xFFF8FAFC),
                    border = BorderStroke(0.8.dp, mutedInk.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "VNPay API 2.1.0 Sandbox • HMAC-SHA512",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                        )
                        if (showWebViewSandbox) {
                            androidx.compose.ui.viewinterop.AndroidView(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                factory = { ctx ->
                                    android.webkit.WebView(ctx).apply {
                                        settings.javaScriptEnabled = true
                                        webViewClient = object : android.webkit.WebViewClient() {
                                            override fun shouldOverrideUrlLoading(
                                                view: android.webkit.WebView?,
                                                request: android.webkit.WebResourceRequest?,
                                            ): Boolean {
                                                val urlStr = request?.url?.toString() ?: return false
                                                if (urlStr.startsWith("urbank://vnpay-return")) {
                                                    val uri = android.net.Uri.parse(urlStr)
                                                    val respCode = uri.getQueryParameter("vnp_ResponseCode")
                                                    if (respCode == "00" && VnPaySandboxSigner.verifyReturnUri(uri)) {
                                                        onGatewayConfirmed(selectedMode, "VNPay Sandbox ($txnRef)")
                                                    } else {
                                                        errorText = "VNPay trả về mã $respCode (không thành công)"
                                                    }
                                                    showWebViewSandbox = false
                                                    return true
                                                }
                                                return false
                                            }
                                        }
                                        loadUrl(signedRequest.paymentUrl)
                                    }
                                },
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(144.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White)
                                    .border(1.5.dp, Color(0xFF1D4ED8), RoundedCornerShape(14.dp))
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (qrBitmap != null) {
                                    androidx.compose.foundation.Image(
                                        bitmap = qrBitmap.asImageBitmap(),
                                        contentDescription = "VNPay QR Sandbox",
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.QrCode2,
                                        contentDescription = "VNPay QR",
                                        tint = Color(0xFF0F172A),
                                        modifier = Modifier.size(88.dp),
                                    )
                                }
                            }
                        }

                        Text(
                            text = "TxnRef: $txnRef • Hash: ${signedRequest.secureHash.take(16)}...",
                            fontSize = 10.5.sp,
                            fontFamily = FontFamily.Monospace,
                            color = mutedInk,
                        )
                        Text(
                            text = "Mã QR ký số HMAC-SHA512 chuẩn VNPay 2.1.0 (${qrSecondsLeft}s). Hỗ trợ xác nhận sandbox nội bộ hoặc mở WebView sandbox.vnpayment.vn.",
                            fontSize = 11.sp,
                            color = mutedInk,
                            textAlign = TextAlign.Center,
                        )
                        TextButton(
                            onClick = { showWebViewSandbox = !showWebViewSandbox },
                        ) {
                            Text(
                                text = if (showWebViewSandbox) "Quay lại mã QR Sandbox" else "Mở cổng WebView sandbox.vnpayment.vn",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            } else {
                // Stripe Card Sandbox Form (Visa / Mastercard Quốc tế)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (intlCards.isNotEmpty()) {
                        Text(
                            text = "Chọn thẻ Quốc tế Visa / Mastercard của bạn:",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = mutedInk,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            intlCards.take(2).forEach { card ->
                                val picked = selectedIntlCardId == card.id
                                Surface(
                                    onClick = {
                                        selectedIntlCardId = card.id
                                        cardNumber = card.cardNumber
                                        cardExpiry = card.expiryDate
                                        cardCvv = card.cvv
                                        cardHolder = card.cardHolderName
                                        errorText = null
                                        appContainer?.sessionManager?.currentSession?.userId?.let { uid ->
                                            appContainer.cardRepository.setSelectedCardForUser(uid, card.id)
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (picked) accent.copy(alpha = 0.14f) else if (isDark) CosmicControlBg else Color(0xFFF8FAFC),
                                    border = BorderStroke(1.dp, if (picked) accent else mutedInk.copy(alpha = 0.3f)),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                                        Text(
                                            text = card.cardType.badge,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (picked) accent else primaryInk,
                                        )
                                        Text(
                                            text = "•••• ${card.cardNumber.replace(" ", "").takeLast(4)}",
                                            fontSize = 10.5.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = mutedInk,
                                        )
                                    }
                                }
                            }
                        }
                    }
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
                        scope.launch {
                            val uid = appContainer?.sessionManager?.currentSession?.userId
                            if (uid != null && selectedMode == SandboxGatewayMode.STRIPE_CARD) {
                                selectedIntlCardId?.let { cardId ->
                                    appContainer.cardRepository.setSelectedCardForUser(uid, cardId)
                                }
                                val intlCheck = appContainer.cardRepository.checkInternationalPaymentAllowed(uid)
                                if (intlCheck.isFailure) {
                                    errorText = intlCheck.exceptionOrNull()?.message ?: "Thanh toán quốc tế đang tắt"
                                    return@launch
                                }
                            }
                            if (selectedMode == SandboxGatewayMode.STRIPE_CARD) {
                                val digits = cardNumber.filter(Char::isDigit)
                                if (digits.length < 12 || cardExpiry.length < 4 || cardCvv.length < 3 || cardHolder.isBlank()) {
                                    errorText = "Vui lòng nhập đầy đủ thông tin thẻ Stripe hợp lệ"
                                    return@launch
                                }
                                onGatewayConfirmed(
                                    selectedMode,
                                    "Stripe •••• ${digits.takeLast(4)}",
                                )
                            } else {
                                onGatewayConfirmed(selectedMode, "VNPay QR Sandbox")
                            }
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
                        text = if (selectedMode == SandboxGatewayMode.VNPAY_QR) "Xác nhận Sandbox" else "Thanh toán Stripe",
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

data class VnPaySignedRequest(
    val txnRef: String,
    val paymentUrl: String,
    val secureHash: String,
)

object VnPaySandboxSigner {
    private const val SANDBOX_BASE_URL = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html"
    private const val DEMO_TMN_CODE = "URBANK21"
    private const val DEMO_HASH_SECRET = "URBANKVNPAYSANDBOXSECRET2026TEST"

    fun buildSignedPaymentRequest(
        amountVnd: Long,
        orderInfo: String,
        txnRef: String,
        orderType: String = "topup",
    ): VnPaySignedRequest {
        val formatter = java.text.SimpleDateFormat("yyyyMMddHHmmss", java.util.Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
        }
        val createDate = formatter.format(java.util.Date())
        val params = java.util.TreeMap<String, String>().apply {
            put("vnp_Version", "2.1.0")
            put("vnp_Command", "pay")
            put("vnp_TmnCode", DEMO_TMN_CODE)
            put("vnp_Amount", (amountVnd.coerceAtLeast(1000L) * 100L).toString())
            put("vnp_CurrCode", "VND")
            put("vnp_TxnRef", txnRef)
            put("vnp_OrderInfo", orderInfo.ifBlank { "Thanh toan UrBank $txnRef" })
            put("vnp_OrderType", orderType.ifBlank { "topup" })
            put("vnp_Locale", "vn")
            put("vnp_ReturnUrl", "urbank://vnpay-return")
            put("vnp_IpAddr", "127.0.0.1")
            put("vnp_CreateDate", createDate)
        }
        val queryString = params.entries.joinToString("&") { (k, v) ->
            "${java.net.URLEncoder.encode(k, "UTF-8")}=${java.net.URLEncoder.encode(v, "UTF-8")}"
        }
        val secureHash = hmacSha512(DEMO_HASH_SECRET, queryString)
        return VnPaySignedRequest(
            txnRef = txnRef,
            paymentUrl = "$SANDBOX_BASE_URL?$queryString&vnp_SecureHash=$secureHash",
            secureHash = secureHash,
        )
    }

    fun verifyReturnUri(uri: android.net.Uri): Boolean {
        val providedHash = uri.getQueryParameter("vnp_SecureHash") ?: return false
        val sorted = java.util.TreeMap<String, String>()
        for (name in uri.queryParameterNames) {
            if (name != "vnp_SecureHash" && name != "vnp_SecureHashType") {
                uri.getQueryParameter(name)?.let { sorted[name] = it }
            }
        }
        val hashData = sorted.entries.joinToString("&") { (k, v) ->
            "${java.net.URLEncoder.encode(k, "UTF-8")}=${java.net.URLEncoder.encode(v, "UTF-8")}"
        }
        val computed = hmacSha512(DEMO_HASH_SECRET, hashData)
        return computed.equals(providedHash, ignoreCase = true)
    }

    private fun hmacSha512(secret: String, data: String): String {
        val mac = javax.crypto.Mac.getInstance("HmacSHA512")
        mac.init(javax.crypto.spec.SecretKeySpec(secret.toByteArray(Charsets.UTF_8), "HmacSHA512"))
        return mac.doFinal(data.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    }
}

private fun renderSandboxQrBitmap(payload: String, sizePx: Int): android.graphics.Bitmap? {
    return try {
        val hints = mapOf(
            com.google.zxing.EncodeHintType.ERROR_CORRECTION to com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.M,
            com.google.zxing.EncodeHintType.MARGIN to 1,
        )
        val matrix = com.google.zxing.qrcode.QRCodeWriter()
            .encode(payload, com.google.zxing.BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val pixels = IntArray(sizePx * sizePx)
        for (y in 0 until sizePx) {
            val offset = y * sizePx
            for (x in 0 until sizePx) {
                pixels[offset + x] = if (matrix.get(x, y)) 0xFF0F172A.toInt() else 0xFFFFFFFF.toInt()
            }
        }
        android.graphics.Bitmap.createBitmap(pixels, sizePx, sizePx, android.graphics.Bitmap.Config.ARGB_8888)
    } catch (_: Throwable) {
        null
    }
}
