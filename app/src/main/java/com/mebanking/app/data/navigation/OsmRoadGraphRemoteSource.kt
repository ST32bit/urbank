package com.mebanking.app.data.navigation

import com.mebanking.app.domain.model.navigation.GeoPoint
import com.mebanking.app.domain.model.navigation.RoadEdge
import com.mebanking.app.domain.model.navigation.RoadGraph
import com.mebanking.app.domain.model.navigation.RoadNode
import com.mebanking.app.domain.model.navigation.RouteResult
import com.mebanking.app.domain.model.navigation.RouteStep
import com.mebanking.app.domain.model.navigation.TurnDirection
import com.mebanking.app.domain.navigation.GeoDistanceCalculator
import com.mebanking.app.domain.navigation.PathFinder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Fetches real street routing from OSRM (OpenStreetMap Routing Machine) as primary router,
 * and falls back to Overpass API OpenStreetMap road topology for Bidirectional A* pathfinding.
 */
class OsmRoadGraphRemoteSource {

    private data class CachedAreaGraph(
        val south: Double,
        val west: Double,
        val north: Double,
        val east: Double,
        val graph: RoadGraph,
    ) {
        fun covers(a: GeoPoint, b: GeoPoint): Boolean =
            a.latitude in south..north &&
                a.longitude in west..east &&
                b.latitude in south..north &&
                b.longitude in west..east
    }

    @Volatile
    private var cachedArea: CachedAreaGraph? = null

    private val routeCache = java.util.concurrent.ConcurrentHashMap<String, RouteResult>()

    /**
     * Requests a real turn-by-turn street route from OSRM (`foot` profile, falling back to `driving`).
     */
    suspend fun fetchRouteBetween(
        origin: GeoPoint,
        destination: GeoPoint,
    ): RouteResult? = withContext(Dispatchers.IO) {
        val cacheKey = String.format(
            Locale.US,
            "%.4f,%.4f->%.4f,%.4f",
            origin.latitude,
            origin.longitude,
            destination.latitude,
            destination.longitude,
        )
        routeCache[cacheKey]?.let { return@withContext it }

        for (endpoint in OSRM_ENDPOINTS) {
            val urlStr = String.format(
                Locale.US,
                "%s/%.6f,%.6f;%.6f,%.6f?overview=full&geometries=geojson&steps=true",
                endpoint,
                origin.longitude,
                origin.latitude,
                destination.longitude,
                destination.latitude,
            )
            val route = runCatching { queryOsrmRoute(urlStr) }.getOrNull()
            if (route != null && route.nodes.size >= 2) {
                routeCache[cacheKey] = route
                return@withContext route
            }
        }
        null
    }

