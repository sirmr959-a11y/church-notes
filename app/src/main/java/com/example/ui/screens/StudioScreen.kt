package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.UiRecordState
import com.example.ui.VoiceViewModel
import com.example.ui.components.LiveRecordingWaveform
import com.example.ui.components.NottaAudioPlayerCard
import com.example.ui.components.NottaRecordingDock
import com.example.ui.components.NottaTranscriptionTakeaways
import com.example.ui.components.SacredCrossIcon
import com.example.ui.theme.BibleBlackBackground
import com.example.ui.theme.BibleLeatherBorder
import com.example.ui.theme.BibleLeatherCard
import com.example.ui.theme.BibleLeatherElevated
import com.example.ui.theme.BibleLeatherSurface
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldFoil
import com.example.ui.theme.GoldFoilBright
import com.example.ui.theme.GoldFoilDark
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.OfflineAmber
import com.example.ui.theme.RecordingRed
import com.example.ui.theme.SacredEmerald
import com.example.ui.theme.WarmBibleTextMuted
import com.example.ui.theme.WarmBibleTextSecondary
import com.example.ui.theme.WarmBibleWhite

@Composable
fun StudioScreen(
    viewModel: VoiceViewModel,
    modifier: Modifier = Modifier
) {
    val isRecording = viewModel.isRecording.value
    val elapsedSeconds = viewModel.elapsedSeconds.value
    val amplitudes = viewModel.liveAmplitudes.value
    val uiState = viewModel.uiState.value

    val isPlaying = viewModel.isPlaying.value
    val currentPositionMs = viewModel.currentPositionMs.value
    val durationMs = viewModel.durationMs.value
    val currentAudioFile = viewModel.currentAudioFile.value
    val currentResult = viewModel.currentResult.value
    val isOnline = viewModel.isOnline.value
    val playbackSpeed = viewModel.playbackSpeed.value
    val markers = viewModel.recordedMarkers.value

    val selectedTranslationLang = viewModel.selectedTranslationLanguage.value
    val translatedTakeaways = viewModel.translatedTakeaways.value
    val isTranslating = viewModel.isTranslating.value

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BibleBlackBackground)
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hybrid Online & Offline Status Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(BibleLeatherSurface)
                .border(1.dp, GoldBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isOnline) Icons.Default.CloudDone else Icons.Default.CloudOff,
                        contentDescription = null,
                        tint = if (isOnline) SacredEmerald else OfflineAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isOnline) {
                            "Hybrid Online Mode: Real-time Gemini 3.5 Flash Active"
                        } else {
                            "Offline Mode: Audio & Notes Saved Securely on Device"
                        },
                        color = if (isOnline) SacredEmerald else OfflineAmber,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                SacredCrossIcon(size = 13.dp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Waveform Visualizer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(BibleLeatherSurface)
                .border(1.dp, GoldBorder, RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            LiveRecordingWaveform(
                amplitudes = amplitudes,
                isRecording = isRecording,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Notta AI Style Recording Dock
        NottaRecordingDock(
            isRecording = isRecording,
            elapsedSeconds = elapsedSeconds,
            markerCount = markers.size,
            onStartRecording = { viewModel.startRecording() },
            onStopRecording = { viewModel.stopRecording() },
            onCancelRecording = { viewModel.cancelRecording() },
            onAddMarker = { viewModel.addTimelineMarker() }
        )

        // Processing / Analyzing Card
        AnimatedVisibility(
            visible = uiState is UiRecordState.Processing,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            if (uiState is UiRecordState.Processing) {
                ChurchNotesProcessingCard(message = uiState.statusMessage)
            }
        }

        // Error Card
        AnimatedVisibility(
            visible = uiState is UiRecordState.Error,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            if (uiState is UiRecordState.Error) {
                ChurchNotesErrorCard(
                    errorMessage = uiState.message,
                    onRetry = { viewModel.retryTranscription() }
                )
            }
        }

        // Notta Audio Player Preview Card
        if (currentAudioFile != null && currentAudioFile.exists() && !isRecording) {
            Spacer(modifier = Modifier.height(16.dp))
            NottaAudioPlayerCard(
                filePath = currentAudioFile.absolutePath,
                isPlaying = isPlaying,
                currentPositionMs = currentPositionMs,
                durationMs = durationMs,
                playbackSpeed = playbackSpeed,
                onTogglePlayPause = { viewModel.togglePlayback(currentAudioFile.absolutePath) },
                onSeek = { targetMs -> viewModel.seekPlayback(targetMs) },
                onSpeedChange = { newSpeed -> viewModel.setPlaybackSpeed(newSpeed) },
                onSkipBackward = { viewModel.skipBackward() },
                onSkipForward = { viewModel.skipForward() }
            )
        }

        // Notta AI Multilingual Transcription & Takeaways Section
        if (currentResult != null && !isRecording) {
            Spacer(modifier = Modifier.height(16.dp))
            NottaTranscriptionTakeaways(
                result = currentResult,
                selectedTranslationLanguage = selectedTranslationLang,
                translatedTakeaways = translatedTakeaways,
                isTranslating = isTranslating,
                onSelectTranslationLanguage = { lang ->
                    viewModel.translateSummary(lang)
                }
            )
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
private fun ChurchNotesProcessingCard(
    message: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "notta_proc")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(BibleLeatherCard)
            .border(1.5.dp, GoldBorder, RoundedCornerShape(20.dp))
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(GoldGlow),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(34.dp),
                color = GoldFoil,
                strokeWidth = 3.dp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            SacredCrossIcon(size = 18.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Church Notes AI Multilingual Processing",
                color = WarmBibleWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = message,
            color = GoldFoilBright,
            fontSize = 12.5.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ChurchNotesErrorCard(
    errorMessage: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(BibleLeatherCard)
            .border(1.5.dp, RecordingRed.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.ErrorOutline,
            contentDescription = null,
            tint = RecordingRed,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Notice",
            color = WarmBibleWhite,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = errorMessage,
            color = WarmBibleTextSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = BibleLeatherElevated,
                contentColor = GoldFoilBright
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, GoldBorder),
            shape = RoundedCornerShape(20.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                tint = GoldFoil,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Retry with Gemini", fontSize = 13.sp, color = GoldFoilBright)
        }
    }
}
