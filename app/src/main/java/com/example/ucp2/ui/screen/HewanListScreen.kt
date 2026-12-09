package com.example.ucp2.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2.data.model.Hewan
import com.example.ucp2.ui.components.NeuButton
import com.example.ucp2.ui.components.NeuTextField
import com.example.ucp2.ui.theme.NeuColors
import com.example.ucp2.ui.theme.neuRaised
import com.example.ucp2.ui.viewmodel.HewanListViewModel
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

@Composable
fun HewanListScreen(
    onAddClick: () -> Unit,
    onEditClick: (Int) -> Unit,
    onLogout: () -> Unit,
    viewModel: HewanListViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var deleteTarget by remember { mutableStateOf<Hewan?>(null) }

    // Setiap kali layar ini tampil (termasuk setelah kembali dari form), muat ulang data
    LaunchedEffect(Unit) { viewModel.loadHewan() }

    // Token salah / kadaluarsa -> keluar ke halaman login
    LaunchedEffect(state.sessionExpired) {
        if (state.sessionExpired) onLogout()
    }

    // Pesan sukses hilang sendiri setelah 2,5 detik
    LaunchedEffect(state.infoMessage) {
        if (state.infoMessage != null) {
            delay(2500)
            viewModel.clearMessages()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NeuColors.Background)
            .systemBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // ===== Header =====
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Selamat datang,", color = NeuColors.TextSecondary, fontSize = 14.sp)
                Text(
                    text = viewModel.username,
                    color = NeuColors.TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Keluar",
                color = NeuColors.Accent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable { onLogout() }
                    .padding(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ===== Kolom pencarian (S pada CRUDS) =====
        NeuTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            label = "Cari nama, jenis, atau status",
            leadingIcon = Icons.Filled.Search,
            imeAction = ImeAction.Search
        )

        Spacer(modifier = Modifier.height(12.dp))

        state.infoMessage?.let {
            Text(it, color = NeuColors.Accent, fontSize = 14.sp)
        }
        state.errorMessage?.let {
            Text(it, color = NeuColors.Error, fontSize = 14.sp)
        }

        // ===== Daftar katalog (R pada CRUDS) =====
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val list = state.filteredItems
            when {
                state.isLoading && state.items.isEmpty() -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = NeuColors.Accent
                    )
                }
                list.isEmpty() -> {
                    Text(
                        text = if (state.query.isBlank()) "Belum ada data hewan.\nTekan Tambah Hewan untuk mulai."
                        else "Tidak ada hewan yang cocok dengan pencarian.",
                        color = NeuColors.TextSecondary,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        contentPadding = PaddingValues(vertical = 14.dp)
                    ) {
                        items(items = list, key = { it.id ?: it.hashCode() }) { hewan ->
                            HewanCard(
                                hewan = hewan,
                                onClick = { hewan.id?.let(onEditClick) },
                                onDeleteClick = { deleteTarget = hewan }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ===== Tombol tambah (C pada CRUDS) =====
        NeuButton(
            text = "Tambah Hewan",
            onClick = onAddClick,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
        )
    }

    // ===== Dialog konfirmasi hapus (D pada CRUDS) =====
    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = NeuColors.Background,
            title = { Text("Hapus data?", color = NeuColors.TextPrimary) },
            text = {
                Text(
                    "Data \"${target.nama}\" akan dihapus permanen.",
                    color = NeuColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    target.id?.let { viewModel.deleteHewan(it) }
                    deleteTarget = null
                }) {
                    Text("Hapus", color = NeuColors.Error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Batal", color = NeuColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun HewanCard(
    hewan: Hewan,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .neuRaised(20.dp, 6.dp)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = hewan.nama,
                color = NeuColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(hewan.jenis, color = NeuColors.TextSecondary, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Lahir: ${hewan.tanggalLahir?.take(10) ?: "-"}",
                color = NeuColors.TextSecondary,
                fontSize = 13.sp
            )
            Text(
                text = "Rp ${NumberFormat.getInstance(Locale("id", "ID")).format(hewan.harga)}",
                color = NeuColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = hewan.status.replaceFirstChar { it.uppercase() },
                color = if (hewan.status == "tersedia") NeuColors.Accent else NeuColors.Error,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        IconButton(onClick = onDeleteClick) {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = "Hapus",
                tint = NeuColors.Error
            )
        }
    }
}