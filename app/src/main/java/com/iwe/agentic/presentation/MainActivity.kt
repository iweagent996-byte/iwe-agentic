package com.iwe.agentic.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.iwe.agentic.presentation.navigation.AppNavigation
import com.iwe.agentic.presentation.ui.dashboard.DashboardViewModel
import com.iwe.agentic.ui.theme.IweAgenticTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            IweAgenticTheme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var showDashboard by remember { mutableStateOf(false) }

    if (showDashboard) {
        // FIX (PR #4): dulu DashboardContent lama yang tampil di sini,
        // jadi DashboardScreen baru + rute bot_army/dashboard23 di AppNavigation
        // tidak pernah terjangkau. Sekarang masuk lewat AppNavigation.
        AppNavigation()
    } else {
        WelcomeScreen(onStart = { showDashboard = true })
    }
}

@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.SmartToy,
            contentDescription = null,
            modifier = Modifier.size(120.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "IWE Agentic",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "AI Agent untuk Auto-Posting\nSocial Media",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = onStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text(
                text = "MULAI",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "v1.0.0",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardContent(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Status Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "✅ App Berjalan!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "IWE Agentic berhasil diinstall dan berjalan dengan baik di HP kamu.",
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Info Cards
            InfoCard(
                title = "🤖 Automation Engine",
                description = "Accessibility Service sudah siap untuk membaca layar dan melakukan aksi otomatis.",
                icon = Icons.Default.SmartToy
            )

            InfoCard(
                title = "📱 TikTok Automator",
                description = "Module untuk auto-posting ke TikTok sudah dibuat dan siap diintegrasikan.",
                icon = Icons.Default.VideoLibrary
            )

            InfoCard(
                title = "🧠 AI Integration",
                description = "Integrasi dengan ciora.id API akan ditambahkan di Phase 2.",
                icon = Icons.Default.Psychology
            )

            InfoCard(
                title = "📊 Dashboard",
                description = "Halaman ini adalah dashboard utama. Fitur lengkap akan ditambahkan bertahap.",
                icon = Icons.Default.Dashboard
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Phase 1.5: Automation Engine ✅ SELESAI!",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // ============ DEBUG SEMENTARA (Tahap 1) — HAPUS SEBELUM RILIS ============
            // Kartu ini hanya untuk Itik saat testing validasi selector
            // Instagram. Bukan fitur pengguna akhir.
            DebugDumpCard(dashboardViewModel = hiltViewModel())
        }
    }
}

@Composable
private fun DebugDumpCard(
    dashboardViewModel: DashboardViewModel
) {
    val clipboardManager = LocalClipboardManager.current
    val dumpResult by dashboardViewModel.dumpResult.collectAsState()
    val isDumping by dashboardViewModel.isDumping.collectAsState()
    val dumpStatus by dashboardViewModel.dumpStatus.collectAsState()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "DEBUG: Dump Screen Tree",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )

            Text(
                text = "Sementara, untuk validasi selector Instagram. Tekan tombol, lalu " +
                    "buka Instagram dan biarkan di depan — dump akan jalan sendiri " +
                    "begitu Instagram terdeteksi. " +
                    "Kembali ke sini untuk melihat & menyalin hasilnya.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onErrorContainer
            )

            Button(
                onClick = { dashboardViewModel.dumpScreenTree() },
                enabled = !isDumping,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isDumping) "Menunggu Instagram…" else "DEBUG: Dump Screen Tree"
                )
            }

            dumpStatus?.let { status ->
                Text(
                    text = status,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            dumpResult?.let { result ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = result,
                        fontSize = 12.sp
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(result))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "Salin Hasil")
                    }

                    OutlinedButton(
                        onClick = { dashboardViewModel.clearDumpResult() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "Hapus")
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        modifier = Modifier.fillMaxWidth()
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
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}