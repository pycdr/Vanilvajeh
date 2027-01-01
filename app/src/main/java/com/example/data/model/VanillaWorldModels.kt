package com.example.data.model

import com.example.graphics.ChubbyCritter

enum class CritterSnack(
    val id: String,
    val labelFa: String,
    val coinPrice: Int,
    val fullnessGain: Int,
    val happinessGain: Int,
    val accentHex: Long
) {
    VANILLA_CONE("vanilla_cone", "بستنی وانیلی", 15, 18, 10, 0xFFF7E7CF),
    STRAWBERRY("strawberry", "توت‌فرنگی تازه", 20, 20, 14, 0xFFFCEAEF),
    HONEY_COOKIE("honey_cookie", "کلوچه عسلی", 30, 28, 18, 0xFFFBF2E4),
    BAMBOO_TEA("bamboo_tea", "چای بامبو دنج", 40, 32, 24, 0xFFE7F2ED);

    companion object {
        fun fromId(id: String): CritterSnack? = entries.find { it.id == id }
    }
}

enum class CritterAccessory(
    val id: String,
    val labelFa: String,
    val coinPrice: Int,
    val diamondPrice: Int,
    val isRare: Boolean = false
) {
    SPROUT_CLIP("sprout_clip", "گیره جوانه", 45, 0),
    ROSE_BOW("rose_bow", "پاپیون رز", 55, 0),
    DAISY_FLOWER("daisy_flower", "گل بابونه", 65, 0),
    ROUND_GLASSES("round_glasses", "عینک گرد", 75, 0),
    PASTEL_SCARF("pastel_scarf", "شال‌گردن پاستلی", 95, 0),
    PARTY_HAT("party_hat", "کلاه مهمانی", 110, 0),
    STAR_HEADBAND("star_headband", "هدبند ستاره‌ای", 0, 6, isRare = true),
    GOLDEN_CROWN("golden_crown", "تاج طلایی", 0, 10, isRare = true);

    val usesDiamonds: Boolean get() = diamondPrice > 0

    companion object {
        fun fromId(id: String): CritterAccessory? = entries.find { it.id == id }
    }
}

enum class RoomDecor(
    val id: String,
    val labelFa: String,
    val coinPrice: Int,
    val diamondPrice: Int,
    val isRare: Boolean = false
) {
    HEART_PILLOW("heart_pillow", "بالش قلبی", 70, 0),
    POTTED_PLANT("potted_plant", "گلدان سبز", 80, 0),
    COZY_BOOKS("cozy_books", "کتاب‌دنج", 90, 0),
    MOON_LAMP("moon_lamp", "چراغ خواب ماه", 0, 5, isRare = true);

    val usesDiamonds: Boolean get() = diamondPrice > 0

    companion object {
        fun fromId(id: String): RoomDecor? = entries.find { it.id == id }
    }
}

enum class CollectibleSticker(
    val id: String,
    val labelFa: String,
    val isRare: Boolean = false
) {
    STAR_TEA("star_tea", "چای ستاره‌ای"),
    PINK_CLOUD("pink_cloud", "ابر صورتی"),
    GOLDEN_QUILL("golden_quill", "پر طلایی"),
    MATCHA_HEART("matcha_heart", "قلب ماچا"),
    VANILLA_MOON("vanilla_moon", "ماه وانیلی", isRare = true),
    RAINBOW_GEM("rainbow_gem", "نگین رنگین", isRare = true);

    companion object {
        fun fromId(id: String): CollectibleSticker? = entries.find { it.id == id }
    }
}

data class CritterCareState(
    val fullness: Int = 72,
    val happiness: Int = 80
)

