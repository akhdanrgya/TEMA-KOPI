package com.tema.store.module_order.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PinDrop
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.tema.store.core.network.OrderDto
import com.tema.store.core.ui.UiState
import com.tema.store.core.ui.components.EmptyContent
import com.tema.store.core.ui.components.ErrorContent
import com.tema.store.core.ui.components.LoadingContent
import com.tema.store.core.ui.components.OutlinedPillButton
import com.tema.store.core.ui.components.PrimaryButton
import com.tema.store.core.ui.components.ProductVisual
import com.tema.store.core.ui.components.StatusBadge
import com.tema.store.core.ui.components.TemaCard
import com.tema.store.core.ui.components.TemaScaffold
import com.tema.store.core.ui.components.TemaTopBar
import com.tema.store.core.util.TemaContact
import com.tema.store.core.util.formatDateTime
import com.tema.store.core.util.openUrl
import com.tema.store.core.util.orderCode
import com.tema.store.core.util.orderStatusLabel
import com.tema.store.core.util.paymentLabel
import com.tema.store.core.util.rupiah
import com.tema.store.module_order.data.OrderStatus

/** Menebak jenis proses dari nama produk untuk warna thumbnail. */
private fun categoryOf(productName: String?) = listOf("Anaerob", "Fully Washed", "Semi Washed", "Natural")
    .firstOrNull { productName?.contains(it, ignoreCase = true) == true }

private fun OrderDto.itemsTitle() = items.joinToString(" + ") { "${it.productName} (${it.quantityKg} kg)" }

// ---------------- Riwayat Pesanan (layar 05 di Figma) ----------------

@Composable
fun OrderHistoryScreen(
    onOrderClick: (Long) -> Unit,
    onOrderAgain: () -> Unit,
    viewModel: OrderHistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.orders.collectAsStateWithLifecycle()
    val tab by viewModel.tab.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.load() }

    TemaScaffold(topBar = {
        Text("Riwayat Pesanan", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp))
    }) { padding ->
        Column(Modifier.padding(padding)) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(HistoryTab.entries) { t -> TabChip(t.label, t == tab) { viewModel.selectTab(t) } }
            }
            when (val s = state) {
                is UiState.Success -> {
                    val list = viewModel.filter(s.data, tab)
                    if (list.isEmpty()) {
                        EmptyContent(Icons.AutoMirrored.Outlined.ReceiptLong, "Belum ada pesanan", "Pesanan yang kamu buat akan muncul di sini.")
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(list, key = { it.id }) { order ->
                                OrderCard(order, onClick = { onOrderClick(order.id) }) {
                                    when (order.status) {
                                        "DONE" -> PrimaryButton("Pesan Lagi", onOrderAgain, Modifier.width(120.dp), height = 36.dp)
                                        "PENDING" -> OutlinedPillButton(if (order.paymentMethod == "TRANSFER") "Unggah Bukti" else "Lihat Detail", { onOrderClick(order.id) })
                                        "SHIPPED" -> OutlinedPillButton("Lacak Pesanan", { onOrderClick(order.id) })
                                        else -> OutlinedPillButton("Lihat Detail", { onOrderClick(order.id) })
                                    }
                                }
                            }
                        }
                    }
                }
                is UiState.Error -> ErrorContent(s.message, viewModel::load)
                else -> LoadingContent()
            }
        }
    }
}

@Composable
internal fun TabChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Text(
        label,
        style = MaterialTheme.typography.labelMedium,
        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
            .then(if (selected) Modifier else Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 8.dp),
    )
}

