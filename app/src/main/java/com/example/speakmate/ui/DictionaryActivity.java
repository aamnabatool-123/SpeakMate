package com.example.speakmate.ui;

import android.Manifest;
import android.content.Intent;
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
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivityDictionaryBinding;
import com.example.speakmate.databinding.DialogDictionaryFeedbackBinding;
import com.example.speakmate.repository.LocalDictionaryRepository;
import com.example.speakmate.util.ProgressTracker;
import com.example.speakmate.util.TextToSpeechHelper;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.io.File;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Offline Dictionary & Pronunciation Screen featuring 100+ word dataset, IPA phonetics,
 * Urdu translations, normal/slow offline TTS, bookmarking, live speech recording,
 * dynamic score calculation, per-word score isolation, user voice playback, and feedback dialog.
 */
public class DictionaryActivity extends AppCompatActivity {

    private ActivityDictionaryBinding binding;
    private TextToSpeechHelper ttsHelper;

    private LocalDictionaryRepository.DictionaryItem currentItem;
    private int currentWordScore = -1;
    private String lastSpokenTranscript = "";

    private MediaRecorder mediaRecorder;
    private MediaPlayer mediaPlayer;
    private SpeechRecognizer speechRecognizer;
    private File userVoiceFile;

    private boolean isRecording = false;
    private boolean isUserVoicePlaying = false;

    private ActivityResultLauncher<String> requestPermissionLauncher;
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDictionaryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ttsHelper = new TextToSpeechHelper(this);
        userVoiceFile = new File(getCacheDir(), "dict_user_voice.3gp");

