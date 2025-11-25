package com.example.barberpro.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.barberpro.model.Booking
import com.example.barberpro.viewmodel.AuthViewModel
import com.example.barberpro.viewmodel.BookingViewModel
import com.example.barberpro.viewmodel.AuthUiState
import kotlinx.coroutines.launch

private val BackgroundBlack = Color(0xFF000000)
private val CardWhite = Color(0xFFFFFFFF)
private val TextBlack = Color(0xFF000000)
private val AccentYellow = Color(0xFFE9B702)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingSummaryScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    serviceId: String,
    serviceName: String,
    serviceCategory: String,
    serviceDuration: String,
    servicePrice: String,
    capsterId: String,
    capsterName: String,
    selectedDate: String,
    selectedTime: String
) {
    val bookingViewModel: BookingViewModel = viewModel()
    val scope = rememberCoroutineScope()
    val authUiState by authViewModel.uiState.collectAsState()

    var showSuccessDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val currentUser = when (authUiState) {
        is AuthUiState.Success -> (authUiState as AuthUiState.Success).user
        else -> null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Ringkasan",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundBlack,
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = BackgroundBlack,
        bottomBar = {
            Surface(
                color = BackgroundBlack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Home Button
                    OutlinedButton(
                        onClick = {
                            navController.navigate("customer_home") {
                                popUpTo("customer_home") { inclusive = true }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = AccentYellow
                        ),
                        border = androidx.compose.foundation.BorderStroke(2.dp, AccentYellow),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text(
                            text = "Home",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Pesan Button
                    Button(
                        onClick = {
                            if (currentUser != null) {
                                isLoading = true
                                val booking = Booking(
                                    customerId = currentUser.uid,
                                    customerName = currentUser.name,
                                    customerEmail = currentUser.email,
                                    capsterId = capsterId,
                                    capsterName = capsterName,
                                    bookingDate = selectedDate,
                                    bookingTime = selectedTime,
                                    status = "pending"
                                )

                                scope.launch {
                                    bookingViewModel.addBooking(
                                        booking = booking,
                                        onSuccess = {
                                            isLoading = false
                                            showSuccessDialog = true
                                        },
                                        onError = { error ->
                                            isLoading = false
                                            errorMessage = error
                                        }
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentYellow
                        ),
                        shape = RoundedCornerShape(24.dp),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Pesan",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Booking Summary Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AccentYellow.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = serviceName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AccentYellow,
                            modifier = Modifier.weight(1f)
                        )

                        Row {
                            IconButton(
                                onClick = { navController.navigateUp() }
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    "Edit",
                                    tint = AccentYellow
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = Color.LightGray.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(12.dp))

                    // Booking Details
                    BookingDetailRow(
                        icon = "👤",
                        label = "Capster",
                        value = capsterName
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    BookingDetailRow(
                        icon = "📅",
                        label = "Tanggal",
                        value = selectedDate
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    BookingDetailRow(
                        icon = "🕐",
                        label = "Jam",
                        value = "$selectedTime - ${calculateEndTime(selectedTime, serviceDuration)}"
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    BookingDetailRow(
                        icon = "⏱",
                        label = "Durasi",
                        value = serviceDuration
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    BookingDetailRow(
                        icon = "💰",
                        label = "Harga",
                        value = servicePrice
                    )
                }
            }

            if (!errorMessage.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = errorMessage!!,
                    color = Color.Red,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    // Success Dialog
    if (showSuccessDialog) {
        SuccessDialog(
            onDismiss = {
                showSuccessDialog = false
                navController.navigate("customer_home") {
                    popUpTo("customer_home") { inclusive = true }
                }
            }
        )
    }
}

@Composable
fun BookingDetailRow(
    icon: String,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row {
            Text(
                text = icon,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                color = TextBlack.copy(alpha = 0.7f),
                fontSize = 14.sp
            )
        }
        Text(
            text = value,
            color = TextBlack,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun SuccessDialog(
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Success Icon (checkmark in yellow circle)
                Surface(
                    modifier = Modifier.size(80.dp),
                    shape = RoundedCornerShape(40.dp),
                    color = AccentYellow
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = "✓",
                            color = Color.White,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Pesanan Berhasil",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextBlack
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentYellow
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text(
                        text = "Halaman Awal",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

fun calculateEndTime(startTime: String, duration: String): String {
    val minutes = duration.replace(" Menit", "").toIntOrNull() ?: 45
    val timeParts = startTime.split(".")
    val hour = timeParts[0].toInt()
    val minute = timeParts[1].toInt()

    val totalMinutes = hour * 60 + minute + minutes
    val endHour = (totalMinutes / 60) % 24
    val endMinute = totalMinutes % 60

    return String.format("%02d.%02d", endHour, endMinute)
}