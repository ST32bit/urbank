package com.mebanking.app.domain.model.navigation

import java.util.Locale
import kotlin.math.roundToInt

/**
 * Location model aligned with `/api/locations` contract for branches, ATMs, and CDMs.
 */
data class BankLocation(
    val id: Long,
    val code: String,
    val name: String,
    val type: String,
    val badgeText: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val openHours: String,
    val is247: Boolean,
    val phone: String,
    val distanceKm: Double,
    val distanceText: String,
    val durationText: String,
    val googleMapsUrl: String,
)

fun BranchDistance.toBankLocation(): BankLocation {
    val b = branch
    val isAtm = b.name.contains("ATM", ignoreCase = true) || b.type.equals("ATM", ignoreCase = true)
    val isCdm = b.name.contains("CDM", ignoreCase = true) || b.type.equals("CDM", ignoreCase = true)
    val badge = when {
        isCdm -> "CDM 24/7"
        isAtm -> "ATM 24/7"
        else -> "Đang mở cửa"
    }
    val distMeters = directDistanceMeters.coerceAtLeast(120.0)
    val distKm = distMeters / 1000.0
    val distText = if (distMeters < 1000.0) {
        "${distMeters.roundToInt()} m"
    } else {
        String.format(Locale.US, "%.1f km", distKm)
    }
    val mins = estimatedMinutes.coerceAtLeast(2)
    return BankLocation(
        id = b.id,
        code = "ME-${b.id}",
        name = b.name,
        type = b.type,
        badgeText = badge,
        address = b.address,
        latitude = b.latitude,
        longitude = b.longitude,
        openHours = b.openingHours,
        is247 = isAtm || isCdm || b.openingHours.contains("24/7"),
        phone = b.phone.ifBlank { "19001234" },
        distanceKm = distKm,
        distanceText = distText,
        durationText = "$mins phút đi bộ",
        googleMapsUrl = "https://www.google.com/maps/dir/?api=1&destination=${b.latitude},${b.longitude}",
    )
}
