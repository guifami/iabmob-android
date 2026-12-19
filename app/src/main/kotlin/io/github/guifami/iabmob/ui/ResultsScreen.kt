package io.github.guifami.iabmob.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.guifami.iabmob.R
import io.github.guifami.iabmob.route.Goal
import io.github.guifami.iabmob.route.Mode
import io.github.guifami.iabmob.route.Route
import io.github.guifami.iabmob.route.distanceLabel
import io.github.guifami.iabmob.route.durationLabel
import io.github.guifami.iabmob.route.priceLabel
import io.github.guifami.iabmob.trip.Trip

@Composable
fun ResultsScreen(
    trip: Trip?,
    demonstration: Boolean,
    onGoal: (Goal) -> Unit,
) {
    if (trip == null) {
        NoResults()
        return
    }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            stringResource(R.string.trip, trip.start, trip.destination),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Goal.entries.forEach { GoalButton(it, it == trip.goal, { onGoal(it) }, Modifier.weight(1f)) }
        }
        val map = Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(24.dp))
        if (demonstration) SketchMap(trip, map) else GoogleTripMap(null, trip, map)
        val route = trip.route
        if (route == null) {
            Text(stringResource(R.string.unavailable), color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Details(route)
        }
    }
}

@Composable
private fun NoResults() {
    Column(
        Modifier.fillMaxSize().padding(40.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painterResource(R.drawable.ic_route),
            contentDescription = null,
            Modifier.size(56.dp),
            MaterialTheme.colorScheme.primary,
        )
        Text(
            stringResource(R.string.no_results),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Text(
            stringResource(R.string.no_results_hint),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun GoalButton(
    goal: Goal,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (icon, label, color) =
        when (goal) {
            Goal.FASTEST -> Triple(R.drawable.ic_time, R.string.fastest, Blue)
            Goal.CHEAPEST -> Triple(R.drawable.ic_money, R.string.cheapest, Orange)
            Goal.GREENEST -> Triple(R.drawable.ic_leaf, R.string.greenest, Green)
        }
    val shape = RoundedCornerShape(20.dp)
    Surface(
        shape = shape,
        color = if (selected) color else MaterialTheme.colorScheme.surfaceContainer,
        contentColor = if (selected) Color.Black else color,
        border = BorderStroke(1.dp, color.copy(alpha = if (selected) 1f else 0.4f)),
        modifier = modifier.clip(shape).selectable(selected, role = Role.Tab, onClick = onClick),
    ) {
        Column(
            Modifier.padding(vertical = 14.dp, horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(painterResource(icon), contentDescription = null, Modifier.size(28.dp))
            Text(
                stringResource(label),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun Details(route: Route) {
    val transport =
        when (route.mode) {
            Mode.DRIVING -> R.string.driving
            Mode.TRANSIT -> R.string.transit
            Mode.WALKING -> R.string.walking
            Mode.BICYCLING -> R.string.bicycling
        }
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row {
                Detail(R.string.time, durationLabel(route.duration), Modifier.weight(1f))
                Detail(R.string.distance, distanceLabel(route.meters), Modifier.weight(1f))
            }
            Row {
                Detail(R.string.price, priceLabel(route.cents), Modifier.weight(1f))
                Detail(R.string.transport, stringResource(transport), Modifier.weight(1f))
            }
        }
    }
}

/** Read aloud as one piece: the name and the value. */
@Composable
private fun Detail(
    name: Int,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier.semantics(mergeDescendants = true) {}) {
        Text(
            stringResource(name),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}
