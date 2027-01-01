package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.data.model.VocabCategory
import com.example.data.model.VocabLevel
import com.example.data.model.VocabWord
import com.example.graphics.PastelWordSvg
import com.example.ui.ExportScope
import com.example.ui.ExportUiState
import com.example.ui.components.GlassVanillaCard
import com.example.ui.components.LevelBadge
import com.example.ui.components.LtrBlock
import com.example.ui.theme.BlushMist
import com.example.ui.theme.BotanicalSage
import com.example.ui.theme.BotanicalSageDeep
import com.example.ui.theme.ChampagneBorder
import com.example.ui.theme.CoralMist
import com.example.ui.theme.DustyRose
import com.example.ui.theme.DustyRoseDeep
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PorcelainWhite
import com.example.ui.theme.SageMist
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.TaupeMuted
import com.example.ui.theme.VanillaCream
import com.example.ui.theme.WarmCocoa
import java.io.File

@Composable
fun ExportPdfScreen(
    state: ExportUiState,
    selectedCount: Int,
    bookmarkedCount: Int,
    previewWord: VocabWord?,
    onScopeChange: (ExportScope) -> Unit,
    onLevelChange: (VocabLevel) -> Unit,
    onCategoryChange: (VocabCategory) -> Unit,
    onCapChange: (Int) -> Unit,
    onToggleSvg: (Boolean) -> Unit,
    onToggleExtraExamples: (Boolean) -> Unit,
    onToggleSynonyms: (Boolean) -> Unit,
    onToggleMorphology: (Boolean) -> Unit,
    onToggleExplanation: (Boolean) -> Unit,
    onGenerateShareable: () -> Unit,
    onSaveToUri: (android.net.Uri) -> Unit,
    onGoSelectWords: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) onSaveToUri(uri)
    }

    fun shareFile(file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری PDF وکتوری"))
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "استودیوی خروجی PDF وکتوری",
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmCocoa
                )
                Text(
                    text = "خروجی واقعی برداری با متن‌های قابل انتخاب فارسی/انگلیسی و تصاویر SVG تیز",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TaupeMuted
                )
            }

            // Scope Selector Card
            item {
                GlassVanillaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "۱. انتخاب محدوده لغات",
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmCocoa
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ExportScope.entries.forEach { scope ->
                                val label = when (scope) {
                                    ExportScope.BOOKMARKED -> "${scope.labelFa} ($bookmarkedCount)"
                                    ExportScope.SELECTED -> "${scope.labelFa} ($selectedCount)"
                                    else -> scope.labelFa
                                }
                                FilterChip(
                                    selected = state.scope == scope,
                                    onClick = { onScopeChange(scope) },
                                    label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BlushMist,
                                        selectedLabelColor = DustyRoseDeep,
                                        containerColor = VanillaCream
                                    )
                                )
                            }
                        }

                        if (state.scope == ExportScope.BY_LEVEL) {
                            Text(
                                text = "سطح مورد نظر:",
                                style = MaterialTheme.typography.labelMedium,
                                color = TaupeMuted
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                VocabLevel.entries.forEach { lvl ->
                                    FilterChip(
                                        selected = state.selectedLevel == lvl,
                                        onClick = { onLevelChange(lvl) },
                                        label = { Text(lvl.shortLabel) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = LavenderMist,
                                            selectedLabelColor = LavenderDeep
                                        )
                                    )
                                }
                            }
                        } else if (state.scope == ExportScope.BY_CATEGORY) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VocabCategory.entries.forEach { cat ->
                                    FilterChip(
                                        selected = state.selectedCategory == cat,
                                        onClick = { onCategoryChange(cat) },
                                        label = { Text(cat.labelFa) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = LavenderMist,
                                            selectedLabelColor = LavenderDeep
                                        )
                                    )
                                }
                            }
                        } else if (state.scope == ExportScope.SELECTED && selectedCount == 0) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = BlushMist
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "هنوز واژه‌ای انتخاب نشده است.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DustyRoseDeep
                                    )
                                    OutlinedButton(
                                        onClick = onGoSelectWords,
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("انتخاب از لیست")
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "حداکثر تعداد کارت در PDF:",
                                style = MaterialTheme.typography.labelMedium,
                                color = TaupeMuted
                            )
                            Text(
                                text = "${state.maxCardsCap} واژه",
                                style = MaterialTheme.typography.labelLarge,
                                color = DustyRoseDeep
                            )
                        }
                        Slider(
                            value = state.maxCardsCap.toFloat(),
                            onValueChange = { onCapChange(it.toInt()) },
                            valueRange = 5f..100f,
                            steps = 18,
                            colors = SliderDefaults.colors(
                                thumbColor = DustyRose,
                                activeTrackColor = DustyRose,
                                inactiveTrackColor = BlushMist
                            )
                        )
                    }
                }
            }

            // Content Toggles Card
            item {
                GlassVanillaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "۲. بخش‌های داخل هر کارت PDF",
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmCocoa
                        )
                        ToggleRow("تصویرسازی وکتوری SVG پاستلی", state.options.includeSvg, onToggleSvg)
                        ToggleRow("سه مثال کاربردی دیگر", state.options.includeExtraExamples, onToggleExtraExamples)
                        ToggleRow("معادل‌های انگلیسی همراه معنی", state.options.includeSynonyms, onToggleSynonyms)
                        ToggleRow("ترمینولوژی و تجزیه اجزای لغت", state.options.includeMorphology, onToggleMorphology)
                        ToggleRow("توضیح فارسی صمیمانه", state.options.includeExplanation, onToggleExplanation)
                    }
                }
            }

            // Live Mini Preview Card
            if (previewWord != null) {
                item {
                    GlassVanillaCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = VanillaCream,
                        borderColor = ChampagneBorder
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "پیش‌نمایش سبک صفحه وانیلی",
                                style = MaterialTheme.typography.labelMedium,
                                color = TaupeMuted
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = PorcelainWhite,
                                border = BorderStroke(1.dp, ChampagneBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        LevelBadge(previewWord.level)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        LtrBlock {
                                            Text(
                                                text = previewWord.word,
                                                fontFamily = PlayfairDisplayFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = WarmCocoa
                                            )
                                        }
                                        Text(
                                            text = previewWord.meanings.joinToString(" • "),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = WarmCocoa
                                        )
                                    }
                                    if (state.options.includeSvg) {
                                        PastelWordSvg(
                                            motif = previewWord.svgMotif,
                                            level = previewWord.level,
                                            seed = 1,
                                            modifier = Modifier.size(64.dp),
                                            wordKey = previewWord.id,
                                            wordText = previewWord.word,
                                            semanticHint = (previewWord.meanings + previewWord.synonyms.map { it.word }).joinToString(" ")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Export Progress / Status / Error
            item {
                AnimatedVisibility(visible = state.isExporting) {
                    GlassVanillaCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = LavenderMist
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "در حال رسم صفحات وکتوری PDF... ${(state.progress * 100).toInt()}٪",
                                style = MaterialTheme.typography.labelLarge,
                                color = LavenderDeep
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { state.progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                color = LavenderDeep,
                                trackColor = PorcelainWhite
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = state.statusMessage != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = SageMist,
                        border = BorderStroke(1.dp, Color(0xFFCAE2D7))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = BotanicalSageDeep)
                            Text(
                                text = state.statusMessage.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = BotanicalSageDeep,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = state.errorMessage != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = CoralMist
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, null, tint = SoftCoral)
                            Text(
                                text = state.errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftCoral
                            )
                        }
                    }
                }
            }

            // Export Actions
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            val name = "vanilvazhe_${state.scope.name.lowercase()}.pdf"
                            createDocLauncher.launch(name)
                        },
                        enabled = !state.isExporting,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DustyRose),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("export_save_pdf_button")
                    ) {
                        Icon(Icons.Rounded.SaveAlt, null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ذخیره فایل PDF وکتوری در گوشی", style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = onGenerateShareable,
                        enabled = !state.isExporting,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.2.dp, LavenderDeep),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("export_prepare_share_button")
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, null, tint = LavenderDeep, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ساخت سریع و آماده‌سازی اشتراک‌گذاری", color = LavenderDeep)
                    }

                    val readyFile = state.lastFile
                    if (readyFile != null && readyFile.exists()) {
                        Button(
                            onClick = { shareFile(readyFile) },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BotanicalSage),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("export_share_now_button")
                        ) {
                            Icon(Icons.Rounded.Share, null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("اشتراک‌گذاری PDF آماده‌شده", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(18.dp)) }
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = WarmCocoa,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PorcelainWhite,
                checkedTrackColor = DustyRose,
                uncheckedThumbColor = TaupeMuted,
                uncheckedTrackColor = VanillaCream
            )
        )
    }
}
