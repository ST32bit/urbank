package com.mebanking.app.ui.transfer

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.AccountType
import com.mebanking.app.domain.model.Beneficiary
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.domain.util.VietQrPayload
import com.mebanking.app.ui.common.FaceVerificationDialog
import com.mebanking.app.ui.common.OtpVerificationDialog
import com.mebanking.app.ui.common.QrScannerDialog
import com.mebanking.app.ui.common.ReceiptDialog
import com.mebanking.app.ui.common.label
import com.mebanking.app.ui.theme.ForestDark
import com.mebanking.app.ui.theme.ForestPrimary
import com.mebanking.app.ui.theme.MEbankingTheme
import com.mebanking.app.ui.theme.MintNeon

@Composable
fun TransferScreen(
    onBack: () -> Unit,
    initialTargetAccount: String? = null,
    onNavigateToBeneficiaries: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: TransferViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(initialTargetAccount) {
        if (!initialTargetAccount.isNullOrBlank()) {
            viewModel.onToAccountNumberChanged(initialTargetAccount)
        }
    }

    TransferContent(
        uiState = uiState,
        onBack = onBack,
        onFromAccountSelected = viewModel::onFromAccountSelected,
        onToAccountNumberChanged = viewModel::onToAccountNumberChanged,
        onAmountChanged = viewModel::onAmountChanged,
        onNoteChanged = viewModel::onNoteChanged,
        onToggleInterbank = viewModel::setInterbankMode,
        onBankSelected = viewModel::onBankSelected,
        onToggleSaveBeneficiary = viewModel::onToggleSaveBeneficiary,
        onSelectBeneficiary = viewModel::onSelectBeneficiary,
        onSubmit = viewModel::initiateTransfer,
        onVerifyOtp = viewModel::onVerifyOtp,
        onResendOtp = viewModel::onResendOtp,
        onDismissOtpDialog = viewModel::onDismissOtpDialog,
        onVerifyFace = viewModel::onVerifyFace,
        onDismissFaceDialog = viewModel::onDismissFaceDialog,
        onDismissReceipt = viewModel::onDismissReceipt,
        onOpenQrScanner = { viewModel.onShowQrScanner(true) },
        onDismissQrScanner = { viewModel.onShowQrScanner(false) },
        onApplyQrCode = viewModel::onApplyQrCode,
        onNavigateToBeneficiaries = onNavigateToBeneficiaries,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferContent(
    uiState: TransferUiState,
    onBack: () -> Unit,
    onFromAccountSelected: (Long) -> Unit,
    onToAccountNumberChanged: (String) -> Unit,
    onAmountChanged: (String) -> Unit,
    onNoteChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    onToggleInterbank: (Boolean) -> Unit = {},
    onBankSelected: (String) -> Unit = {},
    onToggleSaveBeneficiary: (Boolean) -> Unit = {},
    onSelectBeneficiary: (Beneficiary) -> Unit = {},
    onNavigateToBeneficiaries: () -> Unit = {},
    onVerifyOtp: (String) -> Unit = {},
    onResendOtp: () -> Unit = {},
    onDismissOtpDialog: () -> Unit = {},
    onVerifyFace: () -> Unit = {},
    onDismissFaceDialog: () -> Unit = {},
    onDismissReceipt: () -> Unit = {},
    onOpenQrScanner: () -> Unit = {},
    onDismissQrScanner: () -> Unit = {},
    onApplyQrCode: (String, Long?, String?, String?) -> Unit = { _, _, _, _ -> },
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (uiState.isInterbankMode) "Chuyển tiền Napas 24/7" else "Chuyển tiền MEbanking",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White,
                        )
                        Text(
                            text = if (uiState.isInterbankMode) "Liên ngân hàng nhanh 24/7 • Miễn phí" else "Chuyển khoản nội bộ tức thời",
                            fontSize = 11.sp,
                            color = MintNeon,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.padding(start = 6.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier.size(36.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Quay lại",
                                    tint = MintNeon,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ForestDark),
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
                CircularProgressIndicator()
            }

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Segmented Pill Switcher (Internal vs Napas 24/7)
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (!uiState.isInterbankMode) ForestPrimary else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onToggleInterbank(false) },
                            ) {
                                Text(
                                    text = "Nội bộ MEbanking",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (!uiState.isInterbankMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 11.dp, horizontal = 8.dp),
                                    textAlign = TextAlign.Center,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (uiState.isInterbankMode) ForestPrimary else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onToggleInterbank(true) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 11.dp, horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = if (uiState.isInterbankMode) MintNeon else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "Napas 24/7",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (uiState.isInterbankMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                // Source Accounts
                item {
                    Text("Tài khoản nguồn", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                if (uiState.accounts.isEmpty()) {
                    item {
                        Text(
                            text = "Không có tài khoản khả dụng để chuyển tiền",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.accounts.forEach { account ->
                                SourceAccountRow(
                                    account = account,
                                    selected = uiState.selectedFromAccountId == account.id,
                                    onClick = { onFromAccountSelected(account.id) },
                                )
                            }
                        }
                    }
                }

                // Interbank Bank Selector
                if (uiState.isInterbankMode) {
                    item {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Ngân hàng thụ hưởng (Napas 24/7)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = MintNeon.copy(alpha = 0.14f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = ForestPrimary,
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Text(
                                            "Miễn phí 24/7",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = ForestPrimary,
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(uiState.supportedBanks) { bank ->
                                    val isSelected = uiState.selectedBankCode == bank.bankCode
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { onBankSelected(bank.bankCode) },
                                        label = {
                                            Text(
                                                bank.shortName,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                // Recent & Saved Beneficiaries
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Người nhận đã lưu & Gần đây", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        TextButton(onClick = onNavigateToBeneficiaries) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Danh bạ", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                    BeneficiaryCarouselRow(
                        savedBeneficiaries = uiState.savedBeneficiaries,
                        selectedAccountNumber = uiState.toAccountNumber,
                        onSelectBeneficiary = onSelectBeneficiary,
                        onSelectAccountNumber = onToAccountNumberChanged,
                    )
                }

                // Target Account Number
                item {
                    OutlinedTextField(
                        value = uiState.toAccountNumber,
                        onValueChange = onToAccountNumberChanged,
                        label = {
                            Text(if (uiState.isInterbankMode) "Số tài khoản ${uiState.selectedBank?.shortName ?: "Napas"} nhận tiền" else "Số tài khoản MEbanking nhận tiền")
                        },
                        supportingText = {
                            Text(
                                if (uiState.isInterbankMode) {
                                    "Chuyển liên ngân hàng Napas 24/7 nhận ngay trong 3 giây"
                                } else {
                                    "Tài khoản nội bộ MEbanking (ví dụ: 200123456789)"
                                }
                            )
                        },
                        singleLine = true,
                        enabled = !uiState.isSubmitting,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        trailingIcon = {
                            TextButton(onClick = onOpenQrScanner) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.QrCodeScanner,
                                        contentDescription = "Quét QR",
                                        tint = MintNeon,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Quét QR", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MintNeon)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Beneficiary Name Verification Badge
                if (!uiState.beneficiaryName.isNullOrBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = MintNeon,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        "Tên người thụ hưởng đã tra cứu:",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = uiState.beneficiaryName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }

                // Amount Input Card with Live Formatted VND Preview
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Số tiền giao dịch",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                uiState.parsedAmount?.takeIf { it > 0 }?.let { amount ->
                                    Text(
                                        text = CurrencyFormatter.formatVnd(amount),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ForestPrimary,
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = uiState.amountInput,
                                onValueChange = onAmountChanged,
                                label = { Text("Nhập số tiền (VND)") },
                                textStyle = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                ),
                                shape = RoundedCornerShape(14.dp),
                                singleLine = true,
                                enabled = !uiState.isSubmitting,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                                supportingText = {
                                    val balance = uiState.selectedFromAccount?.balance
                                    Text(
                                        text = if (balance != null) {
                                            "Số dư khả dụng: ${CurrencyFormatter.formatVnd(balance)}"
                                        } else {
                                            "Nhập số tiền muốn chuyển"
                                        },
                                        fontWeight = if (balance != null) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (balance != null) Color(0xFF34D399) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                // Quick Preset Amounts
                item {
                    val row1 = listOf(
                        100_000L to "100.000 ₫",
                        200_000L to "200.000 ₫",
                        500_000L to "500.000 ₫",
                    )
                    val maxBalance = uiState.selectedFromAccount?.balance
                    val row2 = listOf(
                        1_000_000L to "1 Triệu",
                        2_000_000L to "2 Triệu",
                        (maxBalance ?: 0L) to "Tất cả",
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            row1.forEach { (amt, label) ->
                                PresetAmountChip(
                                    label = label,
                                    selected = uiState.amountInput == amt.toString(),
                                    onClick = { onAmountChanged(amt.toString()) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            row2.forEachIndexed { idx, (amt, label) ->
                                val isAll = idx == 2
                                val selected = if (isAll) {
                                    maxBalance != null && maxBalance > 0 && uiState.amountInput == maxBalance.toString()
                                } else {
                                    uiState.amountInput == amt.toString()
                                }
                                PresetAmountChip(
                                    label = label,
                                    selected = selected,
                                    isAccent = isAll,
                                    onClick = {
                                        if (!isAll || (maxBalance != null && maxBalance > 0)) {
                                            onAmountChanged(amt.toString())
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                // Note
                item {
                    OutlinedTextField(
                        value = uiState.note,
                        onValueChange = onNoteChanged,
                        label = { Text("Nội dung chuyển khoản (không bắt buộc)") },
                        enabled = !uiState.isSubmitting,
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Save to Beneficiary Directory Checkbox
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleSaveBeneficiary(!uiState.saveToBeneficiaryBook) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = uiState.saveToBeneficiaryBook,
                                onCheckedChange = onToggleSaveBeneficiary,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Lưu vào Sổ Danh bạ Người thụ hưởng Yêu thích",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }

                if (uiState.errorMessage != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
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
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = uiState.errorMessage,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
                if (uiState.successMessage != null) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = uiState.successMessage,
                                modifier = Modifier.padding(16.dp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }

                val previewAmount = uiState.parsedAmount
                if (previewAmount != null && previewAmount > 0 && uiState.toAccountNumber.isNotBlank()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.linearGradient(listOf(ForestDark, ForestPrimary)),
                                )
                                .padding(16.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Tóm tắt lệnh chuyển",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.78f),
                                    )
                                    Text(
                                        text = "Phí: 0 ₫",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MintNeon,
                                    )
                                }
                                HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = uiState.beneficiaryName ?: uiState.toAccountNumber,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = if (uiState.isInterbankMode) {
                                                "${uiState.selectedBank?.shortName ?: "Napas 24/7"} • ${uiState.toAccountNumber}"
                                            } else {
                                                "MEbanking • ${uiState.toAccountNumber}"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.72f),
                                        )
                                    }
                                    Text(
                                        text = CurrencyFormatter.formatVnd(previewAmount),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MintNeon,
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onSubmit,
                        enabled = uiState.canSubmit && uiState.accounts.isNotEmpty(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MintNeon,
                            contentColor = ForestDark,
                            disabledContainerColor = ForestPrimary.copy(alpha = 0.28f),
                            disabledContentColor = Color.White.copy(alpha = 0.65f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = ForestDark,
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text("Xác nhận chuyển khoản", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            }
                        }
                    }
                }
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Giao dịch được bảo mật bởi chính sách FIDO2 256-bit & Smart OTP / Face Verification.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    if (uiState.showOtpDialog) {
        OtpVerificationDialog(
            simulatedOtpCode = uiState.simulatedOtpCode,
            isVerifying = uiState.isVerifyingOtp,
            errorMessage = uiState.otpErrorMessage,
            onConfirm = onVerifyOtp,
            onResend = onResendOtp,
            onDismiss = onDismissOtpDialog,
        )
    }

    if (uiState.showFaceDialog) {
        FaceVerificationDialog(
            amountText = uiState.parsedAmount?.let { CurrencyFormatter.formatVnd(it) } ?: "",
            isVerifying = uiState.isVerifyingFace,
            errorMessage = uiState.faceErrorMessage,
            onConfirmScan = onVerifyFace,
            onDismiss = onDismissFaceDialog,
        )
    }

    uiState.completedReceipt?.let { receipt ->
        ReceiptDialog(
            receipt = receipt,
            onDismiss = onDismissReceipt,
        )
    }

    if (uiState.showQrScanner) {
        QrScannerDialog(
            onDismiss = onDismissQrScanner,
            onScanned = { raw ->
                val trimmed = raw.trim()
                val data = VietQrPayload.parse(trimmed)
                when {
                    data != null -> {
                        onApplyQrCode(data.accountNumber, data.amount, data.purpose, null)
                        null
                    }
                    trimmed.matches(Regex("\\d{6,19}")) -> {
                        onApplyQrCode(trimmed, null, null, null)
                        null
                    }
                    else -> "Mã QR không hợp lệ hoặc đã bị chỉnh sửa."
                }
            },
        )
    }
}

@Composable
private fun SourceAccountRow(
    account: Account,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) ForestPrimary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) ForestDark else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccountBalanceWallet,
                    contentDescription = null,
                    tint = if (selected) MintNeon else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = account.accountType.label(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                )
                Text(
                    text = account.accountNumber,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Khả dụng",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(3.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (account.balance > 0L) Color(0xFF10B981).copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(
                        0.8.dp,
                        if (account.balance > 0L) Color(0xFF34D399).copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    ),
                ) {
                    Text(
                        text = CurrencyFormatter.formatVnd(account.balance),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (account.balance > 0L) Color(0xFF4ADE80) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Đã chọn",
                    tint = ForestPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun BeneficiaryCarouselRow(
    savedBeneficiaries: List<Beneficiary>,
    selectedAccountNumber: String,
    onSelectBeneficiary: (Beneficiary) -> Unit,
    onSelectAccountNumber: (String) -> Unit,
) {
    val displayList = savedBeneficiaries.ifEmpty {
        listOf(
            Beneficiary("d1", 1L, "200123456789", "TRẦN VĂN B", "Bạn thân ĐH", "MEbanking Nội bộ", "970422", ""),
            Beneficiary("d2", 1L, "999123456789", "LÊ CÁN BỘ", "QL MEbanking", "MEbanking Nội bộ", "970422", ""),
            Beneficiary("d3", 1L, "001100223344", "NGUYỄN THỊ MAI", "Tiền thuê nhà", "Vietcombank", "970436", ""),
        )
    }
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        items(displayList) { b ->
            val isSelected = selectedAccountNumber == b.accountNumber
            val displayName = b.nickname.ifBlank { b.recipientName }
            val initial = displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "M"
            Surface(
                onClick = { onSelectBeneficiary(b) },
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) ForestPrimary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) ForestDark else Color(0xFFEEF2FF)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) MintNeon else ForestPrimary,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${b.bankName} • ${b.accountNumber.takeLast(4)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TransferPreview() {
    MEbankingTheme {
        TransferContent(
            uiState = TransferUiState(
                isLoading = false,
                accounts = listOf(
                    Account(
                        id = 1,
                        userId = 1,
                        accountNumber = "100123456789",
                        accountType = AccountType.CHECKING,
                        balance = 50_000_000L,
                    ),
                ),
                selectedFromAccountId = 1,
                amountInput = "500000",
                toAccountNumber = "200123456789",
            ),
            onBack = {},
            onFromAccountSelected = {},
            onToAccountNumberChanged = {},
            onAmountChanged = {},
            onNoteChanged = {},
            onSubmit = {},
        )
    }
}

@Composable
private fun PresetAmountChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isAccent: Boolean = false,
) {
    val containerColor = when {
        selected -> ForestPrimary
        isAccent -> Color(0xFFA855F7).copy(alpha = 0.14f)
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        selected -> MintNeon
        isAccent -> Color(0xFFA855F7).copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val textColor = when {
        selected -> Color.White
        isAccent -> Color(0xFFA855F7)
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        shadowElevation = if (selected) 4.dp else 0.dp,
        modifier = modifier.height(40.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected || isAccent) FontWeight.Bold else FontWeight.SemiBold,
                color = textColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}
