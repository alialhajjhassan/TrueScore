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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import org.example.truescore.R
import org.example.truescore.ui.profile.components.ExpandableMatchCard
import org.example.truescore.ui.profile.viewModel.ProfileViewModel
import java.time.LocalDate


@Composable
fun PredictionScreenContent(
    navController: NavController,
    selectedDate: String,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(
            LocalContext.current.applicationContext as Application,
            "2"
        )
    )
) {

    val groupedPredictions by viewModel.groupedPredictions.collectAsState()

    val email = FirebaseAuth.getInstance().currentUser?.email ?: "";

    LaunchedEffect(selectedDate) {
        viewModel.loadGroupedPredictions(selectedDate, email)
    }

    if (groupedPredictions.isEmpty()) {
        Image(
            painter = androidx.compose.ui.res.painterResource(id = R.drawable.nomatchtoday), // <-- sostituisci con la tua immagine
            contentDescription = "No predictions",
            modifier = Modifier
                .fillMaxSize()
                .padding(75.dp)
                .background(MaterialTheme.colorScheme.background)
        )
    } else {
        LazyColumn(  modifier = Modifier
            .fillMaxSize()
            .padding(top = 20.dp, start = 12.dp, end = 12.dp)){
            groupedPredictions.forEach { group ->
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
