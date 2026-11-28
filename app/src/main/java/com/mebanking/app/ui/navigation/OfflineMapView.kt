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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mebanking.app.domain.model.navigation.BranchDistance
import com.mebanking.app.domain.model.navigation.GeoPoint
import com.mebanking.app.domain.model.navigation.RoadGraph
import com.mebanking.app.domain.model.navigation.RouteResult
import com.mebanking.app.ui.theme.ChampagneRose
import com.mebanking.app.ui.theme.CosmicCardSurface
import com.mebanking.app.ui.theme.CosmicEmeraldText
import com.mebanking.app.ui.theme.SpaceNavyTop
import com.mebanking.app.ui.theme.rememberIsDarkTheme

private val SilverMapBg = Color(0xFFEEF2F6)
private val CityBlockBg = Color(0xFFE4E9F0)
private val ParkGreenTint = Color(0xFFDDF3E4)
private val ParkLabelColor = Color(0xFF15803D)
private val RiverBlueTint = Color(0xFFD7ECFE)
private val RiverLabelColor = Color(0xFF0369A1)
private val StreetCasing = Color(0xFFCBD5E1)
private val StreetFill = Color(0xFFFFFFFF)
private val StreetLabelColor = Color(0xFF64748B)
private val MidnightNavyPin = Color(0xFF0F172A)
private val RoyalBluePin = Color(0xFF1E3A8A)
private val ActiveRouteBlue = Color(0xFF2563EB)
private val EmeraldPin = Color(0xFF0D9488)
private val UserGpsBlue = Color(0xFF2563EB)

private data class MapStreet(
    val name: String,
    val start: GeoPoint,
    val end: GeoPoint,
    val isMajor: Boolean = true,
)

private val DISTRICT_1_BOUNDS = BoundingBox(
    minLat = 10.7665,
    maxLat = 10.7815,
    minLon = 106.6925,
    maxLon = 106.7075,
)

private val DISTRICT_1_STREETS = listOf(
    MapStreet("Đ. Lê Thánh Tôn", GeoPoint(10.7782, 106.6930), GeoPoint(10.7745, 106.7058), true),
    MapStreet("Đ. Lê Lợi", GeoPoint(10.7736, 106.6975), GeoPoint(10.7768, 106.7035), true),
    MapStreet("Đ. Hàm Nghi", GeoPoint(10.7712, 106.6976), GeoPoint(10.7695, 106.7055), true),
    MapStreet("Đ. Trần Hưng Đạo", GeoPoint(10.7715, 106.6975), GeoPoint(10.7668, 106.6930), true),
    MapStreet("Đ. Pasteur", GeoPoint(10.7808, 106.6968), GeoPoint(10.7695, 106.7025), true),
    MapStreet("Phố đi bộ Nguyễn Huệ", GeoPoint(10.7765, 106.7016), GeoPoint(10.7712, 106.7052), true),
    MapStreet("Đ. Đồng Khởi", GeoPoint(10.7788, 106.7012), GeoPoint(10.7728, 106.7056), false),
    MapStreet("Đ. Nam Kỳ Khởi Nghĩa", GeoPoint(10.7805, 106.6954), GeoPoint(10.7685, 106.7015), false),
    MapStreet("Đ. Tôn Đức Thắng", GeoPoint(10.7805, 106.7058), GeoPoint(10.7685, 106.7056), true),
    MapStreet("Đ. Lê Lai", GeoPoint(10.7720, 106.6975), GeoPoint(10.7692, 106.6925), false),
)

