package com.mebanking.app.ui.rewards

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.domain.model.Account
import com.mebanking.app.domain.model.LoyaltyProfile
import com.mebanking.app.domain.model.LoyaltyTier
import com.mebanking.app.domain.model.PointTransaction
import com.mebanking.app.domain.model.PointTransactionType
import com.mebanking.app.domain.model.RedeemedVoucher
import com.mebanking.app.domain.model.RewardCategory
import com.mebanking.app.domain.model.RewardVoucher
import com.mebanking.app.domain.model.VoucherStatus
import com.mebanking.app.ui.theme.ChampagneMetallicEnd
import com.mebanking.app.ui.theme.ChampagneMetallicStart
import com.mebanking.app.ui.theme.ChampagneRose
import com.mebanking.app.ui.theme.CosmicActionGradient
import com.mebanking.app.ui.theme.CosmicAmberGold
import com.mebanking.app.ui.theme.CosmicBorderSubtle
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicCardSurface
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicCrimsonAlert
import com.mebanking.app.ui.theme.CosmicEmeraldBg
import com.mebanking.app.ui.theme.CosmicEmeraldText
import com.mebanking.app.ui.theme.CosmicNebulaBackground
import com.mebanking.app.ui.theme.CosmicTopBar
import com.mebanking.app.ui.theme.CosmicViolet
import com.mebanking.app.ui.theme.PlatinumIce
import com.mebanking.app.ui.theme.SpaceBlueBottom
import com.mebanking.app.ui.theme.SpaceNavyTop
import com.mebanking.app.ui.theme.StellarAmber
import com.mebanking.app.ui.theme.StellarCyan
import com.mebanking.app.ui.theme.TextOnChampagne
import com.mebanking.app.ui.theme.TextPrimaryDark
import com.mebanking.app.ui.theme.TextSecondaryDark
import com.mebanking.app.ui.theme.cosmicOutlinedTextFieldColors
import com.mebanking.app.ui.theme.rememberIsDarkTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RewardsViewModel = run {
        val app = LocalContext.current.applicationContext as com.mebanking.app.MEbankingApplication
        viewModel(factory = app.container.viewModelFactory)
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val isDark = rememberIsDarkTheme()

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (isDark) {
            CosmicNebulaBackground()
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (isDark) Color.Transparent else Color(0xFFF1F5F9),
            topBar = {
                if (isDark) {
                    CosmicTopBar(
                        title = "ME-Rewards & Hội viên",
                        subtitle = "Điểm thưởng & Đặc quyền hội viên",
                        onBack = onBack,
                    )
                } else {
                    Column {
                        TopAppBar(
                            title = {
                                Column {
                                    Text(
                                        text = "ME-Rewards & Hội viên",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = Color(0xFF0F172A),
                                    )
                                    Text(
                                        text = "Điểm thưởng & Đặc quyền hội viên",
                                        fontSize = 11.5.sp,
                                        color = Color(0xFF64748B),
                                    )
                                }
                            },
                            navigationIcon = {
                                IconButton(onClick = onBack) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFF1F5F9))
                                            .border(0.8.dp, Color(0xFFE2E8F0), CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = "Quay lại",
                                            tint = Color(0xFF0F172A),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.White,
                                titleContentColor = Color(0xFF0F172A),
                            ),
                        )
                        HorizontalDivider(thickness = 0.8.dp, color = Color(0xFFE2E8F0))
                    }
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(if (isDark) Color.Transparent else Color(0xFFF4F7FB)),
            ) {
                MembershipCard(
                    profile = uiState.profile,
                    onViewBenefits = { viewModel.selectTab(RewardsTab.TIER_BENEFITS) },
                    isDark = isDark,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )

                PrimaryTabRow(
                    selectedTabIndex = uiState.selectedTab.ordinal,
                    containerColor = if (isDark) CosmicCardSurface else Color.White,
                    contentColor = if (isDark) StellarCyan else Color(0xFF1E3A8A),
                    divider = {
                        HorizontalDivider(color = if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0))
                    },
                    indicator = {
                        TabRowDefaults.PrimaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(uiState.selectedTab.ordinal),
                            color = if (isDark) StellarCyan else Color(0xFF1E3A8A),
                        )
                    },
                ) {
                    RewardsTab.entries.forEach { tab ->
                        val isSelected = uiState.selectedTab == tab
                        val (tabIcon, tabText) = when (tab) {
                            RewardsTab.VOUCHERS -> Icons.Rounded.CardGiftcard to "Đổi quà"
                            RewardsTab.MY_VOUCHERS -> Icons.Rounded.ConfirmationNumber to "Của tôi"
                            RewardsTab.TIER_BENEFITS -> Icons.Rounded.WorkspacePremium to "Hạng"
                            RewardsTab.HISTORY -> Icons.Rounded.History to "Lịch sử"
                        }
                        Tab(
                            selected = isSelected,
                            onClick = { viewModel.selectTab(tab) },
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(
                                        imageVector = tabIcon,
                                        contentDescription = null,
                                        tint = when {
                                            isDark && isSelected -> StellarCyan
                                            isDark -> TextSecondaryDark
                                            isSelected -> Color(0xFF1E3A8A)
                                            else -> Color(0xFF64748B)
                                        },
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = tabText,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = when {
                                            isDark && isSelected -> StellarCyan
                                            isDark -> TextSecondaryDark
                                            isSelected -> Color(0xFF1E3A8A)
                                            else -> Color(0xFF64748B)
                                        },
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            },
                        )
                    }
                }

                // Nội dung theo Tab
                when (uiState.selectedTab) {
                    RewardsTab.VOUCHERS -> {
                        VouchersTabContent(
                            vouchers = uiState.filteredVouchers,
                            selectedCategory = uiState.selectedCategory,
                            userPoints = uiState.profile.pointsBalance,
                            onCategorySelect = viewModel::selectCategory,
                            onRedeemClick = viewModel::openRedeemDialog,
                            isDark = isDark,
                        )
                    }
                    RewardsTab.MY_VOUCHERS -> {
                        MyVouchersTabContent(
                            redeemedVouchers = uiState.redeemedVouchers,
                            onViewDetails = viewModel::openVoucherDetails,
                            onGoToRedeem = { viewModel.selectTab(RewardsTab.VOUCHERS) },
                            isDark = isDark,
                        )
                    }
                    RewardsTab.TIER_BENEFITS -> {
                        TierBenefitsTabContent(currentTier = uiState.profile.tier, isDark = isDark)
                    }
                    RewardsTab.HISTORY -> {
                        PointHistoryTabContent(transactions = uiState.pointTransactions, isDark = isDark)
                    }
                }
            }
        }

        // Dialog Xác nhận Đổi Voucher
        uiState.selectedVoucherForRedeem?.let { voucher ->
            RedeemConfirmationDialog(
                voucher = voucher,
                userPoints = uiState.profile.pointsBalance,
                accounts = uiState.accounts,
                selectedAccountId = uiState.selectedCashbackAccountId,
                onAccountSelect = viewModel::selectCashbackAccount,
                onConfirm = viewModel::confirmRedeem,
                onDismiss = viewModel::closeRedeemDialog,
                isLoading = uiState.isLoading,
                isDark = isDark,
            )
        }

        // Dialog Xem chi tiết Voucher & Mã Barcode
        uiState.viewingVoucher?.let { voucher ->
            VoucherDetailsDialog(
                voucher = voucher,
                onDismiss = viewModel::closeVoucherDetails,
                onMarkUsed = { viewModel.markVoucherUsed(voucher.id) },
                onCopyCode = { code ->
                    Toast.makeText(context, "Đã sao chép mã: $code", Toast.LENGTH_SHORT).show()
                },
                isDark = isDark,
            )
        }
    }
}

