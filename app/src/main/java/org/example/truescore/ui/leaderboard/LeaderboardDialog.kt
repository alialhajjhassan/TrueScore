package org.example.truescore.ui.leaderboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.components.LoadingSpinner
import org.example.truescore.ui.theme.Spacing

@Composable
fun LeaderboardDialog(
    onDismiss: () -> Unit
) {
    val viewModel: LeaderboardViewModel = viewModel(factory = LeaderboardViewModelFactory())

    // Ensure leaderboard data is loaded only once after UI is ready
    LaunchedEffect(Unit) {
        viewModel.loadLeaderboard()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        title = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = Spacing.small),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Leaderboard", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
        },
        text = {
            when (val state = viewModel.rankings.collectAsState().value) {
                is MatchUiState.Loading -> {
                    LoadingSpinner()
                }

                is MatchUiState.Error -> {
                    Text(
                        text = "Error: ${state.message}",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                is MatchUiState.Success -> {
                    val topUsers = state.data
                    if (topUsers.isEmpty()) {
                        Text(
                            text = "No users ranked yet.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(Spacing.small),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            itemsIndexed(topUsers) { index, user ->
                                LeaderboardItem(user = user, rank = index + 1)
                            }
                        }
                    }
                }
            }
        }
    )
}
