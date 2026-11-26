package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.BiodataData
import com.example.model.BiodataFrameStyle
import com.example.model.ResumeData
import com.example.model.ResumeTemplate
import com.example.pdf.A4PdfGenerator
import com.example.pdf.A4PrintHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ResumeA4PreviewSheet(
    resume: ResumeData,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pageBitmaps by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    var isRendering by remember { mutableStateOf(true) }

    LaunchedEffect(resume) {
        isRendering = true
        val rendered = withContext(Dispatchers.IO) {
            runCatching {
                val file = A4PdfGenerator.generateResumePreviewFile(context, resume)
                A4PrintHelper.renderPdfPagesToBitmaps(file, targetWidth = 960)
            }.getOrDefault(emptyList())
        }
        pageBitmaps = rendered
        isRendering = false
    }

    RenderedA4PagesViewer(
        pages = pageBitmaps,
        isRendering = isRendering,
        documentLabel = "A4 Resume / CV Print Preview",
        modifier = modifier
    )
}

@Composable
fun BiodataA4PreviewSheet(
    b: BiodataData,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pageBitmaps by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    var isRendering by remember { mutableStateOf(true) }

    LaunchedEffect(b) {
        isRendering = true
        val rendered = withContext(Dispatchers.IO) {
            runCatching {
                val file = A4PdfGenerator.generateBiodataPreviewFile(context, b)
                A4PrintHelper.renderPdfPagesToBitmaps(file, targetWidth = 960)
            }.getOrDefault(emptyList())
        }
        pageBitmaps = rendered
        isRendering = false
    }

    RenderedA4PagesViewer(
        pages = pageBitmaps,
        isRendering = isRendering,
        documentLabel = "A4 Marriage Biodata Print Preview",
        modifier = modifier
    )
}

