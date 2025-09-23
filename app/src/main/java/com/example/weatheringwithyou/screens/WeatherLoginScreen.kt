package com.example.weatheringwithyou.screens

import android.annotation.SuppressLint
import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.weatheringwithyou.R
import com.example.weatheringwithyou.utils.AuthUiState
import com.example.weatheringwithyou.viewmodels.AuthenticationViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun WeatherLoginScreen(
    authViewModel: AuthenticationViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by authViewModel.uiState.collectAsState()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isSignUp by remember { mutableStateOf(false) }

    // ✅ error states
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var showGoogleError by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF87CEEB), Color(0xFF4682B4)) //
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            Text(
                text = if (isSignUp) "Register" else "Login",
                style = MaterialTheme.typography.headlineMedium.copy(color = Color.White)
            )

            Spacer(Modifier.height(16.dp))

            // ✅ Email TextField
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    emailError = null
                },
                label = { Text("Email") },
                isError = emailError != null,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            if (emailError != null) {
                Text(
                    text = emailError!!,
                    color = Color.Red,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                )
            }

            Spacer(Modifier.height(8.dp))

            // ✅ Password TextField
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    passwordError = null
                },
                label = { Text("Password") },
                isError = passwordError != null,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            if (passwordError != null) {
                Text(
                    text = passwordError!!,
                    color = Color.Red,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            // ✅ Login/Register button
            Button(
                onClick = {
                    when {
                        !isValidEmail(email) -> {
                            emailError = "Please enter a valid email"
                        }
                        !isValidPassword(password, isSignUp) -> {
                            passwordError = if (isSignUp)
                                "Password must be 6+ chars with upper, lower, digit & symbol"
                            else
                                "Password cannot be empty"
                        }
                        else -> {
                            if (isSignUp) {
                                authViewModel.registerWithEmail(email, password) { success ->
                                    //if (success) //onAuthSuccess()
                                }
                            } else {
                                authViewModel.loginWithEmail(email, password) { success ->
                                    //if (success) //onAuthSuccess()
                                }
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF1976D2)
                )
            ) {
                Text(if (isSignUp) "Register" else "Login", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(8.dp))

            // Switch between Sign Up / Sign In
            TextButton(
                onClick = { isSignUp = !isSignUp }
            ) {
                Text(
                    if (isSignUp) "Already have an account? Sign in"
                    else "Don’t have an account? Register",
                    color = Color.White
                )
            }

            Spacer(Modifier.height(16.dp))

            HorizontalDivider(color = Color.White.copy(alpha = 0.5f), thickness = 1.dp)

            Spacer(Modifier.height(16.dp))

            // ✅ Google Sign-In button
            OutlinedButton(
                onClick = {
                    authViewModel.signInWithGoogle(
                        "context",
                        onSuccess = {
                            //onAuthSuccess()
                        }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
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
                Text("Sign in with Google", color = Color.Black)
            }
        }

        // ✅ Loading
        if (uiState is AuthUiState.Loading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        }

        // ✅ Google Sign-In error dialog
        if (showGoogleError) {
            AlertDialog(
                onDismissRequest = { showGoogleError = false },
                confirmButton = {
                    TextButton(onClick = { showGoogleError = false }) {
                        Text("OK")
                    }
                },
                title = { Text("Google Sign-In Failed") },
                text = { Text("No Google account found. Please add one to continue.") }
            )
        }
    }
}

private fun isValidEmail(email: String): Boolean {
    return email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
}

private fun isValidPassword(password: String, isSignUp: Boolean): Boolean {
    if (password.isBlank()) return false
    if (!isSignUp) return true // login: only non-empty required

    // For register: stronger rules
    val passwordPattern =
        Regex("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#\$%^&+=!]).{6,}\$")
    return password.matches(passwordPattern)
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview
@Composable
fun WeatherLoginScreenPreview() {
    WeatherLoginScreen(AuthenticationViewModel(FirebaseAuth.getInstance()))
}