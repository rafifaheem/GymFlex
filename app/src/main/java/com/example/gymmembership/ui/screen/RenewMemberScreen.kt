package com.example.gymmembership.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import com.example.gymmembership.data.model.MemberPackage
import com.example.gymmembership.ui.theme.*
import com.example.gymmembership.viewmodel.GymViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RenewMemberScreen(
    memberId: Int,
    viewModel: GymViewModel,
    onBack: () -> Unit
) {
    val member by viewModel.getMember(memberId).collectAsStateWithLifecycle(initialValue = null)
    var selectedPackage by remember { mutableStateOf(MemberPackage.BASIC) }
    var showSuccess by remember { mutableStateOf(false) }
    val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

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
                        Text("Perpanjang Membership", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Color.White)
                        Text("Pilih paket perpanjangan", fontSize = 12.sp, color = CyanAccent)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            member?.let { m ->
                val isExpired = viewModel.isExpired(m.expiredDate)

                // Info member
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(
                                    if (isExpired) Brush.radialGradient(listOf(Color(0xFF9E9E9E), Color(0xFF616161)))
                                    else Brush.radialGradient(listOf(BluePrimary, NavyMid)),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(m.name.first().uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(m.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                            Text("Paket saat ini: ${m.packageType}", fontSize = 12.sp, color = TextSecondary)
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isExpired) ErrorLight else SuccessLight)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    if (isExpired) "❌ Expired" else "✅ Aktif",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isExpired) ErrorRed else SuccessGreen
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(BgSurface)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text("📅 Expired saat ini: ${m.expiredDate}", fontSize = 12.sp, color = TextSecondary)
                }

                Text("Pilih Paket Perpanjangan", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)

                // Pilihan paket
                MemberPackage.entries.forEach { pkg ->
                    val baseDate = try {
                        val expiredDate = LocalDate.parse(m.expiredDate, formatter)
                        if (expiredDate.isAfter(LocalDate.now())) expiredDate else LocalDate.now()
                    } catch (e: Exception) { LocalDate.now() }
                    val newExpired = baseDate.plusMonths(pkg.durationMonths.toLong())
                    val isSelected = selectedPackage == pkg

                    val gradient = when (pkg) {
                        MemberPackage.GOLD -> listOf(GoldGradientStart, GoldGradientEnd)
                        MemberPackage.SILVER -> listOf(SilverGradientStart, SilverGradientEnd)
                        MemberPackage.BASIC -> listOf(BasicGradientStart, BasicGradientEnd)
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        elevation = CardDefaults.cardElevation(if (isSelected) 6.dp else 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isSelected) Brush.horizontalGradient(gradient)
                                    else Brush.horizontalGradient(listOf(Color.White, Color.White))
                                )
                                .clickable { selectedPackage = pkg }
                                .padding(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedPackage = pkg },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = if (isSelected) Color.White else BluePrimary,
                                        unselectedColor = TextHint
                                    )
                                )
                                Spacer(Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        pkg.label,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) Color.White else TextPrimary
                                    )
                                    Text(
                                        "Expired baru: ${newExpired.format(formatter)}",
                                        fontSize = 12.sp,
                                        color = if (isSelected) Color.White.copy(alpha = 0.9f) else BluePrimary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                if (showSuccess) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SuccessLight)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("✅", fontSize = 20.sp)
                            Text(
                                "Membership berhasil diperpanjang!",
                                color = SuccessGreen,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        viewModel.renewMember(m, selectedPackage) {
                            showSuccess = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    enabled = !showSuccess,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(listOf(BluePrimary, CyanDark)),
                                RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Perpanjang Membership", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }

                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (showSuccess) "Kembali" else "Batal", color = BluePrimary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
