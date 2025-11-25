package com.example.barberpro.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import java.text.SimpleDateFormat
import java.util.*

private val BackgroundBlack = Color(0xFF000000)
private val CardWhite = Color(0xFFFFFFFF)
private val TextBlack = Color(0xFF000000)
private val AccentYellow = Color(0xFFE9B702)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectTimeScreen(
    navController: NavController,
    serviceId: String,
    serviceName: String,
    serviceCategory: String,
    serviceDuration: String,
    servicePrice: String,
    capsterId: String,
    capsterName: String
) {
    var selectedDate by remember { mutableStateOf("") }
    var selectedTime by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()

    // Time slots sesuai gambar
    val morningSlots = listOf("07.00", "08.00", "09.00", "10.00")
    val afternoonSlots = listOf("12.00", "13.00", "14.00")
    val eveningSlots = listOf("19.00", "20.00", "20.30", "21.00", "21.30", "22.00")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Pilih Jam Layanan",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundBlack
                )
            )
        },
        containerColor = BackgroundBlack
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Service Info Card dengan foto circular
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Circular Photo Placeholder
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(Color.LightGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = capsterName.take(1),
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Service Details
                    Column {
                        Text(
                            text = serviceName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AccentYellow,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$serviceCategory - $serviceDuration",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextBlack.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                        Text(
                            text = servicePrice,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextBlack,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Pilih Tanggal Button
            Button(
                onClick = { showDatePicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentYellow
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (selectedDate.isEmpty()) "Pilih Tanggal" else selectedDate,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // PAGI Section
            Text(
                text = "PAGI",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                morningSlots.forEach { time ->
                    TimeSlotButton(
                        time = time,
                        isSelected = selectedTime == time,
                        onClick = { selectedTime = time },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // SIANG Section
            Text(
                text = "SIANG",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                afternoonSlots.forEach { time ->
                    TimeSlotButton(
                        time = time,
                        isSelected = selectedTime == time,
                        onClick = { selectedTime = time },
                        modifier = Modifier.weight(1f)
                    )
                }
                // Empty space untuk alignment
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // MALAM Section
            Text(
                text = "MALAM",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            // 2 baris untuk evening slots
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Baris pertama: 19.00, 20.00, 20.30, 21.00
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    eveningSlots.take(4).forEach { time ->
                        TimeSlotButton(
                            time = time,
                            isSelected = selectedTime == time,
                            onClick = { selectedTime = time },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Baris kedua: 21.30, 22.00
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    eveningSlots.drop(4).forEach { time ->
                        TimeSlotButton(
                            time = time,
                            isSelected = selectedTime == time,
                            onClick = { selectedTime = time },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    // Fill remaining space
                    Spacer(modifier = Modifier.weight(2f))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Tambahkan Button
            Button(
                onClick = {
                    if (selectedDate.isNotEmpty() && selectedTime.isNotEmpty()) {
                        // Encode parameters untuk navigation
                        navController.navigate(
                            "booking_summary/$serviceId/${serviceName.replace("/", "-")}/$serviceCategory/$serviceDuration/${servicePrice.replace(".", "")}/$capsterId/${capsterName.replace("/", "-")}/$selectedDate/$selectedTime"
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentYellow,
                    disabledContainerColor = Color.Gray
                ),
                shape = RoundedCornerShape(25.dp),
                enabled = selectedDate.isNotEmpty() && selectedTime.isNotEmpty()
            ) {
                Text(
                    text = "Tambahkan",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // DatePicker Dialog
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        selectedDate = sdf.format(Date(millis))
                    }
                    showDatePicker = false
                }) {
                    Text("OK", color = AccentYellow, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal", color = TextBlack)
                }
            },
            colors = DatePickerDefaults.colors(
                containerColor = CardWhite
            )
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    selectedDayContainerColor = AccentYellow,
                    todayContentColor = AccentYellow,
                    todayDateBorderColor = AccentYellow
                )
            )
        }
    }
}

@Composable
fun TimeSlotButton(
    time: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(45.dp)
            .border(
                width = 1.5.dp,
                color = if (isSelected) AccentYellow else Color.LightGray.copy(alpha = 0.5f),
                shape = RoundedCornerShape(8.dp)
            ),
        color = if (isSelected) AccentYellow else Color.Transparent,
        shape = RoundedCornerShape(8.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = time,
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.9f),
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}