package com.example.speakmate.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.databinding.ActivityDictionaryBinding;
import com.example.speakmate.util.TextToSpeechHelper;

/**
 * Full-Screen Activity for Dictionary & Pronunciation AI Tool.
 */
public class DictionaryActivity extends AppCompatActivity {

    private ActivityDictionaryBinding binding;
    private TextToSpeechHelper ttsHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDictionaryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ttsHelper = new TextToSpeechHelper(this);

        setupListeners();
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnSearchDictionary.setOnClickListener(v -> performDictionarySearch());
        binding.btnListenWord.setOnClickListener(v -> {
            String word = binding.tvWordTitle.getText() != null ? binding.tvWordTitle.getText().toString() : "";
            if (ttsHelper != null && !word.isEmpty()) {
                ttsHelper.speak(word + ". Clear articulation is essential for public speaking.");
            }
        });
    }

    private void performDictionarySearch() {
        String query = binding.etDictionarySearch.getText() != null ?
                binding.etDictionarySearch.getText().toString().trim() : "";

        if (query.isEmpty()) {
            binding.tilDictionarySearch.setError("Please enter a word or phrase");
            return;
        }
        binding.tilDictionarySearch.setError(null);

        binding.cardDictionaryResult.setVisibility(View.VISIBLE);
        binding.tvWordTitle.setText(query);
        binding.tvPhonetic.setText("/" + query.toLowerCase() + "/ • English Word");
        binding.tvDefinition.setText("Definition: Mastered expression and vocal clarity for '" + query + "'.");
        binding.tvExample.setText("Example: Practice pronouncing '" + query + "' daily to improve fluency.");

        if (ttsHelper != null) {
            ttsHelper.speak("Definition for " + query);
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