    private fun queryOsrmRoute(urlStr: String): RouteResult? {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 5000
            readTimeout = 7000
            setRequestProperty("User-Agent", "YourBank/1.0 (Android)")
            setRequestProperty("Accept", "application/json")
        }
        return try {
            if (conn.responseCode !in 200..299) {
                return null
            }
            val jsonText = conn.inputStream.bufferedReader().use { it.readText() }
            parseOsrmRouteJson(jsonText)
        } finally {
            conn.disconnect()
        }
    }

    suspend fun fetchRoadGraphBetween(
        origin: GeoPoint,
        destination: GeoPoint,
    ): RoadGraph? = withContext(Dispatchers.IO) {
        val currentCache = cachedArea
        if (currentCache != null && currentCache.covers(origin, destination)) {
            return@withContext currentCache.graph
        }

        // Pad bounding box generously around both points (~900m..1.5km) so street detours fit cleanly
        val distMeters = GeoDistanceCalculator.haversineDistanceMeters(origin, destination)
        val padDeg = when {
            distMeters > 10_000.0 -> 0.005
            distMeters > 4_000.0 -> 0.007
            else -> 0.009
        }
        val south = min(origin.latitude, destination.latitude) - padDeg
        val north = max(origin.latitude, destination.latitude) + padDeg
        val west = min(origin.longitude, destination.longitude) - padDeg
        val east = max(origin.longitude, destination.longitude) + padDeg

        // Safety cap (~22km span) to keep Overpass responses fast and lightweight on mobile
        if ((north - south) > 0.22 || (east - west) > 0.22) {
            return@withContext null
        }

        val highwayRegex = if (distMeters > 12_000.0) {
            "^(motorway|trunk|primary|secondary|tertiary)$"
        } else {
            "^(motorway|trunk|primary|secondary|tertiary|unclassified|residential|living_street|footway|pedestrian|service)$"
        }
        val bbox = String.format(Locale.US, "%.5f,%.5f,%.5f,%.5f", south, west, north, east)
        val query = """
            [out:json][timeout:12];
            way["highway"~"$highwayRegex"]($bbox);
            (._;>;);
            out body;
        """.trimIndent()

        for (endpoint in OVERPASS_ENDPOINTS) {
            val graph = runCatching { queryEndpoint(endpoint, query) }.getOrNull()
            if (graph != null && graph.nodes.isNotEmpty() && graph.adjacencyMap.isNotEmpty()) {
                cachedArea = CachedAreaGraph(
                    south = south + padDeg * 0.15,
                    west = west + padDeg * 0.15,
                    north = north - padDeg * 0.15,
                    east = east - padDeg * 0.15,
                    graph = graph,
                )
                return@withContext graph
            }
        }
        null
    }

    private fun queryEndpoint(endpoint: String, overpassQuery: String): RoadGraph? {
        val url = URL(endpoint)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 6000
            readTimeout = 9000
            doOutput = true
            setRequestProperty("User-Agent", "m.ebanking/1.0 (Android)")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
        }
        return try {
            val body = "data=" + URLEncoder.encode(overpassQuery, "UTF-8")
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode !in 200..299) {
                return null
            }
            val jsonText = conn.inputStream.bufferedReader().use { it.readText() }
            parseOverpassRoadGraphJson(jsonText)
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        private val OSRM_ENDPOINTS = listOf(
            "https://router.project-osrm.org/route/v1/foot",
            "https://routing.openstreetmap.de/routed-foot/route/v1/driving",
            "https://router.project-osrm.org/route/v1/driving",
        )

        private val OVERPASS_ENDPOINTS = listOf(
            "https://overpass.private.coffee/api/interpreter",
            "https://overpass-api.de/api/interpreter",
        )

        fun parseOsrmRouteJson(jsonText: String): RouteResult? {
            val root = JSONObject(jsonText)
            if (!root.optString("code").equals("Ok", ignoreCase = true)) return null
            val routes = root.optJSONArray("routes") ?: return null
            if (routes.length() == 0) return null
            val firstRoute = routes.optJSONObject(0) ?: return null

            val totalDistance = firstRoute.optDouble("distance", 0.0).let {
                if (it.isFinite() && it > 0.0) it else 0.0
            }
            val coords = firstRoute.optJSONObject("geometry")?.optJSONArray("coordinates")
                ?: return null
            if (coords.length() < 2) return null

            val pathNodes = ArrayList<RoadNode>(coords.length())
            for (i in 0 until coords.length()) {
                val pt = coords.optJSONArray(i) ?: continue
                if (pt.length() < 2) continue
                val lon = pt.optDouble(0, Double.NaN)
                val lat = pt.optDouble(1, Double.NaN)
                if (lat.isFinite() && lon.isFinite()) {
                    pathNodes.add(
                        RoadNode(
                            id = "osrm_$i",
                            name = "Đường bộ",
                            latitude = lat,
                            longitude = lon,
                        ),
                    )
                }
            }
            if (pathNodes.size < 2) return null

            val pathEdges = ArrayList<RoadEdge>(pathNodes.size - 1)
            var computedDist = 0.0
            for (i in 0 until pathNodes.lastIndex) {
                val a = pathNodes[i]
                val b = pathNodes[i + 1]
                val segDist = GeoDistanceCalculator.haversineDistanceMeters(
                    a.latitude,
                    a.longitude,
                    b.latitude,
                    b.longitude,
                ).coerceAtLeast(1.0)
                computedDist += segDist
                pathEdges.add(
                    RoadEdge(
                        id = "osrm_e_$i",
                        fromNodeId = a.id,
                        toNodeId = b.id,
                        distanceMeters = segDist,
                        streetName = "Tuyến đường OSM",
                        isBidirectional = true,
                    ),
                )
            }

            val legs = firstRoute.optJSONArray("legs")
            val firstLegSteps = legs?.optJSONObject(0)?.optJSONArray("steps")
            val explicitSteps = mutableListOf<RouteStep>()
            if (firstLegSteps != null) {
                for (idx in 0 until firstLegSteps.length()) {
                    val stepObj = firstLegSteps.optJSONObject(idx) ?: continue
                    val stepDist = stepObj.optDouble("distance", 0.0).coerceAtLeast(0.0)
                    val rawStreet = stepObj.optString("name").trim()
                    val streetName = rawStreet.ifBlank { "Đường nội đô" }
                    val maneuver = stepObj.optJSONObject("maneuver")
                    val maneuverType = maneuver?.optString("type").orEmpty().lowercase(Locale.US)
                    val modifier = maneuver?.optString("modifier").orEmpty().lowercase(Locale.US)
                    val locArr = maneuver?.optJSONArray("location")
                    val stepNode = if (locArr != null && locArr.length() >= 2) {
                        val mLon = locArr.optDouble(0, pathNodes.first().longitude)
                        val mLat = locArr.optDouble(1, pathNodes.first().latitude)
                        RoadNode("osrm_step_$idx", streetName, mLat, mLon)
                    } else {
                        pathNodes.getOrElse(idx.coerceAtMost(pathNodes.lastIndex)) { pathNodes.first() }
                    }
                    val endNode = pathNodes.getOrElse((idx + 1).coerceAtMost(pathNodes.lastIndex)) { pathNodes.last() }

                    val turnDir = when {
                        maneuverType == "depart" -> TurnDirection.START
                        maneuverType == "arrive" -> TurnDirection.ARRIVE
                        modifier.contains("slight right") -> TurnDirection.SLIGHT_RIGHT
                        modifier.contains("right") -> TurnDirection.RIGHT
                        modifier.contains("slight left") -> TurnDirection.SLIGHT_LEFT
                        modifier.contains("left") -> TurnDirection.LEFT
                        else -> TurnDirection.STRAIGHT
                    }
                    val distRounded = stepDist.roundToInt().coerceAtLeast(1)
                    val instruction = when (turnDir) {
                        TurnDirection.START -> "Xuất phát theo $streetName ($distRounded m)"
                        TurnDirection.ARRIVE -> "Đến điểm giao dịch YourBank"
                        TurnDirection.STRAIGHT -> "Tiếp tục đi thẳng theo $streetName ($distRounded m)"
                        else -> "${turnDir.label} vào $streetName ($distRounded m)"
                    }
                    // Skip duplicate 0m intermediate steps cleanly except start/arrive
                    if (stepDist < 1.0 && turnDir != TurnDirection.START && turnDir != TurnDirection.ARRIVE) {
                        continue
                    }
                    explicitSteps += RouteStep(
                        stepIndex = explicitSteps.size,
                        direction = turnDir,
                        streetName = streetName,
                        instruction = instruction,
                        distanceMeters = stepDist,
                        startNode = stepNode,
                        endNode = endNode,
                    )
                }
            }

            val effectiveDist = if (totalDistance > 0.0) totalDistance else computedDist
            val estimatedMins = PathFinder.calculateEstimatedMinutes(effectiveDist)
            return RouteResult(
                nodes = pathNodes,
                edges = pathEdges,
                totalDistanceMeters = effectiveDist,
                estimatedMinutes = estimatedMins,
                explicitSteps = explicitSteps,
            )
        }

        fun parseOverpassRoadGraphJson(jsonText: String): RoadGraph {
            val root = JSONObject(jsonText)
            val elements = root.optJSONArray("elements")
                ?: return RoadGraph(emptyMap(), emptyMap())

            val rawCoords = HashMap<Long, Pair<Double, Double>>(elements.length())
            val ways = ArrayList<JSONObject>()

            for (i in 0 until elements.length()) {
                val el = elements.optJSONObject(i) ?: continue
                when (el.optString("type")) {
                    "node" -> {
                        val id = el.optLong("id", -1L)
                        val lat = el.optDouble("lat", Double.NaN)
                        val lon = el.optDouble("lon", Double.NaN)
                        if (id > 0L && !lat.isNaN() && !lon.isNaN()) {
                            rawCoords[id] = lat to lon
                        }
                    }
                    "way" -> ways.add(el)
                }
            }

            val nodesMap = HashMap<String, RoadNode>()
            val adjacencyMap = HashMap<String, MutableList<RoadEdge>>()

            for (way in ways) {
                val wayId = way.optLong("id", 0L)
                val wayNodes = way.optJSONArray("nodes") ?: continue
                if (wayNodes.length() < 2) continue

                val tags = way.optJSONObject("tags")
                val streetName = tags?.optString("name")?.takeIf { it.isNotBlank() }
                    ?: tags?.optString("ref")?.takeIf { it.isNotBlank() }
                    ?: "Đường nội đô"

                for (i in 0 until wayNodes.length() - 1) {
                    val fromRawId = wayNodes.optLong(i, -1L)
                    val toRawId = wayNodes.optLong(i + 1, -1L)
                    val fromCoord = rawCoords[fromRawId] ?: continue
                    val toCoord = rawCoords[toRawId] ?: continue

                    val fromId = "osm_$fromRawId"
                    val toId = "osm_$toRawId"
                    if (fromId == toId) continue

                    nodesMap.getOrPut(fromId) {
                        RoadNode(fromId, streetName, fromCoord.first, fromCoord.second)
                    }
                    nodesMap.getOrPut(toId) {
                        RoadNode(toId, streetName, toCoord.first, toCoord.second)
                    }

                    val segDist = GeoDistanceCalculator.haversineDistanceMeters(
                        fromCoord.first,
                        fromCoord.second,
                        toCoord.first,
                        toCoord.second,
                    ).coerceAtLeast(1.0)

                    val fwdEdge = RoadEdge(
                        id = "osm_${wayId}_$i",
                        fromNodeId = fromId,
                        toNodeId = toId,
                        distanceMeters = segDist,
                        streetName = streetName,
                        isBidirectional = true,
                    )
                    val revEdge = RoadEdge(
                        id = "osm_${wayId}_$i",
                        fromNodeId = toId,
                        toNodeId = fromId,
                        distanceMeters = segDist,
                        streetName = streetName,
                        isBidirectional = true,
                    )
                    adjacencyMap.getOrPut(fromId) { mutableListOf() }.add(fwdEdge)
                    adjacencyMap.getOrPut(toId) { mutableListOf() }.add(revEdge)
                }
            }

            // Retain the largest connected component so Bidirectional A* never snaps to an isolated street fragment.
            val mainComponent = largestConnectedComponent(nodesMap.keys, adjacencyMap)
            if (mainComponent.isEmpty()) return RoadGraph(emptyMap(), emptyMap())

            val filteredNodes = nodesMap.filterKeys { it in mainComponent }
            val filteredAdj = HashMap<String, List<RoadEdge>>(mainComponent.size)
            for (nodeId in mainComponent) {
                filteredAdj[nodeId] = adjacencyMap[nodeId].orEmpty().filter { it.toNodeId in mainComponent }
            }
            return RoadGraph(nodes = filteredNodes, adjacencyMap = filteredAdj)
        }

        private fun largestConnectedComponent(
            nodeIds: Set<String>,
            adjacencyMap: Map<String, List<RoadEdge>>,
        ): Set<String> {
            val visited = HashSet<String>(nodeIds.size)
            var bestComponent: Set<String> = emptySet()

            for (seed in nodeIds) {
                if (seed in visited) continue
                val component = HashSet<String>()
                val queue = ArrayDeque<String>()
                visited.add(seed)
                component.add(seed)
                queue.addLast(seed)
                while (queue.isNotEmpty()) {
                    val curr = queue.removeFirst()
                    for (edge in adjacencyMap[curr].orEmpty()) {
                        val next = edge.toNodeId
                        if (next !in visited) {
                            visited.add(next)
                            component.add(next)
                            queue.addLast(next)
                        }
                    }
                }
                if (component.size > bestComponent.size) {
                    bestComponent = component
                }
            }
            return bestComponent
        }
    }
}
