package com.example

import com.example.model.BiodataData
import com.example.model.DocumentFormattingUtils
import com.example.model.DocumentListStyle
import com.example.model.DocumentTextStyle
import com.example.model.EducationItem
import com.example.model.ResumeData
import com.example.model.TextCaseMode
import com.example.model.WorkExperience
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SharmaJiMakerUnitTest {

    @Test
    fun presetFontSizesIncludeAllRequiredSizes() {
        val expected = listOf(10f, 11f, 12f, 14f, 15f, 16f, 18f, 20f, 24f, 28f, 30f, 36f, 48f)
        assertEquals(expected, DocumentFormattingUtils.PRESET_FONT_SIZES)
    }

    @Test
    fun textCaseTransformationsWorkAndPreserveEmailsAndUrls() {
        assertEquals("HELLO WORLD", DocumentFormattingUtils.applyTextCase("hello world", TextCaseMode.UPPERCASE))
        assertEquals("hello world", DocumentFormattingUtils.applyTextCase("HELLO WORLD", TextCaseMode.LOWERCASE))
        assertEquals("Senior Software Engineer", DocumentFormattingUtils.applyTextCase("senior software engineer", TextCaseMode.TITLE_CASE))
        assertEquals("Original Text", DocumentFormattingUtils.applyTextCase("Original Text", TextCaseMode.NORMAL))
        // Emails and URLs must never be broken by case transformations
        assertEquals("mayanksharmaktl65@gmail.com", DocumentFormattingUtils.applyTextCase("mayanksharmaktl65@gmail.com", TextCaseMode.UPPERCASE))
        assertEquals("https://linkedin.com/in/mayank", DocumentFormattingUtils.applyTextCase("https://linkedin.com/in/mayank", TextCaseMode.TITLE_CASE))
    }

    @Test
    fun multilineListFormattingAppliesBulletsAndNumbers() {
        val raw = "Built Android app\nOptimized PDF engine"
        assertEquals(
            "Built Android app\nOptimized PDF engine",
            DocumentFormattingUtils.formatMultilineWithListStyle(raw, DocumentListStyle.NONE)
        )
        assertEquals(
            "-  Built Android app\n-  Optimized PDF engine",
            DocumentFormattingUtils.formatMultilineWithListStyle(raw, DocumentListStyle.BULLETS)
        )
        assertEquals(
            "1. Built Android app\n2. Optimized PDF engine",
            DocumentFormattingUtils.formatMultilineWithListStyle(raw, DocumentListStyle.NUMBERED)
        )
    }

    @Test
    fun moveItemReordersSafelyWithinBounds() {
        val list = listOf("A", "B", "C")
        assertEquals(listOf("B", "A", "C"), DocumentFormattingUtils.moveItem(list, 1, -1))
        assertEquals(listOf("A", "C", "B"), DocumentFormattingUtils.moveItem(list, 1, 1))
        // Out of bounds returns original list unchanged
        assertEquals(list, DocumentFormattingUtils.moveItem(list, 0, -1))
        assertEquals(list, DocumentFormattingUtils.moveItem(list, 2, 1))
    }

    @Test
    fun resumeAtsScoreAndSummaryIncludeAchievementsAndReferences() {
        val resume = ResumeData(
            fullName = "Mayank Sharma",
            targetPost = "Senior Android Developer",
            phone = "+91 9571217385",
            email = "mayanksharmaktl65@gmail.com",
            careerObjective = "Experienced mobile architect delivering production Jetpack Compose apps.",
            experiences = listOf(WorkExperience(jobTitle = "Lead Engineer", company = "MSD Studio")),
            educations = listOf(EducationItem(degree = "B.Tech CSE", institution = "RTU")),
            skills = listOf("Kotlin", "Jetpack Compose", "Android", "PDF Engine"),
            achievements = "Best App Architect Award 2026",
            references = "Available upon request"
        )
        val (score, _) = resume.calculateAtsScore()
        assertTrue("ATS score should be >= 90 for complete resume, was $score", score >= 90)

        val summary = resume.toPlainSummaryText()
        assertTrue(summary.contains("Mayank Sharma"))
        assertTrue(summary.contains("Best App Architect Award 2026"))
        assertTrue(summary.contains("Available upon request"))
    }

    @Test
    fun biodataSummaryIncludesSplitFieldsParentMobilesGotrasAndZeroColons() {
        val biodata = BiodataData(
            fullName = "Mayank Sharma",
            weight = "68 kg",
            complexion = "Fair",
            rashi = "Simha (Leo)",
            nakshatra = "Magha",
            religion = "Hindu",
            caste = "Brahmin",
            nationality = "Indian",
            diet = "Pure Vegetarian",
            habits = "Non-Smoker, Teetotaler",
            gotraSelf = "Dod Tiwari",
            gotraMaternal = "Chauganiya Joshi",
            gotraMaternalPlace = "Alwar",
            gotraDadi = "Batwadiya Tiwari",
            gotraDadiPlace = "Jaipur",
            gotraNani = "Chaturvedi",
            gotraNaniPlace = "Kota",
            rishiGotra = "Bhardwaj",
            fatherContactNumber = "+91 9829011223",
            motherContactNumber = "+91 9829044556",
            grandparentsInfo = "Late Pt. Ramprasad Sharma",
            maternalUncleInfo = "Shri Rajendra Sharma",
            familyType = "Joint Family",
            familyValues = "Well-Cultured",
            contactNumber = "+91 9571217385",
            whatsappNumber = "+91 7597419615"
        )
        val summary = biodata.toPlainSummaryText()
        assertTrue(summary.contains("Weight  68 kg"))
        assertTrue(summary.contains("Complexion  Fair"))
        assertTrue(summary.contains("Rashi  Simha (Leo)"))
        assertTrue(summary.contains("Nakshatra  Magha"))
        assertTrue(summary.contains("Religion  Hindu"))
        assertTrue(summary.contains("Caste  Brahmin"))
        assertTrue(summary.contains("Father Mobile  +91 9829011223"))
        assertTrue(summary.contains("Mother Mobile  +91 9829044556"))
        assertTrue(summary.contains("Indian"))
        assertTrue(summary.contains("Dod Tiwari"))
        assertTrue(summary.contains("Chauganiya Joshi  (Alwar)"))
        assertTrue(summary.contains("Batwadiya Tiwari  (Jaipur)"))
        assertTrue(summary.contains("Chaturvedi  (Kota)"))
        assertTrue(summary.contains("Rishi Gotra  Bhardwaj"))
        assertTrue(summary.contains("+91 7597419615"))
        assertFalse("Biodata summary should avoid colon formatting", summary.contains(":"))

        // Sample biodata must leave user-typed Gotra Places blank by default
        val sampleEn = com.example.model.SampleData.sampleBiodata(com.example.model.BiodataLanguageMode.ENGLISH)
        assertEquals("", sampleEn.gotraMaternalPlace)
        assertEquals("", sampleEn.gotraDadiPlace)
        assertEquals("", sampleEn.gotraNaniPlace)
        assertTrue(sampleEn.fatherContactNumber.isNotBlank())
        assertTrue(sampleEn.motherContactNumber.isNotBlank())
    }

    @Test
    fun resumeSplitLocationAndLinksAppearInSummary() {
        val resume = ResumeData(
            fullName = "Mayank Sharma",
            targetPost = "Android Developer",
            phone = "+91 9571217385",
            email = "mayanksharmaktl65@gmail.com",
            city = "Jaipur",
            state = "Rajasthan",
            linkedInUrl = "linkedin.com/in/mayanksharma",
            portfolioUrl = "msdstudio.in"
        )
        val summary = resume.toPlainSummaryText()
        assertTrue(summary.contains("Jaipur"))
        assertTrue(summary.contains("Rajasthan"))
        assertTrue(summary.contains("linkedin.com/in/mayanksharma"))
        assertTrue(summary.contains("msdstudio.in"))
    }

    @Test
    fun verifiedGotraAndBiodataDropdownCatalogsAreComplete() {
        val gotras = com.example.model.VerifiedGotraCatalog.RISHI_GOTRAS
        assertTrue("Expected at least 60 verified Gotras", gotras.size >= 60)
        assertTrue(gotras.all { it.en.isNotBlank() && it.hi.isNotBlank() })
        assertTrue(gotras.any { it.en == "Dod Tiwari" && it.hi == "दोड़ तिवारी" })
        assertTrue(gotras.any { it.en == "Chaube Lal / Chaturvedi" && it.hi == "चौबे लाल / चतुर्वेदी" })
        assertTrue(gotras.any { it.en == "Chaturvedi" && it.hi == "चतुर्वेदी" })
        assertTrue(gotras.any { it.en == "Chauganiya Joshi" && it.hi == "चौगाणिया जोशी" })
        assertTrue(gotras.any { it.en == "Batwadiya Tiwari" && it.hi == "बटवाड़िया तिवाड़ी" })

        val hiDodSearch = com.example.model.VerifiedGotraCatalog.filterGotras("दोड़")
        assertTrue(hiDodSearch.any { it.en == "Dod Tiwari" })
        val enDodSearch = com.example.model.VerifiedGotraCatalog.filterGotras("dod")
        assertTrue(enDodSearch.any { it.hi == "दोड़ तिवारी" })

        val bhardwaj = gotras.first { it.en == "Bhardwaj" }
        assertEquals("Bhardwaj", bhardwaj.labelFor(com.example.model.BiodataLanguageMode.ENGLISH))
        assertEquals("भारद्वाज", bhardwaj.labelFor(com.example.model.BiodataLanguageMode.HINDI))
        assertEquals("Bhardwaj (भारद्वाज)", bhardwaj.labelFor(com.example.model.BiodataLanguageMode.BILINGUAL))

        // Verify Biodata dropdown catalogs
        assertEquals(12, com.example.model.BiodataDropdownCatalog.RASHIS.size)
        assertEquals(27, com.example.model.BiodataDropdownCatalog.NAKSHATRAS.size)
        assertTrue(com.example.model.BiodataDropdownCatalog.GENDERS.size >= 3)
        assertTrue(com.example.model.BiodataDropdownCatalog.MANGLIK_OPTIONS.size >= 3)
        assertTrue(com.example.model.BiodataDropdownCatalog.BLOOD_GROUPS.size == 8)
        assertTrue(com.example.model.BiodataDropdownCatalog.RELIGIONS.isNotEmpty())
        assertTrue(com.example.model.BiodataDropdownCatalog.DIETS.isNotEmpty())
        assertTrue(com.example.model.BiodataDropdownCatalog.HABITS.isNotEmpty())
        assertTrue(com.example.model.BiodataDropdownCatalog.FAMILY_TYPES.isNotEmpty())
        assertTrue(com.example.model.BiodataDropdownCatalog.FAMILY_VALUES.isNotEmpty())
    }

    @Test
    fun a4PrintFooterIsBoldSevenColorRainbowWithMobileAndNoPageNumber() {
        val footer = com.example.pdf.A4PdfGenerator.PRINT_FOOTER_TEXT
        assertTrue(footer.contains("Mayank Sharma"))
        assertTrue(footer.contains("Sharma Ji Maker"))
        assertTrue(footer.contains("9571217385"))
        assertFalse("Print footer must NOT contain Page number", footer.contains("Page", ignoreCase = true))
        assertFalse("Print footer must NOT contain Hindi page number", footer.contains("पृष्ठ"))
        assertEquals(7, com.example.pdf.A4PdfGenerator.RAINBOW_LIGHT_BG_COLORS.size)
        assertEquals(7, com.example.pdf.A4PdfGenerator.RAINBOW_DARK_BG_COLORS.size)
    }

    @Test
    fun defaultDocumentTextStyleMatchesCleanBaseline() {
        val style = DocumentTextStyle()
        assertEquals(11.0f, style.fontSizePt, 0.001f)
        assertTrue(style.isBold)
        assertFalse(style.isItalic)
        assertFalse(style.isUnderline)
        assertFalse(style.isDoubleUnderline)
        assertFalse(style.isStrikethrough)
    }
}
