package com.tema.store.module_auth.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tema.store.core.ui.UiState
import com.tema.store.core.ui.components.PrimaryButton
import com.tema.store.core.ui.components.TemaScaffold
import com.tema.store.core.ui.components.TemaTextField
import com.tema.store.core.ui.components.TemaTopBar

/** Registrasi pembeli (AUTH-01). Tidak ada di Figma; mengikuti gaya layar Login. */
@Composable
fun RegisterScreen(onBack: () -> Unit, viewModel: RegisterViewModel = hiltViewModel()) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state) {
        (state as? UiState.Error)?.let {
            snackbar.showSnackbar(it.message)
            viewModel.dismissError()
        }
    }

    TemaScaffold(snackbarHostState = snackbar, topBar = { TemaTopBar("Daftar Akun", onBack) }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BrandHero(compact = true)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Buat Akun Roaster", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Daftar untuk memesan green bean Arabica TEMA per kilogram.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TemaTextField("Nama Lengkap / Nama Usaha", form.name, { viewModel.onChange("name", it) },
                leadingIcon = Icons.Outlined.Person, error = form.errors["name"])
            TemaTextField("Email", form.email, { viewModel.onChange("email", it) },
                leadingIcon = Icons.Outlined.MailOutline, error = form.errors["email"], keyboardType = KeyboardType.Email)
            TemaTextField("Nomor HP", form.phone, { viewModel.onChange("phone", it) },
                leadingIcon = Icons.Outlined.Phone, placeholder = "081234567890", error = form.errors["phone"], keyboardType = KeyboardType.Phone)
            TemaTextField("Kata Sandi", form.password, { viewModel.onChange("password", it) },
                leadingIcon = Icons.Outlined.Lock, error = form.errors["password"], isPassword = true)
            TemaTextField("Ulangi Kata Sandi", form.confirmPassword, { viewModel.onChange("confirm", it) },
                leadingIcon = Icons.Outlined.Lock, error = form.errors["confirm"], isPassword = true, imeAction = ImeAction.Done)
            PrimaryButton("Daftar", viewModel::register, loading = state is UiState.Loading)
            Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.Center) {
                Text("Sudah punya akun? ", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "Masuk",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable(onClick = onBack),
                )
            }
        }
    }
}
