package com.rftoolkit.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.rftoolkit.ui.theme.RfColors
import com.rftoolkit.ui.theme.RfTokens
import kotlinx.coroutines.delay

@Composable
fun LedIndicators(
    isRxActive: Boolean = false,
    isTxActive: Boolean = false,
    txMode: TxMode = TxMode.AMBER,
    modifier: Modifier = Modifier
) {
    var rxLedOn by remember { mutableStateOf(true) }
    var txLedOn by remember { mutableStateOf(true) }

    // RX blink (500ms toggle)
    LaunchedEffect(isRxActive) {
        if (isRxActive) {
            while (true) {
                rxLedOn = !rxLedOn
                delay(500)
            }
        } else {
            rxLedOn = false
        }
    }

    // TX blink
    LaunchedEffect(isTxActive, txMode) {
        if (isTxActive) {
            val interval = when (txMode) {
                TxMode.AMBER -> 130L
                TxMode.BLUE -> 380L
            }
            while (true) {
                txLedOn = !txLedOn
                delay(interval)
            }
        } else {
            txLedOn = false
        }
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // PWR - always on
        Box(
            modifier = Modifier
                .size(RfTokens.ledSize)
                .clip(CircleShape)
                .background(RfColors.ledOn)
        )
        // RX
        Box(
            modifier = Modifier
                .size(RfTokens.ledSize)
                .clip(CircleShape)
                .background(
                    if (isRxActive && rxLedOn) RfColors.ledRxActive
                    else RfColors.ledOff
                )
        )
        // TX
        Box(
            modifier = Modifier
                .size(RfTokens.ledSize)
                .clip(CircleShape)
                .background(
                    if (isTxActive && txLedOn) {
                        when (txMode) {
                            TxMode.AMBER -> RfColors.ledTxActive
                            TxMode.BLUE -> RfColors.ledTxBlue
                        }
                    } else {
                        RfColors.ledOff
                    }
                )
        )
    }
}

enum class TxMode { AMBER, BLUE }
