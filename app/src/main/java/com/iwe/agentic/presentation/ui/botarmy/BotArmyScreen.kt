package com.iwe.agentic.presentation.ui.botarmy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.iwe.agentic.domain.model.BotAccount

/**
 * Layar Pasukan Bot #22 (Tahap 2-3): daftar akun, tambah akun,
 * jeda / lanjutkan, naik fase, kill switch, dan log per akun.
 * Tidak ada kolom password / email di layar ini — kredensial akun
 * tetap di Sheets inventaris iwe, di luar aplikasi.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BotArmyScreen(
    viewModel: BotArmyViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val accounts by viewModel.accounts.collectAsState()
    val stopped by viewModel.killSwitchStopped.collectAsState()
    val message by viewModel.message.collectAsState()
    val isBusy by viewModel.isBusy.collectAsState()
    val selected by viewModel.selectedAccount.collectAsState()
    val logs by viewModel.accountLogs.collectAsState()

    var newUsername by remember { mutableStateOf("") }
    var warningText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Pasukan Bot #22", fontWeight = FontWeight.Bold) })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Kill switch
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (stopped) MaterialTheme.colorScheme.errorContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (stopped) "⛔ STOP SEMUA AKTIF" else "▶ Pasukan berjalan",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Kill switch menghentikan semua rencana. " +
                                "Setelah ditekan, hanya tombol Lanjutkan yang bisa menyalakan lagi.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.stopAll() },
                                enabled = !stopped,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                            ) { Text("STOP SEMUA") }
                            OutlinedButton(
                                onClick = { viewModel.resumeAll() },
                                enabled = stopped
                            ) { Text("Lanjutkan") }
                        }
                    }
                }
            }

            message?.let { msg ->
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = msg,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // Tambah akun
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Tambah Akun Bot", fontWeight = FontWeight.Bold)
                        Text(
                            text = "Akun baru mulai di fase Persiapan (belum ada aksi otomatis). " +
                                "Login akun dilakukan manual di HP — aplikasi tidak menyimpan password.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newUsername,
                            onValueChange = { newUsername = it },
                            label = { Text("Username TikTok (tanpa @)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                viewModel.addAccount(newUsername)
                                newUsername = ""
                            },
                            enabled = newUsername.isNotBlank()
                        ) { Text("Tambah Akun") }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(onClick = { viewModel.promoteEligible() }) {
                            Text("Cek Naik Fase (semua akun)")
                        }
                    }
                }
            }

            // Daftar akun
            item {
                Text(
                    "Akun (${accounts.size}) — hanya akun SEHAT yang dipakai scheduler",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(accounts, key = { it.id }) { account ->
                AccountCard(
                    account = account,
                    isSelected = selected?.id == account.id,
                    onSelect = { viewModel.selectAccount(account) },
                    onPause = { viewModel.pauseAccount(account.id) },
                    onResume = { viewModel.resumeAccount(account.id) },
                    onDelete = { viewModel.deleteAccount(account.id) }
                )
            }

            // Detail akun terpilih + log
            selected?.let { account ->
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Detail @${account.username}", fontWeight = FontWeight.Bold)
                            Text("Fase: ${account.phase} • Kesehatan: ${account.health}")
                            Text("Follow hari ini: ${account.followsToday} • Like hari ini: ${account.likesToday}")
                            Text("Jam aktif: ${account.activeStartHour}.00–${account.activeEndHour}.00 • Sesi/hari: ${account.sessionsPerDay}")
                            Text("Peringatan: ${account.warningCount}" +
                                (account.cooldownUntil?.let { " • Cooldown sampai $it" } ?: ""))
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = warningText,
                                onValueChange = { warningText = it },
                                label = { Text("Catat peringatan manual (mis. dibatasi TikTok)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    viewModel.recordWarning(account.id, warningText)
                                    warningText = ""
                                },
                                enabled = warningText.isNotBlank()
                            ) { Text("Catat Peringatan") }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Log aksi terakhir:", fontWeight = FontWeight.Bold)
                            logs.take(20).forEach { log ->
                                Text(
                                    text = "${log.time} — ${log.text}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            if (logs.isEmpty()) Text("Belum ada log.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            item {
                OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Kembali")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isBusy) "Sesi sedang berjalan…" else "",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun AccountCard(
    account: BotAccount,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
        ),
        onClick = onSelect
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("@${account.username}", fontWeight = FontWeight.Bold)
            Text(
                text = "Fase ${account.phase} • ${account.health} • " +
                    "follow ${account.followsToday} • like ${account.likesToday}",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onPause) { Text("Jeda") }
                OutlinedButton(onClick = onResume) { Text("Lanjut") }
                OutlinedButton(onClick = onDelete) { Text("Hapus") }
            }
        }
    }
}
