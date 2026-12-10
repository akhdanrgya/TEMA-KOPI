package com.tema.store.module_catalog.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.tema.store.core.network.ProductDto
import com.tema.store.core.ui.UiState
import com.tema.store.core.ui.components.EmptyContent
import com.tema.store.core.ui.components.ErrorContent
import com.tema.store.core.ui.components.LoadingContent
import com.tema.store.core.ui.components.PrimaryButton
import com.tema.store.core.ui.components.ProductVisual
import com.tema.store.core.ui.components.TemaCard
import com.tema.store.core.ui.components.TemaScaffold
import com.tema.store.core.ui.components.TemaTextField
import com.tema.store.core.ui.components.TemaTopBar
import com.tema.store.core.util.rupiah

/** Admin: daftar produk dengan aksi ubah dan hapus (CAT-05). */
@Composable
fun AdminProductListScreen(
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit,
    viewModel: AdminProductListViewModel = hiltViewModel(),
) {
    val state by viewModel.products.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var toDelete by remember { mutableStateOf<ProductDto?>(null) }

    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    TemaScaffold(
        snackbarHostState = snackbar,
        topBar = { TemaTopBar("Kelola Produk", onBack = null) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                icon = { Icon(Icons.Outlined.Add, null) },
                text = { Text("Produk Baru") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
        },
    ) { padding ->
        when (val s = state) {
            is UiState.Success -> if (s.data.isEmpty()) {
                EmptyContent(Icons.Outlined.Inventory2, "Belum ada produk", "Tambahkan green bean pertama TEMA.", Modifier.padding(padding))
            } else {
                LazyColumn(
                    Modifier.padding(padding),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(s.data, key = { it.id }) { p ->
                        TemaCard(Modifier.fillMaxWidth(), padding = 12.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                ProductVisual(p.category?.name, p.imageUrl, Modifier.size(64.dp), radius = 12.dp)
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(p.name, style = MaterialTheme.typography.titleMedium)
                                    Text(p.category?.name.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${rupiah(p.pricePerKg)}/kg · Stok ${p.stockKg} kg", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onEdit(p.id) }) { Icon(Icons.Outlined.Edit, "Ubah", tint = MaterialTheme.colorScheme.primary) }
                                IconButton(onClick = { toDelete = p }) { Icon(Icons.Outlined.DeleteOutline, "Hapus", tint = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                }
            }
            is UiState.Error -> ErrorContent(s.message, viewModel::load, Modifier.padding(padding))
            else -> LoadingContent(Modifier.padding(padding))
        }
    }

    toDelete?.let { p ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Hapus produk?") },
            text = { Text("${p.name} akan dihapus dari katalog dan keranjang pembeli.") },
            confirmButton = { TextButton(onClick = { viewModel.delete(p); toDelete = null }) { Text("Hapus") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Batal") } },
        )
    }
}

/** Admin: tambah/ubah produk dengan unggah gambar (CAT-05). */
@Composable
fun AdminProductFormScreen(onBack: () -> Unit, viewModel: AdminProductFormViewModel = hiltViewModel()) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    // Photo Picker bawaan Android: tidak perlu izin storage.
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { viewModel.onImagePicked(it) }

    LaunchedEffect(state) {
        when (val s = state) {
            is UiState.Success -> onBack()
            is UiState.Error -> {
                snackbar.showSnackbar(s.message)
                viewModel.dismissError()
            }
            else -> Unit
        }
    }

    TemaScaffold(
        snackbarHostState = snackbar,
        topBar = { TemaTopBar(if (viewModel.isEdit) "Ubah Produk" else "Produk Baru", onBack) },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val shape = RoundedCornerShape(20.dp)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(shape)
                    .border(1.dp, MaterialTheme.colorScheme.outline, shape)
                    .clickable { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                contentAlignment = Alignment.Center,
            ) {
                val model: Any? = form.imageUri ?: form.existingImageUrl
                if (model != null) {
                    AsyncImage(model, "Gambar produk", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.AddPhotoAlternate, null, Modifier.size(36.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("Pilih gambar produk (maks 2 MB)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            form.errors["image"]?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Jenis Proses", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { c -> Chip(c.name, form.categoryId == c.id) { viewModel.onCategoryChange(c.id) } }
                }
                form.errors["category_id"]?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
            TemaTextField("Nama Produk", form.name, { viewModel.onChange("name", it) },
                leadingIcon = Icons.Outlined.Inventory2, placeholder = "Arabica Natural Klasik", error = form.errors["name"])
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TemaTextField("Harga per kg (Rp)", form.price, { viewModel.onChange("price_per_kg", it) }, Modifier.weight(1f),
                    leadingIcon = Icons.Outlined.Payments, error = form.errors["price_per_kg"], keyboardType = KeyboardType.Number)
                TemaTextField("Stok (kg)", form.stock, { viewModel.onChange("stock_kg", it) }, Modifier.weight(0.7f),
                    leadingIcon = Icons.Outlined.Scale, error = form.errors["stock_kg"], keyboardType = KeyboardType.Number)
            }
            TemaTextField("Deskripsi & Catatan Rasa", form.description, { viewModel.onChange("description", it) },
                error = form.errors["description"], singleLine = false, minLines = 3)
            PrimaryButton("Simpan Produk", viewModel::save, loading = state is UiState.Loading)
        }
    }
}
