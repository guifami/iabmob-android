package io.github.guifami.iabmob.device

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import io.github.guifami.iabmob.route.Point
import io.github.guifami.iabmob.trip.PlaceFinder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Finds the places with the search that comes with Android. */
class DevicePlaces(
    context: Context,
) : PlaceFinder {
    private val geocoder = Geocoder(context, Locale.getDefault())

    override suspend fun find(name: String): Point? =
        search(name).firstOrNull()?.let { Point(it.latitude, it.longitude) }

    private suspend fun search(name: String): List<Address> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { continuation ->
                geocoder.getFromLocationName(
                    name,
                    1,
                    object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: List<Address>) = continuation.resume(addresses)

                        override fun onError(message: String?) = continuation.resumeWithException(IOException(message))
                    },
                )
            }
        } else {
            withContext(Dispatchers.IO) {
                @Suppress("DEPRECATION")
                geocoder.getFromLocationName(name, 1).orEmpty()
            }
        }
}
