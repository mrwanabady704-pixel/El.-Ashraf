package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.QuizQuestion
import com.example.data.model.StopMediaItem
import com.example.data.model.TourLanguage
import com.example.data.model.TourPreferences
import com.example.data.model.TourStop
import com.example.data.model.UiState
import com.example.data.repository.TourRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class TourViewModel(
    private val repository: TourRepository
) : ViewModel() {

    val preferences: StateFlow<TourPreferences> = repository.preferencesFlow
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Failed observing preferences", error)
            emit(TourPreferences())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = TourPreferences()
        )

    val stopsState: StateFlow<UiState<List<TourStop>>> = repository.observeStops()
        .map<List<TourStop>, UiState<List<TourStop>>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing tour stops", error)
            emit(UiState.Error(error.message ?: "Failed to load El Ashraf Street stops"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val allMedia: StateFlow<List<StopMediaItem>> = repository.observeAllMedia()
        .catch { error ->
            if (error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = emptyList()
        )

    val quizQuestions: StateFlow<List<QuizQuestion>> = repository.observeQuizQuestions()
        .catch { error ->
            if (error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = emptyList()
        )

    private val _selectedMediaStopId = MutableStateFlow<String?>(null)

    val selectedStopMedia: StateFlow<UiState<List<StopMediaItem>>> = _selectedMediaStopId
        .flatMapLatest { stopId ->
            if (stopId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeStopMedia(stopId)
                    .map<List<StopMediaItem>, UiState<List<StopMediaItem>>> { UiState.Success(it) }
                    .catch { error ->
                        if (error is CancellationException) throw error
                        Log.w(TAG, "Error observing stop media", error)
                        emit(UiState.Error(error.message ?: "Failed to load stop media"))
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    private val _activeStopIndex = MutableStateFlow(0)
    val activeStopIndex: StateFlow<Int> = _activeStopIndex.asStateFlow()

    private val _isFullMapOverview = MutableStateFlow(false)
    val isFullMapOverview: StateFlow<Boolean> = _isFullMapOverview.asStateFlow()

    private val _isCinemaMode = MutableStateFlow(false)
    val isCinemaMode: StateFlow<Boolean> = _isCinemaMode.asStateFlow()

    private val _isMotionCruisePlaying = MutableStateFlow(false)
    val isMotionCruisePlaying: StateFlow<Boolean> = _isMotionCruisePlaying.asStateFlow()

    private val _isNarrationSpeaking = MutableStateFlow(false)
    val isNarrationSpeaking: StateFlow<Boolean> = _isNarrationSpeaking.asStateFlow()

    private val _isSoundtrackPausedForCapture = MutableStateFlow(false)
    val isSoundtrackPausedForCapture: StateFlow<Boolean> = _isSoundtrackPausedForCapture.asStateFlow()

    private val _quizSelectedAnswers = MutableStateFlow<Map<String, Int>>(emptyMap())
    val quizSelectedAnswers: StateFlow<Map<String, Int>> = _quizSelectedAnswers.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var cruiseJob: Job? = null

    init {
        viewModelScope.launch {
            val seedRes = repository.ensureSeeded()
            if (seedRes.isFailure) {
                _statusMessage.value = seedRes.exceptionOrNull()?.localizedMessage
                    ?: "Could not initialize street tour data"
            }
        }
    }

    fun activeLanguage(): TourLanguage = preferences.value.preferredLanguage
    fun isAutoNarrateEnabled(): Boolean = preferences.value.autoNarrate
    fun isBackgroundMusicEnabled(): Boolean = preferences.value.backgroundMusicEnabled
    fun isTransitionSfxEnabled(): Boolean = preferences.value.transitionSfxEnabled
    fun isCreatorEditMode(): Boolean = preferences.value.creatorEditMode

    fun setNarrationSpeaking(speaking: Boolean) {
        _isNarrationSpeaking.value = speaking
    }

    fun setSoundtrackPausedForCapture(paused: Boolean) {
        _isSoundtrackPausedForCapture.value = paused
    }

    fun selectMediaStop(stopId: String?) {
        _selectedMediaStopId.value = stopId
    }

    fun onStopIndexSelected(index: Int, stops: List<TourStop>) {
        if (stops.isEmpty()) return
        val clamped = index.coerceIn(0, stops.lastIndex)
        _activeStopIndex.value = clamped
        val stop = stops[clamped]
        viewModelScope.launch {
            repository.markStopVisited(stop.id)
        }
    }

    fun toggleLanguage() {
        val next = if (activeLanguage() == TourLanguage.AR) TourLanguage.EN else TourLanguage.AR
        viewModelScope.launch {
            repository.setLanguage(next)
        }
    }

    fun toggleCreatorEditMode() {
        val next = !isCreatorEditMode()
        viewModelScope.launch {
            repository.setCreatorEditMode(next)
            _statusMessage.value = if (next) {
                if (activeLanguage() == TourLanguage.AR) "تم تفعيل وضع التعديل الكامل للمحتوى" else "Creator Edit Mode enabled"
            } else {
                if (activeLanguage() == TourLanguage.AR) "تم العودة إلى وضع العرض السينمائي" else "Tour Viewer Mode active"
            }
        }
    }

    fun toggleAutoNarrate() {
        val next = !isAutoNarrateEnabled()
        viewModelScope.launch {
            repository.setAutoNarrate(next)
        }
    }

    fun toggleBackgroundMusic() {
        val next = !isBackgroundMusicEnabled()
        viewModelScope.launch {
            repository.setBackgroundMusicEnabled(next)
        }
    }

    fun toggleTransitionSfx() {
        val next = !isTransitionSfxEnabled()
        viewModelScope.launch {
            repository.setTransitionSfxEnabled(next)
        }
    }

    fun toggleFullMapOverview() {
        _isFullMapOverview.value = !_isFullMapOverview.value
    }

    fun toggleCinemaMode() {
        _isCinemaMode.value = !_isCinemaMode.value
    }

    fun toggleMotionCruise(totalStops: Int, onAdvanceStop: (Int) -> Unit) {
        if (_isMotionCruisePlaying.value) {
            stopMotionCruise()
            return
        }
        if (totalStops <= 1) return
        _isMotionCruisePlaying.value = true
        _isFullMapOverview.value = false
        cruiseJob = viewModelScope.launch {
            while (_isMotionCruisePlaying.value) {
                delay(7500L)
                if (!_isMotionCruisePlaying.value) break
                val next = (_activeStopIndex.value + 1) % totalStops
                _activeStopIndex.value = next
                onAdvanceStop(next)
            }
        }
    }

    fun stopMotionCruise() {
        _isMotionCruisePlaying.value = false
        cruiseJob?.cancel()
        cruiseJob = null
    }

    fun saveStop(stop: TourStop, isNew: Boolean, onSaved: (String) -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.saveStop(stop, isNew)
            if (res.isSuccess) {
                _statusMessage.value = if (activeLanguage() == TourLanguage.AR) "تم حفظ المحطة بنجاح" else "Stop saved"
                onSaved(res.getOrThrow())
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save stop"
            }
        }
    }

    fun moveStop(stopId: String, moveUp: Boolean) {
        viewModelScope.launch {
            val res = repository.moveStop(stopId, moveUp)
            if (res.isSuccess) {
                _statusMessage.value = if (activeLanguage() == TourLanguage.AR) "تم تحديث ترتيب المحطات" else "Stop order updated"
            }
        }
    }

    fun deleteStop(stopId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.deleteStop(stopId)
            if (res.isSuccess) {
                _statusMessage.value = if (activeLanguage() == TourLanguage.AR) "تم حذف المحطة" else "Stop deleted"
                onDeleted()
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to delete stop"
            }
        }
    }

    fun restoreDefaultStops() {
        viewModelScope.launch {
            val res = repository.restoreDefaultTour()
            if (res.isSuccess) {
                _activeStopIndex.value = 0
                _statusMessage.value = if (activeLanguage() == TourLanguage.AR) {
                    "تمت استعادة المحطات العشر والاختبار الافتراضي"
                } else {
                    "Restored all 10 stops & default quiz"
                }
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to restore stops"
            }
        }
    }

    fun saveMediaItem(stopId: String, item: StopMediaItem, isNew: Boolean, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.saveMediaItem(stopId, item, isNew)
            if (res.isSuccess) {
                _statusMessage.value = if (activeLanguage() == TourLanguage.AR) "تم حفظ الملف بنجاح" else "Media saved"
                onSaved()
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save media"
            }
        }
    }

    fun deleteMediaItem(mediaId: String) {
        viewModelScope.launch {
            val res = repository.deleteMediaItem(mediaId)
            if (res.isSuccess) {
                _statusMessage.value = if (activeLanguage() == TourLanguage.AR) "تم حذف الملف" else "Media deleted"
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to delete media"
            }
        }
    }

    fun saveQuizQuestion(question: QuizQuestion, isNew: Boolean, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.saveQuizQuestion(question, isNew)
            if (res.isSuccess) {
                _statusMessage.value = if (activeLanguage() == TourLanguage.AR) "تم حفظ السؤال" else "Question saved"
                onSaved()
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save question"
            }
        }
    }

    fun recordQuizAnswer(questionId: String, optionIndex: Int) {
        if (questionId.isBlank()) return
        val current = _quizSelectedAnswers.value
        if (current.containsKey(questionId)) return
        _quizSelectedAnswers.value = current + (questionId to optionIndex)
    }

    fun resetQuizAnswers(questionIds: Collection<String>? = null) {
        if (questionIds == null) {
            _quizSelectedAnswers.value = emptyMap()
        } else {
            _quizSelectedAnswers.value = _quizSelectedAnswers.value - questionIds.toSet()
        }
    }

    fun deleteQuizQuestion(questionId: String) {
        viewModelScope.launch {
            val res = repository.deleteQuizQuestion(questionId)
            if (res.isSuccess) {
                _quizSelectedAnswers.value = _quizSelectedAnswers.value - questionId
                _statusMessage.value = if (activeLanguage() == TourLanguage.AR) "تم حذف السؤال" else "Question deleted"
            }
        }
    }

    fun exportLanguagePackJson(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val res = repository.exportLanguagePackJson()
            if (res.isSuccess) {
                onReady(res.getOrThrow())
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to export language pack"
            }
        }
    }

    fun importLanguagePackJson(rawJson: String) {
        viewModelScope.launch {
            val res = repository.importLanguagePackJson(rawJson)
            if (res.isSuccess) {
                val count = res.getOrThrow()
                _statusMessage.value = if (activeLanguage() == TourLanguage.AR) {
                    "تم استيراد وتحديث $count محطة من ملف اللغة"
                } else {
                    "Imported & updated $count stops from language file"
                }
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Invalid language JSON file"
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        stopMotionCruise()
    }

    private companion object {
        const val TAG = "TourViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
