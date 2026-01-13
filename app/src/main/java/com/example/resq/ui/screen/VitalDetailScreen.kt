package com.example.resq.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.resq.data.database.ResQDatabase
import com.example.resq.data.model.VitalRecord
import com.example.resq.data.model.VitalType
import com.example.resq.data.repository.VitalRepository
import com.example.resq.ui.viewmodel.VitalDetailViewModel
import com.example.resq.ui.viewmodel.VitalDetailViewModelFactory
import com.example.resq.ui.components.SimpleLineChart
import com.example.resq.utils.VitalStatusCalculator
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VitalDetailScreen(
    navController: NavController,
    vitalType: VitalType
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val database = ResQDatabase.getDatabase(context)
    val repository = VitalRepository(database.vitalRecordDao())
    val factory = VitalDetailViewModelFactory(repository, vitalType)
    val viewModel: VitalDetailViewModel = viewModel(factory = factory)
    
    val records by viewModel.records.collectAsState(initial = emptyList())
    var showAddDialog by remember { mutableStateOf(false) }
    val latestRecord = records.firstOrNull()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = getVitalName(vitalType),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (latestRecord != null) {
                            Text(
                                text = "Last updated: ${formatTimestamp(latestRecord.timestamp)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    FilledTonalButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Current Value Card
            if (latestRecord != null) {
                item {
                    CurrentValueCard(
                        record = latestRecord,
                        vitalType = vitalType
                    )
                }
            }
            
            // Trend Chart
            if (records.size > 1) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Trend Analysis",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Last 30 days",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            SimpleLineChart(
                                records = records.takeLast(30).reversed(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
            
            // Records List Header
            if (records.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "History",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${records.size} records",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            // Records List
            items(records) { record ->
                ModernRecordItem(
                    record = record,
                    vitalType = vitalType,
                    onDelete = { viewModel.deleteRecord(record) }
                )
            }
            
            // Empty State
            if (records.isEmpty()) {
                item {
                    EmptyStateCard(
                        vitalType = vitalType,
                        onAddClick = { showAddDialog = true }
                    )
                }
            }
        }
    }
    
    if (showAddDialog) {
        ModernAddRecordDialog(
            vitalType = vitalType,
            onDismiss = { showAddDialog = false },
            onConfirm = { record ->
                viewModel.insertRecord(record)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun CurrentValueCard(
    record: VitalRecord,
    vitalType: VitalType
) {
    val status = VitalStatusCalculator.getStatus(vitalType, record.value, record.value2)
    val statusColor = VitalStatusCalculator.getStatusColor(status)
    val statusColorObj = Color(statusColor)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Current Reading",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = formatVitalValue(vitalType, record),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = statusColorObj.copy(alpha = 0.2f),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(statusColorObj.copy(alpha = 0.3f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = status.name.take(1),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = statusColorObj
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ModernRecordItem(
    record: VitalRecord,
    vitalType: VitalType,
    onDelete: () -> Unit
) {
    val status = VitalStatusCalculator.getStatus(vitalType, record.value, record.value2)
    val statusColor = VitalStatusCalculator.getStatusColor(status)
    val statusColorObj = Color(statusColor)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status Indicator
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(statusColorObj)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = formatVitalValue(vitalType, record),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatTimestamp(record.timestamp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!record.notes.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = record.notes!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    vitalType: VitalType,
    onAddClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No records yet",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Start tracking your ${getVitalName(vitalType).lowercase()} to see trends and insights",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onAddClick,
                modifier = Modifier.fillMaxWidth(0.7f)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add First Record", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ModernAddRecordDialog(
    vitalType: VitalType,
    onDismiss: () -> Unit,
    onConfirm: (VitalRecord) -> Unit
) {
    var value1 by remember { mutableStateOf("") }
    var value2 by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                "Add ${getVitalName(vitalType)} Record",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = value1,
                    onValueChange = { value1 = it },
                    label = { Text(getValueLabel1(vitalType)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                if (vitalType == VitalType.BLOOD_PRESSURE) {
                    OutlinedTextField(
                        value = value2,
                        onValueChange = { value2 = it },
                        label = { Text("Diastolic (mmHg)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val v1 = value1.toDoubleOrNull() ?: return@Button
                    val v2 = value2.toDoubleOrNull()
                    val record = VitalRecord(
                        vitalType = vitalType,
                        value = v1,
                        value2 = v2,
                        unit = getUnit(vitalType),
                        notes = notes.takeIf { it.isNotEmpty() }
                    )
                    onConfirm(record)
                },
                enabled = value1.isNotEmpty() && value1.toDoubleOrNull() != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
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

fun getVitalName(type: VitalType): String {
    return when (type) {
        VitalType.HEART_RATE -> "Heart Rate"
        VitalType.BLOOD_PRESSURE -> "Blood Pressure"
        VitalType.TEMPERATURE -> "Temperature"
        VitalType.OXYGEN -> "Oxygen"
        VitalType.RESPIRATORY_RATE -> "Respiratory Rate"
        VitalType.BLOOD_GLUCOSE -> "Blood Glucose"
        VitalType.WEIGHT -> "Weight"
    }
}

fun formatVitalValue(type: VitalType, record: VitalRecord): String {
    return when (type) {
        VitalType.HEART_RATE -> "${record.value.toInt()} BPM"
        VitalType.BLOOD_PRESSURE -> "${record.value.toInt()}/${record.value2?.toInt() ?: 0} mmHg"
        VitalType.TEMPERATURE -> "${String.format("%.1f", record.value)}°F"
        VitalType.OXYGEN -> "${record.value.toInt()}%"
        VitalType.RESPIRATORY_RATE -> "${record.value.toInt()} /min"
        VitalType.BLOOD_GLUCOSE -> "${record.value.toInt()} ${record.unit}"
        VitalType.WEIGHT -> "${String.format("%.1f", record.value)} ${record.unit}"
    }
}

fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

fun getValueLabel1(vitalType: VitalType): String {
    return when (vitalType) {
        VitalType.HEART_RATE -> "Heart Rate (BPM)"
        VitalType.BLOOD_PRESSURE -> "Systolic (mmHg)"
        VitalType.TEMPERATURE -> "Temperature (°F)"
        VitalType.OXYGEN -> "Oxygen (%)"
        VitalType.RESPIRATORY_RATE -> "Respiratory Rate (/min)"
        VitalType.BLOOD_GLUCOSE -> "Blood Glucose (mg/dL)"
        VitalType.WEIGHT -> "Weight (lbs)"
    }
}

fun getUnit(vitalType: VitalType): String {
    return when (vitalType) {
        VitalType.HEART_RATE -> "BPM"
        VitalType.BLOOD_PRESSURE -> "mmHg"
        VitalType.TEMPERATURE -> "°F"
        VitalType.OXYGEN -> "%"
        VitalType.RESPIRATORY_RATE -> "/min"
        VitalType.BLOOD_GLUCOSE -> "mg/dL"
        VitalType.WEIGHT -> "lbs"
    }
}
