package com.example.audio

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

sealed interface TtsPlaybackEvent {
    data object Unavailable : TtsPlaybackEvent
    data object FallbackVoiceUsed : TtsPlaybackEvent
}

class GreekTtsManager(
    context: Context,
    private val onEvent: (TtsPlaybackEvent) -> Unit = {},
) : TextToSpeech.OnInitListener {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var hasGreekVoice = false
    private var fallbackNoticeShown = false

    private val _isPlayingDialogue = MutableStateFlow(false)
    val isPlayingDialogue: StateFlow<Boolean> = _isPlayingDialogue.asStateFlow()

    private val _activeDialogueLineIndex = MutableStateFlow<Int?>(null)
    val activeDialogueLineIndex: StateFlow<Int?> = _activeDialogueLineIndex.asStateFlow()

    private val _speakingTokenText = MutableStateFlow<String?>(null)
    val speakingTokenText: StateFlow<String?> = _speakingTokenText.asStateFlow()

    private var dialogueQueue: List<String> = emptyList()
    private var dialogueRunId: Int = 0

    init {
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            isReady = false
            return
        }
        val engine = tts ?: return
        val greekLocale = Locale.forLanguageTag("el-GR")
        val langResult = engine.setLanguage(greekLocale)
        hasGreekVoice = langResult != TextToSpeech.LANG_MISSING_DATA &&
            langResult != TextToSpeech.LANG_NOT_SUPPORTED
        if (!hasGreekVoice) {
            val fallbackLocale = Locale.forLanguageTag("el")
            val fbResult = engine.setLanguage(fallbackLocale)
            hasGreekVoice = fbResult != TextToSpeech.LANG_MISSING_DATA &&
                fbResult != TextToSpeech.LANG_NOT_SUPPORTED
        }
        engine.setSpeechRate(0.9f)
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}

            override fun onDone(utteranceId: String?) {
                mainHandler.post { handleUtteranceComplete(utteranceId) }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post { handleUtteranceComplete(utteranceId) }
            }
        })
        isReady = true
    }

    fun speakSingle(text: String) {
        stop()
        val engine = tts
        if (!isReady || engine == null) {
            onEvent(TtsPlaybackEvent.Unavailable)
            return
        }
        if (!hasGreekVoice && !fallbackNoticeShown) {
            fallbackNoticeShown = true
            onEvent(TtsPlaybackEvent.FallbackVoiceUsed)
        }
        _speakingTokenText.value = text
        val id = "single_${UUID.randomUUID()}"
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
    }

    fun playDialogue(lines: List<String>) {
        if (lines.isEmpty()) return
        stop()
        val engine = tts
        if (!isReady || engine == null) {
            onEvent(TtsPlaybackEvent.Unavailable)
            return
        }
        if (!hasGreekVoice && !fallbackNoticeShown) {
            fallbackNoticeShown = true
            onEvent(TtsPlaybackEvent.FallbackVoiceUsed)
        }
        dialogueRunId++
        dialogueQueue = lines
        _isPlayingDialogue.value = true
        speakDialogueLine(index = 0, runId = dialogueRunId)
    }

    private fun speakDialogueLine(index: Int, runId: Int) {
        if (runId != dialogueRunId || !_isPlayingDialogue.value || index >= dialogueQueue.size) {
            stop()
            return
        }
        val engine = tts ?: run {
            stop()
            return
        }
        val text = dialogueQueue[index]
        _activeDialogueLineIndex.value = index
        _speakingTokenText.value = text
        val id = "diag_${runId}_$index"
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
    }

    private fun handleUtteranceComplete(utteranceId: String?) {
        if (utteranceId == null) return
        if (utteranceId.startsWith("single_")) {
            _speakingTokenText.value = null
            return
        }
        if (utteranceId.startsWith("diag_")) {
            val parts = utteranceId.split("_")
            if (parts.size == 3) {
                val runId = parts[1].toIntOrNull() ?: return
                val lineIdx = parts[2].toIntOrNull() ?: return
                if (runId == dialogueRunId && _isPlayingDialogue.value) {
                    val nextIdx = lineIdx + 1
                    if (nextIdx < dialogueQueue.size) {
                        mainHandler.postDelayed({
                            speakDialogueLine(nextIdx, runId)
                        }, 380L)
                    } else {
                        stop()
                    }
                }
            }
        }
    }

    fun stop() {
        dialogueRunId++
        dialogueQueue = emptyList()
        _isPlayingDialogue.value = false
        _activeDialogueLineIndex.value = null
        _speakingTokenText.value = null
        tts?.stop()
    }

    fun release() {
        stop()
        mainHandler.removeCallbacksAndMessages(null)
        tts?.shutdown()
        tts = null
    }
}
