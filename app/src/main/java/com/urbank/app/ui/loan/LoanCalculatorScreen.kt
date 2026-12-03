package com.urbank.app.ui.loan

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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.urbank.app.domain.model.AmortizationRow
import com.urbank.app.domain.model.LoanInterestMethod
import com.urbank.app.domain.util.CurrencyFormatter
import com.urbank.app.ui.theme.ChampagneMetallicEnd
import com.urbank.app.ui.theme.ChampagneMetallicStart
import com.urbank.app.ui.theme.ChampagneRose
import com.urbank.app.ui.theme.CosmicAmberGold
import com.urbank.app.ui.theme.CosmicBorderSubtle
import com.urbank.app.ui.theme.CosmicCardSolid
import com.urbank.app.ui.theme.CosmicCardSurface
import com.urbank.app.ui.theme.CosmicControlBg
import com.urbank.app.ui.theme.CosmicInputBg
import com.urbank.app.ui.theme.CosmicNebulaBackground
import com.urbank.app.ui.theme.CosmicTopBar
import com.urbank.app.ui.theme.NebulaRoseCopper
import com.urbank.app.ui.theme.TextOnChampagne
import com.urbank.app.ui.theme.TextPrimaryDark
import com.urbank.app.ui.theme.TextSecondaryDark
import com.urbank.app.ui.theme.rememberIsDarkTheme
import java.util.Locale

