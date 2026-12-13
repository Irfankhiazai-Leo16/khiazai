package com.kidslearning.alphabettracer.audio

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import com.kidslearning.alphabettracer.model.AlphabetLetter
import com.kidslearning.alphabettracer.model.LearningLanguage

/**
 * Manages Android Text-to-Speech pronunciation for English, Urdu, and Arabic letters.
 */
class PronunciationManager(
    context: Context,
    private val onAvailabilityChanged: (Boolean) -> Unit = {}
) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = TextToSpeech(appContext, this)
    private var isInitialized = false
    private var pendingLetter: AlphabetLetter? = null
    private var currentLanguage: LearningLanguage = LearningLanguage.ENGLISH

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            tts?.setSpeechRate(0.82f)
            tts?.setPitch(1.05f)
            val available = applyLanguage(currentLanguage)
            onAvailabilityChanged(available)
            pendingLetter?.let {
                pendingLetter = null
                speakLetter(it)
            }
        } else {
            isInitialized = false
            onAvailabilityChanged(false)
        }
    }

    fun prepareLanguage(language: LearningLanguage): Boolean {
        currentLanguage = language
        if (!isInitialized) return true
        val available = applyLanguage(language)
        onAvailabilityChanged(available)
        return available
    }

    fun speakLetter(letter: AlphabetLetter) {
        currentLanguage = letter.language
        if (!isInitialized) {
            pendingLetter = letter
            return
        }
        applyLanguage(letter.language)
        tts?.speak(
            letter.spokenText,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "letter_${letter.language.id}_${letter.symbol}"
        )
    }

    fun speakFeedback(language: LearningLanguage, message: String) {
        if (!isInitialized || message.isBlank()) return
        currentLanguage = language
        applyLanguage(language)
        tts?.speak(
            message,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "feedback_${language.id}_${System.currentTimeMillis()}"
        )
    }

    fun openInstallTtsData() {
        val intent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { appContext.startActivity(intent) }
    }

    fun release() {
        pendingLetter = null
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
    }

    private fun applyLanguage(language: LearningLanguage): Boolean {
        val engine = tts ?: return false
        val primaryResult = engine.setLanguage(language.primaryLocale)
        if (isLocaleUsable(primaryResult)) {
            return true
        }
        val fallbackResult = engine.setLanguage(language.fallbackLocale)
        return isLocaleUsable(fallbackResult)
    }

    private fun isLocaleUsable(result: Int): Boolean =
        result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
}
