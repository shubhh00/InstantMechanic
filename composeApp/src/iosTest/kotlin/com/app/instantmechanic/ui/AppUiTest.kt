package com.app.instantmechanic.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.app.domain.model.Mechanic
import com.app.domain.model.ServiceRequest
import com.app.domain.repository.MechanicRepository
import com.app.domain.repository.ServiceRequestRepository
import com.app.domain.repository.SubmissionOutcome
import com.app.instantmechanic.App
import com.app.instantmechanic.di.appModule
import com.app.instantmechanic.platform.AnalyticsTracker
import com.app.instantmechanic.platform.CrashReporter
import com.app.instantmechanic.platform.FeatureFlags
import com.app.instantmechanic.platform.SyncScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Runs the real shared UI on iOS against fake data, so it can tap through the app
 * without a Mac or the network. CI runs it with the other iOS simulator tests.
 */
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class AppUiTest {

    private val mechanics = FakeMechanicRepository(
        listOf(
            Mechanic(
                id = "far",
                name = "Far Tyre Shop",
                distanceKm = 7.5,
                location = "Far Town",
                services = listOf("Tyres"),
                openTime = "",
                closeTime = ""
            ),
            Mechanic(
                id = "near",
                name = "Near Battery Garage",
                distanceKm = 1.2,
                location = "Near Town",
                address = "Shop 1",
                services = listOf("Battery", "Engine Repair"),
                openTime = "00:00",
                closeTime = "24:00",
                phoneNumber = "9876543210"
            )
        )
    )
    private val requests = FakeServiceRequestRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        startKoin {
            modules(
                appModule,
                module {
                    single<MechanicRepository> { mechanics }
                    single<ServiceRequestRepository> { requests }
                    single<SyncScheduler> {
                        object : SyncScheduler {
                            override fun scheduleSync() = Unit
                        }
                    }
                    single<AnalyticsTracker> {
                        object : AnalyticsTracker {
                            override fun log(event: String, params: Map<String, String>) = Unit
                        }
                    }
                    single<CrashReporter> {
                        object : CrashReporter {
                            override fun record(throwable: Throwable) = Unit
                        }
                    }
                    single<FeatureFlags> {
                        object : FeatureFlags {
                            override val videoConsultationEnabled: StateFlow<Boolean> =
                                MutableStateFlow(false)
                        }
                    }
                }
            )
        }
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
        Dispatchers.resetMain()
    }

    @Test
    fun theListShowsTheNearestGarageFirstAndHidesTheVideoCard() = runComposeUiTest {
        startApp()

        val near = onNodeWithText("Near Battery Garage").assertIsDisplayed().fetchSemanticsNode()
        val far = onNodeWithText("Far Tyre Shop").assertIsDisplayed().fetchSemanticsNode()
        assertTrue(near.boundsInRoot.top < far.boundsInRoot.top)

        onNodeWithText("2 garages").assertIsDisplayed()
        assertEquals(0, onAllNodesWithText("Video-call a mechanic").fetchSemanticsNodes().size)
    }

    @Test
    fun searchMatchesServicesAndShowsAMessageWhenNothingMatches() = runComposeUiTest {
        startApp()

        onNode(hasSetTextAction()).performTextInput("tyres")
        waitForText("Far Tyre Shop")
        assertEquals(0, onAllNodesWithText("Near Battery Garage").fetchSemanticsNodes().size)

        onNodeWithContentDescription("Clear search").performClick()
        onNode(hasSetTextAction()).performTextInput("no such garage")
        waitForText("No matching mechanics found")
    }

    @Test
    fun openNowLeavesOutGaragesWithoutHours() = runComposeUiTest {
        startApp()
        onNodeWithText("Hours unavailable").assertIsDisplayed()

        onNodeWithText("Open Now").performClick()

        waitUntil { onAllNodesWithText("Far Tyre Shop").fetchSemanticsNodes().isEmpty() }
        onNodeWithText("Near Battery Garage").assertIsDisplayed()
    }

    @Test
    fun aRequestCanBeSentFromTheDetailsScreen() = runComposeUiTest {
        startApp()

        onNodeWithText("Near Battery Garage").performClick()
        waitForText("Open 24 hours")
        onNodeWithText("Request Service").performScrollTo().performClick()

        waitForText("Customer name")
        onNode(hasSetTextAction() and hasText("Customer name")).performTextInput("Test Customer")
        onNode(hasSetTextAction() and hasText("Phone number")).performTextInput("+91 98765 43210")
        onNode(hasSetTextAction() and hasText("Vehicle number")).performTextInput("DL01AB1234")
        onNodeWithText("Service needed").performScrollTo().performClick()
        onAllNodesWithText("Engine Repair").onLastNode().performClick()
        onNode(hasSetTextAction() and hasText("Problem description"))
            .performScrollTo()
            .performTextInput("Won't start")
        onNodeWithText("Submit Request").performScrollTo().performClick()

        waitForText("Request submitted")
        assertEquals(
            listOf(
                ServiceRequest(
                    mechanicId = "near",
                    customerName = "Test Customer",
                    phoneNumber = "9876543210",
                    vehicleNumber = "DL01AB1234",
                    selectedService = "Engine Repair",
                    problemDescription = "Won't start"
                )
            ),
            requests.submitted
        )
    }

    private fun ComposeUiTest.startApp() {
        setContent {
            WithTestOwners {
                App(pendingMechanicId = null, onPendingHandled = {}, videoConsultationContent = null)
            }
        }
        // Waits for the splash screen to hand over to the list.
        waitForText("Near Battery Garage")
    }

    private fun ComposeUiTest.waitForText(text: String) {
        waitUntil(timeoutMillis = 10_000) {
            onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }
}

private fun androidx.compose.ui.test.SemanticsNodeInteractionCollection.onLastNode() =
    get(fetchSemanticsNodes().lastIndex)

/** On iOS, ComposeUIViewController provides these; a bare test window doesn't. */
@Composable
private fun WithTestOwners(content: @Composable () -> Unit) {
    val owners = remember { TestOwners() }
    CompositionLocalProvider(
        LocalViewModelStoreOwner provides owners,
        LocalLifecycleOwner provides owners,
        content = content
    )
}

private class TestOwners : ViewModelStoreOwner, LifecycleOwner {
    override val viewModelStore = ViewModelStore()
    private val registry = LifecycleRegistry.createUnsafe(this)
    override val lifecycle: Lifecycle get() = registry

    init {
        registry.currentState = Lifecycle.State.RESUMED
    }
}

private class FakeMechanicRepository(initial: List<Mechanic>) : MechanicRepository {
    private val cached = MutableStateFlow(initial)
    override fun observeMechanics(): Flow<List<Mechanic>> = cached
    override suspend fun refreshMechanics() = Unit
    override suspend fun getMechanic(id: String): Mechanic? = cached.value.find { it.id == id }
}

private class FakeServiceRequestRepository : ServiceRequestRepository {
    val submitted = mutableListOf<ServiceRequest>()

    override suspend fun submitRequest(request: ServiceRequest): SubmissionOutcome {
        submitted += request
        return SubmissionOutcome.SUBMITTED
    }

    override suspend fun syncPendingRequests() = true
}
