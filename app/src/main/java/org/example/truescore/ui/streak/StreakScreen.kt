package org.example.truescore.ui.streak

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
fun StreakScreen(current: Int, best: Int) {
    val fraction = (current.toFloat() / best.coerceAtLeast(1)).coerceIn(0f, 1f)
    Box(contentAlignment = Alignment.Center) {
        CircularProgressIndicator(progress = fraction, strokeWidth = 4.dp, modifier = Modifier.size(48.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$current", style = MaterialTheme.typography.bodySmall)
            Text("/ $best", style = MaterialTheme.typography.labelSmall)
        }
    }
}





