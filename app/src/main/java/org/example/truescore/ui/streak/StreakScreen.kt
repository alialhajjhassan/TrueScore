package org.example.truescore.ui.streak

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.composecharts.features.charts.gauge_chart.GaugeChartScreen
import org.example.truescore.R
import org.example.truescore.domain.state.MatchUiState
import org.example.truescore.ui.theme.FontSize
import org.example.truescore.ui.theme.Spacing
import org.example.truescore.ui.theme.SpecificSpacing

/**
 * Displays the streak UI screen showing the user's current streak data.
 *
 * Collects UI state from the [StreakViewModel] and renders content accordingly:
 * - Shows a loading indicator while data is loading.
 * - Displays streak details and a gauge chart on success.
 * - Shows an error message if loading fails.
 *
 * @param viewModel The [StreakViewModel] instance to observe streak data state.
 */
@Composable
fun StreakScreen(viewModel: StreakViewModel = hiltViewModel()) {
    val context = LocalContext.current


    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        when (uiState) {
            is MatchUiState.Loading -> {
                CircularProgressIndicator()
            }

            is MatchUiState.Success -> {
                val streakData = (uiState as MatchUiState.Success).data

                val percentage =
                    if (streakData.totalMatchesBet > 0)
                        (streakData.winningBets.toFloat() / streakData.totalMatchesBet.toFloat()) * 100
                    else 0f

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = Spacing.extraLarge, start = Spacing.medium)
                ) {
                    StreakProgress(streak = streakData.winningStreak)

                    Spacer(modifier = Modifier.height(Spacing.large))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = SpecificSpacing.extraExtraLarge),
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = context.getString(R.string.best_winning_streak_icon)
                        )
                        Spacer(modifier = Modifier.width(Spacing.small))
                        Text(
                            text = context.getString(
                                R.string.best_winning_streak_title,
                                streakData.bestWinningStreak
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            fontSize = FontSize.extraLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = Spacing.large, horizontal = Spacing.small),
                        thickness = SpecificSpacing.ultraSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )



                    Column(
                        horizontalAlignment = Alignment.Start,
                        modifier = Modifier.padding(vertical = Spacing.small)
                    ) {
                        Text(
                            text = context.getString(
                                R.string.best_day_winning_bet,
                                streakData.bestDate
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            fontSize = FontSize.extraLarge,
                            modifier = Modifier.padding(bottom = SpecificSpacing.smallMedium),
                            color = MaterialTheme.colorScheme.onBackground,
                        )

                        Text(
                            text = context.getString(
                                R.string.games_won_format,
                                streakData.winningBets,
                                streakData.totalMatchesBet
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = FontSize.extraLarge,
                            modifier = Modifier.padding(bottom = Spacing.large)
                        )

                        GaugeChartScreen(
                            percentage.toInt(),
                            context.getString(R.string.games_won_percent),
                        )
                    }


                }
            }

            is MatchUiState.Error -> {
                val message = (uiState as MatchUiState.Error).message
                Text(
                    context.getString(R.string.error_prefix, message),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

/**
 * Shows a circular progress arc representing the current winning streak.
 *
 * The arc animates from 0 to the proportion of the streak relative to [maxStreak].
 *
 * @param modifier Modifier to be applied to the layout.
 * @param streak Current winning streak count.
 * @param maxStreak Maximum possible streak used to calculate progress arc.
 */
@Composable
fun StreakProgress(
    modifier: Modifier = Modifier,
    streak: Int,
    maxStreak: Int = 360
) {
    val context = LocalContext.current
    val targetSweepAngle = (streak.toFloat() / maxStreak.coerceAtLeast(1)) * 300f


    var animateStart by remember { mutableStateOf(false) }

    LaunchedEffect(streak) {
        animateStart = false
        animateStart = true
    }

    val animatedSweepAngle by animateFloatAsState(
        targetValue = if (animateStart) targetSweepAngle else 0f,
        animationSpec = tween(durationMillis = 1000)
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val primaryColor = MaterialTheme.colorScheme.primary
        Canvas(
            modifier = Modifier
                .size(SpecificSpacing.huge)
        ) {
            val thickness = Spacing.medium.toPx()

            drawArc(
                color = Color.Gray,
                startAngle = 120f,
                sweepAngle = 300f,
                useCenter = false,
                style = Stroke(width = thickness, cap = StrokeCap.Round)
            )

            drawArc(
                color = primaryColor,
                startAngle = 120f,
                sweepAngle = animatedSweepAngle,
                useCenter = false,
                style = Stroke(width = thickness, cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = context.getString(R.string.winning_streak),
                color = primaryColor,
                fontSize = FontSize.large,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "$streak",
                color = primaryColor,
                fontSize = FontSize.hero,
                fontWeight = FontWeight.Bold
            )
        }
    }
}