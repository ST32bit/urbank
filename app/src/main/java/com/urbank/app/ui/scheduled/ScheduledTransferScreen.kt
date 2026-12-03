package com.urbank.app.ui.scheduled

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ScheduleSend
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.urbank.app.domain.model.RecurrenceFrequency
import com.urbank.app.domain.model.ScheduledTransfer
import com.urbank.app.domain.util.CurrencyFormatter
import com.urbank.app.ui.theme.CosmicCardSolid
import com.urbank.app.ui.theme.CosmicControlBg
import com.urbank.app.ui.theme.CosmicCrimsonAlert
import com.urbank.app.ui.theme.CosmicFilterChip
import com.urbank.app.ui.theme.CosmicIconSquircle
import com.urbank.app.ui.theme.CosmicTopBar
import com.urbank.app.ui.theme.ForestPrimary
import com.urbank.app.ui.theme.HairlineBorderSelected
import com.urbank.app.ui.theme.IceMist
import com.urbank.app.ui.theme.IncomeEmerald
import com.urbank.app.ui.theme.NebulaAccentGradient
import com.urbank.app.ui.theme.PlatinumIce
import com.urbank.app.ui.theme.SapphireGlow
import com.urbank.app.ui.theme.TextPrimary
import com.urbank.app.ui.theme.TextSecondary
import com.urbank.app.ui.theme.UniverseGlassCard
import com.urbank.app.ui.theme.UniverseScaffold
import com.urbank.app.ui.theme.cosmicOutlinedTextFieldColors
import com.urbank.app.ui.theme.cosmicSwitchColors
import com.urbank.app.ui.theme.rememberIsDarkTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduledTransferScreen(
    viewModel: ScheduledTransferViewModel,
    onNavigateBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val isDark = rememberIsDarkTheme()

    LaunchedEffect(uiState.successMessage) {
        val msg = uiState.successMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSuccessMessage()
    }

    val listContent: @Composable (PaddingValues) -> Unit = { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                ScheduledSummaryBanner(
                    activeCount = uiState.activeCount,
                    monthlyCommitment = uiState.totalMonthlyCommitmentVnd,
                    isDark = isDark,
                )
            }

            if (uiState.schedules.isEmpty()) {
                item {
                    EmptyScheduleState(isDark = isDark)
                }
            } else {
                items(uiState.schedules, key = { it.id }) { schedule ->
                    ScheduledTransferCard(
                        schedule = schedule,
                        isDark = isDark,
                        onToggleActive = { viewModel.toggleScheduleActive(schedule.id) },
                        onRunNow = { viewModel.runNow(schedule.id) },
                        onEdit = { viewModel.onEditSchedule(schedule) },
                        onDelete = { viewModel.deleteSchedule(schedule.id) },
                    )
                }
            }
        }
    }

    if (isDark) {
        UniverseScaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                CosmicTopBar(
                    title = "Chuyển tiền định kỳ",
                    subtitle = "Tự động hóa thanh toán hàng tuần / tháng",
                    onBack = onNavigateBack,
                    actions = {
                        Surface(
                            onClick = { viewModel.onShowCreateDialog(true) },
                            shape = RoundedCornerShape(50),
                            color = CosmicControlBg,
                            border = BorderStroke(1.dp, SapphireGlow.copy(alpha = 0.45f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = IceMist,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "Lập lịch",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = IceMist,
                                )
                            }
                        }
                    },
                )
            },
            content = listContent,
        )
    } else {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Chuyển tiền định kỳ",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                            )
                            Text(
                                text = "Tự động hóa thanh toán hàng tuần / tháng",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Quay lại",
                            )
                        }
                    },
                    actions = {
                        Surface(
                            onClick = { viewModel.onShowCreateDialog(true) },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier.padding(end = 12.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "Lập lịch",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                )
            },
            containerColor = MaterialTheme.colorScheme.background,
            content = listContent,
        )
    }

    if (uiState.showCreateDialog) {
        CreateScheduledTransferDialog(
            uiState = uiState,
            isDark = isDark,
            onDismiss = { viewModel.onShowCreateDialog(false) },
            onTitleChanged = viewModel::onDraftTitleChanged,
            onAccountChanged = viewModel::onDraftAccountChanged,
            onRecipientNameChanged = viewModel::onDraftRecipientNameChanged,
            onAmountChanged = viewModel::onDraftAmountChanged,
            onFrequencySelected = viewModel::onDraftFrequencySelected,
            onSelectSourceAccount = viewModel::onSelectSourceAccount,
            onSelectBeneficiary = viewModel::onSelectBeneficiaryForDraft,
            onConfirm = viewModel::createSchedule,
        )
    }
}

