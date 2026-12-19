package com.example.speakmate.ui.dialog;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.speakmate.R;
import com.example.speakmate.databinding.DialogSoundPracticeBinding;
import com.example.speakmate.model.SoundLesson;
import com.example.speakmate.model.SoundQuestion;
import com.example.speakmate.util.TextToSpeechHelper;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Interactive BottomSheetDialog running Practice Sounds (Portion 1),
 * with 5 audio questions, speed controls, green/red feedback, and score/streak completion.
 */
public class SoundPracticeDialog extends BottomSheetDialog {

    public interface OnLessonCompletedListener {
        void onLessonCompleted(String lessonId, int xpEarned);
    }

    private DialogSoundPracticeBinding binding;
    private final TextToSpeechHelper ttsHelper;
    private OnLessonCompletedListener listener;

    private final List<SoundLesson> lessonsList = new ArrayList<>();
    private SoundLesson currentLesson;
    private int currentQuestionIndex = 0;
    private int userScore = 0;
    private boolean isAnswered = false;

    public SoundPracticeDialog(@NonNull Context context, TextToSpeechHelper ttsHelper) {
        super(context);
        this.ttsHelper = ttsHelper;
    }

    public void setOnLessonCompletedListener(OnLessonCompletedListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DialogSoundPracticeBinding.inflate(LayoutInflater.from(getContext()));
        setContentView(binding.getRoot());

        initLessonsData();
        setupListeners();
        showLessonsListView();
    }

    private void initLessonsData() {
        lessonsList.clear();

        // Lesson 1: Long /i:/ vs Short /ɪ/
        List<SoundQuestion> q1 = new ArrayList<>();
        q1.add(new SoundQuestion("Listen & select the word with long /i:/ sound:", "Ship", "Sheep", 1, "Correct! 'Sheep' holds the long /i:/ sound."));
        q1.add(new SoundQuestion("Which word contains short /ɪ/ sound?", "Fit", "Feet", 0, "Correct! 'Fit' uses the short relaxed /ɪ/ sound."));
        q1.add(new SoundQuestion("Select the word with long /i:/ sound:", "Grin", "Green", 1, "Correct! 'Green' has the long /i:/ vowel."));
        q1.add(new SoundQuestion("Which word contains short /ɪ/ sound?", "Sit", "Seat", 0, "Correct! 'Sit' is pronounced with short /ɪ/."));
        q1.add(new SoundQuestion("Select the word with long /i:/ sound:", "Bean", "Bin", 0, "Correct! 'Bean' is long /i:/ sound."));

        // Lesson 2: Consonant /θ/ vs /t/
        List<SoundQuestion> q2 = new ArrayList<>();
        q2.add(new SoundQuestion("Select the word with voiceless /θ/ sound:", "Think", "Tink", 0, "Correct! 'Think' uses tongue between teeth /θ/."));
        q2.add(new SoundQuestion("Select the word with /t/ sound:", "Three", "Tree", 1, "Correct! 'Tree' uses alveolar /t/ sound."));
        q2.add(new SoundQuestion("Which word has /θ/ sound?", "Thanks", "Tanks", 0, "Correct! 'Thanks' has the /θ/ dental fricative."));
        q2.add(new SoundQuestion("Select the word with /t/ sound:", "Path", "Pat", 1, "Correct! 'Pat' ends with /t/ sound."));
        q2.add(new SoundQuestion("Which word has /θ/ sound?", "Math", "Mat", 0, "Correct! 'Math' ends with dental /θ/."));

        // Lesson 3: Diphthong /eɪ/ vs /aɪ/
        List<SoundQuestion> q3 = new ArrayList<>();
        q3.add(new SoundQuestion("Select the word with /eɪ/ sound:", "Late", "Light", 0, "Correct! 'Late' glides /eɪ/."));
        q3.add(new SoundQuestion("Select the word with /aɪ/ sound:", "Bake", "Bike", 1, "Correct! 'Bike' has /aɪ/ diphthong."));
        q3.add(new SoundQuestion("Select the word with /eɪ/ sound:", "Wait", "White", 0, "Correct! 'Wait' uses /eɪ/."));
        q3.add(new SoundQuestion("Select the word with /aɪ/ sound:", "Rate", "Right", 1, "Correct! 'Right' uses /aɪ/."));
        q3.add(new SoundQuestion("Select the word with /eɪ/ sound:", "Main", "Mine", 0, "Correct! 'Main' uses /eɪ/."));

        lessonsList.add(new SoundLesson("l1", "Lesson 1: Long /i:/ vs Short /ɪ/", "/i:/ vs /ɪ/", "Master minimal pairs 'Sheep' vs 'Ship'", true, q1));
        lessonsList.add(new SoundLesson("l2", "Lesson 2: Consonant /θ/ vs /t/", "/θ/ vs /t/", "Master 'Think' vs 'Tink' tongue placement", false, q2));
        lessonsList.add(new SoundLesson("l3", "Lesson 3: Diphthongs /eɪ/ vs /aɪ/", "/eɪ/ vs /aɪ/", "Master 'Late' vs 'Light' vowel glides", false, q3));
    }

