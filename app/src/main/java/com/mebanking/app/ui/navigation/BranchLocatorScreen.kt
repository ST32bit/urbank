package com.mebanking.app.ui.navigation

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalAtm
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.domain.model.navigation.BankLocation
import com.mebanking.app.domain.model.navigation.BranchDistance
import com.mebanking.app.domain.model.navigation.BranchFilter
import com.mebanking.app.domain.model.navigation.toBankLocation
import com.mebanking.app.ui.theme.ChampagneRose
import com.mebanking.app.ui.theme.CosmicActionGradient
import com.mebanking.app.ui.theme.CosmicBorderSubtle
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicCardSurface
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicEmeraldBg
import com.mebanking.app.ui.theme.CosmicEmeraldText
import com.mebanking.app.ui.theme.CosmicInputBg
import com.mebanking.app.ui.theme.CosmicNebulaBackground
import com.mebanking.app.ui.theme.TextPrimaryDark
import com.mebanking.app.ui.theme.TextSecondaryDark
import com.mebanking.app.ui.theme.rememberIsDarkTheme

// MEbanking Luxury Light-Mode Tokens
private val MidnightNavy = Color(0xFF0F172A)
private val RoyalBlue = Color(0xFF1E3A8A)
private val EmeraldText = Color(0xFF059669)
private val EmeraldBg = Color(0xFFECFDF5)
private val IceSlateBg = Color(0xFFF1F5F9)
private val SoftBlueTint = Color(0xFFEFF6FF)
private val CoolGray = Color(0xFF64748B)
private val BodySlate = Color(0xFF475569)
private val CardBorder = Color(0xFFE2E8F0)

@Composable
fun BranchLocatorScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BranchLocatorViewModel = viewModel(
        factory = BranchLocatorViewModel.factory(LocalContext.current),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BranchLocatorContent(
        uiState = uiState,
        onBack = onBack,
        onSearchQueryChanged = viewModel::onSearchQueryChanged,
        onFilterSelected = viewModel::onFilterSelected,
        onBranchSelected = viewModel::onBranchSelected,
        onNavigateToBranch = viewModel::onNavigateToBranch,
        modifier = modifier,
    )
}

