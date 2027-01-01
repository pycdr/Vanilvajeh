package com.example.ui.screens.world

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CritterAccessory
import com.example.data.model.CritterSnack
import com.example.data.model.RoomDecor
import com.example.data.model.VanillaWorldState
import com.example.data.model.WorldConstants
import com.example.ui.components.GlassVanillaCard
import com.example.ui.theme.BotanicalSage
import com.example.ui.theme.BotanicalSageDeep
import com.example.ui.theme.ChampagneBorder
import com.example.ui.theme.DustyRose
import com.example.ui.theme.HoneyDeep
import com.example.ui.theme.HoneyMist
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderHaze
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PorcelainWhite
import com.example.ui.theme.SageMist
import com.example.ui.theme.TaupeMuted
import com.example.ui.theme.WarmCocoa

@Composable
fun ShopSubTab(
    state: VanillaWorldState,
    onBuyShield: () -> Unit,
    onBuySnack: (CritterSnack) -> Unit,
    onBuyAccessory: (CritterAccessory) -> Unit,
    onBuyDecor: (RoomDecor) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Streak Freeze Shield Hero Card (Diamond purchase)
        GlassVanillaCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = LavenderMist.copy(alpha = 0.85f),
            borderColor = LavenderHaze.copy(alpha = 0.4f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = PorcelainWhite,
                    modifier = Modifier.size(58.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = "سپر محافظ",
                        tint = BotanicalSageDeep,
                        modifier = Modifier.padding(13.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "سپر محافظ زنجیره (${state.streakShields}/${WorldConstants.MAX_SHIELD_COUNT})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = WarmCocoa
                    )
                    Text(
                        text = "اگر یک روز مطالعه یادت رفت، به‌صورت خودکار مصرف میشه تا زنجیره و الماس روزانه‌ات حفظ بشه.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TaupeMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Button(
                        onClick = onBuyShield,
                        enabled = state.streakShields < WorldConstants.MAX_SHIELD_COUNT,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LavenderDeep),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Diamond, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (state.streakShields >= WorldConstants.MAX_SHIELD_COUNT) "ظرفیت پر است"
                            else "خرید با ${WorldConstants.SHIELD_DIAMOND_PRICE} الماس",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        // Snacks Shop
        ShopSectionTitle("خوراکی‌های خوشمزه حیوانات")
        CritterSnack.entries.chunked(2).forEach { rowItems ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowItems.forEach { snack ->
                    ShopItemCard(
                        title = snack.labelFa,
                        subtitle = "+${snack.happinessGain} شادی • موجودی ${state.snackCount(snack)}",
                        priceText = "${snack.coinPrice}",
                        isDiamond = false,
                        owned = false,
                        modifier = Modifier.weight(1f),
                        preview = { SnackVectorCanvas(snack.id, modifier = Modifier.size(54.dp)) },
                        onBuy = { onBuySnack(snack) }
                    )
                }
                if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }

        // Wearable Accessories Shop
        ShopSectionTitle("اکسسوری‌ها (روی سرک‌کشیدن هم دیده می‌شن!)")
        CritterAccessory.entries.chunked(2).forEach { rowItems ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowItems.forEach { acc ->
                    val owned = state.ownedAccessories.contains(acc.id)
                    ShopItemCard(
                        title = acc.labelFa,
                        subtitle = if (acc.isRare) "کمیاب و درخشان" else "لباس کیوت تپلی",
                        priceText = if (acc.usesDiamonds) "${acc.diamondPrice}" else "${acc.coinPrice}",
                        isDiamond = acc.usesDiamonds,
                        owned = owned,
                        modifier = Modifier.weight(1f),
                        preview = { AccessoryPreviewCanvas(acc.id, modifier = Modifier.size(56.dp)) },
                        onBuy = { onBuyAccessory(acc) }
                    )
                }
                if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }

        // Cozy Room Decor Shop
        ShopSectionTitle("دکورهای اتاقک دنج")
        RoomDecor.entries.chunked(2).forEach { rowItems ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowItems.forEach { dec ->
                    val owned = state.ownedDecor.contains(dec.id)
                    ShopItemCard(
                        title = dec.labelFa,
                        subtitle = if (dec.isRare) "دکور ویژه اتاقک" else "زیباسازی اتاقک",
                        priceText = if (dec.usesDiamonds) "${dec.diamondPrice}" else "${dec.coinPrice}",
                        isDiamond = dec.usesDiamonds,
                        owned = owned,
                        modifier = Modifier.weight(1f),
                        preview = { DecorPreviewCanvas(dec.id, modifier = Modifier.size(54.dp)) },
                        onBuy = { onBuyDecor(dec) }
                    )
                }
                if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ShopSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = WarmCocoa,
        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
    )
}

@Composable
private fun ShopItemCard(
    title: String,
    subtitle: String,
    priceText: String,
    isDiamond: Boolean,
    owned: Boolean,
    modifier: Modifier = Modifier,
    preview: @Composable () -> Unit,
    onBuy: () -> Unit
) {
    GlassVanillaCard(modifier = modifier, borderColor = ChampagneBorder) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            preview()
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = WarmCocoa,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TaupeMuted,
                maxLines = 1
            )
            if (owned) {
                Surface(shape = RoundedCornerShape(12.dp), color = SageMist) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = BotanicalSageDeep, modifier = Modifier.size(15.dp))
                        Text("داری!", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BotanicalSageDeep)
                    }
                }
            } else {
                Button(
                    onClick = onBuy,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDiamond) LavenderMist else HoneyMist,
                        contentColor = if (isDiamond) LavenderDeep else HoneyDeep
                    ),
                    border = BorderStroke(1.dp, if (isDiamond) LavenderHaze.copy(alpha = 0.35f) else Color(0xFFEFD9BA)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 5.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (isDiamond) Icons.Rounded.Diamond else Icons.Rounded.MonetizationOn,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$priceText ${if (isDiamond) "الماس" else "سکه"}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
