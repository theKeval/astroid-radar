package com.astroidradar

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.astroidradar.ui.AsteroidRadarNavHost
import com.astroidradar.ui.theme.AsteroidRadarTheme
import com.astroidradar.ui.theme.SpaceBlack

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        setContent {
            AsteroidRadarTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = SpaceBlack,
                ) {
                    AsteroidRadarNavHost()
                }
            }
        }
    }
}
