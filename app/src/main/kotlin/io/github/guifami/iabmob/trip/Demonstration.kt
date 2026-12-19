package io.github.guifami.iabmob.trip

import io.github.guifami.iabmob.route.Mode
import io.github.guifami.iabmob.route.Point
import io.github.guifami.iabmob.route.Route
import io.github.guifami.iabmob.route.RouteFinder
import io.github.guifami.iabmob.route.Step
import kotlin.time.Duration.Companion.minutes

/** One ready trip in São Paulo, for who does not have a Google Maps key. The paths and the times are approximate. */
object Demonstration : PlaceFinder, RouteFinder, Locator {
    const val START = "Pinacoteca de São Paulo"
    const val DESTINATION = "Cinemateca Brasileira"

    private val pinacoteca = Point(-23.5343, -46.6339)
    private val cinemateca = Point(-23.5925, -46.6445)
    private val luz = Point(-23.5365, -46.6335)
    private val vilaMariana = Point(-23.5893, -46.6346)

    override suspend fun find(name: String): Point? =
        when (name) {
            START -> pinacoteca
            DESTINATION -> cinemateca
            else -> null
        }

    override suspend fun current(): Point = pinacoteca

    override suspend fun find(
        from: Point,
        to: Point,
    ): List<Route> = listOf(byCar, bySubway, onFoot, byBicycle)

    private val byCar =
        Route(
            Mode.DRIVING,
            19.minutes,
            7_900,
            listOf(
                Step(
                    Mode.DRIVING,
                    listOf(
                        pinacoteca,
                        Point(-23.5352, -46.6352),
                        Point(-23.5400, -46.6355),
                        Point(-23.5465, -46.6372),
                        Point(-23.5520, -46.6384),
                        Point(-23.5600, -46.6402),
                        Point(-23.5680, -46.6416),
                        Point(-23.5722, -46.6424),
                        Point(-23.5772, -46.6451),
                        Point(-23.5830, -46.6492),
                        Point(-23.5872, -46.6522),
                        Point(-23.5905, -46.6490),
                        cinemateca,
                    ),
                ),
            ),
        )

    private val bySubway =
        Route(
            Mode.TRANSIT,
            34.minutes,
            8_100,
            listOf(
                Step(Mode.WALKING, listOf(pinacoteca, Point(-23.5356, -46.6344), luz)),
                Step(
                    Mode.TRANSIT,
                    listOf(
                        luz,
                        Point(-23.5443, -46.6341),
                        Point(-23.5503, -46.6336),
                        Point(-23.5553, -46.6357),
                        Point(-23.5617, -46.6387),
                        Point(-23.5694, -46.6398),
                        Point(-23.5764, -46.6406),
                        Point(-23.5815, -46.6383),
                        vilaMariana,
                    ),
                ),
                Step(
                    Mode.WALKING,
                    listOf(vilaMariana, Point(-23.5903, -46.6372), Point(-23.5912, -46.6408), cinemateca),
                ),
            ),
        )

    private val streets =
        listOf(
            pinacoteca,
            Point(-23.5372, -46.6362),
            Point(-23.5440, -46.6385),
            Point(-23.5492, -46.6392),
            Point(-23.5535, -46.6400),
            Point(-23.5588, -46.6432),
            Point(-23.5648, -46.6465),
            Point(-23.5690, -46.6480),
            Point(-23.5752, -46.6500),
            Point(-23.5808, -46.6482),
            Point(-23.5868, -46.6462),
            cinemateca,
        )

    private val onFoot = Route(Mode.WALKING, 97.minutes, 7_300, listOf(Step(Mode.WALKING, streets)))

    private val byBicycle = Route(Mode.BICYCLING, 31.minutes, 7_600, listOf(Step(Mode.BICYCLING, streets)))
}
