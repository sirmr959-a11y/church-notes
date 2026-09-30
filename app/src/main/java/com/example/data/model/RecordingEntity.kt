package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recordings")
data class RecordingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val audioFilePath: String,
    val durationSeconds: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val transcription: String,
    val takeaways: String, // Stored as newline or bullet delimited string
    val detectedLanguage: String = "English",
    val translatedSummary: String = "",
    val translatedLanguage: String = "",
    val scriptures: String = "",
    val isOfflineRecorded: Boolean = false,
    val isSynced: Boolean = true,
    val isFavorite: Boolean = false
)
