package org.example.truescore.ui.login

import android.app.Application
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.truescore.R
import org.example.truescore.ui.login.loginviewmodel.LoginViewModel
import org.example.truescore.utils.checkInternetAsync
import org.example.truescore.utils.getGoogleSignInClient
import org.example.truescore.utils.handleSignInResult
import org.example.truescore.utils.isNetworkAvailable


/**
 * Composable function that displays the login screen with Google Sign-In integration.
 *
 * This screen shows a background image with a green overlay and a card at the bottom
 * containing a welcome message and a button to sign in with Google.
 *
 * When the login button is clicked, the network connectivity is checked. If the internet
 * connection is available, it triggers the Google Sign-In flow. Upon successful login,
 * it saves the user info via [LoginViewModel] and invokes [onLoginSuccess].
 *
 * @param onLoginSuccess Callback invoked when the user successfully logs in.
 */
@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    val context = LocalContext.current
    val signInClient = getGoogleSignInClient(context)
    val viewModel = remember { LoginViewModel(context.applicationContext as Application) }
    val shouldStartSignIn = remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        handleSignInResult(result.data,
            onSuccess = {
                    account ->
                val email = account.email
                val displayName = account.displayName
                if (email != null) {
                    viewModel.onLoginSuccess(email,displayName)
                }
                onLoginSuccess() }
            ,
            onError = { e ->
                Log.e("LoginScreen", "Login error", e)
                Toast.makeText(context, context.getString(R.string.login_failed, e.message ?: ""), Toast.LENGTH_SHORT).show()
            }
        )
    }


    // UI
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.truescore),
            contentDescription = null,
            contentScale = ContentScale.FillHeight,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF4CAF50).copy(alpha = 0.6f))
        )

        // Card con Google Login
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(24.dp),
            shape = RoundedCornerShape(topStart = 58.dp, topEnd = 58.dp),
            elevation = CardDefaults.cardElevation(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(id = R.string.welcome),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text =  stringResource(id = R.string.sign_in_to_continue),
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(24.dp))

                Button(onClick = {
                    if (isNetworkAvailable(context)) {
                        checkInternetAsync { hasInternet ->
                            if (hasInternet) {
                                shouldStartSignIn.value = true
                            } else {
                                Toast.makeText(context, context.getString(R.string.no_internet_connection), Toast.LENGTH_LONG).show()
                            }
                        }
                    } else {
                        Toast.makeText(context, context.getString(R.string.no_internet_connection), Toast.LENGTH_LONG).show()
                    }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.google), // Inserisci icona Google
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = Color.Unspecified
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(id = R.string.login_with_google),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }


    if (shouldStartSignIn.value) {
        LaunchedEffect(Unit) {
            val intent = signInClient.signInIntent
            launcher.launch(intent)
            shouldStartSignIn.value = false
        }
    }
}






