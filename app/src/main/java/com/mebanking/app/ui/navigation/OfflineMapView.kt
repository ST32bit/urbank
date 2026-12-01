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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicEmeraldText
import com.mebanking.app.ui.theme.IceMist
import com.mebanking.app.ui.theme.PlatinumIce
import com.mebanking.app.ui.theme.SapphireGlow
import com.mebanking.app.ui.theme.SpaceNavyTop
import com.mebanking.app.ui.theme.StellarCyan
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
private val CdmAmberPin = Color(0xFFD97706)
private val UserGpsBlue = Color(0xFF3B82F6)

private data class MapStreet(
    val name: String,
    val start: GeoPoint,
    val end: GeoPoint,
    val isMajor: Boolean = true,
)

private val DISTRICT_1_BOUNDS = BoundingBox(
    minLat = 10.7652,
    maxLat = 10.7820,
    minLon = 106.6908,
    maxLon = 106.7088,
)

private val DISTRICT_1_STREETS = listOf(
    // Continuous District 1 grid extending smoothly off-screen (eliminates disconnected street stubs)
    MapStreet("Đ. Nguyễn Thị Minh Khai", GeoPoint(10.7865, 106.6835), GeoPoint(10.7822, 106.7064), true),
    MapStreet("Đ. Lê Thánh Tôn", GeoPoint(10.7845, 106.6845), GeoPoint(10.7732, 106.7066), true),
    MapStreet("Đ. Lê Lợi", GeoPoint(10.7718, 106.6972), GeoPoint(10.7772, 106.7042), true),
    MapStreet("Đ. Hàm Nghi", GeoPoint(10.7716, 106.6972), GeoPoint(10.7688, 106.7062), true),
    MapStreet("Đ. Trần Hưng Đạo", GeoPoint(10.7716, 106.6972), GeoPoint(10.7555, 106.6835), true),
    MapStreet("Đ. Võ Văn Kiệt", GeoPoint(10.7652, 106.6830), GeoPoint(10.7688, 106.7062), true),
    MapStreet("Đ. Pasteur", GeoPoint(10.7895, 106.6922), GeoPoint(10.7682, 106.7032), true),
    MapStreet("Đ. Nam Kỳ Khởi Nghĩa", GeoPoint(10.7895, 106.6896), GeoPoint(10.7678, 106.7018), false),
    MapStreet("Phố đi bộ Nguyễn Huệ", GeoPoint(10.7768, 106.7014), GeoPoint(10.7686, 106.7062), true),
    MapStreet("Đ. Đồng Khởi", GeoPoint(10.7842, 106.6968), GeoPoint(10.7686, 106.7066), true),
    MapStreet("Đ. Tôn Đức Thắng", GeoPoint(10.7890, 106.7064), GeoPoint(10.7685, 106.7060), true),
    MapStreet("Đ. Hai Bà Trưng", GeoPoint(10.7895, 106.6952), GeoPoint(10.7715, 106.7064), false),
    MapStreet("Đ. Cách Mạng Tháng 8", GeoPoint(10.7860, 106.6830), GeoPoint(10.7718, 106.6972), false),
    MapStreet("Đ. Lý Tự Trọng", GeoPoint(10.7825, 106.6850), GeoPoint(10.7722, 106.7064), false),
    MapStreet("Đ. Lê Lai", GeoPoint(10.7718, 106.6972), GeoPoint(10.7662, 106.6835), false),
    MapStreet("Đ. Nguyễn Thái Học", GeoPoint(10.7718, 106.6972), GeoPoint(10.7618, 106.6938), false),
    MapStreet("Đ. Calmette", GeoPoint(10.7716, 106.6988), GeoPoint(10.7640, 106.7002), false),
    MapStreet("Đ. Phó Đức Chính", GeoPoint(10.7716, 106.6972), GeoPoint(10.7672, 106.7008), false),
    // South Corridor: District 4 -> District 7
    MapStreet("Cầu Khánh Hội • Nguyễn Tất Thành", GeoPoint(10.7685, 106.7060), GeoPoint(10.7525, 106.7082), true),
    MapStreet("Đ. Bến Vân Đồn", GeoPoint(10.7648, 106.6830), GeoPoint(10.7662, 106.7060), false),
    MapStreet("Đ. Khánh Hội • Cầu Kênh Tẻ", GeoPoint(10.7660, 106.7015), GeoPoint(10.7460, 106.7008), true),
    MapStreet("Đ. Nguyễn Hữu Thọ", GeoPoint(10.7460, 106.7008), GeoPoint(10.7265, 106.7012), true),
    MapStreet("Đ. Nguyễn Thị Thập", GeoPoint(10.7412, 106.6945), GeoPoint(10.7405, 106.7165), true),
    MapStreet("Đ. Nguyễn Văn Linh", GeoPoint(10.7310, 106.6920), GeoPoint(10.7308, 106.7265), true),
    MapStreet("Đ. Tôn Dật Tiên (Phú Mỹ Hưng)", GeoPoint(10.7310, 106.7165), GeoPoint(10.7275, 106.7210), false),
)

