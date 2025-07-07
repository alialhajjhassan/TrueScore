package org.example.truescore.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.example.truescore.R
import org.example.truescore.data.model.BetOption
import org.example.truescore.data.model.BetSelection
import org.example.truescore.data.model.FullMatch


/**
 * Composable that displays detailed information about a single match, including team names, scores,
 * match time, status, and a row of betting options.
 *
 * - The team names are abbreviated if they exceed a certain length.
 * - Shows scores for home and away teams.
 * - Displays match time and status.
 * - Shows betting options with current selection and disables betting if a bet was already placed or if
 *   the match status is not open ("-").
 *
 * @param match The [FullMatch] object containing all data about the match.
 * @param selectedBet The currently selected [BetOption], if any.
 * @param onBetSelected Callback invoked when the user selects a bet option.
 * @param alreadyPlacedBets A list of [BetSelection] representing bets already placed by the user.
 * @param alwaysDisabled If true, disables betting options regardless of other conditions.
 */
@Composable
fun MatchCard(
    match: FullMatch,
    selectedBet: BetOption? = null,
    onBetSelected: (BetOption) -> Unit = {},
    alreadyPlacedBets: List<BetSelection>,
    alwaysDisabled: Boolean = false
) {
    val maxNameLength = 12
    val context = LocalContext.current
    val homeName = if (match.homeTeam.teamName.length > maxNameLength)
        match.homeTeam.abbreviatedName
    else match.homeTeam.teamName

    val awayName = if (match.awayTeam.teamName.length > maxNameLength)
        match.awayTeam.abbreviatedName
    else match.awayTeam.teamName

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            // Row with equally distributed names and "vs"
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left-aligned home team
                Box(modifier = Modifier.weight(1f)) {
                    Text(
                        text = homeName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        modifier = Modifier.align(Alignment.CenterStart)
                    )

                    Text(
                        text = match.match.scoreHome,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                }

                // Center-aligned "vs"
                Box(modifier = Modifier.weight(1f)) {
                    Text(
                        text = context.getString(R.string.match_vs),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                // Right-aligned away team
                Box(modifier = Modifier.weight(1f)) {
                    Text(
                        text = awayName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )

                    Text(
                        text = match.match.scoreAway,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        modifier = Modifier.align(Alignment.CenterStart)
                    )
                }
            }


            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = context.getString(R.string.match_time, match.match.time),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = context.getString(R.string.match_status, match.match.status),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(8.dp))

            val alreadyBet = alreadyPlacedBets.find { it.matchId == match.match.id }
            var selBet = selectedBet
            var enableBetButton = true
            if (selBet == null && alreadyBet != null) {
                selBet = alreadyBet.selected
                enableBetButton = false
            }

            if (alwaysDisabled || match.match.status != "-") {
                enableBetButton = false
            }

            MatchBetRow(
                matchId = match.match.id,
                selectedBet = selBet,
                onBetSelected = onBetSelected,
                enableBetButton = enableBetButton
            )
        }
    }
}
