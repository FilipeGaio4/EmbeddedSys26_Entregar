package com.rftoolkit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.rftoolkit.ui.navigation.RfNavGraph
import com.rftoolkit.ui.theme.RfColors
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            androidx.compose.material3.Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .background(RfColors.screenBg)
                    .systemBarsPadding(),
                color = RfColors.screenBg
            ) {
                RfNavGraph(navController = navController)
            }
        }
    }
}
