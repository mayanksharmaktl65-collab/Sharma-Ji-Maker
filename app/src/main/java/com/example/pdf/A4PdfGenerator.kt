package com.example.pdf

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.AppLanguage
import com.example.model.BiodataData
import com.example.model.BiodataFrameStyle
import com.example.model.BiodataLanguageMode
import com.example.model.DocumentFontFamily
import com.example.model.DocumentFormattingUtils
import com.example.model.DocumentTextStyle
import com.example.model.ResumeData
import com.example.model.ResumeTemplate
import com.example.model.TextAlignMode
import com.example.model.TextColorOption
import com.example.model.TextHighlightOption
import java.io.File
import java.io.FileOutputStream

data class PdfExportResult(
    val shareUri: Uri,
    val localFile: File,
    val fileName: String,
    val savedLocationHint: String
)

private data class BiodataThemeSpec(
    val isDarkCanvas: Boolean,
    val bgCenter: Int,
    val bgEdge: Int,
    val watermarkColor: Int,
    val ornamentColor: Int,
    val secondaryLineColor: Int,
    val invocationColor: Int,
    val titleColor: Int,
    val useSolidSectionBar: Boolean,
    val sectionBarBg: Int,
    val sectionTitleColor: Int,
    val labelColor: Int,
    val valueColor: Int,
    val photoBorderColor: Int,
    val photoMatColor: Int,
    val footerColor: Int,
    val isMinimalWhite: Boolean = false
)

private data class ResumeThemeSpec(
    val primaryBg: Int,
    val primaryBgDark: Int,
    val accentColor: Int,
    val headingColor: Int,
    val headerTitleColor: Int,
    val headerSubColor: Int,
    val headerContactColor: Int,
    val pageTintBg: Int = Color.WHITE
)

object A4PdfGenerator {
    // True ISO A4 dimensions in PostScript points (210mm x 297mm @ 72 DPI)
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842

    // Verified Bold 7-Color Rainbow Print Footer (Zero Page Numbers)
    const val PRINT_FOOTER_TEXT = "Mayank Sharma      Sharma Ji Maker      9571217385"

    val RAINBOW_LIGHT_BG_COLORS: IntArray = intArrayOf(
        0xFF6A1B9A.toInt(), // Violet
        0xFF283593.toInt(), // Indigo
        0xFF1565C0.toInt(), // Blue
        0xFF2E7D32.toInt(), // Green
        0xFFC67C00.toInt(), // Rich Yellow-Gold (readable on white paper)
        0xFFD84315.toInt(), // Orange
        0xFFC62828.toInt()  // Red
    )

    val RAINBOW_DARK_BG_COLORS: IntArray = intArrayOf(
        0xFFDF9CFF.toInt(), // Violet
        0xFF99B3FF.toInt(), // Indigo
        0xFF64D2FF.toInt(), // Blue
        0xFF69F0AE.toInt(), // Green
        0xFFFFE54C.toInt(), // Yellow
        0xFFFFAB40.toInt(), // Orange
        0xFFFF6E6E.toInt()  // Red
    )

    fun generateResumePdf(
        context: Context,
        resume: ResumeData,
        saveToDownloads: Boolean = true
    ): PdfExportResult {
        val doc = buildResumePdfDocument(context, resume)
        val safeName = resume.fullName.ifBlank { "Resume" }.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val fileName = "SharmaJiMaker_CV_${safeName}_${System.currentTimeMillis() % 10000}.pdf"
        return savePdfDocument(context, doc, fileName, saveToDownloads = saveToDownloads)
    }

