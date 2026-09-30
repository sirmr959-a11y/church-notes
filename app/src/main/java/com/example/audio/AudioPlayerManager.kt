package com.example.audio

import android.media.MediaPlayer
import android.media.PlaybackParams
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

class AudioPlayerManager {

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0)
    val currentPositionMs: StateFlow<Int> = _currentPositionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0)
    val durationMs: StateFlow<Int> = _durationMs.asStateFlow()

    private val _activeFilePath = MutableStateFlow<String?>(null)
    val activeFilePath: StateFlow<String?> = _activeFilePath.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    fun play(filePath: String) {
        val file = File(filePath)
        if (!file.exists()) return

        if (_activeFilePath.value == filePath && mediaPlayer != null) {
            if (!_isPlaying.value) {
                applyPlaybackSpeed()
                mediaPlayer?.start()
                _isPlaying.value = true
                startProgressPolling()
            }
            return
        }

        stop()

        try {
            val player = MediaPlayer().apply {
                setDataSource(filePath)
                prepare()
                setOnCompletionListener {
                    _isPlaying.value = false
                    _currentPositionMs.value = 0
                    progressJob?.cancel()
                }
            }
            mediaPlayer = player
            _activeFilePath.value = filePath
            _durationMs.value = player.duration.coerceAtLeast(0)
            _currentPositionMs.value = 0

            applyPlaybackSpeed()
            player.start()
            _isPlaying.value = true
            startProgressPolling()
        } catch (e: Exception) {
            e.printStackTrace()
            stop()
        }
    }

    fun pause() {
        if (_isPlaying.value) {
            mediaPlayer?.pause()
            _isPlaying.value = false
            progressJob?.cancel()
        }
    }

    fun togglePlayPause(filePath: String) {
        if (_activeFilePath.value == filePath && _isPlaying.value) {
            pause()
        } else {
            play(filePath)
        }
    }

    fun seekTo(positionMs: Int) {
        mediaPlayer?.let { player ->
            val target = positionMs.coerceIn(0, _durationMs.value)
            player.seekTo(target)
            _currentPositionMs.value = target
        }
    }

    fun skipForward(deltaMs: Int = 10000) {
        val current = _currentPositionMs.value
        val total = _durationMs.value
        val target = (current + deltaMs).coerceAtMost(total)
        seekTo(target)
    }

    fun skipBackward(deltaMs: Int = 5000) {
        val current = _currentPositionMs.value
        val target = (current - deltaMs).coerceAtLeast(0)
        seekTo(target)
    }

    fun setPlaybackSpeed(speed: Float) {
        _playbackSpeed.value = speed
        applyPlaybackSpeed()
    }

    private fun applyPlaybackSpeed() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                mediaPlayer?.let { player ->
                    val params = PlaybackParams().apply {
                        this.speed = _playbackSpeed.value
                    }
                    player.playbackParams = params
                }
            } catch (_: Exception) {
            }
        }
    }

    fun stop() {
        progressJob?.cancel()
        try {
            mediaPlayer?.apply {
                if (isPlaying) {
                    stop()
                }
                release()
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
            _isPlaying.value = false
            _currentPositionMs.value = 0
            _durationMs.value = 0
            _activeFilePath.value = null
        }
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive && _isPlaying.value) {
                delay(100)
                mediaPlayer?.let { player ->
                    try {
                        if (player.isPlaying) {
                            _currentPositionMs.value = player.currentPosition
                        }
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }

    fun release() {
        stop()
    }
}
