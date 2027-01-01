package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.RectF
import com.example.graphics.ChubbyCritter
import com.example.graphics.ChubbyCritterRenderer
import com.example.ui.theme.PorcelainWhite
import com.example.ui.theme.WarmCocoa
import kotlinx.coroutines.delay
import kotlin.random.Random

private enum class PeekCorner(
    val alignment: Alignment,
    val horizontalEdge: Boolean,
    val fromStart: Boolean,
    val paddingStart: Dp = 0.dp,
    val paddingEnd: Dp = 0.dp,
    val paddingTop: Dp = 0.dp,
    val paddingBottom: Dp = 0.dp
) {
    BOTTOM_END(Alignment.BottomEnd, horizontalEdge = false, fromStart = false, paddingEnd = 10.dp, paddingBottom = 2.dp),
    BOTTOM_START(Alignment.BottomStart, horizontalEdge = false, fromStart = true, paddingStart = 10.dp, paddingBottom = 2.dp),
    SIDE_LOWER_END(Alignment.BottomEnd, horizontalEdge = true, fromStart = false, paddingEnd = 0.dp, paddingBottom = 112.dp),
    SIDE_LOWER_START(Alignment.BottomStart, horizontalEdge = true, fromStart = true, paddingStart = 0.dp, paddingBottom = 112.dp),
    UPPER_END(Alignment.TopEnd, horizontalEdge = true, fromStart = false, paddingEnd = 0.dp, paddingTop = 86.dp)
}

/**
 * Playful non-blocking overlay that invites random chubby, roly-poly pastel critters
 * (lizard, chick, cat, panda, bunny, frog, hamster, penguin) to peek in around corners.
 * Tapping a visitor triggers a joyful bounce, happy eyes, sparkles & a sweet Persian cheer!
 */