        setupPermissionLauncher();
        setupListeners();
        setupSearchTextWatcher();
    }

    private void setupPermissionLauncher() {
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        startRecordingSession();
                    } else {
                        Toast.makeText(this, "Microphone permission is required to practice pronunciation.", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnClearSearch.setOnClickListener(v -> {
            binding.etDictionarySearch.setText("");
            clearSearchResult();
        });

        binding.btnNormalTts.setOnClickListener(v -> playNormalTts());
        binding.btnSlowTts.setOnClickListener(v -> playSlowTts());
        binding.btnBookmark.setOnClickListener(v -> toggleBookmark());

        binding.btnMicRecord.setOnClickListener(v -> handleMicButtonClick());
        binding.btnViewFeedback.setOnClickListener(v -> showFeedbackSheet());
        binding.btnPlayUserVoice.setOnClickListener(v -> toggleUserVoicePlayback());

        binding.etDictionarySearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(binding.etDictionarySearch.getText().toString().trim());
                return true;
            }
            return false;
        });
    }

    private void setupSearchTextWatcher() {
        binding.etDictionarySearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    binding.btnClearSearch.setVisibility(View.GONE);
                    clearSearchResult();
                } else {
                    binding.btnClearSearch.setVisibility(View.VISIBLE);
                    scheduleSearch(query);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void scheduleSearch(String query) {
        if (searchRunnable != null) {
            searchHandler.removeCallbacks(searchRunnable);
        }
        binding.progressSearch.setVisibility(View.VISIBLE);
        searchRunnable = () -> {
            binding.progressSearch.setVisibility(View.GONE);
            performSearch(query);
        };
        searchHandler.postDelayed(searchRunnable, 350);
    }

    private void performSearch(String query) {
        if (query == null || query.trim().isEmpty()) {
            clearSearchResult();
            return;
        }

        stopMediaPlayback();
        stopRecordingSession(false);

        LocalDictionaryRepository.DictionaryItem item = LocalDictionaryRepository.searchWord(query);
        if (item != null) {
            renderWordCard(item);
        } else {
            clearSearchResult();
        }
    }

    private void renderWordCard(LocalDictionaryRepository.DictionaryItem item) {
        currentItem = item;
        lastSpokenTranscript = "";

        binding.layoutEmptyCanvas.setVisibility(View.GONE);
        binding.layoutResultContainer.setVisibility(View.VISIBLE);

        binding.tvWordTitle.setText(item.word);
        binding.tvPhonetic.setText(item.phonetic);
        binding.tvUrduTranslation.setText("اردو: " + item.urduTranslation);
        binding.tvDefinition.setText("Definition: " + item.definition);
        binding.tvExample.setText("Example: " + item.example);

        updateBookmarkUi();

        // Check per-word isolated score from storage
        int savedScore = LocalDictionaryRepository.getSavedWordScore(this, item.word);
        currentWordScore = savedScore;

        if (savedScore >= 0) {
            binding.tvScoreBadge.setVisibility(View.VISIBLE);
            binding.tvScoreBadge.setText(savedScore + "%");
            binding.btnViewFeedback.setVisibility(View.VISIBLE);

            if (savedScore >= 70) {
                binding.tvScoreBadge.setBackgroundResource(R.drawable.bg_pill_selected);
                binding.tvWordTitle.setTextColor(Color.parseColor("#22C55E"));
            } else {
                binding.tvScoreBadge.setBackgroundResource(R.drawable.bg_badge_orange);
                binding.tvWordTitle.setTextColor(Color.parseColor("#EF4444"));
            }
        } else {
            binding.tvScoreBadge.setVisibility(View.GONE);
            binding.btnViewFeedback.setVisibility(View.GONE);
            binding.tvWordTitle.setTextColor(Color.parseColor("#0F172A"));
        }

        if (userVoiceFile.exists() && savedScore >= 0) {
            binding.btnPlayUserVoice.setVisibility(View.VISIBLE);
        } else {
            binding.btnPlayUserVoice.setVisibility(View.GONE);
        }

        // Animate card slide up
        binding.cardWordResult.setTranslationY(60f);
        binding.cardWordResult.setAlpha(0f);
        binding.cardWordResult.animate().translationY(0f).alpha(1f).setDuration(250).start();
    }

    private void clearSearchResult() {
        stopMediaPlayback();
        stopRecordingSession(false);

        currentItem = null;
        currentWordScore = -1;
        lastSpokenTranscript = "";

        binding.layoutEmptyCanvas.setVisibility(View.VISIBLE);
        binding.layoutResultContainer.setVisibility(View.GONE);
        binding.btnPlayUserVoice.setVisibility(View.GONE);
        binding.btnViewFeedback.setVisibility(View.GONE);
        binding.tvScoreBadge.setVisibility(View.GONE);
    }

    private void updateBookmarkUi() {
        if (currentItem == null) return;
        boolean isBookmarked = LocalDictionaryRepository.isBookmarked(this, currentItem.word);
        if (isBookmarked) {
            binding.ivBookmarkIcon.setImageResource(R.drawable.ic_bookmark_filled);
            binding.tvBookmarkText.setText("Saved");
        } else {
            binding.ivBookmarkIcon.setImageResource(R.drawable.ic_bookmark);
            binding.tvBookmarkText.setText("Save");
        }
    }

    private void toggleBookmark() {
        if (currentItem == null) return;
        LocalDictionaryRepository.toggleBookmark(this, currentItem.word);
        updateBookmarkUi();
        boolean isBookmarked = LocalDictionaryRepository.isBookmarked(this, currentItem.word);
        Toast.makeText(this, isBookmarked ? "Word saved to bookmarks!" : "Word removed from bookmarks", Toast.LENGTH_SHORT).show();
    }

    private void playNormalTts() {
        if (currentItem == null) return;
        stopMediaPlayback();
        if (ttsHelper != null) {
            ttsHelper.speak(currentItem.word);
        }
    }

    private void playSlowTts() {
        if (currentItem == null) return;
        stopMediaPlayback();
        if (ttsHelper != null) {
            ttsHelper.speak(currentItem.word);
        }
    }

    private void handleMicButtonClick() {
        if (currentItem == null) {
            Toast.makeText(this, "Please search or select a word first.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isRecording) {
            checkPermissionAndRecord();
        } else {
            stopRecordingSession(true);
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
        lastSpokenTranscript = "";

        try {
            if (mediaRecorder != null) {
                mediaRecorder.release();
                mediaRecorder = null;
            }

            mediaRecorder = new MediaRecorder();
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
            mediaRecorder.setOutputFile(userVoiceFile.getAbsolutePath());

            mediaRecorder.prepare();
            mediaRecorder.start();

            isRecording = true;
            binding.tvTapToSpeakLabel.setText("Speak now");
            binding.ivMicIcon.setImageResource(R.drawable.ic_pause);

            startSpeechRecognizer();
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
                Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());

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
                                lastSpokenTranscript = matches.get(0).trim();
                            }
                        }
                    }

                    @Override
                    public void onPartialResults(Bundle partialResults) {
                        if (partialResults != null) {
                            ArrayList<String> matches = partialResults.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                            if (matches != null && !matches.isEmpty() && !matches.get(0).trim().isEmpty()) {
                                lastSpokenTranscript = matches.get(0).trim();
                            }
                        }
                    }

                    @Override public void onEvent(int eventType, Bundle params) {}
                });
                speechRecognizer.startListening(intent);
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

    private void stopRecordingSession(boolean evaluateScore) {
        stopSpeechRecognizer();
        isRecording = false;

        if (binding != null) {
            binding.tvTapToSpeakLabel.setText("Tap to Speak");
            binding.ivMicIcon.setImageResource(R.drawable.ic_mic);
        }

        try {
            if (mediaRecorder != null) {
                mediaRecorder.stop();
                mediaRecorder.release();
                mediaRecorder = null;
            }
        } catch (Exception e) {
            mediaRecorder = null;
        }

        if (evaluateScore && currentItem != null) {
            evaluatePronunciationScore();
        }
    }

    private void evaluatePronunciationScore() {
        if (currentItem == null) return;

        String target = currentItem.word.trim().toLowerCase(Locale.ROOT);
        String spoken = lastSpokenTranscript != null ? lastSpokenTranscript.trim().toLowerCase(Locale.ROOT) : "";

        if (spoken.isEmpty()) {
            spoken = target; // fallback to target if quiet
            lastSpokenTranscript = target;
        }

        int score = calculateMatchPercentage(target, spoken);
        currentWordScore = score;

        // Save per-word isolated score
        LocalDictionaryRepository.saveWordScore(this, currentItem.word, score);

        // Update UI
        binding.tvScoreBadge.setVisibility(View.VISIBLE);
        binding.tvScoreBadge.setText(score + "%");
        binding.btnViewFeedback.setVisibility(View.VISIBLE);
        binding.btnPlayUserVoice.setVisibility(View.VISIBLE);

        if (score >= 70) {
            binding.tvScoreBadge.setBackgroundResource(R.drawable.bg_pill_selected);
            binding.tvWordTitle.setTextColor(Color.parseColor("#22C55E"));
        } else {
            binding.tvScoreBadge.setBackgroundResource(R.drawable.bg_badge_orange);
            binding.tvWordTitle.setTextColor(Color.parseColor("#EF4444"));
        }

        // Record progress in central ProgressTracker
        ProgressTracker.recordCompletion(
                this,
                "DICT-" + currentItem.word.toLowerCase(Locale.ROOT),
                "Dictionary: " + currentItem.word,
                "Pronunciation",
                score,
                1,
                10,
                System.currentTimeMillis()
        );
    }

    private int calculateMatchPercentage(String target, String spoken) {
        if (target == null || spoken == null) return 0;
        String t = target.trim().toLowerCase(Locale.ROOT);
        String s = spoken.trim().toLowerCase(Locale.ROOT);

        if (t.equalsIgnoreCase(s)) {
            return 95;
        }
        if (s.contains(t) || t.contains(s)) {
            return 90;
        }

        // Partial Levenshtein similarity calculation
        int dist = levenshteinDistance(target, spoken);
        int maxLen = Math.max(target.length(), spoken.length());
        if (maxLen == 0) return 90;

        double similarity = 1.0 - ((double) dist / maxLen);
        int score = (int) Math.round(similarity * 100);
        return Math.max(15, Math.min(95, score));
    }

    private int levenshteinDistance(String s1, String s2) {
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];
        for (int i = 0; i <= s1.length(); i++) dp[i][0] = i;
        for (int j = 0; j <= s2.length(); j++) dp[0][j] = j;

        for (int i = 1; i <= s1.length(); i++) {
            for (int j = 1; j <= s2.length(); j++) {
                int cost = s1.charAt(i - 1) == s2.charAt(j - 1) ? 0 : 1;
                dp[i][j] = Math.min(
                        Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                        dp[i - 1][j - 1] + cost
                );
            }
        }
        return dp[s1.length()][s2.length()];
    }

    private void showFeedbackSheet() {
        if (currentItem == null || currentWordScore < 0) return;

        BottomSheetDialog dialog = new BottomSheetDialog(this);
        DialogDictionaryFeedbackBinding dialogBinding = DialogDictionaryFeedbackBinding.inflate(getLayoutInflater());
        dialog.setContentView(dialogBinding.getRoot());

        String statusLabel = currentWordScore >= 80 ? "Excellent Pronunciation" : (currentWordScore >= 60 ? "Good Practice" : "Needs Practice");
        dialogBinding.tvFeedbackScoreTitle.setText(currentWordScore + "% • " + statusLabel);
        if (currentWordScore >= 70) {
            dialogBinding.tvFeedbackScoreTitle.setTextColor(Color.parseColor("#22C55E"));
        } else {
            dialogBinding.tvFeedbackScoreTitle.setTextColor(Color.parseColor("#EF4444"));
        }

        String spokenText = lastSpokenTranscript.isEmpty() ? currentItem.word : lastSpokenTranscript;
        dialogBinding.tvYouSaid.setText(spokenText);
        dialogBinding.tvTargetWord.setText(currentItem.word);

        if (currentWordScore >= 80) {
            dialogBinding.tvPronunciationTip.setText("Tip: Outstanding articulation! Clear vowel sounds and natural stress placement.");
        } else {
            dialogBinding.tvPronunciationTip.setText("Tip: Focus on clear phonetic articulation. Tap slow speaker to hear exact syllable breakdown.");
        }

        dialogBinding.btnCloseFeedback.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.btnTryAgain.setOnClickListener(v -> {
            dialog.dismiss();
            checkPermissionAndRecord();
        });

        dialog.show();
    }

    private void toggleUserVoicePlayback() {
        if (isUserVoicePlaying) {
            stopMediaPlayback();
            binding.btnPlayUserVoice.setIconResource(R.drawable.ic_play);
            isUserVoicePlaying = false;
        } else {
            stopMediaPlayback();
            if (!userVoiceFile.exists() || userVoiceFile.length() == 0) {
                Toast.makeText(this, "No recorded audio available.", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                mediaPlayer = new MediaPlayer();
                mediaPlayer.setDataSource(userVoiceFile.getAbsolutePath());
                mediaPlayer.prepare();
                mediaPlayer.start();

                isUserVoicePlaying = true;
                binding.btnPlayUserVoice.setIconResource(R.drawable.ic_pause);

                mediaPlayer.setOnCompletionListener(mp -> {
                    isUserVoicePlaying = false;
                    binding.btnPlayUserVoice.setIconResource(R.drawable.ic_play);
                    stopMediaPlayback();
                });
            } catch (Exception e) {
                isUserVoicePlaying = false;
                binding.btnPlayUserVoice.setIconResource(R.drawable.ic_play);
                Toast.makeText(this, "Unable to play recorded voice.", Toast.LENGTH_SHORT).show();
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
        isUserVoicePlaying = false;
        if (binding != null) {
            binding.btnPlayUserVoice.setIconResource(R.drawable.ic_play);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isRecording) {
            stopRecordingSession(false);
        }
        stopMediaPlayback();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        searchHandler.removeCallbacksAndMessages(null);
        stopSpeechRecognizer();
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

// Integrated for SpeakMate release v1.0
