package com.tema.store.module_catalog.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tema.store.core.network.CategoryDto
import com.tema.store.core.network.ProductDto
import com.tema.store.core.ui.UiState
import com.tema.store.core.ui.components.CircleIconButton
import com.tema.store.core.ui.components.EmptyContent
import com.tema.store.core.ui.components.ErrorContent
import com.tema.store.core.ui.components.LoadingContent
import com.tema.store.core.ui.components.LogoBox
import com.tema.store.core.ui.components.Pill
import com.tema.store.core.ui.components.ProductVisual
import com.tema.store.core.ui.components.TemaScaffold
import com.tema.store.core.ui.components.processStyle
import com.tema.store.core.ui.theme.Coffee
import com.tema.store.core.ui.theme.CoffeeDark
import com.tema.store.core.ui.theme.Cream
import com.tema.store.core.ui.theme.Latte
import com.tema.store.core.ui.theme.Leaf
import com.tema.store.core.ui.theme.LeafContainer
import com.tema.store.core.ui.theme.Wordmark
import com.tema.store.core.util.TemaContact
import com.tema.store.core.util.openUrl
import com.tema.store.core.util.rupiah

/** Layar 02 · Katalog Produk di Figma. */
@Composable
fun CatalogScreen(
    onProductClick: (Long) -> Unit,
    onCartClick: () -> Unit,
    viewModel: CatalogViewModel = hiltViewModel(),
) {
    val products by viewModel.products.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) { viewModel.refresh() }

    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    TemaScaffold(snackbarHostState = snackbar, topBar = {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LogoBox(36.dp, Coffee, androidx.compose.ui.graphics.Color.White)
            Column(Modifier.padding(start = 12.dp).weight(1f)) {
                Text("TEMA", fontFamily = Wordmark, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Green Bean Arabica", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            CircleIconButton(
                Icons.AutoMirrored.Outlined.Chat, "Chat WhatsApp TEMA",
                { openUrl(context, TemaContact.whatsappUrl("Halo TEMA, saya ingin bertanya tentang green bean.")) },
                containerColor = MaterialTheme.colorScheme.surfaceVariant, bordered = false,
            )
            CircleIconButton(
                Icons.Outlined.ShoppingCart, "Keranjang", onCartClick,
                Modifier.padding(start = 8.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                tint = MaterialTheme.colorScheme.primary, bordered = false,
            )
        }
    }) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(2) }) {
                SearchBar(filter.search, viewModel::onSearchChange, filter.sort, viewModel::onSortChange)
            }
            item(span = { GridItemSpan(2) }) { PromoBanner() }
            item(span = { GridItemSpan(2) }) {
                FilterChips(categories, filter.categoryId, viewModel::onCategorySelect)
            }
            item(span = { GridItemSpan(2) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Katalog Green Bean", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    (products as? UiState.Success)?.let {
                        Text("${it.data.size} Produk", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            when (val s = products) {
                is UiState.Success -> if (s.data.isEmpty()) {
                    item(span = { GridItemSpan(2) }) {
                        EmptyContent(
                            Icons.Outlined.SearchOff, "Produk tidak ditemukan",
                            "Coba kata kunci atau jenis proses lain.", Modifier.height(260.dp),
                        )
                    }
                } else {
                    items(s.data, key = { it.id }) { product ->
                        ProductCard(product, onClick = { onProductClick(product.id) }, onAdd = { viewModel.quickAdd(product) })
                    }
                }
                is UiState.Error -> item(span = { GridItemSpan(2) }) {
                    ErrorContent(s.message, viewModel::retry, Modifier.height(300.dp))
                }
                else -> item(span = { GridItemSpan(2) }) { LoadingContent(Modifier.height(300.dp)) }
            }
        }
    }
}

@Composable
private fun SearchBar(value: String, onChange: (String) -> Unit, sort: String?, onSort: (String?) -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.Search, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            if (value.isEmpty()) {
                Text("Cari nama green bean...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            BasicTextField(
                value = value,
                onValueChange = onChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (value.isNotEmpty()) {
            IconButton(onClick = { onChange("") }) { Icon(Icons.Outlined.Close, "Hapus pencarian", Modifier.size(18.dp)) }
        }
        Box {
            IconButton(onClick = { menu = true }) {
                Icon(Icons.Outlined.Tune, "Urutkan", Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                listOf(null to "Urutan default", "price_asc" to "Harga termurah", "price_desc" to "Harga termahal").forEach { (key, label) ->
                    DropdownMenuItem(
                        text = { Text(label, fontWeight = if (sort == key) FontWeight.Bold else FontWeight.Normal) },
                        onClick = { onSort(key); menu = false },
                    )
                }
            }
        }
    }
}

@Composable
private fun PromoBanner() {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(CoffeeDark).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Pill("PANEN BARU 2026", LeafContainer, Leaf)
            Text("Arabica Specialty Grade", style = MaterialTheme.typography.titleLarge, color = Cream)
            Text("Harga per kg · Pesan mulai 1 kg", style = MaterialTheme.typography.bodyMedium, color = Latte)
        }
        LogoBox(48.dp, Coffee, Cream)
    }
}

@Composable
private fun FilterChips(categories: List<CategoryDto>, selected: Long?, onSelect: (Long?) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Chip("Semua", selected == null) { onSelect(null) } }
        items(categories, key = { it.id }) { c -> Chip(c.name, selected == c.id) { onSelect(c.id) } }
    }
}

@Composable
internal fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Text(
        label,
        style = MaterialTheme.typography.labelSmall,
        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
            .then(if (selected) Modifier else Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 9.dp),
    )
}

/** Card/NaturalKlasik dkk di Figma. */
@Composable
private fun ProductCard(product: ProductDto, onClick: () -> Unit, onAdd: () -> Unit) {
    val style = processStyle(product.category?.name)
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(onClick = onClick)
            .padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(108.dp)) {
            ProductVisual(product.category?.name, product.imageUrl, Modifier.fillMaxWidth().height(108.dp))
            Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Pill(style.shortLabel, style.tagBackground, style.tagText)
                Box(Modifier.weight(1f))
                Text("1 kg", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                if (product.stockKg > 0) "Stok ${product.stockKg} kg" else "Stok habis",
                style = MaterialTheme.typography.labelSmall,
                color = if (product.stockKg > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(product.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                product.description.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(rupiah(product.pricePerKg), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text("per 1 kg", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box(
                Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (product.stockKg > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                    .clickable(enabled = product.stockKg > 0, onClick = onAdd),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Add, "Tambah ke keranjang", Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}
