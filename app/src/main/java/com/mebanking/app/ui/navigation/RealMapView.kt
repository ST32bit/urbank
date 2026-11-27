package com.mebanking.app.ui.navigation

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mebanking.app.domain.model.navigation.BranchDistance
import com.mebanking.app.domain.model.navigation.GeoPoint
import com.mebanking.app.domain.model.navigation.RouteResult
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint as OsmGeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.io.File

private val CartoVoyagerTileSource = XYTileSource(
    "CartoVoyager",
    1,
    19,
    256,
    ".png",
    arrayOf(
        "https://a.basemaps.cartocdn.com/rastertiles/voyager/",
        "https://b.basemaps.cartocdn.com/rastertiles/voyager/",
        "https://c.basemaps.cartocdn.com/rastertiles/voyager/",
    ),
    "© OpenStreetMap contributors © CARTO",
)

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

    remember {
        val cfg = Configuration.getInstance()
        cfg.userAgentValue = context.packageName
        val baseDir = File(context.cacheDir, "osmdroid")
        val tileCache = File(baseDir, "tiles")
        if (!tileCache.exists()) tileCache.mkdirs()
        cfg.osmdroidBasePath = baseDir
        cfg.osmdroidTileCache = tileCache
        true
    }

    val mapView = remember {
        MapView(context).apply {
            setTileSource(CartoVoyagerTileSource)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            isTilesScaledToDpi = true
            minZoomLevel = 12.0
            maxZoomLevel = 19.0
            this.controller.setZoom(16.0)
            this.controller.setCenter(OsmGeoPoint(userLocation.latitude, userLocation.longitude))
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

    // Smoothly pan to selected branch when selection changes
    LaunchedEffect(selectedBranch?.branch?.id) {
        selectedBranch?.branch?.let { b ->
            val midLat = (userLocation.latitude + b.latitude) / 2.0
            val midLon = (userLocation.longitude + b.longitude) / 2.0
            mapView.controller.animateTo(OsmGeoPoint(midLat, midLon))
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { view ->
            view.overlays.clear()

            // 1. Walking route Polyline
            val routeGeoPoints: List<OsmGeoPoint> = when {
                currentRoute != null && currentRoute.nodes.size >= 2 -> {
                    currentRoute.nodes.map { OsmGeoPoint(it.latitude, it.longitude) }
                }
                selectedBranch != null -> {
                    listOf(
                        OsmGeoPoint(userLocation.latitude, userLocation.longitude),
                        OsmGeoPoint(selectedBranch.branch.latitude, selectedBranch.branch.longitude),
                    )
                }
                else -> emptyList()
            }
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
            }

            // 2. User GPS Marker
            val gpsMarker = Marker(view).apply {
                position = OsmGeoPoint(userLocation.latitude, userLocation.longitude)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                icon = createUserGpsDrawable(context)
                title = "Vị trí của bạn"
            }
            view.overlays.add(gpsMarker)

            // 3. Branch & ATM Markers
            val unselected = branches.filter { it.branch.id != selectedBranch?.branch?.id }
            val ordered = unselected + listOfNotNull(selectedBranch)

            for (bDist in ordered) {
                val b = bDist.branch
                val isSelected = selectedBranch?.branch?.id == b.id
                val isAtm = b.name.contains("ATM", ignoreCase = true) ||
                    b.type.equals("ATM", ignoreCase = true) ||
                    b.type.equals("CDM", ignoreCase = true)

                val marker = Marker(view).apply {
                    position = OsmGeoPoint(b.latitude, b.longitude)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    icon = createPinDrawable(
                        context = context,
                        isSelected = isSelected,
                        isAtm = isAtm,
                    )
                    title = b.name
                    snippet = "${bDist.directDistanceMeters.toInt()} m • ${bDist.estimatedMinutes} phút đi bộ"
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
    isAtm: Boolean,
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
            color = android.graphics.Color.argb(56, 59, 130, 246)
        }
        canvas.drawCircle(tipX, centerY, r * 1.55f, haloPaint)
    }

    val pinColor = when {
        isSelected -> android.graphics.Color.rgb(15, 23, 42)
        isAtm -> android.graphics.Color.rgb(13, 148, 136)
        else -> android.graphics.Color.rgb(30, 58, 138)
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

    val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 1.6f * density
        strokeCap = Paint.Cap.ROUND
    }
    val iconR = r * 0.44f
    if (isAtm) {
        val rect = RectF(
            tipX - iconR,
            centerY - iconR * 0.68f,
            tipX + iconR,
            centerY + iconR * 0.68f,
        )
        canvas.drawRoundRect(rect, 2f * density, 2f * density, iconPaint)
        canvas.drawLine(
            tipX - iconR,
            centerY - iconR * 0.18f,
            tipX + iconR,
            centerY - iconR * 0.18f,
            iconPaint,
        )
    } else {
        val roofPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            style = Paint.Style.FILL
        }
        val roof = Path().apply {
            moveTo(tipX, centerY - iconR * 0.95f)
            lineTo(tipX - iconR, centerY - iconR * 0.25f)
            lineTo(tipX + iconR, centerY - iconR * 0.25f)
            close()
        }
        canvas.drawPath(roof, roofPaint)
        for (dx in listOf(-iconR * 0.55f, 0f, iconR * 0.55f)) {
            canvas.drawLine(
                tipX + dx,
                centerY - iconR * 0.15f,
                tipX + dx,
                centerY + iconR * 0.65f,
                iconPaint,
            )
        }
        canvas.drawLine(
            tipX - iconR,
            centerY + iconR * 0.78f,
            tipX + iconR,
            centerY + iconR * 0.78f,
            iconPaint,
        )
    }

    return BitmapDrawable(context.resources, bitmap)
}
