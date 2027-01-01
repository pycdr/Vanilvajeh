package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.VocabLevel
import com.example.data.model.VocabWord
import com.example.graphics.PastelWordSvg
import com.example.ui.theme.BlushMist
import com.example.ui.theme.ChampagneBorder
import com.example.ui.theme.DustyRose
import com.example.ui.theme.IpaFontFamily
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PorcelainGlass
import com.example.ui.theme.SageMist
import com.example.ui.theme.TaupeMuted
import com.example.ui.theme.VanillaCream
import com.example.ui.theme.VanillaWarm
import com.example.ui.theme.WarmCocoa
import com.example.ui.theme.levelBadgeColors

@Composable
fun VanillaBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(VanillaCream, VanillaWarm, VanillaCream)
                    )
                )
                // Soft ambient pastel blobs
                drawCircle(
                    color = BlushMist.copy(alpha = 0.55f),
                    radius = size.minDimension * 0.45f,
                    center = Offset(size.width * 0.12f, size.height * 0.08f)
                )
                drawCircle(
                    color = SageMist.copy(alpha = 0.45f),
                    radius = size.minDimension * 0.42f,
                    center = Offset(size.width * 0.92f, size.height * 0.36f)
                )
                drawCircle(
                    color = LavenderMist.copy(alpha = 0.42f),
                    radius = size.minDimension * 0.38f,
                    center = Offset(size.width * 0.2f, size.height * 0.88f)
                )
            },
        content = content
    )
}

@Composable
fun GlassVanillaCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    containerColor: Color = PorcelainGlass,
    borderColor: Color = ChampagneBorder,
    borderWidth: Dp = 1.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardMod = if (onClick != null) {
        modifier.clip(shape).clickable(onClick = onClick)
    } else {
        modifier
    }
    Surface(
        modifier = cardMod,
        shape = shape,
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 2.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun LtrBlock(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        content()
    }
}

@Composable
fun LevelBadge(
    level: VocabLevel,
    modifier: Modifier = Modifier
) {
    val colors = levelBadgeColors(level)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = colors.container,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Text(
            text = level.shortLabel,
            color = colors.content,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = WarmCocoa
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TaupeMuted
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onActionClick),
                shape = RoundedCornerShape(14.dp),
                color = BlushMist
            ) {
                Text(
                    text = actionLabel,
                    color = DustyRose,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun EditorialWordCard(
    word: VocabWord,
    index: Int,
    selectionMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) DustyRose else ChampagneBorder
    val containerColor = if (isSelected) BlushMist.copy(alpha = 0.65f) else PorcelainGlass

    GlassVanillaCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("word_card_${word.word}"),
        containerColor = containerColor,
        borderColor = borderColor,
        borderWidth = if (isSelected) 1.5.dp else 1.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectionMode) {
                Icon(
                    imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                    contentDescription = null,
                    tint = if (isSelected) DustyRose else TaupeMuted.copy(alpha = 0.6f),
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }

            // Minimalist pastel SVG vector preview
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(VanillaCream),
                contentAlignment = Alignment.Center
            ) {
                PastelWordSvg(
                    motif = word.svgMotif,
                    level = word.level,
                    seed = index,
                    modifier = Modifier.size(52.dp),
                    wordKey = word.id,
                    wordText = word.word,
                    semanticHint = (word.meanings + word.synonyms.map { it.word }).joinToString(" ")
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LevelBadge(level = word.level)
                    if (word.isInLeitner) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SageMist)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "جعبه ${word.leitnerBox}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF4F7C6B)
                            )
                        }
                    }
                    if (word.hasMorphology) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF9B8EC4))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                LtrBlock {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = word.word,
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = WarmCocoa,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Text(
                            text = word.ipa,
                            fontFamily = IpaFontFamily,
                            fontSize = 11.5.sp,
                            color = TaupeMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = word.meanings.joinToString(" • "),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = WarmCocoa.copy(alpha = 0.88f),
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!selectionMode) {
                IconButton(
                    onClick = onBookmarkClick,
                    modifier = Modifier.testTag("bookmark_${word.word}")
                ) {
                    Icon(
                        imageVector = if (word.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark),
                        tint = if (word.isBookmarked) DustyRose else TaupeMuted.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}
