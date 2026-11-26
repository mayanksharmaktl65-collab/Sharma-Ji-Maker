package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PreferencesStore
import com.example.model.AppLanguage
import com.example.model.BiodataData
import com.example.model.BiodataLanguageMode
import com.example.model.DocumentFormattingUtils
import com.example.model.DocumentTextStyle
import com.example.model.EducationItem
import com.example.model.ProjectCertItem
import com.example.model.ResumeData
import com.example.model.SampleData
import com.example.model.WorkExperience
import com.example.pdf.A4PdfGenerator
import com.example.pdf.A4PrintHelper
import com.example.pdf.PdfExportResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class MakerUiState(
    val isDarkMode: Boolean = false,
    val appLanguage: AppLanguage = AppLanguage.ENGLISH,
    val resumeData: ResumeData = SampleData.sampleResume(AppLanguage.ENGLISH),
    val biodataData: BiodataData = SampleData.sampleBiodata(BiodataLanguageMode.BILINGUAL),
    val canUndoResume: Boolean = false,
    val canRedoResume: Boolean = false,
    val canUndoBiodata: Boolean = false,
    val canRedoBiodata: Boolean = false,
    val isExportingPdf: Boolean = false,
    val lastPdfResult: PdfExportResult? = null,
    val userMessage: String? = null
)

class MakerViewModel(application: Application) : AndroidViewModel(application) {
    private val store = PreferencesStore(application.applicationContext)

    private val _uiState = MutableStateFlow(MakerUiState())
    val uiState: StateFlow<MakerUiState> = _uiState.asStateFlow()

    private val resumeUndoStack = ArrayDeque<ResumeData>()
    private val resumeRedoStack = ArrayDeque<ResumeData>()
    private val biodataUndoStack = ArrayDeque<BiodataData>()
    private val biodataRedoStack = ArrayDeque<BiodataData>()
    private val maxHistory = 30

    init {
        viewModelScope.launch {
            val saved = store.settingsFlow.first()
            _uiState.update {
                it.copy(
                    isDarkMode = saved.isDarkMode,
                    appLanguage = saved.appLanguage,
                    resumeData = saved.resumeData,
                    biodataData = saved.biodataData
                )
            }
        }
    }

    fun toggleDarkMode() {
        val next = !_uiState.value.isDarkMode
        _uiState.update { it.copy(isDarkMode = next) }
        viewModelScope.launch { store.setDarkMode(next) }
    }

