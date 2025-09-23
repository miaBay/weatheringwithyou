package com.example.weatheringwithyou.viewmodels

import androidx.lifecycle.ViewModel
import com.example.weatheringwithyou.utils.AuthUiState
import com.google.android.gms.auth.api.Auth
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.GoogleAuthProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class AuthenticationViewModel @Inject constructor(
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState

    fun registerWithEmail(email: String, password: String, onResult: (Boolean) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _uiState.value = AuthUiState.Success
                    onResult(true)
                } else {
                    _uiState.value = AuthUiState.Error(task.exception?.message ?: "Register failed")
                    onResult(false)
                }
            }
    }

    fun loginWithEmail(email: String, password: String, onResult: (Boolean) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _uiState.value = AuthUiState.Success
                    onResult(true)
                } else {
                    val error = if (task.exception is FirebaseAuthInvalidCredentialsException) {
                        "Invalid Email Address or Password"
                    } else {
                        task.exception?.message ?: "Login failed"
                    }

                    _uiState.value = AuthUiState.Error(error)
                    onResult(false)
                }
            }
    }

    fun signInWithGoogle(idToken: String, onSuccess: () -> Unit) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onSuccess()
                } else {
                    task.exception?.printStackTrace()
                    _uiState.value = AuthUiState.Error(task.exception?.message ?: "Login failed with Google Account")
                }
            }
    }

    fun setError(message: String) {
        _uiState.value = AuthUiState.Error(message)
    }

    /*fun signInWithGoogle(
        idToken: String,
        onSuccess: () -> Unit,
        onError: () -> Unit
    ) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onSuccess()
                } else {
                    onError()
                    //task.exception?.printStackTrace()
                }
            }

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        val googleSignInClient = GoogleSignIn.getClient(context, gso)

        val account = GoogleSignIn.getLastSignedInAccount(context)
        if (account == null) {
            onError() // No account found, show dialog
            return
        }

        _uiState.value = AuthUiState.Loading

        firebaseAuth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _uiState.value = AuthUiState.Success
                    onSuccess()
                } else {
                    _uiState.value = AuthUiState.Error(task.exception?.message ?: "Google Sign-In failed")
                    onError()
                }
            }
    }*/

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}