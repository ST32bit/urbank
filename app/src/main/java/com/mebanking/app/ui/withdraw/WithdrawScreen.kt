package com.mebanking.app.ui.withdraw

import android.widget.Toast
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalAtm
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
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
import com.mebanking.app.ui.theme.ChampagneMetallicEnd
import com.mebanking.app.ui.theme.ChampagneMetallicStart
import com.mebanking.app.ui.theme.ChampagneRose
import com.mebanking.app.ui.theme.CosmicActionGradient
import com.mebanking.app.ui.theme.CosmicBorderSubtle
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicCardSurface
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicCrimsonAlert
import com.mebanking.app.ui.theme.CosmicEmeraldBg
import com.mebanking.app.ui.theme.CosmicEmeraldText
import com.mebanking.app.ui.theme.CosmicNavBarSurface
import com.mebanking.app.ui.theme.CosmicNebulaBackground
import com.mebanking.app.ui.theme.CosmicPrimaryButton
import com.mebanking.app.ui.theme.CosmicTopBar
import com.mebanking.app.ui.theme.IceMist
import com.mebanking.app.ui.theme.PlatinumIce
import com.mebanking.app.ui.theme.StellarCyan
import com.mebanking.app.ui.theme.TextOnChampagne
import com.mebanking.app.ui.theme.TextPrimaryDark
import com.mebanking.app.ui.theme.TextSecondaryDark
import com.mebanking.app.ui.theme.cosmicOutlinedTextFieldColors
import com.mebanking.app.ui.theme.rememberIsDarkTheme

// Light & Modern Royal Blue Design System (#1E3A8A)
private val RoyalBlue = Color(0xFF1E3A8A)
private val IceBlueTint = Color(0xFFEFF6FF)
private val EmeraldSoftBg = Color(0xFFE6F7F0)
private val EmeraldText = Color(0xFF059669)
private val SlateInk = Color(0xFF0F172A)
private val SlateMuted = Color(0xFF64748B)
private val SlateBorder = Color(0xFFE2E8F0)

