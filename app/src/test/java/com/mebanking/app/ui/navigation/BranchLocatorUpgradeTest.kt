package com.mebanking.app.ui.navigation

import com.mebanking.app.data.local.AppDatabase
import com.mebanking.app.data.local.entity.BranchEntity
import com.mebanking.app.data.local.seed.DatabaseSeeder
import com.mebanking.app.data.navigation.RoadGraphLoader
import com.mebanking.app.data.repository.BranchNavigationRepository
import com.mebanking.app.domain.model.navigation.BranchFilter
import com.mebanking.app.domain.model.navigation.GeoPoint
import com.mebanking.app.domain.model.navigation.RoadEdge
import com.mebanking.app.domain.model.navigation.RoadNode
import com.mebanking.app.domain.model.navigation.RouteResult
import com.mebanking.app.domain.model.navigation.TurnDirection
import com.mebanking.app.e2e.E2ETestHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BranchLocatorUpgradeTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var db: AppDatabase
    private lateinit var repository: BranchNavigationRepository

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        db = E2ETestHelper.createInMemoryDatabase()
        runBlocking {
            DatabaseSeeder.seed(db)
        }
        repository = BranchNavigationRepository(
            branchDao = db.branchDao(),
            roadGraphLoader = RoadGraphLoader(),
            ioDispatcher = Dispatchers.Main,
        )
    }

    @After
    fun tearDown() {
        db.close()
        Dispatchers.resetMain()
    }

    @Test
    fun branchEntity_typeGetter_distinguishesCdmAtmAndBranch() {
        val cdm = BranchEntity(10, "ATM/CDM Nạp tiền Bến Thành", "12 Lê Lợi", 10.77, 106.70, "24/7", "19001000")
        val atm = BranchEntity(11, "ATM MEbanking Đồng Khởi", "88 Đồng Khởi", 10.77, 106.70, "24/7", "19001000")
        val branch = BranchEntity(12, "Chi nhánh MEbanking Sài Gòn", "115 Nguyễn Huệ", 10.77, 106.70, "08:00-17:00", "19001000")

        assertEquals("CDM", cdm.type)
        assertEquals("ATM", atm.type)
        assertEquals("BRANCH", branch.type)
    }

    @Test
    fun routeResult_toTurnByTurnSteps_mergesSameStreetAndDetectsTurns() {
        val n1 = RoadNode(id = "n1", name = "A", latitude = 10.7720, longitude = 106.6980)
        val n2 = RoadNode(id = "n2", name = "B", latitude = 10.7720, longitude = 106.7010) // going East
        val n3 = RoadNode(id = "n3", name = "C", latitude = 10.7720, longitude = 106.7030) // still East along Le Loi
        val n4 = RoadNode(id = "n4", name = "D", latitude = 10.7690, longitude = 106.7030) // 90 deg right turn South along Nguyen Hue

        val edges = listOf(
            RoadEdge(id = "e1", fromNodeId = "n1", toNodeId = "n2", distanceMeters = 300.0, streetName = "Đường Lê Lợi"),
            RoadEdge(id = "e2", fromNodeId = "n2", toNodeId = "n3", distanceMeters = 200.0, streetName = "Đường Lê Lợi"),
            RoadEdge(id = "e3", fromNodeId = "n3", toNodeId = "n4", distanceMeters = 330.0, streetName = "Phố đi bộ Nguyễn Huệ"),
        )
        val route = RouteResult(listOf(n1, n2, n3, n4), edges, 830.0, 11)
        val steps = route.toTurnByTurnSteps()

        assertEquals(2, steps.size)
        assertEquals(TurnDirection.START, steps[0].direction)
        assertEquals(500.0, steps[0].distanceMeters, 0.1)
        assertEquals("Đường Lê Lợi", steps[0].streetName)

        assertEquals(TurnDirection.RIGHT, steps[1].direction)
        assertEquals("Phố đi bộ Nguyễn Huệ", steps[1].streetName)
        assertEquals(330.0, steps[1].distanceMeters, 0.1)
    }

    @Test
    fun branchNavigationRepository_cdmFilter_returnsExtendedDemoCdms() = runTest(testDispatcher) {
        repository.seedExtendedDemoLocations()
        val cdms = repository.searchBranches(query = "", filter = BranchFilter.CDM_ONLY)

        assertTrue(cdms.isNotEmpty())
        assertTrue(cdms.all { it.type == "CDM" })
    }

    @Test
    fun viewModel_loadData_autoComputesRoute_andDemoPresetReOrdersBranches() = runTest(testDispatcher) {
        repository.seedExtendedDemoLocations()
        val vm = BranchLocatorViewModel(repository)
        vm.loadData().join()

        val initialState = vm.uiState.value
        assertNotNull(initialState.selectedBranch)
        assertNotNull(initialState.currentRoute)
        assertTrue(initialState.navigationSteps.isNotEmpty())

        val q7Preset = DEFAULT_DEMO_PRESETS.first { it.id == "phu_my_hung" }
        vm.selectDemoPreset(q7Preset).join()

        val afterPreset = vm.uiState.value
        assertEquals(q7Preset.geoPoint, afterPreset.userLocation)
        assertEquals("phu_my_hung", afterPreset.activePresetId)
        assertTrue(afterPreset.branches.first().branch.address.contains("Quận 7"))
    }

    @Test
    fun viewModel_walkSimulation_advancesAndArrives() = runTest(testDispatcher) {
        val vm = BranchLocatorViewModel(repository)
        vm.loadData().join()

        vm.startInAppNavigation()
        assertTrue(vm.uiState.value.isNavigating)

        vm.startWalkSimulation()
        advanceUntilIdle()

        val finalState = vm.uiState.value
        assertTrue(finalState.hasArrived)
        assertFalse(finalState.isSimulatingWalk)
        val sel = finalState.selectedBranch!!
        assertEquals(sel.branch.latitude, finalState.userLocation.latitude, 1e-6)
        assertEquals(sel.branch.longitude, finalState.userLocation.longitude, 1e-6)
    }

    @Test
    fun parseOsrmRouteJson_extractsGeometryAndTurnDirections() {
        val sampleOsrm = """
            {
              "code": "Ok",
              "routes": [{
                "distance": 620.0,
                "duration": 450.0,
                "geometry": {
                  "type": "LineString",
                  "coordinates": [
                    [106.6990, 10.7750],
                    [106.7010, 10.7750],
                    [106.7010, 10.7720]
                  ]
                },
                "legs": [{
                  "steps": [
                    {
                      "distance": 220.0,
                      "name": "Đường Lê Lợi",
                      "maneuver": { "type": "depart", "modifier": "straight", "location": [106.6990, 10.7750] }
                    },
                    {
                      "distance": 400.0,
                      "name": "Đường Pasteur",
                      "maneuver": { "type": "turn", "modifier": "right", "location": [106.7010, 10.7750] }
                    },
                    {
                      "distance": 0.0,
                      "name": "Đường Pasteur",
                      "maneuver": { "type": "arrive", "location": [106.7010, 10.7720] }
                    }
                  ]
                }]
              }]
            }
        """.trimIndent()

        val route = com.mebanking.app.data.navigation.OsmRoadGraphRemoteSource.parseOsrmRouteJson(sampleOsrm)
        assertNotNull(route)
        requireNotNull(route)
        assertEquals(3, route.nodes.size)
        assertEquals(620.0, route.totalDistanceMeters, 0.1)
        val steps = route.toTurnByTurnSteps()
        assertEquals(3, steps.size)
        assertEquals(TurnDirection.START, steps[0].direction)
        assertEquals("Đường Lê Lợi", steps[0].streetName)
        assertEquals(TurnDirection.RIGHT, steps[1].direction)
        assertEquals("Đường Pasteur", steps[1].streetName)
        assertEquals(TurnDirection.ARRIVE, steps[2].direction)
    }

    @Test
    fun toTurnByTurnSteps_usesIntersectionSegmentsNotWholeCurvedStreetEndpoints() {
        // Street A curves: goes North then bends East before meeting Street B going North (left turn at intersection!)
        val a0 = RoadNode("a0", "A", 10.7700, 106.7000)
        val a1 = RoadNode("a1", "A", 10.7730, 106.7000) // went North
        val a2 = RoadNode("a2", "A", 10.7730, 106.7030) // bent East approaching intersection a2
        val b1 = RoadNode("b1", "B", 10.7760, 106.7030) // turns North onto Street B (LEFT from East!)

        val edges = listOf(
            RoadEdge("e1", "a0", "a1", 330.0, "Đường A"),
            RoadEdge("e2", "a1", "a2", 320.0, "Đường A"),
            RoadEdge("e3", "a2", "b1", 330.0, "Đường B"),
        )
        val route = RouteResult(listOf(a0, a1, a2, b1), edges, 980.0, 13)
        val steps = route.toTurnByTurnSteps()
        assertEquals(2, steps.size)
        assertEquals(TurnDirection.LEFT, steps[1].direction)
    }

    @Test
    fun calculateRouteToPoint_farOutsideOfflineGraph_doesNotSnapToDistrict1() = runTest(testDispatcher) {
        // User & target in Thu Duc (~12km outside bundled D1 road graph)
        val origin = GeoPoint(10.8500, 106.7700)
        val target = GeoPoint(10.8550, 106.7750)

        val route = repository.calculateRouteToPoint(origin, target)
        assertNotNull(route)
        requireNotNull(route)
        assertEquals(origin.latitude, route.nodes.first().latitude, 1e-5)
        assertEquals(origin.longitude, route.nodes.first().longitude, 1e-5)
        assertEquals(target.latitude, route.nodes.last().latitude, 1e-5)
        assertEquals(target.longitude, route.nodes.last().longitude, 1e-5)
        assertTrue(route.totalDistanceMeters < 2000.0)
    }
}
