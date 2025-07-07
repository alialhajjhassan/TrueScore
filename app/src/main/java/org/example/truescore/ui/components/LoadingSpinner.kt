package org.example.truescore.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * A simple full-screen loading spinner centered within a [Box].
 *
 * Typically used to indicate background loading states across the UI.
 *
 * This composable fills the maximum available size and centers a
 * [CircularProgressIndicator] with some padding.
 */
@Composable
fun LoadingSpinner() {

    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(modifier = Modifier.padding(8.dp))
    }
}