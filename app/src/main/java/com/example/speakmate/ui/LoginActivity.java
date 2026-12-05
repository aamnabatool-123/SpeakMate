package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.example.speakmate.MainActivity;
import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivityLoginBinding;
import com.example.speakmate.databinding.DialogAuthFormBinding;
import com.example.speakmate.repository.UserProfileRepository;
import com.example.speakmate.viewmodel.AuthViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.List;

/**
 * ELSA-inspired Welcome & Authentication Activity featuring auto-sliding 3-column photo grid cards,
 * 3-dot indicator, and dark navy glowing Material Design 3 UI wired with Firebase Auth.
 * Routes Continue as guest, Log in, and Sign up into the step-by-step OnboardingActivity setup.
 */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthViewModel authViewModel;
    private UserProfileRepository profileRepository;

    private BottomSheetDialog authDialog;
    private DialogAuthFormBinding dialogBinding;
    private boolean isSignUpMode = false;
    private boolean isUserInitiatedAuth = false;

    private final Handler autoScrollHandler = new Handler(Looper.getMainLooper());
    private Runnable autoScrollRunnable;
    private int currentCardIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        profileRepository = new UserProfileRepository(this);

        setupAutoSlidingCards();
        setupObservers();
        setupListeners();
    }

    private void setupAutoSlidingCards() {
        List<WelcomeCardAdapter.WelcomeCardItem> items = new ArrayList<>();
        items.add(new WelcomeCardAdapter.WelcomeCardItem(
                "FEATURE 01",
                "AI Speaking Coach",
                "Practice real English conversations anytime with instant AI guidance.",
                R.drawable.grid5, R.drawable.grid6, R.drawable.grid7,
                "Grammar", "Fluency", "Feedback"
        ));
        items.add(new WelcomeCardAdapter.WelcomeCardItem(
                "FEATURE 02",
                "Real-time Scoring",
                "Track your progress with instant accuracy, tense, and fluency scores.",
                R.drawable.grid8, R.drawable.grid9, R.drawable.grid10,
                "Tense", "Articles", "Word Order"
        ));
        items.add(new WelcomeCardAdapter.WelcomeCardItem(
                "FEATURE 03",
                "Interactive Topics",
                "Master daily routines, job interviews, and travel conversations.",
                R.drawable.grid11, R.drawable.grid12, R.drawable.grid13,
                "Beginner", "Intermediate", "Advanced"
        ));

        WelcomeCardAdapter adapter = new WelcomeCardAdapter(items);
        binding.viewPagerCards.setAdapter(adapter);

        binding.viewPagerCards.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                currentCardIndex = position;
                updateDotIndicators(position);
            }
        });

        autoScrollRunnable = new Runnable() {
            @Override
            public void run() {
                if (adapter.getItemCount() > 0) {
                    currentCardIndex = (currentCardIndex + 1) % adapter.getItemCount();
                    binding.viewPagerCards.setCurrentItem(currentCardIndex, true);
                    autoScrollHandler.postDelayed(this, 3500);
                }
            }
        };
        autoScrollHandler.postDelayed(autoScrollRunnable, 3500);
    }

    private void updateDotIndicators(int activePosition) {
        binding.dot1.setBackgroundResource(activePosition == 0 ? R.drawable.dot_indicator_active : R.drawable.dot_indicator_inactive);
        binding.dot2.setBackgroundResource(activePosition == 1 ? R.drawable.dot_indicator_active : R.drawable.dot_indicator_inactive);
        binding.dot3.setBackgroundResource(activePosition == 2 ? R.drawable.dot_indicator_active : R.drawable.dot_indicator_inactive);

        binding.dot1.getLayoutParams().width = activePosition == 0 ? dpToPx(24) : dpToPx(8);
        binding.dot2.getLayoutParams().width = activePosition == 1 ? dpToPx(24) : dpToPx(8);
        binding.dot3.getLayoutParams().width = activePosition == 2 ? dpToPx(24) : dpToPx(8);

        binding.dot1.requestLayout();
        binding.dot2.requestLayout();
        binding.dot3.requestLayout();
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    private void setupObservers() {
        // Observe existing session on activity startup
        authViewModel.getCurrentUserLiveData().observe(this, firebaseUser -> {
            if (firebaseUser != null && !isUserInitiatedAuth) {
                if (authDialog != null && authDialog.isShowing()) {
                    authDialog.dismiss();
                }
                // Existing session check
                if (profileRepository.isOnboardingCompleted()) {
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                } else {
                    startActivity(new Intent(LoginActivity.this, OnboardingActivity.class));
                }
                finish();
            }
        });

        // Observe auth result state (Loading, Success, Error)
        authViewModel.getAuthResultLiveData().observe(this, resource -> {
            if (resource == null) return;

            switch (resource.status) {
                case LOADING:
                    showAuthLoading(true);
                    break;
                case SUCCESS:
                    showAuthLoading(false);
                    if (authDialog != null && authDialog.isShowing()) {
                        authDialog.dismiss();
                    }
                    String userEmail = resource.data != null && resource.data.getEmail() != null ? resource.data.getEmail() : "";
                    Toast.makeText(this, "Welcome " + userEmail, Toast.LENGTH_SHORT).show();

                    // Always route newly logged in / signed up user into onboarding setup
                    navigateToOnboarding();
                    break;
                case ERROR:
                    showAuthLoading(false);
                    String errorMsg = resource.message != null ? resource.message : "Authentication error.";
                    Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }

    private void setupListeners() {
        binding.btnLogInOrSignUp.setOnClickListener(v -> showAuthBottomSheet());
        binding.btnContinueGuest.setOnClickListener(v -> navigateToOnboarding());
    }

    private void showAuthBottomSheet() {
        if (authDialog == null) {
            authDialog = new BottomSheetDialog(this, R.style.Theme_SpeakMate);
            dialogBinding = DialogAuthFormBinding.inflate(getLayoutInflater());
            authDialog.setContentView(dialogBinding.getRoot());

            dialogBinding.btnSubmit.setOnClickListener(v -> handleAuthSubmit());
            dialogBinding.btnToggleMode.setOnClickListener(v -> toggleAuthMode());
        }
        authDialog.show();
    }

    private void handleAuthSubmit() {
        if (dialogBinding == null) return;

        String email = dialogBinding.etEmail.getText() != null ? dialogBinding.etEmail.getText().toString().trim() : "";
        String password = dialogBinding.etPassword.getText() != null ? dialogBinding.etPassword.getText().toString().trim() : "";

        if (email.isEmpty()) {
            dialogBinding.tilEmail.setError("Email is required");
            return;
        }
        dialogBinding.tilEmail.setError(null);

        if (password.isEmpty() || password.length() < 6) {
            dialogBinding.tilPassword.setError("Password must be at least 6 characters");
            return;
        }
        dialogBinding.tilPassword.setError(null);

        isUserInitiatedAuth = true;
        if (isSignUpMode) {
            authViewModel.signUp(email, password);
        } else {
            authViewModel.login(email, password);
        }
    }

    private void toggleAuthMode() {
        if (dialogBinding == null) return;

        isSignUpMode = !isSignUpMode;
        if (isSignUpMode) {
            dialogBinding.tvFormHeading.setText("Create Account");
            dialogBinding.btnSubmit.setText("Sign Up");
            dialogBinding.btnToggleMode.setText("Already have an account? Sign In");
        } else {
            dialogBinding.tvFormHeading.setText("Sign In to SpeakMate");
            dialogBinding.btnSubmit.setText("Sign In");
            dialogBinding.btnToggleMode.setText("Don't have an account? Sign Up");
        }
    }

    private void showAuthLoading(boolean isLoading) {
        if (dialogBinding != null) {
            dialogBinding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            dialogBinding.btnSubmit.setEnabled(!isLoading);
            dialogBinding.btnToggleMode.setEnabled(!isLoading);
        }
    }

    private void navigateToOnboarding() {
        Intent intent = new Intent(this, OnboardingActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        autoScrollHandler.removeCallbacks(autoScrollRunnable);
    }
}
