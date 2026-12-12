package com.example.skytrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.skytrack.navigation.SkyTrackNavigation
import com.example.skytrack.ui.theme.SkyTrackTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SkyTrackTheme {
                SkyTrackNavigation()
            }
        }
    }
}
