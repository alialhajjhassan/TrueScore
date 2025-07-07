package org.example.truescore.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.example.truescore.R

/**
 * A reusable card component representing an option in a user profile or settings screen.
 *
 * It displays an optional leading icon, a title, and an optional trailing arrow icon.
 * The whole card is clickable, triggering the provided [onClick] callback.
 *
 * @param icon Optional leading [ImageVector] icon displayed on the left side of the card.
 * @param title The main text label shown in the card.
 * @param onClick Callback invoked when the card is clicked.
 * @param textColor The color of the title text. Defaults to the theme's onSurface color.
 * @param arrowIcon Optional trailing arrow [ImageVector] icon, defaulting to a right-pointing arrow.
 *                  Pass null to hide the arrow icon.
 * @param iconColor The tint color for the arrow icon. Defaults to the theme's onSurfaceVariant color.
 */

@Composable
fun ProfileOptionCard(
    icon: ImageVector? = null,
    title: String,
    onClick: () -> Unit,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    arrowIcon: ImageVector? = Icons.AutoMirrored.Filled.KeyboardArrowRight,
    iconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            icon?.let {
                Icon(
                    imageVector = it,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(18.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = textColor,
                modifier = Modifier.weight(1f)
            )
            arrowIcon?.let {
                Icon(
                    imageVector = it,
                    contentDescription = LocalContext.current.getString(R.string.navigate),
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
