package com.example.barberpro.ui.screens

// core compose imports (tambahkan ini)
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
import androidx.compose.ui.graphics.Color                 // <-- penting
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material3.OutlinedTextFieldDefaults
import com.example.barberpro.viewmodel.AuthViewModel
import kotlinx.coroutines.launch


private val BackgroundBlack = Color(0xFF000000)
private val CardWhite = Color(0xFFFFFFFF)
private val TextBlack = Color(0xFF000000)
private val RegisterYellow = Color(0xFFE9B702)
private val ErrorRed = Color(0xFFD32F2F)

@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onNavigateToSignIn: () -> Unit,
) {
    val uiState by authViewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()

    // Form state
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Observe uiState dari ViewModel
    LaunchedEffect(uiState) {
        when (uiState) {
            is com.example.barberpro.viewmodel.AuthUiState.Loading -> {
                loading = true
                errorMessage = null
            }
            is com.example.barberpro.viewmodel.AuthUiState.Success -> {
                loading = false
                errorMessage = null
                // success handling (NavGraph seharusnya menangani role)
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

    // colors used for all text fields to keep consistency
    // GANTI dengan blok ini (minimal & kompatibel)
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        /* text */
        focusedTextColor = TextBlack,
        unfocusedTextColor = TextBlack,

        /* container */
        focusedContainerColor = CardWhite,
        unfocusedContainerColor = CardWhite,

        /* cursor */
        cursorColor = RegisterYellow,

        /* borders */
        focusedBorderColor = RegisterYellow,
        unfocusedBorderColor = Color.LightGray,

        /* labels */
        focusedLabelColor = RegisterYellow,
        unfocusedLabelColor = Color.Gray,

        /* placeholders */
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
                        text = "Register",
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

                    // Gender
                    OutlinedTextField(
                        value = gender,
                        onValueChange = { gender = it },
                        label = { Text("Gender") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Alamat
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Nomor Handphone
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone") },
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

                    Spacer(modifier = Modifier.height(16.dp))

                    // Register button (full width, rounded, warna E9B702)
                    if (loading) {
                        // show disabled-looking button + spinner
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
                                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                            }
                        }
                    } else {
                        Button(
                            onClick = {
                                errorMessage = null
                                // minimal validation
                                if (email.isBlank() || password.isBlank() || name.isBlank()) {
                                    errorMessage = "Email, nama, dan password wajib diisi"
                                    return@Button
                                }
                                // panggil viewmodel register (sesuaikan parameter function)
                                scope.launch {
                                    authViewModel.register(
                                        name = name.trim(),
                                        email = email.trim(),
                                        password = password,
                                        gender = gender.trim().ifEmpty { null },
                                        address = address.trim().ifEmpty { null },
                                        phone = phone.trim().ifEmpty { null }
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RegisterYellow),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Text(text = "Register", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Already have account? Sign In
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Already have an account? ", color = TextBlack, style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { onNavigateToSignIn() }) {
                            Text(text = "Sign In", color = TextBlack, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (!errorMessage.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = errorMessage!!, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            } // Card
        } // Box
    } // Surface
}
