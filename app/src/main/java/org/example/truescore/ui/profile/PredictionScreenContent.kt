package org.example.truescore.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import org.example.truescore.R
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.components.LoadingSpinner
import org.example.truescore.ui.components.TopBarPrediction
import org.example.truescore.ui.leaderboard.LeaderboardDialog
import org.example.truescore.ui.prediction.PredictionViewModel
import org.example.truescore.ui.profile.components.ExpandableMatchCard
import org.example.truescore.ui.theme.Spacing
import org.example.truescore.ui.theme.SpecificSpacing
import java.time.LocalDate


/**
 * Composable that displays the predictions screen content.
 *
 * Shows an expandable card list of grouped match predictions by league for a selected date.
 * Provides a top bar with date selection, back navigation, and leaderboard access.
 * Handles loading, error, empty, and success states for match predictions.
 *
 * @param navController Navigation controller to handle navigation actions.
 * @param viewModel ViewModel providing grouped predictions and loading logic.
 */
@Composable
fun PredictionScreenContent(
    navController: NavController,
    viewModel: PredictionViewModel = hiltViewModel()
) {

    var showLeaderboard by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    val account = FirebaseAuth.getInstance().currentUser
    val email = account?.email ?: return
    val displayName = account.displayName ?: return
    val context = LocalContext.current

    // Reload predictions when selected date changes
    LaunchedEffect(selectedDate) {
        viewModel.loadGroupedPredictions(selectedDate.toString())
    }

    Scaffold(
        topBar = {
            TopBarPrediction(
                onDateSelected = {newDate -> selectedDate = newDate},
                title = context.getString(R.string.prediction_screen_title),
                onBackClick = { navController.popBackStack() },
                onLeaderboardClick = { showLeaderboard = true },
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        when (val groupedPredictions = viewModel.groupedPredictions.collectAsState().value) {
            is MatchUiState.Loading -> {
                LoadingSpinner()
            }

            is MatchUiState.Error -> {
                Text(
                    text = context.getString(R.string.error_with_message, groupedPredictions.message),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(innerPadding)

                )
            }

            is MatchUiState.Success -> {
                val res = groupedPredictions.data
                if (res.isEmpty()) {
                    Image(
                        painter = androidx.compose.ui.res.painterResource(id = R.drawable.nomatchtoday),
                        contentDescription = context.getString(R.string.no_predictions),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(SpecificSpacing.extraExtraLarge)
                            .background(MaterialTheme.colorScheme.background)
                            .padding(innerPadding)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(top = Spacing.medium, start = SpecificSpacing.smallMedium, end = SpecificSpacing.smallMedium)
                    ) {
                        res.forEach { group ->
                            item {
                                ExpandableMatchCard(
                                    leagueName = group.leagueName,
                                    matches = group.predictions
                                )
                                Spacer(modifier = Modifier.height(SpecificSpacing.smallMedium))
                            }
                        }
                    }
                }
            }
        }
    }
    if (showLeaderboard) {
        LeaderboardDialog(
            onDismiss = { showLeaderboard = false }
        )
    }
}
