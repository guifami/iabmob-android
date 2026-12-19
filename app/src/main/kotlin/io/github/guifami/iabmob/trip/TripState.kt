package io.github.guifami.iabmob.trip

import androidx.annotation.StringRes
import io.github.guifami.iabmob.R
import io.github.guifami.iabmob.route.Goal
import io.github.guifami.iabmob.route.Point
import io.github.guifami.iabmob.route.Route
import io.github.guifami.iabmob.route.best

enum class Tab { ROUTES, RESULTS }

enum class TripProblem(
    @param:StringRes val text: Int,
) {
    EMPTY(R.string.error_empty),
    START(R.string.error_start),
    DESTINATION(R.string.error_destination),
    NO_ROUTE(R.string.error_no_route),
    OFFLINE(R.string.error_offline),
    LOCATION(R.string.error_location),
}

data class TripState(
    val start: String = "",
    val destination: String = "",
    val tab: Tab = Tab.ROUTES,
    val searching: Boolean = false,
    val problem: TripProblem? = null,
    val here: Point? = null,
    val trip: Trip? = null,
)

/** A trip that has at least one route. */
data class Trip(
    val start: String,
    val destination: String,
    val from: Point,
    val to: Point,
    val routes: List<Route>,
    val goal: Goal = Goal.FASTEST,
) {
    /** Null when no mode serves the goal, such as a long trip where there is only the car. */
    val route: Route? = routes.best(goal)
}
