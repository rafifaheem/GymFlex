package com.example.gymmembership.ui.screen

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.example.gymmembership.ui.theme.*
import com.example.gymmembership.viewmodel.GymViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

fun generateQrBitmap(content: String, size: Int = 512): Bitmap {
    val hints = mapOf(EncodeHintType.MARGIN to 1)
    val writer = QRCodeWriter()
    val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size, hints)
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
    for (x in 0 until size) {
        for (y in 0 until size) {
            bitmap.setPixel(x, y, if (bitMatrix[x, y]) AndroidColor.BLACK else AndroidColor.WHITE)
        }
    }
    return bitmap
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrCheckInScreen(
    memberId: Int,
    viewModel: GymViewModel,
    onBack: () -> Unit
) {
    val member by viewModel.getMember(memberId).collectAsStateWithLifecycle(initialValue = null)
    val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    val today = LocalDate.now().format(formatter)
    val checkInState by viewModel.checkInState.collectAsStateWithLifecycle()

    var checkInResult by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(memberId) {
        viewModel.checkTodayStatus(memberId)
    }

    val qrContent = "GYMFLEX:CHECK_IN:$memberId:$today"
    val qrBitmap = remember(qrContent) { generateQrBitmap(qrContent) }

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
                    Text("Check In QR", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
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
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(
                                    Brush.radialGradient(listOf(BluePrimary, NavyMid)),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(m.name.first().uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                        Column {
                            Text(m.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                            Text("ID #${m.id.toString().padStart(4, '0')} · ${m.packageType}", fontSize = 12.sp, color = TextSecondary)
                        }
                    }
                }

                when {
                    isExpired -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ErrorLight)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("⚠️", fontSize = 24.sp)
                                Text("Membership sudah expired!\nTidak bisa check in.", color = ErrorRed, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    checkInState.alreadyCheckedIn || checkInState.justCheckedIn -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(32.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .background(SuccessLight, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("✅", fontSize = 36.sp)
                                }
                                Text("Sudah Check In!", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = SuccessGreen)
                                Text(today, fontSize = 13.sp, color = TextSecondary)
                                Text("Sampai jumpa besok!", fontSize = 12.sp, color = TextHint)
                            }
                        }
                    }

                    else -> {
                        Text(
                            "Tunjukkan QR Code ini ke admin",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = TextSecondary
                        )

                        // QR Card
                        Card(
                            modifier = Modifier.size(260.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(8.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = qrBitmap.asImageBitmap(),
                                    contentDescription = "QR Check In",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        // Tanggal berlaku
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(BgSurface)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("📅 Berlaku: $today", fontSize = 12.sp, color = TextSecondary)
                        }

                        HorizontalDivider(color = Color(0xFFEEEEEE))

                        Text("Atau konfirmasi langsung:", fontSize = 12.sp, color = TextHint, textAlign = TextAlign.Center)

                        checkInResult?.let { (success, message) ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (success) SuccessLight else ErrorLight
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(if (success) "✅" else "⚠️", fontSize = 18.sp)
                                    Text(
                                        message,
                                        color = if (success) SuccessGreen else ErrorRed,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                isLoading = true
                                viewModel.doCheckIn(memberId) { success, message ->
                                    checkInResult = Pair(success, message)
                                    isLoading = false
                                    if (success) viewModel.checkTodayStatus(memberId)
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            enabled = !isLoading && checkInResult?.first != true,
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
                                if (isLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Text("Konfirmasi Check In", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Kembali", color = BluePrimary)
                }
            }
        }
    }
}