    fun toggleAppLanguage() {
        val next = if (_uiState.value.appLanguage == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
        _uiState.update { it.copy(appLanguage = next) }
        viewModelScope.launch { store.setAppLanguage(next) }
    }

    fun updateResume(transform: (ResumeData) -> ResumeData) {
        val prev = _uiState.value.resumeData
        val updated = transform(prev)
        if (updated == prev) return
        if (resumeUndoStack.size >= maxHistory) resumeUndoStack.removeFirst()
        resumeUndoStack.addLast(prev)
        resumeRedoStack.clear()
        _uiState.update {
            it.copy(
                resumeData = updated,
                canUndoResume = resumeUndoStack.isNotEmpty(),
                canRedoResume = false
            )
        }
        viewModelScope.launch { store.saveResume(updated) }
    }

    fun undoResume() {
        if (resumeUndoStack.isEmpty()) return
        val current = _uiState.value.resumeData
        val restored = resumeUndoStack.removeLast()
        resumeRedoStack.addLast(current)
        _uiState.update {
            it.copy(
                resumeData = restored,
                canUndoResume = resumeUndoStack.isNotEmpty(),
                canRedoResume = resumeRedoStack.isNotEmpty()
            )
        }
        viewModelScope.launch { store.saveResume(restored) }
    }

    fun redoResume() {
        if (resumeRedoStack.isEmpty()) return
        val current = _uiState.value.resumeData
        val restored = resumeRedoStack.removeLast()
        resumeUndoStack.addLast(current)
        _uiState.update {
            it.copy(
                resumeData = restored,
                canUndoResume = resumeUndoStack.isNotEmpty(),
                canRedoResume = resumeRedoStack.isNotEmpty()
            )
        }
        viewModelScope.launch { store.saveResume(restored) }
    }

    fun clearResumeFormatting() {
        updateResume { it.copy(textStyle = DocumentTextStyle()) }
    }

    fun updateBiodata(transform: (BiodataData) -> BiodataData) {
        val prev = _uiState.value.biodataData
        val updated = transform(prev)
        if (updated == prev) return
        if (biodataUndoStack.size >= maxHistory) biodataUndoStack.removeFirst()
        biodataUndoStack.addLast(prev)
        biodataRedoStack.clear()
        _uiState.update {
            it.copy(
                biodataData = updated,
                canUndoBiodata = biodataUndoStack.isNotEmpty(),
                canRedoBiodata = false
            )
        }
        viewModelScope.launch { store.saveBiodata(updated) }
    }

    fun undoBiodata() {
        if (biodataUndoStack.isEmpty()) return
        val current = _uiState.value.biodataData
        val restored = biodataUndoStack.removeLast()
        biodataRedoStack.addLast(current)
        _uiState.update {
            it.copy(
                biodataData = restored,
                canUndoBiodata = biodataUndoStack.isNotEmpty(),
                canRedoBiodata = biodataRedoStack.isNotEmpty()
            )
        }
        viewModelScope.launch { store.saveBiodata(restored) }
    }

    fun redoBiodata() {
        if (biodataRedoStack.isEmpty()) return
        val current = _uiState.value.biodataData
        val restored = biodataRedoStack.removeLast()
        biodataUndoStack.addLast(current)
        _uiState.update {
            it.copy(
                biodataData = restored,
                canUndoBiodata = biodataUndoStack.isNotEmpty(),
                canRedoBiodata = biodataRedoStack.isNotEmpty()
            )
        }
        viewModelScope.launch { store.saveBiodata(restored) }
    }

    fun clearBiodataFormatting() {
        updateBiodata { it.copy(textStyle = DocumentTextStyle()) }
    }

    fun setResumePhotoFromPicker(uri: Uri?) {
        if (uri == null) return
        viewModelScope.launch {
            val localUri = copyPickedPhotoToInternal(uri, "resume_photo.jpg")
            if (localUri != null) {
                updateResume { it.copy(photoUri = localUri) }
            }
        }
    }

    fun setBiodataPhotoFromPicker(uri: Uri?) {
        if (uri == null) return
        viewModelScope.launch {
            val localUri = copyPickedPhotoToInternal(uri, "biodata_photo.jpg")
            if (localUri != null) {
                updateBiodata { it.copy(photoUri = localUri) }
            }
        }
    }

    private suspend fun copyPickedPhotoToInternal(sourceUri: Uri, fileName: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val ctx = getApplication<Application>()
            val dir = File(ctx.filesDir, "photos").apply { mkdirs() }
            val dest = File(dir, "${System.currentTimeMillis()}_$fileName")
            ctx.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            }
            Uri.fromFile(dest).toString()
        }.getOrNull()
    }

    fun addWorkExperience() {
        updateResume { it.copy(experiences = it.experiences + WorkExperience()) }
    }

    fun updateWorkExperience(id: String, transform: (WorkExperience) -> WorkExperience) {
        updateResume { r -> r.copy(experiences = r.experiences.map { if (it.id == id) transform(it) else it }) }
    }

    fun moveWorkExperience(index: Int, delta: Int) {
        updateResume { r -> r.copy(experiences = DocumentFormattingUtils.moveItem(r.experiences, index, delta)) }
    }

    fun removeWorkExperience(id: String) {
        updateResume { r -> r.copy(experiences = r.experiences.filterNot { it.id == id }) }
    }

    fun addEducation() {
        updateResume { it.copy(educations = it.educations + EducationItem()) }
    }

    fun updateEducation(id: String, transform: (EducationItem) -> EducationItem) {
        updateResume { r -> r.copy(educations = r.educations.map { if (it.id == id) transform(it) else it }) }
    }

    fun moveEducation(index: Int, delta: Int) {
        updateResume { r -> r.copy(educations = DocumentFormattingUtils.moveItem(r.educations, index, delta)) }
    }

    fun removeEducation(id: String) {
        updateResume { r -> r.copy(educations = r.educations.filterNot { it.id == id }) }
    }

    fun addProjectCert() {
        updateResume { it.copy(projectsAndCerts = it.projectsAndCerts + ProjectCertItem()) }
    }

    fun updateProjectCert(id: String, transform: (ProjectCertItem) -> ProjectCertItem) {
        updateResume { r -> r.copy(projectsAndCerts = r.projectsAndCerts.map { if (it.id == id) transform(it) else it }) }
    }

    fun moveProjectCert(index: Int, delta: Int) {
        updateResume { r -> r.copy(projectsAndCerts = DocumentFormattingUtils.moveItem(r.projectsAndCerts, index, delta)) }
    }

    fun removeProjectCert(id: String) {
        updateResume { r -> r.copy(projectsAndCerts = r.projectsAndCerts.filterNot { it.id == id }) }
    }

    fun addSkill(skill: String) {
        val trimmed = skill.trim()
        if (trimmed.isBlank()) return
        updateResume { r ->
            if (r.skills.any { it.equals(trimmed, ignoreCase = true) }) r
            else r.copy(skills = r.skills + trimmed)
        }
    }

    fun removeSkill(skill: String) {
        updateResume { r -> r.copy(skills = r.skills - skill) }
    }

    fun fillSampleResume(lang: AppLanguage) {
        val current = _uiState.value.resumeData
        val sample = SampleData.sampleResume(lang).copy(
            photoUri = current.photoUri,
            template = current.template,
            textStyle = current.textStyle
        )
        updateResume { sample }
    }

    fun clearResume() {
        updateResume {
            ResumeData(
                template = it.template,
                language = it.language,
                textStyle = it.textStyle,
                declaration = if (it.language == AppLanguage.HINDI)
                    "मैं एतद्द्वारा घोषणा करता हूँ कि ऊपर दी गई सभी जानकारी सत्य है।"
                else
                    "I hereby declare that all the information furnished above is true to the best of my knowledge."
            )
        }
    }

    fun fillSampleBiodata(mode: BiodataLanguageMode) {
        val current = _uiState.value.biodataData
        val sample = SampleData.sampleBiodata(mode).copy(
            photoUri = current.photoUri,
            frameStyle = current.frameStyle,
            textStyle = current.textStyle
        )
        updateBiodata { sample }
    }

    fun clearBiodata() {
        updateBiodata {
            BiodataData(
                languageMode = it.languageMode,
                frameStyle = it.frameStyle,
                textStyle = it.textStyle,
                invocationText = "॥ श्री गणेशाय नमः ॥",
                headerTitle = if (it.languageMode == BiodataLanguageMode.HINDI) "विवाह बायोडाटा" else "BIO DATA"
            )
        }
    }

    fun exportResumePdf(onComplete: ((PdfExportResult) -> Unit)? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExportingPdf = true, userMessage = null) }
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    A4PdfGenerator.generateResumePdf(
                        context = getApplication(),
                        resume = _uiState.value.resumeData,
                        saveToDownloads = true
                    )
                }
            }
            result.onSuccess { res ->
                _uiState.update {
                    it.copy(
                        isExportingPdf = false,
                        lastPdfResult = res,
                        userMessage = "A4 Resume PDF downloaded: ${res.savedLocationHint}"
                    )
                }
                onComplete?.invoke(res)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isExportingPdf = false,
                        userMessage = "Could not create PDF: ${err.localizedMessage ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    fun shareResumePdf(onReady: (PdfExportResult) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExportingPdf = true, userMessage = null) }
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    A4PdfGenerator.generateResumePdf(
                        context = getApplication(),
                        resume = _uiState.value.resumeData,
                        saveToDownloads = false
                    )
                }
            }
            result.onSuccess { res ->
                _uiState.update { it.copy(isExportingPdf = false) }
                onReady(res)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isExportingPdf = false,
                        userMessage = "Could not share PDF: ${err.localizedMessage ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    fun exportBiodataPdf(onComplete: ((PdfExportResult) -> Unit)? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExportingPdf = true, userMessage = null) }
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    A4PdfGenerator.generateBiodataPdf(
                        context = getApplication(),
                        b = _uiState.value.biodataData,
                        saveToDownloads = true
                    )
                }
            }
            result.onSuccess { res ->
                _uiState.update {
                    it.copy(
                        isExportingPdf = false,
                        lastPdfResult = res,
                        userMessage = "A4 Biodata PDF downloaded: ${res.savedLocationHint}"
                    )
                }
                onComplete?.invoke(res)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isExportingPdf = false,
                        userMessage = "Could not create PDF: ${err.localizedMessage ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    fun shareBiodataPdf(onReady: (PdfExportResult) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExportingPdf = true, userMessage = null) }
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    A4PdfGenerator.generateBiodataPdf(
                        context = getApplication(),
                        b = _uiState.value.biodataData,
                        saveToDownloads = false
                    )
                }
            }
            result.onSuccess { res ->
                _uiState.update { it.copy(isExportingPdf = false) }
                onReady(res)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isExportingPdf = false,
                        userMessage = "Could not share PDF: ${err.localizedMessage ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    fun printResumeA4(activityContext: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExportingPdf = true) }
            val fileResult = withContext(Dispatchers.IO) {
                runCatching { A4PdfGenerator.generateResumePreviewFile(getApplication(), _uiState.value.resumeData) }
            }
            _uiState.update { it.copy(isExportingPdf = false) }
            fileResult.onSuccess { file ->
                val name = _uiState.value.resumeData.fullName.ifBlank { "Resume" }
                A4PrintHelper.printA4Pdf(activityContext, file, "SharmaJiMaker_CV_$name")
            }.onFailure { err ->
                _uiState.update { it.copy(userMessage = "Print failed: ${err.localizedMessage ?: "Unknown error"}") }
            }
        }
    }

    fun printBiodataA4(activityContext: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExportingPdf = true) }
            val fileResult = withContext(Dispatchers.IO) {
                runCatching { A4PdfGenerator.generateBiodataPreviewFile(getApplication(), _uiState.value.biodataData) }
            }
            _uiState.update { it.copy(isExportingPdf = false) }
            fileResult.onSuccess { file ->
                val name = _uiState.value.biodataData.fullName.ifBlank { "Biodata" }
                A4PrintHelper.printA4Pdf(activityContext, file, "SharmaJiMaker_Biodata_$name")
            }.onFailure { err ->
                _uiState.update { it.copy(userMessage = "Print failed: ${err.localizedMessage ?: "Unknown error"}") }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }
}
