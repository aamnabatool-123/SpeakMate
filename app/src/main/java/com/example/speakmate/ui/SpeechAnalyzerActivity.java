package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.databinding.ActivitySpeechAnalyzerBinding;
import com.example.speakmate.model.SpeakingEvaluationResult;
import com.example.speakmate.util.DatasetEvaluator;
import com.example.speakmate.util.LocalSpeechEvaluator;
import com.example.speakmate.util.ProgressTracker;
import com.example.speakmate.util.TextToSpeechHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Full-Screen Activity for Speech Analyzer & Real-time Scoring using local TTS & SpeechRecognizer.
 */
public class SpeechAnalyzerActivity extends AppCompatActivity {

    private ActivitySpeechAnalyzerBinding binding;
    private TextToSpeechHelper ttsHelper;

    private final List<String> promptsList = new ArrayList<>();
    private int currentPromptIndex = 0;

    private ActivityResultLauncher<Intent> speechRecognizerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySpeechAnalyzerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ttsHelper = new TextToSpeechHelper(this);

        initPrompts();
        setupSpeechRecognizerLauncher();
        setupListeners();
        displayCurrentPrompt();
    }

    private void initPrompts() {
        promptsList.clear();
        promptsList.add("Describe your typical morning routine and what you usually do after waking up.");
        promptsList.add("Describe a challenge you faced at work or school and how you handled it.");
        promptsList.add("Where is your dream vacation destination, and why would you like to visit?");
        promptsList.add("How has your favorite mobile app helped you in your daily life?");
        promptsList.add("What is your favorite weekend hobby and when did you start enjoying it?");
    }

    private void setupSpeechRecognizerLauncher() {
        speechRecognizerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                        if (matches != null && !matches.isEmpty()) {
                            binding.etUserResponse.setText(matches.get(0));
                            evaluateSpeech();
                        }
                    }
                }
        );
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnListenPrompt.setOnClickListener(v -> {
            if (ttsHelper != null && binding.tvPromptText.getText() != null) {
                ttsHelper.speak(binding.tvPromptText.getText().toString());
            }
        });

        binding.btnRecordMic.setOnClickListener(v -> {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak clearly into the microphone...");
            try {
                speechRecognizerLauncher.launch(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Speech recognition unavailable on device", Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnEvaluate.setOnClickListener(v -> evaluateSpeech());
    }

    private void displayCurrentPrompt() {
        String prompt = promptsList.get(currentPromptIndex);
        binding.tvPromptText.setText(prompt);
        binding.tvTopicTag.setText("TOPIC " + (currentPromptIndex + 1) + " OF 5");
    }

    private void evaluateSpeech() {
        String prompt = binding.tvPromptText.getText() != null ? binding.tvPromptText.getText().toString() : "";
        String response = binding.etUserResponse.getText() != null ? binding.etUserResponse.getText().toString().trim() : "";

        if (response.isEmpty()) {
            binding.tilUserResponse.setError("Please enter or record a response first");
            return;
        }
        binding.tilUserResponse.setError(null);

        SpeakingEvaluationResult result = DatasetEvaluator.evaluate(this, prompt, response);

        ProgressTracker.recordCompletion(
                this,
                result.getId() != null ? result.getId() : "SM-EVAL",
                prompt,
                "Pronunciation",
                result.getOverallScore(),
                response.split("\\s+").length,
                30,
                System.currentTimeMillis()
        );

        binding.cardResult.setVisibility(View.VISIBLE);
        binding.tvOverallScore.setText("Overall Score: " + result.getOverallScore() + "% (" + result.getProficiencyLevel() + ")");
        binding.tvDetailedFeedback.setText(result.getFeedbackNotes());

        if (ttsHelper != null) {
            ttsHelper.speak("Evaluation complete. Overall score " + result.getOverallScore() + " percent. " + result.getProficiencyLevel());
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