    private void setupListeners() {
        binding.btnCloseSoundDialog.setOnClickListener(v -> dismiss());

        binding.btnStartNextLesson.setOnClickListener(v -> startNextIncompleteLesson());

        binding.cardLesson1.setOnClickListener(v -> startLesson(0));
        binding.cardLesson2.setOnClickListener(v -> startLesson(1));
        binding.cardLesson3.setOnClickListener(v -> startLesson(2));

        binding.btnGotIt.setOnClickListener(v -> startQuestionSession());

        binding.btnAudioNormal.setOnClickListener(v -> playCurrentTargetAudio(1.0f));
        binding.btnAudioSlow.setOnClickListener(v -> playCurrentTargetAudio(0.65f));

        binding.btnChoiceA.setOnClickListener(v -> handleChoiceSelected(0));
        binding.btnChoiceB.setOnClickListener(v -> handleChoiceSelected(1));

        binding.btnNextQuestion.setOnClickListener(v -> goToNextQuestion());

        binding.btnFinishLesson.setOnClickListener(v -> finishAndReturnToList());
    }

    private void showLessonsListView() {
        binding.layoutLessonsList.setVisibility(View.VISIBLE);
        binding.layoutLessonIntro.setVisibility(View.GONE);
        binding.layoutQuestionPractice.setVisibility(View.GONE);
        binding.layoutLessonCompleted.setVisibility(View.GONE);

        // Keep completed lessons marked green!
        updateLessonBadges();
    }

    private void updateLessonBadges() {
        if (lessonsList.size() >= 3) {
            updateBadge(binding.tvBadgeLesson1, lessonsList.get(0).isCompleted());
            updateBadge(binding.tvBadgeLesson2, lessonsList.get(1).isCompleted());
            updateBadge(binding.tvBadgeLesson3, lessonsList.get(2).isCompleted());
        }
    }

    private void updateBadge(android.widget.TextView tvBadge, boolean completed) {
        if (completed) {
            tvBadge.setText("Completed ✓");
            tvBadge.setBackgroundResource(R.drawable.bg_badge_fluent);
            tvBadge.setTextColor(getContext().getColor(R.color.badge_text_fluent));
        } else {
            tvBadge.setText("Start ▶");
            tvBadge.setBackgroundResource(R.drawable.bg_pill_selected);
            tvBadge.setTextColor(getContext().getColor(R.color.cyan_glow));
        }
    }

    private void startNextIncompleteLesson() {
        for (int i = 0; i < lessonsList.size(); i++) {
            if (!lessonsList.get(i).isCompleted()) {
                startLesson(i);
                return;
            }
        }
        // If all completed, replay lesson 1
        startLesson(0);
    }

    private void startLesson(int index) {
        if (index < 0 || index >= lessonsList.size()) return;
        currentLesson = lessonsList.get(index);
        currentQuestionIndex = 0;
        userScore = 0;

        binding.layoutLessonsList.setVisibility(View.GONE);
        binding.layoutLessonIntro.setVisibility(View.VISIBLE);
        binding.layoutQuestionPractice.setVisibility(View.GONE);
        binding.layoutLessonCompleted.setVisibility(View.GONE);

        binding.tvIntroTitle.setText(currentLesson.getTitle());
        binding.tvIntroPhonemeTag.setText("PHONEME FOCUS: " + currentLesson.getPhonemeTag());
        binding.tvIntroDescription.setText(currentLesson.getDescription());

        if (ttsHelper != null) {
            ttsHelper.speak(currentLesson.getTitle() + ". " + currentLesson.getDescription());
        }
    }

    private void startQuestionSession() {
        binding.layoutLessonsList.setVisibility(View.GONE);
        binding.layoutLessonIntro.setVisibility(View.GONE);
        binding.layoutQuestionPractice.setVisibility(View.VISIBLE);
        binding.layoutLessonCompleted.setVisibility(View.GONE);

        renderCurrentQuestion();
    }

    private void renderCurrentQuestion() {
        if (currentLesson == null || currentLesson.getQuestions() == null) return;
        if (currentQuestionIndex >= currentLesson.getQuestions().size()) {
            showLessonCompletedView();
            return;
        }

        isAnswered = false;
        SoundQuestion q = currentLesson.getQuestions().get(currentQuestionIndex);

        binding.tvQuestionProgress.setText("Question " + (currentQuestionIndex + 1) + " of " + currentLesson.getQuestions().size());
        binding.tvQuestionPrompt.setText(q.getPromptText());

        binding.btnChoiceA.setText("Option A: " + q.getWordA());
        binding.btnChoiceB.setText("Option B: " + q.getWordB());

        resetChoiceButtonStyles();

        binding.tvExplanationTip.setVisibility(View.GONE);
        binding.btnNextQuestion.setVisibility(View.GONE);

        // Auto play audio phrase
        playCurrentTargetAudio(1.0f);
    }

