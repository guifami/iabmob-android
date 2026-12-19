package io.github.guifami.iabmob.route

import kotlin.time.Duration.Companion.hours

/** What the person wants from the trip. */
enum class Goal { FASTEST, CHEAPEST, GREENEST }

private val LONGEST_EFFORT = 1.hours

fun List<Route>.best(goal: Goal): Route? =
    when (goal) {
        Goal.FASTEST -> {
            motorized().minByOrNull { it.duration }
        }

        Goal.CHEAPEST -> {
            motorized().minByOrNull { it.cents }
        }

        // On foot or by bicycle only up to one hour. After that, the bus and the subway pollute the least.
        Goal.GREENEST -> {
            withoutEngine(Mode.WALKING) ?: withoutEngine(Mode.BICYCLING)
                ?: find { it.mode == Mode.TRANSIT }
        }
    }

private fun List<Route>.motorized() = filter { it.mode == Mode.DRIVING || it.mode == Mode.TRANSIT }

private fun List<Route>.withoutEngine(mode: Mode) = find { it.mode == mode && it.duration <= LONGEST_EFFORT }
