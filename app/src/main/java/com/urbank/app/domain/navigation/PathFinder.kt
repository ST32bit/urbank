package com.urbank.app.domain.navigation

import com.urbank.app.domain.model.navigation.RoadGraph
import com.urbank.app.domain.model.navigation.RouteResult

interface PathFinder {
    fun findShortestPath(graph: RoadGraph, startNodeId: String, destinationNodeId: String): RouteResult?

    companion object {
        const val WALKING_SPEED_METERS_PER_MINUTE: Double = 83.33

        fun calculateEstimatedMinutes(distanceMeters: Double): Int {
            if (distanceMeters <= 0.0) return 0
            return kotlin.math.round(distanceMeters / WALKING_SPEED_METERS_PER_MINUTE).toInt().coerceAtLeast(0)
        }
    }
}