@Composable
private fun RenderedA4PagesViewer(
    pages: List<Bitmap>,
    isRendering: Boolean,
    documentLabel: String,
    modifier: Modifier = Modifier
) {
    var zoomedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$documentLabel  |  210×297 mm",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (pages.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${pages.size} A4 ${if (pages.size == 1) "Page" else "Pages"}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        if (isRendering && pages.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(595f / 842f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator()
                        Text(
                            text = "Rendering High-Res A4 Print Preview...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            pages.forEachIndexed { index, bitmap ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White,
                    shadowElevation = 10.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(595f / 842f)
                        .clickable { zoomedBitmap = bitmap }
                        .testTag("a4_preview_page_$index")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "$documentLabel Page ${index + 1}",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xBB16141C),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ZoomIn,
                                    contentDescription = "Zoom Page",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Tap to Zoom",
                                    color = Color.White,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    zoomedBitmap?.let { bmp ->
        Dialog(
            onDismissRequest = { zoomedBitmap = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            var scale by remember { mutableFloatStateOf(1f) }
            var offset by remember { mutableStateOf(Offset.Zero) }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xEE0D0B12))
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(1f, 3.5f)
                            scale = newScale
                            offset = if (newScale > 1f) offset + pan else Offset.Zero
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Zoomed A4 Page",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offset.x,
                            translationY = offset.y
                        )
                )
                Surface(
                    shape = CircleShape,
                    color = Color(0xCC221E2A),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(20.dp)
                ) {
                    IconButton(onClick = { zoomedBitmap = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Zoom", tint = Color.White)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xCC221E2A),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 24.dp)
                ) {
                    Text(
                        text = "Pinch to Zoom  |  True ISO A4 Print Sheet",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

/**
 * 7 Rainbow Colors (VIBGYOR) + Classic White Filigree Mini-A4 Carousel for Marriage Biodata
 */
@Composable
fun BiodataTemplateCarousel(
    selectedStyle: BiodataFrameStyle,
    isHindi: Boolean,
    onSelect: (BiodataFrameStyle) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BiodataFrameStyle.entries.forEach { style ->
            val selected = style == selectedStyle
            val (bgTop, bgBottom, borderCol, barCol, textCol) = when (style) {
                BiodataFrameStyle.RED_ROYAL_MAROON -> arrayOf(Color(0xFF7E0E15), Color(0xFF470509), Color(0xFFECC15E), Color(0xFFF7CB6A), Color.White)
                BiodataFrameStyle.BLUE_PEACOCK_TEAL -> arrayOf(Color(0xFF0B5063), Color(0xFF042632), Color(0xFFF4BF2E), Color(0xFFF4BC1E), Color.White)
                BiodataFrameStyle.CLASSIC_WHITE_ORNATE -> arrayOf(Color.White, Color(0xFFFAFAFA), Color(0xFF19191B), Color(0xFF222222), Color(0xFF19191B))
                BiodataFrameStyle.ORANGE_SAFFRON_ROYAL -> arrayOf(Color(0xFF9A380B), Color(0xFF571D04), Color(0xFFF6C654), Color(0xFFF5C03E), Color.White)
                BiodataFrameStyle.YELLOW_GOLDEN_IVORY -> arrayOf(Color(0xFFFFF9E3), Color(0xFFF5DC9B), Color(0xFFA86E08), Color(0xFFE9BA43), Color(0xFF3E1B02))
                BiodataFrameStyle.GREEN_ROYAL_EMERALD -> arrayOf(Color(0xFF115945), Color(0xFF072D22), Color(0xFFECC154), Color(0xFFEBBF4B), Color.White)
                BiodataFrameStyle.INDIGO_MIDNIGHT_GOLD -> arrayOf(Color(0xFF1C256B), Color(0xFF0C113B), Color(0xFFECC15B), Color(0xFFEBC054), Color.White)
                BiodataFrameStyle.VIOLET_ROYAL_AMETHYST -> arrayOf(Color(0xFF4B186E), Color(0xFF25083B), Color(0xFFEFC563), Color(0xFFF7CF6E), Color.White)
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(92.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelect(style) }
                    .padding(2.dp)
                    .testTag("biodata_tpl_${style.name.lowercase()}")
            ) {
                Box(
                    modifier = Modifier
                        .width(84.dp)
                        .height(114.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
                        .border(
                            width = if (selected) 2.6.dp else 1.2.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else borderCol,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(1.dp, borderCol, RoundedCornerShape(4.dp))
                            .padding(5.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "श्री गणेशाय नमः",
                                fontSize = 5.8.sp,
                                color = borderCol,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.5.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(barCol)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    repeat(4) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(2.5.dp)
                                                .background(textCol.copy(alpha = 0.72f))
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(width = 17.dp, height = 21.dp)
                                        .border(1.dp, borderCol, RoundedCornerShape(2.dp))
                                        .background(textCol.copy(alpha = 0.22f))
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(barCol.copy(alpha = 0.85f))
                            )
                            repeat(3) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(2.5.dp)
                                        .background(textCol.copy(alpha = 0.58f))
                                )
                            }
                        }
                    }
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Selected Template",
                            tint = Color(0xFF22C55E),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(18.dp)
                                .background(Color.White, CircleShape)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = if (isHindi) style.titleHi else style.titleEn,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * 7 Rainbow Colors (VIBGYOR) + Classic White Mini-A4 Carousel for Resume / CV
 */
@Composable
fun ResumeTemplateCarousel(
    selectedTemplate: ResumeTemplate,
    isHindi: Boolean,
    onSelect: (ResumeTemplate) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ResumeTemplate.entries.forEach { tpl ->
            val selected = tpl == selectedTemplate

            val (primaryCol, accentCol, lightHeader) = when (tpl) {
                ResumeTemplate.BLUE_NAVY_SIDEBAR -> Triple(Color(0xFF0D3D56), Color(0xFFF0BC2E), false)
                ResumeTemplate.RED_CRIMSON_EDITORIAL -> Triple(Color(0xFF761119), Color(0xFFE2B44B), false)
                ResumeTemplate.GREEN_EMERALD_SIDEBAR -> Triple(Color(0xFF0E4D3A), Color(0xFFE8BE4B), false)
                ResumeTemplate.YELLOW_GOLD_EXECUTIVE -> Triple(Color(0xFFF5DE9C), Color(0xFFB57B0C), true)
                ResumeTemplate.ORANGE_SAFFRON_MODERN -> Triple(Color(0xFF8A340B), Color(0xFFF7C948), false)
                ResumeTemplate.INDIGO_MODERN_HEADER -> Triple(Color(0xFF1D266B), Color(0xFFE8BA4A), false)
                ResumeTemplate.VIOLET_CREATIVE_SIDEBAR -> Triple(Color(0xFF431663), Color(0xFFEBC154), false)
                ResumeTemplate.CLASSIC_WHITE_MINIMAL -> Triple(Color(0xFFF4F4F6), Color(0xFF222226), true)
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(92.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelect(tpl) }
                    .padding(2.dp)
                    .testTag("resume_tpl_${tpl.name.lowercase()}")
            ) {
                Box(
                    modifier = Modifier
                        .width(84.dp)
                        .height(114.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .border(
                            width = if (selected) 2.6.dp else 1.2.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else Color(0xFFD5CFC5),
                            shape = RoundedCornerShape(8.dp)
                        )
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(30.dp)
                                .background(primaryCol)
                                .padding(6.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.72f)
                                        .height(5.dp)
                                        .background(if (lightHeader) Color(0xFF222226) else Color.White)
                                )
                                Box(modifier = Modifier.fillMaxWidth(0.48f).height(3.dp).background(accentCol))
                            }
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(accentCol))
                        Column(
                            modifier = Modifier.fillMaxSize().padding(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.5.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth().height(5.5.dp).background(primaryCol.copy(alpha = 0.22f)))
                            repeat(3) {
                                Box(modifier = Modifier.fillMaxWidth().height(2.5.dp).background(Color(0xFFCBD5E1)))
                            }
                            Spacer(modifier = Modifier.height(1.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(5.5.dp).background(accentCol.copy(alpha = 0.30f)))
                            repeat(3) {
                                Box(modifier = Modifier.fillMaxWidth().height(2.5.dp).background(Color(0xFFCBD5E1)))
                            }
                        }
                    }

                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Selected Template",
                            tint = Color(0xFF22C55E),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(3.dp)
                                .size(18.dp)
                                .background(Color.White, CircleShape)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = if (isHindi) tpl.titleHi else tpl.titleEn,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
