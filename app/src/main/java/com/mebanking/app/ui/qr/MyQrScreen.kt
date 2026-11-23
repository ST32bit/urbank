package com.mebanking.app.ui.qr

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.common.label
import kotlin.math.abs

@Composable
fun MyQrScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MyQrViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MyQrContent(
        uiState = uiState,
        onBack = onBack,
        onSelectAccount = viewModel::onSelectAccount,
        onAmountChanged = viewModel::onAmountInputChanged,
        onCopied = viewModel::onCopied,
        onDismissCopiedMessage = viewModel::onDismissCopiedMessage,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyQrContent(
    uiState: MyQrUiState,
    onBack: () -> Unit,
    onSelectAccount: (Long) -> Unit,
    onAmountChanged: (String) -> Unit,
    onCopied: (String) -> Unit,
    onDismissCopiedMessage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.copiedMessage) {
        uiState.copiedMessage?.let {
            snackbarHostState.showSnackbar(it)
            onDismissCopiedMessage()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Mã QR của tôi") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("‹ Quay lại") }
                },
            )
        },
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // VietQR Official Presentation Card
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Header logos & branding
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF064E3B),
                            ) {
                                Text(
                                    text = "ME BANKING",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFE0F2FE),
                            ) {
                                Text(
                                    text = "NAPAS 247 • VIETQR",
                                    color = Color(0xFF0284C7),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // QR Canvas Container
                        Box(
                            modifier = Modifier
                                .size(240.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            VietQrCanvas(
                                payload = uiState.qrPayload,
                                modifier = Modifier.fillMaxSize(),
                            )

                            // Center bank badge
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF064E3B),
                                modifier = Modifier.size(36.dp),
                                shadowElevation = 2.dp,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("ME", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // Account Holder Name & Number
                        Text(
                            text = uiState.fullName.uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        val acc = uiState.selectedAccount
                        if (acc != null) {
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "STK: ${acc.accountNumber}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(Modifier.width(8.dp))
                                TextButton(
                                    onClick = {
                                        copyToClipboard(context, acc.accountNumber)
                                        onCopied("Đã sao chép số tài khoản: ${acc.accountNumber}")
                                    },
                                    contentPadding = PaddingValues(0.dp),
                                ) {
                                    Text("📋 Chép", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        val amt = uiState.requestedAmountInput.toLongOrNull()
                        if (amt != null && amt > 0L) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Số tiền yêu cầu: ${CurrencyFormatter.formatVnd(amt)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF059669),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Account Selection row (if multiple accounts)
                if (uiState.accounts.size > 1) {
                    Text(
                        text = "Chọn tài khoản nhận:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        uiState.accounts.forEach { account ->
                            FilterChip(
                                selected = uiState.selectedAccountId == account.id,
                                onClick = { onSelectAccount(account.id) },
                                label = { Text("${account.accountType.label()} (${account.accountNumber.takeLast(4)})") },
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }

                // Optional Amount Setter
                OutlinedTextField(
                    value = uiState.requestedAmountInput,
                    onValueChange = onAmountChanged,
                    label = { Text("Số tiền muốn nhận (Tùy chọn)") },
                    placeholder = { Text("Ví dụ: 100000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )

                Spacer(Modifier.height(20.dp))

                // Action buttons: Share QR & Copy info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            val accNum = uiState.selectedAccount?.accountNumber ?: ""
                            val info = "Ngân hàng: ME Banking\nSTK: $accNum\nChủ TK: ${uiState.fullName.uppercase()}"
                            copyToClipboard(context, info)
                            onCopied("Đã sao chép toàn bộ thông tin tài khoản!")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("📋 Sao chép TT")
                    }

                    Button(
                        onClick = {
                            shareQrInfo(context, uiState)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("📤 Chia sẻ QR")
                    }
                }
            }
        }
    }
}

@Composable
fun VietQrCanvas(
    payload: String,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.aspectRatio(1f)) {
        val gridSize = 25
        val cellSize = size.width / gridSize
        val darkColor = Color(0xFF0F172A)
        val lightColor = Color.White

        // Clear background
        drawRect(color = lightColor)

        // Helper to draw a module
        fun drawModule(r: Int, c: Int, isDark: Boolean) {
            if (isDark) {
                drawRect(
                    color = darkColor,
                    topLeft = Offset(c * cellSize, r * cellSize),
                    size = Size(cellSize, cellSize),
                )
            }
        }

        // Draw Finder Patterns (7x7 at (0,0), (0, 18), (18, 0))
        fun drawFinderPattern(startR: Int, startC: Int) {
            for (r in 0 until 7) {
                for (c in 0 until 7) {
                    val isBorder = r == 0 || r == 6 || c == 0 || c == 6
                    val isCenter = r in 2..4 && c in 2..4
                    drawModule(startR + r, startC + c, isBorder || isCenter)
                }
            }
        }

        drawFinderPattern(0, 0)
        drawFinderPattern(0, gridSize - 7)
        drawFinderPattern(gridSize - 7, 0)

        // Timing patterns (row 6 and col 6)
        for (i in 7 until gridSize - 7) {
            drawModule(6, i, i % 2 == 0)
            drawModule(i, 6, i % 2 == 0)
        }

        // Deterministic modules for payload
        val hash = abs(payload.hashCode())
        var seed = hash
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                // Skip finder patterns
                val inTopLeftFinder = r < 8 && c < 8
                val inTopRightFinder = r < 8 && c >= gridSize - 8
                val inBottomLeftFinder = r >= gridSize - 8 && c < 8
                val inCenterLogo = r in 10..14 && c in 10..14
                val inTiming = (r == 6 && c in 7 until gridSize - 7) || (c == 6 && r in 7 until gridSize - 7)

                if (inTopLeftFinder || inTopRightFinder || inBottomLeftFinder || inCenterLogo || inTiming) {
                    continue
                }

                // Deterministic pseudorandom bit
                seed = (seed * 1103515245 + 12345) and 0x7fffffff
                val isDark = ((seed xor (r * 31 + c * 17)) % 2) == 0
                drawModule(r, c, isDark)
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("ME Banking", text)
    clipboard.setPrimaryClip(clip)
}

private fun shareQrInfo(context: Context, state: MyQrUiState) {
    val acc = state.selectedAccount?.accountNumber ?: ""
    val amt = state.requestedAmountInput.toLongOrNull()
    val amtText = if (amt != null && amt > 0) "Số tiền: ${CurrencyFormatter.formatVnd(amt)}\n" else ""
    val text = """
        ══════════════════════════════
               VIETQR - ME BANKING
        ══════════════════════════════
        Ngân hàng: TMCP ME Banking
        Chủ tài khoản: ${state.fullName.uppercase()}
        Số tài khoản: $acc
        ${amtText}Mã liên kết VietQR: ${state.qrPayload}
        ══════════════════════════════
    """.trimIndent()

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Thông tin chuyển khoản VietQR - ME Banking")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Chia sẻ mã VietQR"))
}
