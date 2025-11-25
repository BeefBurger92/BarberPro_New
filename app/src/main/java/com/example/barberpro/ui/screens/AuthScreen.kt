package com.example.barberpro.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.barberpro.viewmodel.AuthUiState
import com.example.barberpro.viewmodel.AuthViewModel

/**
 * Simple AuthScreen using Material3 only.
 * No Scaffold / rememberScaffoldState to avoid mixed imports and missing symbols.
 */
@Composable
fun AuthScreen(
    authViewModel: AuthViewModel = viewModel(),
    onLoginSuccess: (role: String) -> Unit
) {
    val uiState by authViewModel.uiState.collectAsState()
    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // react to success / error
    LaunchedEffect(uiState) {
        when (uiState) {
            is AuthUiState.Success -> {
                val role = (uiState as AuthUiState.Success).user.role
                errorMessage = null
                onLoginSuccess(role)
            }
            is AuthUiState.Error -> {
                errorMessage = (uiState as AuthUiState.Error).message
            }
            else -> {
                // Idle / Loading handled in UI below
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.92f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = if (isRegister) "Register (Customer)" else "Login", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(16.dp))

            if (isRegister) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            when (uiState) {
                is AuthUiState.Loading -> {
                    CircularProgressIndicator()
                }
                else -> {
                    Button(
                        onClick = {
                            errorMessage = null
                            if (isRegister) authViewModel.register(name.trim(), email.trim(), password)
                            else authViewModel.login(email.trim(), password)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isRegister) "Register" else "Login")
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = { isRegister = !isRegister }) {
                Text(if (isRegister) "Sudah punya akun? Login" else "Belum punya akun? Register")
            }

            Spacer(modifier = Modifier.height(12.dp))
            // Simple inline error display (no snackbar)
            if (!errorMessage.isNullOrEmpty()) {
                Text(text = errorMessage!!, color = androidx.compose.ui.graphics.Color.Red)
            }
        }
    }
}