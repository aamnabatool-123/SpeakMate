package com.example.speakmate.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.example.speakmate.databinding.ActivitySettingsBinding;
import com.example.speakmate.repository.AuthRepository;

/**
 * Settings screen with Profile Edit, Language, Notifications, Logout, and App Version.
 */
public class SettingsActivity extends AppCompatActivity {

    private ActivitySettingsBinding binding;
    private AuthRepository authRepository;
    private SharedPreferences settingsPrefs;

    private static final String PREF_SETTINGS = "speakmate_settings_prefs";
    private static final String KEY_APP_LANG = "app_language";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authRepository = new AuthRepository();
        settingsPrefs = getSharedPreferences(PREF_SETTINGS, MODE_PRIVATE);

        updateCurrentLanguageDisplay();
        setupListeners();
    }

    private void updateCurrentLanguageDisplay() {
        String langCode = settingsPrefs.getString(KEY_APP_LANG, "en");
        String langName = getLanguageName(langCode);
        binding.tvCurrentLanguage.setText(langName);
    }

    private String getLanguageName(String code) {
        switch (code) {
            case "ur": return "Urdu";
            case "es": return "Spanish";
            case "ar": return "Arabic";
            case "fr": return "French";
            case "zh": return "Chinese";
            case "tr": return "Turkish";
            case "de": return "German";
            case "en":
            default:
                return "English (US)";
        }
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.cardEditProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileEditActivity.class));
        });

        binding.cardLanguage.setOnClickListener(v -> showLanguageSelectorDialog());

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

    private void showLanguageSelectorDialog() {
        String[] languageNames = {
                "English (US)",
                "Urdu",
                "Spanish",
                "Arabic",
                "French",
                "Chinese",
                "Turkish",
                "German"
        };
        String[] languageCodes = {
                "en",
                "ur",
                "es",
                "ar",
                "fr",
                "zh",
                "tr",
                "de"
        };

        String currentCode = settingsPrefs.getString(KEY_APP_LANG, "en");
        int checkedItem = 0;
        for (int i = 0; i < languageCodes.length; i++) {
            if (languageCodes[i].equals(currentCode)) {
                checkedItem = i;
                break;
            }
        }

        new AlertDialog.Builder(this)
                .setTitle("Select Language")
                .setSingleChoiceItems(languageNames, checkedItem, (dialog, which) -> {
                    String selectedCode = languageCodes[which];
                    settingsPrefs.edit().putString(KEY_APP_LANG, selectedCode).apply();

                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(selectedCode));

                    dialog.dismiss();
                    updateCurrentLanguageDisplay();
                    Toast.makeText(this, "Language updated to " + languageNames[which], Toast.LENGTH_SHORT).show();
                    recreate();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

// Integrated for SpeakMate release v1.0
