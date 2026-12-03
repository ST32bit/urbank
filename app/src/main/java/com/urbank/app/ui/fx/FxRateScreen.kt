package com.urbank.app.ui.fx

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.urbank.app.domain.model.FxCurrencyRate
import com.urbank.app.domain.model.FxTab
import com.urbank.app.domain.model.GoldRateItem
import com.urbank.app.domain.util.CurrencyFormatter
import com.urbank.app.ui.theme.CosmicAmberGold
import com.urbank.app.ui.theme.CosmicBorderSubtle
import com.urbank.app.ui.theme.CosmicCardSurface
import com.urbank.app.ui.theme.CosmicControlBg
import com.urbank.app.ui.theme.CosmicCrimsonAlert
import com.urbank.app.ui.theme.CosmicEmeraldText
import com.urbank.app.ui.theme.CosmicNebulaBackground
import com.urbank.app.ui.theme.CosmicTopBar
import com.urbank.app.ui.theme.IceMist
import com.urbank.app.ui.theme.PlatinumIce
import com.urbank.app.ui.theme.SapphireGlow
import com.urbank.app.ui.theme.StellarCyan
import com.urbank.app.ui.theme.TextPrimaryDark
import com.urbank.app.ui.theme.TextSecondaryDark
import com.urbank.app.ui.theme.cosmicOutlinedTextFieldColors
import com.urbank.app.ui.theme.rememberIsDarkTheme
import java.util.Locale

