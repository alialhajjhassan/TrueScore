package org.example.truescore.ui.streak.gauge_chart

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * A composable that displays a chart screen with a toolbar title and a chart content.
 *
 * The layout consists of a toolbar at the top displaying the given title, a spacer for padding,
 * and the provided chart composable content below.
 *
 * @param title The title to display in the toolbar.
 * @param chart A composable lambda that defines the chart content to be displayed.
 */
@Composable
internal fun ChartScreen(
    title: String,
    chart: @Composable () -> Unit
) {

    Column(modifier = Modifier.fillMaxWidth()) {

        Toolbar(title = title)

        Spacer(modifier = Modifier.height(20.dp))

        chart()

    }

}