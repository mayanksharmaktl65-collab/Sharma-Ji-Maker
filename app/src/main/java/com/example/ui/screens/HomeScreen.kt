package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.ui.components.StudioBrandingFooter
import com.example.ui.theme.BrandDeepBlue
import com.example.ui.theme.BrandRoyalBlue
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.RainbowBlue
import com.example.ui.theme.RainbowOrange
import com.example.ui.theme.RainbowRed
import com.example.ui.theme.RainbowViolet
import com.example.ui.theme.rainbowHorizontalBrush

@Composable
fun HomeScreen(
    appLanguage: AppLanguage,
    onNavigateToResume: () -> Unit,
    onNavigateToBiodata: () -> Unit
) {
    val isHi = appLanguage == AppLanguage.HINDI

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        // Subtle blurred/tinted personal photo backdrop on Home screen
        Image(
            painter = painterResource(id = R.drawable.img_mayank_personal),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.08f,
            modifier = Modifier.fillMaxSize()
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Front-End Personal Showcase Hero Banner (Top App Bar keeps Sharma Ji Maker Logo)
            item {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    shadowElevation = 6.dp,
                    border = BorderStroke(2.2.dp, rainbowHorizontalBrush()),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(216.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_mayank_personal),
                            contentDescription = "Mayank Sharma - Sharma Ji Maker",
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
                                            BrandDeepBlue.copy(alpha = 0.88f)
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
                                    text = "MSD STUDIO",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = BrandDeepBlue,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "Sharma Ji Maker",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                            Text(
                                text = if (isHi)
                                    "रिज्यूम / CV एवं विवाह बायोडाटा"
                                else
                                    "Resume / CV & Bio Data Creator",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFFFFE599)
                            )
                        }
                    }
                }
            }

            // Primary Action 1: Create Resume / CV
            item {
                RainbowFeatureCard(
                    title = if (isHi) "रिज्यूम / CV बिल्डर" else "Resume / CV Builder",
                    subtitle = if (isHi)
                        "प्रोफेशनल A4 रिज्यूम, फॉन्ट एडिटर व PDF प्रिंट"
                    else
                        "Professional A4 Resume, formatting editor & instant PDF",
                    badge = if (isHi) "ATS A4 रेडी" else "ATS A4 Ready",
                    icon = Icons.Rounded.Description,
                    accentGradient = listOf(RainbowBlue, RainbowViolet),
                    buttonColor = BrandRoyalBlue,
                    buttonLabel = if (isHi) "रिज्यूम / CV बनाएं" else "Create Resume / CV",
                    onClick = onNavigateToResume,
                    testTag = "home_resume_card_button"
                )
            }

            // Primary Action 2: Create Bio Data
            item {
                RainbowFeatureCard(
                    title = if (isHi) "बायोडाटा बिल्डर" else "Bio Data Builder",
                    subtitle = if (isHi)
                        "श्री गणेशाय नमः, गोत्र चयन एवं A4 PDF बायोडाटा"
                    else
                        "Auspicious Ganesha header, verified Gotras & A4 PDF",
                    badge = if (isHi) "हिन्दी / English" else "English / Hindi",
                    icon = Icons.Rounded.Favorite,
                    accentGradient = listOf(RainbowRed, RainbowOrange, GoldAccent),
                    buttonColor = Color(0xFF9C1922),
                    buttonLabel = if (isHi) "बायोडाटा बनाएं" else "Create Bio Data",
                    onClick = onNavigateToBiodata,
                    testTag = "home_biodata_card_button",
                    showGaneshaPreview = true
                )
            }

            // Official Branded Credit Footer
            item {
                StudioBrandingFooter()
            }
        }
    }
}

@Composable
private fun RainbowFeatureCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    accentGradient: List<Color>,
    buttonColor: Color,
    buttonLabel: String,
    onClick: () -> Unit,
    testTag: String,
    showGaneshaPreview: Boolean = false
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 3.dp,
        border = BorderStroke(1.2.dp, accentGradient.first().copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(Brush.horizontalGradient(accentGradient))
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(accentGradient.map { it.copy(alpha = 0.16f) })),
                        contentAlignment = Alignment.Center
                    ) {
                        if (showGaneshaPreview) {
                            Image(
                                painter = painterResource(id = R.drawable.img_ganesh_maroon),
                                contentDescription = "Ganesha Auspicious Icon",
                                modifier = Modifier.size(36.dp)
                            )
                        } else {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = buttonColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = buttonColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = buttonColor,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(containerColor = buttonColor, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag(testTag)
                ) {
                    Text(text = buttonLabel, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
