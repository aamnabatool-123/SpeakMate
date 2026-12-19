package com.example.speakmate.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivityCoachLessonBinding;
import com.example.speakmate.util.TextToSpeechHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Full-screen activity managing the 3-step flow for any Coach lesson:
 * Step 1: Training (5 cards) -> Step 2: Practice Quiz (10 questions) -> Step 3: Score + Next / Retry.
 */
public class CoachLessonActivity extends AppCompatActivity {

    private ActivityCoachLessonBinding binding;
    private TextToSpeechHelper ttsHelper;
    private SharedPreferences coachPrefs;

    private String coachId = "c1";
    private int lessonIndex = 0;
    private List<CoachLessonData> lessonsList = new ArrayList<>();
    private CoachLessonData currentLesson;

    private int currentQuizIndex = 0;
    private int correctQuizAnswers = 0;
    private boolean isQuizAnswered = false;

    public static class CoachDontSay {
        final String incorrect;
        final String correct;

        CoachDontSay(String incorrect, String correct) {
            this.incorrect = incorrect;
            this.correct = correct;
        }
    }

    public static class CoachQuizQ {
        final String prompt;
        final List<String> options;
        final String answer;

        CoachQuizQ(String prompt, List<String> options, String answer) {
            this.prompt = prompt;
            this.options = options;
            this.answer = answer;
        }
    }

    public static class CoachLessonData {
        final String id;
        final String title;
        final String rule;
        final List<CoachDontSay> dontSays;
        final String exampleDialogue;
        final List<CoachQuizQ> quizQuestions;

        CoachLessonData(String id, String title, String rule, List<CoachDontSay> dontSays,
                        String exampleDialogue, List<CoachQuizQ> quizQuestions) {
            this.id = id;
            this.title = title;
            this.rule = rule;
            this.dontSays = dontSays;
            this.exampleDialogue = exampleDialogue;
            this.quizQuestions = quizQuestions;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCoachLessonBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ttsHelper = new TextToSpeechHelper(this);
        coachPrefs = getSharedPreferences("coach_mastery_prefs", Context.MODE_PRIVATE);

        if (getIntent() != null) {
            coachId = getIntent().getStringExtra("coach_id");
            if (coachId == null) coachId = "c1";
            lessonIndex = getIntent().getIntExtra("lesson_index", 0);
        }

        loadLessonsForCoach(coachId);
        if (lessonsList.isEmpty()) {
            finish();
            return;
        }

        if (lessonIndex >= lessonsList.size()) lessonIndex = 0;
        currentLesson = lessonsList.get(lessonIndex);

        setupListeners();
        showTrainingStep();
    }

