package com.tema.store.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.tema.store.core.ui.theme.Amber
import com.tema.store.core.ui.theme.AmberContainer
import com.tema.store.core.ui.theme.Coffee
import com.tema.store.core.ui.theme.CoffeeDark
import com.tema.store.core.ui.theme.CoffeeDeep
import com.tema.store.core.ui.theme.Cream
import com.tema.store.core.ui.theme.Latte
import com.tema.store.core.ui.theme.Leaf
import com.tema.store.core.ui.theme.LeafContainer
import com.tema.store.core.ui.theme.Oat
import com.tema.store.core.ui.theme.Parchment

/** Warna per jenis proses, mengikuti kartu produk di Figma. */
data class ProcessStyle(
    val pouch: Color,
    val background: Color,
    val tagBackground: Color,
    val tagText: Color,
    val shortLabel: String,
)

fun processStyle(categoryName: String?): ProcessStyle = when (categoryName) {
    "Anaerob" -> ProcessStyle(CoffeeDark, Color(0xFFE5D8C5), AmberContainer, Amber, "Anaerob")
    "Fully Washed" -> ProcessStyle(Leaf, Oat, LeafContainer, Leaf, "Washed")
    "Semi Washed" -> ProcessStyle(Coffee, Parchment, Latte, CoffeeDark, "Semi Washed")
    else -> ProcessStyle(Coffee, Parchment, Latte, CoffeeDeep, categoryName ?: "Natural")
}

/**
 * Visual produk: foto dari server jika admin sudah mengunggah gambar,
 * jika belum digambar ilustrasi kemasan + biji hijau seperti di desain.
 */
@Composable
fun ProductVisual(
    categoryName: String?,
    imageUrl: String?,
    modifier: Modifier = Modifier,
    radius: Dp = 16.dp,
) {
    val style = processStyle(categoryName)
    Box(
        modifier.clip(RoundedCornerShape(radius)).background(style.background),
        contentAlignment = Alignment.Center,
    ) {
        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            PouchArt(style.pouch, Modifier.fillMaxSize(0.62f).aspectRatio(1.25f))
        }
    }
}

/** Ilustrasi kemasan kopi (PouchBody + LabelStrip + GreenBeans di Figma), digambar dengan Canvas. */
@Composable
fun PouchArt(pouchColor: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val pouchW = w * 0.62f
        val r = CornerRadius(w * 0.08f)
        // badan kemasan
        drawRoundRect(pouchColor, Offset.Zero, Size(pouchW, h), r)
        // lipatan atas
        drawRoundRect(Color.White, Offset(w * 0.06f, h * 0.08f), Size(pouchW - w * 0.12f, h * 0.15f), CornerRadius(w * 0.04f))
        // label + emblem daun
        drawRoundRect(Cream, Offset(w * 0.06f, h * 0.48f), Size(pouchW - w * 0.12f, h * 0.35f), CornerRadius(w * 0.04f))
        drawCircle(Leaf, radius = h * 0.1f, center = Offset(pouchW / 2, h * 0.655f))
        // dua biji kopi hijau di samping kemasan
        val beanX = pouchW + w * 0.2f
        rotate(-25f, Offset(beanX, h * 0.5f)) {
            drawOval(Leaf, Offset(beanX - w * 0.12f, h * 0.36f), Size(w * 0.24f, h * 0.3f))
        }
        rotate(20f, Offset(beanX, h * 0.85f)) {
            drawOval(CoffeeDark, Offset(beanX - w * 0.1f, h * 0.73f), Size(w * 0.2f, h * 0.25f))
        }
    }
}
