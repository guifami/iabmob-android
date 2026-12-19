package io.github.guifami.iabmob.ui

import androidx.compose.ui.graphics.Color
import io.github.guifami.iabmob.route.Mode
import io.github.guifami.iabmob.route.Route
import io.github.guifami.iabmob.route.Step

/** How a step looks on both maps. */
data class StepStyle(
    val color: Color,
    val dotted: Boolean = false,
)

private val LINES = listOf(Blue, Orange, Color(0xFFC792EA), Green)

/** On foot the path is dotted, and each bus or subway has its own color. */
fun Route.styled(): List<Pair<Step, StepStyle>> {
    var line = 0
    return steps.map { step ->
        step to
            when (step.mode) {
                Mode.WALKING -> StepStyle(Color(0xFFD0CBC2), dotted = true)
                Mode.TRANSIT -> StepStyle(LINES[line++ % LINES.size])
                Mode.DRIVING, Mode.BICYCLING -> StepStyle(Color(0xFFF44336))
            }
    }
}
