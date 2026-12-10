package com.tema.store.module_auth.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.Markunread
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PinDrop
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tema.store.core.network.AddressDto
import com.tema.store.core.ui.UiState
import com.tema.store.core.ui.components.EmptyContent
import com.tema.store.core.ui.components.ErrorContent
import com.tema.store.core.ui.components.LoadingContent
import com.tema.store.core.ui.components.PrimaryButton
import com.tema.store.core.ui.components.TemaCard
import com.tema.store.core.ui.components.TemaScaffold
import com.tema.store.core.ui.components.TemaTextField
import com.tema.store.core.ui.components.TemaTopBar

/** Daftar alamat pengiriman (AUTH-05). */
@Composable
fun AddressListScreen(
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit,
    viewModel: AddressListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var toDelete by remember { mutableStateOf<AddressDto?>(null) }

    // Muat ulang setiap kali layar tampil (misalnya setelah kembali dari form).
    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    TemaScaffold(
        snackbarHostState = snackbar,
        topBar = { TemaTopBar("Alamat Pengiriman", onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                icon = { Icon(Icons.Outlined.Add, null) },
                text = { Text("Tambah Alamat") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
        },
    ) { padding ->
        when (val s = state) {
            is UiState.Success -> if (s.data.isEmpty()) {
                EmptyContent(Icons.Outlined.PinDrop, "Belum ada alamat", "Tambahkan alamat untuk pengiriman green bean.", Modifier.padding(padding))
            } else {
                LazyColumn(
                    Modifier.padding(padding),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(s.data, key = { it.id }) { address ->
                        AddressCard(address, onEdit = { onEdit(address.id) }, onDelete = { toDelete = address })
                    }
                }
            }
            is UiState.Error -> ErrorContent(s.message, viewModel::load, Modifier.padding(padding))
            else -> LoadingContent(Modifier.padding(padding))
        }
    }

    toDelete?.let { address ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Hapus alamat?") },
            text = { Text("Alamat \"${address.recipient}\" akan dihapus.") },
            confirmButton = { TextButton(onClick = { viewModel.delete(address.id); toDelete = null }) { Text("Hapus") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Batal") } },
        )
    }
}

@Composable
private fun AddressCard(address: AddressDto, onEdit: () -> Unit, onDelete: () -> Unit) {
    TemaCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.PinDrop, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(address.recipient, style = MaterialTheme.typography.titleSmall)
                }
                Text(address.phone, style = MaterialTheme.typography.labelMedium)
                Text(
                    "${address.fullAddress}, ${address.city} ${address.postalCode}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onEdit) { Icon(Icons.Outlined.Edit, "Ubah", tint = MaterialTheme.colorScheme.primary) }
            IconButton(onClick = onDelete) { Icon(Icons.Outlined.DeleteOutline, "Hapus", tint = MaterialTheme.colorScheme.error) }
        }
    }
}

/** Form tambah/ubah alamat (AUTH-05). */
@Composable
fun AddressFormScreen(onBack: () -> Unit, viewModel: AddressFormViewModel = hiltViewModel()) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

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
        topBar = { TemaTopBar(if (viewModel.isEdit) "Ubah Alamat" else "Tambah Alamat", onBack) },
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
            TemaTextField("Nama Penerima", form.recipient, { viewModel.onChange("recipient", it) },
                leadingIcon = Icons.Outlined.Person, error = form.errors["recipient"])
            TemaTextField("Nomor HP Penerima", form.phone, { viewModel.onChange("phone", it) },
                leadingIcon = Icons.Outlined.Phone, error = form.errors["phone"], keyboardType = KeyboardType.Phone)
            TemaTextField("Alamat Lengkap", form.fullAddress, { viewModel.onChange("full_address", it) },
                leadingIcon = Icons.Outlined.Home, placeholder = "Jalan, nomor, kecamatan",
                error = form.errors["full_address"], singleLine = false, minLines = 2)
            TemaTextField("Kota / Kabupaten", form.city, { viewModel.onChange("city", it) },
                leadingIcon = Icons.Outlined.LocationCity, error = form.errors["city"])
            TemaTextField("Kode Pos", form.postalCode, { viewModel.onChange("postal_code", it) },
                leadingIcon = Icons.Outlined.Markunread, error = form.errors["postal_code"],
                keyboardType = KeyboardType.Number, imeAction = ImeAction.Done)
            Spacer(Modifier.size(4.dp))
            PrimaryButton("Simpan Alamat", viewModel::save, loading = state is UiState.Loading)
        }
    }
}