private val IceGrayBg = Color(0xFFF1F5F9)
private val CardBorder = Color(0xFFE2E8F0)
private val MidnightNavy = Color(0xFF0F172A)
private val RoyalBlue = Color(0xFF1E3A8A)
private val VibrantBlue = Color(0xFF2563EB)
private val CoolGray = Color(0xFF64748B)
private val SoftBlueTint = Color(0xFFEFF6FF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanCalculatorScreen(
    viewModel: LoanCalculatorViewModel,
    onNavigateBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isDark = rememberIsDarkTheme()

    Box(modifier = Modifier.fillMaxSize()) {
        if (isDark) {
            CosmicNebulaBackground()
        }

        Scaffold(
            topBar = {
                if (isDark) {
                    CosmicTopBar(
                        title = "Dự toán Khoản vay EMI",
                        subtitle = "Tính lãi & Lịch trả nợ hàng tháng",
                        onBack = onNavigateBack,
                    )
                } else {
                    Column(modifier = Modifier.background(Color.White)) {
                        TopAppBar(
                            title = {
                                Column {
                                    Text(
                                        text = "Dự toán Khoản vay EMI",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = MidnightNavy,
                                    )
                                    Text(
                                        text = "Tính lãi & Lịch trả nợ hàng tháng",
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
            containerColor = if (isDark) Color.Transparent else IceGrayBg,
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(if (isDark) Color.Transparent else IceGrayBg),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Gói vay tham khảo nhanh",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) TextPrimaryDark else MidnightNavy,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(uiState.presets, key = { it.id }) { preset ->
                                val selected = uiState.selectedPresetId == preset.id
                                val titleLower = preset.title.lowercase()
                                val presetIcon = when {
                                    titleLower.contains("nhà") || titleLower.contains("bđs") -> Icons.Rounded.Home
                                    titleLower.contains("ô tô") || titleLower.contains("xe") -> Icons.Rounded.DirectionsCar
                                    titleLower.contains("tiêu dùng") || titleLower.contains("mua") -> Icons.Rounded.ShoppingBag
                                    else -> Icons.Rounded.AccountBalance
                                }
                                Surface(
                                    onClick = { viewModel.onPresetSelected(preset) },
                                    shape = RoundedCornerShape(50),
                                    color = when {
                                        isDark && selected -> ChampagneRose.copy(alpha = 0.18f)
                                        isDark -> CosmicCardSurface
                                        selected -> RoyalBlue
                                        else -> Color.White
                                    },
                                    border = BorderStroke(
                                        width = if (isDark && selected) 1.2.dp else 0.8.dp,
                                        color = when {
                                            isDark && selected -> ChampagneRose
                                            isDark -> CosmicBorderSubtle
                                            selected -> RoyalBlue
                                            else -> CardBorder
                                        },
                                    ),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = presetIcon,
                                            contentDescription = null,
                                            tint = when {
                                                isDark && selected -> ChampagneRose
                                                isDark -> TextSecondaryDark
                                                selected -> Color.White
                                                else -> CoolGray
                                            },
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = preset.title,
                                            fontSize = 13.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = when {
                                                isDark && selected -> ChampagneRose
                                                isDark -> TextPrimaryDark
                                                selected -> Color.White
                                                else -> MidnightNavy
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    LoanSummaryHeroCard(
                        uiState = uiState,
                        onViewSchedule = { viewModel.onShowFullScheduleDialog(true) },
                        isDark = isDark,
                    )
                }

                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDark) CosmicCardSurface else Color.White,
                        ),
                        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else CardBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Text(
                                text = "Thông số khoản vay",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) TextPrimaryDark else MidnightNavy,
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Số tiền cần vay",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isDark) TextPrimaryDark else MidnightNavy,
                                    )
                                    Text(
                                        text = CurrencyFormatter.formatVnd(uiState.parsedAmount),
                                        style = TextStyle(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) ChampagneRose else RoyalBlue,
                                            fontFeatureSettings = "tnum",
                                        ),
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isDark) CosmicInputBg else IceGrayBg,
                                    border = BorderStroke(0.8.dp, if (isDark) CosmicBorderSubtle else CardBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.CenterStart,
                                    ) {
                                        if (uiState.amountInput.isEmpty()) {
                                            Text(
                                                text = "Nhập số tiền (VND)",
                                                fontSize = 14.sp,
                                                color = if (isDark) TextSecondaryDark else CoolGray,
                                            )
                                        }
                                        BasicTextField(
                                            value = uiState.amountInput,
                                            onValueChange = viewModel::onAmountChanged,
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            textStyle = TextStyle(
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isDark) TextPrimaryDark else MidnightNavy,
                                                fontFeatureSettings = "tnum",
                                            ),
                                            cursorBrush = SolidColor(if (isDark) ChampagneRose else RoyalBlue),
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }

                                val amountMillions = (uiState.parsedAmount / 1_000_000L).toFloat().coerceIn(10f, 5_000f)
                                Slider(
                                    value = amountMillions,
                                    onValueChange = viewModel::onAmountSliderChanged,
                                    valueRange = 10f..5_000f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = if (isDark) ChampagneRose else RoyalBlue,
                                        activeTrackColor = if (isDark) ChampagneRose else VibrantBlue,
                                        inactiveTrackColor = if (isDark) CosmicControlBg else CardBorder,
                                    ),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("10 triệu", fontSize = 11.sp, color = if (isDark) TextSecondaryDark else CoolGray)
                                    Text("5 tỷ VND", fontSize = 11.sp, color = if (isDark) TextSecondaryDark else CoolGray)
                                }
                            }

                            HorizontalDivider(color = if (isDark) CosmicBorderSubtle else CardBorder)

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Thời hạn vay",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isDark) TextPrimaryDark else MidnightNavy,
                                    )
                                    val years = uiState.termMonths / 12
                                    val remMonths = uiState.termMonths % 12
                                    val termText = buildString {
                                        append("${uiState.termMonths} tháng")
                                        if (years > 0) {
                                            append(" ($years năm")
                                            if (remMonths > 0) append(" $remMonths tháng")
                                            append(")")
                                        }
                                    }
                                    Text(
                                        text = termText,
                                        style = TextStyle(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) ChampagneRose else RoyalBlue,
                                            fontFeatureSettings = "tnum",
                                        ),
                                    )
                                }
                                Slider(
                                    value = uiState.termMonths.toFloat(),
                                    onValueChange = { viewModel.onTermMonthsChanged(it.toInt()) },
                                    valueRange = 3f..300f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = if (isDark) ChampagneRose else RoyalBlue,
                                        activeTrackColor = if (isDark) ChampagneRose else VibrantBlue,
                                        inactiveTrackColor = if (isDark) CosmicControlBg else CardBorder,
                                    ),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("3 tháng", fontSize = 11.sp, color = if (isDark) TextSecondaryDark else CoolGray)
                                    Text("25 năm (300 tháng)", fontSize = 11.sp, color = if (isDark) TextSecondaryDark else CoolGray)
                                }
                            }

                            HorizontalDivider(color = if (isDark) CosmicBorderSubtle else CardBorder)

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Lãi suất ưu đãi",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isDark) TextPrimaryDark else MidnightNavy,
                                    )
                                    Text(
                                        text = String.format(Locale.US, "%.1f%%/năm", uiState.annualRatePercent),
                                        style = TextStyle(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) CosmicAmberGold else Color(0xFFD97706),
                                            fontFeatureSettings = "tnum",
                                        ),
                                    )
                                }
                                Slider(
                                    value = uiState.annualRatePercent.toFloat(),
                                    onValueChange = { viewModel.onAnnualRateChanged(it.toDouble()) },
                                    valueRange = 2.0f..20.0f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = if (isDark) CosmicAmberGold else Color(0xFFD97706),
                                        activeTrackColor = if (isDark) CosmicAmberGold else Color(0xFFF59E0B),
                                        inactiveTrackColor = if (isDark) CosmicControlBg else CardBorder,
                                    ),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("2.0%/năm", fontSize = 11.sp, color = if (isDark) TextSecondaryDark else CoolGray)
                                    Text("20.0%/năm", fontSize = 11.sp, color = if (isDark) TextSecondaryDark else CoolGray)
                                }
                                androidx.compose.material3.OutlinedTextField(
                                    value = uiState.rateInput,
                                    onValueChange = { viewModel.onRateInputChanged(it) },
                                    label = { Text("Hoặc nhập lãi suất cụ thể (%/năm)") },
                                    singleLine = true,
                                    isError = uiState.rateErrorMessage != null,
                                    supportingText = uiState.rateErrorMessage?.let { msg -> { Text(msg) } },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = if (isDark) com.urbank.app.ui.theme.cosmicOutlinedTextFieldColors() else androidx.compose.material3.OutlinedTextFieldDefaults.colors(),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }

                            HorizontalDivider(color = if (isDark) CosmicBorderSubtle else CardBorder)

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Phương thức tính lãi",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isDark) TextPrimaryDark else MidnightNavy,
                                )
                                LoanInterestMethod.entries.forEach { method ->
                                    val selected = uiState.method == method
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = when {
                                            isDark && selected -> ChampagneRose.copy(alpha = 0.16f)
                                            isDark -> CosmicControlBg
                                            selected -> SoftBlueTint
                                            else -> Color(0xFFF8FAFC)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(
                                                width = if (selected) 1.4.dp else 1.dp,
                                                color = when {
                                                    isDark && selected -> ChampagneRose
                                                    isDark -> CosmicBorderSubtle
                                                    selected -> RoyalBlue
                                                    else -> CardBorder
                                                },
                                                shape = RoundedCornerShape(14.dp),
                                            )
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { viewModel.onMethodSelected(method) },
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            isDark && selected -> ChampagneRose
                                                            isDark -> Color(0xFF475569)
                                                            selected -> RoyalBlue
                                                            else -> Color(0xFFCBD5E1)
                                                        },
                                                    ),
                                            )
                                            Column {
                                                Text(
                                                    text = method.displayName,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 14.sp,
                                                    color = when {
                                                        isDark && selected -> ChampagneRose
                                                        isDark -> TextPrimaryDark
                                                        selected -> RoyalBlue
                                                        else -> MidnightNavy
                                                    },
                                                )
                                                Text(
                                                    text = method.subtitle,
                                                    fontSize = 12.sp,
                                                    color = if (isDark) TextSecondaryDark else CoolGray,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (uiState.result.schedule.isNotEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDark) CosmicCardSurface else Color.White,
                            ),
                            border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else CardBorder),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Lịch trả nợ (6 kỳ đầu tiên)",
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) TextPrimaryDark else MidnightNavy,
                                    )
                                    OutlinedButton(
                                        onClick = { viewModel.onShowFullScheduleDialog(true) },
                                        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else CardBorder),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    ) {
                                        Text(
                                            text = "Xem tất cả (${uiState.result.schedule.size} kỳ)",
                                            fontSize = 12.sp,
                                            color = if (isDark) ChampagneRose else RoyalBlue,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }

                                ScheduleTableHeader(isDark = isDark)
                                uiState.result.schedule.take(6).forEach { row ->
                                    ScheduleTableRow(row = row, isDark = isDark)
                                    HorizontalDivider(
                                        color = if (isDark) CosmicBorderSubtle else CardBorder.copy(alpha = 0.6f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.showFullScheduleDialog) {
            FullScheduleDialog(
                schedule = uiState.result.schedule,
                onDismiss = { viewModel.onShowFullScheduleDialog(false) },
                isDark = isDark,
            )
        }
    }
}

@Composable
private fun LoanSummaryHeroCard(
    uiState: LoanCalculatorUiState,
    onViewSchedule: () -> Unit,
    isDark: Boolean,
) {
    val result = uiState.result
    val principalDot = Color(0xFF2DD4BF)
    val interestDot = Color(0xFFFBBF24)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .then(
                if (isDark) {
                    Modifier.border(1.dp, ChampagneRose.copy(alpha = 0.42f), RoundedCornerShape(24.dp))
                } else {
                    Modifier
                }
            )
            .background(
                Brush.linearGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF1A223D), Color(0xFF281D38))
                    } else {
                        listOf(MidnightNavy, RoyalBlue)
                    },
                )
            ),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            for (i in 0..3) {
                val yBase = h * (0.30f + i * 0.16f)
                val wave = Path().apply {
                    moveTo(0f, yBase)
                    cubicTo(
                        w * 0.30f, yBase - h * 0.12f,
                        w * 0.70f, yBase + h * 0.14f,
                        w, yBase - h * 0.05f,
                    )
                }
                drawPath(
                    path = wave,
                    color = if (isDark) NebulaRoseCopper.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.06f),
                    style = Stroke(width = 1.2.dp.toPx()),
                )
            }
        }

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ƯỚC TÍNH TRẢ HÀNG THÁNG",
                        color = if (isDark) ChampagneRose else Color.White.copy(alpha = 0.78f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.7.sp,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = CurrencyFormatter.formatVnd(result.firstMonthPayment),
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Kỳ đầu tiên · ${uiState.termMonths} tháng",
                        color = if (isDark) TextSecondaryDark else Color.White.copy(alpha = 0.78f),
                        fontSize = 12.sp,
                    )
                }

                Box(
                    modifier = Modifier.size(92.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(84.dp)) {
                        val strokeWidth = 9.5.dp.toPx()
                        val principalSweep = (result.principalRatio * 360f).coerceIn(0f, 360f)

                        drawCircle(
                            color = Color.White.copy(alpha = 0.15f),
                            style = Stroke(width = strokeWidth),
                        )

                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = if (isDark) {
                                    listOf(ChampagneRose, Color(0xFFFBBF24), Color(0xFF38BDF8))
                                } else {
                                    listOf(Color(0xFF2DD4BF), Color(0xFF38BDF8), Color(0xFF3B82F6))
                                },
                            ),
                            startAngle = -90f,
                            sweepAngle = principalSweep,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${(result.principalRatio * 100).toInt()}%",
                            style = TextStyle(
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                fontFeatureSettings = "tnum",
                            ),
                        )
                        Text(
                            text = "Gốc",
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 10.sp,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = if (isDark) CosmicControlBg else Color.White.copy(alpha = 0.10f),
                    border = BorderStroke(0.8.dp, if (isDark) CosmicBorderSubtle else Color.White.copy(alpha = 0.16f)),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(principalDot),
                            )
                            Text(
                                text = "Tiền gốc vay",
                                color = Color.White.copy(alpha = 0.80f),
                                fontSize = 11.sp,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = CurrencyFormatter.formatVnd(result.principalAmount),
                            style = TextStyle(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                fontFeatureSettings = "tnum",
                            ),
                            maxLines = 1,
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = if (isDark) CosmicControlBg else Color.White.copy(alpha = 0.10f),
                    border = BorderStroke(0.8.dp, if (isDark) CosmicBorderSubtle else Color.White.copy(alpha = 0.16f)),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(interestDot),
                            )
                            Text(
                                text = "Tổng lãi dự kiến",
                                color = Color.White.copy(alpha = 0.80f),
                                fontSize = 11.sp,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = CurrencyFormatter.formatVnd(result.totalInterest),
                            style = TextStyle(
                                color = if (isDark) CosmicAmberGold else Color(0xFFFDE68A),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                fontFeatureSettings = "tnum",
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }

            HorizontalDivider(color = if (isDark) CosmicBorderSubtle else Color.White.copy(alpha = 0.14f), thickness = 0.8.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tổng gốc + lãi phải trả",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = CurrencyFormatter.formatVnd(result.totalPayment),
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum",
                    ),
                )
            }

            if (isDark) {
                Surface(
                    onClick = onViewSchedule,
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(ChampagneMetallicStart, ChampagneMetallicEnd))),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = TextOnChampagne,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Xem bảng lịch trả nợ chi tiết",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = TextOnChampagne,
                        )
                    }
                }
            } else {
                Button(
                    onClick = onViewSchedule,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = RoyalBlue,
                    ),
                    shape = RoundedCornerShape(50),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = RoyalBlue,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Xem bảng lịch trả nợ chi tiết",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = RoyalBlue,
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleTableHeader(isDark: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isDark) CosmicControlBg else IceGrayBg, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val headerColor = if (isDark) TextSecondaryDark else MidnightNavy
        Text("Kỳ", fontWeight = FontWeight.Bold, fontSize = 10.5.sp, color = headerColor, modifier = Modifier.weight(0.55f))
        Text("Gốc", fontWeight = FontWeight.Bold, fontSize = 10.5.sp, color = headerColor, textAlign = TextAlign.End, modifier = Modifier.weight(1.05f))
        Text("Lãi", fontWeight = FontWeight.Bold, fontSize = 10.5.sp, color = headerColor, textAlign = TextAlign.End, modifier = Modifier.weight(1.0f))
        Text("Tổng trả", fontWeight = FontWeight.Bold, fontSize = 10.5.sp, color = headerColor, textAlign = TextAlign.End, modifier = Modifier.weight(1.1f))
        Text("Dư nợ", fontWeight = FontWeight.Bold, fontSize = 10.5.sp, color = headerColor, textAlign = TextAlign.End, modifier = Modifier.weight(1.15f))
    }
}

