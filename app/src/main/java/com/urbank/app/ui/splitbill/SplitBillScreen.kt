package com.urbank.app.ui.splitbill

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.urbank.app.data.local.entity.TransactionEntity
import com.urbank.app.domain.model.SplitBillGroup
import com.urbank.app.domain.model.SplitMode
import com.urbank.app.domain.model.SplitParticipant
import com.urbank.app.domain.util.CurrencyFormatter
import com.urbank.app.ui.qr.VietQrImage
import com.urbank.app.ui.theme.ChampagneMetallicEnd
import com.urbank.app.ui.theme.ChampagneMetallicStart
import com.urbank.app.ui.theme.ChampagneRose
import com.urbank.app.ui.theme.CosmicActionBlue
import com.urbank.app.ui.theme.CosmicActionGradient
import com.urbank.app.ui.theme.CosmicAmberGold
import com.urbank.app.ui.theme.CosmicBorderSubtle
import com.urbank.app.ui.theme.CosmicCardElevated
import com.urbank.app.ui.theme.CosmicCardSolid
import com.urbank.app.ui.theme.CosmicCardSurface
import com.urbank.app.ui.theme.CosmicControlBg
import com.urbank.app.ui.theme.CosmicCrimsonAlert
import com.urbank.app.ui.theme.CosmicEmeraldBg
import com.urbank.app.ui.theme.CosmicEmeraldText
import com.urbank.app.ui.theme.CosmicNavBarSurface
import com.urbank.app.ui.theme.CosmicNebulaBackground
import com.urbank.app.ui.theme.CosmicTopBar
import com.urbank.app.ui.theme.IceMist
import com.urbank.app.ui.theme.NebulaSapphire
import com.urbank.app.ui.theme.PlatinumIce
import com.urbank.app.ui.theme.SapphireGlow
import com.urbank.app.ui.theme.SpaceNavyTop
import com.urbank.app.ui.theme.StellarCyan
import com.urbank.app.ui.theme.TextOnChampagne
import com.urbank.app.ui.theme.TextPrimaryDark
import com.urbank.app.ui.theme.TextSecondaryDark
import com.urbank.app.ui.theme.cosmicOutlinedTextFieldColors
import com.urbank.app.ui.theme.rememberIsDarkTheme

