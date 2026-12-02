package com.urbank.app.ui.deposit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.urbank.app.UrBankApplication
import com.urbank.app.domain.util.CurrencyFormatter
import com.urbank.app.ui.common.label
import com.urbank.app.ui.theme.CosmicActionBlue
import com.urbank.app.ui.theme.CosmicActionGradient
import com.urbank.app.ui.theme.CosmicBorderActive
import com.urbank.app.ui.theme.CosmicBorderSubtle
import com.urbank.app.ui.theme.CosmicCardSolid
import com.urbank.app.ui.theme.CosmicCardSurface
import com.urbank.app.ui.theme.CosmicControlBg
import com.urbank.app.ui.theme.CosmicEmeraldBg
import com.urbank.app.ui.theme.CosmicEmeraldText
import com.urbank.app.ui.theme.CosmicNebulaBackground
import com.urbank.app.ui.theme.CosmicTopBar
import com.urbank.app.ui.theme.IceMist
import com.urbank.app.ui.theme.NebulaSapphire
import com.urbank.app.ui.theme.PlatinumIce
import com.urbank.app.ui.theme.SapphireGlow
import com.urbank.app.ui.theme.StellarCyan
import com.urbank.app.ui.theme.TextPrimaryDark
import com.urbank.app.ui.theme.TextSecondaryDark
import com.urbank.app.ui.theme.cosmicOutlinedTextFieldColors
import com.urbank.app.ui.theme.rememberIsDarkTheme

private val LightBackdrop = Color(0xFFF1F5F9)
private val LightCard = Color.White
private val LightBorder = Color(0xFFE2E8F0)
private val LightMidnight = Color(0xFF0F172A)
private val LightSlate = Color(0xFF64748B)

