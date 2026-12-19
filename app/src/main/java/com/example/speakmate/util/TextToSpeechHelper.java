package com.example.speakmate.util;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.util.Log;

import java.util.Locale;

/**
 * Utility helper managing Android TextToSpeech engine initialization, speech output,
 * queue control, and mute state.
 */
public class TextToSpeechHelper implements TextToSpeech.OnInitListener {

    private static final String TAG = "TextToSpeechHelper";

    private TextToSpeech tts;
    private boolean isInitialized = false;
    private boolean isMuted = false;
    private String pendingTextToSpeak = null;

    public TextToSpeechHelper(Context context) {
        if (context != null) {
            this.tts = new TextToSpeech(context.getApplicationContext(), this);
        }
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int result = tts.setLanguage(Locale.US);
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e(TAG, "US English Language is not supported on this device.");
            } else {
                isInitialized = true;
                tts.setSpeechRate(0.95f); // Natural conversational pace
                if (pendingTextToSpeak != null && !isMuted) {
                    speak(pendingTextToSpeak);
                    pendingTextToSpeak = null;
                }
            }
        } else {
            Log.e(TAG, "Initialization of TextToSpeech failed with status code: " + status);
        }
    }

    /**
     * Speaks the provided string aloud if TTS is initialized and unmuted.
     */
    public void speak(String text) {
        if (text == null || text.trim().isEmpty() || isMuted) {
            return;
        }

        if (isInitialized && tts != null) {
            tts.stop();
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "SpeakMate_TTS_ID");
        } else {
            pendingTextToSpeak = text;
        }
    }

    /**
     * Sets speech rate speed factor.
     */
    public void setSpeechRate(float rate) {
        if (isInitialized && tts != null) {
            tts.setSpeechRate(rate);
        }
    }

    /**
     * Stops current speech playback.
     */
    public void stop() {
        if (isInitialized && tts != null) {
            tts.stop();
        }
    }

    /**
     * Toggles speech mute status.
     * @return new mute status (true if muted, false if unmuted).
     */
    public boolean toggleMute() {
        this.isMuted = !this.isMuted;
        if (isMuted) {
            stop();
        }
        return isMuted;
    }

    public boolean isMuted() {
        return isMuted;
    }

    public void setMuted(boolean muted) {
        this.isMuted = muted;
        if (isMuted) {
            stop();
        }
    }

    /**
     * Shuts down and releases TextToSpeech resources safely.
     */
    public void shutdown() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
            isInitialized = false;
        }
    }
}

// Updated for SpeakMate modular release
