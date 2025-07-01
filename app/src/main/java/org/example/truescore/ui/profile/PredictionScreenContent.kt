package org.example.truescore.ui.profile

import android.app.Application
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import org.example.truescore.R
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.components.LoadingSpinner
import org.example.truescore.ui.components.TopBarPrediction
import org.example.truescore.ui.leaderboard.LeaderboardDialog
import org.example.truescore.ui.profile.components.ExpandableMatchCard
import org.example.truescore.ui.profile.viewModel.ProfileViewModel
import org.example.truescore.ui.theme.Spacing
import java.time.LocalDate


@Composable
fun PredictionScreenContent(
    navController: NavController
) {

    var showLeaderboard by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    val account = FirebaseAuth.getInstance().currentUser
    val email = account?.email ?: return
    val displaName = account.displayName ?: return
    val context = LocalContext.current

    val viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(
            context.applicationContext as Application,
            userId = "userId",
            email = email,
            displayName = displaName
        )
    )


    LaunchedEffect(selectedDate) {
        viewModel.loadGroupedPredictions(selectedDate.toString(), email)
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
                            .padding(Spacing.extraExtraLarge)
                            .background(MaterialTheme.colorScheme.background)
                            .padding(innerPadding)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(top = Spacing.medium, start = Spacing.mediumPlus, end = Spacing.mediumPlus)
                    ) {
                        res.forEach { group ->
                            item {
                                ExpandableMatchCard(
                                    leagueLogo = R.drawable.seriec,
                                    leagueName = group.leagueName,
                                    matches = group.predictions
                                )
                                Spacer(modifier = Modifier.height(Spacing.mediumPlus))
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
