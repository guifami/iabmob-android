package io.github.guifami.iabmob.route

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.time.Duration.Companion.minutes

class RouteTest {
    private fun route(
        mode: Mode,
        minutes: Int = 10,
        meters: Int = 1_000,
        vararg steps: Mode = arrayOf(mode),
    ) = Route(mode, minutes.minutes, meters, steps.map { Step(it, emptyList()) })

    @Test
    fun `the car pays per kilometer`() {
        assertEquals(1_106, route(Mode.DRIVING, meters = 7_900).cents)
    }

    @Test
    fun `public transport pays one fare per vehicle and walks for free`() {
        val trip = route(Mode.TRANSIT, steps = arrayOf(Mode.WALKING, Mode.TRANSIT, Mode.WALKING, Mode.TRANSIT))

        assertEquals(880, trip.cents)
    }

    @Test
    fun `walking and cycling are free`() {
        assertEquals(0, route(Mode.WALKING).cents)
        assertEquals(0, route(Mode.BICYCLING).cents)
    }

    @Test
    fun `the fastest and the cheapest are the car or public transport`() {
        val car = route(Mode.DRIVING, minutes = 20, meters = 8_000)
        val subway = route(Mode.TRANSIT, minutes = 35)
        val routes = listOf(car, subway, route(Mode.BICYCLING, minutes = 5))

        assertEquals(car, routes.best(Goal.FASTEST))
        assertEquals(subway, routes.best(Goal.CHEAPEST))
    }

    @Test
    fun `the greenest is on foot, then by bicycle, then by public transport`() {
        val subway = route(Mode.TRANSIT)
        val bicycle = route(Mode.BICYCLING, minutes = 60)
        val walk = route(Mode.WALKING, minutes = 60)

        assertEquals(walk, listOf(subway, bicycle, walk).best(Goal.GREENEST))
        assertEquals(bicycle, listOf(subway, bicycle, route(Mode.WALKING, minutes = 61)).best(Goal.GREENEST))
        assertEquals(subway, listOf(subway, route(Mode.BICYCLING, minutes = 61)).best(Goal.GREENEST))
    }

    @Test
    fun `a goal may have no route`() {
        assertNull(listOf(route(Mode.DRIVING)).best(Goal.GREENEST))
        assertNull(listOf(route(Mode.WALKING)).best(Goal.FASTEST))
    }

    @Test
    fun `the labels are the ones that people use`() {
        assertEquals("1 min", durationLabel(0.minutes))
        assertEquals("59 min", durationLabel(59.minutes))
        assertEquals("1 h 37 min", durationLabel(97.minutes))
        assertEquals("800 m", distanceLabel(800))
        assertEquals("7,9 km", distanceLabel(7_900))
        assertEquals("R$ 1.106,40", priceLabel(110_640))
        assertEquals("Grátis", priceLabel(0))
    }

    @Test
    fun `a path comes out of the compact text of Google`() {
        // The example of the official documentation.
        val path = decodePolyline("_p~iF~ps|U_ulLnnqC_mqNvxq`@")

        assertEquals(listOf(Point(38.5, -120.2), Point(40.7, -120.95), Point(43.252, -126.453)), path)
        assertEquals(emptyList<Point>(), decodePolyline(""))
    }
}
