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
import com.example.speakmate.repository.UserProfileRepository;
import com.example.speakmate.util.DatasetEvaluator;
import com.example.speakmate.util.LocalSpeechEvaluator;
import com.example.speakmate.util.ProgressTracker;
import com.example.speakmate.util.TextToSpeechHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Full-Screen Activity running Unit 1: What's Your Job? Lessons 1 through 5 sequentially,
 * featuring exact listening, speaking, vocabulary MCQ, grammar, and dialogue questions.
 */
public class LearnLessonActivity extends AppCompatActivity {

    private ActivityLearnLessonBinding binding;
    private TextToSpeechHelper ttsHelper;
    private UserProfileRepository profileRepository;
    private SharedPreferences learnPrefs;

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

    private final List<List<LessonItem>> unit1Lessons = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLearnLessonBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ttsHelper = new TextToSpeechHelper(this);
        profileRepository = new UserProfileRepository(this);
        learnPrefs = getSharedPreferences("learn_unit1_prefs", Context.MODE_PRIVATE);

        if (getIntent() != null && getIntent().hasExtra("lesson_index")) {
            currentLessonIndex = getIntent().getIntExtra("lesson_index", 0);
        }

        initUnit1Lessons();
        setupSpeechRecognizerLauncher();
        setupListeners();
        loadCurrentLessonItem();
    }

    private void initUnit1Lessons() {
        unit1Lessons.clear();

        // -------------------------------------------------------------
        // LESSON 1: Understanding Job Titles (Listening — 8 questions)
        // -------------------------------------------------------------
        List<LessonItem> l1 = Arrays.asList(
                new LessonItem("LISTENING", "Audio: teacher", Arrays.asList("teacher", "doctor", "driver"), 0, "teacher"),
                new LessonItem("LISTENING", "Audio: doctor", Arrays.asList("nurse", "doctor", "teacher"), 1, "doctor"),
                new LessonItem("LISTENING", "Audio: nurse", Arrays.asList("nurse", "purse", "worse"), 0, "nurse"),
                new LessonItem("LISTENING", "Audio: engineer", Arrays.asList("teacher", "engineer", "manager"), 1, "engineer"),
                new LessonItem("LISTENING", "Audio: chef", Arrays.asList("chief", "chef", "shop"), 1, "chef"),
                new LessonItem("LISTENING", "Audio: driver", Arrays.asList("driver", "diver", "writer"), 0, "driver"),
                new LessonItem("LISTENING", "Audio: lawyer", Arrays.asList("lawyer", "player", "layer"), 0, "lawyer"),
                new LessonItem("LISTENING", "Audio: manager", Arrays.asList("manager", "teenager", "danger"), 0, "manager")
        );

        // -------------------------------------------------------------
        // LESSON 2: Ear for Words: Saying Job Names Clearly (Speaking — 10 questions)
        // -------------------------------------------------------------
        List<LessonItem> l2 = Arrays.asList(
                new LessonItem("SPEAKING_WORD", "Pronounce: teacher", null, 0, "teacher"),
                new LessonItem("SPEAKING_WORD", "Pronounce: doctor", null, 0, "doctor"),
                new LessonItem("SPEAKING_WORD", "Pronounce: nurse", null, 0, "nurse"),
                new LessonItem("SPEAKING_WORD", "Pronounce: engineer", null, 0, "engineer"),
                new LessonItem("SPEAKING_WORD", "Pronounce: chef", null, 0, "chef"),
                new LessonItem("SPEAKING_WORD", "Pronounce: driver", null, 0, "driver"),
                new LessonItem("SPEAKING_WORD", "Pronounce: lawyer", null, 0, "lawyer"),
                new LessonItem("SPEAKING_WORD", "Pronounce: manager", null, 0, "manager"),
                new LessonItem("SPEAKING_WORD", "Pronounce: shop assistant", null, 0, "shop assistant"),
                new LessonItem("SPEAKING_WORD", "Pronounce: student", null, 0, "student")
        );

        // -------------------------------------------------------------
        // LESSON 3: Common Jobs Around Us (Vocabulary MCQ — 8 questions)
        // -------------------------------------------------------------
        List<LessonItem> l3 = Arrays.asList(
                new LessonItem("VOCAB_MCQ", "Hospital with stethoscope ('Who is this?')", Arrays.asList("doctor", "teacher", "driver"), 0, "doctor"),
                new LessonItem("VOCAB_MCQ", "School with board ('Who is this?')", Arrays.asList("nurse", "teacher", "chef"), 1, "teacher"),
                new LessonItem("VOCAB_MCQ", "'Who cooks food in a restaurant?'", Arrays.asList("chef", "driver", "lawyer"), 0, "chef"),
                new LessonItem("VOCAB_MCQ", "'Who drives a bus?'", Arrays.asList("driver", "manager", "student"), 0, "driver"),
                new LessonItem("VOCAB_MCQ", "'My father is a ___. He works in a school.'", Arrays.asList("teacher", "doctor", "chef"), 0, "teacher"),
                new LessonItem("VOCAB_MCQ", "'She helps doctors in hospital.'", Arrays.asList("nurse", "lawyer", "engineer"), 0, "nurse"),
                new LessonItem("VOCAB_MCQ", "'He works in a shop and helps customers.'", Arrays.asList("shop assistant", "manager", "student"), 0, "shop assistant"),
                new LessonItem("VOCAB_MCQ", "'I am a ___. I study in university.'", Arrays.asList("student", "teacher", "doctor"), 0, "student")
        );

        // -------------------------------------------------------------
        // LESSON 4: Asking About Jobs (Grammar — 8 questions)
        // -------------------------------------------------------------
        List<LessonItem> l4 = Arrays.asList(
                new LessonItem("GRAMMAR", "'I ___ a teacher.'", Arrays.asList("am", "is", "are"), 0, "am"),
                new LessonItem("GRAMMAR", "'She ___ a nurse.'", Arrays.asList("am", "is", "are"), 1, "is"),
                new LessonItem("GRAMMAR", "'They ___ doctors.'", Arrays.asList("am", "is", "are"), 2, "are"),
                new LessonItem("GRAMMAR", "Arrange words: [am / I / a / chef]", Arrays.asList("I am a chef.", "Am I a chef.", "Chef am I."), 0, "I am a chef."),
                new LessonItem("GRAMMAR", "Arrange words: [is / She / a / nurse]", Arrays.asList("She is a nurse.", "Is she a nurse.", "Nurse is she."), 0, "She is a nurse."),
                new LessonItem("GRAMMAR", "Arrange words: [do / you / What / do?]", Arrays.asList("What do you do?", "You do what do?", "Do what you do?"), 0, "What do you do?"),
                new LessonItem("GRAMMAR", "Select correct sentence:", Arrays.asList("I'm a shop assistant.", "I is a shop assistant."), 0, "I'm a shop assistant."),
                new LessonItem("GRAMMAR", "Select correct sentence:", Arrays.asList("What is you job?", "What is your job?"), 1, "What is your job?")
        );

        // -------------------------------------------------------------
        // LESSON 5: Talking About Our Jobs (Speaking + Dialogue — 6 questions)
        // -------------------------------------------------------------
        List<LessonItem> l5 = Arrays.asList(
                new LessonItem("SPEAKING_SENTENCE", "Speak: 'I am a teacher.'", null, 0, "I am a teacher."),
                new LessonItem("SPEAKING_SENTENCE", "Speak: 'What do you do?'", null, 0, "What do you do?"),
                new LessonItem("SPEAKING_SENTENCE", "Speak: 'I work as a doctor.'", null, 0, "I work as a doctor."),
                new LessonItem("SPEAKING_SENTENCE", "Speak: 'She is a nurse.'", null, 0, "She is a nurse."),
                new LessonItem("SPEAKING_SENTENCE", "Speak: 'My brother is an engineer.'", null, 0, "My brother is an engineer."),
                new LessonItem("DIALOGUE", "Dialogue Turn 1 (AI: 'Hi, what do you do?')", Arrays.asList("I'm a shop assistant.", "Where do you live?"), 0, "I'm a shop assistant.")
        );

        unit1Lessons.add(l1);
        unit1Lessons.add(l2);
        unit1Lessons.add(l3);
        unit1Lessons.add(l4);
        unit1Lessons.add(l5);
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
            Toast.makeText(this, "Proceeding to Unit 2!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void loadCurrentLessonItem() {
        if (currentLessonIndex >= unit1Lessons.size()) {
            showUnitCompletionScreen();
            return;
        }

        List<LessonItem> lessonItems = unit1Lessons.get(currentLessonIndex);
        if (currentItemIndex >= lessonItems.size()) {
            currentLessonIndex++;
            currentItemIndex = 0;
            loadCurrentLessonItem();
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
        binding.tvLessonHeaderTitle.setText("Unit 1 • Lesson " + (currentLessonIndex + 1));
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
        if (currentLessonIndex >= unit1Lessons.size()) return;
        LessonItem item = unit1Lessons.get(currentLessonIndex).get(currentItemIndex);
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
        if (isAnswered || currentLessonIndex >= unit1Lessons.size()) return;
        isAnswered = true;

        LessonItem item = unit1Lessons.get(currentLessonIndex).get(currentItemIndex);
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
        if (isAnswered || currentLessonIndex >= unit1Lessons.size()) return;
        isAnswered = true;

        LessonItem item = unit1Lessons.get(currentLessonIndex).get(currentItemIndex);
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
        if (currentLessonIndex >= unit1Lessons.size()) return;
        List<LessonItem> lessonItems = unit1Lessons.get(currentLessonIndex);

        currentItemIndex++;
        if (currentItemIndex < lessonItems.size()) {
            loadCurrentLessonItem();
        } else {
            currentLessonIndex++;
            currentItemIndex = 0;
            if (currentLessonIndex < unit1Lessons.size()) {
                loadCurrentLessonItem();
            } else {
                showUnitCompletionScreen();
            }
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
        binding.tvCompletionScore.setText("Unit 1 Completed Successfully! • +100 XP Earned");

        learnPrefs.edit().putBoolean("unit1_completed", true).apply();

        ProgressTracker.recordCompletion(
                this,
                "UNIT-1",
                "Unit 1: What's Your Job?",
                "Vocabulary",
                90,
                15,
                180,
                System.currentTimeMillis()
        );

        if (ttsHelper != null) {
            ttsHelper.speak("Great Job! You finished Unit 1.");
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
