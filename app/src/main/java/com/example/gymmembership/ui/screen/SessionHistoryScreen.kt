package com.example.gymmembership.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gymmembership.data.model.Session
import com.example.gymmembership.ui.theme.*
import com.example.gymmembership.viewmodel.GymViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionHistoryScreen(memberId: Int, viewModel: GymViewModel, onBack: () -> Unit) {
    val sessions by viewModel.getSessions(memberId).collectAsStateWithLifecycle(initialValue = emptyList())
    val member by viewModel.getMember(memberId).collectAsStateWithLifecycle(initialValue = null)

    Scaffold(
        containerColor = BgLight,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(NavyDark, NavyMid)))
                    .statusBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Column {
                        Text("Riwayat Sesi", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                        member?.let {
                            Text(it.name, fontSize = 12.sp, color = CyanAccent)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Summary bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(BgSurface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🏃", fontSize = 18.sp)
                    }
                    Column {
                        Text("Total Kunjungan", fontSize = 11.sp, color = TextSecondary)
                        Text("${sessions.size} sesi", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                    }
                }
            }

            HorizontalDivider(color = Color(0xFFEEEEEE))

            if (sessions.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📋", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("Belum ada riwayat sesi", fontWeight = FontWeight.Medium, color = TextSecondary)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(sessions) { index, session ->
                        SessionItem(session = session, index = sessions.size - index)
                    }
                }
            }
        }
    }
}

@Composable
fun SessionItem(session: Session, index: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Nomor sesi
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        Brush.verticalGradient(listOf(BluePrimary, CyanDark)),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "#$index",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "📅 ${session.checkInDate}",
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    fontSize = 14.sp
                )
                if (session.notes.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "📝 ${session.notes}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}
