package com.urbank.app.ui.transfer

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.urbank.app.UrBankApplication
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.model.Beneficiary
import com.urbank.app.domain.util.CurrencyFormatter
import com.urbank.app.domain.util.VietQrPayload
import com.urbank.app.ui.common.FaceVerificationDialog
import com.urbank.app.ui.common.OtpVerificationDialog
import com.urbank.app.ui.common.QrScannerDialog
import com.urbank.app.ui.common.ReceiptDialog
import com.urbank.app.ui.common.TransactionReceipt
import com.urbank.app.ui.common.label
import com.urbank.app.ui.home.UrBankIcons
import com.urbank.app.ui.theme.ChampagneMetallicStart
import com.urbank.app.ui.theme.CosmicBorderActive
import com.urbank.app.ui.theme.CosmicBorderSubtle
import com.urbank.app.ui.theme.CosmicCardElevated
import com.urbank.app.ui.theme.CosmicCardSurface
import com.urbank.app.ui.theme.CosmicControlBg
import com.urbank.app.ui.theme.CosmicEmeraldBg
import com.urbank.app.ui.theme.CosmicViolet
import com.urbank.app.ui.theme.HairlineBorder
import com.urbank.app.ui.theme.HairlineBorderSelected
import com.urbank.app.ui.theme.IceMist
import com.urbank.app.ui.theme.IncomeEmerald
import com.urbank.app.ui.theme.UrBankTheme
import com.urbank.app.ui.theme.NebulaAccentGradient
import com.urbank.app.ui.theme.NebulaAmber
import com.urbank.app.ui.theme.NebulaViolet
import com.urbank.app.ui.theme.PlatinumIce
import com.urbank.app.ui.theme.PrimaryCtaGradient
import com.urbank.app.ui.theme.SapphireGlow
import com.urbank.app.ui.theme.SpaceNavyTop
import com.urbank.app.ui.theme.StellarAmber
import com.urbank.app.ui.theme.StellarCyan
import com.urbank.app.ui.theme.SunsetGlow
import com.urbank.app.ui.theme.TextSecondaryDark
import com.urbank.app.ui.theme.UniverseBackground
import com.urbank.app.ui.theme.rememberIsDarkTheme

// Universe Deep Blue – Amber & Violet Palette Tokens
private val CosmicBgTop = SpaceNavyTop
private val NebulaRoseGlow = NebulaAmber
private val NebulaVioletGlow = NebulaViolet
private val SoftNebulaCardBg = CosmicCardSurface
private val SoftNebulaCardBgActive = CosmicCardElevated
private val SoftNebulaInnerBg = CosmicControlBg
private val SoftNebulaControlBg = CosmicControlBg
private val ChampagneRose = StellarAmber
private val ChampagneRoseLight = ChampagneMetallicStart
private val ChampagneRoseDeep = SunsetGlow
private val MutedSilver = TextSecondaryDark
private val BodySlate = Color(0xFFE2E8F0)
private val EmeraldText = IncomeEmerald
private val EmeraldBadgeBg = CosmicEmeraldBg
private val GalaxyBlue = Color(0xFF1E3A8A)
private val CopperRose = CosmicViolet

private val ChampagneMetalGradient = NebulaAccentGradient

private val ActionCtaGradient = PrimaryCtaGradient

private val AvatarCosmicGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF1E3A8A), CosmicControlBg),
)

private val ThinWalletIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "CosmicThinWallet",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        val paths = listOf(
            "M19 7 V4 A1 1 0 0 0 18 3 H5 A2 2 0 0 0 3 5 V19 A2 2 0 0 0 5 21 H19 A1 1 0 0 0 20 20 V16",
            "M3 7 H19 A2 2 0 0 1 21 9 V14 A2 2 0 0 1 19 16 H15 A2 2 0 0 1 13 14 V13 A2 2 0 0 1 15 11 H21",
            "M16.5 13.5 H16.51",
        )
        paths.forEach { d ->
            addPath(
                pathData = PathParser().parsePathString(d).toNodes(),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
    }.build()
}

