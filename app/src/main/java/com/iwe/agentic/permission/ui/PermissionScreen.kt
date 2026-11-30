package com.iwe.agentic.permission.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.iwe.agentic.permission.PermissionManager

/**
 * UI Screen untuk meminta dan menampilkan status permission
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionScreen(
    permissionManager: PermissionManager,
    onAllPermissionsGranted: () -> Unit
) {
    // Refresh status setiap kali screen muncul
    LaunchedEffect(Unit) {
        permissionManager.refreshAllPermissions()
    }

    // Cek apakah semua permission sudah granted
    val allGranted by remember {
        derivedStateOf {
            permissionManager.isOverlayGranted.value &&
                    permissionManager.isNotificationGranted.value &&
                    permissionManager.isAccessibilityGranted.value
        }
    }

    // Auto-navigate jika semua sudah granted
    LaunchedEffect(allGranted) {
        if (allGranted) {
            onAllPermissionsGranted()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Setup IWE Agentic") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Aktifkan Permission",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Aplikasi ini membutuhkan beberapa permission untuk melakukan automation posting ke social media.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Overlay Permission Card
            PermissionCard(
                title = "Display Over Other Apps",
                description = "Dibutuhkan untuk menampilkan floating bubble dan mengontrol layar.",
                icon = Icons.Default.Visibility,
                isGranted = permissionManager.isOverlayGranted.value,
                onGrantClick = { permissionManager.requestOverlayPermission() }
            )

            // Notification Permission Card
            PermissionCard(
                title = "Notifications",
                description = "Dibutuhkan untuk menampilkan status automation di notification bar.",
                icon = Icons.Default.Notifications,
                isGranted = permissionManager.isNotificationGranted.value,
                onGrantClick = { permissionManager.requestNotificationPermission() }
            )

            // Accessibility Permission Card
            PermissionCard(
                title = "Accessibility Service",
                description = "Dibutuhkan untuk membaca layar dan melakukan klik/scroll otomatis.",
                icon = Icons.Default.Accessibility,
                isGranted = permissionManager.isAccessibilityGranted.value,
                onGrantClick = { permissionManager.openAccessibilitySettings() }
            )

            Spacer(modifier = Modifier.weight(1f))

            // Refresh Button
            OutlinedButton(
                onClick = { permissionManager.refreshAllPermissions() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cek Ulang Status")
            }

            if (allGranted) {
                Button(
                    onClick = onAllPermissionsGranted,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Lanjut ke Dashboard")
                }
            }
        }
    }
}

@Composable
private fun PermissionCard(
    title: String,
    description: String,
    icon: ImageVector,
    isGranted: Boolean,
    onGrantClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isGranted)
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            else
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isGranted) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(40.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            if (isGranted) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Granted",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            } else {
                FilledTonalButton(onClick = onGrantClick) {
                    Text("Aktifkan")
                }
            }
        }
    }
}