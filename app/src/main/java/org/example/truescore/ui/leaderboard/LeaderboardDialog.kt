package org.example.truescore.ui.leaderboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.truescore.R
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.components.LoadingSpinner
import org.example.truescore.ui.theme.Spacing
import org.example.truescore.ui.theme.SpecificSpacing

/**
 * Displays a dialog containing the leaderboard with top user rankings.
 *
 * This Composable uses a [LeaderboardViewModel] provided by Hilt to load and observe leaderboard data.
 * The dialog includes a title, close button, and dynamically renders different UI states
 * based on loading, error, or success.
 *
 * @param onDismiss A callback invoked when the dialog should be dismissed.
 * @param viewModel The ViewModel that manages leaderboard state. It is provided by Hilt by default.
 */
@Composable
fun LeaderboardDialog(
    onDismiss: () -> Unit
    ,viewModel: LeaderboardViewModel = hiltViewModel()
) {
    val context= LocalContext.current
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
                Text(
                    context.getString(R.string.leaderboard),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription =  context.getString(R.string.close))
                }
            }
        },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(SpecificSpacing.gigantic)
                    .padding(vertical = Spacing.small),
                contentAlignment = Alignment.Center
            ) {
                when (val state = viewModel.rankings.collectAsState().value) {
                    is MatchUiState.Loading -> {
                        LoadingSpinner()
                    }

                    is MatchUiState.Error -> {
                        Text(
                            text = context.getString(R.string.error_message, state.message),
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    is MatchUiState.Success -> {
                        val topUsers = state.data
                        if (topUsers.isEmpty()) {
                            Text(
                                text = context.getString(R.string.no_user_ranked_yet),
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
        }
    )
}
