package org.example.truescore.ui.leaderboard

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.truescore.data.model.UserStats
import org.example.truescore.ui.theme.Spacing
import org.example.truescore.ui.theme.SpecificSpacing

/**
 * Displays a single item in the leaderboard list, representing a user's rank and performance.
 *
 * This Composable shows the user's email (trimmed before the '@'), their current rank
 * (using medals for top 3), and a summary of winning bets over total matches.
 *
 * @param user The [UserStats] object containing user ranking data.
 * @param rank The ranking position of the user in the leaderboard (1-based index).
 */

@Composable
fun LeaderboardItem(user: UserStats, rank: Int) {
    val medal = when (rank) {
        1 -> "🥇"
        2 -> "🥈"
        3 -> "🥉"
        else -> "$rank."
    }

    Card(
        shape = RoundedCornerShape(Spacing.medium),
        elevation = CardDefaults.cardElevation(Spacing.small),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.small)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.medium, vertical = SpecificSpacing.smallMedium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = medal,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(end = SpecificSpacing.smallMedium)
                )

                Text(
                    text = user.userEmail.substringBefore("@"),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text(
                text = "${user.winningBets} / ${user.totalMatchesBet}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }

    Spacer(modifier = Modifier.padding(8.dp))
}

