package org.example.truescore.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.example.truescore.R
import org.example.truescore.data.model.BetOption
import org.example.truescore.data.model.BetSelection

@Composable
fun SchedaDialog(
    selections: List<BetSelection>,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val groupedByLeague = selections.groupBy { it.league }
    val context = LocalContext.current

    /*AlertDialog(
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
    )*/

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = onConfirm, enabled = selections.isNotEmpty()) {
                Text(context.getString(R.string.confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(context.getString(R.string.close))
            }
        },
        title = { context.getString(R.string.dialog_title_your_bets) },
        text = {
            // snapshot your map as a list of entries (so Compose won't re-evaluate the map on every recomposition)
            val leagueEntries = remember(groupedByLeague) {
                groupedByLeague.entries.toList()
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Each entry is a Map.Entry<League, List<BetSelection>>
                items (
                    items = leagueEntries,
                    key = { it.key.id }          // use league.id as a stable key
                ) { entry ->
                    val league = entry.key
                    val bets = entry.value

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
                                        .padding(vertical = 6.dp, horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                    ) {
                                        Text(
                                            text = context.getString(R.string.match_vs_format, bet.homeTeam, bet.awayTeam),
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = context.getString(R.string.match_datetime_format, bet.date, bet.time),
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                    }

                                    Spacer(Modifier.width(12.dp))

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

