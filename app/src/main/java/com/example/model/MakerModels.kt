package com.example.model

enum class AppLanguage(val labelEn: String, val labelHi: String) {
    ENGLISH("English", "अंग्रेजी"),
    HINDI("Hindi", "हिन्दी")
}

enum class BiodataLanguageMode(val displayName: String) {
    ENGLISH("English"),
    HINDI("हिन्दी (Hindi)"),
    BILINGUAL("Bilingual (EN / हि)")
}

data class GotraOption(
    val en: String,
    val hi: String
) {
    fun labelFor(mode: BiodataLanguageMode): String = when (mode) {
        BiodataLanguageMode.ENGLISH -> en
        BiodataLanguageMode.HINDI -> hi
        BiodataLanguageMode.BILINGUAL -> "$en ($hi)"
    }
}

/**
 * 100% Verified Traditional Vedic Rishi Gotras in English, Hindi (Devanagari), and Bilingual formats
 */
object VerifiedGotraCatalog {
    val RISHI_GOTRAS: List<GotraOption> = listOf(
        GotraOption("Dod Tiwari", "दोड़ तिवारी"),
        GotraOption("Chaube Lal / Chaturvedi", "चौबे लाल / चतुर्वेदी"),
        GotraOption("Chaturvedi", "चतुर्वेदी"),
        GotraOption("Chauganiya Joshi", "चौगाणिया जोशी"),
        GotraOption("Batwadiya Tiwari", "बटवाड़िया तिवाड़ी"),
        GotraOption("Bhardwaj", "भारद्वाज"),
        GotraOption("Kashyap", "कश्यप"),
        GotraOption("Vashistha", "वशिष्ठ"),
        GotraOption("Vishwamitra", "विश्वामित्र"),
        GotraOption("Gautam", "गौतम"),
        GotraOption("Jamadagni", "जमदग्नि"),
        GotraOption("Atri", "अत्रि"),
        GotraOption("Agastya", "अगस्त्य"),
        GotraOption("Kaushik", "कौशिक"),
        GotraOption("Garg", "गर्ग"),
        GotraOption("Shandilya", "शांडिल्य"),
        GotraOption("Parashar", "पराशर"),
        GotraOption("Vatsa", "वत्स"),
        GotraOption("Mudgal", "मुद्गल"),
        GotraOption("Kaundinya", "कौंडिन्य"),
        GotraOption("Angiras", "अंगिरस"),
        GotraOption("Bhrigu", "भृगु"),
        GotraOption("Harita", "हारीत"),
        GotraOption("Shaunak", "शौनक"),
        GotraOption("Upamanyu", "उपमन्यु"),
        GotraOption("Savarna", "सावर्ण"),
        GotraOption("Sankritya", "सांकृत्य"),
        GotraOption("Gargya", "गार्ग्य"),
        GotraOption("Galava", "गालव"),
        GotraOption("Kanva", "कण्व"),
        GotraOption("Kapila", "कपिल"),
        GotraOption("Katyayana", "कात्यायन"),
        GotraOption("Maitreya", "मैत्रेय"),
        GotraOption("Markandeya", "मार्कंडेय"),
        GotraOption("Maunas", "मौनस"),
        GotraOption("Narada", "नारद"),
        GotraOption("Pulastya", "पुलस्त्य"),
        GotraOption("Pulaha", "पुलह"),
        GotraOption("Kratu", "क्रतु"),
        GotraOption("Marichi", "मरीचि"),
        GotraOption("Lomasha", "लोमश"),
        GotraOption("Chyavana", "च्यवन"),
        GotraOption("Dattatreya", "दत्तात्रेय"),
        GotraOption("Dhananjaya", "धनंजय"),
        GotraOption("Durvasa", "दुर्वासा"),
        GotraOption("Jaimini", "जैमिनी"),
        GotraOption("Kapi", "कपि"),
        GotraOption("Kutsa", "कुत्स"),
        GotraOption("Mandavya", "मांडव्य"),
        GotraOption("Paila", "पैल"),
        GotraOption("Raibhya", "रैभ्य"),
        GotraOption("Rishyasringa", "ऋष्यशृंग"),
        GotraOption("Srivatsa", "श्रीवत्स"),
        GotraOption("Uddalaka", "उद्दालक"),
        GotraOption("Valmiki", "वाल्मीकि"),
        GotraOption("Vyasa", "व्यास"),
        GotraOption("Yajnavalkya", "याज्ञवल्क्य"),
        GotraOption("Agnivashya", "अग्निवेश्य"),
        GotraOption("Aupamanyava", "औपमन्यव"),
        GotraOption("Badarayana", "बादरायण"),
        GotraOption("Devala", "देवल"),
        GotraOption("Gobhila", "गोभिल"),
        GotraOption("Lohita", "लोहित"),
        GotraOption("Mitrayu", "मित्रायु"),
        GotraOption("Punarvasu", "पुनर्वसु"),
        GotraOption("Shankha", "शंख"),
        GotraOption("Sumantu", "सुमंतु"),
        GotraOption("Vishnuvriddha", "विष्णुवृद्ध")
    )

    fun filterGotras(query: String): List<GotraOption> {
        val q = query.trim()
        if (q.isEmpty()) return RISHI_GOTRAS
        return RISHI_GOTRAS.filter {
            it.en.contains(q, ignoreCase = true) || it.hi.contains(q, ignoreCase = true)
        }
    }
}

