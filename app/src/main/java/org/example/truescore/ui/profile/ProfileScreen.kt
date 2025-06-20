package org.example.truescore.ui.profile

import android.app.Application
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import org.example.truescore.R
import org.example.truescore.ui.components.ProfileOptionCard
import org.example.truescore.ui.components.Switch
import org.example.truescore.ui.profile.viewModel.ProfileViewModel


@Composable
fun ProfileScreen(
    onNavigateToPrediction: () -> Unit,
    onLogout: () -> Unit,
    userId: String = "userId"

) {

    val viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(
            LocalContext.current.applicationContext as Application,
            userId
        )
    )
    val context = LocalContext.current // dentro il composable

    // Altezza disponibile dello schermo in dp
    val screenHeight = with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.height.toDp()
    }
    val profileImage by viewModel.profileImage.collectAsState()

    val account = GoogleSignIn.getLastSignedInAccount(context)
    val email = account?.email ?: return
    val userName = account?.displayName ?: account?.email ?: "User"
    //TODO:  INANZITUTTO  DOBBIAMO SALVARE LA MAIL DOPO IL LOGIN (HOMESCREENVIEWMODEL) E SALVARE
    // LA FOTO DEL PROFILO NEL DATABASE CON LA MAIL DELL'UTENTE

    var currentUsername by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(email) {
        viewModel.getUser(email) { user ->
            currentUsername = user?.username
        }
    }
    var showDialog by remember { mutableStateOf(false) }
    var newUsername by remember { mutableStateOf("") }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Hi " + (
                        currentUsername
                            ?: account.displayName
                            ?: account.email
                            ?: "User"
                        ),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )

        }

        //  Parte superiore con la porta da calcio
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(screenHeight * 0.4f),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.porta),
                contentDescription = "Porta calcio",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
            Button(
                onClick = {
                    newUsername = currentUsername ?: ""
                    showDialog = true
                },
                shape = RoundedCornerShape(50),
                modifier = Modifier.padding(top = 300.dp),
                border = BorderStroke(1.dp, Color(MaterialTheme.colorScheme.primary.value)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = Color(MaterialTheme.colorScheme.primary.value)
                )
            ) {
                Text("Change Your name")
            }

            //  Icona pallone come foto profilo
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                if (profileImage != null) {
                    Image(
                        //painter = profileImage!!,
                        bitmap = profileImage!!.asImageBitmap(),
                        contentDescription = "Foto profilo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.SportsSoccer,
                        contentDescription = "Icona pallone",
                        tint = Color(0xFF1E88E5),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))


        ProfileOptionCard(
            icon = Icons.Default.SportsSoccer,
            title = "My Predictions",
            onClick =
                onNavigateToPrediction
            // viewModel.printMatchesForDate("2025-06-15") // o data dinamica

        )

        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Dark Mode",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.Gray
            )
            Switch()
        }

//        Spacer(modifier = Modifier.height(24.dp))

        Spacer(modifier = Modifier.weight(0.1f))
        ProfileOptionCard(
            title = "LogOut",
            onClick = onLogout,
            textColor = Color.Red,
            arrowIcon = Icons.AutoMirrored.Filled.Logout,
            iconColor = Color.Red

        )


        ProfileOptionCard(
            title = "Eliminate Account",
            onClick = {},
            textColor = Color.Red,
            arrowIcon = Icons.Default.Delete,
            iconColor = Color.Red

        )
        Spacer(modifier = Modifier.height(2.dp))

    }
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Change Username") },
            text = {
                OutlinedTextField(
                    value = newUsername,
                    onValueChange = { newUsername = it },
                    label = { Text("New username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateUsername(email, newUsername)
                    currentUsername = newUsername
                    showDialog = false
                }) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}



