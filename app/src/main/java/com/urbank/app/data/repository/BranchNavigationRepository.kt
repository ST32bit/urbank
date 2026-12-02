package com.urbank.app.data.repository

import com.urbank.app.data.local.dao.BranchDao
import com.urbank.app.data.local.entity.BranchEntity
import com.urbank.app.data.navigation.RoadGraphLoader
import com.urbank.app.domain.model.navigation.BranchDistance
import com.urbank.app.domain.model.navigation.BranchFilter
import com.urbank.app.domain.model.navigation.GeoPoint
import com.urbank.app.domain.model.navigation.RoadGraph
import com.urbank.app.domain.model.navigation.RouteResult
import com.urbank.app.domain.navigation.AStarPathFinder
import com.urbank.app.domain.navigation.GeoDistanceCalculator
import com.urbank.app.domain.navigation.PathFinder
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream

/**
 * Repository orchestrating offline branch & ATM data access, spatial distance queries,
 * and road network route calculations.
 */
class BranchNavigationRepository(
    private val branchDao: BranchDao,
    private val roadGraphLoader: RoadGraphLoader,
    private val pathFinder: PathFinder = AStarPathFinder(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val graphMutex = Mutex()
    @Volatile
    private var cachedGraph: RoadGraph? = null

    /**
     * Loads the offline road graph or returns the cached instance.
     */
    suspend fun getRoadGraph(): RoadGraph {
        cachedGraph?.let { return it }
        return graphMutex.withLock {
            cachedGraph ?: withContext(ioDispatcher) {
                try {
                    roadGraphLoader.loadFromAssets("navigation/hcmc_road_network.json")
                } catch (e: Exception) {
                    val fileA = File("src/main/assets/navigation/hcmc_road_network.json")
                    val fileB = File("app/src/main/assets/navigation/hcmc_road_network.json")
                    val target = if (fileA.exists()) fileA else if (fileB.exists()) fileB else null
                    if (target != null && target.exists()) {
                        FileInputStream(target).use { roadGraphLoader.loadFromStream(it) }
                    } else {
                        throw e
                    }
                }
            }.also { cachedGraph = it }
        }
    }

    /**
     * Returns all branch and ATM entities from the database.
     */
    suspend fun getAllBranches(): List<BranchEntity> = withContext(ioDispatcher) {
        branchDao.getAllBranches()
    }

    /**
     * Inserts rich extended HCMC branches, 24/7 ATMs, and CDM cash deposit kiosks
     * idempotently for live app demos without affecting isolated DatabaseSeeder fixtures.
     */
    suspend fun seedExtendedDemoLocations() = withContext(ioDispatcher) {
        val extended = listOf(
            BranchEntity(
                id = 4L,
                name = "CDM 24/7 Phố đi bộ Nguyễn Huệ",
                address = "68 Nguyễn Huệ, Phường Bến Nghé, Quận 1, TP. Hồ Chí Minh",
                latitude = 10.7735,
                longitude = 106.7035,
                phone = "19001234",
                openingHours = "24/7 • Nạp & Rút tiền tự động",
                hasAtm = true,
            ),
            BranchEntity(
                id = 5L,
                name = "ATM 24/7 Ngã tư Lê Lợi - Pasteur",
                address = "95 Đường Lê Lợi, Phường Bến Thành, Quận 1, TP. Hồ Chí Minh",
                latitude = 10.7745,
                longitude = 106.6995,
                phone = "19001234",
                openingHours = "24/7",
                hasAtm = true,
            ),
            BranchEntity(
                id = 6L,
                name = "CDM 24/7 Hàm Nghi - Calmette",
                address = "142 Đường Hàm Nghi, Phường Nguyễn Thái Bình, Quận 1, TP. Hồ Chí Minh",
                latitude = 10.7698,
                longitude = 106.7015,
                phone = "19001234",
                openingHours = "24/7 • Nạp tiền mặt tức thì",
                hasAtm = true,
            ),
            BranchEntity(
                id = 7L,
                name = "ATM 24/7 Khánh Hội - Quận 4",
                address = "210 Đường Khánh Hội, Phường 6, Quận 4, TP. Hồ Chí Minh",
                latitude = 10.7530,
                longitude = 106.7010,
                phone = "19001234",
                openingHours = "24/7",
                hasAtm = true,
            ),
            BranchEntity(
                id = 8L,
                name = "ATM 24/7 Trần Hưng Đạo - Ký Con",
                address = "168 Đường Trần Hưng Đạo, Phường Nguyễn Cư Trinh, Quận 1, TP. Hồ Chí Minh",
                latitude = 10.7680,
                longitude = 106.6960,
                phone = "19001234",
                openingHours = "24/7",
                hasAtm = true,
            ),
            BranchEntity(
                id = 9L,
                name = "CDM 24/7 Crescent Mall Phú Mỹ Hưng",
                address = "101 Tôn Dật Tiên, Phường Tân Phú, Quận 7, TP. Hồ Chí Minh",
                latitude = 10.7280,
                longitude = 106.7210,
                phone = "19001234",
                openingHours = "24/7 • Nạp & Đổi ngoại tệ tự động",
                hasAtm = true,
            ),
        )
        branchDao.insertAll(extended)
    }

    /**
     * Searches branches by keyword query (case-insensitive name or address) and filter criteria.
     * Blank query returns all branches matching the specified filter.
     */
    suspend fun searchBranches(
        query: String,
        filter: BranchFilter = BranchFilter.ALL,
    ): List<BranchEntity> {
        val all = getAllBranches()
        val trimmed = query.trim()
        return all.filter { branch ->
            val matchesFilter = when (filter) {
                BranchFilter.ALL -> true
                BranchFilter.BRANCH_ONLY -> branch.type.equals("BRANCH", ignoreCase = true)
                BranchFilter.ATM_ONLY -> branch.type.equals("ATM", ignoreCase = true)
                BranchFilter.CDM_ONLY -> branch.type.equals("CDM", ignoreCase = true) ||
                    branch.name.contains("CDM", ignoreCase = true) ||
                    branch.name.contains("Nạp tiền", ignoreCase = true)
            }
            val matchesQuery = if (trimmed.isEmpty()) {
                true
            } else {
                branch.name.contains(trimmed, ignoreCase = true) ||
                    branch.address.contains(trimmed, ignoreCase = true)
            }
            matchesFilter && matchesQuery
        }
    }

    /**
     * Finds the nearest branch or ATM to the given user location matching the filter.
     * Calculates the direct Haversine distance, snaps to the road network, and optionally
     * computes the shortest route if available.
     */
    suspend fun findNearestBranch(
        userLocation: GeoPoint,
        filter: BranchFilter = BranchFilter.ALL,
    ): BranchDistance? {
        val candidates = searchBranches(query = "", filter = filter)
        if (candidates.isEmpty()) return null

        var bestBranch: BranchEntity? = null
        var minDistance = Double.MAX_VALUE

        for (b in candidates) {
            val dist = GeoDistanceCalculator.haversineDistanceMeters(
                userLocation,
                GeoPoint(b.latitude, b.longitude),
            )
            if (dist < minDistance) {
                minDistance = dist
                bestBranch = b
            }
        }

        val nearest = bestBranch ?: return null
        val graph = try {
            getRoadGraph()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        val nearestNode = graph?.let {
            GeoDistanceCalculator.findNearestNode(it, GeoPoint(nearest.latitude, nearest.longitude))
        }
        val route = if (graph != null) {
            try {
                calculateRouteToBranch(userLocation, nearest.id)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
        } else null

        val estimatedMinutes = route?.estimatedMinutes ?: PathFinder.calculateEstimatedMinutes(minDistance)

        return BranchDistance(
            branch = nearest,
            directDistanceMeters = minDistance,
            routeResult = route,
            estimatedMinutes = estimatedMinutes,
            nearestNode = nearestNode,
        )
    }

    /**
     * Calculates the shortest walking route between user location and target branch ID on the road graph.
     */
    suspend fun calculateRouteToBranch(
        userLocation: GeoPoint,
        branchId: Long,
    ): RouteResult? = withContext(ioDispatcher) {
        val branch = branchDao.getById(branchId) ?: return@withContext null
        val branchPoint = GeoPoint(branch.latitude, branch.longitude)

        // Online real-street routing via OSRM (follows actual roads & avoids buildings/rivers)
        fetchOnlineOsrmRoute(userLocation, branchPoint, branch.name)?.let { return@withContext it }

        val graph = runCatching { getRoadGraph() }.getOrNull()
        val snappedStart = graph?.let { GeoDistanceCalculator.findNearestNode(it, userLocation) }
        val fallbackStart = snappedStart ?: graph?.let {
            GeoDistanceCalculator.findNearestNode(it, userLocation, maxRadiusMeters = Double.MAX_VALUE)
        }
        val destNode = graph?.let {
            GeoDistanceCalculator.findNearestNode(it, branchPoint)
                ?: GeoDistanceCalculator.findNearestNode(it, branchPoint, maxRadiusMeters = Double.MAX_VALUE)
        }

        val approachMeters = if (fallbackStart != null) {
            GeoDistanceCalculator.haversineDistanceMeters(
                userLocation,
                GeoPoint(fallbackStart.latitude, fallbackStart.longitude),
            )
        } else {
            Double.MAX_VALUE
        }

        if (graph != null && fallbackStart != null && destNode != null && approachMeters <= 15_000.0) {
            val graphRoute = pathFinder.findShortestPath(graph, fallbackStart.id, destNode.id)
            if (graphRoute != null) {
                return@withContext if (snappedStart != null && approachMeters <= 250.0) {
                    graphRoute
                } else {
                    val originNode = com.urbank.app.domain.model.navigation.RoadNode(
                        id = "user_origin",
                        name = "Vị trí hiện tại",
                        latitude = userLocation.latitude,
                        longitude = userLocation.longitude,
                    )
                    val approachEdge = com.urbank.app.domain.model.navigation.RoadEdge(
                        id = "approach_origin",
                        fromNodeId = originNode.id,
                        toNodeId = fallbackStart.id,
                        distanceMeters = approachMeters,
                        streetName = "Tuyến đường đến khu vực chi nhánh",
                    )
                    val totalMeters = graphRoute.totalDistanceMeters + approachMeters
                    graphRoute.copy(
                        nodes = listOf(originNode) + graphRoute.nodes,
                        edges = listOf(approachEdge) + graphRoute.edges,
                        totalDistanceMeters = totalMeters,
                        estimatedMinutes = PathFinder.calculateEstimatedMinutes(totalMeters),
                    )
                }
            }
        }

        // Direct fallback route when offline road graph is unreachable from user's GPS coordinates
        buildDirectFallbackRoute(userLocation, branchPoint, branch.name)
    }

    private fun buildDirectFallbackRoute(
        start: GeoPoint,
        end: GeoPoint,
        destinationName: String,
    ): RouteResult {
        val directMeters = GeoDistanceCalculator.haversineDistanceMeters(start, end)
        val estimatedRoadMeters = (directMeters * 1.25).coerceAtLeast(10.0)
        val segments = 4
        val nodes = (0..segments).map { step ->
            val t = step.toDouble() / segments.toDouble()
            com.urbank.app.domain.model.navigation.RoadNode(
                id = if (step == 0) "user_origin" else if (step == segments) "branch_dest" else "wp_$step",
                name = when (step) {
                    0 -> "Vị trí hiện tại"
                    segments -> destinationName
                    else -> "Điểm dẫn đường $step"
                },
                latitude = start.latitude + (end.latitude - start.latitude) * t,
                longitude = start.longitude + (end.longitude - start.longitude) * t,
            )
        }
        val segmentMeters = estimatedRoadMeters / segments.toDouble()
        val edges = (0 until segments).map { idx ->
            com.urbank.app.domain.model.navigation.RoadEdge(
                id = "direct_edge_$idx",
                fromNodeId = nodes[idx].id,
                toNodeId = nodes[idx + 1].id,
                distanceMeters = segmentMeters,
                streetName = if (idx == segments - 1) "Tiến tới $destinationName" else "Hướng về $destinationName",
            )
        }
        return RouteResult(
            nodes = nodes,
            edges = edges,
            totalDistanceMeters = estimatedRoadMeters,
            estimatedMinutes = PathFinder.calculateEstimatedMinutes(estimatedRoadMeters),
        )
    }

    private fun fetchOnlineOsrmRoute(
        start: GeoPoint,
        end: GeoPoint,
        destinationName: String,
    ): RouteResult? {
        return try {
            val urlStr = "https://router.project-osrm.org/route/v1/foot/" +
                "${start.longitude},${start.latitude};${end.longitude},${end.latitude}" +
                "?overview=full&geometries=geojson&steps=true"
            val conn = (java.net.URL(urlStr).openConnection() as java.net.HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "UrBank-Android/1.0")
            }
            if (conn.responseCode !in 200..299) {
                conn.disconnect()
                return null
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val root = org.json.JSONObject(body)
            if (root.optString("code") != "Ok") return null
            val routeObj = root.optJSONArray("routes")?.optJSONObject(0) ?: return null
            val stepsArr = routeObj.optJSONArray("legs")?.optJSONObject(0)?.optJSONArray("steps")
            val totalMeters = routeObj.optDouble("distance", 0.0).takeIf { it > 0.0 }
                ?: GeoDistanceCalculator.haversineDistanceMeters(start, end)

            if (stepsArr != null && stepsArr.length() > 0) {
                val nodes = ArrayList<com.urbank.app.domain.model.navigation.RoadNode>()
                val edges = ArrayList<com.urbank.app.domain.model.navigation.RoadEdge>()
                for (s in 0 until stepsArr.length()) {
                    val st = stepsArr.optJSONObject(s) ?: continue
                    val stepCoords = st.optJSONObject("geometry")?.optJSONArray("coordinates") ?: continue
                    if (stepCoords.length() < 2) continue
                    val street = st.optString("name").ifBlank { "Đường đi bộ" }
                    val maneuverObj = st.optJSONObject("maneuver")
                    val maneuverType = maneuverObj?.optString("type").orEmpty()
                    val maneuverMod = maneuverObj?.optString("modifier").orEmpty()
                    val stepDirection = mapOsrmManeuver(maneuverType, maneuverMod, isFirstStep = s == 0)

                    for (c in 0 until stepCoords.length()) {
                        val pt = stepCoords.optJSONArray(c) ?: continue
                        val lon = pt.optDouble(0)
                        val lat = pt.optDouble(1)
                        val candidateNode = com.urbank.app.domain.model.navigation.RoadNode(
                            id = "osrm_${s}_$c",
                            name = if (s == 0 && c == 0) "Vị trí hiện tại" else street,
                            latitude = lat,
                            longitude = lon,
                        )
                        if (nodes.isEmpty()) {
                            nodes.add(candidateNode)
                        } else {
                            val prev = nodes.last()
                            val segDist = GeoDistanceCalculator.haversineDistanceMeters(
                                prev.latitude,
                                prev.longitude,
                                candidateNode.latitude,
                                candidateNode.longitude,
                            )
                            if (segDist >= 0.5) {
                                nodes.add(candidateNode)
                                edges.add(
                                    com.urbank.app.domain.model.navigation.RoadEdge(
                                        id = "osrm_edge_${s}_$c",
                                        fromNodeId = prev.id,
                                        toNodeId = candidateNode.id,
                                        distanceMeters = segDist,
                                        streetName = street,
                                        maneuverDirection = if (c == 1) stepDirection else com.urbank.app.domain.model.navigation.TurnDirection.STRAIGHT,
                                    ),
                                )
                            }
                        }
                    }
                }
                if (nodes.size >= 2 && edges.isNotEmpty()) {
                    return RouteResult(
                        nodes = nodes,
                        edges = edges,
                        totalDistanceMeters = totalMeters,
                        estimatedMinutes = PathFinder.calculateEstimatedMinutes(totalMeters),
                    )
                }
            }

            val coords = routeObj.optJSONObject("geometry")?.optJSONArray("coordinates") ?: return null
            if (coords.length() < 2) return null

            val nodes = ArrayList<com.urbank.app.domain.model.navigation.RoadNode>(coords.length())
            for (i in 0 until coords.length()) {
                val pt = coords.optJSONArray(i) ?: continue
                val lon = pt.optDouble(0)
                val lat = pt.optDouble(1)
                nodes.add(
                    com.urbank.app.domain.model.navigation.RoadNode(
                        id = when (i) {
                            0 -> "user_origin"
                            coords.length() - 1 -> "branch_dest"
                            else -> "osrm_$i"
                        },
                        name = when (i) {
                            0 -> "Vị trí hiện tại"
                            coords.length() - 1 -> destinationName
                            else -> "Điểm đường $i"
                        },
                        latitude = lat,
                        longitude = lon,
                    ),
                )
            }
            if (nodes.size < 2) return null
            val edges = (0 until nodes.lastIndex).map { i ->
                com.urbank.app.domain.model.navigation.RoadEdge(
                    id = "osrm_edge_$i",
                    fromNodeId = nodes[i].id,
                    toNodeId = nodes[i + 1].id,
                    distanceMeters = GeoDistanceCalculator.haversineDistanceMeters(
                        nodes[i].latitude,
                        nodes[i].longitude,
                        nodes[i + 1].latitude,
                        nodes[i + 1].longitude,
                    ).coerceAtLeast(1.0),
                    streetName = "Đường tới $destinationName",
                )
            }

            RouteResult(
                nodes = nodes,
                edges = edges,
                totalDistanceMeters = totalMeters,
                estimatedMinutes = PathFinder.calculateEstimatedMinutes(totalMeters),
            )
        } catch (_: Throwable) {
            null
        }
    }

    private fun mapOsrmManeuver(
        type: String,
        modifier: String,
        isFirstStep: Boolean,
    ): com.urbank.app.domain.model.navigation.TurnDirection {
        if (isFirstStep || type.equals("depart", ignoreCase = true)) {
            return com.urbank.app.domain.model.navigation.TurnDirection.START
        }
        if (type.equals("arrive", ignoreCase = true)) {
            return com.urbank.app.domain.model.navigation.TurnDirection.ARRIVE
        }
        return when (modifier.lowercase()) {
            "left", "sharp left" -> com.urbank.app.domain.model.navigation.TurnDirection.LEFT
            "slight left" -> com.urbank.app.domain.model.navigation.TurnDirection.SLIGHT_LEFT
            "right", "sharp right" -> com.urbank.app.domain.model.navigation.TurnDirection.RIGHT
            "slight right" -> com.urbank.app.domain.model.navigation.TurnDirection.SLIGHT_RIGHT
            else -> com.urbank.app.domain.model.navigation.TurnDirection.STRAIGHT
        }
    }
}
