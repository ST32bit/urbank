package com.mebanking.app.ui.navigation

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mebanking.app.domain.model.navigation.BranchDistance
import com.mebanking.app.domain.model.navigation.GeoPoint
import com.mebanking.app.domain.model.navigation.RouteResult
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import com.mebanking.app.ui.theme.rememberIsDarkTheme
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint as OsmGeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.io.File

private val OsmMapnikTileSource = XYTileSource(
    "OSMMapnikClean",
    1,
    19,
    256,
    ".png",
    arrayOf(
        "https://tile.openstreetmap.org/",
    ),
    "© OpenStreetMap contributors",
)

/**
 * Hue-preserving Dark Navy inversion filter for standard OpenStreetMap tiles:
 * 1) Desaturates noisy POI colors (0.55f)
 * 2) Inverts luminance so bright white/cream streets & land turn deep midnight slate while dark text turns crisp light
 * 3) Rotates hue 180 deg around Rec.709 luminance axes so rivers remain blue and parks remain teal-green
 * 4) Applies deep midnight-navy tint to match MEbanking Universe Dark Mode
 */
private fun createDarkMapColorFilter(): ColorMatrixColorFilter {
    val sat = ColorMatrix().apply { setSaturation(0.55f) }
    val invert = ColorMatrix(
        floatArrayOf(
            -1f, 0f, 0f, 0f, 255f,
            0f, -1f, 0f, 0f, 255f,
            0f, 0f, -1f, 0f, 255f,
            0f, 0f, 0f, 1f, 0f,
        ),
    )
    val rL = 0.213f
    val gL = 0.715f
    val bL = 0.072f
    val hue180 = ColorMatrix(
        floatArrayOf(
            2f * rL - 1f, 2f * gL, 2f * bL, 0f, 0f,
            2f * rL, 2f * gL - 1f, 2f * bL, 0f, 0f,
            2f * rL, 2f * gL, 2f * bL - 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f,
        ),
    )
    val navyTone = ColorMatrix(
        floatArrayOf(
            0.84f, 0f, 0f, 0f, 10f,
            0f, 0.88f, 0f, 0f, 16f,
            0f, 0f, 1.04f, 0f, 28f,
            0f, 0f, 0f, 1f, 0f,
        ),
    )
    val combined = ColorMatrix().apply {
        set(sat)
        postConcat(invert)
        postConcat(hue180)
        postConcat(navyTone)
    }
    return ColorMatrixColorFilter(combined)
}

class RealMapController {
    internal var mapView: MapView? = null

    fun zoomIn() {
        mapView?.controller?.zoomIn()
    }

    fun zoomOut() {
        mapView?.controller?.zoomOut()
    }

    fun recenter(target: GeoPoint, zoomLevel: Double = 16.2) {
        mapView?.controller?.animateTo(OsmGeoPoint(target.latitude, target.longitude), zoomLevel, 500L)
    }

    fun fitRoute(points: List<GeoPoint>) {
        val view = mapView ?: return
        if (points.size < 2) {
            points.firstOrNull()?.let { recenter(it) }
            return
        }
        runCatching {
            val box = BoundingBox.fromGeoPoints(points.map { OsmGeoPoint(it.latitude, it.longitude) })
            view.zoomToBoundingBox(box, true, 120)
        }
    }
}

