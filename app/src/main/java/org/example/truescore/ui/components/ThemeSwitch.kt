package org.example.truescore.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier


/**
 * Composable per uno Switch che permette di togglare il tema scuro/chiaro.
 *
 * @param isDarkTheme Stato corrente del tema: `true` se il tema scuro è attivo, `false` altrimenti.
 * @param onToggleTheme Callback chiamata quando l'utente cambia lo stato dello switch, per effettuare il toggle del tema.
 */
@Composable
fun ThemeSwitch(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    var checked by remember { mutableStateOf(false) }

    Switch(
        checked = isDarkTheme,
        onCheckedChange = {
            checked = it
            onToggleTheme()
        },
        thumbContent = if (checked) {
            {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(SwitchDefaults.IconSize),
                )
            }
        } else {
            null
        }
    )
}