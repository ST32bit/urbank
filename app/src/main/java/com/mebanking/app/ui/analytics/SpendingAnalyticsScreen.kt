package com.mebanking.app.ui.analytics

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SouthWest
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.home.MEBankingIcons
import kotlin.math.roundToInt

// Pearl, Soft Sapphire & Slate Private-Wealth Palette
private val PearlTop = Color(0xFFFAFBFD)
private val SoftSapphireMid = Color(0xFFEDF3FC)
private val IceGrayBg = Color(0xFFF1F5F9)
private val SegmentedBg = Color(0xFFE2E8F0)
private val CardBorder = Color(0xFFE2E8F0)
private val MidnightNavy = Color(0xFF0F172A)
private val RoyalBlue = Color(0xFF1E3A8A)
private val SapphireBlue = Color(0xFF2563EB)
private val CoolGray = Color(0xFF64748B)
private val SoftBlueTint = Color(0xFFEFF6FF)
private val EmeraldSafeBg = Color(0xFFECFDF5)
private val EmeraldSafeText = Color(0xFF059669)
private val EmeraldBright = Color(0xFF34D399)
private val TealAccent = Color(0xFF0D9488)
private val TealLight = Color(0xFF14B8A6)
private val AmberAccent = Color(0xFFD97706)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpendingAnalyticsScreen(
    onBack: () -> Unit,
    onNavigateToSavings: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SpendingAnalyticsViewModel = run {
        val app = LocalContext.current.applicationContext as MEbankingApplication
        viewModel(factory = app.container.viewModelFactory)
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val cardBg = if (isDark) Color(0xFF1E293B) else Color.White
    val cardBorder = if (isDark) Color(0xFF334155) else CardBorder
    val primaryInk = if (isDark) Color(0xFFF8FAFC) else MidnightNavy
    val secondaryInk = if (isDark) Color(0xFF94A3B8) else CoolGray
    val tintBg = if (isDark) RoyalBlue.copy(alpha = 0.25f) else SoftBlueTint
    val tintInk = if (isDark) Color(0xFF93C5FD) else RoyalBlue

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        uiState.successMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissSuccessMessage()
        }
        uiState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissSuccessMessage()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (isDark) {
                    Brush.verticalGradient(listOf(Color(0xFF0B1120), Color(0xFF0F172A)))
                } else {
                    Brush.verticalGradient(listOf(PearlTop, SoftSapphireMid, IceGrayBg))
                },
            ),
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Column(modifier = Modifier.background(Color.Transparent)) {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = "Phân tích chi tiêu",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = primaryInk,
                                )
                                Text(
                                    text = "Phân tích dòng tiền & Ngân sách",
                                    fontSize = 12.sp,
                                    color = secondaryInk,
                                    fontWeight = FontWeight.Normal,
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Quay lại",
                                    tint = primaryInk,
                                )
                            }
                        },
                        actions = {
                            Surface(
                                onClick = viewModel::generateEStatement,
                                shape = RoundedCornerShape(999.dp),
                                color = tintBg,
                                border = BorderStroke(
                                    1.dp,
                                    if (isDark) Color(0xFF3B82F6).copy(alpha = 0.35f) else Color(0xFFDBEAFE),
                                ),
                                modifier = Modifier.padding(end = 14.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = MEBankingIcons.Statement,
                                        contentDescription = null,
                                        tint = tintInk,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "Xuất sao kê",
                                        fontWeight = FontWeight.SemiBold,
                                        color = tintInk,
                                        fontSize = 12.sp,
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                        ),
                    )

                    // Segmented Control Time Filter
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(top = 2.dp, bottom = 10.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isDark) Color(0xFF1E293B) else SegmentedBg,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                AnalyticsPeriod.values().forEach { period ->
                                    val isSelected = uiState.period == period
                                    Surface(
                                        onClick = { viewModel.onPeriodSelected(period) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) (if (isDark) MidnightNavy else Color.White) else Color.Transparent,
                                        shadowElevation = if (isSelected) 2.dp else 0.dp,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(
                                            text = period.label,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) primaryInk else secondaryInk,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = RoyalBlue)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // 1. Net Cash Flow Card (Midnight Navy -> Royal Blue with subtle wave curves)
                    item {
                        FinancialOverviewCard(uiState = uiState)
                    }

                    // 2. Unified Spending Structure (Sleek Teal-Sapphire Donut + Detail List summing to 100%)
                    item {
                        SpendingStructureCard(
                            categories = uiState.categories,
                            totalExpense = uiState.totalExpense,
                            isDark = isDark,
                            cardBg = cardBg,
                            cardBorder = cardBorder,
                            primaryInk = primaryInk,
                            secondaryInk = secondaryInk,
                        )
                    }

                    // 3. Monthly Budget Tracker Card
                    item {
                        MonthlyBudgetCard(
                            uiState = uiState,
                            isDark = isDark,
                            cardBg = cardBg,
                            cardBorder = cardBorder,
                            primaryInk = primaryInk,
                            secondaryInk = secondaryInk,
                            tintBg = tintBg,
                            tintInk = tintInk,
                            onUpdateBudget = viewModel::updateMonthlyBudget,
                        )
                    }

                    // 4. Compact Savings Goals Summary Card (Links to SavingsScreen)
                    item {
                        SavingsGoalsSummaryCard(
                            goals = uiState.savingsGoals,
                            isDark = isDark,
                            cardBg = cardBg,
                            cardBorder = cardBorder,
                            primaryInk = primaryInk,
                            tintBg = tintBg,
                            tintInk = tintInk,
                            onManageGoals = onNavigateToSavings,
                        )
                    }
                }
            }
        }
    }

    // Official E-Statement Preview Dialog
    uiState.statementPreview?.let { stmt ->
        OfficialEStatementDialog(
            statement = stmt,
            onDismiss = viewModel::dismissEStatement,
        )
    }
}

