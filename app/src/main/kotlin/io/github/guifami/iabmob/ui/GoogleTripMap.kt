package io.github.guifami.iabmob.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.Dot
import com.google.android.gms.maps.model.Gap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import io.github.guifami.iabmob.R
import io.github.guifami.iabmob.route.Point
import io.github.guifami.iabmob.route.Route
import io.github.guifami.iabmob.trip.Trip

private val BRAZIL = CameraPosition.fromLatLngZoom(LatLng(-14.2, -51.9), 3.5f)
private const val STREET_ZOOM = 15f

@Composable
fun GoogleTripMap(
    here: Point?,
    trip: Trip?,
    modifier: Modifier = Modifier,
) {
    val camera = rememberCameraPositionState { position = BRAZIL }
    val margin = with(LocalDensity.current) { 48.dp.roundToPx() }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(loaded, here) {
        if (loaded && here != null) camera.animate(CameraUpdateFactory.newLatLngZoom(here.toLatLng(), STREET_ZOOM))
    }
    LaunchedEffect(loaded, trip?.route) {
        if (loaded && trip != null) camera.animate(CameraUpdateFactory.newLatLngBounds(trip.bounds(), margin))
    }

    GoogleMap(
        modifier = modifier,
        cameraPositionState = camera,
        contentDescription = stringResource(R.string.map),
        onMapLoaded = { loaded = true },
    ) {
        here?.let { Marker(rememberUpdatedMarkerState(it.toLatLng()), title = stringResource(R.string.you_are_here)) }
        trip?.let {
            Marker(rememberUpdatedMarkerState(it.from.toLatLng()), title = it.start)
            Marker(rememberUpdatedMarkerState(it.to.toLatLng()), title = it.destination)
            it.route?.let { route -> Path(route) }
        }
    }
}

@Composable
private fun Path(route: Route) {
    val width = with(LocalDensity.current) { 5.dp.toPx() }
    route.styled().forEach { (step, style) ->
        Polyline(
            points = step.path.map { it.toLatLng() },
            color = style.color,
            pattern = if (style.dotted) listOf(Dot(), Gap(width * 1.5f)) else null,
            width = width,
        )
    }
}

private fun Point.toLatLng() = LatLng(latitude, longitude)

private fun Trip.bounds(): LatLngBounds =
    LatLngBounds
        .builder()
        .include(from.toLatLng())
        .include(to.toLatLng())
        .apply { route?.steps?.forEach { step -> step.path.forEach { include(it.toLatLng()) } } }
        .build()
