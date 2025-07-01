package org.example.truescore.ui.profile

import android.app.Application
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PaintingStyle.Companion.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import org.example.truescore.R
import org.example.truescore.ui.components.ProfileOptionCard
import org.example.truescore.ui.components.Switch
import org.example.truescore.ui.navigation.Routes
import org.example.truescore.ui.profile.viewModel.ProfileViewModel
import org.example.truescore.ui.theme.LocalExtendedColors
import org.example.truescore.ui.theme.Spacing
import org.example.truescore.ui.theme.Weight
import org.example.truescore.utils.getGoogleSignInClient


@Composable
fun ProfileScreen(
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit,
    navBottom: NavHostController,
    navController: NavHostController

) {
    val extendedColors = LocalExtendedColors.current
    val context = LocalContext.current
    val screenHeight = with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.height.toDp()
    }
    val account =FirebaseAuth.getInstance().currentUser
    val email = account?.email ?: return
    val displayName = account.displayName
    val photoUri = account.photoUrl
    var showDialog by remember { mutableStateOf(false) }
    var newUsername by remember { mutableStateOf("") }
    val viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(
            context.applicationContext as Application,
            email,
            displayName.toString()
        )
    )
    val currentUsername by viewModel.currentUsername.collectAsState()




    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Spacing.medium),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = currentUsername,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )

        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(screenHeight * Weight.half),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.porta),
                contentDescription = context.getString(R.string.goal_post),
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
            Button(
                onClick = {
                    newUsername = currentUsername
                    showDialog = true
                },
                shape = RoundedCornerShape(50),
                modifier = Modifier.padding(top = Spacing.giant),
                border = BorderStroke(Spacing.extraExtraSmall, MaterialTheme.colorScheme.primary),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(context.getString(R.string.change_name))
            }


            Box(
                modifier = Modifier
                    .size(Spacing.extraExtraExtraLarge)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                if (photoUri != null) {
                    AsyncImage(
                        model = photoUri,
                        contentDescription = context.getString(R.string.profile_photo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.SportsSoccer,
                        contentDescription = context.getString(R.string.soccer_icon),
                        tint = Color(0xFF1E88E5),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Spacing.large))


        ProfileOptionCard(
            icon = Icons.Default.SportsSoccer,
            title = context.getString(R.string.my_predictions),
            onClick =
                { navController.navigate(Routes.PREDICTION) }
        )

        Spacer(modifier = Modifier.height(Spacing.large))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.medium),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = context.getString(R.string.dark_mode),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Switch(isDarkTheme, onToggleTheme)
        }

        Spacer(modifier = Modifier.weight(Weight.quarter))
        ProfileOptionCard(
            title = context.getString(R.string.logout),
            onClick = {
                navController.navigate(Routes.LOGIN) {
                    FirebaseAuth.getInstance().signOut()
                    getGoogleSignInClient(context).signOut()
                    popUpTo(Routes.APP) { inclusive = true }
                }
            },
            textColor = extendedColors.warning,
            arrowIcon = Icons.AutoMirrored.Filled.Logout,
            iconColor = extendedColors.warning

        )


        ProfileOptionCard(
            title = context.getString(R.string.delete_account),
            onClick = {},
            textColor = extendedColors.warning,
            arrowIcon = Icons.Default.Delete,
            iconColor = extendedColors.warning

        )
        Spacer(modifier = Modifier.height(Spacing.extraExtraSmall))

    }
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(context.getString(R.string.change_username)) },
            text = {
                OutlinedTextField(
                    value = newUsername,
                    onValueChange = { newUsername = it },
                    label = { Text(context.getString(R.string.new_username)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateUsername(newUsername)
                    showDialog = false
                }) {
                    Text(context.getString(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(context.getString(R.string.cancel))
                }
            }
        )
    }


}


@Composable
fun UsageRings(
    gbUsed: Float,
    gbTotal: Float
) {
    val sweepAngleGB = (gbUsed / gbTotal) * 360f

    Box(
        modifier = Modifier
            .size(220.dp)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val center = Offset(x = width / 2f, y = height / 2f)

            // Outer ring (GB usage)
            drawArc(
                color = Color(0xFF0D47A1),
                startAngle = -90f,
                sweepAngle = sweepAngleGB,
                useCenter = false,
                style = Stroke(width = 32f, cap = StrokeCap.Round),
                size = size,
                topLeft = Offset.Zero
            )

            // Middle ring (MINUTI ILLIMITATI)
            drawCircle(
                color = Color(0xFF8E24AA),
                radius = width / 2.5f,
                style = Stroke(width = 32f)
            )

            // Inner ring (SMS ILLIMITATI)
            drawCircle(
                color = Color(0xFFCE93D8),
                radius = width / 3.5f,
                style = Stroke(width = 32f)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${String.format("%.2f", gbUsed)} / ${gbTotal.toInt()} GB",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text("MINUTI ILLIMITATI", style = MaterialTheme.typography.labelSmall)
            Text("SMS ILLIMITATI", style = MaterialTheme.typography.labelSmall)
        }
    }
}




