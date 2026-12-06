package com.docknd.mediashrink

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import com.docknd.mediashrink.ui.MainScreen
import com.docknd.mediashrink.ui.theme.MediaShrinkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MediaShrinkTheme { Surface { MainScreen() } } }
    }
}
