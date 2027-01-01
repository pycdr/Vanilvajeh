package com.example.ui.screens.world

import android.graphics.RectF
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VanillaWorldState
import com.example.graphics.ChubbyCritter
import com.example.graphics.ChubbyCritterRenderer
import com.example.graphics.CritterAccessoriesArt
import com.example.ui.theme.BlushMist
import com.example.ui.theme.BotanicalSageDeep
import com.example.ui.theme.ChampagneBorder
import com.example.ui.theme.DustyRoseDeep
import com.example.ui.theme.HoneyDeep
import com.example.ui.theme.HoneyMist
import com.example.ui.theme.HoneyVanilla
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderHaze
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PorcelainWhite
import com.example.ui.theme.SageMist
import com.example.ui.theme.SkyMist
import com.example.ui.theme.VanillaCream
import com.example.ui.theme.WarmCocoa
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun WalletHudBar(
    state: VanillaWorldState,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val clickableMod = if (onClick != null) {
        Modifier.clickable { onClick() }
    } else Modifier

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(clickableMod),
        shape = RoundedCornerShape(20.dp),
        color = PorcelainWhite.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, ChampagneBorder),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CurrencyChip(
                icon = Icons.Rounded.MonetizationOn,
                value = "${state.coins}",
                label = "سکه",
                tint = HoneyDeep,
                bg = HoneyMist
            )
            CurrencyChip(
                icon = Icons.Rounded.Diamond,
                value = "${state.diamonds}",
                label = "الماس",
                tint = LavenderDeep,
                bg = LavenderMist
            )
            CurrencyChip(
                icon = Icons.Rounded.LocalFireDepartment,
                value = "${state.currentStreak}",
                label = "روز",
                tint = DustyRoseDeep,
                bg = BlushMist
            )
            CurrencyChip(
                icon = Icons.Rounded.Shield,
                value = "${state.streakShields}/3",
                label = "سپر",
                tint = BotanicalSageDeep,
                bg = SageMist
            )
        }
    }
}

@Composable
private fun CurrencyChip(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color,
    bg: Color
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                ),
                color = WarmCocoa
            )
        }
    }
}

@Composable
fun CompactWalletPill(
    coins: Int,
    diamonds: Int,
    streak: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = PorcelainWhite.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, ChampagneBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Icon(Icons.Rounded.MonetizationOn, "سکه", tint = HoneyVanilla, modifier = Modifier.size(15.dp))
                Text("$coins", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = WarmCocoa)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Icon(Icons.Rounded.Diamond, "الماس", tint = LavenderHaze, modifier = Modifier.size(14.dp))
                Text("$diamonds", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = WarmCocoa)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Icon(Icons.Rounded.LocalFireDepartment, "زنجیره", tint = DustyRoseDeep, modifier = Modifier.size(14.dp))
                Text("$streak", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = WarmCocoa)
            }
        }
    }
}

@Composable
fun CritterAvatarCanvas(
    critter: ChubbyCritter,
    accessoryId: String?,
    modifier: Modifier = Modifier,
    isHappy: Boolean = false
) {
    Canvas(modifier = modifier) {
        ChubbyCritterRenderer.draw(
            canvas = drawContext.canvas.nativeCanvas,
            critter = critter,
            bounds = RectF(0f, 0f, size.width, size.height),
            blinkProgress = 0f,
            breathe = 0.5f,
            isHappy = isHappy,
            tailWag = 0f,
            accessoryId = accessoryId
        )
    }
}

@Composable
fun SnackVectorCanvas(snackId: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        CritterAccessoriesArt.drawSnack(
            canvas = drawContext.canvas.nativeCanvas,
            snackId = snackId,
            bounds = RectF(0f, 0f, size.width, size.height)
        )
    }
}

@Composable
fun AccessoryPreviewCanvas(accessoryId: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        CritterAccessoriesArt.drawAccessoryPreview(
            canvas = drawContext.canvas.nativeCanvas,
            accessoryId = accessoryId,
            bounds = RectF(0f, 0f, size.width, size.height)
        )
    }
}

