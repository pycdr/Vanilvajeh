package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DashboardStats
import com.example.data.model.LeitnerBoxStat
import com.example.data.model.VocabLevel
import com.example.graphics.PastelWordSvg
import com.example.ui.ReviewSessionState
import com.example.ui.components.GlassVanillaCard
import com.example.ui.components.LevelBadge
import com.example.ui.components.LtrBlock
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BisqueDivider
import com.example.ui.theme.BlushMist
import com.example.ui.theme.BotanicalSage
import com.example.ui.theme.BotanicalSageDeep
import com.example.ui.theme.ChampagneBorder
import com.example.ui.theme.CoralMist
import com.example.ui.theme.DustyRose
import com.example.ui.theme.DustyRoseDeep
import com.example.data.model.RewardFeedbackEvent
import com.example.data.model.VanillaWorldState
import com.example.ui.screens.world.CompactWalletPill
import com.example.ui.theme.HoneyDeep
import com.example.ui.theme.HoneyMist
import com.example.ui.theme.IpaFontFamily
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PlusJakartaFamily
import com.example.ui.theme.PorcelainWhite
import com.example.ui.theme.SageMist
import com.example.ui.theme.SkyMist
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.TaupeMuted
import com.example.ui.theme.VanillaCream
import com.example.ui.theme.WarmCocoa
import kotlinx.coroutines.delay