    private void loadLessonsForCoach(String cId) {
        lessonsList.clear();
        switch (cId) {
            case "c1": // Pronunciation Coach (6 lessons)
                lessonsList.add(new CoachLessonData("c1_l1", "TH Sound - /θ/ /ð/",
                        "Rule: Place tongue lightly between upper and lower teeth. Think uses voiceless /θ/, This uses voiced /ð/.",
                        Arrays.asList(new CoachDontSay("❌ Tink", "✅ Think"), new CoachDontSay("❌ Dis", "✅ This"), new CoachDontSay("❌ Tree (for Three)", "✅ Three")),
                        "A: Think about this tree.\nB: I think about this tree.",
                        Arrays.asList(
                                new CoachQuizQ("Which sound is voiceless in 'Think'?", Arrays.asList("/θ/", "/ð/", "/s/"), "/θ/"),
                                new CoachQuizQ("Where is the tongue placed for TH?", Arrays.asList("Between teeth", "Behind teeth", "On lips"), "Between teeth"),
                                new CoachQuizQ("Pronounce correctly:", Arrays.asList("Think", "Tink", "Sink"), "Think"),
                                new CoachQuizQ("Choose correct word:", Arrays.asList("This", "Dis", "Tis"), "This"),
                                new CoachQuizQ("A) Tink B) Think", Arrays.asList("A", "B"), "B"),
                                new CoachQuizQ("A) Dis B) This", Arrays.asList("A", "B"), "B"),
                                new CoachQuizQ("A) Tree B) Three", Arrays.asList("A", "B"), "B"),
                                new CoachQuizQ("Arrange: [Think / about / this]", Arrays.asList("Think about this.", "About think this."), "Think about this."),
                                new CoachQuizQ("Arrange: [is / This / correct]", Arrays.asList("This is correct.", "Correct is this."), "This is correct."),
                                new CoachQuizQ("Arrange: [three / I / have]", Arrays.asList("I have three.", "Three I have."), "I have three.")
                        )
                ));
                lessonsList.add(new CoachLessonData("c1_l2", "V vs W",
                        "Rule: V requires upper teeth touching lower lip (Van). W requires rounded lips with no teeth touch (One).",
                        Arrays.asList(new CoachDontSay("❌ West (for Vest)", "✅ Vest"), new CoachDontSay("❌ Wine (for Vine)", "✅ Vine"), new CoachDontSay("❌ Wery good", "✅ Very good")),
                        "A: Very good wine in the west.\nB: Yes, very good.",
                        Arrays.asList(
                                new CoachQuizQ("For 'V', what touches the lower lip?", Arrays.asList("Upper teeth", "Tongue", "Both lips"), "Upper teeth"),
                                new CoachQuizQ("For 'W', what should lips do?", Arrays.asList("Round", "Flatten", "Bite"), "Round"),
                                new CoachQuizQ("Choose correct word:", Arrays.asList("Vest", "West", "Best"), "Vest"),
                                new CoachQuizQ("Choose correct word:", Arrays.asList("Vine", "Wine", "Pine"), "Vine"),
                                new CoachQuizQ("A) West B) Vest", Arrays.asList("A", "B"), "B"),
                                new CoachQuizQ("A) Wine B) Vine", Arrays.asList("A", "B"), "B"),
                                new CoachQuizQ("A) Wery good B) Very good", Arrays.asList("A", "B"), "B"),
                                new CoachQuizQ("Arrange: [Very / good / wine]", Arrays.asList("Very good wine.", "Wine very good."), "Very good wine."),
                                new CoachQuizQ("Arrange: [is / This / vest]", Arrays.asList("This is vest.", "Vest this is."), "This is vest."),
                                new CoachQuizQ("Arrange: [we / Where / go]", Arrays.asList("Where do we go?", "We where do go?"), "Where do we go?")
                        )
                ));
                lessonsList.add(new CoachLessonData("c1_l3", "S vs SH",
                        "Rule: S has a flat tongue behind teeth (Sip). SH has rounded lips and wider air path (Ship).",
                        Arrays.asList(new CoachDontSay("❌ Ship (for Sip)", "✅ Sip"), new CoachDontSay("❌ See (for She)", "✅ She"), new CoachDontSay("❌ Sue (for Shoe)", "✅ Shoe")),
                        "A: She sells sea shells.\nB: Sip the water.",
                        createStandard10Qs("S vs SH")));
                lessonsList.add(new CoachLessonData("c1_l4", "Word Stress",
                        "Rule: Primary stress falls on specific syllables (PHOto vs phoTOgraphy).",
                        Arrays.asList(new CoachDontSay("❌ phoTO", "✅ PHOto"), new CoachDontSay("❌ ENglish", "✅ ENGlish"), new CoachDontSay("❌ COMputer", "✅ comPUter")),
                        "A: Photography is my hobby.\nB: English is great.",
                        createStandard10Qs("Word Stress")));
                lessonsList.add(new CoachLessonData("c1_l5", "Intonation - Question Tone",
                        "Rule: Yes/No questions rise at the end (↗), Wh- questions fall at the end (↘).",
                        Arrays.asList(new CoachDontSay("❌ Do you like tea? (flat)", "✅ Do you like tea? (rising)"), new CoachDontSay("❌ Where do you live? (rising)", "✅ Where do you live? (falling)"), new CoachDontSay("❌ Are you okay? (flat)", "✅ Are you okay? (rising)")),
                        "A: Where do you live?\nB: Do you like tea?",
                        createStandard10Qs("Intonation")));
                lessonsList.add(new CoachLessonData("c1_l6", "Linking Sounds",
                        "Rule: Link final consonant to initial vowel ('What is' -> 'What-is').",
                        Arrays.asList(new CoachDontSay("❌ What. Is. This.", "✅ What-is-this?"), new CoachDontSay("❌ I. Am. Here.", "✅ I'm-here"), new CoachDontSay("❌ Let. Me. Go.", "✅ Let-me-go")),
                        "A: What is this?\nB: Let me go.",
                        createStandard10Qs("Linking Sounds")));
                break;

            case "c3": // Everyday English Coach (6 lessons)
                addDefaultLessons(Arrays.asList("Asking for Help", "Ordering Food", "At the Shop / Market", "Directions", "Making Friends / Small Talk", "On the Phone"));
                break;
            case "c4": // Meeting Coach (4 lessons)
                addDefaultLessons(Arrays.asList("Starting a Meeting", "Giving Opinions in Meeting", "Asking Questions in Meeting", "Ending a Meeting"));
                break;
            case "c5": // Interview Coach (4 lessons)
                addDefaultLessons(Arrays.asList("Tell Me About Yourself", "Strengths and Weaknesses", "Why Should We Hire You?", "Salary Question"));
                break;
            case "c6": // Public Speaking Coach (3 lessons)
                addDefaultLessons(Arrays.asList("Opening with Confidence", "Handling Nervousness", "Closing Strong"));
                break;
            case "c7": // Presentation Coach (2 lessons)
                addDefaultLessons(Arrays.asList("Presenting Slides", "Handling Q&A"));
                break;
            case "c8": // Sales Coach (3 lessons)
                addDefaultLessons(Arrays.asList("Opening a Sales Call", "Handling Objection - 'It's too expensive'", "Closing the Sale"));
                break;
            case "c9": // Negotiation Coach (2 lessons)
                addDefaultLessons(Arrays.asList("Asking for a Raise", "Negotiating a Job Offer"));
                break;
            case "c10": // Conflict Management Coach (2 lessons)
                addDefaultLessons(Arrays.asList("Calm Response", "Apologizing Professionally"));
                break;
            case "c11": // Communicate Like a Leader (2 lessons)
                addDefaultLessons(Arrays.asList("Giving Feedback as a Leader", "Motivating a Team"));
                break;
            case "c12": // Business Storytelling (2 lessons)
                addDefaultLessons(Arrays.asList("Story Structure", "Making Numbers Interesting"));
                break;
            case "c13": // Leadership Coach (2 lessons)
                addDefaultLessons(Arrays.asList("Self-Awareness", "Decision Making"));
                break;
            default:
                addDefaultLessons(Arrays.asList("Introduction to " + cId, "Core Practice", "Advanced Drill"));
                break;
        }
    }

