package com.mebanking.app.ui.splitbill

import android.content.Intent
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mebanking.app.domain.model.SplitBillGroup
import com.mebanking.app.domain.model.SplitParticipant
import com.mebanking.app.domain.util.CurrencyFormatter

// Light-First Luxury Layering Palette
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

    Scaffold(
        topBar = {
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
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, IceSlateBg.copy(alpha = 0.92f), IceSlateBg)
                        )
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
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
        },
        containerColor = IceSlateBg,
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(IceSlateBg, IceBlueTint.copy(alpha = 0.55f), IceSlateBg)
                    )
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
                    )
                }

                if (uiState.bills.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(0.8.dp, CardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(
                                    elevation = 8.dp,
                                    shape = RoundedCornerShape(20.dp),
                                    ambientColor = MidnightNavy.copy(alpha = 0.05f),
                                    spotColor = MidnightNavy.copy(alpha = 0.05f),
                                ),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text("Chưa có hóa đơn nhóm nào", fontWeight = FontWeight.Bold, color = MidnightNavy)
                                Text(
                                    "Nhấn \"+ Chia hóa đơn mới\" bên dưới để tách tiền cùng bạn bè.",
                                    fontSize = 13.sp,
                                    color = CoolGray,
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
                            onDelete = { viewModel.deleteBill(bill.id) },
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
            onToggleIncludeSelf = viewModel::onToggleIncludeSelf,
            onToggleBeneficiary = viewModel::onToggleBeneficiarySelection,
            onConfirm = viewModel::createSplitBill,
        )
    }
}