@Composable
fun WithdrawScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialAccountId: Long? = null,
    onGoHome: () -> Unit = {},
    viewModel: WithdrawViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(initialAccountId, uiState.accounts) {
        val accountId = initialAccountId ?: return@LaunchedEffect
        if (uiState.accounts.any { it.id == accountId }) {
            viewModel.preselectAccount(accountId)
        }
    }

    WithdrawContent(
        uiState = uiState,
        onBack = onBack,
        onAccountSelected = viewModel::onAccountSelected,
        onAmountChanged = viewModel::onAmountChanged,
        onQuickAmountSelected = viewModel::onQuickAmountSelected,
        onNoteChanged = viewModel::onNoteChanged,
        onModeChanged = viewModel::setAtmMode,
        onGenerateAtmCode = viewModel::initiateAtmAutoWithdrawal,
        onCancelAtmCode = viewModel::cancelAtmCode,
        onGenerateCounterTicket = viewModel::generateCounterTicket,
        onCancelCounterTicket = viewModel::cancelCounterTicket,
        onSubmit = viewModel::requestAuthAndSubmit,
        onVerifyOtp = viewModel::onVerifyOtp,
        onVerifyFaceWithPin = viewModel::onVerifyFaceWithPin,
        onResendOtp = viewModel::onResendOtp,
        onDismissOtp = viewModel::dismissOtpDialog,
        onDismissFace = viewModel::dismissFaceDialog,
        onDismissReceipt = viewModel::dismissReceipt,
        onGoHome = onGoHome,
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
    onGenerateCounterTicket: () -> Unit = {},
    onCancelCounterTicket: () -> Unit = {},
    onVerifyOtp: (String) -> Unit = {},
    onVerifyFaceWithPin: (String) -> Unit = {},
    onResendOtp: () -> Unit = {},
    onDismissOtp: () -> Unit = {},
    onDismissFace: () -> Unit = {},
    onDismissReceipt: () -> Unit = {},
    onGoHome: () -> Unit = {},
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var showConfirmDialog by remember { mutableStateOf(false) }

    val isDark = rememberIsDarkTheme()
    val primaryBrand = if (isDark) ChampagneRose else RoyalBlue
    val lightPageBackground = Brush.verticalGradient(
        listOf(Color(0xFFFFFFFF), Color(0xFFF3F7FD), Color(0xFFF1F5F9)),
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(if (isDark) Modifier else Modifier.background(lightPageBackground)),
    ) {
        if (isDark) {
            CosmicNebulaBackground()
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                if (isDark) {
                    CosmicTopBar(
                        title = "Rút tiền không cần thẻ",
                        subtitle = "ATM QR & Mã số YourBank",
                        onBack = onBack,
                    )
                } else {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = "Rút tiền không cần thẻ",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateInk,
                                )
                                Text(
                                    text = "ATM QR & Mã số YourBank",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateMuted,
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Quay lại",
                                    tint = SlateInk,
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                        ),
                    )
                }
            },
            bottomBar = {
                if (!uiState.isLoading && !uiState.hasActiveVoucher) {
                    Surface(
                        color = if (isDark) CosmicNavBarSurface else Color.White.copy(alpha = 0.96f),
                        shadowElevation = if (isDark) 0.dp else 6.dp,
                        border = BorderStroke(0.6.dp, if (isDark) CosmicBorderSubtle else SlateBorder),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                            if (uiState.isAtmMode) {
                                if (isDark) {
                                    CosmicPrimaryButton(
                                        text = "Tạo mã rút tiền ATM không cần thẻ",
                                        onClick = onGenerateAtmCode,
                                        enabled = uiState.canSubmit,
                                        icon = Icons.Rounded.QrCode2,
                                    )
                                } else {
                                    Button(
                                        onClick = onGenerateAtmCode,
                                        enabled = uiState.canSubmit,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = RoyalBlue,
                                            contentColor = Color.White,
                                            disabledContainerColor = RoyalBlue.copy(alpha = 0.32f),
                                            disabledContentColor = Color.White.copy(alpha = 0.78f),
                                        ),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.QrCode2,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = "Tạo mã rút tiền ATM không cần thẻ",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            } else {
                                if (isDark) {
                                    CosmicPrimaryButton(
                                        text = "Tạo phiếu rút tiền tại quầy",
                                        onClick = { showConfirmDialog = true },
                                        enabled = uiState.canSubmit,
                                        isLoading = uiState.isSubmitting,
                                        icon = Icons.Rounded.AccountBalance,
                                    )
                                } else {
                                    Button(
                                        onClick = { showConfirmDialog = true },
                                        enabled = uiState.canSubmit,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = RoyalBlue,
                                            contentColor = Color.White,
                                            disabledContainerColor = RoyalBlue.copy(alpha = 0.32f),
                                            disabledContentColor = Color.White.copy(alpha = 0.78f),
                                        ),
                                    ) {
                                        if (uiState.isSubmitting) {
                                            CircularProgressIndicator(
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(20.dp),
                                                color = Color.White,
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.AccountBalance,
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp),
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Text(
                                                text = "Tạo phiếu rút tiền tại quầy",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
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
                    CircularProgressIndicator(color = primaryBrand)
                }

                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Sliding Segmented Tab: ATM vs Quầy (supports tap + horizontal swipe)
                    item {
                        WithdrawModeSlider(
                            isAtmMode = uiState.isAtmMode,
                            isDark = isDark,
                            onModeChanged = onModeChanged,
                        )
                    }

                    // Error Message
                    if (uiState.errorMessage != null) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDark) CosmicCrimsonAlert.copy(alpha = 0.16f) else MaterialTheme.colorScheme.errorContainer,
                                    contentColor = if (isDark) CosmicCrimsonAlert else MaterialTheme.colorScheme.onErrorContainer,
                                ),
                                border = if (isDark) BorderStroke(1.dp, CosmicCrimsonAlert.copy(alpha = 0.4f)) else null,
                                shape = RoundedCornerShape(14.dp),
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
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = uiState.errorMessage,
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                            }
                        }
                    }

                    // Success Message
                    if (uiState.successMessage != null && !uiState.hasActiveVoucher) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDark) CosmicEmeraldBg else EmeraldSoftBg,
                                    contentColor = if (isDark) CosmicEmeraldText else EmeraldText,
                                ),
                                border = BorderStroke(1.dp, (if (isDark) CosmicEmeraldText else EmeraldText).copy(alpha = 0.35f)),
                                shape = RoundedCornerShape(14.dp),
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
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = uiState.successMessage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }

                    // Active ATM Withdrawal Code Card
                    if (uiState.isAtmMode && uiState.isAtmCodeActive && uiState.atmCode != null) {
                        item {
                            ActiveAtmCodeCard(
                                atmCode = uiState.atmCode,
                                amount = uiState.parsedAmount ?: 0L,
                                isDark = isDark,
                                onCopyCode = {
                                    clipboardManager.setText(AnnotatedString(uiState.atmCode.replace(" ", "")))
                                    Toast.makeText(context, "Đã sao chép mã rút tiền ATM", Toast.LENGTH_SHORT).show()
                                },
                                onCancel = onCancelAtmCode,
                            )
                        }
                    }

                    // Active Counter Withdrawal Reservation Ticket Card (does NOT debit until teller dispenses cash)
                    if (!uiState.isAtmMode && uiState.isCounterTicketActive && uiState.counterCode != null) {
                        item {
                            ActiveCounterTicketCard(
                                ticketCode = uiState.counterCode,
                                amount = uiState.parsedAmount ?: 0L,
                                accountNumber = uiState.selectedAccount?.accountNumber.orEmpty(),
                                isDark = isDark,
                                onCopyCode = {
                                    clipboardManager.setText(AnnotatedString(uiState.counterCode))
                                    Toast.makeText(context, "Đã sao chép mã phiếu rút tại quầy", Toast.LENGTH_SHORT).show()
                                },
                                onCancel = onCancelCounterTicket,
                            )
                        }
                    }

                    // Account selection and amount input
                    if (!uiState.hasActiveVoucher) {
                        item {
                            Text(
                                text = "Tài khoản nguồn",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) TextPrimaryDark else SlateInk,
                            )
                        }

                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                uiState.accounts.forEach { account ->
                                    val isSelected = account.id == uiState.selectedAccountId
                                    val hasBalance = account.balance > 0L

                                    Surface(
                                        onClick = { onAccountSelected(account.id) },
                                        shape = RoundedCornerShape(18.dp),
                                        color = if (isDark) CosmicCardSurface else Color.White,
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = when {
                                                isSelected -> primaryBrand
                                                isDark -> CosmicBorderSubtle
                                                else -> SlateBorder
                                            },
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .then(
                                                if (!isDark && isSelected) {
                                                    Modifier.shadow(
                                                        elevation = 6.dp,
                                                        shape = RoundedCornerShape(16.dp),
                                                        ambientColor = RoyalBlue.copy(alpha = 0.08f),
                                                        spotColor = RoyalBlue.copy(alpha = 0.12f),
                                                    )
                                                } else if (!isDark) {
                                                    Modifier.shadow(
                                                        elevation = 2.dp,
                                                        shape = RoundedCornerShape(16.dp),
                                                        ambientColor = SlateInk.copy(alpha = 0.03f),
                                                        spotColor = SlateInk.copy(alpha = 0.04f),
                                                    )
                                                } else Modifier
                                            ),
                                    ) {
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            if (isSelected) {
                                                Canvas(modifier = Modifier.matchParentSize()) {
                                                    val waveColor = primaryBrand.copy(alpha = 0.08f)
                                                    for (i in 0..3) {
                                                        val offset = i * 9.dp.toPx()
                                                        val path = Path().apply {
                                                            moveTo(size.width * 0.42f, size.height)
                                                            cubicTo(
                                                                size.width * 0.56f, size.height * 0.35f + offset,
                                                                size.width * 0.78f, size.height * 0.72f + offset,
                                                                size.width, size.height * 0.20f + offset,
                                                            )
                                                        }
                                                        drawPath(path, waveColor, style = Stroke(width = 1.dp.toPx()))
                                                    }
                                                }
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                                    ) {
                                                        if (isSelected) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.CheckCircle,
                                                                contentDescription = "Đang chọn",
                                                                tint = primaryBrand,
                                                                modifier = Modifier.size(18.dp),
                                                            )
                                                        }
                                                        Text(
                                                            text = account.accountType.label(),
                                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                            fontSize = 15.sp,
                                                            color = if (isDark) {
                                                                if (isSelected) TextPrimaryDark else Color(0xFFCBD5E1)
                                                            } else {
                                                                if (isSelected) SlateInk else Color(0xFF334155)
                                                            },
                                                        )
                                                    }
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(
                                                        text = account.accountNumber,
                                                        style = TextStyle(
                                                            fontFamily = FontFamily.Monospace,
                                                            fontSize = 12.5.sp,
                                                            color = if (isDark) TextSecondaryDark else SlateMuted,
                                                            fontFeatureSettings = "tnum",
                                                        ),
                                                    )
                                                }

                                                Column(horizontalAlignment = Alignment.End) {
                                                    Text(
                                                        text = "Khả dụng",
                                                        fontSize = 10.5.sp,
                                                        color = if (isDark) TextSecondaryDark else SlateMuted,
                                                    )
                                                    Spacer(Modifier.height(4.dp))
                                                    val pillBg = when {
                                                        isSelected && hasBalance && !isDark -> IceBlueTint
                                                        isSelected && hasBalance && isDark -> Color(0xFF0284C7).copy(alpha = 0.22f)
                                                        hasBalance && isDark -> CosmicControlBg
                                                        isDark -> CosmicControlBg.copy(alpha = 0.68f)
                                                        hasBalance -> Color(0xFFF1F5F9)
                                                        else -> Color(0xFFF8FAFC)
                                                    }
                                                    val pillBorder = when {
                                                        isSelected && hasBalance && !isDark -> BorderStroke(0.9.dp, RoyalBlue.copy(alpha = 0.30f))
                                                        isSelected && hasBalance && isDark -> BorderStroke(1.dp, StellarCyan.copy(alpha = 0.50f))
                                                        hasBalance && isDark -> BorderStroke(0.8.dp, CosmicBorderSubtle)
                                                        isDark -> BorderStroke(0.8.dp, Color.White.copy(alpha = 0.06f))
                                                        else -> BorderStroke(0.8.dp, SlateBorder)
                                                    }
                                                    val pillText = when {
                                                        isSelected && hasBalance && !isDark -> RoyalBlue
                                                        isSelected && hasBalance && isDark -> Color(0xFFE0F2FE)
                                                        hasBalance && isDark -> PlatinumIce
                                                        isDark -> TextSecondaryDark
                                                        hasBalance -> SlateInk
                                                        else -> SlateMuted
                                                    }
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = pillBg,
                                                        border = pillBorder,
                                                    ) {
                                                        Text(
                                                            text = CurrencyFormatter.formatVnd(account.balance),
                                                            fontSize = 14.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = pillText,
                                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                                fontFeatureSettings = "tnum",
                                                            ),
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "Số tiền rút (VND)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) TextPrimaryDark else SlateInk,
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = uiState.amountInput,
                                onValueChange = onAmountChanged,
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text(
                                        text = "0",
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8),
                                    )
                                },
                                textStyle = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                    color = if (isDark) TextPrimaryDark else SlateInk,
                                ),
                                suffix = {
                                    Text(
                                        text = "VND",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = primaryBrand,
                                    )
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = if (isDark) {
                                    cosmicOutlinedTextFieldColors()
                                } else {
                                    OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedBorderColor = primaryBrand,
                                        unfocusedBorderColor = SlateBorder,
                                    )
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Next,
                                ),
                                singleLine = true,
                                isError = uiState.exceedsBalance,
                                supportingText = {
                                    when {
                                        uiState.exceedsBalance -> Text(
                                            text = "Số tiền rút vượt quá số dư khả dụng",
                                            color = if (isDark) CosmicCrimsonAlert else MaterialTheme.colorScheme.error,
                                        )
                                        (uiState.parsedAmount ?: 0L) > 0L -> Text(
                                            text = CurrencyFormatter.formatVnd(uiState.parsedAmount ?: 0L),
                                            style = TextStyle(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isDark) IceMist else RoyalBlue,
                                                fontFeatureSettings = "tnum",
                                            ),
                                        )
                                    }
                                },
                            )
                        }

                        item {
                            Text(
                                text = "Gợi ý số tiền nhanh",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = if (isDark) TextSecondaryDark else SlateMuted,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                val quickAmounts = listOf(100_000L, 200_000L, 500_000L, 1_000_000L, 2_000_000L, 5_000_000L)
                                items(quickAmounts) { amount ->
                                    val isChosen = uiState.parsedAmount == amount
                                    Surface(
                                        onClick = { onQuickAmountSelected(amount) },
                                        shape = RoundedCornerShape(50),
                                        color = when {
                                            isChosen && !isDark -> IceBlueTint
                                            isChosen && isDark -> ChampagneRose.copy(alpha = 0.18f)
                                            isDark -> CosmicCardSurface
                                            else -> Color.White
                                        },
                                        border = BorderStroke(
                                            width = if (isChosen) 1.2.dp else 0.9.dp,
                                            color = when {
                                                isChosen -> primaryBrand
                                                isDark -> CosmicBorderSubtle
                                                else -> Color(0xFFCBD5E1)
                                            },
                                        ),
                                    ) {
                                        Text(
                                            text = CurrencyFormatter.formatVnd(amount),
                                            style = TextStyle(
                                                fontSize = 12.5.sp,
                                                fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium,
                                                color = when {
                                                    isChosen -> primaryBrand
                                                    isDark -> TextSecondaryDark
                                                    else -> SlateInk
                                                },
                                                fontFeatureSettings = "tnum",
                                            ),
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            OutlinedTextField(
                                value = uiState.note,
                                onValueChange = onNoteChanged,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = if (isDark) {
                                    cosmicOutlinedTextFieldColors()
                                } else {
                                    OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedBorderColor = primaryBrand,
                                        unfocusedBorderColor = SlateBorder,
                                    )
                                },
                                label = { Text("Ghi chú (tùy chọn)") },
                                placeholder = {
                                    Text(
                                        text = if (uiState.isAtmMode) "Rút tiền tại cây ATM YourBank" else "Rút tiền mặt tại quầy giao dịch",
                                    )
                                },
                                singleLine = true,
                            )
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
            containerColor = if (isDark) CosmicCardSolid else Color.White,
            shape = RoundedCornerShape(24.dp),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (isDark) CosmicControlBg else IceBlueTint),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalance,
                            contentDescription = null,
                            tint = primaryBrand,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = "Tạo phiếu hẹn rút tiền tại quầy",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) TextPrimaryDark else SlateInk,
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isDark) CosmicControlBg else Color(0xFFF8FAFC),
                        border = BorderStroke(0.8.dp, if (isDark) CosmicBorderSubtle else SlateBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Số tiền dự kiến rút tại quầy",
                                fontSize = 11.sp,
                                color = if (isDark) TextSecondaryDark else SlateMuted,
                            )
                            Text(
                                text = CurrencyFormatter.formatVnd(amount),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) ChampagneMetallicStart else RoyalBlue,
                                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                            )
                            Text(
                                text = "Từ tài khoản ${account?.accountNumber ?: ""}",
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (isDark) TextSecondaryDark else SlateMuted,
                                    fontFeatureSettings = "tnum",
                                ),
                            )
                        }
                    }
                    Text(
                        text = "Số dư tài khoản CHƯA bị trừ ngay. Bạn cần mang CCCD & mã phiếu đến quầy giao dịch YourBank để nhận tiền, Giao dịch viên sẽ xác nhận chi tiền và trừ số dư cho bạn.",
                        fontSize = 13.sp,
                        color = if (isDark) TextSecondaryDark else SlateMuted,
                    )
                }
            },
            confirmButton = {
                if (isDark) {
                    Surface(
                        onClick = {
                            showConfirmDialog = false
                            onGenerateCounterTicket()
                        },
                        shape = RoundedCornerShape(50),
                        color = Color.Transparent,
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Brush.horizontalGradient(listOf(ChampagneMetallicStart, ChampagneMetallicEnd)))
                                .padding(horizontal = 18.dp, vertical = 9.dp),
                        ) {
                            Text("Tạo phiếu hẹn", fontWeight = FontWeight.Bold, color = TextOnChampagne)
                        }
                    }
                } else {
                    Button(
                        onClick = {
                            showConfirmDialog = false
                            onGenerateCounterTicket()
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalBlue,
                            contentColor = Color.White,
                        ),
                    ) {
                        Text("Tạo phiếu hẹn", fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Hủy", color = if (isDark) TextSecondaryDark else RoyalBlue)
                }
            },
        )
    }

    if (uiState.showOtpDialog || uiState.showFaceDialog) {
        com.mebanking.app.ui.common.TransactionAuthSheet(
            transactionTitle = if (uiState.isAtmMode) "Rút tiền ATM không thẻ" else "Rút tiền tại quầy",
            amount = uiState.pendingAmount,
            requiresBiometricFirst = uiState.showFaceDialog,
            simulatedOtpCode = uiState.simulatedOtpCode,
            isVerifying = uiState.isVerifyingOtp || uiState.isVerifyingFace || uiState.isSubmitting,
            errorMessage = uiState.otpErrorMessage ?: uiState.faceErrorMessage,
            reasonText = uiState.faceReasonMessage,
            onResendOtp = onResendOtp,
            onVerifyPinOrOtp = onVerifyOtp,
            onVerifyBiometricAndPin = onVerifyFaceWithPin,
            onDismiss = {
                onDismissOtp()
                onDismissFace()
            },
        )
    }

    uiState.completedReceipt?.let { receipt ->
        com.mebanking.app.ui.common.ReceiptDialog(
            receipt = receipt,
            onDismiss = onDismissReceipt,
            onSaveTemplate = onDismissReceipt,
            onNewTransaction = onDismissReceipt,
            onGoHome = {
                onDismissReceipt()
                onGoHome()
            },
            saveTemplateLabel = "Lưu giao dịch",
        )
    }
}

