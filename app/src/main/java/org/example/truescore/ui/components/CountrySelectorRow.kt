package org.example.truescore.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import coil.compose.rememberAsyncImagePainter
import org.example.truescore.data.model.Country
import org.example.truescore.ui.theme.Spacing
import org.example.truescore.ui.theme.SpecificSpacing

/**
 * A horizontal row of selectable countries, each represented by a logo and a name.
 *
 * Displays a [LazyRow] of country logos and names. The currently selected country
 * is visually highlighted. Clicking on a country triggers the [onCountrySelected] callback.
 *
 * @param countries The list of [Country] objects to display.
 * @param selectedCountryId The ID of the currently selected country, used for visual highlighting.
 * @param onCountrySelected Callback invoked when a country is selected.
 * @param modifier Optional [Modifier] for styling or layout adjustments.
 */

@Composable
fun CountrySelectorRow(
    countries: List<Country>,
    selectedCountryId: String?,
    onCountrySelected: (Country) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(SpecificSpacing.smallMedium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(countries, key = { it.id }) { country ->
            val isSelected = country.id == selectedCountryId

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onCountrySelected(country) }
            ) {
                Box(
                    modifier = Modifier
                        .size(SpecificSpacing.extraExtraLarge)
                        .clip(MaterialTheme.shapes.medium)
                        .border(
                            width = if (isSelected) Spacing.extraSmall else SpecificSpacing.extraExtraSmall,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.medium
                        )
                        .background(color = MaterialTheme.colorScheme.surface)
                        .padding(Spacing.small)
                ) {
                    Image(
                        painter = rememberAsyncImagePainter(model = country.logo),
                        contentDescription = country.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(MaterialTheme.shapes.small)

                    )
                }

                Spacer(modifier = Modifier.height(Spacing.extraSmall))

                Text(
                    text = country.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}