@Composable
fun BranchLocatorContent(
    uiState: BranchLocatorUiState,
    onBack: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onFilterSelected: (BranchFilter) -> Unit,
    onBranchSelected: (BranchDistance) -> Unit,
    onNavigateToBranch: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var zoom by remember { mutableFloatStateOf(1.0f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var isListView by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val realMapController = remember { RealMapController() }
    val hasInternet = remember(context) { isNetworkAvailable(context) }
    var useLiveMap by remember(hasInternet) { mutableStateOf(hasInternet) }
    val isDark = rememberIsDarkTheme()

    Box(modifier = modifier.fillMaxSize()) {
        if (isListView) {
            // List Mode: Nearest Branches & ATMs
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (isDark) Color.Transparent else IceSlateBg),
            ) {
                if (isDark) {
                    CosmicNebulaBackground()
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 180.dp,
                        bottom = 28.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(uiState.branches, key = { it.branch.id }) { item ->
                        val location = item.toBankLocation()
                        val isSelected = uiState.selectedBranch?.branch?.id == item.branch.id
                        Surface(
                            onClick = {
                                onBranchSelected(item)
                                onNavigateToBranch(item.branch.id)
                                zoom = 1.0f
                                panOffset = Offset.Zero
                                isListView = false
                            },
                            shape = RoundedCornerShape(18.dp),
                            color = if (isDark) CosmicCardSurface else Color.White,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = when {
                                    isSelected && isDark -> ChampagneRose
                                    isSelected -> RoyalBlue
                                    isDark -> CosmicBorderSubtle
                                    else -> CardBorder
                                },
                            ),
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
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .background(
                                            when {
                                                isDark -> CosmicControlBg
                                                location.is247 -> EmeraldBg
                                                else -> SoftBlueTint
                                            },
                                            RoundedCornerShape(12.dp),
                                        ),
                                ) {
                                    Icon(
                                        imageVector = if (location.is247) Icons.Rounded.LocalAtm else Icons.Rounded.AccountBalance,
                                        contentDescription = null,
                                        tint = when {
                                            location.is247 -> if (isDark) CosmicEmeraldText else EmeraldText
                                            isDark -> ChampagneRose
                                            else -> RoyalBlue
                                        },
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = location.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) TextPrimaryDark else MidnightNavy,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = location.address,
                                        fontSize = 12.sp,
                                        color = if (isDark) TextSecondaryDark else CoolGray,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "${location.distanceText} • ${location.durationText}",
                                        style = TextStyle(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isDark) ChampagneRose else RoyalBlue,
                                            fontFeatureSettings = "tnum",
                                        ),
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isDark) CosmicEmeraldBg else EmeraldBg,
                                ) {
                                    Text(
                                        text = location.badgeText,
                                        color = if (isDark) CosmicEmeraldText else EmeraldText,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // 1. Live OpenStreetMap (when online) or Offline Vector Map fallback
            if (useLiveMap) {
                RealMapView(
                    userLocation = uiState.userLocation,
                    branches = uiState.branches,
                    selectedBranch = uiState.selectedBranch,
                    currentRoute = uiState.currentRoute,
                    onBranchClick = { branch ->
                        onBranchSelected(branch)
                        onNavigateToBranch(branch.branch.id)
                    },
                    controller = realMapController,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                OfflineMapView(
                    userLocation = uiState.userLocation,
                    roadGraph = uiState.roadGraph,
                    branches = uiState.branches,
                    selectedBranch = uiState.selectedBranch,
                    currentRoute = uiState.currentRoute,
                    onBranchClick = { branch ->
                        onBranchSelected(branch)
                        onNavigateToBranch(branch.branch.id)
                    },
                    zoom = zoom,
                    panOffset = panOffset,
                    onTransform = { zChange, pChange ->
                        zoom = (zoom * zChange).coerceIn(MapProjection.MIN_ZOOM, MapProjection.MAX_ZOOM)
                        panOffset += pChange
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        // 2. Top Floating Search Card
        TopFloatingSearchCard(
            searchQuery = uiState.searchQuery,
            onSearchQueryChanged = onSearchQueryChanged,
            currentFilter = uiState.filter,
            onFilterSelected = onFilterSelected,
            isListView = isListView,
            onToggleListView = { isListView = !isListView },
            onBack = onBack,
            isDark = isDark,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp, start = 16.dp, end = 16.dp)
                .fillMaxWidth(),
        )

        // 2b. Map Mode Pill (Thực tế OSM / Offline Vector)
        if (!isListView) {
            Surface(
                onClick = { useLiveMap = !useLiveMap },
                shape = RoundedCornerShape(16.dp),
                color = if (isDark) CosmicCardSolid.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else CardBorder),
                shadowElevation = if (isDark) 0.dp else 3.dp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(top = 148.dp, start = 16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                color = if (useLiveMap) {
                                    if (isDark) CosmicEmeraldText else EmeraldText
                                } else {
                                    if (isDark) TextSecondaryDark else CoolGray
                                },
                                shape = CircleShape,
                            ),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (useLiveMap) "Bản đồ thực tế (OSM)" else "Bản đồ Offline",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) TextPrimaryDark else MidnightNavy,
                    )
                }
            }
        }

        // 3. Floating Map Controls on right (positioned cleanly above bottom card)
        if (!isListView) {
            FloatingMapControls(
                onZoomIn = {
                    if (useLiveMap) {
                        realMapController.zoomIn()
                    } else {
                        zoom = (zoom * 1.3f).coerceIn(MapProjection.MIN_ZOOM, MapProjection.MAX_ZOOM)
                    }
                },
                onZoomOut = {
                    if (useLiveMap) {
                        realMapController.zoomOut()
                    } else {
                        zoom = (zoom / 1.3f).coerceIn(MapProjection.MIN_ZOOM, MapProjection.MAX_ZOOM)
                    }
                },
                onRecenter = {
                    if (useLiveMap) {
                        realMapController.recenter(uiState.userLocation)
                    } else {
                        zoom = 1.0f
                        panOffset = Offset.Zero
                    }
                },
                isDark = isDark,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(
                        end = 16.dp,
                        bottom = if (uiState.selectedBranch != null) 288.dp else 28.dp,
                    ),
            )
        }

        // 4. Loading indicator overlay
        if (uiState.isLoading) {
            CircularProgressIndicator(
                color = if (isDark) ChampagneRose else RoyalBlue,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(44.dp),
            )
        }

        // 5. Bottom Location Card (only in Map view)
        AnimatedVisibility(
            visible = !isListView && uiState.selectedBranch != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            uiState.selectedBranch?.let { selected ->
                AnimatedContent(
                    targetState = selected.toBankLocation(),
                    label = "selectedLocation",
                ) { location ->
                    BottomLocationCard(
                        location = location,
                        onCallClick = {
                            val dialIntent = Intent(
                                Intent.ACTION_DIAL,
                                Uri.parse("tel:${location.phone}"),
                            )
                            runCatching { context.startActivity(dialIntent) }
                        },
                        onDirectionsClick = {
                            onNavigateToBranch(location.id)
                            val mapIntent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(location.googleMapsUrl),
                            )
                            runCatching { context.startActivity(mapIntent) }
                        },
                        isDark = isDark,
                    )
                }
            }
        }
    }
}

private fun isNetworkAvailable(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

@Composable
private fun TopFloatingSearchCard(
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    currentFilter: BranchFilter,
    onFilterSelected: (BranchFilter) -> Unit,
    isListView: Boolean,
    onToggleListView: () -> Unit,
    onBack: () -> Unit,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val filters = listOf(
        BranchFilter.ALL to "Tất cả",
        BranchFilter.BRANCH_ONLY to "Chi nhánh",
        BranchFilter.ATM_ONLY to "ATM 24/7",
        BranchFilter.CDM_ONLY to "Nạp tiền CDM",
    )

    Surface(
        modifier = modifier.then(
            if (isDark) {
                Modifier
            } else {
                Modifier.shadow(
                    elevation = 6.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = MidnightNavy.copy(alpha = 0.08f),
                    spotColor = MidnightNavy.copy(alpha = 0.08f),
                )
            }
        ),
        shape = RoundedCornerShape(22.dp),
        color = if (isDark) CosmicCardSolid.copy(alpha = 0.94f) else Color.White,
        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else CardBorder),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Row 1: Back + Search Input + View Mode Toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = if (isDark) CosmicControlBg else Color.Transparent,
                    modifier = Modifier.size(38.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Quay lại",
                            tint = if (isDark) TextPrimaryDark else MidnightNavy,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isDark) CosmicInputBg else Color(0xFFF8FAFC),
                    border = BorderStroke(0.8.dp, if (isDark) CosmicBorderSubtle else CardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = if (isDark) ChampagneRose else CoolGray,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Tìm chi nhánh, ATM...",
                                    fontSize = 13.5.sp,
                                    color = if (isDark) TextSecondaryDark else CoolGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChanged,
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isDark) TextPrimaryDark else MidnightNavy,
                                ),
                                cursorBrush = SolidColor(if (isDark) ChampagneRose else RoyalBlue),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChanged("") },
                                modifier = Modifier.size(24.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Xóa",
                                    tint = if (isDark) TextSecondaryDark else CoolGray,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }

                Surface(
                    onClick = onToggleListView,
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDark) CosmicControlBg else IceSlateBg,
                    border = if (isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isListView) Icons.Rounded.Map else Icons.AutoMirrored.Rounded.List,
                            contentDescription = if (isListView) "Xem bản đồ" else "Xem danh sách",
                            tint = if (isDark) ChampagneRose else MidnightNavy,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Row 2: Horizontal Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(filters) { (filter, label) ->
                    val isSelected = currentFilter == filter
                    Surface(
                        onClick = { onFilterSelected(filter) },
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            isDark && isSelected -> ChampagneRose.copy(alpha = 0.18f)
                            isDark -> CosmicControlBg
                            isSelected -> MidnightNavy
                            else -> Color.White
                        },
                        border = when {
                            isDark && isSelected -> BorderStroke(1.2.dp, ChampagneRose)
                            isDark -> BorderStroke(1.dp, CosmicBorderSubtle)
                            isSelected -> null
                            else -> BorderStroke(1.dp, Color(0xFFCBD5E1))
                        },
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = when {
                                isDark && isSelected -> ChampagneRose
                                isDark -> TextSecondaryDark
                                isSelected -> Color.White
                                else -> BodySlate
                            },
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingMapControls(
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onRecenter: () -> Unit,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.End,
    ) {
        Surface(
            onClick = onZoomIn,
            shape = RoundedCornerShape(14.dp),
            color = if (isDark) CosmicCardSolid.copy(alpha = 0.94f) else Color.White,
            shadowElevation = if (isDark) 0.dp else 4.dp,
            border = BorderStroke(0.8.dp, if (isDark) CosmicBorderSubtle else CardBorder),
            modifier = Modifier.size(44.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("+", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = if (isDark) TextPrimaryDark else MidnightNavy)
            }
        }

        Surface(
            onClick = onZoomOut,
            shape = RoundedCornerShape(14.dp),
            color = if (isDark) CosmicCardSolid.copy(alpha = 0.94f) else Color.White,
            shadowElevation = if (isDark) 0.dp else 4.dp,
            border = BorderStroke(0.8.dp, if (isDark) CosmicBorderSubtle else CardBorder),
            modifier = Modifier.size(44.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("−", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = if (isDark) TextPrimaryDark else MidnightNavy)
            }
        }

        Surface(
            onClick = onRecenter,
            shape = RoundedCornerShape(14.dp),
            color = if (isDark) CosmicControlBg else SoftBlueTint,
            shadowElevation = if (isDark) 0.dp else 4.dp,
            border = BorderStroke(1.dp, if (isDark) ChampagneRose.copy(alpha = 0.5f) else Color(0xFFBFDBFE)),
            modifier = Modifier.size(44.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = "Vị trí của tôi",
                    tint = if (isDark) ChampagneRose else RoyalBlue,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun BottomLocationCard(
    location: BankLocation,
    onCallClick: () -> Unit,
    onDirectionsClick: () -> Unit,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isDark) {
                    Modifier
                } else {
                    Modifier.shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = MidnightNavy.copy(alpha = 0.10f),
                        spotColor = MidnightNavy.copy(alpha = 0.10f),
                    )
                }
            ),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) CosmicCardSolid.copy(alpha = 0.96f) else Color.White,
        ),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Row 1: Name + Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = location.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) TextPrimaryDark else MidnightNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                Spacer(Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDark) CosmicEmeraldBg else EmeraldBg,
                ) {
                    Text(
                        text = location.badgeText,
                        color = if (isDark) CosmicEmeraldText else EmeraldText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // Row 2: Address
            Text(
                text = location.address,
                fontSize = 13.sp,
                color = if (isDark) TextSecondaryDark else CoolGray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.height(12.dp))

            // Row 3: Open Hours & Hotline
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = if (isDark) TextSecondaryDark else CoolGray,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = location.openHours,
                        fontSize = 13.sp,
                        color = if (isDark) Color(0xFFCBD5E1) else BodySlate,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.clickable(onClick = onCallClick),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Phone,
                        contentDescription = null,
                        tint = if (isDark) ChampagneRose else RoyalBlue,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = location.phone,
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) ChampagneRose else RoyalBlue,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Row 4: Dynamic Distance & Walking Duration
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                    contentDescription = null,
                    tint = if (isDark) ChampagneRose else RoyalBlue,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = location.distanceText,
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) ChampagneRose else RoyalBlue,
                        fontFeatureSettings = "tnum",
                    ),
                )
                Text(
                    text = " • ${location.durationText}",
                    style = TextStyle(
                        fontSize = 13.sp,
                        color = if (isDark) TextSecondaryDark else CoolGray,
                        fontFeatureSettings = "tnum",
                    ),
                )
            }

            Spacer(Modifier.height(16.dp))

            // Row 5: Action Buttons (Call 38% + Directions 62%)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onCallClick,
                    shape = RoundedCornerShape(14.dp),
                    border = if (isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) CosmicControlBg else SoftBlueTint,
                        contentColor = if (isDark) ChampagneRose else RoyalBlue,
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(0.38f)
                        .height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Phone,
                        contentDescription = null,
                        tint = if (isDark) ChampagneRose else RoyalBlue,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Gọi điện",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) ChampagneRose else RoyalBlue,
                    )
                }

                Spacer(Modifier.width(10.dp))

                if (isDark) {
                    Surface(
                        onClick = onDirectionsClick,
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .weight(0.62f)
                            .height(48.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(CosmicActionGradient)
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Navigation,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Chỉ đường",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = onDirectionsClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalBlue,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        modifier = Modifier
                            .weight(0.62f)
                            .height(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Navigation,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Chỉ đường",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}
