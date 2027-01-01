package com.example.ui

import android.app.Application
import android.net.Uri
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.BoxPrizeResult
import com.example.data.model.CritterAccessory
import com.example.data.model.CritterSnack
import com.example.data.model.DashboardStats
import com.example.data.model.LeitnerBoxStat
import com.example.data.model.LevelStat
import com.example.data.model.MiniGameMode
import com.example.data.model.MiniGameSession
import com.example.data.model.RewardFeedbackEvent
import com.example.data.model.RoomDecor
import com.example.data.model.VanillaWorldState
import com.example.data.model.VocabCategory
import com.example.data.model.VocabLevel
import com.example.data.model.VocabWord
import com.example.data.model.WheelSlice
import com.example.data.model.WorldConstants
import com.example.data.repository.VanillaWorldStore
import com.example.data.repository.VocabRepository
import com.example.domain.LeitnerScheduler
import com.example.domain.MiniGameEngine
import com.example.graphics.ChubbyCritter
import com.example.graphics.PdfExportOptions
import com.example.graphics.VectorPdfEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

enum class AppTab(val route: String) {
    HOME("home"),
    WORDS("words"),
    LEITNER("leitner"),
    WORLD("world"),
    EXPORT("export")
}

enum class ExportScope(val labelFa: String) {
    BY_LEVEL("بر اساس سطح"),
    BY_CATEGORY("بر اساس دسته"),
    BOOKMARKED("نشان‌شده‌ها"),
    SELECTED("لغات انتخاب‌شده")
}

data class WordsFilterState(
    val query: String = "",
    val category: VocabCategory? = null,
    val level: VocabLevel? = null,
    val onlyMorphology: Boolean = false,
    val onlyBookmarked: Boolean = false,
    val onlyCurated: Boolean = false
)

data class ReviewSessionState(
    val isActive: Boolean = false,
    val boxFilter: Int? = null,
    val queue: List<VocabWord> = emptyList(),
    val currentIndex: Int = 0,
    val isFlipped: Boolean = false,
    val sessionCorrect: Int = 0,
    val sessionWrong: Int = 0,
    val isCompleted: Boolean = false
) {
    val currentWord: VocabWord?
        get() = queue.getOrNull(currentIndex)
}

