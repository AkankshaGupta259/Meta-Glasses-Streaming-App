package com.meta.wearable.dat.externalsampleapps.cameraaccess.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

object TTSManager : TextToSpeech.OnInitListener {

    private const val TAG = "TTSManager"

    private var tts: TextToSpeech? = null
    private var initialized = false

    fun initialize(context: Context) {
        if (tts == null) {
            tts = TextToSpeech(context.applicationContext, this)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            initialized = true
            tts?.language = Locale.US
            Log.d(TAG, "TTS initialized")
        } else {
            Log.e(TAG, "TTS init failed")
        }
    }

    fun speak(text: String) {
        if (!initialized) return

        tts?.speak(
            text,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "isl_prediction"
        )
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}