@Composable
fun RealMapView(
    userLocation: GeoPoint,
    branches: List<BranchDistance>,
    selectedBranch: BranchDistance?,
    currentRoute: RouteResult?,
    onBranchClick: (BranchDistance) -> Unit,
    controller: RealMapController,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isDark = rememberIsDarkTheme()

    remember {
        val cfg = Configuration.getInstance()
        cfg.userAgentValue = "MEbanking/1.0 (${context.packageName})"
        val baseDir = File(context.cacheDir, "osmdroid")
        val tileCache = File(baseDir, "tiles")
        if (!tileCache.exists()) tileCache.mkdirs()
        cfg.osmdroidBasePath = baseDir
        cfg.osmdroidTileCache = tileCache
        true
    }

    val mapView = remember {
        MapView(context).apply {
            setTileSource(OsmMapnikTileSource)
            overlayManager.tilesOverlay.setColorFilter(if (isDark) createDarkMapColorFilter() else null)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            isTilesScaledToDpi = true
            minZoomLevel = 12.0
            maxZoomLevel = 19.0
            this.controller.setZoom(16.0)
            this.controller.setCenter(OsmGeoPoint(userLocation.latitude, userLocation.longitude))
        }
    }

    LaunchedEffect(isDark) {
        mapView.setTileSource(OsmMapnikTileSource)
        mapView.overlayManager.tilesOverlay.setColorFilter(
            if (isDark) createDarkMapColorFilter() else null,
        )
        mapView.invalidate()
    }

    var lastRouteKey by remember { mutableStateOf<String?>(null) }
    val currentRouteKey = currentRoute?.let {
        "${selectedBranch?.branch?.id}:${userLocation.latitude},${userLocation.longitude}:${it.nodes.size}:${it.totalDistanceMeters.toInt()}"
    }
    LaunchedEffect(currentRouteKey) {
        if (currentRouteKey != null && currentRouteKey != lastRouteKey) {
            lastRouteKey = currentRouteKey
            val pts = buildList {
                add(userLocation)
                currentRoute?.nodes?.forEach { add(GeoPoint(it.latitude, it.longitude)) }
                selectedBranch?.let { add(GeoPoint(it.branch.latitude, it.branch.longitude)) }
            }
            controller.fitRoute(pts)
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        controller.mapView = mapView
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (controller.mapView === mapView) {
                controller.mapView = null
            }
            mapView.onDetach()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { view ->
            view.overlays.clear()

            // 1. Walking route Polyline anchored seamlessly from user's GPS to selected branch pin
            val routeGeoPoints: List<OsmGeoPoint> = when {
                currentRoute != null && currentRoute.nodes.size >= 2 -> {
                    val nodes = currentRoute.nodes
                    buildList {
                        val firstNode = nodes.first()
                        if (com.mebanking.app.domain.navigation.GeoDistanceCalculator.haversineDistanceMeters(
                                userLocation.latitude,
                                userLocation.longitude,
                                firstNode.latitude,
                                firstNode.longitude,
                            ) > 5.0
                        ) {
                            add(OsmGeoPoint(userLocation.latitude, userLocation.longitude))
                        }
                        nodes.forEach { add(OsmGeoPoint(it.latitude, it.longitude)) }
                        selectedBranch?.let { sel ->
                            val lastNode = nodes.last()
                            if (com.mebanking.app.domain.navigation.GeoDistanceCalculator.haversineDistanceMeters(
                                    sel.branch.latitude,
                                    sel.branch.longitude,
                                    lastNode.latitude,
                                    lastNode.longitude,
                                ) > 5.0
                            ) {
                                add(OsmGeoPoint(sel.branch.latitude, sel.branch.longitude))
                            }
                        }
                    }
                }
                selectedBranch != null -> {
                    listOf(
                        OsmGeoPoint(userLocation.latitude, userLocation.longitude),
                        OsmGeoPoint(selectedBranch.branch.latitude, selectedBranch.branch.longitude),
                    )
                }
                else -> emptyList()
            }
            // Long-press anywhere on OSM map to set custom start origin
            view.overlays.add(
                org.osmdroid.views.overlay.MapEventsOverlay(
                    object : org.osmdroid.events.MapEventsReceiver {
                        override fun singleTapConfirmedHelper(p: OsmGeoPoint?): Boolean = false
                        override fun longPressHelper(p: OsmGeoPoint?): Boolean {
                            if (p != null) {
                                RealMapBridge.onMapLongPress?.invoke(GeoPoint(p.latitude, p.longitude))
                                android.widget.Toast.makeText(
                                    context,
                                    "Đã đặt điểm xuất phát (${String.format(java.util.Locale.US, "%.4f, %.4f", p.latitude, p.longitude)})",
                                    android.widget.Toast.LENGTH_SHORT,
                                ).show()
                            }
                            return p != null
                        }
                    },
                ),
            )

            if (routeGeoPoints.size >= 2) {
                val outerLine = Polyline(view).apply {
                    setPoints(routeGeoPoints)
                    outlinePaint.color = android.graphics.Color.argb(75, 30, 58, 138)
                    outlinePaint.strokeWidth = 22f
                    outlinePaint.strokeCap = Paint.Cap.ROUND
                    outlinePaint.strokeJoin = Paint.Join.ROUND
                }
                val innerLine = Polyline(view).apply {
                    setPoints(routeGeoPoints)
                    outlinePaint.color = android.graphics.Color.rgb(37, 99, 235)
                    outlinePaint.strokeWidth = 11f
                    outlinePaint.strokeCap = Paint.Cap.ROUND
                    outlinePaint.strokeJoin = Paint.Join.ROUND
                }
                view.overlays.add(outerLine)
                view.overlays.add(innerLine)
                val routeNodes = currentRoute?.nodes.orEmpty()
                val stepStride = ((routeNodes.size - 2) / 16).coerceAtLeast(1)
                for (i in 1 until routeNodes.lastIndex step stepStride) {
                    val stepMarker = Marker(view).apply {
                        position = OsmGeoPoint(routeNodes[i].latitude, routeNodes[i].longitude)
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        icon = RealMapBridge.drawableCache.getOrPut("waypoint") { createWaypointDrawable(context) }
                        setInfoWindow(null)
                    }
                    view.overlays.add(stepMarker)
                }
            }

            // 2. User GPS Marker
            val gpsMarker = Marker(view).apply {
                position = OsmGeoPoint(userLocation.latitude, userLocation.longitude)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                icon = RealMapBridge.drawableCache.getOrPut("gps") { createUserGpsDrawable(context) }
                title = "Vị trí của bạn"
            }
            view.overlays.add(gpsMarker)

            // 3. Branch, CDM & ATM Markers
            val unselected = branches.filter { it.branch.id != selectedBranch?.branch?.id }
            val ordered = unselected + listOfNotNull(selectedBranch)

            for (bDist in ordered) {
                val b = bDist.branch
                val isSelected = selectedBranch?.branch?.id == b.id
                val pinCategory = when {
                    b.type.equals("CDM", ignoreCase = true) || b.name.contains("CDM", ignoreCase = true) -> "CDM"
                    b.type.equals("ATM", ignoreCase = true) || b.name.contains("ATM", ignoreCase = true) -> "ATM"
                    else -> "BRANCH"
                }
                val distMeters = (bDist.routeResult?.totalDistanceMeters ?: bDist.directDistanceMeters).toInt()
                val etaMins = bDist.routeResult?.estimatedMinutes ?: bDist.estimatedMinutes

                val marker = Marker(view).apply {
                    position = OsmGeoPoint(b.latitude, b.longitude)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    icon = RealMapBridge.drawableCache.getOrPut("pin_${pinCategory}_$isSelected") {
                        createPinDrawable(
                            context = context,
                            isSelected = isSelected,
                            pinCategory = pinCategory,
                        )
                    }
                    title = b.name
                    snippet = "$distMeters m • $etaMins phút đi bộ"
                    setOnMarkerClickListener { _, _ ->
                        onBranchClick(bDist)
                        true
                    }
                }
                view.overlays.add(marker)
            }

            view.invalidate()
        },
    )
}

internal object RealMapBridge {
    @Volatile
    var onMapLongPress: ((GeoPoint) -> Unit)? = null
    val drawableCache = java.util.concurrent.ConcurrentHashMap<String, Drawable>()
}

private fun createWaypointDrawable(context: Context): Drawable {
    val density = context.resources.displayMetrics.density
    val sizePx = (14 * density).toInt()
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val c = sizePx / 2f
    val border = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(37, 99, 235) }
    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
    canvas.drawCircle(c, c, 5f * density, border)
    canvas.drawCircle(c, c, 3f * density, fill)
    return BitmapDrawable(context.resources, bitmap)
}

