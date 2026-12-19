package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognizerIntent;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.databinding.ActivityIeltsTestFlowBinding;
import com.example.speakmate.util.DatasetEvaluator;
import com.example.speakmate.util.ProgressTracker;
import com.example.speakmate.util.TextToSpeechHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * IELTS Test Flow Activity supporting 3 parts with 5 questions each (15 questions total),
 * offline TTS prompt playback, live STT transcript recording, guided sample answers,
 * completion state, and View Analysis.
 */
public class IeltsTestFlowActivity extends AppCompatActivity {

    private ActivityIeltsTestFlowBinding binding;
    private TextToSpeechHelper ttsHelper;

    private int testNumber = 1;
    private int partFilter = 0; // 0 = full test, 1, 2, or 3
    private int currentQuestionIndex = 0;
    private final List<String> questionsList = new ArrayList<>();
    private final List<String> transcriptCollector = new ArrayList<>();

    private ActivityResultLauncher<Intent> speechRecognizerLauncher;
    private int elapsedSeconds = 0;
    private boolean isRecording = false;
    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityIeltsTestFlowBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getIntent() != null) {
            testNumber = getIntent().getIntExtra("test_number", 1);
            partFilter = getIntent().getIntExtra("part_filter", 0);
        }

        ttsHelper = new TextToSpeechHelper(this);

        initQuestions();
        setupSpeechRecognizerLauncher();
        setupListeners();
        loadCurrentQuestion();
    }

    private void initQuestions() {
        questionsList.clear();
        List<String> baseQuestions = Arrays.asList(
                "Tell me about your hometown and what you like most about it.",
                "What kind of accommodation do you live in? Describe it.",
                "Do you work or are you a student? What do you study/do?",
                "What hobbies or sports do you enjoy in your free time?",
                "How important is technology in your daily routine?",
                "Describe a memorable journey or trip you took recently.",
                "Talk about a book or movie that left a lasting impression on you.",
                "Describe a skill you would like to learn in the future.",
                "Talk about a time you helped someone in your community.",
                "Describe your favourite festival or celebration in your country.",
                "What are the main advantages and disadvantages of living in a big city?",
                "How has modern education changed compared to twenty years ago?",
                "Do you think artificial intelligence will replace human jobs in the future? Why?",
                "What role does government play in protecting the environment?",
                "How do traditional customs influence modern society today?"
        );

        if (partFilter > 0) {
            int start = (partFilter - 1) * 5;
            int end = Math.min(start + 5, baseQuestions.size());
            for (int i = start; i < end; i++) {
                questionsList.add(baseQuestions.get(i));
            }
        } else {
            questionsList.addAll(baseQuestions);
        }
    }

    private String getSampleAnswerForQuestion(String question) {
        if (question == null) return "Sample Answer: Speak clearly and structure your points logically.";
        if (question.contains("hometown")) {
            return "Sample Answer: I live in a vibrant city known for its rich history and warm community. What I enjoy most is the peaceful environment and convenient public transport.";
        } else if (question.contains("accommodation")) {
            return "Sample Answer: I reside in a modern two-bedroom apartment near the city center. It has large windows that allow plenty of natural sunlight.";
        } else if (question.contains("work or are you a student")) {
            return "Sample Answer: I am currently working as a software developer. My role involves solving complex problems and collaborating with international teams.";
        } else if (question.contains("hobbies")) {
            return "Sample Answer: In my leisure time, I enjoy swimming and reading non-fiction books. These activities help me stay healthy and expand my knowledge.";
        } else if (question.contains("technology")) {
            return "Sample Answer: Technology plays an essential role in my daily life, from managing my schedule to communicating with colleagues globally.";
        } else if (question.contains("journey")) {
            return "Sample Answer: Last summer, I visited a scenic mountain region. The breathtaking views and refreshing air made it an unforgettable trip.";
        } else if (question.contains("book or movie")) {
            return "Sample Answer: An inspiring documentary about perseverance left a lasting impression on me, highlighting the power of determination.";
        } else if (question.contains("skill")) {
            return "Sample Answer: I would love to master public speaking because it builds confidence and improves leadership capabilities.";
        } else if (question.contains("community")) {
            return "Sample Answer: Recently, I volunteered at a local food drive, helping distribute meals to families in need during the holidays.";
        } else if (question.contains("festival")) {
            return "Sample Answer: Spring Festival is my favourite celebration, as families gather to share traditional meals and exchange good wishes.";
        } else {
            return "Sample Answer: Structure your response with an opening thesis, 2 distinct supporting points, and a concise concluding summary.";
        }
    }

    private void setupSpeechRecognizerLauncher() {
        speechRecognizerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                        if (matches != null && !matches.isEmpty()) {
                            String spoken = matches.get(0);
                            String existing = binding.etResponseTranscript.getText() != null ? binding.etResponseTranscript.getText().toString() : "";
                            binding.etResponseTranscript.setText(existing.isEmpty() ? spoken : existing + " " + spoken);
                        }
                    }
                }
        );
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnRecordAnswer.setOnClickListener(v -> {
            if (!isRecording) {
                startRecording();
            } else {
                pauseRecording();
            }
        });

        binding.btnNextQuestion.setOnClickListener(v -> advanceQuestion());
    }

    private void loadCurrentQuestion() {
        if (currentQuestionIndex >= questionsList.size()) {
            showCompletionState();
            return;
        }

        isRecording = false;
        elapsedSeconds = 0;
        binding.etResponseTranscript.setText("");
        binding.tvTimer.setText("00:00");
        binding.btnRecordAnswer.setText("Tap to Speak");

        String q = questionsList.get(currentQuestionIndex);
        int partNum = (currentQuestionIndex / 5) + 1;
        if (partFilter > 0) partNum = partFilter;

        binding.tvTestFlowTitle.setText("Practice Test " + testNumber);
        binding.tvPartIndicator.setText("Part " + partNum + " • Question " + (currentQuestionIndex + 1) + " of " + questionsList.size());
        binding.tvQuestionPrompt.setText(q);
        binding.tvGuidedHelp.setText(getSampleAnswerForQuestion(q));
        binding.progressTest.setMax(questionsList.size());
        binding.progressTest.setProgress(currentQuestionIndex + 1);

        if (ttsHelper != null) {
            ttsHelper.speak("Listening to question... " + q);
        }
    }

    private void startRecording() {
        isRecording = true;
        binding.btnRecordAnswer.setText("Pause Recording");
        startTimer();

        try {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your answer...");
            speechRecognizerLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Speech recognition unavailable", Toast.LENGTH_SHORT).show();
        }
    }

    private void pauseRecording() {
        isRecording = false;
        binding.btnRecordAnswer.setText("Resume Recording");
        stopTimer();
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

    private void advanceQuestion() {
        stopTimer();
        String response = binding.etResponseTranscript.getText() != null ? binding.etResponseTranscript.getText().toString().trim() : "";
        if (response.isEmpty()) {
            response = "No speech recorded.";
        }
        transcriptCollector.add("Q: " + questionsList.get(currentQuestionIndex) + "\nA: " + response);

        currentQuestionIndex++;
        if (currentQuestionIndex < questionsList.size()) {
            loadCurrentQuestion();
        } else {
            showCompletionState();
        }
    }

    private void showCompletionState() {
        stopTimer();
        binding.progressTest.setVisibility(View.GONE);
        binding.tvPartIndicator.setVisibility(View.GONE);
        binding.tvTimer.setVisibility(View.GONE);
        binding.etResponseTranscript.setVisibility(View.GONE);
        binding.btnRecordAnswer.setVisibility(View.GONE);

        StringBuilder fullTranscript = new StringBuilder();
        for (String t : transcriptCollector) {
            fullTranscript.append(t).append("\n\n");
        }
        if (fullTranscript.length() == 0) {
            fullTranscript.append("IELTS Test completed successfully.");
        }

        binding.tvQuestionPrompt.setText("IELTS Test Completed!");
        binding.btnNextQuestion.setText("View Analysis");

        // Evaluate overall score using DatasetEvaluator
        var eval = DatasetEvaluator.evaluate(this, "IELTS Test " + testNumber, fullTranscript.toString());
        int overallScore = eval.getOverallScore();

        // Record in central ProgressTracker (do not save to Speak Freely recordings list)
        ProgressTracker.recordCompletion(
                this,
                "IELTS-" + testNumber + "-" + System.currentTimeMillis(),
                "IELTS Speaking Test " + testNumber,
                "Pronunciation",
                overallScore,
                fullTranscript.toString().split("\\s+").length,
                300,
                System.currentTimeMillis()
        );

        binding.btnNextQuestion.setOnClickListener(v -> {
            Intent intent = new Intent(this, IeltsAnalysisActivity.class);
            intent.putExtra("overall_score", overallScore);
            intent.putExtra("transcript", fullTranscript.toString());
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer();
        if (ttsHelper != null) {
            ttsHelper.shutdown();
        }
    }
}

// Integrated for SpeakMate release v1.0
