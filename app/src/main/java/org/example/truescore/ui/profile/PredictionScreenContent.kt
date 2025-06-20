package org.example.truescore.ui.profile

import android.app.Application
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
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


@Composable
fun PredictionScreenContent(
    navController: NavController,
    viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(
            LocalContext.current.applicationContext as Application,
            "2"
        )
    )
) {

    val groupedPredictions by viewModel.groupedPredictions.collectAsState()

    val email = FirebaseAuth.getInstance().currentUser?.email ?: "";

    LaunchedEffect(Unit) {
        viewModel.loadGroupedPredictions("2025-06-15", email)
    }


    LazyColumn {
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
