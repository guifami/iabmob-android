package io.github.guifami.iabmob

import android.app.Application
import androidx.datastore.preferences.preferencesDataStore
import io.github.guifami.iabmob.account.Accounts
import io.github.guifami.iabmob.account.Passwords
import io.github.guifami.iabmob.device.DeviceLocator
import io.github.guifami.iabmob.device.DevicePlaces
import io.github.guifami.iabmob.route.GoogleRoutes
import io.github.guifami.iabmob.route.RouteFinder
import io.github.guifami.iabmob.trip.Demonstration
import io.github.guifami.iabmob.trip.Locator
import io.github.guifami.iabmob.trip.PlaceFinder
import okhttp3.OkHttpClient

/** Builds each piece once. Without a Google Maps key, the trip comes from the demonstration. */
class IabMobApplication : Application() {
    private val store by preferencesDataStore("accounts")

    val demonstration = BuildConfig.MAPS_API_KEY.isEmpty()

    val accounts by lazy { Accounts(store, Passwords()) }
    val places: PlaceFinder by lazy { if (demonstration) Demonstration else DevicePlaces(this) }
    val locator: Locator by lazy { if (demonstration) Demonstration else DeviceLocator(this) }
    val routes: RouteFinder by lazy {
        if (demonstration) Demonstration else GoogleRoutes(OkHttpClient(), BuildConfig.MAPS_API_KEY)
    }
}
