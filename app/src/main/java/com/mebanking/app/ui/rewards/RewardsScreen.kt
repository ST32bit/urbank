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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFFF1F5F9),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "ME-Rewards & Hội viên",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF0F172A),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Quay lại",
                            tint = Color(0xFF0F172A),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color(0xFF0F172A),
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF1F5F9))
        ) {
            // Thẻ Hội viên Thượng lưu Deep Navy + Vân sóng ánh kim
            MembershipCard(
                profile = uiState.profile,
                onViewBenefits = { viewModel.selectTab(RewardsTab.TIER_BENEFITS) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )

            // Thanh Tabs chuẩn hóa với icon mảnh sang trọng, không emoji
            TabRow(
                selectedTabIndex = uiState.selectedTab.ordinal,
                containerColor = Color.White,
                contentColor = Color(0xFF1E3A8A),
            ) {
                RewardsTab.entries.forEach { tab ->
                    val isSelected = uiState.selectedTab == tab
                    val (tabIcon, tabText) = when (tab) {
                        RewardsTab.VOUCHERS -> Icons.Rounded.CardGiftcard to "Đổi Quà"
                        RewardsTab.MY_VOUCHERS -> Icons.Rounded.ConfirmationNumber to "Quà Của Tôi"
                        RewardsTab.TIER_BENEFITS -> Icons.Rounded.WorkspacePremium to "Hạng"
                        RewardsTab.HISTORY -> Icons.Rounded.History to "Lịch Sử"
                    }
                    Tab(
                        selected = isSelected,
                        onClick = { viewModel.selectTab(tab) },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = tabIcon,
                                    contentDescription = null,
                                    tint = if (isSelected) Color(0xFF1E3A8A) else Color(0xFF64748B),
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = tabText,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color(0xFF1E3A8A) else Color(0xFF64748B),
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
                    )
                }
                RewardsTab.MY_VOUCHERS -> {
                    MyVouchersTabContent(
                        redeemedVouchers = uiState.redeemedVouchers,
                        onViewDetails = viewModel::openVoucherDetails,
                        onGoToRedeem = { viewModel.selectTab(RewardsTab.VOUCHERS) },
                    )
                }
                RewardsTab.TIER_BENEFITS -> {
                    TierBenefitsTabContent(currentTier = uiState.profile.tier)
                }
                RewardsTab.HISTORY -> {
                    PointHistoryTabContent(transactions = uiState.pointTransactions)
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
            )
        }
    }
}