@Composable
private fun WithdrawModeSlider(
    isAtmMode: Boolean,
    isDark: Boolean,
    onModeChanged: (Boolean) -> Unit,
) {
    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isDark) CosmicCardSurface else Color(0xFFEFF3F8))
            .border(1.dp, if (isDark) CosmicBorderSubtle else SlateBorder, RoundedCornerShape(16.dp))
            .pointerInput(isAtmMode) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccumulator = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        dragAccumulator += dragAmount
                        if (dragAccumulator > 36f && !isAtmMode) {
                            onModeChanged(true)
                            dragAccumulator = 0f
                        } else if (dragAccumulator < -36f && isAtmMode) {
                            onModeChanged(false)
                            dragAccumulator = 0f
                        }
                    },
                )
            }
            .padding(4.dp),
    ) {
        val segmentWidth = maxWidth / 2
        val indicatorOffset by animateDpAsState(
            targetValue = if (isAtmMode) 0.dp else segmentWidth,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
            label = "withdrawSlider",
        )

        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .then(
                    if (isDark) {
                        Modifier
                    } else {
                        Modifier.shadow(
                            elevation = 3.dp,
                            shape = RoundedCornerShape(11.dp),
                            ambientColor = RoyalBlue.copy(alpha = 0.25f),
                            spotColor = RoyalBlue.copy(alpha = 0.25f),
                        )
                    }
                )
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (isDark) {
                        Brush.horizontalGradient(listOf(ChampagneMetallicStart, ChampagneMetallicEnd))
                    } else {
                        Brush.horizontalGradient(listOf(RoyalBlue, RoyalBlue))
                    },
                ),
        )

        Row(modifier = Modifier.fillMaxSize()) {
            val activeText = if (isDark) TextOnChampagne else Color.White
            val inactiveText = if (isDark) TextSecondaryDark else Color(0xFF475569)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onModeChanged(true) },
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalAtm,
                        contentDescription = null,
                        tint = if (isAtmMode) activeText else inactiveText,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Rút tại ATM",
                        color = if (isAtmMode) activeText else inactiveText,
                        fontWeight = if (isAtmMode) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.5.sp,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onModeChanged(false) },
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalance,
                        contentDescription = null,
                        tint = if (!isAtmMode) activeText else inactiveText,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Rút tại Quầy",
                        color = if (!isAtmMode) activeText else inactiveText,
                        fontWeight = if (!isAtmMode) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.5.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveAtmCodeCard(
    atmCode: String,
    amount: Long,
    isDark: Boolean,
    onCopyCode: () -> Unit,
    onCancel: () -> Unit,
) {
    val primaryBrand = if (isDark) ChampagneRose else RoyalBlue
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (!isDark) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = SlateInk.copy(alpha = 0.05f),
                        spotColor = SlateInk.copy(alpha = 0.07f),
                    )
                } else Modifier
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) CosmicCardSurface else Color.White),
        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else SlateBorder),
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
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isDark) StellarCyan else RoyalBlue),
                )
                Text(
                    text = "MÃ RÚT TIỀN ATM ĐANG HIỆU LỰC",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = primaryBrand,
                    letterSpacing = 0.8.sp,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isDark) CosmicControlBg else IceBlueTint)
                    .border(1.dp, primaryBrand.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    .clickable(onClick = onCopyCode)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = atmCode,
                    style = TextStyle(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = primaryBrand,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 4.sp,
                        fontFeatureSettings = "tnum",
                    ),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Chạm để sao chép mã số",
                style = MaterialTheme.typography.bodySmall,
                color = if (isDark) TextSecondaryDark else SlateMuted,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Keep optical ATM QR scan tile crisp white
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = "ME-ATM QR",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalBlue,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = "ME-ATM QR",
                        tint = SlateInk,
                        modifier = Modifier.size(84.dp),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "NAPAS 247",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SlateMuted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Số tiền rút: ${CurrencyFormatter.formatVnd(amount)}",
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = if (isDark) TextPrimaryDark else SlateInk,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = if (isDark) IceMist else RoyalBlue,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = "Thời hạn mã: 15 phút từ lúc tạo",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDark) IceMist else RoyalBlue,
                    fontWeight = FontWeight.Medium,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) CosmicControlBg else Color(0xFFF8FAFC))
                    .border(0.8.dp, if (isDark) CosmicBorderSubtle else SlateBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = primaryBrand,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "Các bước rút tiền tại cây ATM YourBank:",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = primaryBrand,
                        )
                    }
                    Text(
                        text = "1. Nhấn phím 'Rút tiền bằng mã QR / Mã số' trên ATM",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) TextPrimaryDark else Color(0xFF334155),
                    )
                    Text(
                        text = "2. Quét mã QR trên hoặc nhập 6 số trên bàn phím ATM",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) TextPrimaryDark else Color(0xFF334155),
                    )
                    Text(
                        text = "3. Nhập mã PIN cá nhân và nhận tiền mặt ngay lập tức",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) TextPrimaryDark else Color(0xFF334155),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val errCol = if (isDark) CosmicCrimsonAlert else MaterialTheme.colorScheme.error
                OutlinedButton(
                    onClick = onCancel,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, errCol.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = errCol),
                ) {
                    Text("Hủy mã rút", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun ActiveCounterTicketCard(
    ticketCode: String,
    amount: Long,
    accountNumber: String,
    isDark: Boolean,
    onCopyCode: () -> Unit,
    onCancel: () -> Unit,
) {
    val primaryBrand = if (isDark) ChampagneRose else RoyalBlue
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (!isDark) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = SlateInk.copy(alpha = 0.05f),
                        spotColor = SlateInk.copy(alpha = 0.07f),
                    )
                } else Modifier
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) CosmicCardSurface else Color.White),
        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else SlateBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (isDark) Color(0xFF78350F).copy(alpha = 0.35f) else Color(0xFFFFFBEB),
                border = BorderStroke(0.8.dp, Color(0xFFF59E0B).copy(alpha = 0.45f)),
            ) {
                Text(
                    text = "CHƯA TRỪ TIỀN • CHỜ CHI TIỀN TẠI QUẦY",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD97706),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isDark) CosmicControlBg else IceBlueTint)
                    .border(1.dp, primaryBrand.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    .clickable(onClick = onCopyCode)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = ticketCode,
                    style = TextStyle(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = primaryBrand,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 2.sp,
                        fontFeatureSettings = "tnum",
                    ),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Chạm để sao chép mã phiếu giao dịch viên",
                style = MaterialTheme.typography.bodySmall,
                color = if (isDark) TextSecondaryDark else SlateMuted,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .size(148.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = "YB-QUẦY QR",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalBlue,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = "YB-QUẦY QR",
                        tint = SlateInk,
                        modifier = Modifier.size(78.dp),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = accountNumber,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SlateMuted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Số tiền đăng ký rút: ${CurrencyFormatter.formatVnd(amount)}",
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = if (isDark) TextPrimaryDark else SlateInk,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Hiệu lực phiếu: 60 phút · Chưa phát sinh trừ số dư",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFD97706),
                fontWeight = FontWeight.SemiBold,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) CosmicControlBg else Color(0xFFF8FAFC))
                    .border(0.8.dp, if (isDark) CosmicBorderSubtle else SlateBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = "Quy trình rút tiền mặt tại Quầy YourBank:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = primaryBrand,
                    )
                    Text(
                        text = "1. Xuất trình CCCD & Mã phiếu $ticketCode cho Giao dịch viên.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) TextPrimaryDark else Color(0xFF334155),
                    )
                    Text(
                        text = "2. Nhận tiền mặt tại quầy sau khi Giao dịch viên đối chiếu hồ sơ.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) TextPrimaryDark else Color(0xFF334155),
                    )
                    Text(
                        text = "3. Giao dịch viên YourBank tại quầy sẽ xác nhận chi tiền trên hệ thống và tự động trừ số dư kèm thông báo biên lai.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) TextPrimaryDark else Color(0xFF334155),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val errCol = if (isDark) CosmicCrimsonAlert else MaterialTheme.colorScheme.error
                OutlinedButton(
                    onClick = onCancel,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, errCol.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = errCol),
                ) {
                    Text("Hủy phiếu", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
