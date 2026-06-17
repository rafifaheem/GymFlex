package com.example.gymmembership.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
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
import com.example.gymmembership.data.model.Member
import com.example.gymmembership.ui.theme.*
import com.example.gymmembership.viewmodel.GymViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: GymViewModel,
    onAddMember: () -> Unit,
    onMemberClick: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val members by viewModel.members.collectAsStateWithLifecycle()
    val expiredCount = members.count { viewModel.isExpired(it.expiredDate) }
    val activeCount = members.size - expiredCount

    Scaffold(
        containerColor = BgLight,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(NavyDark, NavyMid)))
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("GymFlex", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text("Dashboard Admin", fontSize = 12.sp, color = CyanAccent)
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color.White)
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddMember,
                containerColor = CyanAccent,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Member", tint = Color.White)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                // Summary cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryCard(
                        label = "Total Member",
                        value = "${members.size}",
                        icon = "👥",
                        gradient = listOf(BluePrimary, NavyMid),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        label = "Aktif",
                        value = "$activeCount",
                        icon = "✅",
                        gradient = listOf(Color(0xFF00897B), Color(0xFF00695C)),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        label = "Expired",
                        value = "$expiredCount",
                        icon = "⚠️",
                        gradient = listOf(Color(0xFFE53935), Color(0xFFC62828)),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Daftar Member",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextPrimary
                )
            }

            if (members.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("👤", fontSize = 48.sp)
                            Spacer(Modifier.height(12.dp))
                            Text("Belum ada member", fontWeight = FontWeight.Medium, color = TextSecondary)
                            Text("Tambah member baru dengan tombol +", fontSize = 12.sp, color = TextHint)
                        }
                    }
                }
            } else {
                items(members) { member ->
                    MemberListItem(
                        member = member,
                        isExpired = viewModel.isExpired(member.expiredDate),
                        onClick = { onMemberClick(member.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun SummaryCard(
    label: String,
    value: String,
    icon: String,
    gradient: List<Color>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(gradient))
                .padding(12.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(icon, fontSize = 22.sp)
                Spacer(Modifier.height(4.dp))
                Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text(label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.8f))
            }
        }
    }
}

@Composable
fun MemberListItem(member: Member, isExpired: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Avatar initial
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        if (isExpired) Brush.radialGradient(listOf(Color(0xFF9E9E9E), Color(0xFF616161)))
                        else Brush.radialGradient(listOf(BluePrimary, NavyMid)),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    member.name.first().uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(member.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                Text(member.email, fontSize = 12.sp, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Exp: ", fontSize = 11.sp, color = TextHint)
                    Text(member.expiredDate, fontSize = 11.sp, color = if (isExpired) ErrorRed else TextSecondary)
                }
            }

            // Badge paket
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when (member.packageType) {
                                "GOLD" -> Color(0xFFFFF8E1)
                                "SILVER" -> Color(0xFFECEFF1)
                                else -> Color(0xFFE3F2FD)
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        member.packageType,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (member.packageType) {
                            "GOLD" -> Color(0xFFE65100)
                            "SILVER" -> Color(0xFF37474F)
                            else -> BluePrimary
                        }
                    )
                }
                if (isExpired) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ErrorLight)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("EXPIRED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = ErrorRed)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SuccessLight)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("AKTIF", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                    }
                }
            }
        }
    }
}
