package com.docknd.mediashrink.ui.theme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
private val DarkColors = darkColorScheme(primary=Orange, secondary=SoftOrange, background=Navy, surface=Panel, onPrimary=Navy, onBackground=Pale, onSurface=Pale)
private val LightColors = lightColorScheme(primary=Orange, secondary=SoftOrange, background=LightBackground, surface=LightSurface, onPrimary=Navy, onBackground=Navy, onSurface=Navy)
@Composable fun MediaShrinkTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme=if (isSystemInDarkTheme()) DarkColors else LightColors, content=content)
}
