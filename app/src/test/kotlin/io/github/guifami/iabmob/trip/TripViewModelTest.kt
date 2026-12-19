package io.github.guifami.iabmob.trip

import io.github.guifami.iabmob.MainThread
import io.github.guifami.iabmob.route.Goal
import io.github.guifami.iabmob.route.Mode
import io.github.guifami.iabmob.route.Point
import io.github.guifami.iabmob.route.Route
import io.github.guifami.iabmob.route.RouteFinder
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class TripViewModelTest {
    @get:Rule
    val mainThread = MainThread()

    private val known = mapOf("Casa" to Point(1.0, 1.0), "Trabalho" to Point(2.0, 2.0))
    private var here: Point? = Point(3.0, 3.0)
    private var searches = 0
    private var search: suspend () -> List<Route> = { Demonstration.find(Point(0.0, 0.0), Point(0.0, 0.0)) }

    private val screen =
        TripViewModel(
            places =
                object : PlaceFinder {
                    override suspend fun find(name: String) = known[name]
                },
            routes =
                object : RouteFinder {
                    override suspend fun find(
                        from: Point,
                        to: Point,
                    ): List<Route> {
                        searches++
                        return search()
                    }
                },
            locator =
                object : Locator {
                    override suspend fun current() = here
                },
        )

    private val state get() = screen.state.value

    private fun calculate(
        start: String = "Casa",
        destination: String = "Trabalho",
    ) {
        screen.start(start)
        screen.destination(destination)
        screen.calculate()
    }

    @Test
    fun `shows the fastest route and changes with the goal`() {
        calculate(start = " Casa ")

        assertEquals(Tab.RESULTS, state.tab)
        assertEquals("Casa" to "Trabalho", state.trip!!.start to state.trip!!.destination)
        assertEquals(known["Casa"] to known["Trabalho"], state.trip!!.from to state.trip!!.to)
        assertEquals(Mode.DRIVING, state.trip!!.route!!.mode)

        screen.goal(Goal.CHEAPEST)
        assertEquals(Mode.TRANSIT, state.trip!!.route!!.mode)

        screen.goal(Goal.GREENEST)
        assertEquals(Mode.BICYCLING, state.trip!!.route!!.mode)
    }

    @Test
    fun `explains what is missing`() {
        calculate(start = "  ")
        assertEquals(TripProblem.EMPTY, state.problem)

        calculate(destination = "")
        assertEquals(TripProblem.EMPTY, state.problem)

        calculate(start = "Lugar nenhum")
        assertEquals(TripProblem.START, state.problem)

        calculate(destination = "Lugar nenhum")
        assertEquals(TripProblem.DESTINATION, state.problem)

        assertEquals(0, searches)
        assertEquals(Tab.ROUTES, state.tab)
    }

    @Test
    fun `a failure keeps the last trip and can be tried again`() {
        calculate()
        screen.tab(Tab.ROUTES)

        search = { throw IOException() }
        screen.calculate()
        assertEquals(TripProblem.OFFLINE, state.problem)
        assertEquals("Casa", state.trip!!.start)

        search = { emptyList() }
        screen.calculate()
        assertEquals(TripProblem.NO_ROUTE, state.problem)
        assertEquals(Tab.ROUTES, state.tab)

        screen.start("Trabalho")
        assertNull(state.problem)
    }

    @Test
    fun `a second tap does not search twice`() {
        val answer = CompletableDeferred<List<Route>>()
        search = { answer.await() }

        calculate()
        screen.calculate()
        assertTrue(state.searching)
        assertEquals(1, searches)

        answer.complete(emptyList())
        assertFalse(state.searching)
    }

    @Test
    fun `logging out forgets the trip, even one on the way`() {
        val answer = CompletableDeferred<List<Route>>()
        search = { answer.await() }
        calculate()

        screen.forget()
        answer.complete(emptyList())

        assertEquals(TripState(), state)
    }

    @Test
    fun `goes to where the person is`() {
        screen.goToMyLocation()
        assertEquals(here, state.here)
        assertNull(state.problem)

        here = null
        screen.goToMyLocation()
        assertEquals(TripProblem.LOCATION, state.problem)
        assertEquals(Point(3.0, 3.0), state.here)
    }

    @Test
    fun `without a trip there is no goal to change`() {
        screen.goal(Goal.GREENEST)

        assertNull(state.trip)
    }
}