/**
 * 100% Verified Localized Dropdown Catalogs for Bio Data Fields (English, Hindi, Bilingual)
 */
object BiodataDropdownCatalog {
    val GENDERS: List<GotraOption> = listOf(
        GotraOption("Male", "पुरुष"),
        GotraOption("Female", "महिला"),
        GotraOption("Other", "अन्य")
    )

    val MANGLIK_OPTIONS: List<GotraOption> = listOf(
        GotraOption("Non-Manglik", "अमांगलिक"),
        GotraOption("Manglik", "मांगलिक"),
        GotraOption("Anshik Manglik", "आंशिक मांगलिक"),
        GotraOption("Don't Know", "जानकारी नहीं")
    )

    val BLOOD_GROUPS: List<GotraOption> = listOf(
        GotraOption("A+", "A+"),
        GotraOption("A-", "A-"),
        GotraOption("B+", "B+"),
        GotraOption("B-", "B-"),
        GotraOption("AB+", "AB+"),
        GotraOption("AB-", "AB-"),
        GotraOption("O+", "O+"),
        GotraOption("O-", "O-")
    )

    val COMPLEXIONS: List<GotraOption> = listOf(
        GotraOption("Very Fair", "अति गोरा"),
        GotraOption("Fair", "गोरा"),
        GotraOption("Wheatish Fair", "गेहुँआ-गोरा"),
        GotraOption("Wheatish", "गेहुँआ"),
        GotraOption("Medium", "सामान्य"),
        GotraOption("Dusky", "सांवला")
    )

    val RASHIS: List<GotraOption> = listOf(
        GotraOption("Mesh (Aries)", "मेष"),
        GotraOption("Vrishabha (Taurus)", "वृषभ"),
        GotraOption("Mithun (Gemini)", "मिथुन"),
        GotraOption("Karka (Cancer)", "कर्क"),
        GotraOption("Simha (Leo)", "सिंह"),
        GotraOption("Kanya (Virgo)", "कन्या"),
        GotraOption("Tula (Libra)", "तुला"),
        GotraOption("Vrishchika (Scorpio)", "वृश्चिक"),
        GotraOption("Dhanu (Sagittarius)", "धनु"),
        GotraOption("Makara (Capricorn)", "मकर"),
        GotraOption("Kumbha (Aquarius)", "कुंभ"),
        GotraOption("Meena (Pisces)", "मीन")
    )

    val NAKSHATRAS: List<GotraOption> = listOf(
        GotraOption("Ashwini", "अश्विनी"),
        GotraOption("Bharani", "भरणी"),
        GotraOption("Krittika", "कृत्तिका"),
        GotraOption("Rohini", "रोहिणी"),
        GotraOption("Mrigashira", "मृगशिरा"),
        GotraOption("Ardra", "आर्द्रा"),
        GotraOption("Punarvasu", "पुनर्वसु"),
        GotraOption("Pushya", "पुष्य"),
        GotraOption("Ashlesha", "आश्लेषा"),
        GotraOption("Magha", "मघा"),
        GotraOption("Purva Phalguni", "पूर्वा फाल्गुनी"),
        GotraOption("Uttara Phalguni", "उत्तरा फाल्गुनी"),
        GotraOption("Hasta", "हस्त"),
        GotraOption("Chitra", "चित्रा"),
        GotraOption("Swati", "स्वाति"),
        GotraOption("Vishakha", "विशाखा"),
        GotraOption("Anuradha", "अनुराधा"),
        GotraOption("Jyeshtha", "ज्येष्ठा"),
        GotraOption("Mula", "मूल"),
        GotraOption("Purva Ashadha", "पूर्वाषाढ़ा"),
        GotraOption("Uttara Ashadha", "उत्तराषाढ़ा"),
        GotraOption("Shravana", "श्रवण"),
        GotraOption("Dhanishta", "धनिष्ठा"),
        GotraOption("Shatabhisha", "शतभिषा"),
        GotraOption("Purva Bhadrapada", "पूर्वाभाद्रपद"),
        GotraOption("Uttara Bhadrapada", "उत्तराभाद्रपद"),
        GotraOption("Revati", "रेवती")
    )

    val RELIGIONS: List<GotraOption> = listOf(
        GotraOption("Hindu", "हिन्दू"),
        GotraOption("Jain", "जैन"),
        GotraOption("Sikh", "सिख"),
        GotraOption("Buddhist", "बौद्ध"),
        GotraOption("Muslim", "मुस्लिम"),
        GotraOption("Christian", "ईसाई"),
        GotraOption("Other", "अन्य")
    )

    val NATIONALITIES: List<GotraOption> = listOf(
        GotraOption("Indian", "भारतीय"),
        GotraOption("NRI", "प्रवासी भारतीय"),
        GotraOption("Other", "अन्य")
    )

    val MARITAL_STATUSES: List<GotraOption> = listOf(
        GotraOption("Unmarried", "अविवाहित"),
        GotraOption("Divorced", "तलाकशुदा"),
        GotraOption("Widowed", "विधवा / विधुर"),
        GotraOption("Awaiting Divorce", "तलाक प्रक्रियाधीन")
    )