@Composable
private fun MembershipCard(
    profile: LoyaltyProfile,
    onViewBenefits: () -> Unit,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val gradientBrush = if (isDark) {
        when (profile.tier) {
            LoyaltyTier.STANDARD -> Brush.linearGradient(listOf(SpaceNavyTop, CosmicCardSolid, SpaceBlueBottom))
            LoyaltyTier.SILVER -> Brush.linearGradient(listOf(Color(0xFF0C1838), Color(0xFF1E3A8A)))
            LoyaltyTier.GOLD -> Brush.linearGradient(listOf(Color(0xFF08142E), Color(0xFF1E3A8A), Color(0xFF0284C7)))
            LoyaltyTier.DIAMOND -> Brush.linearGradient(listOf(Color(0xFF060E24), Color(0xFF172554), Color(0xFF1D4ED8)))
        }
    } else {
        when (profile.tier) {
            LoyaltyTier.STANDARD -> Brush.linearGradient(listOf(Color(0xFF090F1E), Color(0xFF0F172A), Color(0xFF1E293B)))
            LoyaltyTier.SILVER -> Brush.linearGradient(listOf(Color(0xFF070D1B), Color(0xFF0F172A), Color(0xFF1E3A8A)))
            LoyaltyTier.GOLD -> Brush.linearGradient(listOf(Color(0xFF2B1306), Color(0xFF78350F), Color(0xFFB45309)))
            LoyaltyTier.DIAMOND -> Brush.linearGradient(listOf(Color(0xFF070D1B), Color(0xFF1E1B4B), Color(0xFF312E81)))
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isDark) {
                    Modifier
                } else {
                    Modifier.shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(22.dp),
                        ambientColor = Color(0xFF0F172A).copy(alpha = 0.25f),
                        spotColor = Color(0xFF0F172A).copy(alpha = 0.25f),
                    )
                },
            )
            .clip(RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                if (isDark) {
                    listOf(ChampagneRose.copy(alpha = 0.55f), CosmicBorderSubtle)
                } else {
                    listOf(Color(0xFFFCD34D).copy(alpha = 0.35f), Color.White.copy(alpha = 0.10f))
                },
            ),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradientBrush),
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val metallicBrush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        if (isDark) ChampagneRose.copy(alpha = 0.16f) else Color(0xFFFDE68A).copy(alpha = 0.14f),
                        Color(0xFFE2E8F0).copy(alpha = 0.10f),
                        Color.Transparent,
                    )
                )
                for (i in 0..3) {
                    val yBase = h * (0.22f + i * 0.18f)
                    val wave = Path().apply {
                        moveTo(0f, yBase)
                        cubicTo(
                            w * 0.28f, yBase - h * 0.14f,
                            w * 0.65f, yBase + h * 0.16f,
                            w, yBase - h * 0.06f,
                        )
                    }
                    drawPath(
                        path = wave,
                        brush = metallicBrush,
                        style = Stroke(width = 1.1.dp.toPx()),
                    )
                }
            }

            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "ME-REWARDS CLUB",
                            color = if (isDark) ChampagneRose else Color(0xFFE2E8F0).copy(alpha = 0.72f),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 5.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background((if (isDark) ChampagneRose else Color(0xFFFCD34D)).copy(alpha = 0.16f))
                                    .border(
                                        0.8.dp,
                                        (if (isDark) ChampagneRose else Color(0xFFFCD34D)).copy(alpha = 0.45f),
                                        CircleShape,
                                    ),
                            ) {
                                Icon(
                                    imageVector = if (profile.tier == LoyaltyTier.DIAMOND) Icons.Rounded.Diamond else Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = if (isDark) ChampagneRose else Color(0xFFFCD34D),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Text(
                                text = "Hội viên ${profile.tier.label}",
                                color = Color.White,
                                fontSize = 17.5.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (isDark) CosmicControlBg else Color.White.copy(alpha = 0.10f))
                            .border(
                                0.8.dp,
                                if (isDark) ChampagneRose.copy(alpha = 0.5f) else Color(0xFFFCD34D).copy(alpha = 0.45f),
                                RoundedCornerShape(50),
                            )
                            .clickable(onClick = onViewBenefits)
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Diamond,
                            contentDescription = null,
                            tint = if (isDark) ChampagneRose else Color(0xFFFCD34D),
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = "Đặc quyền",
                            color = if (isDark) ChampagneRose else Color(0xFFFEF3C7),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column {
                        Text(
                            text = "Điểm khả dụng",
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 11.5.sp,
                        )
                        Text(
                            text = "%,d".format(profile.pointsBalance),
                            style = TextStyle(
                                color = Color.White,
                                fontSize = 27.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum",
                            ),
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Tổng tích lũy: %,d".format(profile.totalPointsEarned),
                            style = TextStyle(
                                color = Color.White.copy(alpha = 0.78f),
                                fontSize = 11.5.sp,
                                fontFeatureSettings = "tnum",
                            ),
                        )
                        Text(
                            text = "Hệ số điểm: x${profile.tier.multiplier}",
                            style = TextStyle(
                                color = if (isDark) ChampagneRose else Color(0xFFFCD34D),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                        )
                    }
                }

                profile.tier.nextTier?.let { next ->
                    Spacer(modifier = Modifier.height(14.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Lên hạng ${next.label}",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp,
                            )
                            Text(
                                text = "Còn %,d điểm".format(profile.pointsToNextTier),
                                style = TextStyle(
                                    color = if (isDark) ChampagneRose else Color(0xFFFDE68A),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White.copy(alpha = 0.16f)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(profile.tierProgressFraction.coerceIn(0f, 1f))
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            if (isDark) {
                                                listOf(ChampagneMetallicStart, ChampagneMetallicEnd)
                                            } else {
                                                listOf(Color(0xFFF59E0B), Color(0xFFFDE047))
                                            },
                                        )
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VouchersTabContent(
    vouchers: List<RewardVoucher>,
    selectedCategory: RewardCategory,
    userPoints: Int,
    onCategorySelect: (RewardCategory) -> Unit,
    onRedeemClick: (RewardVoucher) -> Unit,
    isDark: Boolean,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(RewardCategory.entries) { category ->
                val isSelected = selectedCategory == category
                Surface(
                    onClick = { onCategorySelect(category) },
                    shape = RoundedCornerShape(50),
                    color = when {
                        isDark && isSelected -> ChampagneRose.copy(alpha = 0.18f)
                        isDark -> CosmicCardSurface
                        isSelected -> Color(0xFF1E3A8A)
                        else -> Color.White
                    },
                    border = BorderStroke(
                        width = if (isDark && isSelected) 1.2.dp else 0.8.dp,
                        color = when {
                            isDark && isSelected -> ChampagneRose
                            isDark -> CosmicBorderSubtle
                            isSelected -> Color(0xFF1E3A8A)
                            else -> Color(0xFFE2E8F0)
                        },
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = rewardCategoryIcon(category),
                            contentDescription = null,
                            tint = when {
                                isDark && isSelected -> ChampagneRose
                                isDark -> TextSecondaryDark
                                isSelected -> Color.White
                                else -> Color(0xFF64748B)
                            },
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = category.label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = when {
                                isDark && isSelected -> ChampagneRose
                                isDark -> TextSecondaryDark
                                isSelected -> Color.White
                                else -> Color(0xFF475569)
                            },
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Danh sách quà
        if (vouchers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Không có voucher nào trong danh mục này",
                    color = if (isDark) TextSecondaryDark else Color(0xFF64748B),
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(vouchers, key = { it.id }) { voucher ->
                    VoucherItemCard(
                        voucher = voucher,
                        canRedeem = userPoints >= voucher.pointsRequired,
                        isDark = isDark,
                        onRedeem = { onRedeemClick(voucher) },
                    )
                }
            }
        }
    }
}

@Composable
private fun VoucherItemCard(
    voucher: RewardVoucher,
    canRedeem: Boolean,
    isDark: Boolean,
    onRedeem: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) CosmicCardSurface else Color.White),
        border = BorderStroke(if (isDark) 1.dp else 0.8.dp, if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isDark) {
                    Modifier
                } else {
                    Modifier.shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(16.dp),
                        ambientColor = Color(0xFF0F172A).copy(alpha = 0.05f),
                        spotColor = Color(0xFF0F172A).copy(alpha = 0.05f),
                    )
                },
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val catColor = rewardCategoryColor(voucher.category, isDark)
            Box(
                modifier = Modifier
                    .size(if (isDark) 44.dp else 48.dp)
                    .clip(RoundedCornerShape(if (isDark) 14.dp else 13.dp))
                    .background(if (isDark) CosmicControlBg else catColor.copy(alpha = 0.12f))
                    .then(
                        if (isDark) {
                            Modifier.border(
                                width = 1.dp,
                                color = CosmicViolet.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(14.dp),
                            )
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = rewardCategoryIcon(voucher.category),
                    contentDescription = null,
                    tint = if (isDark) PlatinumIce else catColor,
                    modifier = Modifier.size(if (isDark) 20.dp else 22.dp),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = voucher.brand,
                    fontSize = 11.sp,
                    color = if (isDark) ChampagneRose else Color(0xFF1E3A8A),
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = voucher.title,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) TextPrimaryDark else Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = voucher.description,
                    fontSize = 11.5.sp,
                    color = if (isDark) TextSecondaryDark else Color(0xFF64748B),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )

                Row(
                    modifier = Modifier.padding(top = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isDark) CosmicAmberGold.copy(alpha = 0.16f) else Color(0xFFFEF3C7),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stars,
                                contentDescription = null,
                                tint = if (isDark) CosmicAmberGold else Color(0xFFD97706),
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = "%,d điểm".format(voucher.pointsRequired),
                                style = TextStyle(
                                    fontSize = 10.5.sp,
                                    color = if (isDark) CosmicAmberGold else Color(0xFFB45309),
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                            )
                        }
                    }
                    Text(
                        text = "• ${com.mebanking.app.domain.util.CurrencyFormatter.formatVnd(voucher.originalValueVnd)}",
                        style = TextStyle(
                            fontSize = 11.sp,
                            color = if (isDark) TextSecondaryDark else Color(0xFF64748B),
                            fontFeatureSettings = "tnum",
                        ),
                    )
                }
            }

            if (isDark && canRedeem) {
                Surface(
                    onClick = onRedeem,
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Transparent,
                ) {
                    Box(
                        modifier = Modifier
                            .background(CosmicActionGradient)
                            .padding(horizontal = 13.dp, vertical = 9.dp),
                    ) {
                        Text("Đổi quà", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                }
            } else {
                Button(
                    onClick = onRedeem,
                    enabled = canRedeem,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) ChampagneRose else Color(0xFF1E3A8A),
                        contentColor = Color.White,
                        disabledContainerColor = if (isDark) CosmicControlBg else Color(0xFFE2E8F0),
                        disabledContentColor = if (isDark) TextSecondaryDark else Color(0xFF64748B),
                    ),
                    contentPadding = PaddingValues(horizontal = 13.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = if (canRedeem) "Đổi quà" else "Chưa đủ",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun MyVouchersTabContent(
    redeemedVouchers: List<RedeemedVoucher>,
    onViewDetails: (RedeemedVoucher) -> Unit,
    onGoToRedeem: () -> Unit,
    isDark: Boolean,
) {
    if (redeemedVouchers.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ConfirmationNumber,
                    contentDescription = null,
                    tint = if (isDark) ChampagneRose else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp),
                )
                Text(
                    text = "Bạn chưa đổi voucher nào",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) TextPrimaryDark else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Hãy tích lũy ME-Points từ chuyển tiền, gửi tiết kiệm để đổi quà ngay!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onGoToRedeem,
                    shape = RoundedCornerShape(12.dp),
                    colors = if (isDark) ButtonDefaults.buttonColors(containerColor = ChampagneRose, contentColor = TextOnChampagne) else ButtonDefaults.buttonColors(),
                ) {
                    Text("Khám phá kho quà", fontWeight = FontWeight.Bold)
                }
            }
        }
    } else {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("vi-VN"))
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(redeemedVouchers, key = { it.id }) { voucher ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) {
                            if (voucher.status == VoucherStatus.ACTIVE) CosmicCardSurface else CosmicCardSurface.copy(alpha = 0.6f)
                        } else {
                            if (voucher.status == VoucherStatus.ACTIVE) {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                            }
                        },
                    ),
                    border = if (isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onViewDetails(voucher) },
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = voucher.brand,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isDark) ChampagneRose else MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (voucher.status == VoucherStatus.ACTIVE) {
                                            if (isDark) CosmicEmeraldBg else Color(0xFFDCFCE7)
                                        } else {
                                            if (isDark) CosmicControlBg else Color(0xFFF1F5F9)
                                        },
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = if (voucher.status == VoucherStatus.ACTIVE) "SẴN SÀNG DÙNG" else "ĐÃ SỬ DỤNG",
                                    color = if (voucher.status == VoucherStatus.ACTIVE) {
                                        if (isDark) CosmicEmeraldText else Color(0xFF166534)
                                    } else {
                                        if (isDark) TextSecondaryDark else Color(0xFF64748B)
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = voucher.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) TextPrimaryDark else MaterialTheme.colorScheme.onSurface,
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isDark) CosmicControlBg else MaterialTheme.colorScheme.surface)
                                .border(
                                    1.dp,
                                    if (isDark) CosmicBorderSubtle else MaterialTheme.colorScheme.outlineVariant,
                                    RoundedCornerShape(8.dp),
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Mã: ${voucher.code}",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (isDark) TextPrimaryDark else MaterialTheme.colorScheme.onSurface,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "Xem mã",
                                    color = if (isDark) ChampagneRose else MaterialTheme.colorScheme.primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Icon(
                                    imageVector = Icons.Rounded.QrCode2,
                                    contentDescription = null,
                                    tint = if (isDark) ChampagneRose else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Hạn dùng: ${dateFormat.format(Date(voucher.expiresAt))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TierBenefitsTabContent(currentTier: LoyaltyTier, isDark: Boolean) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = "Hệ thống Xếp hạng & Đặc quyền Hội viên",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) TextPrimaryDark else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Tích lũy ME-Points từ mọi giao dịch để thăng hạng và mở khóa vô vàn đặc quyền VIP.",
                style = MaterialTheme.typography.bodySmall,
                color = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp, bottom = 8.dp),
            )
        }

        items(LoyaltyTier.entries) { tier ->
            val isCurrent = tier == currentTier
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        isDark && isCurrent -> Color(0xFF211C38).copy(alpha = 0.92f)
                        isDark -> CosmicCardSurface
                        isCurrent -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    },
                ),
                border = when {
                    isDark && isCurrent -> BorderStroke(1.5.dp, ChampagneRose)
                    isDark -> BorderStroke(1.dp, CosmicBorderSubtle)
                    isCurrent -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    else -> null
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = if (tier == LoyaltyTier.DIAMOND) Icons.Rounded.Diamond else Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = if (isDark) CosmicAmberGold else Color(0xFFF59E0B),
                                modifier = Modifier.size(24.dp),
                            )
                            Column {
                                Text(
                                    text = "Hạng ${tier.label}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) TextPrimaryDark else MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Từ %,d điểm tích lũy".format(tier.minPoints),
                                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                    color = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        if (isCurrent) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isDark) ChampagneRose else MaterialTheme.colorScheme.primary)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = "HẠNG CỦA BẠN",
                                    color = if (isDark) TextOnChampagne else MaterialTheme.colorScheme.onPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = if (isDark) CosmicBorderSubtle else MaterialTheme.colorScheme.outlineVariant,
                    )

                    Text(
                        text = "Đặc quyền dành riêng:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) ChampagneRose else MaterialTheme.colorScheme.primary,
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    tier.privileges.forEach { privilege ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(vertical = 2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (isDark) CosmicEmeraldText else Color(0xFF16A34A),
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = privilege,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isDark) TextPrimaryDark else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PointHistoryTabContent(transactions: List<PointTransaction>, isDark: Boolean) {
    if (transactions.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = (if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant).copy(alpha = 0.6f),
                    modifier = Modifier.size(44.dp),
                )
                Text(
                    text = "Chưa có biến động điểm nào",
                    color = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    } else {
        val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale.forLanguageTag("vi-VN")) }
        val totalEarned = remember(transactions) { transactions.filter { it.points > 0 }.sumOf { it.points } }
        val totalRedeemed = remember(transactions) { transactions.filter { it.points < 0 }.sumOf { -it.points } }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PointSummaryStatCard(
                        label = "Đã tích lũy",
                        value = "+%,d điểm".format(totalEarned),
                        accentColor = if (isDark) CosmicEmeraldText else Color(0xFF10B981),
                        icon = Icons.Rounded.Stars,
                        isDark = isDark,
                        modifier = Modifier.weight(1f),
                    )
                    PointSummaryStatCard(
                        label = "Đã đổi quà",
                        value = "-%,d điểm".format(totalRedeemed),
                        accentColor = if (isDark) ChampagneRose else Color(0xFFF43F5E),
                        icon = Icons.Rounded.CardGiftcard,
                        isDark = isDark,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Biến động điểm gần đây",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) TextPrimaryDark else MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${transactions.size} giao dịch",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            items(transactions, key = { it.id }) { tx ->
                val isEarn = tx.type == PointTransactionType.EARN || tx.points > 0
                val accentColor = if (isEarn) {
                    if (isDark) CosmicEmeraldText else Color(0xFF10B981)
                } else {
                    if (isDark) CosmicCrimsonAlert else Color(0xFFF43F5E)
                }
                val descLower = tx.description.lowercase()
                val txIcon = when {
                    !isEarn || descLower.contains("voucher") || descLower.contains("đổi") ->
                        Icons.Rounded.ConfirmationNumber
                    descLower.contains("tiết kiệm") -> Icons.Rounded.WorkspacePremium
                    descLower.contains("hóa đơn") || descLower.contains("chuyển khoản") ->
                        Icons.Rounded.Payments
                    else -> Icons.Rounded.Stars
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) CosmicCardSurface else MaterialTheme.colorScheme.surface,
                    ),
                    border = BorderStroke(
                        if (isDark) 1.dp else 0.8.dp,
                        if (isDark) CosmicBorderSubtle else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(accentColor.copy(alpha = 0.14f))
                                .border(0.8.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = txIcon,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(21.dp),
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = tx.description,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark) TextPrimaryDark else MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = accentColor.copy(alpha = 0.12f),
                                ) {
                                    Text(
                                        text = if (isEarn) "Tích điểm" else "Đổi quà",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = accentColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                                Text(
                                    text = dateFormat.format(Date(tx.timestamp)),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = accentColor.copy(alpha = 0.12f),
                            border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.30f)),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.End,
                            ) {
                                Text(
                                    text = if (tx.points > 0) "+%,d".format(tx.points) else "%,d".format(tx.points),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accentColor,
                                )
                                Text(
                                    text = "điểm",
                                    fontSize = 10.sp,
                                    color = accentColor.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PointSummaryStatCard(
    label: String,
    value: String,
    accentColor: Color,
    icon: ImageVector,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (isDark) CosmicCardSurface else MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (isDark) 1.dp else 0.8.dp, if (isDark) CosmicBorderSubtle else accentColor.copy(alpha = 0.32f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    maxLines = 1,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RedeemConfirmationDialog(
    voucher: RewardVoucher,
    userPoints: Int,
    accounts: List<Account>,
    selectedAccountId: Long?,
    onAccountSelect: (Long) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isLoading: Boolean,
    isDark: Boolean,
) {
    var dropdownExpanded by remember { mutableStateOf(false) }
    val selectedAccount = accounts.firstOrNull { it.id == selectedAccountId } ?: accounts.firstOrNull()

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        containerColor = if (isDark) CosmicCardSolid else Color.White,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = rewardCategoryIcon(voucher.category),
                    contentDescription = null,
                    tint = rewardCategoryColor(voucher.category, isDark),
                    modifier = Modifier.size(24.dp),
                )
                Text("Xác nhận đổi quà", fontWeight = FontWeight.Bold, color = if (isDark) TextPrimaryDark else Color(0xFF0F172A))
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = voucher.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) TextPrimaryDark else Color(0xFF0F172A),
                )
                Text(
                    text = voucher.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant,
                )

                HorizontalDivider(color = if (isDark) CosmicBorderSubtle else MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Điểm cần đổi:", color = if (isDark) TextSecondaryDark else Color(0xFF475569))
                    Text(
                        "%,d ME-Points".format(voucher.pointsRequired),
                        style = TextStyle(fontWeight = FontWeight.Bold, color = if (isDark) CosmicAmberGold else Color(0xFFD97706), fontFeatureSettings = "tnum"),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Điểm hiện có:", color = if (isDark) TextSecondaryDark else Color(0xFF475569))
                    Text(
                        "%,d ME-Points".format(userPoints),
                        style = TextStyle(fontWeight = FontWeight.SemiBold, color = if (isDark) TextPrimaryDark else Color(0xFF0F172A), fontFeatureSettings = "tnum"),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Điểm sau khi đổi:", color = if (isDark) TextSecondaryDark else Color(0xFF475569))
                    Text(
                        "%,d ME-Points".format(userPoints - voucher.pointsRequired),
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) ChampagneRose else MaterialTheme.colorScheme.primary,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                }

                if (voucher.category == RewardCategory.CASHBACK) {
                    HorizontalDivider(color = if (isDark) CosmicBorderSubtle else MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "Tài khoản nhận tiền hoàn:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) TextPrimaryDark else MaterialTheme.colorScheme.onSurface,
                    )

                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = { dropdownExpanded = it },
                    ) {
                        OutlinedTextField(
                            value = selectedAccount?.let { "${it.accountNumber} (${com.mebanking.app.domain.util.CurrencyFormatter.formatVnd(it.balance)})" } ?: "Chọn tài khoản",
                            onValueChange = {},
                            readOnly = true,
                            colors = if (isDark) cosmicOutlinedTextFieldColors() else androidx.compose.material3.OutlinedTextFieldDefaults.colors(),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth(),
                        )
                        ExposedDropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false },
                        ) {
                            accounts.forEach { acc ->
                                DropdownMenuItem(
                                    text = { Text("${acc.accountNumber} (${com.mebanking.app.domain.util.CurrencyFormatter.formatVnd(acc.balance)})") },
                                    onClick = {
                                        onAccountSelect(acc.id)
                                        dropdownExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (isDark) {
                Surface(
                    onClick = { if (!isLoading) onConfirm() },
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Transparent,
                ) {
                    Box(
                        modifier = Modifier
                            .background(Brush.horizontalGradient(listOf(ChampagneMetallicStart, ChampagneMetallicEnd)))
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                    ) {
                        Text(if (isLoading) "Đang xử lý..." else "Xác nhận đổi", color = TextOnChampagne, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Button(
                    onClick = onConfirm,
                    enabled = !isLoading,
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Text("Xác nhận đổi")
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) {
                Text("Hủy", color = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.primary)
            }
        },
    )
}

@Composable
private fun VoucherDetailsDialog(
    voucher: RedeemedVoucher,
    onDismiss: () -> Unit,
    onMarkUsed: () -> Unit,
    onCopyCode: (String) -> Unit,
    isDark: Boolean,
) {
    val clipboardManager = LocalClipboardManager.current
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("vi-VN"))

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CosmicCardSolid else Color.White,
        title = {
            Text(voucher.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = if (isDark) TextPrimaryDark else Color(0xFF0F172A))
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = voucher.brand,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isDark) ChampagneRose else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )

                // Barcode always kept white for optical scanning contrast
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            repeat(24) { i ->
                                val barWidth = if (i % 3 == 0) 4.dp else if (i % 2 == 0) 2.dp else 1.dp
                                Box(
                                    modifier = Modifier
                                        .width(barWidth)
                                        .height(44.dp)
                                        .background(Color.Black),
                                )
                                Spacer(modifier = Modifier.width(if (i % 4 == 0) 4.dp else 2.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = voucher.code,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            letterSpacing = 2.sp,
                            color = Color.Black,
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(voucher.code))
                        onCopyCode(voucher.code)
                    },
                    border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        tint = if (isDark) ChampagneRose else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sao chép mã ưu đãi", color = if (isDark) ChampagneRose else MaterialTheme.colorScheme.primary)
                }

                HorizontalDivider(color = if (isDark) CosmicBorderSubtle else MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Trị giá:", color = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        com.mebanking.app.domain.util.CurrencyFormatter.formatVnd(voucher.valueVnd),
                        style = TextStyle(fontWeight = FontWeight.Bold, color = if (isDark) TextPrimaryDark else Color(0xFF0F172A), fontFeatureSettings = "tnum"),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Hạn sử dụng:", color = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        dateFormat.format(Date(voucher.expiresAt)),
                        style = TextStyle(fontWeight = FontWeight.SemiBold, color = if (isDark) TextPrimaryDark else Color(0xFF0F172A), fontFeatureSettings = "tnum"),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Trạng thái:", color = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = if (voucher.status == VoucherStatus.ACTIVE) "Khả dụng" else "Đã dùng",
                        fontWeight = FontWeight.Bold,
                        color = if (voucher.status == VoucherStatus.ACTIVE) {
                            if (isDark) CosmicEmeraldText else Color(0xFF16A34A)
                        } else {
                            if (isDark) TextSecondaryDark else Color(0xFF64748B)
                        },
                    )
                }
            }
        },
        confirmButton = {
            if (voucher.status == VoucherStatus.ACTIVE) {
                Button(
                    onClick = onMarkUsed,
                    colors = if (isDark) ButtonDefaults.buttonColors(containerColor = ChampagneRose, contentColor = TextOnChampagne) else ButtonDefaults.buttonColors(),
                ) {
                    Text("Đánh dấu đã dùng tại quầy", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = onDismiss,
                    colors = if (isDark) ButtonDefaults.buttonColors(containerColor = ChampagneRose, contentColor = TextOnChampagne) else ButtonDefaults.buttonColors(),
                ) {
                    Text("Đóng", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            if (voucher.status == VoucherStatus.ACTIVE) {
                TextButton(onClick = onDismiss) {
                    Text("Đóng", color = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.primary)
                }
            }
        },
    )
}

private fun rewardCategoryIcon(category: RewardCategory): ImageVector = when (category) {
    RewardCategory.ALL -> Icons.Rounded.Apps
    RewardCategory.CASHBACK -> Icons.Rounded.Payments
    RewardCategory.FOOD_BEVERAGE -> Icons.Rounded.Restaurant
    RewardCategory.SHOPPING -> Icons.Rounded.ShoppingBag
    RewardCategory.TRAVEL -> Icons.Rounded.Flight
    RewardCategory.TELCO -> Icons.Rounded.Smartphone
}

private fun rewardCategoryColor(category: RewardCategory, isDark: Boolean): Color = if (isDark) {
    ChampagneRose
} else {
    when (category) {
        RewardCategory.ALL -> Color(0xFF1E3A8A)
        RewardCategory.CASHBACK -> Color(0xFF0D9488)
        RewardCategory.FOOD_BEVERAGE -> Color(0xFFD97706)
        RewardCategory.SHOPPING -> Color(0xFFDB2777)
        RewardCategory.TRAVEL -> Color(0xFF2563EB)
        RewardCategory.TELCO -> Color(0xFF0284C7)
    }
}
