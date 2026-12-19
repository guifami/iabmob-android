package io.github.guifami.iabmob.route

import java.util.Locale
import kotlin.time.Duration

private val BRAZIL = Locale.forLanguageTag("pt-BR")

fun durationLabel(duration: Duration): String {
    // Nobody plans a trip of zero minutes.
    val minutes = duration.inWholeMinutes.coerceAtLeast(1)
    return if (minutes < 60) "$minutes min" else "${minutes / 60} h ${minutes % 60} min"
}

fun distanceLabel(meters: Int): String =
    if (meters <
        1000
    ) {
        "$meters m"
    } else {
        String.format(BRAZIL, "%.1f km", meters / 1000.0)
    }

fun priceLabel(cents: Int): String = if (cents == 0) "Grátis" else String.format(BRAZIL, "R$ %,.2f", cents / 100.0)
