package com.iwe.agentic.presentation.ui.dashboard23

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.iwe.agentic.domain.model.BotOrder
import com.iwe.agentic.domain.model.ServiceCatalogItem

/**
 * Dashboard #23 (Tahap 4): katalog layanan, buat order, daftar
 * order + progres terverifikasi, deposit manual, dan pengaturan
 * harga (CONTOH) + kebijakan refill / refund.
 *
 * Semua harga di layar ini bertanda CONTOH — harga jual belum
 * diputuskan iwe. Deposit MANUAL: tidak ada payment gateway;
 * admin mengonfirmasi transfer setelah cek mutasi.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Dashboard23Screen(
    viewModel: Dashboard23ViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val catalog by viewModel.catalog.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val deposits by viewModel.deposits.collectAsState()
    val balance by viewModel.balance.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val selectedOrder by viewModel.selectedOrder.collectAsState()
    val orderTasks by viewModel.orderTasks.collectAsState()
    val orderLogs by viewModel.orderLogs.collectAsState()
    val message by viewModel.message.collectAsState()
    val isBusy by viewModel.isBusy.collectAsState()

    var selectedServiceId by remember { mutableStateOf<String?>(null) }
    var target by remember { mutableStateOf("") }
    var quantityText by remember { mutableStateOf("100") }
    var perSessionText by remember { mutableStateOf("50") }
    var intervalText by remember { mutableStateOf("6") }
    var depositAmountText by remember { mutableStateOf("") }
    var depositNote by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Dashboard #23 — Panel SMM", fontWeight = FontWeight.Bold) })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            message?.let { msg ->
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(msg, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            // Saldo + deposit manual
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Saldo Deposit (terkonfirmasi): Rp$balance", fontWeight = FontWeight.Bold)
                        Text(
                            text = "Deposit MANUAL — pelanggan transfer di luar aplikasi, " +
                                "admin konfirmasi setelah cek mutasi. PENDING tidak bisa dipakai.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = depositAmountText,
                            onValueChange = { depositAmountText = it.filter { c -> c.isDigit() } },
                            label = { Text("Jumlah deposit (Rp)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = depositNote,
                            onValueChange = { depositNote = it },
                            label = { Text("Catatan (mis. Transfer BCA)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                viewModel.addDeposit(depositAmountText.toLongOrNull() ?: 0L, depositNote)
                                depositAmountText = ""
                                depositNote = ""
                            },
                            enabled = depositAmountText.isNotBlank()
                        ) { Text("Catat Deposit (PENDING)") }
                    }
                }
            }
            items(deposits.filter { it.status.name == "PENDING" }, key = { it.id }) { deposit ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Deposit Rp${deposit.amount} — ${deposit.status}", fontWeight = FontWeight.Bold)
                            Text(deposit.note, style = MaterialTheme.typography.bodySmall)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { viewModel.confirmDeposit(deposit.id) }) { Text("Konfirmasi") }
                            OutlinedButton(onClick = { viewModel.rejectDeposit(deposit.id) }) { Text("Tolak") }
                        }
                    }
                }
            }

            // Katalog
            item {
                Text("Katalog Layanan — harga CONTOH, bisa diubah admin", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
            items(catalog, key = { it.id }) { service ->
                ServiceCard(
                    service = service,
                    isSelected = selectedServiceId == service.id,
                    onSelect = { selectedServiceId = service.id },
                    onPriceChange = { price -> viewModel.updateServicePrice(service.id, price) }
                )
            }

            // Buat order
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Buat Order", fontWeight = FontWeight.Bold)
                        val service = catalog.firstOrNull { it.id == selectedServiceId }
                        Text(
                            text = if (service != null) "Layanan: ${service.name} (Rp${service.pricePerUnitExample}/unit — CONTOH)"
                            else "Pilih layanan di atas dulu.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = target,
                            onValueChange = { target = it },
                            label = { Text("Target username / video (tanpa @)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = quantityText,
                            onValueChange = { quantityText = it.filter { c -> c.isDigit() } },
                            label = { Text("Jumlah unit") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = perSessionText,
                                onValueChange = { perSessionText = it.filter { c -> c.isDigit() } },
                                label = { Text("Per sesi") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = intervalText,
                                onValueChange = { intervalText = it.filter { c -> c.isDigit() } },
                                label = { Text("Interval (jam)") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                val sid = selectedServiceId ?: return@Button
                                viewModel.createOrder(
                                    sid, target,
                                    quantityText.toIntOrNull() ?: 0,
                                    perSessionText.toIntOrNull() ?: 50,
                                    intervalText.toIntOrNull() ?: 6
                                )
                            },
                            enabled = selectedServiceId != null && target.isNotBlank()
                        ) { Text("Buat Order") }
                    }
                }
            }

            // Daftar order
            item {
                Text("Order (${orders.size})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Progres dihitung HANYA dari aksi COMPLETED terverifikasi. " +
                        "UNVERIFIED tidak pernah ditampilkan sebagai selesai.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            items(orders, key = { it.id }) { order ->
                OrderCard(
                    order = order,
                    isSelected = selectedOrder?.id == order.id,
                    isBusy = isBusy,
                    onSelect = { viewModel.selectOrder(order) },
                    onRun = { viewModel.runOrder(order.id) },
                    onRefund = { viewModel.markOrderRefunded(order.id) }
                )
            }

            // Detail order terpilih
            selectedOrder?.let { order ->
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Detail order ${order.target}", fontWeight = FontWeight.Bold)
                            Text("Status: ${order.status} • Terverifikasi: ${order.completedVerified}/${order.quantity}")
                            Text("Drip-feed: ${order.perSessionQuantity} unit / ${order.sessionIntervalHours} jam")
                            Text("Estimasi biaya (CONTOH): Rp${order.estimatedCostExample}")
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Tugas per akun:", fontWeight = FontWeight.Bold)
                            orderTasks.forEach { task ->
                                Text(
                                    "@${task.botAccountUsername}: ${task.completedVerified}/${task.quantity} — ${task.status}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            if (orderTasks.isEmpty()) Text("Belum ada tugas (order belum dipecah).", style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Log aksi:", fontWeight = FontWeight.Bold)
                            orderLogs.take(20).forEach { log ->
                                Text(log, style = MaterialTheme.typography.bodySmall)
                            }
                            if (orderLogs.isEmpty()) Text("Belum ada log.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // Pengaturan
            settings?.let { s ->
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Pengaturan (admin)", fontWeight = FontWeight.Bold)
                            Text("Kebijakan refill: ${s.refillPolicy}", style = MaterialTheme.typography.bodySmall)
                            Text("Kebijakan refund: ${s.refundPolicy}", style = MaterialTheme.typography.bodySmall)
                            Text("Per sesi default: ${s.defaultPerSession} unit / ${s.defaultIntervalHours} jam")
                            Text("Terima order baru: ${if (s.allowNewOrders) "Ya" else "Tidak"}")
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(onClick = {
                                viewModel.saveSettings(s.copy(allowNewOrders = !s.allowNewOrders))
                            }) {
                                Text(if (s.allowNewOrders) "Tutup Order Baru" else "Buka Order Baru")
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Kembali")
                }
            }
        }
    }
}

@Composable
private fun ServiceCard(
    service: ServiceCatalogItem,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onPriceChange: (Long) -> Unit
) {
    var priceText by remember(service.id) { mutableStateOf(service.pricePerUnitExample.toString()) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
        ),
        onClick = onSelect
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(service.name, fontWeight = FontWeight.Bold)
            Text(service.description, style = MaterialTheme.typography.bodySmall)
            Text("Rp${service.pricePerUnitExample}/unit (CONTOH) • ${service.minQuantity}–${service.maxQuantity} unit", style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { c -> c.isDigit() } },
                    label = { Text("Harga CONTOH / unit") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedButton(onClick = { onPriceChange(priceText.toLongOrNull() ?: 0L) }) {
                    Text("Ubah")
                }
            }
        }
    }
}

@Composable
private fun OrderCard(
    order: BotOrder,
    isSelected: Boolean,
    isBusy: Boolean,
    onSelect: () -> Unit,
    onRun: () -> Unit,
    onRefund: () -> Unit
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
            Text("${order.action} ${order.target}", fontWeight = FontWeight.Bold)
            Text(
                "Terverifikasi ${order.completedVerified}/${order.quantity} • ${order.status}",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onRun, enabled = !isBusy) { Text("Jalankan Sesi") }
                OutlinedButton(onClick = onRefund) { Text("Refund") }
            }
        }
    }
}
