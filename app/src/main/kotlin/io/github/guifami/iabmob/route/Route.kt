package io.github.guifami.iabmob.route

import kotlin.math.roundToInt
import kotlin.time.Duration

data class Point(
    val latitude: Double,
    val longitude: Double,
)

enum class Mode { DRIVING, TRANSIT, WALKING, BICYCLING }

/** A piece of the route made in a single way, such as the walk to the station. */
data class Step(
    val mode: Mode,
    val path: List<Point>,
)

data class Route(
    val mode: Mode,
    val duration: Duration,
    val meters: Int,
    val steps: List<Step>,
) {
    /** An estimate in cents: the car pays per kilometer and public transport pays one fare per vehicle. */
    val cents: Int
        get() =
            when (mode) {
                Mode.DRIVING -> (meters * CENTS_PER_KILOMETER / 1000.0).roundToInt()
                Mode.TRANSIT -> steps.count { it.mode == Mode.TRANSIT } * CENTS_PER_FARE
                Mode.WALKING, Mode.BICYCLING -> 0
            }

    private companion object {
        const val CENTS_PER_KILOMETER = 140
        const val CENTS_PER_FARE = 440
    }
}

interface RouteFinder {
    /** One route per mode, without the modes that do not connect the two points. */
    suspend fun find(
        from: Point,
        to: Point,
    ): List<Route>
}
