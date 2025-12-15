package arias.devnomadenatif.barbariangame.ui.screens.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
fun StatRow(
    label: String,
    value: Int,
    canIncrement: Boolean,
    canDecrement: Boolean,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f))

        Text(value.toString(), modifier = Modifier.width(32.dp))

        Spacer(modifier = Modifier.width(8.dp))

        Button(
            onClick = onDecrement,
            enabled = canDecrement,
            modifier = Modifier.size(36.dp),
            contentPadding = PaddingValues(0.dp)
        ) { Text("-") }

        Spacer(modifier = Modifier.width(4.dp))

        Button(
            onClick = onIncrement,
            enabled = canIncrement,
            modifier = Modifier.size(36.dp),
            contentPadding = PaddingValues(0.dp)
        ) { Text("+") }
    }
}
