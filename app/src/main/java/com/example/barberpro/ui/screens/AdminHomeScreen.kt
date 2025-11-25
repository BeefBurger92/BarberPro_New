package com.example.barberpro.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.barberpro.model.Capster
import com.example.barberpro.viewmodel.AuthViewModel
import com.example.barberpro.viewmodel.CapsterViewModel
import com.example.barberpro.viewmodel.CapsterUiState

private val BackgroundBlack = Color(0xFF000000)
private val CardWhite = Color(0xFFFFFFFF)
private val TextBlack = Color(0xFF000000)
private val AccentYellow = Color(0xFFE9B702)
private val ErrorRed = Color(0xFFD32F2F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(
    viewModel: AuthViewModel,
    onLogout: () -> Unit
) {
    val capsterViewModel: CapsterViewModel = viewModel()
    val capsterUiState by capsterViewModel.uiState.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var selectedCapster by remember { mutableStateOf<Capster?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Dashboard", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AccentYellow,
                    titleContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = {
                        viewModel.signOut()
                        onLogout()
                    }) {
                        Icon(Icons.Default.ExitToApp, "Logout", tint = Color.White)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = AccentYellow
            ) {
                Icon(Icons.Default.Add, "Tambah Capster", tint = Color.White)
            }
        },
        containerColor = BackgroundBlack
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Kelola Capster",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            when (capsterUiState) {
                is CapsterUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AccentYellow)
                    }
                }
                is CapsterUiState.Success -> {
                    val capsters = (capsterUiState as CapsterUiState.Success).capsters
                    if (capsters.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Belum ada capster. Tambah yang pertama!", color = Color.White)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(capsters) { capster ->
                                CapsterCard(
                                    capster = capster,
                                    onEdit = {
                                        selectedCapster = capster
                                        showEditDialog = true
                                    },
                                    onDelete = {
                                        capsterViewModel.deleteCapster(
                                            capsterId = capster.id,
                                            onSuccess = {},
                                            onError = { errorMessage = it }
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
                is CapsterUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = (capsterUiState as CapsterUiState.Error).message,
                            color = ErrorRed
                        )
                    }
                }
                else -> {}
            }

            if (!errorMessage.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = errorMessage!!, color = ErrorRed)
            }
        }
    }

    if (showAddDialog) {
        AddCapsterDialog(
            onDismiss = { showAddDialog = false },
            onSave = { capster ->
                capsterViewModel.addCapster(
                    capster = capster,
                    onSuccess = { showAddDialog = false },
                    onError = { errorMessage = it }
                )
            }
        )
    }

    if (showEditDialog && selectedCapster != null) {
        EditCapsterDialog(
            capster = selectedCapster!!,
            onDismiss = {
                showEditDialog = false
                selectedCapster = null
            },
            onSave = { updated ->
                capsterViewModel.updateCapster(
                    capster = updated,
                    onSuccess = {
                        showEditDialog = false
                        selectedCapster = null
                    },
                    onError = { errorMessage = it }
                )
            }
        )
    }
}

@Composable
fun CapsterCard(
    capster: Capster,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AccentYellow.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = capster.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextBlack
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Jam: ${capster.workHours}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextBlack.copy(alpha = 0.7f)
                )
                Text(
                    text = "Hari: ${capster.availableDays.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextBlack.copy(alpha = 0.7f)
                )
            }

            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, "Edit", tint = AccentYellow)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Delete", tint = ErrorRed)
            }
        }
    }
}

@Composable
fun AddCapsterDialog(
    onDismiss: () -> Unit,
    onSave: (Capster) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var photoUrl by remember { mutableStateOf("") }
    var workHours by remember { mutableStateOf("09:00 - 17:00") }
    var selectedDays by remember { mutableStateOf(setOf<String>()) }

    val daysOfWeek = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Capster", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Capster") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = photoUrl,
                    onValueChange = { photoUrl = it },
                    label = { Text("URL Foto (opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = workHours,
                    onValueChange = { workHours = it },
                    label = { Text("Jam Kerja") },
                    placeholder = { Text("09:00 - 17:00") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text("Hari Tersedia:", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))

                daysOfWeek.forEach { day ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selectedDays.contains(day),
                            onCheckedChange = {
                                selectedDays = if (it) {
                                    selectedDays + day
                                } else {
                                    selectedDays - day
                                }
                            }
                        )
                        Text(day)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            Capster(
                                name = name.trim(),
                                photoUrl = photoUrl.trim(),
                                workHours = workHours.trim(),
                                availableDays = selectedDays.toList()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentYellow)
            ) {
                Text("Simpan", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun EditCapsterDialog(
    capster: Capster,
    onDismiss: () -> Unit,
    onSave: (Capster) -> Unit
) {
    var name by remember { mutableStateOf(capster.name) }
    var photoUrl by remember { mutableStateOf(capster.photoUrl) }
    var workHours by remember { mutableStateOf(capster.workHours) }
    var selectedDays by remember { mutableStateOf(capster.availableDays.toSet()) }

    val daysOfWeek = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Capster", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Capster") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = photoUrl,
                    onValueChange = { photoUrl = it },
                    label = { Text("URL Foto (opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = workHours,
                    onValueChange = { workHours = it },
                    label = { Text("Jam Kerja") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text("Hari Tersedia:", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))

                daysOfWeek.forEach { day ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selectedDays.contains(day),
                            onCheckedChange = {
                                selectedDays = if (it) {
                                    selectedDays + day
                                } else {
                                    selectedDays - day
                                }
                            }
                        )
                        Text(day)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            capster.copy(
                                name = name.trim(),
                                photoUrl = photoUrl.trim(),
                                workHours = workHours.trim(),
                                availableDays = selectedDays.toList()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentYellow)
            ) {
                Text("Simpan", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}