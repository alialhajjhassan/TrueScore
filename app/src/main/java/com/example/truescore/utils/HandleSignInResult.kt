package com.example.progetto_definito_24_25.utils

import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider


fun handleSignInResult(
    resultData: Intent?,
    onSuccess: (String) -> Unit,
    onError: (Exception) -> Unit
) {
    val task = GoogleSignIn.getSignedInAccountFromIntent(resultData)
    try {
        val account = task.getResult(ApiException::class.java)
        val credential = GoogleAuthProvider.getCredential(account.idToken, null)
        FirebaseAuth.getInstance().signInWithCredential(credential)
            .addOnCompleteListener { authResult ->
                if (authResult.isSuccessful) {
                    onSuccess(account.email ?: "")
                } else {
                    onError(authResult.exception ?: Exception("Firebase auth failed"))
                }
            }
    } catch (e: ApiException) {
        onError(e)
    }
}
