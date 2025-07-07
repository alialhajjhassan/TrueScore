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

/**
 * Composable that displays a horizontal row of bet options (ONE, X, TWO) for a match.
 *
 * Each bet option is rendered as a clickable surface, highlighting the selected option.
 * When [showResult] is true, it highlights the correct bet option differently.
 *
 * @param matchId The identifier of the match for which bets are being selected.
 * @param selectedBet The currently selected [BetOption], or null if none is selected.
 * @param onBetSelected Callback invoked when a bet option is selected by the user.
 * @param showResult If true, the UI highlights the correct bet option based on [result] and disables selection.
 * @param result The actual result of the match, used to highlight the correct bet when [showResult] is true.
 * @param enableBetButton If false, disables user interaction with the bet options.
 */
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
                    else MaterialTheme.colorScheme.surfaceContainer
                }
                isCorrect -> MaterialTheme.colorScheme.tertiary // for now it won't be true at all since i don not pass the showResult and other props
                isSelected -> MaterialTheme.colorScheme.primary // this is for the already selected bet
                else -> MaterialTheme.colorScheme.surfaceVariant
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

