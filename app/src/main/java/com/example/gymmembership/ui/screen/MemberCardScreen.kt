package com.example.gymmembership.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import com.example.gymmembership.ui.theme.*
import com.example.gymmembership.viewmodel.GymViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberCardScreen(
    memberId: Int,
    viewModel: GymViewModel,
    onCheckIn: () -> Unit,
    onHistory: () -> Unit,
    onRenew: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    onLogout: (() -> Unit)? = null,
    onEditProfile: (() -> Unit)? = null,
    onQrCheckIn: (() -> Unit)? = null
) {
    val member by viewModel.getMember(memberId).collectAsStateWithLifecycle(initialValue = null)
    val sessionCount by viewModel.getSessionCount(memberId).collectAsStateWithLifecycle(initialValue = 0)
    var showDeleteDialog by remember { mutableStateOf(false) }
    val isAdmin = viewModel.isAdmin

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    } else {
                        Spacer(Modifier.width(12.dp))
                    }
                    Text(
                        "Kartu Member",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    if (!isAdmin && onEditProfile != null) {
                        IconButton(onClick = onEditProfile) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White)
                        }
                    }
                    if (isAdmin) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color.White)
                        }
                    }
                    if (onLogout != null) {
                        IconButton(onClick = onLogout) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color.White)
                        }
                    }
                }
            }
        }
    ) { padding ->
        member?.let { m ->
            val isExpired = viewModel.isExpired(m.expiredDate)
            val cardGradient = when {
                isExpired -> listOf(ExpiredGradientStart, ExpiredGradientEnd)
                m.packageType == "GOLD" -> listOf(GoldGradientStart, GoldGradientEnd)
                m.packageType == "SILVER" -> listOf(SilverGradientStart, SilverGradientEnd)
                else -> listOf(BasicGradientStart, BasicGradientEnd)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Membership Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(cardGradient))
                        .padding(24.dp)
                ) {
                    // Dekorasi lingkaran
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 30.dp, y = (-30).dp)
                            .background(Color.White.copy(alpha = 0.08f), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .align(Alignment.BottomStart)
                            .offset(x = (-20).dp, y = 20.dp)
                            .background(Color.White.copy(alpha = 0.06f), CircleShape)
                    )

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🏋️ GymFlex", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    if (isExpired) "EXPIRED" else m.packageType,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Column {
                            Text(
                                m.name,
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                "ID #${m.id.toString().padStart(4, '0')}",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 13.sp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Bergabung", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                                Text(m.startDate, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Berlaku hingga", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                                Text(m.expiredDate, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                // Info cards grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InfoCard("📧", "Email", m.email, Modifier.weight(1f))
                    InfoCard("📱", "No. HP", m.phone, Modifier.weight(1f))
                }

                // Total sesi
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(BgSurface, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🏃", fontSize = 20.sp)
                        }
                        Column {
                            Text("Total Kunjungan", fontSize = 12.sp, color = TextSecondary)
                            Text("$sessionCount sesi", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary)
                        }
                    }
                }

                // Warning expired
                if (isExpired) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ErrorLight),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("⚠️", fontSize = 20.sp)
                            Text(
                                "Membership sudah expired. Harap perpanjang paket.",
                                color = ErrorRed,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Action buttons
                if (isAdmin) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Check In
                        Button(
                            onClick = onCheckIn,
                            modifier = Modifier.weight(1f).height(48.dp),
                            enabled = !isExpired,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (!isExpired) Brush.horizontalGradient(listOf(BluePrimary, CyanDark))
                                        else Brush.horizontalGradient(listOf(Color.LightGray, Color.LightGray)),
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Check In", color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        // Riwayat
                        OutlinedButton(
                            onClick = onHistory,
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                brush = Brush.horizontalGradient(listOf(BluePrimary, CyanDark))
                            )
                        ) {
                            Text("Riwayat", color = BluePrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    // Perpanjang
                    if (onRenew != null) {
                        Button(
                            onClick = onRenew,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            if (isExpired) listOf(ErrorRed, Color(0xFFE53935))
                                            else listOf(CyanDark, CyanAccent)
                                        ),
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "🔄 ${if (isExpired) "Perpanjang (Expired)" else "Perpanjang Membership"}",
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                } else {
                    // Member buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onHistory,
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                brush = Brush.horizontalGradient(listOf(BluePrimary, CyanDark))
                            )
                        ) {
                            Text("Riwayat Sesi", color = BluePrimary, fontWeight = FontWeight.SemiBold)
                        }
                        if (onQrCheckIn != null) {
                            Button(
                                onClick = onQrCheckIn,
                                modifier = Modifier.weight(1f).height(48.dp),
                                enabled = !isExpired,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            if (!isExpired) Brush.horizontalGradient(listOf(BluePrimary, CyanDark))
                                            else Brush.horizontalGradient(listOf(Color.LightGray, Color.LightGray)),
                                            RoundedCornerShape(12.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Check In", color = Color.White, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            shape = RoundedCornerShape(20.dp),
            title = { Text("Hapus Member?", fontWeight = FontWeight.Bold) },
            text = { Text("Data member dan semua riwayat sesi akan dihapus secara permanen.") },
            confirmButton = {
                TextButton(onClick = {
                    member?.let { viewModel.deleteMember(it) }
                    showDeleteDialog = false
                    onBack?.invoke()
                }) { Text("Hapus", color = ErrorRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
fun InfoCard(icon: String, label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(BgSurface, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 16.sp)
            }
            Column {
                Text(label, fontSize = 10.sp, color = TextHint)
                Text(value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            }
        }
    }
}