private val FxRoyalBlue = Color(0xFF1E3A8A)
private val FxMidnightNavy = Color(0xFF0F172A)
private val FxSlateBg = Color(0xFFF1F5F9)
private val FxCardBorder = Color(0xFFE2E8F0)
private val FxMutedInk = Color(0xFF64748B)
private val FxSoftBlueTint = Color(0xFFEFF6FF)
private val FxSegmentedTrack = Color(0xFFE2E8F0)
private val FxEmerald = Color(0xFF059669)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FxRateScreen(
    viewModel: FxRateViewModel,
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
                Column(modifier = Modifier.background(if (isDark) Color.Transparent else Color.White)) {
                    if (isDark) {
                        CosmicTopBar(
                            title = "Tỷ giá & Giá vàng",
                            subtitle = "Cập nhật: ${uiState.lastUpdatedText}",
                            onBack = onNavigateBack,
                            actions = {
                                Surface(
                                    onClick = viewModel::refreshRates,
                                    shape = RoundedCornerShape(999.dp),
                                    color = CosmicControlBg,
                                    border = BorderStroke(1.dp, SapphireGlow.copy(alpha = 0.32f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = "Làm mới",
                                            tint = IceMist,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Text(
                                            text = "Làm mới",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = IceMist,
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
                                        text = "Tỷ giá & Giá vàng",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = FxMidnightNavy,
                                    )
                                    Text(
                                        text = "Cập nhật: ${uiState.lastUpdatedText}",
                                        fontSize = 11.5.sp,
                                        color = FxMutedInk,
                                    )
                                }
                            },
                            navigationIcon = {
                                IconButton(onClick = onNavigateBack) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFF1F5F9))
                                            .border(0.8.dp, Color(0xFFE2E8F0), CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = "Quay lại",
                                            tint = FxMidnightNavy,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            },
                            actions = {
                                Surface(
                                    onClick = viewModel::refreshRates,
                                    shape = RoundedCornerShape(999.dp),
                                    color = FxSoftBlueTint,
                                    border = BorderStroke(1.dp, Color(0xFFDBEAFE)),
                                    modifier = Modifier.padding(end = 12.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = "Làm mới",
                                            tint = FxRoyalBlue,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Text(
                                            text = "Làm mới",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = FxRoyalBlue,
                                        )
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.White,
                            ),
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isDark) CosmicCardSurface else FxSegmentedTrack,
                        border = if (isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 12.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            FxTab.entries.forEach { tab ->
                                val isSelected = uiState.selectedTab == tab
                                Surface(
                                    onClick = { viewModel.onTabSelected(tab) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        isDark && isSelected -> SapphireGlow.copy(alpha = 0.25f)
                                        isDark -> Color.Transparent
                                        isSelected -> Color.White
                                        else -> Color.Transparent
                                    },
                                    border = if (isDark && isSelected) {
                                        BorderStroke(1.dp, StellarCyan.copy(alpha = 0.6f))
                                    } else {
                                        null
                                    },
                                    shadowElevation = if (!isDark && isSelected) 2.dp else 0.dp,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 9.dp),
                                    ) {
                                        Text(
                                            text = tab.title,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = when {
                                                isDark && isSelected -> StellarCyan
                                                isDark -> TextSecondaryDark
                                                isSelected -> FxMidnightNavy
                                                else -> FxMutedInk
                                            },
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (!isDark) {
                        HorizontalDivider(color = FxCardBorder, thickness = 0.8.dp)
                    }
                }
            },
            containerColor = if (isDark) Color.Transparent else FxSlateBg,
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                when (uiState.selectedTab) {
                    FxTab.CURRENCY -> CurrencyConverterAndTable(
                        uiState = uiState,
                        onAmountChanged = viewModel::onAmountChanged,
                        onFromCurrencySelected = viewModel::onFromCurrencySelected,
                        onToCurrencySelected = viewModel::onToCurrencySelected,
                        onSwap = viewModel::onSwapCurrencies,
                        onSearchQueryChanged = viewModel::onSearchQueryChanged,
                        isDark = isDark,
                    )

                    FxTab.GOLD -> GoldRateList(goldRates = uiState.goldRates, isDark = isDark)
                }
            }
        }
    }
}

@Composable
private fun CurrencyConverterAndTable(
    uiState: FxRateUiState,
    onAmountChanged: (String) -> Unit,
    onFromCurrencySelected: (String) -> Unit,
    onToCurrencySelected: (String) -> Unit,
    onSwap: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    isDark: Boolean,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            QuickCurrencyConverter(
                amountInput = uiState.amountInput,
                fromCurrencyCode = uiState.fromCurrencyCode,
                toCurrencyCode = uiState.toCurrencyCode,
                availableCurrencyCodes = uiState.availableCurrencyCodes,
                convertedAmount = uiState.convertedAmount,
                appliedRateLabel = uiState.appliedRateLabel,
                onAmountChanged = onAmountChanged,
                onFromCurrencySelected = onFromCurrencySelected,
                onToCurrencySelected = onToCurrencySelected,
                onSwap = onSwap,
            )
        }

        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChanged,
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = if (isDark) IceMist else FxMutedInk,
                        modifier = Modifier.size(19.dp),
                    )
                },
                placeholder = {
                    Text(
                        text = "Tìm mã ngoại tệ (USD, EUR, JPY...)",
                        fontSize = 13.5.sp,
                        color = if (isDark) TextSecondaryDark else FxMutedInk,
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChanged("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Xóa tìm kiếm",
                                tint = if (isDark) TextSecondaryDark else FxMutedInk,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = if (isDark) {
                    cosmicOutlinedTextFieldColors()
                } else {
                    OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = FxRoyalBlue,
                        unfocusedBorderColor = FxCardBorder,
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) CosmicCardSurface else Color.White,
                ),
                border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else FxCardBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 1.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Bảng tỷ giá niêm yết UrBank",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) TextPrimaryDark else FxMidnightNavy,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isDark) CosmicControlBg else FxSlateBg,
                                RoundedCornerShape(10.dp),
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Text("Ngoại tệ", fontWeight = FontWeight.Bold, fontSize = 10.5.sp, color = if (isDark) TextSecondaryDark else FxMutedInk, modifier = Modifier.weight(1.25f))
                        Text("Mua TM", fontWeight = FontWeight.Bold, fontSize = 10.5.sp, color = if (isDark) TextSecondaryDark else FxMutedInk, textAlign = TextAlign.End, modifier = Modifier.weight(0.9f))
                        Text("Mua CK", fontWeight = FontWeight.Bold, fontSize = 10.5.sp, color = if (isDark) TextSecondaryDark else FxMutedInk, textAlign = TextAlign.End, modifier = Modifier.weight(0.9f))
                        Text("Bán ra", fontWeight = FontWeight.Bold, fontSize = 10.5.sp, color = if (isDark) TextSecondaryDark else FxMutedInk, textAlign = TextAlign.End, modifier = Modifier.weight(0.95f))
                    }
                    Spacer(Modifier.height(4.dp))
                    uiState.filteredRates.forEachIndexed { idx, rate ->
                        FxRateRow(
                            rate = rate,
                            onClick = { onFromCurrencySelected(rate.code) },
                            isDark = isDark,
                        )
                        if (idx < uiState.filteredRates.lastIndex) {
                            HorizontalDivider(color = if (isDark) CosmicBorderSubtle else FxSlateBg)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FxRateRow(
    rate: FxCurrencyRate,
    onClick: () -> Unit,
    isDark: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1.25f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(rate.flagEmoji, fontSize = 20.sp)
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = rate.code,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (isDark) TextPrimaryDark else FxMidnightNavy,
                    )
                    val isUp = rate.changePercent24h >= 0
                    Text(
                        text = String.format(Locale.US, "%s%.2f%%", if (isUp) "+" else "", rate.changePercent24h),
                        style = TextStyle(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isUp) {
                                if (isDark) CosmicEmeraldText else FxEmerald
                            } else {
                                if (isDark) CosmicCrimsonAlert else Color(0xFFDC2626)
                            },
                            fontFeatureSettings = "tnum",
                        ),
                    )
                }
                Text(rate.name, fontSize = 11.sp, color = if (isDark) TextSecondaryDark else FxMutedInk)
            }
        }
        Text(
            text = String.format(Locale.US, "%,.0f", rate.buyCashVnd),
            fontSize = 12.sp,
            color = if (isDark) TextSecondaryDark else FxMutedInk,
            textAlign = TextAlign.End,
            style = TextStyle(fontFeatureSettings = "tnum"),
            modifier = Modifier.weight(0.9f),
        )
        Text(
            text = String.format(Locale.US, "%,.0f", rate.buyTransferVnd),
            fontSize = 12.sp,
            color = if (isDark) TextPrimaryDark else FxMidnightNavy,
            textAlign = TextAlign.End,
            style = TextStyle(fontFeatureSettings = "tnum"),
            modifier = Modifier.weight(0.9f),
        )
        Text(
            text = String.format(Locale.US, "%,.0f", rate.sellVnd),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDark) IceMist else FxRoyalBlue,
            textAlign = TextAlign.End,
            style = TextStyle(fontFeatureSettings = "tnum"),
            modifier = Modifier.weight(0.95f),
        )
    }
}

