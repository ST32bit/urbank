package com.urbank.app.domain.model.navigation

data class RoadNode(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
) {
    constructor(id: String, latitude: Double, longitude: Double) : this(id, id, latitude, longitude)
}
