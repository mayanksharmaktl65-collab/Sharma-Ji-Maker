package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.ui.components.StudioBrandingFooter
import com.example.ui.components.WhatsAppQrCard
import com.example.ui.theme.BrandDeepBlue
import com.example.ui.theme.BrandRoyalBlue
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.RainbowBlue
import com.example.ui.theme.RainbowGreen
import com.example.ui.theme.RainbowIndigo
import com.example.ui.theme.RainbowOrange
import com.example.ui.theme.RainbowRed
import com.example.ui.theme.RainbowViolet
import com.example.ui.theme.WhatsAppDarkGreen
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.rainbowHorizontalBrush

@Composable
fun ContactScreen(appLanguage: AppLanguage) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val isHi = appLanguage == AppLanguage.HINDI

    val phoneNumbers = remember { listOf("9571217385", "7597419615", "8890607206") }
    val rowGradients = remember {
        listOf(
            listOf(RainbowRed, RainbowOrange),
            listOf(RainbowGreen, RainbowBlue),
            listOf(RainbowIndigo, RainbowViolet)
        )
    }
    var selectedQrNumber by remember { mutableStateOf(phoneNumbers.first()) }
    val emailAddress = "mayanksharmaktl65@gmail.com"
    val mapsUrl = "https://maps.app.goo.gl/9nzUQ6o8z6mMAuFw5"

    fun openDialer(number: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+91$number"))
        runCatching { context.startActivity(intent) }
    }

    fun openWhatsApp(number: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/91$number"))
        runCatching { context.startActivity(intent) }
    }

    fun openGmail() {
        val gmailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$emailAddress")
            putExtra(Intent.EXTRA_SUBJECT, "Sharma Ji Maker")
            setPackage("com.google.android.gm")
        }
        val opened = runCatching { context.startActivity(gmailIntent) }.isSuccess
        if (!opened) {
            val fallback = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$emailAddress")
                putExtra(Intent.EXTRA_SUBJECT, "Sharma Ji Maker")
            }
            runCatching { context.startActivity(fallback) }
        }
    }

    fun openExactLocation() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(mapsUrl))
        runCatching { context.startActivity(intent) }
    }

    fun copyText(label: String, text: String) {
        clipboard.setText(AnnotatedString(text))
        Toast.makeText(context, "$label copied", Toast.LENGTH_SHORT).show()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Front-End Personal Identity Hero Banner on Contact Screen
            item {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    shadowElevation = 5.dp,
                    border = BorderStroke(2.dp, rainbowHorizontalBrush()),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_mayank_personal),
                            contentDescription = "Mayank Sharma",
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            BrandDeepBlue.copy(alpha = 0.25f),
                                            BrandDeepBlue.copy(alpha = 0.90f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = GoldAccent
                            ) {
                                Text(
                                    text = "PRESENTED BY MSD STUDIO",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = BrandDeepBlue,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Mayank Sharma",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "Verified Developer",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = "Designing and Developer Mayank Sharma",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFFFFE599)
                            )
                        }
                    }
                }
            }

            // Direct WhatsApp Numbers Section (Authentic WhatsApp Icon on every number!)
            item {
                Text(
                    text = if (isHi) "व्हाट्सएप एवं संपर्क नंबर" else "WhatsApp & Contact",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(phoneNumbers.size) { index ->
                val number = phoneNumbers[index]
                val grad = rowGradients[index % rowGradients.size]
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    border = BorderStroke(1.2.dp, grad.first().copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.5.dp)
                                .background(Brush.horizontalGradient(grad))
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { openWhatsApp(number) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_whatsapp),
                                contentDescription = "WhatsApp $number",
                                modifier = Modifier.size(38.dp)
                            )
                            Text(
                                text = "+91 $number",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            FilledTonalIconButton(
                                onClick = { copyText("Number", number) },
                                modifier = Modifier.testTag("copy_phone_$index")
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy $number")
                            }
                            FilledTonalIconButton(
                                onClick = { openDialer(number) },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = grad.first().copy(alpha = 0.16f),
                                    contentColor = grad.first()
                                ),
                                modifier = Modifier.testTag("call_phone_$index")
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = "Call $number")
                            }
                            Surface(
                                shape = CircleShape,
                                color = WhatsAppGreen.copy(alpha = 0.14f),
                                onClick = { openWhatsApp(number) },
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("whatsapp_phone_$index")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_whatsapp),
                                        contentDescription = "Open WhatsApp $number",
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Official Gmail Card (Tap opens Gmail directly)
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    border = BorderStroke(1.2.dp, RainbowRed.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.5.dp)
                                .background(Brush.horizontalGradient(listOf(Color(0xFF4285F4), Color(0xFFEA4335), Color(0xFFFBBC04), Color(0xFF34A853))))
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { openGmail() }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_gmail),
                                contentDescription = "Gmail",
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Gmail",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = emailAddress,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            FilledTonalIconButton(
                                onClick = { copyText("Gmail ID", emailAddress) },
                                modifier = Modifier.testTag("copy_email_button")
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Gmail ID")
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFEA4335).copy(alpha = 0.12f),
                                onClick = ::openGmail,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("send_email_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_gmail),
                                        contentDescription = "Open Gmail",
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Exact Verified Google Maps Location Card (Tap opens exact pin directly in Maps + Copy)
            item {
                val studioLocation = if (isHi) "रामू पंडित जी का घर, राजस्थान" else "Ramu Pandit Ji Ka Ghar, Rajasthan"
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    border = BorderStroke(1.2.dp, RainbowOrange.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.5.dp)
                                .background(Brush.horizontalGradient(listOf(RainbowOrange, RainbowRed, GoldAccent)))
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { openExactLocation() }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(RainbowOrange.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = "Open Exact Location on Google Maps",
                                    tint = RainbowOrange
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isHi) "लोकेशन (गूगल मैप्स)" else "Exact Location (Google Maps)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = studioLocation,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            FilledTonalIconButton(
                                onClick = { copyText("Location", "$studioLocation\n$mapsUrl") },
                                modifier = Modifier.testTag("copy_location_button")
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Location")
                            }
                            FilledTonalIconButton(
                                onClick = ::openExactLocation,
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = RainbowOrange,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("open_location_maps_button")
                            ) {
                                Icon(Icons.Rounded.Directions, contentDescription = "Open in Google Maps")
                            }
                        }
                    }
                }
            }

            // Scannable WhatsApp QR Code Card
            item {
                WhatsAppQrCard(
                    numbers = phoneNumbers,
                    selectedNumber = selectedQrNumber,
                    onSelectNumber = { selectedQrNumber = it },
                    onOpenWhatsApp = ::openWhatsApp
                )
            }

            item {
                Spacer(modifier = Modifier.height(2.dp))
                StudioBrandingFooter()
            }
        }
    }
}