data class VanillaWorldState(
    val coins: Int = 60,
    val diamonds: Int = 2,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastStudyDayKey: String = "",
    val lastDiamondClaimDayKey: String = "",
    val lastDailyDiamondEarned: Int = 0,
    val streakShields: Int = 0,
    val freeSpinsLeft: Int = 1,
    val spinCount: Int = 0,
    val lastFreeGameDayKey: String = "",
    val activeCritterName: String = ChubbyCritter.CAT.name,
    val careMap: Map<String, CritterCareState> = emptyMap(),
    val snacksInventory: Map<String, Int> = mapOf(CritterSnack.VANILLA_CONE.id to 2),
    val ownedAccessories: List<String> = emptyList(),
    val equippedAccessories: Map<String, String> = emptyMap(),
    val ownedDecor: List<String> = emptyList(),
    val activeDecor: List<String> = emptyList(),
    val ownedStickers: List<String> = emptyList(),
    val miniGameHighScore: Int = 0,
    val miniGameRoundsPlayed: Int = 0
) {
    val activeCritter: ChubbyCritter
        get() = runCatching { ChubbyCritter.valueOf(activeCritterName) }.getOrDefault(ChubbyCritter.CAT)

    fun careFor(critter: ChubbyCritter): CritterCareState =
        careMap[critter.name] ?: CritterCareState()

    fun accessoryFor(critter: ChubbyCritter): String? =
        equippedAccessories[critter.name]

    fun snackCount(snack: CritterSnack): Int =
        snacksInventory[snack.id] ?: 0

    fun isFreeGameAvailable(todayKey: String): Boolean =
        lastFreeGameDayKey != todayKey

    val nextDailyDiamondReward: Int
        get() = (currentStreak + 1).coerceIn(1, 7)

    val equippedAccessoryMap: Map<ChubbyCritter, String>
        get() = ChubbyCritter.entries.mapNotNull { critter ->
            val acc = equippedAccessories[critter.name]
            if (acc.isNullOrBlank()) null else critter to acc
        }.toMap()
}

data class RewardFeedbackEvent(
    val id: Long = System.nanoTime(),
    val coinsEarned: Int,
    val recalled: Boolean,
    val diamondsEarned: Int = 0,
    val newStreak: Int = 0,
    val shieldsConsumed: Int = 0,
    val message: String? = null
)

data class WheelSlice(
    val index: Int,
    val label: String,
    val colorHex: Long,
    val coinBonus: Int = 0,
    val diamondBonus: Int = 0,
    val snackId: String? = null,
    val snackQty: Int = 0,
    val weight: Int = 10
)

data class BoxPrizeResult(
    val title: String,
    val subtitle: String,
    val isRare: Boolean = false,
    val coinRefund: Int = 0
)

enum class MiniGameMode(val labelFa: String, val subtitleFa: String) {
    EASY("آسان", "A2 و B1"),
    MEDIUM("متوسط", "B2 و C1"),
    HARD("چالشی", "تخصصی و پیشرفته"),
    LEITNER("لایتنر من", "واژگان در حال مرور")
}

data class MiniGameQuestion(
    val word: VocabWord,
    val options: List<String>,
    val correctIndex: Int
)

data class MiniGameSession(
    val isActive: Boolean = false,
    val isFinished: Boolean = false,
    val mode: MiniGameMode = MiniGameMode.EASY,
    val questions: List<MiniGameQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val remainingSeconds: Int = 45,
    val score: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val streakCombo: Int = 0,
    val bestCombo: Int = 0,
    val lastSelectedOption: Int? = null,
    val coinsRewarded: Int = 0,
    val isNewRecord: Boolean = false
) {
    val currentQuestion: MiniGameQuestion?
        get() = questions.getOrNull(currentIndex)
}

object WorldConstants {
    const val COINS_RECALLED = 20
    const val COINS_PRACTICE = 5
    const val MAX_DAILY_DIAMONDS = 7
    const val SHIELD_DIAMOND_PRICE = 12
    const val MAX_SHIELD_COUNT = 3
    const val WHEEL_SPIN_COST = 35
    const val COIN_BOX_COST = 80
    const val DIAMOND_BOX_COST = 8
    const val MINI_GAME_COST = 15
    const val MINI_GAME_DURATION_SEC = 45
    const val MINI_GAME_COIN_PER_CORRECT = 5

    val WHEEL_SLICES: List<WheelSlice> = listOf(
        WheelSlice(0, "۱۵ سکه", 0xFFFBF2E4, coinBonus = 15, weight = 18),
        WheelSlice(1, "بستنی ×۲", 0xFFFCEAEF, snackId = CritterSnack.VANILLA_CONE.id, snackQty = 2, weight = 16),
        WheelSlice(2, "۴۵ سکه", 0xFFF7E7CF, coinBonus = 45, weight = 16),
        WheelSlice(3, "۱ الماس", 0xFFF0ECF8, diamondBonus = 1, weight = 12),
        WheelSlice(4, "۸۰ سکه", 0xFFFDF0EB, coinBonus = 80, weight = 10),
        WheelSlice(5, "کلوچه ×۲", 0xFFE7F2ED, snackId = CritterSnack.HONEY_COOKIE.id, snackQty = 2, weight = 14),
        WheelSlice(6, "۱۲۰ سکه", 0xFFEBF4F9, coinBonus = 120, weight = 7),
        WheelSlice(7, "۲ الماس", 0xFFE6E0F5, diamondBonus = 2, weight = 7)
    )
}