    val DIETS: List<GotraOption> = listOf(
        GotraOption("Pure Vegetarian", "शुद्ध शाकाहारी"),
        GotraOption("Vegetarian", "शाकाहारी"),
        GotraOption("Jain Vegetarian", "जैन शाकाहारी"),
        GotraOption("Eggetarian", "अंडाहारी"),
        GotraOption("Non-Vegetarian", "मांसाहारी")
    )

    val HABITS: List<GotraOption> = listOf(
        GotraOption("Non-Smoker, Teetotaler", "व्यसन मुक्त"),
        GotraOption("No Habits", "कोई व्यसन नहीं"),
        GotraOption("Occasional", "कभी-कभी")
    )

    val FAMILY_TYPES: List<GotraOption> = listOf(
        GotraOption("Joint Family", "संयुक्त परिवार"),
        GotraOption("Nuclear Family", "एकल परिवार"),
        GotraOption("Extended Family", "विस्तृत परिवार")
    )

    val FAMILY_VALUES: List<GotraOption> = listOf(
        GotraOption("Traditional", "पारंपरिक"),
        GotraOption("Moderate", "संतुलित"),
        GotraOption("Well-Cultured", "सुसंस्कृत"),
        GotraOption("Liberal", "आधुनिक")
    )
}

enum class TextAlignMode(val labelEn: String, val labelHi: String) {
    LEFT("Left", "बाएँ"),
    CENTER("Center", "मध्य"),
    RIGHT("Right", "दाएँ"),
    JUSTIFY("Justify", "जस्टिफाई")
}

enum class DocumentFontFamily(val label: String) {
    MODERN("Modern"),
    CLASSIC("Classic"),
    EDITORIAL("Editorial"),
    MONO("Mono")
}

enum class TextCaseMode(val label: String) {
    NORMAL("Aa"),
    UPPERCASE("AA"),
    LOWERCASE("aa"),
    TITLE_CASE("Title")
}

enum class DocumentListStyle(val labelEn: String, val labelHi: String) {
    NONE("Plain", "सादा"),
    BULLETS("Bullets", "बुलेट्स"),
    NUMBERED("1. 2. 3.", "क्रमांक")
}

enum class TextHighlightOption(val label: String, val hex: String?) {
    NONE("None", null),
    YELLOW("Yellow", "#FFF59D"),
    MINT("Mint", "#C8E6C9"),
    SKY("Sky", "#BBDEFB"),
    PEACH("Peach", "#FFE0B2"),
    LAVENDER("Violet", "#E1BEE7"),
    ROSE("Rose", "#F8BBD0")
}

enum class TextColorOption(val label: String, val hex: String?) {
    AUTO("Auto", null),
    WHITE("White", "#FFFFFF"),
    BLACK("Black", "#141416"),
    RED("Red", "#B71C1C"),
    ORANGE("Orange", "#D84315"),
    YELLOW("Gold", "#F5B727"),
    GREEN("Green", "#0D6E48"),
    BLUE("Blue", "#0D47A1"),
    INDIGO("Indigo", "#283593"),
    VIOLET("Violet", "#6A1B9A")
}

object DocumentFormattingUtils {
    val PRESET_FONT_SIZES = listOf(10f, 11f, 12f, 14f, 15f, 16f, 18f, 20f, 24f, 28f, 30f, 36f, 48f)
    val LINE_SPACING_OPTIONS = listOf(1.0f, 1.15f, 1.3f, 1.5f, 1.8f)
    val SECTION_SPACING_OPTIONS = listOf(6f, 10f, 14f, 18f)
    val INDENT_OPTIONS = listOf(0f, 12f, 24f)

    fun applyTextCase(text: String, mode: TextCaseMode): String {
        if (text.isBlank() || mode == TextCaseMode.NORMAL) return text
        // Preserve email addresses and URLs intact
        if (text.contains("@") || text.contains("http") || text.contains("linkedin.com")) return text
        return when (mode) {
            TextCaseMode.NORMAL -> text
            TextCaseMode.UPPERCASE -> text.uppercase()
            TextCaseMode.LOWERCASE -> text.lowercase()
            TextCaseMode.TITLE_CASE -> text.split("\n").joinToString("\n") { line ->
                line.split(" ").joinToString(" ") { word ->
                    if (word.isEmpty()) word
                    else word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                }
            }
        }
    }

    fun formatMultilineWithListStyle(text: String, listStyle: DocumentListStyle): String {
        val lines = text.lines().map { it.trim().trimStart('-', '*', '\u2022', ' ') }.filter { it.isNotBlank() }
        if (lines.isEmpty()) return ""
        return when (listStyle) {
            DocumentListStyle.NONE -> lines.joinToString("\n")
            DocumentListStyle.BULLETS -> lines.joinToString("\n") { "-  $it" }
            DocumentListStyle.NUMBERED -> lines.mapIndexed { idx, line -> "${idx + 1}. $line" }.joinToString("\n")
        }
    }

    fun <T> moveItem(list: List<T>, index: Int, delta: Int): List<T> {
        val target = index + delta
        if (index !in list.indices || target !in list.indices || index == target) return list
        val mutable = list.toMutableList()
        val item = mutable.removeAt(index)
        mutable.add(target, item)
        return mutable
    }
}

/**
 * Full Microsoft Word-inspired Document Formatting Configuration
 * Applied live to A4 Print Preview, Print Document, and Save as PDF
 */
