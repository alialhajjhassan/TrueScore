package org.example.truescore.ui.profile

import android.app.Application
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import org.example.truescore.ui.profile.components.ExpandableMatchCard
import org.example.truescore.ui.profile.model.LeagueGroup
import org.example.truescore.ui.profile.viewModel.ProfileViewModel


@Composable
fun PredictionScreenContent(
    navController: NavController,
    viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(LocalContext.current.applicationContext as Application, "2")
    )
) {
    val leagueGroups = remember { mutableStateOf<List<LeagueGroup>>(emptyList()) }
    val context = LocalContext.current
    val account =  GoogleSignIn.getLastSignedInAccount(context)
    val userName = account?.email ?: "User"
    LaunchedEffect(Unit) {

        viewModel.loadMatchesGroupedByLeague("2025-06-15",userName) { result ->
            leagueGroups.value = result
        }
    }


    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        items(leagueGroups.value) { group ->
            ExpandableMatchCard(
                leagueLogo = group.leagueLogo,
                leagueName = group.leagueName,
                matches = group.matches
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