@Composable
private fun EmptyScheduleState(isDark: Boolean) {
    val content: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (isDark) {
                CosmicIconSquircle(
                    icon = Icons.AutoMirrored.Rounded.ScheduleSend,
                    size = 64.dp,
                    iconSize = 28.dp,
                    tint = PlatinumIce,
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                        .border(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ScheduleSend,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Text(
                text = "Chưa có lịch chuyển tiền nào",
                fontWeight = FontWeight.Bold,
                color = if (isDark) TextPrimary else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Nhấn \"+ Lập lịch\" để thiết lập chuyển khoản tự động cho tiền nhà, học phí hoặc gửi gia đình.",
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                color = if (isDark) TextSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (isDark) {
        UniverseGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
            content()
        }
    } else {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            content()
        }
    }
}

@Composable
private fun ScheduledSummaryBanner(
    activeCount: Int,
    monthlyCommitment: Long,
    isDark: Boolean,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = if (isDark) BorderStroke(1.dp, HairlineBorderSelected) else null,
        shadowElevation = if (isDark) 0.dp else 4.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = if (isDark) {
                            listOf(Color(0xFF0A142D), Color(0xFF15295E), Color(0xFF1E3A8A))
                        } else {
                            listOf(Color(0xFF0F172A), ForestPrimary)
                        },
                    ),
                ),
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val wave = Path().apply {
                    moveTo(0f, h * 0.74f)
                    cubicTo(w * 0.28f, h * 0.44f, w * 0.64f, h * 0.94f, w, h * 0.48f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(path = wave, color = Color.White.copy(alpha = 0.055f))

                val topArc = Path().apply {
                    moveTo(w * 0.16f, h * 0.20f)
                    cubicTo(w * 0.48f, h * 0.04f, w * 0.76f, h * 0.44f, w, h * 0.18f)
                }
                drawPath(
                    path = topArc,
                    color = Color.White.copy(alpha = 0.07f),
                    style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = if (isDark) "DỰ CHI ĐỊNH KỲ ƯỚC TÍNH / THÁNG" else "Dự chi định kỳ ước tính / tháng",
                    color = if (isDark) IceMist else Color(0xFFBFDBFE),
                    fontSize = if (isDark) 11.5.sp else 13.sp,
                    fontWeight = if (isDark) FontWeight.Bold else FontWeight.Medium,
                    letterSpacing = if (isDark) 0.8.sp else 0.sp,
                )
                Text(
                    text = CurrencyFormatter.formatVnd(monthlyCommitment),
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum",
                    ),
                )
                Text(
                    text = "$activeCount lịch đang hoạt động tự động",
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 12.sp,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            }
        }
    }
}

