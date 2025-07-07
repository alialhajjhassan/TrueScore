package org.example.truescore.ui.components


import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Leaderboard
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import org.example.truescore.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Barra superiore principale dell'app con titolo, icone azioni e opzione calendario.
 *
 * @param onDateSelected Callback chiamata alla selezione di una data dal calendario.
 * @param onLeaderboardClick Callback chiamata al click sull'icona leaderboard.
 * @param showCalendarIcon Indica se mostrare o meno l'icona del calendario.
 * @param onLogoutClick Callback chiamata al click sull'icona di logout (default vuoto).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    onDateSelected: (LocalDate) -> Unit,
    onLeaderboardClick: () -> Unit,
    showCalendarIcon: Boolean = false,
    onLogoutClick: () -> Unit = {}
) {
    val showCalendarDialog = remember { mutableStateOf(false) }
    val context = LocalContext.current
    val datePickerState = rememberDatePickerState()


    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.app_name), // "TrueScore" da strings.xml
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        actions = {
            TopBarIcon(Icons.Default.Leaderboard, stringResource(R.string.classified), onLeaderboardClick)

            if (showCalendarIcon) {
                TopBarIcon(Icons.Default.DateRange, stringResource(R.string.calendar)) {
                    showCalendarDialog.value = true
                }
            }
            //TopBarIcon(Icons.Default.Search, stringResource(R.string.search), onSearchClick)
            TopBarIcon(Icons.AutoMirrored.Filled.Logout, context.getString(R.string.logout), onLogoutClick)

        }
    )

    if (showCalendarDialog.value) {
        DatePickerModal(
            datePickerState = datePickerState,
            onDismiss = {
                showCalendarDialog.value = false
                datePickerState.selectedDateMillis?.let { millis ->
                    val localDate = Instant.ofEpochMilli(millis)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                    onDateSelected(localDate)
                }
            }
        )
    }
}

/**
 * Icona singola da utilizzare nella TopBar.
 *
 * @param icon Icona da mostrare.
 * @param contentDesc Descrizione per accessibilità.
 * @param onClick Callback chiamata al click sull'icona.
 */
@Composable
fun TopBarIcon(icon: ImageVector, contentDesc: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            icon,
            contentDescription = contentDesc,
            tint = MaterialTheme.colorScheme.onPrimary
        )
    }
}

/**
 * Barra superiore alternativa con titolo personalizzato, icona di navigazione e azioni.
 *
 * @param onDateSelected Callback chiamata alla selezione di una data dal calendario.
 * @param onLeaderboardClick Callback chiamata al click sull'icona leaderboard.
 * @param title Titolo da mostrare nella barra.
 * @param onBackClick Callback chiamata al click sull'icona di navigazione indietro.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarPrediction(
    onDateSelected: (LocalDate) -> Unit,
    onLeaderboardClick: () -> Unit,
    title: String,
    onBackClick: () -> Unit
) {
    val showCalendarDialog = rememberSaveable  { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    val context = LocalContext.current
    TopAppBar(
        title = {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.titleLarge
            )
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = context.getString(R.string.back),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        },
        actions = {
            TopBarIcon(
                icon = Icons.Default.Leaderboard,
                contentDesc = LocalContext.current.getString(R.string.classified),
                onLeaderboardClick
            )
            TopBarIcon(
                icon = Icons.Default.DateRange,
                contentDesc = context.getString(R.string.calendar),
                onClick = { showCalendarDialog.value = true }
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    )
    if (showCalendarDialog.value) {
        DatePickerModal(
            datePickerState = datePickerState,
            onDismiss = {
                showCalendarDialog.value = false
                datePickerState.selectedDateMillis?.let { millis ->
                    val localDate = Instant.ofEpochMilli(millis)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                    onDateSelected(localDate)
                }
            }
        )
    }
}

