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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.truescore.R
import org.example.truescore.ui.profile.model.Match
import kotlin.collections.forEach
import kotlin.collections.getOrNull
import kotlin.collections.sortedBy
import kotlin.let
import kotlin.text.split
import kotlin.text.toIntOrNull
import kotlin.to


@Composable
fun ExpandableMatchCard(
    leagueLogo: Int,
    leagueName: String,
    matches: List<Match>,
) {
    var expanded by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f)
    var selectedMatch by remember { mutableStateOf<Match?>(null) }


    val teamNames = mapOf(
        "milan" to "AC Milan",
        "inter" to "Inter",
        "juve" to "Juventus",
        "napoli" to "Napoli"
        // aggiungi tutte quelle necessarie
    )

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
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(4.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = leagueLogo),
                    contentDescription = "Logo lega",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(18.dp))

                Text(
                    text = leagueName,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Black,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Espandi",
                    tint = Color.Gray,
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
                        val homeTeam = teamNames[match.homeTeamId] ?: match.homeTeamId
                        val awayTeam = teamNames[match.awayTeamId] ?: match.awayTeamId

                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            Column {
                                Text(text = match.time, color = Color.Black)
                                Text(
                                    text = "-",
                                    modifier = Modifier.align(Alignment.CenterHorizontally),
                                    color = Color.Black
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(48.dp)
                                    .background(Color.Gray)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = homeTeam, color = Color.Black)
                                Text(text = awayTeam, color = Color.Black)
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(48.dp)
                                    .background(Color.Gray)
                            )

                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                painter = painterResource(id = R.drawable.betclick),
                                contentDescription = "Preferito",
                                tint = Color.Unspecified,
                                modifier = Modifier
                                    .size(24.dp)
                                    .align(Alignment.CenterVertically)
                                    .clickable {
                                        selectedMatch = match
                                    }
                            )
                        }
                    }
                }

                selectedMatch?.let { selectedmatch ->
                    BetDialog(
                        selectedmatch = selectedmatch,
                        teamNames = teamNames,
                        onDismiss = { selectedMatch = null },
                        onConfirm = { selected ->
                            selectedMatch = null
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BetDialog(
    selectedmatch: Match,
    teamNames: Map<String, String>,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var selected by remember { mutableStateOf<String?>(null) }

    val homeTeam = teamNames[selectedmatch.homeTeamId] ?: selectedmatch.homeTeamId
    val awayTeam = teamNames[selectedmatch.awayTeamId] ?: selectedmatch.awayTeamId

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Row {
                TextButton(onClick = onDismiss) { Text("Annulla") }
                TextButton(
                    onClick = { selected?.let { onConfirm(it) } },
                    enabled = selected != null
                ) {
                    Text("Conferma")
                }
            }
        },
        title = {
            Text(text = "Scegli il vincitore", style = MaterialTheme.typography.titleMedium)
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$homeTeam vs $awayTeam", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("1" to homeTeam, "X" to "Pareggio", "2" to awayTeam).forEach { (symbol, label) ->
                        val isSelected = selected == symbol
                        val bgColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray

                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .weight(1f)
                                .background(bgColor, RoundedCornerShape(8.dp))
                                .clickable { selected = symbol }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = symbol, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        shape = RoundedCornerShape(16.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}
