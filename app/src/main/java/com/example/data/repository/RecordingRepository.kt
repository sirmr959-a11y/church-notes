package com.example.data.repository

import com.example.data.local.RecordingDao
import com.example.data.model.RecordingEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

class RecordingRepository(private val recordingDao: RecordingDao) {

    val allRecordings: Flow<List<RecordingEntity>> = recordingDao.getAllRecordings()

    fun searchRecordings(query: String): Flow<List<RecordingEntity>> {
        return recordingDao.searchRecordings(query)
    }

    suspend fun getRecordingById(id: Long): RecordingEntity? = withContext(Dispatchers.IO) {
        recordingDao.getRecordingById(id)
    }

    suspend fun insertRecording(recording: RecordingEntity): Long = withContext(Dispatchers.IO) {
        recordingDao.insertRecording(recording)
    }

    suspend fun updateRecording(recording: RecordingEntity) = withContext(Dispatchers.IO) {
        recordingDao.updateRecording(recording)
    }

    suspend fun deleteRecording(recording: RecordingEntity) = withContext(Dispatchers.IO) {
        // Also remove physical audio file if exists
        try {
            val file = File(recording.audioFilePath)
            if (file.exists()) {
                file.delete()
            }
        } catch (_: Exception) {
        }
        recordingDao.deleteRecording(recording)
    }
}
