package com.example.forwrd.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forwrd.ui.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onRegisterClick: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = Color.White,
        unfocusedLabelColor = Color.LightGray,
        focusedBorderColor = Color.White,
        unfocusedBorderColor = Color.LightGray,
        cursorColor = Color.White
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "forwrd",
            fontSize = 40.sp,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Welcome back", color = Color.White)

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = fieldColors
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = fieldColors,
            visualTransformation = if (showPassword) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                TextButton(
                    onClick = {
                        showPassword = !showPassword
                    }
                ) {
                    Text(
                        text = if (showPassword) "Hide" else "Show",
                        color = Color.White
                    )
                }
            }
        )

        TextButton(
            onClick = {
                authViewModel.resetPassword(email)
            },
            modifier = Modifier.align(Alignment.End),
            enabled = !authViewModel.isLoading
        ) {
            Text(
                text = "Forgot password?",
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                authViewModel.login(email, password)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !authViewModel.isLoading
        ) {
            Text("Log in")
        }

        if (authViewModel.isLoading) {
            CircularProgressIndicator()
        }

        if (authViewModel.errorMessage.isNotEmpty()) {
            Text(
                text = authViewModel.errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (authViewModel.successMessage.isNotEmpty()) {
            Text(
                text = authViewModel.successMessage,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(
            onClick = {
                authViewModel.clearError()
                onRegisterClick()
            },
            enabled = !authViewModel.isLoading
        ) {
            Text(
                text = "Don't have an account? Sign up",
                color = Color.White
            )
        }
    }
}