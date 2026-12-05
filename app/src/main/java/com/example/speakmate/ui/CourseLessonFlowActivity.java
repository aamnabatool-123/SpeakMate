package com.example.speakmate.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivityCourseLessonFlowBinding;

import java.util.ArrayList;
import java.util.List;

public class CourseLessonFlowActivity extends AppCompatActivity {

    private ActivityCourseLessonFlowBinding binding;
    private int step = 1; // 1: Training, 2: Quiz, 3: Score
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
        int correctIndex; // 1-4
        String rule;

        QuizQuestion(String question, String opt1, String opt2, String opt3, String opt4, int correctIndex, String rule) {
            this.question = question;
            this.opt1 = opt1;
            this.opt2 = opt2;
            this.opt3 = opt3;
            this.opt4 = opt4;
            this.correctIndex = correctIndex;
            this.rule = rule;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCourseLessonFlowBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnClose.setOnClickListener(v -> finish());
        binding.btnBackToUnits.setOnClickListener(v -> finish());

        initData();
        setupStep1Training();
    }

    private void initData() {
        // Step 1: 5 Training Cards
        trainingCards.clear();
        trainingCards.add(new TrainingCard("RULE & PATTERN", "When ordering food at a restaurant, use polite modal verbs like 'I would like...' or 'Could I have...' instead of 'I want...'."));
        trainingCards.add(new TrainingCard("DON'T SAY ❌ vs SAY ✅", "❌ Don't say: 'I want water now.'\n\n✅ Say: 'Could I please have some water?'"));
        trainingCards.add(new TrainingCard("DON'T SAY ❌ vs SAY ✅", "❌ Don't say: 'Give me the bill.'\n\n✅ Say: 'Could we get the check, please?'"));
        trainingCards.add(new TrainingCard("DON'T SAY ❌ vs SAY ✅", "❌ Don't say: 'This food bad.'\n\n✅ Say: 'Excuse me, this dish isn't what I ordered.'"));
        trainingCards.add(new TrainingCard("EXAMPLE DIALOGUE", "Server: 'Are you ready to order?'\n\nYou: 'Yes, I would like the grilled salmon with roasted vegetables, please.'"));

        // Step 2: 10 Quiz Questions
        quizQuestions.clear();
        quizQuestions.add(new QuizQuestion("Question 1: Choose the most polite order phrase.", "A) I would like a coffee, please.", "B) Give me coffee now.", "C) I am want coffee.", "D) Coffee give I.", 1, "Polite orders use 'I would like...'"));
        quizQuestions.add(new QuizQuestion("Question 2: Correct the phrase: 'I want menu.'", "A) Give menu.", "B) Could I see the menu, please?", "C) I want see menu.", "D) Show menu now.", 2, "Use 'Could I see...?'"));
        quizQuestions.add(new QuizQuestion("Question 3: How to ask for the bill politely?", "A) Bill now.", "B) Could we get the check, please?", "C) Where is my bill?", "D) Pay money now.", 2, "Use 'Could we get the check?'"));
        quizQuestions.add(new QuizQuestion("Question 4: Which sentence is correct?", "A) I'd like a table for two.", "B) I want table two.", "C) Give table for two.", "D) Table two me.", 1, "'I'd like' is natural and polite."));
        quizQuestions.add(new QuizQuestion("Question 5: Don't Say ❌ / Say ✅ check", "A) ❌ Say: 'Give water.'", "B) ✅ Say: 'Could I have some water, please?'", "C) ❌ Say: 'Water want.'", "D) ❌ Say: 'Bring water.'", 2, "Polite phrasing is essential in dining."));
        quizQuestions.add(new QuizQuestion("Question 6: How do you ask about daily specials?", "A) What special?", "B) What are today's specials?", "C) Tell food.", "D) Special give.", 2, "Ask 'What are today's specials?'"));
        quizQuestions.add(new QuizQuestion("Question 7: Arrange words: [like / I / would / soup]", "A) I would like soup.", "B) Soup I like would.", "C) Would soup like I.", "D) I soup like would.", 1, "Subject + would like + object."));
        quizQuestions.add(new QuizQuestion("Question 8: Fill in the blank: 'Could I ______ a glass of juice?'", "A) have", "B) having", "C) has", "D) had", 1, "Use base verb 'have' after modal 'Could'."));
        quizQuestions.add(new QuizQuestion("Question 9: Choose the correct response to 'Are you ready?'", "A) Yes, I would like to order.", "B) No order.", "C) Go away.", "D) Me ready.", 1, "Natural response: 'Yes, I would like to order.'"));
        quizQuestions.add(new QuizQuestion("Question 10: Final Challenge: Ordering dessert", "A) Could I see the dessert menu?", "B) Give cake.", "C) I want sweet.", "D) Cake now.", 1, "'Could I see the dessert menu?'"));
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
            binding.tvFeedbackText.setText("Correct! Great job!");
            binding.tvFeedbackText.setTextColor(getResources().getColor(R.color.discover_green_accent, null));
            highlightOption(selectedIndex, true);
        } else {
            binding.tvFeedbackText.setText("Incorrect. Rule: " + q.rule);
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