/** Order/#TM-2026-084 di Figma. */
@Composable
internal fun OrderCard(order: OrderDto, onClick: () -> Unit, subtitle: String? = null, action: @Composable () -> Unit) {
    TemaCard(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick), radius = 20.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(orderCode(order.id, order.createdAt), style = MaterialTheme.typography.titleSmall)
                    Text(formatDateTime(order.createdAt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StatusBadge(order.status)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ProductVisual(categoryOf(order.items.firstOrNull()?.productName), null, Modifier.size(56.dp), radius = 12.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(order.itemsTitle(), style = MaterialTheme.typography.titleSmall, maxLines = 2)
                    Text(
                        subtitle ?: "${order.items.size} produk · ${paymentLabel(order.paymentMethod)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Total Belanja", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(rupiah(order.totalPrice), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                }
                action()
            }
        }
    }
}

// ---------------- Detail Pesanan ----------------

@Composable
fun OrderDetailScreen(onBack: () -> Unit, viewModel: OrderDetailViewModel = hiltViewModel()) {
    val state by viewModel.order.collectAsStateWithLifecycle()
    val action by viewModel.action.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    var confirmCancel by rememberSaveable { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { viewModel.uploadProof(it) }

    LaunchedEffect(action) {
        when (val a = action) {
            is UiState.Success -> snackbar.showSnackbar(a.data)
            is UiState.Error -> snackbar.showSnackbar(a.message)
            else -> return@LaunchedEffect
        }
        viewModel.consumeAction()
    }

    TemaScaffold(snackbarHostState = snackbar, topBar = { TemaTopBar("Detail Pesanan", onBack) }) { padding ->
        when (val s = state) {
            is UiState.Success -> {
                val o = s.data
                val code = orderCode(o.id, o.createdAt)
                Column(
                    Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TemaCard(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(code, style = MaterialTheme.typography.titleMedium)
                                Text(formatDateTime(o.createdAt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                o.user?.let { Text("Pembeli: ${it.name}", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 4.dp)) }
                            }
                            StatusBadge(o.status)
                        }
                    }

                    StatusTimeline(o.status)

                    TemaCard(Modifier.fillMaxWidth()) {
                        Text("Produk", style = MaterialTheme.typography.titleSmall)
                        o.items.forEach { item ->
                            Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                ProductVisual(categoryOf(item.productName), null, Modifier.size(44.dp), radius = 10.dp)
                                Column(Modifier.weight(1f)) {
                                    Text(item.productName, style = MaterialTheme.typography.labelMedium)
                                    Text("${item.quantityKg} kg × ${rupiah(item.pricePerKg)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(rupiah(item.pricePerKg * item.quantityKg), style = MaterialTheme.typography.titleSmall)
                            }
                        }
                        HorizontalDivider(Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant)
                        Row {
                            Text("Total Tagihan", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            Text(rupiah(o.totalPrice), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    o.address?.let { a ->
                        TemaCard(Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.PinDrop, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Text("Alamat Pengiriman", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(start = 8.dp))
                            }
                            Text("${a.recipient} · ${a.phone}", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 6.dp))
                            Text("${a.fullAddress}, ${a.city} ${a.postalCode}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    TemaCard(Modifier.fillMaxWidth()) {
                        Text("Pembayaran", style = MaterialTheme.typography.titleSmall)
                        Text(paymentLabel(o.paymentMethod), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
                        o.notes?.let { Text("Catatan: $it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp)) }
                        if (o.paymentProofUrl != null) {
                            Text("Bukti pembayaran", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 10.dp, bottom = 6.dp))
                            AsyncImage(o.paymentProofUrl, "Bukti pembayaran", Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
                        }
                        if (!isAdmin && o.paymentMethod == "TRANSFER" && o.status == "PENDING") {
                            OutlinedPillButton(
                                if (o.paymentProofUrl == null) "Unggah Bukti Transfer" else "Ganti Bukti Transfer",
                                { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                Modifier.fillMaxWidth().padding(top = 10.dp),
                                enabled = action !is UiState.Loading,
                                icon = if (o.paymentProofUrl == null) Icons.Outlined.Upload else Icons.Outlined.PhotoCamera,
                            )
                        }
                    }

                    if (isAdmin) {
                        val next = OrderStatus.nextFor(o.status)
                        if (next.isNotEmpty()) {
                            Text("Ubah Status", style = MaterialTheme.typography.titleSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                next.forEach { st ->
                                    if (st == "CANCELLED") OutlinedPillButton("Batalkan", { viewModel.updateStatus(st) }, Modifier.weight(1f), contentColor = MaterialTheme.colorScheme.error)
                                    else PrimaryButton("Jadikan ${orderStatusLabel(st)}", { viewModel.updateStatus(st) }, Modifier.weight(1f), loading = action is UiState.Loading, height = 44.dp)
                                }
                            }
                        }
                    } else {
                        // ORD-05: hubungi TEMA via WhatsApp dan Instagram.
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedPillButton("WhatsApp TEMA", {
                                openUrl(context, TemaContact.whatsappUrl("Halo TEMA, saya ingin menanyakan pesanan $code."))
                            }, Modifier.weight(1f), icon = Icons.AutoMirrored.Outlined.Chat)
                            OutlinedPillButton("Instagram", { openUrl(context, TemaContact.INSTAGRAM_URL) }, Modifier.weight(1f))
                        }
                        if (o.status == "PENDING") {
                            OutlinedPillButton("Batalkan Pesanan", { confirmCancel = true }, Modifier.fillMaxWidth(), contentColor = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
            is UiState.Error -> ErrorContent(s.message, viewModel::load, Modifier.padding(padding))
            else -> LoadingContent(Modifier.padding(padding))
        }
    }

    if (confirmCancel) {
        AlertDialog(
            onDismissRequest = { confirmCancel = false },
            title = { Text("Batalkan pesanan?") },
            text = { Text("Stok akan dikembalikan dan pesanan tidak bisa diproses lagi.") },
            confirmButton = { TextButton(onClick = { confirmCancel = false; viewModel.cancel() }) { Text("Batalkan") } },
            dismissButton = { TextButton(onClick = { confirmCancel = false }) { Text("Tidak") } },
        )
    }
}

/** Linimasa status pesanan (ORD-02). */
@Composable
private fun StatusTimeline(status: String) {
    TemaCard(Modifier.fillMaxWidth()) {
        Text("Status Pesanan", style = MaterialTheme.typography.titleSmall)
        if (status == "CANCELLED") {
            Text("Pesanan ini dibatalkan.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            return@TemaCard
        }
        val current = OrderStatus.FLOW.indexOf(status)
        OrderStatus.FLOW.forEachIndexed { i, st ->
            val done = i <= current
            Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (done) Icon(Icons.Outlined.Check, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onPrimary)
                }
                Text(
                    orderStatusLabel(st),
                    style = if (i == current) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
                    color = if (done) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
        }
    }
}

// ---------------- Admin: semua pesanan (ORD-03) ----------------

@Composable
fun AdminOrderListScreen(onOrderClick: (Long) -> Unit, viewModel: AdminOrderListViewModel = hiltViewModel()) {
    val state by viewModel.orders.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    TemaScaffold(snackbarHostState = snackbar, topBar = { TemaTopBar("Kelola Pesanan", onBack = null) }) { padding ->
        Column(Modifier.padding(padding)) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item { TabChip("Semua", status == null) { viewModel.selectStatus(null) } }
                items(OrderStatus.ALL) { st -> TabChip(orderStatusLabel(st), status == st) { viewModel.selectStatus(st) } }
            }
            when (val s = state) {
                is UiState.Success -> if (s.data.isEmpty()) {
                    EmptyContent(Icons.AutoMirrored.Outlined.ReceiptLong, "Tidak ada pesanan", "Belum ada pesanan dengan status ini.")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(s.data, key = { it.id }) { order ->
                            val next = OrderStatus.nextFor(order.status).firstOrNull { it != "CANCELLED" }
                            OrderCard(
                                order,
                                onClick = { onOrderClick(order.id) },
                                subtitle = "${order.user?.name ?: "Pembeli"} · ${paymentLabel(order.paymentMethod)}" +
                                    if (order.paymentProofUrl != null) " · bukti terunggah" else "",
                            ) {
                                if (next != null) {
                                    PrimaryButton(orderStatusLabel(next), { viewModel.updateStatus(order, next) }, Modifier.width(140.dp), height = 36.dp)
                                } else {
                                    OutlinedPillButton("Lihat Detail", { onOrderClick(order.id) })
                                }
                            }
                        }
                    }
                }
                is UiState.Error -> ErrorContent(s.message, viewModel::load)
                else -> LoadingContent()
            }
        }
    }
}
