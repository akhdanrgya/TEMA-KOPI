package com.tema.store.module_auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PinDrop
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tema.store.core.network.UserDto
import com.tema.store.core.ui.UiState
import com.tema.store.core.ui.components.ErrorContent
import com.tema.store.core.ui.components.LoadingContent
import com.tema.store.core.ui.components.OutlinedPillButton
import com.tema.store.core.ui.components.Pill
import com.tema.store.core.ui.components.PrimaryButton
import com.tema.store.core.ui.components.TemaCard
import com.tema.store.core.ui.components.TemaScaffold
import com.tema.store.core.ui.components.TemaTextField
import com.tema.store.core.ui.theme.Coffee
import com.tema.store.core.ui.theme.CoffeeDark
import com.tema.store.core.ui.theme.Cream
import com.tema.store.core.ui.theme.Latte
import com.tema.store.core.ui.theme.Leaf
import com.tema.store.core.ui.theme.LeafContainer

/** Lihat dan ubah profil (AUTH-04), menu alamat, dan logout (AUTH-02). */
@Composable
fun ProfileScreen(onAddressClick: () -> Unit, viewModel: ProfileViewModel = hiltViewModel()) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val editing by viewModel.editing.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()
    val saveState by viewModel.saveState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var confirmLogout by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(saveState) {
        when (val s = saveState) {
            is UiState.Success -> snackbar.showSnackbar("Profil berhasil diperbarui")
            is UiState.Error -> snackbar.showSnackbar(s.message)
            else -> return@LaunchedEffect
        }
        viewModel.consumeSaveState()
    }

    TemaScaffold(snackbarHostState = snackbar, topBar = {
        Text(
            "Profil",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
        )
    }) { padding ->
        when (val s = profile) {
            is UiState.Success -> Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ProfileHeader(s.data)
                if (editing) {
                    TemaCard(Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Ubah Profil", style = MaterialTheme.typography.titleMedium)
                            TemaTextField("Nama", form.name, { viewModel.onChange("name", it) },
                                leadingIcon = Icons.Outlined.Person, error = form.errors["name"])
                            TemaTextField("Email", form.email, { viewModel.onChange("email", it) },
                                leadingIcon = Icons.Outlined.MailOutline, error = form.errors["email"], keyboardType = KeyboardType.Email)
                            TemaTextField("Nomor HP", form.phone, { viewModel.onChange("phone", it) },
                                leadingIcon = Icons.Outlined.Phone, error = form.errors["phone"], keyboardType = KeyboardType.Phone)
                            Text(
                                "Kosongkan dua kolom di bawah jika tidak ingin mengganti kata sandi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            TemaTextField("Kata Sandi Lama", form.currentPassword, { viewModel.onChange("current_password", it) },
                                leadingIcon = Icons.Outlined.Lock, error = form.errors["current_password"], isPassword = true)
                            TemaTextField("Kata Sandi Baru", form.newPassword, { viewModel.onChange("password", it) },
                                leadingIcon = Icons.Outlined.Lock, error = form.errors["password"], isPassword = true)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedPillButton("Batal", viewModel::cancelEdit, Modifier.weight(1f))
                                PrimaryButton("Simpan", viewModel::save, Modifier.weight(1f), loading = saveState is UiState.Loading, height = 44.dp)
                            }
                        }
                    }
                } else {
                    MenuRow(Icons.Outlined.Edit, "Ubah Profil", "Nama, email, nomor HP, kata sandi", viewModel::startEdit)
                }
                MenuRow(Icons.Outlined.PinDrop, "Alamat Pengiriman", "Kelola alamat untuk checkout", onAddressClick)
                MenuRow(Icons.AutoMirrored.Outlined.Logout, "Keluar", "Akhiri sesi di perangkat ini") { confirmLogout = true }
            }
            is UiState.Error -> ErrorContent(s.message, viewModel::load, Modifier.padding(padding))
            else -> LoadingContent(Modifier.padding(padding))
        }
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Keluar dari akun?") },
            text = { Text("Kamu perlu login lagi untuk memesan.") },
            confirmButton = { TextButton(onClick = { confirmLogout = false; viewModel.logout() }) { Text("Keluar") } },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text("Batal") } },
        )
    }
}

@Composable
private fun ProfileHeader(user: UserDto) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CoffeeDark)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(Modifier.size(56.dp).clip(CircleShape).background(Coffee), contentAlignment = Alignment.Center) {
            Text(user.name.take(1).uppercase(), style = MaterialTheme.typography.headlineSmall, color = Cream)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(user.name, style = MaterialTheme.typography.titleLarge, color = Cream)
            Text(user.email, style = MaterialTheme.typography.bodyMedium, color = Latte)
            Text(user.phone, style = MaterialTheme.typography.bodyMedium, color = Latte)
        }
        Pill(if (user.role == "ADMIN") "ADMIN" else "PEMBELI", LeafContainer, Leaf)
    }
}

@Composable
private fun MenuRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    TemaCard(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick), color = MaterialTheme.colorScheme.surfaceVariant) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
