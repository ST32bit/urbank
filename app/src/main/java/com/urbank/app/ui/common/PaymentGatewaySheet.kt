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
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class SandboxGatewayMode(val label: String) {
    VNPAY_QR("VNPay QR"),
    STRIPE_CARD("Thẻ Quốc tế Stripe"),
}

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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appContainer = (context.applicationContext as? UrBankApplication)?.container
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedMode by remember(initialMode) { mutableStateOf(initialMode) }
    var cardNumber by remember { mutableStateOf("4242 4242 4242 4242") }
    var cardExpiry by remember { mutableStateOf("12/28") }
    var cardCvv by remember { mutableStateOf("888") }
    var cardHolder by remember { mutableStateOf("PHAM MINH QUAN") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var qrSecondsLeft by remember { mutableIntStateOf(180) }
    var showWebViewSandbox by remember { mutableStateOf(false) }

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
                val signedRequest = remember(amount, orderDescription, txnRef) {
                    VnPaySandboxSigner.buildSignedPaymentRequest(
                        amountVnd = amount,
                        orderInfo = orderDescription,
                        txnRef = txnRef,
                    )
                }
                val qrBitmap = remember(signedRequest.paymentUrl) {
                    renderSandboxQrBitmap(signedRequest.paymentUrl, 320)
                }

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
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 18.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Đang mở cổng thanh toán VNPAY...",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = accent,
                                )
                            }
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
                            text = "Mã QR ký số HMAC-SHA512 chuẩn VNPAY (${qrSecondsLeft}s). Vui lòng hoàn tất thanh toán qua cổng VNPAY để hệ thống xác thực chữ ký giao dịch.",
                            fontSize = 11.sp,
                            color = mutedInk,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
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
                        scope.launch {
                            val uid = appContainer?.sessionManager?.currentSession?.userId
                            if (uid != null) {
                                val isAccountLocked = appContainer.securityRepository.observeSettings(uid).firstOrNull()?.isEmergencyLocked == true
                                if (isAccountLocked) {
                                    errorText = "Tài khoản liên kết đang bị khóa. Vui lòng mở khóa tài khoản trước khi thanh toán."
                                    return@launch
                                }
                            }
                            if (uid != null && selectedMode == SandboxGatewayMode.STRIPE_CARD) {
                                val onlineCheck = appContainer.cardRepository.checkOnlinePaymentAllowed(uid)
                                if (onlineCheck.isFailure) {
                                    errorText = onlineCheck.exceptionOrNull()?.message ?: "Thanh toán trực tuyến đang tắt"
                                    return@launch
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
                                showWebViewSandbox = true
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
                        text = if (selectedMode == SandboxGatewayMode.VNPAY_QR) "Mở cổng VNPAY" else "Thanh toán Stripe",
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }

    if (showWebViewSandbox && selectedMode == SandboxGatewayMode.VNPAY_QR) {
        VnPayDirectWebViewDialog(
            amount = amount,
            orderDescription = orderDescription,
            onDismiss = { showWebViewSandbox = false },
            onPaymentSucceeded = { ref ->
                showWebViewSandbox = false
                onGatewayConfirmed(selectedMode, ref)
            },
            onPaymentFailed = { msg ->
                showWebViewSandbox = false
                errorText = msg
            },
        )
    }
}

data class VnPaySignedRequest(
    val txnRef: String,
    val paymentUrl: String,
    val secureHash: String,
)

object VnPaySandboxSigner {
    const val SANDBOX_BASE_URL = "https://sandbox.vnpaytest.vn/paymentv2/vpcpay.html"
    const val RETURN_URL = "https://gating-paternal-porthole.ngrok-free.dev/vnpay_return"
    const val IPN_URL = "https://gating-paternal-porthole.ngrok-free.dev/vnpay_ipn"
    const val LEGACY_RETURN_URL = "urbank://vnpay-return"
    private const val SANDBOX_TMN_CODE = "QTZ7MGN7"
    private const val SANDBOX_HASH_SECRET = "CPIFOVGATWOLHYTXBHDZCYFCPZUPLXPF"

    fun buildSignedPaymentRequest(
        amountVnd: Long,
        orderInfo: String,
        txnRef: String,
    ): VnPaySignedRequest {
        val formatter = java.text.SimpleDateFormat("yyyyMMddHHmmss", java.util.Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
        }
        val nowMs = System.currentTimeMillis()
        val createDate = formatter.format(java.util.Date(nowMs))
        val expireDate = formatter.format(java.util.Date(nowMs + 15 * 60 * 1000L))
        val cleanOrderInfo = sanitizeOrderInfo(orderInfo).ifBlank { "Nap tien UrBank $txnRef" }
        val params = java.util.TreeMap<String, String>().apply {
            put("vnp_Version", "2.1.0")
            put("vnp_Command", "pay")
            put("vnp_TmnCode", SANDBOX_TMN_CODE.trim())
            put("vnp_Amount", (amountVnd.coerceAtLeast(1000L) * 100L).toString())
            put("vnp_CurrCode", "VND")
            put("vnp_TxnRef", txnRef)
            put("vnp_OrderInfo", cleanOrderInfo)
            put("vnp_OrderType", "other")
            put("vnp_Locale", "vn")
            put("vnp_ReturnUrl", RETURN_URL)
            put("vnp_IpAddr", "127.0.0.1")
            put("vnp_CreateDate", createDate)
            put("vnp_ExpireDate", expireDate)
        }
        val charsetName = java.nio.charset.StandardCharsets.UTF_8.name()
        val queryString = params.entries.joinToString("&") { (k, v) ->
            "${java.net.URLEncoder.encode(k, charsetName)}=${java.net.URLEncoder.encode(v, charsetName)}"
        }
        val secureHash = hmacSha512(SANDBOX_HASH_SECRET.trim(), queryString)
        return VnPaySignedRequest(
            txnRef = txnRef,
            paymentUrl = "$SANDBOX_BASE_URL?$queryString&vnp_SecureHash=$secureHash",
            secureHash = secureHash,
        )
    }

    private fun sanitizeOrderInfo(raw: String): String {
        val noD = raw.replace('đ', 'd').replace('Đ', 'D')
        val normalized = java.text.Normalizer.normalize(noD, java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        return normalized
            .replace(Regex("[^A-Za-z0-9 ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(120)
    }

    fun verifyReturnUri(uri: android.net.Uri): Boolean {
        val providedHash = uri.getQueryParameter("vnp_SecureHash") ?: return false
        val sorted = java.util.TreeMap<String, String>()
        for (name in uri.queryParameterNames) {
            if (name != "vnp_SecureHash" && name != "vnp_SecureHashType") {
                val value = uri.getQueryParameter(name)
                if (!value.isNullOrEmpty()) {
                    sorted[name] = value
                }
            }
        }
        val charsetName = java.nio.charset.StandardCharsets.UTF_8.name()
        val hashData = sorted.entries.joinToString("&") { (k, v) ->
            "${java.net.URLEncoder.encode(k, charsetName)}=${java.net.URLEncoder.encode(v, charsetName)}"
        }
        val computed = hmacSha512(SANDBOX_HASH_SECRET.trim(), hashData)
        return computed.equals(providedHash, ignoreCase = true)
    }

    fun isReturnCallbackUrl(urlStr: String): Boolean {
        return urlStr.startsWith(RETURN_URL, ignoreCase = true) ||
            urlStr.startsWith(LEGACY_RETURN_URL, ignoreCase = true) ||
            (urlStr.contains("vnp_ResponseCode=", ignoreCase = true) && urlStr.contains("vnp_SecureHash=", ignoreCase = true))
    }

    suspend fun notifyIpnServerAsync(rawQuery: String?) {
        if (rawQuery.isNullOrBlank()) return
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                val conn = (java.net.URL("$IPN_URL?$rawQuery").openConnection() as java.net.HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 5000
                    readTimeout = 5000
                    setRequestProperty("ngrok-skip-browser-warning", "1")
                }
                conn.responseCode
                conn.disconnect()
            }
        }
    }

    private fun hmacSha512(secret: String, data: String): String {
        val mac = javax.crypto.Mac.getInstance("HmacSHA512")
        mac.init(javax.crypto.spec.SecretKeySpec(secret.toByteArray(Charsets.UTF_8), "HmacSHA512"))
        return mac.doFinal(data.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    }
}

@Composable
fun VnPayDirectWebViewDialog(
    amount: Long,
    orderDescription: String,
    onDismiss: () -> Unit,
    onPaymentSucceeded: (String) -> Unit,
    onPaymentFailed: (String) -> Unit,
) {
    val isDark = rememberIsDarkTheme()
    val txnRef = remember(amount, orderDescription) {
        "UB${System.currentTimeMillis().toString().takeLast(8)}"
    }
    val signedRequest = remember(amount, orderDescription, txnRef) {
        VnPaySandboxSigner.buildSignedPaymentRequest(
            amountVnd = amount,
            orderInfo = orderDescription,
            txnRef = txnRef,
        )
    }
    var isPageLoading by remember { mutableStateOf(true) }
    var handledReturn by remember(txnRef) { mutableStateOf(false) }
    val dialogScope = rememberCoroutineScope()

    fun processReturnUrl(view: android.webkit.WebView?, urlStr: String): Boolean {
        if (!VnPaySandboxSigner.isReturnCallbackUrl(urlStr)) return false
        if (handledReturn) return true
        val uri = android.net.Uri.parse(urlStr)
        val respCode = uri.getQueryParameter("vnp_ResponseCode")
        val txStatus = uri.getQueryParameter("vnp_TransactionStatus")
        val signatureOk = VnPaySandboxSigner.verifyReturnUri(uri)
        handledReturn = true
        runCatching { view?.stopLoading() }
        if (respCode == "00" && (txStatus.isNullOrBlank() || txStatus == "00") && signatureOk) {
            dialogScope.launch {
                VnPaySandboxSigner.notifyIpnServerAsync(uri.encodedQuery)
            }
            val serverTxnRef = uri.getQueryParameter("vnp_TxnRef")?.takeIf { it.isNotBlank() } ?: txnRef
            onPaymentSucceeded("VNPAY ($serverTxnRef)")
        } else {
            val failReason = if (!signatureOk) {
                "Không xác thực được phản hồi từ cổng VNPAY"
            } else {
                "Giao dịch VNPAY chưa hoàn tất (mã ${respCode ?: "hủy"})"
            }
            onPaymentFailed(failReason)
        }
        return true
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 24.dp),
            shape = RoundedCornerShape(20.dp),
            color = if (isDark) CosmicCardSolid else Color.White,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Thanh toán qua VNPAY",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color.White else Color(0xFF0F172A),
                        )
                        Text(
                            text = CurrencyFormatter.formatVnd(amount),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) StellarCyan else Color(0xFF1D4ED8),
                        )
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Đóng", fontWeight = FontWeight.SemiBold)
                    }
                }
                if (isPageLoading) {
                    androidx.compose.material3.LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                androidx.compose.ui.viewinterop.AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    factory = { ctx ->
                        android.webkit.WebView(ctx).apply {
                            isFocusable = true
                            isFocusableInTouchMode = true
                            requestFocusFromTouch()
                            val cookieManager = android.webkit.CookieManager.getInstance()
                            cookieManager.setAcceptCookie(true)
                            cookieManager.setAcceptThirdPartyCookies(this, true)
                            cookieManager.flush()
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.javaScriptCanOpenWindowsAutomatically = true
                            settings.setSupportMultipleWindows(false)
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                            settings.builtInZoomControls = true
                            settings.displayZoomControls = false
                            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            webChromeClient = android.webkit.WebChromeClient()
                            webViewClient = object : android.webkit.WebViewClient() {
                                override fun onPageStarted(
                                    view: android.webkit.WebView?,
                                    url: String?,
                                    favicon: android.graphics.Bitmap?,
                                ) {
                                    isPageLoading = true
                                    val urlStr = url ?: return
                                    processReturnUrl(view, urlStr)
                                }

                                override fun onPageFinished(view: android.webkit.WebView?, url: String?) {
                                    isPageLoading = false
                                    val urlStr = url ?: return
                                    processReturnUrl(view, urlStr)
                                }

                                override fun shouldOverrideUrlLoading(
                                    view: android.webkit.WebView?,
                                    request: android.webkit.WebResourceRequest?,
                                ): Boolean {
                                    val urlStr = request?.url?.toString() ?: return false
                                    if (processReturnUrl(view, urlStr)) {
                                        return true
                                    }
                                    return false
                                }
                            }
                            loadUrl(
                                signedRequest.paymentUrl,
                                mapOf("ngrok-skip-browser-warning" to "1"),
                            )
                        }
                    },
                )
            }
        }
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