@Composable
private fun FinancialOverviewCard(uiState: SpendingAnalyticsUiState) {
    val netSavings = uiState.netSavings
    val statusLabel = when {
        netSavings > 0L -> "TIẾT KIỆM TỐT"
        netSavings < 0L -> "CHI VƯỢT THU"
        else -> "CÂN BẰNG"
    }
    val (badgeBg, badgeBorder, badgeText) = when {
        netSavings > 0L -> Triple(
            EmeraldBright.copy(alpha = 0.18f),
            EmeraldBright.copy(alpha = 0.65f),
            Color(0xFF6EE7B7),
        )
        netSavings < 0L -> Triple(
            Color(0xFFF59E0B).copy(alpha = 0.16f),
            Color(0xFFF59E0B),
            Color(0xFFFCD34D),
        )
        else -> Triple(
            Color.White.copy(alpha = 0.14f),
            Color.White.copy(alpha = 0.35f),
            Color(0xFFE2E8F0),
        )
    }
    val formattedNet = when {
        netSavings > 0L -> "+" + CurrencyFormatter.formatVnd(netSavings)
        netSavings < 0L -> "-" + CurrencyFormatter.formatVnd(-netSavings)
        else -> CurrencyFormatter.formatVnd(0L)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(MidnightNavy, Color(0xFF172554), RoyalBlue),
                    ),
                ),
        ) {
            // Artistic sunken wave curves matching Home & Savings cards
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height

                val primaryWave = Path().apply {
                    moveTo(0f, h * 0.72f)
                    cubicTo(w * 0.28f, h * 0.40f, w * 0.62f, h * 0.96f, w, h * 0.45f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(path = primaryWave, color = Color.White.copy(alpha = 0.055f))

                val secondaryWave = Path().apply {
                    moveTo(w * 0.10f, h * 0.25f)
                    cubicTo(w * 0.45f, h * 0.04f, w * 0.70f, h * 0.48f, w, h * 0.18f)
                }
                drawPath(
                    path = secondaryWave,
                    color = Color.White.copy(alpha = 0.07f),
                    style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "DÒNG TIỀN RÒNG",
                        fontSize = 11.5.sp,
                        color = Color.White.copy(alpha = 0.78f),
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                    )
                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, badgeBorder),
                    ) {
                        Text(
                            text = statusLabel,
                            fontSize = 10.sp,
                            color = badgeText,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    text = formattedNet,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )

                Spacer(Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CashFlowMetricTile(
                        label = "Tổng thu vào",
                        amount = "+" + CurrencyFormatter.formatVnd(uiState.totalIncome),
                        amountColor = EmeraldBright,
                        icon = Icons.Rounded.SouthWest,
                        iconTint = EmeraldBright,
                        iconBg = EmeraldBright.copy(alpha = 0.18f),
                        modifier = Modifier.weight(1f),
                    )
                    CashFlowMetricTile(
                        label = "Tổng chi ra",
                        amount = "-" + CurrencyFormatter.formatVnd(uiState.totalExpense),
                        amountColor = Color.White,
                        icon = Icons.Rounded.NorthEast,
                        iconTint = Color(0xFFFCA5A5),
                        iconBg = Color(0xFFEF4444).copy(alpha = 0.20f),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun CashFlowMetricTile(
    label: String,
    amount: String,
    amountColor: Color,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.09f),
        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.16f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(17.dp),
                )
            }
            Column {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.78f),
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = amount,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = amountColor,
                    maxLines = 1,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            }
        }
    }
}

