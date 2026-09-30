package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BibleLeatherBorder
import com.example.ui.theme.BibleLeatherCard
import com.example.ui.theme.BibleLeatherElevated
import com.example.ui.theme.BibleLeatherSurface
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBorderStrong
import com.example.ui.theme.GoldFoil
import com.example.ui.theme.GoldFoilBright
import com.example.ui.theme.GoldFoilDark
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.RecordingRed
import com.example.ui.theme.RecordingRedGlow
import com.example.ui.theme.WarmBibleTextMuted
import com.example.ui.theme.WarmBibleTextSecondary
import com.example.ui.theme.WarmBibleWhite

@Composable
fun NottaRecordingDock(
    isRecording: Boolean,
    elapsedSeconds: Int,
    markerCount: Int,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onCancelRecording: () -> Unit,
    onAddMarker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "notta_rec")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rec_pulse"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(BibleLeatherCard)
            .border(
                1.5.dp,
                if (isRecording) RecordingRed.copy(alpha = 0.6f) else GoldBorder,
                RoundedCornerShape(22.dp)
            )
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Digital Timer Display (Notta AI Style)
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(30.dp))
                .background(BibleLeatherSurface)
                .border(
                    1.dp,
                    if (isRecording) RecordingRed.copy(alpha = 0.4f) else GoldBorder,
                    RoundedCornerShape(30.dp)
                )
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isRecording) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(RecordingRed)
                )
                Spacer(modifier = Modifier.width(10.dp))
            } else {
                Icon(
                    imageVector = Icons.Default.FiberManualRecord,
                    contentDescription = null,
                    tint = GoldFoilDark,
                    modifier = Modifier.size(10.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            Text(
                text = formatDuration(elapsedSeconds),
                color = if (isRecording) RecordingRed else WarmBibleWhite,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp,
                modifier = Modifier.testTag("timer_display")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = if (isRecording) {
                "Sermon Live Audio Recording..."
            } else {
                "Tap 'Start Recording' to transcribe sermon & reflections"
            },
            color = if (isRecording) GoldFoilBright else WarmBibleTextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Actions Row
        if (!isRecording) {
            // START RECORDING BUTTON (Gold Foil styling)
            Button(
                onClick = onStartRecording,
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(54.dp)
                    .testTag("start_recording_button"),
                shape = RoundedCornerShape(27.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldFoil,
                    contentColor = BibleLeatherSurface
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "Start Recording",
                    modifier = Modifier.size(24.dp),
                    tint = BibleLeatherSurface
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Start Recording",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = BibleLeatherSurface
                )
            }
        } else {
            // Recording Active Actions: Cancel | Add Marker | Stop
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Cancel
                OutlinedButton(
                    onClick = onCancelRecording,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("cancel_recording_button"),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = WarmBibleTextSecondary
                    ),
                    border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                        brush = Brush.horizontalGradient(listOf(BibleLeatherBorder, BibleLeatherBorder))
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cancel",
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Notta Bookmark / Key Verse Marker
                Button(
                    onClick = onAddMarker,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(52.dp)
                        .testTag("add_marker_button"),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BibleLeatherElevated,
                        contentColor = GoldFoilBright
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GoldBorder)
                ) {
                    Icon(
                        imageVector = Icons.Default.BookmarkAdd,
                        contentDescription = "Mark Key Verse",
                        tint = GoldFoil,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (markerCount > 0) "Mark ($markerCount)" else "Key Verse",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // STOP RECORDING BUTTON
                Button(
                    onClick = onStopRecording,
                    modifier = Modifier
                        .weight(1.8f)
                        .height(52.dp)
                        .testTag("stop_recording_button"),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RecordingRed,
                        contentColor = WarmBibleWhite
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Stop Recording",
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Stop",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