@Composable
fun ChubbyCritterOverlay(
    modifier: Modifier = Modifier,
    avoidBottomArea: Boolean = false,
    equippedAccessories: Map<ChubbyCritter, String> = emptyMap()
) {
    var activeCritter by remember { mutableStateOf<ChubbyCritter?>(null) }
    var activeCorner by remember { mutableStateOf(PeekCorner.BOTTOM_END) }
    var isVisible by remember { mutableStateOf(false) }
    var isHappy by remember { mutableStateOf(false) }
    var greeting by remember { mutableStateOf("") }
    var visitTick by remember { mutableIntStateOf(0) }
    var lastCorner by remember { mutableStateOf<PeekCorner?>(null) }

    // Shuffle bag so every adorable critter visits before repeating
    val shuffleBag = remember { mutableListOf<ChubbyCritter>() }

    fun nextCritter(): ChubbyCritter {
        if (shuffleBag.isEmpty()) {
            shuffleBag.addAll(ChubbyCritter.entries.shuffled())
        }
        return shuffleBag.removeAt(0)
    }

    // Random visit loop (gentle cadence, never intrusive)
    LaunchedEffect(Unit) {
        delay(3_800L) // First friendly visitor arrives shortly after launch!
        while (true) {
            val critter = nextCritter()
            val candidateCorners = if (avoidBottomArea) {
                listOf(PeekCorner.SIDE_LOWER_START, PeekCorner.SIDE_LOWER_END, PeekCorner.UPPER_END)
            } else {
                PeekCorner.entries
            }
            val pickCorner = candidateCorners.filter { it != lastCorner }.random()
            lastCorner = pickCorner

            activeCritter = critter
            activeCorner = pickCorner
            greeting = critter.greetings.random()
            isHappy = false
            isVisible = true
            visitTick++

            // Stay peeking warmly for 8 to 11.5 seconds
            val stayMs = Random.nextLong(8_000L, 11_500L)
            delay(stayMs)

            isVisible = false
            // Short calm pause before the next chubby friend pops in
            delay(Random.nextLong(8_500L, 14_500L))
        }
    }

    // Auto-clear happy bubble after a short celebration and shyly wave bye
    LaunchedEffect(isHappy, visitTick) {
        if (isHappy) {
            delay(2_800L)
            isHappy = false
            delay(700L)
            isVisible = false
        }
    }

    // Natural eye-blink cycle while a visitor is peeking
    var blinkProgress by remember { mutableStateOf(0f) }
    LaunchedEffect(isVisible) {
        while (isVisible) {
            delay(Random.nextLong(2_100L, 3_600L))
            blinkProgress = 1f
            delay(130L)
            blinkProgress = 0f
        }
    }

    val smoothBlink by animateFloatAsState(
        targetValue = blinkProgress,
        animationSpec = tween(durationMillis = 100),
        label = "critter_blink"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "critter_life")
    val breathe by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2_100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "critter_breathe"
    )
    val wag by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1_600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "critter_wag"
    )

    val hopOffsetY by animateFloatAsState(
        targetValue = if (isHappy) -14f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "critter_hop"
    )
    val happyScale by animateFloatAsState(
        targetValue = if (isHappy) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "critter_scale"
    )

    val critter = activeCritter
    Box(modifier = modifier.fillMaxSize()) {
        if (critter != null) {
            val enter = if (activeCorner.horizontalEdge) {
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> if (activeCorner.fromStart) -fullWidth else fullWidth },
                    animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessLow)
                ) + fadeIn(tween(300))
            } else {
                slideInVertically(
                    initialOffsetY = { fullHeight -> fullHeight },
                    animationSpec = spring(dampingRatio = 0.66f, stiffness = Spring.StiffnessLow)
                ) + fadeIn(tween(300))
            }
            val exit = if (activeCorner.horizontalEdge) {
                slideOutHorizontally(
                    targetOffsetX = { fullWidth -> if (activeCorner.fromStart) -fullWidth else fullWidth },
                    animationSpec = tween(420, easing = FastOutSlowInEasing)
                ) + fadeOut(tween(320))
            } else {
                slideOutVertically(
                    targetOffsetY = { fullHeight -> fullHeight },
                    animationSpec = tween(420, easing = FastOutSlowInEasing)
                ) + fadeOut(tween(320))
            }

            Box(
                modifier = Modifier
                    .align(activeCorner.alignment)
                    .padding(
                        start = activeCorner.paddingStart,
                        end = activeCorner.paddingEnd,
                        top = activeCorner.paddingTop,
                        bottom = activeCorner.paddingBottom
                    )
            ) {
                AnimatedVisibility(
                    visible = isVisible,
                    enter = enter,
                    exit = exit
                ) {
                    val colAlign = if (activeCorner.fromStart) Alignment.Start else Alignment.End
                    val peekRotation = when {
                        !activeCorner.horizontalEdge -> 0f
                        activeCorner.fromStart -> 12f
                        else -> -12f
                    }
                    val peekTranslateX = when {
                        !activeCorner.horizontalEdge -> 0.dp
                        activeCorner.fromStart -> (-10).dp
                        else -> 10.dp
                    }

                    Column(
                        horizontalAlignment = colAlign
                    ) {
                        // Cute tiny cheering speech bubble shown when tapped
                        AnimatedVisibility(
                            visible = isHappy && greeting.isNotEmpty(),
                            enter = fadeIn(tween(180)) + scaleIn(spring(dampingRatio = 0.6f)),
                            exit = fadeOut(tween(220)) + scaleOut()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = PorcelainWhite.copy(alpha = 0.96f),
                                border = BorderStroke(1.dp, Color(critter.accentHex).copy(alpha = 0.45f)),
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .padding(horizontal = 6.dp)
                                    .widthIn(max = 160.dp)
                            ) {
                                Text(
                                    text = greeting,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = WarmCocoa,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Box(
                            modifier = Modifier
                                .offset(x = peekTranslateX, y = hopOffsetY.dp)
                                .size(68.dp)
                                .graphicsLayer {
                                    scaleX = happyScale
                                    scaleY = happyScale
                                    rotationZ = peekRotation + if (isHappy) wag * 6f else wag * 1.8f
                                }
                                .semantics { contentDescription = critter.persianName }
                                .testTag("chubby_critter_visitor")
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    if (!isHappy) {
                                        greeting = critter.greetings.random()
                                        isHappy = true
                                    }
                                }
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
                                    accessoryId = equippedAccessories[critter]
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
