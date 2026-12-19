package io.github.guifami.iabmob

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.guifami.iabmob.account.AccountViewModel
import io.github.guifami.iabmob.trip.Demonstration
import io.github.guifami.iabmob.trip.TripState
import io.github.guifami.iabmob.trip.TripViewModel
import io.github.guifami.iabmob.ui.App

class MainActivity : ComponentActivity() {
    private val app get() = application as IabMobApplication

    private val account: AccountViewModel by viewModels {
        viewModelFactory { initializer { AccountViewModel(app.accounts) } }
    }

    private val trip: TripViewModel by viewModels {
        val initial =
            if (app.demonstration) TripState(Demonstration.START, Demonstration.DESTINATION) else TripState()
        viewModelFactory { initializer { TripViewModel(app.places, app.routes, app.locator, initial) } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Light icons over the dark background of the app, whatever the theme of the device.
        val bars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(bars, bars)
        setContent { App(account, trip, app.demonstration) }
    }
}