/**
 * Unified Donut Chart + Detailed Category List inside one clean card,
 * with percentages rounded cleanly so they always sum to 100%.
 */
@Composable
private fun SpendingStructureCard(
    categories: List<SpendingCategory>,
    totalExpense: Long,
    isDark: Boolean,
    cardBg: Color,
    cardBorder: Color,
    primaryInk: Color,
    secondaryInk: Color,
) {
    val financialPalette = remember {
        listOf(
            Color(0xFF2563EB),  // Royal Sapphire (bright & regal)
            Color(0xFFD97706),  // Champagne Gold
            Color(0xFF7C3AED),  // Imperial Amethyst
            Color(0xFF10B981),  // Emerald Mint
            Color(0xFFE11D48),  // Royal Rose
        )
    }
    val gradientPairs = remember {
        listOf(
            Color(0xFF2563EB) to Color(0xFF60A5FA),  // Royal Sapphire -> Sky Azure
            Color(0xFFD97706) to Color(0xFFFBBF24),  // Champagne Gold -> Luminous Gold
            Color(0xFF7C3AED) to Color(0xFFA78BFA),  // Imperial Amethyst -> Soft Lavender
            Color(0xFF059669) to Color(0xFF34D399),  // Emerald -> Mint
            Color(0xFFE11D48) to Color(0xFFFB7185),  // Rose -> Coral
        )
    }

    val roundedPercents = remember(categories) {
        computeExactRoundedPercents(categories.map { it.percentage })
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isDark) Modifier
                else Modifier.shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = MidnightNavy.copy(alpha = 0.06f),
                    spotColor = MidnightNavy.copy(alpha = 0.06f),
                ),
            ),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Cơ cấu chi tiêu",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryInk,
                )
                if (categories.isNotEmpty()) {
                    Text(
                        text = "${categories.size} danh mục",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = secondaryInk,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Sleek Thinner Canvas Donut Chart (18dp ring, Teal -> Sapphire tones)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(184.dp),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidthPx = 18.dp.toPx()
                    val diameter = size.minDimension - strokeWidthPx
                    val radius = diameter / 2f
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    val arcSize = Size(diameter, diameter)

                    // Subtle base track circle
                    drawCircle(
                        color = if (isDark) Color(0xFF334155) else Color(0xFFF1F5F9),
                        radius = radius,
                        style = Stroke(width = strokeWidthPx),
                    )

                    if (categories.isNotEmpty()) {
                        var startAngle = -90f
                        categories.forEachIndexed { idx, cat ->
                            val sweep = 360f * cat.percentage
                            if (sweep > 0f) {
                                val (cStart, cEnd) = gradientPairs[idx % gradientPairs.size]
                                val sliceBrush = Brush.linearGradient(
                                    colors = listOf(cStart, cEnd),
                                    start = Offset.Zero,
                                    end = Offset(size.width, size.height),
                                )
                                drawArc(
                                    brush = sliceBrush,
                                    startAngle = startAngle,
                                    sweepAngle = (sweep - 3f).coerceAtLeast(1f),
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round),
                                )
                                startAngle += sweep
                            }
                        }
                    }
                }

                // Inner Center Text
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "TỔNG CHI TIÊU",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = secondaryInk,
                        letterSpacing = 0.6.sp,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = CurrencyFormatter.formatVnd(totalExpense),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = primaryInk,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }
            }

            if (categories.isNotEmpty()) {
                Spacer(Modifier.height(18.dp))

                // Encapsulated Detail Rows matching the sleek UI mockup
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    categories.forEachIndexed { idx, cat ->
                        val sliceColor = financialPalette[idx % financialPalette.size]
                        val pct = roundedPercents.getOrElse(idx) { (cat.percentage * 100f).roundToInt() }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isDark) Color(0xFF0F172A).copy(alpha = 0.6f) else Color(0xFFF8FAFC),
                            border = BorderStroke(
                                0.8.dp,
                                if (isDark) Color(0xFF334155) else Color(0xFFF1F5F9),
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(sliceColor.copy(alpha = 0.10f)),
                                ) {
                                    Icon(
                                        imageVector = categoryVectorIcon(cat.id),
                                        contentDescription = null,
                                        tint = sliceColor,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(sliceColor),
                                        )
                                        Text(
                                            text = cat.name,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = primaryInk,
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "${cat.transactionCount} giao dịch • $pct% tổng chi",
                                        fontSize = 11.5.sp,
                                        color = secondaryInk,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = CurrencyFormatter.formatVnd(cat.totalAmount),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = primaryInk,
                                        style = TextStyle(fontFeatureSettings = "tnum"),
                                    )
                                    Text(
                                        text = "$pct%",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = sliceColor,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun computeExactRoundedPercents(ratios: List<Float>): List<Int> {
    if (ratios.isEmpty()) return emptyList()
    val raw = ratios.map { (it.coerceAtLeast(0f) * 100f).toDouble() }
    val floors = raw.map { kotlin.math.floor(it).toInt() }.toMutableList()
    var remainder = (100 - floors.sum()).coerceAtLeast(0)
    val orderByFraction = raw.indices.sortedByDescending { raw[it] - floors[it] }
    var cursor = 0
    while (remainder > 0 && orderByFraction.isNotEmpty()) {
        val targetIdx = orderByFraction[cursor % orderByFraction.size]
        floors[targetIdx] += 1
        remainder -= 1
        cursor += 1
    }
    return floors
}

@Composable
private fun MonthlyBudgetCard(
    uiState: SpendingAnalyticsUiState,
    isDark: Boolean,
    cardBg: Color,
    cardBorder: Color,
    primaryInk: Color,
    secondaryInk: Color,
    tintBg: Color,
    tintInk: Color,
    onUpdateBudget: (Long) -> Unit,
) {
    var showBudgetDialog by remember { mutableStateOf(false) }
    val usedPercent = (uiState.budgetProgress * 100f).roundToInt().coerceIn(0, 100)

    val (badgeBg, badgeText, barBrush) = when (uiState.budgetStatus) {
        BudgetStatus.SAFE -> Triple(
            if (isDark) Color(0xFF064E3B) else EmeraldSafeBg,
            if (isDark) Color(0xFF6EE7B7) else EmeraldSafeText,
            Brush.horizontalGradient(listOf(TealAccent, Color(0xFF10B981))),
        )
        BudgetStatus.WARNING -> Triple(
            if (isDark) Color(0xFF451A03) else Color(0xFFFEF3C7),
            if (isDark) Color(0xFFFCD34D) else AmberAccent,
            Brush.horizontalGradient(listOf(AmberAccent, Color(0xFFF59E0B))),
        )
        BudgetStatus.DANGER -> Triple(
            if (isDark) Color(0xFF7F1D1D) else Color(0xFFFEE2E2),
            if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
            Brush.horizontalGradient(listOf(Color(0xFFDC2626), Color(0xFFEF4444))),
        )
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isDark) Modifier
                else Modifier.shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = MidnightNavy.copy(alpha = 0.05f),
                    spotColor = MidnightNavy.copy(alpha = 0.05f),
                ),
            ),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(tintBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = MEBankingIcons.Target,
                            contentDescription = null,
                            tint = tintInk,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Hạn mức Ngân sách Tháng",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = primaryInk,
                    )
                }
                Surface(
                    onClick = { showBudgetDialog = true },
                    shape = RoundedCornerShape(50),
                    color = badgeBg,
                ) {
                    Text(
                        text = "${uiState.budgetStatus.label} · Đổi",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeText,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Đã chi: ${CurrencyFormatter.formatVnd(uiState.totalExpense)} / ${CurrencyFormatter.formatVnd(uiState.monthlyBudget)} ($usedPercent%)",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = primaryInk,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )

            Spacer(Modifier.height(8.dp))

            // Smooth Teal/Emerald gradient Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (isDark) Color(0xFF334155) else SegmentedBg),
            ) {
                if (uiState.budgetProgress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(uiState.budgetProgress.coerceIn(0.02f, 1f))
                            .clip(RoundedCornerShape(999.dp))
                            .background(barBrush),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Còn lại khả dụng",
                    fontSize = 11.5.sp,
                    color = secondaryInk,
                )
                Text(
                    text = CurrencyFormatter.formatVnd(uiState.budgetRemaining),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeText,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            }
        }
    }

    if (showBudgetDialog) {
        BudgetAdjustDialog(
            currentBudget = uiState.monthlyBudget,
            onDismiss = { showBudgetDialog = false },
            onConfirm = {
                onUpdateBudget(it)
                showBudgetDialog = false
            },
        )
    }
}

