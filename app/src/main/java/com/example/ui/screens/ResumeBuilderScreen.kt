package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Preview
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.ResumeData
import com.example.pdf.PdfExportResult
import com.example.ui.components.CollapsibleFormSection
import com.example.ui.components.DocumentStyleToolbar
import com.example.ui.components.MakerTextField
import com.example.ui.components.PhotoUploadCard
import com.example.ui.components.ResumeA4PreviewSheet
import com.example.ui.components.ResumeTemplateCarousel
import com.example.ui.components.StudioBrandingFooter
import com.example.ui.components.openPdfIntent
import com.example.ui.components.sharePdfIntent
import com.example.ui.viewmodel.MakerViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResumeBuilderScreen(
    resume: ResumeData,
    canUndo: Boolean,
    canRedo: Boolean,
    isExporting: Boolean,
    lastPdfResult: PdfExportResult?,
    viewModel: MakerViewModel
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Edit, 1 = A4 Print Preview
    var skillInput by remember { mutableStateOf("") }
    val isHi = resume.language == AppLanguage.HINDI

    fun copyResumeText() {
        val text = resume.toPlainSummaryText()
        if (text.isNotBlank()) {
            clipboard.setText(AnnotatedString(text))
            Toast.makeText(
                context,
                if (isHi) "रिज्यूम टेक्स्ट कॉपी हो गया" else "Resume text copied to clipboard",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        viewModel.setResumePhotoFromPicker(uri)
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            // Segmented Editor / A4 Print Preview Toggle Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            icon = { Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.testTag("resume_tab_edit")
                        ) {
                            Text(if (isHi) "विवरण भरें" else "Edit CV Details")
                        }
                        SegmentedButton(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            icon = { Icon(Icons.Rounded.Preview, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.testTag("resume_tab_preview")
                        ) {
                            Text(if (isHi) "A4 प्रिंट प्रीव्यू व PDF" else "A4 Print Preview")
                        }
                    }

                    // Quick Action Strip: CV Language + Fill Sample + Clear
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = resume.language == AppLanguage.ENGLISH,
                            onClick = { viewModel.updateResume { it.copy(language = AppLanguage.ENGLISH) } },
                            label = { Text("English CV") },
                            modifier = Modifier.testTag("resume_lang_en")
                        )
                        FilterChip(
                            selected = resume.language == AppLanguage.HINDI,
                            onClick = { viewModel.updateResume { it.copy(language = AppLanguage.HINDI) } },
                            label = { Text("हिन्दी CV") },
                            modifier = Modifier.testTag("resume_lang_hi")
                        )
                        TextButton(
                            onClick = { viewModel.fillSampleResume(resume.language) },
                            modifier = Modifier.testTag("resume_sample_btn")
                        ) {
                            Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isHi) "सैंपल भरें" else "Fill Sample")
                        }
                        TextButton(
                            onClick = { viewModel.clearResume() },
                            modifier = Modifier.testTag("resume_clear_btn")
                        ) {
                            Icon(Icons.Rounded.ClearAll, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isHi) "साफ़ करें" else "Clear")
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Compact Live ATS Readiness Score Strip
                    item {
                        val (atsScore, atsTip) = resume.calculateAtsScore()
                        AtsReadinessBadge(score = atsScore, tip = atsTip, isHindi = isHi)
                    }

                    // Visual Designer CV Template Carousel
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (isHi) "रिज्यूम टेम्पलेट चुनें" else "Select CV Template",
                                style = MaterialTheme.typography.titleSmall
                            )
                            ResumeTemplateCarousel(
                                selectedTemplate = resume.template,
                                isHindi = isHi,
                                onSelect = { tpl -> viewModel.updateResume { it.copy(template = tpl) } }
                            )
                        }
                    }

                    // Microsoft Word-Inspired Formatting Ribbon inside Editor
                    item {
                        DocumentStyleToolbar(
                            style = resume.textStyle,
                            isHindi = isHi,
                            onStyleChange = { updatedStyle ->
                                viewModel.updateResume { it.copy(textStyle = updatedStyle) }
                            },
                            canUndo = canUndo,
                            canRedo = canRedo,
                            onUndo = { viewModel.undoResume() },
                            onRedo = { viewModel.redoResume() },
                            onCopyDocumentText = ::copyResumeText,
                            onClearFormatting = { viewModel.clearResumeFormatting() }
                        )
                    }

                    // Photo Picker
                    item {
                        PhotoUploadCard(
                            photoUri = resume.photoUri,
                            title = if (isHi) "प्रोफाइल फोटो लगाएं" else "Candidate Photo (Optional)",
                            subtitle = if (isHi) "रिज्यूम हेडर के लिए पासपोर्ट फोटो चुनें" else "Add a clean portrait photo for your ATS CV header",
                            onPickPhoto = {
                                photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            onRemovePhoto = { viewModel.updateResume { it.copy(photoUri = null) } },
                            testTag = "resume_photo_picker"
                        )
                    }

                    // Personal Info (Every field separated into its own column)
                    item {
                        CollapsibleFormSection(
                            title = if (isHi) "व्यक्तिगत विवरण" else "Personal Details",
                            subtitle = if (isHi) "नाम, पद, फोन, ईमेल, शहर, राज्य" else "Full name, job title, phone, email, city, state",
                            icon = Icons.Rounded.Person,
                            initiallyExpanded = true
                        ) {
                            MakerTextField(
                                value = resume.fullName,
                                onValueChange = { v -> viewModel.updateResume { it.copy(fullName = v) } },
                                label = if (isHi) "पूरा नाम *" else "Full Name *",
                                testTag = "resume_fullname_input"
                            )
                            MakerTextField(
                                value = resume.targetPost,
                                onValueChange = { v -> viewModel.updateResume { it.copy(targetPost = v) } },
                                label = if (isHi) "नौकरी का पद *" else "Target Job Title *",
                                testTag = "resume_post_input"
                            )
                            MakerTextField(
                                value = resume.phone,
                                onValueChange = { v -> viewModel.updateResume { it.copy(phone = v) } },
                                label = if (isHi) "मोबाइल नंबर *" else "Phone Number *",
                                keyboardType = KeyboardType.Phone
                            )
                            MakerTextField(
                                value = resume.email,
                                onValueChange = { v -> viewModel.updateResume { it.copy(email = v) } },
                                label = if (isHi) "ईमेल आईडी *" else "Email Address *",
                                keyboardType = KeyboardType.Email
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MakerTextField(
                                    value = resume.city,
                                    onValueChange = { v -> viewModel.updateResume { it.copy(city = v) } },
                                    label = if (isHi) "शहर *" else "City *",
                                    modifier = Modifier.weight(1f),
                                    testTag = "resume_city_input"
                                )
                                MakerTextField(
                                    value = resume.state,
                                    onValueChange = { v -> viewModel.updateResume { it.copy(state = v) } },
                                    label = if (isHi) "राज्य *" else "State *",
                                    modifier = Modifier.weight(1f),
                                    testTag = "resume_state_input"
                                )
                            }
                            MakerTextField(
                                value = resume.linkedInUrl,
                                onValueChange = { v -> viewModel.updateResume { it.copy(linkedInUrl = v) } },
                                label = if (isHi) "लिंक्डइन प्रोफाइल" else "LinkedIn URL",
                                testTag = "resume_linkedin_input"
                            )
                            MakerTextField(
                                value = resume.portfolioUrl,
                                onValueChange = { v -> viewModel.updateResume { it.copy(portfolioUrl = v) } },
                                label = if (isHi) "पोर्टफोलियो वेबसाइट" else "Portfolio Website",
                                testTag = "resume_portfolio_input"
                            )
                            MakerTextField(
                                value = resume.careerObjective,
                                onValueChange = { v -> viewModel.updateResume { it.copy(careerObjective = v) } },
                                label = if (isHi) "करियर सारांश *" else "Career Summary *",
                                singleLine = false,
                                minLines = 3
                            )
                        }
                    }

                    // Work Experience
                    item {
                        CollapsibleFormSection(
                            title = if (isHi) "कार्य अनुभव (Work Experience)" else "Work Experience",
                            subtitle = "${resume.experiences.size} " + (if (isHi) "एंट्री" else "entries"),
                            icon = Icons.Rounded.Work,
                            initiallyExpanded = false
                        ) {
                            resume.experiences.forEachIndexed { idx, exp ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = (if (isHi) "अनुभव #" else "Experience #") + (idx + 1),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    onClick = { viewModel.moveWorkExperience(idx, -1) },
                                                    enabled = idx > 0
                                                ) {
                                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move Experience Up", modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(
                                                    onClick = { viewModel.moveWorkExperience(idx, 1) },
                                                    enabled = idx < resume.experiences.lastIndex
                                                ) {
                                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move Experience Down", modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(onClick = { viewModel.removeWorkExperience(exp.id) }) {
                                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Experience")
                                                }
                                            }
                                        }
                                        MakerTextField(
                                            value = exp.jobTitle,
                                            onValueChange = { v -> viewModel.updateWorkExperience(exp.id) { it.copy(jobTitle = v) } },
                                            label = if (isHi) "पद का नाम *" else "Job Title *"
                                        )
                                        MakerTextField(
                                            value = exp.company,
                                            onValueChange = { v -> viewModel.updateWorkExperience(exp.id) { it.copy(company = v) } },
                                            label = if (isHi) "कंपनी *" else "Company *"
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            MakerTextField(
                                                value = exp.duration,
                                                onValueChange = { v -> viewModel.updateWorkExperience(exp.id) { it.copy(duration = v) } },
                                                label = if (isHi) "अवधि *" else "Duration *",
                                                modifier = Modifier.weight(1f)
                                            )
                                            MakerTextField(
                                                value = exp.location,
                                                onValueChange = { v -> viewModel.updateWorkExperience(exp.id) { it.copy(location = v) } },
                                                label = if (isHi) "स्थान" else "Location",
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        MakerTextField(
                                            value = exp.highlights,
                                            onValueChange = { v -> viewModel.updateWorkExperience(exp.id) { it.copy(highlights = v) } },
                                            label = if (isHi) "मुख्य जिम्मेदारियाँ" else "Key Responsibilities",
                                            singleLine = false,
                                            minLines = 2
                                        )
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = { viewModel.addWorkExperience() },
                                modifier = Modifier.fillMaxWidth().testTag("resume_add_exp_btn")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isHi) "नया अनुभव जोड़ें" else "Add Work Experience")
                            }
                        }
                    }

                    // Education
                    item {
                        CollapsibleFormSection(
                            title = if (isHi) "शैक्षणिक योग्यता (Education)" else "Education",
                            subtitle = "${resume.educations.size} " + (if (isHi) "योग्यताएं" else "qualifications"),
                            icon = Icons.Rounded.School,
                            initiallyExpanded = false
                        ) {
                            resume.educations.forEachIndexed { idx, edu ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = (if (isHi) "शिक्षा #" else "Education #") + (idx + 1),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    onClick = { viewModel.moveEducation(idx, -1) },
                                                    enabled = idx > 0
                                                ) {
                                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move Education Up", modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(
                                                    onClick = { viewModel.moveEducation(idx, 1) },
                                                    enabled = idx < resume.educations.lastIndex
                                                ) {
                                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move Education Down", modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(onClick = { viewModel.removeEducation(edu.id) }) {
                                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Education")
                                                }
                                            }
                                        }
                                        MakerTextField(
                                            value = edu.degree,
                                            onValueChange = { v -> viewModel.updateEducation(edu.id) { it.copy(degree = v) } },
                                            label = if (isHi) "डिग्री *" else "Degree *"
                                        )
                                        MakerTextField(
                                            value = edu.institution,
                                            onValueChange = { v -> viewModel.updateEducation(edu.id) { it.copy(institution = v) } },
                                            label = if (isHi) "संस्थान *" else "Institution *"
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            MakerTextField(
                                                value = edu.year,
                                                onValueChange = { v -> viewModel.updateEducation(edu.id) { it.copy(year = v) } },
                                                label = if (isHi) "उत्तीर्ण वर्ष *" else "Passing Year *",
                                                modifier = Modifier.weight(1f)
                                            )
                                            MakerTextField(
                                                value = edu.score,
                                                onValueChange = { v -> viewModel.updateEducation(edu.id) { it.copy(score = v) } },
                                                label = if (isHi) "प्राप्तांक" else "Score",
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = { viewModel.addEducation() },
                                modifier = Modifier.fillMaxWidth().testTag("resume_add_edu_btn")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isHi) "शिक्षा जोड़ें" else "Add Education")
                            }
                        }
                    }

                    // Skills
                    item {
                        CollapsibleFormSection(
                            title = if (isHi) "कौशल (Skills)" else "Core Skills",
                            subtitle = "${resume.skills.size} " + (if (isHi) "कौशल" else "skills added"),
                            icon = Icons.Rounded.Code,
                            initiallyExpanded = false
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MakerTextField(
                                    value = skillInput,
                                    onValueChange = { skillInput = it },
                                    label = if (isHi) "नया कौशल लिखें *" else "Add a Skill *",
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        viewModel.addSkill(skillInput)
                                        skillInput = ""
                                    },
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Add Skill")
                                }
                            }
                            if (resume.skills.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    resume.skills.forEach { sk ->
                                        InputChip(
                                            selected = true,
                                            onClick = { viewModel.removeSkill(sk) },
                                            label = { Text(sk) },
                                            trailingIcon = {
                                                Icon(Icons.Rounded.Close, contentDescription = "Remove $sk", modifier = Modifier.size(16.dp))
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Projects & Certifications
                    item {
                        CollapsibleFormSection(
                            title = if (isHi) "प्रोजेक्ट्स एवं प्रमाणपत्र" else "Projects & Certifications",
                            subtitle = "${resume.projectsAndCerts.size} " + (if (isHi) "आइटम" else "items"),
                            icon = Icons.Rounded.Badge,
                            initiallyExpanded = false
                        ) {
                            resume.projectsAndCerts.forEachIndexed { idx, p ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = (if (isHi) "प्रोजेक्ट #" else "Item #") + (idx + 1),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    onClick = { viewModel.moveProjectCert(idx, -1) },
                                                    enabled = idx > 0
                                                ) {
                                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move Project Up", modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(
                                                    onClick = { viewModel.moveProjectCert(idx, 1) },
                                                    enabled = idx < resume.projectsAndCerts.lastIndex
                                                ) {
                                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move Project Down", modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(onClick = { viewModel.removeProjectCert(p.id) }) {
                                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Project")
                                                }
                                            }
                                        }
                                        MakerTextField(
                                            value = p.title,
                                            onValueChange = { v -> viewModel.updateProjectCert(p.id) { it.copy(title = v) } },
                                            label = if (isHi) "शीर्षक" else "Title"
                                        )
                                        MakerTextField(
                                            value = p.subtitle,
                                            onValueChange = { v -> viewModel.updateProjectCert(p.id) { it.copy(subtitle = v) } },
                                            label = if (isHi) "भूमिका" else "Role"
                                        )
                                        MakerTextField(
                                            value = p.details,
                                            onValueChange = { v -> viewModel.updateProjectCert(p.id) { it.copy(details = v) } },
                                            label = if (isHi) "विवरण" else "Description",
                                            singleLine = false,
                                            minLines = 2
                                        )
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = { viewModel.addProjectCert() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isHi) "नया आइटम जोड़ें" else "Add Project")
                            }
                        }
                    }

                    // Achievements, Languages, Hobbies, References & Declaration
                    item {
                        CollapsibleFormSection(
                            title = if (isHi) "अतिरिक्त विवरण" else "Additional Details",
                            icon = Icons.Rounded.VerifiedUser,
                            initiallyExpanded = false
                        ) {
                            MakerTextField(
                                value = resume.achievements,
                                onValueChange = { v -> viewModel.updateResume { it.copy(achievements = v) } },
                                label = if (isHi) "उपलब्धियां" else "Achievements",
                                singleLine = false,
                                minLines = 2,
                                testTag = "resume_achievements_input"
                            )
                            MakerTextField(
                                value = resume.languagesKnown,
                                onValueChange = { v -> viewModel.updateResume { it.copy(languagesKnown = v) } },
                                label = if (isHi) "ज्ञात भाषाएँ *" else "Languages Known *"
                            )
                            MakerTextField(
                                value = resume.hobbies,
                                onValueChange = { v -> viewModel.updateResume { it.copy(hobbies = v) } },
                                label = if (isHi) "रुचियाँ" else "Hobbies"
                            )
                            MakerTextField(
                                value = resume.references,
                                onValueChange = { v -> viewModel.updateResume { it.copy(references = v) } },
                                label = if (isHi) "संदर्भ" else "References",
                                singleLine = false,
                                minLines = 2,
                                testTag = "resume_references_input"
                            )
                            MakerTextField(
                                value = resume.declaration,
                                onValueChange = { v -> viewModel.updateResume { it.copy(declaration = v) } },
                                label = if (isHi) "घोषणा (Declaration)" else "Declaration Statement",
                                singleLine = false,
                                minLines = 2
                            )
                        }
                    }

                    item {
                        Button(
                            onClick = { selectedTab = 1 },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("resume_goto_preview_btn")
                        ) {
                            Icon(Icons.Rounded.Preview, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isHi) "A4 प्रिंट प्रीव्यू देखें व डाउनलोड करें" else "Open A4 Print Preview & Export", fontWeight = FontWeight.Bold)
                        }
                    }

                    item { StudioBrandingFooter() }
                }
            } else {
                // True WYSIWYG A4 Print Preview, Print & Download Tab
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Instant Visual Template Switcher
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (isHi) "A4 रिज्यूम टेम्पलेट चुनें" else "Select A4 CV Template",
                                style = MaterialTheme.typography.titleSmall
                            )
                            ResumeTemplateCarousel(
                                selectedTemplate = resume.template,
                                isHindi = isHi,
                                onSelect = { tpl -> viewModel.updateResume { it.copy(template = tpl) } }
                            )
                        }
                    }

                    // Microsoft Word-Inspired Formatting Ribbon
                    item {
                        DocumentStyleToolbar(
                            style = resume.textStyle,
                            isHindi = isHi,
                            onStyleChange = { updatedStyle ->
                                viewModel.updateResume { it.copy(textStyle = updatedStyle) }
                            },
                            canUndo = canUndo,
                            canRedo = canRedo,
                            onUndo = { viewModel.undoResume() },
                            onRedo = { viewModel.redoResume() },
                            onCopyDocumentText = ::copyResumeText,
                            onClearFormatting = { viewModel.clearResumeFormatting() }
                        )
                    }

                    // Live ATS Score Badge
                    item {
                        val (atsScore, atsTip) = resume.calculateAtsScore()
                        AtsReadinessBadge(score = atsScore, tip = atsTip, isHindi = isHi)
                    }

                    // Download A4 PDF + Print A4 + Share PDF
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.exportResumePdf() },
                                enabled = !isExporting,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("resume_download_pdf_btn")
                            ) {
                                if (isExporting) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Preparing A4 PDF...")
                                } else {
                                    Icon(Icons.Rounded.Download, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (isHi) "A4 साइज PDF डाउनलोड करें" else "Download A4 Size PDF", fontWeight = FontWeight.Bold)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = { viewModel.printResumeA4(context) },
                                    enabled = !isExporting,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("resume_print_a4_btn")
                                ) {
                                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isHi) "A4 प्रिंट करें" else "Print A4", fontWeight = FontWeight.SemiBold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        viewModel.shareResumePdf { res -> sharePdfIntent(context, res) }
                                    },
                                    enabled = !isExporting,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("resume_share_a4_btn")
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isHi) "शेयर करें" else "Share PDF", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    if (lastPdfResult != null && lastPdfResult.fileName.contains("_CV_")) {
                        item {
                            ExportSuccessBanner(
                                result = lastPdfResult,
                                onOpen = { openPdfIntent(context, lastPdfResult) },
                                onShare = { sharePdfIntent(context, lastPdfResult) }
                            )
                        }
                    }

                    item {
                        ResumeA4PreviewSheet(resume = resume)
                    }

                    item { StudioBrandingFooter() }
                }
            }
        }
    }
}

@Composable
private fun AtsReadinessBadge(
    score: Int,
    tip: String,
    isHindi: Boolean
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("resume_ats_score_badge")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = "ATS Friendly Verified",
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = if (isHindi) "100% ATS-फ्रेंडली सिंगल-कॉलम लेआउट" else "100% ATS-Friendly Linear CV Layout",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = tip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primary
            ) {
                Text(
                    text = "ATS $score%",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun ExportSuccessBanner(
    result: PdfExportResult,
    onOpen: () -> Unit,
    onShare: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "A4 PDF Ready!",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = result.savedLocationHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onOpen,
                    modifier = Modifier.weight(1f).testTag("open_exported_pdf_btn")
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open PDF")
                }
                Button(
                    onClick = onShare,
                    modifier = Modifier.weight(1f).testTag("share_exported_pdf_btn")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share")
                }
            }
        }
    }
}
