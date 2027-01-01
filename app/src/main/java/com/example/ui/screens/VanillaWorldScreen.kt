package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.BoxPrizeResult
import com.example.data.model.CritterAccessory
import com.example.data.model.CritterSnack
import com.example.data.model.MiniGameMode
import com.example.data.model.MiniGameSession
import com.example.data.model.RoomDecor
import com.example.data.model.VanillaWorldState
import com.example.data.model.WheelSlice
import com.example.graphics.ChubbyCritter
import com.example.ui.screens.world.LuckySubTab
import com.example.ui.screens.world.MiniGameSubTab
import com.example.ui.screens.world.SanctuarySubTab
import com.example.ui.screens.world.ShopSubTab
import com.example.ui.screens.world.WalletHudBar
import com.example.ui.theme.BlushMist
import com.example.ui.theme.ChampagneBorder
import com.example.ui.theme.DustyRose
import com.example.ui.theme.DustyRoseDeep
import com.example.ui.theme.PorcelainWhite
import com.example.ui.theme.TaupeMuted
import com.example.ui.theme.WarmCocoa

private enum class WorldSubTab(val labelFa: String, val icon: ImageVector) {
    SANCTUARY("اتاقک", Icons.Rounded.Pets),
    MINIGAME("مینی‌بازی", Icons.Rounded.SportsEsports),
    LUCKY("گردونه", Icons.Rounded.Casino),
    SHOP("فروشگاه", Icons.Rounded.Storefront)
}

@Composable
fun VanillaWorldScreen(
    state: VanillaWorldState,
    miniGameSession: MiniGameSession,
    onSelectCritter: (ChubbyCritter) -> Unit,
    onPetCritter: () -> String,
    onFeedSnack: (CritterSnack) -> Result<String>,
    onToggleAccessory: (ChubbyCritter, String) -> Unit,
    onToggleDecor: (String) -> Unit,
    onBuyShield: () -> Unit,
    onBuySnack: (CritterSnack) -> Unit,
    onBuyAccessory: (CritterAccessory) -> Unit,
    onBuyDecor: (RoomDecor) -> Unit,
    onPrepareSpin: () -> Result<WheelSlice>,
    onFinishSpin: (WheelSlice) -> String,
    onOpenBlindBox: (Boolean) -> Result<BoxPrizeResult>,
    onStartMiniGame: (MiniGameMode) -> Unit,
    onAnswerMiniGame: (Int) -> Unit,
    onExitMiniGame: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSubTab by rememberSaveable { mutableStateOf(WorldSubTab.SANCTUARY) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "دنیای وانیل",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = WarmCocoa
                    )
                    Text(
                        text = "با هر مرور، ۲۰ سکه یادگیری یا ۵ سکه تمرین بگیر؛ روزانه تا ۷ الماس پیوسته!",
                        style = MaterialTheme.typography.bodySmall,
                        color = TaupeMuted
                    )
                }
            }

            item {
                WalletHudBar(state = state)
            }

            // 4 pastel sub-tab pills
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WorldSubTab.entries.forEach { tab ->
                        val selected = tab == activeSubTab
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) BlushMist else PorcelainWhite.copy(alpha = 0.9f),
                            border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) DustyRose else ChampagneBorder),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("world_subtab_${tab.name.lowercase()}")
                                .clickable { activeSubTab = tab }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.labelFa,
                                    tint = if (selected) DustyRoseDeep else TaupeMuted,
                                    modifier = Modifier.size(19.dp)
                                )
                                Text(
                                    text = tab.labelFa,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) DustyRoseDeep else TaupeMuted
                                )
                            }
                        }
                    }
                }
            }

            item {
                AnimatedContent(
                    targetState = activeSubTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "world_subtab_switch"
                ) { sub ->
                    when (sub) {
                        WorldSubTab.SANCTUARY -> SanctuarySubTab(
                            state = state,
                            onSelectCritter = onSelectCritter,
                            onPetCritter = onPetCritter,
                            onFeedSnack = onFeedSnack,
                            onToggleAccessory = onToggleAccessory,
                            onToggleDecor = onToggleDecor,
                            onGoToShop = { activeSubTab = WorldSubTab.SHOP }
                        )
                        WorldSubTab.MINIGAME -> MiniGameSubTab(
                            state = state,
                            session = miniGameSession,
                            onStartGame = onStartMiniGame,
                            onAnswerQuestion = onAnswerMiniGame,
                            onExitGame = onExitMiniGame
                        )
                        WorldSubTab.LUCKY -> LuckySubTab(
                            state = state,
                            onPrepareSpin = onPrepareSpin,
                            onFinishSpin = onFinishSpin,
                            onOpenBlindBox = onOpenBlindBox,
                            onNotify = onNotify
                        )
                        WorldSubTab.SHOP -> ShopSubTab(
                            state = state,
                            onBuyShield = onBuyShield,
                            onBuySnack = onBuySnack,
                            onBuyAccessory = onBuyAccessory,
                            onBuyDecor = onBuyDecor
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
