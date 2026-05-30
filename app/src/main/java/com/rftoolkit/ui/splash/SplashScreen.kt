package com.rftoolkit.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.rftoolkit.ui.theme.RfColors
import com.rftoolkit.ui.theme.RfType
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onNavigateToMenu: () -> Unit
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2200, easing = LinearEasing)
        )
        delay(200)
        onNavigateToMenu()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RfColors.splashBg),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.Wifi,
                contentDescription = "Antenna",
                tint = Color(0xFF1E5A99),
                modifier = Modifier.size(34.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "RF TOOLKIT",
                style = RfType.screenTitle
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "433MHz Replay and Analysis",
                style = RfType.screenSub
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Progress bar
            Box(
                modifier = Modifier
                    .width(170.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF0E1E30))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress.value)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF3377AA))
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "ESP32-S3 | v1.0 | WiFi",
                style = RfType.metaText
            )
        }
    }
}
