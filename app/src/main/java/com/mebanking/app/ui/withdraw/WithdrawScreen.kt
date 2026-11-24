package com.mebanking.app.ui.withdraw

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.common.label

// SwiftBank Color System
private val ForestPrimary = Color(0xFF064E3B)
private val DeepForest = Color(0xFF022C22)
private val MintNeon = Color(0xFF00D09C)
private val CardBg = Color(0xFF132A24)

@Composable
fun WithdrawScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WithdrawViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    WithdrawContent(
        uiState = uiState,
        onBack = onBack,
        onAccountSelected = viewModel::onAccountSelected,
        onAmountChanged = viewModel::onAmountChanged,
        onQuickAmountSelected = viewModel::onQuickAmountSelected,
        onNoteChanged = viewModel::onNoteChanged,
        onModeChanged = viewModel::setAtmMode,
        onGenerateAtmCode = viewModel::generateAtmCode,
        onCancelAtmCode = viewModel::cancelAtmCode,
        onSubmit = viewModel::submit,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WithdrawContent(
    uiState: WithdrawUiState,
    onBack: () -> Unit,
    onAccountSelected: (Long) -> Unit,
    onAmountChanged: (String) -> Unit,
    onQuickAmountSelected: (Long) -> Unit,
    onNoteChanged: (String) -> Unit,
    onModeChanged: (Boolean) -> Unit,
    onGenerateAtmCode: () -> Unit,
    onCancelAtmCode: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var showConfirmDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Rút tiền không cần thẻ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "ATM QR & Mã số SwiftBank",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("‹ Quay lại", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { innerPadding ->
        when {
            uiState.isLoading -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                CircularProgressIndicator(color = MintNeon)
            }

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Tab Mode Selector: ATM vs Quầy
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (uiState.isAtmMode) Brush.horizontalGradient(listOf(ForestPrimary, DeepForest))
                                    else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent)),
                                )
                                .clickable { onModeChanged(true) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "🏧 Rút tại ATM",
                                color = if (uiState.isAtmMode) MintNeon else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (uiState.isAtmMode) FontWeight.Bold else FontWeight.Medium,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (!uiState.isAtmMode) Brush.horizontalGradient(listOf(ForestPrimary, DeepForest))
                                    else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent)),
                                )
                                .clickable { onModeChanged(false) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "🏦 Rút tại Quầy",
                                color = if (!uiState.isAtmMode) MintNeon else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (!uiState.isAtmMode) FontWeight.Bold else FontWeight.Medium,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }

                // Error Message
                if (uiState.errorMessage != null) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "⚠️ ${uiState.errorMessage}",
                                modifier = Modifier.padding(14.dp),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }

                // Success Message
                if (uiState.successMessage != null && !uiState.isAtmCodeActive) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "✅ ${uiState.successMessage}",
                                modifier = Modifier.padding(14.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                // Active ATM Withdrawal Code Card
                if (uiState.isAtmMode && uiState.isAtmCodeActive && uiState.atmCode != null) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, MintNeon.copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = CardBg),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(MintNeon),
                                    )
                                    Text(
                                        "MÃ RÚT TIỀN ATM ĐANG HIỆU LỰC",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MintNeon,
                                        letterSpacing = 1.sp,
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // ATM Code Display
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF022C22))
                                        .border(1.dp, MintNeon.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                        .clickable {
                                            clipboardManager.setText(AnnotatedString(uiState.atmCode.replace(" ", "")))
                                            Toast.makeText(context, "Đã sao chép mã rút tiền ATM", Toast.LENGTH_SHORT).show()
                                        }
                                        .padding(horizontal = 24.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = uiState.atmCode,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MintNeon,
                                        fontFamily = FontFamily.Monospace,
                                        letterSpacing = 4.sp,
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Chạm để sao chép mã số",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF94A3B8),
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // Mock QR Code Box
                                Box(
                                    modifier = Modifier
                                        .size(160.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White)
                                        .padding(12.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Text(
                                            "ME-ATM QR",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ForestPrimary,
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            "▦ ▣ ▤ ▥\n▧ ▨ ▩ ▦\n▥ ▤ ▣ ▧",
                                            fontSize = 24.sp,
                                            lineHeight = 24.sp,
                                            textAlign = TextAlign.Center,
                                            color = Color.Black,
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            "NAPAS 247",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.Gray,
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = "Số tiền rút: ${CurrencyFormatter.formatVnd(uiState.parsedAmount ?: 0L)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                Text(
                                    text = "⏳ Thời hạn mã: 15 phút từ lúc tạo",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MintNeon,
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // Instructions Card
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF064E3B).copy(alpha = 0.4f))
                                        .padding(12.dp),
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            "📌 Các bước rút tiền tại cây ATM MEbanking:",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MintNeon,
                                        )
                                        Text(
                                            "1. Nhấn phím 'Rút tiền bằng mã QR / Mã số' trên ATM",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFE2E8F0),
                                        )
                                        Text(
                                            "2. Quét mã QR trên hoặc nhập 6 số trên bàn phím ATM",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFE2E8F0),
                                        )
                                        Text(
                                            "3. Nhập mã PIN cá nhân và nhận tiền mặt ngay lập tức",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFE2E8F0),
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = onCancelAtmCode,
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFCA5A5)),
                                    ) {
                                        Text("Hủy mã rút")
                                    }

                                    Button(
                                        onClick = {
                                            onSubmit()
                                            onCancelAtmCode()
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MintNeon,
                                            contentColor = Color(0xFF022C22),
                                        ),
                                    ) {
                                        Text("Đã nhận tiền", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // If ATM Code is NOT active, show account selection and amount input
                if (!uiState.isAtmCodeActive) {
                    item {
                        Text(
                            text = "Tài khoản nguồn",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.accounts.forEach { account ->
                                val isSelected = account.id == uiState.selectedAccountId
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onAccountSelected(account.id) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ForestPrimary.copy(alpha = 0.15f),
                                        selectedLabelColor = ForestPrimary,
                                    ),
                                    label = {
                                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                            Text(
                                                "${account.accountType.label()} • ${account.accountNumber}",
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                            Text(
                                                "Số dư khả dụng: ${CurrencyFormatter.formatVnd(account.balance)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) ForestPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Số tiền rút (VND)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = uiState.amountInput,
                            onValueChange = onAmountChanged,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Nhập số tiền muốn rút") },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next,
                            ),
                            singleLine = true,
                            isError = uiState.exceedsBalance,
                            supportingText = {
                                when {
                                    uiState.exceedsBalance -> Text(
                                        "Số tiền rút vượt quá số dư khả dụng",
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                    uiState.parsedAmount != null && (uiState.parsedAmount ?: 0L) > 0L -> {
                                        Text("Số tiền: ${CurrencyFormatter.formatVnd(uiState.parsedAmount ?: 0L)}")
                                    }
                                }
                            },
                        )
                    }

                    item {
                        Text(
                            text = "Gợi ý số tiền nhanh",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            val quickAmounts = listOf(100_000L, 200_000L, 500_000L, 1_000_000L, 2_000_000L, 5_000_000L)
                            items(quickAmounts) { amount ->
                                SuggestionChip(
                                    onClick = { onQuickAmountSelected(amount) },
                                    label = { Text(CurrencyFormatter.formatVnd(amount)) },
                                    colors = SuggestionChipDefaults.suggestionChipColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    ),
                                )
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = uiState.note,
                            onValueChange = onNoteChanged,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Ghi chú (tùy chọn)") },
                            placeholder = {
                                Text(if (uiState.isAtmMode) "Rút tiền tại cây ATM SwiftBank" else "Rút tiền mặt tại quầy giao dịch")
                            },
                            singleLine = true,
                        )
                    }

                    item {
                        if (uiState.isAtmMode) {
                            Button(
                                onClick = onGenerateAtmCode,
                                enabled = uiState.canSubmit,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ForestPrimary,
                                    contentColor = Color.White,
                                ),
                            ) {
                                Text("Tạo mã rút tiền ATM không thẻ 🏧", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = { showConfirmDialog = true },
                                enabled = uiState.canSubmit,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ForestPrimary,
                                    contentColor = Color.White,
                                ),
                            ) {
                                if (uiState.isSubmitting) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp),
                                        color = Color.White,
                                    )
                                } else {
                                    Text("Xác nhận rút tiền tại quầy 🏦", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showConfirmDialog) {
        val amount = uiState.parsedAmount ?: 0L
        val account = uiState.selectedAccount
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Xác nhận rút tiền tại quầy") },
            text = {
                Text(
                    "Bạn sắp rút ${CurrencyFormatter.formatVnd(amount)} từ tài khoản ${account?.accountNumber ?: ""}.\n\nThực hiện giao dịch này?",
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        onSubmit()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
                ) {
                    Text("Đồng ý")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Hủy")
                }
            },
        )
    }
}
