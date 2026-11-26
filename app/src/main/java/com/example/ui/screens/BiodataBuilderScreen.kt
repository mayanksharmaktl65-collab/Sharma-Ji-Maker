package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.ContactPhone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Preview
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TempleHindu
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BiodataData
import com.example.model.BiodataDropdownCatalog
import com.example.model.BiodataLanguageMode
import com.example.model.GotraOption
import com.example.model.VerifiedGotraCatalog
import com.example.pdf.PdfExportResult
import com.example.ui.components.BiodataA4PreviewSheet
import com.example.ui.components.BiodataTemplateCarousel
import com.example.ui.components.CollapsibleFormSection
import com.example.ui.components.DocumentStyleToolbar
import com.example.ui.components.MakerTextField
import com.example.ui.components.PhotoUploadCard
import com.example.ui.components.StudioBrandingFooter
import com.example.ui.components.openPdfIntent
import com.example.ui.components.sharePdfIntent
import com.example.ui.theme.HindiSerifFontFamily
import com.example.ui.viewmodel.MakerViewModel

@Composable
fun BiodataBuilderScreen(
    biodata: BiodataData,
    canUndo: Boolean,
    canRedo: Boolean,
    isExporting: Boolean,
    lastPdfResult: PdfExportResult?,
    viewModel: MakerViewModel
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Edit, 1 = A4 Print Preview

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        viewModel.setBiodataPhotoFromPicker(uri)
    }

    fun lbl(en: String, hi: String): String = when (biodata.languageMode) {
        BiodataLanguageMode.ENGLISH -> en
        BiodataLanguageMode.HINDI -> hi
        BiodataLanguageMode.BILINGUAL -> "$en ($hi)"
    }

    val isHindiUi = biodata.languageMode == BiodataLanguageMode.HINDI

    fun copyBiodataText() {
        val text = biodata.toPlainSummaryText()
        if (text.isNotBlank()) {
            clipboard.setText(AnnotatedString(text))
            Toast.makeText(
                context,
                if (isHindiUi) "बायोडाटा टेक्स्ट कॉपी हो गया" else "Bio Data text copied to clipboard",
                Toast.LENGTH_SHORT
            ).show()
        }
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
            // Top Tabs + Language Mode Switcher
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
                            modifier = Modifier.testTag("biodata_tab_edit")
                        ) {
                            Text(if (isHindiUi) "विवरण भरें" else "Edit Biodata")
                        }
                        SegmentedButton(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            icon = { Icon(Icons.Rounded.Preview, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.testTag("biodata_tab_preview")
                        ) {
                            Text(if (isHindiUi) "A4 प्रिंट प्रीव्यू व PDF" else "A4 Print Preview")
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BiodataLanguageMode.entries.forEach { mode ->
                            FilterChip(
                                selected = biodata.languageMode == mode,
                                onClick = {
                                    viewModel.updateBiodata {
                                        val nextTitle = when (mode) {
                                            BiodataLanguageMode.HINDI -> if (it.headerTitle.contains("BIO", ignoreCase = true)) "विवाह बायोडाटा" else it.headerTitle
                                            BiodataLanguageMode.ENGLISH -> if (it.headerTitle == "विवाह बायोडाटा" || it.headerTitle.contains("|") || it.headerTitle.contains("•")) "BIO DATA" else it.headerTitle
                                            BiodataLanguageMode.BILINGUAL -> "BIO DATA  |  विवाह परिचय"
                                        }
                                        it.copy(languageMode = mode, headerTitle = nextTitle)
                                    }
                                },
                                label = { Text(mode.displayName) },
                                modifier = Modifier.testTag("biodata_lang_${mode.name.lowercase()}")
                            )
                        }
                        TextButton(
                            onClick = { viewModel.fillSampleBiodata(biodata.languageMode) },
                            modifier = Modifier.testTag("biodata_sample_btn")
                        ) {
                            Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isHindiUi) "सैंपल भरें" else "Sample")
                        }
                        TextButton(
                            onClick = { viewModel.clearBiodata() },
                            modifier = Modifier.testTag("biodata_clear_btn")
                        ) {
                            Icon(Icons.Rounded.ClearAll, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isHindiUi) "साफ़ करें" else "Clear")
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
                    // Visual Designer Template Carousel
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = lbl("Select Bio Data Template", "बायोडाटा टेम्पलेट चुनें"),
                                style = MaterialTheme.typography.titleSmall
                            )
                            BiodataTemplateCarousel(
                                selectedStyle = biodata.frameStyle,
                                isHindi = isHindiUi,
                                onSelect = { style -> viewModel.updateBiodata { it.copy(frameStyle = style) } }
                            )
                        }
                    }

                    // Microsoft Word-Inspired Formatting Ribbon inside Editor
                    item {
                        DocumentStyleToolbar(
                            style = biodata.textStyle,
                            isHindi = isHindiUi,
                            onStyleChange = { updatedStyle ->
                                viewModel.updateBiodata { it.copy(textStyle = updatedStyle) }
                            },
                            canUndo = canUndo,
                            canRedo = canRedo,
                            onUndo = { viewModel.undoBiodata() },
                            onRedo = { viewModel.redoBiodata() },
                            onCopyDocumentText = ::copyBiodataText,
                            onClearFormatting = { viewModel.clearBiodataFormatting() }
                        )
                    }

                    // Auspicious Header with Dual Ganesha Preview
                    item {
                        CollapsibleFormSection(
                            title = lbl("Auspicious Header (Ganesha)", "मंगल शीर्षक (श्री गणेशाय नमः)"),
                            subtitle = lbl("Ganesha emblem on both sides + Title", "दोनों ओर गणेश जी की छवि व शीर्षक"),
                            icon = Icons.Rounded.TempleHindu,
                            initiallyExpanded = true
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_ganesh_maroon),
                                        contentDescription = "Ganesha Left",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = biodata.invocationText.ifBlank { "॥ श्री गणेशाय नमः ॥" },
                                            fontFamily = HindiSerifFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = biodata.headerTitle.ifBlank { "BIO DATA" },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    Image(
                                        painter = painterResource(id = R.drawable.img_ganesh_maroon),
                                        contentDescription = "Ganesha Right",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(44.dp)
                                    )
                                }
                            }

                            MakerTextField(
                                value = biodata.invocationText,
                                onValueChange = { v -> viewModel.updateBiodata { it.copy(invocationText = v) } },
                                label = lbl("Top Invocation", "मंगल मंत्र (शीर्ष)")
                            )
                            MakerTextField(
                                value = biodata.headerTitle,
                                onValueChange = { v -> viewModel.updateBiodata { it.copy(headerTitle = v) } },
                                label = lbl("Document Heading (e.g., BIO DATA)", "मुख्य शीर्षक (BIO DATA / विवाह बायोडाटा)")
                            )
                        }
                    }

                    // Candidate Photo Upload
                    item {
                        PhotoUploadCard(
                            photoUri = biodata.photoUri,
                            title = lbl("Candidate Portrait Photo", "प्रत्याशी का फोटो"),
                            subtitle = lbl("Displayed in double-matted gold/classic frame on A4 page", "बायोडाटा के शीर्ष दाईं ओर शाही फ्रेम में दिखेगा"),
                            onPickPhoto = {
                                photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            onRemovePhoto = { viewModel.updateBiodata { it.copy(photoUri = null) } },
                            testTag = "biodata_photo_picker"
                        )
                    }

                    // 1. Personal Details (Every column 100% separated + verified dropdowns)
                    item {
                        CollapsibleFormSection(
                            title = lbl("Personal Details", "व्यक्तिगत विवरण"),
                            subtitle = lbl("Name, Birth, Height, Weight, Gotra, Rashi, Nakshatra", "नाम, जन्म, लंबाई, वजन, गोत्र, राशि, नक्षत्र"),
                            icon = Icons.Rounded.Person,
                            initiallyExpanded = true
                        ) {
                            MakerTextField(
                                value = biodata.fullName,
                                onValueChange = { v -> viewModel.updateBiodata { it.copy(fullName = v) } },
                                label = lbl("Full Name *", "पूरा नाम *"),
                                testTag = "biodata_fullname_input"
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VerifiedDropdownField(
                                    value = biodata.gender,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(gender = v) } },
                                    label = lbl("Gender *", "लिंग *"),
                                    options = BiodataDropdownCatalog.GENDERS,
                                    languageMode = biodata.languageMode,
                                    testTag = "biodata_gender_dropdown",
                                    modifier = Modifier.weight(1f)
                                )
                                MakerTextField(
                                    value = biodata.age,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(age = v) } },
                                    label = lbl("Age *", "आयु *"),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MakerTextField(
                                    value = biodata.dateOfBirth,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(dateOfBirth = v) } },
                                    label = lbl("Date of Birth *", "जन्म तिथि *"),
                                    modifier = Modifier.weight(1f)
                                )
                                MakerTextField(
                                    value = biodata.timeOfBirth,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(timeOfBirth = v) } },
                                    label = lbl("Time of Birth", "जन्म समय"),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            MakerTextField(
                                value = biodata.placeOfBirth,
                                onValueChange = { v -> viewModel.updateBiodata { it.copy(placeOfBirth = v) } },
                                label = lbl("Place of Birth", "जन्म स्थान")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MakerTextField(
                                    value = biodata.height,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(height = v) } },
                                    label = lbl("Height *", "लंबाई *"),
                                    modifier = Modifier.weight(1f)
                                )
                                MakerTextField(
                                    value = biodata.weight,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(weight = v) } },
                                    label = lbl("Weight", "वजन"),
                                    modifier = Modifier.weight(1f),
                                    testTag = "biodata_weight_input"
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VerifiedDropdownField(
                                    value = biodata.complexion,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(complexion = v) } },
                                    label = lbl("Complexion", "रंग"),
                                    options = BiodataDropdownCatalog.COMPLEXIONS,
                                    languageMode = biodata.languageMode,
                                    testTag = "biodata_complexion_dropdown",
                                    modifier = Modifier.weight(1f)
                                )
                                VerifiedDropdownField(
                                    value = biodata.bloodGroup,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(bloodGroup = v) } },
                                    label = lbl("Blood Group", "रक्त समूह"),
                                    options = BiodataDropdownCatalog.BLOOD_GROUPS,
                                    languageMode = biodata.languageMode,
                                    testTag = "biodata_bloodgroup_dropdown",
                                    modifier = Modifier.weight(0.9f)
                                )
                            }
                            VerifiedDropdownField(
                                value = biodata.manglikStatus,
                                onValueChange = { v -> viewModel.updateBiodata { it.copy(manglikStatus = v) } },
                                label = lbl("Manglik Status *", "मांगलिक स्थिति *"),
                                options = BiodataDropdownCatalog.MANGLIK_OPTIONS,
                                languageMode = biodata.languageMode,
                                testTag = "biodata_manglik_dropdown"
                            )
                            // Verified Gotra & Rishi Gotra Dropdown Selectors + User-Typed Place Fields
                            VerifiedDropdownField(
                                value = biodata.gotraSelf,
                                onValueChange = { v -> viewModel.updateBiodata { it.copy(gotraSelf = v) } },
                                label = lbl("Self Gotra *", "स्वयं का गोत्र *"),
                                options = VerifiedGotraCatalog.RISHI_GOTRAS,
                                languageMode = biodata.languageMode,
                                testTag = "biodata_gotra_self_dropdown"
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                VerifiedDropdownField(
                                    value = biodata.gotraMaternal,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(gotraMaternal = v) } },
                                    label = lbl("Mother's Gotra *", "माँ का गोत्र *"),
                                    options = VerifiedGotraCatalog.RISHI_GOTRAS,
                                    languageMode = biodata.languageMode,
                                    testTag = "biodata_gotra_mother_dropdown",
                                    modifier = Modifier.weight(1.35f)
                                )
                                MakerTextField(
                                    value = biodata.gotraMaternalPlace,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(gotraMaternalPlace = v) } },
                                    label = lbl("Place", "स्थान"),
                                    modifier = Modifier.weight(0.95f),
                                    testTag = "biodata_gotra_mother_place"
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                VerifiedDropdownField(
                                    value = biodata.gotraDadi,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(gotraDadi = v) } },
                                    label = lbl("Dadi's Gotra *", "दादी का गोत्र *"),
                                    options = VerifiedGotraCatalog.RISHI_GOTRAS,
                                    languageMode = biodata.languageMode,
                                    testTag = "biodata_gotra_dadi_dropdown",
                                    modifier = Modifier.weight(1.35f)
                                )
                                MakerTextField(
                                    value = biodata.gotraDadiPlace,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(gotraDadiPlace = v) } },
                                    label = lbl("Place", "स्थान"),
                                    modifier = Modifier.weight(0.95f),
                                    testTag = "biodata_gotra_dadi_place"
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                VerifiedDropdownField(
                                    value = biodata.gotraNani,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(gotraNani = v) } },
                                    label = lbl("Nani's Gotra *", "नानी का गोत्र *"),
                                    options = VerifiedGotraCatalog.RISHI_GOTRAS,
                                    languageMode = biodata.languageMode,
                                    testTag = "biodata_gotra_nani_dropdown",
                                    modifier = Modifier.weight(1.35f)
                                )
                                MakerTextField(
                                    value = biodata.gotraNaniPlace,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(gotraNaniPlace = v) } },
                                    label = lbl("Place", "स्थान"),
                                    modifier = Modifier.weight(0.95f),
                                    testTag = "biodata_gotra_nani_place"
                                )
                            }
                            VerifiedDropdownField(
                                value = biodata.rishiGotra,
                                onValueChange = { v -> viewModel.updateBiodata { it.copy(rishiGotra = v) } },
                                label = lbl("Rishi Gotra *", "ऋषि गोत्र *"),
                                options = VerifiedGotraCatalog.RISHI_GOTRAS,
                                languageMode = biodata.languageMode,
                                testTag = "biodata_rishi_gotra_dropdown"
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VerifiedDropdownField(
                                    value = biodata.rashi,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(rashi = v) } },
                                    label = lbl("Rashi", "राशि"),
                                    options = BiodataDropdownCatalog.RASHIS,
                                    languageMode = biodata.languageMode,
                                    testTag = "biodata_rashi_dropdown",
                                    modifier = Modifier.weight(1f)
                                )
                                VerifiedDropdownField(
                                    value = biodata.nakshatra,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(nakshatra = v) } },
                                    label = lbl("Nakshatra", "नक्षत्र"),
                                    options = BiodataDropdownCatalog.NAKSHATRAS,
                                    languageMode = biodata.languageMode,
                                    testTag = "biodata_nakshatra_dropdown",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VerifiedDropdownField(
                                    value = biodata.religion,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(religion = v) } },
                                    label = lbl("Religion *", "धर्म *"),
                                    options = BiodataDropdownCatalog.RELIGIONS,
                                    languageMode = biodata.languageMode,
                                    testTag = "biodata_religion_dropdown",
                                    modifier = Modifier.weight(1f)
                                )
                                MakerTextField(
                                    value = biodata.caste,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(caste = v) } },
                                    label = lbl("Caste *", "जाति *"),
                                    modifier = Modifier.weight(1f),
                                    testTag = "biodata_caste_input"
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VerifiedDropdownField(
                                    value = biodata.nationality,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(nationality = v) } },
                                    label = lbl("Nationality", "राष्ट्रीयता"),
                                    options = BiodataDropdownCatalog.NATIONALITIES,
                                    languageMode = biodata.languageMode,
                                    testTag = "biodata_nationality_input",
                                    modifier = Modifier.weight(1f)
                                )
                                VerifiedDropdownField(
                                    value = biodata.maritalStatus,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(maritalStatus = v) } },
                                    label = lbl("Marital Status *", "वैवाहिक स्थिति *"),
                                    options = BiodataDropdownCatalog.MARITAL_STATUSES,
                                    languageMode = biodata.languageMode,
                                    testTag = "biodata_marital_dropdown",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VerifiedDropdownField(
                                    value = biodata.diet,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(diet = v) } },
                                    label = lbl("Diet", "खान-पान"),
                                    options = BiodataDropdownCatalog.DIETS,
                                    languageMode = biodata.languageMode,
                                    testTag = "biodata_diet_dropdown",
                                    modifier = Modifier.weight(1f)
                                )
                                VerifiedDropdownField(
                                    value = biodata.habits,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(habits = v) } },
                                    label = lbl("Habits", "आदतें"),
                                    options = BiodataDropdownCatalog.HABITS,
                                    languageMode = biodata.languageMode,
                                    testTag = "biodata_habits_dropdown",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 2. Education & Profession
                    item {
                        CollapsibleFormSection(
                            title = lbl("Education & Profession", "शिक्षा एवं करियर"),
                            subtitle = lbl("Qualification, Occupation, Organization, Income", "डिग्री, पद, संस्था, वार्षिक आय"),
                            icon = Icons.Rounded.School,
                            initiallyExpanded = false
                        ) {
                            MakerTextField(
                                value = biodata.highestEducation,
                                onValueChange = { v -> viewModel.updateBiodata { it.copy(highestEducation = v) } },
                                label = lbl("Highest Education *", "उच्चतम शिक्षा *")
                            )
                            MakerTextField(
                                value = biodata.additionalQualification,
                                onValueChange = { v -> viewModel.updateBiodata { it.copy(additionalQualification = v) } },
                                label = lbl("Additional Qualification", "अतिरिक्त योग्यता")
                            )
                            MakerTextField(
                                value = biodata.occupationPost,
                                onValueChange = { v -> viewModel.updateBiodata { it.copy(occupationPost = v) } },
                                label = lbl("Occupation *", "व्यवसाय *")
                            )
                            MakerTextField(
                                value = biodata.companyOrDept,
                                onValueChange = { v -> viewModel.updateBiodata { it.copy(companyOrDept = v) } },
                                label = lbl("Organization", "संस्था")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MakerTextField(
                                    value = biodata.workCity,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(workCity = v) } },
                                    label = lbl("Work City", "कार्यस्थल"),
                                    modifier = Modifier.weight(1f)
                                )
                                MakerTextField(
                                    value = biodata.annualIncome,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(annualIncome = v) } },
                                    label = lbl("Annual Income", "वार्षिक आय"),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 3. Family Details (Father's Mobile & Mother's Mobile + All Split Fields)
                    item {
                        CollapsibleFormSection(
                            title = lbl("Family Details", "पारिवारिक विवरण"),
                            subtitle = lbl("Parents, Parent Mobiles, Siblings, Roots", "माता-पिता, मोबाइल नंबर, भाई-बहन, ननिहाल"),
                            icon = Icons.Rounded.FamilyRestroom,
                            initiallyExpanded = false
                        ) {
                            MakerTextField(
                                value = biodata.fatherName,
                                onValueChange = { v -> viewModel.updateBiodata { it.copy(fatherName = v) } },
                                label = lbl("Father's Name *", "पिता का नाम *")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MakerTextField(
                                    value = biodata.fatherOccupation,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(fatherOccupation = v) } },
                                    label = lbl("Father's Occupation", "पिता का व्यवसाय"),
                                    modifier = Modifier.weight(1f)
                                )
                                MakerTextField(
                                    value = biodata.fatherContactNumber,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(fatherContactNumber = v) } },
                                    label = lbl("Father's Mobile *", "पिता का मोबाइल नंबर *"),
                                    keyboardType = KeyboardType.Phone,
                                    modifier = Modifier.weight(1f),
                                    testTag = "biodata_father_mobile_input"
                                )
                            }
                            MakerTextField(
                                value = biodata.motherName,
                                onValueChange = { v -> viewModel.updateBiodata { it.copy(motherName = v) } },
                                label = lbl("Mother's Name *", "माता का नाम *")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MakerTextField(
                                    value = biodata.motherOccupation,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(motherOccupation = v) } },
                                    label = lbl("Mother's Occupation", "माता का व्यवसाय"),
                                    modifier = Modifier.weight(1f)
                                )
                                MakerTextField(
                                    value = biodata.motherContactNumber,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(motherContactNumber = v) } },
                                    label = lbl("Mother's Mobile", "माता का मोबाइल नंबर"),
                                    keyboardType = KeyboardType.Phone,
                                    modifier = Modifier.weight(1f),
                                    testTag = "biodata_mother_mobile_input"
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MakerTextField(
                                    value = biodata.brothersInfo,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(brothersInfo = v) } },
                                    label = lbl("Brothers", "भाई"),
                                    modifier = Modifier.weight(1f)
                                )
                                MakerTextField(
                                    value = biodata.sistersInfo,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(sistersInfo = v) } },
                                    label = lbl("Sisters", "बहनें"),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            MakerTextField(
                                value = biodata.grandparentsInfo,
                                onValueChange = { v -> viewModel.updateBiodata { it.copy(grandparentsInfo = v) } },
                                label = lbl("Grandparents", "दादा-दादी"),
                                testTag = "biodata_grandparents_input"
                            )
                            MakerTextField(
                                value = biodata.maternalUncleInfo,
                                onValueChange = { v -> viewModel.updateBiodata { it.copy(maternalUncleInfo = v) } },
                                label = lbl("Maternal Uncle", "मामा पक्ष"),
                                testTag = "biodata_mama_input"
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VerifiedDropdownField(
                                    value = biodata.familyType,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(familyType = v) } },
                                    label = lbl("Family Type", "परिवार प्रकार"),
                                    options = BiodataDropdownCatalog.FAMILY_TYPES,
                                    languageMode = biodata.languageMode,
                                    testTag = "biodata_family_type_dropdown",
                                    modifier = Modifier.weight(1f)
                                )
                                VerifiedDropdownField(
                                    value = biodata.familyValues,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(familyValues = v) } },
                                    label = lbl("Family Values", "पारिवारिक मूल्य"),
                                    options = BiodataDropdownCatalog.FAMILY_VALUES,
                                    languageMode = biodata.languageMode,
                                    testTag = "biodata_family_values_dropdown",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 4. Contact & Expectations
                    item {
                        CollapsibleFormSection(
                            title = lbl("Contact Details", "संपर्क विवरण"),
                            subtitle = lbl("Phone, WhatsApp, Address, Native Place", "मोबाइल, व्हाट्सएप, पता, मूल निवास"),
                            icon = Icons.Rounded.ContactPhone,
                            initiallyExpanded = false
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MakerTextField(
                                    value = biodata.contactNumber,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(contactNumber = v) } },
                                    label = lbl("Contact Number *", "संपर्क नंबर *"),
                                    keyboardType = KeyboardType.Phone,
                                    modifier = Modifier.weight(1f)
                                )
                                MakerTextField(
                                    value = biodata.whatsappNumber,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(whatsappNumber = v) } },
                                    label = lbl("WhatsApp Number", "व्हाट्सएप नंबर"),
                                    keyboardType = KeyboardType.Phone,
                                    modifier = Modifier.weight(1f),
                                    testTag = "biodata_whatsapp_input"
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MakerTextField(
                                    value = biodata.alternateNumber,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(alternateNumber = v) } },
                                    label = lbl("Alternate Phone", "वैकल्पिक नंबर"),
                                    keyboardType = KeyboardType.Phone,
                                    modifier = Modifier.weight(1f)
                                )
                                MakerTextField(
                                    value = biodata.email,
                                    onValueChange = { v -> viewModel.updateBiodata { it.copy(email = v) } },
                                    label = lbl("Email ID", "ईमेल"),
                                    keyboardType = KeyboardType.Email,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            MakerTextField(
                                value = biodata.residentialAddress,
                                onValueChange = { v -> viewModel.updateBiodata { it.copy(residentialAddress = v) } },
                                label = lbl("Residential Address *", "वर्तमान निवास पता *"),
                                singleLine = false,
                                minLines = 2
                            )
                            MakerTextField(
                                value = biodata.nativePlace,
                                onValueChange = { v -> viewModel.updateBiodata { it.copy(nativePlace = v) } },
                                label = lbl("Native Place", "मूल निवास स्थान")
                            )
                            MakerTextField(
                                value = biodata.aboutSelf,
                                onValueChange = { v -> viewModel.updateBiodata { it.copy(aboutSelf = v) } },
                                label = lbl("About Candidate", "स्वयं के बारे में"),
                                singleLine = false,
                                minLines = 2
                            )
                            MakerTextField(
                                value = biodata.partnerExpectations,
                                onValueChange = { v -> viewModel.updateBiodata { it.copy(partnerExpectations = v) } },
                                label = lbl("Partner Expectations", "जीवनसाथी से अपेक्षाएं"),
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
                                .testTag("biodata_goto_preview_btn")
                        ) {
                            Icon(Icons.Rounded.Preview, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(lbl("Open A4 Print Preview & Export", "A4 प्रिंट प्रीव्यू देखें व डाउनलोड करें"), fontWeight = FontWeight.Bold)
                        }
                    }

                    item { StudioBrandingFooter() }
                }
            } else {
                // True WYSIWYG A4 Print Preview, Print & Export Studio
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Instant Visual Template Switcher right above live A4 Print Preview!
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = lbl("Select Bio Data Template", "बायोडाटा टेम्पलेट चुनें"),
                                style = MaterialTheme.typography.titleSmall
                            )
                            BiodataTemplateCarousel(
                                selectedStyle = biodata.frameStyle,
                                isHindi = isHindiUi,
                                onSelect = { style -> viewModel.updateBiodata { it.copy(frameStyle = style) } }
                            )
                        }
                    }

                    // Microsoft Word-Inspired Formatting Ribbon
                    item {
                        DocumentStyleToolbar(
                            style = biodata.textStyle,
                            isHindi = isHindiUi,
                            onStyleChange = { updatedStyle ->
                                viewModel.updateBiodata { it.copy(textStyle = updatedStyle) }
                            },
                            canUndo = canUndo,
                            canRedo = canRedo,
                            onUndo = { viewModel.undoBiodata() },
                            onRedo = { viewModel.redoBiodata() },
                            onCopyDocumentText = ::copyBiodataText,
                            onClearFormatting = { viewModel.clearBiodataFormatting() }
                        )
                    }

                    // Action Bar: Download A4 PDF + Print A4 + Share PDF
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.exportBiodataPdf() },
                                enabled = !isExporting,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("biodata_download_pdf_btn")
                            ) {
                                if (isExporting) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Preparing A4 PDF...")
                                } else {
                                    Icon(Icons.Rounded.Download, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(lbl("Download A4 PDF", "A4 PDF डाउनलोड करें"), fontWeight = FontWeight.Bold)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = { viewModel.printBiodataA4(context) },
                                    enabled = !isExporting,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("biodata_print_a4_btn")
                                ) {
                                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(lbl("Print A4", "A4 प्रिंट करें"), fontWeight = FontWeight.SemiBold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        viewModel.shareBiodataPdf { res -> sharePdfIntent(context, res) }
                                    },
                                    enabled = !isExporting,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("biodata_share_a4_btn")
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(lbl("Share PDF", "शेयर करें"), fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    if (lastPdfResult != null && lastPdfResult.fileName.contains("_Biodata_")) {
                        item {
                            ExportSuccessBanner(
                                result = lastPdfResult,
                                onOpen = { openPdfIntent(context, lastPdfResult) },
                                onShare = { sharePdfIntent(context, lastPdfResult) }
                            )
                        }
                    }

                    item {
                        BiodataA4PreviewSheet(b = biodata)
                    }

                    item { StudioBrandingFooter() }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VerifiedDropdownField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    options: List<GotraOption>,
    languageMode: BiodataLanguageMode,
    testTag: String,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val filteredOptions = remember(value, options) {
        val q = value.trim()
        val exactMatch = options.any {
            it.en.equals(q, ignoreCase = true) ||
                it.hi.equals(q, ignoreCase = true) ||
                "${it.en} (${it.hi})".equals(q, ignoreCase = true)
        }
        if (exactMatch || q.isEmpty()) {
            options
        } else {
            val matched = options.filter {
                it.en.contains(q, ignoreCase = true) || it.hi.contains(q, ignoreCase = true)
            }
            if (matched.isEmpty()) options else matched
        }
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {
                onValueChange(it)
                expanded = true
            },
            label = { Text(label) },
            placeholder = {
                Text(
                    when (languageMode) {
                        BiodataLanguageMode.HINDI -> "सूची से चुनें या लिखें"
                        BiodataLanguageMode.BILINGUAL -> "Select / सूची से चुनें"
                        BiodataLanguageMode.ENGLISH -> "Select from list or type"
                    }
                )
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryEditable, enabled = true)
                .testTag(testTag)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 280.dp)
        ) {
            filteredOptions.forEach { option ->
                val isSame = option.en.equals(option.hi, ignoreCase = true)
                val formatted = if (isSame) option.en else option.labelFor(languageMode)
                val menuDisplay = when {
                    isSame -> option.en
                    languageMode == BiodataLanguageMode.BILINGUAL -> formatted
                    else -> "${option.en}  •  ${option.hi}"
                }
                DropdownMenuItem(
                    text = {
                        Text(
                            text = menuDisplay,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    onClick = {
                        onValueChange(formatted)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}