@Composable
private fun ScheduledTransferCard(
    schedule: ScheduledTransfer,
    isDark: Boolean,
    onToggleActive: () -> Unit,
    onRunNow: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val cardBody: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isDark) {
                    CosmicIconSquircle(
                        icon = Icons.AutoMirrored.Rounded.ScheduleSend,
                        size = 42.dp,
                        iconSize = 20.dp,
                        tint = PlatinumIce,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = schedule.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (isDark) TextPrimary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${schedule.recipientName} · ${schedule.toAccountNumber}",
                        fontSize = 12.sp,
                        color = if (isDark) TextSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Switch(
                    checked = schedule.isActive,
                    onCheckedChange = { onToggleActive() },
                    colors = if (isDark) {
                        cosmicSwitchColors()
                    } else {
                        SwitchDefaults.colors(
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        )
                    },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = CurrencyFormatter.formatVnd(schedule.amountVnd),
                    style = TextStyle(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = when {
                            schedule.isActive && isDark -> IncomeEmerald
                            schedule.isActive -> Color(0xFF059669)
                            isDark -> TextSecondary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontFeatureSettings = "tnum",
                    ),
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isDark) CosmicControlBg else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    border = BorderStroke(
                        1.dp,
                        if (isDark) SapphireGlow.copy(alpha = 0.28f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                    ),
                ) {
                    Text(
                        text = "${schedule.frequency.displayName} (${schedule.executionCount} kỳ)",
                        color = if (isDark) IceMist else MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = if (isDark) PlatinumIce.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = "${schedule.executionDayLabel} · Kỳ tiếp theo: ${schedule.nextRunDateLabel}",
                    fontSize = 12.sp,
                    color = if (isDark) TextSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            }

            HorizontalDivider(
                color = if (isDark) Color.White.copy(alpha = 0.06f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = onEdit,
                        shape = RoundedCornerShape(50),
                        color = if (isDark) CosmicControlBg.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                        border = BorderStroke(
                            1.dp,
                            if (isDark) Color.White.copy(alpha = 0.12f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = if (isDark) PlatinumIce else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "Sửa",
                                color = if (isDark) PlatinumIce else MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                    Surface(
                        onClick = onDelete,
                        shape = RoundedCornerShape(50),
                        color = if (isDark) CosmicControlBg.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                        border = BorderStroke(
                            1.dp,
                            if (isDark) Color.White.copy(alpha = 0.12f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = if (isDark) TextSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "Xóa",
                                color = if (isDark) TextSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }

                if (isDark) {
                    Surface(
                        onClick = onRunNow,
                        shape = RoundedCornerShape(50),
                        color = Color.Transparent,
                    ) {
                        Row(
                            modifier = Modifier
                                .background(
                                    if (schedule.isActive) {
                                        NebulaAccentGradient
                                    } else {
                                        Brush.horizontalGradient(listOf(CosmicControlBg, CosmicControlBg))
                                    },
                                )
                                .border(
                                    width = if (schedule.isActive) 0.dp else 1.dp,
                                    color = if (schedule.isActive) Color.Transparent else SapphireGlow.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(50),
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = if (schedule.isActive) Color.White else IceMist,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "Chạy ngay kỳ này",
                                color = if (schedule.isActive) Color.White else IceMist,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                } else {
                    Surface(
                        onClick = onRunNow,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "Chạy ngay kỳ này",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }

    if (isDark) {
        UniverseGlassCard(
            cornerRadius = 20.dp,
            isSelected = schedule.isActive,
            modifier = Modifier.fillMaxWidth(),
        ) {
            cardBody()
        }
    } else {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            cardBody()
        }
    }
}

@Composable
private fun CreateScheduledTransferDialog(
    uiState: ScheduledTransferUiState,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onTitleChanged: (String) -> Unit,
    onAccountChanged: (String) -> Unit,
    onRecipientNameChanged: (String) -> Unit,
    onAmountChanged: (String) -> Unit,
    onFrequencySelected: (RecurrenceFrequency) -> Unit,
    onSelectSourceAccount: (Long) -> Unit,
    onSelectBeneficiary: (com.urbank.app.domain.model.Beneficiary) -> Unit,
    onConfirm: () -> Unit,
) {
    val fieldColors = if (isDark) cosmicOutlinedTextFieldColors() else OutlinedTextFieldDefaults.colors()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CosmicCardSolid else Color.White,
        titleContentColor = if (isDark) TextPrimary else Color(0xFF0F172A),
        textContentColor = if (isDark) TextSecondary else Color(0xFF475569),
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(
                if (uiState.editingScheduleId != null) "Chỉnh sửa lịch chuyển tiền" else "Lập lịch chuyển tiền định kỳ",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (uiState.accounts.isNotEmpty()) {
                    Text(
                        text = "Tài khoản nguồn trích tiền:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) TextSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(uiState.accounts, key = { it.id }) { acc ->
                            val selected = uiState.selectedSourceAccountId == acc.id
                            val accLabel = "${acc.accountNumber} (${CurrencyFormatter.formatVnd(acc.balance)})"
                            if (isDark) {
                                CosmicFilterChip(
                                    label = accLabel,
                                    selected = selected,
                                    onClick = { onSelectSourceAccount(acc.id) },
                                )
                            } else {
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectSourceAccount(acc.id) },
                                    label = { Text(accLabel, fontSize = 11.sp) },
                                )
                            }
                        }
                    }
                }
                if (uiState.beneficiaries.isNotEmpty()) {
                    Text(
                        text = "Chọn nhanh từ Danh bạ thụ hưởng:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) TextSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(uiState.beneficiaries, key = { it.id }) { ben ->
                            val selected = uiState.draftAccountNumber == ben.accountNumber
                            val benLabel = ben.nickname.ifBlank { ben.recipientName }
                            if (isDark) {
                                CosmicFilterChip(
                                    label = benLabel,
                                    selected = selected,
                                    onClick = { onSelectBeneficiary(ben) },
                                )
                            } else {
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectBeneficiary(ben) },
                                    label = { Text(benLabel, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ForestPrimary.copy(alpha = 0.14f),
                                        selectedLabelColor = ForestPrimary,
                                    ),
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = uiState.draftTitle,
                    onValueChange = onTitleChanged,
                    label = { Text("Tên lịch (VD: Tiền nhà tháng)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = uiState.draftAccountNumber,
                    onValueChange = onAccountChanged,
                    label = { Text("Số tài khoản nhận") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = uiState.draftRecipientName,
                    onValueChange = onRecipientNameChanged,
                    label = { Text("Tên người nhận") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = uiState.draftAmountInput,
                    onValueChange = onAmountChanged,
                    label = { Text("Số tiền mỗi kỳ (VND)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = "Tần suất lặp lại:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) TextPrimary else Color(0xFF0F172A),
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    RecurrenceFrequency.entries.chunked(3).forEach { rowFreqs ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            rowFreqs.forEach { freq ->
                                val selected = uiState.draftFrequency == freq
                                if (isDark) {
                                    Surface(
                                        onClick = { onFrequencySelected(freq) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) SapphireGlow.copy(alpha = 0.22f) else CosmicControlBg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) SapphireGlow else SapphireGlow.copy(alpha = 0.22f),
                                        ),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(
                                            text = freq.displayName,
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) IceMist else TextSecondary,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
                                        )
                                    }
                                } else {
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onFrequencySelected(freq) },
                                        label = { Text(freq.displayName, fontSize = 11.sp, maxLines = 1) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage,
                        color = if (isDark) CosmicCrimsonAlert else MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color(0xFF2563EB) else ForestPrimary,
                    contentColor = Color.White,
                ),
            ) {
                Text("Lưu lịch", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = if (isDark) TextSecondary else ForestPrimary)
            }
        },
    )
}
