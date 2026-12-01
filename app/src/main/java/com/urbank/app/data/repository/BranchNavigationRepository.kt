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
        val graph = getRoadGraph()
        val snappedStart = GeoDistanceCalculator.findNearestNode(graph, userLocation)
        val fallbackStart = snappedStart
            ?: GeoDistanceCalculator.findNearestNode(graph, userLocation, maxRadiusMeters = Double.MAX_VALUE)
            ?: return@withContext null
        val branchPoint = GeoPoint(branch.latitude, branch.longitude)
        val destNode = GeoDistanceCalculator.findNearestNode(graph, branchPoint)
            ?: GeoDistanceCalculator.findNearestNode(graph, branchPoint, maxRadiusMeters = Double.MAX_VALUE)
            ?: return@withContext null

        val graphRoute = pathFinder.findShortestPath(graph, fallbackStart.id, destNode.id)
            ?: return@withContext null
        val approachMeters = GeoDistanceCalculator.haversineDistanceMeters(
            userLocation,
            GeoPoint(fallbackStart.latitude, fallbackStart.longitude),
        )
        if (snappedStart != null && approachMeters <= 250.0) {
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
