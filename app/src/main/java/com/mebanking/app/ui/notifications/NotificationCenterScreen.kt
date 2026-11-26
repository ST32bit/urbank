package com.mebanking.app.ui.notifications

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.model.BankNotification
import com.mebanking.app.domain.model.NotificationType
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.theme.ForestDark
import com.mebanking.app.ui.theme.ForestPrimary
import com.mebanking.app.ui.theme.MintNeon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationCenterScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NotificationViewModel = run {
        val app = LocalContext.current.applicationContext as MEbankingApplication
        viewModel(factory = app.container.viewModelFactory)
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissMessage()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Hộp Thư Thông Báo",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 18.sp,
                            )
                            if (uiState.unreadCount > 0) {
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFEF4444).copy(alpha = 0.2f),
                                    border = BorderStroke(0.8.dp, Color(0xFFFCA5A5).copy(alpha = 0.55f)),
                                ) {
                                    Text(
                                        text = "${uiState.unreadCount}",
                                        color = Color(0xFFFCA5A5),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = MintNeon,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "Real-time OTT Alert · Napas 24/7",
                                fontSize = 11.sp,
                                color = MintNeon,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Quay lại",
                            tint = Color.White,
                        )
                    }
                },
                actions = {
                    if (uiState.unreadCount > 0) {
                        Surface(
                            onClick = viewModel::markAllAsRead,
                            shape = RoundedCornerShape(50),
                            color = MintNeon.copy(alpha = 0.14f),
                            border = BorderStroke(0.8.dp, MintNeon.copy(alpha = 0.35f)),
                        ) {
                            Text(
                                text = "Đọc tất cả",
                                color = MintNeon,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                    if (uiState.notifications.any { it.isRead }) {
                        IconButton(onClick = viewModel::clearReadNotifications) {
                            Icon(
                                imageVector = Icons.Rounded.CleaningServices,
                                contentDescription = "Dọn tin đã đọc",
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0B1228),
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ForestDark),
        ) {
            // Category Filter Row
            FilterCategoryRow(
                selectedFilter = uiState.selectedFilter,
                onFilterSelected = viewModel::selectFilter,
                uiState = uiState,
            )

            // Simulator Quick Banner
            PushSimulatorBanner(
                onSimulate = viewModel::simulateRealtimePush,
            )

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = MintNeon)
                }
            } else if (uiState.filteredNotifications.isEmpty()) {
                EmptyNotificationState(selectedFilter = uiState.selectedFilter)
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(
                        items = uiState.filteredNotifications,
                        key = { "notif-${it.id}" },
                    ) { notification ->
                        LuxuryNotificationCard(
                            notification = notification,
                            onClick = { viewModel.openNotificationDetail(notification) },
                            onDelete = { viewModel.deleteNotification(notification.id) },
                        )
                    }
                }
            }
        }
    }

    // Modal Chi Tiết Thông Báo OTT Sang Trọng
    uiState.selectedNotification?.let { notification ->
        LuxuryNotificationDetailDialog(
            notification = notification,
            onDismiss = viewModel::dismissNotificationDetail,
            onCopy = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("MEbanking Notification", "${notification.title}\n${notification.message}")
                clipboard.setPrimaryClip(clip)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Đã sao chép nội dung thông báo vào bộ nhớ tạm!")
                }
            },
            onDelete = {
                viewModel.deleteNotification(notification.id)
            },
        )
    }
}

