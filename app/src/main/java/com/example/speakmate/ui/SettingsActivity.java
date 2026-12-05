package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.databinding.ActivitySettingsBinding;
import com.example.speakmate.repository.AuthRepository;

/**
 * Settings screen with Profile Edit, Language, Notifications, Logout, and App Version.
 */
public class SettingsActivity extends AppCompatActivity {

    private ActivitySettingsBinding binding;
    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authRepository = new AuthRepository();

        setupListeners();
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.cardEditProfile.setOnClickListener(v -> {
            // Open Edit Profile or trigger dialog
            Toast.makeText(this, "Profile Edit", Toast.LENGTH_SHORT).show();
        });

        binding.cardLanguage.setOnClickListener(v -> {
            Toast.makeText(this, "Language: English (US)", Toast.LENGTH_SHORT).show();
        });

        binding.switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(this, "Notifications " + (isChecked ? "Enabled" : "Disabled"), Toast.LENGTH_SHORT).show();
        });

        binding.btnLogout.setOnClickListener(v -> {
            authRepository.signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
