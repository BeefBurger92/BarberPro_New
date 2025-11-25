package com.example.barberpro.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.barberpro.model.Service
import com.example.barberpro.viewmodel.AuthViewModel
import com.example.barberpro.viewmodel.CapsterViewModel
import com.example.barberpro.viewmodel.CapsterUiState

private val BackgroundBlack = Color(0xFF000000)
private val CardWhite = Color(0xFFFFFFFF)
private val TextBlack = Color(0xFF000000)
private val AccentYellow = Color(0xFFE9B702)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerHomeScreen(
    authViewModel: AuthViewModel,
    navController: NavController,
    onLogout: () -> Unit
) {
    val capsterViewModel: CapsterViewModel = viewModel()
    val capsterUiState by capsterViewModel.uiState.collectAsState()
    val authUiState by authViewModel.uiState.collectAsState()

    // Get current user info
    val currentUser = when (authUiState) {
        is com.example.barberpro.viewmodel.AuthUiState.Success ->
            (authUiState as com.example.barberpro.viewmodel.AuthUiState.Success).user
        else -> null
    }

    // Convert capsters to services
    val services = when (capsterUiState) {
        is CapsterUiState.Success -> {
            val capsters = (capsterUiState as CapsterUiState.Success).capsters
            capsters.flatMap { capster ->
                listOf(
                    Service(
                        id = "${capster.id}_man",
                        name = "Haircut & Style By ${capster.name}",
                        category = "Man",
                        duration = "45 Menit",
                        price = "Rp. 100.000",
                        photoUrl = capster.photoUrl,
                        capsterId = capster.id,
                        capsterName = capster.name
                    ),
                    Service(
                        id = "${capster.id}_woman",
                        name = "Haircut & Style By ${capster.name}",
                        category = "Women",
                        duration = "60 Menit",
                        price = "Rp. 100.000",
                        photoUrl = capster.photoUrl,
                        capsterId = capster.id,
                        capsterName = capster.name
                    )
                )
            }
        }
        else -> emptyList()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Pilih Jadwal Layanan",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundBlack,
                    titleContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = {
                        authViewModel.signOut()
                        onLogout()
                    }) {
                        Icon(Icons.Default.ExitToApp, "Logout", tint = Color.White)
                    }
                }
            )
        },
        containerColor = BackgroundBlack
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (capsterUiState) {
                is CapsterUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AccentYellow)
                    }
                }
                is CapsterUiState.Success -> {
                    if (services.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Belum ada layanan tersedia",
                                color = Color.White
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(services) { service ->
                                ServiceCard(
                                    service = service,
                                    onClick = {
                                        // Navigate to booking screen with service data
                                        navController.navigate(
                                            "select_time/${service.id}/${service.name}/${service.category}/${service.duration}/${service.price}/${service.capsterId}/${service.capsterName}"
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
                is CapsterUiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (capsterUiState as CapsterUiState.Error).message,
                            color = Color.Red
                        )
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
fun ServiceCard(
    service: Service,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Photo
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray)
            ) {
                if (service.photoUrl.isNotEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(service.photoUrl),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Service Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = service.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = AccentYellow,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${service.category} - ${service.duration}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextBlack.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
                Text(
                    text = service.price,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextBlack,
                    fontSize = 12.sp
                )
            }

            // Plus button
            Surface(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onClick),
                color = AccentYellow
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}