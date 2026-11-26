package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.WhatsAppDarkGreen
import com.example.ui.theme.WhatsAppGreen
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

@Composable
fun WhatsAppQrCard(
    numbers: List<String>,
    selectedNumber: String,
    onSelectNumber: (String) -> Unit,
    onOpenWhatsApp: (String) -> Unit
) {
    val qrUrl = "https://wa.me/91$selectedNumber"
    val bitMatrix = remember(qrUrl) {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
            EncodeHintType.MARGIN to 1
        )
        QRCodeWriter().encode(qrUrl, BarcodeFormat.QR_CODE, 41, 41, hints)
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.5.dp, WhatsAppGreen.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            RainbowAccentBar(height = 4.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_whatsapp),
                        contentDescription = "WhatsApp",
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = "WhatsApp QR Code",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Number Selector Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    numbers.forEachIndexed { idx, num ->
                        val selected = num == selectedNumber
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectNumber(num) },
                            label = {
                                Text(
                                    text = num,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WhatsAppDarkGreen,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("qr_number_chip_$idx")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Crisp QR Frame with authentic WhatsApp Logo in the center
                Box(
                    modifier = Modifier
                        .size(230.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFFFFFFFF), Color(0xFFF3FBF6))
                            )
                        )
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cols = bitMatrix.width
                        val rows = bitMatrix.height
                        val cellW = size.width / cols
                        val cellH = size.height / rows
                        val centerStart = (cols * 0.37f).toInt()
                        val centerEnd = (cols * 0.63f).toInt()

                        for (y in 0 until rows) {
                            for (x in 0 until cols) {
                                if (x in centerStart..centerEnd && y in centerStart..centerEnd) continue
                                if (bitMatrix[x, y]) {
                                    val isFinderZone = (x < 9 && y < 9) || (x >= cols - 9 && y < 9) || (x < 9 && y >= rows - 9)
                                    val dotColor = if (isFinderZone) WhatsAppDarkGreen else Color(0xFF0B2219)
                                    drawRoundRect(
                                        color = dotColor,
                                        topLeft = Offset(x * cellW + cellW * 0.08f, y * cellH + cellH * 0.08f),
                                        size = Size(cellW * 0.84f, cellH * 0.84f),
                                        cornerRadius = CornerRadius(cellW * 0.3f, cellH * 0.3f)
                                    )
                                }
                            }
                        }

                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val badgeR = size.minDimension * 0.145f
                        drawCircle(color = Color.White, radius = badgeR + 4.dp.toPx(), center = Offset(cx, cy))
                        drawCircle(
                            color = GoldAccent,
                            radius = badgeR + 2.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }

                    // Authentic WhatsApp Vector Icon centered cleanly inside QR
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_whatsapp),
                            contentDescription = "WhatsApp QR Icon",
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WhatsAppGreen.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.55f)),
                    onClick = { onOpenWhatsApp(selectedNumber) },
                    modifier = Modifier.testTag("qr_open_whatsapp_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_whatsapp),
                            contentDescription = "Open WhatsApp",
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "WhatsApp +91 $selectedNumber",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = WhatsAppDarkGreen
                        )
                    }
                }
            }
        }
    }
}
