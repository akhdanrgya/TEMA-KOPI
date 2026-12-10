package com.tema.store.module_auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tema.store.core.ui.UiState
import com.tema.store.core.ui.components.LogoBox
import com.tema.store.core.ui.components.OutlinedPillButton
import com.tema.store.core.ui.components.Pill
import com.tema.store.core.ui.components.PrimaryButton
import com.tema.store.core.ui.components.TemaScaffold
import com.tema.store.core.ui.components.TemaTextField
import com.tema.store.core.ui.theme.Coffee
import com.tema.store.core.ui.theme.CoffeeDark
import com.tema.store.core.ui.theme.Cream
import com.tema.store.core.ui.theme.Latte
import com.tema.store.core.ui.theme.Leaf
import com.tema.store.core.ui.theme.LeafContainer
import com.tema.store.core.ui.theme.Wordmark
import com.tema.store.core.util.TemaContact
import com.tema.store.core.util.openUrl
import kotlinx.coroutines.launch

/** Layar 01 · Login di Figma. Setelah login sukses, App berpindah otomatis karena sesi berubah. */
@Composable
fun LoginScreen(onRegisterClick: () -> Unit, viewModel: LoginViewModel = hiltViewModel()) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(state) {
        (state as? UiState.Error)?.let {
            snackbar.showSnackbar(it.message)
            viewModel.dismissError()
        }
    }

    TemaScaffold(snackbarHostState = snackbar) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            BrandHero()

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Masuk ke Akun Roaster", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Pesan green bean segar langsung dari panen terbaru.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TemaTextField(
                    label = "Email atau Nomor HP",
                    value = form.email,
                    onValueChange = viewModel::onEmailChange,
                    leadingIcon = Icons.Outlined.MailOutline,
                    placeholder = "roastery@tema.id",
                    error = form.emailError,
                    keyboardType = KeyboardType.Email,
                )
                TemaTextField(
                    label = "Kata Sandi",
                    value = form.password,
                    onValueChange = viewModel::onPasswordChange,
                    leadingIcon = Icons.Outlined.Lock,
                    error = form.passwordError,
                    isPassword = true,
                    imeAction = ImeAction.Done,
                )
                Text(
                    "Lupa kata sandi?",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.End)
                        .clickable {
                            scope.launch {
                                snackbar.showSnackbar("Hubungi admin TEMA via WhatsApp ${TemaContact.WHATSAPP_DISPLAY} untuk reset kata sandi.")
                            }
                        },
                )
                PrimaryButton("Masuk", viewModel::login, loading = state is UiState.Loading)

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
                    Text("atau", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
                }
                // Pengganti tombol Google di desain: jalur pemesanan alternatif via WhatsApp (PRD Bagian 1).
                OutlinedPillButton(
                    "Pesan via WhatsApp",
                    onClick = { openUrl(context, TemaContact.whatsappUrl("Halo TEMA, saya ingin memesan green bean.")) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    icon = Icons.AutoMirrored.Outlined.Chat,
                )
            }

            Spacer(Modifier.weight(1f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("Belum punya akun TEMA? ", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "Daftar Sekarang",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable(onClick = onRegisterClick),
                )
            }
        }
    }
}

/** BrandHero di Figma: kartu cokelat tua dengan logo, label origin, dan wordmark TEMA. */
@Composable
internal fun BrandHero(modifier: Modifier = Modifier, compact: Boolean = false) {
    Box(
        modifier
            .fillMaxWidth()
            .height(if (compact) 150.dp else 224.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(CoffeeDark),
    ) {
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 10.dp, y = 10.dp)
                .padding(end = 24.dp, bottom = 10.dp)
                .size(108.dp)
                .clip(CircleShape)
                .background(Coffee),
        )
        Row(
            Modifier.fillMaxWidth().padding(24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LogoBox(44.dp, Latte, CoffeeDark)
            Pill("100% GREEN BEAN ARABICA", LeafContainer, Leaf)
        }
        Column(Modifier.align(Alignment.BottomStart).padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("TEMA", fontFamily = Wordmark, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, color = Cream)
            Text(
                "Biji Kopi Arabika Mentah Pilihan · Gayo & Nusantara",
                style = MaterialTheme.typography.bodyMedium,
                color = Latte,
            )
        }
    }
}
