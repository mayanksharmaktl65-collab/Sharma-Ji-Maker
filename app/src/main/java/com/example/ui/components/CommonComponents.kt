package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.FormatAlignJustify
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatClear
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.FormatStrikethrough
import androidx.compose.material.icons.rounded.FormatUnderlined
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppLanguage
import com.example.model.DocumentFontFamily
import com.example.model.DocumentFormattingUtils
import com.example.model.DocumentListStyle
import com.example.model.DocumentTextStyle
import com.example.model.TextAlignMode
import com.example.model.TextCaseMode
import com.example.model.TextColorOption
import com.example.model.TextHighlightOption
import com.example.pdf.PdfExportResult
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.RainbowSpectrumColors
import com.example.ui.theme.rainbowHorizontalBrush

@Composable
fun RainbowAccentBar(
    height: Dp = 3.5.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(rainbowHorizontalBrush())
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioTopAppBar(
    isDarkMode: Boolean,
    appLanguage: AppLanguage,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface
            ),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_sharma_ji_maker),
                        contentDescription = "Sharma Ji Maker Official Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.5.dp, GoldAccent, RoundedCornerShape(10.dp))
                    )
                    Column {
                        Text(
                            text = "Sharma Ji Maker",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Presented by MSD Studio",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1
                        )
                    }
                }
            },
            actions = {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onToggleLanguage)
                        .testTag("language_toggle_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = "Switch Language",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (appLanguage == AppLanguage.ENGLISH) "EN/हि" else "हि/EN",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                FilledTonalIconButton(
                    onClick = onToggleTheme,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .testTag("theme_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = if (isDarkMode) "Switch to Light Mode" else "Switch to Dark Mode"
                    )
                }
            }
        )
        RainbowAccentBar(height = 3.dp)
    }
}

/**
 * Full Microsoft Word-Inspired Advanced Document Editor Ribbon:
 * - Quick Actions: Undo, Redo, Copy Text, Clear Formatting
 * - Tab 0 (Font): Font Family, Font Size dropdown (10..48pt + custom stepper), B, I, U, Double U, Strikethrough, Text Case
 * - Tab 1 (Paragraph): Left / Center / Right / Justify, Bullets / Numbered Lists, Line Spacing, Section Spacing, Indent
 * - Tab 2 (Colors): 7-Rainbow Text Colors + Highlight Background Colors
 */
