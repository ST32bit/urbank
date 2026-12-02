package com.mebanking.app.ui.navigation

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import android.os.Looper
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalAtm
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Straight
import androidx.compose.material.icons.rounded.TurnLeft
import androidx.compose.material.icons.rounded.TurnRight
import androidx.compose.material.icons.rounded.TurnSlightLeft
import androidx.compose.material.icons.rounded.TurnSlightRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mebanking.app.ui.common.LocationResolver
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
import com.mebanking.app.domain.model.navigation.GeoPoint
import com.mebanking.app.domain.model.navigation.RouteStep
import com.mebanking.app.domain.model.navigation.TurnDirection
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
        onDemoPresetSelected = viewModel::selectDemoPreset,
        onMapLongPress = viewModel::setCustomUserLocation,
        onRealGpsLocationUpdated = viewModel::updateRealGpsLocation,
        onStartInAppNavigation = viewModel::startInAppNavigation,
        onStopInAppNavigation = viewModel::stopInAppNavigation,
        onSelectNavigationStep = viewModel::selectStep,
        onToggleWalkSimulation = viewModel::toggleWalkSimulation,
        modifier = modifier,
    )
}

@SuppressLint("MissingPermission")
@Composable
fun BranchLocatorContent(
    uiState: BranchLocatorUiState,
    onBack: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onFilterSelected: (BranchFilter) -> Unit,
    onBranchSelected: (BranchDistance) -> Unit,
    onNavigateToBranch: (Long) -> Unit,
    modifier: Modifier = Modifier,
    onDemoPresetSelected: (DemoLocationPreset) -> Unit = {},
    onMapLongPress: (GeoPoint) -> Unit = {},
    onRealGpsLocationUpdated: (Double, Double) -> Unit = { _, _ -> },
    onStartInAppNavigation: () -> Unit = {},
    onStopInAppNavigation: () -> Unit = {},
    onSelectNavigationStep: (Int) -> Unit = {},
    onToggleWalkSimulation: () -> Unit = {},
) {
    var zoom by remember { mutableFloatStateOf(1.0f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var isListView by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val realMapController = remember { RealMapController() }
    val hasInternet = remember(context) { isNetworkAvailable(context) }
    var useLiveMap by remember(hasInternet) { mutableStateOf(hasInternet) }
    val isDark = rememberIsDarkTheme()

    var hasLocationPermission by remember { mutableStateOf(LocationResolver.hasLocationPermission(context)) }
    var isLocationServiceEnabled by remember { mutableStateOf(LocationResolver.isLocationServiceEnabled(context)) }
    var permissionRequestedOnce by remember { mutableStateOf(false) }

    val applyBestLocation: () -> Unit = {
        val loc = LocationResolver.getBestLastKnownLocation(context)
        if (loc != null) {
            onRealGpsLocationUpdated(loc.latitude, loc.longitude)
            if (useLiveMap) {
                realMapController.recenter(GeoPoint(loc.latitude, loc.longitude), zoomLevel = 15.8)
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        hasLocationPermission = LocationResolver.hasLocationPermission(context)
        isLocationServiceEnabled = LocationResolver.isLocationServiceEnabled(context)
        if (hasLocationPermission && isLocationServiceEnabled) {
            applyBestLocation()
        }
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission && !permissionRequestedOnce) {
            permissionRequestedOnce = true
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
            )
        } else if (hasLocationPermission && isLocationServiceEnabled) {
            applyBestLocation()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasLocationPermission = LocationResolver.hasLocationPermission(context)
                isLocationServiceEnabled = LocationResolver.isLocationServiceEnabled(context)
                if (hasLocationPermission && isLocationServiceEnabled) {
                    applyBestLocation()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(hasLocationPermission, isLocationServiceEnabled) {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        var listener: LocationListener? = null
        if (hasLocationPermission && isLocationServiceEnabled && lm != null) {
            listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    onRealGpsLocationUpdated(location.latitude, location.longitude)
                    if (useLiveMap) {
                        realMapController.recenter(GeoPoint(location.latitude, location.longitude), zoomLevel = 15.8)
                    }
                    runCatching { lm.removeUpdates(this) }
                }

                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                override fun onProviderEnabled(provider: String) {}
                override fun onProviderDisabled(provider: String) {}
            }
            val activeListener = listener
            runCatching {
                if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2000L, 10f, activeListener, Looper.getMainLooper())
                }
                if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 2000L, 10f, activeListener, Looper.getMainLooper())
                }
            }
        }
        onDispose {
            if (listener != null && lm != null) {
                runCatching { lm.removeUpdates(listener) }
            }
        }
    }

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
                    },
                    zoom = zoom,
                    panOffset = panOffset,
                    onTransform = { zChange, pChange ->
                        zoom = (zoom * zChange).coerceIn(MapProjection.MIN_ZOOM, MapProjection.MAX_ZOOM)
                        panOffset += pChange
                    },
                    onMapLongPress = { point ->
                        onMapLongPress(point)
                        zoom = 1.0f
                        panOffset = Offset.Zero
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        // 2. Top Search Card + Demo Presets OR Turn-by-Turn Navigation Header
        if (uiState.isNavigating && !isListView) {
            InAppTurnByTurnHeader(
                steps = uiState.navigationSteps,
                currentStepIndex = uiState.currentStepIndex,
                hasArrived = uiState.hasArrived,
                branchName = uiState.selectedBranch?.branch?.name.orEmpty(),
                onStepSelected = onSelectNavigationStep,
                onClose = onStopInAppNavigation,
                isDark = isDark,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 12.dp, start = 16.dp, end = 16.dp)
                    .fillMaxWidth(),
            )
        } else {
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

            // 2b. Map Mode Pill + Quick Demo GPS Preset Strip
            if (!isListView) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .padding(top = 148.dp)
                        .fillMaxWidth(),
                ) {
                    item(key = "map_mode") {
                        Surface(
                            onClick = { useLiveMap = !useLiveMap },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isDark) CosmicCardSolid.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.94f),
                            border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else CardBorder),
                            shadowElevation = if (isDark) 0.dp else 3.dp,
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
                                    text = if (useLiveMap) "Bản đồ thực tế (OSM)" else "Offline Vector",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDark) TextPrimaryDark else MidnightNavy,
                                )
                            }
                        }
                    }

                    items(uiState.demoPresets, key = { it.id }) { preset ->
                        val isPresetActive = uiState.activePresetId == preset.id
                        Surface(
                            onClick = {
                                onDemoPresetSelected(preset)
                                zoom = 1.0f
                                panOffset = Offset.Zero
                                if (useLiveMap) {
                                    realMapController.recenter(preset.geoPoint, zoomLevel = 15.8)
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                isPresetActive && isDark -> ChampagneRose.copy(alpha = 0.22f)
                                isPresetActive -> RoyalBlue
                                isDark -> CosmicCardSolid.copy(alpha = 0.90f)
                                else -> Color.White.copy(alpha = 0.92f)
                            },
                            border = BorderStroke(
                                width = if (isPresetActive) 1.2.dp else 1.dp,
                                color = when {
                                    isPresetActive && isDark -> ChampagneRose
                                    isPresetActive -> RoyalBlue
                                    isDark -> CosmicBorderSubtle
                                    else -> CardBorder
                                },
                            ),
                            shadowElevation = if (isDark) 0.dp else 2.dp,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = null,
                                    tint = when {
                                        isPresetActive && isDark -> ChampagneRose
                                        isPresetActive -> Color.White
                                        isDark -> TextSecondaryDark
                                        else -> RoyalBlue
                                    },
                                    modifier = Modifier.size(13.dp),
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = preset.shortLabel,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isPresetActive) FontWeight.Bold else FontWeight.Medium,
                                    color = when {
                                        isPresetActive && isDark -> ChampagneRose
                                        isPresetActive -> Color.White
                                        isDark -> TextPrimaryDark
                                        else -> MidnightNavy
                                    },
                                )
                            }
                        }
                    }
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
                    hasLocationPermission = LocationResolver.hasLocationPermission(context)
                    isLocationServiceEnabled = LocationResolver.isLocationServiceEnabled(context)
                    if (!hasLocationPermission) {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                            ),
                        )
                    } else if (!isLocationServiceEnabled) {
                        runCatching { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) }
                    } else {
                        val gpsLoc = LocationResolver.getBestLastKnownLocation(context)
                        if (gpsLoc != null) {
                            onRealGpsLocationUpdated(gpsLoc.latitude, gpsLoc.longitude)
                            if (useLiveMap) {
                                realMapController.recenter(GeoPoint(gpsLoc.latitude, gpsLoc.longitude), zoomLevel = 15.8)
                            }
                        } else if (useLiveMap) {
                            realMapController.recenter(uiState.userLocation)
                        } else {
                            zoom = 1.0f
                            panOffset = Offset.Zero
                        }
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
                val nearestBranchId = uiState.branches.minByOrNull {
                    it.routeResult?.totalDistanceMeters ?: it.directDistanceMeters
                }?.branch?.id
                val activeRoute = uiState.currentRoute ?: selected.routeResult
                val activeMeters = activeRoute?.totalDistanceMeters ?: selected.directDistanceMeters
                val activeMinutes = activeRoute?.estimatedMinutes ?: selected.estimatedMinutes
                val formattedDistance = if (activeMeters >= 1000.0) {
                    val tenths = kotlin.math.round(activeMeters / 100.0).toInt()
                    "${tenths / 10}.${tenths % 10} km"
                } else {
                    "${activeMeters.toInt()} m"
                }
                val formattedDuration = "~$activeMinutes phút đi bộ"

                AnimatedContent(
                    targetState = selected.toBankLocation(),
                    label = "selectedLocation",
                ) { location ->
                    BottomLocationCard(
                        location = location,
                        overrideDistanceText = formattedDistance,
                        overrideDurationText = formattedDuration,
                        isNearest = selected.branch.id == nearestBranchId,
                        isNavigating = uiState.isNavigating,
                        isSimulatingWalk = uiState.isSimulatingWalk,
                        hasArrived = uiState.hasArrived,
                        onCallClick = {
                            val dialIntent = Intent(
                                Intent.ACTION_DIAL,
                                Uri.parse("tel:${location.phone}"),
                            )
                            runCatching { context.startActivity(dialIntent) }
                        },
                        onDirectionsClick = {
                            onStartInAppNavigation()
                        },
                        onToggleWalkSimulation = onToggleWalkSimulation,
                        onStopNavigation = onStopInAppNavigation,
                        onOpenExternalMaps = {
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

    if (!hasLocationPermission || !isLocationServiceEnabled) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = if (isDark) CosmicCardSolid else Color.White,
            titleContentColor = if (isDark) TextPrimaryDark else MidnightNavy,
            textContentColor = if (isDark) TextSecondaryDark else BodySlate,
            title = {
                Text(
                    text = "Bắt buộc bật Vị trí (GPS)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                )
            },
            text = {
                Text(
                    text = if (!hasLocationPermission) {
                        "YourBank cần quyền truy cập Vị trí để định vị vị trí thực tế của bạn, tìm các chi nhánh/ATM gần nhất và vẽ tuyến đường đi ngắn nhất."
                    } else {
                        "Dịch vụ Vị trí (GPS) trên thiết bị đang tắt. Vui lòng bật GPS để ứng dụng hiển thị vị trí hiện tại và tìm đường tới chi nhánh YourBank gần bạn nhất."
                    },
                    fontSize = 13.5.sp,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!hasLocationPermission) {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                ),
                            )
                        } else {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) ChampagneRose else RoyalBlue,
                        contentColor = if (isDark) Color(0xFF0F172A) else Color.White,
                    ),
                ) {
                    Text(
                        text = if (!hasLocationPermission) "Cấp quyền Vị trí" else "Bật GPS trong Cài đặt",
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = {
                            hasLocationPermission = LocationResolver.hasLocationPermission(context)
                            isLocationServiceEnabled = LocationResolver.isLocationServiceEnabled(context)
                            if (hasLocationPermission && isLocationServiceEnabled) {
                                applyBestLocation()
                            }
                        },
                    ) {
                        Text("Kiểm tra lại")
                    }
                    OutlinedButton(onClick = onBack) {
                        Text("Quay lại")
                    }
                }
            },
        )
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

