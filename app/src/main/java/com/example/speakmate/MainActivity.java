package com.example.speakmate;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.speakmate.databinding.ActivityMainBinding;
import com.example.speakmate.model.SpeakingEvaluationResult;
import com.example.speakmate.ui.LoginActivity;
import com.example.speakmate.viewmodel.AuthViewModel;
import com.example.speakmate.viewmodel.SpeakingViewModel;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;

/**
 * Main Activity providing the SpeakMate speaking practice interface,
 * prompt management, and live score evaluation using ViewBinding & Material Design 3.
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private AuthViewModel authViewModel;
    private SpeakingViewModel speakingViewModel;

    private final List<PromptItem> promptList = new ArrayList<>();
    private int currentPromptIndex = 0;

    private static class PromptItem {
        final String topic;
        final String text;

        PromptItem(String topic, String text) {
            this.topic = topic;
            this.text = text;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViewModels();
        initPrompts();
        setupObservers();
        setupListeners();
        displayCurrentPrompt();
    }

    private void initViewModels() {
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        speakingViewModel = new ViewModelProvider(this).get(SpeakingViewModel.class);
    }

    private void initPrompts() {
        promptList.add(new PromptItem("DAILY ROUTINE", "Describe your typical morning routine and what you usually do after waking up."));
        promptList.add(new PromptItem("WORK & CAREER", "Describe a challenge you faced at work or school and how you handled it."));
        promptList.add(new PromptItem("TRAVEL & CULTURE", "Where is your dream vacation destination, and why would you like to visit?"));
        promptList.add(new PromptItem("TECHNOLOGY & AI", "How has your favorite mobile app helped you in your daily life?"));
        promptList.add(new PromptItem("HOBBIES & LEISURE", "What is your favorite weekend hobby and when did you start enjoying it?"));
    }

    private void setupObservers() {
        // Observe current authenticated user state
        authViewModel.getCurrentUserLiveData().observe(this, user -> {
            if (user != null) {
                binding.tvUserEmail.setText(user.getEmail());
                binding.btnSignOut.setText("Sign Out");
            } else {
                binding.tvUserEmail.setText("Guest Practice Mode");
                binding.btnSignOut.setText("Sign In");
            }
        });

        // Observe evaluation result states
        speakingViewModel.getEvaluationLiveData().observe(this, resource -> {
            if (resource == null) return;

            switch (resource.status) {
                case LOADING:
                    showLoading(true);
                    break;
                case SUCCESS:
                    showLoading(false);
                    if (resource.data != null) {
                        displayResult(resource.data);
                    }
                    break;
                case ERROR:
                    showLoading(false);
                    String errorMsg = resource.message != null ? resource.message : "Evaluation failed.";
                    Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }

    private void setupListeners() {
        binding.btnNextPrompt.setOnClickListener(v -> cycleNextPrompt());
        binding.btnEvaluate.setOnClickListener(v -> handleEvaluation());
        binding.btnSignOut.setOnClickListener(v -> handleSignOutOrLogin());
    }

    private void displayCurrentPrompt() {
        if (promptList.isEmpty()) return;
        PromptItem item = promptList.get(currentPromptIndex);
        binding.tvTopicTag.setText("TOPIC: " + item.topic);
        binding.tvPromptText.setText(item.text);
    }

    private void cycleNextPrompt() {
        currentPromptIndex = (currentPromptIndex + 1) % promptList.size();
        displayCurrentPrompt();
        binding.cardResult.setVisibility(View.GONE);
    }

    private void handleEvaluation() {
        String promptText = binding.tvPromptText.getText().toString();
        String userSpeech = binding.etUserSpeech.getText() != null ?
                binding.etUserSpeech.getText().toString().trim() : "";

        if (userSpeech.isEmpty()) {
            binding.tilUserSpeech.setError("Please type or record your response first");
            return;
        }
        binding.tilUserSpeech.setError(null);

        speakingViewModel.evaluateSpeech(promptText, userSpeech);
    }

    private void displayResult(SpeakingEvaluationResult result) {
        binding.cardResult.setVisibility(View.VISIBLE);
        binding.tvOverallScore.setText(String.valueOf(result.getOverallScore()));
        binding.tvGrammarScore.setText(result.getGrammarScore() + "%");
        binding.tvFluencyScore.setText(result.getFluencyScore() + "%");
        binding.tvProficiencyBadge.setText("PROFICIENCY: " + result.getProficiencyLevel().toUpperCase());
        binding.tvFeedbackNotes.setText(result.getFeedbackNotes());
    }

    private void handleSignOutOrLogin() {
        FirebaseUser user = authViewModel.getCurrentUser();
        if (user != null) {
            authViewModel.signOut();
            Toast.makeText(this, "Signed out successfully", Toast.LENGTH_SHORT).show();
        } else {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
        }
    }

    private void showLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnEvaluate.setEnabled(!isLoading);
    }
}
