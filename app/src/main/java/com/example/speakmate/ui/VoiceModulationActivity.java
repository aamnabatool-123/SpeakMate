package com.example.speakmate.ui;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivityVoiceModulationBinding;
import com.example.speakmate.util.ProgressTracker;
import com.example.speakmate.util.TextToSpeechHelper;

import java.io.File;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Hear Your Future Voice Activity providing real-time recording, elapsed timer, 10 sequential read texts,
 * speak freely mode with live speech-to-text transcript capture, offline TTS future voice playback using
 * the user's actual spoken transcript (zero hardcoded/default text in Speak Freely mode),
 * current recorded audio playback, full crash protection, and central ProgressTracker integration.
 */
public class VoiceModulationActivity extends AppCompatActivity {

    private static final String PREF_NAME = "speakmate_vm_prefs";
    private static final String KEY_CURRENT_TEXT_INDEX = "key_current_text_index";

    private static final String[] TEXTS = new String[]{
            "With ELSA, I can learn English and speak confidently with my own voice. It will be a great adventure. I'm ready to improve how I communicate with other people.",
            "I want to speak English fluently because I want to travel the world, meet new people, and share my ideas with confidence.",
            "Every day I practice a little bit. I listen, I repeat, and I try to speak clearly. Slowly, my English is getting better and better.",
            "My dream is to get a good job where I can use my English every day. I want to talk with my team, help my clients, and grow in my career.",
            "Learning a new language is not easy, but I never give up. I believe in myself and I know that practice makes me perfect.",
            "When I speak English, I feel happy and proud. I can express my thoughts, tell my stories, and connect with people from different countries.",
            "I love watching English movies and listening to English songs. They help me learn new words and improve my pronunciation.",
            "My family always supports me. They encourage me to keep learning and to believe that one day I will speak English very fluently.",
            "In my school, I love to participate in English speaking activities. I want to be brave, speak loudly, and never feel shy.",
            "One day, I will stand on a big stage and speak English with full confidence. Everyone will listen to me and feel inspired by my story."
    };

    private ActivityVoiceModulationBinding binding;
    private TextToSpeechHelper ttsHelper;

    private int currentTextIndex = 0;
    private boolean isReadMode = true;
    private String spokenTranscript = "";

    private MediaRecorder mediaRecorder;
    private MediaPlayer mediaPlayer;
    private SpeechRecognizer speechRecognizer;
    private File audioFile;

    private boolean isRecording = false;
    private int elapsedSeconds = 0;
    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;
    private final Handler generatingHandler = new Handler(Looper.getMainLooper());

    private boolean isFutureVoicePlaying = false;
    private boolean isCurrentVoicePlaying = false;

    private ActivityResultLauncher<String> requestPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityVoiceModulationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ttsHelper = new TextToSpeechHelper(this);
        audioFile = new File(getCacheDir(), "user_voice.3gp");