private fun createUserGpsDrawable(context: Context): Drawable {
    val density = context.resources.displayMetrics.density
    val sizePx = (48 * density).toInt()
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = sizePx / 2f
    val cy = sizePx / 2f

    val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(42, 37, 99, 235)
    }
    canvas.drawCircle(cx, cy, 22f * density, haloPaint)

    val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
    }
    canvas.drawCircle(cx, cy, 10f * density, rimPaint)

    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(37, 99, 235)
    }
    canvas.drawCircle(cx, cy, 7f * density, dotPaint)

    return BitmapDrawable(context.resources, bitmap)
}

private fun createPinDrawable(
    context: Context,
    isSelected: Boolean,
    pinCategory: String,
): Drawable {
    val density = context.resources.displayMetrics.density
    val radiusDp = if (isSelected) 18f else 14f
    val wPx = ((radiusDp * 2f + 28f) * density).toInt()
    val hPx = ((radiusDp * 3.2f + 20f) * density).toInt()
    val bitmap = Bitmap.createBitmap(wPx, hPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val r = radiusDp * density
    val tipX = wPx / 2f
    val tipY = hPx - 4f * density
    val centerY = tipY - r * 1.45f

    if (isSelected) {
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(64, 59, 130, 246)
        }
        canvas.drawCircle(tipX, centerY, r * 1.55f, haloPaint)
    }

    val pinColor = when {
        isSelected -> android.graphics.Color.rgb(14, 165, 233)
        pinCategory == "CDM" -> android.graphics.Color.rgb(245, 158, 11)
        pinCategory == "ATM" -> android.graphics.Color.rgb(16, 185, 129)
        else -> android.graphics.Color.rgb(59, 130, 246)
    }

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = pinColor
        style = Paint.Style.FILL
    }
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2f * density
    }

    val teardrop = Path().apply {
        moveTo(tipX, tipY)
        lineTo(tipX - r * 0.84f, centerY + r * 0.42f)
        lineTo(tipX + r * 0.84f, centerY + r * 0.42f)
        close()
    }
    canvas.drawPath(teardrop, fillPaint)
    canvas.drawCircle(tipX, centerY, r, fillPaint)
    canvas.drawCircle(tipX, centerY, r, strokePaint)

    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = (if (isSelected) 9.5f else 8f) * density
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    val label = when (pinCategory) {
        "CDM" -> "CDM"
        "ATM" -> "ATM"
        else -> "CN"
    }
    val textY = centerY - (textPaint.descent() + textPaint.ascent()) / 2f
    canvas.drawText(label, tipX, textY, textPaint)

    return BitmapDrawable(context.resources, bitmap)
}
