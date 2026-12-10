package com.tema.store.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tema.store.core.ui.theme.Amber
import com.tema.store.core.ui.theme.AmberContainer
import com.tema.store.core.ui.theme.CoffeeDeep
import com.tema.store.core.ui.theme.Danger
import com.tema.store.core.ui.theme.DangerContainer
import com.tema.store.core.ui.theme.Latte
import com.tema.store.core.ui.theme.Leaf
import com.tema.store.core.ui.theme.LeafContainer
import com.tema.store.core.util.orderStatusLabel

/** Kartu putih bergaris tipis (AddressCard, TastingCard, PaymentSummary di Figma). */
@Composable
fun TemaCard(
    modifier: Modifier = Modifier,
    radius: Dp = 16.dp,
    color: Color = MaterialTheme.colorScheme.surface,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    Column(
        modifier
            .clip(shape)
            .background(color)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(padding),
        content = content,
    )
}

/** Label kecil berbentuk pill (ProcessTag, HarvestBadge, StatusBadge). */
@Composable
fun Pill(text: String, container: Color, content: Color, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = content,
        modifier = modifier
            .clip(CircleShape)
            .background(container)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}

/** Badge status pesanan dengan warna sesuai desain Riwayat Pesanan. */
@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        "PENDING", "PROCESSING" -> AmberContainer to Amber
        "PAID", "SHIPPED" -> Latte to CoffeeDeep
        "DONE" -> LeafContainer to Leaf
        else -> DangerContainer to Danger
    }
    Pill(orderStatusLabel(status), bg, fg, modifier)
}
