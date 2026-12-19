package com.example.speakmate.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivitySoundPracticeBinding;
import com.example.speakmate.model.SoundLesson;
import com.example.speakmate.model.SoundQuestion;
import com.example.speakmate.model.SpeakingEvaluationResult;
import com.example.speakmate.model.UserSession;
import com.example.speakmate.util.LocalSpeechEvaluator;
import com.example.speakmate.util.ProgressTracker;
import com.example.speakmate.util.TextToSpeechHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Sound Practice activity featuring phonemes, minimal pairs, listening, and Pronounce Word evaluation
 * with stepped match score bands (0, 25, 50, 75, 100), robust emulator speech fallback,
 * and free re-evaluation on new typed/spoken input.
 */
public class SoundPracticeActivity extends AppCompatActivity {

    private ActivitySoundPracticeBinding binding;
    private TextToSpeechHelper ttsHelper;
    private SharedPreferences soundPrefs;

    private final List<SoundLesson> allLessons = new ArrayList<>();
    private SoundLesson currentLesson;
    private int currentItemIndex = 0;
    private final Map<Integer, Integer> itemScores = new HashMap<>();

    private ActivityResultLauncher<Intent> speechRecognizerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySoundPracticeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ttsHelper = new TextToSpeechHelper(this);
        soundPrefs = getSharedPreferences("sound_practice_prefs_" + UserSession.getAccountKey(), Context.MODE_PRIVATE);

