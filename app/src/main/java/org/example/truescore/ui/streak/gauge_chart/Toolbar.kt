package org.example.truescore.ui.streak.gauge_chart

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import org.example.truescore.ui.theme.SpecificSpacing

/**
 * Displays a centered toolbar with a title and vertical spacing above.
 *
 * @param title The text to display as the toolbar title.
 */
@Composable
internal fun Toolbar(title: String) {

    Spacer(modifier = Modifier.height(SpecificSpacing.smallMedium))

    Text(
        modifier = Modifier.fillMaxWidth(),
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        fontSize = 20.sp,
        textAlign = TextAlign.Center
    )

}