@Composable
private fun SplitBillSummaryBanner(
    pendingAmount: Long,
    activeCount: Int,
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = MidnightNavy.copy(alpha = 0.22f),
                spotColor = MidnightNavy.copy(alpha = 0.22f),
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(MidnightNavy, RoyalNavy, Color(0xFF1D4ED8)),
                    )
                ),
        ) {
            // Subtle metallic security wave pattern
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val waveBrush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFFFDE68A).copy(alpha = 0.16f),
                        Color.White.copy(alpha = 0.10f),
                        Color.Transparent,
                    )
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
                    color = Color(0xFFBFDBFE),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                )
                Text(
                    text = CurrencyFormatter.formatVnd(pendingAmount),
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = if (activeCount > 0) "$activeCount hóa đơn đang chờ tất toán" else "Tất cả hóa đơn đã tất toán xong",
                    color = Color.White.copy(alpha = 0.82f),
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
    onDelete: () -> Unit,
) {
    val progress = if (bill.totalAmountVnd > 0L) {
        (bill.totalSettledVnd.toFloat() / bill.totalAmountVnd.toFloat()).coerceIn(0f, 1f)
    } else 1f
    var showMenu by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(0.8.dp, CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = MidnightNavy.copy(alpha = 0.05f),
                spotColor = MidnightNavy.copy(alpha = 0.06f),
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
                        color = MidnightNavy,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Tổng bill: ${CurrencyFormatter.formatVnd(bill.totalAmountVnd)} • ${bill.paidCount}/${bill.participants.size} đã trả",
                        fontSize = 12.sp,
                        color = CoolGray,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val statusBg = if (bill.isFullySettled) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                    val statusFg = if (bill.isFullySettled) Color(0xFF15803D) else Color(0xFFB45309)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = statusBg,
                    ) {
                        Text(
                            text = if (bill.isFullySettled) "Đã xong" else "Chờ thu",
                            color = statusFg,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }

                    // Compact 3-dot overflow menu replacing bulky bottom Delete button
                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.size(30.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreHoriz,
                                contentDescription = "Tùy chọn hóa đơn",
                                tint = CoolGray,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            containerColor = Color.White,
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Xóa hóa đơn",
                                        color = Color(0xFFDC2626),
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.5.sp,
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = null,
                                        tint = Color(0xFFDC2626),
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

            // Sleek 6dp Gradient Progress Bar with end-cap dot
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
            ) {
                val trackHeight = 6.dp.toPx()
                val topY = (size.height - trackHeight) / 2f
                val corner = CornerRadius(trackHeight / 2f, trackHeight / 2f)

                drawRoundRect(
                    color = Color(0xFFE2E8F0),
                    topLeft = Offset(0f, topY),
                    size = Size(size.width, trackHeight),
                    cornerRadius = corner,
                )

                val fillWidth = (size.width * progress).coerceIn(0f, size.width)
                if (fillWidth > 0f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(RoyalNavy, SapphireBlue, Color(0xFF38BDF8))
                        ),
                        topLeft = Offset(0f, topY),
                        size = Size(fillWidth, trackHeight),
                        cornerRadius = corner,
                    )
                    // Small crisp marker dot at the end of progress
                    val dotX = fillWidth.coerceIn(trackHeight / 2f, size.width - trackHeight / 2f)
                    drawCircle(
                        color = Color(0xFF38BDF8),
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

            HorizontalDivider(color = CardBorder.copy(alpha = 0.7f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                bill.participants.forEach { participant ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFF8FAFC))
                            .border(0.6.dp, CardBorder.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                            .clickable(enabled = !participant.isCurrentUser) {
                                onTogglePaid(participant.id)
                            }
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        val initial = participant.name.trim().split(" ").lastOrNull()?.take(1)?.uppercase() ?: "?"
                        val avatarGrad = participantAvatarGradient(initial)
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .shadow(
                                    elevation = 3.dp,
                                    shape = CircleShape,
                                    ambientColor = MidnightNavy.copy(alpha = 0.12f),
                                    spotColor = MidnightNavy.copy(alpha = 0.12f),
                                )
                                .clip(CircleShape)
                                .background(avatarGrad)
                                .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = initial,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = participant.name,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                color = MidnightNavy,
                            )
                            Text(
                                text = CurrencyFormatter.formatVnd(participant.amountVnd),
                                fontSize = 12.sp,
                                color = RoyalNavy,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        if (!participant.isCurrentUser && !participant.isPaid) {
                            Surface(
                                onClick = { onShareReminder(participant) },
                                shape = RoundedCornerShape(50),
                                color = IceBlueTint,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = "Nhắc trả",
                                        tint = RoyalNavy,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = "Nhắc",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = RoyalNavy,
                                    )
                                }
                            }
                        }

                        val paidBg = if (participant.isPaid) Color(0xFFDCFCE7) else Color(0xFFFEE2E2)
                        val paidFg = if (participant.isPaid) Color(0xFF15803D) else Color(0xFFDC2626)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = paidBg,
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

private fun participantAvatarGradient(initial: String): Brush {
    val palettes = listOf(
        listOf(Color(0xFF2563EB), Color(0xFF1E3A8A)),
        listOf(Color(0xFF0D9488), Color(0xFF0F766E)),
        listOf(Color(0xFF7C3AED), Color(0xFF5B21B6)),
        listOf(Color(0xFFD97706), Color(0xFFB45309)),
        listOf(Color(0xFF0284C7), Color(0xFF0369A1)),
    )
    val idx = (initial.firstOrNull()?.code ?: 0) % palettes.size
    return Brush.linearGradient(palettes[idx])
}

@Composable
private fun CreateSplitBillDialog(
    uiState: SplitBillUiState,
    onDismiss: () -> Unit,
    onTitleChanged: (String) -> Unit,
    onAmountChanged: (String) -> Unit,
    onToggleIncludeSelf: () -> Unit,
    onToggleBeneficiary: (String) -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text("Tạo hóa đơn chia tiền", fontWeight = FontWeight.Bold, color = MidnightNavy)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = uiState.draftTitle,
                    onValueChange = onTitleChanged,
                    label = { Text("Tên hóa đơn (VD: Lẩu cuối tuần)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = uiState.draftAmountInput,
                    onValueChange = onAmountChanged,
                    label = { Text("Tổng số tiền (VND)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onToggleIncludeSelf),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = uiState.includeSelf,
                        onCheckedChange = { onToggleIncludeSelf() },
                    )
                    Text("Bao gồm tôi trong nhóm chia", fontSize = 13.sp, color = MidnightNavy)
                }

                Text(
                    text = "Chọn bạn bè từ Danh bạ thụ hưởng:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CoolGray,
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    uiState.savedBeneficiaries.forEach { ben ->
                        val selected = ben.id in uiState.selectedParticipantIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    1.dp,
                                    if (selected) RoyalNavy else CardBorder,
                                    RoundedCornerShape(10.dp),
                                )
                                .clickable { onToggleBeneficiary(ben.id) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = selected,
                                onCheckedChange = { onToggleBeneficiary(ben.id) },
                            )
                            Text(ben.avatarEmoji, fontSize = 16.sp)
                            Spacer(Modifier.size(8.dp))
                            Column {
                                Text(ben.nickname.ifBlank { ben.recipientName }, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MidnightNavy)
                                Text(ben.accountNumber, fontSize = 11.sp, color = CoolGray)
                            }
                        }
                    }
                }

                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage,
                        color = Color(0xFFDC2626),
                        fontSize = 12.sp,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy),
            ) {
                Text("Chia đều ngay", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = CoolGray)
            }
        },
    )
}

private fun buildReminderText(bill: SplitBillGroup, participant: SplitParticipant): String {
    return buildString {
        appendLine("ME Banking - Nhắc thanh toán hóa đơn nhóm")
        appendLine("Hóa đơn: ${bill.title}")
        appendLine("Thành viên: ${participant.name}")
        appendLine("Số tiền cần thanh toán: ${CurrencyFormatter.formatVnd(participant.amountVnd)}")
        append("Vui lòng chuyển khoản qua ứng dụng ME Banking. Xin cảm ơn!")
    }
}
