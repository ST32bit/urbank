package com.mebanking.app.ui.splitbill

import android.content.Intent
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mebanking.app.domain.model.SplitBillGroup
import com.mebanking.app.domain.model.SplitParticipant
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.theme.ForestPrimary
import com.mebanking.app.ui.theme.MintNeon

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
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Chia hóa đơn nhóm",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        )
                        Text(
                            text = "Tách tiền & Nhắc thanh toán bạn bè",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.onShowCreateDialog(true) },
                containerColor = ForestPrimary,
                contentColor = Color.White,
            ) {
                Text("+ Tạo bill", modifier = Modifier.padding(horizontal = 16.dp), fontWeight = FontWeight.Bold)
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 88.dp),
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
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("🧾", fontSize = 40.sp)
                            Text("Chưa có hóa đơn nhóm nào", fontWeight = FontWeight.Bold)
                            Text(
                                "Nhấn \"+ Tạo bill\" để chia tiền ăn uống, du lịch với bạn bè trong danh bạ.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF0B1228), Color(0xFF311B4F)),
                    )
                )
                .padding(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Tổng tiền bạn bè chưa hoàn trả",
                    color = MintNeon,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = CurrencyFormatter.formatVnd(pendingAmount),
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = if (activeCount > 0) "$activeCount hóa đơn đang chờ tất toán" else "Tất cả hóa đơn đã tất toán xong 🎉",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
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

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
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
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bill.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                    )
                    Text(
                        text = "Tổng bill: ${CurrencyFormatter.formatVnd(bill.totalAmountVnd)} • ${bill.paidCount}/${bill.participants.size} đã trả",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val statusBg = if (bill.isFullySettled) Color(0xFF10B981) else Color(0xFFF59E0B)
                val statusFg = if (bill.isFullySettled) Color(0xFF34D399) else Color(0xFFFBBF24)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusBg.copy(alpha = 0.14f),
                    border = BorderStroke(0.8.dp, statusBg.copy(alpha = 0.35f)),
                ) {
                    Text(
                        text = if (bill.isFullySettled) "Đã xong" else "Chờ thu",
                        color = statusFg,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                bill.participants.forEach { participant ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                            .clickable(enabled = !participant.isCurrentUser) {
                                onTogglePaid(participant.id)
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        val initial = participant.name.trim().split(" ").lastOrNull()?.take(1)?.uppercase() ?: "?"
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(ForestPrimary.copy(alpha = 0.16f))
                                .border(0.8.dp, MintNeon.copy(alpha = 0.35f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = initial,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MintNeon,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = participant.name,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                            )
                            Text(
                                text = CurrencyFormatter.formatVnd(participant.amountVnd),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        if (!participant.isCurrentUser && !participant.isPaid) {
                            Surface(
                                onClick = { onShareReminder(participant) },
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = "Nhắc trả",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = "Nhắc",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }

                        val paidBg = if (participant.isPaid) Color(0xFF10B981) else Color(0xFFEF4444)
                        val paidFg = if (participant.isPaid) Color(0xFF34D399) else Color(0xFFFCA5A5)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = paidBg.copy(alpha = 0.14f),
                            border = BorderStroke(0.8.dp, paidBg.copy(alpha = 0.35f)),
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
                                        modifier = Modifier.size(13.dp),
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                Surface(
                    onClick = onDelete,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Xóa hóa đơn",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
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
        title = {
            Text("Tạo hóa đơn chia tiền", fontWeight = FontWeight.Bold)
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
                    Text("Bao gồm tôi trong nhóm chia", fontSize = 13.sp)
                }

                Text(
                    text = "Chọn bạn bè từ Danh bạ thụ hưởng:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                    if (selected) ForestPrimary else MaterialTheme.colorScheme.outlineVariant,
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
                                Text(ben.nickname.ifBlank { ben.recipientName }, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text(ben.accountNumber, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = ForestPrimary),
            ) {
                Text("Chia đều ngay")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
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
