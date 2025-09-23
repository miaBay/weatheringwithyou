package com.example.weatheringwithyou

import com.example.weatheringwithyou.utils.AuthUiState
import com.example.weatheringwithyou.viewmodels.AuthenticationViewModel
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.*
import io.mockk.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class AuthenticationViewModelTest {

    private lateinit var auth: FirebaseAuth
    private lateinit var viewModel: AuthenticationViewModel

    @Before
    fun setup() {
        auth = mockk(relaxed = true)
        viewModel = AuthenticationViewModel(auth)
    }

    @Test
    fun `registerWithEmail sets Success on successful registration`() {
        val task: Task<AuthResult> = mockk()
        val listenerSlot = slot<OnCompleteListener<AuthResult>>()

        every { auth.createUserWithEmailAndPassword("test@email.com", "password") } returns task
        every { task.addOnCompleteListener(capture(listenerSlot)) } answers {
            every { task.isSuccessful } returns true
            listenerSlot.captured.onComplete(task)
            task
        }

        var callbackResult = false
        viewModel.registerWithEmail("test@email.com", "password") { success ->
            callbackResult = success
        }

        assertTrue(callbackResult)
        assertTrue(runBlocking { viewModel.uiState.first() is AuthUiState.Success })
    }

    @Test
    fun `registerWithEmail sets Error on failed registration`() {
        val task: Task<AuthResult> = mockk()
        val listenerSlot = slot<OnCompleteListener<AuthResult>>()

        every { auth.createUserWithEmailAndPassword("test@email.com", "password") } returns task
        every { task.addOnCompleteListener(capture(listenerSlot)) } answers {
            every { task.isSuccessful } returns false
            every { task.exception } returns Exception("Register failed")
            listenerSlot.captured.onComplete(task)
            task
        }

        var callbackResult = true
        viewModel.registerWithEmail("test@email.com", "password") { success ->
            callbackResult = success
        }

        assertFalse(callbackResult)
        val state = runBlocking { viewModel.uiState.first() }
        assertTrue(state is AuthUiState.Error)
        assertEquals("Register failed", (state as AuthUiState.Error).message)
    }

    @Test
    fun `loginWithEmail sets Success on successful login`() {
        val task: Task<AuthResult> = mockk()
        val listenerSlot = slot<OnCompleteListener<AuthResult>>()

        every { auth.signInWithEmailAndPassword("test@email.com", "password") } returns task
        every { task.addOnCompleteListener(capture(listenerSlot)) } answers {
            every { task.isSuccessful } returns true
            listenerSlot.captured.onComplete(task)
            task
        }

        var callbackResult = false
        viewModel.loginWithEmail("test@email.com", "password") { success ->
            callbackResult = success
        }

        assertTrue(callbackResult)
        assertTrue(runBlocking { viewModel.uiState.first() is AuthUiState.Success })
    }

    @Test
    fun `signInWithGoogle calls onSuccess when successful`() {
        val task: Task<AuthResult> = mockk()
        val listenerSlot = slot<OnCompleteListener<AuthResult>>()
        val credential = mockk<AuthCredential>()

        mockkStatic(GoogleAuthProvider::class)
        every { GoogleAuthProvider.getCredential("token123", null) } returns credential
        every { auth.signInWithCredential(credential) } returns task
        every { task.addOnCompleteListener(capture(listenerSlot)) } answers {
            every { task.isSuccessful } returns true
            listenerSlot.captured.onComplete(task)
            task
        }

        var successCalled = false
        viewModel.signInWithGoogle("token123") {
            successCalled = true
        }

        assertTrue(successCalled)
    }

    @Test
    fun `signInWithGoogle sets Error when failed`() {
        val task: Task<AuthResult> = mockk()
        val listenerSlot = slot<OnCompleteListener<AuthResult>>()
        val credential = mockk<AuthCredential>()

        mockkStatic(GoogleAuthProvider::class)
        every { GoogleAuthProvider.getCredential("token123", null) } returns credential
        every { auth.signInWithCredential(credential) } returns task
        every { task.addOnCompleteListener(capture(listenerSlot)) } answers {
            every { task.isSuccessful } returns false
            every { task.exception } returns Exception("Google Sign-In failed")
            listenerSlot.captured.onComplete(task)
            task
        }

        viewModel.signInWithGoogle("token123") { /* no-op */ }

        val state = runBlocking { viewModel.uiState.first() }
        assertTrue(state is AuthUiState.Error)
        assertEquals("Google Sign-In failed", (state as AuthUiState.Error).message)
    }

    @Test
    fun `setError updates state with error`() {
        viewModel.setError("Something went wrong")
        val state = runBlocking { viewModel.uiState.first() }
        assertTrue(state is AuthUiState.Error)
        assertEquals("Something went wrong", (state as AuthUiState.Error).message)
    }

    @Test
    fun `resetState sets state to Idle`() {
        viewModel.resetState()
        val state = runBlocking { viewModel.uiState.first() }
        assertTrue(state is AuthUiState.Idle)
    }
}