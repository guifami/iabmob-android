package io.github.guifami.iabmob.route

private const val PRECISION = 1e5
private const val FIRST_CHARACTER = 63
private const val BITS_PER_CHARACTER = 5
private const val VALUE_MASK = 0x1f
private const val CONTINUES = 0x20

/**
 * Reads the compact text that Google uses for paths, where each point is the distance from the previous one.
 *
 * See https://developers.google.com/maps/documentation/utilities/polylinealgorithm
 */
fun decodePolyline(encoded: String): List<Point> {
    var index = 0

    fun nextDelta(): Int {
        var value = 0
        var shift = 0
        do {
            val bits = encoded[index++].code - FIRST_CHARACTER
            value = value or ((bits and VALUE_MASK) shl shift)
            shift += BITS_PER_CHARACTER
        } while (bits >= CONTINUES)
        return if (value and 1 == 0) value shr 1 else (value shr 1).inv()
    }

    var latitude = 0
    var longitude = 0
    return buildList {
        while (index < encoded.length) {
            latitude += nextDelta()
            longitude += nextDelta()
            add(Point(latitude / PRECISION, longitude / PRECISION))
        }
    }
}