@Composable
fun DocumentStyleToolbar(
    style: DocumentTextStyle,
    isHindi: Boolean,
    onStyleChange: (DocumentTextStyle) -> Unit,
    canUndo: Boolean = false,
    canRedo: Boolean = false,
    onUndo: (() -> Unit)? = null,
    onRedo: (() -> Unit)? = null,
    onCopyDocumentText: (() -> Unit)? = null,
    onClearFormatting: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var activeRibbonTab by remember { mutableIntStateOf(0) } // 0=Font, 1=Paragraph, 2=Colors
    var sizeMenuExpanded by remember { mutableStateOf(false) }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            RainbowAccentBar(height = 3.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header Row: Ribbon Tabs + Real Undo / Redo / Copy / Clear Formatting
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val tabs = if (isHindi) listOf("फॉन्ट", "पैराग्राफ", "रंग") else listOf("Font", "Paragraph", "Colors")
                        tabs.forEachIndexed { idx, label ->
                            val selected = activeRibbonTab == idx
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { activeRibbonTab = idx }
                                    .testTag("ribbon_tab_$idx")
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onUndo != null) {
                            MiniActionIcon(
                                icon = Icons.AutoMirrored.Rounded.Undo,
                                contentDescription = "Undo",
                                enabled = canUndo,
                                onClick = onUndo,
                                testTag = "editor_undo_btn"
                            )
                        }
                        if (onRedo != null) {
                            MiniActionIcon(
                                icon = Icons.AutoMirrored.Rounded.Redo,
                                contentDescription = "Redo",
                                enabled = canRedo,
                                onClick = onRedo,
                                testTag = "editor_redo_btn"
                            )
                        }
                        if (onCopyDocumentText != null) {
                            MiniActionIcon(
                                icon = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy Document Text",
                                enabled = true,
                                onClick = onCopyDocumentText,
                                testTag = "editor_copy_btn"
                            )
                        }
                        MiniActionIcon(
                            icon = Icons.Rounded.FormatClear,
                            contentDescription = "Clear Formatting",
                            enabled = true,
                            onClick = {
                                if (onClearFormatting != null) onClearFormatting()
                                else onStyleChange(DocumentTextStyle())
                            },
                            testTag = "editor_clear_format_btn"
                        )
                    }
                }

                when (activeRibbonTab) {
                    // TAB 0: FONT FAMILY, SIZE (10..48pt + Stepper), B/I/U/UU/S, TEXT CASE
                    0 -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Font Family chips
                            DocumentFontFamily.entries.forEach { family ->
                                RibbonChip(
                                    label = family.label,
                                    selected = style.fontFamily == family,
                                    onClick = { onStyleChange(style.copy(fontFamily = family)) },
                                    testTag = "style_font_${family.name.lowercase()}"
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Font Size Dropdown (10..48) + Custom Stepper (- / +)
                            Box {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clickable {
                                                    val next = (style.fontSizePt - 1f).coerceAtLeast(8f)
                                                    onStyleChange(style.copy(fontSizePt = next))
                                                }
                                                .testTag("style_font_minus"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease Font Size", modifier = Modifier.size(16.dp))
                                        }
                                        Row(
                                            modifier = Modifier
                                                .clickable { sizeMenuExpanded = true }
                                                .padding(horizontal = 6.dp, vertical = 6.dp)
                                                .testTag("style_font_size_dropdown"),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${style.fontSizePt.toInt()}pt",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                            )
                                            Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Select Font Size", modifier = Modifier.size(16.dp))
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clickable {
                                                    val next = (style.fontSizePt + 1f).coerceAtMost(48f)
                                                    onStyleChange(style.copy(fontSizePt = next))
                                                }
                                                .testTag("style_font_plus"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = "Increase Font Size", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                                DropdownMenu(
                                    expanded = sizeMenuExpanded,
                                    onDismissRequest = { sizeMenuExpanded = false }
                                ) {
                                    DocumentFormattingUtils.PRESET_FONT_SIZES.forEach { sz ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = "${sz.toInt()} pt",
                                                    fontWeight = if (style.fontSizePt == sz) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (style.fontSizePt == sz) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                )
                                            },
                                            onClick = {
                                                onStyleChange(style.copy(fontSizePt = sz))
                                                sizeMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            // B / I / U / Double U / Strikethrough
                            FormatToggleButton(
                                icon = Icons.Rounded.FormatBold,
                                contentDescription = "Bold",
                                selected = style.isBold,
                                onClick = { onStyleChange(style.copy(isBold = !style.isBold)) },
                                testTag = "style_bold_toggle"
                            )
                            FormatToggleButton(
                                icon = Icons.Rounded.FormatItalic,
                                contentDescription = "Italic",
                                selected = style.isItalic,
                                onClick = { onStyleChange(style.copy(isItalic = !style.isItalic)) },
                                testTag = "style_italic_toggle"
                            )
                            FormatToggleButton(
                                icon = Icons.Rounded.FormatUnderlined,
                                contentDescription = "Underline",
                                selected = style.isUnderline && !style.isDoubleUnderline,
                                onClick = {
                                    val enable = !style.isUnderline
                                    onStyleChange(style.copy(isUnderline = enable, isDoubleUnderline = false))
                                },
                                testTag = "style_underline_toggle"
                            )
                            // Double Underline Toggle (U═)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (style.isDoubleUnderline) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (style.isDoubleUnderline) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        val enable = !style.isDoubleUnderline
                                        onStyleChange(style.copy(isDoubleUnderline = enable, isUnderline = false))
                                    }
                                    .testTag("style_double_underline_toggle")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "U═",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (style.isDoubleUnderline) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            FormatToggleButton(
                                icon = Icons.Rounded.FormatStrikethrough,
                                contentDescription = "Strikethrough",
                                selected = style.isStrikethrough,
                                onClick = { onStyleChange(style.copy(isStrikethrough = !style.isStrikethrough)) },
                                testTag = "style_strikethrough_toggle"
                            )
                        }

                        // Text Case Transformation Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isHindi) "केस" else "Case",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextCaseMode.entries.forEach { mode ->
                                RibbonChip(
                                    label = mode.label,
                                    selected = style.textCase == mode,
                                    onClick = { onStyleChange(style.copy(textCase = mode)) },
                                    testTag = "style_case_${mode.name.lowercase()}"
                                )
                            }
                        }
                    }

                    // TAB 1: PARAGRAPH ALIGNMENT, LISTS, LINE SPACING, SECTION SPACING, INDENT
                    1 -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FormatToggleButton(
                                icon = Icons.AutoMirrored.Rounded.FormatAlignLeft,
                                contentDescription = "Align Left",
                                selected = style.alignment == TextAlignMode.LEFT,
                                onClick = { onStyleChange(style.copy(alignment = TextAlignMode.LEFT)) },
                                testTag = "style_align_left"
                            )
                            FormatToggleButton(
                                icon = Icons.Rounded.FormatAlignCenter,
                                contentDescription = "Align Center",
                                selected = style.alignment == TextAlignMode.CENTER,
                                onClick = { onStyleChange(style.copy(alignment = TextAlignMode.CENTER)) },
                                testTag = "style_align_center"
                            )
                            FormatToggleButton(
                                icon = Icons.AutoMirrored.Rounded.FormatAlignRight,
                                contentDescription = "Align Right",
                                selected = style.alignment == TextAlignMode.RIGHT,
                                onClick = { onStyleChange(style.copy(alignment = TextAlignMode.RIGHT)) },
                                testTag = "style_align_right"
                            )
                            FormatToggleButton(
                                icon = Icons.Rounded.FormatAlignJustify,
                                contentDescription = "Justify",
                                selected = style.alignment == TextAlignMode.JUSTIFY,
                                onClick = { onStyleChange(style.copy(alignment = TextAlignMode.JUSTIFY)) },
                                testTag = "style_align_justify"
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            FormatToggleButton(
                                icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                                contentDescription = "Bullet List",
                                selected = style.listStyle == DocumentListStyle.BULLETS,
                                onClick = {
                                    val next = if (style.listStyle == DocumentListStyle.BULLETS) DocumentListStyle.NONE else DocumentListStyle.BULLETS
                                    onStyleChange(style.copy(listStyle = next))
                                },
                                testTag = "style_list_bullets"
                            )
                            FormatToggleButton(
                                icon = Icons.Rounded.FormatListNumbered,
                                contentDescription = "Numbered List",
                                selected = style.listStyle == DocumentListStyle.NUMBERED,
                                onClick = {
                                    val next = if (style.listStyle == DocumentListStyle.NUMBERED) DocumentListStyle.NONE else DocumentListStyle.NUMBERED
                                    onStyleChange(style.copy(listStyle = next))
                                },
                                testTag = "style_list_numbered"
                            )
                        }

                        // Line Spacing
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isHindi) "लाइन" else "Line",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            DocumentFormattingUtils.LINE_SPACING_OPTIONS.forEach { sp ->
                                RibbonChip(
                                    label = "${sp}x",
                                    selected = style.lineSpacingMultiplier == sp,
                                    onClick = { onStyleChange(style.copy(lineSpacingMultiplier = sp)) },
                                    testTag = "style_line_$sp"
                                )
                            }
                        }

                        // Section Spacing & Indentation
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isHindi) "गैप" else "Gap",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            DocumentFormattingUtils.SECTION_SPACING_OPTIONS.forEach { gap ->
                                RibbonChip(
                                    label = "${gap.toInt()}pt",
                                    selected = style.sectionSpacingPt == gap,
                                    onClick = { onStyleChange(style.copy(sectionSpacingPt = gap)) },
                                    testTag = "style_gap_${gap.toInt()}"
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isHindi) "इंडेंट" else "Indent",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            DocumentFormattingUtils.INDENT_OPTIONS.forEach { ind ->
                                RibbonChip(
                                    label = "${ind.toInt()}",
                                    selected = style.indentPt == ind,
                                    onClick = { onStyleChange(style.copy(indentPt = ind)) },
                                    testTag = "style_indent_${ind.toInt()}"
                                )
                            }
                        }
                    }

                    // TAB 2: TEXT COLOR + HIGHLIGHT COLOR
                    else -> {
                        Text(
                            text = if (isHindi) "टेक्स्ट कलर" else "Text Color",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextColorOption.entries.forEach { colorOpt ->
                                val isSelected = style.textColor == colorOpt
                                val swatchBg = colorOpt.hex?.let { Color(android.graphics.Color.parseColor(it)) }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onStyleChange(style.copy(textColor = colorOpt)) }
                                        .padding(horizontal = 2.dp, vertical = 2.dp)
                                        .testTag("style_color_${colorOpt.name.lowercase()}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .then(
                                                if (swatchBg != null) Modifier.background(swatchBg)
                                                else Modifier.background(Brush.sweepGradient(RainbowSpectrumColors + RainbowSpectrumColors.first()))
                                            )
                                            .border(
                                                width = if (isSelected) 2.5.dp else 1.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            val checkTint = if (colorOpt == TextColorOption.WHITE || colorOpt == TextColorOption.YELLOW) Color.Black else Color.White
                                            Icon(Icons.Rounded.Check, contentDescription = colorOpt.label, tint = checkTint, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Text(
                                        text = colorOpt.label,
                                        fontSize = 9.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (isHindi) "हाइलाइट बैकग्राउंड" else "Text Highlight",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextHighlightOption.entries.forEach { hl ->
                                val isSelected = style.highlightColor == hl
                                val hlBg = hl.hex?.let { Color(android.graphics.Color.parseColor(it)) } ?: Color.Transparent
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onStyleChange(style.copy(highlightColor = hl)) }
                                        .padding(horizontal = 2.dp, vertical = 2.dp)
                                        .testTag("style_highlight_${hl.name.lowercase()}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(hlBg)
                                            .border(
                                                width = if (isSelected) 2.2.dp else 1.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                shape = RoundedCornerShape(6.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(Icons.Rounded.Check, contentDescription = hl.label, tint = Color.Black, modifier = Modifier.size(15.dp))
                                        }
                                    }
                                    Text(
                                        text = hl.label,
                                        fontSize = 9.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RibbonChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun MiniActionIcon(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (enabled) 1f else 0.45f),
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.35f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun FormatToggleButton(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        ),
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun CollapsibleFormSection(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    initiallyExpanded: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = androidx.compose.animation.expandVertically(spring(stiffness = Spring.StiffnessMediumLow)),
                exit = androidx.compose.animation.shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    content = content
                )
            }
        }
    }
}

@Composable
fun MakerTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    testTag: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        placeholder = if (placeholder.isNotBlank()) {
            { Text(placeholder, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) }
        } else null,
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    )
}

@Composable
fun PhotoUploadCard(
    photoUri: String?,
    title: String,
    subtitle: String,
    onPickPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    testTag: String
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.5.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(14.dp))
                    .clickable(onClick = onPickPhoto)
                    .testTag(testTag),
                contentAlignment = Alignment.Center
            ) {
                if (!photoUri.isNullOrBlank()) {
                    AsyncImage(
                        model = photoUri,
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AddAPhoto,
                        contentDescription = title,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = onPickPhoto,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(if (photoUri.isNullOrBlank()) "Choose Photo" else "Change Photo")
                    }
                    if (!photoUri.isNullOrBlank()) {
                        TextButton(
                            onClick = onRemovePhoto,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Remove Photo",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Remove")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudioBrandingFooter(modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            RainbowAccentBar(height = 3.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Sharma Ji Maker",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Designing and Developer Mayank Sharma",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Presented by MSD Studio",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "@2026 MSD Studio. All Rights Reserved.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

fun sharePdfIntent(context: Context, result: PdfExportResult) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, result.shareUri)
        putExtra(Intent.EXTRA_SUBJECT, result.fileName)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share A4 PDF"))
}

fun openPdfIntent(context: Context, result: PdfExportResult) {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(result.shareUri, "application/pdf")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "Open A4 PDF"))
    }.onFailure {
        sharePdfIntent(context, result)
    }
}