data class ExportUiState(
    val scope: ExportScope = ExportScope.BY_LEVEL,
    val selectedLevel: VocabLevel = VocabLevel.HARD,
    val selectedCategory: VocabCategory = VocabCategory.SPECIALIZED,
    val options: PdfExportOptions = PdfExportOptions(),
    val isExporting: Boolean = false,
    val progress: Float = 0f,
    val maxCardsCap: Int = 40,
    val lastFile: File? = null,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

class VanilVazheViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = VocabRepository(application, database.vocabDao())
    private val worldStore = VanillaWorldStore(application)
    private val pdfEngine = VectorPdfEngine(application)

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var miniGameTimerJob: Job? = null

    val worldState: StateFlow<VanillaWorldState> = worldStore.state

    private val _lastRewardEvent = MutableStateFlow<RewardFeedbackEvent?>(null)
    val lastRewardEvent: StateFlow<RewardFeedbackEvent?> = _lastRewardEvent.asStateFlow()

    private val _miniGameSession = MutableStateFlow(MiniGameSession())
    val miniGameSession: StateFlow<MiniGameSession> = _miniGameSession.asStateFlow()

    private val _isSeeding = MutableStateFlow(true)
    val isSeeding: StateFlow<Boolean> = _isSeeding.asStateFlow()

    private val _seedError = MutableStateFlow<String?>(null)
    val seedError: StateFlow<String?> = _seedError.asStateFlow()

    private val _activeTab = MutableStateFlow(AppTab.HOME)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _activeWordId = MutableStateFlow<String?>(null)
    val activeWordId: StateFlow<String?> = _activeWordId.asStateFlow()

    private val _filter = MutableStateFlow(WordsFilterState())
    val filter: StateFlow<WordsFilterState> = _filter.asStateFlow()

    private val _selectionMode = MutableStateFlow(false)
    val selectionMode: StateFlow<Boolean> = _selectionMode.asStateFlow()

    private val _selectedIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedIds: StateFlow<Set<String>> = _selectedIds.asStateFlow()

    private val _reviewSession = MutableStateFlow(ReviewSessionState())
    val reviewSession: StateFlow<ReviewSessionState> = _reviewSession.asStateFlow()

    private val _exportState = MutableStateFlow(ExportUiState())
    val exportState: StateFlow<ExportUiState> = _exportState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val allWords: StateFlow<List<VocabWord>> = repository.allWords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardStats: StateFlow<DashboardStats> = repository.dashboardStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    val levelStats: StateFlow<List<LevelStat>> = combine(allWords) { (words) ->
        repository.computeLevelStats(words)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val leitnerBoxStats: StateFlow<List<LeitnerBoxStat>> = combine(allWords) { (words) ->
        LeitnerScheduler.buildBoxStats(words)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredWords: StateFlow<List<VocabWord>> = combine(allWords, _filter) { words, f ->
        val q = f.query.trim().lowercase(Locale.ROOT)
        words.filter { w ->
            val matchCat = f.category == null || w.category == f.category
            val matchLevel = f.level == null || w.level == f.level
            val matchMorph = !f.onlyMorphology || w.hasMorphology
            val matchBook = !f.onlyBookmarked || w.isBookmarked
            val matchCurated = !f.onlyCurated || w.isCurated
            val matchQuery = q.isEmpty() ||
                w.word.lowercase(Locale.ROOT).contains(q) ||
                w.meanings.any { it.contains(q) } ||
                w.sourceExample.lowercase(Locale.ROOT).contains(q)
            matchCat && matchLevel && matchMorph && matchBook && matchCurated && matchQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeWord: StateFlow<VocabWord?> = combine(allWords, _activeWordId) { words, id ->
        if (id == null) null else words.firstOrNull { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val wordOfTheDay: StateFlow<VocabWord?> = combine(allWords) { (words) ->
        val curated = words.filter { it.isCurated }
        if (curated.isEmpty()) words.firstOrNull()
        else {
            val dayIndex = (System.currentTimeMillis() / (24L * 3600_000L)).toInt()
            curated[dayIndex % curated.size]
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        initTts()
        seedDatabase()
    }

    private fun initTts() {
        tts = TextToSpeech(getApplication()) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = tts?.setLanguage(Locale.US)
                ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
            }
        }
    }

    private fun seedDatabase() {
        viewModelScope.launch {
            _isSeeding.value = true
            _seedError.value = null
            runCatching {
                repository.ensureSeeded()
            }.onFailure { err ->
                _seedError.value = "خطا در آماده‌سازی بانک واژگان آفلاین: ${err.localizedMessage ?: "نامشخص"}"
            }
            _isSeeding.value = false
        }
    }

    fun retrySeed() = seedDatabase()

    fun speakWord(word: String) {
        if (ttsReady) {
            tts?.speak(word, TextToSpeech.QUEUE_FLUSH, null, "vanilvazhe_tts")
        } else {
            showMessage("پخش صوتی آفلاین انگلیسی روی این دستگاه در دسترس نیست.")
        }
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun openWordDetail(wordId: String) {
        _activeWordId.value = wordId
    }

    fun closeWordDetail() {
        _activeWordId.value = null
    }

    fun openLevel(level: VocabLevel) {
        _filter.value = WordsFilterState(category = level.category, level = level)
        _activeTab.value = AppTab.WORDS
    }

    fun openCategory(category: VocabCategory) {
        _filter.value = WordsFilterState(category = category)
        _activeTab.value = AppTab.WORDS
    }

    fun updateQuery(q: String) = _filter.update { it.copy(query = q) }
    fun setCategoryFilter(c: VocabCategory?) = _filter.update {
        it.copy(category = c, level = if (it.level?.category != c && c != null) null else it.level)
    }
    fun setLevelFilter(l: VocabLevel?) = _filter.update {
        it.copy(level = l, category = l?.category ?: it.category)
    }
    fun toggleMorphologyFilter() = _filter.update { it.copy(onlyMorphology = !it.onlyMorphology) }
    fun toggleBookmarkedFilter() = _filter.update { it.copy(onlyBookmarked = !it.onlyBookmarked) }
    fun toggleCuratedFilter() = _filter.update { it.copy(onlyCurated = !it.onlyCurated) }
    fun resetFilters() { _filter.value = WordsFilterState() }

    fun toggleBookmark(word: VocabWord) {
        viewModelScope.launch {
            repository.toggleBookmark(word.id, word.isBookmarked)
            showMessage(if (word.isBookmarked) "از نشان‌شده‌ها حذف شد" else "به نشان‌شده‌ها اضافه شد")
        }
    }

    fun toggleSelectionMode(enabled: Boolean? = null) {
        val next = enabled ?: !_selectionMode.value
        _selectionMode.value = next
        if (!next) _selectedIds.value = emptySet()
    }

    fun toggleWordSelection(wordId: String) {
        _selectedIds.update { set ->
            if (wordId in set) set - wordId else set + wordId
        }
    }

    fun selectVisibleForExport(words: List<VocabWord>, limit: Int = 40) {
        _selectedIds.value = words.take(limit).map { it.id }.toSet()
        _selectionMode.value = true
        showMessage("${_selectedIds.value.size} واژه برای عملیات گروهی انتخاب شد")
    }

    fun addSelectedToLeitner() {
        val ids = _selectedIds.value.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.addMultipleToLeitner(ids)
            _selectionMode.value = false
            _selectedIds.value = emptySet()
            showMessage("${ids.size} واژه به جعبه ۱ لایتنر اضافه شد")
        }
    }

    fun goToExportWithSelected() {
        _exportState.update { it.copy(scope = ExportScope.SELECTED) }
        _activeTab.value = AppTab.EXPORT
    }

    fun addWordToLeitner(wordId: String) {
        viewModelScope.launch {
            repository.addToLeitner(wordId)
            showMessage("واژه به خانه ۱ لایتنر اضافه شد")
        }
    }

    fun addLevelToLeitner(level: VocabLevel) {
        viewModelScope.launch {
            repository.addLevelToLeitner(level)
            showMessage("واژگان ${level.labelFa} به جعبه لایتنر اضافه شدند")
        }
    }

    fun removeFromLeitner(wordId: String) {
        viewModelScope.launch {
            repository.removeFromLeitner(wordId)
            showMessage("از جعبه لایتنر برداشته شد")
        }
    }

    fun startLeitnerReview(boxFilter: Int? = null, includeFuture: Boolean = false) {
        val now = System.currentTimeMillis()
        val words = allWords.value
        val candidates = words.filter { w ->
            val matchBox = if (boxFilter != null) w.leitnerBox == boxFilter else w.isInLeitner
            val matchDue = if (includeFuture) true else (!w.isMastered && w.nextDueAt <= now)
            matchBox && matchDue
        }.shuffled().take(25)

        if (candidates.isEmpty()) {
            showMessage(
                if (boxFilter != null) "در خانه $boxFilter فعلاً کارت آماده‌ای برای مرور نیست."
                else "آفرین! فعلاً کارت آماده‌ای برای مرور نداری."
            )
            return
        }
        _reviewSession.value = ReviewSessionState(
            isActive = true,
            boxFilter = boxFilter,
            queue = candidates,
            currentIndex = 0,
            isFlipped = false,
            sessionCorrect = 0,
            sessionWrong = 0,
            isCompleted = false
        )
        _activeTab.value = AppTab.LEITNER
    }

    fun startNewRoundForBox(boxNumber: Int) {
        val ids = allWords.value.filter { it.leitnerBox == boxNumber }.map { it.id }
        if (ids.isEmpty()) {
            showMessage("این خانه هنوز خالی است.")
            return
        }
        viewModelScope.launch {
            repository.startNewRoundForWords(ids)
            showMessage("دور جدید مرور برای ${ids.size} واژه آغاز شد!")
        }
    }

    fun flipReviewCard() {
        _reviewSession.update { it.copy(isFlipped = !it.isFlipped) }
    }

    fun answerReviewCard(recalled: Boolean) {
        val session = _reviewSession.value
        val word = session.currentWord ?: return
        viewModelScope.launch {
            repository.recordReview(word.id, recalled)
            val reward = worldStore.recordStudyReview(recalled)
            _lastRewardEvent.value = reward
            if (reward.diamondsEarned > 0 && !reward.message.isNullOrBlank()) {
                showMessage(reward.message)
            }
            val nextIndex = session.currentIndex + 1
            val done = nextIndex >= session.queue.size
            _reviewSession.update {
                it.copy(
                    currentIndex = if (done) it.currentIndex else nextIndex,
                    isFlipped = false,
                    sessionCorrect = it.sessionCorrect + if (recalled) 1 else 0,
                    sessionWrong = it.sessionWrong + if (recalled) 0 else 1,
                    isCompleted = done
                )
            }
        }
    }

    fun clearRewardEvent() {
        _lastRewardEvent.value = null
    }

    fun exitReviewSession() {
        _reviewSession.value = ReviewSessionState()
        _lastRewardEvent.value = null
    }

    // Vanil World: Sanctuary, Shop, Lucky Wheel, Blind Box & Mini-Game
    fun selectActiveCritter(critter: ChubbyCritter) = worldStore.selectActiveCritter(critter)
    fun petActiveCritter(): String = worldStore.petActiveCritter()
    fun feedActiveCritter(snack: CritterSnack): Result<String> = worldStore.feedActiveCritter(snack)
    fun toggleEquipAccessory(critter: ChubbyCritter, accessoryId: String) =
        worldStore.toggleEquipAccessory(critter, accessoryId)
    fun toggleDecor(decorId: String) = worldStore.toggleDecor(decorId)

    fun buyStreakShield() {
        worldStore.buyStreakShield()
            .onSuccess { showMessage(it) }
            .onFailure { showMessage(it.message ?: "خرید ناموفق بود") }
    }

    fun buySnack(snack: CritterSnack) {
        worldStore.buySnack(snack)
            .onSuccess { showMessage(it) }
            .onFailure { showMessage(it.message ?: "سکه کافی نیست") }
    }

    fun buyAccessory(accessory: CritterAccessory) {
        worldStore.buyAccessory(accessory)
            .onSuccess { showMessage(it) }
            .onFailure { showMessage(it.message ?: "موجودی کافی نیست") }
    }

    fun buyDecor(decor: RoomDecor) {
        worldStore.buyDecor(decor)
            .onSuccess { showMessage(it) }
            .onFailure { showMessage(it.message ?: "موجودی کافی نیست") }
    }

    fun prepareLuckySpin(): Result<WheelSlice> = worldStore.prepareLuckySpin()
    fun finishLuckySpin(slice: WheelSlice): String = worldStore.grantWheelSliceReward(slice)
    fun openBlindBox(useDiamonds: Boolean): Result<BoxPrizeResult> = worldStore.openBlindBox(useDiamonds)

    fun startMiniGame(mode: MiniGameMode) {
        val words = allWords.value
        val questions = MiniGameEngine.buildQuestions(words, mode, count = 24)
        if (questions.isEmpty()) {
            showMessage("واژگان کافی برای شروع بازی هنوز بارگذاری نشده است.")
            return
        }
        worldStore.tryStartMiniGame()
            .onSuccess {
                miniGameTimerJob?.cancel()
                _miniGameSession.value = MiniGameSession(
                    isActive = true,
                    isFinished = false,
                    mode = mode,
                    questions = questions,
                    currentIndex = 0,
                    remainingSeconds = WorldConstants.MINI_GAME_DURATION_SEC
                )
                miniGameTimerJob = viewModelScope.launch {
                    while (true) {
                        delay(1_000L)
                        val cur = _miniGameSession.value
                        if (!cur.isActive || cur.isFinished) break
                        val left = cur.remainingSeconds - 1
                        if (left <= 0) {
                            finishMiniGameNow()
                            break
                        } else {
                            _miniGameSession.update { it.copy(remainingSeconds = left) }
                        }
                    }
                }
            }
            .onFailure { showMessage(it.message ?: "سکه کافی نیست") }
    }

    fun answerMiniGameQuestion(selectedIndex: Int) {
        val cur = _miniGameSession.value
        if (!cur.isActive || cur.isFinished || cur.lastSelectedOption != null) return
        val q = cur.currentQuestion ?: return
        val isCorrect = selectedIndex == q.correctIndex
        val newCombo = if (isCorrect) cur.streakCombo + 1 else 0
        val points = if (isCorrect) 10 + (newCombo.coerceAtMost(5) - 1) * 3 else 0

        _miniGameSession.update {
            it.copy(
                score = it.score + points,
                correctCount = it.correctCount + if (isCorrect) 1 else 0,
                wrongCount = it.wrongCount + if (isCorrect) 0 else 1,
                streakCombo = newCombo,
                bestCombo = maxOf(it.bestCombo, newCombo),
                lastSelectedOption = selectedIndex
            )
        }
        viewModelScope.launch {
            delay(420L)
            val after = _miniGameSession.value
            if (!after.isActive || after.isFinished) return@launch
            val nextIdx = after.currentIndex + 1
            if (nextIdx >= after.questions.size) {
                finishMiniGameNow()
            } else {
                _miniGameSession.update {
                    it.copy(currentIndex = nextIdx, lastSelectedOption = null)
                }
            }
        }
    }

    private fun finishMiniGameNow() {
        miniGameTimerJob?.cancel()
        val cur = _miniGameSession.value
        if (cur.isFinished) return
        val (coinsRewarded, isRecord) = worldStore.finishMiniGame(cur.score, cur.correctCount)
        _miniGameSession.update {
            it.copy(
                isActive = false,
                isFinished = true,
                coinsRewarded = coinsRewarded,
                isNewRecord = isRecord
            )
        }
    }

    fun exitMiniGame() {
        miniGameTimerJob?.cancel()
        _miniGameSession.value = MiniGameSession()
    }

    // Export Studio Controls
    fun setExportScope(scope: ExportScope) = _exportState.update { it.copy(scope = scope, errorMessage = null, statusMessage = null) }
    fun setExportLevel(level: VocabLevel) = _exportState.update { it.copy(selectedLevel = level, errorMessage = null) }
    fun setExportCategory(category: VocabCategory) = _exportState.update { it.copy(selectedCategory = category, errorMessage = null) }
    fun setExportCap(cap: Int) = _exportState.update { it.copy(maxCardsCap = cap.coerceIn(5, 100)) }
    fun updateExportOptions(transform: (PdfExportOptions) -> PdfExportOptions) {
        _exportState.update { it.copy(options = transform(it.options)) }
    }

    suspend fun resolveWordsForExport(): List<VocabWord> {
        val st = _exportState.value
        val raw = when (st.scope) {
            ExportScope.BY_LEVEL -> repository.getWordsForExportByLevel(st.selectedLevel)
            ExportScope.BY_CATEGORY -> repository.getWordsForExportByCategory(st.selectedCategory)
            ExportScope.BOOKMARKED -> repository.getBookmarkedWordsForExport()
            ExportScope.SELECTED -> repository.getWordsForExportByIds(_selectedIds.value.toList())
        }
        return raw.take(st.maxCardsCap)
    }

    fun generateShareablePdf(singleWord: VocabWord? = null) {
        viewModelScope.launch {
            _exportState.update { it.copy(isExporting = true, progress = 0f, errorMessage = null, statusMessage = null) }
            runCatching {
                val words = if (singleWord != null) listOf(singleWord) else resolveWordsForExport()
                if (words.isEmpty()) error("هیچ واژه‌ای برای ساخت خروجی PDF پیدا نشد.")
                val opts = if (singleWord != null) {
                    _exportState.value.options.copy(
                        title = "کارت واژه: ${singleWord.word}",
                        subtitle = "${singleWord.level.labelFa} • ${singleWord.sourceExam}"
                    )
                } else {
                    _exportState.value.options.copy(
                        title = "دفترچه لغات وانیل‌واژه (${_exportState.value.scope.labelFa})",
                        subtitle = "${words.size} واژه برگزیده با ترسیم وکتوری SVG و توضیحات صمیمانه"
                    )
                }
                val fileName = if (singleWord != null) "vanilvazhe_${singleWord.word}.pdf" else "vanilvazhe_export.pdf"
                pdfEngine.exportToCacheFile(words, opts, fileName) { p ->
                    _exportState.update { it.copy(progress = p) }
                }
            }.onSuccess { file ->
                _exportState.update {
                    it.copy(
                        isExporting = false,
                        progress = 1f,
                        lastFile = file,
                        statusMessage = "فایل PDF وکتوری با موفقیت آماده شد!"
                    )
                }
                if (singleWord != null) _activeTab.value = AppTab.EXPORT
            }.onFailure { err ->
                _exportState.update {
                    it.copy(
                        isExporting = false,
                        errorMessage = err.localizedMessage ?: "خطا در تولید فایل PDF"
                    )
                }
            }
        }
    }

    fun savePdfToUri(uri: Uri) {
        viewModelScope.launch {
            _exportState.update { it.copy(isExporting = true, progress = 0f, errorMessage = null, statusMessage = null) }
            runCatching {
                val words = resolveWordsForExport()
                if (words.isEmpty()) error("هیچ واژه‌ای برای ذخیره انتخاب نشده است.")
                val opts = _exportState.value.options.copy(
                    title = "دفترچه لغات وانیل‌واژه (${_exportState.value.scope.labelFa})",
                    subtitle = "${words.size} واژه • خروجی وکتوری با SVG پاستلی"
                )
                pdfEngine.exportToUri(uri, words, opts) { p ->
                    _exportState.update { it.copy(progress = p) }
                }
            }.onSuccess {
                _exportState.update {
                    it.copy(
                        isExporting = false,
                        progress = 1f,
                        statusMessage = "فایل PDF وکتوری در مسیر دلخواه شما ذخیره شد!"
                    )
                }
            }.onFailure { err ->
                _exportState.update {
                    it.copy(
                        isExporting = false,
                        errorMessage = err.localizedMessage ?: "خطا در ذخیره فایل PDF"
                    )
                }
            }
        }
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun clearExportBanner() {
        _exportState.update { it.copy(statusMessage = null, errorMessage = null) }
    }

    override fun onCleared() {
        miniGameTimerJob?.cancel()
        tts?.stop()
        tts?.shutdown()
        super.onCleared()
    }
}
