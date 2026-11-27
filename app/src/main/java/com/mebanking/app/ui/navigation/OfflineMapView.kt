package com.mebanking.app.ui.navigation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.mebanking.app.domain.model.navigation.BranchDistance
import com.mebanking.app.domain.model.navigation.GeoPoint
import com.mebanking.app.domain.model.navigation.RoadGraph
import com.mebanking.app.domain.model.navigation.RouteResult

private val SilverMapBg = Color(0xFFF4F6F9)
private val ParkGreenTint = Color(0xFFE6F4EA)
private val RiverBlueTint = Color(0xFFE0F2FE)
private val StreetMinor = Color(0xFFE2E8F0)
private val StreetMajor = Color(0xFFCBD5E1)
private val MidnightNavyPin = Color(0xFF0F172A)
private val RoyalBluePin = Color(0xFF1E3A8A)
private val EmeraldPin = Color(0xFF0D9488)
private val UserGpsBlue = Color(0xFF2563EB)

/**
 * Custom Jetpack Compose Canvas rendering a Silver/Light District 1 vector map,
 * custom teardrop branch/ATM pins, highlighted walking route, and GPS location dot.
 */
@Composable
fun OfflineMapView(
    userLocation: GeoPoint,
    roadGraph: RoadGraph?,
    branches: List<BranchDistance>,
    selectedBranch: BranchDistance?,
    currentRoute: RouteResult?,
    onBranchClick: (BranchDistance) -> Unit,
    modifier: Modifier = Modifier,
    zoom: Float = 1.0f,
    panOffset: Offset = Offset.Zero,
    onTransform: ((zoomChange: Float, panChange: Offset) -> Unit)? = null,
) {
    var internalZoom by remember { mutableFloatStateOf(zoom) }
    var internalPanOffset by remember { mutableStateOf(panOffset) }

    val effectiveZoom = if (onTransform != null) zoom else internalZoom
    val effectivePanOffset = if (onTransform != null) panOffset else internalPanOffset

    val bounds = remember(roadGraph) {
        BoundingBox.fromRoadGraph(roadGraph)
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(effectiveZoom, effectivePanOffset, branches, bounds) {
                detectTapGestures { tapOffset ->
                    val projection = MapProjection(
                        bounds = bounds,
                        canvasWidth = size.width.toFloat(),
                        canvasHeight = size.height.toFloat(),
                        zoom = effectiveZoom,
                        panOffset = effectivePanOffset,
                    )
                    val hitRadius = 48f
                    val hit = branches.firstOrNull { bDist ->
                        val pinPos = projection.toScreen(
                            bDist.branch.latitude,
                            bDist.branch.longitude,
                        )
                        (tapOffset - pinPos).getDistance() <= hitRadius
                    }
                    if (hit != null) {
                        onBranchClick(hit)
                    }
                }
            }
            .pointerInput(onTransform) {
                detectTransformGestures { _, pan, gestureZoom, _ ->
                    if (onTransform != null) {
                        onTransform(gestureZoom, pan)
                    } else {
                        internalZoom = (internalZoom * gestureZoom)
                            .coerceIn(MapProjection.MIN_ZOOM, MapProjection.MAX_ZOOM)
                        internalPanOffset += pan
                    }
                }
            },
    ) {
        val projection = MapProjection(
            bounds = bounds,
            canvasWidth = size.width,
            canvasHeight = size.height,
            zoom = effectiveZoom,
            panOffset = effectivePanOffset,
        )

        // 1. Silver/Light Map Surface
        drawRect(color = SilverMapBg)

        // 2. Subtle District 1 Parks & Saigon River backdrop shapes
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = ParkGreenTint,
            topLeft = Offset(w * 0.08f, h * 0.34f),
            size = Size(w * 0.24f, h * 0.14f),
            cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx()),
        )
        drawRoundRect(
            color = ParkGreenTint.copy(alpha = 0.75f),
            topLeft = Offset(w * 0.56f, h * 0.24f),
            size = Size(w * 0.18f, h * 0.10f),
            cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
        )
        // Saigon River curve on right edge
        val riverPath = Path().apply {
            moveTo(w * 0.88f, 0f)
            cubicTo(w * 0.84f, h * 0.32f, w * 0.94f, h * 0.65f, w * 0.86f, h)
            lineTo(w, h)
            lineTo(w, 0f)
            close()
        }
        drawPath(path = riverPath, color = RiverBlueTint.copy(alpha = 0.7f))

        // 3. Clean District 1 Grid Streets
        val gridCols = 6
        val gridRows = 8
        for (c in 1 until gridCols) {
            val x = w * (c / gridCols.toFloat())
            drawLine(
                color = if (c % 2 == 0) StreetMajor.copy(alpha = 0.55f) else StreetMinor,
                start = Offset(x, 0f),
                end = Offset(x, h),
                strokeWidth = if (c % 2 == 0) 6f else 3.5f,
            )
        }
        for (r in 1 until gridRows) {
            val y = h * (r / gridRows.toFloat())
            drawLine(
                color = if (r % 2 == 0) StreetMajor.copy(alpha = 0.55f) else StreetMinor,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = if (r % 2 == 0) 6f else 3.5f,
            )
        }

        // 4. Offline Road Graph Network Edges
        if (roadGraph != null) {
            val strokeW = 5.5f * effectiveZoom.coerceIn(0.8f, 2.2f)
            for (edges in roadGraph.adjacencyMap.values) {
                for (edge in edges) {
                    val fromNode = roadGraph.nodes[edge.fromNodeId] ?: continue
                    val toNode = roadGraph.nodes[edge.toNodeId] ?: continue
                    val p1 = projection.toScreen(fromNode.latitude, fromNode.longitude)
                    val p2 = projection.toScreen(toNode.latitude, toNode.longitude)

                    drawLine(
                        color = StreetMajor,
                        start = p1,
                        end = p2,
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }

        // 5. Highlighted Walking Route Polyline
        if (currentRoute != null && currentRoute.nodes.size >= 2) {
            val routeColor = RoyalBluePin
            val routeStrokeW = 7.5f * effectiveZoom.coerceIn(0.8f, 2.2f)

            for (i in 0 until currentRoute.nodes.size - 1) {
                val n1 = currentRoute.nodes[i]
                val n2 = currentRoute.nodes[i + 1]
                val p1 = projection.toScreen(n1.latitude, n1.longitude)
                val p2 = projection.toScreen(n2.latitude, n2.longitude)

                drawLine(
                    color = routeColor.copy(alpha = 0.85f),
                    start = p1,
                    end = p2,
                    strokeWidth = routeStrokeW,
                    cap = StrokeCap.Round,
                )
            }
        }

        // 6. Custom Vector Teardrop Pins for Branches & ATMs
        for (bDist in branches) {
            val b = bDist.branch
            val isSelected = selectedBranch?.branch?.id == b.id
            val isAtm = b.name.contains("ATM", ignoreCase = true) ||
                b.type.equals("ATM", ignoreCase = true) ||
                b.type.equals("CDM", ignoreCase = true)
            val pinPos = projection.toScreen(b.latitude, b.longitude)

            if (isSelected) {
                // Soft blue halo around selected Midnight Navy teardrop pin
                drawCircle(
                    color = Color(0xFF3B82F6).copy(alpha = 0.20f),
                    radius = 30.dp.toPx(),
                    center = Offset(pinPos.x, pinPos.y - 16.dp.toPx()),
                )
                drawTeardropPin(
                    tip = pinPos,
                    radius = 18.dp.toPx(),
                    pinColor = MidnightNavyPin,
                    isAtm = isAtm,
                )
            } else {
                drawTeardropPin(
                    tip = pinPos,
                    radius = 13.5.dp.toPx(),
                    pinColor = if (isAtm) EmeraldPin else RoyalBluePin,
                    isAtm = isAtm,
                )
            }
        }

        // 7. User GPS Location Marker (#2563EB + white rim + soft radius)
        val userPos = projection.toScreen(userLocation.latitude, userLocation.longitude)
        drawCircle(
            color = UserGpsBlue.copy(alpha = 0.16f),
            radius = 22.dp.toPx(),
            center = userPos,
        )
        drawCircle(
            color = Color.White,
            radius = 9.dp.toPx(),
            center = userPos,
        )
        drawCircle(
            color = UserGpsBlue,
            radius = 6.5.dp.toPx(),
            center = userPos,
        )
    }
}

private fun DrawScope.drawTeardropPin(
    tip: Offset,
    radius: Float,
    pinColor: Color,
    isAtm: Boolean,
) {
    val center = Offset(tip.x, tip.y - radius * 1.35f)
    val pinPath = Path().apply {
        moveTo(tip.x, tip.y)
        cubicTo(
            tip.x - radius * 0.95f, tip.y - radius * 0.55f,
            center.x - radius, center.y + radius * 0.35f,
            center.x - radius, center.y,
        )
        cubicTo(
            center.x - radius, center.y - radius * 0.9f,
            center.x + radius, center.y - radius * 0.9f,
            center.x + radius, center.y,
        )
        cubicTo(
            center.x + radius, center.y + radius * 0.35f,
            tip.x + radius * 0.95f, tip.y - radius * 0.55f,
            tip.x, tip.y,
        )
        close()
    }
    drawPath(path = pinPath, color = Color.White)
    drawCircle(color = pinColor, radius = radius * 0.84f, center = center)

    // Minimal inner vector glyph (Card/ATM vs Bank Pillars)
    if (isAtm) {
        val cardW = radius * 0.85f
        val cardH = radius * 0.58f
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(center.x - cardW / 2f, center.y - cardH / 2f),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
        )
        drawLine(
            color = pinColor,
            start = Offset(center.x - cardW / 2f, center.y - cardH * 0.12f),
            end = Offset(center.x + cardW / 2f, center.y - cardH * 0.12f),
            strokeWidth = 1.6.dp.toPx(),
        )
    } else {
        // Bank roof + pillars
        val baseW = radius * 0.78f
        val roof = Path().apply {
            moveTo(center.x, center.y - radius * 0.36f)
            lineTo(center.x - baseW / 2f, center.y - radius * 0.08f)
            lineTo(center.x + baseW / 2f, center.y - radius * 0.08f)
            close()
        }
        drawPath(path = roof, color = Color.White)
        for (i in -1..1) {
            val px = center.x + i * (baseW * 0.28f)
            drawLine(
                color = Color.White,
                start = Offset(px, center.y - radius * 0.04f),
                end = Offset(px, center.y + radius * 0.28f),
                strokeWidth = 1.7.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
        drawLine(
            color = Color.White,
            start = Offset(center.x - baseW / 2f, center.y + radius * 0.30f),
            end = Offset(center.x + baseW / 2f, center.y + radius * 0.30f),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}
