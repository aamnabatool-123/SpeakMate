package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.MainActivity;
import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivityOnboardingBinding;
import com.example.speakmate.model.UserProfile;
import com.example.speakmate.repository.UserProfileRepository;
import com.example.speakmate.util.TextToSpeechHelper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Step-by-step interactive onboarding wizard featuring top progress indicator,
 * TTS prompt narration, option pills selection, and Firestore/local profile persistence.
 */
public class OnboardingActivity extends AppCompatActivity {

    private ActivityOnboardingBinding binding;
    private UserProfileRepository profileRepository;
    private TextToSpeechHelper ttsHelper;

    private int currentStep = 1;
    private final int TOTAL_STEPS = 9;

    // Selected User Preferences
    private String selectedNativeLang = "Urdu";
    private String selectedLevel = "B1 Intermediate";
    private String selectedGoal = "Fluency & Pronunciation";
    private final List<String> selectedTopics = new ArrayList<>(Arrays.asList("Daily Life", "Travel & Culture"));
    private String selectedFocus = "Reducing Hesitation";
    private String selectedPlan = "10 mins/day";
    private boolean isRemindersEnabled = true;

    private final Handler prepHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        profileRepository = new UserProfileRepository(this);
        ttsHelper = new TextToSpeechHelper(this);

