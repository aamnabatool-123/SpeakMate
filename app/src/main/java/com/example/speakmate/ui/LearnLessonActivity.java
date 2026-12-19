package com.example.speakmate.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivityLearnLessonBinding;
import com.example.speakmate.model.SpeakingEvaluationResult;
import com.example.speakmate.model.UserSession;
import com.example.speakmate.repository.UserProfileRepository;
import com.example.speakmate.util.LocalSpeechEvaluator;
import com.example.speakmate.util.ProgressTracker;
import com.example.speakmate.util.TextToSpeechHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Full-Screen Activity running Units 1 through 10 with topic-specific unique questions
 * across listening, speaking, vocabulary MCQ, and grammar.
 */
public class LearnLessonActivity extends AppCompatActivity {

    private ActivityLearnLessonBinding binding;
    private TextToSpeechHelper ttsHelper;
    private UserProfileRepository profileRepository;
    private SharedPreferences learnPrefs;

    private int currentUnitIndex = 0; // 0 to 9 (Units 1 to 10)
    private int currentLessonIndex = 0; // 0 to 4 (Lessons 1 to 5)
    private int currentItemIndex = 0;
    private int lessonScoreAccumulator = 0;
    private boolean isAnswered = false;

    private ActivityResultLauncher<Intent> speechRecognizerLauncher;

    private static class LessonItem {
        final String type; // "LISTENING", "SPEAKING_WORD", "VOCAB_MCQ", "GRAMMAR", "SPEAKING_SENTENCE", "DIALOGUE"
        final String prompt;
        final List<String> options;
        final int correctIndex;
        final String targetText;

        LessonItem(String type, String prompt, List<String> options, int correctIndex, String targetText) {
            this.type = type;
            this.prompt = prompt;
            this.options = options;
            this.correctIndex = correctIndex;
            this.targetText = targetText;
        }
    }

    private final List<List<LessonItem>> allUnitLessons = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLearnLessonBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ttsHelper = new TextToSpeechHelper(this);
        profileRepository = new UserProfileRepository(this);
        learnPrefs = getSharedPreferences("learn_unit_prefs_" + UserSession.getAccountKey(), Context.MODE_PRIVATE);

        if (getIntent() != null) {
            if (getIntent().hasExtra("unit_index")) {
                currentUnitIndex = getIntent().getIntExtra("unit_index", 0);
            }
        }

