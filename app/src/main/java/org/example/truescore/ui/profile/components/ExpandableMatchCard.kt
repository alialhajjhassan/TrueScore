package org.example.truescore.ui.profile.components


import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import org.example.truescore.R
import org.example.truescore.data.model.BetOption
import org.example.truescore.ui.profile.model.MatchPrediction
import org.example.truescore.ui.theme.LocalExtendedColors
import org.example.truescore.ui.theme.Spacing
import kotlin.collections.forEach
import kotlin.collections.getOrNull
import kotlin.collections.sortedBy
import kotlin.let
import kotlin.text.split
import kotlin.text.toIntOrNull
import kotlin.to
import java.util.Locale

/**
 * Composable that displays an expandable card containing information about a league and
 * the list of scheduled matches ordered by time.
 *
 * The card shows the league name and, when expanded, the list of matches with:
 * - match time and status,
 * - name and logo of the teams (home and away),
 * - final score if the match has ended ("FT"),
 * - icon indicating whether the prediction is correct or incorrect,
 * - label with the selected prediction (1, 2, or X).
 *
 * @param leagueName The name of the sports league.
 * @param matches List of [MatchPrediction] containing match information and predictions.
 */
@Composable
fun ExpandableMatchCard(
    leagueName: String,
    matches: List<MatchPrediction>,
) {
    var expanded by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f)
    val extendedColors = LocalExtendedColors.current

    val sortedMatches = matches.sortedBy { match ->
        val parts = match.time.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
        hour * 60 + minute
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 5.dp, shape = RoundedCornerShape(8.dp))
            .animateContentSize()
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(4.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = leagueName,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Espandi",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier
                        .rotate(rotation)
                        .size(24.dp)
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(20.dp))
                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 200.dp)
                ) {
                    items(sortedMatches) { match ->
                        match.selected
                        val homeTeam = match.homeTeam
                        val awayTeam = match.awayTeam

                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            Column {
                                Text(text = match.time, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    text = match.match.status,
                                    modifier = Modifier.align(Alignment.CenterHorizontally),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(48.dp)
                                    .background(MaterialTheme.colorScheme.onSurfaceVariant)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            // Team names (LEFT COLUMN)
                            Column(modifier = Modifier.weight(1f)) {
                                Row {
                                    Image(
                                        painter = rememberAsyncImagePainter(model = match.logoHome),
                                        contentDescription = match.homeTeam,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(Spacing.small))
                                    Text(
                                        text = homeTeam,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(modifier = Modifier.height(Spacing.extraSmall))
                                Row {
                                    Image(
                                        painter = rememberAsyncImagePainter(model = match.logoAway),
                                        contentDescription = match.homeTeam,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(Spacing.small))
                                    Text(
                                        text = awayTeam,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            // Scores column (FIXED 15.dp before icon)
                            if (match.match.status == "FT") {
                                Spacer(modifier = Modifier.width(15.dp))
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .padding(end = Spacing.extraSmall)
                                        .align(Alignment.CenterVertically)
                                ) {
                                    Text(
                                        text = match.match.scoreHome,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = match.match.scoreAway,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.width(15.dp))
                            }

                            // ✓ or ✗ icon
                            if (match.match.result != null) {
                                val correct = when (match.match.result) {
                                    "ONE" -> match.selected == BetOption.ONE
                                    "TWO" -> match.selected == BetOption.TWO
                                    "X" -> match.selected == BetOption.X
                                    else -> null
                                }

                                correct?.let { isCorrect ->
                                    val icon =
                                        if (isCorrect) Icons.Default.Check else Icons.Default.Close
                                    val iconTint =
                                        if (isCorrect) extendedColors.success else extendedColors.warning

                                    Icon(
                                        imageVector = icon,
                                        contentDescription = if (isCorrect) "Corretta" else "Errata",
                                        modifier = Modifier
                                            .size(20.dp)
                                            .align(Alignment.CenterVertically),
                                        tint = iconTint
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(48.dp)
                                    .background(MaterialTheme.colorScheme.onSurfaceVariant)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            // Prediction label
                            val predictionLabel = when (match.selected) {
                                BetOption.ONE -> "1"
                                BetOption.TWO -> "2"
                                BetOption.X -> "X"
                                else -> null
                            }

                            predictionLabel?.let { label ->
                                Text(
                                    text = label,
                                    modifier = Modifier
                                        .align(Alignment.CenterVertically)
                                        .padding(start = 8.dp),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                    }
                }


            }
        }
    }
}

