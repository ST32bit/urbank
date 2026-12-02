package com.urbank.app.ui.cards

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.urbank.app.UrBankApplication
import com.urbank.app.domain.model.BankCard
import com.urbank.app.domain.model.CardSkin
import com.urbank.app.domain.util.CurrencyFormatter
import com.urbank.app.ui.auth.DeviceAuthenticationResult
import com.urbank.app.ui.auth.DeviceBiometricHelper
import com.urbank.app.ui.home.UrBankIcons
import com.urbank.app.ui.theme.CosmicActionBlue
import com.urbank.app.ui.theme.CosmicCardSolid
import com.urbank.app.ui.theme.CosmicCardSurface
import com.urbank.app.ui.theme.CosmicControlBg
import com.urbank.app.ui.theme.CosmicSwitchOnTrack
import com.urbank.app.ui.theme.CosmicViolet
import com.urbank.app.ui.theme.HairlineBorder
import com.urbank.app.ui.theme.HairlineBorderSelected
import com.urbank.app.ui.theme.PlatinumIce
import com.urbank.app.ui.theme.SpaceNavyTop
import com.urbank.app.ui.theme.StellarAmber
import com.urbank.app.ui.theme.TextSecondaryDark
import com.urbank.app.ui.theme.UniverseBackground
import com.urbank.app.ui.theme.rememberIsDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val CosmicBgTop = SpaceNavyTop
private val RoseBronze = StellarAmber
private val SoftGlassSurface = CosmicCardSurface
private val SoftGlassSolid = CosmicCardSolid
private val SquircleBg = CosmicControlBg
private val SwitchActiveTrack = CosmicSwitchOnTrack
private val DividerSoft = Color.White.copy(alpha = 0.08f)
private val MutedSlate = TextSecondaryDark
private val WarningAmber = Color(0xFFF59E0B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardManagementScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CardViewModel = run {
        val app = LocalContext.current.applicationContext as UrBankApplication
        viewModel(factory = app.container.viewModelFactory)
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val coroutineScope = rememberCoroutineScope()
    val isDark = rememberIsDarkTheme()
    val view = LocalView.current
    if (!view.isInEditMode) {
        DisposableEffect(isDark) {
            val window = (view.context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            controller?.isAppearanceLightStatusBars = !isDark
            onDispose {}
        }
    }

    var pendingPinPromptAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var pinPromptTitle by remember { mutableStateOf("Nhập mã PIN xác thực") }

    fun runProtectedCardAction(title: String, subtitle: String, action: () -> Unit) {
        val helper = activity?.let { DeviceBiometricHelper(it) }
        if (uiState.isBiometricsEnabled && helper?.canAuthenticate() == true) {
            coroutineScope.launch {
                when (helper.authenticate(title = title, subtitle = subtitle)) {
                    DeviceAuthenticationResult.Authenticated -> action()
                    is DeviceAuthenticationResult.Unavailable -> {
                        pinPromptTitle = title
                        pendingPinPromptAction = action
                    }
                    else -> snackbarHostState.showSnackbar("Xác thực sinh trắc học không thành công.")
                }
            }
        } else {
            pinPromptTitle = title
            pendingPinPromptAction = action
        }
    }

    val primaryInk = if (isDark) Color.White else Color(0xFF0F172A)
    val secondaryInk = if (isDark) MutedSlate else Color(0xFF64748B)
    val accentColor = if (isDark) RoseBronze else CosmicActionBlue
    val iconSurfaceTint = if (isDark) PlatinumIce else CosmicActionBlue
    val squircleSurface = if (isDark) SquircleBg else Color(0xFFF1F5F9)
    val dividerColor = if (isDark) DividerSoft else Color(0xFFE2E8F0)
    val sheetBg = if (isDark) SoftGlassSolid else Color.White
    val btnContentColor = if (isDark) CosmicBgTop else Color.White

    // Auto-hide full card number & CVV after 30 seconds
    LaunchedEffect(uiState.isCardNumberVisible, uiState.isCvvVisible) {
        if (uiState.isCardNumberVisible || uiState.isCvvVisible) {
            delay(30_000L)
            if (uiState.isCardNumberVisible) viewModel.toggleCardNumberVisibility()
            if (uiState.isCvvVisible) viewModel.toggleCvvVisibility()
        }
    }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (isDark) {
            SoftCosmicBackdrop(modifier = Modifier.fillMaxSize())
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
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                SoftNebulaTopBar(
                    isDark = isDark,
                    onBack = onBack,
                    onNewVirtualCard = { viewModel.showIssueDialog(true) },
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
                    CircularProgressIndicator(color = accentColor)
                }
            } else if (uiState.cards.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(squircleSurface)
                                .border(1.dp, accentColor.copy(alpha = 0.35f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = UrBankIcons.CreditCard,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Chưa có thẻ nào",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryInk,
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = { viewModel.showIssueDialog(true) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        ) {
                            Text(
                                text = "Phát hành thẻ ảo ngay",
                                color = btnContentColor,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            } else {
                val selectedCard = uiState.selectedCard ?: uiState.cards.first()
                val pagerState = rememberPagerState(
                    initialPage = uiState.selectedCardIndex.coerceIn(0, (uiState.cards.size - 1).coerceAtLeast(0)),
                    pageCount = { uiState.cards.size },
                )

                LaunchedEffect(pagerState.currentPage, uiState.cards.size) {
                    if (pagerState.currentPage in uiState.cards.indices && pagerState.currentPage != uiState.selectedCardIndex) {
                        viewModel.onSelectCard(pagerState.currentPage)
                    }
                }

                LaunchedEffect(uiState.selectedCardIndex, uiState.cards.size) {
                    if (uiState.selectedCardIndex in uiState.cards.indices && pagerState.currentPage != uiState.selectedCardIndex) {
                        pagerState.animateScrollToPage(uiState.selectedCardIndex)
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // 1. Hero Card Carousel + Pagination Dots
                    item {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            HorizontalPager(
                                state = pagerState,
                                contentPadding = PaddingValues(
                                    start = 20.dp,
                                    end = if (uiState.cards.size > 1) 36.dp else 20.dp,
                                ),
                                pageSpacing = 12.dp,
                                modifier = Modifier.fillMaxWidth(),
                            ) { page ->
                                val card = uiState.cards[page]
                                val isActivePage = page == uiState.selectedCardIndex
                                VisualBankCard(
                                    card = card,
                                    isCardNumberVisible = isActivePage && uiState.isCardNumberVisible,
                                    isCvvVisible = isActivePage && uiState.isCvvVisible,
                                    onToggleCardNumber = {
                                        if (uiState.isCardNumberVisible) {
                                            viewModel.toggleCardNumberVisibility()
                                        } else {
                                            runProtectedCardAction(
                                                title = "Xem đầy đủ số thẻ",
                                                subtitle = "Xác thực sinh trắc học để hiển thị 16 số thẻ trong 30 giây",
                                            ) {
                                                viewModel.toggleCardNumberVisibility()
                                            }
                                        }
                                    },
                                    onCopyCardNumber = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("card_number", card.cardNumber))
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Đã sao chép số thẻ ${card.maskedNumber}")
                                        }
                                    },
                                    onToggleCvv = {
                                        if (uiState.isCvvVisible) {
                                            viewModel.toggleCvvVisibility()
                                        } else {
                                            runProtectedCardAction(
                                                title = "Xem mã bảo mật CVV",
                                                subtitle = "Xác thực sinh trắc học để hiển thị mã CVV trong 30 giây",
                                            ) {
                                                viewModel.toggleCvvVisibility()
                                            }
                                        }
                                    },
                                )
                            }

                            if (uiState.cards.size > 1) {
                                Spacer(Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    uiState.cards.forEachIndexed { index, _ ->
                                        val isCurrent = index == pagerState.currentPage
                                        val dotWidth by animateDpAsState(
                                            targetValue = if (isCurrent) 20.dp else 6.dp,
                                            label = "cardDotWidth",
                                        )
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 3.dp)
                                                .height(6.dp)
                                                .width(dotWidth)
                                                .clip(CircleShape)
                                                .background(if (isCurrent) RoseBronze else Color(0xFF475569))
                                                .clickable {
                                                    coroutineScope.launch {
                                                        pagerState.animateScrollToPage(index)
                                                    }
                                                },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Tài khoản liên kết & loại thẻ (Nội địa vs Quốc tế Visa/Mastercard)
                    item {
                        val linkedAcc = uiState.accounts.firstOrNull { it.id == selectedCard.accountId }
                            ?: uiState.accounts.firstOrNull()
                        SoftNebulaCard(
                            isDark = isDark,
                            padding = 14.dp,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (selectedCard.cardType.supportsInternational) {
                                            "Tài khoản Thẻ Quốc tế (${selectedCard.cardType.badge})"
                                        } else {
                                            "Thẻ Nội địa (${selectedCard.cardType.badge})"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = primaryInk,
                                    )
                                    val accDesc = linkedAcc?.let {
                                        "Liên kết TK ${it.accountNumber} • Số dư ${CurrencyFormatter.formatVnd(it.balance)}"
                                    } ?: "Thanh toán trực tiếp từ tài khoản thanh toán"
                                    Text(
                                        text = accDesc,
                                        fontSize = 11.5.sp,
                                        color = secondaryInk,
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = accentColor.copy(alpha = 0.14f),
                                ) {
                                    Text(
                                        text = if (selectedCard.cardType.supportsInternational) "Visa / MC" else "Nội địa",
                                        color = accentColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                    }

                    // 3. Card "Diện mạo thẻ"
                    item {
                        SoftNebulaCard(
                            isDark = isDark,
                            onClick = { viewModel.showSkinPicker(true) },
                            padding = 14.dp,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Mini Card Thumbnail (44.dp x 28.dp, rounded 6.dp)
                                    Box(
                                        modifier = Modifier
                                            .size(width = 44.dp, height = 28.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(
                                                        Color(selectedCard.startGradientHex),
                                                        Color(selectedCard.endGradientHex),
                                                    ),
                                                ),
                                            )
                                            .border(0.8.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                                            .padding(4.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(width = 8.dp, height = 5.5.dp)
                                                .align(Alignment.CenterStart)
                                                .clip(RoundedCornerShape(1.5.dp))
                                                .background(Color(0xFFE5BA53)),
                                        )
                                    }

                                    Spacer(Modifier.width(12.dp))

                                    Column {
                                        Text(
                                            text = "Diện mạo thẻ",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = primaryInk,
                                        )
                                        Text(
                                            text = selectedCard.currentSkin.title,
                                            fontSize = 12.sp,
                                            color = secondaryInk,
                                        )
                                    }
                                }

                                SettingActionLink(label = "Thay đổi", color = accentColor)
                            }
                        }
                    }

                    // 3. Nhóm "Bảo mật & Cài đặt thẻ"
                    item {
                        Text(
                            text = "Bảo mật & Cài đặt thẻ",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryInk,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                        )
                    }

                    // Card 1: 3 công tắc gạt
                    item {
                        SoftNebulaCard(
                            isDark = isDark,
                            padding = 0.dp,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        ) {
                            CardSettingRow(
                                isDark = isDark,
                                icon = if (selectedCard.isLocked) UrBankIcons.Lock else UrBankIcons.LockOpen,
                                iconTint = if (selectedCard.isLocked) WarningAmber else iconSurfaceTint,
                                title = if (selectedCard.isLocked) "Thẻ đang tạm khóa" else "Khóa thẻ an toàn",
                                titleColor = if (selectedCard.isLocked) WarningAmber else primaryInk,
                                subtitle = if (selectedCard.isLocked) "Chạm để kích hoạt lại thẻ ngay" else "Tạm ngưng mọi giao dịch thanh toán",
                                subtitleColor = secondaryInk,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                trailing = {
                                    CosmicSwitch(
                                        isDark = isDark,
                                        checked = selectedCard.isLocked,
                                        onCheckedChange = {
                                            if (!selectedCard.isLocked) {
                                                viewModel.toggleCardLock(selectedCard.id)
                                            } else {
                                                runProtectedCardAction(
                                                    title = "Mở khóa thẻ an toàn",
                                                    subtitle = "Xác thực sinh trắc học trước khi kích hoạt lại thẻ",
                                                ) {
                                                    viewModel.toggleCardLock(selectedCard.id)
                                                }
                                            }
                                        },
                                        activeTrack = WarningAmber,
                                    )
                                },
                            )

                            HorizontalDivider(
                                thickness = 1.dp,
                                color = dividerColor,
                                modifier = Modifier.padding(horizontal = 14.dp),
                            )

                            CardSettingRow(
                                isDark = isDark,
                                icon = UrBankIcons.Globe,
                                iconTint = iconSurfaceTint,
                                title = "Thanh toán trực tuyến",
                                titleColor = primaryInk,
                                subtitle = if (selectedCard.cardType.supportsInternational) {
                                    "Chi tiêu trực tuyến trong nước & quốc tế"
                                } else {
                                    "Chi tiêu trực tuyến trong nước (VNPay / Hóa đơn)"
                                },
                                subtitleColor = secondaryInk,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                trailing = {
                                    CosmicSwitch(
                                        isDark = isDark,
                                        checked = selectedCard.isOnlinePaymentEnabled,
                                        onCheckedChange = { viewModel.toggleOnlinePayment(selectedCard.id) },
                                    )
                                },
                            )

                            if (selectedCard.cardType.supportsInternational) {
                                HorizontalDivider(
                                    thickness = 1.dp,
                                    color = dividerColor,
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                )

                                CardSettingRow(
                                    isDark = isDark,
                                    icon = UrBankIcons.Plane,
                                    iconTint = iconSurfaceTint,
                                    title = "Thanh toán quốc tế (${selectedCard.cardType.badge})",
                                    titleColor = primaryInk,
                                    subtitle = "Chi tiêu POS & online ngoại tệ toàn cầu",
                                    subtitleColor = secondaryInk,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    trailing = {
                                        CosmicSwitch(
                                            isDark = isDark,
                                            checked = selectedCard.isInternationalPaymentEnabled,
                                            onCheckedChange = { viewModel.toggleInternationalPayment(selectedCard.id) },
                                        )
                                    },
                                )
                            } else {
                                HorizontalDivider(
                                    thickness = 1.dp,
                                    color = dividerColor,
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                )
                                Text(
                                    text = "Thanh toán quốc tế chỉ áp dụng cho tài khoản thẻ Visa / Mastercard. Hãy vuốt sang thẻ Visa hoặc bấm \"+ Mở thẻ Q.Tế\".",
                                    fontSize = 11.5.sp,
                                    color = secondaryInk,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }

                    // Card 2: Hạn mức chi tiêu ngày & Đổi mã PIN thẻ ATM
                    item {
                        SoftNebulaCard(
                            isDark = isDark,
                            padding = 0.dp,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        ) {
                            CardSettingRow(
                                isDark = isDark,
                                icon = UrBankIcons.Sliders,
                                iconTint = iconSurfaceTint,
                                title = "Hạn mức chi tiêu ngày",
                                titleColor = primaryInk,
                                subtitle = CurrencyFormatter.formatVnd(selectedCard.dailyLimit),
                                subtitleColor = accentColor,
                                subtitleBold = true,
                                subtitleTabular = true,
                                modifier = Modifier
                                    .clickable { viewModel.showLimitDialog(true) }
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                trailing = {
                                    SettingActionLink(label = "Điều chỉnh", color = accentColor)
                                },
                            )

                            HorizontalDivider(
                                thickness = 1.dp,
                                color = dividerColor,
                                modifier = Modifier.padding(horizontal = 14.dp),
                            )

                            CardSettingRow(
                                isDark = isDark,
                                icon = UrBankIcons.KeyRound,
                                iconTint = iconSurfaceTint,
                                title = "Đổi mã PIN thẻ ATM",
                                titleColor = primaryInk,
                                subtitle = "Thiết lập lại PIN rút tiền tại cây ATM",
                                subtitleColor = secondaryInk,
                                modifier = Modifier
                                    .clickable { viewModel.showPinDialog(true) }
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                trailing = {
                                    SettingActionLink(label = "Đổi", color = accentColor)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog: App PIN fallback when Biometrics is OFF or unavailable on phone
    if (pendingPinPromptAction != null) {
        var enteredPin by remember { mutableStateOf("") }
        var pinError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { pendingPinPromptAction = null },
            containerColor = sheetBg,
            titleContentColor = primaryInk,
            textContentColor = secondaryInk,
            title = { Text(pinPromptTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Nhập mã PIN bảo mật 6 chữ số để xác thực thao tác trên thẻ.",
                        fontSize = 13.sp,
                        color = secondaryInk,
                    )
                    OutlinedTextField(
                        value = enteredPin,
                        onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) enteredPin = it },
                        label = { Text("Mã PIN 6 số") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    pinError?.let {
                        Text(text = it, color = Color(0xFFDC2626), fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (enteredPin.length != 6) {
                            pinError = "Mã PIN phải gồm đúng 6 chữ số"
                            return@Button
                        }
                        coroutineScope.launch {
                            if (viewModel.verifyAppPin(enteredPin)) {
                                val action = pendingPinPromptAction
                                pendingPinPromptAction = null
                                action?.invoke()
                            } else {
                                pinError = "Mã PIN không chính xác"
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Xác nhận", color = btnContentColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPinPromptAction = null }) {
                    Text("Hủy", color = secondaryInk)
                }
            },
        )
    }

    // Dialog: Change Daily Limit
    if (uiState.showLimitDialog && uiState.selectedCard != null) {
        val currentLimit = uiState.selectedCard!!.dailyLimit
        var selectedLimit by remember { mutableStateOf(currentLimit) }
        val limitOptions = listOf(10_000_000L, 20_000_000L, 50_000_000L, 100_000_000L, 200_000_000L)

        AlertDialog(
            onDismissRequest = { viewModel.showLimitDialog(false) },
            containerColor = SoftGlassSolid,
            titleContentColor = Color.White,
            textContentColor = MutedSlate,
            title = { Text("Chọn hạn mức chi tiêu ngày", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    limitOptions.forEach { limit ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedLimit = limit }
                                .padding(vertical = 4.dp),
                        ) {
                            RadioButton(
                                selected = selectedLimit == limit,
                                onClick = { selectedLimit = limit },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = RoseBronze,
                                    unselectedColor = MutedSlate,
                                ),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = CurrencyFormatter.formatVnd(limit),
                                color = if (selectedLimit == limit) RoseBronze else Color.White,
                                fontWeight = if (selectedLimit == limit) FontWeight.Bold else FontWeight.Normal,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.updateDailyLimit(uiState.selectedCard!!.id, selectedLimit) },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseBronze),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Xác nhận", color = CosmicBgTop, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showLimitDialog(false) }) {
                    Text("Hủy", color = MutedSlate)
                }
            },
        )
    }

    // Dialog: Change ATM PIN
    if (uiState.showPinDialog && uiState.selectedCard != null) {
        var pin by remember { mutableStateOf("") }
        var confirmPin by remember { mutableStateOf("") }
        var pinError by remember { mutableStateOf<String?>(null) }

        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = RoseBronze,
            unfocusedBorderColor = RoseBronze.copy(alpha = 0.35f),
            focusedLabelColor = RoseBronze,
            unfocusedLabelColor = MutedSlate,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
        )

        AlertDialog(
            onDismissRequest = { viewModel.showPinDialog(false) },
            containerColor = SoftGlassSolid,
            titleContentColor = Color.White,
            textContentColor = MutedSlate,
            title = { Text("Đổi mã PIN thẻ ATM", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Nhập mã PIN 6 chữ số mới cho thẻ ${uiState.selectedCard!!.maskedNumber}:",
                        fontSize = 13.sp,
                        color = MutedSlate,
                    )
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { if (it.length <= 6 && it.all { ch -> ch.isDigit() }) pin = it },
                        label = { Text("Mã PIN mới (6 số)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = { if (it.length <= 6 && it.all { ch -> ch.isDigit() }) confirmPin = it },
                        label = { Text("Xác nhận mã PIN") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    pinError?.let {
                        Text(text = it, color = Color(0xFFFCA5A5), fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when {
                            pin.length != 6 -> pinError = "Mã PIN phải gồm đúng 6 chữ số"
                            pin != confirmPin -> pinError = "Xác nhận mã PIN không trùng khớp"
                            else -> {
                                pinError = null
                                viewModel.showPinDialog(false)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Đã đổi mã PIN thẻ ATM thành công")
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseBronze),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Lưu PIN mới", color = CosmicBgTop, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showPinDialog(false) }) {
                    Text("Hủy", color = MutedSlate)
                }
            },
        )
    }

    // Dialog: Issue International Card (Visa Platinum / Mastercard)
    if (uiState.showIssueDialog) {
        val checkingAccount = uiState.accounts.firstOrNull {
            it.accountType == com.urbank.app.domain.model.AccountType.CHECKING
        } ?: uiState.accounts.firstOrNull()
        var chosenType by remember { mutableStateOf(com.urbank.app.domain.model.CardType.VISA_PLATINUM) }

        AlertDialog(
            onDismissRequest = { viewModel.showIssueDialog(false) },
            containerColor = SoftGlassSolid,
            titleContentColor = Color.White,
            textContentColor = MutedSlate,
            title = { Text("Mở thẻ Quốc tế (Visa / Mastercard)", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Chọn loại thẻ thanh toán quốc tế & trực tuyến toàn cầu liên kết với tài khoản thanh toán của bạn:",
                        fontSize = 13.sp,
                        color = MutedSlate,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            com.urbank.app.domain.model.CardType.VISA_PLATINUM to "Visa Quốc tế",
                            com.urbank.app.domain.model.CardType.MASTERCARD_VIRTUAL to "Mastercard",
                        ).forEach { (type, title) ->
                            val isSelected = chosenType == type
                            Surface(
                                onClick = { chosenType = type },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) RoseBronze.copy(alpha = 0.18f) else SquircleBg,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) RoseBronze else MutedSlate.copy(alpha = 0.3f),
                                ),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = title,
                                    color = if (isSelected) RoseBronze else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                    if (checkingAccount != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SquircleBg,
                            border = BorderStroke(1.dp, RoseBronze.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Tài khoản nguồn liên kết:", fontSize = 11.sp, color = MutedSlate)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "${checkingAccount.accountNumber} • ${CurrencyFormatter.formatVnd(checkingAccount.balance)}",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (checkingAccount != null) {
                            viewModel.issueInternationalCard(checkingAccount.id, chosenType)
                        }
                    },
                    enabled = !uiState.isIssuingCard && checkingAccount != null,
                    colors = ButtonDefaults.buttonColors(containerColor = RoseBronze),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    if (uiState.isIssuingCard) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = CosmicBgTop)
                    } else {
                        Text("Phát hành miễn phí", color = CosmicBgTop, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showIssueDialog(false) }) {
                    Text("Đóng", color = MutedSlate)
                }
            },
        )
    }

    // ModalBottomSheet: Card Skin Customizer
    if (uiState.showSkinDialog && uiState.selectedCard != null) {
        val currentCard = uiState.selectedCard!!
        var chosenSkin by remember { mutableStateOf(currentCard.currentSkin) }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { viewModel.showSkinPicker(false) },
            sheetState = sheetState,
            containerColor = SoftGlassSolid,
            contentColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Chọn diện mạo thẻ",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    text = "Chọn phong cách phối màu kim loại & tinh vân cho thẻ của bạn:",
                    fontSize = 12.5.sp,
                    color = MutedSlate,
                )

                // Live preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(chosenSkin.startGradientHex),
                                    Color(chosenSkin.endGradientHex),
                                ),
                            ),
                        )
                        .border(1.dp, RoseBronze.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            UrBankWordmark(fontSize = 13)
                            Text(
                                text = currentCard.cardType.badge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                            )
                        }
                        Text(
                            text = currentCard.maskedNumber,
                            color = Color.White,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        )
                        Text(
                            text = chosenSkin.title,
                            color = RoseBronze,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CardSkin.entries.forEach { skin ->
                        val isSelected = skin == chosenSkin
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) SquircleBg else CosmicBgTop.copy(alpha = 0.55f),
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) RoseBronze else DividerSoft,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { chosenSkin = skin },
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 38.dp, height = 24.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(skin.startGradientHex), Color(skin.endGradientHex)),
                                            ),
                                        )
                                        .border(0.6.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(5.dp)),
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = skin.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = skin.subtitle,
                                        fontSize = 11.sp,
                                        color = MutedSlate,
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = RoseBronze,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = { viewModel.showSkinPicker(false) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, RoseBronze.copy(alpha = 0.35f)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Hủy", color = Color.White)
                    }
                    Button(
                        onClick = { viewModel.applyCardSkin(currentCard.id, chosenSkin) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoseBronze),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Áp dụng", color = CosmicBgTop, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SoftCosmicBackdrop(modifier: Modifier = Modifier) {
    UniverseBackground(modifier = modifier)
}

@Composable
private fun SoftNebulaTopBar(
    isDark: Boolean = true,
    onBack: () -> Unit,
    onNewVirtualCard: () -> Unit,
) {
    val ink = if (isDark) Color.White else Color(0xFF0F172A)
    val accent = if (isDark) RoseBronze else CosmicActionBlue
    val chipBg = if (isDark) SquircleBg else Color.White
    val borderColor = if (isDark) StellarAmber.copy(alpha = 0.45f) else CosmicActionBlue.copy(alpha = 0.35f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = ink,
                )
            }
            Spacer(Modifier.width(2.dp))
            Text(
                text = "Quản lý thẻ",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = ink,
            )
        }

        Surface(
            onClick = onNewVirtualCard,
            shape = RoundedCornerShape(14.dp),
            color = chipBg,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.padding(end = 8.dp),
        ) {
            Text(
                text = "+ Mở thẻ Q.Tế",
                color = accent,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            )
        }
    }
}

@Composable
private fun SoftNebulaCard(
    isDark: Boolean = true,
    modifier: Modifier = Modifier,
    padding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    val border = if (isDark) BorderStroke(1.dp, HairlineBorder) else BorderStroke(1.dp, Color(0xFFE2E8F0))
    val container = if (isDark) SoftGlassSurface else Color.White

    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = container,
            border = border,
            modifier = modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(padding), content = content)
        }
    } else {
        Surface(
            shape = shape,
            color = container,
            border = border,
            modifier = modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(padding), content = content)
        }
    }
}

@Composable
private fun VisualBankCard(
    card: BankCard,
    isCardNumberVisible: Boolean,
    isCvvVisible: Boolean,
    onToggleCardNumber: () -> Unit,
    onCopyCardNumber: () -> Unit,
    onToggleCvv: () -> Unit,
) {
    val isDefaultIndigo = card.currentSkin == CardSkin.EMERALD
    val cardBrush = if (isDefaultIndigo) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF0C1838),
                Color(0xFF1E3A8A),
                CosmicViolet.copy(alpha = 0.72f),
            ),
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(card.startGradientHex),
                Color(card.endGradientHex),
            ),
        )
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, CosmicViolet.copy(alpha = 0.38f)),
        shadowElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.586f),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(cardBrush),
        ) {
            // Ultra-thin orbital curves (alpha = 0.12f)
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    color = Color.White.copy(alpha = 0.12f),
                    radius = w * 0.42f,
                    center = Offset(w * 0.85f, h * 0.22f),
                    style = Stroke(width = 1.dp.toPx()),
                )
                drawCircle(
                    color = RoseBronze.copy(alpha = 0.12f),
                    radius = w * 0.58f,
                    center = Offset(w * 0.92f, h * 0.30f),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Top row: UrBank logo + Contactless + NAPAS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    UrBankWordmark(fontSize = 18)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = card.cardType.badge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 0.6.sp,
                        )
                    }
                }

                // Middle: Brushed Gold EMV Chip + Card Number + Eye icon
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    EmvChipGraphic()

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        val numberDisplay = if (isCardNumberVisible) {
                            card.cardNumber.chunked(4).joinToString("  ")
                        } else {
                            card.maskedNumber.replace(" ", "  ")
                        }
                        Text(
                            text = numberDisplay,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            modifier = Modifier.clickable { onCopyCardNumber() },
                        )
                        Icon(
                            imageVector = if (isCardNumberVisible) UrBankIcons.EyeOff else UrBankIcons.Eye,
                            contentDescription = "Ẩn/Hiện số thẻ",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier
                                .size(19.dp)
                                .clickable {
                                    onToggleCardNumber()
                                    onToggleCvv()
                                },
                        )
                    }
                }

                // Bottom row: Cardholder + Expiry + CVV
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column {
                        Text(
                            text = "CHỦ THẺ",
                            color = Color.White.copy(alpha = 0.62f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.6.sp,
                        )
                        Spacer(Modifier.height(1.dp))
                        Text(
                            text = card.cardHolderName,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.5.sp,
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        Column {
                            Text(
                                text = "HẾT HẠN",
                                color = Color.White.copy(alpha = 0.62f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = card.expiryDate,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "CVV",
                                color = Color.White.copy(alpha = 0.62f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = if (isCvvVisible) card.cvv else "•••",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                modifier = Modifier.clickable { onToggleCvv() },
                            )
                        }
                    }
                }
            }

            if (card.isLocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = UrBankIcons.Lock,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "THẺ ĐANG TẠM KHÓA",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 1.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UrBankWordmark(fontSize: Int) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append("Ur") }
            withStyle(SpanStyle(fontWeight = FontWeight.Light)) { append("Bank") }
        },
        color = Color.White,
        fontSize = fontSize.sp,
    )
}