        initAllUnitsLessons();
        setupSpeechRecognizerLauncher();
        setupListeners();
        loadCurrentLessonItem();
    }

    private void initAllUnitsLessons() {
        allUnitLessons.clear();

        // Unit 1: What's Your Job?
        List<LessonItem> u1 = Arrays.asList(
                new LessonItem("LISTENING", "Audio: teacher", Arrays.asList("teacher", "doctor", "driver"), 0, "teacher"),
                new LessonItem("SPEAKING_WORD", "Pronounce: engineer", null, 0, "engineer"),
                new LessonItem("VOCAB_MCQ", "'Who cooks food in a restaurant?'", Arrays.asList("chef", "driver", "lawyer"), 0, "chef"),
                new LessonItem("GRAMMAR", "'I ___ a teacher.'", Arrays.asList("am", "is", "are"), 0, "am"),
                new LessonItem("SPEAKING_SENTENCE", "Speak: 'I am a software engineer.'", null, 0, "I am a software engineer.")
        );

        // Unit 2: Travel & Airport
        List<LessonItem> u2 = Arrays.asList(
                new LessonItem("LISTENING", "Audio: passport", Arrays.asList("passport", "ticket", "baggage"), 0, "passport"),
                new LessonItem("SPEAKING_WORD", "Pronounce: boarding pass", null, 0, "boarding pass"),
                new LessonItem("VOCAB_MCQ", "'Where do you check in for your flight?'", Arrays.asList("terminal", "kitchen", "library"), 0, "terminal"),
                new LessonItem("GRAMMAR", "'___ you please check my passport?'", Arrays.asList("Could", "Am", "Is"), 0, "Could"),
                new LessonItem("SPEAKING_SENTENCE", "Speak: 'Could you tell me where gate twelve is?'", null, 0, "Could you tell me where gate twelve is?")
        );

        // Unit 3: Daily Routine & Hobbies
        List<LessonItem> u3 = Arrays.asList(
                new LessonItem("LISTENING", "Audio: breakfast", Arrays.asList("breakfast", "dinner", "lunch"), 0, "breakfast"),
                new LessonItem("SPEAKING_WORD", "Pronounce: workout", null, 0, "workout"),
                new LessonItem("VOCAB_MCQ", "'What do you do first in the morning?'", Arrays.asList("wake up", "sleep", "drive"), 0, "wake up"),
                new LessonItem("GRAMMAR", "'I ___ play tennis on Sundays.'", Arrays.asList("usually", "am", "is"), 0, "usually"),
                new LessonItem("SPEAKING_SENTENCE", "Speak: 'I usually go jogging in the morning.'", null, 0, "I usually go jogging in the morning.")
        );

        // Unit 4: Business & Meetings
        List<LessonItem> u4 = Arrays.asList(
                new LessonItem("LISTENING", "Audio: agenda", Arrays.asList("agenda", "party", "holiday"), 0, "agenda"),
                new LessonItem("SPEAKING_WORD", "Pronounce: milestone", null, 0, "milestone"),
                new LessonItem("VOCAB_MCQ", "'What is the final date for a project called?'", Arrays.asList("deadline", "beginning", "recess"), 0, "deadline"),
                new LessonItem("GRAMMAR", "'The quarterly report ___ finished yesterday.'", Arrays.asList("was", "were", "is"), 0, "was"),
                new LessonItem("SPEAKING_SENTENCE", "Speak: 'Let us review the project milestones together.'", null, 0, "Let us review the project milestones together.")
        );

        // Unit 5: Food & Restaurant
        List<LessonItem> u5 = Arrays.asList(
                new LessonItem("LISTENING", "Audio: reservation", Arrays.asList("reservation", "ticket", "hotel"), 0, "reservation"),
                new LessonItem("SPEAKING_WORD", "Pronounce: salmon", null, 0, "salmon"),
                new LessonItem("VOCAB_MCQ", "'Who brings your food at a restaurant?'", Arrays.asList("waiter", "pilot", "driver"), 0, "waiter"),
                new LessonItem("GRAMMAR", "'I ___ like the grilled salmon please.'", Arrays.asList("would", "am", "do"), 0, "would"),
                new LessonItem("SPEAKING_SENTENCE", "Speak: 'Could we please get the check?'", null, 0, "Could we please get the check?")
        );

        // Unit 6: Health & Doctor
        List<LessonItem> u6 = Arrays.asList(
                new LessonItem("LISTENING", "Audio: symptom", Arrays.asList("symptom", "system", "summer"), 0, "symptom"),
                new LessonItem("SPEAKING_WORD", "Pronounce: prescription", null, 0, "prescription"),
                new LessonItem("VOCAB_MCQ", "'Where do you buy medicines?'", Arrays.asList("pharmacy", "bakery", "garage"), 0, "pharmacy"),
                new LessonItem("GRAMMAR", "'You ___ take this medicine twice a day.'", Arrays.asList("should", "are", "do"), 0, "should"),
                new LessonItem("SPEAKING_SENTENCE", "Speak: 'My throat hurts when I swallow.'", null, 0, "My throat hurts when I swallow.")
        );

        // Unit 7: Shopping & Fashion
        List<LessonItem> u7 = Arrays.asList(
                new LessonItem("LISTENING", "Audio: discount", Arrays.asList("discount", "distance", "district"), 0, "discount"),
                new LessonItem("SPEAKING_WORD", "Pronounce: fitting room", null, 0, "fitting room"),
                new LessonItem("VOCAB_MCQ", "'Where do you try on clothes?'", Arrays.asList("fitting room", "kitchen", "office"), 0, "fitting room"),
                new LessonItem("GRAMMAR", "'Do you have this jacket ___ a medium size?'", Arrays.asList("in", "on", "at"), 0, "in"),
                new LessonItem("SPEAKING_SENTENCE", "Speak: 'Can I exchange this shirt for a larger size?'", null, 0, "Can I exchange this shirt for a larger size?")
        );

        // Unit 8: Technology & Apps
        List<LessonItem> u8 = Arrays.asList(
                new LessonItem("LISTENING", "Audio: software", Arrays.asList("software", "hardware", "firmware"), 0, "software"),
                new LessonItem("SPEAKING_WORD", "Pronounce: developer", null, 0, "developer"),
                new LessonItem("VOCAB_MCQ", "'Where are user files stored securely online?'", Arrays.asList("cloud", "paper", "box"), 0, "cloud"),
                new LessonItem("GRAMMAR", "'This is the app ___ tracks daily inventory.'", Arrays.asList("that", "who", "where"), 0, "that"),
                new LessonItem("SPEAKING_SENTENCE", "Speak: 'The application crashed when I uploaded the file.'", null, 0, "The application crashed when I uploaded the file.")
        );

        // Unit 9: Weather & Nature
        List<LessonItem> u9 = Arrays.asList(
                new LessonItem("LISTENING", "Audio: forecast", Arrays.asList("forecast", "forest", "forget"), 0, "forecast"),
                new LessonItem("SPEAKING_WORD", "Pronounce: temperature", null, 0, "temperature"),
                new LessonItem("VOCAB_MCQ", "'What protects you from rain?'", Arrays.asList("umbrella", "sunglasses", "gloves"), 0, "umbrella"),
                new LessonItem("GRAMMAR", "'It ___ going to rain this afternoon.'", Arrays.asList("is", "are", "am"), 0, "is"),
                new LessonItem("SPEAKING_SENTENCE", "Speak: 'Will it be sunny and warm tomorrow?'", null, 0, "Will it be sunny and warm tomorrow?")
        );

        // Unit 10: Advanced Debate
        List<LessonItem> u10 = Arrays.asList(
                new LessonItem("LISTENING", "Audio: rhetoric", Arrays.asList("rhetoric", "routine", "respect"), 0, "rhetoric"),
                new LessonItem("SPEAKING_WORD", "Pronounce: perspective", null, 0, "perspective"),
                new LessonItem("VOCAB_MCQ", "'What is a formal supported proposition called?'", Arrays.asList("thesis", "joke", "riddle"), 0, "thesis"),
                new LessonItem("GRAMMAR", "'Provided that funding is secured, the initiative ___ scale.'", Arrays.asList("will", "did", "was"), 0, "will"),
                new LessonItem("SPEAKING_SENTENCE", "Speak: 'We must evaluate all economic perspectives objectively.'", null, 0, "We must evaluate all economic perspectives objectively.")
        );

        allUnitLessons.add(u1);
        allUnitLessons.add(u2);
        allUnitLessons.add(u3);
        allUnitLessons.add(u4);
        allUnitLessons.add(u5);
        allUnitLessons.add(u6);
        allUnitLessons.add(u7);
        allUnitLessons.add(u8);
        allUnitLessons.add(u9);
        allUnitLessons.add(u10);
    }

    private void setupSpeechRecognizerLauncher() {
        speechRecognizerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                        if (matches != null && !matches.isEmpty()) {
                            String spoken = matches.get(0);
                            binding.etSpokenInput.setText(spoken);
                            evaluateSpokenResponse(spoken);
                        }
                    }
                }
        );
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnListenAudio.setOnClickListener(v -> playCurrentAudio());

        binding.btnOptA.setOnClickListener(v -> handleOptionChoice(0));
        binding.btnOptB.setOnClickListener(v -> handleOptionChoice(1));
        binding.btnOptC.setOnClickListener(v -> handleOptionChoice(2));

        binding.btnRecordMic.setOnClickListener(v -> {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak clearly...");
            try {
                speechRecognizerLauncher.launch(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Speech recognition unavailable", Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnEvaluate.setOnClickListener(v -> {
            String text = binding.etSpokenInput.getText() != null ? binding.etSpokenInput.getText().toString().trim() : "";
            if (text.isEmpty()) {
                binding.tilSpokenInput.setError("Please speak or enter text");
                return;
            }
            binding.tilSpokenInput.setError(null);
            evaluateSpokenResponse(text);
        });

        binding.btnNextItem.setOnClickListener(v -> advanceToNextItem());
        binding.btnNextUnit.setOnClickListener(v -> {
            Toast.makeText(this, "Proceeding to next unit!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void loadCurrentLessonItem() {
        if (currentUnitIndex < 0 || currentUnitIndex >= allUnitLessons.size()) {
            currentUnitIndex = 0;
        }

        List<LessonItem> lessonItems = allUnitLessons.get(currentUnitIndex);
        if (currentItemIndex >= lessonItems.size()) {
            showUnitCompletionScreen();
            return;
        }

        isAnswered = false;
        binding.layoutFeedback.setVisibility(View.GONE);
        binding.etSpokenInput.setText("");
        binding.tilSpokenInput.setError(null);

        LessonItem item = lessonItems.get(currentItemIndex);
        int totalItems = lessonItems.size();

        binding.progressBarLesson.setMax(totalItems);
        binding.progressBarLesson.setProgress(currentItemIndex + 1);
        binding.tvLessonHeaderTitle.setText("Unit " + (currentUnitIndex + 1) + " • Lesson " + (currentLessonIndex + 1));
        binding.tvItemCounter.setText("Question " + (currentItemIndex + 1) + " of " + totalItems + " • " + item.type);
        binding.tvQuestionPrompt.setText(item.prompt);

        boolean isChoice = "LISTENING".equals(item.type) || "VOCAB_MCQ".equals(item.type) || "GRAMMAR".equals(item.type) || "DIALOGUE".equals(item.type);
        if (isChoice) {
            binding.layoutListeningOptions.setVisibility(View.VISIBLE);
            binding.layoutSpeakingInput.setVisibility(View.GONE);
            binding.btnListenAudio.setVisibility(View.VISIBLE);

            binding.btnOptA.setVisibility(View.VISIBLE);
            binding.btnOptB.setVisibility(View.VISIBLE);
            binding.btnOptC.setVisibility(item.options.size() > 2 ? View.VISIBLE : View.GONE);

            binding.btnOptA.setText(item.options.get(0));
            binding.btnOptB.setText(item.options.get(1));
            if (item.options.size() > 2) {
                binding.btnOptC.setText(item.options.get(2));
            }

            resetOptionButtonStyles();
            enableOptionButtons(true);

            if (ttsHelper != null) {
                ttsHelper.speak(item.prompt);
            }
        } else {
            binding.layoutListeningOptions.setVisibility(View.GONE);
            binding.layoutSpeakingInput.setVisibility(View.VISIBLE);
            binding.btnListenAudio.setVisibility(View.VISIBLE);
            binding.tilSpokenInput.setHint("Target: " + item.targetText);

            if (ttsHelper != null) {
                ttsHelper.speak("Please say: " + item.targetText);
            }
        }
    }

    private void playCurrentAudio() {
        if (currentUnitIndex < 0 || currentUnitIndex >= allUnitLessons.size()) return;
        LessonItem item = allUnitLessons.get(currentUnitIndex).get(currentItemIndex);
        String target = item.targetText != null && !item.targetText.isEmpty() ? item.targetText : item.prompt;
        if (ttsHelper != null) {
            ttsHelper.speak(target);
        }
    }

    private void resetOptionButtonStyles() {
        com.google.android.material.button.MaterialButton[] btns = new com.google.android.material.button.MaterialButton[]{
                binding.btnOptA, binding.btnOptB, binding.btnOptC
        };
        for (com.google.android.material.button.MaterialButton b : btns) {
            b.setBackgroundColor(getColor(R.color.bg_dark_card));
            b.setTextColor(getColor(R.color.text_primary));
        }
    }

    private void enableOptionButtons(boolean enabled) {
        binding.btnOptA.setEnabled(enabled);
        binding.btnOptB.setEnabled(enabled);
        binding.btnOptC.setEnabled(enabled);
    }

    private void handleOptionChoice(int selectedIndex) {
        if (isAnswered || currentUnitIndex < 0 || currentUnitIndex >= allUnitLessons.size()) return;
        isAnswered = true;

        LessonItem item = allUnitLessons.get(currentUnitIndex).get(currentItemIndex);
        boolean isCorrect = (selectedIndex == item.correctIndex);
        int score = isCorrect ? 100 : 0;
        lessonScoreAccumulator += score;

        com.google.android.material.button.MaterialButton selectedBtn =
                selectedIndex == 0 ? binding.btnOptA : selectedIndex == 1 ? binding.btnOptB : binding.btnOptC;

        if (isCorrect) {
            selectedBtn.setBackgroundColor(getColor(R.color.score_green));
            selectedBtn.setTextColor(getColor(R.color.black));
            binding.tvFeedbackText.setText("Great! • Score: 100% (Correct)");
            binding.tvFeedbackText.setTextColor(getColor(R.color.score_green));
            if (ttsHelper != null) {
                ttsHelper.speak("Great! Correct.");
            }
        } else {
            selectedBtn.setBackgroundColor(android.graphics.Color.parseColor("#EF4444"));
            selectedBtn.setTextColor(getColor(R.color.white));
            com.google.android.material.button.MaterialButton correctBtn =
                    item.correctIndex == 0 ? binding.btnOptA : item.correctIndex == 1 ? binding.btnOptB : binding.btnOptC;
            correctBtn.setBackgroundColor(getColor(R.color.score_green));
            correctBtn.setTextColor(getColor(R.color.black));

            binding.tvFeedbackText.setText("Incorrect. Correct word: " + item.options.get(item.correctIndex));
            binding.tvFeedbackText.setTextColor(android.graphics.Color.parseColor("#EF4444"));
            if (ttsHelper != null) {
                ttsHelper.speak("Incorrect. The correct answer is " + item.options.get(item.correctIndex));
            }
        }

        enableOptionButtons(false);
        binding.layoutFeedback.setVisibility(View.VISIBLE);
    }

    private void evaluateSpokenResponse(String spokenText) {
        if (isAnswered || currentUnitIndex < 0 || currentUnitIndex >= allUnitLessons.size()) return;
        isAnswered = true;

        LessonItem item = allUnitLessons.get(currentUnitIndex).get(currentItemIndex);
        String target = item.targetText;

        SpeakingEvaluationResult result = LocalSpeechEvaluator.evaluate(target, spokenText);
        int score = result.getOverallScore();
        lessonScoreAccumulator += score;

        String feedbackColorTag;
        if (score >= 80) {
            feedbackColorTag = "Green (Excellent)";
            binding.tvFeedbackText.setTextColor(getColor(R.color.score_green));
        } else if (score >= 50) {
            feedbackColorTag = "Yellow (Try Again / Good)";
            binding.tvFeedbackText.setTextColor(android.graphics.Color.parseColor("#F59E0B"));
        } else {
            feedbackColorTag = "Red (Needs Practice)";
            binding.tvFeedbackText.setTextColor(android.graphics.Color.parseColor("#EF4444"));
        }

        binding.tvFeedbackText.setText("Score: " + score + "% • " + feedbackColorTag + "\n" + result.getFeedbackNotes());
        binding.layoutFeedback.setVisibility(View.VISIBLE);

        if (ttsHelper != null) {
            ttsHelper.speak("Score " + score + " percent.");
        }
    }

    private void advanceToNextItem() {
        if (currentUnitIndex < 0 || currentUnitIndex >= allUnitLessons.size()) return;
        List<LessonItem> lessonItems = allUnitLessons.get(currentUnitIndex);

        currentItemIndex++;
        if (currentItemIndex < lessonItems.size()) {
            loadCurrentLessonItem();
        } else {
            showUnitCompletionScreen();
        }
    }

    private void showUnitCompletionScreen() {
        binding.progressBarLesson.setVisibility(View.GONE);
        binding.tvItemCounter.setVisibility(View.GONE);
        binding.layoutListeningOptions.setVisibility(View.GONE);
        binding.layoutSpeakingInput.setVisibility(View.GONE);
        binding.layoutFeedback.setVisibility(View.GONE);
        binding.tvQuestionPrompt.setVisibility(View.GONE);
        binding.btnListenAudio.setVisibility(View.GONE);

        binding.layoutUnitCompletion.setVisibility(View.VISIBLE);
        binding.tvCompletionScore.setText("Unit " + (currentUnitIndex + 1) + " Completed Successfully! • +100 XP Earned");

        learnPrefs.edit().putBoolean("unit" + (currentUnitIndex + 1) + "_completed", true).apply();

        ProgressTracker.recordCompletion(
                this,
                "UNIT-" + (currentUnitIndex + 1),
                "Unit " + (currentUnitIndex + 1),
                "Vocabulary",
                90,
                15,
                180,
                System.currentTimeMillis()
        );

        if (ttsHelper != null) {
            ttsHelper.speak("Great Job! You finished Unit " + (currentUnitIndex + 1));
        }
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