@Composable
private fun FilterCategoryRow(
    selectedFilter: NotificationFilter,
    onFilterSelected: (NotificationFilter) -> Unit,
    uiState: NotificationUiState,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        items(NotificationFilter.values()) { filter ->
            val isSelected = selectedFilter == filter
            val count = when (filter) {
                NotificationFilter.ALL -> uiState.countAll
                NotificationFilter.BALANCE -> uiState.countBalance
                NotificationFilter.PROMOTION -> uiState.countPromotion
                NotificationFilter.SECURITY -> uiState.countSecurity
            }

            Surface(
                onClick = { onFilterSelected(filter) },
                shape = RoundedCornerShape(50),
                color = if (isSelected) ForestPrimary.copy(alpha = 0.24f) else Color(0xFF131B3A),
                border = BorderStroke(
                    width = if (isSelected) 1.dp else 0.8.dp,
                    color = if (isSelected) MintNeon.copy(alpha = 0.65f) else Color(0xFF28305C),
                ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                ) {
                    Icon(
                        imageVector = filterCategoryIcon(filter),
                        contentDescription = null,
                        tint = if (isSelected) MintNeon else Color(0xFF94A3B8),
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = filter.label,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) Color.White else Color(0xFFCBD5E1),
                    )
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) MintNeon.copy(alpha = 0.2f) else Color(0xFF1E294E),
                    ) {
                        Text(
                            text = "$count",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) MintNeon else Color(0xFF94A3B8),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PushSimulatorBanner(
    onSimulate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF131B3A),
        ),
        border = BorderStroke(0.8.dp, ForestPrimary.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MintNeon.copy(alpha = 0.14f))
                    .border(0.8.dp, MintNeon.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = MintNeon,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Mô phỏng OTT Biến động",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Nhận thông báo giả lập tức thời",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Surface(
                onClick = onSimulate,
                shape = RoundedCornerShape(50),
                color = MintNeon.copy(alpha = 0.16f),
                border = BorderStroke(0.8.dp, MintNeon.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = MintNeon,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Mô phỏng",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MintNeon,
                    )
                }
            }
        }
    }
}

@Composable
private fun LuxuryNotificationCard(
    notification: BankNotification,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val timeFormatter = remember { SimpleDateFormat("HH:mm, dd/MM/yyyy", Locale.getDefault()) }
    val formattedTime = remember(notification.timestamp) { timeFormatter.format(Date(notification.timestamp)) }

    val isUnread = !notification.isRead
    val isIncome = (notification.amountChange ?: 0L) > 0
    val hasAmount = notification.amountChange != null

    val (iconBg, iconFg) = when (notification.type) {
        NotificationType.BALANCE_FLUCTUATION -> if (isIncome) Color(0xFF10B981) to Color(0xFF34D399) else Color(0xFFEF4444) to Color(0xFFFCA5A5)
        NotificationType.PROMOTION -> Color(0xFFF59E0B) to Color(0xFFFBBF24)
        NotificationType.SECURITY -> Color(0xFF6366F1) to Color(0xFFA5B4FC)
        NotificationType.SYSTEM -> Color(0xFF64748B) to Color(0xFFCBD5E1)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnread) Color(0xFF151E40) else Color(0xFF0F1631),
        ),
        border = BorderStroke(
            width = if (isUnread) 1.dp else 0.8.dp,
            color = if (isUnread) MintNeon.copy(alpha = 0.45f) else Color(0xFF252D54),
        ),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconBg.copy(alpha = 0.14f))
                    .border(0.8.dp, iconBg.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = notificationTypeIcon(notification.type, isIncome),
                    contentDescription = null,
                    tint = iconFg,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = notification.title,
                        fontWeight = if (isUnread) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isUnread) Color.White else Color(0xFFE2E8F0),
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isUnread) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MintNeon),
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(
                            text = formattedTime,
                            fontSize = 11.sp,
                            color = Color(0xFF94A3B8),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                if (hasAmount) {
                    Text(
                        text = (if (isIncome) "+" else "") + CurrencyFormatter.formatVnd(notification.amountChange),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = if (isIncome) Color(0xFF34D399) else Color(0xFFFCA5A5),
                    )
                    Spacer(Modifier.height(3.dp))
                }

                Text(
                    text = notification.message,
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 17.sp,
                )
            }
        }
    }
}

@Composable
private fun EmptyNotificationState(
    selectedFilter: NotificationFilter,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(ForestPrimary.copy(alpha = 0.16f))
                    .border(0.8.dp, MintNeon.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = filterCategoryIcon(selectedFilter),
                    contentDescription = null,
                    tint = MintNeon,
                    modifier = Modifier.size(34.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Không có thông báo nào",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Các biến động số dư tài chính và ưu đãi đặc quyền sẽ được cập nhật tức thì tại đây.",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                lineHeight = 18.sp,
            )
        }
    }
}

