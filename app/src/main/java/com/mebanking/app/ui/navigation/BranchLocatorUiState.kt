package com.mebanking.app.ui.navigation

import com.mebanking.app.domain.model.navigation.BranchDistance
import com.mebanking.app.domain.model.navigation.BranchFilter
import com.mebanking.app.domain.model.navigation.GeoPoint
import com.mebanking.app.domain.model.navigation.RoadGraph
import com.mebanking.app.domain.model.navigation.RouteResult
import com.mebanking.app.domain.model.navigation.RouteStep

data class DemoLocationPreset(
    val id: String,
    val label: String,
    val shortLabel: String,
    val geoPoint: GeoPoint,
)

val DEFAULT_DEMO_PRESETS: List<DemoLocationPreset> = listOf(
    DemoLocationPreset(
        id = "ben_thanh",
        label = "Chợ Bến Thành (Q.1)",
        shortLabel = "Bến Thành",
        geoPoint = GeoPoint(10.7752, 106.6995),
    ),
    DemoLocationPreset(
        id = "nguyen_hue",
        label = "Phố đi bộ Nguyễn Huệ (Q.1)",
        shortLabel = "Nguyễn Huệ",
        geoPoint = GeoPoint(10.7740, 106.7037),
    ),
    DemoLocationPreset(
        id = "ham_nghi",
        label = "Khu Tài chính Hàm Nghi (Q.1)",
        shortLabel = "Hàm Nghi",
        geoPoint = GeoPoint(10.7706, 106.7042),
    ),
    DemoLocationPreset(
        id = "khanh_hoi",
        label = "Cầu Khánh Hội (Q.4)",
        shortLabel = "Quận 4",
        geoPoint = GeoPoint(10.7662, 106.7024),
    ),
    DemoLocationPreset(
        id = "phu_my_hung",
        label = "Phú Mỹ Hưng / Nguyễn Thị Thập (Q.7)",
        shortLabel = "Quận 7",
        geoPoint = GeoPoint(10.7335, 106.7082),
    ),
)

/**
 * UI state representing the offline branch & ATM locator map screen.
 */
data class BranchLocatorUiState(
    val userLocation: GeoPoint = GeoPoint(10.7752, 106.6995), // Nguyen Hue / Le Loi, District 1 HCMC (~350m from Ben Thanh)
    val roadGraph: RoadGraph? = null,
    val branches: List<BranchDistance> = emptyList(),
    val selectedBranch: BranchDistance? = null,
    val currentRoute: RouteResult? = null,
    val searchQuery: String = "",
    val filter: BranchFilter = BranchFilter.ALL,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isNavigating: Boolean = false,
    val navigationSteps: List<RouteStep> = emptyList(),
    val currentStepIndex: Int = 0,
    val isSimulatingWalk: Boolean = false,
    val hasArrived: Boolean = false,
    val hasRealGpsFix: Boolean = false,
    val activePresetId: String = "ben_thanh",
    val demoPresets: List<DemoLocationPreset> = DEFAULT_DEMO_PRESETS,
)
