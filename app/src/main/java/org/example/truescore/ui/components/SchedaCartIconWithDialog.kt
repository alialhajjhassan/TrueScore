package org.example.truescore.ui.components


import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import org.example.truescore.data.model.BetSelection


@Composable
fun SchedaCartIconWithDialog(
    selections: List<BetSelection>,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        IconButton(onClick = { showDialog = true }) {
            BadgedBox(badge = {
                if (selections.isNotEmpty()) {
                    Badge { Text("${selections.size}") }
                }
            }) {
                Icon(Icons.Outlined.ShoppingCart, contentDescription = "Scheda")
            }
        }
    }

    if (showDialog) {
        SchedaDialog(
            selections = selections,
            onDismiss = { showDialog = false },
            onConfirm = {
                onConfirm()
                showDialog = false
            }
        )
    }
}
