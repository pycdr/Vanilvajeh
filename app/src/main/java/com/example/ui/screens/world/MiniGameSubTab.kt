package com.example.ui.screens.world

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MiniGameMode
import com.example.data.model.MiniGameSession
import com.example.data.model.VanillaWorldState
import com.example.data.model.WorldConstants
import com.example.domain.LeitnerScheduler
import com.example.graphics.PastelWordSvg
import com.example.ui.components.GlassVanillaCard
import com.example.ui.components.LtrBlock
import com.example.ui.theme.BlushMist
import com.example.ui.theme.BotanicalSage
import com.example.ui.theme.BotanicalSageDeep
import com.example.ui.theme.ChampagneBorder
import com.example.ui.theme.CoralMist
import com.example.ui.theme.DustyRose
import com.example.ui.theme.DustyRoseDeep
import com.example.ui.theme.HoneyDeep
import com.example.ui.theme.HoneyMist
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PorcelainWhite
import com.example.ui.theme.SageMist
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.TaupeMuted
import com.example.ui.theme.VanillaCream
import com.example.ui.theme.WarmCocoa

@Composable
fun MiniGameSubTab(
    state: VanillaWorldState,
    session: MiniGameSession,
    onStartGame: (MiniGameMode) -> Unit,
    onAnswerQuestion: (Int) -> Unit,
    onExitGame: () -> Unit
) {
    var selectedMode by remember { mutableStateOf(MiniGameMode.EASY) }
    val isFreeToday = state.isFreeGameAvailable(LeitnerScheduler.todayKey())

    when {
        session.isActive && !session.isFinished && session.currentQuestion != null -> {
            val q = session.currentQuestion!!
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Timer & combo top strip
                GlassVanillaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(12.dp), color = BlushMist) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Timer, null, tint = DustyRoseDeep, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "${session.remainingSeconds} ثانیه",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = DustyRoseDeep
                                    )
                                }
                            }
                            Surface(shape = RoundedCornerShape(12.dp), color = HoneyMist) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Bolt, null, tint = HoneyDeep, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "امتیاز ${session.score} • کمبو ×${session.streakCombo.coerceAtLeast(1)}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = HoneyDeep
                                    )
                                }
                            }
                        }
                        LinearProgressIndicator(
                            progress = { (session.remainingSeconds / WorldConstants.MINI_GAME_DURATION_SEC.toFloat()).coerceIn(0f, 1f) },
                            color = if (session.remainingSeconds <= 10) SoftCoral else DustyRose,
                            trackColor = BlushMist,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }

                // Word prompt card with vector motif
                GlassVanillaCard(modifier = Modifier.fillMaxWidth(), containerColor = PorcelainWhite) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(VanillaCream),
                            contentAlignment = Alignment.Center
                        ) {
                            PastelWordSvg(
                                motif = q.word.svgMotif,
                                level = q.word.level,
                                seed = q.word.word.hashCode(),
                                modifier = Modifier.size(82.dp),
                                wordKey = q.word.id,
                                wordText = q.word.word,
                                semanticHint = (q.word.meanings + q.word.synonyms.map { it.word }).joinToString(" ")
                            )
                        }
                        LtrBlock {
                            Text(
                                text = q.word.word,
                                fontFamily = PlayfairDisplayFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                color = WarmCocoa
                            )
                        }
                        Text(
                            text = "معنی درست رو سریع انتخاب کن!",
                            style = MaterialTheme.typography.labelMedium,
                            color = TaupeMuted
                        )
                    }
                }

                // 4 Persian answer choices
                q.options.forEachIndexed { idx, optText ->
                    val chosen = session.lastSelectedOption
                    val bg by animateColorAsState(
                        targetValue = when {
                            chosen == null -> PorcelainWhite
                            idx == q.correctIndex -> SageMist
                            idx == chosen -> CoralMist
                            else -> PorcelainWhite.copy(alpha = 0.65f)
                        },
                        label = "game_opt_bg"
                    )
                    val border = when {
                        chosen == null -> ChampagneBorder
                        idx == q.correctIndex -> BotanicalSage
                        idx == chosen -> SoftCoral
                        else -> ChampagneBorder.copy(alpha = 0.4f)
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = bg,
                        border = BorderStroke(1.2.dp, border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = chosen == null) { onAnswerQuestion(idx) }
                    ) {
                        Text(
                            text = optText,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = WarmCocoa,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                        )
                    }
                }
            }
        }

        session.isFinished -> {
            GlassVanillaCard(modifier = Modifier.fillMaxWidth(), containerColor = PorcelainWhite) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(shape = RoundedCornerShape(20.dp), color = HoneyMist, modifier = Modifier.size(68.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "پایان بازی",
                            tint = HoneyDeep,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    Text(
                        text = if (session.isNewRecord) "رکورد جدید شکستی!" else "آفرین! بازی تمام شد",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = WarmCocoa
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ResultBadge("امتیاز", "${session.score}", LavenderMist, LavenderDeep)
                        ResultBadge("درست", "${session.correctCount}", SageMist, BotanicalSageDeep)
                        ResultBadge("جایزه", "+${session.coinsRewarded}", HoneyMist, HoneyDeep)
                    }
                    Text(
                        text = "بهترین کمبو: ×${session.bestCombo.coerceAtLeast(1)} • رکورد شخصی: ${state.miniGameHighScore}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TaupeMuted
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onStartGame(session.mode) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DustyRose)
                        ) {
                            Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("بازی دوباره")
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = VanillaCream,
                            border = BorderStroke(1.dp, ChampagneBorder),
                            modifier = Modifier.clickable { onExitGame() }
                        ) {
                            Text(
                                text = "بازگشت",
                                style = MaterialTheme.typography.labelLarge,
                                color = WarmCocoa,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        else -> {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                GlassVanillaCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = BlushMist.copy(alpha = 0.7f),
                    borderColor = DustyRose.copy(alpha = 0.35f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.AutoAwesome, null, tint = DustyRoseDeep)
                                Text(
                                    text = "مینی‌بازی ۴۵ ثانیه‌ای واژگان",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = WarmCocoa
                                )
                            }
                        }
                        Text(
                            text = "معنی درست واژه‌های واقعی دفترچه‌ات رو در ۴۵ ثانیه پیدا کن، کمبو بساز و به‌ازای هر جواب درست ۵ سکه جایزه بگیر!",
                            style = MaterialTheme.typography.bodySmall,
                            color = TaupeMuted
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ResultBadge("رکورد شخصی", "${state.miniGameHighScore}", PorcelainWhite, LavenderDeep)
                            ResultBadge("دور بازی‌شده", "${state.miniGameRoundsPlayed}", PorcelainWhite, BotanicalSageDeep)
                        }
                    }
                }

                Text(
                    text = "سطح بازی را انتخاب کن:",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = WarmCocoa
                )
                MiniGameMode.entries.chunked(2).forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { mode ->
                            val selected = mode == selectedMode
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) HoneyMist else PorcelainWhite,
                                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) DustyRose else ChampagneBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedMode = mode }
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = mode.labelFa,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = WarmCocoa
                                    )
                                    Text(
                                        text = mode.subtitleFa,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TaupeMuted
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = { onStartGame(selectedMode) },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DustyRose),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isFreeToday) "شروع رایگان امروز!" else "شروع بازی (${WorldConstants.MINI_GAME_COST} سکه)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    if (!isFreeToday) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Rounded.MonetizationOn, null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultBadge(label: String, value: String, bg: Color, tint: Color) {
    Surface(shape = RoundedCornerShape(14.dp), color = bg) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = tint)
            Text(label, style = MaterialTheme.typography.labelSmall, color = TaupeMuted)
        }
    }
}
