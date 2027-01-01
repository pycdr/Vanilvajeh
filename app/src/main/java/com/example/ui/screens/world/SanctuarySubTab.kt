package com.example.ui.screens.world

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CritterAccessory
import com.example.data.model.CritterSnack
import com.example.data.model.RoomDecor
import com.example.data.model.VanillaWorldState
import com.example.graphics.ChubbyCritter
import com.example.ui.components.GlassVanillaCard
import com.example.ui.theme.BlushMist
import com.example.ui.theme.BotanicalSage
import com.example.ui.theme.BotanicalSageDeep
import com.example.ui.theme.ChampagneBorder
import com.example.ui.theme.DustyRose
import com.example.ui.theme.DustyRoseDeep
import com.example.ui.theme.HoneyMist
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PorcelainWhite
import com.example.ui.theme.SageMist
import com.example.ui.theme.TaupeMuted
import com.example.ui.theme.VanillaCream
import com.example.ui.theme.WarmCocoa
import kotlinx.coroutines.delay

@Composable
fun SanctuarySubTab(
    state: VanillaWorldState,
    onSelectCritter: (ChubbyCritter) -> Unit,
    onPetCritter: () -> String,
    onFeedSnack: (CritterSnack) -> Result<String>,
    onToggleAccessory: (ChubbyCritter, String) -> Unit,
    onToggleDecor: (String) -> Unit,
    onGoToShop: () -> Unit
) {
    val active = state.activeCritter
    val care = state.careFor(active)
    val equippedId = state.accessoryFor(active)
    var isHappy by remember { mutableStateOf(false) }
    var speech by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isHappy, speech) {
        if (isHappy || speech != null) {
            delay(2_400L)
            isHappy = false
            speech = null
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Live interactive sanctuary scene
        CritterSanctuaryScene(
            critter = active,
            accessoryId = equippedId,
            activeDecor = state.activeDecor,
            isHappy = isHappy,
            speechText = speech,
            onPet = {
                speech = onPetCritter()
                isHappy = true
            }
        )

        // Active critter care meters
        GlassVanillaCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = active.persianName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = WarmCocoa
                    )
                    Button(
                        onClick = {
                            speech = onPetCritter()
                            isHappy = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DustyRose),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Favorite, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ناز کردن", style = MaterialTheme.typography.labelMedium)
                    }
                }
                CareMeterRow("شادی", care.happiness, DustyRose, BlushMist, Icons.Rounded.Favorite)
                CareMeterRow("سیری", care.fullness, BotanicalSage, SageMist, Icons.Rounded.Restaurant)
            }
        }

        // Feed snacks row
        GlassVanillaCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "خوراکی دادن",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = WarmCocoa
                    )
                    OutlinedButton(
                        onClick = onGoToShop,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ChampagneBorder),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Rounded.Storefront, null, modifier = Modifier.size(15.dp), tint = DustyRoseDeep)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("خرید خوراکی", style = MaterialTheme.typography.labelSmall, color = DustyRoseDeep)
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(CritterSnack.entries) { snack ->
                        val qty = state.snackCount(snack)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (qty > 0) Color(snack.accentHex) else VanillaCream,
                            border = BorderStroke(1.dp, if (qty > 0) ChampagneBorder else ChampagneBorder.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .width(104.dp)
                                .clickable {
                                    onFeedSnack(snack)
                                        .onSuccess { msg ->
                                            speech = msg
                                            isHappy = true
                                        }
                                        .onFailure { err ->
                                            speech = err.message
                                        }
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                SnackVectorCanvas(snack.id, modifier = Modifier.size(46.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = snack.labelFa,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = WarmCocoa,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (qty > 0) "موجودی: $qty" else "تمام شده",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (qty > 0) BotanicalSageDeep else TaupeMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // Choose which of the 8 chubby friends hangs out in the room
        GlassVanillaCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "انتخاب دوست تپلی",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = WarmCocoa
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(ChubbyCritter.entries) { critter ->
                        val selected = critter == active
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) BlushMist else VanillaCream,
                            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) DustyRose else ChampagneBorder),
                            modifier = Modifier
                                .width(88.dp)
                                .clickable {
                                    onSelectCritter(critter)
                                    speech = critter.greetings.random()
                                    isHappy = true
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CritterAvatarCanvas(
                                    critter = critter,
                                    accessoryId = state.accessoryFor(critter),
                                    modifier = Modifier.size(54.dp),
                                    isHappy = selected
                                )
                                Text(
                                    text = critter.persianName.replace(" تپلی", ""),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                                    color = WarmCocoa
                                )
                            }
                        }
                    }
                }
            }
        }

        // Wardrobe & decor toggles
        GlassVanillaCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "کمد لباس و دکور اتاقک",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = WarmCocoa
                )
                val ownedAcc = CritterAccessory.entries.filter { state.ownedAccessories.contains(it.id) }
                val ownedDec = RoomDecor.entries.filter { state.ownedDecor.contains(it.id) }

                if (ownedAcc.isEmpty() && ownedDec.isEmpty()) {
                    Text(
                        text = "هنوز اکسسوری یا دکوری نداری! از فروشگاه یا جعبه سورپرایز اولین لباس را بگیر تا همین لباس را روی حیوانات گوشه صفحه هم ببینی.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TaupeMuted
                    )
                } else {
                    if (ownedAcc.isNotEmpty()) {
                        Text("لباس‌های ${active.persianName}:", style = MaterialTheme.typography.labelMedium, color = TaupeMuted)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ownedAcc) { acc ->
                                val wearing = equippedId == acc.id
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (wearing) HoneyMist else PorcelainWhite,
                                    border = BorderStroke(1.dp, if (wearing) DustyRose else ChampagneBorder),
                                    modifier = Modifier.clickable { onToggleAccessory(active, acc.id) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        AccessoryPreviewCanvas(acc.id, modifier = Modifier.size(30.dp))
                                        Text(acc.labelFa, style = MaterialTheme.typography.labelSmall, color = WarmCocoa)
                                        if (wearing) Icon(Icons.Rounded.Check, null, tint = DustyRoseDeep, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                    if (ownedDec.isNotEmpty()) {
                        Text("دکورهای اتاقک:", style = MaterialTheme.typography.labelMedium, color = TaupeMuted)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ownedDec) { dec ->
                                val placed = state.activeDecor.contains(dec.id)
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (placed) LavenderMist else PorcelainWhite,
                                    border = BorderStroke(1.dp, if (placed) DustyRose else ChampagneBorder),
                                    modifier = Modifier.clickable { onToggleDecor(dec.id) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        DecorPreviewCanvas(dec.id, modifier = Modifier.size(30.dp))
                                        Text(dec.labelFa, style = MaterialTheme.typography.labelSmall, color = WarmCocoa)
                                        if (placed) Icon(Icons.Rounded.Check, null, tint = BotanicalSageDeep, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CareMeterRow(
    label: String,
    value: Int,
    color: Color,
    trackColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(trackColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
        }
        Text(label, style = MaterialTheme.typography.labelMedium, color = WarmCocoa, modifier = Modifier.width(38.dp))
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            color = color,
            trackColor = trackColor,
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Text("$value%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = TaupeMuted)
    }
}
