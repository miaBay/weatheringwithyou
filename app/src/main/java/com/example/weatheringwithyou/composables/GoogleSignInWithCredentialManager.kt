package com.example.weatheringwithyou.composables

// imports you will need
import android.app.Activity
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.CustomCredential
import androidx.credentials.exceptions.NoCredentialException
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.weatheringwithyou.viewmodels.AuthenticationViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch
import com.example.weatheringwithyou.R

@Composable
fun GoogleSignInWithCredentialManager(
    authViewModel: AuthenticationViewModel = hiltViewModel(),
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val coroutineScope = rememberCoroutineScope()
    val webClientId = context.getString(R.string.web_client_id)

    OutlinedButton(
        onClick = {
            coroutineScope.launch {
                try {
                    if (activity == null) throw IllegalStateException("Activity required for CredentialManager")

                    val credentialManager = CredentialManager.create(context)

                    val googleIdOption = GetGoogleIdOption.Builder()
                        .setServerClientId(webClientId)
                        .setFilterByAuthorizedAccounts(false)
                        .build()

                    val request = GetCredentialRequest.Builder()
                        .addCredentialOption(googleIdOption)
                        .build()

                    val response = credentialManager.getCredential(activity, request)
                    val credential = response.credential

                    if (credential is CustomCredential &&
                        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                    ) {
                        val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)

                        val idToken = googleIdTokenCredential.idToken
                        if (!idToken.isNullOrEmpty()) {
                            authViewModel.signInWithGoogle(idToken) {
                                onAuthSuccess()
                            }
                        }
                    }
                } catch (ex: NoCredentialException) {
                    authViewModel.setError("No Google account credentials were found. Please try again or use another sign-in method.")
                } catch (e: Exception) {
                    e.printStackTrace()
                    authViewModel.setError(e.message ?: "Google Sign In Error.")
                }
            }
        },
        modifier = Modifier.height(50.dp).fillMaxWidth(),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White
        )
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_google),
            contentDescription = "Google Sign-In",
            tint = Color.Unspecified
        )
        Spacer(Modifier.width(8.dp))
        Text("Sign in with Google")
    }
}