/**
 * Custom Jetpack Compose Canvas rendering a detailed Silver/Light District 1 vector map,
 * named streets, parks, Saigon River, custom teardrop pins with labels,
 * walking route polyline, and user GPS marker.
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
    val textMeasurer = rememberTextMeasurer()
    val isDark = rememberIsDarkTheme()

    val mapSurfaceColor = if (isDark) SpaceNavyTop else SilverMapBg
    val blockColor = if (isDark) Color(0xFF131B30) else CityBlockBg
    val riverColor = if (isDark) Color(0xFF17223B) else RiverBlueTint
    val riverLabelCol = if (isDark) Color(0xFF93C5FD) else RiverLabelColor
    val parkColor = if (isDark) Color(0xFF132A27) else ParkGreenTint
    val parkLabelCol = if (isDark) CosmicEmeraldText else ParkLabelColor
    val streetCasingColor = if (isDark) Color(0xFF1E293B) else StreetCasing
    val streetFillColor = if (isDark) Color(0xFF28354F) else StreetFill
    val streetLabelCol = if (isDark) Color(0xFF94A3B8) else StreetLabelColor
    val labelPillBg = if (isDark) Color(0xFF0F172A).copy(alpha = 0.86f) else Color.White.copy(alpha = 0.72f)
    val routeCasingCol = if (isDark) ChampagneRose.copy(alpha = 0.28f) else RoyalBluePin.copy(alpha = 0.28f)
    val routeMainCol = if (isDark) ChampagneRose else ActiveRouteBlue
    val selectedPinColor = if (isDark) ChampagneRose else MidnightNavyPin
    val branchPinColor = if (isDark) Color(0xFF3B82F6) else RoyalBluePin
    val atmPinColor = if (isDark) CosmicEmeraldText else EmeraldPin

    val effectiveZoom = if (onTransform != null) zoom else internalZoom
    val effectivePanOffset = if (onTransform != null) panOffset else internalPanOffset

    // Focus viewport on District 1 unless the selected branch is outside District 1 (e.g. District 7)
    val bounds = remember(userLocation, selectedBranch, roadGraph) {
        val sel = selectedBranch?.branch
        if (sel != null &&
            (sel.latitude < DISTRICT_1_BOUNDS.minLat ||
                sel.latitude > DISTRICT_1_BOUNDS.maxLat ||
                sel.longitude < DISTRICT_1_BOUNDS.minLon ||
                sel.longitude > DISTRICT_1_BOUNDS.maxLon)
        ) {
            BoundingBox.fromPoints(
                listOf(userLocation, GeoPoint(sel.latitude, sel.longitude)),
                paddingFraction = 0.25,
            )
        } else {
            DISTRICT_1_BOUNDS
        }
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
                    val hitRadius = 56f
                    val hit = branches.minByOrNull { bDist ->
                        val pinPos = projection.toScreen(
                            bDist.branch.latitude,
                            bDist.branch.longitude,
                        )
                        val pinCenter = Offset(pinPos.x, pinPos.y - 16f)
                        (tapOffset - pinCenter).getDistance()
                    }
                    if (hit != null) {
                        val pinPos = projection.toScreen(hit.branch.latitude, hit.branch.longitude)
                        val pinCenter = Offset(pinPos.x, pinPos.y - 16f)
                        if ((tapOffset - pinCenter).getDistance() <= hitRadius) {
                            onBranchClick(hit)
                        }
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

        // 1. Map Surface
        drawRect(color = mapSurfaceColor)

        // 2. Saigon River (eastern edge of District 1)
        val riverTopLeft = projection.toScreen(10.7830, 106.7062)
        val riverMid1 = projection.toScreen(10.7755, 106.7066)
        val riverMid2 = projection.toScreen(10.7700, 106.7058)
        val riverBottom = projection.toScreen(10.7640, 106.7068)
        val riverRightTop = projection.toScreen(10.7830, 106.7140)
        val riverRightBottom = projection.toScreen(10.7640, 106.7140)

        val riverPath = Path().apply {
            moveTo(riverTopLeft.x, riverTopLeft.y)
            cubicTo(riverMid1.x, riverMid1.y, riverMid2.x, riverMid2.y, riverBottom.x, riverBottom.y)
            lineTo(riverRightBottom.x, riverRightBottom.y)
            lineTo(riverRightTop.x, riverRightTop.y)
            close()
        }
        drawPath(path = riverPath, color = riverColor)

        // 3. District 1 Parks (Công viên 23/9 & Công viên Lam Sơn)
        drawParkArea(
            projection = projection,
            topLeft = GeoPoint(10.7718, 106.6932),
            bottomRight = GeoPoint(10.7686, 106.6972),
            label = "Công viên 23/9",
            parkColor = parkColor,
            labelColor = parkLabelCol,
            labelBg = labelPillBg,
            textMeasurer = textMeasurer,
        )
        drawParkArea(
            projection = projection,
            topLeft = GeoPoint(10.7782, 106.7022),
            bottomRight = GeoPoint(10.7758, 106.7046),
            label = "Công viên Lam Sơn",
            parkColor = parkColor,
            labelColor = parkLabelCol,
            labelBg = labelPillBg,
            textMeasurer = textMeasurer,
        )

        // 4. Subtle City Building Blocks
        val blockCoords = listOf(
            GeoPoint(10.7772, 106.6978) to GeoPoint(10.7752, 106.7002),
            GeoPoint(10.7745, 106.6998) to GeoPoint(10.7722, 106.7024),
            GeoPoint(10.7746, 106.6958) to GeoPoint(10.7726, 106.6980),
            GeoPoint(10.7710, 106.6986) to GeoPoint(10.7692, 106.7010),
        )
        for ((tl, br) in blockCoords) {
            val p1 = projection.toScreen(tl)
            val p2 = projection.toScreen(br)
            val left = minOf(p1.x, p2.x)
            val top = minOf(p1.y, p2.y)
            val bw = kotlin.math.abs(p2.x - p1.x)
            val bh = kotlin.math.abs(p2.y - p1.y)
            if (bw > 8f && bh > 8f) {
                drawRoundRect(
                    color = blockColor,
                    topLeft = Offset(left, top),
                    size = Size(bw, bh),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )
            }
        }

        // 5. Offline Road Graph Network Edges (subtle secondary streets)
        if (roadGraph != null) {
            val graphStroke = 6.dp.toPx() * effectiveZoom.coerceIn(0.75f, 1.8f)
            for (edges in roadGraph.adjacencyMap.values) {
                for (edge in edges) {
                    val fromNode = roadGraph.nodes[edge.fromNodeId] ?: continue
                    val toNode = roadGraph.nodes[edge.toNodeId] ?: continue
                    val p1 = projection.toScreen(fromNode.latitude, fromNode.longitude)
                    val p2 = projection.toScreen(toNode.latitude, toNode.longitude)
                    drawLine(
                        color = streetCasingColor.copy(alpha = 0.55f),
                        start = p1,
                        end = p2,
                        strokeWidth = graphStroke + 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = streetFillColor.copy(alpha = 0.85f),
                        start = p1,
                        end = p2,
                        strokeWidth = graphStroke,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }

        // 6. Named District 1 Vector Streets
        val zoomFactor = effectiveZoom.coerceIn(0.8f, 2.0f)
        for (street in DISTRICT_1_STREETS) {
            val p1 = projection.toScreen(street.start)
            val p2 = projection.toScreen(street.end)
            val fillW = (if (street.isMajor) 8.dp.toPx() else 5.dp.toPx()) * zoomFactor
            drawLine(
                color = streetCasingColor,
                start = p1,
                end = p2,
                strokeWidth = fillW + 2.4.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = streetFillColor,
                start = p1,
                end = p2,
                strokeWidth = fillW,
                cap = StrokeCap.Round,
            )
        }

        // Street & River Labels
        for (street in DISTRICT_1_STREETS.filter { it.isMajor }) {
            val p1 = projection.toScreen(street.start)
            val p2 = projection.toScreen(street.end)
            val mid = Offset((p1.x + p2.x) / 2f, (p1.y + p2.y) / 2f)
            if (mid.x in 20f..(size.width - 60f) && mid.y in 120f..(size.height - 120f)) {
                drawStreetLabel(
                    text = street.name,
                    center = mid,
                    color = streetLabelCol,
                    bgColor = labelPillBg,
                    textMeasurer = textMeasurer,
                )
            }
        }
        val riverLabelPos = projection.toScreen(10.7745, 106.7068)
        if (riverLabelPos.x < size.width - 24f) {
            drawStreetLabel(
                text = "Sông Sài Gòn",
                center = riverLabelPos,
                color = riverLabelCol,
                bgColor = labelPillBg,
                textMeasurer = textMeasurer,
            )
        }

        // 7. Highlighted Walking Route Polyline
        val routePoints: List<Offset> = when {
            currentRoute != null && currentRoute.nodes.size >= 2 -> {
                currentRoute.nodes.map { projection.toScreen(it.latitude, it.longitude) }
            }
            selectedBranch != null -> {
                val start = projection.toScreen(userLocation)
                val end = projection.toScreen(selectedBranch.branch.latitude, selectedBranch.branch.longitude)
                val corner = Offset(start.x, end.y)
                listOf(start, corner, end)
            }
            else -> emptyList()
        }

        if (routePoints.size >= 2) {
            val routePath = Path().apply {
                moveTo(routePoints.first().x, routePoints.first().y)
                for (i in 1 until routePoints.size) {
                    lineTo(routePoints[i].x, routePoints[i].y)
                }
            }
            drawPath(
                path = routePath,
                color = routeCasingCol,
                style = Stroke(
                    width = 10.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
            drawPath(
                path = routePath,
                color = routeMainCol,
                style = Stroke(
                    width = 5.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
            drawPath(
                path = routePath,
                color = Color.White.copy(alpha = 0.85f),
                style = Stroke(
                    width = 1.8.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 12f), 0f),
                ),
            )
        }

        // 8. User GPS Location Marker
        val userPos = projection.toScreen(userLocation.latitude, userLocation.longitude)
        drawCircle(
            color = UserGpsBlue.copy(alpha = 0.16f),
            radius = 24.dp.toPx(),
            center = userPos,
        )
        drawCircle(
            color = Color.White,
            radius = 10.dp.toPx(),
            center = userPos,
        )
        drawCircle(
            color = UserGpsBlue,
            radius = 7.dp.toPx(),
            center = userPos,
        )

        // 9. Custom Vector Teardrop Pins for Branches & ATMs + Callout Labels
        val unselected = branches.filter { it.branch.id != selectedBranch?.branch?.id }
        val orderedBranches = unselected + listOfNotNull(selectedBranch)

        for (bDist in orderedBranches) {
            val b = bDist.branch
            val isSelected = selectedBranch?.branch?.id == b.id
            val isAtm = b.name.contains("ATM", ignoreCase = true) ||
                b.type.equals("ATM", ignoreCase = true) ||
                b.type.equals("CDM", ignoreCase = true)
            val pinPos = projection.toScreen(b.latitude, b.longitude)

            if (isSelected) {
                drawCircle(
                    color = (if (isDark) ChampagneRose else Color(0xFF3B82F6)).copy(alpha = 0.22f),
                    radius = 32.dp.toPx(),
                    center = Offset(pinPos.x, pinPos.y - 16.dp.toPx()),
                )
                drawTeardropPin(
                    tip = pinPos,
                    radius = 18.dp.toPx(),
                    pinColor = selectedPinColor,
                    isAtm = isAtm,
                )
                drawPinLabelPill(
                    text = b.name,
                    anchorAbove = Offset(pinPos.x, pinPos.y - 44.dp.toPx()),
                    isSelected = true,
                    isDark = isDark,
                    textMeasurer = textMeasurer,
                )
            } else {
                drawTeardropPin(
                    tip = pinPos,
                    radius = 14.dp.toPx(),
                    pinColor = if (isAtm) atmPinColor else branchPinColor,
                    isAtm = isAtm,
                )
                drawPinLabelPill(
                    text = b.name,
                    anchorAbove = Offset(pinPos.x, pinPos.y - 34.dp.toPx()),
                    isSelected = false,
                    isDark = isDark,
                    textMeasurer = textMeasurer,
                )
            }
        }
    }
}

private fun DrawScope.drawParkArea(
    projection: MapProjection,
    topLeft: GeoPoint,
    bottomRight: GeoPoint,
    label: String,
    parkColor: Color,
    labelColor: Color,
    labelBg: Color,
    textMeasurer: TextMeasurer,
) {
    val p1 = projection.toScreen(topLeft)
    val p2 = projection.toScreen(bottomRight)
    val left = minOf(p1.x, p2.x)
    val top = minOf(p1.y, p2.y)
    val w = kotlin.math.abs(p2.x - p1.x)
    val h = kotlin.math.abs(p2.y - p1.y)
    if (w < 12f || h < 12f) return

    drawRoundRect(
        color = parkColor,
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
    )
    drawStreetLabel(
        text = label,
        center = Offset(left + w / 2f, top + h / 2f),
        color = labelColor,
        bgColor = labelBg,
        textMeasurer = textMeasurer,
    )
}

private fun DrawScope.drawStreetLabel(
    text: String,
    center: Offset,
    color: Color,
    bgColor: Color,
    textMeasurer: TextMeasurer,
) {
    val measured = textMeasurer.measure(
        text = text,
        style = TextStyle(
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = color,
        ),
    )
    val tl = Offset(
        x = (center.x - measured.size.width / 2f).coerceIn(8f, size.width - measured.size.width - 8f),
        y = (center.y - measured.size.height / 2f).coerceIn(8f, size.height - measured.size.height - 8f),
    )
    drawRoundRect(
        color = bgColor,
        topLeft = Offset(tl.x - 4.dp.toPx(), tl.y - 1.5.dp.toPx()),
        size = Size(measured.size.width + 8.dp.toPx(), measured.size.height + 3.dp.toPx()),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
    )
    drawText(textLayoutResult = measured, topLeft = tl)
}

private fun DrawScope.drawPinLabelPill(
    text: String,
    anchorAbove: Offset,
    isSelected: Boolean,
    isDark: Boolean,
    textMeasurer: TextMeasurer,
) {
    val measured = textMeasurer.measure(
        text = text,
        style = TextStyle(
            fontSize = if (isSelected) 11.sp else 9.5.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
            color = when {
                isSelected && isDark -> SpaceNavyTop
                isSelected -> Color.White
                isDark -> Color(0xFFF8FAFC)
                else -> MidnightNavyPin
            },
        ),
    )
    val padH = 8.dp.toPx()
    val padV = 3.5.dp.toPx()
    val boxW = measured.size.width + padH * 2
    val boxH = measured.size.height + padV * 2
    val tl = Offset(
        x = (anchorAbove.x - boxW / 2f).coerceIn(8f, size.width - boxW - 8f),
        y = (anchorAbove.y - boxH).coerceIn(8f, size.height - boxH - 8f),
    )
    drawRoundRect(
        color = when {
            isSelected && isDark -> ChampagneRose
            isSelected -> MidnightNavyPin
            isDark -> CosmicCardSurface
            else -> Color.White.copy(alpha = 0.94f)
        },
        topLeft = tl,
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(boxH / 2f, boxH / 2f),
    )
    if (!isSelected) {
        drawRoundRect(
            color = if (isDark) ChampagneRose.copy(alpha = 0.35f) else StreetCasing,
            topLeft = tl,
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(boxH / 2f, boxH / 2f),
            style = Stroke(width = 1.dp.toPx()),
        )
    }
    drawText(
        textLayoutResult = measured,
        topLeft = Offset(tl.x + padH, tl.y + padV),
    )
}

private fun DrawScope.drawTeardropPin(
    tip: Offset,
    radius: Float,
    pinColor: Color,
    isAtm: Boolean,
) {
    val center = Offset(tip.x, tip.y - radius * 1.45f)

    // Subtle ground shadow
    drawCircle(
        color = Color.Black.copy(alpha = 0.14f),
        radius = radius * 0.48f,
        center = Offset(tip.x, tip.y + 1.5.dp.toPx()),
    )

    // Teardrop body path
    val teardrop = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(center.x - radius * 0.84f, center.y + radius * 0.42f)
        lineTo(center.x + radius * 0.84f, center.y + radius * 0.42f)
        close()
    }
    drawPath(path = teardrop, color = pinColor)
    drawCircle(color = pinColor, radius = radius, center = center)
    drawCircle(
        color = Color.White,
        radius = radius,
        center = center,
        style = Stroke(width = 2.dp.toPx()),
    )

    // Inner glyph: Bank building or ATM card icon
    val innerColor = Color.White
    val iconR = radius * 0.44f
    if (isAtm) {
        // Minimalist ATM card glyph
        drawRoundRect(
            color = innerColor,
            topLeft = Offset(center.x - iconR, center.y - iconR * 0.68f),
            size = Size(iconR * 2f, iconR * 1.36f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = Stroke(width = 1.6.dp.toPx()),
        )
        drawLine(
            color = innerColor,
            start = Offset(center.x - iconR, center.y - iconR * 0.18f),
            end = Offset(center.x + iconR, center.y - iconR * 0.18f),
            strokeWidth = 1.6.dp.toPx(),
        )
    } else {
        // Minimalist Bank pediment + columns glyph
        val roof = Path().apply {
            moveTo(center.x, center.y - iconR * 0.95f)
            lineTo(center.x - iconR, center.y - iconR * 0.25f)
            lineTo(center.x + iconR, center.y - iconR * 0.25f)
            close()
        }
        drawPath(path = roof, color = innerColor)
        for (dx in listOf(-iconR * 0.55f, 0f, iconR * 0.55f)) {
            drawLine(
                color = innerColor,
                start = Offset(center.x + dx, center.y - iconR * 0.15f),
                end = Offset(center.x + dx, center.y + iconR * 0.65f),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
        drawLine(
            color = innerColor,
            start = Offset(center.x - iconR, center.y + iconR * 0.78f),
            end = Offset(center.x + iconR, center.y + iconR * 0.78f),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}
