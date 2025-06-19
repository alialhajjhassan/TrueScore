package org.example.truescore.ui.components


import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import org.example.truescore.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarMain(
    onClick: (() -> Unit)? = null,
    //onDateSelected: (Long) -> Unit = {}, //TODO: da implementare quando la data selezionata viene gestita
    onLeaderboardClick: () -> Unit = {}
) {
    val showCalendarDialog = remember { mutableStateOf(false) }
    //val selectedDate = remember { mutableStateOf<Long?>(null) }

    val datePickerState = rememberDatePickerState()


    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.app_name), // "TrueScore" da strings.xml
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        actions = {
            TopBarIcon(Icons.Default.Leaderboard, stringResource(R.string.leaderboard), onLeaderboardClick)
            TopBarIcon(Icons.Default.DateRange, stringResource(R.string.calendar)) {
                showCalendarDialog.value = true
            }
          //  TopBarIcon(Icons.Default.Search, stringResource(R.string.search), onSearchClick)
        }
    )

    if (showCalendarDialog.value) {
        DatePickerModal(
            datePickerState = datePickerState,
            onDismiss = {
                showCalendarDialog.value = false }
        )
    }
}

@Composable
fun TopBarIcon(icon: ImageVector, contentDesc: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            icon,
            contentDescription = contentDesc,
            tint = Color.White
        )
    }
}




@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarPrediction(
    title: String,
    onBackClick: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.titleLarge
            )
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Indietro",
                    tint = Color.White
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    )
}

