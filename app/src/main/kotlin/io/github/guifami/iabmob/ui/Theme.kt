package io.github.guifami.iabmob.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Gold = Color(0xFFFFD700)
val Blue = Color(0xFF33B5E5)
val Green = Color(0xFF99CC00)
val Orange = Color(0xFFFFBB33)

private val Coal = Color(0xFF292726)
private val Ash = Color(0xFF3A3735)
private val Paper = Color(0xFFF5F2EC)
private val Sand = Color(0xFFBDB6AA)

private val COLORS =
    darkColorScheme(
        primary = Gold,
        onPrimary = Coal,
        secondaryContainer = Gold,
        onSecondaryContainer = Coal,
        background = Coal,
        onBackground = Paper,
        surface = Coal,
        onSurface = Paper,
        onSurfaceVariant = Sand,
        surfaceContainer = Ash,
        surfaceContainerHighest = Ash,
        outline = Color(0xFFB69B38),
        error = Color(0xFFFF8A7A),
    )

@Composable
fun IabMobTheme(content: @Composable () -> Unit) = MaterialTheme(colorScheme = COLORS, content = content)
