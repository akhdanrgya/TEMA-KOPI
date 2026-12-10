package com.tema.store.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Scaffold untuk tiap layar. Inset sistem sudah ditangani Scaffold utama di App,
 * jadi di sini insetnya nol supaya padding tidak dobel.
 */
@Composable
fun TemaScaffold(
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = bottomBar,
        floatingActionButton = floatingActionButton,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        content = content,
    )
}

/** Ikon biji kopi (BeanLogo di Figma): oval dengan garis belahan di tengah. */
@Composable
fun BeanIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        rotate(-35f) {
            drawOval(color, Offset(w * 0.2f, h * 0.05f), Size(w * 0.6f, h * 0.9f))
            val crease = Path().apply {
                moveTo(w * 0.5f, h * 0.12f)
                cubicTo(w * 0.36f, h * 0.4f, w * 0.64f, h * 0.6f, w * 0.5f, h * 0.88f)
            }
            drawPath(crease, Color.White.copy(alpha = 0.85f), style = Stroke(width = w * 0.07f))
        }
    }
}

/** Kotak logo TEMA (LogoMark/LogoBox di Figma). */
@Composable
fun LogoBox(size: Dp, background: Color, beanColor: Color, modifier: Modifier = Modifier) {
    Box(
        modifier.size(size).clip(RoundedCornerShape(12.dp)).background(background),
        contentAlignment = Alignment.Center,
    ) {
        BeanIcon(beanColor, Modifier.size(size * 0.55f))
    }
}
