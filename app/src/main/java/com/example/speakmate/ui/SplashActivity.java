package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.MainActivity;
import com.example.speakmate.databinding.ActivitySplashBinding;
import com.example.speakmate.repository.UserProfileRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Splash screen activity showing app logo and transitioning smoothly into
 * MainActivity, OnboardingActivity, or LoginActivity based on session and onboarding state.
 */
public class SplashActivity extends AppCompatActivity {

    private ActivitySplashBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            FirebaseUser currentUser = null;
            try {
                currentUser = FirebaseAuth.getInstance().getCurrentUser();
            } catch (Exception ignored) {}

            if (currentUser != null) {
                UserProfileRepository profileRepo = new UserProfileRepository(this);
                if (profileRepo.isOnboardingCompleted()) {
                    startActivity(new Intent(SplashActivity.this, MainActivity.class));
                } else {
                    startActivity(new Intent(SplashActivity.this, OnboardingActivity.class));
                }
            } else {
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            }
            finish();
        }, 1200);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}

// Integrated for SpeakMate release v1.0
