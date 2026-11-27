package com.mebanking.app.ui.notifications

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.model.BankNotification
import com.mebanking.app.domain.model.NotificationType
import com.mebanking.app.domain.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

// MEbanking Luxury Light-Mode Design Tokens
private val MidnightNavy = Color(0xFF0F172A)
private val RoyalBlue = Color(0xFF1E3A8A)
private val VibrantBlue = Color(0xFF2563EB)
private val EmeraldGreen = Color(0xFF059669)
private val EmeraldTint = Color(0xFFECFDF5)
private val ChampagneGold = Color(0xFFD97706)
private val GoldTint = Color(0xFFFEF3C7)
private val GoldLight = Color(0xFFFCD34D)
private val IndigoAlert = Color(0xFF4F46E5)
private val IndigoTint = Color(0xFFEEF2FF)
private val IceSlateBg = Color(0xFFF1F5F9)
private val GuillocheLine = Color(0xFFE2E8F0)
private val CoolGray = Color(0xFF64748B)
private val BodySlate = Color(0xFF475569)
private val UnreadRed = Color(0xFFDC2626)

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
        containerColor = IceSlateBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            NotificationsTopBar(
                unreadCount = uiState.unreadCount,
                hasReadNotifications = uiState.notifications.any { it.isRead },
                onBack = onBack,
                onMarkAllAsRead = viewModel::markAllAsRead,
                onClearRead = viewModel::clearReadNotifications,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(IceSlateBg),
        ) {
            // Subtle Guilloche Security Waves in background
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                for (i in 0..7) {
                    val yBase = h * (0.08f + i * 0.12f)
                    val wave = Path().apply {
                        moveTo(0f, yBase)
                        cubicTo(
                            w * 0.28f, yBase - 32.dp.toPx(),
                            w * 0.72f, yBase + 32.dp.toPx(),
                            w, yBase - 12.dp.toPx(),
                        )
                    }
                    drawPath(
                        path = wave,
                        color = GuillocheLine.copy(alpha = 0.5f),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
            }

            Column(modifier = Modifier.fillMaxSize()) {
                NotificationFilterRow(
                    selectedFilter = uiState.selectedFilter,
                    onFilterSelected = viewModel::selectFilter,
                    uiState = uiState,
                )

                OttSimulatorBanner(
                    onSimulate = viewModel::simulateRealtimePush,
                )

                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = RoyalBlue)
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
                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { value ->
                                    if (value == SwipeToDismissBoxValue.EndToStart ||
                                        value == SwipeToDismissBoxValue.StartToEnd
                                    ) {
                                        viewModel.deleteNotification(notification.id)
                                        true
                                    } else {
                                        false
                                    }
                                },
                            )
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn() + slideInVertically { -it / 3 },
                                exit = fadeOut(),
                            ) {
                                SwipeToDismissBox(
                                    state = dismissState,
                                    backgroundContent = {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(18.dp))
                                                .background(Color(0xFFFEE2E2))
                                                .padding(horizontal = 20.dp),
                                            contentAlignment = Alignment.CenterEnd,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Xóa",
                                                tint = UnreadRed,
                                            )
                                        }
                                    },
                                ) {
                                    NotificationItemCard(
                                        notification = notification,
                                        onClick = { viewModel.openNotificationDetail(notification) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ModalBottomSheet chi tiết thông báo
    uiState.selectedNotification?.let { notification ->
        NotificationDetailBottomSheet(
            notification = notification,
            onDismiss = viewModel::dismissNotificationDetail,
            onCopy = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("MEbanking Notification", "${notification.title}\n${notification.message}")
                clipboard.setPrimaryClip(clip)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Đã sao chép nội dung thông báo!")
                }
            },
            onDelete = {
                viewModel.deleteNotification(notification.id)
            },
        )
    }
}

