
package com.example.labmouse

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.Color

// LabMouse koyu tema renkleri
object LabMouseColors {
    val Background = Color(0xFF0B1426)
    val Card = Color(0xFF1A2A46)
    val Blue = Color(0xFF47C7F5)
    val Purple = Color(0xFFA78BFA)
    val Green = Color(0xFF4ADEAE)
    val Red = Color(0xFFFB7185)
    val Text = Color(0xFFF1F6FF)
    val SubText = Color(0xFFAABDD6)
}

private val LabMouseDarkColors = darkColorScheme(
    primary = LabMouseColors.Blue,
    onPrimary = Color(0xFF071A2B),

    primaryContainer = Color(0xFF123C57),
    onPrimaryContainer = Color(0xFFD1F3FF),

    secondary = LabMouseColors.Purple,
    onSecondary = Color(0xFF1C1032),

    background = LabMouseColors.Background,
    onBackground = LabMouseColors.Text,

    surface = LabMouseColors.Card,
    onSurface = LabMouseColors.Text,

    surfaceVariant = Color(0xFF243653),
    onSurfaceVariant = LabMouseColors.SubText,

    error = LabMouseColors.Red,
    onError = Color(0xFF330A13),

    outline = Color(0xFF526783)
)

@Composable
fun LabMouseTema(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LabMouseDarkColors
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = LabMouseDarkColors.background
        ) {
            content()
        }
    }
}
