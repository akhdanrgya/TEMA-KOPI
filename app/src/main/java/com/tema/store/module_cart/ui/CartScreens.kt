package com.tema.store.module_cart.ui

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PinDrop
import androidx.compose.material.icons.outlined.RadioButtonChecked
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tema.store.core.network.AddressDto
import com.tema.store.core.network.CartDto
import com.tema.store.core.network.CartItemDto
import com.tema.store.core.ui.UiState
import com.tema.store.core.ui.components.EmptyContent
import com.tema.store.core.ui.components.ErrorContent
import com.tema.store.core.ui.components.LoadingContent
import com.tema.store.core.ui.components.OutlinedPillButton
import com.tema.store.core.ui.components.Pill
import com.tema.store.core.ui.components.PrimaryButton
import com.tema.store.core.ui.components.ProductVisual
import com.tema.store.core.ui.components.QtyStepper
import com.tema.store.core.ui.components.TemaCard
import com.tema.store.core.ui.components.TemaScaffold
import com.tema.store.core.ui.components.TemaTextField
import com.tema.store.core.ui.components.TemaTopBar
import com.tema.store.core.ui.theme.Leaf
import com.tema.store.core.util.TemaContact
import com.tema.store.core.util.orderCode
import com.tema.store.core.util.paymentLabel
import com.tema.store.core.util.rupiah

