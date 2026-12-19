package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognizerIntent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.speakmate.databinding.ActivitySpeakFreelyBinding;
import com.example.speakmate.databinding.ItemCourseSectionBinding;
import com.example.speakmate.repository.RecordingsRepository;
import com.example.speakmate.util.DatasetEvaluator;
import com.example.speakmate.util.ProgressTracker;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Speak Freely screen featuring 10 speaking prompts, real recording timer, live STT transcript,
 * retry, save recording (storing in persistent repository and ProgressTracker).
 */
public class SpeakFreelyActivity extends AppCompatActivity {

    private ActivitySpeakFreelyBinding binding;
    private final List<String> promptsList = Arrays.asList(
            "Tell me about yourself.",
            "What did you do yesterday?",
            "What is your favourite movie and why?",
            "Describe your best friend.",
            "What do you want to become in future?",
            "Talk about your hometown.",
            "What is your daily routine?",
            "Describe your favourite food.",
            "What makes you happy?",
            "Talk about your last holiday."
    );

    private String selectedPrompt = "";
    private ActivityResultLauncher<Intent> speechRecognizerLauncher;

    private int elapsedSeconds = 0;
    private boolean isRecording = false;
    private Handler timerHandler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySpeakFreelyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> {
            if (binding.layoutRecordingSession.getVisibility() == View.VISIBLE) {
                binding.layoutRecordingSession.setVisibility(View.GONE);
                binding.layoutPromptList.setVisibility(View.VISIBLE);
                stopTimer();
            } else {
                finish();
            }
        });

        setupSpeechRecognizerLauncher();
        setupPromptsList();
        setupRecordingControls();
    }

    private void setupPromptsList() {
        PromptAdapter adapter = new PromptAdapter(promptsList, prompt -> {
            selectedPrompt = prompt;
            binding.tvActivePromptTitle.setText(prompt);
            binding.layoutPromptList.setVisibility(View.GONE);
            binding.layoutRecordingSession.setVisibility(View.VISIBLE);
            resetRecordingSession();
        });
        binding.recyclerViewPrompts.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewPrompts.setAdapter(adapter);
    }

    private void setupSpeechRecognizerLauncher() {
        speechRecognizerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                        if (matches != null && !matches.isEmpty()) {
                            String spoken = matches.get(0);
                            String existing = binding.etTranscript.getText() != null ? binding.etTranscript.getText().toString() : "";
                            binding.etTranscript.setText(existing.isEmpty() ? spoken : existing + " " + spoken);
                        }
                    }
                }
        );
    }

    private void setupRecordingControls() {
        binding.btnRecordMic.setOnClickListener(v -> {
            if (!isRecording) {
                startRecordingSession();
            } else {
                pauseRecordingSession();
            }
        });

        binding.btnRetry.setOnClickListener(v -> {
            resetRecordingSession();
            Toast.makeText(this, "Recording reset", Toast.LENGTH_SHORT).show();
        });

        binding.btnSaveRecording.setOnClickListener(v -> saveAndRecordCompletion());
    }

    private void startRecordingSession() {
        isRecording = true;
        binding.btnRecordMic.setText("Pause Recording");
        startTimer();

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak clearly...");
        try {
            speechRecognizerLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Speech recognition unavailable", Toast.LENGTH_SHORT).show();
        }
    }

    private void pauseRecordingSession() {
        isRecording = false;
        binding.btnRecordMic.setText("Resume Recording");
        stopTimer();
    }

    private void resetRecordingSession() {
        isRecording = false;
        elapsedSeconds = 0;
        stopTimer();
        binding.tvTimer.setText("00:00");
        binding.etTranscript.setText("");
        binding.btnRecordMic.setText("Tap to Speak / Pause");
    }

    private void startTimer() {
        stopTimer();
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                elapsedSeconds++;
                int mins = elapsedSeconds / 60;
                int secs = elapsedSeconds % 60;
                binding.tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", mins, secs));
                timerHandler.postDelayed(this, 1000);
            }
        };
        timerHandler.postDelayed(timerRunnable, 1000);
    }

    private void stopTimer() {
        if (timerRunnable != null) {
            timerHandler.removeCallbacks(timerRunnable);
        }
    }

    private void saveAndRecordCompletion() {
        stopTimer();
        String transcript = binding.etTranscript.getText() != null ? binding.etTranscript.getText().toString().trim() : "";
        if (transcript.isEmpty()) {
            transcript = "No speech recorded.";
        }

        // Evaluate using DatasetEvaluator
        var evalResult = DatasetEvaluator.evaluate(this, selectedPrompt, transcript);
        int score = evalResult.getOverallScore();
        int words = transcript.split("\\s+").length;
        int duration = Math.max(5, elapsedSeconds);

        // Save to persistent recordings repository
        RecordingsRepository.saveRecording(this, selectedPrompt, transcript, duration, score);

        // Record completion in central ProgressTracker
        ProgressTracker.recordCompletion(
                this,
                "SF-" + System.currentTimeMillis(),
                selectedPrompt,
                "Pronunciation",
                score,
                words,
                duration,
                System.currentTimeMillis()
        );

        Toast.makeText(this, "Recording saved successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer();
    }

    private static class PromptAdapter extends RecyclerView.Adapter<PromptAdapter.ViewHolder> {

        public interface OnPromptClickListener {
            void onPromptClick(String prompt);
        }

        private final List<String> prompts;
        private final OnPromptClickListener listener;

        public PromptAdapter(List<String> prompts, OnPromptClickListener listener) {
            this.prompts = prompts;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            MaterialCardView card = (MaterialCardView) LayoutInflater.from(parent.getContext())
                    .inflate(android.R.layout.simple_list_item_1, parent, false);
            return new ViewHolder(card);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            String prompt = prompts.get(position);
            android.widget.TextView tv = holder.card.findViewById(android.R.id.text1);
            tv.setText(prompt);
            tv.setTextColor(0xFFF8FAFC);
            holder.card.setCardBackgroundColor(0xFF182238);
            holder.card.setRadius(16f);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) holder.card.getLayoutParams();
            params.setMargins(0, 8, 0, 8);
            holder.card.setLayoutParams(params);

            holder.card.setOnClickListener(v -> {
                if (listener != null) listener.onPromptClick(prompt);
            });
        }

        @Override
        public int getItemCount() {
            return prompts.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            MaterialCardView card;
            ViewHolder(MaterialCardView card) {
                super(card);
                this.card = card;
            }
        }
    }
}

// Integrated for SpeakMate release v1.0
