package com.example.composecharts.features.charts.gauge_chart

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.example.truescore.ui.streak.gauge_chart.ChartScreen
import org.example.truescore.ui.streak.gauge_chart.GaugeChart
import org.example.truescore.ui.theme.SpecificSpacing


/**
 * Screen composable that displays a gauge chart with a given title and percentage value.
 *
 * This screen uses [ChartScreen] to provide a consistent layout with a toolbar and spacing,
 * then renders the [GaugeChart] showing the provided percentage value.
 *
 * @param percent The percentage value to display on the gauge (0 to 100).
 * @param title The title to display in the toolbar above the chart.
 */
@Composable
internal fun GaugeChartScreen(percent: Int,title: String) {
val gaugePercent = percent

    ChartScreen(
        title = title,
        chart = {
            GaugeChart(
                modifier = Modifier.fillMaxWidth()
                    .height(SpecificSpacing.almostGiant),
                percentValue = gaugePercent,
                primaryColor = MaterialTheme.colorScheme.onBackground
            )
        }
    )

}