@Composable
private fun GoldRateList(
    goldRates: List<GoldRateItem>,
    isDark: Boolean,
) {
    val goldAccent = if (isDark) CosmicAmberGold else Color(0xFFD97706)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isDark) CosmicAmberGold.copy(alpha = 0.14f) else Color(0xFFFEF3C7).copy(alpha = 0.65f),
                border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.35f)),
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
                            .background(goldAccent.copy(alpha = 0.16f))
                            .border(0.8.dp, goldAccent.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = goldAccent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "Thị trường Vàng trong nước",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = if (isDark) TextPrimaryDark else FxMidnightNavy,
                        )
                        Text(
                            text = "Đơn vị niêm yết: VND / Lượng (1 Lượng = 10 Chỉ)",
                            fontSize = 11.sp,
                            color = if (isDark) TextSecondaryDark else FxMutedInk,
                        )
                    }
                }
            }
        }

        items(goldRates, key = { it.id }) { item ->
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) CosmicCardSurface else Color.White,
                ),
                border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else FxCardBorder),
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
                                text = item.brand,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = if (isDark) TextPrimaryDark else FxMidnightNavy,
                            )
                            Text(
                                text = item.description,
                                fontSize = 12.sp,
                                color = if (isDark) TextSecondaryDark else FxMutedInk,
                            )
                        }
                        val isUp = item.changeVnd >= 0
                        val deltaColor = if (isUp) {
                            if (isDark) CosmicEmeraldText else FxEmerald
                        } else {
                            if (isDark) CosmicCrimsonAlert else Color(0xFFDC2626)
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = deltaColor.copy(alpha = 0.14f),
                            border = BorderStroke(0.8.dp, deltaColor.copy(alpha = 0.35f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = if (isUp) Icons.AutoMirrored.Rounded.TrendingUp else Icons.AutoMirrored.Rounded.TrendingDown,
                                    contentDescription = null,
                                    tint = deltaColor,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = (if (isUp) "+" else "") + CurrencyFormatter.formatVnd(item.changeVnd),
                                    style = TextStyle(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = deltaColor,
                                        fontFeatureSettings = "tnum",
                                    ),
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = if (isDark) CosmicBorderSubtle else FxSlateBg)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text("Giá mua vào", fontSize = 11.sp, color = if (isDark) TextSecondaryDark else FxMutedInk)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = CurrencyFormatter.formatVnd(item.buyVnd),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = if (isDark) TextPrimaryDark else FxMidnightNavy,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Giá bán ra", fontSize = 11.sp, color = if (isDark) TextSecondaryDark else FxMutedInk)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = CurrencyFormatter.formatVnd(item.sellVnd),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (isDark) IceMist else FxRoyalBlue,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                    }
                }
            }
        }
    }
}