@Composable
private fun EmvChipGraphic() {
    Canvas(
        modifier = Modifier
            .size(width = 42.dp, height = 32.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFFFDE68A),
                        Color(0xFFE0B44A),
                        Color(0xFFB4821E),
                    ),
                ),
            )
            .border(0.8.dp, Color(0xFF92610A).copy(alpha = 0.7f), RoundedCornerShape(6.dp)),
    ) {
        val w = size.width
        val h = size.height
        val traceColor = Color(0xFF785108).copy(alpha = 0.58f)
        val stroke = 1.dp.toPx()

        drawLine(traceColor, Offset(0f, h * 0.34f), Offset(w * 0.32f, h * 0.34f), strokeWidth = stroke)
        drawLine(traceColor, Offset(w * 0.68f, h * 0.34f), Offset(w, h * 0.34f), strokeWidth = stroke)
        drawLine(traceColor, Offset(0f, h * 0.66f), Offset(w * 0.32f, h * 0.66f), strokeWidth = stroke)
        drawLine(traceColor, Offset(w * 0.68f, h * 0.66f), Offset(w, h * 0.66f), strokeWidth = stroke)
        drawLine(traceColor, Offset(w * 0.32f, 0f), Offset(w * 0.32f, h), strokeWidth = stroke)
        drawLine(traceColor, Offset(w * 0.68f, 0f), Offset(w * 0.68f, h), strokeWidth = stroke)

        drawRoundRect(
            color = traceColor,
            topLeft = Offset(w * 0.32f, h * 0.24f),
            size = Size(w * 0.36f, h * 0.52f),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = stroke),
        )
    }
}

