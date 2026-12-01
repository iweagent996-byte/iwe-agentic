package com.iwe.agentic.presentation.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Dashboard Screen - Halaman utama IWE Agentic
 *
 * TODO: Tambahkan parameter Agent, Business saat class sudah dibuat
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onSettingsClick: () -> Unit = {},
    onAddBusinessClick: () -> Unit = {},
    onBotArmyClick: () -> Unit = {},
    onDashboard23Click: () -> Unit = {},
    onDebugClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "IWE Agentic",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings"
                        )
                    }
                },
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
            // Welcome Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.SmartToy,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Selamat Datang!",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "AI Agent untuk Auto-Posting Social Media",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Stats Section
            Text(
                text = "Statistik",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    title = "Agents",
                    value = "0",
                    icon = Icons.Default.SmartToy,
                    modifier = Modifier.weight(1f)
                )

                StatCard(
                    title = "Business",
                    value = "0",
                    icon = Icons.Default.Business,
                    modifier = Modifier.weight(1f)
                )

                StatCard(
                    title = "Tasks",
                    value = "0",
                    icon = Icons.Default.Task,
                    modifier = Modifier.weight(1f)
                )
            }

            // Quick Actions
            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth()
            )

            ActionCard(
                title = "Tambah Business",
                description = "Daftarkan akun social media",
                icon = Icons.Default.AddBusiness,
                onClick = onAddBusinessClick
            )

            ActionCard(
                title = "Buat Agent Baru",
                description = "Setup AI agent untuk automation",
                icon = Icons.Default.Add,
                onClick = { /* TODO */ }
            )

            ActionCard(
                title = "Lihat Jadwal",
                description = "Cek jadwal posting yang terjadwal",
                icon = Icons.Default.Schedule,
                onClick = { /* TODO */ }
            )

            // Pasukan Bot #22 + Dashboard #23
            ActionCard(
                title = "Pasukan Bot #22",
                description = "Kelola akun bot, fase warm-up, kill switch",
                icon = Icons.Default.Group,
                onClick = onBotArmyClick
            )

            ActionCard(
                title = "Dashboard #23",
                description = "Katalog, order, deposit, dan pengaturan panel",
                icon = Icons.Default.Store,
                onClick = onDashboard23Click
            )

            // DEBUG SEMENTARA (Tahap 1) — HAPUS SEBELUM RILIS
            // Jalan masuk ke layar dump lama (DashboardContent di MainActivity.kt),
            // masih dibutuhkan untuk validasi selector Instagram.
            ActionCard(
                title = "DEBUG: Dump Screen Tree",
                description = "Untuk validasi selector Instagram (sementara)",
                icon = Icons.Default.BugReport,
                onClick = onDebugClick
            )
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ActionCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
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

            Icon(
                Icons.Default.ArrowForward,
                contentDescription = null
            )
        }
    }
}