    private void resetChoiceButtonStyles() {
        binding.btnChoiceA.setEnabled(true);
        binding.btnChoiceB.setEnabled(true);

        binding.btnChoiceA.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getContext().getColor(R.color.bg_dark_surface)));
        binding.btnChoiceB.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getContext().getColor(R.color.bg_dark_surface)));

        binding.btnChoiceA.setStrokeColor(android.content.res.ColorStateList.valueOf(getContext().getColor(R.color.bg_dark_card_stroke)));
        binding.btnChoiceB.setStrokeColor(android.content.res.ColorStateList.valueOf(getContext().getColor(R.color.bg_dark_card_stroke)));

        binding.btnChoiceA.setTextColor(getContext().getColor(R.color.text_primary));
        binding.btnChoiceB.setTextColor(getContext().getColor(R.color.text_primary));
    }

    private void playCurrentTargetAudio(float speed) {
        if (currentLesson == null || currentLesson.getQuestions() == null) return;
        SoundQuestion q = currentLesson.getQuestions().get(currentQuestionIndex);
        String targetWord = q.getCorrectAnswerIndex() == 0 ? q.getWordA() : q.getWordB();

        if (ttsHelper != null) {
            if (speed < 0.8f) {
                ttsHelper.speak("Slow speed... " + targetWord);
            } else {
                ttsHelper.speak(targetWord);
            }
        }
    }

    private void handleChoiceSelected(int selectedIndex) {
        if (isAnswered || currentLesson == null) return;
        isAnswered = true;

        SoundQuestion q = currentLesson.getQuestions().get(currentQuestionIndex);
        boolean isCorrect = (selectedIndex == q.getCorrectAnswerIndex());

        binding.btnChoiceA.setEnabled(false);
        binding.btnChoiceB.setEnabled(false);

        com.google.android.material.button.MaterialButton selectedBtn = selectedIndex == 0 ? binding.btnChoiceA : binding.btnChoiceB;
        com.google.android.material.button.MaterialButton correctBtn = q.getCorrectAnswerIndex() == 0 ? binding.btnChoiceA : binding.btnChoiceB;

        if (isCorrect) {
            userScore++;
            selectedBtn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getContext().getColor(R.color.badge_bg_fluent)));
            selectedBtn.setStrokeColor(android.content.res.ColorStateList.valueOf(getContext().getColor(R.color.score_green)));
            selectedBtn.setTextColor(getContext().getColor(R.color.badge_text_fluent));

            binding.tvExplanationTip.setText("✓ " + q.getExplanationTip());
            binding.tvExplanationTip.setTextColor(getContext().getColor(R.color.score_green));

            if (ttsHelper != null) {
                ttsHelper.speak("Correct! " + (q.getCorrectAnswerIndex() == 0 ? q.getWordA() : q.getWordB()));
            }
        } else {
            selectedBtn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getContext().getColor(R.color.purple_dark)));
            selectedBtn.setStrokeColor(android.content.res.ColorStateList.valueOf(getContext().getColor(R.color.purple_glow)));

            correctBtn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getContext().getColor(R.color.badge_bg_fluent)));
            correctBtn.setStrokeColor(android.content.res.ColorStateList.valueOf(getContext().getColor(R.color.score_green)));
            correctBtn.setTextColor(getContext().getColor(R.color.badge_text_fluent));

            binding.tvExplanationTip.setText("✕ Not quite. Correct answer: " + (q.getCorrectAnswerIndex() == 0 ? q.getWordA() : q.getWordB()));
            binding.tvExplanationTip.setTextColor(getContext().getColor(R.color.purple_glow));

            if (ttsHelper != null) {
                ttsHelper.speak("Incorrect. The correct answer is " + (q.getCorrectAnswerIndex() == 0 ? q.getWordA() : q.getWordB()));
            }
        }

        binding.tvExplanationTip.setVisibility(View.VISIBLE);
        binding.btnNextQuestion.setVisibility(View.VISIBLE);
    }

    private void goToNextQuestion() {
        currentQuestionIndex++;
        renderCurrentQuestion();
    }

    private void showLessonCompletedView() {
        binding.layoutLessonsList.setVisibility(View.GONE);
        binding.layoutLessonIntro.setVisibility(View.GONE);
        binding.layoutQuestionPractice.setVisibility(View.GONE);
        binding.layoutLessonCompleted.setVisibility(View.VISIBLE);

        if (currentLesson != null) {
            currentLesson.setCompleted(true);
        }

        int total = currentLesson != null && currentLesson.getQuestions() != null ? currentLesson.getQuestions().size() : 5;
        int percentage = (int) Math.round(((double) userScore / total) * 100);

        binding.tvCompletedScore.setText("Score: " + userScore + " / " + total + " (" + percentage + "%)");
        binding.tvCompletedXp.setText("+50 XP Earned ⚡");
        binding.tvStreakUpdateBanner.setText("🔥 8-Day Speaking Streak Maintained!");

        if (ttsHelper != null) {
            ttsHelper.speak("Lesson Completed! You scored " + userScore + " out of " + total);
        }

        if (listener != null && currentLesson != null) {
            listener.onLessonCompleted(currentLesson.getId(), 50);
        }
    }

    private void finishAndReturnToList() {
        showLessonsListView();
    }
}

// Integrated for SpeakMate release v1.0