/** Keranjang (CRT-01..03). Gaya mengikuti layar 04 · Keranjang & Checkout. */
@Composable
fun CartScreen(
    onBack: (() -> Unit)?,
    onCheckout: () -> Unit,
    onBrowse: () -> Unit,
    viewModel: CartViewModel = hiltViewModel(),
) {
    val state by viewModel.cart.collectAsStateWithLifecycle()
    val busy by viewModel.busyProductId.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    val cart = (state as? UiState.Success)?.data
    TemaScaffold(
        snackbarHostState = snackbar,
        topBar = {
            TemaTopBar("Keranjang", onBack) {
                if (cart != null) Pill("${cart.items.size} Item", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
            }
        },
        bottomBar = {
            if (cart != null && cart.items.isNotEmpty()) {
                BottomActionBar("Lanjut ke Checkout · ${rupiah(cart.totalPrice)}", onClick = {
                    if (viewModel.validateForCheckout()) onCheckout()
                })
            }
        },
    ) { padding ->
        when (val s = state) {
            is UiState.Success -> if (s.data.items.isEmpty()) {
                EmptyContent(Icons.Outlined.ShoppingCart, "Keranjang masih kosong", "Pilih green bean favoritmu di katalog.", Modifier.padding(padding)) {
                    OutlinedPillButton("Lihat Katalog", onBrowse)
                }
            } else {
                LazyColumn(
                    Modifier.padding(padding),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(s.data.items, key = { it.productId }) { item ->
                        CartItemCard(
                            item,
                            enabled = busy != item.productId,
                            onMinus = { viewModel.changeQuantity(item.productId, item.quantityKg - 1) },
                            onPlus = { viewModel.changeQuantity(item.productId, item.quantityKg + 1) },
                            onRemove = { viewModel.remove(item.productId) },
                        )
                    }
                    item { SummaryCard(s.data) }
                }
            }
            is UiState.Error -> ErrorContent(s.message, viewModel::load, Modifier.padding(padding))
            else -> LoadingContent(Modifier.padding(padding))
        }
    }
}

/** CartItem/Anaerob di Figma. */
@Composable
private fun CartItemCard(item: CartItemDto, enabled: Boolean, onMinus: () -> Unit, onPlus: () -> Unit, onRemove: () -> Unit) {
    TemaCard(Modifier.fillMaxWidth(), padding = 13.dp) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ProductVisual(item.product.category?.name, item.product.imageUrl, Modifier.size(64.dp), radius = 12.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(item.product.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${rupiah(item.product.pricePerKg)}/kg · ${item.product.category?.name.orEmpty()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onRemove, enabled = enabled, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Outlined.DeleteOutline, "Hapus", Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(rupiah(item.subtotal), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                    QtyStepper(item.quantityKg, onMinus, onPlus, compact = true, enabled = enabled)
                    Text(" kg", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

/** PaymentSummary di Figma (subtotal dan total dihitung server, CRT-02). */
@Composable
private fun SummaryCard(cart: CartDto) {
    TemaCard(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Ringkasan Pembayaran", style = MaterialTheme.typography.titleSmall)
            SummaryRow("Subtotal (${cart.items.size} produk)", rupiah(cart.totalPrice))
            SummaryRow("Total berat", "${cart.totalKg} kg")
            SummaryRow("Ongkos kirim", "Dikonfirmasi admin", valueColor = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Total Tagihan", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(rupiah(cart.totalPrice), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.labelMedium, color = valueColor)
    }
}

@Composable
private fun BottomActionBar(text: String, onClick: () -> Unit, loading: Boolean = false) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            PrimaryButton(text, onClick, Modifier.padding(horizontal = 20.dp, vertical = 12.dp), loading = loading, height = 48.dp)
        }
    }
}

/** Checkout: alamat, metode bayar, catatan, ringkasan (CRT-04, CRT-05, CRT-07). */
@Composable
fun CheckoutScreen(
    onBack: () -> Unit,
    onAddAddress: () -> Unit,
    onOrderPlaced: (Long) -> Unit,
    viewModel: CheckoutViewModel = hiltViewModel(),
) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    val selectedAddressId by viewModel.selectedAddressId.collectAsStateWithLifecycle()
    val payment by viewModel.paymentMethod.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val submit by viewModel.submit.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var choosingAddress by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(submit) {
        when (val s = submit) {
            is UiState.Success -> onOrderPlaced(s.data.id)
            is UiState.Error -> {
                snackbar.showSnackbar(s.message)
                viewModel.dismissError()
            }
            else -> Unit
        }
    }

    val loaded = (data as? UiState.Success)?.data
    TemaScaffold(
        snackbarHostState = snackbar,
        topBar = { TemaTopBar("Checkout", onBack) },
        bottomBar = {
            if (loaded != null) BottomActionBar("Buat Pesanan · ${rupiah(loaded.cart.totalPrice)}", viewModel::placeOrder, submit is UiState.Loading)
        },
    ) { padding ->
        when (val s = data) {
            is UiState.Success -> Column(
                Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val address = s.data.addresses.firstOrNull { it.id == selectedAddressId }
                AddressCard(address, onChange = { if (s.data.addresses.isEmpty()) onAddAddress() else choosingAddress = true })

                s.data.cart.items.forEach { item ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ProductVisual(item.product.category?.name, item.product.imageUrl, Modifier.size(44.dp), radius = 10.dp)
                        Text("${item.product.name} (${item.quantityKg} kg)", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                        Text(rupiah(item.subtotal), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }

                Text("Metode Pembayaran", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 4.dp))
                PaymentOption(Icons.Outlined.AccountBalance, "Transfer Manual", "Transfer lalu unggah bukti di detail pesanan", payment == "TRANSFER") { viewModel.selectPayment("TRANSFER") }
                PaymentOption(Icons.Outlined.Payments, "Bayar di Tempat (COD)", "Bayar tunai saat green bean diterima", payment == "COD") { viewModel.selectPayment("COD") }
                PaymentOption(Icons.Outlined.LocalShipping, "Kargo Kopi Reguler", "Ongkos kirim dikonfirmasi admin via WhatsApp", selected = null) {}

                TemaTextField("Catatan Pesanan (opsional)", notes, viewModel::onNotesChange,
                    placeholder = "Misalnya: dikemas per 1 kg", singleLine = false, minLines = 2)
                SummaryCard(s.data.cart)
            }
            is UiState.Error -> ErrorContent(s.message, viewModel::load, Modifier.padding(padding))
            else -> LoadingContent(Modifier.padding(padding))
        }
    }

    val addresses = (data as? UiState.Success)?.data?.addresses.orEmpty()
    if (choosingAddress) {
        AlertDialog(
            onDismissRequest = { choosingAddress = false },
            title = { Text("Pilih Alamat") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    addresses.forEach { a ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { viewModel.selectAddress(a.id); choosingAddress = false }.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(if (a.id == selectedAddressId) Icons.Outlined.RadioButtonChecked else Icons.Outlined.RadioButtonUnchecked, null, tint = MaterialTheme.colorScheme.primary)
                            Column(Modifier.padding(start = 8.dp)) {
                                Text(a.recipient, style = MaterialTheme.typography.titleSmall)
                                Text("${a.fullAddress}, ${a.city}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { choosingAddress = false; onAddAddress() }) { Text("Tambah Alamat") } },
            dismissButton = { TextButton(onClick = { choosingAddress = false }) { Text("Tutup") } },
        )
    }
}

/** AddressCard di Figma. */
@Composable
private fun AddressCard(address: AddressDto?, onChange: () -> Unit) {
    TemaCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.PinDrop, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
            Text("Alamat Pengiriman", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(start = 8.dp).weight(1f))
            Text(
                if (address == null) "Tambah" else "Ubah",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable(onClick = onChange).padding(4.dp),
            )
        }
        if (address == null) {
            Text("Belum ada alamat. Tambahkan alamat untuk melanjutkan.", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 6.dp))
        } else {
            Text("${address.recipient} · ${address.phone}", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 6.dp))
            Text("${address.fullAddress}, ${address.city} ${address.postalCode}", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

/** ShippingRow/PaymentRow di Figma. [selected] null = baris info tanpa pilihan. */
@Composable
private fun PaymentOption(icon: ImageVector, title: String, subtitle: String, selected: Boolean?, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, if (selected == true) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(enabled = selected != null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
            Icon(icon, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (selected != null) {
            Icon(if (selected) Icons.Outlined.RadioButtonChecked else Icons.Outlined.RadioButtonUnchecked, null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

/** Halaman sukses pesanan (CRT-06). */
@Composable
fun OrderSuccessScreen(
    onSeeOrder: (Long) -> Unit,
    onBackToCatalog: () -> Unit,
    viewModel: OrderSuccessViewModel = hiltViewModel(),
) {
    val order by viewModel.order.collectAsStateWithLifecycle()
    TemaScaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        ) {
            Box(Modifier.size(96.dp).clip(CircleShape).background(MaterialTheme.colorScheme.tertiaryContainer), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.CheckCircle, null, Modifier.size(56.dp), tint = Leaf)
            }
            Text("Pesanan Berhasil Dibuat", style = MaterialTheme.typography.headlineSmall)
            when (val s = order) {
                is UiState.Success -> {
                    val o = s.data
                    Text(orderCode(o.id, o.createdAt), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    TemaCard(Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SummaryRow("Total Tagihan", rupiah(o.totalPrice))
                            SummaryRow("Pembayaran", paymentLabel(o.paymentMethod))
                            SummaryRow("Status", "Menunggu pembayaran")
                        }
                    }
                    Text(
                        if (o.paymentMethod == "TRANSFER")
                            "Silakan transfer sesuai total, lalu unggah bukti pembayaran di detail pesanan. Info rekening: WhatsApp TEMA ${TemaContact.WHATSAPP_DISPLAY}."
                        else "Admin TEMA akan menghubungi kamu untuk konfirmasi ongkos kirim dan pengiriman COD.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
                is UiState.Error -> Text(s.message, color = MaterialTheme.colorScheme.error)
                else -> LoadingContent(Modifier.size(48.dp))
            }
            PrimaryButton("Lihat Detail Pesanan", { onSeeOrder(viewModel.orderId) })
            OutlinedPillButton("Kembali ke Katalog", onBackToCatalog, Modifier.fillMaxWidth())
        }
    }
}
