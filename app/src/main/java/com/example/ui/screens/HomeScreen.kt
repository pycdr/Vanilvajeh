package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.DashboardStats
import com.example.data.model.LevelStat
import com.example.data.model.VanillaWorldState
import com.example.data.model.VocabLevel
import com.example.data.model.VocabWord
import com.example.graphics.PastelWordSvg
import com.example.ui.components.GlassVanillaCard
import com.example.ui.components.LevelBadge
import com.example.ui.components.LtrBlock
import com.example.ui.components.SectionHeader
import com.example.ui.screens.world.WalletHudBar
import com.example.ui.theme.BlushMist
import com.example.ui.theme.BotanicalSage
import com.example.ui.theme.BotanicalSageDeep
import com.example.ui.theme.ChampagneBorder
import com.example.ui.theme.DustyRose
import com.example.ui.theme.HoneyDeep
import com.example.ui.theme.HoneyMist
import com.example.ui.theme.IpaFontFamily
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PorcelainWhite
import com.example.ui.theme.SageMist
import com.example.ui.theme.TaupeMuted
import com.example.ui.theme.VanillaCream
import com.example.ui.theme.WarmCocoa
import com.example.ui.theme.levelBadgeColors

@Composable
fun HomeScreen(
    stats: DashboardStats,
    levelStats: List<LevelStat>,
    wordOfTheDay: VocabWord?,
    worldState: VanillaWorldState,
    onOpenWorld: () -> Unit,
    onOpenLevel: (VocabLevel) -> Unit,
    onOpenAllWords: () -> Unit,
    onOpenWord: (String) -> Unit,
    onStartQuickReview: () -> Unit,
    onOpenExport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val generalStats = levelStats.filter { it.level.category.key == "GENERAL" }
    val specializedStats = levelStats.filter { it.level.category.key == "SPECIALIZED" }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sunlit Vanilla Hero Banner
            item {
                VanillaHeroBanner(stats = stats)
            }

            // Clickable Coins / Diamonds / Streak / Shields Bar -> Vanil World
            item {
                WalletHudBar(
                    state = worldState,
                    onClick = onOpenWorld,
                    modifier = Modifier.testTag("home_wallet_hud")
                )
            }

            // Quick Stats Pill Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MiniStatTile(
                        label = "کل واژگان",
                        value = "${stats.totalWords}",
                        tint = DustyRose,
                        container = BlushMist,
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatTile(
                        label = "نشان‌شده",
                        value = "${stats.bookmarkedCount}",
                        tint = HoneyDeep,
                        container = HoneyMist,
                        icon = Icons.Rounded.Bookmark,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatTile(
                        label = "در لایتنر",
                        value = "${stats.inLeitnerCount}",
                        tint = BotanicalSageDeep,
                        container = SageMist,
                        icon = Icons.Rounded.Style,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Leitner Daily Review Card
            item {
                GlassVanillaCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PorcelainWhite.copy(alpha = 0.94f),
                    borderColor = Color(0xFFF0CCD6)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BlushMist
                            ) {
                                Text(
                                    text = "مرور هوشمند لایتنر • دور ${stats.highestRound}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DustyRose,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (stats.dueTodayCount > 0)
                                    "${stats.dueTodayCount} واژه منتظر مرور امروز هستند"
                                else
                                    "آفرین! تمام مرورهای امروز انجام شده",
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmCocoa
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "امروز ${stats.reviewedTodayCount} مرور انجام داده‌اید • ${stats.masteredCount} واژه تثبیت‌شده",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TaupeMuted
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Button(
                            onClick = onStartQuickReview,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DustyRose,
                                contentColor = PorcelainWhite
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            modifier = Modifier.testTag("start_leitner_home_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("شروع مرور", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Word of the Day Featured Card
            if (wordOfTheDay != null) {
                item {
                    SectionHeader(
                        title = "واژه امروز",
                        subtitle = "با یک داستان صمیمانه و تصویر وکتوری",
                        actionLabel = "مشاهده همه",
                        onActionClick = onOpenAllWords
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    GlassVanillaCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("word_of_day_card"),
                        onClick = { onOpenWord(wordOfTheDay.id) },
                        borderColor = ChampagneBorder
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(VanillaCream),
                                contentAlignment = Alignment.Center
                            ) {
                                PastelWordSvg(
                                    motif = wordOfTheDay.svgMotif,
                                    level = wordOfTheDay.level,
                                    seed = 4,
                                    modifier = Modifier.size(84.dp),
                                    showIconBadge = true,
                                    wordKey = wordOfTheDay.id,
                                    wordText = wordOfTheDay.word,
                                    semanticHint = (wordOfTheDay.meanings + wordOfTheDay.synonyms.map { it.word }).joinToString(" ")
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LevelBadge(wordOfTheDay.level)
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = DustyRose,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LtrBlock {
                                    Column {
                                        Text(
                                            text = wordOfTheDay.word,
                                            fontFamily = PlayfairDisplayFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 24.sp,
                                            color = WarmCocoa
                                        )
                                        Text(
                                            text = wordOfTheDay.ipa,
                                            fontFamily = IpaFontFamily,
                                            fontSize = 12.5.sp,
                                            color = TaupeMuted
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = wordOfTheDay.meanings.joinToString(" • "),
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = WarmCocoa,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = wordOfTheDay.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TaupeMuted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // General Levels A2..C3 Grid
            item {
                SectionHeader(
                    title = "لغات عمومی (A2 تا C3)",
                    subtitle = "${stats.generalCount} واژه استخراج‌شده از ۶۶۰ سؤال آزمون"
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    generalStats.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { stat ->
                                LevelTileCard(
                                    stat = stat,
                                    onClick = { onOpenLevel(stat.level) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(3 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Specialized Medical Easy / Medium / Hard
            item {
                SectionHeader(
                    title = "لغات تخصصی پزشکی و علمی",
                    subtitle = "${stats.specializedCount} اصطلاح تخصصی در سه سطح"
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    specializedStats.forEach { stat ->
                        LevelTileCard(
                            stat = stat,
                            onClick = { onOpenLevel(stat.level) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Vector PDF Promo Strip
            item {
                GlassVanillaCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_export_shortcut"),
                    onClick = onOpenExport,
                    containerColor = LavenderMist.copy(alpha = 0.72f),
                    borderColor = Color(0xFFD8D0EC)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(PorcelainWhite),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = null,
                                tint = LavenderDeep
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "استودیوی خروجی PDF وکتوری",
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmCocoa
                            )
                            Text(
                                text = "دفترچه اختصاصی بر اساس سطح یا لغات انتخابی با SVG تیز بساز",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TaupeMuted
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun VanillaHeroBanner(stats: DashboardStats) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_vanilla_hero_1798468094688)
    } else null

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, ChampagneBorder),
        shadowElevation = 3.dp,
        color = VanillaCream
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 8.8f)
        ) {
            AsyncImage(
                model = R.drawable.img_vanilla_hero_1798468094688,
                contentDescription = stringResource(R.string.cd_app_hero),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Soft vanilla gradient overlay on the right (RTL start) side for crisp Persian legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                VanillaCream.copy(alpha = 0.52f),
                                VanillaCream.copy(alpha = 0.92f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(0.62f)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BlushMist.copy(alpha = 0.9f)
                ) {
                    Text(
                        text = "۱۰۰٪ آفلاین • ۶۶۰ سؤال",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = DustyRose,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "وانیل‌واژه",
                    style = MaterialTheme.typography.headlineLarge,
                    color = WarmCocoa
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "یادگیری لطیف، عمیق و بی‌خستگی با ${stats.totalWords} واژه",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmCocoa.copy(alpha = 0.8f),
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun MiniStatTile(
    label: String,
    value: String,
    tint: Color,
    container: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    GlassVanillaCard(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        borderColor = ChampagneBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(container),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = WarmCocoa
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TaupeMuted
            )
        }
    }
}

@Composable
private fun LevelTileCard(
    stat: LevelStat,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badge = levelBadgeColors(stat.level)
    val progress = if (stat.totalCount > 0) stat.masteredCount.toFloat() / stat.totalCount else 0f

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("level_tile_${stat.level.key}"),
        shape = RoundedCornerShape(20.dp),
        color = badge.container.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, badge.border)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = stat.level.shortLabel,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = badge.content
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${stat.totalCount} واژه",
                style = MaterialTheme.typography.labelMedium,
                color = WarmCocoa
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = badge.content,
                trackColor = PorcelainWhite.copy(alpha = 0.8f)
            )
        }
    }
}
