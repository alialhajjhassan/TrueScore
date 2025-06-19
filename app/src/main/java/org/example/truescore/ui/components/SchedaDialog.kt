package org.example.truescore.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.truescore.data.model.BetOption
import org.example.truescore.data.model.BetSelection

@Composable
fun SchedaDialog(
    selections: List<BetSelection>,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val groupedByLeague = selections.groupBy { it.league }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = onConfirm, enabled = selections.isNotEmpty()) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
        title = { Text("Your Bets") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                groupedByLeague.forEach { (league, bets) ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = league.name,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            bets.forEach { bet ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${bet.homeTeam} vs ${bet.awayTeam}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        bet.time,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    BetChip(bet.selected)
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
fun BetChip(option: BetOption) {
    val backgroundColor = when (option) {
        BetOption.ONE -> MaterialTheme.colorScheme.primaryContainer
        BetOption.X -> MaterialTheme.colorScheme.tertiaryContainer
        BetOption.TWO -> MaterialTheme.colorScheme.errorContainer
    }

    val textColor = when (option) {
        BetOption.ONE -> MaterialTheme.colorScheme.primary
        BetOption.X -> MaterialTheme.colorScheme.tertiary
        BetOption.TWO -> MaterialTheme.colorScheme.error
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = backgroundColor,
        tonalElevation = 2.dp,
        modifier = Modifier.padding(start = 8.dp)
    ) {
        Text(
            text = option.name,
            color = textColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