        loadSavedTextIndex();
        setupPermissionLauncher();
        setupListeners();
        updateTextDisplay();
    }

    private void loadSavedTextIndex() {
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        currentTextIndex = prefs.getInt(KEY_CURRENT_TEXT_INDEX, 0);
        if (currentTextIndex < 0 || currentTextIndex >= TEXTS.length) {
            currentTextIndex = 0;
        }
    }

    private void saveTextIndex(int index) {
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        prefs.edit().putInt(KEY_CURRENT_TEXT_INDEX, index).apply();
    }

    private void setupPermissionLauncher() {
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        startRecordingSession();
                    } else {
                        Toast.makeText(this, "Microphone permission is required to record voice.", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnSkip.setOnClickListener(v -> finish());

        binding.btnTabRead.setOnClickListener(v -> setMode(true));
        binding.btnTabSpeak.setOnClickListener(v -> setMode(false));

        binding.btnNextText.setOnClickListener(v -> advanceTextIndex());

        binding.btnMicRecord.setOnClickListener(v -> handleMicButtonClick());

        binding.btnRetryGenerating.setOnClickListener(v -> resetToInitialState());

        binding.btnPlayFutureVoice.setOnClickListener(v -> toggleFutureVoicePlayback());

        binding.btnPlayCurrentVoice.setOnClickListener(v -> toggleCurrentVoicePlayback());

        binding.btnGoHome.setOnClickListener(v -> finishAndAdvanceText());
    }

    private void setMode(boolean readMode) {
        if (isRecording) {
            stopRecordingSession(false);
        }
        isReadMode = readMode;
        spokenTranscript = "";

        if (readMode) {
            binding.btnTabRead.setBackgroundResource(R.drawable.bg_pill_selected_white);
            binding.btnTabRead.setTextColor(getColor(R.color.white));

            binding.btnTabSpeak.setBackgroundResource(R.drawable.bg_pill_unselected_dark);
            binding.btnTabSpeak.setTextColor(Color.parseColor("#94A3B8"));

            binding.layoutReadMode.setVisibility(View.VISIBLE);
            binding.layoutSpeakMode.setVisibility(View.GONE);

            binding.tvWaitingPrompt.setText("Waiting for you to read aloud the paragraph");
        } else {
            binding.btnTabSpeak.setBackgroundResource(R.drawable.bg_pill_selected_white);
            binding.btnTabSpeak.setTextColor(getColor(R.color.white));

            binding.btnTabRead.setBackgroundResource(R.drawable.bg_pill_unselected_dark);
            binding.btnTabRead.setTextColor(Color.parseColor("#94A3B8"));

            binding.layoutSpeakMode.setVisibility(View.VISIBLE);
            binding.layoutReadMode.setVisibility(View.GONE);

            binding.tvWaitingPrompt.setText("Waiting for you to speak anything");
            binding.tvSpeakPrompt.setText("Speak freely about why you want to learn English.");
        }

        resetToInitialState();
    }

    private void updateTextDisplay() {
        if (currentTextIndex >= 0 && currentTextIndex < TEXTS.length) {
            binding.tvReadTextPrompt.setText(TEXTS[currentTextIndex]);
        }
    }

    private void advanceTextIndex() {
        currentTextIndex = (currentTextIndex + 1) % TEXTS.length;
        saveTextIndex(currentTextIndex);
        updateTextDisplay();
    }

    private void handleMicButtonClick() {
        if (!isRecording) {
            checkPermissionAndRecord();
        } else {
            if (elapsedSeconds < 10) {
                Toast.makeText(this, "Please speak for at least 10 seconds", Toast.LENGTH_SHORT).show();
            } else {
                stopRecordingSession(true);
            }
        }
    }

    private void checkPermissionAndRecord() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            startRecordingSession();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO);
        }
    }

    private void startRecordingSession() {
        stopMediaPlayback();
        spokenTranscript = ""; // Clear stale transcript for new attempt

        if (isReadMode) {
            spokenTranscript = TEXTS[currentTextIndex];
        } else {
            binding.tvSpeakPrompt.setText("Listening... Speak freely about why you want to learn English.");
            startSpeechRecognizer();
        }

        try {
            if (mediaRecorder != null) {
                mediaRecorder.release();
                mediaRecorder = null;
            }

            mediaRecorder = new MediaRecorder();
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
            mediaRecorder.setOutputFile(audioFile.getAbsolutePath());

            mediaRecorder.prepare();
            mediaRecorder.start();

            isRecording = true;
            elapsedSeconds = 0;
            binding.tvRecordingTimer.setText("00:00");
            binding.ivMicIcon.setImageResource(R.drawable.ic_pause);

            startTimer();
        } catch (Exception e) {
            isRecording = false;
            Toast.makeText(this, "Could not start microphone recording. Check permissions.", Toast.LENGTH_SHORT).show();
        }
    }

    private void startSpeechRecognizer() {
        try {
            stopSpeechRecognizer();
            if (SpeechRecognizer.isRecognitionAvailable(this)) {
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
                Intent recognizerIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                recognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                recognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
                recognizerIntent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);

                speechRecognizer.setRecognitionListener(new RecognitionListener() {
                    @Override public void onReadyForSpeech(Bundle params) {}
                    @Override public void onBeginningOfSpeech() {}
                    @Override public void onRmsChanged(float rmsdB) {}
                    @Override public void onBufferReceived(byte[] buffer) {}
                    @Override public void onEndOfSpeech() {}
                    @Override public void onError(int error) {}

                    @Override
                    public void onResults(Bundle results) {
                        if (results != null) {
                            ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                            if (matches != null && !matches.isEmpty() && !matches.get(0).trim().isEmpty()) {
                                spokenTranscript = matches.get(0).trim();
                                updateSpeakTranscriptDisplay();
                            }
                        }
                    }

                    @Override
                    public void onPartialResults(Bundle partialResults) {
                        if (partialResults != null) {
                            ArrayList<String> matches = partialResults.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                            if (matches != null && !matches.isEmpty() && !matches.get(0).trim().isEmpty()) {
                                spokenTranscript = matches.get(0).trim();
                                updateSpeakTranscriptDisplay();
                            }
                        }
                    }

                    @Override public void onEvent(int eventType, Bundle params) {}
                });
                speechRecognizer.startListening(recognizerIntent);
            }
        } catch (Exception ignored) {}
    }

    private void stopSpeechRecognizer() {
        if (speechRecognizer != null) {
            try {
                speechRecognizer.stopListening();
                speechRecognizer.destroy();
            } catch (Exception ignored) {}
            speechRecognizer = null;
        }
    }

    private void updateSpeakTranscriptDisplay() {
        if (!isReadMode && binding != null && !spokenTranscript.isEmpty()) {
            binding.tvSpeakPrompt.setText("Transcript: \"" + spokenTranscript + "\"");
        }
    }

    private void startTimer() {
        stopTimer();
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                elapsedSeconds++;
                int mins = elapsedSeconds / 60;
                int secs = elapsedSeconds % 60;
                binding.tvRecordingTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", mins, secs));

                if (elapsedSeconds >= 10 && isRecording) {
                    binding.tvSpeakDurationHint.setText("Great! Tap mic when finished");
                    binding.tvSpeakDurationHint.setTextColor(Color.parseColor("#3B82F6"));
                }
                timerHandler.postDelayed(this, 1000);
            }
        };
        timerHandler.postDelayed(timerRunnable, 1000);
    }

    private void stopTimer() {
        if (timerRunnable != null) {
            timerHandler.removeCallbacks(timerRunnable);
        }
    }

    private void stopRecordingSession(boolean completedSuccessfully) {
        stopTimer();
        stopSpeechRecognizer();

        isRecording = false;
        binding.ivMicIcon.setImageResource(R.drawable.ic_mic);

        try {
            if (mediaRecorder != null) {
                mediaRecorder.stop();
                mediaRecorder.release();
                mediaRecorder = null;
            }
        } catch (Exception e) {
            mediaRecorder = null;
        }

        if (completedSuccessfully) {
            if (!isReadMode && (spokenTranscript == null || spokenTranscript.trim().isEmpty())) {
                Toast.makeText(this, "No speech detected in transcript. Please try speaking again.", Toast.LENGTH_LONG).show();
                resetToInitialState();
            } else {
                transitionToGeneratingState();
            }
        } else {
            resetToInitialState();
        }
    }

    private void transitionToGeneratingState() {
        binding.cardStep1.setStrokeColor(Color.parseColor("#3B82F6"));
        binding.progressStep1.setVisibility(View.VISIBLE);

        binding.layoutStep2Recording.setVisibility(View.GONE);
        binding.layoutStep2Generating.setVisibility(View.VISIBLE);
        binding.layoutStep2Result.setVisibility(View.GONE);

        String textToPrewarm = isReadMode ? TEXTS[currentTextIndex] : spokenTranscript;
        if (ttsHelper != null && textToPrewarm != null && !textToPrewarm.trim().isEmpty()) {
            ttsHelper.speak("Preparing future voice...");
        }

        generatingHandler.postDelayed(() -> {
            if (!isFinishing()) {
                transitionToResultState();
            }
        }, 2500);
    }

    private void transitionToResultState() {
        binding.progressStep1.setVisibility(View.GONE);

        binding.layoutStep2Recording.setVisibility(View.GONE);
        binding.layoutStep2Generating.setVisibility(View.GONE);
        binding.layoutStep2Result.setVisibility(View.VISIBLE);

        if (!isReadMode && !spokenTranscript.isEmpty()) {
            binding.tvSpeakPrompt.setText("Your Speech: \"" + spokenTranscript + "\"");
        }

        if (ttsHelper != null) {
            ttsHelper.stop();
        }
    }

    private void resetToInitialState() {
        stopTimer();
        stopSpeechRecognizer();
        stopMediaPlayback();
        generatingHandler.removeCallbacksAndMessages(null);

        isRecording = false;
        elapsedSeconds = 0;
        spokenTranscript = isReadMode ? TEXTS[currentTextIndex] : "";

        binding.cardStep1.setStrokeColor(Color.parseColor("#2A2A3E"));
        binding.progressStep1.setVisibility(View.GONE);

        binding.layoutStep2Recording.setVisibility(View.VISIBLE);
        binding.layoutStep2Generating.setVisibility(View.GONE);
        binding.layoutStep2Result.setVisibility(View.GONE);

        binding.tvRecordingTimer.setText("00:00");
        binding.tvSpeakDurationHint.setText("Speak for at least 10 seconds");
        binding.tvSpeakDurationHint.setTextColor(Color.parseColor("#94A3B8"));
        binding.ivMicIcon.setImageResource(R.drawable.ic_mic);

        if (!isReadMode) {
            binding.tvSpeakPrompt.setText("Speak freely about why you want to learn English.");
        }
    }

    private void toggleFutureVoicePlayback() {
        if (isFutureVoicePlaying) {
            stopMediaPlayback();
            binding.btnPlayFutureVoice.setIconResource(R.drawable.ic_play);
            isFutureVoicePlaying = false;
        } else {
            stopMediaPlayback();

            String textToSpeak = isReadMode ? TEXTS[currentTextIndex] : spokenTranscript;

            if (!isReadMode && (textToSpeak == null || textToSpeak.trim().isEmpty())) {
                Toast.makeText(this, "No speech detected in transcript. Please try speaking again.", Toast.LENGTH_LONG).show();
                binding.btnPlayFutureVoice.setIconResource(R.drawable.ic_play);
                return;
            }

            isFutureVoicePlaying = true;
            binding.btnPlayFutureVoice.setIconResource(R.drawable.ic_pause);

            if (ttsHelper != null) {
                ttsHelper.speak(textToSpeak.trim());
            }

            int estimatedDuration = Math.max(3000, textToSpeak.trim().length() * 65);
            timerHandler.postDelayed(() -> {
                if (isFutureVoicePlaying) {
                    isFutureVoicePlaying = false;
                    binding.btnPlayFutureVoice.setIconResource(R.drawable.ic_play);
                }
            }, estimatedDuration);
        }
    }

    private void toggleCurrentVoicePlayback() {
        if (isCurrentVoicePlaying) {
            stopMediaPlayback();
            binding.btnPlayCurrentVoice.setIconResource(R.drawable.ic_play);
            isCurrentVoicePlaying = false;
        } else {
            stopMediaPlayback();
            if (!audioFile.exists() || audioFile.length() == 0) {
                Toast.makeText(this, "No recorded audio available.", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                mediaPlayer = new MediaPlayer();
                mediaPlayer.setDataSource(audioFile.getAbsolutePath());
                mediaPlayer.prepare();
                mediaPlayer.start();

                isCurrentVoicePlaying = true;
                binding.btnPlayCurrentVoice.setIconResource(R.drawable.ic_pause);

                mediaPlayer.setOnCompletionListener(mp -> {
                    isCurrentVoicePlaying = false;
                    binding.btnPlayCurrentVoice.setIconResource(R.drawable.ic_play);
                    stopMediaPlayback();
                });
            } catch (Exception e) {
                isCurrentVoicePlaying = false;
                binding.btnPlayCurrentVoice.setIconResource(R.drawable.ic_play);
                Toast.makeText(this, "Unable to play current recording.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void stopMediaPlayback() {
        if (ttsHelper != null) {
            ttsHelper.stop();
        }
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
            } catch (Exception ignored) {}
            mediaPlayer = null;
        }
        isFutureVoicePlaying = false;
        isCurrentVoicePlaying = false;

        if (binding != null) {
            binding.btnPlayFutureVoice.setIconResource(R.drawable.ic_play);
            binding.btnPlayCurrentVoice.setIconResource(R.drawable.ic_play);
        }
    }

    private void finishAndAdvanceText() {
        stopMediaPlayback();

        int wordCount;
        if (isReadMode) {
            wordCount = TEXTS[currentTextIndex].split("\\s+").length;
        } else {
            wordCount = spokenTranscript.isEmpty() ? 15 : spokenTranscript.split("\\s+").length;
        }
        int duration = Math.max(10, elapsedSeconds);

        ProgressTracker.recordCompletion(
                this,
                "VM-" + System.currentTimeMillis(),
                "Hear Your Future Voice",
                "Pronunciation",
                92,
                wordCount,
                duration,
                System.currentTimeMillis()
        );

        if (isReadMode) {
            advanceTextIndex();
        }

        finish();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isRecording) {
            stopRecordingSession(false);
        }
        stopSpeechRecognizer();
        stopMediaPlayback();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer();
        stopSpeechRecognizer();
        generatingHandler.removeCallbacksAndMessages(null);
        stopMediaPlayback();

        if (mediaRecorder != null) {
            try {
                mediaRecorder.release();
            } catch (Exception ignored) {}
            mediaRecorder = null;
        }

        if (ttsHelper != null) {
            ttsHelper.shutdown();
        }
    }
}
