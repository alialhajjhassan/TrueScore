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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import org.example.truescore.R
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.components.LoadingSpinner
import org.example.truescore.ui.components.TopBarPrediction
import org.example.truescore.ui.profile.components.ExpandableMatchCard
import org.example.truescore.ui.profile.viewModel.ProfileViewModel
import java.time.LocalDate


@Composable
fun PredictionScreenContent(
    navController: NavController
) {


    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    val email = FirebaseAuth.getInstance().currentUser?.email ?: "";

    val context = LocalContext.current

    val viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(
            context.applicationContext as Application,
            userId = "userId",
            email = email
        )
    )


    LaunchedEffect(selectedDate) {
        viewModel.loadGroupedPredictions(selectedDate.toString(), email)
    }


    Scaffold(
        topBar = {
            TopBarPrediction(
                onDateSelected = {newDate -> selectedDate = newDate},
                title = "Settings",
                onBackClick = { navController.popBackStack() }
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
                    text = "Error: ${groupedPredictions.message}",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(innerPadding)

                )
            }

            is MatchUiState.Success -> {
                val res = groupedPredictions.data
                if (res.isEmpty()) {
                    Image(
                        painter = androidx.compose.ui.res.painterResource(id = R.drawable.nomatchtoday),
                        contentDescription = "No predictions",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(75.dp)
                            .background(MaterialTheme.colorScheme.background)
                            .padding(innerPadding)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(top = 20.dp, start = 12.dp, end = 12.dp)
                    ) {
                        res.forEach { group ->
                            item {
                                ExpandableMatchCard(
                                    leagueLogo = R.drawable.seriec,
                                    leagueName = group.leagueName,
                                    matches = group.predictions
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
