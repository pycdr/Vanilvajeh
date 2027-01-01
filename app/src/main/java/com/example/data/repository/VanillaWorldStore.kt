package com.example.data.repository

import android.content.Context
import com.example.data.model.BoxPrizeResult
import com.example.data.model.CollectibleSticker
import com.example.data.model.CritterAccessory
import com.example.data.model.CritterCareState
import com.example.data.model.CritterSnack
import com.example.data.model.RewardFeedbackEvent
import com.example.data.model.RoomDecor
import com.example.data.model.VanillaWorldState
import com.example.data.model.WheelSlice
import com.example.data.model.WorldConstants
import com.example.domain.LeitnerScheduler
import com.example.graphics.ChubbyCritter
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.random.Random

/**
 * Offline JSON-backed SharedPreferences store for coins, daily diamond streaks,
 * streak freeze shields, cozy critter sanctuary, shop inventory, lucky wheel, and mini-game records.
 * Kept independent from Room so existing vocabulary & Leitner progress remain 100% untouched.
 */
class VanillaWorldStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val adapter = moshi.adapter(VanillaWorldState::class.java)

    private val _state = MutableStateFlow(loadState())
    val state: StateFlow<VanillaWorldState> = _state.asStateFlow()

    companion object {
        private const val PREFS_NAME = "vanilvazhe_world_prefs"
        private const val KEY_STATE_JSON = "world_state_json"
    }

    private fun loadState(): VanillaWorldState {
        val raw = prefs.getString(KEY_STATE_JSON, null) ?: return VanillaWorldState()
        return runCatching { adapter.fromJson(raw) }.getOrNull() ?: VanillaWorldState()
    }

    private fun save(newState: VanillaWorldState) {
        _state.value = newState
        prefs.edit().putString(KEY_STATE_JSON, adapter.toJson(newState)).apply()
    }

    private fun daysBetween(olderKey: String, newerKey: String): Int {
        if (olderKey.isBlank() || newerKey.isBlank()) return 999
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return runCatching {
            val d1 = fmt.parse(olderKey)?.time ?: return 999
            val d2 = fmt.parse(newerKey)?.time ?: return 999
            TimeUnit.MILLISECONDS.toDays(d2 - d1).toInt()
        }.getOrDefault(999)
    }

    /**
     * Awards coins for every Leitner review (+20 recalled, +5 practice) and grants
     * daily streak diamonds (1 on Day 1 up to 7/day max) on the first study of the day.
     * Automatically consumes Streak Freeze Shields if the user missed days!
     */
    fun recordStudyReview(recalled: Boolean, nowMs: Long = System.currentTimeMillis()): RewardFeedbackEvent {
        val current = _state.value
        val today = LeitnerScheduler.todayKey(nowMs)
        val coinGain = if (recalled) WorldConstants.COINS_RECALLED else WorldConstants.COINS_PRACTICE

        var newStreak = current.currentStreak
        var newShields = current.streakShields
        var shieldsConsumed = 0
        var diamondsEarned = 0
        var lastDiamondClaim = current.lastDiamondClaimDayKey
        var lastDailyAmt = current.lastDailyDiamondEarned
        var bannerMsg: String? = null

        if (current.lastDiamondClaimDayKey != today) {
            val gap = daysBetween(current.lastStudyDayKey, today)
            when {
                current.lastStudyDayKey.isBlank() || current.currentStreak == 0 -> {
                    newStreak = 1
                }
                gap == 0 -> {
                    newStreak = current.currentStreak.coerceAtLeast(1)
                }
                gap == 1 -> {
                    newStreak = current.currentStreak + 1
                }
                gap > 1 -> {
                    val missedDays = gap - 1
                    if (newShields >= missedDays) {
                        newShields -= missedDays
                        shieldsConsumed = missedDays
                        newStreak = current.currentStreak + 1
                        bannerMsg = "سپر محافظ فعال شد و زنجیره $newStreak روزه‌ات حفظ شد!"
                    } else {
                        newStreak = 1
                    }
                }
            }
            diamondsEarned = newStreak.coerceIn(1, WorldConstants.MAX_DAILY_DIAMONDS)
            lastDiamondClaim = today
            lastDailyAmt = diamondsEarned
            if (bannerMsg == null) {
                bannerMsg = "روز $newStreak پیوستگی! +$diamondsEarned الماس روزانه گرفتی"
            }
        }

        val updated = current.copy(
            coins = current.coins + coinGain,
            diamonds = current.diamonds + diamondsEarned,
            currentStreak = newStreak,
            bestStreak = maxOf(current.bestStreak, newStreak),
            lastStudyDayKey = today,
            lastDiamondClaimDayKey = lastDiamondClaim,
            lastDailyDiamondEarned = lastDailyAmt,
            streakShields = newShields
        )
        save(updated)

        return RewardFeedbackEvent(
            coinsEarned = coinGain,
            recalled = recalled,
            diamondsEarned = diamondsEarned,
            newStreak = newStreak,
            shieldsConsumed = shieldsConsumed,
            message = bannerMsg
        )
    }

    fun selectActiveCritter(critter: ChubbyCritter) {
        save(_state.value.copy(activeCritterName = critter.name))
    }

    fun petActiveCritter(): String {
        val current = _state.value
        val critter = current.activeCritter
        val care = current.careFor(critter)
        val newCare = care.copy(happiness = (care.happiness + 8).coerceAtMost(100))
        val updatedCareMap = current.careMap.toMutableMap().apply { put(critter.name, newCare) }
        save(current.copy(careMap = updatedCareMap))
        return critter.greetings.random()
    }

    fun feedActiveCritter(snack: CritterSnack): Result<String> {
        val current = _state.value
        val count = current.snackCount(snack)
        if (count <= 0) {
            return Result.failure(IllegalStateException("از ${snack.labelFa} نداری؛ اول از فروشگاه بخر!"))
        }
        val critter = current.activeCritter
        val care = current.careFor(critter)
        val newCare = care.copy(
            fullness = (care.fullness + snack.fullnessGain).coerceAtMost(100),
            happiness = (care.happiness + snack.happinessGain).coerceAtMost(100)
        )
        val updatedSnacks = current.snacksInventory.toMutableMap().apply {
            val left = count - 1
            if (left <= 0) remove(snack.id) else put(snack.id, left)
        }
        val updatedCareMap = current.careMap.toMutableMap().apply { put(critter.name, newCare) }
        save(current.copy(snacksInventory = updatedSnacks, careMap = updatedCareMap))
        return Result.success("یام‌یام! ${critter.persianName} خیلی از ${snack.labelFa} خوشش اومد!")
    }

    fun buySnack(snack: CritterSnack): Result<String> {
        val current = _state.value
        if (current.coins < snack.coinPrice) {
            return Result.failure(IllegalStateException("سکه کافی نیست (${snack.coinPrice} سکه لازمه)."))
        }
        val updatedSnacks = current.snacksInventory.toMutableMap().apply {
            put(snack.id, (this[snack.id] ?: 0) + 1)
        }
        save(current.copy(coins = current.coins - snack.coinPrice, snacksInventory = updatedSnacks))
        return Result.success("${snack.labelFa} به کوله خوراکی اضافه شد!")
    }

    fun buyAccessory(accessory: CritterAccessory): Result<String> {
        val current = _state.value
        if (current.ownedAccessories.contains(accessory.id)) {
            return Result.failure(IllegalStateException("این اکسسوری رو قبلاً باز کردی!"))
        }
        val updated = if (accessory.usesDiamonds) {
            if (current.diamonds < accessory.diamondPrice) {
                return Result.failure(IllegalStateException("الماس کافی نیست (${accessory.diamondPrice} الماس لازمه)."))
            }
            current.copy(
                diamonds = current.diamonds - accessory.diamondPrice,
                ownedAccessories = current.ownedAccessories + accessory.id
            )
        } else {
            if (current.coins < accessory.coinPrice) {
                return Result.failure(IllegalStateException("سکه کافی نیست (${accessory.coinPrice} سکه لازمه)."))
            }
            current.copy(
                coins = current.coins - accessory.coinPrice,
                ownedAccessories = current.ownedAccessories + accessory.id
            )
        }
        // Automatically equip onto the currently active critter for instant delight!
        val equipped = updated.equippedAccessories.toMutableMap().apply {
            put(updated.activeCritterName, accessory.id)
        }
        save(updated.copy(equippedAccessories = equipped))
        return Result.success("${accessory.labelFa} خریداری شد و به تن ${updated.activeCritter.persianName} رفت!")
    }

    fun toggleEquipAccessory(critter: ChubbyCritter, accessoryId: String) {
        val current = _state.value
        if (!current.ownedAccessories.contains(accessoryId)) return
        val equipped = current.equippedAccessories.toMutableMap()
        if (equipped[critter.name] == accessoryId) {
            equipped.remove(critter.name)
        } else {
            equipped[critter.name] = accessoryId
        }
        save(current.copy(equippedAccessories = equipped))
    }

    fun buyDecor(decor: RoomDecor): Result<String> {
        val current = _state.value
        if (current.ownedDecor.contains(decor.id)) {
            return Result.failure(IllegalStateException("این دکور رو قبلاً گرفتی!"))
        }
        val updated = if (decor.usesDiamonds) {
            if (current.diamonds < decor.diamondPrice) {
                return Result.failure(IllegalStateException("الماس کافی نیست (${decor.diamondPrice} الماس لازمه)."))
            }
            current.copy(
                diamonds = current.diamonds - decor.diamondPrice,
                ownedDecor = current.ownedDecor + decor.id,
                activeDecor = (current.activeDecor + decor.id).distinct()
            )
        } else {
            if (current.coins < decor.coinPrice) {
                return Result.failure(IllegalStateException("سکه کافی نیست (${decor.coinPrice} سکه لازمه)."))
            }
            current.copy(
                coins = current.coins - decor.coinPrice,
                ownedDecor = current.ownedDecor + decor.id,
                activeDecor = (current.activeDecor + decor.id).distinct()
            )
        }
        save(updated)
        return Result.success("${decor.labelFa} در اتاقک دنج قرار گرفت!")
    }

    fun toggleDecor(decorId: String) {
        val current = _state.value
        if (!current.ownedDecor.contains(decorId)) return
        val next = if (current.activeDecor.contains(decorId)) {
            current.activeDecor - decorId
        } else {
            current.activeDecor + decorId
        }
        save(current.copy(activeDecor = next))
    }

    fun buyStreakShield(): Result<String> {
        val current = _state.value
        if (current.streakShields >= WorldConstants.MAX_SHIELD_COUNT) {
            return Result.failure(IllegalStateException("حداکثر ${WorldConstants.MAX_SHIELD_COUNT} سپر محافظ می‌تونی نگه داری."))
        }
        if (current.diamonds < WorldConstants.SHIELD_DIAMOND_PRICE) {
            return Result.failure(IllegalStateException("الماس کافی نیست (${WorldConstants.SHIELD_DIAMOND_PRICE} الماس لازمه)."))
        }
        save(
            current.copy(
                diamonds = current.diamonds - WorldConstants.SHIELD_DIAMOND_PRICE,
                streakShields = current.streakShields + 1
            )
        )
        return Result.success("سپر محافظ زنجیره فعال شد! (${current.streakShields + 1}/${WorldConstants.MAX_SHIELD_COUNT})")
    }

    /** Picks a weighted lucky wheel slice and deducts spin cost (or consumes free spin). */
    fun prepareLuckySpin(): Result<WheelSlice> {
        val current = _state.value
        val useFree = current.freeSpinsLeft > 0
        if (!useFree && current.coins < WorldConstants.WHEEL_SPIN_COST) {
            return Result.failure(IllegalStateException("برای چرخش گردونه ${WorldConstants.WHEEL_SPIN_COST} سکه لازمه."))
        }
        val pool = WorldConstants.WHEEL_SLICES
        val totalWeight = pool.sumOf { it.weight }
        var roll = Random.nextInt(totalWeight)
        var picked = pool.first()
        for (slice in pool) {
            roll -= slice.weight
            if (roll < 0) {
                picked = slice
                break
            }
        }
        val updated = current.copy(
            coins = if (useFree) current.coins else current.coins - WorldConstants.WHEEL_SPIN_COST,
            freeSpinsLeft = if (useFree) current.freeSpinsLeft - 1 else current.freeSpinsLeft,
            spinCount = current.spinCount + 1
        )
        save(updated)
        return Result.success(picked)
    }

    /** Commits reward once the wheel animation lands on [slice]. */
    fun grantWheelSliceReward(slice: WheelSlice): String {
        val current = _state.value
        val updatedSnacks = current.snacksInventory.toMutableMap()
        if (slice.snackId != null && slice.snackQty > 0) {
            updatedSnacks[slice.snackId] = (updatedSnacks[slice.snackId] ?: 0) + slice.snackQty
        }
        save(
            current.copy(
                coins = current.coins + slice.coinBonus,
                diamonds = current.diamonds + slice.diamondBonus,
                snacksInventory = updatedSnacks
            )
        )
        return "تبریک! جایزه «${slice.label}» به کیف پولت اضافه شد!"
    }

    /** Opens a surprise blind gift box with coins or diamonds. Prioritizes unowned items! */
    fun openBlindBox(useDiamonds: Boolean): Result<BoxPrizeResult> {
        val current = _state.value
        val updatedBase = if (useDiamonds) {
            if (current.diamonds < WorldConstants.DIAMOND_BOX_COST) {
                return Result.failure(IllegalStateException("برای جعبه الماسی ${WorldConstants.DIAMOND_BOX_COST} الماس لازمه."))
            }
            current.copy(diamonds = current.diamonds - WorldConstants.DIAMOND_BOX_COST)
        } else {
            if (current.coins < WorldConstants.COIN_BOX_COST) {
                return Result.failure(IllegalStateException("برای جعبه سورپرایز ${WorldConstants.COIN_BOX_COST} سکه لازمه."))
            }
            current.copy(coins = current.coins - WorldConstants.COIN_BOX_COST)
        }

        val unownedAcc = CritterAccessory.entries.filter {
            !updatedBase.ownedAccessories.contains(it.id) && (useDiamonds || !it.usesDiamonds)
        }
        val unownedDecor = RoomDecor.entries.filter {
            !updatedBase.ownedDecor.contains(it.id) && (useDiamonds || !it.usesDiamonds)
        }
        val unownedStickers = CollectibleSticker.entries.filter {
            !updatedBase.ownedStickers.contains(it.id) && (useDiamonds || !it.isRare)
        }

        val roll = Random.nextInt(100)
        return when {
            unownedAcc.isNotEmpty() && roll < 42 -> {
                val item = unownedAcc.random()
                val eq = updatedBase.equippedAccessories.toMutableMap().apply {
                    put(updatedBase.activeCritterName, item.id)
                }
                save(updatedBase.copy(ownedAccessories = updatedBase.ownedAccessories + item.id, equippedAccessories = eq))
                Result.success(BoxPrizeResult(item.labelFa, "اکسسوری جدید برای حیوانات تپلی!", isRare = item.isRare))
            }
            unownedDecor.isNotEmpty() && roll < 68 -> {
                val item = unownedDecor.random()
                save(
                    updatedBase.copy(
                        ownedDecor = updatedBase.ownedDecor + item.id,
                        activeDecor = (updatedBase.activeDecor + item.id).distinct()
                    )
                )
                Result.success(BoxPrizeResult(item.labelFa, "دکور دنج جدید برای اتاقک!", isRare = item.isRare))
            }
            unownedStickers.isNotEmpty() && roll < 88 -> {
                val st = unownedStickers.random()
                save(updatedBase.copy(ownedStickers = updatedBase.ownedStickers + st.id))
                Result.success(BoxPrizeResult("استیکر ${st.labelFa}", "به کلکسیون استیکرها اضافه شد!", isRare = st.isRare))
            }
            else -> {
                val refund = if (useDiamonds) 110 else 65
                val snack = if (useDiamonds) CritterSnack.BAMBOO_TEA else CritterSnack.HONEY_COOKIE
                val updatedSnacks = updatedBase.snacksInventory.toMutableMap().apply {
                    put(snack.id, (this[snack.id] ?: 0) + 2)
                }
                save(updatedBase.copy(coins = updatedBase.coins + refund, snacksInventory = updatedSnacks))
                Result.success(
                    BoxPrizeResult(
                        "+$refund سکه و ۲× ${snack.labelFa}",
                        "جایزه ویژه خوراکی و سکه!",
                        isRare = useDiamonds,
                        coinRefund = refund
                    )
                )
            }
        }
    }

    fun tryStartMiniGame(nowMs: Long = System.currentTimeMillis()): Result<Boolean> {
        val current = _state.value
        val today = LeitnerScheduler.todayKey(nowMs)
        val isFree = current.isFreeGameAvailable(today)
        if (isFree) {
            save(current.copy(lastFreeGameDayKey = today))
            return Result.success(true)
        }
        if (current.coins < WorldConstants.MINI_GAME_COST) {
            return Result.failure(IllegalStateException("برای شروع مینی‌بازی ${WorldConstants.MINI_GAME_COST} سکه لازمه."))
        }
        save(current.copy(coins = current.coins - WorldConstants.MINI_GAME_COST))
        return Result.success(false)
    }

    fun finishMiniGame(score: Int, correctCount: Int): Pair<Int, Boolean> {
        val current = _state.value
        val rewardCoins = correctCount * WorldConstants.MINI_GAME_COIN_PER_CORRECT + (if (score >= 120) 15 else 0)
        val isRecord = score > current.miniGameHighScore
        save(
            current.copy(
                coins = current.coins + rewardCoins,
                miniGameHighScore = maxOf(current.miniGameHighScore, score),
                miniGameRoundsPlayed = current.miniGameRoundsPlayed + 1
            )
        )
        return rewardCoins to isRecord
    }
}
