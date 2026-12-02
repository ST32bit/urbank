package com.urbank.app.domain.model.navigation

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

enum class TurnDirection(val label: String) {
    START("Đi thẳng"),
    STRAIGHT("Đi thẳng"),
    SLIGHT_RIGHT("Hướng phải"),
    RIGHT("Hướng phải"),
    SLIGHT_LEFT("Hướng trái"),
    LEFT("Hướng trái"),
    ARRIVE("Đến nơi"),
}

data class RouteStep(
    val stepIndex: Int,
    val direction: TurnDirection,
    val streetName: String,
    val instruction: String,
    val distanceMeters: Double,
    val startNode: RoadNode,
    val endNode: RoadNode,
)

/**
 * Result of shortest path calculation between two nodes on the road graph.
 */
data class RouteResult(
    val nodes: List<RoadNode>,
    val edges: List<RoadEdge>,
    val totalDistanceMeters: Double,
    val estimatedMinutes: Int,
) {
    /**
     * Converts raw graph edges into concise Vietnamese turn-by-turn walking directions,
     * merging consecutive segments that share the same street name.
     */
    fun toTurnByTurnSteps(): List<RouteStep> {
        if (edges.isEmpty() || nodes.size < 2) {
            val single = nodes.firstOrNull() ?: return emptyList()
            return listOf(
                RouteStep(
                    stepIndex = 0,
                    direction = TurnDirection.ARRIVE,
                    streetName = single.name,
                    instruction = "Bạn đang ở ngay cạnh ${single.name}",
                    distanceMeters = 0.0,
                    startNode = single,
                    endNode = single,
                ),
            )
        }

        // Merge consecutive edges along the same street
        data class Segment(
            val streetName: String,
            val distanceMeters: Double,
            val startNode: RoadNode,
            val firstNextNode: RoadNode,
            val lastPrevNode: RoadNode,
            val endNode: RoadNode,
            val explicitDirection: TurnDirection? = null,
        )

        val merged = mutableListOf<Segment>()
        for (i in edges.indices) {
            val edge = edges[i]
            val fromNode = nodes.getOrNull(i) ?: continue
            val toNode = nodes.getOrNull(i + 1) ?: continue
            val last = merged.lastOrNull()
            val canMerge = last != null &&
                last.streetName.equals(edge.streetName, ignoreCase = true) &&
                (edge.maneuverDirection == null || edge.maneuverDirection == TurnDirection.STRAIGHT)
            if (canMerge && last != null) {
                merged[merged.lastIndex] = last.copy(
                    distanceMeters = last.distanceMeters + edge.distanceMeters,
                    lastPrevNode = fromNode,
                    endNode = toNode,
                )
            } else {
                merged += Segment(
                    streetName = edge.streetName,
                    distanceMeters = edge.distanceMeters,
                    startNode = fromNode,
                    firstNextNode = toNode,
                    lastPrevNode = fromNode,
                    endNode = toNode,
                    explicitDirection = edge.maneuverDirection,
                )
            }
        }

        return merged.mapIndexed { idx, seg ->
            val direction = when {
                idx == 0 -> TurnDirection.START
                seg.explicitDirection != null -> seg.explicitDirection
                else -> {
                    val prev = merged[idx - 1]
                    computeTurnDirection(
                        a = prev.lastPrevNode,
                        b = seg.startNode,
                        c = seg.firstNextNode,
                    )
                }
            }
            val meters = seg.distanceMeters.toInt().coerceAtLeast(1)
            val instruction = when (direction) {
                TurnDirection.START, TurnDirection.STRAIGHT -> "Đi thẳng theo ${seg.streetName} ($meters m)"
                TurnDirection.RIGHT, TurnDirection.SLIGHT_RIGHT -> "Hướng phải vào ${seg.streetName} ($meters m)"
                TurnDirection.LEFT, TurnDirection.SLIGHT_LEFT -> "Hướng trái vào ${seg.streetName} ($meters m)"
                TurnDirection.ARRIVE -> "Đến ${seg.streetName}"
            }
            RouteStep(
                stepIndex = idx,
                direction = direction,
                streetName = seg.streetName,
                instruction = instruction,
                distanceMeters = seg.distanceMeters,
                startNode = seg.startNode,
                endNode = seg.endNode,
            )
        }
    }
}

private fun computeTurnDirection(
    a: RoadNode,
    b: RoadNode,
    c: RoadNode,
): TurnDirection {
    val b1 = initialBearingDegrees(a.latitude, a.longitude, b.latitude, b.longitude)
    val b2 = initialBearingDegrees(b.latitude, b.longitude, c.latitude, c.longitude)
    var diff = (b2 - b1 + 540.0) % 360.0 - 180.0
    if (diff < -180.0) diff += 360.0
    return when {
        diff in -22.0..22.0 -> TurnDirection.STRAIGHT
        diff > 22.0 && diff <= 55.0 -> TurnDirection.SLIGHT_RIGHT
        diff > 55.0 -> TurnDirection.RIGHT
        diff < -22.0 && diff >= -55.0 -> TurnDirection.SLIGHT_LEFT
        else -> TurnDirection.LEFT
    }
}

private fun initialBearingDegrees(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double,
): Double {
    val phi1 = Math.toRadians(lat1)
    val phi2 = Math.toRadians(lat2)
    val dLon = Math.toRadians(lon2 - lon1)
    val y = sin(dLon) * cos(phi2)
    val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLon)
    return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
}