data class DocumentTextStyle(
    val fontFamily: DocumentFontFamily = DocumentFontFamily.MODERN,
    val fontSizePt: Float = 11.0f,
    val isBold: Boolean = true,
    val isItalic: Boolean = false,
    val isUnderline: Boolean = false,
    val isDoubleUnderline: Boolean = false,
    val isStrikethrough: Boolean = false,
    val textCase: TextCaseMode = TextCaseMode.NORMAL,
    val alignment: TextAlignMode = TextAlignMode.LEFT,
    val textColor: TextColorOption = TextColorOption.AUTO,
    val highlightColor: TextHighlightOption = TextHighlightOption.NONE,
    val lineSpacingMultiplier: Float = 1.15f,
    val sectionSpacingPt: Float = 10f,
    val indentPt: Float = 0f,
    val listStyle: DocumentListStyle = DocumentListStyle.NONE
)

/**
 * Professional Resume / CV Templates in 7 Rainbow Colors + Classic Minimal White
 */
enum class ResumeTemplate(val titleEn: String, val titleHi: String, val colorTag: String) {
    BLUE_NAVY_SIDEBAR("Modern Professional", "मॉडर्न प्रोफेशनल", "Blue"),
    RED_CRIMSON_EDITORIAL("Corporate", "कॉर्पोरेट", "Red"),
    GREEN_EMERALD_SIDEBAR("Classic Professional", "क्लासिक प्रोफेशनल", "Green"),
    YELLOW_GOLD_EXECUTIVE("Elegant", "एलिगेंट गोल्ड", "Yellow"),
    ORANGE_SAFFRON_MODERN("Executive Saffron", "केसरिया प्रो", "Orange"),
    INDIGO_MODERN_HEADER("Modern Indigo", "मॉडर्न इंडिगो", "Indigo"),
    VIOLET_CREATIVE_SIDEBAR("Creative Violet", "क्रिएटिव वायलेट", "Violet"),
    CLASSIC_WHITE_MINIMAL("Minimal", "मिनिमल क्लासिक", "White")
}

/**
 * Professional Marriage / Personal Bio Data Templates in 7 Rainbow Colors + Classic White
 */
enum class BiodataFrameStyle(val titleEn: String, val titleHi: String, val colorTag: String) {
    RED_ROYAL_MAROON("Classic Bio Data", "क्लासिक मैरून", "Red"),
    BLUE_PEACOCK_TEAL("Modern Bio Data", "मॉडर्न टील", "Blue"),
    CLASSIC_WHITE_ORNATE("Professional Bio Data", "प्रोफेशनल व्हाइट", "White"),
    ORANGE_SAFFRON_ROYAL("Saffron Royal", "शाही केसरिया", "Orange"),
    YELLOW_GOLDEN_IVORY("Golden Heritage", "स्वर्णिम क्लासिक", "Yellow"),
    GREEN_ROYAL_EMERALD("Emerald Royal", "शाही पन्ना", "Green"),
    INDIGO_MIDNIGHT_GOLD("Indigo Royal", "इंडिगो शाही", "Indigo"),
    VIOLET_ROYAL_AMETHYST("Elegant Personal", "एलिगेंट पर्सनल", "Violet")
}

data class WorkExperience(
    val id: String = System.nanoTime().toString(),
    val jobTitle: String = "",
    val company: String = "",
    val duration: String = "",
    val location: String = "",
    val highlights: String = ""
)

data class EducationItem(
    val id: String = System.nanoTime().toString(),
    val degree: String = "",
    val institution: String = "",
    val year: String = "",
    val score: String = ""
)

data class ProjectCertItem(
    val id: String = System.nanoTime().toString(),
    val title: String = "",
    val subtitle: String = "",
    val details: String = ""
)

