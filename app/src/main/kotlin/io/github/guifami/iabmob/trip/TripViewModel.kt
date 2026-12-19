package io.github.guifami.iabmob.trip

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.guifami.iabmob.route.Goal
import io.github.guifami.iabmob.route.RouteFinder
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

class TripViewModel(
    private val places: PlaceFinder,
    private val routes: RouteFinder,
    private val locator: Locator,
    private val initial: TripState = TripState(),
) : ViewModel() {
    private val _state = MutableStateFlow(initial)
    val state: StateFlow<TripState> = _state.asStateFlow()

    fun start(name: String) = _state.update { it.copy(start = name, problem = null) }

    fun destination(name: String) = _state.update { it.copy(destination = name, problem = null) }

    fun tab(tab: Tab) = _state.update { it.copy(tab = tab) }

    fun goal(goal: Goal) = _state.update { it.copy(trip = it.trip?.copy(goal = goal)) }

    /** For the next person who logs in on this device. */
    fun forget() {
        viewModelScope.coroutineContext.cancelChildren()
        _state.value = initial
    }

    fun goToMyLocation() {
        viewModelScope.launch {
            val here = locator.current()
            _state.update {
                it.copy(
                    here = here ?: it.here,
                    problem =
                        if (here ==
                            null
                        ) {
                            TripProblem.LOCATION
                        } else {
                            null
                        },
                )
            }
        }
    }

    fun calculate() {
        val now = _state.value
        if (now.searching) return
        _state.update { it.copy(searching = true, problem = null) }
        viewModelScope.launch {
            val found =
                try {
                    plan(now.start.trim(), now.destination.trim())
                } catch (_: IOException) {
                    Found(problem = TripProblem.OFFLINE)
                }
            _state.update {
                it.copy(
                    searching = false,
                    problem = found.problem,
                    trip = found.trip ?: it.trip,
                    tab = if (found.trip == null) it.tab else Tab.RESULTS,
                )
            }
        }
    }

    private suspend fun plan(
        start: String,
        destination: String,
    ): Found {
        if (start.isEmpty() || destination.isEmpty()) return Found(problem = TripProblem.EMPTY)
        val from = places.find(start) ?: return Found(problem = TripProblem.START)
        val to = places.find(destination) ?: return Found(problem = TripProblem.DESTINATION)
        val found = routes.find(from, to)
        if (found.isEmpty()) return Found(problem = TripProblem.NO_ROUTE)
        return Found(trip = Trip(start, destination, from, to, found))
    }

    /** Either the trip or the reason why there is none. */
    private class Found(
        val trip: Trip? = null,
        val problem: TripProblem? = null,
    )
}
