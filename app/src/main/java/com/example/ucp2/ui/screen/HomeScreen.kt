package com.example.ucp2.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.ui.components.NeuButton
import com.example.ucp2.ui.theme.NeuColors

@Composable
fun HomeScreen(onLogout: () -> Unit) {
    val context = LocalContext.current
    val username = remember { TokenManager(context).getUsername() ?: "Peternak" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NeuColors.Background)
            .systemBarsPadding()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Selamat datang,", color = NeuColors.TextSecondary, fontSize = 16.sp)
        Text(
            text = username,
            color = NeuColors.TextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(40.dp))
        NeuButton(text = "Keluar", onClick = onLogout)
    }
}