package com.mebanking.app.ui.transfer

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
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.mebanking.app.ui.common.TransactionReceipt
import com.mebanking.app.ui.common.label
import com.mebanking.app.ui.home.MEBankingIcons
import com.mebanking.app.ui.theme.ChampagneMetallicStart
import com.mebanking.app.ui.theme.CosmicBorderActive
import com.mebanking.app.ui.theme.CosmicBorderSubtle
import com.mebanking.app.ui.theme.CosmicCardElevated
import com.mebanking.app.ui.theme.CosmicCardSurface
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicEmeraldBg
import com.mebanking.app.ui.theme.CosmicViolet
import com.mebanking.app.ui.theme.HairlineBorder
import com.mebanking.app.ui.theme.HairlineBorderSelected
import com.mebanking.app.ui.theme.IceMist
import com.mebanking.app.ui.theme.IncomeEmerald
import com.mebanking.app.ui.theme.MEbankingTheme
import com.mebanking.app.ui.theme.NebulaAccentGradient
import com.mebanking.app.ui.theme.NebulaAmber
import com.mebanking.app.ui.theme.NebulaViolet
import com.mebanking.app.ui.theme.PlatinumIce
import com.mebanking.app.ui.theme.PrimaryCtaGradient
import com.mebanking.app.ui.theme.SapphireGlow
import com.mebanking.app.ui.theme.SpaceNavyTop
import com.mebanking.app.ui.theme.StellarAmber
import com.mebanking.app.ui.theme.StellarCyan
import com.mebanking.app.ui.theme.SunsetGlow
import com.mebanking.app.ui.theme.TextSecondaryDark
import com.mebanking.app.ui.theme.ThemeManager
import com.mebanking.app.ui.theme.ThemeMode
import com.mebanking.app.ui.theme.UniverseBackground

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
    onNavigateToBeneficiaries: () -> Unit = {},
    onGoHome: () -> Unit = onBack,
    modifier: Modifier = Modifier,
    viewModel: TransferViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(initialTargetAccount, initialAmount, initialNote, initialBankBin, initialMerchantName) {
        if (!initialTargetAccount.isNullOrBlank()) {
            viewModel.onApplyQrCode(
                accountNumber = initialTargetAccount,
                amount = initialAmount,
                purpose = initialNote,
                bankBin = initialBankBin,
                merchantName = initialMerchantName,
            )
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
    onApplyQrCode: (String, Long?, String?, String?, String?, String?) -> Unit = { _, _, _, _, _, _ -> },
) {
    val currentThemeMode by ThemeManager.themeMode.collectAsState()
    val appIsDark = when (currentThemeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        DisposableEffect(appIsDark) {
            val window = (view.context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            controller?.isAppearanceLightStatusBars = false
            onDispose {
                controller?.isAppearanceLightStatusBars = !appIsDark
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        SoftCosmicRoseNebulaBackdrop(modifier = Modifier.fillMaxSize())

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentColor = Color.White,
            topBar = {
                TransferCosmicTopBar(
                    isInterbankMode = uiState.isInterbankMode,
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
                    CircularProgressIndicator(color = ChampagneRose)
                }

                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // 1. Segmented Channel Control
                    item {
                        TransferChannelSegmentedControl(
                            isInterbankMode = uiState.isInterbankMode,
                            onSelectInternal = { onToggleInterbank(false) },
                            onSelectInterbank = { onToggleInterbank(true) },
                        )
                    }

                    // 2. Source Accounts
                    item {
                        Text(
                            text = "Tài khoản nguồn",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                    }
                    if (uiState.accounts.isEmpty()) {
                        item {
                            SoftNebulaCard {
                                Text(
                                    text = "Không có tài khoản khả dụng để chuyển tiền",
                                    color = MutedSilver,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    } else {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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

                    // 3. Interbank Bank Selector
                    if (uiState.isInterbankMode) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Ngân hàng thụ hưởng (Napas 24/7)",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(99.dp),
                                        color = EmeraldBadgeBg,
                                        border = BorderStroke(0.8.dp, EmeraldText.copy(alpha = 0.35f)),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Bolt,
                                                contentDescription = null,
                                                tint = EmeraldText,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Text(
                                                text = "Miễn phí 24/7",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = EmeraldText,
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
                                            color = if (isSelected) ChampagneRose.copy(alpha = 0.16f) else SoftNebulaCardBg,
                                            border = BorderStroke(
                                                width = if (isSelected) 1.5.dp else 1.dp,
                                                color = ChampagneRose.copy(alpha = if (isSelected) 1f else 0.22f),
                                            ),
                                        ) {
                                            Text(
                                                text = bank.shortName,
                                                fontSize = 13.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) ChampagneRoseLight else BodySlate,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Recent & Saved Beneficiaries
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
                                    color = Color.White,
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
                                            color = ChampagneRose,
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = ChampagneRose,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                            BeneficiaryCarouselRow(
                                savedBeneficiaries = uiState.savedBeneficiaries,
                                selectedAccountNumber = uiState.toAccountNumber,
                                onSelectBeneficiary = onSelectBeneficiary,
                            )
                        }
                    }

                    // 5. Target Account Number Input
                    item {
                        val fieldLabel = if (uiState.isInterbankMode) {
                            "Số tài khoản ${uiState.selectedBank?.shortName ?: "Napas"} nhận tiền"
                        } else {
                            "Số tài khoản YourBank nhận tiền"
                        }
                        val supportText = if (uiState.isInterbankMode) {
                            "Chuyển liên ngân hàng Napas 24/7 nhận ngay trong 3 giây"
                        } else {
                            "Tài khoản nội bộ YourBank (ví dụ: 200123456789)"
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SoftNebulaCardBg,
                                border = BorderStroke(1.dp, ChampagneRose.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                OutlinedTextField(
                                    value = uiState.toAccountNumber,
                                    onValueChange = onToAccountNumberChanged,
                                    placeholder = {
                                        Text(
                                            text = fieldLabel,
                                            color = MutedSilver,
                                            fontSize = 14.sp,
                                        )
                                    },
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    singleLine = true,
                                    enabled = !uiState.isSubmitting,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Next,
                                    ),
                                    colors = softNebulaTextFieldColors(),
                                    trailingIcon = {
                                        TextButton(onClick = onOpenQrScanner) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Rounded.QrCodeScanner,
                                                    contentDescription = "Quét QR",
                                                    tint = ChampagneRose,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = "Quét QR",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ChampagneRose,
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
                                color = MutedSilver,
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
                                        color = ChampagneRose,
                                    )
                                    Text(
                                        text = "Đang tra cứu tên người thụ hưởng...",
                                        fontSize = 12.sp,
                                        color = MutedSilver,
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

                    // 6. Beneficiary Name Verification Badge
                    if (!uiState.beneficiaryName.isNullOrBlank()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF064E3B).copy(alpha = 0.26f),
                                border = BorderStroke(1.dp, EmeraldText.copy(alpha = 0.40f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = EmeraldBadgeBg,
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.VerifiedUser,
                                                contentDescription = null,
                                                tint = EmeraldText,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Tên người thụ hưởng đã tra cứu",
                                            fontSize = 11.sp,
                                            color = MutedSilver,
                                        )
                                        Text(
                                            text = uiState.beneficiaryName,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ChampagneRoseLight,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 7. Amount Input Card + Available Balance + Quick Preset Grid
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SoftNebulaCard {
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
                                            color = Color.White,
                                        )
                                        uiState.parsedAmount?.takeIf { it > 0 }?.let { amount ->
                                            Text(
                                                text = CurrencyFormatter.formatVnd(amount),
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFeatureSettings = "tnum",
                                                ),
                                                fontWeight = FontWeight.ExtraBold,
                                                color = ChampagneRoseLight,
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = SoftNebulaInnerBg.copy(alpha = 0.78f),
                                        border = BorderStroke(1.dp, ChampagneRose.copy(alpha = 0.22f)),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        OutlinedTextField(
                                            value = uiState.amountInput,
                                            onValueChange = onAmountChanged,
                                            placeholder = {
                                                Text(
                                                    text = "Nhập số tiền (VND)",
                                                    color = MutedSilver,
                                                    fontSize = 16.sp,
                                                )
                                            },
                                            textStyle = MaterialTheme.typography.headlineSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                fontFeatureSettings = "tnum",
                                            ),
                                            singleLine = true,
                                            enabled = !uiState.isSubmitting,
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Number,
                                                imeAction = ImeAction.Next,
                                            ),
                                            colors = softNebulaTextFieldColors(),
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }

                                    val balance = uiState.selectedFromAccount?.balance
                                    Text(
                                        text = if (balance != null) {
                                            "Số dư khả dụng: ${CurrencyFormatter.formatVnd(balance)}"
                                        } else {
                                            "Nhập số tiền muốn chuyển"
                                        },
                                        fontSize = 12.sp,
                                        fontWeight = if (balance != null) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (balance != null) ChampagneRoseLight else MutedSilver,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                    )
                                }
                            }

                            // Quick Preset 2x3 Grid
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
                    }

                    // 8. Note Input
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SoftNebulaCardBg,
                            border = BorderStroke(1.dp, ChampagneRose.copy(alpha = 0.22f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedTextField(
                                value = uiState.note,
                                onValueChange = onNoteChanged,
                                placeholder = {
                                    Text(
                                        text = "Nội dung chuyển khoản (không bắt buộc)",
                                        color = MutedSilver,
                                        fontSize = 14.sp,
                                    )
                                },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                enabled = !uiState.isSubmitting,
                                maxLines = 2,
                                colors = softNebulaTextFieldColors(),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    // 9. Save to Beneficiary Directory Checkbox
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SoftNebulaCardBg,
                            border = BorderStroke(1.dp, ChampagneRose.copy(alpha = 0.22f)),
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
                                        checkedColor = ChampagneRose,
                                        checkmarkColor = CosmicBgTop,
                                        uncheckedColor = MutedSilver,
                                    ),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Lưu vào Sổ Danh bạ Người thụ hưởng Yêu thích",
                                    fontSize = 14.sp,
                                    color = BodySlate,
                                )
                            }
                        }
                    }

                    // 10. Error / Success Feedback
                    if (uiState.errorMessage != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF450A0A).copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, Color(0xFFF87171).copy(alpha = 0.55f)),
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
                                        tint = Color(0xFFFCA5A5),
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = uiState.errorMessage,
                                        color = Color(0xFFFEE2E2),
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
                                color = EmeraldBadgeBg,
                                border = BorderStroke(1.dp, EmeraldText.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = uiState.successMessage,
                                    modifier = Modifier.padding(14.dp),
                                    color = EmeraldText,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

                    // 11. Live Transfer Summary Card
                    val previewAmount = uiState.parsedAmount
                    if (previewAmount != null && previewAmount > 0 && uiState.toAccountNumber.isNotBlank()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = SoftNebulaCardBgActive,
                                border = BorderStroke(1.dp, ChampagneRose.copy(alpha = 0.35f)),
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
                                            color = MutedSilver,
                                        )
                                        Text(
                                            text = "Phí: 0 ₫",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldText,
                                        )
                                    }
                                    HorizontalDivider(color = ChampagneRose.copy(alpha = 0.16f))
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
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = if (uiState.isInterbankMode) {
                                                    "${uiState.selectedBank?.shortName ?: "Napas 24/7"} • ${uiState.toAccountNumber}"
                                                } else {
                                                    "YourBank • ${uiState.toAccountNumber}"
                                                },
                                                fontSize = 12.sp,
                                                color = MutedSilver,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFeatureSettings = "tnum",
                                                ),
                                            )
                                        }
                                        Text(
                                            text = CurrencyFormatter.formatVnd(previewAmount),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = ChampagneRoseLight,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFeatureSettings = "tnum",
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 12. Confirm Gradient CTA + FIDO2 Security Note
                    item {
                        Spacer(Modifier.height(4.dp))
                        val enabled = uiState.canSubmit && uiState.accounts.isNotEmpty()
                        Button(
                            onClick = onSubmit,
                            enabled = enabled,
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
                                        brush = if (enabled) {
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
                                            tint = Color.White.copy(alpha = if (enabled) 1f else 0.55f),
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = "Xác nhận chuyển khoản",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = Color.White.copy(alpha = if (enabled) 1f else 0.55f),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = MutedSilver,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "Giao dịch được bảo mật bởi chính sách FIDO2 256-bit & Smart OTP / Face Verification.",
                                fontSize = 12.sp,
                                color = MutedSilver,
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.showOtpDialog || uiState.showFaceDialog) {
        com.mebanking.app.ui.common.TransactionAuthSheet(
            transactionTitle = if (uiState.isInterbankMode) {
                "Chuyển tiền Napas 24/7"
            } else {
                "Chuyển tiền nội bộ YourBank"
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
    isInterbankMode: Boolean,
    onBack: () -> Unit,
) {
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
            color = SoftNebulaControlBg,
            border = BorderStroke(1.dp, HairlineBorder),
            modifier = Modifier.size(38.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Column {
            Text(
                text = "Chuyển tiền YourBank",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White,
            )
            Text(
                text = if (isInterbankMode) {
                    "Chuyển liên ngân hàng Napas 24/7"
                } else {
                    "Chuyển khoản nội bộ tức thời"
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = ChampagneRose,
            )
        }
    }
}

@Composable
private fun TransferChannelSegmentedControl(
    isInterbankMode: Boolean,
    onSelectInternal: () -> Unit,
    onSelectInterbank: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SoftNebulaCardBg,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            // Tab 1: Nội bộ MEbanking
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .then(
                        if (!isInterbankMode) {
                            Modifier.background(ChampagneMetalGradient)
                        } else {
                            Modifier
                        },
                    )
                    .clickable(onClick = onSelectInternal)
                    .padding(vertical = 11.dp, horizontal = 8.dp),
            ) {
                Text(
                    text = "Nội bộ YourBank",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (!isInterbankMode) Color.White else MutedSilver,
                    textAlign = TextAlign.Center,
                )
            }

            // Tab 2: Napas 24/7
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .then(
                        if (isInterbankMode) {
                            Modifier.background(ChampagneMetalGradient)
                        } else {
                            Modifier
                        },
                    )
                    .clickable(onClick = onSelectInterbank)
                    .padding(vertical = 11.dp, horizontal = 8.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = if (isInterbankMode) Color.White else MutedSilver,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Napas 24/7",
                        fontWeight = if (isInterbankMode) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = if (isInterbankMode) Color.White else MutedSilver,
                    )
                }
            }
        }
    }
}

@Composable
private fun softNebulaTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    disabledTextColor = BodySlate.copy(alpha = 0.65f),
    focusedBorderColor = Color.Transparent,
    unfocusedBorderColor = Color.Transparent,
    disabledBorderColor = Color.Transparent,
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    disabledContainerColor = Color.Transparent,
    cursorColor = ChampagneRoseLight,
)

@Composable
private fun SourceAccountRow(
    account: Account,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val isPositive = account.balance > 0L
    val accountIcon = when (account.accountType) {
        AccountType.CHECKING -> ThinWalletIcon
        AccountType.SAVING -> MEBankingIcons.Savings
        AccountType.MORTGAGE -> MEBankingIcons.Home
    }
    val iconTint = when {
        selected -> IceMist
        isPositive -> PlatinumIce
        else -> MutedSilver
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) SoftNebulaCardBgActive else SoftNebulaCardBg,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            brush = if (selected) HairlineBorderSelected else HairlineBorder,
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
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SoftNebulaInnerBg,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selected) StellarCyan.copy(alpha = 0.55f) else SapphireGlow.copy(alpha = 0.22f),
                ),
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = accountIcon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = account.accountType.label(),
                    fontSize = 15.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = Color.White,
                )
                Text(
                    text = account.accountNumber,
                    fontSize = 12.sp,
                    color = MutedSilver,
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Khả dụng",
                    fontSize = 10.sp,
                    color = MutedSilver,
                )
                Spacer(Modifier.height(4.dp))
                val pillBg = when {
                    selected && isPositive -> Color(0xFF0284C7).copy(alpha = 0.22f)
                    isPositive -> SoftNebulaControlBg
                    else -> SoftNebulaControlBg.copy(alpha = 0.68f)
                }
                val pillBorder = when {
                    selected && isPositive -> BorderStroke(1.dp, ChampagneRose.copy(alpha = 0.50f))
                    isPositive -> BorderStroke(0.8.dp, Color(0xFF60A5FA).copy(alpha = 0.22f))
                    else -> BorderStroke(0.8.dp, Color.White.copy(alpha = 0.06f))
                }
                val pillFg = when {
                    selected && isPositive -> Color(0xFFE0F2FE)
                    isPositive -> BodySlate
                    else -> MutedSilver
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = pillBg,
                    border = pillBorder,
                ) {
                    Text(
                        text = CurrencyFormatter.formatVnd(account.balance),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = pillFg,
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Đã chọn",
                    tint = ChampagneRose,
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
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) SoftNebulaCardBgActive else SoftNebulaCardBg,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = SapphireGlow.copy(alpha = if (isSelected) 0.90f else 0.24f),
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
                            color = Color.White,
                        )
                        Text(
                            text = "${b.bankName} • ${b.accountNumber.takeLast(4)}",
                            fontSize = 11.sp,
                            color = MutedSilver,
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
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = if (selected) ChampagneRose.copy(alpha = 0.15f) else SoftNebulaCardBg
    val borderColor = if (selected) ChampagneRose else ChampagneRose.copy(alpha = 0.22f)
    val textColor = if (selected) ChampagneRoseLight else BodySlate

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
