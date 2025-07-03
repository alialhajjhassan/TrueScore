package com.example.composecharts.features.charts.gauge_chart

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.example.truescore.ui.streak.gauge_chart.ChartScreen
import org.example.truescore.ui.streak.gauge_chart.GaugeChart
import org.example.truescore.ui.theme.SpecificSpacing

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