package org.example.truescore.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.example.truescore.data.model.BetOption

@Composable
fun MatchBetRow(
    matchId: String,
    selectedBet: BetOption?,
    onBetSelected: (BetOption) -> Unit,
    showResult: Boolean = false,
    result: BetOption? = null,
    enableBetButton: Boolean = true
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        BetOption.entries.forEach { option ->
            val isSelected = option == selectedBet
            val isCorrect = showResult && result == option

            val backgroundColor = when {
                enableBetButton -> {
                    if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceBright
                }
                isCorrect -> MaterialTheme.colorScheme.tertiary // for now it won't be true at all since i don not pass the showResult and other props
                isSelected -> MaterialTheme.colorScheme.primary // this is for the already selected bet
                else -> Color.LightGray // the other ones are disabled
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = backgroundColor,
                tonalElevation = 2.dp,
                modifier = Modifier
                    .padding(4.dp)
                    .clickable(enabled = enableBetButton) {
                        if (!showResult) onBetSelected(option)
                    }
            ) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = option.name,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