@Suppress("MissingPermission")
private fun resolveBestDeviceLocation(context: Context): android.location.Location? {
    return try {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? android.location.LocationManager
            ?: return null
        val providers = lm.getProviders(true)
        providers.mapNotNull { provider ->
            runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }
    } catch (_: Throwable) {
        null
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
    val context = androidx.compose.ui.platform.LocalContext.current
    val branchVm: BranchLocatorViewModel? = (context.applicationContext as? com.mebanking.app.MEbankingApplication)?.let { app ->
        androidx.lifecycle.viewmodel.compose.viewModel<BranchLocatorViewModel>(factory = app.container.viewModelFactory)
    }

    androidx.compose.runtime.DisposableEffect(branchVm) {
        RealMapBridge.onMapLongPress = { point ->
            branchVm?.onUserLocationChanged(point)
        }
        onDispose {
            RealMapBridge.onMapLongPress = null
        }
    }

    val fetchRealGpsAndApply: () -> Unit = {
        val loc = resolveBestDeviceLocation(context)
        if (loc != null) {
            branchVm?.onUserLocationChanged(GeoPoint(loc.latitude, loc.longitude))
            onRecenter()
            android.widget.Toast.makeText(
                context,
                "GPS thực tế: ${String.format(java.util.Locale.US, "%.4f, %.4f", loc.latitude, loc.longitude)}",
                android.widget.Toast.LENGTH_SHORT,
            ).show()
        } else {
            onRecenter()
            android.widget.Toast.makeText(
                context,
                "Chưa có tín hiệu GPS — nhấn giữ trên bản đồ để chọn điểm xuất phát.",
                android.widget.Toast.LENGTH_SHORT,
            ).show()
        }
    }

    val locationPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val granted = grants[android.Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchRealGpsAndApply()
        } else {
            android.widget.Toast.makeText(
                context,
                "Chưa cấp quyền vị trí. Nhấn giữ trên bản đồ để chọn điểm xuất phát.",
                android.widget.Toast.LENGTH_SHORT,
            ).show()
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.End,
    ) {
        Surface(
            onClick = {
                val hasFine = androidx.core.content.ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                val hasCoarse = androidx.core.content.ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION,
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                if (hasFine || hasCoarse) {
                    fetchRealGpsAndApply()
                } else {
                    locationPermissionLauncher.launch(
                        arrayOf(
                            android.Manifest.permission.ACCESS_FINE_LOCATION,
                            android.Manifest.permission.ACCESS_COARSE_LOCATION,
                        ),
                    )
                }
            },
            shape = RoundedCornerShape(14.dp),
            color = if (isDark) CosmicCardSolid.copy(alpha = 0.94f) else Color.White,
            shadowElevation = if (isDark) 0.dp else 4.dp,
            border = BorderStroke(0.8.dp, if (isDark) ChampagneRose.copy(alpha = 0.55f) else RoyalBlue.copy(alpha = 0.45f)),
            modifier = Modifier.size(44.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "GPS",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = if (isDark) ChampagneRose else RoyalBlue,
                )
            }
        }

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
private fun InAppTurnByTurnHeader(
    steps: List<RouteStep>,
    currentStepIndex: Int,
    hasArrived: Boolean,
    branchName: String,
    onStepSelected: (Int) -> Unit,
    onClose: () -> Unit,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val activeStep = steps.getOrNull(currentStepIndex)
    val directionIcon = when {
        hasArrived -> Icons.Rounded.CheckCircle
        activeStep?.direction == TurnDirection.LEFT -> Icons.Rounded.TurnLeft
        activeStep?.direction == TurnDirection.SLIGHT_LEFT -> Icons.Rounded.TurnSlightLeft
        activeStep?.direction == TurnDirection.RIGHT -> Icons.Rounded.TurnRight
        activeStep?.direction == TurnDirection.SLIGHT_RIGHT -> Icons.Rounded.TurnSlightRight
        activeStep?.direction == TurnDirection.ARRIVE -> Icons.Rounded.Flag
        activeStep?.direction == TurnDirection.START -> Icons.Rounded.Navigation
        else -> Icons.Rounded.Straight
    }
    val headline = when {
        hasArrived -> "Đã đến $branchName!"
        activeStep != null -> activeStep.instruction
        else -> "Đang dẫn đường tới $branchName"
    }
    val subline = when {
        hasArrived -> "Hoàn tất lộ trình đi bộ • Sẵn sàng giao dịch"
        activeStep != null -> "${activeStep.streetName} • ${activeStep.distanceMeters.toInt()} m (Bước ${currentStepIndex + 1}/${steps.size})"
        else -> "Đang tính toán chỉ dẫn từng bước"
    }

    Surface(
        modifier = modifier.then(
            if (isDark) {
                Modifier
            } else {
                Modifier.shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = MidnightNavy.copy(alpha = 0.12f),
                    spotColor = MidnightNavy.copy(alpha = 0.12f),
                )
            }
        ),
        shape = RoundedCornerShape(22.dp),
        color = if (isDark) CosmicCardSolid.copy(alpha = 0.96f) else MidnightNavy,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDark) ChampagneRose.copy(alpha = 0.45f) else RoyalBlue.copy(alpha = 0.4f),
        ),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            color = when {
                                hasArrived -> EmeraldText.copy(alpha = 0.22f)
                                isDark -> ChampagneRose.copy(alpha = 0.18f)
                                else -> Color.White.copy(alpha = 0.14f)
                            },
                            shape = RoundedCornerShape(14.dp),
                        ),
                ) {
                    Icon(
                        imageVector = directionIcon,
                        contentDescription = null,
                        tint = when {
                            hasArrived -> CosmicEmeraldText
                            isDark -> ChampagneRose
                            else -> Color.White
                        },
                        modifier = Modifier.size(26.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = headline,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subline,
                        fontSize = 12.sp,
                        color = Color(0xFFCBD5E1),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    onClick = onClose,
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier.size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Thoát dẫn đường",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            if (steps.size > 1) {
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(steps.size) { index ->
                        val step = steps[index]
                        val isActive = index == currentStepIndex
                        Surface(
                            onClick = { onStepSelected(index) },
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isActive && isDark -> ChampagneRose
                                isActive -> Color.White
                                else -> Color.White.copy(alpha = 0.10f)
                            },
                        ) {
                            Text(
                                text = "${index + 1}. ${step.direction.label}",
                                fontSize = 11.sp,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                color = when {
                                    isActive && isDark -> MidnightNavy
                                    isActive -> MidnightNavy
                                    else -> Color(0xFFE2E8F0)
                                },
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomLocationCard(
    location: BankLocation,
    overrideDistanceText: String = location.distanceText,
    overrideDurationText: String = location.durationText,
    isNearest: Boolean = false,
    isNavigating: Boolean = false,
    isSimulatingWalk: Boolean = false,
    hasArrived: Boolean = false,
    onCallClick: () -> Unit,
    onDirectionsClick: () -> Unit,
    onToggleWalkSimulation: () -> Unit = {},
    onStopNavigation: () -> Unit = {},
    onOpenExternalMaps: () -> Unit = onDirectionsClick,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val isCdm = location.name.contains("CDM", ignoreCase = true) ||
        location.badgeText.contains("CDM", ignoreCase = true)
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
        border = BorderStroke(
            width = if (isNavigating) 1.2.dp else 1.dp,
            color = when {
                isNavigating && isDark -> ChampagneRose.copy(alpha = 0.55f)
                isNavigating -> RoyalBlue.copy(alpha = 0.45f)
                isDark -> CosmicBorderSubtle
                else -> CardBorder
            },
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) CosmicCardSolid.copy(alpha = 0.96f) else Color.White,
        ),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            if (isNearest) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isDark) Color(0xFF064E3B).copy(alpha = 0.45f) else Color(0xFFECFDF5),
                    border = BorderStroke(0.8.dp, if (isDark) CosmicEmeraldText.copy(alpha = 0.4f) else EmeraldText.copy(alpha = 0.35f)),
                ) {
                    Text(
                        text = "Chi nhánh gần nhất • Gợi ý đi bộ",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) CosmicEmeraldText else EmeraldText,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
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
                    color = when {
                        isCdm && isDark -> Color(0xFFD97706).copy(alpha = 0.22f)
                        isCdm -> Color(0xFFFEF3C7)
                        isDark -> CosmicEmeraldBg
                        else -> EmeraldBg
                    },
                ) {
                    Text(
                        text = if (hasArrived) "Đã đến nơi" else location.badgeText,
                        color = when {
                            isCdm && isDark -> Color(0xFFFBBF24)
                            isCdm -> Color(0xFFB45309)
                            isDark -> CosmicEmeraldText
                            else -> EmeraldText
                        },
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
                    text = overrideDistanceText,
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) ChampagneRose else RoyalBlue,
                        fontFeatureSettings = "tnum",
                    ),
                )
                Text(
                    text = " • $overrideDurationText",
                    style = TextStyle(
                        fontSize = 13.sp,
                        color = if (isDark) TextSecondaryDark else CoolGray,
                        fontFeatureSettings = "tnum",
                    ),
                )
            }

            Spacer(Modifier.height(16.dp))

            // Row 5: Action Buttons
            if (isNavigating) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onStopNavigation,
                        shape = RoundedCornerShape(14.dp),
                        border = if (isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDark) CosmicControlBg else IceSlateBg,
                            contentColor = if (isDark) TextPrimaryDark else MidnightNavy,
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(0.32f)
                            .height(48.dp),
                    ) {
                        Text(
                            text = "Kết thúc",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    val simLabel = when {
                        isSimulatingWalk -> "Tạm dừng"
                        hasArrived -> "Đi lại"
                        else -> "Mô phỏng đi"
                    }
                    val simIcon = if (isSimulatingWalk) Icons.Rounded.Pause else Icons.Rounded.PlayArrow

                    if (isDark) {
                        Surface(
                            onClick = onToggleWalkSimulation,
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .weight(0.50f)
                                .height(48.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(CosmicActionGradient)
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = simIcon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = simLabel,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = onToggleWalkSimulation,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalBlue,
                                contentColor = Color.White,
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .weight(0.50f)
                                .height(48.dp),
                        ) {
                            Icon(
                                imageVector = simIcon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = simLabel,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenExternalMaps,
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) CosmicControlBg else SoftBlueTint,
                        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else CardBorder),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInNew,
                                contentDescription = "Mở Google Maps",
                                tint = if (isDark) ChampagneRose else RoyalBlue,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            } else {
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
                            .weight(0.32f)
                            .height(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = null,
                            tint = if (isDark) ChampagneRose else RoyalBlue,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Gọi điện",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) ChampagneRose else RoyalBlue,
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    if (isDark) {
                        Surface(
                            onClick = onDirectionsClick,
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .weight(0.50f)
                                .height(48.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(CosmicActionGradient)
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Navigation,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Chỉ đường",
                                    fontSize = 14.5.sp,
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
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .weight(0.50f)
                                .height(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Navigation,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Chỉ đường",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    Surface(
                        onClick = onOpenExternalMaps,
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) CosmicControlBg else SoftBlueTint,
                        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else CardBorder),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInNew,
                                contentDescription = "Mở Google Maps",
                                tint = if (isDark) ChampagneRose else RoyalBlue,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