private val IceSlateBg = Color(0xFFF1F5F9)
private val IceBlueTint = Color(0xFFEFF6FF)
private val MidnightNavy = Color(0xFF0F172A)
private val RoyalNavy = Color(0xFF1E3A8A)
private val SapphireBlue = Color(0xFF2563EB)
private val CoolGray = Color(0xFF64748B)
private val CardBorder = Color(0xFFE2E8F0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitBillScreen(
    viewModel: SplitBillViewModel,
    onNavigateBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val isDark = rememberIsDarkTheme()

    Box(modifier = Modifier.fillMaxSize()) {
        if (isDark) {
            CosmicNebulaBackground()
        }

        Scaffold(
            topBar = {
                if (isDark) {
                    CosmicTopBar(
                        title = "Chia hóa đơn nhóm",
                        subtitle = "Tách tiền & Nhắc thanh toán bạn bè",
                        onBack = onNavigateBack,
                    )
                } else {
                    Column(modifier = Modifier.background(Color.White)) {
                        TopAppBar(
                            title = {
                                Column {
                                    Text(
                                        text = "Chia hóa đơn nhóm",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = MidnightNavy,
                                    )
                                    Text(
                                        text = "Tách tiền & Nhắc thanh toán bạn bè",
                                        fontSize = 12.sp,
                                        color = CoolGray,
                                    )
                                }
                            },
                            navigationIcon = {
                                IconButton(onClick = onNavigateBack) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Quay lại",
                                        tint = MidnightNavy,
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.White,
                            ),
                        )
                        HorizontalDivider(color = CardBorder, thickness = 0.8.dp)
                    }
                }
            },
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isDark) {
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, CosmicNavBarSurface.copy(alpha = 0.92f), CosmicNavBarSurface),
                                )
                            } else {
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, IceSlateBg.copy(alpha = 0.92f), IceSlateBg),
                                )
                            },
                        )
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isDark) {
                        Surface(
                            onClick = { viewModel.onShowCreateDialog(true) },
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(CosmicActionGradient),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Chia hóa đơn mới",
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = { viewModel.onShowCreateDialog(true) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalNavy,
                                contentColor = Color.White,
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .shadow(
                                    elevation = 10.dp,
                                    shape = RoundedCornerShape(50),
                                    ambientColor = RoyalNavy.copy(alpha = 0.28f),
                                    spotColor = RoyalNavy.copy(alpha = 0.28f),
                                ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Chia hóa đơn mới",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                    }
                }
            },
            containerColor = if (isDark) Color.Transparent else IceSlateBg,
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (isDark) {
                            Modifier
                        } else {
                            Modifier.background(
                                Brush.verticalGradient(
                                    listOf(IceSlateBg, IceBlueTint.copy(alpha = 0.55f), IceSlateBg),
                                ),
                            )
                        },
                    )
                    .padding(paddingValues),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item {
                        SplitBillSummaryBanner(
                            pendingAmount = uiState.totalPendingToCollectVnd,
                            activeCount = uiState.activeBillsCount,
                            isDark = isDark,
                        )
                    }

                    if (uiState.bills.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDark) CosmicCardSurface else Color.White,
                                ),
                                border = BorderStroke(
                                    if (isDark) 1.dp else 0.8.dp,
                                    if (isDark) CosmicBorderSubtle else CardBorder,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(
                                        if (isDark) {
                                            Modifier
                                        } else {
                                            Modifier.shadow(
                                                elevation = 8.dp,
                                                shape = RoundedCornerShape(20.dp),
                                                ambientColor = MidnightNavy.copy(alpha = 0.05f),
                                                spotColor = MidnightNavy.copy(alpha = 0.05f),
                                            )
                                        },
                                    ),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "Chưa có hóa đơn nhóm nào",
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) TextPrimaryDark else MidnightNavy,
                                    )
                                    Text(
                                        text = "Nhấn \"+ Chia hóa đơn mới\" bên dưới để tách tiền cùng bạn bè.",
                                        fontSize = 13.sp,
                                        color = if (isDark) TextSecondaryDark else CoolGray,
                                    )
                                }
                            }
                        }
                    } else {
                        items(uiState.bills, key = { it.id }) { bill ->
                            SplitBillGroupCard(
                                bill = bill,
                                onTogglePaid = { participantId ->
                                    viewModel.toggleParticipantPaid(bill.id, participantId)
                                },
                                onShareReminder = { participant ->
                                    val text = buildReminderText(bill, participant)
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Nhắc thanh toán: ${bill.title}")
                                        putExtra(Intent.EXTRA_TEXT, text)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Gửi nhắc thanh toán"))
                                },
                                onOpenParticipantQr = { participant ->
                                    viewModel.openParticipantQr(bill, participant)
                                },
                                onDelete = { viewModel.deleteBill(bill.id) },
                                isDark = isDark,
                            )
                        }
                    }
                }
            }
        }

        if (uiState.showCreateDialog) {
            CreateSplitBillDialog(
                uiState = uiState,
                onDismiss = { viewModel.onShowCreateDialog(false) },
                onTitleChanged = viewModel::onDraftTitleChanged,
                onAmountChanged = viewModel::onDraftAmountChanged,
                onPickTransaction = viewModel::onPickRecentTransaction,
                onSplitModeChanged = viewModel::onSplitModeChanged,
                onCustomAmountChanged = viewModel::onCustomAmountChanged,
                onToggleIncludeSelf = viewModel::onToggleIncludeSelf,
                onToggleBeneficiary = viewModel::onToggleBeneficiarySelection,
                onConfirm = viewModel::createSplitBill,
                isDark = isDark,
            )
        }

        uiState.activeQrRequest?.let { req ->
            SplitParticipantQrDialog(
                request = req,
                onDismiss = viewModel::dismissParticipantQr,
                isDark = isDark,
            )
        }
    }
}