        setupListeners();
        renderStep(currentStep);
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> {
            if (currentStep > 1) {
                currentStep--;
                renderStep(currentStep);
            } else {
                finish();
            }
        });

        binding.btnTtsToggle.setOnClickListener(v -> {
            boolean muted = ttsHelper.toggleMute();
            binding.btnTtsToggle.setText(muted ? "🔇 Muted" : "🔊 Voice");
        });

        binding.btnNext.setOnClickListener(v -> handleNextButtonClick());
    }

    private void handleNextButtonClick() {
        if (currentStep < 7) {
            currentStep++;
            renderStep(currentStep);
        } else if (currentStep == 7) {
            // Move to Step 8 (Preparation Loading)
            currentStep = 8;
            renderStep(8);
            prepHandler.postDelayed(() -> {
                currentStep = 9;
                renderStep(9);
            }, 2500);
        } else if (currentStep == 9) {
            // Confirm & Save
            completeOnboarding();
        }
    }

    private void renderStep(int step) {
        binding.progressBarTop.setProgress(step);
        binding.tvStepIndicator.setText("Step " + step + " of " + TOTAL_STEPS);

        binding.optionsContainer.removeAllViews();
        binding.optionsContainer.setVisibility(View.GONE);
        binding.preparationContainer.setVisibility(View.GONE);
        binding.cardSummary.setVisibility(View.GONE);
        binding.btnNext.setVisibility(View.VISIBLE);

        String questionTitle = "";
        String questionSubtitle = "";

        switch (step) {
            case 1:
                questionTitle = "What is your native language?";
                questionSubtitle = "SpeakMate customizes feedback according to your primary language background.";
                renderSingleChoiceOptions(
                        Arrays.asList("Urdu", "Hindi", "Spanish", "Arabic", "French", "Chinese", "Turkish", "German", "English", "Other"),
                        selectedNativeLang,
                        val -> selectedNativeLang = val
                );
                binding.btnNext.setText("Continue");
                break;

            case 2:
                questionTitle = "What is your English speaking level?";
                questionSubtitle = "Choose the level that best matches your current speaking capability.";
                renderSingleChoiceOptions(
                        Arrays.asList("A1 Beginner", "A2 Elementary", "B1 Intermediate", "B2 Upper-Intermediate", "C1 Advanced"),
                        selectedLevel,
                        val -> selectedLevel = val
                );
                binding.btnNext.setText("Continue");
                break;

            case 3:
                questionTitle = "What is your primary learning goal?";
                questionSubtitle = "Select what you wish to achieve most with your AI speaking coach.";
                renderSingleChoiceOptions(
                        Arrays.asList("Career Advancement", "Fluency & Pronunciation", "Exam Preparation (IELTS/TOEFL)", "Travel & Relocation", "Social Confidence"),
                        selectedGoal,
                        val -> selectedGoal = val
                );
                binding.btnNext.setText("Continue");
                break;

            case 4:
                questionTitle = "Which topics interest you most?";
                questionSubtitle = "Select up to 3 topics for your daily practice prompts.";
                renderMultiChoiceOptions(
                        Arrays.asList("Daily Life", "Business & Work", "Travel & Culture", "Science & Tech", "Entertainment", "Socializing"),
                        selectedTopics,
                        3
                );
                binding.btnNext.setText("Continue");
                break;

            case 5:
                questionTitle = "What is your main learning focus?";
                questionSubtitle = "Choose the core area you want your AI coach to evaluate closely.";
                renderSingleChoiceOptions(
                        Arrays.asList("Tense & Grammar Accuracy", "Vocabulary Expansion", "Reducing Hesitation (Um/Er)", "Natural Pronunciation"),
                        selectedFocus,
                        val -> selectedFocus = val
                );
                binding.btnNext.setText("Continue");
                break;

            case 6:
                questionTitle = "How long will you practice each day?";
                questionSubtitle = "Consistent short daily sessions produce the best long-term results.";
                renderSingleChoiceOptions(
                        Arrays.asList("5 mins/day", "10 mins/day", "15 mins/day", "20 mins/day"),
                        selectedPlan,
                        val -> selectedPlan = val
                );
                binding.btnNext.setText("Continue");
                break;

            case 7:
                questionTitle = "Enable daily practice reminders?";
                questionSubtitle = "Stay motivated with gentle daily notifications.";
                renderSingleChoiceOptions(
                        Arrays.asList("Yes, remind me daily", "No, I will practice on my own"),
                        isRemindersEnabled ? "Yes, remind me daily" : "No, I will practice on my own",
                        val -> isRemindersEnabled = val.startsWith("Yes")
                );
                binding.btnNext.setText("Build My AI Path");
                break;

            case 8:
                questionTitle = "Building your personalized AI path...";
                questionSubtitle = "Our system is configuring your topic prompts, grammar models, and goal benchmarks.";
                binding.preparationContainer.setVisibility(View.VISIBLE);
                binding.btnNext.setVisibility(View.GONE);
                break;

            case 9:
                questionTitle = "Confirm & Start Learning";
                questionSubtitle = "Review your personalized speaking coach preferences below.";
                binding.cardSummary.setVisibility(View.VISIBLE);
                updateSummaryView();
                binding.btnNext.setText("Confirm & Start Learning");
                break;
        }

        binding.tvQuestionTitle.setText(questionTitle);
        binding.tvQuestionSubtitle.setText(questionSubtitle);

        // Narrate prompt with TextToSpeech engine
        if (step != 8) {
            ttsHelper.speak(questionTitle + ". " + questionSubtitle);
        }
    }

    private void renderSingleChoiceOptions(List<String> options, String currentSelection, OnOptionSelected listener) {
        binding.optionsContainer.setVisibility(View.VISIBLE);
        for (String option : options) {
            boolean isSelected = option.equals(currentSelection);
            View pillView = createPillView(option, isSelected, v -> {
                listener.onSelected(option);
                ttsHelper.speak("Selected " + option);
                renderStep(currentStep);
            });
            binding.optionsContainer.addView(pillView);
        }
    }

    private void renderMultiChoiceOptions(List<String> options, List<String> currentSelections, int maxLimit) {
        binding.optionsContainer.setVisibility(View.VISIBLE);
        for (String option : options) {
            boolean isSelected = currentSelections.contains(option);
            View pillView = createPillView(option, isSelected, v -> {
                if (isSelected) {
                    currentSelections.remove(option);
                    ttsHelper.speak("Deselected " + option);
                } else {
                    if (currentSelections.size() < maxLimit) {
                        currentSelections.add(option);
                        ttsHelper.speak("Selected " + option);
                    } else {
                        Toast.makeText(this, "Select up to " + maxLimit + " topics", Toast.LENGTH_SHORT).show();
                    }
                }
                renderStep(currentStep);
            });
            binding.optionsContainer.addView(pillView);
        }
    }

    private View createPillView(String title, boolean isSelected, View.OnClickListener onClickListener) {
        TextView textView = new TextView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dpToPx(12));
        textView.setLayoutParams(params);
        textView.setPadding(dpToPx(20), dpToPx(16), dpToPx(20), dpToPx(16));

        textView.setText(title);
        textView.setTextSize(16);
        textView.setTypeface(null, isSelected ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);

        if (isSelected) {
            textView.setBackgroundResource(R.drawable.bg_pill_selected);
            textView.setTextColor(getColor(R.color.white));
        } else {
            textView.setBackgroundResource(R.drawable.bg_pill_unselected);
            textView.setTextColor(getColor(R.color.text_primary));
        }

        textView.setOnClickListener(onClickListener);
        return textView;
    }

    private void updateSummaryView() {
        binding.tvSummaryNativeLang.setText("• Native Language: " + selectedNativeLang);
        binding.tvSummaryLevel.setText("• English Level: " + selectedLevel);
        binding.tvSummaryGoal.setText("• Primary Goal: " + selectedGoal);
        binding.tvSummaryTopics.setText("• Topics: " + String.join(", ", selectedTopics));
        binding.tvSummaryFocus.setText("• Learning Focus: " + selectedFocus);
        binding.tvSummaryPlan.setText("• Daily Plan: " + selectedPlan + (isRemindersEnabled ? " (Reminders Active)" : ""));
    }

    private void completeOnboarding() {
        FirebaseUser user = null;
        try {
            user = FirebaseAuth.getInstance().getCurrentUser();
        } catch (Exception ignored) {
        }

        String uid = user != null ? user.getUid() : "guest_user";
        String email = (user != null && user.getEmail() != null) ? user.getEmail() : "guest@speakmate.app";

        UserProfile profile = new UserProfile(
                uid,
                email,
                selectedNativeLang,
                selectedLevel,
                selectedGoal,
                selectedTopics,
                selectedFocus,
                selectedPlan,
                isRemindersEnabled,
                true
        );

        profileRepository.saveUserProfile(profile).observe(this, resource -> {
            Toast.makeText(this, "Profile Saved! Starting SpeakMate...", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(OnboardingActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    interface OnOptionSelected {
        void onSelected(String option);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        prepHandler.removeCallbacksAndMessages(null);
        if (ttsHelper != null) {
            ttsHelper.shutdown();
        }
    }
}

// Integrated for SpeakMate release v1.0
