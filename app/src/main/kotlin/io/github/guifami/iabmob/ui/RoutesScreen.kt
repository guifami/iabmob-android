package io.github.guifami.iabmob.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import io.github.guifami.iabmob.R
import io.github.guifami.iabmob.trip.TripState

@Composable
fun RoutesScreen(
    state: TripState,
    demonstration: Boolean,
    onStart: (String) -> Unit,
    onDestination: (String) -> Unit,
    onCalculate: () -> Unit,
    onMyLocation: () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        if (demonstration) {
            SketchMap(
                trip = null,
                Modifier.fillMaxSize(),
            )
        } else {
            GoogleTripMap(state.here, null, Modifier.fillMaxSize())
        }
        Surface(
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 12.dp,
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PlaceField(state.start, R.string.start, ImeAction.Next, demonstration, onStart, onCalculate)
                PlaceField(
                    state.destination,
                    R.string.destination,
                    ImeAction.Search,
                    demonstration,
                    onDestination,
                    onCalculate,
                )
                state.problem?.let { Problem(it.text) }
                Button(
                    onClick = onCalculate,
                    enabled = !state.searching,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) {
                    if (state.searching) {
                        CircularProgressIndicator(
                            Modifier.size(22.dp),
                            MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(stringResource(R.string.calculate), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        if (!demonstration) MyLocationButton(onMyLocation, Modifier.align(Alignment.BottomStart).padding(16.dp))
    }
}

@Composable
private fun PlaceField(
    value: String,
    label: Int,
    action: ImeAction,
    readOnly: Boolean,
    onChange: (String) -> Unit,
    onSearch: () -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(stringResource(label)) },
        readOnly = readOnly,
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = action),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Asks for the permission only when the person wants it. Android answers at once when it was already given. */
@Composable
private fun MyLocationButton(
    onMyLocation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val permission = rememberLauncherForActivityResult(RequestMultiplePermissions()) { onMyLocation() }
    FloatingActionButton(
        onClick = {
            permission.launch(
                arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION),
            )
        },
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary,
        modifier = modifier,
    ) {
        Icon(painterResource(R.drawable.ic_my_location), stringResource(R.string.my_location))
    }
}