    fun generateResumePreviewFile(context: Context, resume: ResumeData): File {
        val doc = buildResumePdfDocument(context, resume)
        val cacheDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val file = File(cacheDir, "preview_resume_a4.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    fun generateBiodataPdf(
        context: Context,
        b: BiodataData,
        saveToDownloads: Boolean = true
    ): PdfExportResult {
        val doc = buildBiodataPdfDocument(context, b)
        val safeName = b.fullName.ifBlank { "Biodata" }.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val fileName = "SharmaJiMaker_Biodata_${safeName}_${System.currentTimeMillis() % 10000}.pdf"
        return savePdfDocument(context, doc, fileName, saveToDownloads = saveToDownloads)
    }

    fun generateBiodataPreviewFile(context: Context, b: BiodataData): File {
        val doc = buildBiodataPdfDocument(context, b)
        val cacheDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val file = File(cacheDir, "preview_biodata_a4.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    private fun resolveTypeface(base: Typeface, isBold: Boolean, isItalic: Boolean): Typeface {
        val tfStyle = when {
            isBold && isItalic -> Typeface.BOLD_ITALIC
            isBold -> Typeface.BOLD
            isItalic -> Typeface.ITALIC
            else -> Typeface.NORMAL
        }
        return Typeface.create(base, tfStyle)
    }

    private fun resolveFontPair(
        family: DocumentFontFamily,
        sansTf: Typeface,
        serifTf: Typeface,
        isHindi: Boolean
    ): Pair<Typeface, Typeface> = when (family) {
        DocumentFontFamily.MODERN -> sansTf to sansTf
        DocumentFontFamily.CLASSIC -> serifTf to serifTf
        DocumentFontFamily.EDITORIAL -> serifTf to sansTf
        DocumentFontFamily.MONO -> if (isHindi) sansTf to sansTf else Typeface.MONOSPACE to Typeface.MONOSPACE
    }

    private fun resolveAlignment(mode: TextAlignMode): Layout.Alignment = when (mode) {
        TextAlignMode.LEFT, TextAlignMode.JUSTIFY -> Layout.Alignment.ALIGN_NORMAL
        TextAlignMode.CENTER -> Layout.Alignment.ALIGN_CENTER
        TextAlignMode.RIGHT -> Layout.Alignment.ALIGN_OPPOSITE
    }

    private fun resolveTextColor(opt: TextColorOption, fallback: Int): Int {
        return opt.hex?.let { Color.parseColor(it) } ?: fallback
    }

    private fun resolveHighlightColor(opt: TextHighlightOption): Int? {
        return opt.hex?.let { Color.parseColor(it) }
    }

    // -------------------------------------------------------------------------
    // 100% ATS-FRIENDLY DESIGNER A4 RESUME / CV BUILDER (7 Rainbow + Classic White)
    // Supports full Word-like formatting: Font Family, Sizes 8..48pt, Bold, Italic,
    // Underline, Double Underline, Strikethrough, Text Case, Highlight, Alignment,
    // Justify, Line Spacing, Section Spacing, Indentation, Bullet/Numbered Lists
    // -------------------------------------------------------------------------
    private fun buildResumePdfDocument(context: Context, resume: ResumeData): PdfDocument {
        val doc = PdfDocument()
        val displayTf = loadFont(context, R.font.playfair_display, Typeface.SERIF)
        val bodyTf = loadFont(context, R.font.plus_jakarta_sans, Typeface.SANS_SERIF)
        val hindiSansTf = loadFont(context, R.font.noto_sans_devanagari, Typeface.SANS_SERIF)
        val hindiSerifTf = loadFont(context, R.font.noto_serif_devanagari, Typeface.SERIF)
        val isHi = resume.language == AppLanguage.HINDI
        val baseSans = if (isHi) hindiSansTf else bodyTf
        val baseSerif = if (isHi) hindiSerifTf else displayTf
        val (activeDisplay, activeBody) = resolveFontPair(resume.textStyle.fontFamily, baseSans, baseSerif, isHi)
        val photoBmp = loadUserBitmap(context, resume.photoUri, 260)
        val spec = resumeThemeSpec(resume.template)

        drawAtsSingleColumnResume(
            doc = doc,
            resume = resume,
            spec = spec,
            displayTf = activeDisplay,
            bodyTf = activeBody,
            isHi = isHi,
            photoBmp = photoBmp
        )
        return doc
    }

    private fun resumeThemeSpec(tpl: ResumeTemplate): ResumeThemeSpec = when (tpl) {
        ResumeTemplate.BLUE_NAVY_SIDEBAR -> ResumeThemeSpec(
            primaryBg = Color.parseColor("#0D3D56"),
            primaryBgDark = Color.parseColor("#072233"),
            accentColor = Color.parseColor("#F0BC2E"),
            headingColor = Color.parseColor("#0D3D56"),
            headerTitleColor = Color.WHITE,
            headerSubColor = Color.parseColor("#F4C753"),
            headerContactColor = Color.parseColor("#E6EFF4")
        )
        ResumeTemplate.RED_CRIMSON_EDITORIAL -> ResumeThemeSpec(
            primaryBg = Color.parseColor("#761119"),
            primaryBgDark = Color.parseColor("#4C080E"),
            accentColor = Color.parseColor("#E2B44B"),
            headingColor = Color.parseColor("#761119"),
            headerTitleColor = Color.WHITE,
            headerSubColor = Color.parseColor("#F8D47C"),
            headerContactColor = Color.parseColor("#F9EBEB")
        )
        ResumeTemplate.GREEN_EMERALD_SIDEBAR -> ResumeThemeSpec(
            primaryBg = Color.parseColor("#0E4D3A"),
            primaryBgDark = Color.parseColor("#062A1F"),
            accentColor = Color.parseColor("#E8BE4B"),
            headingColor = Color.parseColor("#0E4D3A"),
            headerTitleColor = Color.WHITE,
            headerSubColor = Color.parseColor("#F2CD64"),
            headerContactColor = Color.parseColor("#E5F4EE")
        )
        ResumeTemplate.YELLOW_GOLD_EXECUTIVE -> ResumeThemeSpec(
            primaryBg = Color.parseColor("#FFF4D4"),
            primaryBgDark = Color.parseColor("#F3DF9F"),
            accentColor = Color.parseColor("#B57B0C"),
            headingColor = Color.parseColor("#6E4604"),
            headerTitleColor = Color.parseColor("#3B2402"),
            headerSubColor = Color.parseColor("#9A6306"),
            headerContactColor = Color.parseColor("#4A3516"),
            pageTintBg = Color.parseColor("#FFFEFA")
        )
        ResumeTemplate.ORANGE_SAFFRON_MODERN -> ResumeThemeSpec(
            primaryBg = Color.parseColor("#8A340B"),
            primaryBgDark = Color.parseColor("#541D05"),
            accentColor = Color.parseColor("#F7C948"),
            headingColor = Color.parseColor("#8A340B"),
            headerTitleColor = Color.WHITE,
            headerSubColor = Color.parseColor("#FAD76E"),
            headerContactColor = Color.parseColor("#FDF1E8")
        )
        ResumeTemplate.INDIGO_MODERN_HEADER -> ResumeThemeSpec(
            primaryBg = Color.parseColor("#1D266B"),
            primaryBgDark = Color.parseColor("#101542"),
            accentColor = Color.parseColor("#E8BA4A"),
            headingColor = Color.parseColor("#1D266B"),
            headerTitleColor = Color.WHITE,
            headerSubColor = Color.parseColor("#F5CE6B"),
            headerContactColor = Color.parseColor("#E8ECFA")
        )
        ResumeTemplate.VIOLET_CREATIVE_SIDEBAR -> ResumeThemeSpec(
            primaryBg = Color.parseColor("#431663"),
            primaryBgDark = Color.parseColor("#260A3B"),
            accentColor = Color.parseColor("#EBC154"),
            headingColor = Color.parseColor("#431663"),
            headerTitleColor = Color.WHITE,
            headerSubColor = Color.parseColor("#F3D070"),
            headerContactColor = Color.parseColor("#F3EAF8")
        )
        ResumeTemplate.CLASSIC_WHITE_MINIMAL -> ResumeThemeSpec(
            primaryBg = Color.WHITE,
            primaryBgDark = Color.parseColor("#F6F6F6"),
            accentColor = Color.parseColor("#222226"),
            headingColor = Color.parseColor("#141416"),
            headerTitleColor = Color.parseColor("#111114"),
            headerSubColor = Color.parseColor("#45454C"),
            headerContactColor = Color.parseColor("#3A3A40")
        )
    }

    private fun drawAtsSingleColumnResume(
        doc: PdfDocument,
        resume: ResumeData,
        spec: ResumeThemeSpec,
        displayTf: Typeface,
        bodyTf: Typeface,
        isHi: Boolean,
        photoBmp: Bitmap?
    ) {
        val textStyle: DocumentTextStyle = resume.textStyle
        val bodySize = textStyle.fontSizePt.coerceIn(8.0f, 48.0f)
        val bodyAlign = resolveAlignment(textStyle.alignment)
        val justifyBody = textStyle.alignment == TextAlignMode.JUSTIFY
        val lineMult = textStyle.lineSpacingMultiplier.coerceIn(1.0f, 2.0f)
        val secSpace = textStyle.sectionSpacingPt.coerceIn(4.0f, 24.0f)
        val indentX = textStyle.indentPt.coerceIn(0.0f, 36.0f)
        val highlightBg = resolveHighlightColor(textStyle.highlightColor)

        val bodyColor = resolveTextColor(textStyle.textColor, Color.parseColor("#1E2028"))
        val resolvedBodyTf = resolveTypeface(bodyTf, textStyle.isBold, textStyle.isItalic)
        val resolvedTitleTf = resolveTypeface(bodyTf, true, textStyle.isItalic)

        val marginX = 36f
        val contentW = PAGE_WIDTH - marginX * 2
        val bodyX = marginX + indentX
        val bodyW = (contentW - indentX).coerceAtLeast(180f)

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas

        fun drawPageShell(c: Canvas) {
            c.drawColor(spec.pageTintBg)
            c.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 6f, Paint().apply { color = spec.accentColor })
            val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = spec.accentColor
                style = Paint.Style.STROKE
                strokeWidth = 1.2f
                alpha = 125
            }
            c.drawRect(14f, 14f, PAGE_WIDTH - 14f, PAGE_HEIGHT - 14f, border)
            OrnamentalCanvasDrawer.drawSubtleResumeAccentTexture(c, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), spec.headingColor, 14f)
        }

