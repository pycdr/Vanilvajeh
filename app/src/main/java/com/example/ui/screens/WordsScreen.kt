package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterListOff
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.VocabCategory
import com.example.data.model.VocabLevel
import com.example.data.model.VocabWord
import com.example.ui.WordsFilterState
import com.example.ui.components.EditorialWordCard
import com.example.ui.theme.BlushMist
import com.example.ui.theme.BotanicalSage
import com.example.ui.theme.ChampagneBorder
import com.example.ui.theme.DustyRose
import com.example.ui.theme.DustyRoseDeep
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.MilkAlmond
import com.example.ui.theme.PorcelainWhite
import com.example.ui.theme.TaupeMuted
import com.example.ui.theme.WarmCocoa

@Composable
fun WordsScreen(
    words: List<VocabWord>,
    filter: WordsFilterState,
    selectionMode: Boolean,
    selectedIds: Set<String>,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (VocabCategory?) -> Unit,
    onLevelChange: (VocabLevel?) -> Unit,
    onToggleMorphology: () -> Unit,
    onToggleBookmarked: () -> Unit,
    onToggleCurated: () -> Unit,
    onResetFilters: () -> Unit,
    onToggleSelectionMode: () -> Unit,
    onToggleSelectWord: (String) -> Unit,
    onSelectTopForExport: () -> Unit,
    onAddSelectedToLeitner: () -> Unit,
    onExportSelected: () -> Unit,
    onWordClick: (String) -> Unit,
    onBookmarkWord: (VocabWord) -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleLevels = when (filter.category) {
        VocabCategory.GENERAL -> VocabLevel.generalLevels
        VocabCategory.SPECIALIZED -> VocabLevel.specializedLevels
        null -> VocabLevel.entries
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            // Top Search & Select Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "بانک واژگان",
                            style = MaterialTheme.typography.headlineMedium,
                            color = WarmCocoa
                        )
                        Text(
                            text = "${words.size} واژه نمایش‌داده‌شده",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TaupeMuted
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            onClick = onToggleSelectionMode,
                            shape = RoundedCornerShape(16.dp),
                            color = if (selectionMode) DustyRose else BlushMist,
                            border = BorderStroke(1.dp, if (selectionMode) DustyRose else Color(0xFFF0CCD6)),
                            modifier = Modifier.testTag("toggle_select_mode")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (selectionMode) Icons.Rounded.Close else Icons.Rounded.CheckBox,
                                    contentDescription = stringResource(R.string.cd_toggle_select),
                                    tint = if (selectionMode) PorcelainWhite else DustyRoseDeep,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (selectionMode) "لغو انتخاب" else "انتخاب گروهی",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selectionMode) PorcelainWhite else DustyRoseDeep
                                )
                            }
                        }
                    }
                }

                // Search Bar
                OutlinedTextField(
                    value = filter.query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            "جستجوی فارسی یا انگلیسی واژه...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TaupeMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = DustyRose
                        )
                    },
                    trailingIcon = {
                        if (filter.query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search),
                                    tint = TaupeMuted
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PorcelainWhite,
                        unfocusedContainerColor = PorcelainWhite.copy(alpha = 0.88f),
                        focusedBorderColor = DustyRose,
                        unfocusedBorderColor = ChampagneBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("words_search_input")
                )

                // Category Chips Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VanillaFilterChip(
                        selected = filter.category == null,
                        label = "همه",
                        onClick = { onCategoryChange(null) }
                    )
                    VanillaFilterChip(
                        selected = filter.category == VocabCategory.GENERAL,
                        label = "عمومی (A2–C3)",
                        onClick = { onCategoryChange(VocabCategory.GENERAL) }
                    )
                    VanillaFilterChip(
                        selected = filter.category == VocabCategory.SPECIALIZED,
                        label = "تخصصی پزشکی",
                        onClick = { onCategoryChange(VocabCategory.SPECIALIZED) }
                    )
                    VanillaFilterChip(
                        selected = filter.onlyCurated,
                        label = "برگزیده",
                        icon = Icons.Rounded.AutoAwesome,
                        onClick = onToggleCurated
                    )
                    VanillaFilterChip(
                        selected = filter.onlyMorphology,
                        label = "دارای ریشه‌شناسی",
                        onClick = onToggleMorphology
                    )
                    VanillaFilterChip(
                        selected = filter.onlyBookmarked,
                        label = "نشان‌شده",
                        icon = Icons.Rounded.Bookmark,
                        onClick = onToggleBookmarked
                    )
                }

                // Level Pills Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    VanillaFilterChip(
                        selected = filter.level == null,
                        label = "همه سطوح",
                        onClick = { onLevelChange(null) }
                    )
                    visibleLevels.forEach { lvl ->
                        VanillaFilterChip(
                            selected = filter.level == lvl,
                            label = lvl.shortLabel,
                            onClick = { onLevelChange(if (filter.level == lvl) null else lvl) }
                        )
                    }
                }
            }

            // Selection Mode Action Bar
            AnimatedVisibility(visible = selectionMode) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = LavenderMist,
                    border = BorderStroke(1.dp, Color(0xFFD8D0EC))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "${selectedIds.size} واژه انتخاب شده",
                                style = MaterialTheme.typography.labelLarge,
                                color = LavenderDeep
                            )
                            TextButton(
                                onClick = onSelectTopForExport,
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = "انتخاب خودکار ۴۰ واژه اول",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DustyRoseDeep
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onAddSelectedToLeitner,
                                enabled = selectedIds.isNotEmpty(),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BotanicalSage),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("bulk_add_leitner")
                            ) {
                                Icon(Icons.Rounded.Style, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("لایتنر", style = MaterialTheme.typography.labelMedium)
                            }
                            Button(
                                onClick = onExportSelected,
                                enabled = selectedIds.isNotEmpty(),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DustyRose),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("bulk_export_pdf")
                            ) {
                                Icon(Icons.Rounded.PictureAsPdf, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("PDF", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            if (words.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .background(MilkAlmond, RoundedCornerShape(24.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FilterListOff,
                                contentDescription = null,
                                tint = DustyRose,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "واژه‌ای با این فیلتر پیدا نشد",
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmCocoa
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "عبارت جستجو را کوتاه‌تر کن یا فیلترها را پاک کن تا همه واژگان برگردند.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TaupeMuted
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onResetFilters,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DustyRose)
                        ) {
                            Text("نمایش همه واژگان")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(words, key = { _, item -> item.id }) { idx, word ->
                        EditorialWordCard(
                            word = word,
                            index = idx,
                            selectionMode = selectionMode,
                            isSelected = word.id in selectedIds,
                            onClick = {
                                if (selectionMode) onToggleSelectWord(word.id)
                                else onWordClick(word.id)
                            },
                            onBookmarkClick = { onBookmarkWord(word) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(18.dp)) }
                }
            }
        }
    }
}

@Composable
private fun VanillaFilterChip(
    selected: Boolean,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            )
        },
        leadingIcon = if (icon != null) {
            {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        } else null,
        shape = RoundedCornerShape(14.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = BlushMist,
            selectedLabelColor = DustyRoseDeep,
            selectedLeadingIconColor = DustyRoseDeep,
            containerColor = PorcelainWhite.copy(alpha = 0.85f),
            labelColor = TaupeMuted
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = ChampagneBorder,
            selectedBorderColor = DustyRose
        )
    )
}
