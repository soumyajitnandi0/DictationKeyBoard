package com.example.dictationkb.audio

import android.content.Context
import android.media.MediaRecorder
import java.io.File
import java.io.IOException

class AudioRecorder(private val appContext: Context) {

    private var mediaRecorder: MediaRecorder? = null
    private var outputFile: File? = null

    fun startRecording(): File {
        if (mediaRecorder != null) {
            stopRecordingSafely()
        }

        val file: File = File.createTempFile("dictation_", ".m4a", appContext.cacheDir)
        val recorder = MediaRecorder()
        recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
        recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        recorder.setAudioEncodingBitRate(128_000)
        recorder.setAudioSamplingRate(44_100)
        recorder.setOutputFile(file.absolutePath)
        try {
            recorder.prepare()
            recorder.start()
        } catch (e: IOException) {
            recorder.reset()
            recorder.release()
            throw e
        }

        mediaRecorder = recorder
        outputFile = file
        return file
    }

    fun stopRecording(): File? {
        val file: File? = outputFile
        stopRecordingSafely()
        return file
    }

    private fun stopRecordingSafely() {
        val recorder: MediaRecorder = mediaRecorder ?: return
        try {
            recorder.stop()
        } catch (_: RuntimeException) {
        } finally {
            recorder.reset()
            recorder.release()
            mediaRecorder = null
        }
    }
}