data class ResumeData(
    val photoUri: String? = null,
    val template: ResumeTemplate = ResumeTemplate.BLUE_NAVY_SIDEBAR,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val textStyle: DocumentTextStyle = DocumentTextStyle(fontSizePt = 11.0f, isBold = true),
    val fullName: String = "",
    val targetPost: String = "",
    val email: String = "",
    val phone: String = "",
    val city: String = "",
    val state: String = "",
    val linkedInUrl: String = "",
    val portfolioUrl: String = "",
    val careerObjective: String = "",
    val experiences: List<WorkExperience> = emptyList(),
    val educations: List<EducationItem> = emptyList(),
    val skills: List<String> = emptyList(),
    val projectsAndCerts: List<ProjectCertItem> = emptyList(),
    val achievements: String = "",
    val languagesKnown: String = "",
    val hobbies: String = "",
    val references: String = "",
    val declaration: String = "I hereby declare that all the information furnished above is true to the best of my knowledge and belief."
) {
    fun calculateAtsScore(): Pair<Int, String> {
        var score = 0
        val missing = mutableListOf<String>()
        if (fullName.isNotBlank()) score += 15 else missing += "Name"
        if (targetPost.isNotBlank()) score += 15 else missing += "Title"
        if (email.contains("@") && phone.length >= 10) score += 15 else missing += "Contact"
        if (careerObjective.trim().length >= 35) score += 15 else missing += "Summary"
        if (skills.size >= 4) score += 15 else missing += "Skills"
        if (experiences.any { it.jobTitle.isNotBlank() && it.company.isNotBlank() }) score += 15 else missing += "Experience"
        if (educations.any { it.degree.isNotBlank() && it.institution.isNotBlank() }) score += 10 else missing += "Education"
        val tip = if (missing.isEmpty()) "ATS Ready" else "Add: ${missing.take(3).joinToString(", ")}"
        return score to tip
    }

    fun toPlainSummaryText(): String = buildString {
        if (fullName.isNotBlank()) appendLine(fullName)
        if (targetPost.isNotBlank()) appendLine(targetPost)
        val locationPart = listOf(city, state).filter { it.isNotBlank() }.joinToString(", ")
        val contact = listOf(phone, email, locationPart, linkedInUrl, portfolioUrl).filter { it.isNotBlank() }.joinToString(" | ")
        if (contact.isNotBlank()) appendLine(contact)
        if (careerObjective.isNotBlank()) {
            appendLine("\nPROFESSIONAL SUMMARY")
            appendLine(careerObjective)
        }
        if (skills.isNotEmpty()) {
            appendLine("\nCORE SKILLS")
            appendLine(skills.joinToString(", "))
        }
        if (experiences.isNotEmpty()) {
            appendLine("\nWORK EXPERIENCE")
            experiences.forEach { e ->
                appendLine("${e.jobTitle} - ${e.company} (${e.duration})")
                if (e.highlights.isNotBlank()) appendLine(e.highlights)
            }
        }
        if (educations.isNotEmpty()) {
            appendLine("\nEDUCATION")
            educations.forEach { ed -> appendLine("${ed.degree} - ${ed.institution} (${ed.year}) ${ed.score}") }
        }
        if (achievements.isNotBlank()) {
            appendLine("\nACHIEVEMENTS")
            appendLine(achievements)
        }
        if (references.isNotBlank()) {
            appendLine("\nREFERENCES")
            appendLine(references)
        }
    }.trim()
}

data class BiodataData(
    val photoUri: String? = null,
    val languageMode: BiodataLanguageMode = BiodataLanguageMode.ENGLISH,
    val frameStyle: BiodataFrameStyle = BiodataFrameStyle.RED_ROYAL_MAROON,
    val textStyle: DocumentTextStyle = DocumentTextStyle(fontSizePt = 11.0f, isBold = true),
    val invocationText: String = "॥ श्री गणेशाय नमः ॥",
    val headerTitle: String = "BIO DATA",
    // Personal Details (separate individual columns)
    val fullName: String = "",
    val gender: String = "",
    val dateOfBirth: String = "",
    val timeOfBirth: String = "",
    val placeOfBirth: String = "",
    val age: String = "",
    val height: String = "",
    val weight: String = "",
    val complexion: String = "",
    val bloodGroup: String = "",
    val nationality: String = "",
    val manglikStatus: String = "",
    val gotraSelf: String = "",
    val gotraMaternal: String = "",
    val gotraMaternalPlace: String = "",
    val gotraDadi: String = "",
    val gotraDadiPlace: String = "",
    val gotraNani: String = "",
    val gotraNaniPlace: String = "",
    val rishiGotra: String = "",
    val rashi: String = "",
    val nakshatra: String = "",
    val religion: String = "",
    val caste: String = "",
    val maritalStatus: String = "",
    val diet: String = "",
    val habits: String = "",
    // Education & Career
    val highestEducation: String = "",
    val additionalQualification: String = "",
    val occupationPost: String = "",
    val companyOrDept: String = "",
    val workCity: String = "",
    val annualIncome: String = "",
    // Family Details (includes Father & Mother Contact Numbers)
    val fatherName: String = "",
    val fatherOccupation: String = "",
    val fatherContactNumber: String = "",
    val motherName: String = "",
    val motherOccupation: String = "",
    val motherContactNumber: String = "",
    val brothersInfo: String = "",
    val sistersInfo: String = "",
    val grandparentsInfo: String = "",
    val maternalUncleInfo: String = "",
    val familyType: String = "",
    val familyValues: String = "",
    // Contact & Expectations
    val contactNumber: String = "",
    val whatsappNumber: String = "",
    val alternateNumber: String = "",
    val email: String = "",
    val residentialAddress: String = "",
    val nativePlace: String = "",
    val partnerExpectations: String = "",
    val aboutSelf: String = ""
) {
    fun toPlainSummaryText(): String = buildString {
        appendLine(invocationText.ifBlank { "॥ श्री गणेशाय नमः ॥" })
        appendLine(headerTitle.ifBlank { "BIO DATA" })
        if (fullName.isNotBlank()) appendLine("Name  $fullName")
        if (gender.isNotBlank()) appendLine("Gender  $gender")
        if (dateOfBirth.isNotBlank()) appendLine("Date of Birth  $dateOfBirth")
        if (height.isNotBlank()) appendLine("Height  $height")
        if (weight.isNotBlank()) appendLine("Weight  $weight")
        if (complexion.isNotBlank()) appendLine("Complexion  $complexion")
        if (rashi.isNotBlank()) appendLine("Rashi  $rashi")
        if (nakshatra.isNotBlank()) appendLine("Nakshatra  $nakshatra")
        if (religion.isNotBlank()) appendLine("Religion  $religion")
        if (caste.isNotBlank()) appendLine("Caste  $caste")
        if (nationality.isNotBlank()) appendLine("Nationality  $nationality")
        fun combineGotraPlace(gotra: String, place: String): String = when {
            gotra.isNotBlank() && place.isNotBlank() -> "$gotra  ($place)"
            gotra.isNotBlank() -> gotra
            place.isNotBlank() -> place
            else -> ""
        }
        if (gotraSelf.isNotBlank()) appendLine("Self Gotra  $gotraSelf")
        val motherG = combineGotraPlace(gotraMaternal, gotraMaternalPlace)
        if (motherG.isNotBlank()) appendLine("Mother Gotra  $motherG")
        val dadiG = combineGotraPlace(gotraDadi, gotraDadiPlace)
        if (dadiG.isNotBlank()) appendLine("Dadi Gotra  $dadiG")
        val naniG = combineGotraPlace(gotraNani, gotraNaniPlace)
        if (naniG.isNotBlank()) appendLine("Nani Gotra  $naniG")
        if (rishiGotra.isNotBlank()) appendLine("Rishi Gotra  $rishiGotra")
        if (highestEducation.isNotBlank()) appendLine("Education  $highestEducation")
        if (occupationPost.isNotBlank()) appendLine("Occupation  $occupationPost")
        if (fatherName.isNotBlank()) appendLine("Father Name  $fatherName")
        if (fatherContactNumber.isNotBlank()) appendLine("Father Mobile  $fatherContactNumber")
        if (motherName.isNotBlank()) appendLine("Mother Name  $motherName")
        if (motherContactNumber.isNotBlank()) appendLine("Mother Mobile  $motherContactNumber")
        if (contactNumber.isNotBlank()) appendLine("Contact  $contactNumber")
        if (whatsappNumber.isNotBlank()) appendLine("WhatsApp  $whatsappNumber")
        if (residentialAddress.isNotBlank()) appendLine("Address  $residentialAddress")
    }.trim()
}

