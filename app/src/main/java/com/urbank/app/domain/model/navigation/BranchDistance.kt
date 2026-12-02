package com.urbank.app.domain.model.navigation

import com.urbank.app.data.local.entity.BranchEntity
import com.urbank.app.domain.navigation.PathFinder

data class BranchDistance(
    val branch: BranchEntity,
    val directDistanceMeters: Double,
    val routeResult: RouteResult? = null,
    val estimatedMinutes: Int = routeResult?.estimatedMinutes ?: PathFinder.calculateEstimatedMinutes(directDistanceMeters),
    val nearestNode: RoadNode? = null,
) {
    val distanceMeters: Double get() = directDistanceMeters

    constructor(
        branch: BranchEntity,
        distanceMeters: Double,
        estimatedMinutes: Int,
        nearestNode: RoadNode? = null,
    ) : this(
        branch = branch,
        directDistanceMeters = distanceMeters,
        routeResult = null,
        estimatedMinutes = estimatedMinutes,
        nearestNode = nearestNode,
    )
}
