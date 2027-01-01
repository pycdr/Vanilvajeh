package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.VocabWord
import com.example.domain.LeitnerScheduler
import com.example.graphics.PastelWordSvg
import com.example.ui.components.GlassVanillaCard
import com.example.ui.components.LevelBadge
import com.example.ui.components.LtrBlock
import com.example.ui.theme.BisqueDivider
import com.example.ui.theme.BlushMist
import com.example.ui.theme.BlushSoft
import com.example.ui.theme.BotanicalSage
import com.example.ui.theme.BotanicalSageDeep
import com.example.ui.theme.ChampagneBorder
import com.example.ui.theme.DustyRose
import com.example.ui.theme.DustyRoseDeep
import com.example.ui.theme.HoneyDeep
import com.example.ui.theme.HoneyMist
import com.example.ui.theme.IpaFontFamily
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PlusJakartaFamily
import com.example.ui.theme.PorcelainWhite
import com.example.ui.theme.SageMist
import com.example.ui.theme.TaupeMuted
import com.example.ui.theme.VanillaCream
import com.example.ui.theme.WarmCocoa

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordDetailScreen(
    word: VocabWord,
    onBack: () -> Unit,
    onBookmarkToggle: () -> Unit,
    onSpeak: () -> Unit,
    onAddToLeitner: () -> Unit,
    onRemoveFromLeitner: () -> Unit,
    onExportPdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = WarmCocoa
                        )
                    }
                    Text(
                        text = "کارت کامل واژه",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmCocoa
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onExportPdf, modifier = Modifier.testTag("detail_export_pdf")) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = "خروجی PDF این واژه",
                            tint = LavenderDeep
                        )
                    }
                    IconButton(onClick = onBookmarkToggle, modifier = Modifier.testTag("detail_bookmark")) {
                        Icon(
                            imageVector = if (word.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(R.string.cd_bookmark),
                            tint = if (word.isBookmarked) DustyRose else TaupeMuted
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero SVG + Word Card
                item {
                    GlassVanillaCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        containerColor = PorcelainWhite.copy(alpha = 0.95f),
                        borderColor = ChampagneBorder
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(164.dp)
                                    .clip(RoundedCornerShape(32.dp))
                                    .background(VanillaCream),
                                contentAlignment = Alignment.Center
                            ) {
                                PastelWordSvg(
                                    motif = word.svgMotif,
                                    level = word.level,
                                    seed = word.word.hashCode(),
                                    modifier = Modifier.size(148.dp),
                                    showIconBadge = true,
                                    wordKey = word.id,
                                    wordText = word.word,
                                    semanticHint = (word.meanings + word.synonyms.map { it.word }).joinToString(" ")
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LevelBadge(word.level)
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = HoneyMist
                                ) {
                                    Text(
                                        text = word.partOfSpeech,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                        color = HoneyDeep,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            LtrBlock {
                                Text(
                                    text = word.word,
                                    fontFamily = PlayfairDisplayFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 34.sp,
                                    color = WarmCocoa
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                LtrBlock {
                                    Text(
                                        text = word.ipa,
                                        fontFamily = IpaFontFamily,
                                        fontSize = 15.sp,
                                        color = TaupeMuted
                                    )
                                }
                                IconButton(
                                    onClick = onSpeak,
                                    modifier = Modifier.testTag("detail_speak_button")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(BlushMist),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.VolumeUp,
                                            contentDescription = stringResource(R.string.cd_speak),
                                            tint = DustyRoseDeep,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = BisqueDivider)
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "معانی فارسی",
                                style = MaterialTheme.typography.labelMedium,
                                color = DustyRose
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                word.meanings.forEach { meaning ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = VanillaCream,
                                        border = BorderStroke(1.dp, ChampagneBorder)
                                    ) {
                                        Text(
                                            text = meaning,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = WarmCocoa,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Friendly Persian Explanation
                item {
                    GlassVanillaCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = BlushSoft,
                        borderColor = Color(0xFFF0CCD6)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = DustyRose,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "توضیح صمیمانه و مفهومی",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DustyRoseDeep
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = word.explanation,
                                style = MaterialTheme.typography.bodyLarge,
                                color = WarmCocoa
                            )
                        }
                    }
                }

                // Morphology / Terminology Breakdown
                if (word.morphology.isNotEmpty()) {
                    item {
                        GlassVanillaCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = LavenderMist.copy(alpha = 0.72f),
                            borderColor = Color(0xFFD8D0EC)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Biotech,
                                        contentDescription = null,
                                        tint = LavenderDeep,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "ترمینولوژی و تفسیر اجزای لغت",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = LavenderDeep
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    word.morphology.forEach { part ->
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = PorcelainWhite,
                                            border = BorderStroke(1.dp, Color(0xFFD8D0EC))
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                LtrBlock {
                                                    Text(
                                                        text = part.part,
                                                        fontFamily = PlusJakartaFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 15.sp,
                                                        color = LavenderDeep
                                                    )
                                                }
                                                Text(
                                                    text = part.role,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = DustyRose
                                                )
                                                Text(
                                                    text = part.meaning,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = WarmCocoa
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Exact Source Example
                if (word.sourceExample.isNotBlank()) {
                    item {
                        GlassVanillaCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FormatQuote,
                                        contentDescription = null,
                                        tint = HoneyDeep,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "عبارت مثال در منبع اصلی",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = WarmCocoa
                                        )
                                        Text(
                                            text = word.sourceExam,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TaupeMuted
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = HoneyMist.copy(alpha = 0.7f)
                                ) {
                                    LtrBlock {
                                        Text(
                                            text = word.sourceExample,
                                            fontFamily = PlusJakartaFamily,
                                            fontSize = 14.5.sp,
                                            lineHeight = 23.sp,
                                            color = WarmCocoa,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Three Extra Examples Outside Source
                if (word.extraExamples.isNotEmpty()) {
                    item {
                        GlassVanillaCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "سه مثال کاربردی دیگر خارج از منبع",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = WarmCocoa
                                )
                                word.extraExamples.forEachIndexed { idx, ex ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(VanillaCream)
                                            .padding(12.dp)
                                    ) {
                                        LtrBlock {
                                            Text(
                                                text = "${idx + 1}. ${ex.en}",
                                                fontFamily = PlusJakartaFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 14.sp,
                                                lineHeight = 21.sp,
                                                color = WarmCocoa
                                            )
                                        }
                                        if (ex.fa.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = ex.fa,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TaupeMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // English Equivalents & Synonyms
                if (word.synonyms.isNotEmpty()) {
                    item {
                        GlassVanillaCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = SageMist.copy(alpha = 0.65f),
                            borderColor = Color(0xFFCAE2D7)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "معادل‌های انگلیسی همراه معنی",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BotanicalSageDeep
                                )
                                word.synonyms.forEach { syn ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        color = PorcelainWhite
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 9.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            LtrBlock {
                                                Text(
                                                    text = syn.word,
                                                    fontFamily = PlusJakartaFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 14.sp,
                                                    color = BotanicalSageDeep
                                                )
                                            }
                                            Text(
                                                text = syn.meaning,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = WarmCocoa
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Leitner Actions Card
                item {
                    GlassVanillaCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "وضعیت مرور لایتنر",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = WarmCocoa
                                    )
                                    Text(
                                        text = LeitnerScheduler.formatDueHint(word),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TaupeMuted
                                    )
                                }
                                if (word.isInLeitner) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = SageMist
                                    ) {
                                        Text(
                                            text = "خانه ${word.leitnerBox} • دور ${word.leitnerRound}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = BotanicalSageDeep,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (!word.isInLeitner) {
                                    Button(
                                        onClick = onAddToLeitner,
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BotanicalSage),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("detail_add_leitner")
                                    ) {
                                        Icon(Icons.Rounded.Style, null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("افزودن به لایتنر")
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = onRemoveFromLeitner,
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, ChampagneBorder),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("برداشتن از لایتنر", color = TaupeMuted)
                                    }
                                }

                                Button(
                                    onClick = onExportPdf,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = DustyRose),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.PictureAsPdf, null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("خروجی PDF")
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }
}