@Composable
private fun CosmicSwitch(
    isDark: Boolean = true,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    activeTrack: Color = if (isDark) SwitchActiveTrack else CosmicActionBlue,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = activeTrack,
            checkedBorderColor = activeTrack,
            uncheckedThumbColor = if (isDark) Color.White else Color(0xFF64748B),
            uncheckedTrackColor = if (isDark) SquircleBg else Color(0xFFE2E8F0),
            uncheckedBorderColor = if (isDark) RoseBronze.copy(alpha = 0.20f) else Color(0xFFCBD5E1),
        ),
    )
}

@Composable
private fun CardSettingRow(
    isDark: Boolean = true,
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    titleColor: Color = Color.White,
    subtitleColor: Color = MutedSlate,
    subtitleBold: Boolean = false,
    subtitleTabular: Boolean = false,
    trailing: @Composable () -> Unit,
) {
    val iconBoxBg = if (isDark) SquircleBg else Color(0xFFEFF6FF)
    val iconBoxBorder = if (isDark) CosmicViolet.copy(alpha = 0.22f) else Color(0xFFBFDBFE)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(iconBoxBg)
                .border(1.dp, iconBoxBorder, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                fontSize = if (subtitleBold) 13.sp else 12.sp,
                color = subtitleColor,
                fontWeight = if (subtitleBold) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = if (subtitleTabular) TextStyle(fontFeatureSettings = "tnum") else TextStyle.Default,
            )
        }
        Spacer(Modifier.width(10.dp))
        trailing()
    }
}

@Composable
private fun SettingActionLink(
    label: String,
    color: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = color,
        )
        Icon(
            imageVector = UrBankIcons.ChevronRight,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(16.dp),
        )
    }
}
