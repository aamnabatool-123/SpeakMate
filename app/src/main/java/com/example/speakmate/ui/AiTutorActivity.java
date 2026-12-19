package com.example.speakmate.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivityAiTutorBinding;
import com.example.speakmate.model.AiChatMessage;
import com.example.speakmate.ui.adapter.AiChatAdapter;
import com.example.speakmate.util.AiTutorConfig;
import com.example.speakmate.util.TextToSpeechHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AiTutorActivity extends AppCompatActivity {

    private ActivityAiTutorBinding binding;
    private final List<AiChatMessage> messageList = new ArrayList<>();
    private AiChatAdapter adapter;
    private SpeechRecognizer speechRecognizer;
    private TextToSpeechHelper ttsHelper;
    private static final int PERMISSION_REQUEST_CODE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAiTutorBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ttsHelper = new TextToSpeechHelper(this);

        setupToolbarAndChips();
        setupRecyclerView();
        setupInputAndSpeech();

        // Initial welcome message from AI Tutor
        addTutorMessage("Hello! I'm your AI English Tutor powered by Gemini. You can practice free speaking, interview questions, or grammar fixes anytime! What would you like to talk about today?");
    }

    private void setupToolbarAndChips() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.chipFreeTalk.setOnClickListener(v -> selectChip(binding.chipFreeTalk, "Let's start a casual free talk session!"));
        binding.chipInterview.setOnClickListener(v -> selectChip(binding.chipInterview, "I'd like to practice job interview questions."));
        binding.chipGrammar.setOnClickListener(v -> selectChip(binding.chipGrammar, "Can you help fix my grammar in this sentence?"));
        binding.chipDaily.setOnClickListener(v -> selectChip(binding.chipDaily, "Let's practice a daily conversation at a cafe or restaurant."));
    }

    private void selectChip(TextView selected, String promptText) {
        TextView[] chips = new TextView[]{
                binding.chipFreeTalk, binding.chipInterview, binding.chipGrammar, binding.chipDaily
        };
        for (TextView c : chips) {
            c.setBackgroundResource(R.drawable.bg_pill_unselected_dark);
            c.setTextColor(getResources().getColor(R.color.discover_grey_text, null));
        }
        selected.setBackgroundResource(R.drawable.bg_pill_selected_white);
        selected.setTextColor(getResources().getColor(R.color.white, null));

        binding.etMessage.setText(promptText);
        binding.etMessage.setSelection(promptText.length());
    }

    private void setupRecyclerView() {
        adapter = new AiChatAdapter(messageList, message -> {
            if (ttsHelper != null && message != null && !message.isUser()) {
                ttsHelper.speak(message.getMessage());
            }
        });
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        binding.rvChatMessages.setLayoutManager(layoutManager);
        binding.rvChatMessages.setAdapter(adapter);
    }

    private void setupInputAndSpeech() {
        binding.btnSend.setOnClickListener(v -> sendMessage());

        binding.btnMic.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, PERMISSION_REQUEST_CODE);
            } else {
                startSpeechRecognition();
            }
        });
    }

    private void sendMessage() {
        String text = binding.etMessage.getText().toString().trim();
        if (text.isEmpty()) return;

        // 1. Add user message
        messageList.add(new AiChatMessage(String.valueOf(System.currentTimeMillis()), text, true, System.currentTimeMillis()));
        adapter.notifyItemInserted(messageList.size() - 1);

        // 2. Add temporary loading tutor message
        int loadingIndex = messageList.size();
        messageList.add(new AiChatMessage("loading_" + System.currentTimeMillis(), "AI Tutor is typing...", false, System.currentTimeMillis()));
        adapter.notifyItemInserted(loadingIndex);

        binding.rvChatMessages.smoothScrollToPosition(messageList.size() - 1);
        binding.etMessage.setText("");
        binding.btnSend.setEnabled(false);

        // 3. Send to Gemini API (or fallback if key missing/invalid/error)
        AiTutorConfig.generateGeminiTutorReply(messageList, text, new AiTutorConfig.TutorCallback() {
            @Override
            public void onSuccess(String reply) {
                binding.btnSend.setEnabled(true);
                replaceOrAddTutorMessage(loadingIndex, reply);
                if (ttsHelper != null) {
                    ttsHelper.speak(reply);
                }
            }

            @Override
            public void onError(String errorMessage, String fallbackReply) {
                binding.btnSend.setEnabled(true);
                if (errorMessage != null && !errorMessage.isEmpty()) {
                    Toast.makeText(AiTutorActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                }
                replaceOrAddTutorMessage(loadingIndex, fallbackReply);
                if (ttsHelper != null) {
                    ttsHelper.speak(fallbackReply);
                }
            }
        });
    }

    private void replaceOrAddTutorMessage(int loadingIndex, String replyText) {
        if (loadingIndex >= 0 && loadingIndex < messageList.size()
                && "AI Tutor is typing...".equals(messageList.get(loadingIndex).getMessage())) {
            messageList.set(loadingIndex, new AiChatMessage(String.valueOf(System.currentTimeMillis()), replyText, false, System.currentTimeMillis()));
            adapter.notifyItemChanged(loadingIndex);
        } else {
            addTutorMessage(replyText);
        }
        binding.rvChatMessages.smoothScrollToPosition(messageList.size() - 1);
    }

    private void addTutorMessage(String text) {
        messageList.add(new AiChatMessage(String.valueOf(System.currentTimeMillis()), text, false, System.currentTimeMillis()));
        adapter.notifyItemInserted(messageList.size() - 1);
        binding.rvChatMessages.smoothScrollToPosition(messageList.size() - 1);
    }

    private void startSpeechRecognition() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Speech recognition is not available on this device. Try typing!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (speechRecognizer != null) {
            speechRecognizer.destroy();
        }

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());

        Toast.makeText(this, "Listening... Speak now!", Toast.LENGTH_SHORT).show();

        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle params) {}
            @Override
            public void onBeginningOfSpeech() {}
            @Override
            public void onRmsChanged(float rmsdB) {}
            @Override
            public void onBufferReceived(byte[] buffer) {}
            @Override
            public void onEndOfSpeech() {}

            @Override
            public void onError(int error) {
                Toast.makeText(AiTutorActivity.this, "Speech input error or canceled. Please try again.", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) {
                    binding.etMessage.setText(matches.get(0));
                    sendMessage();
                }
            }

            @Override
            public void onPartialResults(Bundle partialResults) {}
            @Override
            public void onEvent(int eventType, Bundle params) {}
        });

        speechRecognizer.startListening(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startSpeechRecognition();
        } else {
            Toast.makeText(this, "Microphone permission is required for voice input.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
        }
        if (ttsHelper != null) {
            ttsHelper.shutdown();
        }
    }
}

// Integrated for SpeakMate release v1.0