@Composable
private fun MembershipCard(
    profile: LoyaltyProfile,
    onViewBenefits: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gradientBrush = when (profile.tier) {
        LoyaltyTier.STANDARD -> Brush.linearGradient(listOf(Color(0xFF090F1E), Color(0xFF0F172A), Color(0xFF1E293B)))
        LoyaltyTier.SILVER -> Brush.linearGradient(listOf(Color(0xFF070D1B), Color(0xFF0F172A), Color(0xFF1E3A8A)))
        LoyaltyTier.GOLD -> Brush.linearGradient(listOf(Color(0xFF2B1306), Color(0xFF78350F), Color(0xFFB45309)))
        LoyaltyTier.DIAMOND -> Brush.linearGradient(listOf(Color(0xFF070D1B), Color(0xFF1E1B4B), Color(0xFF312E81)))
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = Color(0xFF0F172A).copy(alpha = 0.25f),
                spotColor = Color(0xFF0F172A).copy(alpha = 0.25f),
            )
            .clip(RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    Color(0xFFFCD34D).copy(alpha = 0.35f),
                    Color.White.copy(alpha = 0.10f),
                )
            ),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradientBrush)
        ) {
            // Subtle metallic wave lines etched across the Deep Navy card
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val metallicBrush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFFFDE68A).copy(alpha = 0.14f),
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
                            color = Color(0xFFE2E8F0).copy(alpha = 0.72f),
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
                                    .background(Color(0xFFFCD34D).copy(alpha = 0.14f))
                                    .border(0.8.dp, Color(0xFFFCD34D).copy(alpha = 0.45f), CircleShape),
                            ) {
                                Icon(
                                    imageVector = if (profile.tier == LoyaltyTier.DIAMOND) Icons.Rounded.Diamond else Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = Color(0xFFFCD34D),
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
                            .background(Color.White.copy(alpha = 0.10f))
                            .border(0.8.dp, Color(0xFFFCD34D).copy(alpha = 0.45f), RoundedCornerShape(50))
                            .clickable(onClick = onViewBenefits)
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Diamond,
                            contentDescription = null,
                            tint = Color(0xFFFCD34D),
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = "Đặc quyền",
                            color = Color(0xFFFEF3C7),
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
                            color = Color.White,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Tổng tích lũy: %,d".format(profile.totalPointsEarned),
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 11.5.sp,
                        )
                        Text(
                            text = "Hệ số điểm: x${profile.tier.multiplier}",
                            color = Color(0xFFFCD34D),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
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
                                color = Color(0xFFFDE68A),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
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
                                            listOf(Color(0xFFF59E0B), Color(0xFFFDE047))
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
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Soothing Pill Category Filters
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(RewardCategory.entries) { category ->
                val isSelected = selectedCategory == category
                Surface(
                    onClick = { onCategorySelect(category) },
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) Color(0xFF1E3A8A) else Color.White,
                    border = BorderStroke(
                        width = 0.8.dp,
                        color = if (isSelected) Color(0xFF1E3A8A) else Color(0xFFE2E8F0),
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
                            tint = if (isSelected) Color.White else Color(0xFF64748B),
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = category.label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) Color.White else Color(0xFF475569),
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
                    color = Color(0xFF64748B),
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
    onRedeem: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(0.8.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = Color(0xFF0F172A).copy(alpha = 0.05f),
                spotColor = Color(0xFF0F172A).copy(alpha = 0.05f),
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val catColor = rewardCategoryColor(voucher.category)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(catColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = rewardCategoryIcon(voucher.category),
                    contentDescription = null,
                    tint = catColor,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = voucher.brand,
                    fontSize = 11.sp,
                    color = Color(0xFF1E3A8A),
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = voucher.title,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = voucher.description,
                    fontSize = 11.5.sp,
                    color = Color(0xFF64748B),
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
                        color = Color(0xFFFEF3C7),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stars,
                                contentDescription = null,
                                tint = Color(0xFFD97706),
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = "%,d điểm".format(voucher.pointsRequired),
                                fontSize = 10.5.sp,
                                color = Color(0xFFB45309),
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Text(
                        text = "• %,dđ".format(voucher.originalValueVnd),
                        fontSize = 11.sp,
                        color = Color(0xFF64748B),
                    )
                }
            }

            Button(
                onClick = onRedeem,
                enabled = canRedeem,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1E3A8A),
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFFE2E8F0),
                    disabledContentColor = Color(0xFF64748B),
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

@Composable
private fun MyVouchersTabContent(
    redeemedVouchers: List<RedeemedVoucher>,
    onViewDetails: (RedeemedVoucher) -> Unit,
    onGoToRedeem: () -> Unit,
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
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp),
                )
                Text(
                    text = "Bạn chưa đổi voucher nào",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Hãy tích lũy ME-Points từ chuyển tiền, gửi tiết kiệm để đổi quà ngay!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(onClick = onGoToRedeem, shape = RoundedCornerShape(12.dp)) {
                    Text("Khám phá kho quà")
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
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (voucher.status == VoucherStatus.ACTIVE) {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                        }
                    ),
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
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (voucher.status == VoucherStatus.ACTIVE) Color(0xFFDCFCE7) else Color(0xFFF1F5F9)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (voucher.status == VoucherStatus.ACTIVE) "SẴN SÀNG DÙNG" else "ĐÃ SỬ DỤNG",
                                    color = if (voucher.status == VoucherStatus.ACTIVE) Color(0xFF166534) else Color(0xFF64748B),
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
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Mã: ${voucher.code}",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "Xem mã",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Icon(
                                    imageVector = Icons.Rounded.QrCode2,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Hạn dùng: ${dateFormat.format(Date(voucher.expiresAt))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TierBenefitsTabContent(currentTier: LoyaltyTier) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = "Hệ thống Xếp hạng & Đặc quyền Hội viên",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Tích lũy ME-Points từ mọi giao dịch để thăng hạng và mở khóa vô vàn đặc quyền VIP.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp, bottom = 8.dp),
            )
        }

        items(LoyaltyTier.entries) { tier ->
            val isCurrent = tier == currentTier
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrent) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    }
                ),
                border = if (isCurrent) {
                    androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                } else null,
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (tier == LoyaltyTier.DIAMOND) Icons.Rounded.Diamond else Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(24.dp),
                            )
                            Column {
                                Text(
                                    text = "Hạng ${tier.label}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Từ %,d điểm tích lũy".format(tier.minPoints),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        if (isCurrent) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "HẠNG CỦA BẠN",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    Text(
                        text = "Đặc quyền dành riêng:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    tier.privileges.forEach { privilege ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF16A34A),
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = privilege,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PointHistoryTabContent(transactions: List<PointTransaction>) {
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
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(44.dp),
                )
                Text(
                    text = "Chưa có biến động điểm nào",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                        accentColor = Color(0xFF10B981),
                        icon = Icons.Rounded.Stars,
                        modifier = Modifier.weight(1f),
                    )
                    PointSummaryStatCard(
                        label = "Đã đổi quà",
                        value = "-%,d điểm".format(totalRedeemed),
                        accentColor = Color(0xFFF43F5E),
                        icon = Icons.Rounded.CardGiftcard,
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
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${transactions.size} giao dịch",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            items(transactions, key = { it.id }) { tx ->
                val isEarn = tx.type == PointTransactionType.EARN || tx.points > 0
                val accentColor = if (isEarn) Color(0xFF10B981) else Color(0xFFF43F5E)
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
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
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
                                color = MaterialTheme.colorScheme.onSurface,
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
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                    style = MaterialTheme.typography.titleSmall,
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
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.32f)),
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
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
) {
    var dropdownExpanded by remember { mutableStateOf(false) }
    val selectedAccount = accounts.firstOrNull { it.id == selectedAccountId } ?: accounts.firstOrNull()

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = rewardCategoryIcon(voucher.category),
                    contentDescription = null,
                    tint = rewardCategoryColor(voucher.category),
                    modifier = Modifier.size(24.dp),
                )
                Text("Xác nhận đổi quà", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = voucher.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = voucher.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Điểm cần đổi:")
                    Text(
                        "%,d ME-Points".format(voucher.pointsRequired),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD97706),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Điểm hiện có:")
                    Text("%,d ME-Points".format(userPoints), fontWeight = FontWeight.SemiBold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Điểm sau khi đổi:")
                    Text(
                        "%,d ME-Points".format(userPoints - voucher.pointsRequired),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                if (voucher.category == RewardCategory.CASHBACK) {
                    HorizontalDivider()
                    Text(
                        text = "Tài khoản nhận tiền hoàn:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )

                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = { dropdownExpanded = it },
                    ) {
                        OutlinedTextField(
                            value = selectedAccount?.let { "${it.accountNumber} (%,dđ)".format(it.balance) } ?: "Chọn tài khoản",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                        )
                        ExposedDropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false },
                        ) {
                            accounts.forEach { acc ->
                                DropdownMenuItem(
                                    text = { Text("${acc.accountNumber} (%,dđ)".format(acc.balance)) },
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
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) {
                Text("Hủy")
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
) {
    val clipboardManager = LocalClipboardManager.current
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("vi-VN"))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(voucher.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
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
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )

                // Giả lập Barcode hiển thị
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
                        // Thanh vạch Barcode mô phỏng
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            repeat(24) { i ->
                                val barWidth = if (i % 3 == 0) 4.dp else if (i % 2 == 0) 2.dp else 1.dp
                                Box(
                                    modifier = Modifier
                                        .width(barWidth)
                                        .height(44.dp)
                                        .background(Color.Black)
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
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sao chép mã ưu đãi")
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Trị giá:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("%,dđ".format(voucher.valueVnd), fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Hạn sử dụng:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(dateFormat.format(Date(voucher.expiresAt)), fontWeight = FontWeight.SemiBold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Trạng thái:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = if (voucher.status == VoucherStatus.ACTIVE) "Khả dụng" else "Đã dùng",
                        fontWeight = FontWeight.Bold,
                        color = if (voucher.status == VoucherStatus.ACTIVE) Color(0xFF16A34A) else Color(0xFF64748B),
                    )
                }
            }
        },
        confirmButton = {
            if (voucher.status == VoucherStatus.ACTIVE) {
                Button(onClick = onMarkUsed) {
                    Text("Đánh dấu đã dùng tại quầy")
                }
            } else {
                Button(onClick = onDismiss) {
                    Text("Đóng")
                }
            }
        },
        dismissButton = {
            if (voucher.status == VoucherStatus.ACTIVE) {
                TextButton(onClick = onDismiss) {
                    Text("Đóng")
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

private fun rewardCategoryColor(category: RewardCategory): Color = when (category) {
    RewardCategory.ALL -> Color(0xFF1E3A8A)
    RewardCategory.CASHBACK -> Color(0xFF0D9488) // Gentle Teal
    RewardCategory.FOOD_BEVERAGE -> Color(0xFFD97706)
    RewardCategory.SHOPPING -> Color(0xFFDB2777)
    RewardCategory.TRAVEL -> Color(0xFF2563EB)
    RewardCategory.TELCO -> Color(0xFF7C3AED)
}
