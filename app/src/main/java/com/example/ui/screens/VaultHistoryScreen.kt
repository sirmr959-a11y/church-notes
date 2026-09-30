package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RecordingEntity
import com.example.ui.VoiceViewModel
import com.example.ui.components.SacredCrossIcon
import com.example.ui.components.formatDuration
import com.example.ui.theme.BibleBlackBackground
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
import com.example.ui.theme.OfflineAmber
import com.example.ui.theme.RecordingRed
import com.example.ui.theme.SacredEmerald
import com.example.ui.theme.WarmBibleTextMuted
import com.example.ui.theme.WarmBibleTextSecondary
import com.example.ui.theme.WarmBibleWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VaultHistoryScreen(
    viewModel: VoiceViewModel,
    modifier: Modifier = Modifier
) {
    val recordings = viewModel.vaultRecordings.value
    val searchQuery = viewModel.searchQuery.value
    val isPlaying = viewModel.isPlaying.value
    val activeAudioPath = viewModel.activeAudioPath.value
    val isOnline = viewModel.isOnline.value

    var itemToDelete by remember { mutableStateOf<RecordingEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BibleBlackBackground)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Gold-bordered Search Box
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            placeholder = {
                Text(
                    "Search sermons, scriptures, languages...",
                    color = WarmBibleTextMuted,
                    fontSize = 13.5.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = GoldFoil,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear",
                            tint = WarmBibleTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("vault_search_field"),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = BibleLeatherSurface,
                unfocusedContainerColor = BibleLeatherSurface,
                focusedBorderColor = GoldFoil,
                unfocusedBorderColor = GoldBorder,
                focusedTextColor = WarmBibleWhite,
                unfocusedTextColor = WarmBibleWhite
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Total Recordings Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SacredCrossIcon(size = 14.dp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Sermon Vault Archive (${recordings.size})",
                    color = WarmBibleWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Stored On-Device",
                color = GoldFoilBright,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (recordings.isEmpty()) {
            EmptyVaultPlaceholder(
                isSearching = searchQuery.isNotBlank(),
                onStartRecording = { viewModel.setTab(0) }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("recordings_list"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(recordings, key = { it.id }) { item ->
                    val isItemPlaying = isPlaying && activeAudioPath == item.audioFilePath

                    ChurchNotesVaultItemCard(
                        recording = item,
                        isPlaying = isItemPlaying,
                        isOnline = isOnline,
                        onTogglePlay = { viewModel.togglePlayback(item.audioFilePath) },
                        onClick = { viewModel.selectVaultRecording(item) },
                        onDelete = { itemToDelete = item },
                        onSync = { viewModel.syncRecording(item) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    itemToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            containerColor = BibleLeatherCard,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SacredCrossIcon(size = 18.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Delete Sermon Note?", color = WarmBibleWhite, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    text = "Permanently remove '${item.title}' and its audio recording from this device?",
                    color = WarmBibleTextSecondary,
                    fontSize = 13.5.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteVaultRecording(item)
                        itemToDelete = null
                    }
                ) {
                    Text("Delete", color = RecordingRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) {
                    Text("Cancel", color = WarmBibleTextSecondary)
                }
            }
        )
    }
}

@Composable
fun ChurchNotesVaultItemCard(
    recording: RecordingEntity,
    isPlaying: Boolean,
    isOnline: Boolean,
    onTogglePlay: () -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onSync: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("vault_item_${recording.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BibleLeatherCard),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, GoldBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Play / Pause Mini Button
                FilledIconButton(
                    onClick = onTogglePlay,
                    modifier = Modifier.size(42.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (isPlaying) GoldFoilBright else GoldFoil,
                        contentColor = BibleLeatherSurface
                    )
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = BibleLeatherSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Title & Details
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recording.title,
                        color = WarmBibleWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Language Chip
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(GoldGlow)
                                .border(1.dp, GoldBorder, RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = recording.detectedLanguage,
                                color = GoldFoilBright,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = WarmBibleTextMuted,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${formatDate(recording.createdAt)} • ${formatDuration(recording.durationSeconds)}",
                            color = WarmBibleTextMuted,
                            fontSize = 11.5.sp
                        )
                    }
                }

                // If offline & not synced, show sync button
                if (recording.isOfflineRecorded && !recording.isSynced && isOnline) {
                    IconButton(
                        onClick = onSync,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "Sync with Gemini",
                            tint = GoldFoil,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Delete Button
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete",
                        tint = WarmBibleTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Preview transcription snippet
            if (recording.transcription.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(BibleLeatherSurface)
                        .border(1.dp, BibleLeatherBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = recording.transcription,
                        color = WarmBibleTextSecondary,
                        fontSize = 12.5.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyVaultPlaceholder(
    isSearching: Boolean,
    onStartRecording: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 50.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(70.dp)
                .clip(CircleShape)
                .background(BibleLeatherSurface)
                .border(1.5.dp, GoldBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            SacredCrossIcon(size = 32.dp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isSearching) "No matching sermons found" else "Your Sermon Vault is Empty",
            color = WarmBibleWhite,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (isSearching) "Try a different scripture or keyword" else "Record your first sermon to generate multilingual transcripts, reflections, and scripture references.",
            color = WarmBibleTextSecondary,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 24.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        if (!isSearching) {
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onStartRecording,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldFoil,
                    contentColor = BibleLeatherSurface
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = null,
                    tint = BibleLeatherSurface,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Start First Sermon Recording", color = BibleLeatherSurface, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