    private void addDefaultLessons(List<String> titles) {
        for (int i = 0; i < titles.size(); i++) {
            String t = titles.get(i);
            lessonsList.add(new CoachLessonData(coachId + "_l" + (i + 1), t,
                    "Rule: Master professional phrasing and clear cadence for " + t + ".",
                    Arrays.asList(new CoachDontSay("❌ Incorrect phrasing", "✅ Correct phrasing"), new CoachDontSay("❌ Awkward structure", "✅ Natural flow"), new CoachDontSay("❌ Unclear tone", "✅ Confident delivery")),
                    "A: Let's discuss " + t + ".\nB: Absolutely, I am ready.",
                    createStandard10Qs(t)
            ));
        }
    }

    private List<CoachQuizQ> createStandard10Qs(String topic) {
        List<CoachQuizQ> qs = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            qs.add(new CoachQuizQ("Question " + i + " for " + topic + ": Choose the correct option.",
                    Arrays.asList("Option A (Correct)", "Option B", "Option C"), "Option A (Correct)"));
        }
        return qs;
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnContinueToPractice.setOnClickListener(v -> startQuizStep());
        binding.btnNextQuizQuestion.setOnClickListener(v -> advanceQuizQuestion());
        binding.btnScorePrimaryAction.setOnClickListener(v -> {
            if (lessonIndex + 1 < lessonsList.size()) {
                lessonIndex++;
                currentLesson = lessonsList.get(lessonIndex);
                showTrainingStep();
            } else {
                finish();
            }
        });
        binding.btnBackToCoaches.setOnClickListener(v -> finish());
    }