@Composable
fun DecorPreviewCanvas(decorId: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        CritterAccessoriesArt.drawDecor(
            canvas = drawContext.canvas.nativeCanvas,
            decorId = decorId,
            bounds = RectF(0f, 0f, size.width, size.height)
        )
    }
}

/** Cozy pastel sanctuary room displaying active decor pieces and the interactive chubby critter. */
@Composable
fun CritterSanctuaryScene(
    critter: ChubbyCritter,
    accessoryId: String?,
    activeDecor: List<String>,
    isHappy: Boolean,
    speechText: String?,
    onPet: () -> Unit,
    modifier: Modifier = Modifier
) {
    var blink by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(2_200L, 4_000L))
            blink = 1f
            delay(130L)
            blink = 0f
        }
    }
    val smoothBlink by animateFloatAsState(blink, tween(100), label = "room_blink")
    val infinite = rememberInfiniteTransition(label = "room_life")
    val breathe by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2_000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "room_breathe"
    )
    val wag by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1_500, easing = LinearEasing), RepeatMode.Reverse),
        label = "room_wag"
    )
    val hopY by animateFloatAsState(
        targetValue = if (isHappy) -14f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "room_hop"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(226.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(SkyMist.copy(alpha = 0.72f), VanillaCream, HoneyMist.copy(alpha = 0.85f))
                )
            )
    ) {
        // Soft sunlit arched window & cozy rug floor
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Floor baseboard band
            drawRect(
                color = Color(0xFFF6E7D3),
                topLeft = androidx.compose.ui.geometry.Offset(0f, h * 0.68f),
                size = androidx.compose.ui.geometry.Size(w, h * 0.32f)
            )
            // Soft oval pastel rug
            drawOval(
                color = Color(0xFFFCEAEF),
                topLeft = androidx.compose.ui.geometry.Offset(w * 0.16f, h * 0.66f),
                size = androidx.compose.ui.geometry.Size(w * 0.68f, h * 0.25f)
            )
            // Sunlit window arch
            drawRoundRect(
                color = Color(0xCCFFFFFF),
                topLeft = androidx.compose.ui.geometry.Offset(w * 0.35f, h * 0.10f),
                size = androidx.compose.ui.geometry.Size(w * 0.30f, h * 0.42f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(60f, 60f)
            )
        }

        // Left & right placed room decor items
        if (activeDecor.contains("potted_plant")) {
            DecorPreviewCanvas(
                decorId = "potted_plant",
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 14.dp, bottom = 18.dp)
                    .size(72.dp)
            )
        }
        if (activeDecor.contains("heart_pillow")) {
            DecorPreviewCanvas(
                decorId = "heart_pillow",
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 74.dp, bottom = 10.dp)
                    .size(54.dp)
            )
        }
        if (activeDecor.contains("cozy_books")) {
            DecorPreviewCanvas(
                decorId = "cozy_books",
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 16.dp)
                    .size(66.dp)
            )
        }
        if (activeDecor.contains("moon_lamp")) {
            DecorPreviewCanvas(
                decorId = "moon_lamp",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 18.dp, top = 16.dp)
                    .size(68.dp)
            )
        }

        // Cute floating speech bubble
        if (!speechText.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PorcelainWhite.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, ChampagneBorder),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp, start = 24.dp, end = 24.dp)
            ) {
                Text(
                    text = speechText,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = WarmCocoa,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }

        // Interactive center chubby critter
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
                .offset(y = hopY.dp)
                .size(138.dp)
                .graphicsLayer { rotationZ = wag * 2.1f }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onPet
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                ChubbyCritterRenderer.draw(
                    canvas = drawContext.canvas.nativeCanvas,
                    critter = critter,
                    bounds = RectF(0f, 0f, size.width, size.height),
                    blinkProgress = smoothBlink,
                    breathe = breathe,
                    isHappy = isHappy,
                    tailWag = wag,
                    accessoryId = accessoryId
                )
            }
        }

        // Subtle tap hint pill
        Surface(
            shape = CircleShape,
            color = PorcelainWhite.copy(alpha = 0.78f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        ) {
            Text(
                text = "برای ناز کردن بزن",
                style = MaterialTheme.typography.labelSmall,
                color = WarmCocoa.copy(alpha = 0.72f),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}