object SampleData {
    fun sampleResume(language: AppLanguage = AppLanguage.ENGLISH): ResumeData {
        return if (language == AppLanguage.HINDI) {
            ResumeData(
                language = AppLanguage.HINDI,
                template = ResumeTemplate.BLUE_NAVY_SIDEBAR,
                fullName = "मयंक शर्मा",
                targetPost = "सीनियर सॉफ्टवेयर डेवलपर",
                email = "mayank.sharma@example.com",
                phone = "+91 98765 43210",
                city = "जयपुर",
                state = "राजस्थान",
                linkedInUrl = "linkedin.com/in/mayanksharma",
                portfolioUrl = "",
                careerObjective = "6+ वर्षों के अनुभव के साथ एक परिणाम-उन्मुख सॉफ्टवेयर इंजीनियर, जो स्केलेबल मोबाइल और वेब एप्लिकेशन निर्माण तथा टीम नेतृत्व में दक्ष है।",
                experiences = listOf(
                    WorkExperience(
                        jobTitle = "सीनियर सॉफ्टवेयर इंजीनियर",
                        company = "टेकइनोवेट सॉल्यूशंस प्रा. लि.",
                        duration = "2023 – वर्तमान",
                        location = "जयपुर",
                        highlights = "500K+ सक्रिय उपयोगकर्ताओं के लिए एंड्रॉइड व वेब प्लेटफॉर्म का विकास किया।\nऐप परफॉर्मेंस को 38% बेहतर बनाया और टीम के 6 सदस्यों का मार्गदर्शन किया।"
                    ),
                    WorkExperience(
                        jobTitle = "सॉफ्टवेयर डेवलपर",
                        company = "डिजिटल क्राफ्ट स्टूडियो",
                        duration = "2020 – 2023",
                        location = "नोएडा",
                        highlights = "क्लाइंट पोर्टल और ई-कॉमर्स एप्लिकेशन का फुल-स्टैक निर्माण किया।\nऑटोमेटेड टेस्टिंग एवं तेज़ डिप्लॉयमेंट पाइपलाइन स्थापित की।"
                    )
                ),
                educations = listOf(
                    EducationItem(
                        degree = "बी.टेक (कंप्यूटर साइंस)",
                        institution = "मालवीय राष्ट्रीय प्रौद्योगिकी संस्थान (MNIT), जयपुर",
                        year = "2020",
                        score = "8.7 CGPA"
                    ),
                    EducationItem(
                        degree = "सीनियर सेकेंडरी (12वीं कक्षा)",
                        institution = "सेंट जेवियर्स सीनियर सेकेंडरी स्कूल",
                        year = "2016",
                        score = "93.4%"
                    )
                ),
                skills = listOf("Kotlin", "Jetpack Compose", "Web Development", "UI/UX Design", "Project Management", "SQL"),
                projectsAndCerts = listOf(
                    ProjectCertItem(
                        title = "एज्युटेक लर्निंग पोर्टल",
                        subtitle = "मुख्य डेवलपर, 2024",
                        details = "ऑफलाइन वीडियो व लाइव क्विज़ सपोर्ट के साथ छात्र प्रबंधन प्रणाली का निर्माण।"
                    )
                ),
                achievements = "सर्वश्रेष्ठ इनोवेशन अवॉर्ड 2024\nराष्ट्रीय कोडिंग प्रतियोगिता में प्रथम स्थान",
                languagesKnown = "हिन्दी (मातृभाषा), अंग्रेजी (प्रवाहपूर्ण)",
                hobbies = "तकनीकी लेखन, शतरंज, शास्त्रीय संगीत",
                references = "अनुरोध पर उपलब्ध",
                declaration = "मैं एतद्द्वारा घोषणा करता हूँ कि ऊपर दी गई सभी जानकारी मेरी सर्वोत्तम जानकारी और विश्वास के अनुसार सत्य है।"
            )
        } else {
            ResumeData(
                language = AppLanguage.ENGLISH,
                template = ResumeTemplate.BLUE_NAVY_SIDEBAR,
                fullName = "Mayank Sharma",
                targetPost = "Senior Software Engineer",
                email = "mayank.sharma@example.com",
                phone = "+91 98765 43210",
                city = "Jaipur",
                state = "Rajasthan",
                linkedInUrl = "linkedin.com/in/mayanksharma",
                portfolioUrl = "",
                careerObjective = "Results-driven software engineer and product designer with 5+ years of experience building scalable Android, web, and enterprise applications. Proven track record in system architecture, UI/UX craftsmanship, and cross-functional delivery.",
                experiences = listOf(
                    WorkExperience(
                        jobTitle = "Senior Application Developer",
                        company = "TechInnovate Solutions Pvt. Ltd.",
                        duration = "2023 – Present",
                        location = "Jaipur, RJ",
                        highlights = "Led mobile and web architecture serving 500K+ monthly active users with 99.9% crash-free sessions.\nReduced app startup latency by 38% and mentored a team of 6 engineers."
                    ),
                    WorkExperience(
                        jobTitle = "Software Engineer",
                        company = "Digital Craft Systems",
                        duration = "2020 – 2023",
                        location = "Noida, UP",
                        highlights = "Delivered responsive enterprise dashboards and automated A4 PDF reporting pipelines.\nPartnered with product stakeholders to increase customer retention by 24%."
                    )
                ),
                educations = listOf(
                    EducationItem(
                        degree = "B.Tech in Computer Science",
                        institution = "Malaviya National Institute of Technology (MNIT), Jaipur",
                        year = "2020",
                        score = "8.7 CGPA"
                    ),
                    EducationItem(
                        degree = "Senior Secondary (Class XII - CBSE)",
                        institution = "St. Xavier's Senior Secondary School",
                        year = "2016",
                        score = "93.4%"
                    )
                ),
                skills = listOf("Kotlin", "Jetpack Compose", "UI/UX Architecture", "Full-Stack Web", "REST APIs", "SQL"),
                projectsAndCerts = listOf(
                    ProjectCertItem(
                        title = "Enterprise Document & Workflow Suite",
                        subtitle = "Lead Architect, 2024",
                        details = "Designed and deployed an A4 document automation engine with multilingual rendering."
                    ),
                    ProjectCertItem(
                        title = "Google Associate Android Developer",
                        subtitle = "Certified, 2022",
                        details = "Verified expertise in modern Android architecture and Jetpack components."
                    )
                ),
                achievements = "Employee of the Year 2024 for Architecture Excellence\nFirst Prize in National Mobile App Hackathon",
                languagesKnown = "English (Fluent), Hindi (Native)",
                hobbies = "Architectural Photography, Chess, Classical Music",
                references = "Available upon request",
                declaration = "I hereby declare that all the information furnished above is true and accurate to the best of my knowledge and belief."
            )
        }
    }

