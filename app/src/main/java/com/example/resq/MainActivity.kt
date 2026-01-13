package com.example.resq

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import com.example.resq.ui.navigation.NavGraph
import com.example.resq.ui.theme.ResQTheme
import com.example.resq.utils.ThemeManager
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppContent()
        }
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val themeManager = ThemeManager.getInstance(context)
    var isDarkMode by remember { mutableStateOf(themeManager.isDarkModeEnabled()) }
    
    ResQTheme(darkTheme = isDarkMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val navController = rememberNavController()
            NavGraph(
                navController = navController,
                onThemeChange = { darkMode ->
                    isDarkMode = darkMode
                }
            )
        }
    }
}

fun makePhoneCall(context: Context, phoneNumber: String) {
    val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$phoneNumber"))
    context.startActivity(intent)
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