        initCurriculumData();
        setupSpeechRecognizerLauncher();
        setupListeners();
        showLessonsListView();
    }

    private void initCurriculumData() {
        allLessons.clear();

        // Portion 1: Vowels & Diphthongs
        List<SoundQuestion> q1 = new ArrayList<>();
        q1.add(new SoundQuestion("Pronounce /i/ as in 'sheep'", "sheep", "ship", 0, "Hold the long /i:/ sound firmly."));
        q1.add(new SoundQuestion("Pronounce /I/ as in 'ship'", "ship", "sheep", 1, "Keep the short /I/ sound relaxed."));
        q1.add(new SoundQuestion("Pronounce /e/ as in 'bed'", "bed", "bad", 0, "Open mid jaw position for /e/."));
        q1.add(new SoundQuestion("Pronounce /ae/ as in 'bad'", "bad", "bed", 1, "Widen mouth aperture for /ae/."));
        q1.add(new SoundQuestion("Pronounce /u:/ as in 'food'", "food", "foot", 0, "Round lips fully for /u:/."));
        allLessons.add(new SoundLesson("vowels_1", "Vowels & Diphthongs", "Module 1: Short vs Long Vowels", "LISTENING", "Master vowel precision to eliminate accent confusion.", soundPrefs.getBoolean("vowels_1", false), q1));

        // Portion 2: Consonants & Friction
        List<SoundQuestion> q2 = new ArrayList<>();
        q2.add(new SoundQuestion("Pronounce /th/ as in 'think'", "think", "sink", 0, "Place tongue lightly between teeth."));
        q2.add(new SoundQuestion("Pronounce /s/ as in 'sink'", "sink", "think", 1, "Keep tongue behind teeth with a sharp hiss."));
        q2.add(new SoundQuestion("Pronounce /v/ as in 'vat'", "vat", "bat", 0, "Touch upper teeth to lower lip with voice."));
        q2.add(new SoundQuestion("Pronounce /b/ as in 'bat'", "bat", "vat", 1, "Press both lips together firmly before releasing."));
        q2.add(new SoundQuestion("Pronounce /w/ as in 'wine'", "wine", "vine", 0, "Round lips forward into a tight circle."));
        allLessons.add(new SoundLesson("consonants_1", "Consonants & Friction", "Module 2: Fricatives & Stops", "LISTENING", "Perfect tricky consonant sounds like TH and V.", soundPrefs.getBoolean("consonants_1", false), q2));

        // Portion 3: Advanced Intonation
        List<SoundQuestion> q3 = new ArrayList<>();
        q3.add(new SoundQuestion("Pronounce /r/ as in 'right'", "right", "light", 0, "Curl tongue back without touching roof of mouth."));
        q3.add(new SoundQuestion("Pronounce /l/ as in 'light'", "light", "right", 1, "Touch tongue tip to ridge behind upper teeth."));
        q3.add(new SoundQuestion("Pronounce /h/ as in 'heat'", "heat", "eat", 0, "Exhale smoothly from throat with open airflow."));
        q3.add(new SoundQuestion("Pronounce vowel start /eat/", "eat", "heat", 1, "Initiate cleanly from vowel without glottal stop."));
        q3.add(new SoundQuestion("Pronounce /j/ as in 'yes'", "yes", "jest", 0, "Raise middle of tongue toward hard palate."));
        allLessons.add(new SoundLesson("intonation_1", "Advanced Intonation", "Module 3: Liquids & Glides", "LISTENING", "Build fluid transitions between consonants and vowels.", soundPrefs.getBoolean("intonation_1", false), q3));
    }

    private void setupSpeechRecognizerLauncher() {
        speechRecognizerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                        if (matches != null && !matches.isEmpty()) {
                            handleSpokenEvaluation(matches.get(0));
                        }
                    } else {
                        // Fallback if speech recognition result is non-ok or cancelled
                        showMockSpeechDialog();
                    }
                }
        );
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> {
            if (binding.layoutQuestionPractice.getVisibility() == View.VISIBLE ||
                    binding.layoutLessonIntro.getVisibility() == View.VISIBLE ||
                    binding.layoutLessonCompleted.getVisibility() == View.VISIBLE ||
                    binding.layoutLessonRetry.getVisibility() == View.VISIBLE) {
                showLessonsListView();
            } else {
                finish();
            }
        });

        binding.btnStartNextLesson.setOnClickListener(v -> startNextIncompleteLesson());
        binding.btnGotIt.setOnClickListener(v -> startQuestionSession());

        binding.btnAudioNormal.setOnClickListener(v -> playCurrentAudio());
        binding.btnAudioSlow.setOnClickListener(v -> playCurrentAudio());

        binding.btnChoiceA.setOnClickListener(v -> handleListeningChoice(0));
        binding.btnChoiceB.setOnClickListener(v -> handleListeningChoice(1));

        binding.btnRecordMic.setOnClickListener(v -> launchSpeechRecognizer());
        binding.btnEvaluate.setOnClickListener(v -> handleManualEvaluation());

        binding.etManualInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tilManualInput.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.btnNextQuestion.setOnClickListener(v -> goToNextItem());
        binding.btnRetryLesson.setOnClickListener(v -> startLesson(allLessons.indexOf(currentLesson)));
        binding.btnShareStreak.setOnClickListener(v ->
                Toast.makeText(this, "Streak shared successfully!", Toast.LENGTH_SHORT).show());
        binding.btnFinishLesson.setOnClickListener(v -> showLessonsListView());
    }

    private void showLessonsListView() {
        binding.layoutLessonsList.setVisibility(View.VISIBLE);
        binding.layoutLessonIntro.setVisibility(View.GONE);
        binding.layoutQuestionPractice.setVisibility(View.GONE);
        binding.layoutLessonCompleted.setVisibility(View.GONE);
        binding.layoutLessonRetry.setVisibility(View.GONE);
        renderLessonsGroupedList();
    }

    private void renderLessonsGroupedList() {
        binding.containerLessonsList.removeAllViews();

        String currentPortion = "";
        for (int i = 0; i < allLessons.size(); i++) {
            SoundLesson lesson = allLessons.get(i);

            if (!lesson.getPortionTitle().equals(currentPortion)) {
                currentPortion = lesson.getPortionTitle();
                TextView header = new TextView(this);
                LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                headerParams.setMargins(0, dpToPx(16), 0, dpToPx(8));
                header.setLayoutParams(headerParams);
                header.setText(currentPortion);
                header.setTextSize(14);
                header.setTextColor(getColor(R.color.cyan_glow));
                header.setTypeface(null, android.graphics.Typeface.BOLD);
                binding.containerLessonsList.addView(header);
            }

            View cardView = createLessonCard(lesson, i);
            binding.containerLessonsList.addView(cardView);
        }
    }

    private View createLessonCard(SoundLesson lesson, int index) {
        com.google.android.material.card.MaterialCardView card = new com.google.android.material.card.MaterialCardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dpToPx(12));
        card.setLayoutParams(params);
        card.setCardBackgroundColor(getColor(R.color.discover_bg_card));
        card.setRadius(dpToPx(16));
        card.setStrokeWidth(dpToPx(1));
        card.setStrokeColor(getColor(R.color.discover_card_border));

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.HORIZONTAL);
        inner.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));
        inner.setGravity(android.view.Gravity.CENTER_VERTICAL);

        LinearLayout textLayout = new LinearLayout(this);
        textLayout.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        textLayout.setLayoutParams(textParams);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(lesson.getTitle());
        tvTitle.setTextSize(16);
        tvTitle.setTextColor(getColor(R.color.white));
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        textLayout.addView(tvTitle);

        TextView tvSub = new TextView(this);
        tvSub.setText(lesson.getDescription());
        tvSub.setTextSize(13);
        tvSub.setTextColor(getColor(R.color.discover_grey_text));
        tvSub.setPadding(0, dpToPx(4), 0, 0);
        textLayout.addView(tvSub);

        inner.addView(textLayout);

        TextView tvBadge = new TextView(this);
        tvBadge.setPadding(dpToPx(12), dpToPx(6), dpToPx(12), dpToPx(6));
        tvBadge.setTextSize(12);
        tvBadge.setTypeface(null, android.graphics.Typeface.BOLD);

        if (lesson.isCompleted()) {
            tvBadge.setText("Completed");
            tvBadge.setBackgroundResource(R.drawable.bg_badge_fluent);
            tvBadge.setTextColor(getColor(R.color.badge_text_fluent));
        } else {
            tvBadge.setText("Start");
            tvBadge.setBackgroundResource(R.drawable.bg_pill_unselected);
            tvBadge.setTextColor(getColor(R.color.text_secondary));
        }
        inner.addView(tvBadge);

        card.addView(inner);
        card.setOnClickListener(v -> startLesson(index));
        return card;
    }

    private void startNextIncompleteLesson() {
        for (int i = 0; i < allLessons.size(); i++) {
            if (!allLessons.get(i).isCompleted()) {
                startLesson(i);
                return;
            }
        }
        startLesson(0);
    }

    private void startLesson(int index) {
        if (index < 0 || index >= allLessons.size()) return;
        currentLesson = allLessons.get(index);
        currentItemIndex = 0;
        itemScores.clear();

        binding.layoutLessonsList.setVisibility(View.GONE);
        binding.layoutLessonIntro.setVisibility(View.VISIBLE);
        binding.layoutQuestionPractice.setVisibility(View.GONE);
        binding.layoutLessonCompleted.setVisibility(View.GONE);
        binding.layoutLessonRetry.setVisibility(View.GONE);

        binding.tvIntroTitle.setText(currentLesson.getTitle());
        binding.tvIntroSubtitle.setText(currentLesson.getPortionTitle() + "\n\n" + currentLesson.getDescription() + "\n\nTap 'Got It, Start Practice' below to begin questions 1 through 5.");

        if (ttsHelper != null) {
            ttsHelper.speak("Starting " + currentLesson.getTitle() + ". " + currentLesson.getDescription());
        }
    }

    private void startQuestionSession() {
        binding.layoutLessonIntro.setVisibility(View.GONE);
        binding.layoutQuestionPractice.setVisibility(View.VISIBLE);
        loadCurrentItem();
    }

    private void loadCurrentItem() {
        if (currentLesson == null || currentLesson.getQuestions() == null) return;

        binding.layoutQuestionFeedback.setVisibility(View.GONE);
        binding.etManualInput.setText("");
        binding.tilManualInput.setError(null);

        SoundQuestion q = currentLesson.getQuestions().get(currentItemIndex);
        int totalItems = currentLesson.getQuestions().size();

        binding.progressBarQuestions.setMax(totalItems);
        binding.progressBarQuestions.setProgress(currentItemIndex + 1);
        binding.tvQuestionNumber.setText("Question " + (currentItemIndex + 1) + " of " + totalItems + " • " + currentLesson.getType());
        binding.tvQuestionPrompt.setText(q.getPromptText());

        boolean isListening = "LISTENING".equals(currentLesson.getType());
        if (isListening) {
            binding.layoutListeningChoices.setVisibility(View.VISIBLE);
            binding.layoutSpeakingInput.setVisibility(View.GONE);
            binding.btnAudioNormal.setVisibility(View.VISIBLE);
            binding.btnAudioSlow.setVisibility(View.VISIBLE);

            binding.btnChoiceA.setText(q.getWordA());
            binding.btnChoiceB.setText(q.getWordB());
            binding.btnChoiceA.setEnabled(true);
            binding.btnChoiceB.setEnabled(true);
            binding.btnChoiceA.setBackgroundColor(getColor(R.color.bg_dark_card));
            binding.btnChoiceB.setBackgroundColor(getColor(R.color.bg_dark_card));
            binding.btnChoiceA.setTextColor(getColor(R.color.text_primary));
            binding.btnChoiceB.setTextColor(getColor(R.color.text_primary));

            if (ttsHelper != null) {
                ttsHelper.speak(q.getPromptText() + ". Option A: " + q.getWordA() + ". Option B: " + q.getWordB());
            }
        } else {
            binding.layoutListeningChoices.setVisibility(View.GONE);
            binding.layoutSpeakingInput.setVisibility(View.VISIBLE);
            binding.btnAudioNormal.setVisibility(View.VISIBLE);
            binding.btnAudioSlow.setVisibility(View.GONE);

            binding.tilManualInput.setHint("Target: " + q.getWordA());
            if (ttsHelper != null) {
                ttsHelper.speak("Please pronounce: " + q.getWordA());
            }
        }
    }

    private void playCurrentAudio() {
        if (currentLesson == null || currentLesson.getQuestions() == null) return;
        SoundQuestion q = currentLesson.getQuestions().get(currentItemIndex);
        String target = "LISTENING".equals(currentLesson.getType()) ?
                (q.getCorrectAnswerIndex() == 0 ? q.getWordA() : q.getWordB()) : q.getWordA();
        if (ttsHelper != null) {
            ttsHelper.speak(target);
        }
    }

    private void handleListeningChoice(int selectedIndex) {
        if (currentLesson == null || currentLesson.getQuestions() == null) return;

        SoundQuestion q = currentLesson.getQuestions().get(currentItemIndex);
        boolean isCorrect = (selectedIndex == q.getCorrectAnswerIndex());
        int itemScore = isCorrect ? 100 : 0;
        itemScores.put(currentItemIndex, itemScore);

        if (isCorrect) {
            if (selectedIndex == 0) {
                binding.btnChoiceA.setBackgroundColor(getColor(R.color.score_green));
                binding.btnChoiceA.setTextColor(getColor(R.color.black));
                binding.btnChoiceB.setBackgroundColor(getColor(R.color.bg_dark_card));
                binding.btnChoiceB.setTextColor(getColor(R.color.text_primary));
            } else {
                binding.btnChoiceB.setBackgroundColor(getColor(R.color.score_green));
                binding.btnChoiceB.setTextColor(getColor(R.color.black));
                binding.btnChoiceA.setBackgroundColor(getColor(R.color.bg_dark_card));
                binding.btnChoiceA.setTextColor(getColor(R.color.text_primary));
            }
            binding.tvFeedbackMessage.setText("Score: 100% (Correct) • " + q.getExplanationTip());
        } else {
            if (selectedIndex == 0) {
                binding.btnChoiceA.setBackgroundColor(android.graphics.Color.parseColor("#EF4444"));
                binding.btnChoiceA.setTextColor(getColor(R.color.white));
                binding.btnChoiceB.setBackgroundColor(getColor(R.color.score_green));
                binding.btnChoiceB.setTextColor(getColor(R.color.black));
            } else {
                binding.btnChoiceB.setBackgroundColor(android.graphics.Color.parseColor("#EF4444"));
                binding.btnChoiceB.setTextColor(getColor(R.color.white));
                binding.btnChoiceA.setBackgroundColor(getColor(R.color.score_green));
                binding.btnChoiceA.setTextColor(getColor(R.color.black));
            }
            binding.tvFeedbackMessage.setText("Score: 0% (Incorrect) • " + q.getExplanationTip());
        }

        binding.layoutQuestionFeedback.setVisibility(View.VISIBLE);
    }

    private void launchSpeechRecognizer() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak clearly into the microphone...");
        try {
            speechRecognizerLauncher.launch(intent);
        } catch (Exception e) {
            // Fallback for emulators without speech recognizer service
            showMockSpeechDialog();
        }
    }

    private void showMockSpeechDialog() {
        final EditText input = new EditText(this);
        SoundQuestion q = currentLesson != null && currentLesson.getQuestions() != null ? currentLesson.getQuestions().get(currentItemIndex) : null;
        String hint = q != null ? q.getWordA() : "speak target word";
        input.setHint("Type simulated speech: " + hint);
        input.setTextColor(getResources().getColor(android.R.color.white, null));
        input.setPadding(32, 32, 32, 32);

        new AlertDialog.Builder(this)
                .setTitle("Simulate Speech (Emulator)")
                .setView(input)
                .setPositiveButton("Evaluate", (dialog, which) -> {
                    String spoken = input.getText().toString().trim();
                    if (!spoken.isEmpty()) {
                        handleSpokenEvaluation(spoken);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void handleSpokenEvaluation(String spokenText) {
        binding.etManualInput.setText(spokenText);
        evaluateResponseString(spokenText);
    }

    private void handleManualEvaluation() {
        String input = binding.etManualInput.getText() != null ?
                binding.etManualInput.getText().toString().trim() : "";
        if (input.isEmpty()) {
            binding.tilManualInput.setError("Please speak or enter text first");
            return;
        }
        binding.tilManualInput.setError(null);
        evaluateResponseString(input);
    }

    private void evaluateResponseString(String userSpeech) {
        if (currentLesson == null || currentLesson.getQuestions() == null) return;

        SoundQuestion q = currentLesson.getQuestions().get(currentItemIndex);
        String targetWord = q.getWordA();

        SpeakingEvaluationResult result = LocalSpeechEvaluator.evaluate(targetWord, userSpeech);
        int score = result.getOverallScore();
        itemScores.put(currentItemIndex, score);

        binding.tvFeedbackMessage.setText("Score: " + score + "% (" + result.getProficiencyLevel() + ") • " + result.getFeedbackNotes());
        binding.layoutQuestionFeedback.setVisibility(View.VISIBLE);

        if (ttsHelper != null) {
            ttsHelper.speak("Score " + score + " percent.");
        }
    }

    private void goToNextItem() {
        if (currentLesson == null || currentLesson.getQuestions() == null) return;

        currentItemIndex++;
        if (currentItemIndex < currentLesson.getQuestions().size()) {
            loadCurrentItem();
        } else {
            finishLessonSession();
        }
    }

    private void finishLessonSession() {
        int totalItems = currentLesson.getQuestions().size();
        int sumScores = 0;
        for (int i = 0; i < totalItems; i++) {
            Integer val = itemScores.get(i);
            sumScores += (val != null ? val : 0);
        }
        int averageScore = totalItems > 0 ? (sumScores / totalItems) : 0;

        if (averageScore >= 50) {
            saveLessonCompleted(currentLesson.getId());
            ProgressTracker.recordCompletion(
                    this,
                    currentLesson.getId(),
                    currentLesson.getTitle(),
                    "Pronunciation",
                    averageScore,
                    15,
                    60,
                    System.currentTimeMillis()
            );
            showLessonCompletedScreen(averageScore);
        } else {
            showLessonRetryScreen(averageScore);
        }
    }

    private void saveLessonCompleted(String lessonId) {
        soundPrefs.edit().putBoolean(lessonId, true).apply();
        for (SoundLesson l : allLessons) {
            if (l.getId().equals(lessonId)) {
                l.setCompleted(true);
            }
            if (l.getId().equals(lessonId)) {
                l.setCompleted(true);
            }
        }
    }

    private void showLessonCompletedScreen(int score) {
        binding.layoutQuestionPractice.setVisibility(View.GONE);
        binding.layoutLessonCompleted.setVisibility(View.VISIBLE);
        int xp = score / 2;
        binding.tvCompletedScoreSummary.setText("Average Score: " + score + "% • +" + xp + " XP Earned");
        if (ttsHelper != null) {
            ttsHelper.speak("Great Job! Lesson completed with " + score + " percent average score.");
        }
    }

    private void showLessonRetryScreen(int score) {
        binding.layoutQuestionPractice.setVisibility(View.GONE);
        binding.layoutLessonRetry.setVisibility(View.VISIBLE);
        binding.tvRetryScoreSummary.setText("Average Score: " + score + "% (Below 50%)");
        if (ttsHelper != null) {
            ttsHelper.speak("Score was " + score + " percent. Please practice again.");
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ttsHelper != null) {
            ttsHelper.shutdown();
        }
    }
}

// Integrated for SpeakMate release v1.0