@Composable
private fun LuxuryNotificationDetailDialog(
    notification: BankNotification,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
) {
    val timeFormatter = remember { SimpleDateFormat("HH:mm:ss • dd/MM/yyyy", Locale.getDefault()) }
    val formattedTime = remember(notification.timestamp) { timeFormatter.format(Date(notification.timestamp)) }
    val isIncome = (notification.amountChange ?: 0L) > 0
    val refCode = remember(notification.id) { "FT${(notification.id % 1_000_000_000).toString().padStart(9, '0')}" }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ForestDark,
            border = BorderStroke(1.5.dp, MintNeon.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Category Icon Header
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    MintNeon.copy(alpha = 0.3f),
                                    ForestPrimary,
                                ),
                            ),
                        )
                        .border(1.5.dp, MintNeon, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = notificationTypeIcon(notification.type, isIncome),
                        contentDescription = null,
                        tint = MintNeon,
                        modifier = Modifier.size(28.dp),
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "CHI TIẾT THÔNG BÁO OTT",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MintNeon,
                    letterSpacing = 1.sp,
                )

                Text(
                    text = notification.title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(16.dp))

                // White / Light Certificate Container
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Amount Banner if any
                        if (notification.amountChange != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isIncome) Color(0xFFD1FAE5) else Color(0xFFFEE2E2))
                                    .padding(vertical = 12.dp, horizontal = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = if (isIncome) "SỐ TIỀN THỰC NHẬN" else "SỐ TIỀN THỰC CHI",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isIncome) Color(0xFF065F46) else Color(0xFF991B1B),
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = (if (isIncome) "+" else "") + CurrencyFormatter.formatVnd(notification.amountChange),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isIncome) Color(0xFF047857) else Color(0xFFDC2626),
                                )
                            }
                        }

                        DetailRow(label = "Mã tham chiếu OTT", value = refCode, isBold = true)
                        DetailRow(label = "Thời gian gửi", value = formattedTime)
                        DetailRow(label = "Phân loại", value = notification.type.label)
                        DetailRow(label = "Kênh truyền tin", value = "MEbanking Secure Push 24/7")

                        HorizontalDivider(color = Color(0xFFE2E8F0))

                        Text(
                            text = "Nội dung chi tiết:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF334155),
                        )

                        Text(
                            text = notification.message,
                            fontSize = 13.sp,
                            color = Color(0xFF1E293B),
                            lineHeight = 18.sp,
                        )

                        // Digital Certified Badge
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF0FDF4))
                                .border(1.dp, Color(0xFF86EFAC), RoundedCornerShape(8.dp))
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = Color(0xFF166534),
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "BẢO CHỨNG SỐ THỰC THỜI • DIGITAL OTT",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF166534),
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onCopy,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MintNeon),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MintNeon,
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                            )
                            Text("Sao chép", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedButton(
                        onClick = onDelete,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFEF4444)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFFEF4444),
                        ),
                        modifier = Modifier.weight(0.8f),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                            )
                            Text("Xóa", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MintNeon,
                            contentColor = ForestDark,
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Đóng", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    isBold: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color(0xFF64748B),
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
            color = Color(0xFF0F172A),
        )
    }
}


private fun filterCategoryIcon(filter: NotificationFilter): ImageVector = when (filter) {
    NotificationFilter.ALL -> Icons.Rounded.Notifications
    NotificationFilter.BALANCE -> Icons.Rounded.SwapVert
    NotificationFilter.PROMOTION -> Icons.Rounded.CardGiftcard
    NotificationFilter.SECURITY -> Icons.Rounded.Shield
}

private fun notificationTypeIcon(type: NotificationType, isIncome: Boolean): ImageVector = when (type) {
    NotificationType.BALANCE_FLUCTUATION -> if (isIncome) Icons.Rounded.SouthWest else Icons.Rounded.NorthEast
    NotificationType.PROMOTION -> Icons.Rounded.CardGiftcard
    NotificationType.SECURITY -> Icons.Rounded.Shield
    NotificationType.SYSTEM -> Icons.Rounded.Campaign
}