@Composable
private fun SplitBillSummaryBanner(
    pendingAmount: Long,
    activeCount: Int,
    isDark: Boolean,
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        border = if (isDark) BorderStroke(1.dp, SapphireGlow.copy(alpha = 0.34f)) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isDark) {
                    Modifier
                } else {
                    Modifier.shadow(
                        elevation = 12.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = MidnightNavy.copy(alpha = 0.22f),
                        spotColor = MidnightNavy.copy(alpha = 0.22f),
                    )
                },
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = if (isDark) {
                            listOf(SpaceNavyTop, CosmicCardSolid, CosmicCardElevated)
                        } else {
                            listOf(MidnightNavy, RoyalNavy, Color(0xFF1D4ED8))
                        },
                    )
                ),
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val waveBrush = Brush.horizontalGradient(
                    colors = if (isDark) {
                        listOf(
                            Color.Transparent,
                            SapphireGlow.copy(alpha = 0.22f),
                            StellarCyan.copy(alpha = 0.14f),
                            Color.Transparent,
                        )
                    } else {
                        listOf(
                            Color.Transparent,
                            Color(0xFFFDE68A).copy(alpha = 0.16f),
                            Color.White.copy(alpha = 0.10f),
                            Color.Transparent,
                        )
                    },
                )
                for (i in 0..3) {
                    val yBase = h * (0.24f + i * 0.18f)
                    val wave = Path().apply {
                        moveTo(0f, yBase)
                        cubicTo(
                            w * 0.30f, yBase - h * 0.14f,
                            w * 0.68f, yBase + h * 0.15f,
                            w, yBase - h * 0.05f,
                        )
                    }
                    drawPath(
                        path = wave,
                        brush = waveBrush,
                        style = Stroke(width = 1.1.dp.toPx()),
                    )
                }
            }

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "TỔNG TIỀN CẦN THU",
                    color = if (isDark) IceMist else Color(0xFFBFDBFE),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                )
                Text(
                    text = CurrencyFormatter.formatVnd(pendingAmount),
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum",
                    ),
                )
                Text(
                    text = if (activeCount > 0) "$activeCount hóa đơn đang chờ tất toán" else "Tất cả hóa đơn đã tất toán xong",
                    color = if (isDark) TextSecondaryDark else Color.White.copy(alpha = 0.82f),
                    fontSize = 12.5.sp,
                )
            }
        }
    }
}

