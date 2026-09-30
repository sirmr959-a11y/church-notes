package com.example.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

class AudioRecorderManager(private val context: Context) {

    private var mediaRecorder: MediaRecorder? = null
    private var currentOutputFile: File? = null
    private var timerJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _elapsedSeconds = MutableStateFlow(0)
    val elapsedSeconds: StateFlow<Int> = _elapsedSeconds.asStateFlow()

    private val _amplitudes = MutableStateFlow<List<Float>>(List(30) { 0.1f })
    val amplitudes: StateFlow<List<Float>> = _amplitudes.asStateFlow()

    fun startRecording(): File? {
        if (_isRecording.value) return currentOutputFile

        val recordingsDir = File(context.filesDir, "recordings")
        if (!recordingsDir.exists()) {
            recordingsDir.mkdirs()
        }

        val file = File(recordingsDir, "rec_${System.currentTimeMillis()}.m4a")
        currentOutputFile = file

        val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        try {
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            _isRecording.value = true
            _isPaused.value = false
            _elapsedSeconds.value = 0
            _amplitudes.value = List(30) { 0.1f }

            startPolling()
            return file
        } catch (e: Exception) {
            e.printStackTrace()
            cleanup()
            return null
        }
    }

    private fun startPolling() {
        timerJob?.cancel()
        timerJob = scope.launch {
            var counterMs = 0
            val recentAmplitudes = ArrayDeque<Float>(List(30) { 0.1f })

            while (isActive && _isRecording.value) {
                delay(100)
                if (!_isPaused.value) {
                    counterMs += 100
                    if (counterMs % 1000 == 0) {
                        _elapsedSeconds.value = counterMs / 1000
                    }

                    // Poll amplitude
                    val amp = try {
                        mediaRecorder?.maxAmplitude ?: 0
                    } catch (_: Exception) {
                        0
                    }
                    val normalized = (amp / 32767f).coerceIn(0.08f, 1f)
                    if (recentAmplitudes.size >= 30) {
                        recentAmplitudes.removeFirst()
                    }
                    recentAmplitudes.addLast(normalized)
                    _amplitudes.value = recentAmplitudes.toList()
                }
            }
        }
    }

    fun stopRecording(): File? {
        if (!_isRecording.value) return null
        val recordedFile = currentOutputFile

        try {
            timerJob?.cancel()
            mediaRecorder?.apply {
                stop()
                release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            mediaRecorder = null
            _isRecording.value = false
            _isPaused.value = false
        }

        return if (recordedFile != null && recordedFile.exists() && recordedFile.length() > 0) {
            recordedFile
        } else {
            null
        }
    }

    fun cancelRecording() {
        timerJob?.cancel()
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
        } catch (_: Exception) {
        } finally {
            mediaRecorder = null
            _isRecording.value = false
            _isPaused.value = false
            _elapsedSeconds.value = 0
        }
        currentOutputFile?.let {
            if (it.exists()) it.delete()
        }
        currentOutputFile = null
    }

    private fun cleanup() {
        timerJob?.cancel()
        try {
            mediaRecorder?.release()
        } catch (_: Exception) {
        }
        mediaRecorder = null
        _isRecording.value = false
        _isPaused.value = false
        currentOutputFile?.let {
            if (it.exists()) it.delete()
        }
        currentOutputFile = null
    }
}
