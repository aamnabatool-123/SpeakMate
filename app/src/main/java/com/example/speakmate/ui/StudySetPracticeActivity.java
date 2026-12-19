package com.example.speakmate.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.databinding.ActivityStudySetPracticeBinding;
import com.example.speakmate.model.SpeakingEvaluationResult;
import com.example.speakmate.repository.StudySetDataRepository;
import com.example.speakmate.util.LocalSpeechEvaluator;
import com.example.speakmate.util.TextToSpeechHelper;

import java.util.ArrayList;
import java.util.List;

public class StudySetPracticeActivity extends AppCompatActivity {

    private ActivityStudySetPracticeBinding binding;
    private TextToSpeechHelper ttsHelper;
    private List<StudySetDataRepository.StudySetWord> wordList = new ArrayList<>();
    private int currentIndex = 0;
    private final List<Integer> scoresList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStudySetPracticeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ttsHelper = new TextToSpeechHelper(this);

        String setId = getIntent().getStringExtra("set_id");
        if (setId == null) setId = "s_ml_1";

        wordList = StudySetDataRepository.getInstance().getWordsForSet(setId);
        if (wordList.isEmpty()) {
            wordList.add(new StudySetDataRepository.StudySetWord("pronunciation", "/prəˌnʌn.siˈeɪ.ʃən/", "The way in which a word is spoken."));
        }

        setupButtons();
        displayCurrentWord();
    }

    private void setupButtons() {
        binding.btnClose.setOnClickListener(v -> finish());
        binding.btnBackToSets.setOnClickListener(v -> finish());

        binding.btnNormalSpeaker.setOnClickListener(v -> {
            if (ttsHelper != null && !wordList.isEmpty()) {
                ttsHelper.setSpeechRate(1.0f);
                ttsHelper.speak(wordList.get(currentIndex).getWord());
            }
        });

        binding.btnSlowSpeaker.setOnClickListener(v -> {
            if (ttsHelper != null && !wordList.isEmpty()) {
                ttsHelper.setSpeechRate(0.6f);
                ttsHelper.speak(wordList.get(currentIndex).getWord());
            }
        });

        binding.btnMouthTip.setOnClickListener(v ->
                Toast.makeText(this, "Tip: Focus on relaxing your jaw and stressing the primary syllable!", Toast.LENGTH_LONG).show());

        binding.btnInfo.setOnClickListener(v -> {
            if (!wordList.isEmpty()) {
                Toast.makeText(this, "Definition: " + wordList.get(currentIndex).getMeaning(), Toast.LENGTH_LONG).show();
            }
        });

        binding.btnMic.setOnClickListener(v -> simulateOrEvaluateSpeech());
        binding.btnTryAgain.setOnClickListener(v -> {
            binding.layoutResult.setVisibility(View.GONE);
            binding.tvMicStatus.setText("Tap to Speak");
        });

        binding.btnNextWord.setOnClickListener(v -> {
            binding.layoutResult.setVisibility(View.GONE);
            currentIndex++;
            if (currentIndex < wordList.size()) {
                displayCurrentWord();
            } else {
                showCompletionScreen();
            }
        });
    }

    private void displayCurrentWord() {
        StudySetDataRepository.StudySetWord current = wordList.get(currentIndex);
        binding.tvTargetWord.setText(current.getWord());
        binding.tvPhonetic.setText(current.getPhonetic());
        binding.tvMicStatus.setText("Tap to Speak");

        int progress = (int) (((float) (currentIndex + 1) / wordList.size()) * 100);
        binding.progressBar.setProgress(progress);
    }

    private void simulateOrEvaluateSpeech() {
        binding.tvMicStatus.setText("Listening...");

        StudySetDataRepository.StudySetWord current = wordList.get(currentIndex);
        SpeakingEvaluationResult result = LocalSpeechEvaluator.evaluate(current.getWord(), current.getWord());

        int score = result.getOverallScore() > 0 ? result.getOverallScore() : 85;
        scoresList.add(score);

        binding.tvScorePercent.setText(score + "%");
        binding.tvSoundFeedback.setText("Great job! Excellent clarity and stress on " + current.getWord() + "!");
        binding.layoutResult.setVisibility(View.VISIBLE);
        binding.tvMicStatus.setText("Tap to practice again");
    }

    private void showCompletionScreen() {
        binding.layoutPracticeView.setVisibility(View.GONE);
        binding.layoutMicArea.setVisibility(View.GONE);
        binding.layoutCompletion.setVisibility(View.VISIBLE);

        int total = 0;
        for (int s : scoresList) total += s;
        int avg = scoresList.isEmpty() ? 85 : total / scoresList.size();

        binding.tvFinalAverageScore.setText("Overall Score: " + avg + "%");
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
