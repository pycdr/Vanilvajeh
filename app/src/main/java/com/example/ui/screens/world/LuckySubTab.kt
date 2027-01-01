package com.example.ui.screens.world

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BoxPrizeResult
import com.example.data.model.CollectibleSticker
import com.example.data.model.VanillaWorldState
import com.example.data.model.WheelSlice
import com.example.data.model.WorldConstants
import com.example.ui.components.GlassVanillaCard
import com.example.ui.theme.BlushMist
import com.example.ui.theme.ChampagneBorder
import com.example.ui.theme.DustyRose
import com.example.ui.theme.DustyRoseDeep
import com.example.ui.theme.HoneyDeep
import com.example.ui.theme.HoneyMist
import com.example.ui.theme.HoneyVanilla
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderHaze
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PorcelainWhite
import com.example.ui.theme.SageMist
import com.example.ui.theme.TaupeMuted
import com.example.ui.theme.VanillaCream
import com.example.ui.theme.WarmCocoa
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LuckySubTab(
    state: VanillaWorldState,
    onPrepareSpin: () -> Result<WheelSlice>,
    onFinishSpin: (WheelSlice) -> String,
    onOpenBlindBox: (Boolean) -> Result<BoxPrizeResult>,
    onNotify: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val wheelRotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var lastWheelMessage by remember { mutableStateOf<String?>(null) }

    var isOpeningBox by remember { mutableStateOf(false) }
    var lastBoxPrize by remember { mutableStateOf<BoxPrizeResult?>(null) }
    val boxBounce by animateFloatAsState(
        targetValue = if (isOpeningBox) 1.16f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "gift_bounce"
    )

    val slices = WorldConstants.WHEEL_SLICES
    val sweep = 360f / slices.size

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Lucky Spin Wheel Card
        GlassVanillaCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Casino, null, tint = DustyRoseDeep)
                    Text(
                        text = "گردونه شانس وانیلی",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = WarmCocoa
                    )
                }

                Box(modifier = Modifier.size(220.dp), contentAlignment = Alignment.Center) {
                    Canvas(
                        modifier = Modifier
                            .size(204.dp)
                            .graphicsLayer { rotationZ = wheelRotation.value }
                    ) {
                        val radius = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)
                        slices.forEachIndexed { idx, slice ->
                            val startAngle = idx * sweep - 90f - sweep / 2f
                            drawArc(
                                color = Color(slice.colorHex),
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = Offset(0f, 0f),
                                size = Size(size.width, size.height)
                            )
                            drawArc(
                                color = Color(0xFF533F39).copy(alpha = 0.25f),
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = Offset(0f, 0f),
                                size = Size(size.width, size.height),
                                style = Stroke(width = 2f)
                            )
                            // Delicate slice accent dot near rim
                            val midRad = ((idx * sweep - 90f) * PI / 180.0)
                            val dotX = center.x + (cos(midRad) * radius * 0.68f).toFloat()
                            val dotY = center.y + (sin(midRad) * radius * 0.68f).toFloat()
                            drawCircle(
                                color = when {
                                    slice.diamondBonus > 0 -> Color(0xFF6B5D96)
                                    slice.snackId != null -> Color(0xFFD47A8F)
                                    else -> Color(0xFFB07D3E)
                                },
                                radius = 7f,
                                center = Offset(dotX, dotY)
                            )
                        }
                        // Outer warm rim ring
                        drawCircle(
                            color = Color(0xFF533F39),
                            radius = radius,
                            style = Stroke(width = 4f)
                        )
                    }

                    // Center glossy knob
                    Surface(
                        shape = CircleShape,
                        color = PorcelainWhite,
                        border = BorderStroke(2.dp, DustyRose),
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = HoneyVanilla,
                            modifier = Modifier.padding(11.dp)
                        )
                    }

                    // Top pointer triangle
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .size(width = 24.dp, height = 22.dp)
                    ) {
                        val p = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(size.width, 0f)
                            lineTo(size.width / 2f, size.height)
                            close()
                        }
                        drawPath(p, color = Color(0xFFD47A8F))
                    }
                }

                // Slice legend pills (clean, legible Persian labels)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    slices.chunked(4).forEach { row ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { sl ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(sl.colorHex),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = sl.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                        color = WarmCocoa,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = !lastWheelMessage.isNullOrBlank(), enter = fadeIn() + scaleIn()) {
                    Surface(shape = RoundedCornerShape(14.dp), color = SageMist) {
                        Text(
                            text = lastWheelMessage.orEmpty(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = WarmCocoa,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                val hasFree = state.freeSpinsLeft > 0
                Button(
                    onClick = {
                        if (isSpinning) return@Button
                        onPrepareSpin()
                            .onSuccess { slice ->
                                isSpinning = true
                                lastWheelMessage = null
                                scope.launch {
                                    val baseMod = wheelRotation.value % 360f
                                    val targetAngleWithin360 = (360f - slice.index * sweep) % 360f
                                    val delta = 360f * 5f + ((targetAngleWithin360 - baseMod + 360f) % 360f)
                                    wheelRotation.animateTo(
                                        targetValue = wheelRotation.value + delta,
                                        animationSpec = tween(durationMillis = 3_200, easing = FastOutSlowInEasing)
                                    )
                                    val msg = onFinishSpin(slice)
                                    lastWheelMessage = msg
                                    isSpinning = false
                                }
                            }
                            .onFailure { onNotify(it.message ?: "سکه کافی نیست") }
                    },
                    enabled = !isSpinning,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DustyRose),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when {
                            isSpinning -> "در حال چرخش..."
                            hasFree -> "چرخش رایگان شانس! (×${state.freeSpinsLeft})"
                            else -> "چرخاندن گردونه (${WorldConstants.WHEEL_SPIN_COST} سکه)"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // Blind Gift Box Card
        GlassVanillaCard(modifier = Modifier.fillMaxWidth(), containerColor = PorcelainWhite) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = BlushMist,
                    modifier = Modifier
                        .size(74.dp)
                        .graphicsLayer { scaleX = boxBounce; scaleY = boxBounce }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = "جعبه هدیه سورپرایز",
                        tint = DustyRoseDeep,
                        modifier = Modifier.padding(18.dp)
                    )
                }
                Text(
                    text = "جعبه هدیه سورپرایز",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = WarmCocoa
                )
                Text(
                    text = "لباس حیوانات، دکور اتاقک یا استیکر کمیاب هدیه بگیر! آیتم‌های نداشته در اولویت هستند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TaupeMuted,
                    textAlign = TextAlign.Center
                )

                AnimatedVisibility(visible = lastBoxPrize != null, enter = fadeIn() + scaleIn()) {
                    lastBoxPrize?.let { prize ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (prize.isRare) LavenderMist else HoneyMist,
                            border = BorderStroke(1.dp, if (prize.isRare) LavenderHaze else ChampagneBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(prize.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = WarmCocoa)
                                Text(prize.subtitle, style = MaterialTheme.typography.labelSmall, color = TaupeMuted)
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            scope.launch {
                                onOpenBlindBox(false)
                                    .onSuccess { prize ->
                                        isOpeningBox = true
                                        delay(320L)
                                        lastBoxPrize = prize
                                        isOpeningBox = false
                                    }
                                    .onFailure { onNotify(it.message ?: "سکه کافی نیست") }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HoneyMist, contentColor = HoneyDeep),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.MonetizationOn, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${WorldConstants.COIN_BOX_COST} سکه", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    Button(
                        onClick = {
                            scope.launch {
                                onOpenBlindBox(true)
                                    .onSuccess { prize ->
                                        isOpeningBox = true
                                        delay(320L)
                                        lastBoxPrize = prize
                                        isOpeningBox = false
                                    }
                                    .onFailure { onNotify(it.message ?: "الماس کافی نیست") }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LavenderMist, contentColor = LavenderDeep),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Diamond, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${WorldConstants.DIAMOND_BOX_COST} الماس", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }

        // Collectible stickers shelf
        GlassVanillaCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "کلکسیون استیکرها (${state.ownedStickers.size}/${CollectibleSticker.entries.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = WarmCocoa
                )
                CollectibleSticker.entries.chunked(3).forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { st ->
                            val owned = state.ownedStickers.contains(st.id)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (owned) (if (st.isRare) LavenderMist else BlushMist) else VanillaCream,
                                border = BorderStroke(1.dp, ChampagneBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = st.labelFa,
                                        tint = if (owned) (if (st.isRare) LavenderDeep else DustyRoseDeep) else TaupeMuted.copy(alpha = 0.35f),
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (owned) st.labelFa else "قفل است",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (owned) WarmCocoa else TaupeMuted,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
