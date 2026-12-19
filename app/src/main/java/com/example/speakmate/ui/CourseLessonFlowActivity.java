package com.example.speakmate.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivityCourseLessonFlowBinding;
import com.example.speakmate.repository.CourseDataRepository;
import com.example.speakmate.util.ProgressTracker;

import java.util.ArrayList;
import java.util.List;

public class CourseLessonFlowActivity extends AppCompatActivity {

    private ActivityCourseLessonFlowBinding binding;
    private int step = 1; // 1: Training, 2: Quiz, 3: Score
    private int trainingIndex = 0;
    private int quizIndex = 0;
    private int correctAnswersCount = 0;

    private String lessonId;
    private String lessonTitle;

    private final List<CourseDataRepository.TrainingCard> trainingCards = new ArrayList<>();
    private final List<CourseDataRepository.QuizQuestion> quizQuestions = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCourseLessonFlowBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        lessonId = getIntent().getStringExtra("lesson_id");
        lessonTitle = getIntent().getStringExtra("lesson_title");

        binding.btnClose.setOnClickListener(v -> finish());
        binding.btnBackToUnits.setOnClickListener(v -> finish());

        initData();
        setupStep1Training();
    }

    private void initData() {
        trainingIndex = 0;
        quizIndex = 0;
        correctAnswersCount = 0;

        CourseDataRepository.LessonContent content =
                CourseDataRepository.getInstance().getLessonContent(lessonId, lessonTitle);

        trainingCards.clear();
        quizQuestions.clear();

        if (content != null) {
            if (content.getTrainingCards() != null) {
                trainingCards.addAll(content.getTrainingCards());
            }
            if (content.getQuizQuestions() != null) {
                quizQuestions.addAll(content.getQuizQuestions());
            }
        }
    }

    private void setupStep1Training() {
        step = 1;
        trainingIndex = 0;
        binding.layoutStep1Training.setVisibility(View.VISIBLE);
        binding.layoutStep2Quiz.setVisibility(View.GONE);
        binding.layoutStep3Score.setVisibility(View.GONE);

        if (trainingCards.isEmpty()) {
            setupStep2Quiz();
            return;
        }

        displayTrainingCard();

        binding.btnTrainingNext.setOnClickListener(v -> {
            trainingIndex++;
            if (trainingIndex < trainingCards.size()) {
                displayTrainingCard();
            } else {
                setupStep2Quiz();
            }
        });
    }

    private void displayTrainingCard() {
        if (trainingIndex < 0 || trainingIndex >= trainingCards.size()) return;
        CourseDataRepository.TrainingCard card = trainingCards.get(trainingIndex);
        binding.tvCardBadge.setText(card.getBadge());
        binding.tvCardContent.setText(card.getContent());

        binding.tvStepHeader.setText("Step 1: Training (" + (trainingIndex + 1) + "/" + trainingCards.size() + ")");
        binding.progressBar.setProgress((int) (((float) (trainingIndex + 1) / trainingCards.size()) * 33));

        if (trainingIndex == trainingCards.size() - 1) {
            binding.btnTrainingNext.setText("Continue to Practice");
        } else {
            binding.btnTrainingNext.setText("Next Card");
        }
    }

    private void setupStep2Quiz() {
        step = 2;
        quizIndex = 0;
        correctAnswersCount = 0;

        binding.layoutStep1Training.setVisibility(View.GONE);
        binding.layoutStep2Quiz.setVisibility(View.VISIBLE);
        binding.layoutStep3Score.setVisibility(View.GONE);

        if (quizQuestions.isEmpty()) {
            setupStep3Score();
            return;
        }

        displayQuizQuestion();

        binding.btnOption1.setOnClickListener(v -> checkAnswer(1));
        binding.btnOption2.setOnClickListener(v -> checkAnswer(2));
        binding.btnOption3.setOnClickListener(v -> checkAnswer(3));
        binding.btnOption4.setOnClickListener(v -> checkAnswer(4));

        binding.btnNextQuestion.setOnClickListener(v -> {
            binding.layoutFeedbackBanner.setVisibility(View.GONE);
            enableOptions(true);
            resetOptionBackgrounds();

            quizIndex++;
            if (quizIndex < quizQuestions.size()) {
                displayQuizQuestion();
            } else {
                setupStep3Score();
            }
        });
    }

    private void displayQuizQuestion() {
        if (quizIndex < 0 || quizIndex >= quizQuestions.size()) return;
        CourseDataRepository.QuizQuestion q = quizQuestions.get(quizIndex);
        binding.tvQuestionTitle.setText(q.getQuestion());
        binding.btnOption1.setText(q.getOpt1());
        binding.btnOption2.setText(q.getOpt2());
        binding.btnOption3.setText(q.getOpt3());
        binding.btnOption4.setText(q.getOpt4());

        binding.tvStepHeader.setText("Step 2: Quiz (" + (quizIndex + 1) + "/" + quizQuestions.size() + ")");
        binding.progressBar.setProgress(33 + (int) (((float) (quizIndex + 1) / quizQuestions.size()) * 33));
    }

    private void checkAnswer(int selectedIndex) {
        if (quizIndex < 0 || quizIndex >= quizQuestions.size()) return;
        enableOptions(false);
        CourseDataRepository.QuizQuestion q = quizQuestions.get(quizIndex);

        if (selectedIndex == q.getCorrectIndex()) {
            correctAnswersCount++;
            binding.tvFeedbackText.setText("Correct! Great job!");
            binding.tvFeedbackText.setTextColor(getResources().getColor(R.color.discover_green_accent, null));
            highlightOption(selectedIndex, true);
        } else {
            binding.tvFeedbackText.setText("Incorrect. Rule: " + q.getRule());
            binding.tvFeedbackText.setTextColor(getResources().getColor(R.color.discover_red_accent, null));
            highlightOption(selectedIndex, false);
            highlightOption(q.getCorrectIndex(), true);
        }

        binding.layoutFeedbackBanner.setVisibility(View.VISIBLE);
    }

    private void highlightOption(int index, boolean isCorrect) {
        Button btn = getOptionButton(index);
        if (btn != null) {
            btn.setBackgroundResource(isCorrect ? R.drawable.bg_skill_circle_green : R.drawable.bg_skill_circle_red);
        }
    }

    private void resetOptionBackgrounds() {
        binding.btnOption1.setBackgroundResource(R.drawable.bg_pill_unselected_dark);
        binding.btnOption2.setBackgroundResource(R.drawable.bg_pill_unselected_dark);
        binding.btnOption3.setBackgroundResource(R.drawable.bg_pill_unselected_dark);
        binding.btnOption4.setBackgroundResource(R.drawable.bg_pill_unselected_dark);
    }

    private void enableOptions(boolean enable) {
        binding.btnOption1.setEnabled(enable);
        binding.btnOption2.setEnabled(enable);
        binding.btnOption3.setEnabled(enable);
        binding.btnOption4.setEnabled(enable);
    }

    private Button getOptionButton(int index) {
        if (index == 1) return binding.btnOption1;
        if (index == 2) return binding.btnOption2;
        if (index == 3) return binding.btnOption3;
        if (index == 4) return binding.btnOption4;
        return null;
    }

    private void setupStep3Score() {
        step = 3;
        binding.layoutStep1Training.setVisibility(View.GONE);
        binding.layoutStep2Quiz.setVisibility(View.GONE);
        binding.layoutStep3Score.setVisibility(View.VISIBLE);

        binding.tvStepHeader.setText("Step 3: Score & Complete");
        binding.progressBar.setProgress(100);

        int total = quizQuestions.isEmpty() ? 1 : quizQuestions.size();
        int pct = (correctAnswersCount * 100) / total;
        binding.tvScoreCircle.setText(pct + "%");
        binding.tvScoreDetail.setText(correctAnswersCount + " / " + total + " Correct");

        if (pct >= 60) {
            ProgressTracker.recordCompletion(
                    this,
                    lessonId != null ? lessonId : "c_lesson_1",
                    lessonTitle != null ? lessonTitle : "Course Lesson",
                    "Vocabulary",
                    pct,
                    10,
                    60,
                    System.currentTimeMillis()
            );
        }

        if (pct >= 80) {
            binding.star1.setImageResource(R.drawable.ic_star_filled);
            binding.star2.setImageResource(R.drawable.ic_star_filled);
            binding.star3.setImageResource(R.drawable.ic_star_filled);
            binding.btnRetryOrNext.setText("Next Lesson");
            binding.btnRetryOrNext.setOnClickListener(v -> finish());
        } else if (pct >= 60) {
            binding.star1.setImageResource(R.drawable.ic_star_filled);
            binding.star2.setImageResource(R.drawable.ic_star_filled);
            binding.star3.setImageResource(R.drawable.ic_star_empty);
            binding.btnRetryOrNext.setText("Next Lesson");
            binding.btnRetryOrNext.setOnClickListener(v -> finish());
        } else {
            binding.star1.setImageResource(R.drawable.ic_star_filled);
            binding.star2.setImageResource(R.drawable.ic_star_empty);
            binding.star3.setImageResource(R.drawable.ic_star_empty);
            binding.btnRetryOrNext.setText("Retry Lesson");
            binding.btnRetryOrNext.setOnClickListener(v -> setupStep1Training());
        }
    }
}

// Updated for SpeakMate modular release
