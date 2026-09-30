package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiVoiceService
import com.example.ai.TranscriptionResult
import com.example.audio.AudioPlayerManager
import com.example.audio.AudioRecorderManager
import com.example.data.local.ChurchNotesDatabase
import com.example.data.model.RecordingEntity
import com.example.data.repository.RecordingRepository
import com.example.util.NetworkMonitor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

sealed interface UiRecordState {
    data object Idle : UiRecordState
    data object Recording : UiRecordState
    data class Processing(val statusMessage: String = "Church Notes AI is transcribing & analyzing sermon...") : UiRecordState
    data class Completed(val result: TranscriptionResult) : UiRecordState
    data class Error(val message: String) : UiRecordState
}

class VoiceViewModel(application: Application) : AndroidViewModel(application) {

    private val recorder = AudioRecorderManager(application)
    val player = AudioPlayerManager()

    private val database = ChurchNotesDatabase.getDatabase(application)
    private val repository = RecordingRepository(database.recordingDao())
    private val geminiService = GeminiVoiceService()
    private val networkMonitor = NetworkMonitor(application)

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = networkMonitor.isCurrentlyConnected()
    )

    val isRecording: StateFlow<Boolean> = recorder.isRecording
    val elapsedSeconds: StateFlow<Int> = recorder.elapsedSeconds
    val liveAmplitudes: StateFlow<List<Float>> = recorder.amplitudes

    val isPlaying: StateFlow<Boolean> = player.isPlaying
    val currentPositionMs: StateFlow<Int> = player.currentPositionMs
    val durationMs: StateFlow<Int> = player.durationMs
    val activeAudioPath: StateFlow<String?> = player.activeFilePath
    val playbackSpeed: StateFlow<Float> = player.playbackSpeed

    private val _uiState = MutableStateFlow<UiRecordState>(UiRecordState.Idle)
    val uiState: StateFlow<UiRecordState> = _uiState.asStateFlow()

    private val _currentAudioFile = MutableStateFlow<File?>(null)
    val currentAudioFile: StateFlow<File?> = _currentAudioFile.asStateFlow()

    private val _currentResult = MutableStateFlow<TranscriptionResult?>(null)
    val currentResult: StateFlow<TranscriptionResult?> = _currentResult.asStateFlow()

    private val _currentDurationSec = MutableStateFlow(0)
    val currentDurationSec: StateFlow<Int> = _currentDurationSec.asStateFlow()

    private val _isSavedInVault = MutableStateFlow(false)
    val isSavedInVault: StateFlow<Boolean> = _isSavedInVault.asStateFlow()

    // Notta-style Timeline markers during recording
    private val _recordedMarkers = MutableStateFlow<List<Int>>(emptyList())
    val recordedMarkers: StateFlow<List<Int>> = _recordedMarkers.asStateFlow()

    // Multilingual Translation
    private val _selectedTranslationLanguage = MutableStateFlow("English")
    val selectedTranslationLanguage: StateFlow<String> = _selectedTranslationLanguage.asStateFlow()

    private val _translatedTakeaways = MutableStateFlow<List<String>?>(null)
    val translatedTakeaways: StateFlow<List<String>?> = _translatedTakeaways.asStateFlow()

    private val _isTranslating = MutableStateFlow(false)
    val isTranslating: StateFlow<Boolean> = _isTranslating.asStateFlow()

    private val _translationError = MutableStateFlow<String?>(null)
    val translationError: StateFlow<String?> = _translationError.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // 0: Sermon Studio (Notta view), 1: Sermon Vault
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    val vaultRecordings: StateFlow<List<RecordingEntity>> = combine(
        repository.allRecordings,
        _searchQuery
    ) { recordings, query ->
        if (query.isBlank()) {
            recordings
        } else {
            recordings.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.transcription.contains(query, ignoreCase = true) ||
                    it.takeaways.contains(query, ignoreCase = true) ||
                    it.detectedLanguage.contains(query, ignoreCase = true) ||
                    it.scriptures.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun setTab(index: Int) {
        _selectedTab.value = index
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addTimelineMarker() {
        val current = elapsedSeconds.value
        _recordedMarkers.value = _recordedMarkers.value + current
    }

    fun startRecording() {
        player.stop()
        val file = recorder.startRecording()
        if (file != null) {
            _currentAudioFile.value = file
            _uiState.value = UiRecordState.Recording
            _isSavedInVault.value = false
            _currentResult.value = null
            _recordedMarkers.value = emptyList()
            _translatedTakeaways.value = null
        } else {
            _uiState.value = UiRecordState.Error("Unable to initialize microphone. Please check permissions.")
        }
    }

    fun stopRecording() {
        val duration = elapsedSeconds.value
        val file = recorder.stopRecording()
        _currentDurationSec.value = duration

        if (file != null && file.exists() && file.length() > 0) {
            _currentAudioFile.value = file
            processAudioFile(file, duration)
        } else {
            _uiState.value = UiRecordState.Error("Recording was too short or empty. Please try recording again.")
        }
    }

    fun cancelRecording() {
        recorder.cancelRecording()
        _uiState.value = UiRecordState.Idle
        _currentAudioFile.value = null
        _currentResult.value = null
        _recordedMarkers.value = emptyList()
    }

    fun retryTranscription() {
        val file = _currentAudioFile.value ?: return
        processAudioFile(file, _currentDurationSec.value)
    }

    private fun processAudioFile(file: File, durationSec: Int) {
        viewModelScope.launch {
            if (!isOnline.value) {
                // Offline fallback
                val offlineResult = TranscriptionResult(
                    title = "Offline Sermon Recording",
                    transcription = "Audio recorded securely while offline. Reconnect to Wi-Fi / cellular data to auto-detect language (Shona, Zulu, Afrikaans, English, etc.) and generate sermon reflections with Gemini AI.",
                    takeaways = listOf(
                        "Audio saved safely in black leather vault",
                        "Playback preview is fully operational offline",
                        "Tap 'Sync with Gemini' when back online to transcribe"
                    ),
                    detectedLanguage = "Offline",
                    scriptures = listOf("Psalm 119:105"),
                    isSuccess = true
                )
                _currentResult.value = offlineResult
                _uiState.value = UiRecordState.Completed(offlineResult)

                saveRecordingToDb(
                    title = offlineResult.title,
                    audioPath = file.absolutePath,
                    durationSeconds = durationSec,
                    transcription = offlineResult.transcription,
                    takeaways = offlineResult.takeaways.joinToString("\n"),
                    detectedLanguage = "Offline",
                    scriptures = offlineResult.scriptures.joinToString(", "),
                    isOffline = true,
                    isSynced = false
                )
                return@launch
            }

            _uiState.value = UiRecordState.Processing(
                "Gemini AI is analyzing sermon audio & auto-detecting language..."
            )

            val result = geminiService.transcribeAndSummarize(file)
            _currentResult.value = result
            _uiState.value = UiRecordState.Completed(result)

            saveRecordingToDb(
                title = result.title,
                audioPath = file.absolutePath,
                durationSeconds = durationSec,
                transcription = result.transcription,
                takeaways = result.takeaways.joinToString("\n"),
                detectedLanguage = result.detectedLanguage,
                scriptures = result.scriptures.joinToString(", "),
                isOffline = false,
                isSynced = result.isSuccess
            )
        }
    }

    fun syncRecording(recording: RecordingEntity) {
        val file = File(recording.audioFilePath)
        if (!file.exists()) return

        viewModelScope.launch {
            _uiState.value = UiRecordState.Processing("Syncing sermon with Gemini 3.5 Flash...")
            val result = geminiService.transcribeAndSummarize(file)
            _currentResult.value = result
            _uiState.value = UiRecordState.Completed(result)

            val updated = recording.copy(
                title = result.title,
                transcription = result.transcription,
                takeaways = result.takeaways.joinToString("\n"),
                detectedLanguage = result.detectedLanguage,
                scriptures = result.scriptures.joinToString(", "),
                isOfflineRecorded = false,
                isSynced = true
            )
            repository.updateRecording(updated)
            _isSavedInVault.value = true
        }
    }

    fun translateSummary(targetLanguage: String) {
        val result = _currentResult.value ?: return
        if (result.takeaways.isEmpty()) return

        _selectedTranslationLanguage.value = targetLanguage
        _isTranslating.value = true
        _translationError.value = null

        viewModelScope.launch {
            val response = geminiService.translateSummary(
                summaryPoints = result.takeaways,
                targetLanguage = targetLanguage
            )
            response.onSuccess { translated ->
                _translatedTakeaways.value = translated
                _isTranslating.value = false
            }.onFailure { err ->
                _translationError.value = err.message
                _isTranslating.value = false
            }
        }
    }

    private fun saveRecordingToDb(
        title: String,
        audioPath: String,
        durationSeconds: Int,
        transcription: String,
        takeaways: String,
        detectedLanguage: String,
        scriptures: String,
        isOffline: Boolean,
        isSynced: Boolean
    ) {
        viewModelScope.launch {
            val entity = RecordingEntity(
                title = title,
                audioFilePath = audioPath,
                durationSeconds = durationSeconds,
                createdAt = System.currentTimeMillis(),
                transcription = transcription,
                takeaways = takeaways,
                detectedLanguage = detectedLanguage,
                scriptures = scriptures,
                isOfflineRecorded = isOffline,
                isSynced = isSynced
            )
            repository.insertRecording(entity)
            _isSavedInVault.value = true
        }
    }

    fun selectVaultRecording(recording: RecordingEntity) {
        _currentAudioFile.value = File(recording.audioFilePath)
        _currentDurationSec.value = recording.durationSeconds

        val takeawaysList = recording.takeaways
            .split("\n")
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val scripturesList = recording.scriptures
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val result = TranscriptionResult(
            title = recording.title,
            transcription = recording.transcription,
            takeaways = takeawaysList,
            detectedLanguage = recording.detectedLanguage,
            scriptures = scripturesList,
            isSuccess = recording.isSynced
        )

        _currentResult.value = result
        _uiState.value = UiRecordState.Completed(result)
        _translatedTakeaways.value = null
        _isSavedInVault.value = true
        _selectedTab.value = 0
    }

    fun deleteVaultRecording(recording: RecordingEntity) {
        viewModelScope.launch {
            if (_currentAudioFile.value?.absolutePath == recording.audioFilePath) {
                player.stop()
                _currentAudioFile.value = null
                _currentResult.value = null
                _uiState.value = UiRecordState.Idle
            }
            repository.deleteRecording(recording)
        }
    }

    fun togglePlayback(filePath: String) {
        player.togglePlayPause(filePath)
    }

    fun seekPlayback(positionMs: Int) {
        player.seekTo(positionMs)
    }

    fun setPlaybackSpeed(speed: Float) {
        player.setPlaybackSpeed(speed)
    }

    fun skipForward() {
        player.skipForward(10000)
    }

    fun skipBackward() {
        player.skipBackward(5000)
    }

    fun stopPlayback() {
        player.stop()
    }

    override fun onCleared() {
        super.onCleared()
        recorder.cancelRecording()
        player.release()
    }
}