@Composable
fun LeitnerScreen(
    stats: DashboardStats,
    boxStats: List<LeitnerBoxStat>,
    reviewSession: ReviewSessionState,
    worldState: VanillaWorldState,
    lastRewardEvent: RewardFeedbackEvent?,
    onClearRewardEvent: () -> Unit,
    onStartReview: (boxFilter: Int?, includeFuture: Boolean) -> Unit,
    onStartNewRound: (boxNumber: Int) -> Unit,
    onAddLevelToLeitner: (VocabLevel) -> Unit,
    onFlipCard: () -> Unit,
    onAnswerCard: (recalled: Boolean) -> Unit,
    onSpeakWord: (String) -> Unit,
    onOpenWordDetail: (String) -> Unit,
    onExitSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (reviewSession.isActive) {
        BackHandler(onBack = onExitSession)
        LeitnerReviewView(
            session = reviewSession,
            worldState = worldState,
            lastRewardEvent = lastRewardEvent,
            onClearRewardEvent = onClearRewardEvent,
            onFlip = onFlipCard,
            onAnswer = onAnswerCard,
            onSpeak = onSpeakWord,
            onOpenDetail = onOpenWordDetail,
            onExit = onExitSession,
            modifier = modifier
        )
        return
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
                    text = "جعبه لایتنر ۵ خانه",
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmCocoa
                )
                Text(
                    text = "مرور فاصله‌دار چنددوره‌ای برای سپردن واژگان به حافظه بلندمدت",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TaupeMuted
                )
            }

            // Summary Banner
            item {
                GlassVanillaCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = BlushMist.copy(alpha = 0.72f),
                    borderColor = Color(0xFFF0CCD6)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "آماده مرور امروز",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DustyRoseDeep
                                )
                                Text(
                                    text = "${stats.dueTodayCount} کارت",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = WarmCocoa
                                )
                            }
                            Button(
                                onClick = { onStartReview(null, stats.dueTodayCount == 0) },
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DustyRose),
                                modifier = Modifier.testTag("leitner_start_all")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (stats.dueTodayCount > 0) "شروع جلسه" else "مرور تمرینی")
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = "کل کارت‌ها: ${stats.inLeitnerCount}",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmCocoa
                            )
                            Text(
                                text = "تثبیت‌شده: ${stats.masteredCount}",
                                style = MaterialTheme.typography.labelMedium,
                                color = BotanicalSageDeep
                            )
                            Text(
                                text = "بالاترین دور: ${stats.highestRound}",
                                style = MaterialTheme.typography.labelMedium,
                                color = LavenderDeep
                            )
                        }
                    }
                }
            }

            // 5 Pastel Boxes
            items(boxStats, key = { it.boxNumber }) { box ->
                val (bg, fg, border) = when (box.boxNumber) {
                    1 -> Triple(BlushMist, DustyRoseDeep, Color(0xFFF0CCD6))
                    2 -> Triple(HoneyMist, HoneyDeep, Color(0xFFEFD9BA))
                    3 -> Triple(SkyMist, Color(0xFF487590), Color(0xFFCBE0EC))
                    4 -> Triple(LavenderMist, LavenderDeep, Color(0xFFD8D0EC))
                    else -> Triple(SageMist, BotanicalSageDeep, Color(0xFFCAE2D7))
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(enabled = box.totalInBox > 0) {
                            onStartReview(box.boxNumber, box.dueInBox == 0)
                        }
                        .testTag("leitner_box_${box.boxNumber}"),
                    shape = RoundedCornerShape(22.dp),
                    color = PorcelainWhite.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, border)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(bg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${box.boxNumber}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = fg
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = box.titleFa,
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmCocoa
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "${box.totalInBox} واژه در جعبه • ${box.dueInBox} آماده مرور",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TaupeMuted
                            )
                        }

                        if (box.boxNumber == 5 && box.totalInBox > 0) {
                            IconButton(onClick = { onStartNewRound(5) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay,
                                    contentDescription = "شروع دور جدید مرور",
                                    tint = fg
                                )
                            }
                        } else if (box.totalInBox > 0) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = bg
                            ) {
                                Text(
                                    text = if (box.dueInBox > 0) "مرور" else "تمرین",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = fg,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Quick Deck Add Section
            item {
                Spacer(modifier = Modifier.height(6.dp))
                SectionHeader(
                    title = "افزودن سریع یک سطح به لایتنر",
                    subtitle = "اگر می‌خواهی یک دور کامل روی سطح خاصی مرور کنی"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(VocabLevel.A2, VocabLevel.B2, VocabLevel.HARD).forEach { lvl ->
                        OutlinedButton(
                            onClick = { onAddLevelToLeitner(lvl) },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, ChampagneBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "+ ${lvl.shortLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmCocoa
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun LeitnerReviewView(
    session: ReviewSessionState,
    worldState: VanillaWorldState,
    lastRewardEvent: RewardFeedbackEvent?,
    onClearRewardEvent: () -> Unit,
    onFlip: () -> Unit,
    onAnswer: (Boolean) -> Unit,
    onSpeak: (String) -> Unit,
    onOpenDetail: (String) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.runtime.LaunchedEffect(lastRewardEvent?.id) {
        if (lastRewardEvent != null) {
            delay(1_400L)
            onClearRewardEvent()
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onExit) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = WarmCocoa)
                }
                Text(
                    text = if (session.isCompleted) "پایان جلسه مرور"
                    else "کارت ${session.currentIndex + 1} از ${session.queue.size}",
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmCocoa
                )
                CompactWalletPill(
                    coins = worldState.coins,
                    diamonds = worldState.diamonds,
                    streak = worldState.currentStreak
                )
            }

            val progress = if (session.queue.isNotEmpty()) {
                if (session.isCompleted) 1f else (session.currentIndex.toFloat() / session.queue.size)
            } else 0f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = DustyRose,
                trackColor = BlushMist
            )

            // Animated floating coin/diamond reward badge right after answering
            androidx.compose.animation.AnimatedVisibility(
                visible = lastRewardEvent != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                lastRewardEvent?.let { ev ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (ev.recalled) HoneyMist else BlushMist,
                        border = BorderStroke(1.dp, if (ev.recalled) HoneyDeep.copy(alpha = 0.35f) else DustyRose.copy(alpha = 0.35f)),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        val text = buildString {
                            append("+${ev.coinsEarned} سکه")
                            if (ev.diamondsEarned > 0) append("  •  +${ev.diamondsEarned} الماس روزانه!")
                        }
                        Text(
                            text = text,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (ev.recalled) HoneyDeep else DustyRoseDeep,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (session.isCompleted) {
                GlassVanillaCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(30.dp),
                    containerColor = PorcelainWhite
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(SageMist),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = BotanicalSageDeep,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "آفرین، کارت عالی بود!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = WarmCocoa
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "یادم آمد: ${session.sessionCorrect}  •  مرور دوباره: ${session.sessionWrong}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TaupeMuted
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        Button(
                            onClick = onExit,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DustyRose)
                        ) {
                            Text("بازگشت به جعبه‌های لایتنر")
                        }
                    }
                }
            } else {
                val word = session.currentWord ?: return@Column

                AnimatedContent(
                    targetState = session.isFlipped,
                    transitionSpec = {
                        fadeIn(animationSpec = spring()) togetherWith fadeOut(animationSpec = spring())
                    },
                    label = "leitner_card_flip",
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { flipped ->
                    GlassVanillaCard(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("leitner_flashcard"),
                        shape = RoundedCornerShape(30.dp),
                        containerColor = if (flipped) VanillaCream else PorcelainWhite,
                        borderColor = if (flipped) Color(0xFFD8D0EC) else ChampagneBorder,
                        onClick = onFlip
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LevelBadge(word.level)
                                Surface(shape = RoundedCornerShape(10.dp), color = LavenderMist) {
                                    Text(
                                        text = "جعبه ${word.leitnerBox} • دور ${word.leitnerRound}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = LavenderDeep,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Box(
                                modifier = Modifier
                                    .size(if (flipped) 96.dp else 138.dp)
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(if (flipped) PorcelainWhite else VanillaCream),
                                contentAlignment = Alignment.Center
                            ) {
                                PastelWordSvg(
                                    motif = word.svgMotif,
                                    level = word.level,
                                    seed = word.word.hashCode(),
                                    modifier = Modifier.size(if (flipped) 86.dp else 124.dp),
                                    showIconBadge = true,
                                    wordKey = word.id,
                                    wordText = word.word,
                                    semanticHint = (word.meanings + word.synonyms.map { it.word }).joinToString(" ")
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            LtrBlock {
                                Text(
                                    text = word.word,
                                    fontFamily = PlayfairDisplayFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 32.sp,
                                    color = WarmCocoa,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                LtrBlock {
                                    Text(
                                        text = word.ipa,
                                        fontFamily = IpaFontFamily,
                                        fontSize = 14.sp,
                                        color = TaupeMuted
                                    )
                                }
                                IconButton(onClick = { onSpeak(word.word) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.VolumeUp,
                                        contentDescription = "پخش تلفظ",
                                        tint = DustyRose
                                    )
                                }
                            }

                            if (!flipped) {
                                Spacer(modifier = Modifier.height(24.dp))
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = BlushMist
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.TouchApp,
                                            contentDescription = null,
                                            tint = DustyRoseDeep,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "برای دیدن معنی و توضیح ضربه بزن",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = DustyRoseDeep
                                        )
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.height(14.dp))
                                HorizontalDivider(color = BisqueDivider)
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = word.meanings.joinToString(" • "),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = WarmCocoa,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = word.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TaupeMuted,
                                    textAlign = TextAlign.Center,
                                    maxLines = 4
                                )
                                if (word.sourceExample.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    LtrBlock {
                                        Text(
                                            text = word.sourceExample,
                                            fontFamily = PlusJakartaFamily,
                                            fontSize = 12.5.sp,
                                            color = WarmCocoa.copy(alpha = 0.8f),
                                            textAlign = TextAlign.Center,
                                            maxLines = 2
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = { onOpenDetail(word.id) },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, ChampagneBorder)
                                ) {
                                    Text("دیدن کارت کامل و مثال‌ها", color = DustyRoseDeep)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { onAnswer(false) },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoralMist,
                            contentColor = SoftCoral
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("leitner_answer_again")
                    ) {
                        Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("مرور دوباره (+۵)", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = { onAnswer(true) },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BotanicalSage,
                            contentColor = PorcelainWhite
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("leitner_answer_good")
                    ) {
                        Icon(Icons.Rounded.Check, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("یادم آمد! (+۲۰)", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
