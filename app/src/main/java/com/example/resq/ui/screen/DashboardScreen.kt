package com.example.resq.ui.screen

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.resq.data.model.VitalStatus
import com.example.resq.makePhoneCall
import com.example.resq.ui.voice.VoiceCommand
import com.example.resq.ui.voice.VoiceCommandHandler
import com.example.resq.utils.FirebaseManager
import com.example.resq.utils.VitalStatusCalculator
import com.example.resq.utils.Vitals
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val vitals by FirebaseManager.getVitals().collectAsState(initial = Vitals())

    var showEmergencyDialog by remember { mutableStateOf(false) }
    var showConcernDialog by remember { mutableStateOf(false) }

    // Voice command handler
    val onVoiceCommand: (VoiceCommand) -> Unit = { command ->
        when (command) {
            is VoiceCommand.NavigateToVital -> {
                navController.navigate("vital_detail/${command.type.name}")
            }
            VoiceCommand.NavigateToDashboard -> {}
            VoiceCommand.Emergency -> {
                showEmergencyDialog = true
            }
        }
    }

    val voiceHandler = remember {
        VoiceCommandHandler(context, onVoiceCommand)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Health Dashboard",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Monitor your vital signs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                actions = {
                    IconButton(onClick = { voiceHandler.startListening() }) {
                        Icon(
                            Icons.Default.RecordVoiceOver,
                            contentDescription = "Voice Command",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { showConcernDialog = true }) {
                        Icon(
                            Icons.Default.SupervisorAccount,
                            contentDescription = "Concern",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { navController.navigate("profile") }) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showEmergencyDialog = true },
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Icon(
                    Icons.Default.Phone,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Emergency", fontWeight = FontWeight.Bold)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Your Vitals Overview",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Real-time vital signs from Firebase",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }

            // Vitals Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    ModernVitalCard(
                        vitalName = "Heart Rate",
                        vitalValue = vitals.HeartRate ?: "N/A",
                        vitalUnit = "BPM",
                        onClick = { /*TODO*/ }
                    )
                }
                item {
                    ModernVitalCard(
                        vitalName = "Oxygen Level",
                        vitalValue = vitals.SpO2 ?: "N/A",
                        vitalUnit = "%",
                        onClick = { /*TODO*/ }
                    )
                }
                item {
                    ModernVitalCard(
                        vitalName = "Temperature",
                        vitalValue = vitals.BodyTemperature ?: "N/A",
                        vitalUnit = "°F",
                        onClick = { /*TODO*/ }
                    )
                }
                item {
                    ModernVitalCard(
                        vitalName = "ECG",
                        vitalValue = vitals.ECG ?: "N/A",
                        vitalUnit = "mV",
                        onClick = { /*TODO*/ }
                    )
                }
            }
        }
    }

    if (showEmergencyDialog) {
        ModernEmergencyDialog(
            onDismiss = { showEmergencyDialog = false },
            onConfirm = {
                showEmergencyDialog = false
                makePhoneCall(context, "999") // Replace with your emergency number
            }
        )
    }

    if (showConcernDialog) {
        ConcernDialog(onDismiss = { showConcernDialog = false })
    }
}

@Composable
fun ConcernDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Concerned People",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text("You haven't added anyone to your concern list yet.")
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun ModernVitalCard(
    vitalName: String,
    vitalValue: Any,
    vitalUnit: String,
    onClick: () -> Unit
) {
    val status = VitalStatus.NORMAL //TODO: Implement status calculation

    val statusColor = VitalStatusCalculator.getStatusColor(status)
    val statusColorObj = Color(statusColor)

    val icon = Icons.Default.Add //TODO: Implement icon selection
    val hasData = vitalValue != "N/A"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (hasData) 6.dp else 2.dp,
            pressedElevation = 12.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Background gradient for status
            if (hasData && status != VitalStatus.NORMAL) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    statusColorObj.copy(alpha = 0.1f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Surface(
                        shape = CircleShape,
                        color = statusColorObj.copy(alpha = 0.2f),
                        modifier = Modifier.size(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(statusColorObj, CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Content
                Column {
                    Text(
                        text = vitalName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (hasData) {
                        Text(
                            text = "$vitalValue $vitalUnit",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        //Text(
                        //    text = formatTimestamp(record.timestamp),
                        //    style = MaterialTheme.typography.bodySmall,
                        //    color = MaterialTheme.colorScheme.onSurfaceVariant
                        //)
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Add Data",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ModernEmergencyDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val context = LocalContext.current
    val callPermissionState = rememberPermissionState(android.Manifest.permission.CALL_PHONE)

    var countdown by remember { mutableStateOf(3) }
    var isCountingDown by remember { mutableStateOf(true) }

    val scale by animateFloatAsState(
        targetValue = if (countdown <= 1) 1.2f else 1f,
        animationSpec = tween(300),
        label = "countdown_scale"
    )

    LaunchedEffect(isCountingDown) {
        if (isCountingDown && countdown > 0) {
            kotlinx.coroutines.delay(1000)
            countdown--
            if (countdown == 0) {
                isCountingDown = false
                if (callPermissionState.status.isGranted) {
                    onConfirm()
                } else {
                    callPermissionState.launchPermissionRequest()
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Default.Phone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    "Emergency Call",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Calling emergency services in...",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(120.dp)
                        .scale(scale)
                        .background(
                            MaterialTheme.colorScheme.errorContainer,
                            CircleShape
                        )
                ) {
                    Text(
                        text = "$countdown",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (callPermissionState.status.isGranted) {
                        onConfirm()
                    } else {
                        callPermissionState.launchPermissionRequest()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Phone, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Call Now", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun EmergencyCallButton(emergencyContact: String) {
    val context = LocalContext.current
    val callPermissionState = rememberPermissionState(android.Manifest.permission.CALL_PHONE)

    Button(onClick = {
        if (callPermissionState.status.isGranted) {
            // Permission is granted, make the call
            makePhoneCall(context, emergencyContact)
        } else {
            // Permission not granted, request it
            callPermissionState.launchPermissionRequest()
        }
    }) { // Add a closing parenthesis here
        Icon(
            imageVector = Icons.Default.Call,
            contentDescription = "Call Icon"
        )
        Text(text = "Call for Help", modifier = Modifier.padding(start = 8.dp))
    }
}

fun makePhoneCall(context: Context, phoneNumber: String) {
    val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$phoneNumber"))
    context.startActivity(intent)
}
