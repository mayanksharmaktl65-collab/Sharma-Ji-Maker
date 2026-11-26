package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.BiodataData
import com.example.model.BiodataFrameStyle
import com.example.model.BiodataLanguageMode
import com.example.model.DocumentFontFamily
import com.example.model.DocumentListStyle
import com.example.model.DocumentTextStyle
import com.example.model.EducationItem
import com.example.model.ProjectCertItem
import com.example.model.ResumeData
import com.example.model.ResumeTemplate
import com.example.model.SampleData
import com.example.model.TextAlignMode
import com.example.model.TextCaseMode
import com.example.model.TextColorOption
import com.example.model.TextHighlightOption
import com.example.model.WorkExperience
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.makerDataStore: DataStore<Preferences> by preferencesDataStore(name = "sharma_ji_maker_prefs")

data class StoredSettingsAndDrafts(
    val isDarkMode: Boolean = false,
    val appLanguage: AppLanguage = AppLanguage.ENGLISH,
    val resumeData: ResumeData = SampleData.sampleResume(AppLanguage.ENGLISH),
    val biodataData: BiodataData = SampleData.sampleBiodata(BiodataLanguageMode.ENGLISH)
)

class PreferencesStore(private val context: Context) {
    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val RESUME_JSON = stringPreferencesKey("resume_json")
        val BIODATA_JSON = stringPreferencesKey("biodata_json")
    }

    val settingsFlow: Flow<StoredSettingsAndDrafts> = context.makerDataStore.data.map { prefs ->
        val darkMode = prefs[Keys.DARK_MODE] ?: false
        val lang = prefs[Keys.APP_LANGUAGE]?.let {
            runCatching { AppLanguage.valueOf(it) }.getOrNull()
        } ?: AppLanguage.ENGLISH
        val resume = prefs[Keys.RESUME_JSON]?.let { decodeResume(it) } ?: SampleData.sampleResume(lang)
        val biodata = prefs[Keys.BIODATA_JSON]?.let { decodeBiodata(it) } ?: SampleData.sampleBiodata(BiodataLanguageMode.ENGLISH)
        StoredSettingsAndDrafts(
            isDarkMode = darkMode,
            appLanguage = lang,
            resumeData = resume,
            biodataData = biodata
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.makerDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.makerDataStore.edit { it[Keys.APP_LANGUAGE] = language.name }
    }

    suspend fun saveResume(resume: ResumeData) {
        context.makerDataStore.edit { it[Keys.RESUME_JSON] = encodeResume(resume) }
    }

    suspend fun saveBiodata(biodata: BiodataData) {
        context.makerDataStore.edit { it[Keys.BIODATA_JSON] = encodeBiodata(biodata) }
    }

    private fun encodeTextStyle(s: DocumentTextStyle): JSONObject = JSONObject().apply {
        put("fontFamily", s.fontFamily.name)
        put("fontSizePt", s.fontSizePt.toDouble())
        put("isBold", s.isBold)
        put("isItalic", s.isItalic)
        put("isUnderline", s.isUnderline)
        put("isDoubleUnderline", s.isDoubleUnderline)
        put("isStrikethrough", s.isStrikethrough)
        put("textCase", s.textCase.name)
        put("alignment", s.alignment.name)
        put("textColor", s.textColor.name)
        put("highlightColor", s.highlightColor.name)
        put("lineSpacingMultiplier", s.lineSpacingMultiplier.toDouble())
        put("sectionSpacingPt", s.sectionSpacingPt.toDouble())
        put("indentPt", s.indentPt.toDouble())
        put("listStyle", s.listStyle.name)
    }

    private fun decodeTextStyle(o: JSONObject?): DocumentTextStyle {
        if (o == null) return DocumentTextStyle()
        return DocumentTextStyle(
            fontFamily = runCatching { DocumentFontFamily.valueOf(o.optString("fontFamily")) }.getOrDefault(DocumentFontFamily.MODERN),
            fontSizePt = o.optDouble("fontSizePt", 11.0).toFloat().coerceIn(8.0f, 48.0f),
            isBold = o.optBoolean("isBold", true),
            isItalic = o.optBoolean("isItalic", false),
            isUnderline = o.optBoolean("isUnderline", false),
            isDoubleUnderline = o.optBoolean("isDoubleUnderline", false),
            isStrikethrough = o.optBoolean("isStrikethrough", false),
            textCase = runCatching { TextCaseMode.valueOf(o.optString("textCase")) }.getOrDefault(TextCaseMode.NORMAL),
            alignment = runCatching { TextAlignMode.valueOf(o.optString("alignment")) }.getOrDefault(TextAlignMode.LEFT),
            textColor = runCatching { TextColorOption.valueOf(o.optString("textColor")) }.getOrDefault(TextColorOption.AUTO),
            highlightColor = runCatching { TextHighlightOption.valueOf(o.optString("highlightColor")) }.getOrDefault(TextHighlightOption.NONE),
            lineSpacingMultiplier = o.optDouble("lineSpacingMultiplier", 1.15).toFloat().coerceIn(1.0f, 2.0f),
            sectionSpacingPt = o.optDouble("sectionSpacingPt", 10.0).toFloat().coerceIn(4.0f, 24.0f),
            indentPt = o.optDouble("indentPt", 0.0).toFloat().coerceIn(0.0f, 36.0f),
            listStyle = runCatching { DocumentListStyle.valueOf(o.optString("listStyle")) }.getOrDefault(DocumentListStyle.NONE)
        )
    }

    private fun encodeResume(r: ResumeData): String = JSONObject().apply {
        put("photoUri", r.photoUri ?: "")
        put("template", r.template.name)
        put("language", r.language.name)
        put("textStyle", encodeTextStyle(r.textStyle))
        put("fullName", r.fullName)
        put("targetPost", r.targetPost)
        put("email", r.email)
        put("phone", r.phone)
        put("city", r.city)
        put("state", r.state)
        put("linkedInUrl", r.linkedInUrl)
        put("portfolioUrl", r.portfolioUrl)
        put("careerObjective", r.careerObjective)
        put("achievements", r.achievements)
        put("languagesKnown", r.languagesKnown)
        put("hobbies", r.hobbies)
        put("references", r.references)
        put("declaration", r.declaration)
        put("skills", JSONArray(r.skills))
        put("experiences", JSONArray().apply {
            r.experiences.forEach { e ->
                put(JSONObject().apply {
                    put("id", e.id)
                    put("jobTitle", e.jobTitle)
                    put("company", e.company)
                    put("duration", e.duration)
                    put("location", e.location)
                    put("highlights", e.highlights)
                })
            }
        })
        put("educations", JSONArray().apply {
            r.educations.forEach { ed ->
                put(JSONObject().apply {
                    put("id", ed.id)
                    put("degree", ed.degree)
                    put("institution", ed.institution)
                    put("year", ed.year)
                    put("score", ed.score)
                })
            }
        })
        put("projectsAndCerts", JSONArray().apply {
            r.projectsAndCerts.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("title", p.title)
                    put("subtitle", p.subtitle)
                    put("details", p.details)
                })
            }
        })
    }.toString()

    private fun decodeResume(raw: String): ResumeData? = runCatching {
        val o = JSONObject(raw)
        val skillsArr = o.optJSONArray("skills") ?: JSONArray()
        val skills = List(skillsArr.length()) { idx -> skillsArr.optString(idx) }.filter { it.isNotBlank() }

        val expArr = o.optJSONArray("experiences") ?: JSONArray()
        val exps = List(expArr.length()) { idx ->
            val e = expArr.getJSONObject(idx)
            WorkExperience(
                id = e.optString("id", idx.toString()),
                jobTitle = e.optString("jobTitle"),
                company = e.optString("company"),
                duration = e.optString("duration"),
                location = e.optString("location"),
                highlights = e.optString("highlights")
            )
        }

        val eduArr = o.optJSONArray("educations") ?: JSONArray()
        val edus = List(eduArr.length()) { idx ->
            val e = eduArr.getJSONObject(idx)
            EducationItem(
                id = e.optString("id", idx.toString()),
                degree = e.optString("degree"),
                institution = e.optString("institution"),
                year = e.optString("year"),
                score = e.optString("score")
            )
        }

        val projArr = o.optJSONArray("projectsAndCerts") ?: JSONArray()
        val projs = List(projArr.length()) { idx ->
            val p = projArr.getJSONObject(idx)
            ProjectCertItem(
                id = p.optString("id", idx.toString()),
                title = p.optString("title"),
                subtitle = p.optString("subtitle"),
                details = p.optString("details")
            )
        }

        ResumeData(
            photoUri = o.optString("photoUri").takeIf { it.isNotBlank() },
            template = runCatching { ResumeTemplate.valueOf(o.optString("template")) }.getOrDefault(ResumeTemplate.BLUE_NAVY_SIDEBAR),
            language = runCatching { AppLanguage.valueOf(o.optString("language")) }.getOrDefault(AppLanguage.ENGLISH),
            textStyle = decodeTextStyle(o.optJSONObject("textStyle")),
            fullName = o.optString("fullName"),
            targetPost = o.optString("targetPost"),
            email = o.optString("email"),
            phone = o.optString("phone"),
            city = o.optString("city").ifBlank { o.optString("location") },
            state = o.optString("state"),
            linkedInUrl = o.optString("linkedInUrl").ifBlank { o.optString("portfolioOrLinkedIn") },
            portfolioUrl = o.optString("portfolioUrl"),
            careerObjective = o.optString("careerObjective"),
            experiences = exps,
            educations = edus,
            skills = skills,
            projectsAndCerts = projs,
            achievements = o.optString("achievements"),
            languagesKnown = o.optString("languagesKnown"),
            hobbies = o.optString("hobbies"),
            references = o.optString("references"),
            declaration = o.optString("declaration")
        )
    }.getOrNull()

    private fun encodeBiodata(b: BiodataData): String = JSONObject().apply {
        put("photoUri", b.photoUri ?: "")
        put("languageMode", b.languageMode.name)
        put("frameStyle", b.frameStyle.name)
        put("textStyle", encodeTextStyle(b.textStyle))
        put("invocationText", b.invocationText)
        put("headerTitle", b.headerTitle)
        put("fullName", b.fullName)
        put("gender", b.gender)
        put("dateOfBirth", b.dateOfBirth)
        put("timeOfBirth", b.timeOfBirth)
        put("placeOfBirth", b.placeOfBirth)
        put("age", b.age)
        put("height", b.height)
        put("weight", b.weight)
        put("complexion", b.complexion)
        put("bloodGroup", b.bloodGroup)
        put("nationality", b.nationality)
        put("manglikStatus", b.manglikStatus)
        put("gotraSelf", b.gotraSelf)
        put("gotraMaternal", b.gotraMaternal)
        put("gotraMaternalPlace", b.gotraMaternalPlace)
        put("gotraDadi", b.gotraDadi)
        put("gotraDadiPlace", b.gotraDadiPlace)
        put("gotraNani", b.gotraNani)
        put("gotraNaniPlace", b.gotraNaniPlace)
        put("rishiGotra", b.rishiGotra)
        put("rashi", b.rashi)
        put("nakshatra", b.nakshatra)
        put("religion", b.religion)
        put("caste", b.caste)
        put("maritalStatus", b.maritalStatus)
        put("diet", b.diet)
        put("habits", b.habits)
        put("highestEducation", b.highestEducation)
        put("additionalQualification", b.additionalQualification)
        put("occupationPost", b.occupationPost)
        put("companyOrDept", b.companyOrDept)
        put("workCity", b.workCity)
        put("annualIncome", b.annualIncome)
        put("fatherName", b.fatherName)
        put("fatherOccupation", b.fatherOccupation)
        put("fatherContactNumber", b.fatherContactNumber)
        put("motherName", b.motherName)
        put("motherOccupation", b.motherOccupation)
        put("motherContactNumber", b.motherContactNumber)
        put("brothersInfo", b.brothersInfo)
        put("sistersInfo", b.sistersInfo)
        put("grandparentsInfo", b.grandparentsInfo)
        put("maternalUncleInfo", b.maternalUncleInfo)
        put("familyType", b.familyType)
        put("familyValues", b.familyValues)
        put("contactNumber", b.contactNumber)
        put("whatsappNumber", b.whatsappNumber)
        put("alternateNumber", b.alternateNumber)
        put("email", b.email)
        put("residentialAddress", b.residentialAddress)
        put("nativePlace", b.nativePlace)
        put("partnerExpectations", b.partnerExpectations)
        put("aboutSelf", b.aboutSelf)
    }.toString()

    private fun decodeBiodata(raw: String): BiodataData? = runCatching {
        val o = JSONObject(raw)
        BiodataData(
            photoUri = o.optString("photoUri").takeIf { it.isNotBlank() },
            languageMode = runCatching { BiodataLanguageMode.valueOf(o.optString("languageMode")) }.getOrDefault(BiodataLanguageMode.ENGLISH),
            frameStyle = runCatching { BiodataFrameStyle.valueOf(o.optString("frameStyle")) }.getOrDefault(BiodataFrameStyle.RED_ROYAL_MAROON),
            textStyle = decodeTextStyle(o.optJSONObject("textStyle")),
            invocationText = o.optString("invocationText", "॥ श्री गणेशाय नमः ॥"),
            headerTitle = o.optString("headerTitle", "BIO DATA"),
            fullName = o.optString("fullName"),
            gender = o.optString("gender"),
            dateOfBirth = o.optString("dateOfBirth"),
            timeOfBirth = o.optString("timeOfBirth"),
            placeOfBirth = o.optString("placeOfBirth"),
            age = o.optString("age"),
            height = o.optString("height"),
            weight = o.optString("weight"),
            complexion = o.optString("complexion").ifBlank { o.optString("complexionAndWeight") },
            bloodGroup = o.optString("bloodGroup"),
            nationality = o.optString("nationality"),
            manglikStatus = o.optString("manglikStatus"),
            gotraSelf = o.optString("gotraSelf"),
            gotraMaternal = o.optString("gotraMaternal"),
            gotraMaternalPlace = o.optString("gotraMaternalPlace"),
            gotraDadi = o.optString("gotraDadi"),
            gotraDadiPlace = o.optString("gotraDadiPlace"),
            gotraNani = o.optString("gotraNani"),
            gotraNaniPlace = o.optString("gotraNaniPlace"),
            rishiGotra = o.optString("rishiGotra"),
            rashi = o.optString("rashi").ifBlank { o.optString("rashiNakshatra") },
            nakshatra = o.optString("nakshatra"),
            religion = o.optString("religion").ifBlank { o.optString("religionCaste") },
            caste = o.optString("caste"),
            maritalStatus = o.optString("maritalStatus"),
            diet = o.optString("diet").ifBlank { o.optString("dietAndHabits") },
            habits = o.optString("habits"),
            highestEducation = o.optString("highestEducation"),
            additionalQualification = o.optString("additionalQualification"),
            occupationPost = o.optString("occupationPost"),
            companyOrDept = o.optString("companyOrDept"),
            workCity = o.optString("workCity"),
            annualIncome = o.optString("annualIncome"),
            fatherName = o.optString("fatherName"),
            fatherOccupation = o.optString("fatherOccupation"),
            fatherContactNumber = o.optString("fatherContactNumber"),
            motherName = o.optString("motherName"),
            motherOccupation = o.optString("motherOccupation"),
            motherContactNumber = o.optString("motherContactNumber"),
            brothersInfo = o.optString("brothersInfo"),
            sistersInfo = o.optString("sistersInfo"),
            grandparentsInfo = o.optString("grandparentsInfo").ifBlank { o.optString("grandparentsAndMaternal") },
            maternalUncleInfo = o.optString("maternalUncleInfo"),
            familyType = o.optString("familyType").ifBlank { o.optString("familyTypeAndValues") },
            familyValues = o.optString("familyValues"),
            contactNumber = o.optString("contactNumber"),
            whatsappNumber = o.optString("whatsappNumber"),
            alternateNumber = o.optString("alternateNumber"),
            email = o.optString("email"),
            residentialAddress = o.optString("residentialAddress"),
            nativePlace = o.optString("nativePlace"),
            partnerExpectations = o.optString("partnerExpectations"),
            aboutSelf = o.optString("aboutSelf")
        )
    }.getOrNull()
}
