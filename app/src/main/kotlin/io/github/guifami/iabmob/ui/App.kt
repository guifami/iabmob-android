package io.github.guifami.iabmob.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.guifami.iabmob.R
import io.github.guifami.iabmob.account.AccountViewModel
import io.github.guifami.iabmob.account.Session
import io.github.guifami.iabmob.trip.Tab
import io.github.guifami.iabmob.trip.TripViewModel

@Composable
fun App(
    account: AccountViewModel,
    trip: TripViewModel,
    demonstration: Boolean,
) {
    val session by account.session.collectAsStateWithLifecycle()
    IabMobTheme {
        Surface(Modifier.fillMaxSize()) {
            when (session) {
                Session.OPENING -> {}

                Session.LOGGED_OUT -> {
                    val form by account.form.collectAsStateWithLifecycle()
                    AccountScreen(form, account.password, account::email, account::submit, account::switch)
                }

                Session.LOGGED_IN -> {
                    Home(
                        trip = trip,
                        demonstration = demonstration,
                        onLogOut = {
                            account.logOut()
                            trip.forget()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun Home(
    trip: TripViewModel,
    demonstration: Boolean,
    onLogOut: () -> Unit,
) {
    val state by trip.state.collectAsStateWithLifecycle()
    BackHandler(enabled = state.tab == Tab.RESULTS) { trip.tab(Tab.ROUTES) }
    Scaffold(
        topBar = { TopBar(demonstration, onLogOut) },
        bottomBar = { Tabs(state.tab, trip::tab) },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (state.tab) {
                Tab.ROUTES -> {
                    RoutesScreen(
                        state = state,
                        demonstration = demonstration,
                        onStart = trip::start,
                        onDestination = trip::destination,
                        onCalculate = trip::calculate,
                        onMyLocation = trip::goToMyLocation,
                    )
                }

                Tab.RESULTS -> {
                    ResultsScreen(state.trip, demonstration, trip::goal)
                }
            }
        }
    }
}

@Composable
private fun TopBar(
    demonstration: Boolean,
    onLogOut: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(start = 16.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Image(painterResource(R.drawable.ic_launcher_foreground), contentDescription = null, Modifier.size(44.dp))
        Text(
            stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        if (demonstration) {
            Text(
                stringResource(R.string.demonstration),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.weight(1f))
        TextButton(onClick = onLogOut) { Text(stringResource(R.string.log_out)) }
    }
}

@Composable
private fun Tabs(
    selected: Tab,
    onSelect: (Tab) -> Unit,
) {
    NavigationBar {
        Tab.entries.forEach { tab ->
            val (icon, label) =
                when (tab) {
                    Tab.ROUTES -> R.drawable.ic_map to R.string.tab_routes
                    Tab.RESULTS -> R.drawable.ic_route to R.string.tab_results
                }
            NavigationBarItem(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                icon = { Icon(painterResource(icon), contentDescription = null) },
                label = { Text(stringResource(label)) },
                colors = NavigationBarItemDefaults.colors(selectedTextColor = MaterialTheme.colorScheme.primary),
            )
        }
    }
}