@Composable
private fun ScheduleTableRow(row: AmortizationRow, isDark: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "T${row.month}",
            style = TextStyle(
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = if (isDark) ChampagneRose else RoyalBlue,
                fontFeatureSettings = "tnum",
            ),
            modifier = Modifier.weight(0.55f),
        )
        Text(
            text = CurrencyFormatter.formatVnd(row.principalPayment).replace(" đ", ""),
            style = TextStyle(
                fontSize = 10.5.sp,
                color = if (isDark) TextPrimaryDark else MidnightNavy,
                fontFeatureSettings = "tnum",
            ),
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.05f),
        )
        Text(
            text = CurrencyFormatter.formatVnd(row.interestPayment).replace(" đ", ""),
            style = TextStyle(
                fontSize = 10.5.sp,
                color = if (isDark) CosmicAmberGold else Color(0xFFD97706),
                fontFeatureSettings = "tnum",
            ),
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.0f),
        )
        Text(
            text = CurrencyFormatter.formatVnd(row.totalPayment).replace(" đ", ""),
            style = TextStyle(
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDark) Color(0xFF38BDF8) else Color(0xFF1D4ED8),
                fontFeatureSettings = "tnum",
            ),
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.1f),
        )
        Text(
            text = CurrencyFormatter.formatVnd(row.remainingBalance).replace(" đ", ""),
            style = TextStyle(
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                color = if (isDark) TextPrimaryDark else MidnightNavy,
                fontFeatureSettings = "tnum",
            ),
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.15f),
        )
    }
}

@Composable
private fun FullScheduleDialog(
    schedule: List<AmortizationRow>,
    onDismiss: () -> Unit,
    isDark: Boolean,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = if (isDark) CosmicCardSolid else Color.White,
            border = if (isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Lịch trả nợ chi tiết",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) TextPrimaryDark else MidnightNavy,
                        )
                        Text(
                            text = "Đơn vị: VND • Tổng cộng ${schedule.size} kỳ thanh toán",
                            fontSize = 12.sp,
                            color = if (isDark) TextSecondaryDark else CoolGray,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Đóng",
                            tint = if (isDark) TextPrimaryDark else MidnightNavy,
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                ScheduleTableHeader(isDark = isDark)
                Spacer(Modifier.height(4.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                ) {
                    items(schedule, key = { it.month }) { row ->
                        ScheduleTableRow(row = row, isDark = isDark)
                        HorizontalDivider(
                            color = if (isDark) CosmicBorderSubtle else CardBorder.copy(alpha = 0.6f),
                        )
                    }
                }
            }
        }
    }
}