@Composable
private fun SavingsGoalsSummaryCard(
    goals: List<SavingsGoal>,
    isDark: Boolean,
    cardBg: Color,
    cardBorder: Color,
    primaryInk: Color,
    tintBg: Color,
    tintInk: Color,
    onManageGoals: () -> Unit,
) {
    val totalSaved = remember(goals) { goals.sumOf { it.currentAmount } }
    val totalTarget = remember(goals) { goals.sumOf { it.targetAmount }.coerceAtLeast(1L) }
    val progress = remember(totalSaved, totalTarget) {
        (totalSaved.toFloat() / totalTarget.toFloat()).coerceIn(0f, 1f)
    }
    val percent = (progress * 100f).roundToInt()

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isDark) Modifier
                else Modifier.shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = MidnightNavy.copy(alpha = 0.05f),
                    spotColor = MidnightNavy.copy(alpha = 0.05f),
                ),
            ),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(tintBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = MEBankingIcons.Savings,
                            contentDescription = null,
                            tint = tintInk,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Mục tiêu Tiết kiệm",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = primaryInk,
                    )
                }
                Surface(
                    onClick = onManageGoals,
                    shape = RoundedCornerShape(50),
                    color = tintBg,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Quản lý mục tiêu",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = tintInk,
                        )
                        Icon(
                            imageVector = MEBankingIcons.ChevronRight,
                            contentDescription = null,
                            tint = tintInk,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tổng tiến độ ${goals.size} mục tiêu: ${CurrencyFormatter.formatVnd(totalSaved)} / ${CurrencyFormatter.formatVnd(totalTarget)}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = primaryInk,
                    modifier = Modifier.weight(1f),
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "$percent%",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tintInk,
                )
            }

            Spacer(Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (isDark) Color(0xFF334155) else SegmentedBg),
            ) {
                if (progress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                            .clip(RoundedCornerShape(999.dp))
                            .background(Brush.horizontalGradient(listOf(RoyalBlue, SapphireBlue))),
                    )
                }
            }
        }
    }
}

