package com.tema.store.module_catalog.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tema.store.core.network.ProductDto
import com.tema.store.core.ui.UiState
import com.tema.store.core.ui.components.CircleIconButton
import com.tema.store.core.ui.components.ErrorContent
import com.tema.store.core.ui.components.LoadingContent
import com.tema.store.core.ui.components.Pill
import com.tema.store.core.ui.components.PrimaryButton
import com.tema.store.core.ui.components.ProductVisual
import com.tema.store.core.ui.components.QtyStepper
import com.tema.store.core.ui.components.TemaCard
import com.tema.store.core.ui.components.TemaScaffold
import com.tema.store.core.ui.components.TemaTopBar
import com.tema.store.core.ui.components.processStyle
import com.tema.store.core.ui.theme.CoffeeDark
import com.tema.store.core.ui.theme.Cream
import com.tema.store.core.ui.theme.Leaf
import com.tema.store.core.ui.theme.LeafContainer
import com.tema.store.core.util.TemaContact
import com.tema.store.core.util.rupiah

/** Layar 03 · Detail Produk di Figma. */
@Composable
fun ProductDetailScreen(
    onBack: () -> Unit,
    onGoToCart: () -> Unit,
    viewModel: ProductDetailViewModel = hiltViewModel(),
) {
    val product by viewModel.product.collectAsStateWithLifecycle()
    val quantity by viewModel.quantity.collectAsStateWithLifecycle()
    val addState by viewModel.addState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(addState) {
        when (val s = addState) {
            is UiState.Success -> {
                val result = snackbar.showSnackbar(s.data, actionLabel = "Lihat")
                if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) onGoToCart()
            }
            is UiState.Error -> snackbar.showSnackbar(s.message)
            else -> return@LaunchedEffect
        }
        viewModel.consumeAddState()
    }

    TemaScaffold(
        snackbarHostState = snackbar,
        topBar = {
            TemaTopBar("Detail Produk", onBack) {
                (product as? UiState.Success)?.data?.let { p ->
                    CircleIconButton(Icons.Outlined.Share, "Bagikan", {
                        val text = "${p.name} dari TEMA, ${rupiah(p.pricePerKg)}/kg. Pesan via WhatsApp ${TemaContact.WHATSAPP_DISPLAY}"
                        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), null))
                    })
                }
            }
        },
        bottomBar = {
            (product as? UiState.Success)?.data?.let { p ->
                PurchaseBar(p, quantity, addState is UiState.Loading, viewModel::decrement, viewModel::increment, viewModel::addToCart)
            }
        },
    ) { padding ->
        when (val s = product) {
            is UiState.Success -> DetailBody(s.data, quantity, viewModel::setQuantity, Modifier.padding(padding))
            is UiState.Error -> ErrorContent(s.message, viewModel::load, Modifier.padding(padding))
            else -> LoadingContent(Modifier.padding(padding))
        }
    }
}

@Composable
private fun DetailBody(product: ProductDto, quantity: Int, onQuantity: (Int) -> Unit, modifier: Modifier) {
    val style = processStyle(product.category?.name)
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // HeroShowcase
        Box(
            Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(style.background)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (product.imageUrl != null) {
                ProductVisual(product.category?.name, product.imageUrl, Modifier.fillMaxSize(), radius = 24.dp)
            } else {
                Box(
                    Modifier.size(120.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center,
                ) { ProductVisual(product.category?.name, null, Modifier.size(100.dp), radius = 50.dp) }
            }
            Row(Modifier.align(Alignment.TopStart).fillMaxWidth().padding(16.dp)) {
                Pill("GREEN BEAN ARABICA", CoffeeDark, Cream)
                Box(Modifier.weight(1f))
                Pill(if (product.stockKg > 0) "Stok ${product.stockKg} kg" else "Stok habis", LeafContainer, Leaf)
            }
        }

        // TitlePriceBlock
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill("PROSES ${(product.category?.name ?: "").uppercase()}", style.tagBackground, style.tagText)
            Text(product.name, style = MaterialTheme.typography.headlineSmall)
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(rupiah(product.pricePerKg), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                Text("/ 1 kg green bean", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 3.dp))
            }
        }

        // SpecGrid: hanya data yang ada di tabel products.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SpecTile("Proses", product.category?.name ?: "-", Modifier.weight(1f))
            SpecTile("Stok", "${product.stockKg} kg", Modifier.weight(1f))
            SpecTile("Min. Order", "1 kg", Modifier.weight(1f))
        }

        // Pengganti "Pilih Kemasan": pilihan cepat jumlah kg.
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Pilih Jumlah", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 5, 10, 25).forEach { kg ->
                    val selected = quantity == kg
                    val enabled = kg <= product.stockKg
                    Text(
                        "$kg kg",
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                        color = when {
                            selected -> MaterialTheme.colorScheme.onPrimary
                            enabled -> MaterialTheme.colorScheme.onSurface
                            else -> MaterialTheme.colorScheme.outline
                        },
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .clickable(enabled = enabled) { onQuantity(kg) }
                            .padding(vertical = 10.dp),
                    )
                }
            }
        }

        TemaCard(Modifier.fillMaxWidth()) {
            Text("Catatan Rasa & Deskripsi", style = MaterialTheme.typography.titleSmall)
            Text(
                product.description?.takeIf { it.isNotBlank() } ?: "Belum ada deskripsi.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun SpecTile(label: String, value: String, modifier: Modifier) {
    TemaCard(modifier, color = MaterialTheme.colorScheme.surfaceVariant, padding = 12.dp) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally))
        Text(value, style = MaterialTheme.typography.titleMedium, maxLines = 1,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp))
    }
}

/** BottomPurchaseBar di Figma: stepper kg + tombol "+ Keranjang · total". */
@Composable
private fun PurchaseBar(
    product: ProductDto,
    quantity: Int,
    loading: Boolean,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    onAdd: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                QtyStepper(quantity, onMinus, onPlus, enabled = product.stockKg > 0)
                PrimaryButton(
                    if (product.stockKg > 0) "+ Keranjang · ${rupiah(product.pricePerKg * quantity)}" else "Stok habis",
                    onAdd,
                    Modifier.weight(1f),
                    loading = loading,
                    enabled = product.stockKg > 0,
                    height = 48.dp,
                )
            }
        }
    }
}