        drawPageShell(canvas)

        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.headerTitleColor
            textSize = (bodySize + 11f).coerceIn(20f, 42f)
            typeface = resolveTypeface(displayTf, true, textStyle.isItalic)
        }
        val postPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.headerSubColor
            textSize = (bodySize + 1.5f).coerceIn(10.5f, 24f)
            typeface = resolvedTitleTf
        }
        val contactPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.headerContactColor
            textSize = (bodySize - 0.8f).coerceIn(8.5f, 16f)
            typeface = resolveTypeface(bodyTf, textStyle.isBold, textStyle.isItalic)
        }

        val textMaxW = if (photoBmp != null) contentW - 88f else contentW
        val nameText = DocumentFormattingUtils.applyTextCase(
            resume.fullName.ifBlank { if (isHi) "आपका नाम" else "Your Full Name" },
            textStyle.textCase
        )
        val postText = DocumentFormattingUtils.applyTextCase(resume.targetPost, textStyle.textCase)
        val resumeLocation = listOf(resume.city, resume.state).filter { it.isNotBlank() }.joinToString(", ")
        val contactLine = listOfNotNull(
            resume.phone.takeIf { it.isNotBlank() },
            resume.email.takeIf { it.isNotBlank() },
            resumeLocation.takeIf { it.isNotBlank() },
            resume.linkedInUrl.takeIf { it.isNotBlank() },
            resume.portfolioUrl.takeIf { it.isNotBlank() }
        ).joinToString("   |   ")

        val estHeaderH = measureTextHeight(nameText, namePaint, textMaxW, 1.08f) +
            (if (postText.isNotBlank()) measureTextHeight(postText, postPaint, textMaxW, 1.08f) + 4f else 0f) +
            (if (contactLine.isNotBlank()) measureTextHeight(contactLine, contactPaint, textMaxW, 1.08f) + 8f else 0f) + 34f
        val headerBottomY = maxOf(128f, 14f + estHeaderH).coerceAtMost(240f)

        val headerGrad = android.graphics.LinearGradient(
            14f, 14f, PAGE_WIDTH - 14f, headerBottomY,
            spec.primaryBg, spec.primaryBgDark, android.graphics.Shader.TileMode.CLAMP
        )
        canvas.drawRect(14f, 14f, PAGE_WIDTH - 14f, headerBottomY, Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = headerGrad })
        canvas.drawLine(14f, headerBottomY, PAGE_WIDTH - 14f, headerBottomY, Paint().apply { color = spec.accentColor; strokeWidth = 2.6f })

        if (photoBmp != null) {
            val rect = RectF(PAGE_WIDTH - marginX - 76f, 26f, PAGE_WIDTH - marginX, 114f)
            OrnamentalCanvasDrawer.drawFramedPhotoContainer(canvas, rect, spec.accentColor, Color.WHITE, 6f)
            val inner = RectF(rect.left + 3.5f, rect.top + 3.5f, rect.right - 3.5f, rect.bottom - 3.5f)
            canvas.save()
            canvas.clipPath(Path().apply { addRoundRect(inner, 4f, 4f, Path.Direction.CW) })
            drawCenterCroppedBitmap(canvas, photoBmp, inner)
            canvas.restore()
        }

        var hy = 28f
        hy += drawStaticText(canvas, nameText, namePaint, marginX, hy, textMaxW, bodyAlign, lineMult = 1.08f)
        if (postText.isNotBlank()) {
            hy += 3f
            hy += drawStaticText(canvas, postText, postPaint, marginX, hy, textMaxW, bodyAlign, lineMult = 1.08f)
        }
        if (contactLine.isNotBlank()) {
            hy += 7f
            drawStaticText(canvas, contactLine, contactPaint, marginX, hy, textMaxW, bodyAlign, lineMult = 1.08f)
        }

        var curY = headerBottomY + 14f
        fun ensureSpace(needed: Float) {
            if (curY + needed > PAGE_HEIGHT - 44f && curY > 60f) {
                drawResumeFooter(canvas, bodyTf, marginX, contentW)
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                canvas = page.canvas
                drawPageShell(canvas)
                curY = 34f
            }
        }

        val secPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.headingColor
            textSize = (bodySize + 1.2f).coerceIn(10.5f, 26f)
            typeface = Typeface.create(bodyTf, Typeface.BOLD)
            letterSpacing = 0.04f
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = resolveTextColor(textStyle.textColor, Color.parseColor("#111318"))
            textSize = (bodySize + 0.6f).coerceIn(9.2f, 36f)
            typeface = resolvedTitleTf
            isUnderlineText = textStyle.isUnderline && !textStyle.isDoubleUnderline
            isStrikeThruText = textStyle.isStrikethrough
        }
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.headingColor
            textSize = (bodySize - 0.6f).coerceIn(8.2f, 24f)
            typeface = resolvedTitleTf
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bodyColor
            textSize = bodySize
            typeface = resolvedBodyTf
            isUnderlineText = textStyle.isUnderline && !textStyle.isDoubleUnderline
            isStrikeThruText = textStyle.isStrikethrough
        }

        fun formatBodyText(raw: String, applyList: Boolean = false): String {
            val cleaned = cleanDecorativeText(raw)
            val cased = DocumentFormattingUtils.applyTextCase(cleaned, textStyle.textCase)
            return if (applyList) DocumentFormattingUtils.formatMultilineWithListStyle(cased, textStyle.listStyle) else cased
        }

        fun drawSection(title: String) {
            val heading = title.uppercase()
            val secH = measureTextHeight(heading, secPaint, contentW - 18f, 1.08f).coerceAtLeast(15f)
            val barH = secH + 7f
            ensureSpace(barH + 22f)
            val tint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(24, Color.red(spec.primaryBg), Color.green(spec.primaryBg), Color.blue(spec.primaryBg))
            }
            canvas.drawRoundRect(RectF(marginX, curY - 2f, PAGE_WIDTH - marginX, curY + barH - 2f), 4f, 4f, tint)
            canvas.drawRect(marginX, curY - 2f, marginX + 4f, curY + barH - 2f, Paint().apply { color = spec.headingColor })
            drawStaticText(canvas, heading, secPaint, marginX + 11f, curY + 1.5f, contentW - 18f, bodyAlign, lineMult = 1.08f)
            curY += barH + 5f
        }

        // 1. PROFESSIONAL SUMMARY
        if (resume.careerObjective.isNotBlank()) {
            drawSection(if (isHi) "प्रोफाइल सारांश" else "Professional Summary")
            val text = formatBodyText(resume.careerObjective)
            val h = measureTextHeight(text, bodyPaint, bodyW, lineMult)
            ensureSpace(h + secSpace)
            curY += drawStaticText(
                canvas, text, bodyPaint, bodyX, curY, bodyW, bodyAlign,
                justify = justifyBody, lineMult = lineMult,
                highlightColor = highlightBg, doubleUnderline = textStyle.isDoubleUnderline
            ) + secSpace
        }

        // 2. CORE SKILLS
        if (resume.skills.isNotEmpty()) {
            drawSection(if (isHi) "प्रमुख कौशल" else "Core Skills")
            val skillsLine = DocumentFormattingUtils.applyTextCase(resume.skills.joinToString("   |   "), textStyle.textCase)
            val h = measureTextHeight(skillsLine, bodyPaint, bodyW - 16f, lineMult)
            ensureSpace(h + 12f + secSpace)
            val skillBoxBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = highlightBg ?: Color.argb(14, Color.red(spec.headingColor), Color.green(spec.headingColor), Color.blue(spec.headingColor))
            }
            val skillBoxStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = spec.headingColor
                style = Paint.Style.STROKE
                strokeWidth = 0.7f
                alpha = 95
            }
            val boxRect = RectF(bodyX, curY, marginX + contentW, curY + h + 10f)
            canvas.drawRoundRect(boxRect, 4f, 4f, skillBoxBg)
            canvas.drawRoundRect(boxRect, 4f, 4f, skillBoxStroke)
            drawStaticText(
                canvas, skillsLine, bodyPaint, bodyX + 8f, curY + 5f, bodyW - 16f, bodyAlign,
                justify = justifyBody, lineMult = lineMult, doubleUnderline = textStyle.isDoubleUnderline
            )
            curY += h + 12f + secSpace
        }

        // 3. WORK EXPERIENCE
        if (resume.experiences.isNotEmpty()) {
            drawSection(if (isHi) "कार्य अनुभव" else "Work Experience")
            resume.experiences.forEach { exp ->
                val title = DocumentFormattingUtils.applyTextCase(
                    listOfNotNull(exp.jobTitle.takeIf { it.isNotBlank() }, exp.company.takeIf { it.isNotBlank() }).joinToString("  —  "),
                    textStyle.textCase
                )
                val meta = DocumentFormattingUtils.applyTextCase(
                    listOfNotNull(exp.duration.takeIf { it.isNotBlank() }, exp.location.takeIf { it.isNotBlank() }).joinToString("   |   "),
                    textStyle.textCase
                )
                val cleanH = formatBodyText(exp.highlights, applyList = true)
                val est = measureTextHeight(title, titlePaint, bodyW, lineMult) +
                    measureTextHeight(meta, metaPaint, bodyW, lineMult) +
                    measureTextHeight(cleanH, bodyPaint, bodyW, lineMult) + 12f
                ensureSpace(est)
                if (title.isNotBlank()) curY += drawStaticText(canvas, title, titlePaint, bodyX, curY, bodyW, bodyAlign, lineMult = lineMult, doubleUnderline = textStyle.isDoubleUnderline)
                if (meta.isNotBlank()) curY += drawStaticText(canvas, meta, metaPaint, bodyX, curY + 1.5f, bodyW, bodyAlign, lineMult = lineMult)
                if (cleanH.isNotBlank()) curY += drawStaticText(
                    canvas, cleanH, bodyPaint, bodyX, curY + 2.5f, bodyW, bodyAlign,
                    justify = justifyBody, lineMult = lineMult,
                    highlightColor = highlightBg, doubleUnderline = textStyle.isDoubleUnderline
                )
                curY += (secSpace * 0.85f).coerceAtLeast(6f)
            }
        }

        // 4. EDUCATION
        if (resume.educations.isNotEmpty()) {
            drawSection(if (isHi) "शैक्षणिक योग्यता" else "Education")
            resume.educations.forEach { edu ->
                val deg = DocumentFormattingUtils.applyTextCase(edu.degree, textStyle.textCase)
                val sub = DocumentFormattingUtils.applyTextCase(
                    listOfNotNull(edu.institution.takeIf { it.isNotBlank() }, edu.year.takeIf { it.isNotBlank() }, edu.score.takeIf { it.isNotBlank() }).joinToString("   |   "),
                    textStyle.textCase
                )
                ensureSpace(measureTextHeight(deg, titlePaint, bodyW, lineMult) + measureTextHeight(sub, bodyPaint, bodyW, lineMult) + 10f)
                if (deg.isNotBlank()) curY += drawStaticText(canvas, deg, titlePaint, bodyX, curY, bodyW, bodyAlign, lineMult = lineMult, doubleUnderline = textStyle.isDoubleUnderline)
                if (sub.isNotBlank()) curY += drawStaticText(
                    canvas, sub, bodyPaint, bodyX, curY + 1.5f, bodyW, bodyAlign,
                    justify = justifyBody, lineMult = lineMult,
                    highlightColor = highlightBg, doubleUnderline = textStyle.isDoubleUnderline
                )
                curY += (secSpace * 0.7f).coerceAtLeast(5f)
            }
            curY += 3f
        }

        // 5. PROJECTS & CERTIFICATIONS
        if (resume.projectsAndCerts.isNotEmpty()) {
            drawSection(if (isHi) "प्रोजेक्ट्स एवं प्रमाणपत्र" else "Projects & Certifications")
            resume.projectsAndCerts.forEach { p ->
                val pTitle = DocumentFormattingUtils.applyTextCase(p.title, textStyle.textCase)
                val sub = formatBodyText(p.subtitle)
                val det = formatBodyText(p.details, applyList = true)
                ensureSpace(
                    measureTextHeight(pTitle, titlePaint, bodyW, lineMult) +
                        measureTextHeight(sub, metaPaint, bodyW, lineMult) +
                        measureTextHeight(det, bodyPaint, bodyW, lineMult) + 12f
                )
                if (pTitle.isNotBlank()) curY += drawStaticText(canvas, pTitle, titlePaint, bodyX, curY, bodyW, bodyAlign, lineMult = lineMult, doubleUnderline = textStyle.isDoubleUnderline)
                if (sub.isNotBlank()) curY += drawStaticText(canvas, sub, metaPaint, bodyX, curY + 1f, bodyW, bodyAlign, lineMult = lineMult)
                if (det.isNotBlank()) curY += drawStaticText(
                    canvas, det, bodyPaint, bodyX, curY + 2f, bodyW, bodyAlign,
                    justify = justifyBody, lineMult = lineMult,
                    highlightColor = highlightBg, doubleUnderline = textStyle.isDoubleUnderline
                )
                curY += (secSpace * 0.75f).coerceAtLeast(5f)
            }
        }

        // 6. ACHIEVEMENTS
        if (resume.achievements.isNotBlank()) {
            drawSection(if (isHi) "उपलब्धियाँ" else "Achievements")
            val achText = formatBodyText(resume.achievements, applyList = true)
            ensureSpace(measureTextHeight(achText, bodyPaint, bodyW, lineMult) + secSpace)
            curY += drawStaticText(
                canvas, achText, bodyPaint, bodyX, curY, bodyW, bodyAlign,
                justify = justifyBody, lineMult = lineMult,
                highlightColor = highlightBg, doubleUnderline = textStyle.isDoubleUnderline
            ) + secSpace
        }

        // 7. ADDITIONAL DETAILS
        if (resume.languagesKnown.isNotBlank() || resume.hobbies.isNotBlank() || resume.references.isNotBlank()) {
            drawSection(if (isHi) "अतिरिक्त जानकारी" else "Additional Details")
            val lblW = 108f
            val gap = 12f
            val valW = (bodyW - lblW - gap).coerceAtLeast(100f)
            val rowLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = spec.headingColor
                textSize = bodySize
                typeface = resolvedTitleTf
            }
            val extraRows = listOf(
                (if (isHi) "भाषाएँ" else "Languages") to resume.languagesKnown,
                (if (isHi) "रुचियाँ" else "Interests") to resume.hobbies,
                (if (isHi) "संदर्भ" else "References") to resume.references
            )
            extraRows.forEach { (k, rawVal) ->
                if (rawVal.isNotBlank()) {
                    val v = formatBodyText(rawVal)
                    val h = maxOf(measureTextHeight(k, rowLabelPaint, lblW, lineMult), measureTextHeight(v, bodyPaint, valW, lineMult)) + 5f
                    ensureSpace(h)
                    drawStaticText(canvas, k, rowLabelPaint, bodyX, curY, lblW, lineMult = lineMult)
                    drawStaticText(
                        canvas, v, bodyPaint, bodyX + lblW + gap, curY, valW, bodyAlign,
                        justify = justifyBody, lineMult = lineMult,
                        highlightColor = highlightBg, doubleUnderline = textStyle.isDoubleUnderline
                    )
                    curY += h
                }
            }
            curY += (secSpace * 0.6f)
        }

        // 8. DECLARATION
        if (resume.declaration.isNotBlank()) {
            drawSection(if (isHi) "घोषणा" else "Declaration")
            val dec = formatBodyText(resume.declaration)
            ensureSpace(measureTextHeight(dec, bodyPaint, bodyW, lineMult) + 30f)
            curY += drawStaticText(
                canvas, dec, bodyPaint, bodyX, curY, bodyW, bodyAlign,
                justify = justifyBody, lineMult = lineMult,
                highlightColor = highlightBg, doubleUnderline = textStyle.isDoubleUnderline
            ) + 12f
            drawStaticText(
                canvas,
                "(${resume.fullName.ifBlank { "Signature" }})",
                titlePaint,
                PAGE_WIDTH - marginX - 180f,
                curY,
                180f,
                Layout.Alignment.ALIGN_OPPOSITE,
                lineMult = lineMult
            )
        }

        drawResumeFooter(canvas, bodyTf, marginX, contentW)
        doc.finishPage(page)
    }

    // -------------------------------------------------------------------------
    // DESIGNER A4 MARRIAGE / PERSONAL BIO DATA BUILDER (7 Rainbow + Classic White)
    // True transparent Lord Ganesha on BOTH sides + full Word-style formatting
    // Dead-level horizontal row alignment + ZERO colons + ZERO bullet dots
    // -------------------------------------------------------------------------
    private fun buildBiodataPdfDocument(context: Context, b: BiodataData): PdfDocument {
        val doc = PdfDocument()
        val hindiSerif = loadFont(context, R.font.noto_serif_devanagari, Typeface.SERIF)
        val hindiSans = loadFont(context, R.font.noto_sans_devanagari, Typeface.SANS_SERIF)
        val displaySerif = loadFont(context, R.font.playfair_display, Typeface.SERIF)
        val bodySans = loadFont(context, R.font.plus_jakarta_sans, Typeface.SANS_SERIF)

        val spec = biodataThemeSpec(b.frameStyle)
        val textStyle: DocumentTextStyle = b.textStyle
        val rowFontSize = textStyle.fontSizePt.coerceIn(8.0f, 48.0f)
        val valueAlign = resolveAlignment(textStyle.alignment)
        val justifyValue = textStyle.alignment == TextAlignMode.JUSTIFY
        val lineMult = textStyle.lineSpacingMultiplier.coerceIn(1.0f, 2.0f)
        val secSpace = textStyle.sectionSpacingPt.coerceIn(4.0f, 24.0f)
        val indentX = textStyle.indentPt.coerceIn(0.0f, 36.0f)
        val highlightBg = resolveHighlightColor(textStyle.highlightColor)

        val hasDevanagari = b.languageMode != BiodataLanguageMode.ENGLISH
        val (activeBioHeadingTf, activeBioBodyTf) = resolveFontPair(
            family = textStyle.fontFamily,
            sansTf = if (hasDevanagari) hindiSans else bodySans,
            serifTf = if (hasDevanagari) hindiSerif else displaySerif,
            isHindi = hasDevanagari
        )

        val ganeshResId = if (spec.isDarkCanvas) R.drawable.img_ganesh_gold else R.drawable.img_ganesh_maroon
        val ganeshBmp = BitmapFactory.decodeResource(context.resources, ganeshResId)
        val candidatePhoto = loadUserBitmap(context, b.photoUri, 320)

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas

        fun drawBiodataBackgroundAndFrame(c: Canvas) {
            OrnamentalCanvasDrawer.drawRoyalDamaskBackground(
                canvas = c,
                width = PAGE_WIDTH.toFloat(),
                height = PAGE_HEIGHT.toFloat(),
                centerColor = spec.bgCenter,
                edgeColor = spec.bgEdge,
                watermarkColor = spec.watermarkColor,
                isMinimalWhite = spec.isMinimalWhite
            )
            OrnamentalCanvasDrawer.drawOrnateWeddingFrame(
                canvas = c,
                pageW = PAGE_WIDTH.toFloat(),
                pageH = PAGE_HEIGHT.toFloat(),
                primaryOrnamentColor = spec.ornamentColor,
                secondaryLineColor = spec.secondaryLineColor,
                isMinimalWhiteStyle = spec.isMinimalWhite
            )
        }

        drawBiodataBackgroundAndFrame(canvas)

        val ganeshBox = 48f
        val ganeshY = 40f
        if (ganeshBmp != null) {
            drawTransparentGanesha(canvas, ganeshBmp, 62f, ganeshY, ganeshBox)
            drawTransparentGanesha(canvas, ganeshBmp, PAGE_WIDTH - 62f - ganeshBox, ganeshY, ganeshBox)
        }

        val invocationPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.invocationColor
            textSize = 16.5f
            typeface = Typeface.create(hindiSerif, Typeface.BOLD)
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.titleColor
            textSize = 19.5f
            typeface = Typeface.create(if (b.languageMode == BiodataLanguageMode.HINDI) hindiSerif else activeBioHeadingTf, Typeface.BOLD)
            letterSpacing = 0.06f
        }

        val centerW = PAGE_WIDTH - 240f
        drawStaticText(canvas, b.invocationText.ifBlank { "॥ श्री गणेशाय नमः ॥" }, invocationPaint, 120f, 42f, centerW, Layout.Alignment.ALIGN_CENTER)
        drawStaticText(
            canvas,
            DocumentFormattingUtils.applyTextCase(cleanDecorativeText(b.headerTitle.ifBlank { "BIO DATA" }), textStyle.textCase),
            titlePaint,
            120f,
            67f,
            centerW,
            Layout.Alignment.ALIGN_CENTER
        )

        OrnamentalCanvasDrawer.drawOrnamentalDivider(canvas, 56f, PAGE_WIDTH - 56f, 100f, spec.ornamentColor)

        val leftX = 48f
        val fullW = PAGE_WIDTH - leftX * 2
        var curY = 112f

        fun ensureSpace(needed: Float) {
            if (curY + needed > PAGE_HEIGHT - 54f && curY > 64f) {
                drawBiodataFooter(canvas, bodySans, spec.isDarkCanvas)
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                canvas = page.canvas
                drawBiodataBackgroundAndFrame(canvas)
                curY = 52f
            }
        }

        fun lbl(en: String, hi: String): String = when (b.languageMode) {
            BiodataLanguageMode.ENGLISH -> en
            BiodataLanguageMode.HINDI -> hi
            BiodataLanguageMode.BILINGUAL -> "$en / $hi"
        }

        val sectionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.sectionTitleColor
            textSize = (rowFontSize + 1.4f).coerceIn(10.8f, 24.0f)
            typeface = Typeface.create(activeBioHeadingTf, Typeface.BOLD)
            letterSpacing = 0.03f
        }

        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.labelColor
            textSize = rowFontSize
            typeface = resolveTypeface(activeBioBodyTf, true, textStyle.isItalic)
        }
        val valuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = resolveTextColor(textStyle.textColor, spec.valueColor)
            textSize = rowFontSize
            typeface = resolveTypeface(activeBioBodyTf, textStyle.isBold, textStyle.isItalic)
            isUnderlineText = textStyle.isUnderline && !textStyle.isDoubleUnderline
            isStrikeThruText = textStyle.isStrikethrough
        }

        fun drawSectionHeader(title: String, width: Float) {
            val secTitle = DocumentFormattingUtils.applyTextCase(title, textStyle.textCase)
            val secTextH = measureTextHeight(secTitle, sectionPaint, width - 20f, 1.08f).coerceAtLeast(16f)
            val barH = secTextH + 7f
            ensureSpace(barH + 14f)
            if (spec.useSolidSectionBar) {
                val barRect = RectF(leftX, curY, leftX + width, curY + barH)
                canvas.drawRoundRect(barRect, 3.5f, 3.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.sectionBarBg })
                drawStaticText(canvas, secTitle, sectionPaint, leftX + 10f, curY + 3.5f, width - 20f, valueAlign, lineMult = 1.08f)
                curY += barH + 6f
            } else {
                drawStaticText(canvas, secTitle, sectionPaint, leftX + 2f, curY, width - 4f, valueAlign, lineMult = 1.08f)
                val lineY = curY + secTextH + 2.5f
                canvas.drawLine(
                    leftX + 2f,
                    lineY,
                    leftX + width,
                    lineY,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = spec.ornamentColor
                        strokeWidth = 0.95f
                        alpha = if (spec.isMinimalWhite) 95 else 165
                    }
                )
                curY += secTextH + 8f
            }
        }

        fun drawRow(label: String, value: String, maxRowWidth: Float, allowList: Boolean = false) {
            val cleaned = cleanDecorativeText(value)
            if (cleaned.isBlank()) return
            val casedVal = DocumentFormattingUtils.applyTextCase(cleaned, textStyle.textCase)
            val finalVal = if (allowList) DocumentFormattingUtils.formatMultilineWithListStyle(casedVal, textStyle.listStyle) else casedVal
            val baseLabelW = if (b.languageMode == BiodataLanguageMode.BILINGUAL) 136f else 108f
            val labelW = if (rowFontSize >= 18f) (maxRowWidth * 0.40f) else baseLabelW
            val columnGap = 12f
            val startX = leftX + 4f + indentX
            val availW = (maxRowWidth - indentX).coerceAtLeast(160f)
            val valW = (availW - labelW - columnGap - 4f).coerceAtLeast(80f)
            val h1 = measureTextHeight(label, labelPaint, labelW, lineMult)
            val h2 = measureTextHeight(finalVal, valuePaint, valW, lineMult)
            val rowH = maxOf(h1, h2) + 5.5f
            ensureSpace(rowH)
            drawStaticText(canvas, label, labelPaint, startX, curY, labelW, Layout.Alignment.ALIGN_NORMAL, lineMult = lineMult)
            drawStaticText(
                canvas, finalVal, valuePaint, startX + labelW + columnGap, curY, valW, valueAlign,
                justify = justifyValue, lineMult = lineMult,
                highlightColor = highlightBg, doubleUnderline = textStyle.isDoubleUnderline
            )
            curY += rowH
        }

        // Personal Details Banner
        drawSectionHeader(lbl("Personal Details", "व्यक्तिगत विवरण"), fullW)

        val photoTopY = curY + 2f
        val photoW = 104f
        val photoH = 132f
        val personalW = if (candidatePhoto != null) fullW - photoW - 14f else fullW

        if (candidatePhoto != null) {
            val photoRect = RectF(PAGE_WIDTH - leftX - photoW, photoTopY, PAGE_WIDTH - leftX, photoTopY + photoH)
            OrnamentalCanvasDrawer.drawFramedPhotoContainer(
                canvas = canvas,
                rect = photoRect,
                outerBorderColor = spec.photoBorderColor,
                matColor = spec.photoMatColor,
                cornerRadius = 4f
            )
            val inset = RectF(photoRect.left + 4.5f, photoRect.top + 4.5f, photoRect.right - 4.5f, photoRect.bottom - 4.5f)
            canvas.save()
            canvas.clipPath(Path().apply { addRoundRect(inset, 2f, 2f, Path.Direction.CW) })
            drawCenterCroppedBitmap(canvas, candidatePhoto, inset)
            canvas.restore()
        }

        fun gotraWithPlace(gotra: String, place: String): String = when {
            gotra.isNotBlank() && place.isNotBlank() -> "$gotra  ($place)"
            gotra.isNotBlank() -> gotra
            place.isNotBlank() -> place
            else -> ""
        }

        val personalRows = listOf(
            lbl("Name", "पूरा नाम") to b.fullName,
            lbl("Gender", "लिंग") to b.gender,
            lbl("Date Of Birth", "जन्म तिथि") to b.dateOfBirth,
            lbl("Time Of Birth", "जन्म समय") to b.timeOfBirth,
            lbl("Place Of Birth", "जन्म स्थान") to b.placeOfBirth,
            lbl("Age", "आयु") to b.age,
            lbl("Height", "लंबाई") to b.height,
            lbl("Weight", "वजन") to b.weight,
            lbl("Complexion", "रंग") to b.complexion,
            lbl("Blood Group", "रक्त समूह") to b.bloodGroup,
            lbl("Nationality", "राष्ट्रीयता") to b.nationality,
            lbl("Manglik", "मांगलिक") to b.manglikStatus,
            lbl("Rashi", "राशि") to b.rashi,
            lbl("Nakshatra", "नक्षत्र") to b.nakshatra,
            lbl("Self Gotra", "स्वयं का गोत्र") to b.gotraSelf,
            lbl("Mother's Gotra", "माँ का गोत्र") to gotraWithPlace(b.gotraMaternal, b.gotraMaternalPlace),
            lbl("Dadi's Gotra", "दादी का गोत्र") to gotraWithPlace(b.gotraDadi, b.gotraDadiPlace),
            lbl("Nani's Gotra", "नानी का गोत्र") to gotraWithPlace(b.gotraNani, b.gotraNaniPlace),
            lbl("Rishi Gotra", "ऋषि गोत्र") to b.rishiGotra,
            lbl("Religion", "धर्म") to b.religion,
            lbl("Caste", "जाति") to b.caste,
            lbl("Marital Status", "वैवाहिक स्थिति") to b.maritalStatus,
            lbl("Diet", "खान-पान") to b.diet,
            lbl("Habits", "आदतें") to b.habits
        )
        personalRows.forEach { (k, v) ->
            val useW = if (candidatePhoto != null && curY < photoTopY + photoH + 6f) personalW else fullW
            drawRow(k, v, useW)
        }
        if (candidatePhoto != null && curY < photoTopY + photoH + 10f) {
            curY = photoTopY + photoH + 10f
        }
        curY += (secSpace * 0.7f)

        // Education & Profession
        val eduRows = listOf(
            lbl("Education", "उच्चतम शिक्षा") to b.highestEducation,
            lbl("Qualification", "अतिरिक्त योग्यता") to b.additionalQualification,
            lbl("Occupation", "व्यवसाय") to b.occupationPost,
            lbl("Organization", "संस्था") to b.companyOrDept,
            lbl("Work City", "कार्यस्थल") to b.workCity,
            lbl("Annual Income", "वार्षिक आय") to b.annualIncome
        )
        if (eduRows.any { it.second.isNotBlank() }) {
            drawSectionHeader(lbl("Education & Profession", "शिक्षा एवं करियर"), fullW)
            eduRows.forEach { (k, v) -> drawRow(k, v, fullW) }
            curY += (secSpace * 0.7f)
        }

        // Family Details (includes Father & Mother Contact Numbers)
        val famRows = listOf(
            lbl("Father Name", "पिता का नाम") to b.fatherName,
            lbl("Father Job", "पिता का व्यवसाय") to b.fatherOccupation,
            lbl("Father Mobile", "पिता का मोबाइल") to b.fatherContactNumber,
            lbl("Mother Name", "माता का नाम") to b.motherName,
            lbl("Mother Job", "माता का व्यवसाय") to b.motherOccupation,
            lbl("Mother Mobile", "माता का मोबाइल") to b.motherContactNumber,
            lbl("Brother(s)", "भाई") to b.brothersInfo,
            lbl("Sister(s)", "बहनें") to b.sistersInfo,
            lbl("Grandparents", "दादा-दादी") to b.grandparentsInfo,
            lbl("Maternal Uncle", "मामा पक्ष") to b.maternalUncleInfo,
            lbl("Family Type", "परिवार प्रकार") to b.familyType,
            lbl("Family Values", "पारिवारिक मूल्य") to b.familyValues
        )
        if (famRows.any { it.second.isNotBlank() }) {
            drawSectionHeader(lbl("Family Details", "पारिवारिक विवरण"), fullW)
            famRows.forEach { (k, v) -> drawRow(k, v, fullW) }
            curY += (secSpace * 0.7f)
        }

        // Contact & Expectations
        val contactRows = listOf(
            Triple(lbl("Contact No", "संपर्क नंबर"), b.contactNumber, false),
            Triple(lbl("WhatsApp No", "व्हाट्सएप नंबर"), b.whatsappNumber, false),
            Triple(lbl("Alt Contact", "वैकल्पिक नंबर"), b.alternateNumber, false),
            Triple(lbl("Email ID", "ईमेल"), b.email, false),
            Triple(lbl("Address", "वर्तमान पता"), b.residentialAddress, false),
            Triple(lbl("Native Place", "मूल निवास"), b.nativePlace, false),
            Triple(lbl("About Self", "स्वयं के बारे में"), b.aboutSelf, true),
            Triple(lbl("Expectations", "अपेक्षाएं"), b.partnerExpectations, true)
        )
        if (contactRows.any { it.second.isNotBlank() }) {
            drawSectionHeader(lbl("Contact Details", "संपर्क एवं अपेक्षाएं"), fullW)
            contactRows.forEach { (k, v, listAllow) -> drawRow(k, v, fullW, allowList = listAllow) }
        }

        drawBiodataFooter(canvas, bodySans, spec.isDarkCanvas)
        doc.finishPage(page)
        return doc
    }

    private fun drawTransparentGanesha(
        canvas: Canvas,
        bmp: Bitmap,
        left: Float,
        top: Float,
        size: Float
    ) {
        val bw = bmp.width.toFloat().coerceAtLeast(1f)
        val bh = bmp.height.toFloat().coerceAtLeast(1f)
        val scale = minOf(size / bw, size / bh)
        val drawW = bw * scale
        val drawH = bh * scale
        val dx = left + (size - drawW) / 2f
        val dy = top + (size - drawH) / 2f
        val rect = RectF(dx, dy, dx + drawW, dy + drawH)
        canvas.drawBitmap(bmp, null, rect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
    }

    private fun biodataThemeSpec(style: BiodataFrameStyle): BiodataThemeSpec = when (style) {
        BiodataFrameStyle.RED_ROYAL_MAROON -> BiodataThemeSpec(
            isDarkCanvas = true,
            bgCenter = Color.parseColor("#7E0E15"),
            bgEdge = Color.parseColor("#470509"),
            watermarkColor = Color.parseColor("#F5C768"),
            ornamentColor = Color.parseColor("#ECC15E"),
            secondaryLineColor = Color.parseColor("#C7983C"),
            invocationColor = Color.parseColor("#FCE096"),
            titleColor = Color.parseColor("#F7CB6A"),
            useSolidSectionBar = false,
            sectionBarBg = Color.TRANSPARENT,
            sectionTitleColor = Color.parseColor("#FAD072"),
            labelColor = Color.parseColor("#FEE8BC"),
            valueColor = Color.WHITE,
            photoBorderColor = Color.parseColor("#ECC15E"),
            photoMatColor = Color.parseColor("#FFF8EB"),
            footerColor = Color.parseColor("#E8C2C2")
        )
        BiodataFrameStyle.BLUE_PEACOCK_TEAL -> BiodataThemeSpec(
            isDarkCanvas = true,
            bgCenter = Color.parseColor("#0B5063"),
            bgEdge = Color.parseColor("#042632"),
            watermarkColor = Color.parseColor("#F4C43F"),
            ornamentColor = Color.parseColor("#F4BF2E"),
            secondaryLineColor = Color.parseColor("#D4A128"),
            invocationColor = Color.parseColor("#FFDA6E"),
            titleColor = Color.parseColor("#F6C332"),
            useSolidSectionBar = true,
            sectionBarBg = Color.parseColor("#F4BC1E"),
            sectionTitleColor = Color.parseColor("#072630"),
            labelColor = Color.parseColor("#FAD45E"),
            valueColor = Color.WHITE,
            photoBorderColor = Color.parseColor("#F4BF2E"),
            photoMatColor = Color.parseColor("#093542"),
            footerColor = Color.parseColor("#BFD8DE")
        )
        BiodataFrameStyle.CLASSIC_WHITE_ORNATE -> BiodataThemeSpec(
            isDarkCanvas = false,
            bgCenter = Color.WHITE,
            bgEdge = Color.WHITE,
            watermarkColor = Color.parseColor("#1D1D1F"),
            ornamentColor = Color.parseColor("#19191B"),
            secondaryLineColor = Color.parseColor("#48484D"),
            invocationColor = Color.parseColor("#8B1E24"),
            titleColor = Color.parseColor("#111111"),
            useSolidSectionBar = false,
            sectionBarBg = Color.TRANSPARENT,
            sectionTitleColor = Color.parseColor("#111111"),
            labelColor = Color.parseColor("#141416"),
            valueColor = Color.parseColor("#222228"),
            photoBorderColor = Color.parseColor("#161618"),
            photoMatColor = Color.WHITE,
            footerColor = Color.parseColor("#6E6E74"),
            isMinimalWhite = true
        )
        BiodataFrameStyle.ORANGE_SAFFRON_ROYAL -> BiodataThemeSpec(
            isDarkCanvas = true,
            bgCenter = Color.parseColor("#9A380B"),
            bgEdge = Color.parseColor("#571D04"),
            watermarkColor = Color.parseColor("#FFD26A"),
            ornamentColor = Color.parseColor("#F6C654"),
            secondaryLineColor = Color.parseColor("#D49B34"),
            invocationColor = Color.parseColor("#FFE496"),
            titleColor = Color.parseColor("#FAD068"),
            useSolidSectionBar = true,
            sectionBarBg = Color.parseColor("#F5C03E"),
            sectionTitleColor = Color.parseColor("#4B1703"),
            labelColor = Color.parseColor("#FFE4A1"),
            valueColor = Color.WHITE,
            photoBorderColor = Color.parseColor("#F6C654"),
            photoMatColor = Color.parseColor("#FFF8EC"),
            footerColor = Color.parseColor("#F0CBB8")
        )
        BiodataFrameStyle.YELLOW_GOLDEN_IVORY -> BiodataThemeSpec(
            isDarkCanvas = false,
            bgCenter = Color.parseColor("#FFF9E3"),
            bgEdge = Color.parseColor("#F5DC9B"),
            watermarkColor = Color.parseColor("#B57A0F"),
            ornamentColor = Color.parseColor("#A86E08"),
            secondaryLineColor = Color.parseColor("#7D181E"),
            invocationColor = Color.parseColor("#7D181E"),
            titleColor = Color.parseColor("#6E4303"),
            useSolidSectionBar = true,
            sectionBarBg = Color.parseColor("#E9BA43"),
            sectionTitleColor = Color.parseColor("#3E1B02"),
            labelColor = Color.parseColor("#5C3504"),
            valueColor = Color.parseColor("#1B140C"),
            photoBorderColor = Color.parseColor("#9E6506"),
            photoMatColor = Color.WHITE,
            footerColor = Color.parseColor("#755A2D")
        )
        BiodataFrameStyle.GREEN_ROYAL_EMERALD -> BiodataThemeSpec(
            isDarkCanvas = true,
            bgCenter = Color.parseColor("#115945"),
            bgEdge = Color.parseColor("#072D22"),
            watermarkColor = Color.parseColor("#F0C559"),
            ornamentColor = Color.parseColor("#ECC154"),
            secondaryLineColor = Color.parseColor("#C29636"),
            invocationColor = Color.parseColor("#FDE292"),
            titleColor = Color.parseColor("#F5C95A"),
            useSolidSectionBar = true,
            sectionBarBg = Color.parseColor("#EBBF4B"),
            sectionTitleColor = Color.parseColor("#082E23"),
            labelColor = Color.parseColor("#FDE49A"),
            valueColor = Color.WHITE,
            photoBorderColor = Color.parseColor("#ECC154"),
            photoMatColor = Color.parseColor("#FFFDF5"),
            footerColor = Color.parseColor("#B8DCD0")
        )
        BiodataFrameStyle.INDIGO_MIDNIGHT_GOLD -> BiodataThemeSpec(
            isDarkCanvas = true,
            bgCenter = Color.parseColor("#1C256B"),
            bgEdge = Color.parseColor("#0C113B"),
            watermarkColor = Color.parseColor("#F0C764"),
            ornamentColor = Color.parseColor("#ECC15B"),
            secondaryLineColor = Color.parseColor("#BA9238"),
            invocationColor = Color.parseColor("#FCE29A"),
            titleColor = Color.parseColor("#F6CD68"),
            useSolidSectionBar = true,
            sectionBarBg = Color.parseColor("#EBC054"),
            sectionTitleColor = Color.parseColor("#0E1442"),
            labelColor = Color.parseColor("#FDE5A6"),
            valueColor = Color.WHITE,
            photoBorderColor = Color.parseColor("#ECC15B"),
            photoMatColor = Color.parseColor("#FFFDF7"),
            footerColor = Color.parseColor("#C2CBE8")
        )
        BiodataFrameStyle.VIOLET_ROYAL_AMETHYST -> BiodataThemeSpec(
            isDarkCanvas = true,
            bgCenter = Color.parseColor("#4B186E"),
            bgEdge = Color.parseColor("#25083B"),
            watermarkColor = Color.parseColor("#F4CA6C"),
            ornamentColor = Color.parseColor("#EFC563"),
            secondaryLineColor = Color.parseColor("#C2963C"),
            invocationColor = Color.parseColor("#FDE49E"),
            titleColor = Color.parseColor("#F7CF6E"),
            useSolidSectionBar = false,
            sectionBarBg = Color.TRANSPARENT,
            sectionTitleColor = Color.parseColor("#FAD375"),
            labelColor = Color.parseColor("#FDE8B6"),
            valueColor = Color.WHITE,
            photoBorderColor = Color.parseColor("#EFC563"),
            photoMatColor = Color.parseColor("#FFF8EE"),
            footerColor = Color.parseColor("#D8C2E6")
        )
    }

    private fun cleanDecorativeText(raw: String): String {
        return raw
            .replace("\u2022", " ")
            .replace(Regex(" {2,}"), " ")
            .lines()
            .joinToString("\n") { it.trimStart(' ', '-', '*') }
            .trim()
    }

    private fun drawResumeFooter(canvas: Canvas, typeface: Typeface, x: Float, width: Float) {
        drawRainbowFooter(
            canvas = canvas,
            typeface = typeface,
            centerX = x + width / 2f,
            dividerWidth = (width * 0.68f).coerceAtMost(360f),
            baselineY = PAGE_HEIGHT - 18f,
            isDarkBackground = false
        )
    }

    private fun drawBiodataFooter(canvas: Canvas, typeface: Typeface, isDarkBackground: Boolean) {
        drawRainbowFooter(
            canvas = canvas,
            typeface = typeface,
            centerX = PAGE_WIDTH / 2f,
            dividerWidth = 340f,
            baselineY = PAGE_HEIGHT - 32f,
            isDarkBackground = isDarkBackground
        )
    }

    private fun drawRainbowFooter(
        canvas: Canvas,
        typeface: Typeface,
        centerX: Float,
        dividerWidth: Float,
        baselineY: Float,
        isDarkBackground: Boolean
    ) {
        val colors = if (isDarkBackground) RAINBOW_DARK_BG_COLORS else RAINBOW_LIGHT_BG_COLORS

        // Sleek 7-color rainbow hairline above footer
        val lineLeft = centerX - dividerWidth / 2f
        val lineRight = centerX + dividerWidth / 2f
        val lineY = baselineY - 12.5f
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.15f
            strokeCap = Paint.Cap.ROUND
            shader = LinearGradient(
                lineLeft, lineY, lineRight, lineY,
                colors, null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawLine(lineLeft, lineY, lineRight, lineY, linePaint)

        // Bold 7-color rainbow footer text (Zero Page Number)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 8.6f
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            isFakeBoldText = true
            letterSpacing = 0.04f
            textAlign = Paint.Align.CENTER
        }
        val textWidth = textPaint.measureText(PRINT_FOOTER_TEXT).coerceAtLeast(180f)
        textPaint.shader = LinearGradient(
            centerX - textWidth / 2f, baselineY,
            centerX + textWidth / 2f, baselineY,
            colors, null, Shader.TileMode.CLAMP
        )
        canvas.drawText(PRINT_FOOTER_TEXT, centerX, baselineY, textPaint)
    }

    private fun savePdfDocument(
        context: Context,
        doc: PdfDocument,
        fileName: String,
        saveToDownloads: Boolean = true
    ): PdfExportResult {
        val pdfCacheDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val cacheFile = File(pdfCacheDir, fileName)
        FileOutputStream(cacheFile).use { out ->
            doc.writeTo(out)
        }

        var savedHint = if (saveToDownloads) "Downloads/$fileName" else "Ready to share"
        if (saveToDownloads) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                runCatching {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                        put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/SharmaJiMaker")
                    }
                    val resolver = context.contentResolver
                    val downloadUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    if (downloadUri != null) {
                        resolver.openOutputStream(downloadUri)?.use { out ->
                            cacheFile.inputStream().use { input -> input.copyTo(out) }
                        }
                        savedHint = "Downloads/SharmaJiMaker/$fileName"
                    }
                }
            } else {
                val appPdfDir = File(context.filesDir, "pdfs").apply { mkdirs() }
                val appFile = File(appPdfDir, fileName)
                cacheFile.copyTo(appFile, overwrite = true)
                savedHint = fileName
            }
        }

        doc.close()
        val shareUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cacheFile)
        return PdfExportResult(
            shareUri = shareUri,
            localFile = cacheFile,
            fileName = fileName,
            savedLocationHint = savedHint
        )
    }

    private fun loadFont(context: Context, fontResId: Int, fallback: Typeface): Typeface {
        return runCatching { ResourcesCompat.getFont(context, fontResId) ?: fallback }.getOrDefault(fallback)
    }

    private fun drawStaticText(
        canvas: Canvas,
        text: String,
        paint: TextPaint,
        x: Float,
        y: Float,
        width: Float,
        alignment: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
        justify: Boolean = false,
        lineMult: Float = 1.12f,
        highlightColor: Int? = null,
        doubleUnderline: Boolean = false
    ): Float {
        if (text.isBlank()) return 0f
        val builder = StaticLayout.Builder.obtain(text, 0, text.length, paint, width.toInt().coerceAtLeast(1))
            .setAlignment(alignment)
            .setLineSpacing(1.2f, lineMult)
            .setIncludePad(false)
        if (justify && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder.setJustificationMode(Layout.JUSTIFICATION_MODE_INTER_WORD)
        }
        val layout = builder.build()
        canvas.save()
        canvas.translate(x, y)

        // Optional Word-style Text Highlight background
        if (highlightColor != null) {
            val hlPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = highlightColor
                alpha = 185
            }
            for (line in 0 until layout.lineCount) {
                val left = layout.getLineLeft(line) - 2f
                val right = layout.getLineRight(line) + 2f
                val top = layout.getLineTop(line).toFloat()
                val bottom = layout.getLineBottom(line).toFloat() - 1f
                if (right > left) {
                    canvas.drawRoundRect(RectF(left, top, right, bottom), 2f, 2f, hlPaint)
                }
            }
        }

        layout.draw(canvas)

        // Optional Word-style Double Underline
        if (doubleUnderline) {
            val ulPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = paint.color
                strokeWidth = (paint.textSize * 0.06f).coerceIn(0.65f, 1.8f)
            }
            for (line in 0 until layout.lineCount) {
                val left = layout.getLineLeft(line)
                val right = layout.getLineRight(line)
                val baseY = layout.getLineBaseline(line).toFloat()
                if (right > left) {
                    canvas.drawLine(left, baseY + 1.8f, right, baseY + 1.8f, ulPaint)
                    canvas.drawLine(left, baseY + 3.8f, right, baseY + 3.8f, ulPaint)
                }
            }
        }

        canvas.restore()
        return layout.height.toFloat()
    }

    private fun measureTextHeight(text: String, paint: TextPaint, width: Float, lineMult: Float = 1.12f): Float {
        if (text.isBlank()) return 0f
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width.toInt().coerceAtLeast(1))
            .setLineSpacing(1.2f, lineMult)
            .setIncludePad(false)
            .build()
        return layout.height.toFloat()
    }

    private fun loadUserBitmap(context: Context, uriString: String?, targetSize: Int): Bitmap? {
        if (uriString.isNullOrBlank()) return null
        return runCatching {
            val uri = Uri.parse(uriString)
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            val maxDim = maxOf(opts.outWidth, opts.outHeight)
            val sampleSize = if (maxDim > targetSize) (maxDim / targetSize).coerceAtLeast(1) else 1
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val raw = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) } ?: return null
            val rotation = context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
            if (rotation == 0f) raw else {
                val matrix = Matrix().apply { postRotate(rotation) }
                Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
            }
        }.getOrNull()
    }

    private fun drawCenterCroppedBitmap(canvas: Canvas, bitmap: Bitmap, dest: RectF) {
        val scale = maxOf(dest.width() / bitmap.width, dest.height() / bitmap.height)
        val w = bitmap.width * scale
        val h = bitmap.height * scale
        val left = dest.left - (w - dest.width()) / 2f
        val top = dest.top - (h - dest.height()) / 2f
        canvas.drawBitmap(bitmap, null, RectF(left, top, left + w, top + h), Paint(Paint.FILTER_BITMAP_FLAG))
    }
}
