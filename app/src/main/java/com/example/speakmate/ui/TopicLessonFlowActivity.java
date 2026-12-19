package com.example.speakmate.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivityTopicLessonFlowBinding;

import java.util.ArrayList;
import java.util.List;

public class TopicLessonFlowActivity extends AppCompatActivity {

    private ActivityTopicLessonFlowBinding binding;
    private int step = 1;
    private int trainingIndex = 0;
    private int quizIndex = 0;
    private int correctAnswersCount = 0;

    private final List<TrainingCard> trainingCards = new ArrayList<>();
    private final List<QuizQuestion> quizQuestions = new ArrayList<>();

    private static class TrainingCard {
        String badge;
        String content;

        TrainingCard(String badge, String content) {
            this.badge = badge;
            this.content = content;
        }
    }

    private static class QuizQuestion {
        String question;
        String opt1, opt2, opt3, opt4;
        int correctIndex;

        QuizQuestion(String question, String opt1, String opt2, String opt3, String opt4, int correctIndex) {
            this.question = question;
            this.opt1 = opt1;
            this.opt2 = opt2;
            this.opt3 = opt3;
            this.opt4 = opt4;
            this.correctIndex = correctIndex;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTopicLessonFlowBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnClose.setOnClickListener(v -> finish());
        binding.btnBackToLessons.setOnClickListener(v -> finish());

        initData();
        setupStep1Training();
    }

    private void initData() {
        trainingCards.clear();
        trainingCards.add(new TrainingCard("TONGUE TWISTER PRACTICE", "She sells seashells by the seashore."));
        trainingCards.add(new TrainingCard("DON'T SAY ❌ vs SAY ✅", "❌ Don't say: 'She sell seashell.'\n\n✅ Say: 'She sells seashells by the seashore.'"));
        trainingCards.add(new TrainingCard("DON'T SAY ❌ vs SAY ✅", "❌ Don't say: 'Sea shell.'\n\n✅ Say: 'Seashells' with smooth /ʃ/ and /s/ transitions."));
        trainingCards.add(new TrainingCard("SPEED DRILL", "Try repeating the twister 3 times fast without stuttering!"));
        trainingCards.add(new TrainingCard("EXAMPLE DIALOGUE", "A: 'How fast can you say the seashell twister?'\n\nB: 'She sells seashells by the seashore - done in 2 seconds!'"));

        quizQuestions.clear();
        quizQuestions.add(new QuizQuestion("Question 1: Choose the correct tongue twister text.", "A) She sells seashells by the seashore.", "B) She sell seashell by seashore.", "C) She sold seashell at seashore.", "D) Seashells sells she seashore.", 1));
        quizQuestions.add(new QuizQuestion("Question 2: Which sound is repeated in 'She sells...'?", "A) /s/ and /ʃ/", "B) /b/ and /p/", "C) /t/ and /d/", "D) /m/ and /n/", 1));
        quizQuestions.add(new QuizQuestion("Question 3: Correct the error: 'She sell seashell'", "A) She sells seashells", "B) She selling seashell", "C) She sell sea", "D) Sell she shell", 1));
        quizQuestions.add(new QuizQuestion("Question 4: Pick the correct phrase.", "A) Peter Piper picked a peck of pickled peppers.", "B) Peter pick pepper.", "C) Piper pick peck.", "D) Pick pepper Peter.", 1));
        quizQuestions.add(new QuizQuestion("Question 5: Complete the twister: 'Red lorry, ______ lorry'", "A) yellow", "B) blue", "C) green", "D) black", 1));
        quizQuestions.add(new QuizQuestion("Question 6: Complete: 'A big bug bit a big ______'", "A) bear", "B) dog", "C) cat", "D) horse", 1));
        quizQuestions.add(new QuizQuestion("Question 7: Complete: 'How much wood would a woodchuck ______'", "A) chuck", "B) chop", "C) cut", "D) break", 1));
        quizQuestions.add(new QuizQuestion("Question 8: Complete: 'A cup of proper ______'", "A) coffee", "B) tea", "C) milk", "D) water", 1));
        quizQuestions.add(new QuizQuestion("Question 9: Complete: 'Three thin ______'", "A) thieves", "B) dogs", "C) cats", "D) birds", 1));
        quizQuestions.add(new QuizQuestion("Question 10: Complete: 'Betty Botter bought some ______'", "A) butter", "B) bread", "C) cheese", "D) milk", 1));
    }

    private void setupStep1Training() {
        step = 1;
        binding.layoutStep1Training.setVisibility(View.VISIBLE);
        binding.layoutStep2Quiz.setVisibility(View.GONE);
        binding.layoutStep3Score.setVisibility(View.GONE);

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
        TrainingCard card = trainingCards.get(trainingIndex);
        binding.tvCardBadge.setText(card.badge);
        binding.tvCardContent.setText(card.content);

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
        QuizQuestion q = quizQuestions.get(quizIndex);
        binding.tvQuestionTitle.setText(q.question);
        binding.btnOption1.setText(q.opt1);
        binding.btnOption2.setText(q.opt2);
        binding.btnOption3.setText(q.opt3);
        binding.btnOption4.setText(q.opt4);

        binding.tvStepHeader.setText("Step 2: Quiz (" + (quizIndex + 1) + "/" + quizQuestions.size() + ")");
        binding.progressBar.setProgress(33 + (int) (((float) (quizIndex + 1) / quizQuestions.size()) * 33));
    }

    private void checkAnswer(int selectedIndex) {
        enableOptions(false);
        QuizQuestion q = quizQuestions.get(quizIndex);

        if (selectedIndex == q.correctIndex) {
            correctAnswersCount++;
            binding.tvFeedbackText.setText("Correct! Excellent speed & pronunciation!");
            binding.tvFeedbackText.setTextColor(getResources().getColor(R.color.discover_green_accent, null));
            highlightOption(selectedIndex, true);
        } else {
            binding.tvFeedbackText.setText("Incorrect. Correct answer is option " + q.correctIndex);
            binding.tvFeedbackText.setTextColor(getResources().getColor(R.color.discover_red_accent, null));
            highlightOption(selectedIndex, false);
            highlightOption(q.correctIndex, true);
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

        int pct = (correctAnswersCount * 100) / quizQuestions.size();
        binding.tvScoreCircle.setText(pct + "%");
        binding.tvScoreDetail.setText(correctAnswersCount + " / " + quizQuestions.size() + " Correct");

        binding.star1.setImageResource(R.drawable.ic_star_filled);
        binding.star2.setImageResource(pct >= 60 ? R.drawable.ic_star_filled : R.drawable.ic_star_empty);
        binding.star3.setImageResource(pct >= 80 ? R.drawable.ic_star_filled : R.drawable.ic_star_empty);

        binding.btnRetryOrNext.setText(pct >= 50 ? "Next Lesson" : "Retry Lesson");
        binding.btnRetryOrNext.setOnClickListener(v -> {
            if (pct >= 50) {
                finish();
            } else {
                setupStep1Training();
            }
        });
    }
}

// Integrated for SpeakMate release v1.0
