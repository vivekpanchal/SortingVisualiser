package com.vivek.sortingvisualiser.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vivek.sortingvisualiser.presentation.ui.theme.SortingVisualizerTheme
import kotlin.math.roundToInt

// Tighter than the Material default so three icon buttons fit side by side on a 360dp phone
private val ButtonPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)

@Composable
fun ControlPanel(
    isRunning: Boolean,
    isPaused: Boolean,
    isComplete: Boolean,
    arraySize: Int,
    speed: Float,
    onStart: () -> Unit,
    onPauseResume: () -> Unit,
    onReset: () -> Unit,
    onShuffle: () -> Unit,
    onArraySizeChange: (Int) -> Unit,
    onSpeedChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isRunning || isComplete) {
                Button(
                    onClick = onStart,
                    enabled = !isComplete,
                    contentPadding = ButtonPadding,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Sort", maxLines = 1)
                }
            } else {
                Button(
                    onClick = onPauseResume,
                    contentPadding = ButtonPadding,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (isPaused) "Resume" else "Pause", maxLines = 1)
                }
            }

            OutlinedButton(
                onClick = onReset,
                contentPadding = ButtonPadding,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Reset", maxLines = 1)
            }

            OutlinedButton(
                onClick = onShuffle,
                enabled = !isRunning,
                contentPadding = ButtonPadding,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Shuffle, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Shuffle", maxLines = 1)
            }
        }

        SliderRow(
            label = "Size: $arraySize",
            value = arraySize.toFloat(),
            onValueChange = { onArraySizeChange(it.roundToInt()) },
            valueRange = 10f..80f,
            steps = 69,
            enabled = !isRunning
        )

        SliderRow(
            label = "Speed: ${speed.roundToInt()}",
            value = speed,
            onValueChange = onSpeedChange,
            valueRange = 1f..10f,
            steps = 8,
            enabled = true
        )
    }
}

@Composable
private fun SliderRow(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    enabled: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.width(80.dp)
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            enabled = enabled,
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview(showBackground = true, name = "Idle")
@Composable
private fun ControlPanelIdlePreview() {
    SortingVisualizerTheme(dynamicColor = false) {
        ControlPanel(
            isRunning = false,
            isPaused = false,
            isComplete = false,
            arraySize = 40,
            speed = 5f,
            onStart = {}, onPauseResume = {}, onReset = {}, onShuffle = {},
            onArraySizeChange = {}, onSpeedChange = {}
        )
    }
}

@Preview(showBackground = true, name = "Running")
@Composable
private fun ControlPanelRunningPreview() {
    SortingVisualizerTheme(dynamicColor = false) {
        ControlPanel(
            isRunning = true,
            isPaused = false,
            isComplete = false,
            arraySize = 40,
            speed = 7f,
            onStart = {}, onPauseResume = {}, onReset = {}, onShuffle = {},
            onArraySizeChange = {}, onSpeedChange = {}
        )
    }
}

@Preview(showBackground = true, name = "Paused")
@Composable
private fun ControlPanelPausedPreview() {
    SortingVisualizerTheme(dynamicColor = false) {
        ControlPanel(
            isRunning = true,
            isPaused = true,
            isComplete = false,
            arraySize = 40,
            speed = 7f,
            onStart = {}, onPauseResume = {}, onReset = {}, onShuffle = {},
            onArraySizeChange = {}, onSpeedChange = {}
        )
    }
}
