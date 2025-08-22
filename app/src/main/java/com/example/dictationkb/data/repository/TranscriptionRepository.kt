package com.example.dictationkb.data.repository

import com.example.dictationkb.data.network.GroqApi
import com.example.dictationkb.data.network.GroqTranscriptionResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class TranscriptionRepository(private val api: GroqApi) {

    suspend fun transcribeFile(file: File): Result<String> = withContext(Dispatchers.IO) {
        try {
            val mediaType = "audio/m4a".toMediaTypeOrNull()
            val fileBody = file.asRequestBody(mediaType)
            val part = MultipartBody.Part.createFormData("file", file.name, fileBody)
            val model: RequestBody = "whisper-large-v3".toRequestBody("text/plain".toMediaType())
            val respFormat: RequestBody = "json".toRequestBody("text/plain".toMediaType())
            val response = api.transcribeAudio(part, model, respFormat)
            if (response.isSuccessful) {
                val body: GroqTranscriptionResponse? = response.body()
                val text: String = body?.text ?: ""
                Result.success(text)
            } else {
                Result.failure(IllegalStateException("HTTP ${response.code()} ${response.message()}"))
            }
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }
}