@Composable
fun TransferScreen(
    onBack: () -> Unit,
    initialTargetAccount: String? = null,
    initialAmount: Long? = null,
    initialNote: String? = null,
    initialBankBin: String? = null,
    initialMerchantName: String? = null,
    initialIsMerchantPayment: Boolean = false,
    onNavigateToBeneficiaries: () -> Unit = {},
    onGoHome: () -> Unit = onBack,
    modifier: Modifier = Modifier,
    viewModel: TransferViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as UrBankApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(
        initialTargetAccount,
        initialAmount,
        initialNote,
        initialBankBin,
        initialMerchantName,
        initialIsMerchantPayment,
    ) {
        if (!initialTargetAccount.isNullOrBlank()) {
            viewModel.onApplyQrCode(
                accountNumber = initialTargetAccount,
                amount = initialAmount,
                purpose = initialNote,
                bankBin = initialBankBin,
                merchantName = initialMerchantName,
                isMerchantPayment = initialIsMerchantPayment,
            )
        }
    }

    TransferContent(
        uiState = uiState,
        onBack = onBack,
        onFromAccountSelected = viewModel::onFromAccountSelected,
        onToAccountNumberChanged = viewModel::onToAccountNumberChanged,
        onAmountChanged = viewModel::onAmountChanged,
        onAddQuickAmount = viewModel::onAddQuickAmount,
        onNoteChanged = viewModel::onNoteChanged,
        onToggleInterbank = viewModel::setInterbankMode,
        onBankSelected = viewModel::onBankSelected,
        onToggleSaveBeneficiary = viewModel::onToggleSaveBeneficiary,
        onSelectBeneficiary = viewModel::onSelectBeneficiary,
        onSubmit = viewModel::initiateTransfer,
        onToggleVnPaySandbox = viewModel::onToggleVnPaySandbox,
        onDismissVnPaySheet = viewModel::dismissVnPaySheet,
        onVnPayConfirmed = viewModel::onVnPayConfirmed,
        onVnPayFailed = viewModel::onVnPayFailed,
        onVerifyOtp = viewModel::onVerifyOtp,
        onResendOtp = viewModel::onResendOtp,
        onDismissOtpDialog = viewModel::onDismissOtpDialog,
        onVerifyFace = viewModel::onVerifyFace,
        onVerifyFaceWithPin = viewModel::onVerifyFaceWithPin,
        onDismissFaceDialog = viewModel::onDismissFaceDialog,
        onDismissReceipt = viewModel::onDismissReceipt,
        onSaveReceiptTemplate = viewModel::saveTemplateFromReceipt,
        onNewTransaction = viewModel::startNewTransactionAfterReceipt,
        onOpenQrScanner = { viewModel.onShowQrScanner(true) },
        onDismissQrScanner = { viewModel.onShowQrScanner(false) },
        onApplyQrCode = viewModel::onApplyQrCode,
        onNavigateToBeneficiaries = onNavigateToBeneficiaries,
        onGoHome = onGoHome,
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
    onAddQuickAmount: (Long) -> Unit = { delta ->
        val next = ((uiState.parsedAmount ?: 0L) + delta).coerceAtMost(999_999_999_999L)
        onAmountChanged(next.toString())
    },
    onToggleInterbank: (Boolean) -> Unit = {},
    onBankSelected: (String) -> Unit = {},
    onToggleSaveBeneficiary: (Boolean) -> Unit = {},
    onSelectBeneficiary: (Beneficiary) -> Unit = {},
    onNavigateToBeneficiaries: () -> Unit = {},
    onVerifyOtp: (String) -> Unit = {},
    onResendOtp: () -> Unit = {},
    onDismissOtpDialog: () -> Unit = {},
    onVerifyFace: () -> Unit = {},
    onVerifyFaceWithPin: (String) -> Unit = { _ -> onVerifyFace() },
    onDismissFaceDialog: () -> Unit = {},
    onDismissReceipt: () -> Unit = {},
    onSaveReceiptTemplate: (TransactionReceipt) -> Unit = {},
    onNewTransaction: () -> Unit = {},
    onGoHome: () -> Unit = onBack,
    onOpenQrScanner: () -> Unit = {},
    onDismissQrScanner: () -> Unit = {},
    onApplyQrCode: (String, Long?, String?, String?, String?, String?, Boolean) -> Unit = { _, _, _, _, _, _, _ -> },
    onToggleVnPaySandbox: (Boolean) -> Unit = {},
    onDismissVnPaySheet: () -> Unit = {},
    onVnPayConfirmed: (String) -> Unit = {},
    onVnPayFailed: (String) -> Unit = {},
) {
    val isDark = rememberIsDarkTheme()
    val view = LocalView.current
    if (!view.isInEditMode) {
        DisposableEffect(isDark) {
            val window = (view.context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            controller?.isAppearanceLightStatusBars = !isDark
            onDispose {
                controller?.isAppearanceLightStatusBars = !isDark
            }
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { snackbarHostState.showSnackbar(it) }
    }
    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { snackbarHostState.showSnackbar(it) }
    }

    var accountDropdownExpanded by remember { mutableStateOf(false) }

    val primaryInk = if (isDark) Color.White else Color(0xFF0F172A)
    val secondaryInk = if (isDark) MutedSilver else Color(0xFF64748B)
    val bodyInk = if (isDark) BodySlate else Color(0xFF334155)
    val cardBg = if (isDark) SoftNebulaCardBg else Color.White
    val cardBgActive = if (isDark) SoftNebulaCardBgActive else Color(0xFFEFF6FF)
    val innerBg = if (isDark) SoftNebulaInnerBg.copy(alpha = 0.78f) else Color(0xFFF8FAFC)
    val borderSubtle = if (isDark) ChampagneRose.copy(alpha = 0.25f) else Color(0xFFE2E8F0)
    val accentPrimary = if (isDark) ChampagneRose else Color(0xFF2563EB)
    val accentHighlight = if (isDark) ChampagneRoseLight else Color(0xFF1D4ED8)
    val emeraldSurface = if (isDark) EmeraldBadgeBg else Color(0xFFECFDF5)
    val emeraldInk = if (isDark) EmeraldText else Color(0xFF059669)
    val errorSurface = if (isDark) Color(0xFF450A0A).copy(alpha = 0.65f) else Color(0xFFFEF2F2)
    val errorBorder = if (isDark) Color(0xFFF87171).copy(alpha = 0.55f) else Color(0xFFEF4444)
    val errorInk = if (isDark) Color(0xFFFEE2E2) else Color(0xFF991B1B)

    Box(modifier = modifier.fillMaxSize()) {
        if (isDark) {
            SoftCosmicRoseNebulaBackdrop(modifier = Modifier.fillMaxSize())
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFF8FAFC), Color(0xFFEFF6FF)),
                        ),
                    ),
            )
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentColor = primaryInk,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TransferCosmicTopBar(
                    isDark = isDark,
                    onBack = onBack,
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
                    CircularProgressIndicator(color = accentPrimary)
                }

                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // 1. Source Account (ExposedDropdownMenuBox)
                    item {
                        Text(
                            text = "Tài khoản nguồn",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryInk,
                        )
                        Spacer(Modifier.height(8.dp))
                        if (uiState.accounts.isEmpty()) {
                            SoftNebulaCard(
                                containerColor = cardBg,
                                borderColor = borderSubtle,
                            ) {
                                Text(
                                    text = "Không có tài khoản khả dụng để chuyển tiền",
                                    color = secondaryInk,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        } else {
                            ExposedDropdownMenuBox(
                                expanded = accountDropdownExpanded,
                                onExpandedChange = { accountDropdownExpanded = !accountDropdownExpanded },
                            ) {
                                val selectedAcc = uiState.selectedFromAccount
                                OutlinedTextField(
                                    value = if (selectedAcc != null) {
                                        "${selectedAcc.accountType.label()} • ${selectedAcc.accountNumber} (${CurrencyFormatter.formatVnd(selectedAcc.balance)})"
                                    } else {
                                        "Chọn tài khoản nguồn"
                                    },
                                    onValueChange = {},
                                    readOnly = true,
                                    singleLine = true,
                                    leadingIcon = {
                                        Icon(
                                            imageVector = ThinWalletIcon,
                                            contentDescription = null,
                                            tint = accentPrimary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = accountDropdownExpanded)
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = softNebulaTextFieldColors(
                                        isDark = isDark,
                                        withBorder = true,
                                        containerColor = cardBg,
                                        borderColor = borderSubtle,
                                        focusedBorderColor = accentPrimary,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                                )
                                ExposedDropdownMenu(
                                    expanded = accountDropdownExpanded,
                                    onDismissRequest = { accountDropdownExpanded = false },
                                ) {
                                    uiState.accounts.forEach { account ->
                                        DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Text(
                                                        text = "${account.accountType.label()} • ${account.accountNumber}",
                                                        fontWeight = FontWeight.SemiBold,
                                                    )
                                                    Text(
                                                        text = "Số dư: ${CurrencyFormatter.formatVnd(account.balance)}",
                                                        fontSize = 12.sp,
                                                        color = accentPrimary,
                                                        style = MaterialTheme.typography.bodySmall.copy(
                                                            fontFeatureSettings = "tnum",
                                                        ),
                                                    )
                                                }
                                            },
                                            onClick = {
                                                onFromAccountSelected(account.id)
                                                accountDropdownExpanded = false
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Unified Napas 24/7 Bank Selector (includes UrBank + external banks)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Ngân hàng thụ hưởng (Napas 24/7)",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = primaryInk,
                                )
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = emeraldSurface,
                                    border = BorderStroke(0.8.dp, emeraldInk.copy(alpha = 0.35f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = emeraldInk,
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Text(
                                            text = "Miễn phí 24/7",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = emeraldInk,
                                        )
                                    }
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(uiState.supportedBanks) { bank ->
                                    val isSelected = uiState.selectedBankCode == bank.bankCode
                                    Surface(
                                        onClick = { onBankSelected(bank.bankCode) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) {
                                            accentPrimary.copy(alpha = if (isDark) 0.16f else 0.12f)
                                        } else {
                                            cardBg
                                        },
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) accentPrimary else borderSubtle,
                                        ),
                                    ) {
                                        Text(
                                            text = bank.shortName,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) accentHighlight else bodyInk,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Recent & Saved Beneficiaries
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Người nhận đã lưu & Gần đây",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = primaryInk,
                                )
                                TextButton(
                                    onClick = onNavigateToBeneficiaries,
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Danh bạ",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = accentPrimary,
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = accentPrimary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                            BeneficiaryCarouselRow(
                                isDark = isDark,
                                savedBeneficiaries = uiState.savedBeneficiaries,
                                selectedAccountNumber = uiState.toAccountNumber,
                                onSelectBeneficiary = onSelectBeneficiary,
                            )
                        }
                    }

                    if (uiState.isMerchantQrPayment) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = emeraldSurface,
                                border = BorderStroke(1.dp, emeraldInk.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Storefront,
                                        contentDescription = null,
                                        tint = emeraldInk,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Column {
                                        Text(
                                            text = "Thanh toán QR cửa hàng / Merchant",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = emeraldInk,
                                        )
                                        Text(
                                            text = "Giao dịch thanh toán tại cửa hàng sẽ được tích điểm UrRewards.",
                                            fontSize = 11.5.sp,
                                            color = secondaryInk,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Target Account Number Input
                    item {
                        val selectedBankName = uiState.selectedBank?.shortName ?: "UrBank"
                        val expectedDigits = uiState.requiredDigitsForSelectedBank
                        val fieldLabel = "Số tài khoản $selectedBankName nhận tiền"
                        val supportText = "Bắt buộc đúng $expectedDigits chữ số đối với ngân hàng $selectedBankName"

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = cardBg,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (!uiState.beneficiaryLookupError.isNullOrBlank()) errorBorder else borderSubtle,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                OutlinedTextField(
                                    value = uiState.toAccountNumber,
                                    onValueChange = onToAccountNumberChanged,
                                    placeholder = {
                                        Text(
                                            text = fieldLabel,
                                            color = secondaryInk,
                                            fontSize = 14.sp,
                                        )
                                    },
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                                        color = primaryInk,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    singleLine = true,
                                    enabled = !uiState.isSubmitting,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Next,
                                    ),
                                    colors = softNebulaTextFieldColors(isDark = isDark),
                                    trailingIcon = {
                                        TextButton(onClick = onOpenQrScanner) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Rounded.QrCodeScanner,
                                                    contentDescription = "Quét QR",
                                                    tint = accentPrimary,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = "Quét QR",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = accentPrimary,
                                                )
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            Text(
                                text = supportText,
                                fontSize = 12.sp,
                                color = secondaryInk,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                            if (uiState.isLookingUpBeneficiary) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = accentPrimary,
                                    )
                                    Text(
                                        text = "Đang tra cứu tên người thụ hưởng...",
                                        fontSize = 12.sp,
                                        color = secondaryInk,
                                    )
                                }
                            } else if (!uiState.beneficiaryLookupError.isNullOrBlank()) {
                                Text(
                                    text = uiState.beneficiaryLookupError,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFDC2626),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }

                    // 5. Beneficiary Name Verification Badge
                    if (!uiState.beneficiaryName.isNullOrBlank()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isDark) Color(0xFF064E3B).copy(alpha = 0.26f) else emeraldSurface,
                                border = BorderStroke(1.dp, emeraldInk.copy(alpha = 0.40f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = emeraldSurface,
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.VerifiedUser,
                                                contentDescription = null,
                                                tint = emeraldInk,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Tên người thụ hưởng đã tra cứu",
                                            fontSize = 11.sp,
                                            color = secondaryInk,
                                        )
                                        Text(
                                            text = uiState.beneficiaryName,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = accentHighlight,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 6. Amount Input Card + Available Balance + Cumulative Preset Grid
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SoftNebulaCard(
                                containerColor = cardBg,
                                borderColor = borderSubtle,
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "Số tiền giao dịch",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = primaryInk,
                                        )
                                        uiState.parsedAmount?.takeIf { it > 0 }?.let { amount ->
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Text(
                                                    text = CurrencyFormatter.formatVnd(amount),
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontFeatureSettings = "tnum",
                                                    ),
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = accentHighlight,
                                                )
                                                TextButton(
                                                    onClick = { onAmountChanged("") },
                                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                                ) {
                                                    Text("Xóa", fontSize = 12.sp, color = secondaryInk)
                                                }
                                            }
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = innerBg,
                                        border = BorderStroke(1.dp, borderSubtle),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        OutlinedTextField(
                                            value = uiState.amountInput,
                                            onValueChange = onAmountChanged,
                                            placeholder = {
                                                Text(
                                                    text = "Nhập số tiền (> 2.000 ₫)",
                                                    color = secondaryInk,
                                                    fontSize = 16.sp,
                                                )
                                            },
                                            textStyle = MaterialTheme.typography.headlineSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = primaryInk,
                                                fontFeatureSettings = "tnum",
                                            ),
                                            singleLine = true,
                                            enabled = !uiState.isSubmitting,
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Number,
                                                imeAction = ImeAction.Next,
                                            ),
                                            colors = softNebulaTextFieldColors(isDark = isDark),
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }

                                    val balance = uiState.selectedFromAccount?.balance
                                    Text(
                                        text = if (balance != null) {
                                            "Số dư khả dụng: ${CurrencyFormatter.formatVnd(balance)}"
                                        } else {
                                            "Tối thiểu trên 2.000 đồng"
                                        },
                                        fontSize = 12.sp,
                                        fontWeight = if (balance != null) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (balance != null) accentHighlight else secondaryInk,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                    )
                                }
                            }

                            // Cumulative Quick Add 2x3 Grid: 10k, 20k, 50k / 100k, 200k, 500k
                            val row1 = listOf(
                                10_000L to "+10.000",
                                20_000L to "+20.000",
                                50_000L to "+50.000",
                            )
                            val row2 = listOf(
                                100_000L to "+100.000",
                                200_000L to "+200.000",
                                500_000L to "+500.000",
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Cộng dồn nhanh:",
                                    fontSize = 12.sp,
                                    color = secondaryInk,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    row1.forEach { (amt, label) ->
                                        PresetAmountChip(
                                            isDark = isDark,
                                            label = label,
                                            selected = false,
                                            onClick = { onAddQuickAmount(amt) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    row2.forEach { (amt, label) ->
                                        PresetAmountChip(
                                            isDark = isDark,
                                            label = label,
                                            selected = false,
                                            onClick = { onAddQuickAmount(amt) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 7. Note Input
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = cardBg,
                            border = BorderStroke(1.dp, borderSubtle),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedTextField(
                                value = uiState.note,
                                onValueChange = onNoteChanged,
                                placeholder = {
                                    Text(
                                        text = "Nội dung chuyển khoản (không bắt buộc)",
                                        color = secondaryInk,
                                        fontSize = 14.sp,
                                    )
                                },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = primaryInk),
                                enabled = !uiState.isSubmitting,
                                maxLines = 2,
                                colors = softNebulaTextFieldColors(isDark = isDark),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    // 8. Save to Beneficiary Directory Checkbox
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = cardBg,
                            border = BorderStroke(1.dp, borderSubtle),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleSaveBeneficiary(!uiState.saveToBeneficiaryBook) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = uiState.saveToBeneficiaryBook,
                                    onCheckedChange = onToggleSaveBeneficiary,
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = accentPrimary,
                                        checkmarkColor = if (isDark) CosmicBgTop else Color.White,
                                        uncheckedColor = secondaryInk,
                                    ),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Lưu vào Sổ Danh bạ Người thụ hưởng Yêu thích",
                                    fontSize = 14.sp,
                                    color = bodyInk,
                                )
                            }
                        }
                    }

                    // 9. Error / Success Feedback
                    if (uiState.errorMessage != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = errorSurface,
                                border = BorderStroke(1.dp, errorBorder),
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
                                        tint = errorBorder,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = uiState.errorMessage,
                                        color = errorInk,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    }
                    if (uiState.successMessage != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = emeraldSurface,
                                border = BorderStroke(1.dp, emeraldInk.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = uiState.successMessage,
                                    modifier = Modifier.padding(14.dp),
                                    color = emeraldInk,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

                    // 10. Live Transfer Summary Card
                    val previewAmount = uiState.parsedAmount
                    if (previewAmount != null && previewAmount > 0 && uiState.toAccountNumber.isNotBlank()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = cardBgActive,
                                border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "Tóm tắt lệnh chuyển",
                                            fontSize = 12.sp,
                                            color = secondaryInk,
                                        )
                                        Text(
                                            text = "Phí: 0 ₫",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = emeraldInk,
                                        )
                                    }
                                    HorizontalDivider(color = borderSubtle)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = uiState.beneficiaryName ?: uiState.toAccountNumber,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = primaryInk,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "${uiState.selectedBank?.shortName ?: "UrBank"} • ${uiState.toAccountNumber}",
                                                fontSize = 12.sp,
                                                color = secondaryInk,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFeatureSettings = "tnum",
                                                ),
                                            )
                                        }
                                        Text(
                                            text = CurrencyFormatter.formatVnd(previewAmount),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = accentHighlight,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFeatureSettings = "tnum",
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 10.5 Payment Channel Selector (Napas 24/7 vs VNPAY Sandbox)
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = cardBg,
                            border = BorderStroke(1.dp, borderSubtle),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Kênh thực hiện giao dịch",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryInk,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    listOf(
                                        false to "Napas 24/7 / Nội bộ",
                                        true to "Cổng VNPAY",
                                    ).forEach { (isVnPay, label) ->
                                        val selected = uiState.useVnPaySandbox == isVnPay
                                        Surface(
                                            onClick = { onToggleVnPaySandbox(isVnPay) },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (selected) cardBgActive else innerBg,
                                            border = BorderStroke(
                                                width = if (selected) 1.5.dp else 1.dp,
                                                color = if (selected) accentPrimary else borderSubtle,
                                            ),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center,
                                            ) {
                                                Icon(
                                                    imageVector = if (isVnPay) Icons.Rounded.QrCode2 else Icons.Rounded.SwapHoriz,
                                                    contentDescription = null,
                                                    tint = if (selected) accentHighlight else secondaryInk,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = label,
                                                    fontSize = 12.sp,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (selected) primaryInk else secondaryInk,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 11. Confirm CTA (always clickable when accounts exist so <= 2000 error triggers clearly!)
                    item {
                        Spacer(Modifier.height(4.dp))
                        val canTapConfirm = !uiState.isSubmitting && uiState.accounts.isNotEmpty()
                        Button(
                            onClick = onSubmit,
                            enabled = canTapConfirm,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                contentColor = Color.White,
                                disabledContentColor = Color.White.copy(alpha = 0.52f),
                            ),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        brush = if (canTapConfirm) {
                                            ActionCtaGradient
                                        } else {
                                            Brush.linearGradient(
                                                listOf(
                                                    GalaxyBlue.copy(alpha = 0.45f),
                                                    CopperRose.copy(alpha = 0.45f),
                                                ),
                                            )
                                        },
                                    ),
                            ) {
                                if (uiState.isSubmitting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White,
                                    )
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Send,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = if (canTapConfirm) 1f else 0.55f),
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = when {
                                                uiState.useVnPaySandbox -> "Tiếp tục qua VNPAY"
                                                uiState.isMerchantQrPayment -> "Xác nhận thanh toán QR"
                                                else -> "Xác nhận chuyển khoản"
                                            },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = Color.White.copy(alpha = if (canTapConfirm) 1f else 0.55f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.showVnPaySheet) {
        val amount = uiState.parsedAmount ?: 0L
        val targetLabel = uiState.beneficiaryName ?: uiState.toAccountNumber
        val bankLabel = uiState.selectedBank?.shortName ?: "UrBank"
        com.urbank.app.ui.common.VnPayDirectWebViewDialog(
            amount = amount,
            orderDescription = "Chuyen tien $targetLabel ($bankLabel)",
            onDismiss = onDismissVnPaySheet,
            onPaymentSucceeded = onVnPayConfirmed,
            onPaymentFailed = onVnPayFailed,
        )
    }

    if (uiState.showOtpDialog || uiState.showFaceDialog) {
        com.urbank.app.ui.common.TransactionAuthSheet(
            transactionTitle = when {
                uiState.isMerchantQrPayment -> "Thanh toán QR cửa hàng"
                else -> "Chuyển tiền Napas 24/7"
            },
            amount = uiState.parsedAmount ?: 0L,
            requiresBiometricFirst = uiState.showFaceDialog,
            simulatedOtpCode = uiState.simulatedOtpCode,
            isVerifying = uiState.isVerifyingOtp || uiState.isVerifyingFace || uiState.isSubmitting,
            errorMessage = uiState.otpErrorMessage ?: uiState.faceErrorMessage,
            reasonText = uiState.faceReasonMessage,
            onResendOtp = onResendOtp,
            onVerifyPinOrOtp = onVerifyOtp,
            onVerifyBiometricAndPin = onVerifyFaceWithPin,
            onDismiss = {
                onDismissOtpDialog()
                onDismissFaceDialog()
            },
        )
    }

    uiState.completedReceipt?.let { receipt ->
        ReceiptDialog(
            receipt = receipt,
            onDismiss = onDismissReceipt,
            onSaveTemplate = { onSaveReceiptTemplate(receipt) },
            onNewTransaction = onNewTransaction,
            onGoHome = {
                onDismissReceipt()
                onGoHome()
            },
            saveTemplateLabel = "Lưu danh bạ",
        )
    }

    if (uiState.showQrScanner) {
        QrScannerDialog(
            onDismiss = onDismissQrScanner,
            onScanned = { raw ->
                val parsed = VietQrPayload.parseTransferQr(raw)
                if (parsed != null) {
                    onApplyQrCode(
                        parsed.accountNumber,
                        parsed.amount,
                        parsed.note,
                        null,
                        parsed.bankBin,
                        parsed.merchantName,
                        parsed.isMerchantPayment,
                    )
                    null
                } else {
                    "Mã QR không hợp lệ hoặc đã bị chỉnh sửa."
                }
            },
        )
    }
}

@Composable
private fun SoftCosmicRoseNebulaBackdrop(modifier: Modifier = Modifier) {
    UniverseBackground(modifier = modifier)
}

@Composable
private fun SoftNebulaCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(18.dp),
    borderColor: Color = CosmicBorderSubtle,
    borderWidth: androidx.compose.ui.unit.Dp = 1.dp,
    containerColor: Color = SoftNebulaCardBg,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        shape = shape,
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(content = content)
    }
}

@Composable
private fun TransferCosmicTopBar(
    isDark: Boolean,
    onBack: () -> Unit,
) {
    val controlBg = if (isDark) SoftNebulaControlBg else Color.White
    val borderBrush = if (isDark) HairlineBorder else SolidColor(Color(0xFFE2E8F0))
    val titleColor = if (isDark) Color.White else Color(0xFF0F172A)
    val subtitleColor = if (isDark) ChampagneRose else Color(0xFF2563EB)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = controlBg,
            border = BorderStroke(1.dp, borderBrush),
            modifier = Modifier.size(38.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = titleColor,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Column {
            Text(
                text = "Chuyển tiền UrBank",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = titleColor,
            )
            Text(
                text = "Chuyển tiền nhanh Napas 24/7",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = subtitleColor,
            )
        }
    }
}

@Composable
private fun softNebulaTextFieldColors(
    isDark: Boolean = true,
    withBorder: Boolean = false,
    containerColor: Color = Color.Transparent,
    borderColor: Color = Color.Transparent,
    focusedBorderColor: Color = Color.Transparent,
) = OutlinedTextFieldDefaults.colors(
    focusedTextColor = if (isDark) Color.White else Color(0xFF0F172A),
    unfocusedTextColor = if (isDark) Color.White else Color(0xFF0F172A),
    disabledTextColor = (if (isDark) BodySlate else Color(0xFF334155)).copy(alpha = 0.65f),
    focusedBorderColor = if (withBorder) focusedBorderColor else Color.Transparent,
    unfocusedBorderColor = if (withBorder) borderColor else Color.Transparent,
    disabledBorderColor = if (withBorder) borderColor.copy(alpha = 0.5f) else Color.Transparent,
    focusedContainerColor = containerColor,
    unfocusedContainerColor = containerColor,
    disabledContainerColor = containerColor,
    cursorColor = if (isDark) ChampagneRoseLight else Color(0xFF2563EB),
)

@Composable
private fun BeneficiaryCarouselRow(
    isDark: Boolean,
    savedBeneficiaries: List<Beneficiary>,
    selectedAccountNumber: String,
    onSelectBeneficiary: (Beneficiary) -> Unit,
) {
    val displayList = savedBeneficiaries.ifEmpty {
        listOf(
            Beneficiary("d1", 1L, "200123456789", "PHẠM MINH QUÂN", "TK Tiết kiệm", "UrBank", VietQrPayload.URBANK_BIN, ""),
            Beneficiary("d2", 1L, "300123456789", "UR STORE TIỆN ÍCH", "Cửa hàng", "UrBank", VietQrPayload.URBANK_BIN, ""),
            Beneficiary("d3", 1L, "0110022334", "NGUYỄN THỊ MAI", "Tiền thuê nhà", "Vietcombank", "970436", ""),
        )
    }
    val cardBg = if (isDark) SoftNebulaCardBg else Color.White
    val cardBgActive = if (isDark) SoftNebulaCardBgActive else Color(0xFFEFF6FF)
    val nameColor = if (isDark) Color.White else Color(0xFF0F172A)
    val subColor = if (isDark) MutedSilver else Color(0xFF64748B)
    val selectedStroke = if (isDark) SapphireGlow.copy(alpha = 0.90f) else Color(0xFF2563EB)
    val unselectedStroke = if (isDark) SapphireGlow.copy(alpha = 0.24f) else Color(0xFFE2E8F0)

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
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) cardBgActive else cardBg,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) selectedStroke else unselectedStroke,
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AvatarCosmicGradient)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) StellarCyan.copy(alpha = 0.65f) else SapphireGlow.copy(alpha = 0.34f),
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = initial,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = IceMist,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = displayName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = nameColor,
                        )
                        Text(
                            text = "${b.bankName} • ${b.accountNumber.takeLast(4)}",
                            fontSize = 11.sp,
                            color = subColor,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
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
    UrBankTheme {
        TransferContent(
            uiState = TransferUiState(
                isLoading = false,
                accounts = listOf(
                    Account(
                        id = 1,
                        userId = 1,
                        accountNumber = "100123456789",
                        accountType = AccountType.CHECKING,
                        balance = 47_153_000L,
                    ),
                    Account(
                        id = 2,
                        userId = 1,
                        accountNumber = "200123456789",
                        accountType = AccountType.SAVING,
                        balance = 101_000_000L,
                    ),
                    Account(
                        id = 3,
                        userId = 1,
                        accountNumber = "300123456789",
                        accountType = AccountType.MORTGAGE,
                        balance = 0L,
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
    isDark: Boolean = true,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = when {
        selected && isDark -> ChampagneRose.copy(alpha = 0.15f)
        isDark -> SoftNebulaCardBg
        selected -> Color(0xFFEFF6FF)
        else -> Color.White
    }
    val borderColor = when {
        selected && isDark -> ChampagneRose
        isDark -> ChampagneRose.copy(alpha = 0.22f)
        selected -> Color(0xFF2563EB)
        else -> Color(0xFFE2E8F0)
    }
    val textColor = when {
        selected && isDark -> ChampagneRoseLight
        isDark -> BodySlate
        selected -> Color(0xFF1D4ED8)
        else -> Color(0xFF0F172A)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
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
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = textColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            )
        }
    }
}
