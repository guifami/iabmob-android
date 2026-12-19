package io.github.guifami.iabmob.trip

import io.github.guifami.iabmob.route.Point

interface PlaceFinder {
    /** Null when nobody knows a place with this name. */
    suspend fun find(name: String): Point?
}

interface Locator {
    /** Null when the device does not know where it is, such as with the location turned off. */
    suspend fun current(): Point?
}