@Composable
private fun NotificationsTopBar(
    unreadCount: Int,
    hasReadNotifications: Boolean,
    onBack: () -> Unit,
    onMarkAllAsRead: () -> Unit,
    onClearRead: () -> Unit,
) {
    Surface(
        color = MidnightNavy,
        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = Color.White,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = "Hộp Thư Thông Báo",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (unreadCount > 0) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = UnreadRed,
                    ) {
                        Text(
                            text = "$unreadCount",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            if (unreadCount > 0) {
                Surface(
                    onClick = onMarkAllAsRead,
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                ) {
                    Text(
                        text = "Đọc tất cả",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    )
                }
            }

            if (hasReadNotifications) {
                IconButton(onClick = onClearRead) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteSweep,
                        contentDescription = "Xóa tin đã đọc",
                        tint = Color.White,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationFilterRow(
    selectedFilter: NotificationFilter,
    onFilterSelected: (NotificationFilter) -> Unit,
    uiState: NotificationUiState,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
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
                color = if (isSelected) MidnightNavy else Color.White,
                border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFCBD5E1)),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                ) {
                    Icon(
                        imageVector = filterCategoryIcon(filter),
                        contentDescription = null,
                        tint = if (isSelected) Color.White else BodySlate,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = filter.label,
                        fontSize = 12.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else BodySlate,
                    )
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) Color.White.copy(alpha = 0.18f) else IceSlateBg,
                    ) {
                        Text(
                            text = "$count",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else BodySlate,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OttSimulatorBanner(
    onSimulate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(MidnightNavy, RoyalBlue)
                )
            )
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = GoldLight,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Mô phỏng OTT Biến động",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Nhận thông báo giả lập tức thời",
                    fontSize = 11.sp,
                    color = Color(0xFFCBD5E1),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Surface(
                onClick = onSimulate,
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF59E0B),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = MidnightNavy,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Mô phỏng",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MidnightNavy,
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationItemCard(
    notification: BankNotification,
    onClick: () -> Unit,
) {
    val isUnread = !notification.isRead
    val visual = resolveNotificationVisual(notification)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, GuillocheLine),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 3.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = MidnightNavy.copy(alpha = 0.05f),
                spotColor = MidnightNavy.copy(alpha = 0.05f),
            )
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            if (isUnread) {
                Box(
                    modifier = Modifier
                        .width(3.5.dp)
                        .fillMaxHeight()
                        .background(RoyalBlue),
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(visual.bgColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = null,
                        tint = visual.iconColor,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    // Row 1: Title + Unread Dot + Timestamp
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = notification.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MidnightNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            if (isUnread) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(VibrantBlue),
                                )
                            }
                            Text(
                                text = formatNotifTime(notification.timestamp),
                                fontSize = 11.sp,
                                color = CoolGray,
                            )
                        }
                    }

                    // Row 2: Amount (if balance fluctuation)
                    notification.amountChange?.let { amt ->
                        Spacer(Modifier.height(4.dp))
                        val isPositive = amt > 0L
                        val sign = if (isPositive) "+" else "-"
                        Text(
                            text = "$sign${CurrencyFormatter.formatVnd(kotlin.math.abs(amt))}",
                            style = TextStyle(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isPositive) EmeraldGreen else MidnightNavy,
                                fontFeatureSettings = "tnum",
                            ),
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    // Row 3: 2-line body text
                    Text(
                        text = notification.message,
                        fontSize = 13.sp,
                        color = BodySlate,
                        lineHeight = 18.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyNotificationState(selectedFilter: NotificationFilter) {
    val label = when (selectedFilter) {
        NotificationFilter.ALL -> "Hộp thư thông báo đang trống"
        NotificationFilter.BALANCE -> "Chưa có biến động số dư nào"
        NotificationFilter.PROMOTION -> "Chưa có thông báo khuyến mãi"
        NotificationFilter.SECURITY -> "Chưa có cảnh báo bảo mật nào"
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = null,
                    tint = RoyalBlue,
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MidnightNavy,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Các thông báo biến động giao dịch hoặc ưu đãi sẽ hiển thị tại đây.",
                fontSize = 13.sp,
                color = CoolGray,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotificationDetailBottomSheet(
    notification: BankNotification,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
) {
    val visual = resolveNotificationVisual(notification)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(visual.bgColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = null,
                    tint = visual.iconColor,
                    modifier = Modifier.size(28.dp),
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = notification.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MidnightNavy,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = formatNotifTime(notification.timestamp),
                fontSize = 12.sp,
                color = CoolGray,
            )

            notification.amountChange?.let { amt ->
                Spacer(Modifier.height(14.dp))
                val isPositive = amt > 0L
                val sign = if (isPositive) "+" else "-"
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isPositive) EmeraldTint else IceSlateBg,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "$sign${CurrencyFormatter.formatVnd(kotlin.math.abs(amt))}",
                        style = TextStyle(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isPositive) EmeraldGreen else MidnightNavy,
                            fontFeatureSettings = "tnum",
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 12.dp),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, GuillocheLine),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = notification.message,
                    fontSize = 13.5.sp,
                    color = BodySlate,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(14.dp),
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = RoyalBlue,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "Xác thực bởi MEbanking OTT Security",
                    fontSize = 11.5.sp,
                    color = CoolGray,
                    fontWeight = FontWeight.Medium,
                )
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onCopy,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = MidnightNavy, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Sao chép", color = MidnightNavy, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFFECACA)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color(0xFFFEF2F2),
                        contentColor = UnreadRed,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = UnreadRed, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Xóa tin", color = UnreadRed, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlue,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text("Đóng", fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Color.White)
            }
        }
    }
}

private data class NotificationVisual(
    val icon: ImageVector,
    val iconColor: Color,
    val bgColor: Color,
)

private fun resolveNotificationVisual(notification: BankNotification): NotificationVisual {
    return when (notification.type) {
        NotificationType.BALANCE_FLUCTUATION -> {
            val isPositive = (notification.amountChange ?: 0L) >= 0L
            if (isPositive) {
                NotificationVisual(Icons.Rounded.SouthWest, EmeraldGreen, EmeraldTint)
            } else {
                NotificationVisual(Icons.Rounded.NorthEast, BodySlate, IceSlateBg)
            }
        }
        NotificationType.PROMOTION -> {
            NotificationVisual(Icons.Rounded.CardGiftcard, ChampagneGold, GoldTint)
        }
        NotificationType.SECURITY -> {
            NotificationVisual(Icons.Rounded.Shield, IndigoAlert, IndigoTint)
        }
        NotificationType.SYSTEM -> {
            NotificationVisual(Icons.Rounded.Notifications, RoyalBlue, Color(0xFFEFF6FF))
        }
    }
}

private fun filterCategoryIcon(filter: NotificationFilter): ImageVector = when (filter) {
    NotificationFilter.ALL -> Icons.Rounded.Notifications
    NotificationFilter.BALANCE -> Icons.Rounded.SwapVert
    NotificationFilter.PROMOTION -> Icons.Rounded.CardGiftcard
    NotificationFilter.SECURITY -> Icons.Rounded.Shield
}

private fun formatNotifTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm, dd/MM/yyyy", Locale.forLanguageTag("vi-VN"))
    return sdf.format(Date(timestamp))
}