@Composable
fun DepositScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialAccountId: Long? = null,
    viewModel: DepositViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as UrBankApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(initialAccountId, uiState.accounts) {
        val accountId = initialAccountId ?: return@LaunchedEffect
        if (uiState.accounts.any { it.id == accountId }) {
            viewModel.preselectAccount(accountId)
        }
    }

    DepositContent(
        uiState = uiState,
        onBack = onBack,
        onAccountSelected = viewModel::onAccountSelected,
        onGatewaySelected = viewModel::onGatewaySelected,
        onAmountChanged = viewModel::onAmountChanged,
        onQuickAmountSelected = viewModel::onQuickAmountSelected,
        onNoteChanged = viewModel::onNoteChanged,
        onValidateStartDeposit = viewModel::validateAndStartDeposit,
        onVerifyDepositOtp = viewModel::verifyDepositOtp,
        onResendDepositOtp = viewModel::resendDepositOtp,
        onClearOtpError = viewModel::clearOtpError,
        onSubmit = viewModel::submit,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DepositContent(
    uiState: DepositUiState,
    onBack: () -> Unit,
    onAccountSelected: (Long) -> Unit,
    onGatewaySelected: (PaymentGateway) -> Unit = {},
    onAmountChanged: (String) -> Unit,
    onQuickAmountSelected: (Long) -> Unit,
    onNoteChanged: (String) -> Unit,
    onValidateStartDeposit: ((() -> Unit) -> Unit)? = null,
    onVerifyDepositOtp: ((String, () -> Unit) -> Unit)? = null,
    onResendDepositOtp: (() -> Unit)? = null,
    onClearOtpError: () -> Unit = {},
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showConfirmDialog by remember { mutableStateOf(false) }
    var showOtpSheet by remember { mutableStateOf(false) }
    val isDark = rememberIsDarkTheme()
    val primaryInk = if (isDark) TextPrimaryDark else LightMidnight
    val secondaryInk = if (isDark) TextSecondaryDark else LightSlate
    val accentColor = if (isDark) StellarCyan else CosmicActionBlue

    Box(modifier = modifier.fillMaxSize()) {
        if (isDark) {
            CosmicNebulaBackground(modifier = Modifier.fillMaxSize())
        }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (isDark) Color.Transparent else LightBackdrop,
            topBar = {
                if (isDark) {
                    CosmicTopBar(
                        title = "Nạp tiền vào tài khoản",
                        subtitle = "VNPAY QR • Thẻ Quốc tế • Quầy UrBank",
                        onBack = onBack,
                    )
                } else {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = "Nạp tiền vào tài khoản",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    color = LightMidnight,
                                )
                                Text(
                                    text = "VNPAY QR • Thẻ Quốc tế • Quầy UrBank",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = CosmicActionBlue,
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Quay lại",
                                    tint = LightMidnight,
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = LightCard),
                    )
                }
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
                    CircularProgressIndicator(color = accentColor)
                }

                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (uiState.errorMessage != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isDark) Color(0xFF450A0A).copy(alpha = 0.72f) else MaterialTheme.colorScheme.errorContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = if (isDark) Color(0xFFFCA5A5) else MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = uiState.errorMessage,
                                        color = if (isDark) Color(0xFFFEE2E2) else MaterialTheme.colorScheme.onErrorContainer,
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.successMessage != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isDark) CosmicEmeraldBg else Color(0xFFECFDF5),
                                border = BorderStroke(
                                    1.dp,
                                    if (isDark) CosmicEmeraldText.copy(alpha = 0.55f) else Color(0xFF10B981),
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = if (isDark) CosmicEmeraldText else Color(0xFF059669),
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Text(
                                        text = uiState.successMessage,
                                        color = primaryInk,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Chọn tài khoản thụ hưởng",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryInk,
                        )
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            uiState.accounts.forEach { account ->
                                val isSelected = account.id == uiState.selectedAccountId
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = when {
                                        isDark && isSelected -> CosmicControlBg
                                        isDark -> CosmicCardSurface
                                        isSelected -> Color(0xFFEFF6FF)
                                        else -> LightCard
                                    },
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = when {
                                            isDark && isSelected -> CosmicBorderActive
                                            isDark -> CosmicBorderSubtle
                                            isSelected -> CosmicActionBlue
                                            else -> LightBorder
                                        },
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onAccountSelected(account.id) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                                contentDescription = null,
                                                tint = if (isSelected) accentColor else secondaryInk,
                                                modifier = Modifier.size(24.dp),
                                            )
                                            Column {
                                                Text(
                                                    text = "${account.accountType.label()} • ${account.accountNumber}",
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 14.sp,
                                                    color = primaryInk,
                                                )
                                                Text(
                                                    text = CurrencyFormatter.formatVnd(account.balance),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = if (isDark) IceMist else CosmicActionBlue,
                                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                                )
                                            }
                                        }
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Đã chọn",
                                                tint = accentColor,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Cổng nạp tiền (VNPAY / Stripe)",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryInk,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            items(PaymentGateway.entries) { gateway ->
                                val selected = uiState.selectedGateway == gateway
                                val gatewayIcon = when (gateway) {
                                    PaymentGateway.VNPAY -> Icons.Rounded.QrCode2
                                    PaymentGateway.STRIPE -> Icons.Rounded.CreditCard
                                    PaymentGateway.INTERNAL -> Icons.Rounded.AccountBalance
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = when {
                                        isDark && selected -> NebulaSapphire
                                        isDark -> CosmicCardSurface
                                        selected -> CosmicActionBlue
                                        else -> LightCard
                                    },
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = when {
                                            isDark && selected -> StellarCyan
                                            isDark -> CosmicBorderSubtle
                                            selected -> CosmicActionBlue
                                            else -> LightBorder
                                        },
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onGatewaySelected(gateway) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = gatewayIcon,
                                            contentDescription = null,
                                            tint = if (selected) Color.White else if (isDark) PlatinumIce else secondaryInk,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = gateway.displayName,
                                            fontSize = 13.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) Color.White else primaryInk,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Số tiền nạp (VND)",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryInk,
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = uiState.amountInput,
                            onValueChange = onAmountChanged,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Nhập số tiền nạp") },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next,
                            ),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = if (isDark) cosmicOutlinedTextFieldColors() else OutlinedTextFieldDefaults.colors(),
                            supportingText = {
                                val parsed = uiState.parsedAmount
                                if (parsed != null && parsed > 0L) {
                                    Text(
                                        text = "Số tiền: ${CurrencyFormatter.formatVnd(parsed)}",
                                        color = accentColor,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            },
                        )
                    }

                    item {
                        Text(
                            text = "Gợi ý số tiền nhanh",
                            fontSize = 12.sp,
                            color = secondaryInk,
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
                                )
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = uiState.note,
                            onValueChange = onNoteChanged,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Nội dung (tùy chọn)") },
                            placeholder = { Text("Nạp tiền vào tài khoản") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = if (isDark) cosmicOutlinedTextFieldColors() else OutlinedTextFieldDefaults.colors(),
                        )
                    }

                    item {
                        val triggerDeposit = {
                            if (onValidateStartDeposit != null) {
                                onValidateStartDeposit { showConfirmDialog = true }
                            } else {
                                showConfirmDialog = true
                            }
                        }
                        val buttonActive = !uiState.isSubmitting && uiState.accounts.isNotEmpty()
                        if (isDark) {
                            Surface(
                                onClick = { if (buttonActive) triggerDeposit() },
                                enabled = buttonActive,
                                shape = RoundedCornerShape(16.dp),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            if (buttonActive) CosmicActionGradient else androidx.compose.ui.graphics.SolidColor(CosmicControlBg),
                                        ),
                                ) {
                                    if (uiState.isSubmitting) {
                                        CircularProgressIndicator(strokeWidth = 2.dp, color = Color.White, modifier = Modifier.size(22.dp))
                                    } else {
                                        Text(
                                            text = "Xác nhận nạp tiền",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = if (buttonActive) Color.White else secondaryInk,
                                        )
                                    }
                                }
                            }
                        } else {
                            Button(
                                onClick = triggerDeposit,
                                enabled = buttonActive,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CosmicActionBlue,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                            ) {
                                if (uiState.isSubmitting) {
                                    CircularProgressIndicator(strokeWidth = 2.dp, color = Color.White, modifier = Modifier.size(22.dp))
                                } else {
                                    Text("Xác nhận nạp tiền", fontWeight = FontWeight.Bold, fontSize = 15.sp)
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
        if (uiState.selectedGateway == PaymentGateway.VNPAY || uiState.selectedGateway == PaymentGateway.STRIPE) {
            com.urbank.app.ui.common.PaymentGatewaySheet(
                amount = amount,
                orderDescription = "Nạp tiền vào TK ${account?.accountNumber ?: ""}",
                initialMode = if (uiState.selectedGateway == PaymentGateway.VNPAY) {
                    com.urbank.app.ui.common.SandboxGatewayMode.VNPAY_QR
                } else {
                    com.urbank.app.ui.common.SandboxGatewayMode.STRIPE_CARD
                },
                onDismiss = { showConfirmDialog = false },
                onGatewayConfirmed = { _, _ ->
                    showConfirmDialog = false
                    onClearOtpError()
                    showOtpSheet = true
                },
            )
        } else {
            AlertDialog(
                onDismissRequest = { showConfirmDialog = false },
                containerColor = if (isDark) CosmicCardSolid else LightCard,
                title = { Text("Xác nhận nạp tiền", fontWeight = FontWeight.Bold, color = primaryInk) },
                text = {
                    Text(
                        text = "Bạn sắp nạp ${CurrencyFormatter.formatVnd(amount)} qua ${uiState.selectedGateway.displayName} vào tài khoản ${account?.accountNumber ?: ""}.\n\nThực hiện giao dịch này?",
                        color = secondaryInk,
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showConfirmDialog = false
                            onClearOtpError()
                            showOtpSheet = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDark) NebulaSapphire else CosmicActionBlue,
                            contentColor = Color.White,
                        ),
                    ) {
                        Text("Đồng ý", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { showConfirmDialog = false },
                        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else LightBorder),
                    ) {
                        Text("Hủy", color = primaryInk)
                    }
                },
            )
        }
    }

    if (showOtpSheet) {
        val amount = uiState.parsedAmount ?: 0L
        val verifyHandler: (String) -> Unit = { code ->
            if (onVerifyDepositOtp != null) {
                onVerifyDepositOtp(code) {
                    showOtpSheet = false
                    onSubmit()
                }
            } else if (code.trim().length == 6 && code.trim().all(Char::isDigit)) {
                showOtpSheet = false
                onSubmit()
            }
        }
        com.urbank.app.ui.common.TransactionAuthSheet(
            transactionTitle = "Nạp tiền (${uiState.selectedGateway.displayName})",
            amount = amount,
            requiresBiometricFirst = uiState.requiresBiometricFirst || amount > 10_000_000L,
            simulatedOtpCode = uiState.simulatedOtpCode,
            isVerifying = uiState.isSubmitting,
            errorMessage = uiState.otpErrorMessage,
            reasonText = uiState.authReasonText,
            onResendOtp = { onResendDepositOtp?.invoke() },
            onVerifyPinOrOtp = verifyHandler,
            onVerifyBiometricAndPin = verifyHandler,
            onDismiss = {
                onClearOtpError()
                showOtpSheet = false
            },
        )
    }
}
