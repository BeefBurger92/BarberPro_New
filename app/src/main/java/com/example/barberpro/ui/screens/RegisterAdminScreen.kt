package com.example.barberpro.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.barberpro.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

private val BackgroundBlack = Color(0xFF000000)
private val CardWhite = Color(0xFFFFFFFF)
private val TextBlack = Color(0xFF000000)
private val RegisterYellow = Color(0xFFE9B702)
private val ErrorRed = Color(0xFFD32F2F)

@Composable
fun RegisterAdminScreen(
    authViewModel: AuthViewModel,
    onNavigateToSignIn: () -> Unit,
) {
    val uiState by authViewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var adminCode by remember { mutableStateOf("") }

    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Kode rahasia admin (bisa diganti sesuai keinginan)
// Kode rahasia admin (bisa diganti sesuai keinginan)
    val secretAdminCode = "ADMIN2024"
    LaunchedEffect(uiState) {
        when (uiState) {
            is com.example.barberpro.viewmodel.AuthUiState.Loading -> {
                loading = true
                errorMessage = null
            }
            is com.example.barberpro.viewmodel.AuthUiState.Success -> {
                loading = false
                errorMessage = null
            }
            is com.example.barberpro.viewmodel.AuthUiState.Error -> {
                loading = false
                errorMessage = (uiState as com.example.barberpro.viewmodel.AuthUiState.Error).message
            }
            else -> {
                loading = false
            }
        }
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = TextBlack,
        unfocusedTextColor = TextBlack,
        focusedContainerColor = CardWhite,
        unfocusedContainerColor = CardWhite,
        cursorColor = RegisterYellow,
        focusedBorderColor = RegisterYellow,
        unfocusedBorderColor = Color.LightGray,
        focusedLabelColor = RegisterYellow,
        unfocusedLabelColor = Color.Gray,
        focusedPlaceholderColor = RegisterYellow.copy(alpha = 0.6f),
        unfocusedPlaceholderColor = TextBlack.copy(alpha = 0.5f)
    )

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundBlack),
        color = BackgroundBlack
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Card(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .border(
                        width = 2.dp,
                        color = RegisterYellow.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Register Admin",
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = TextBlack,
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Email
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Nama
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Password
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Admin Code
                    OutlinedTextField(
                        value = adminCode,
                        onValueChange = { adminCode = it },
                        label = { Text("Admin Code") },
                        placeholder = { Text("Masukkan kode admin") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Hint: Kode admin adalah ADMIN2024",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextBlack.copy(alpha = 0.6f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (loading) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Button(
                                onClick = {},
                                enabled = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RegisterYellow),
                                shape = RoundedCornerShape(24.dp),
                                elevation = ButtonDefaults.buttonElevation(0.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = {
                                errorMessage = null

                                // Validasi
                                if (email.isBlank() || password.isBlank() || name.isBlank()) {
                                    errorMessage = "Email, nama, dan password wajib diisi"
                                    return@Button
                                }

                                if (adminCode != secretAdminCode) {
                                    errorMessage = "Kode admin salah!"
                                    return@Button
                                }

                                // Register sebagai admin
                                scope.launch {
                                    authViewModel.registerAdmin(
                                        name = name.trim(),
                                        email = email.trim(),
                                        password = password
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RegisterYellow),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Text(
                                text = "Register as Admin",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Already have an account? ",
                            color = TextBlack,
                            style = MaterialTheme.typography.bodySmall
                        )
                        TextButton(onClick = { onNavigateToSignIn() }) {
                            Text(
                                text = "Sign In",
                                color = TextBlack,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (!errorMessage.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = errorMessage!!,
                            color = ErrorRed,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}