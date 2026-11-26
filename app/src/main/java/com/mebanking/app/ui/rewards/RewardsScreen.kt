package com.mebanking.app.ui.rewards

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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
        topBar = {
            TopAppBar(
                title = { Text("ME-Rewards & Hội viên", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Thẻ Hội viên Thượng lưu
            MembershipCard(
                profile = uiState.profile,
                onViewBenefits = { viewModel.selectTab(RewardsTab.TIER_BENEFITS) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            )

            // Thanh Tabs điều hướng
            TabRow(
                selectedTabIndex = uiState.selectedTab.ordinal,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
            ) {
                RewardsTab.entries.forEach { tab ->
                    Tab(
                        selected = uiState.selectedTab == tab,
                        onClick = { viewModel.selectTab(tab) },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(tab.icon, fontSize = 14.sp)
                                Text(tab.label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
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
        LoyaltyTier.STANDARD -> Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF1E293B)))
        LoyaltyTier.SILVER -> Brush.linearGradient(listOf(Color(0xFF475569), Color(0xFF64748B), Color(0xFF94A3B8)))
        LoyaltyTier.GOLD -> Brush.linearGradient(listOf(Color(0xFFB45309), Color(0xFFD97706), Color(0xFFF59E0B)))
        LoyaltyTier.DIAMOND -> Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF0284C7)))
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
    ) {
        Box(
            modifier = Modifier
                .background(gradientBrush)
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "ME-REWARDS CLUB",
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text(profile.tier.badgeIcon, fontSize = 20.sp)
                            Text(
                                text = "Hội viên ${profile.tier.label}",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .clickable(onClick = onViewBenefits)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = "Đặc quyền 👑",
                            color = Color.White,
                            fontSize = 12.sp,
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
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                        )
                        Text(
                            text = "%,d".format(profile.pointsBalance),
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Tổng tích lũy: %,d".format(profile.totalPointsEarned),
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                        )
                        Text(
                            text = "Hệ số điểm: x${profile.tier.multiplier}",
                            color = Color(0xFFFDE047),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                profile.tier.nextTier?.let { next ->
                    Spacer(modifier = Modifier.height(14.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Lên hạng ${next.label} ${next.badgeIcon}",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 11.sp,
                            )
                            Text(
                                text = "Còn %,d điểm".format(profile.pointsToNextTier),
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { profile.tierProgressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = Color(0xFFFDE047),
                            trackColor = Color.White.copy(alpha = 0.3f),
                        )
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
        // Cuộn danh mục
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(RewardCategory.entries) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { onCategorySelect(category) },
                    label = {
                        Text("${category.icon} ${category.label}", fontSize = 12.sp)
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                )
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(voucher.brandIcon, fontSize = 26.sp)
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = voucher.brand,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = voucher.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = voucher.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )

                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "⭐ %,d điểm".format(voucher.pointsRequired),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFD97706),
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "• Trị giá %,dđ".format(voucher.originalValueVnd),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Button(
                onClick = onRedeem,
                enabled = canRedeem,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    text = if (canRedeem) "Đổi quà" else "Chưa đủ",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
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
                Text("🎫", fontSize = 48.sp)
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
                            Text(
                                text = "Xem mã 🔍",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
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
                            Text(tier.badgeIcon, fontSize = 24.sp)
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
                            Text(
                                "✓",
                                color = Color(0xFF16A34A),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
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
            Text(
                text = "Chưa có biến động điểm nào",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("vi-VN"))
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(transactions, key = { it.id }) { tx ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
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
                                .clip(CircleShape)
                                .background(
                                    if (tx.type == PointTransactionType.EARN) Color(0xFFDCFCE7) else Color(0xFFFEE2E2)
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (tx.type == PointTransactionType.EARN) "➕" else "➖",
                                fontSize = 16.sp,
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tx.description,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = dateFormat.format(Date(tx.timestamp)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Text(
                            text = if (tx.points > 0) "+%,d".format(tx.points) else "%,d".format(tx.points),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (tx.points > 0) Color(0xFF16A34A) else Color(0xFFDC2626),
                        )
                    }
                }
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
                Text(voucher.brandIcon, fontSize = 24.sp)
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
                    Text("📋 Sao chép mã ưu đãi")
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