/**
 * Custom Jetpack Compose Canvas rendering a clear Silver/Light or Apple-Maps-Dark inspired HCMC vector map,
 * named streets, rivers/canals/bridges, parks, custom teardrop pins (Branch/ATM/CDM) with collision-culled labels,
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
    onMapLongPress: ((GeoPoint) -> Unit)? = null,
) {
    var internalZoom by remember { mutableFloatStateOf(zoom) }
    var internalPanOffset by remember { mutableStateOf(panOffset) }
    val textMeasurer = rememberTextMeasurer()
    val isDark = rememberIsDarkTheme()

    // High-contrast Apple Maps Dark inspired colors so roads, land blocks, and water separate clearly
    val mapSurfaceColor = if (isDark) Color(0xFF151E30) else SilverMapBg
    val blockColor = if (isDark) Color(0xFF1C2942) else CityBlockBg
    val blockBorderColor = if (isDark) Color(0xFF253554) else Color.Transparent
    val riverColor = if (isDark) Color(0xFF0A1628) else RiverBlueTint
    val riverBankColor = if (isDark) Color(0xFF2B4C78) else Color(0xFF93C5FD)
    val riverLabelCol = if (isDark) Color(0xFF7DD3FC) else RiverLabelColor
    val parkColor = if (isDark) Color(0xFF132D27) else ParkGreenTint
    val parkBorderColor = if (isDark) Color(0xFF1E493F) else Color(0xFFBBF7D0)
    val parkLabelCol = if (isDark) Color(0xFF6EE7B7) else ParkLabelColor
    val minorStreetCasing = if (isDark) Color(0xFF0C1220) else StreetCasing
    val minorStreetFill = if (isDark) Color(0xFF263757) else StreetFill
    val majorStreetCasing = if (isDark) Color(0xFF0B111E) else Color(0xFFB6C4D6)
    val majorStreetFill = if (isDark) Color(0xFF394E78) else StreetFill
    val majorStreetSheen = if (isDark) Color(0xFF516B9C).copy(alpha = 0.50f) else Color.Transparent
    val streetLabelCol = if (isDark) PlatinumIce else StreetLabelColor
    val labelHaloBg = if (isDark) Color(0xD90E1626) else Color.White.copy(alpha = 0.84f)
    val routeCasingCol = if (isDark) StellarCyan.copy(alpha = 0.34f) else RoyalBluePin.copy(alpha = 0.28f)
    val routeMainCol = if (isDark) StellarCyan else ActiveRouteBlue
    val selectedPinColor = if (isDark) Color(0xFF38BDF8) else MidnightNavyPin
    val branchPinColor = if (isDark) Color(0xFF3B82F6) else RoyalBluePin
    val atmPinColor = if (isDark) Color(0xFF10B981) else EmeraldPin
    val cdmPinColor = if (isDark) Color(0xFFF59E0B) else CdmAmberPin

    val effectiveZoom = if (onTransform != null) zoom else internalZoom
    val effectivePanOffset = if (onTransform != null) panOffset else internalPanOffset

    // Focus viewport on District 1 unless user/selected branch/route expands to District 4 or District 7
    val bounds = remember(userLocation, selectedBranch, currentRoute, roadGraph) {
        val focusPoints = buildList {
            add(userLocation)
            selectedBranch?.branch?.let { add(GeoPoint(it.latitude, it.longitude)) }
            currentRoute?.nodes?.forEach { add(GeoPoint(it.latitude, it.longitude)) }
        }
        val outsideDistrict1 = focusPoints.any { pt ->
            pt.latitude < DISTRICT_1_BOUNDS.minLat ||
                pt.latitude > DISTRICT_1_BOUNDS.maxLat ||
                pt.longitude < DISTRICT_1_BOUNDS.minLon ||
                pt.longitude > DISTRICT_1_BOUNDS.maxLon
        }
        if (outsideDistrict1) {
            BoundingBox.fromPoints(
                focusPoints,
                paddingFraction = 0.28,
            )
        } else {
            DISTRICT_1_BOUNDS
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(effectiveZoom, effectivePanOffset, branches, bounds, onMapLongPress) {
                detectTapGestures(
                    onTap = { tapOffset ->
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
                    },
                    onLongPress = { offset ->
                        if (onMapLongPress != null) {
                            val projection = MapProjection(
                                bounds = bounds,
                                canvasWidth = size.width.toFloat(),
                                canvasHeight = size.height.toFloat(),
                                zoom = effectiveZoom,
                                panOffset = effectivePanOffset,
                            )
                            onMapLongPress(projection.toGeoPoint(offset.x, offset.y))
                        }
                    },
                )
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

        // Screen-space safe frame keeping text pills clear of Top Search Card & Bottom Card
        val safeTopY = 188.dp.toPx()
        val safeBottomY = size.height - (if (selectedBranch != null) 246.dp.toPx() else 44.dp.toPx())
        val safeRightX = size.width - 68.dp.toPx() // avoid zoom buttons on the right
        val occupiedRects = mutableListOf<Rect>()

        // 1. Map Surface + Subtle Terrain Architectural Lattice (so outer corners stay grounded)
        drawRect(color = mapSurfaceColor)
        val gridLineColor = if (isDark) Color(0xFF1A263D) else Color(0xFFE5EAF0)
        val gridStep = 44.dp.toPx()
        var gx = 0f
        while (gx < size.width) {
            drawLine(gridLineColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 0.7.dp.toPx())
            gx += gridStep
        }
        var gy = 0f
        while (gy < size.height) {
            drawLine(gridLineColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 0.7.dp.toPx())
            gy += gridStep
        }

        // 2. Saigon River (Q1 - Q4 - Q7 corridor), Ben Nghe Canal (Q1/Q4) & Kenh Te Canal (Q4/Q7)
        val riverTopLeft = projection.toScreen(10.7850, 106.7062)
        val riverMid1 = projection.toScreen(10.7700, 106.7068)
        val riverMid2 = projection.toScreen(10.7520, 106.7120)
        val riverBottom = projection.toScreen(10.7200, 106.7260)
        val riverRightTop = projection.toScreen(10.7850, 106.7380)
        val riverRightBottom = projection.toScreen(10.7200, 106.7380)

        val riverPath = Path().apply {
            moveTo(riverTopLeft.x, riverTopLeft.y)
            cubicTo(riverMid1.x, riverMid1.y, riverMid2.x, riverMid2.y, riverBottom.x, riverBottom.y)
            lineTo(riverRightBottom.x, riverRightBottom.y)
            lineTo(riverRightTop.x, riverRightTop.y)
            close()
        }
        drawPath(path = riverPath, color = riverColor)

        val riverShorePath = Path().apply {
            moveTo(riverTopLeft.x, riverTopLeft.y)
            cubicTo(riverMid1.x, riverMid1.y, riverMid2.x, riverMid2.y, riverBottom.x, riverBottom.y)
        }
        drawPath(
            path = riverShorePath,
            color = riverBankColor,
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round),
        )

        // Ben Nghe Canal (separating District 1 & District 4)
        val canalStart = projection.toScreen(10.7684, 106.6880)
        val canalEnd = projection.toScreen(10.7680, 106.7072)
        val canalStroke = (11.dp.toPx() * effectiveZoom).coerceIn(7f, 24f)
        drawLine(
            color = riverBankColor.copy(alpha = 0.7f),
            start = canalStart,
            end = canalEnd,
            strokeWidth = canalStroke + 2.dp.toPx(),
        )
        drawLine(
            color = riverColor,
            start = canalStart,
            end = canalEnd,
            strokeWidth = canalStroke,
        )

        // Kenh Te Canal (separating District 4 & District 7)
        val kenhTeStart = projection.toScreen(10.7505, 106.6880)
        val kenhTeEnd = projection.toScreen(10.7495, 106.7150)
        val kenhTeStroke = (12.dp.toPx() * effectiveZoom).coerceIn(7f, 26f)
        drawLine(
            color = riverBankColor.copy(alpha = 0.7f),
            start = kenhTeStart,
            end = kenhTeEnd,
            strokeWidth = kenhTeStroke + 2.dp.toPx(),
        )
        drawLine(
            color = riverColor,
            start = kenhTeStart,
            end = kenhTeEnd,
            strokeWidth = kenhTeStroke,
        )

        // Crescent Lake (Hồ Bán Nguyệt - Phú Mỹ Hưng, Quận 7)
        val crescentCenter = projection.toScreen(10.7292, 106.7200)
        if (crescentCenter.x in -100f..(size.width + 100f) && crescentCenter.y in -100f..(size.height + 100f)) {
            val lakeR = 18.dp.toPx() * effectiveZoom.coerceIn(0.6f, 1.8f)
            drawCircle(
                color = riverBankColor.copy(alpha = 0.65f),
                radius = lakeR + 1.5.dp.toPx(),
                center = crescentCenter,
            )
            drawCircle(
                color = riverColor,
                radius = lakeR,
                center = crescentCenter,
            )
        }

        // 3. Parks (Công viên 23/9, Công viên Lam Sơn)
        drawParkArea(
            projection = projection,
            topLeft = GeoPoint(10.7718, 106.6932),
            bottomRight = GeoPoint(10.7686, 106.6972),
            parkColor = parkColor,
            parkBorder = parkBorderColor,
        )
        drawParkArea(
            projection = projection,
            topLeft = GeoPoint(10.7782, 106.7022),
            bottomRight = GeoPoint(10.7758, 106.7046),
            parkColor = parkColor,
            parkBorder = parkBorderColor,
        )

        // 4. Urban City Building Blocks (gives authentic structured blocks across District 1 & 4)
        val blockCoords = listOf(
            GeoPoint(10.7850, 106.6880) to GeoPoint(10.7825, 106.6915),
            GeoPoint(10.7845, 106.6928) to GeoPoint(10.7815, 106.6962),
            GeoPoint(10.7835, 106.6975) to GeoPoint(10.7805, 106.7012),
            GeoPoint(10.7798, 106.6936) to GeoPoint(10.7778, 106.6960),
            GeoPoint(10.7795, 106.6976) to GeoPoint(10.7774, 106.7002),
            GeoPoint(10.7772, 106.6978) to GeoPoint(10.7750, 106.7002),
            GeoPoint(10.7770, 106.6938) to GeoPoint(10.7746, 106.6966),
            GeoPoint(10.7745, 106.6998) to GeoPoint(10.7720, 106.7024),
            GeoPoint(10.7746, 106.6956) to GeoPoint(10.7724, 106.6980),
            GeoPoint(10.7750, 106.7026) to GeoPoint(10.7728, 106.7050),
            GeoPoint(10.7710, 106.6986) to GeoPoint(10.7690, 106.7010),
            GeoPoint(10.7718, 106.7024) to GeoPoint(10.7696, 106.7048),
            GeoPoint(10.7790, 106.7028) to GeoPoint(10.7770, 106.7052),
            GeoPoint(10.7765, 106.6895) to GeoPoint(10.7740, 106.6928),
            GeoPoint(10.7695, 106.6982) to GeoPoint(10.7676, 106.7012),
            GeoPoint(10.7642, 106.6968) to GeoPoint(10.7615, 106.7002),
            GeoPoint(10.7638, 106.7016) to GeoPoint(10.7610, 106.7050),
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
                if (blockBorderColor != Color.Transparent) {
                    drawRoundRect(
                        color = blockBorderColor,
                        topLeft = Offset(left, top),
                        size = Size(bw, bh),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        style = Stroke(width = 0.7.dp.toPx()),
                    )
                }
            }
        }

        // 5. Named District 1 Vector Streets (minor casing -> minor fill -> major casing -> major fill -> Ben Thanh roundabout)
        val zoomFactor = effectiveZoom.coerceIn(0.8f, 2.0f)
        val minorW = 4.6.dp.toPx() * zoomFactor
        val majorW = 7.4.dp.toPx() * zoomFactor
        for (street in DISTRICT_1_STREETS.filter { !it.isMajor }) {
            val p1 = projection.toScreen(street.start)
            val p2 = projection.toScreen(street.end)
            drawLine(
                color = minorStreetCasing,
                start = p1,
                end = p2,
                strokeWidth = minorW + 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
        for (street in DISTRICT_1_STREETS.filter { !it.isMajor }) {
            val p1 = projection.toScreen(street.start)
            val p2 = projection.toScreen(street.end)
            drawLine(
                color = minorStreetFill,
                start = p1,
                end = p2,
                strokeWidth = minorW,
                cap = StrokeCap.Round,
            )
        }
        for (street in DISTRICT_1_STREETS.filter { it.isMajor }) {
            val p1 = projection.toScreen(street.start)
            val p2 = projection.toScreen(street.end)
            drawLine(
                color = majorStreetCasing,
                start = p1,
                end = p2,
                strokeWidth = majorW + 2.6.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
        for (street in DISTRICT_1_STREETS.filter { it.isMajor }) {
            val p1 = projection.toScreen(street.start)
            val p2 = projection.toScreen(street.end)
            drawLine(
                color = majorStreetFill,
                start = p1,
                end = p2,
                strokeWidth = majorW,
                cap = StrokeCap.Round,
            )
            if (majorStreetSheen != Color.Transparent) {
                drawLine(
                    color = majorStreetSheen,
                    start = p1,
                    end = p2,
                    strokeWidth = 1.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
                )
            }
        }

        // 6. Ben Thanh Roundabout (Vòng xoay Quách Thị Trang) tying central District 1 avenues cleanly
        val benThanhHub = projection.toScreen(10.7717, 106.6972)
        val hubOuterR = 11.dp.toPx() * zoomFactor
        drawCircle(color = majorStreetCasing, radius = hubOuterR + 1.5.dp.toPx(), center = benThanhHub)
        drawCircle(color = majorStreetFill, radius = hubOuterR, center = benThanhHub)
        drawCircle(color = parkColor, radius = hubOuterR * 0.48f, center = benThanhHub)

        // 7. Highlighted Walking Route Polyline (auto-highlights nearest branch when none selected)
        val nearestBranch = branches.minByOrNull { it.routeResult?.totalDistanceMeters ?: it.directDistanceMeters }
        val activeTarget = selectedBranch ?: nearestBranch
        val routePoints: List<Offset> = when {
            currentRoute != null && currentRoute.nodes.size >= 2 -> {
                currentRoute.nodes.map { projection.toScreen(it.latitude, it.longitude) }
            }
            activeTarget?.routeResult != null && activeTarget.routeResult.nodes.size >= 2 -> {
                activeTarget.routeResult.nodes.map { projection.toScreen(it.latitude, it.longitude) }
            }
            activeTarget != null -> {
                val start = projection.toScreen(userLocation)
                val end = projection.toScreen(activeTarget.branch.latitude, activeTarget.branch.longitude)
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
            val routeNodes = currentRoute?.nodes.orEmpty()
            for (i in 1 until routeNodes.lastIndex) {
                val wp = projection.toScreen(routeNodes[i].latitude, routeNodes[i].longitude)
                drawCircle(
                    color = routeMainCol,
                    radius = 5.5.dp.toPx(),
                    center = wp,
                )
                drawCircle(
                    color = Color.White,
                    radius = 3.dp.toPx(),
                    center = wp,
                )
            }
        }

        // 8. User GPS Location Marker (register footprint so labels don't overlap user dot)
        val userPos = projection.toScreen(userLocation.latitude, userLocation.longitude)
        drawCircle(
            color = UserGpsBlue.copy(alpha = 0.22f),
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
        if (userPos.y in safeTopY..safeBottomY) {
            occupiedRects += Rect(
                left = userPos.x - 16.dp.toPx(),
                top = userPos.y - 16.dp.toPx(),
                right = userPos.x + 16.dp.toPx(),
                bottom = userPos.y + 16.dp.toPx(),
            )
            tryDrawMapLabel(
                text = "Vị trí của bạn",
                center = Offset(userPos.x, userPos.y - 24.dp.toPx()),
                color = Color.White,
                bgColor = UserGpsBlue.copy(alpha = 0.92f),
                fontWeight = FontWeight.Bold,
                fontSizeSp = 10.5f,
                safeBounds = Rect(8.dp.toPx(), safeTopY - 24.dp.toPx(), safeRightX, safeBottomY),
                occupiedRects = occupiedRects,
                textMeasurer = textMeasurer,
            )
        }

        // 9. Reserve all visible pin footprints first (clipped above Bottom Card so no pin tips peek underneath)
        val pinBottomClipY = if (selectedBranch != null) size.height - 232.dp.toPx() else size.height - 28.dp.toPx()
        val visibleBranches = branches.filter { bDist ->
            val pos = projection.toScreen(bDist.branch.latitude, bDist.branch.longitude)
            pos.x in -30f..(size.width + 30f) && pos.y in -24f..pinBottomClipY
        }
        val unselected = visibleBranches.filter { it.branch.id != selectedBranch?.branch?.id }
        val orderedBranches = unselected + listOfNotNull(
            selectedBranch?.takeIf { sel ->
                val pos = projection.toScreen(sel.branch.latitude, sel.branch.longitude)
                pos.x in -30f..(size.width + 30f) && pos.y in -24f..pinBottomClipY
            },
        )

        for (bDist in orderedBranches) {
            val b = bDist.branch
            val pinPos = projection.toScreen(b.latitude, b.longitude)
            if (pinPos.x !in -30f..(size.width + 30f) || pinPos.y !in -20f..pinBottomClipY) continue

            val isSelected = selectedBranch?.branch?.id == b.id
            val isCdm = b.type.equals("CDM", ignoreCase = true) ||
                b.name.contains("CDM", ignoreCase = true)
            val isAtm = isCdm ||
                b.name.contains("ATM", ignoreCase = true) ||
                b.type.equals("ATM", ignoreCase = true)
            val defaultPinColor = when {
                isCdm -> cdmPinColor
                isAtm -> atmPinColor
                else -> branchPinColor
            }
            val pinR = if (isSelected) 18.dp.toPx() else 14.dp.toPx()
            if (isSelected) {
                drawCircle(
                    color = StellarCyan.copy(alpha = 0.28f),
                    radius = 32.dp.toPx(),
                    center = Offset(pinPos.x, pinPos.y - 16.dp.toPx()),
                )
            }
            drawTeardropPin(
                tip = pinPos,
                radius = pinR,
                pinColor = if (isSelected) selectedPinColor else defaultPinColor,
                isAtm = isAtm,
            )
            occupiedRects += Rect(
                left = pinPos.x - pinR - 1.5.dp.toPx(),
                top = pinPos.y - pinR * 2.2f,
                right = pinPos.x + pinR + 1.5.dp.toPx(),
                bottom = pinPos.y + 1.5.dp.toPx(),
            )
        }

        // 10. Selected branch prominent callout pill (always placed cleanly if inside viewport)
        val displayedHighlight = selectedBranch ?: nearestBranch
        displayedHighlight?.let { sel ->
            val pinPos = projection.toScreen(sel.branch.latitude, sel.branch.longitude)
            if (pinPos.x in 0f..size.width && pinPos.y in safeTopY..(safeBottomY + 40.dp.toPx())) {
                val isNearestSel = sel.branch.id == nearestBranch?.branch?.id
                val labelText = if (isNearestSel) {
                    "Gần nhất • ${shortBranchLabel(sel.branch.name)}"
                } else {
                    sel.branch.name
                }
                placePinLabelWithCollision(
                    text = labelText,
                    pinTip = pinPos,
                    isSelected = true,
                    isDark = isDark,
                    safeBounds = Rect(12.dp.toPx(), safeTopY - 24.dp.toPx(), safeRightX, safeBottomY + 12.dp.toPx()),
                    occupiedRects = occupiedRects,
                    textMeasurer = textMeasurer,
                    forceDraw = true,
                )
            }
        }

        // 11. Unselected branch compact short labels (collision-culled — clean multi-slot layout)
        for (bDist in unselected) {
            val b = bDist.branch
            val pinPos = projection.toScreen(b.latitude, b.longitude)
            if (pinPos.x !in 14.dp.toPx()..safeRightX || pinPos.y !in (safeTopY - 12.dp.toPx())..safeBottomY) continue
            placePinLabelWithCollision(
                text = shortBranchLabel(b.name),
                pinTip = pinPos,
                isSelected = false,
                isDark = isDark,
                safeBounds = Rect(10.dp.toPx(), safeTopY - 12.dp.toPx(), safeRightX, safeBottomY),
                occupiedRects = occupiedRects,
                textMeasurer = textMeasurer,
                forceDraw = false,
            )
        }

        // 12. Water, Park, District & Major Street Labels (tries multiple spots along roads to avoid pins)
        val riverLabelPos = projection.toScreen(10.7748, 106.7068)
        tryDrawMapLabel(
            text = "Sông Sài Gòn",
            center = riverLabelPos,
            color = riverLabelCol,
            bgColor = Color.Transparent,
            fontWeight = FontWeight.Bold,
            fontSizeSp = 10.5f,
            safeBounds = Rect(8.dp.toPx(), safeTopY, size.width - 8.dp.toPx(), safeBottomY),
            occupiedRects = occupiedRects,
            textMeasurer = textMeasurer,
        )

        val cv239Pos = projection.toScreen(10.7702, 106.6952)
        tryDrawMapLabel(
            text = "Công viên 23/9",
            center = cv239Pos,
            color = parkLabelCol,
            bgColor = Color.Transparent,
            fontWeight = FontWeight.SemiBold,
            fontSizeSp = 9.5f,
            safeBounds = Rect(12.dp.toPx(), safeTopY, safeRightX, safeBottomY),
            occupiedRects = occupiedRects,
            textMeasurer = textMeasurer,
        )

        val lamSonPos = projection.toScreen(10.7770, 106.7034)
        tryDrawMapLabel(
            text = "CV Lam Sơn",
            center = lamSonPos,
            color = parkLabelCol,
            bgColor = Color.Transparent,
            fontWeight = FontWeight.SemiBold,
            fontSizeSp = 9.5f,
            safeBounds = Rect(12.dp.toPx(), safeTopY, safeRightX, safeBottomY),
            occupiedRects = occupiedRects,
            textMeasurer = textMeasurer,
        )

        val roadLabelFractions = floatArrayOf(0.28f, 0.72f, 0.50f, 0.18f, 0.82f)
        for (street in DISTRICT_1_STREETS.filter { it.isMajor }) {
            val p1 = projection.toScreen(street.start)
            val p2 = projection.toScreen(street.end)
            for (t in roadLabelFractions) {
                val pt = Offset(p1.x + (p2.x - p1.x) * t, p1.y + (p2.y - p1.y) * t)
                if (tryDrawMapLabel(
                        text = street.name,
                        center = pt,
                        color = streetLabelCol,
                        bgColor = labelHaloBg,
                        fontWeight = FontWeight.SemiBold,
                        fontSizeSp = 9f,
                        safeBounds = Rect(14.dp.toPx(), safeTopY, safeRightX, safeBottomY),
                        occupiedRects = occupiedRects,
                        textMeasurer = textMeasurer,
                    )
                ) {
                    break
                }
            }
        }
    }
}

private fun shortBranchLabel(fullName: String): String = when {
    fullName.contains("Hội Sở", ignoreCase = true) -> "Hội sở Q.1"
    fullName.contains("Lê Lợi - Pasteur", ignoreCase = true) -> "Lê Lợi • Pasteur"
    fullName.contains("Chợ Bến Thành", ignoreCase = true) -> "Chợ Bến Thành"
    fullName.contains("Nguyễn Huệ", ignoreCase = true) -> "Nguyễn Huệ"
    fullName.contains("Hàm Nghi", ignoreCase = true) -> "Hàm Nghi"
    fullName.contains("Trần Hưng Đạo", ignoreCase = true) -> "Trần Hưng Đạo"
    fullName.contains("Quận 4", ignoreCase = true) -> "Q.4 • Khánh Hội"
    fullName.contains("Tân Phong", ignoreCase = true) -> "Q.7 • Tân Phong"
    fullName.contains("Crescent Mall", ignoreCase = true) -> "Crescent Mall"
    else -> fullName.take(16)
}

private fun DrawScope.drawParkArea(
    projection: MapProjection,
    topLeft: GeoPoint,
    bottomRight: GeoPoint,
    parkColor: Color,
    parkBorder: Color,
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
    drawRoundRect(
        color = parkBorder,
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
        style = Stroke(width = 0.8.dp.toPx()),
    )
}

private fun DrawScope.tryDrawMapLabel(
    text: String,
    center: Offset,
    color: Color,
    bgColor: Color,
    fontWeight: FontWeight,
    fontSizeSp: Float,
    safeBounds: Rect,
    occupiedRects: MutableList<Rect>,
    textMeasurer: TextMeasurer,
): Boolean {
    val measured = textMeasurer.measure(
        text = text,
        style = TextStyle(
            fontSize = fontSizeSp.sp,
            fontWeight = fontWeight,
            color = color,
        ),
    )
    val padX = 4.dp.toPx()
    val padY = 1.5.dp.toPx()
    val boxW = measured.size.width + padX * 2
    val boxH = measured.size.height + padY * 2
    val tl = Offset(center.x - boxW / 2f, center.y - boxH / 2f)
    val rect = Rect(tl.x, tl.y, tl.x + boxW, tl.y + boxH)

    if (rect.left < safeBounds.left || rect.top < safeBounds.top ||
        rect.right > safeBounds.right || rect.bottom > safeBounds.bottom
    ) {
        return false
    }
    if (occupiedRects.any { it.overlaps(rect.inflate(1.5.dp.toPx())) }) {
        return false
    }

    occupiedRects += rect.inflate(1.5.dp.toPx())
    if (bgColor != Color.Transparent) {
        drawRoundRect(
            color = bgColor,
            topLeft = tl,
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        )
    }
    drawText(
        textLayoutResult = measured,
        topLeft = Offset(tl.x + padX, tl.y + padY),
    )
    return true
}

private fun DrawScope.placePinLabelWithCollision(
    text: String,
    pinTip: Offset,
    isSelected: Boolean,
    isDark: Boolean,
    safeBounds: Rect,
    occupiedRects: MutableList<Rect>,
    textMeasurer: TextMeasurer,
    forceDraw: Boolean,
) {
    val measured = textMeasurer.measure(
        text = text,
        style = TextStyle(
            fontSize = if (isSelected) 11.5.sp else 9.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
            color = when {
                isSelected && isDark -> SpaceNavyTop
                isSelected -> Color.White
                isDark -> Color(0xFFF8FAFC)
                else -> MidnightNavyPin
            },
        ),
    )
    val padH = if (isSelected) 9.dp.toPx() else 6.dp.toPx()
    val padV = if (isSelected) 4.dp.toPx() else 2.5.dp.toPx()
    val boxW = measured.size.width + padH * 2
    val boxH = measured.size.height + padV * 2
    val pinHeadTopY = pinTip.y - (if (isSelected) 44.dp.toPx() else 34.dp.toPx())
    val pinCenterY = pinTip.y - (if (isSelected) 24.dp.toPx() else 18.dp.toPx())
    val pinOffsetX = if (isSelected) 22.dp.toPx() else 16.dp.toPx()

    // Try 8 non-overlapping clock anchors around the pin so nearby pins can each find a clean slot
    val candidates = listOf(
        Offset(pinTip.x - boxW / 2f, pinHeadTopY - boxH),
        Offset(pinTip.x + pinOffsetX, pinCenterY - boxH / 2f),
        Offset(pinTip.x - pinOffsetX - boxW, pinCenterY - boxH / 2f),
        Offset(pinTip.x - boxW / 2f, pinTip.y + 4.dp.toPx()),
        Offset(pinTip.x + pinOffsetX * 0.7f, pinHeadTopY - boxH * 0.85f),
        Offset(pinTip.x - pinOffsetX * 0.7f - boxW, pinHeadTopY - boxH * 0.85f),
        Offset(pinTip.x + pinOffsetX * 0.7f, pinTip.y + 2.dp.toPx()),
        Offset(pinTip.x - pinOffsetX * 0.7f - boxW, pinTip.y + 2.dp.toPx()),
    )

    val chosenTl = candidates.firstOrNull { tl ->
        val rect = Rect(tl.x, tl.y, tl.x + boxW, tl.y + boxH)
        rect.left >= safeBounds.left &&
            rect.top >= safeBounds.top &&
            rect.right <= safeBounds.right &&
            rect.bottom <= safeBounds.bottom &&
            occupiedRects.none { it.overlaps(rect.inflate(1.5.dp.toPx())) }
    } ?: if (forceDraw) {
        Offset(
            x = (pinTip.x - boxW / 2f).coerceIn(safeBounds.left, (safeBounds.right - boxW).coerceAtLeast(safeBounds.left)),
            y = (pinHeadTopY - boxH).coerceIn(safeBounds.top, (safeBounds.bottom - boxH).coerceAtLeast(safeBounds.top)),
        )
    } else {
        return
    }

    val chosenRect = Rect(chosenTl.x, chosenTl.y, chosenTl.x + boxW, chosenTl.y + boxH)
    occupiedRects += chosenRect.inflate(1.5.dp.toPx())

    drawRoundRect(
        color = when {
            isSelected && isDark -> IceMist
            isSelected -> MidnightNavyPin
            isDark -> CosmicCardSolid.copy(alpha = 0.94f)
            else -> Color.White.copy(alpha = 0.96f)
        },
        topLeft = chosenTl,
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(boxH / 2f, boxH / 2f),
    )
    if (!isSelected) {
        drawRoundRect(
            color = if (isDark) SapphireGlow.copy(alpha = 0.42f) else StreetCasing,
            topLeft = chosenTl,
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(boxH / 2f, boxH / 2f),
            style = Stroke(width = 0.9.dp.toPx()),
        )
    }
    drawText(
        textLayoutResult = measured,
        topLeft = Offset(chosenTl.x + padH, chosenTl.y + padV),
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
