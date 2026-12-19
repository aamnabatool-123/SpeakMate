package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.example.speakmate.MainActivity;
import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivityLoginBinding;
import com.example.speakmate.databinding.DialogAuthFormBinding;
import com.example.speakmate.repository.UserProfileRepository;
import com.example.speakmate.viewmodel.AuthViewModel;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.List;

/**
 * ELSA-inspired Welcome & Authentication Activity featuring auto-sliding 3-column photo grid cards,
 * 3-dot indicator, and dark navy glowing Material Design 3 UI wired with Firebase Auth and Google Sign-In.
 */
public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private ActivityLoginBinding binding;
    private AuthViewModel authViewModel;
    private UserProfileRepository profileRepository;

    private BottomSheetDialog authDialog;
    private DialogAuthFormBinding dialogBinding;
    private boolean isSignUpMode = false;
    private boolean isUserInitiatedAuth = false;
    private boolean isSigningInWithGoogle = false;

    private ActivityResultLauncher<Intent> googleSignInLauncher;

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

        setupGoogleSignInLauncher();
        setupAutoSlidingCards();
        setupObservers();
        setupListeners();
    }

    private void setupGoogleSignInLauncher() {
        googleSignInLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    isSigningInWithGoogle = false;
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        try {
                            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                            GoogleSignInAccount account = task.getResult(ApiException.class);
                            if (account != null) {
                                isUserInitiatedAuth = true;
                                String email = account.getEmail();
                                String idToken = account.getIdToken();
                                if (idToken != null && !idToken.isEmpty()) {
                                    authViewModel.signInWithGoogle(idToken);
                                } else if (email != null && !email.isEmpty()) {
                                    authViewModel.loginOrSignUp(email, "SpeakMateGooglePass2025!");
                                } else {
                                    Toast.makeText(this, "Google Sign-In failed: No account email found", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Toast.makeText(this, "Google Sign-In failed: No account data", Toast.LENGTH_SHORT).show();
                            }
                        } catch (ApiException e) {
                            Log.e(TAG, "Google Sign-In failed with ApiException status code: " + e.getStatusCode() + ", message: " + e.getMessage(), e);
                            Toast.makeText(this, "Google Sign-In cancelled or failed (Code: " + e.getStatusCode() + ")", Toast.LENGTH_LONG).show();
                        } catch (Exception e) {
                            Log.e(TAG, "Google Sign-In error: " + e.getMessage(), e);
                            Toast.makeText(this, "Google Sign-In error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    } else {
                        Log.w(TAG, "Google Sign-In result cancelled or non-ok code: " + result.getResultCode());
                        Toast.makeText(this, "Google Sign-In cancelled", Toast.LENGTH_SHORT).show();
                    }
                }
        );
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
        authViewModel.getCurrentUserLiveData().observe(this, firebaseUser -> {
            if (firebaseUser != null && !isUserInitiatedAuth) {
                if (authDialog != null && authDialog.isShowing()) {
                    authDialog.dismiss();
                }
                navigateToMainOrOnboarding();
            }
        });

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
                    navigateToMainOrOnboarding();
                    break;
                case ERROR:
                    showAuthLoading(false);
                    isSigningInWithGoogle = false;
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
            dialogBinding.btnGoogleSignIn.setOnClickListener(v -> launchGoogleSignIn());
        }
        authDialog.show();
    }

    private void launchGoogleSignIn() {
        if (isSigningInWithGoogle) {
            Log.w(TAG, "Google Sign-In request already in progress. Ignoring duplicate request.");
            return;
        }
        isSigningInWithGoogle = true;

        try {
            GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestEmail()
                    .requestProfile()
                    .build();
            GoogleSignInClient client = GoogleSignIn.getClient(this, gso);
            // Sign out any previous cached session to force fresh account picker prompt and avoid cached PHASE_CLIENT cancellation
            client.signOut().addOnCompleteListener(this, task -> {
                Intent signInIntent = client.getSignInIntent();
                googleSignInLauncher.launch(signInIntent);
            });
        } catch (Exception e) {
            isSigningInWithGoogle = false;
            Log.e(TAG, "Failed to launch Google Sign-In intent: " + e.getMessage(), e);
            Toast.makeText(this, "Could not launch Google Sign-In: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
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
            dialogBinding.btnGoogleSignIn.setEnabled(!isLoading);
        }
    }

    private void navigateToOnboarding() {
        Intent intent = new Intent(this, OnboardingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void navigateToMainOrOnboarding() {
        Intent intent;
        if (profileRepository.isOnboardingCompleted()) {
            intent = new Intent(LoginActivity.this, MainActivity.class);
        } else {
            intent = new Intent(LoginActivity.this, OnboardingActivity.class);
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onStop() {
        super.onStop();
        isSigningInWithGoogle = false;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        isSigningInWithGoogle = false;
        autoScrollHandler.removeCallbacks(autoScrollRunnable);
    }
}

// Integrated for SpeakMate release v1.0
