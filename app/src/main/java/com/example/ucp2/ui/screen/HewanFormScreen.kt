package com.example.ucp2.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2.ui.components.NeuButton
import com.example.ucp2.ui.components.NeuTextField
import com.example.ucp2.ui.theme.NeuColors
import com.example.ucp2.ui.theme.neuInset
import com.example.ucp2.ui.theme.neuRaised
import com.example.ucp2.ui.viewmodel.HewanFormViewModel

// hewanId == null  -> mode TAMBAH
// hewanId != null  -> mode UBAH (data lama diambil dari server lalu diisi ke form)
@Composable
fun HewanFormScreen(
    hewanId: Int?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onLogout: () -> Unit,
    viewModel: HewanFormViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(hewanId) { viewModel.load(hewanId) }
    LaunchedEffect(state.isSaved) { if (state.isSaved) onSaved() }
    LaunchedEffect(state.sessionExpired) { if (state.sessionExpired) onLogout() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NeuColors.Background)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (hewanId == null) "Tambah Hewan" else "Ubah Hewan",
            color = NeuColors.TextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        if (state.isLoading) {
            CircularProgressIndicator(
                color = NeuColors.Accent,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }

        NeuTextField(
            value = state.nama,
            onValueChange = viewModel::onNamaChange,
            label = "Nama hewan"
        )
        NeuTextField(
            value = state.jenis,
            onValueChange = viewModel::onJenisChange,
            label = "Jenis (contoh: Sapi, Kambing)"
        )
        NeuTextField(
            value = state.tanggalLahir,
            onValueChange = viewModel::onTanggalChange,
            label = "Tanggal lahir (YYYY-MM-DD)"
        )
        NeuTextField(
            value = state.harga,
            onValueChange = viewModel::onHargaChange,
            label = "Harga (Rp)",
            keyboardType = KeyboardType.Number
        )

        Text("Status", color = NeuColors.TextSecondary, fontSize = 14.sp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            StatusChip(
                text = "Tersedia",
                selected = state.status == "tersedia",
                onClick = { viewModel.onStatusChange("tersedia") }
            )
            StatusChip(
                text = "Terjual",
                selected = state.status == "terjual",
                onClick = { viewModel.onStatusChange("terjual") }
            )
        }

        state.errorMessage?.let {
            Text(it, color = NeuColors.Error, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(4.dp))

        NeuButton(
            text = "Simpan",
            onClick = { viewModel.save(hewanId) },
            isLoading = state.isSaving,
            modifier = Modifier.padding(horizontal = 6.dp)
        )

        Text(
            text = "Batal",
            color = NeuColors.TextSecondary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clickable { onBack() }
                .padding(12.dp)
        )
    }
}

@Composable
private fun RowScope.StatusChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .then(
                if (selected) Modifier.neuInset(24.dp)
                else Modifier.neuRaised(24.dp, 6.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) NeuColors.Accent else NeuColors.TextSecondary,
            fontWeight = FontWeight.Bold
        )
    }
}