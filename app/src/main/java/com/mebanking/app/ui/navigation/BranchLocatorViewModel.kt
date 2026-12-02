package com.mebanking.app.ui.navigation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.data.local.AppDatabase
import com.mebanking.app.data.navigation.OsmRoadGraphRemoteSource
import com.mebanking.app.data.navigation.RoadGraphLoader
import com.mebanking.app.data.repository.BranchNavigationRepository
import com.mebanking.app.domain.model.navigation.BranchDistance
import com.mebanking.app.domain.model.navigation.BranchFilter
import com.mebanking.app.domain.model.navigation.GeoPoint
import com.mebanking.app.domain.model.navigation.RouteResult
import com.mebanking.app.domain.model.toDomainError
import com.mebanking.app.domain.navigation.GeoDistanceCalculator
import com.mebanking.app.domain.navigation.PathFinder
import com.mebanking.app.domain.util.runSuspendCatching
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * ViewModel managing offline branch/ATM search, interactive filtering,
 * nearest branch calculations, and walking route resolution.
 */
class BranchLocatorViewModel(
    private val repository: BranchNavigationRepository,
    private val roadGraphRemoteSource: OsmRoadGraphRemoteSource? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BranchLocatorUiState())
    val uiState: StateFlow<BranchLocatorUiState> = _uiState.asStateFlow()

    private var walkSimulationJob: Job? = null
    private var routeResolutionJob: Job? = null

    init {
        loadData()
    }

    private suspend fun resolveBestRoute(
        origin: GeoPoint,
        branch: com.mebanking.app.data.local.entity.BranchEntity,
    ): RouteResult? {
        val dest = GeoPoint(branch.latitude, branch.longitude)
        if (roadGraphRemoteSource != null) {
            val osrmRoute = runSuspendCatching {
                roadGraphRemoteSource.fetchRouteBetween(origin, dest)
            }.getOrNull()
            if (osrmRoute != null && osrmRoute.nodes.size >= 2) {
                return osrmRoute
            }
            val osmGraph = runSuspendCatching {
                roadGraphRemoteSource.fetchRoadGraphBetween(origin, dest)
            }.getOrNull()
            if (osmGraph != null) {
                val overpassRoute = runSuspendCatching {
                    repository.calculateRouteToPoint(
                        userLocation = origin,
                        targetLocation = dest,
                        overrideGraph = osmGraph,
                    )
                }.getOrNull()
                if (overpassRoute != null && overpassRoute.nodes.size >= 2) {
                    return overpassRoute
                }
            }
        }
        return runSuspendCatching {
            repository.calculateRouteToBranch(origin, branch.id)
        }.getOrNull()
    }

    fun loadData(): Job = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        try {
            val graph = runSuspendCatching { repository.getRoadGraph() }.getOrNull()
            val entities = repository.searchBranches(
                query = _uiState.value.searchQuery,
                filter = _uiState.value.filter,
            )
            val userLoc = _uiState.value.userLocation
            val rawDistances = entities.map { b ->
                val rawMeters = GeoDistanceCalculator.haversineDistanceMeters(
                    userLoc,
                    GeoPoint(b.latitude, b.longitude),
                )
                val dist = rawMeters * 1.25
                BranchDistance(
                    branch = b,
                    directDistanceMeters = dist,
                    routeResult = null,
                    estimatedMinutes = PathFinder.calculateEstimatedMinutes(dist),
                )
            }.sortedBy { it.directDistanceMeters }

            val targetSelected = _uiState.value.selectedBranch?.let { sel ->
                rawDistances.firstOrNull { it.branch.id == sel.branch.id }
            } ?: rawDistances.firstOrNull()

            val initialRoute = targetSelected?.let { sel ->
                resolveBestRoute(userLoc, sel.branch)
            }

            val updatedSelected = targetSelected?.let { sel ->
                if (initialRoute != null) {
                    sel.copy(
                        routeResult = initialRoute,
                        estimatedMinutes = initialRoute.estimatedMinutes,
                    )
                } else sel
            }

            val updatedBranches = if (updatedSelected != null) {
                rawDistances.map { if (it.branch.id == updatedSelected.branch.id) updatedSelected else it }
            } else rawDistances

            _uiState.update {
                it.copy(
                    isLoading = false,
                    roadGraph = graph,
                    branches = updatedBranches,
                    selectedBranch = updatedSelected,
                    currentRoute = initialRoute,
                    navigationSteps = initialRoute?.toTurnByTurnSteps().orEmpty(),
                    errorMessage = null,
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val domainError = e.toDomainError()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = domainError.message,
                )
            }
        }
    }

    fun onSearchQueryChanged(query: String): Job {
        _uiState.update { it.copy(searchQuery = query) }
        return refreshBranches(recalculateRoute = true)
    }

    fun onFilterSelected(filter: BranchFilter): Job {
        _uiState.update { it.copy(filter = filter) }
        return refreshBranches(recalculateRoute = true)
    }

    fun onBranchSelected(branch: BranchDistance) {
        walkSimulationJob?.cancel()
        routeResolutionJob?.cancel()
        _uiState.update {
            it.copy(
                selectedBranch = branch,
                currentRoute = branch.routeResult,
                navigationSteps = branch.routeResult?.toTurnByTurnSteps().orEmpty(),
                currentStepIndex = 0,
                isNavigating = false,
                isSimulatingWalk = false,
                hasArrived = false,
            )
        }
        val shouldResolveLive = branch.routeResult == null ||
            (roadGraphRemoteSource != null && (branch.routeResult.nodes.size <= 2))
        if (shouldResolveLive) {
            val userLoc = _uiState.value.userLocation
            routeResolutionJob = viewModelScope.launch {
                val route = resolveBestRoute(userLoc, branch.branch) ?: return@launch
                _uiState.update { state ->
                    if (state.selectedBranch?.branch?.id != branch.branch.id) return@update state
                    val steps = route.toTurnByTurnSteps()
                    val updatedSelected = state.selectedBranch.copy(
                        routeResult = route,
                        estimatedMinutes = route.estimatedMinutes,
                    )
                    val updatedBranches = state.branches.map {
                        if (it.branch.id == branch.branch.id) updatedSelected else it
                    }
                    state.copy(
                        branches = updatedBranches,
                        selectedBranch = updatedSelected,
                        currentRoute = route,
                        navigationSteps = steps,
                    )
                }
            }
        }
    }

    fun onNavigateToBranch(branchId: Long): Job = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        try {
            val targetBranch = _uiState.value.branches.firstOrNull { it.branch.id == branchId }
                ?: _uiState.value.selectedBranch?.takeIf { it.branch.id == branchId }
            val userLoc = _uiState.value.userLocation
            val route = if (targetBranch != null) {
                resolveBestRoute(userLoc, targetBranch.branch)
            } else {
                val branchEntity = repository.getAllBranches().firstOrNull { it.id == branchId }
                if (branchEntity != null) {
                    resolveBestRoute(userLoc, branchEntity)
                } else {
                    repository.calculateRouteToBranch(userLocation = userLoc, branchId = branchId)
                }
            }
            if (route == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currentRoute = null,
                        navigationSteps = emptyList(),
                        errorMessage = "Không tìm thấy tuyến đường đi bộ phù hợp tới điểm giao dịch này",
                    )
                }
                return@launch
            }
            val steps = route.toTurnByTurnSteps()
            _uiState.update { state ->
                val updatedBranches = state.branches.map { b ->
                    if (b.branch.id == branchId) {
                        b.copy(routeResult = route, estimatedMinutes = route.estimatedMinutes)
                    } else b
                }
                val navBranch = state.branches.firstOrNull { it.branch.id == branchId }
                val updatedSelected = (if (state.selectedBranch?.branch?.id == branchId) state.selectedBranch else navBranch)
                    ?.copy(routeResult = route, estimatedMinutes = route.estimatedMinutes)

                state.copy(
                    isLoading = false,
                    currentRoute = route,
                    navigationSteps = steps,
                    currentStepIndex = 0,
                    hasArrived = false,
                    branches = updatedBranches,
                    selectedBranch = updatedSelected ?: state.selectedBranch,
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val domainError = e.toDomainError()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = domainError.message,
                )
            }
        }
    }

    fun startInAppNavigation() {
        val current = _uiState.value
        val selected = current.selectedBranch ?: return
        val existingRoute = current.currentRoute ?: selected.routeResult
        if (existingRoute != null) {
            val steps = existingRoute.toTurnByTurnSteps()
            _uiState.update {
                it.copy(
                    isNavigating = true,
                    currentRoute = existingRoute,
                    navigationSteps = steps,
                    currentStepIndex = 0,
                    hasArrived = steps.size == 1 && steps.firstOrNull()?.distanceMeters == 0.0,
                )
            }
            if (roadGraphRemoteSource != null && existingRoute.nodes.size <= 2) {
                onNavigateToBranch(selected.branch.id)
            }
        } else {
            onNavigateToBranch(selected.branch.id).invokeOnCompletion { cause ->
                if (cause == null && _uiState.value.currentRoute != null) {
                    val steps = _uiState.value.currentRoute?.toTurnByTurnSteps().orEmpty()
                    _uiState.update {
                        it.copy(
                            isNavigating = true,
                            navigationSteps = steps,
                            currentStepIndex = 0,
                            hasArrived = steps.size == 1 && steps.firstOrNull()?.distanceMeters == 0.0,
                        )
                    }
                }
            }
        }
    }

    fun stopInAppNavigation() {
        stopWalkSimulation()
        _uiState.update {
            it.copy(
                isNavigating = false,
                currentStepIndex = 0,
                hasArrived = false,
            )
        }
    }

    fun selectStep(index: Int) {
        val steps = _uiState.value.navigationSteps
        if (steps.isEmpty()) return
        _uiState.update {
            it.copy(currentStepIndex = index.coerceIn(0, steps.lastIndex))
        }
    }

    fun selectDemoPreset(preset: DemoLocationPreset): Job {
        stopWalkSimulation()
        _uiState.update {
            it.copy(
                activePresetId = preset.id,
                isNavigating = false,
                hasArrived = false,
            )
        }
        return onUserLocationChanged(preset.geoPoint)
    }

    fun setCustomUserLocation(location: GeoPoint): Job {
        stopWalkSimulation()
        _uiState.update {
            it.copy(
                activePresetId = "custom",
                hasRealGpsFix = false,
                hasArrived = false,
            )
        }
        return onUserLocationChanged(location)
    }

    fun updateRealGpsLocation(latitude: Double, longitude: Double): Job {
        stopWalkSimulation()
        _uiState.update {
            it.copy(
                activePresetId = "gps",
                hasRealGpsFix = true,
                selectedBranch = null,
                isNavigating = false,
                hasArrived = false,
            )
        }
        return onUserLocationChanged(GeoPoint(latitude, longitude))
    }

    fun toggleWalkSimulation() {
        if (_uiState.value.isSimulatingWalk) {
            stopWalkSimulation()
        } else {
            startWalkSimulation()
        }
    }

    fun stopWalkSimulation() {
        walkSimulationJob?.cancel()
        walkSimulationJob = null
        _uiState.update { it.copy(isSimulatingWalk = false) }
    }

    fun startWalkSimulation() {
        walkSimulationJob?.cancel()
        val state = _uiState.value
        val route = state.currentRoute ?: state.selectedBranch?.routeResult ?: return
        val branch = state.selectedBranch ?: return
        val steps = if (state.navigationSteps.isNotEmpty()) state.navigationSteps else route.toTurnByTurnSteps()
        val waypoints = route.nodes.map { GeoPoint(it.latitude, it.longitude) } + GeoPoint(branch.branch.latitude, branch.branch.longitude)
        if (waypoints.size < 2) {
            _uiState.update {
                it.copy(
                    isNavigating = true,
                    isSimulatingWalk = false,
                    hasArrived = true,
                    navigationSteps = steps,
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                isNavigating = true,
                isSimulatingWalk = true,
                hasArrived = false,
                navigationSteps = steps,
                currentStepIndex = 0,
            )
        }

        walkSimulationJob = viewModelScope.launch {
            try {
                for (segIdx in 0 until waypoints.lastIndex) {
                    val startPt = waypoints[segIdx]
                    val endPt = waypoints[segIdx + 1]
                    val subSteps = 3
                    for (sub in 1..subSteps) {
                        if (!isActive) return@launch
                        delay(420L)
                        val t = sub.toDouble() / subSteps
                        val interpolated = GeoPoint(
                            latitude = startPt.latitude + (endPt.latitude - startPt.latitude) * t,
                            longitude = startPt.longitude + (endPt.longitude - startPt.longitude) * t,
                        )
                        val matchingStepIdx = findMatchingStepIndex(
                            currentNode = route.nodes.getOrNull(segIdx),
                            steps = steps,
                        )
                        _uiState.update { cur ->
                            cur.copy(
                                userLocation = interpolated,
                                currentStepIndex = matchingStepIdx,
                            )
                        }
                    }
                }
                _uiState.update { cur ->
                    cur.copy(
                        userLocation = GeoPoint(branch.branch.latitude, branch.branch.longitude),
                        isSimulatingWalk = false,
                        hasArrived = true,
                        currentStepIndex = (steps.size - 1).coerceAtLeast(0),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    private fun findMatchingStepIndex(
        currentNode: com.mebanking.app.domain.model.navigation.RoadNode?,
        steps: List<com.mebanking.app.domain.model.navigation.RouteStep>,
    ): Int {
        if (currentNode == null || steps.isEmpty()) return 0
        val idx = steps.indexOfFirst { it.startNode.id == currentNode.id || it.endNode.id == currentNode.id }
        return if (idx >= 0) idx else 0
    }

    fun onUserLocationChanged(location: GeoPoint): Job {
        _uiState.update { it.copy(userLocation = location) }
        return refreshBranches(recalculateRoute = true)
    }

    private fun refreshBranches(recalculateRoute: Boolean = false): Job = viewModelScope.launch {
        try {
            val currentState = _uiState.value
            val entities = repository.searchBranches(
                query = currentState.searchQuery,
                filter = currentState.filter,
            )
            val branchDistances = entities.map { b ->
                val rawMeters = GeoDistanceCalculator.haversineDistanceMeters(
                    currentState.userLocation,
                    GeoPoint(b.latitude, b.longitude),
                )
                val dist = rawMeters * 1.25
                BranchDistance(
                    branch = b,
                    directDistanceMeters = dist,
                    routeResult = if (stateMatchesBranch(currentState.selectedBranch, b.id)) {
                        currentState.currentRoute
                    } else null,
                    estimatedMinutes = PathFinder.calculateEstimatedMinutes(dist),
                )
            }.sortedBy { it.directDistanceMeters }

            val currentSelectedId = currentState.selectedBranch?.branch?.id
            val updatedSelectedRaw = branchDistances.firstOrNull { it.branch.id == currentSelectedId }
                ?: branchDistances.firstOrNull()

            val newRoute = if (recalculateRoute && updatedSelectedRaw != null) {
                resolveBestRoute(currentState.userLocation, updatedSelectedRaw.branch)
            } else if (updatedSelectedRaw?.branch?.id == currentSelectedId) {
                currentState.currentRoute
            } else {
                null
            }

            val updatedSelected = updatedSelectedRaw?.let { sel ->
                if (newRoute != null) {
                    sel.copy(routeResult = newRoute, estimatedMinutes = newRoute.estimatedMinutes)
                } else sel
            }

            val finalBranches = if (updatedSelected != null) {
                branchDistances.map { if (it.branch.id == updatedSelected.branch.id) updatedSelected else it }
            } else branchDistances

            _uiState.update {
                it.copy(
                    branches = finalBranches,
                    selectedBranch = updatedSelected,
                    currentRoute = newRoute,
                    navigationSteps = newRoute?.toTurnByTurnSteps().orEmpty(),
                    currentStepIndex = 0,
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val domainError = e.toDomainError()
            _uiState.update {
                it.copy(errorMessage = domainError.message)
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun stateMatchesBranch(selected: BranchDistance?, branchId: Long): Boolean {
        return selected?.branch?.id == branchId
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory {
            val app = context.applicationContext as? MEbankingApplication
            return app?.container?.viewModelFactory ?: object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val db = AppDatabase.buildDatabase(context)
                    val loader = RoadGraphLoader(context)
                    val repo = BranchNavigationRepository(db.branchDao(), loader)
                    return BranchLocatorViewModel(
                        repository = repo,
                        roadGraphRemoteSource = OsmRoadGraphRemoteSource(),
                    ) as T
                }
            }
        }
    }
}
