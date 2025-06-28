package org.example.truescore.ui.components


import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import org.example.truescore.R
import org.example.truescore.data.model.BetSelection
import org.example.truescore.ui.theme.spacing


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

//@Composable
//fun SchedaCartFab(
//    selections: List<BetSelection>,
//    onConfirm: () -> Unit,
//    modifier: Modifier = Modifier
//) {
//    var showDialog by remember { mutableStateOf(false) }
//
//    Box(
//        modifier = modifier
//            .fillMaxSize()
//            .padding(16.dp),
//        contentAlignment = Alignment.BottomEnd
//    ) {
//        FloatingActionButton(
//            onClick = { showDialog = true },
//            containerColor = MaterialTheme.colorScheme.primary,
//            contentColor = MaterialTheme.colorScheme.onPrimary
//        ) {
//            BadgedBox(badge = {
//                if (selections.isNotEmpty()) {
//                    Badge {
//                        Text(selections.size.toString())
//                    }
//                }
//            }) {
//                Icon(Icons.Outlined.ShoppingCart, contentDescription = "Scheda")
//            }
//        }
//    }
//
//    if (showDialog) {
//        SchedaDialog(
//            selections = selections,
//            onDismiss = { showDialog = false },
//            onConfirm = {
//                onConfirm()
//                showDialog = false
//            }
//        )
//    }
//}

@Composable
fun SchedaCartFab(
    selections: List<BetSelection>,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }

    val cartScale = remember { Animatable(1f) }
    val previousSize = remember { mutableStateOf(selections.size) }

    // Bounce effect on size change
    LaunchedEffect(selections.size) {
        if (selections.size > previousSize.value) {
            cartScale.animateTo(
                targetValue = 1.3f,
                animationSpec = tween(durationMillis = 150, easing = LinearOutSlowInEasing)
            )
            cartScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 150, easing = FastOutLinearInEasing)
            )
        }
        previousSize.value = selections.size
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(spacing.medium),
        contentAlignment = Alignment.BottomEnd
    ) {
        FloatingActionButton(
            onClick = { showDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.scale(cartScale.value)
        ) {
            BadgedBox(badge = {
                if (selections.isNotEmpty()) {
                    Badge {
                        Text(selections.size.toString())
                    }
                }
            }) {
                Icon(Icons.Outlined.ShoppingCart, contentDescription = LocalContext.current.getString(R.string.open_bet_screen))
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

