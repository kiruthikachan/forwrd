package com.example.forwrd.ui.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    var user by mutableStateOf<FirebaseUser?>(auth.currentUser)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf("")
        private set

    var successMessage by mutableStateOf("")
        private set

    fun resetPassword(email: String) {

        if (email.isBlank()) {
            errorMessage = "Please enter your email"
            successMessage = ""
            return
        }

        isLoading = true
        errorMessage = ""
        successMessage = ""

        auth.sendPasswordResetEmail(email.trim())
            .addOnCompleteListener { task ->
                isLoading = false

                if (task.isSuccessful) {
                    successMessage = "Check your email for a password reset link"
                } else {
                    errorMessage = "Unable to send password reset email"
                }
            }
    }
    private val authListener = FirebaseAuth.AuthStateListener {
        user = it.currentUser
    }

    init {
        auth.addAuthStateListener(authListener)
    }

    fun login(email: String, password: String) {

        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Please enter email and password"
            return
        }

        isLoading = true
        errorMessage = ""

        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                isLoading = false

                if (!task.isSuccessful) {
                    errorMessage = "Invalid email or password"
                }
            }
    }

    fun register(email: String, password: String) {

        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Please fill in all fields"
            return
        }

        if (password.length < 6) {
            errorMessage = "Password must be at least 6 characters"
            return
        }

        isLoading = true
        errorMessage = ""

        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                isLoading = false

                if (!task.isSuccessful) {
                    errorMessage = "Unable to create account"
                }
            }
    }

    fun logout() {
        auth.signOut()
        errorMessage = ""
    }

    fun clearError() {
        errorMessage = ""
        successMessage = ""
    }

    override fun onCleared() {
        auth.removeAuthStateListener(authListener)
        super.onCleared()
    }
}