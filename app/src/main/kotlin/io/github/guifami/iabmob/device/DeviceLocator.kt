package io.github.guifami.iabmob.device

import android.Manifest
import android.content.Context
import androidx.annotation.RequiresPermission
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import io.github.guifami.iabmob.route.Point
import io.github.guifami.iabmob.trip.Locator
import kotlinx.coroutines.tasks.await

class DeviceLocator(
    context: Context,
) : Locator {
    private val client = LocationServices.getFusedLocationProviderClient(context)

    /** The screen asks for the permission before calling it. */
    @RequiresPermission(anyOf = [Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION])
    override suspend fun current(): Point? =
        try {
            client
                .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                .await()
                ?.let { Point(it.latitude, it.longitude) }
        } catch (_: ApiException) {
            null
        } catch (_: SecurityException) {
            null
        }
}