    fun sampleBiodata(mode: BiodataLanguageMode): BiodataData {
        return if (mode == BiodataLanguageMode.HINDI) {
            BiodataData(
                languageMode = BiodataLanguageMode.HINDI,
                frameStyle = BiodataFrameStyle.RED_ROYAL_MAROON,
                invocationText = "॥ श्री गणेशाय नमः ॥",
                headerTitle = "विवाह बायोडाटा",
                fullName = "मयंक शर्मा",
                gender = "पुरुष",
                dateOfBirth = "14 अगस्त 1997",
                timeOfBirth = "प्रातः 07:35 बजे",
                placeOfBirth = "जयपुर, राजस्थान",
                age = "29 वर्ष",
                height = "5 फीट 10 इंच",
                weight = "70 किग्रा",
                complexion = "गेहुँआ-गोरा",
                bloodGroup = "B+",
                nationality = "भारतीय",
                manglikStatus = "अमांगलिक",
                gotraSelf = "भारद्वाज",
                gotraMaternal = "कौशिक",
                gotraDadi = "वशिष्ठ",
                gotraNani = "कश्यप",
                rishiGotra = "भारद्वाज",
                rashi = "धनु",
                nakshatra = "पूर्वाषाढ़ा",
                religion = "हिन्दू",
                caste = "ब्राह्मण (गौड़)",
                maritalStatus = "अविवाहित",
                diet = "शुद्ध शाकाहारी",
                habits = "व्यसन मुक्त",
                highestEducation = "बी.टेक (कंप्यूटर साइंस)",
                additionalQualification = "एम.बी.ए.",
                occupationPost = "सीनियर प्रोजेक्ट मैनेजर",
                companyOrDept = "इंफोसिस लिमिटेड",
                workCity = "जयपुर",
                annualIncome = "₹ 18,50,000 प्रति वर्ष",
                fatherName = "श्री राजेश कुमार शर्मा",
                fatherOccupation = "राजपत्रित अधिकारी (शिक्षा विभाग)",
                fatherContactNumber = "+91 94140 12345",
                motherName = "श्रीमती सुनीता शर्मा",
                motherOccupation = "गृहिणी",
                motherContactNumber = "+91 94140 54321",
                brothersInfo = "1 छोटा भाई (अविवाहित, सी.ए. अध्ययनरत)",
                sistersInfo = "1 बड़ी बहन (विवाहित, जयपुर)",
                grandparentsInfo = "स्व. पं. रामेश्वर प्रसाद शर्मा",
                maternalUncleInfo = "श्री दिनेश कौशिक (कोटा)",
                familyType = "संयुक्त परिवार",
                familyValues = "सुसंस्कृत",
                contactNumber = "+91 98765 43210",
                whatsappNumber = "+91 98765 43210",
                alternateNumber = "+91 94140 12345",
                email = "sharma.family@example.com",
                residentialAddress = "42, वैशाली नगर, जयपुर, राजस्थान - 302021",
                nativePlace = "सीकर, राजस्थान",
                partnerExpectations = "सुशिक्षित, सुसंस्कृत, परिवार के मूल्यों का सम्मान करने वाली जीवनसाथी।",
                aboutSelf = "सकारात्मक सोच, परिवार प्रिय, संगीत व भ्रमण में रुचि रखने वाला।"
            )
        } else {
            val isBi = mode == BiodataLanguageMode.BILINGUAL
            BiodataData(
                languageMode = mode,
                frameStyle = BiodataFrameStyle.RED_ROYAL_MAROON,
                invocationText = "॥ श्री गणेशाय नमः ॥",
                headerTitle = if (isBi) "BIO DATA  |  विवाह परिचय" else "BIO DATA",
                fullName = "Mayank Sharma",
                gender = if (isBi) "Male (पुरुष)" else "Male",
                dateOfBirth = "14 August 1997",
                timeOfBirth = "07:35 AM",
                placeOfBirth = "Jaipur, Rajasthan",
                age = "29 Years",
                height = "5 ft 10 in",
                weight = "70 kg",
                complexion = if (isBi) "Fair (गोरा)" else "Fair",
                bloodGroup = "B+",
                nationality = if (isBi) "Indian (भारतीय)" else "Indian",
                manglikStatus = if (isBi) "Non-Manglik (अमांगलिक)" else "Non-Manglik",
                gotraSelf = if (isBi) "Bhardwaj (भारद्वाज)" else "Bhardwaj",
                gotraMaternal = if (isBi) "Kaushik (कौशिक)" else "Kaushik",
                gotraDadi = if (isBi) "Vashistha (वशिष्ठ)" else "Vashistha",
                gotraNani = if (isBi) "Kashyap (कश्यप)" else "Kashyap",
                rishiGotra = if (isBi) "Bhardwaj (भारद्वाज)" else "Bhardwaj",
                rashi = if (isBi) "Dhanu (Sagittarius) (धनु)" else "Dhanu (Sagittarius)",
                nakshatra = if (isBi) "Purva Ashadha (पूर्वाषाढ़ा)" else "Purva Ashadha",
                religion = if (isBi) "Hindu (हिन्दू)" else "Hindu",
                caste = "Brahmin (Gaur)",
                maritalStatus = if (isBi) "Unmarried (अविवाहित)" else "Unmarried",
                diet = if (isBi) "Pure Vegetarian (शुद्ध शाकाहारी)" else "Pure Vegetarian",
                habits = if (isBi) "Non-Smoker, Teetotaler (व्यसन मुक्त)" else "Non-Smoker, Teetotaler",
                highestEducation = "B.Tech (Computer Science)",
                additionalQualification = "MBA",
                occupationPost = "Senior Project Manager",
                companyOrDept = "Infosys Limited",
                workCity = "Jaipur",
                annualIncome = "INR 18.5 Lakhs Per Annum",
                fatherName = "Shri Rajesh Kumar Sharma",
                fatherOccupation = "Gazetted Officer, State Education Dept.",
                fatherContactNumber = "+91 94140 12345",
                motherName = "Smt. Sunita Sharma",
                motherOccupation = "Homemaker",
                motherContactNumber = "+91 94140 54321",
                brothersInfo = "1 Younger Brother (Unmarried, Pursuing CA)",
                sistersInfo = "1 Elder Sister (Married, Well-settled in Jaipur)",
                grandparentsInfo = "Late Pt. Rameshwar Prasad Sharma",
                maternalUncleInfo = "Shri Dinesh Kaushik (Kota)",
                familyType = if (isBi) "Joint Family (संयुक्त परिवार)" else "Joint Family",
                familyValues = if (isBi) "Well-Cultured (सुसंस्कृत)" else "Well-Cultured",
                contactNumber = "+91 98765 43210",
                whatsappNumber = "+91 98765 43210",
                alternateNumber = "+91 94140 12345",
                email = "sharma.family@example.com",
                residentialAddress = "42, Vaishali Nagar, Jaipur, Rajasthan - 302021",
                nativePlace = "Sikar, Rajasthan",
                partnerExpectations = "Seeking a well-educated, caring, and family-oriented life partner who values mutual respect.",
                aboutSelf = "Warm, grounded, and family-oriented individual who enjoys travel, reading, and music."
            )
        }
    }
}
