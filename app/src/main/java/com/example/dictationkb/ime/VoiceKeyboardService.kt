package com.example.dictationkb.ime

import android.inputmethodservice.InputMethodService
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.InputConnection
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import android.widget.ProgressBar
import android.widget.TextView
import android.view.ViewGroup
import android.widget.Toast
import com.example.dictationkb.R
import com.example.dictationkb.BuildConfig
import com.example.dictationkb.audio.AudioRecorder
import com.example.dictationkb.data.network.RetrofitClient
import com.example.dictationkb.data.repository.TranscriptionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import java.io.File
import android.content.Intent
import android.provider.Settings

class VoiceKeyboardService : InputMethodService() {

    private lateinit var audioRecorder: AudioRecorder
    private lateinit var transcriptionRepository: TranscriptionRepository

    private var currentRecordingFile: File? = null
    private var processingJob: Job? = null
    private var continuousBackspaceJob: Job? = null
    
    // UI Views
    private lateinit var btnSettings: View

    override fun onCreate() {
        super.onCreate()
        audioRecorder = AudioRecorder(applicationContext)
        val api = RetrofitClient.createGroqApi { getGroqApiKey() }
        transcriptionRepository = TranscriptionRepository(api)
    }

    override fun onCreateInputView(): View {
        val view = LayoutInflater.from(this).inflate(R.layout.keyboard_view, null)
        val title: TextView = view.findViewById(R.id.speakNowText)
        val recordContainer: View = view.findViewById(R.id.recordButtonContainer)
        btnSettings = view.findViewById(R.id.settingsButton)
        val btnClose: View = view.findViewById(R.id.closeButton)
        val progress: ProgressBar = view.findViewById(R.id.progressBar)
        val statusText: TextView = view.findViewById(R.id.statusText)
        val pulseRing: View = view.findViewById(R.id.pulseRing)


        fun startPulse() {
            pulseRing.clearAnimation()
            pulseRing.visibility = View.VISIBLE
            
            // pulse
            val pulseAnim = ScaleAnimation(
                1.0f, 1.15f, 1.0f, 1.15f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
            )
            pulseAnim.duration = 1000
            pulseAnim.repeatMode = Animation.REVERSE
            pulseAnim.repeatCount = Animation.INFINITE
            
            pulseRing.startAnimation(pulseAnim)
        }

        fun stopPulse() {
            pulseRing.clearAnimation()
            pulseRing.visibility = View.GONE
        }

        recordContainer.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    try {
                        currentRecordingFile = audioRecorder.startRecording()
                        title.text = getString(R.string.recording)
                        startPulse()
                        progress.visibility = View.GONE
                        statusText.visibility = View.GONE
                    } catch (t: Throwable) {
                        Toast.makeText(this, "Failed to start recording", Toast.LENGTH_SHORT).show()
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    val file = audioRecorder.stopRecording()
                    title.text = getString(R.string.processing)
                    progress.visibility = View.VISIBLE
                    stopPulse()
                    if (file != null) {
                        processTranscription(file, title, progress, statusText)
                    } else {
                        title.text = getString(R.string.speak_now)
                        progress.visibility = View.GONE
                        statusText.visibility = View.GONE
                    }
                    true
                }
                else -> false
            }
        }

        setupSettingsButton()

        btnClose.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    // Start continuous backspace on long press
                    startContinuousBackspace()
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    // Stop continuous backspace
                    stopContinuousBackspace()
                    // Single tap: delete one character
                    val ic: InputConnection? = currentInputConnection
                    if (ic != null) {
                        ic.deleteSurroundingText(1, 0)
                    }
                    true
                }
                else -> false
            }
        }
        return view
    }

    private fun processTranscription(file: File, title: TextView, progress: ProgressBar, statusText: TextView) {
        processingJob?.cancel()
        processingJob = CoroutineScope(Dispatchers.IO).launch {
            val result = transcriptionRepository.transcribeFile(file)
            withContext(Dispatchers.Main) {
                progress.visibility = View.GONE
                title.text = getString(R.string.speak_now)
                result.fold(onSuccess = { text ->
                    if (text.isNotBlank()) {
                        commitText(text)
                        Toast.makeText(this@VoiceKeyboardService, R.string.inserted, Toast.LENGTH_SHORT).show()
                        statusText.text = getString(R.string.inserted)
                        statusText.visibility = View.VISIBLE
                    } else {
                        Toast.makeText(this@VoiceKeyboardService, R.string.no_text, Toast.LENGTH_SHORT).show()
                        statusText.text = getString(R.string.no_text)
                        statusText.visibility = View.VISIBLE
                    }
                }, onFailure = { e ->
                    Toast.makeText(this@VoiceKeyboardService, "Transcription failed", Toast.LENGTH_SHORT).show()
                    statusText.text = "Transcription failed"
                    statusText.visibility = View.VISIBLE
                })
            }
        }
    }

    private fun commitText(text: String) {
        val conn: InputConnection? = currentInputConnection
        conn?.commitText(text, 1)
    }

    private fun getGroqApiKey(): String = BuildConfig.GROQ_API_KEY

    private fun setupSettingsButton() {
        btnSettings.setOnClickListener {
            openKeyboardSettings()
        }
    }

    private fun openKeyboardSettings() {
        val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }

    private fun startContinuousBackspace() {
        continuousBackspaceJob?.cancel()
        continuousBackspaceJob = CoroutineScope(Dispatchers.Main).launch {
            while (true) {
                delay(100)
                val ic: InputConnection? = currentInputConnection
                if (ic != null) {
                    ic.deleteSurroundingText(1, 0)
                }
            }
        }
    }

    private fun stopContinuousBackspace() {
        continuousBackspaceJob?.cancel()
        continuousBackspaceJob = null
    }
}


