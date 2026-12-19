package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.databinding.ActivityShadowingBinding;
import com.example.speakmate.model.SpeakingEvaluationResult;
import com.example.speakmate.util.LocalSpeechEvaluator;
import com.example.speakmate.util.TextToSpeechHelper;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Full-Screen Activity for Shadowing (BETA) AI Tool.
 */
public class ShadowingActivity extends AppCompatActivity {

    private ActivityShadowingBinding binding;
    private TextToSpeechHelper ttsHelper;
    private ActivityResultLauncher<Intent> speechRecognizerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityShadowingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ttsHelper = new TextToSpeechHelper(this);

        setupSpeechRecognizerLauncher();
        setupListeners();
    }

    private void setupSpeechRecognizerLauncher() {
        speechRecognizerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                        if (matches != null && !matches.isEmpty()) {
                            String spoken = matches.get(0);
                            String target = "Successful negotiation relies on active listening, clear positioning, and maintaining composure under pressure.";
                            SpeakingEvaluationResult eval = LocalSpeechEvaluator.evaluate(target, spoken);
                            binding.tvShadowResult.setText("Shadowing Fluency: " + eval.getFluencyScore() + "% • Spoken: \"" + spoken + "\"");
                            if (ttsHelper != null) {
                                ttsHelper.speak("Shadowing fluency score " + eval.getFluencyScore() + " percent.");
                            }
                        }
                    }
                }
        );
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnListenShadow.setOnClickListener(v -> {
            if (ttsHelper != null) {
                ttsHelper.speak("Successful negotiation relies on active listening, clear positioning, and maintaining composure under pressure.");
            }
        });

        binding.btnRecordShadow.setOnClickListener(v -> {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Shadow the speech synchronously...");
            try {
                speechRecognizerLauncher.launch(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Speech recognition unavailable", Toast.LENGTH_SHORT).show();
            }
        });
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