@Composable
private fun BudgetAdjustDialog(
    currentBudget: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit,
) {
    val presets = listOf(10_000_000L, 15_000_000L, 20_000_000L, 30_000_000L)
    var selectedBudget by remember { mutableStateOf(currentBudget) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text("Điều chỉnh Ngân sách Tháng", fontWeight = FontWeight.Bold, color = MidnightNavy) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Chọn hạn mức chi tiêu định mức hàng tháng:", fontSize = 12.sp, color = CoolGray)
                presets.forEach { preset ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selectedBudget == preset) SoftBlueTint else Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, if (selectedBudget == preset) RoyalBlue else CardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedBudget = preset },
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(CurrencyFormatter.formatVnd(preset), fontWeight = FontWeight.Bold, color = MidnightNavy)
                            if (selectedBudget == preset) {
                                Text("✓", color = RoyalBlue, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedBudget) },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
            ) {
                Text("Lưu hạn mức", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy", color = CoolGray) }
        },
    )
}

@Composable
private fun OfficialEStatementDialog(
    statement: EStatementData,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlue,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text("Hoàn tất & Đóng", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        },
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(SoftBlueTint)
                        .border(1.dp, Color(0xFFBFDBFE), CircleShape),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Description,
                        contentDescription = null,
                        tint = RoyalBlue,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "BẢN SAO KÊ TÀI CHÍNH ĐIỆN TỬ",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = MidnightNavy,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "MEbanking DIGITAL E-STATEMENT",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalBlue,
                    letterSpacing = 0.8.sp,
                )
            }
        },
        text = {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Mã sao kê:", fontSize = 12.sp, color = CoolGray)
                        Text(statement.statementCode, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MidnightNavy)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Chủ tài khoản:", fontSize = 12.sp, color = CoolGray)
                        Text(statement.accountHolder, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MidnightNavy)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Số tài khoản:", fontSize = 12.sp, color = CoolGray)
                        Text(statement.accountNumber, fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = MidnightNavy)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Kỳ sao kê:", fontSize = 12.sp, color = CoolGray)
                        Text(statement.periodLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MidnightNavy)
                    }

                    HorizontalDivider(Modifier.padding(vertical = 6.dp), color = CardBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Tổng thu vào:", fontSize = 12.sp, color = EmeraldSafeText, fontWeight = FontWeight.Medium)
                        Text("+" + CurrencyFormatter.formatVnd(statement.totalIncome), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldSafeText)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Tổng chi ra:", fontSize = 12.sp, color = Color(0xFFDC2626), fontWeight = FontWeight.Medium)
                        Text("-" + CurrencyFormatter.formatVnd(statement.totalExpense), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Số dư cuối kỳ:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MidnightNavy)
                        Text(CurrencyFormatter.formatVnd(statement.closingBalance), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = RoyalBlue)
                    }

                    HorizontalDivider(Modifier.padding(vertical = 6.dp), color = CardBorder)

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SoftBlueTint,
                        border = BorderStroke(0.8.dp, Color(0xFFBFDBFE)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "BẢO CHỨNG ĐIỆN TỬ · DIGITAL CERTIFIED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBlue,
                                )
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = RoyalBlue,
                                    modifier = Modifier.size(12.dp),
                                )
                            }
                            Text(
                                text = statement.digitalVerificationCode,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = MidnightNavy,
                            )
                        }
                    }
                }
            }
        },
    )
}

private fun categoryVectorIcon(categoryId: String): ImageVector = when {
    categoryId.contains("bill", ignoreCase = true) -> MEBankingIcons.Zap
    categoryId.contains("atm", ignoreCase = true) || categoryId.contains("cash", ignoreCase = true) -> MEBankingIcons.Banknote
    categoryId.contains("shop", ignoreCase = true) -> MEBankingIcons.ShoppingBag
    categoryId.contains("food", ignoreCase = true) -> Icons.Rounded.Restaurant
    categoryId.contains("travel", ignoreCase = true) -> MEBankingIcons.Car
    categoryId.contains("transfer", ignoreCase = true) -> MEBankingIcons.Transfer
    else -> Icons.Rounded.Category
}