    private void showTrainingStep() {
        binding.layoutStepTraining.setVisibility(View.VISIBLE);
        binding.layoutStepQuiz.setVisibility(View.GONE);
        binding.layoutStepScore.setVisibility(View.GONE);

        binding.progressBarCoach.setMax(5);
        binding.progressBarCoach.setProgress(1);
        binding.tvStepCounter.setText("Step 1: Training (Lesson " + (lessonIndex + 1) + " of " + lessonsList.size() + ")");
        binding.tvCoachHeaderTitle.setText(currentLesson.title);
        binding.tvLessonTitleMain.setText(currentLesson.title);
        binding.tvTrainingRuleText.setText(currentLesson.rule);
        binding.tvTrainingExample.setText(currentLesson.exampleDialogue);

        renderTrainingDontSays(currentLesson.dontSays);

        if (ttsHelper != null) {
            ttsHelper.speak("Training for " + currentLesson.title + ". " + currentLesson.rule);
        }
    }

    private void renderTrainingDontSays(List<CoachDontSay> dontSays) {
        binding.containerTrainingDontSays.removeAllViews();
        for (CoachDontSay ds : dontSays) {
            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, dpToPx(10));
            card.setLayoutParams(params);
            card.setCardBackgroundColor(getColor(R.color.bg_dark_card));
            card.setRadius(dpToPx(14));
            card.setStrokeWidth(dpToPx(1.5f));
            card.setStrokeColor(getColor(R.color.bg_dark_card_stroke));

            LinearLayout inner = new LinearLayout(this);
            inner.setOrientation(LinearLayout.VERTICAL);
            inner.setPadding(dpToPx(14), dpToPx(14), dpToPx(14), dpToPx(14));

            TextView tvWrong = new TextView(this);
            tvWrong.setText(ds.incorrect);
            tvWrong.setTextSize(14);
            tvWrong.setTextColor(android.graphics.Color.parseColor("#EF4444"));
            tvWrong.setTypeface(null, android.graphics.Typeface.BOLD);
            inner.addView(tvWrong);

            TextView tvRight = new TextView(this);
            tvRight.setText(ds.correct);
            tvRight.setTextSize(14);
            tvRight.setTextColor(getColor(R.color.score_green));
            tvRight.setTypeface(null, android.graphics.Typeface.BOLD);
            tvRight.setPadding(0, dpToPx(4), 0, 0);
            inner.addView(tvRight);

            card.addView(inner);
            binding.containerTrainingDontSays.addView(card);
        }
    }

    private void startQuizStep() {
        currentQuizIndex = 0;
        correctQuizAnswers = 0;
        binding.layoutStepTraining.setVisibility(View.GONE);
        binding.layoutStepQuiz.setVisibility(View.VISIBLE);
        binding.layoutStepScore.setVisibility(View.GONE);
        loadQuizQuestion();
    }

    private void loadQuizQuestion() {
        if (currentLesson == null || currentQuizIndex >= currentLesson.quizQuestions.size()) {
            showScoreStep();
            return;
        }

        isQuizAnswered = false;
        binding.layoutQuizFeedback.setVisibility(View.GONE);

        CoachQuizQ q = currentLesson.quizQuestions.get(currentQuizIndex);
        int total = currentLesson.quizQuestions.size();

        binding.progressBarCoach.setMax(total);
        binding.progressBarCoach.setProgress(currentQuizIndex + 1);
        binding.tvStepCounter.setText("Step 2: Practice Quiz (" + (currentQuizIndex + 1) + " of " + total + ")");
        binding.tvQuizQuestionPrompt.setText(q.prompt);

        binding.containerQuizOptions.removeAllViews();
        for (String opt : q.options) {
            MaterialButton btn = new MaterialButton(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dpToPx(52)
            );
            params.setMargins(0, 0, 0, dpToPx(10));
            btn.setLayoutParams(params);
            btn.setBackgroundColor(getColor(R.color.bg_dark_card));
            btn.setTextColor(getColor(R.color.text_primary));
            btn.setText(opt);
            btn.setCornerRadius(dpToPx(12));

            btn.setOnClickListener(v -> handleQuizAnswer(opt, btn, q));
            binding.containerQuizOptions.addView(btn);
        }

        if (ttsHelper != null) {
            ttsHelper.speak(q.prompt);
        }
    }

    private void handleQuizAnswer(String selectedOpt, MaterialButton selectedBtn, CoachQuizQ q) {
        if (isQuizAnswered) return;
        isQuizAnswered = true;

        boolean isCorrect = selectedOpt.equalsIgnoreCase(q.answer);
        if (isCorrect) {
            correctQuizAnswers++;
            selectedBtn.setBackgroundColor(getColor(R.color.score_green));
            selectedBtn.setTextColor(getColor(R.color.black));
            binding.tvQuizFeedbackText.setText("Correct! • Score: 100%");
            binding.tvQuizFeedbackText.setTextColor(getColor(R.color.score_green));
            if (ttsHelper != null) {
                ttsHelper.speak("Correct!");
            }
        } else {
            selectedBtn.setBackgroundColor(android.graphics.Color.parseColor("#EF4444"));
            selectedBtn.setTextColor(getColor(R.color.white));
            for (int i = 0; i < binding.containerQuizOptions.getChildCount(); i++) {
                View child = binding.containerQuizOptions.getChildAt(i);
                if (child instanceof MaterialButton) {
                    MaterialButton mb = (MaterialButton) child;
                    if (mb.getText().toString().equalsIgnoreCase(q.answer)) {
                        mb.setBackgroundColor(getColor(R.color.score_green));
                        mb.setTextColor(getColor(R.color.black));
                    }
                }
            }
            binding.tvQuizFeedbackText.setText("Incorrect. Correct answer: " + q.answer);
            binding.tvQuizFeedbackText.setTextColor(android.graphics.Color.parseColor("#EF4444"));
            if (ttsHelper != null) {
                ttsHelper.speak("Incorrect. Correct answer is " + q.answer);
            }
        }

        for (int i = 0; i < binding.containerQuizOptions.getChildCount(); i++) {
            binding.containerQuizOptions.getChildAt(i).setEnabled(false);
        }
        binding.layoutQuizFeedback.setVisibility(View.VISIBLE);
    }

    private void advanceQuizQuestion() {
        currentQuizIndex++;
        if (currentLesson != null && currentQuizIndex < currentLesson.quizQuestions.size()) {
            loadQuizQuestion();
        } else {
            showScoreStep();
        }
    }

    private void showScoreStep() {
        binding.layoutStepTraining.setVisibility(View.GONE);
        binding.layoutStepQuiz.setVisibility(View.GONE);
        binding.layoutStepScore.setVisibility(View.VISIBLE);

        int total = currentLesson != null ? currentLesson.quizQuestions.size() : 10;
        int pct = (correctQuizAnswers * 100) / total;
        int starsCount = correctQuizAnswers >= 8 ? 3 : (correctQuizAnswers >= 6 ? 2 : 1);

        String starsStr = starsCount == 3 ? "⭐ ⭐ ⭐" : (starsCount == 2 ? "⭐ ⭐" : "⭐");
        binding.tvScoreStars.setText(starsStr);
        binding.tvScoreSummary.setText("Score: " + correctQuizAnswers + " / " + total + " • " + pct + "% • +" + (correctQuizAnswers * 5) + " XP");

        coachPrefs.edit().putBoolean(currentLesson.id, true).apply();

        if (pct < 50) {
            binding.tvScoreTitle.setText("Needs Practice");
            binding.tvScoreTitle.setTextColor(android.graphics.Color.parseColor("#EF4444"));
            binding.btnScorePrimaryAction.setText("Retry Lesson ↺");
            binding.btnScorePrimaryAction.setOnClickListener(v -> showTrainingStep());
        } else {
            binding.tvScoreTitle.setText("Lesson Completed!");
            binding.tvScoreTitle.setTextColor(getColor(R.color.score_green));
            binding.btnScorePrimaryAction.setText("Next Lesson ▶");
            binding.btnScorePrimaryAction.setOnClickListener(v -> {
                if (lessonIndex + 1 < lessonsList.size()) {
                    lessonIndex++;
                    currentLesson = lessonsList.get(lessonIndex);
                    showTrainingStep();
                } else {
                    finish();
                }
            });
        }

        if (ttsHelper != null) {
            ttsHelper.speak("Score summary: " + correctQuizAnswers + " out of " + total);
        }
    }

    private int dpToPx(float dp) {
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
