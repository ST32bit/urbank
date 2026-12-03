package com.urbank.app.ui.analytics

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.TableChart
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.urbank.app.UrBankApplication
import com.urbank.app.data.local.entity.TransactionEntity
import com.urbank.app.domain.util.CurrencyFormatter
import com.urbank.app.ui.common.DocumentExportHelper
import com.urbank.app.ui.home.UrBankIcons
import com.urbank.app.ui.theme.ChampagneMetallicGradient
import com.urbank.app.ui.theme.ChampagneMetallicStart
import com.urbank.app.ui.theme.ChampagneRose
import com.urbank.app.ui.theme.CosmicAmberGold
import com.urbank.app.ui.theme.CosmicBorderSubtle
import com.urbank.app.ui.theme.CosmicCardSolid
import com.urbank.app.ui.theme.CosmicCardSurface
import com.urbank.app.ui.theme.CosmicControlBg
import com.urbank.app.ui.theme.CosmicCrimsonAlert
import com.urbank.app.ui.theme.CosmicEmeraldBg
import com.urbank.app.ui.theme.CosmicEmeraldText
import com.urbank.app.ui.theme.CosmicInputBg
import com.urbank.app.ui.theme.CosmicNebulaBackground
import com.urbank.app.ui.theme.CosmicTopBar
import com.urbank.app.ui.theme.TextOnChampagne
import com.urbank.app.ui.theme.TextPrimaryDark
import com.urbank.app.ui.theme.TextSecondaryDark
import com.urbank.app.ui.theme.rememberIsDarkTheme
import kotlin.math.roundToInt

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
        val app = LocalContext.current.applicationContext as UrBankApplication
        viewModel(factory = app.container.viewModelFactory)
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val isDark = rememberIsDarkTheme()
    val cardBg = if (isDark) CosmicCardSurface else Color.White
    val cardBorder = if (isDark) CosmicBorderSubtle else CardBorder
    val primaryInk = if (isDark) TextPrimaryDark else MidnightNavy
    val secondaryInk = if (isDark) TextSecondaryDark else CoolGray
    val tintBg = if (isDark) CosmicControlBg.copy(alpha = 0.75f) else SoftBlueTint
    val tintInk = if (isDark) ChampagneRose else RoyalBlue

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
            .then(if (isDark) Modifier else Modifier.background(Color(0xFFF8FAFC))),
    ) {
        if (isDark) {
            CosmicNebulaBackground(modifier = Modifier.fillMaxSize())
        }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Column(modifier = Modifier.background(Color.Transparent)) {
                    if (isDark) {
                        CosmicTopBar(
                            title = "Phân tích chi tiêu",
                            subtitle = "Phân tích dòng tiền & Ngân sách",
                            onBack = onBack,
                            actions = {
                                Surface(
                                    onClick = viewModel::generateEStatement,
                                    shape = RoundedCornerShape(999.dp),
                                    color = ChampagneRose.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, ChampagneRose.copy(alpha = 0.65f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Icon(
                                            imageVector = UrBankIcons.Statement,
                                            contentDescription = null,
                                            tint = ChampagneRose,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = "Xuất sao kê",
                                            fontWeight = FontWeight.SemiBold,
                                            color = ChampagneRose,
                                            fontSize = 12.sp,
                                        )
                                    }
                                }
                            },
                        )
                    } else {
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
                                    border = BorderStroke(1.dp, Color(0xFFDBEAFE)),
                                    modifier = Modifier.padding(end = 14.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Icon(
                                            imageVector = UrBankIcons.Statement,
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
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(top = 2.dp, bottom = 10.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isDark) CosmicCardSolid else SegmentedBg,
                            border = if (isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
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
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .then(
                                                when {
                                                    isDark && isSelected -> Modifier.background(ChampagneMetallicGradient)
                                                    !isDark && isSelected -> Modifier.background(Color.White)
                                                    else -> Modifier
                                                },
                                            )
                                            .clickable { viewModel.onPeriodSelected(period) }
                                            .padding(vertical = 9.dp),
                                    ) {
                                        Text(
                                            text = period.label,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = when {
                                                isDark && isSelected -> TextOnChampagne
                                                isDark -> TextSecondaryDark
                                                isSelected -> primaryInk
                                                else -> secondaryInk
                                            },
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth(),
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
                    CircularProgressIndicator(color = if (isDark) ChampagneRose else RoyalBlue)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item {
                        NetCashFlowCard(
                            uiState = uiState,
                            isDark = isDark,
                        )
                    }

                    item {
                        SpendingBreakdownCard(
                            categories = uiState.categories,
                            totalExpense = uiState.totalExpense,
                            isDark = isDark,
                        )
                    }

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

    uiState.statementPreview?.let { stmt ->
        OfficialEStatementDialog(
            isDark = isDark,
            statement = stmt,
            transactions = uiState.periodTransactions,
            ownedAccountIds = uiState.accounts.map { it.id }.toSet(),
            onDismiss = viewModel::dismissEStatement,
        )
    }
}

@Composable
fun NetCashFlowCard(
    uiState: SpendingAnalyticsUiState,
    isDark: Boolean = false,
) {
    val netSavings = uiState.netSavings
    val statusLabel = when {
        netSavings > 0L -> "TIẾT KIỆM TỐT"
        netSavings < 0L -> "CHI VƯỢT THU"
        else -> "CÂN BẰNG"
    }
    val (badgeBg, badgeBorder, badgeText) = when {
        netSavings > 0L -> Triple(
            if (isDark) CosmicEmeraldBg else Color(0xFFEFF6FF),
            if (isDark) CosmicEmeraldText.copy(alpha = 0.4f) else Color(0xFFBFDBFE),
            if (isDark) CosmicEmeraldText else Color(0xFF1E3A8A),
        )
        netSavings < 0L -> Triple(
            if (isDark) ChampagneRose.copy(alpha = 0.18f) else Color(0xFFFDF8EE),
            if (isDark) ChampagneRose.copy(alpha = 0.55f) else Color(0xFFF3E8D2),
            if (isDark) ChampagneMetallicStart else Color(0xFF92400E),
        )
        else -> Triple(
            if (isDark) CosmicControlBg else Color(0xFFF8FAFC),
            if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0),
            if (isDark) TextSecondaryDark else Color(0xFF64748B),
        )
    }
    val formattedNet = when {
        netSavings > 0L -> "+" + CurrencyFormatter.formatVnd(netSavings)
        netSavings < 0L -> "-" + CurrencyFormatter.formatVnd(-netSavings)
        else -> CurrencyFormatter.formatVnd(0L)
    }

    val cardBg = if (isDark) CosmicCardSurface else Color.White
    val cardBorder = if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)
    val primaryInk = if (isDark) TextPrimaryDark else Color(0xFF0F172A)
    val labelInk = if (isDark) TextSecondaryDark else Color(0xFF64748B)
    val tileBg = if (isDark) CosmicInputBg else Color(0xFFF8FAFC)
    val incomeInk = if (isDark) CosmicEmeraldText else Color(0xFF1E3A8A)
    val expenseArrowInk = if (isDark) ChampagneRose else Color(0xFF475569)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = if (isDark) 0.dp else 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "DÒNG TIỀN RÒNG",
                    fontSize = 11.sp,
                    color = labelInk,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                )
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, badgeBorder),
                ) {
                    Text(
                        text = statusLabel,
                        fontSize = 11.sp,
                        color = badgeText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = formattedNet,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = primaryInk,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                QuietCashFlowTile(
                    label = "Tổng thu vào",
                    amount = "+" + CurrencyFormatter.formatVnd(uiState.totalIncome),
                    amountColor = incomeInk,
                    tileBg = tileBg,
                    tileBorder = cardBorder,
                    labelColor = labelInk,
                    circleBg = if (isDark) CosmicControlBg else Color.White,
                    isIncome = true,
                    arrowColor = incomeInk,
                    modifier = Modifier.weight(1f),
                )
                QuietCashFlowTile(
                    label = "Tổng chi ra",
                    amount = "-" + CurrencyFormatter.formatVnd(uiState.totalExpense),
                    amountColor = primaryInk,
                    tileBg = tileBg,
                    tileBorder = cardBorder,
                    labelColor = labelInk,
                    circleBg = if (isDark) CosmicControlBg else Color.White,
                    isIncome = false,
                    arrowColor = expenseArrowInk,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun QuietCashFlowTile(
    label: String,
    amount: String,
    amountColor: Color,
    tileBg: Color,
    tileBorder: Color,
    labelColor: Color,
    circleBg: Color,
    isIncome: Boolean,
    arrowColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = tileBg,
        border = BorderStroke(1.dp, tileBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = circleBg,
                border = BorderStroke(1.dp, tileBorder),
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    ThinDiagonalArrowIcon(
                        isDownLeft = isIncome,
                        tint = arrowColor,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    color = labelColor,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = amount,
                    fontSize = if (amount.length > 13) 12.5.sp else 14.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = amountColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            }
        }
    }
}

@Composable
private fun ThinDiagonalArrowIcon(
    isDownLeft: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val stroke = 1.5.dp.toPx()
        val pad = size.minDimension * 0.22f
        val left = pad
        val top = pad
        val right = size.width - pad
        val bottom = size.height - pad
        val headLen = size.minDimension * 0.30f

        if (isDownLeft) {
            drawLine(
                color = tint,
                start = Offset(right, top),
                end = Offset(left, bottom),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = tint,
                start = Offset(left, bottom - headLen),
                end = Offset(left, bottom),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = tint,
                start = Offset(left + headLen, bottom),
                end = Offset(left, bottom),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        } else {
            drawLine(
                color = tint,
                start = Offset(left, bottom),
                end = Offset(right, top),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = tint,
                start = Offset(right - headLen, top),
                end = Offset(right, top),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = tint,
                start = Offset(right, top + headLen),
                end = Offset(right, top),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun ThinLightningIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.56f, h * 0.12f)
            lineTo(w * 0.24f, h * 0.54f)
            lineTo(w * 0.50f, h * 0.54f)
            lineTo(w * 0.44f, h * 0.88f)
            lineTo(w * 0.76f, h * 0.46f)
            lineTo(w * 0.50f, h * 0.46f)
            close()
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

@Composable
private fun ThinWalletCardIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val stroke = 1.5.dp.toPx()
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.14f, h * 0.24f),
            size = Size(w * 0.72f, h * 0.52f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = stroke),
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.14f, h * 0.40f),
            end = Offset(w * 0.86f, h * 0.40f),
            strokeWidth = stroke,
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.60f, h * 0.58f),
            end = Offset(w * 0.74f, h * 0.58f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun SpendingBreakdownCard(
    categories: List<SpendingCategory>,
    totalExpense: Long,
    isDark: Boolean = false,
) {
    val quietLuxuryDonutColors = remember(isDark) {
        if (isDark) {
            listOf(
                ChampagneRose,
                CosmicAmberGold,
                CosmicEmeraldText,
                Color(0xFF60A5FA),
                TextSecondaryDark,
            )
        } else {
            listOf(
                Color(0xFF1E3A8A),
                Color(0xFFC59B27),
                Color(0xFF475569),
                Color(0xFF92400E),
                Color(0xFF94A3B8),
            )
        }
    }
    val quietLuxuryRowStyles = remember(isDark) {
        listOf(
            Triple(
                if (isDark) CosmicControlBg.copy(alpha = 0.75f) else Color(0xFFEFF6FF),
                if (isDark) ChampagneRose else Color(0xFF1E3A8A),
                if (isDark) ChampagneRose else Color(0xFF1E3A8A),
            ),
            Triple(
                if (isDark) CosmicControlBg.copy(alpha = 0.75f) else Color(0xFFFDF8EE),
                if (isDark) CosmicAmberGold else Color(0xFF92400E),
                if (isDark) CosmicAmberGold else Color(0xFF92400E),
            ),
            Triple(
                if (isDark) CosmicControlBg.copy(alpha = 0.75f) else Color(0xFFF8FAFC),
                if (isDark) CosmicEmeraldText else Color(0xFF475569),
                if (isDark) CosmicEmeraldText else Color(0xFF475569),
            ),
        )
    }

    var showBarChart by remember { mutableStateOf(false) }

    val roundedPercents = remember(categories) {
        computeExactRoundedPercents(categories.map { it.percentage })
    }

    val cardBg = if (isDark) CosmicCardSurface else Color.White
    val cardBorder = if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)
    val primaryInk = if (isDark) TextPrimaryDark else Color(0xFF0F172A)
    val secondaryInk = if (isDark) TextSecondaryDark else Color(0xFF64748B)
    val dividerColor = if (isDark) Color.White.copy(alpha = 0.06f) else Color(0xFFF1F5F9)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = if (isDark) 0.dp else 2.dp,
        modifier = Modifier.fillMaxWidth(),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        onClick = { showBarChart = !showBarChart },
                        shape = RoundedCornerShape(999.dp),
                        color = if (isDark) CosmicControlBg else Color(0xFFF1F5F9),
                        border = BorderStroke(1.dp, cardBorder),
                    ) {
                        Text(
                            text = if (showBarChart) "Biểu đồ tròn" else "Biểu đồ cột",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) ChampagneRose else RoyalBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            if (showBarChart && categories.isNotEmpty()) {
                val maxCatAmount = categories.maxOfOrNull { it.totalAmount }?.coerceAtLeast(1L) ?: 1L
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    categories.forEachIndexed { idx, cat ->
                        val barColor = quietLuxuryDonutColors[idx % quietLuxuryDonutColors.size]
                        val pct = roundedPercents.getOrElse(idx) { (cat.percentage * 100f).roundToInt() }
                        val barFraction = (cat.totalAmount.toFloat() / maxCatAmount.toFloat()).coerceIn(0.06f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "${cat.emoji} ${cat.name}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = primaryInk,
                                )
                                Text(
                                    text = "$pct% • ${CurrencyFormatter.formatVnd(cat.totalAmount)}",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = barColor,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(dividerColor),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(barFraction)
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(barColor),
                                )
                            }
                        }
                    }
                }
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(185.dp),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidthPx = 16.dp.toPx()
                        val diameter = size.minDimension - strokeWidthPx
                        val radius = diameter / 2f
                        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                        val arcSize = Size(diameter, diameter)

                        drawCircle(
                            color = dividerColor,
                            radius = radius,
                            style = Stroke(width = strokeWidthPx),
                        )

                        if (categories.isNotEmpty()) {
                            var startAngle = -90f
                            val gapAngle = if (categories.size > 1) 6f else 0f
                            categories.forEachIndexed { idx, cat ->
                                val sweep = 360f * cat.percentage
                                if (sweep > 0f) {
                                    val sliceColor = quietLuxuryDonutColors[idx % quietLuxuryDonutColors.size]
                                    drawArc(
                                        color = sliceColor,
                                        startAngle = startAngle + gapAngle / 2f,
                                        sweepAngle = (sweep - gapAngle).coerceAtLeast(1f),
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
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = primaryInk,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                    }
                }
            }

            if (categories.isNotEmpty()) {
                Spacer(Modifier.height(18.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    categories.forEachIndexed { idx, cat ->
                        val (squircleBg, iconTint, pctColor) = quietLuxuryRowStyles[idx.coerceAtMost(quietLuxuryRowStyles.lastIndex)]
                        val pct = roundedPercents.getOrElse(idx) { (cat.percentage * 100f).roundToInt() }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(squircleBg),
                            ) {
                                if (idx == 0) {
                                    ThinLightningIcon(
                                        tint = iconTint,
                                        modifier = Modifier.size(20.dp),
                                    )
                                } else {
                                    ThinWalletCardIcon(
                                        tint = iconTint,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cat.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = primaryInk,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "${cat.transactionCount} giao dịch • $pct% tổng chi",
                                    fontSize = 12.sp,
                                    color = secondaryInk,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = CurrencyFormatter.formatVnd(cat.totalAmount),
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryInk,
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "$pct%",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = pctColor,
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                )
                            }
                        }

                        if (idx < categories.lastIndex) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = dividerColor,
                            )
                        }
                    }
                }
            } else {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Chưa có dữ liệu chi tiêu trong kỳ",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = primaryInk,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Các giao dịch chi tiêu mới của bạn sẽ được phân tích tự động tại đây.",
                    fontSize = 12.sp,
                    color = secondaryInk,
                )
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
            if (isDark) CosmicEmeraldBg else EmeraldSafeBg,
            if (isDark) CosmicEmeraldText else EmeraldSafeText,
            Brush.horizontalGradient(listOf(if (isDark) ChampagneRose else TealAccent, if (isDark) CosmicEmeraldText else Color(0xFF10B981))),
        )
        BudgetStatus.WARNING -> Triple(
            if (isDark) ChampagneRose.copy(alpha = 0.18f) else Color(0xFFFEF3C7),
            if (isDark) CosmicAmberGold else AmberAccent,
            Brush.horizontalGradient(listOf(ChampagneRose, CosmicAmberGold)),
        )
        BudgetStatus.DANGER -> Triple(
            if (isDark) Color(0xFF450A0A).copy(alpha = 0.7f) else Color(0xFFFEE2E2),
            if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
            Brush.horizontalGradient(listOf(CosmicCrimsonAlert, Color(0xFFFB7185))),
        )
    }

    Card(
        shape = RoundedCornerShape(18.dp),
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
                            imageVector = UrBankIcons.Target,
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

            if (uiState.budgetStatus == BudgetStatus.DANGER || uiState.budgetStatus == BudgetStatus.WARNING) {
                Spacer(Modifier.height(10.dp))
                val overAmount = (uiState.totalExpense - uiState.monthlyBudget).coerceAtLeast(0L)
                val alertMsg = if (uiState.budgetStatus == BudgetStatus.DANGER) {
                    "⚠️ Cảnh báo: Bạn đã chi vượt ngân sách tháng ${CurrencyFormatter.formatVnd(overAmount)}!"
                } else {
                    "⚠️ Lưu ý: Chi tiêu đã đạt $usedPercent% hạn mức ngân sách tháng."
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = badgeBg,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = alertMsg,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }

    if (showBudgetDialog) {
        BudgetAdjustDialog(
            isDark = isDark,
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
                            imageVector = UrBankIcons.Savings,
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
                            imageVector = UrBankIcons.ChevronRight,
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
                    .background(if (isDark) CosmicControlBg else SegmentedBg),
            ) {
                if (progress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (isDark) ChampagneMetallicGradient else Brush.horizontalGradient(listOf(RoyalBlue, SapphireBlue)),
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun BudgetAdjustDialog(
    isDark: Boolean,
    currentBudget: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit,
) {
    val presets = listOf(10_000_000L, 15_000_000L, 20_000_000L, 30_000_000L)
    var selectedBudget by remember { mutableStateOf(currentBudget) }
    val primaryInk = if (isDark) TextPrimaryDark else MidnightNavy
    val secondaryInk = if (isDark) TextSecondaryDark else CoolGray

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CosmicCardSolid else Color.White,
        title = { Text("Điều chỉnh Ngân sách Tháng", fontWeight = FontWeight.Bold, color = primaryInk) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Chọn hạn mức chi tiêu định mức hàng tháng:", fontSize = 12.sp, color = secondaryInk)
                presets.forEach { preset ->
                    val isSelected = selectedBudget == preset
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            isDark && isSelected -> ChampagneRose.copy(alpha = 0.18f)
                            isDark -> CosmicInputBg
                            isSelected -> SoftBlueTint
                            else -> Color(0xFFF8FAFC)
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                isDark && isSelected -> ChampagneRose
                                isDark -> CosmicBorderSubtle
                                isSelected -> RoyalBlue
                                else -> CardBorder
                            },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedBudget = preset },
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                CurrencyFormatter.formatVnd(preset),
                                fontWeight = FontWeight.Bold,
                                color = primaryInk,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Đã chọn",
                                    tint = if (isDark) ChampagneRose else RoyalBlue,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedBudget) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) ChampagneMetallicStart else RoyalBlue,
                    contentColor = if (isDark) TextOnChampagne else Color.White,
                ),
            ) {
                Text("Lưu hạn mức", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy", color = secondaryInk) }
        },
    )
}

@Composable
private fun OfficialEStatementDialog(
    isDark: Boolean,
    statement: EStatementData,
    transactions: List<TransactionEntity> = emptyList(),
    ownedAccountIds: Set<Long> = emptySet(),
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val primaryInk = if (isDark) TextPrimaryDark else MidnightNavy
    val secondaryInk = if (isDark) TextSecondaryDark else CoolGray
    val accentColor = if (isDark) ChampagneRose else RoyalBlue

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CosmicCardSolid else Color.White,
        shape = RoundedCornerShape(24.dp),
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = {
                            DocumentExportHelper.exportTransactionsPdf(
                                context = context,
                                title = "BẢN SAO KÊ TÀI CHÍNH ĐIỆN TỬ",
                                accountLabel = statement.accountNumber,
                                accountHolder = statement.accountHolder,
                                filterLabel = statement.periodLabel,
                                totalIncome = statement.totalIncome,
                                totalExpense = statement.totalExpense,
                                closingBalance = statement.closingBalance,
                                statementCode = statement.statementCode,
                                transactions = transactions,
                                ownedAccountIds = ownedAccountIds,
                            ).onFailure {
                                Toast.makeText(context, "Không thể xuất PDF: ${it.message}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDark) ChampagneMetallicStart else RoyalBlue,
                            contentColor = if (isDark) TextOnChampagne else Color.White,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Xuất PDF", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    androidx.compose.material3.OutlinedButton(
                        onClick = {
                            DocumentExportHelper.exportTransactionsCsv(
                                context = context,
                                accountLabel = statement.accountNumber,
                                accountHolder = statement.accountHolder,
                                transactions = transactions,
                                ownedAccountIds = ownedAccountIds,
                            ).onFailure {
                                Toast.makeText(context, "Không thể xuất CSV: ${it.message}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                    ) {
                        Icon(Icons.Rounded.TableChart, null, tint = accentColor, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Xuất CSV", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = accentColor)
                    }
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Đóng sao kê", fontWeight = FontWeight.SemiBold, color = secondaryInk)
                }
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
                        .background(if (isDark) CosmicControlBg else SoftBlueTint)
                        .border(1.dp, if (isDark) CosmicBorderSubtle else Color(0xFFBFDBFE), CircleShape),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Description,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "BẢN SAO KÊ TÀI CHÍNH ĐIỆN TỬ",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = primaryInk,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "URBANK DIGITAL E-STATEMENT",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    letterSpacing = 0.8.sp,
                )
            }
        },
        text = {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) CosmicInputBg else Color(0xFFF8FAFC),
                ),
                border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else CardBorder),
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
                        Text("Mã sao kê:", fontSize = 12.sp, color = secondaryInk)
                        Text(statement.statementCode, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = primaryInk)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Chủ tài khoản:", fontSize = 12.sp, color = secondaryInk)
                        Text(statement.accountHolder, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = primaryInk)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Số tài khoản:", fontSize = 12.sp, color = secondaryInk)
                        Text(statement.accountNumber, fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = primaryInk)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Kỳ sao kê:", fontSize = 12.sp, color = secondaryInk)
                        Text(statement.periodLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = primaryInk)
                    }

                    HorizontalDivider(
                        Modifier.padding(vertical = 6.dp),
                        color = if (isDark) Color.White.copy(alpha = 0.08f) else CardBorder,
                    )

                    val inColor = if (isDark) CosmicEmeraldText else EmeraldSafeText
                    val outColor = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Tổng thu vào:", fontSize = 12.sp, color = inColor, fontWeight = FontWeight.Medium)
                        Text(
                            "+" + CurrencyFormatter.formatVnd(statement.totalIncome),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = inColor,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Tổng chi ra:", fontSize = 12.sp, color = outColor, fontWeight = FontWeight.Medium)
                        Text(
                            "-" + CurrencyFormatter.formatVnd(statement.totalExpense),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = outColor,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Số dư cuối kỳ:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = primaryInk)
                        Text(
                            CurrencyFormatter.formatVnd(statement.closingBalance),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                        )
                    }

                    HorizontalDivider(
                        Modifier.padding(vertical = 6.dp),
                        color = if (isDark) Color.White.copy(alpha = 0.08f) else CardBorder,
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isDark) CosmicControlBg else SoftBlueTint,
                        border = BorderStroke(0.8.dp, if (isDark) CosmicBorderSubtle else Color(0xFFBFDBFE)),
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
                                    color = accentColor,
                                )
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(12.dp),
                                )
                            }
                            Text(
                                text = statement.digitalVerificationCode,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = primaryInk,
                            )
                        }
                    }
                }
            }
        },
    )
}

private fun categoryVectorIcon(categoryId: String): ImageVector = when {
    categoryId.contains("bill", ignoreCase = true) -> UrBankIcons.Zap
    categoryId.contains("atm", ignoreCase = true) || categoryId.contains("cash", ignoreCase = true) -> UrBankIcons.Banknote
    categoryId.contains("shop", ignoreCase = true) -> UrBankIcons.ShoppingBag
    categoryId.contains("food", ignoreCase = true) -> Icons.Rounded.Restaurant
    categoryId.contains("travel", ignoreCase = true) -> UrBankIcons.Car
    categoryId.contains("transfer", ignoreCase = true) -> UrBankIcons.Transfer
    else -> Icons.Rounded.Category
}