@Composable
private fun SplitBillGroupCard(
    bill: SplitBillGroup,
    onTogglePaid: (String) -> Unit,
    onShareReminder: (SplitParticipant) -> Unit,
    onOpenParticipantQr: (SplitParticipant) -> Unit,
    onDelete: () -> Unit,
    isDark: Boolean,
) {
    val progress = if (bill.totalAmountVnd > 0L) {
        (bill.totalSettledVnd.toFloat() / bill.totalAmountVnd.toFloat()).coerceIn(0f, 1f)
    } else 1f
    var showMenu by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) CosmicCardSurface else Color.White,
        ),
        border = BorderStroke(if (isDark) 1.dp else 0.8.dp, if (isDark) CosmicBorderSubtle else CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isDark) {
                    Modifier
                } else {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = MidnightNavy.copy(alpha = 0.05f),
                        spotColor = MidnightNavy.copy(alpha = 0.06f),
                    )
                },
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bill.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = if (isDark) TextPrimaryDark else MidnightNavy,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Tổng bill: ${CurrencyFormatter.formatVnd(bill.totalAmountVnd)} • ${bill.paidCount}/${bill.participants.size} đã trả",
                        style = TextStyle(
                            fontSize = 12.sp,
                            color = if (isDark) TextSecondaryDark else CoolGray,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val statusBg = when {
                        bill.isFullySettled && isDark -> CosmicEmeraldBg
                        bill.isFullySettled -> Color(0xFFECFDF5)
                        isDark -> CosmicControlBg
                        else -> Color(0xFFFDF8EE)
                    }
                    val statusBorder = when {
                        bill.isFullySettled && isDark -> CosmicEmeraldText.copy(alpha = 0.28f)
                        bill.isFullySettled -> Color(0xFFA7F3D0)
                        isDark -> SapphireGlow.copy(alpha = 0.28f)
                        else -> Color(0xFFF3E8D2)
                    }
                    val statusFg = when {
                        bill.isFullySettled && isDark -> CosmicEmeraldText
                        bill.isFullySettled -> Color(0xFF047857)
                        isDark -> IceMist
                        else -> Color(0xFF92400E)
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = statusBg,
                        border = BorderStroke(0.8.dp, statusBorder),
                    ) {
                        Text(
                            text = if (bill.isFullySettled) "Đã xong" else "Chờ thu",
                            color = statusFg,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }

                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.size(30.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreHoriz,
                                contentDescription = "Tùy chọn hóa đơn",
                                tint = if (isDark) TextSecondaryDark else CoolGray,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            containerColor = if (isDark) CosmicCardSolid else Color.White,
                        ) {
                            val delColor = if (isDark) CosmicCrimsonAlert else Color(0xFFDC2626)
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Xóa hóa đơn",
                                        color = delColor,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.5.sp,
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = null,
                                        tint = delColor,
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    onDelete()
                                },
                            )
                        }
                    }
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
            ) {
                val trackHeight = 6.dp.toPx()
                val topY = (size.height - trackHeight) / 2f
                val corner = CornerRadius(trackHeight / 2f, trackHeight / 2f)

                drawRoundRect(
                    color = if (isDark) CosmicControlBg else Color(0xFFE2E8F0),
                    topLeft = Offset(0f, topY),
                    size = Size(size.width, trackHeight),
                    cornerRadius = corner,
                )

                val fillWidth = (size.width * progress).coerceIn(0f, size.width)
                if (fillWidth > 0f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = if (isDark) {
                                listOf(Color(0xFF2563EB), SapphireGlow, StellarCyan)
                            } else {
                                listOf(RoyalNavy, SapphireBlue, Color(0xFF38BDF8))
                            },
                        ),
                        topLeft = Offset(0f, topY),
                        size = Size(fillWidth, trackHeight),
                        cornerRadius = corner,
                    )
                    val dotX = fillWidth.coerceIn(trackHeight / 2f, size.width - trackHeight / 2f)
                    drawCircle(
                        color = if (isDark) StellarCyan else Color(0xFF38BDF8),
                        radius = 4.5.dp.toPx(),
                        center = Offset(dotX, size.height / 2f),
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 2.dp.toPx(),
                        center = Offset(dotX, size.height / 2f),
                    )
                }
            }

            HorizontalDivider(color = if (isDark) CosmicBorderSubtle else CardBorder.copy(alpha = 0.7f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                bill.participants.forEach { participant ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isDark) CosmicControlBg else Color(0xFFF8FAFC))
                            .border(
                                0.6.dp,
                                if (isDark) CosmicBorderSubtle else CardBorder.copy(alpha = 0.7f),
                                RoundedCornerShape(14.dp),
                            )
                            .clickable(enabled = !participant.isCurrentUser) {
                                onTogglePaid(participant.id)
                            }
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        val initial = participant.name.trim().split(" ").lastOrNull()?.take(1)?.uppercase() ?: "?"
                        val avatarVisual = participantAvatarVisual(participant.isCurrentUser, isDark)
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .then(
                                    if (isDark) {
                                        Modifier
                                    } else {
                                        Modifier.shadow(
                                            elevation = 2.dp,
                                            shape = CircleShape,
                                            ambientColor = MidnightNavy.copy(alpha = 0.08f),
                                            spotColor = MidnightNavy.copy(alpha = 0.08f),
                                        )
                                    },
                                )
                                .clip(CircleShape)
                                .background(avatarVisual.fill)
                                .border(1.dp, avatarVisual.borderColor, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = initial,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = avatarVisual.letterColor,
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = participant.name,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                color = if (isDark) TextPrimaryDark else MidnightNavy,
                            )
                            Text(
                                text = CurrencyFormatter.formatVnd(participant.amountVnd),
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    color = if (isDark) IceMist else RoyalNavy,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                            )
                        }

                        if (!participant.isCurrentUser && !participant.isPaid) {
                            Surface(
                                onClick = { onOpenParticipantQr(participant) },
                                shape = RoundedCornerShape(50),
                                color = if (isDark) NebulaSapphire.copy(alpha = 0.25f) else IceBlueTint,
                                border = BorderStroke(
                                    0.8.dp,
                                    if (isDark) StellarCyan.copy(alpha = 0.45f) else RoyalNavy.copy(alpha = 0.35f),
                                ),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.QrCode2,
                                        contentDescription = "QR thu tiền",
                                        tint = if (isDark) StellarCyan else RoyalNavy,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = "QR",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) StellarCyan else RoyalNavy,
                                    )
                                }
                            }

                            Surface(
                                onClick = { onShareReminder(participant) },
                                shape = RoundedCornerShape(50),
                                color = if (isDark) CosmicCardSolid else IceBlueTint,
                                border = BorderStroke(
                                    0.8.dp,
                                    if (isDark) SapphireGlow.copy(alpha = 0.30f) else Color(0xFFBFDBFE),
                                ),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = "Nhắc trả",
                                        tint = if (isDark) IceMist else RoyalNavy,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = "Nhắc",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isDark) IceMist else RoyalNavy,
                                    )
                                }
                            }
                        }

                        val paidBg = when {
                            participant.isPaid && isDark -> CosmicEmeraldBg
                            participant.isPaid -> Color(0xFFECFDF5)
                            isDark -> Color(0xFF450A0A).copy(alpha = 0.55f)
                            else -> Color(0xFFFEF2F2)
                        }
                        val paidBorder = when {
                            participant.isPaid && isDark -> CosmicEmeraldText.copy(alpha = 0.28f)
                            participant.isPaid -> Color(0xFFA7F3D0)
                            isDark -> Color(0xFFF87171).copy(alpha = 0.32f)
                            else -> Color(0xFFFECACA)
                        }
                        val paidFg = when {
                            participant.isPaid && isDark -> CosmicEmeraldText
                            participant.isPaid -> Color(0xFF047857)
                            isDark -> Color(0xFFFCA5A5)
                            else -> Color(0xFFB91C1C)
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = paidBg,
                            border = BorderStroke(0.8.dp, paidBorder),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (participant.isPaid) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = paidFg,
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                                Text(
                                    text = if (participant.isPaid) "Đã trả" else "Chưa trả",
                                    color = paidFg,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class ParticipantAvatarVisual(
    val fill: Brush,
    val borderColor: Color,
    val letterColor: Color,
)

private fun participantAvatarVisual(isCurrentUser: Boolean, isDark: Boolean): ParticipantAvatarVisual = when {
    isDark && isCurrentUser -> ParticipantAvatarVisual(
        fill = Brush.linearGradient(listOf(Color(0xFF1E3A8A), Color(0xFF172554))),
        borderColor = StellarCyan.copy(alpha = 0.45f),
        letterColor = IceMist,
    )
    isDark -> ParticipantAvatarVisual(
        fill = Brush.linearGradient(listOf(CosmicCardElevated, CosmicControlBg)),
        borderColor = SapphireGlow.copy(alpha = 0.30f),
        letterColor = PlatinumIce,
    )
    isCurrentUser -> ParticipantAvatarVisual(
        fill = Brush.linearGradient(listOf(RoyalNavy, Color(0xFF1D4ED8))),
        borderColor = SapphireBlue.copy(alpha = 0.35f),
        letterColor = Color.White,
    )
    else -> ParticipantAvatarVisual(
        fill = Brush.linearGradient(listOf(IceBlueTint, Color(0xFFDBEAFE))),
        borderColor = Color(0xFF93C5FD).copy(alpha = 0.7f),
        letterColor = RoyalNavy,
    )
}

@Composable
private fun CreateSplitBillDialog(
    uiState: SplitBillUiState,
    onDismiss: () -> Unit,
    onTitleChanged: (String) -> Unit,
    onAmountChanged: (String) -> Unit,
    onPickTransaction: (TransactionEntity) -> Unit,
    onSplitModeChanged: (SplitMode) -> Unit,
    onCustomAmountChanged: (String, String) -> Unit,
    onToggleIncludeSelf: () -> Unit,
    onToggleBeneficiary: (String) -> Unit,
    onConfirm: () -> Unit,
    isDark: Boolean,
) {
    val primaryInk = if (isDark) TextPrimaryDark else MidnightNavy
    val secondaryInk = if (isDark) TextSecondaryDark else CoolGray

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CosmicCardSolid else Color.White,
        title = {
            Text(
                text = "Tạo hóa đơn chia tiền",
                fontWeight = FontWeight.Bold,
                color = primaryInk,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (uiState.recentExpenses.isNotEmpty()) {
                    Text(
                        text = "Chọn nhanh từ giao dịch gần đây:",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = secondaryInk,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.recentExpenses, key = { "recent-${it.id}" }) { tx ->
                            Surface(
                                onClick = { onPickTransaction(tx) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDark) CosmicControlBg else IceBlueTint,
                                border = BorderStroke(
                                    0.8.dp,
                                    if (isDark) SapphireGlow.copy(alpha = 0.3f) else Color(0xFFBFDBFE),
                                ),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                        contentDescription = null,
                                        tint = if (isDark) StellarCyan else RoyalNavy,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = "${(tx.note ?: "GD #${tx.id}").take(16)} · ${CurrencyFormatter.formatVnd(tx.amount)}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = primaryInk,
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = uiState.draftTitle,
                    onValueChange = onTitleChanged,
                    label = { Text("Tên hóa đơn (VD: Lẩu cuối tuần)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = if (isDark) cosmicOutlinedTextFieldColors() else androidx.compose.material3.OutlinedTextFieldDefaults.colors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = uiState.draftAmountInput,
                    onValueChange = onAmountChanged,
                    label = { Text("Tổng số tiền (VND)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = if (isDark) cosmicOutlinedTextFieldColors() else androidx.compose.material3.OutlinedTextFieldDefaults.colors(),
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SplitMode.entries.forEach { mode ->
                        val selected = uiState.draftSplitMode == mode
                        Surface(
                            onClick = { onSplitModeChanged(mode) },
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isDark && selected -> NebulaSapphire
                                isDark -> CosmicControlBg
                                selected -> RoyalNavy
                                else -> Color(0xFFF1F5F9)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (selected) (if (isDark) StellarCyan else RoyalNavy) else CardBorder,
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = mode.displayName,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) Color.White else secondaryInk,
                                )
                            }
                        }
                    }
                }

                val checkboxColors = if (isDark) {
                    CheckboxDefaults.colors(
                        checkedColor = ChampagneRose,
                        uncheckedColor = TextSecondaryDark,
                        checkmarkColor = TextOnChampagne,
                    )
                } else {
                    CheckboxDefaults.colors()
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onToggleIncludeSelf),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = uiState.includeSelf,
                        onCheckedChange = { onToggleIncludeSelf() },
                        colors = checkboxColors,
                    )
                    Text("Bao gồm tôi trong nhóm chia", fontSize = 13.sp, color = if (isDark) TextPrimaryDark else MidnightNavy)
                }

                Text(
                    text = "Chọn bạn bè từ Danh bạ thụ hưởng:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) TextSecondaryDark else CoolGray,
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    uiState.savedBeneficiaries.forEach { ben ->
                        val selected = ben.id in uiState.selectedParticipantIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isDark) CosmicControlBg else Color.Transparent)
                                .border(
                                    1.dp,
                                    when {
                                        isDark && selected -> SapphireGlow
                                        isDark -> CosmicBorderSubtle
                                        selected -> RoyalNavy
                                        else -> CardBorder
                                    },
                                    RoundedCornerShape(10.dp),
                                )
                                .clickable { onToggleBeneficiary(ben.id) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = selected,
                                onCheckedChange = { onToggleBeneficiary(ben.id) },
                                colors = checkboxColors,
                            )
                            val friendInitial = ben.nickname.ifBlank { ben.recipientName }
                                .trim().split(" ").lastOrNull()?.take(1)?.uppercase() ?: "?"
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(if (isDark) CosmicCardElevated else IceBlueTint)
                                    .border(
                                        0.8.dp,
                                        if (isDark) SapphireGlow.copy(alpha = 0.30f) else Color(0xFFBFDBFE),
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = friendInitial,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) PlatinumIce else RoyalNavy,
                                )
                            }
                            Spacer(Modifier.size(8.dp))
                            Column {
                                Text(
                                    text = ben.nickname.ifBlank { ben.recipientName },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isDark) TextPrimaryDark else MidnightNavy,
                                )
                                Text(
                                    text = ben.accountNumber,
                                    style = TextStyle(
                                        fontSize = 11.sp,
                                        color = if (isDark) TextSecondaryDark else CoolGray,
                                        fontFeatureSettings = "tnum",
                                    ),
                                )
                            }
                        }
                    }
                }

                if (uiState.draftSplitMode == SplitMode.CUSTOM || uiState.draftSplitMode == SplitMode.PERCENTAGE) {
                    HorizontalDivider(color = if (isDark) CosmicBorderSubtle else CardBorder)
                    val isPercentage = uiState.draftSplitMode == SplitMode.PERCENTAGE
                    val totalTarget = uiState.draftAmountInput.toLongOrNull() ?: 0L
                    val customEntries = buildList {
                        if (uiState.includeSelf) add("self" to "Tôi (Chủ chi)")
                        uiState.savedBeneficiaries.filter { it.id in uiState.selectedParticipantIds }
                            .forEach { ben -> add(ben.id to ben.nickname.ifBlank { ben.recipientName }) }
                    }
                    val allocatedSum = customEntries.sumOf { (id, _) ->
                        uiState.draftCustomAmounts[id]?.toLongOrNull() ?: 0L
                    }
                    Text(
                        text = if (isPercentage) {
                            "Phân bổ: $allocatedSum% / 100%"
                        } else {
                            "Phân bổ: ${CurrencyFormatter.formatVnd(allocatedSum)} / ${CurrencyFormatter.formatVnd(totalTarget)}"
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if ((isPercentage && allocatedSum == 100L) || (!isPercentage && allocatedSum == totalTarget && totalTarget > 0L)) {
                            if (isDark) CosmicEmeraldText else Color(0xFF059669)
                        } else {
                            if (isDark) ChampagneRose else RoyalNavy
                        },
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                    customEntries.forEach { (id, labelName) ->
                        OutlinedTextField(
                            value = uiState.draftCustomAmounts[id].orEmpty(),
                            onValueChange = { onCustomAmountChanged(id, it) },
                            label = { Text(if (isPercentage) "$labelName (%)" else "$labelName (₫)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            colors = if (isDark) cosmicOutlinedTextFieldColors() else androidx.compose.material3.OutlinedTextFieldDefaults.colors(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage,
                        color = if (isDark) CosmicCrimsonAlert else Color(0xFFDC2626),
                        fontSize = 12.sp,
                    )
                }
            }
        },
        confirmButton = {
            if (isDark) {
                Surface(
                    onClick = onConfirm,
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Transparent,
                ) {
                    Box(
                        modifier = Modifier
                            .background(Brush.horizontalGradient(listOf(ChampagneMetallicStart, ChampagneMetallicEnd)))
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                    ) {
                        Text(
                            text = if (uiState.draftSplitMode == SplitMode.CUSTOM) "Chia hóa đơn" else "Chia đều ngay",
                            color = TextOnChampagne,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            } else {
                Button(
                    onClick = onConfirm,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy),
                ) {
                    Text(
                        text = if (uiState.draftSplitMode == SplitMode.CUSTOM) "Chia hóa đơn" else "Chia đều ngay",
                        color = Color.White,
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = if (isDark) TextSecondaryDark else CoolGray)
            }
        },
    )
}

@Composable
private fun SplitParticipantQrDialog(
    request: SplitQrRequest,
    onDismiss: () -> Unit,
    isDark: Boolean,
) {
    val context = LocalContext.current
    val primaryInk = if (isDark) TextPrimaryDark else MidnightNavy
    val secondaryInk = if (isDark) TextSecondaryDark else CoolGray
    val shareLink = "https://urbank.vn/pay?acc=${request.receiveAccountNumber}&amt=${request.participant.amountVnd}&note=${request.billTitle.replace(" ", "+")}"

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CosmicCardSolid else Color.White,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Mã VietQR Thu Tiền",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = primaryInk,
                )
                Text(
                    text = "${request.participant.name} • ${CurrencyFormatter.formatVnd(request.participant.amountVnd)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) StellarCyan else RoyalNavy,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    modifier = Modifier.size(210.dp),
                ) {
                    VietQrImage(
                        payload = request.qrPayload,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                    )
                }
                Text(
                    text = "Tài khoản nhận: ${request.receiveAccountNumber} (UrBank)",
                    fontSize = 12.sp,
                    color = secondaryInk,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    androidx.compose.material3.OutlinedButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("Link thu tiền", shareLink))
                            Toast.makeText(context, "Đã sao chép link thanh toán nhanh", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Copy link", fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Chào ${request.participant.name}, bạn chuyển khoản ${CurrencyFormatter.formatVnd(request.participant.amountVnd)} cho hóa đơn \"${request.billTitle}\" qua TK UrBank ${request.receiveAccountNumber} hoặc link: $shareLink",
                                )
                            }
                            context.startActivity(Intent.createChooser(intent, "Gửi mã QR & Link thanh toán"))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isDark) NebulaSapphire else RoyalNavy),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.Share, null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Gửi nhắc", fontSize = 12.sp, color = Color.White)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng", color = primaryInk, fontWeight = FontWeight.Bold)
            }
        },
    )
}

private fun buildReminderText(bill: SplitBillGroup, participant: SplitParticipant): String {
    return buildString {
        appendLine("UrBank - Nhắc thanh toán hóa đơn nhóm")
        appendLine("Hóa đơn: ${bill.title}")
        appendLine("Thành viên: ${participant.name}")
        appendLine("Số tiền cần thanh toán: ${CurrencyFormatter.formatVnd(participant.amountVnd)}")
        append("Vui lòng chuyển khoản qua ứng dụng UrBank. Xin cảm ơn!")
    }
}
