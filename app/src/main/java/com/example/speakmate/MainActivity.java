package com.example.speakmate;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.speakmate.databinding.ActivityMainBinding;
import com.example.speakmate.ui.DictionaryActivity;
import com.example.speakmate.ui.GrammarMasteryActivity;
import com.example.speakmate.ui.LoginActivity;
import com.example.speakmate.ui.ShadowingActivity;
import com.example.speakmate.ui.ShortVideosActivity;
import com.example.speakmate.ui.SoundPracticeActivity;
import com.example.speakmate.ui.SpeechAnalyzerActivity;
import com.example.speakmate.ui.UnitPreviewActivity;
import com.example.speakmate.ui.VoiceModulationActivity;
import com.example.speakmate.ui.fragment.CoachFragment;
import com.example.speakmate.ui.fragment.DiscoverFragment;
import com.example.speakmate.ui.fragment.LearnFragment;
import com.example.speakmate.ui.fragment.ProgressFragment;
import com.example.speakmate.ui.fragment.TodayFragment;
import com.example.speakmate.util.TextToSpeechHelper;
import com.example.speakmate.viewmodel.AuthViewModel;
import com.example.speakmate.viewmodel.SpeakingViewModel;
import com.google.firebase.auth.FirebaseUser;

/**
 * Main Activity providing the SpeakMate 5-tab main bottom navigation shell (Today, Learn, Coach, Discover, Progress),
 * and opening all sub-flows as full-screen activities with top back arrows.
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private AuthViewModel authViewModel;
    private SpeakingViewModel speakingViewModel;
    private TextToSpeechHelper ttsHelper;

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

        ttsHelper = new TextToSpeechHelper(this);

        initViewModels();
        setupBottomNavigation(savedInstanceState);
        setupHeaderObservers();
    }

    private void initViewModels() {
        authViewModel = new androidx.lifecycle.ViewModelProvider(this).get(AuthViewModel.class);
        speakingViewModel = new androidx.lifecycle.ViewModelProvider(this).get(SpeakingViewModel.class);
    }

    private void setupBottomNavigation(Bundle savedInstanceState) {
        binding.bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_today) {
                switchFragment(new TodayFragment(), "today");
                return true;
            } else if (itemId == R.id.nav_learn) {
                switchFragment(new LearnFragment(), "learn");
                return true;
            } else if (itemId == R.id.nav_coach) {
                switchFragment(new CoachFragment(), "coach");
                return true;
            } else if (itemId == R.id.nav_discover) {
                switchFragment(new DiscoverFragment(), "discover");
                return true;
            } else if (itemId == R.id.nav_progress) {
                switchFragment(new ProgressFragment(), "progress");
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            binding.bottomNavigationView.setSelectedItemId(R.id.nav_today);
        }
    }

    public void navigateToTab(int navItemId) {
        binding.bottomNavigationView.setSelectedItemId(navItemId);
    }

    private void switchFragment(Fragment fragment, String tag) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment, tag)
                .commit();
    }

    private void setupHeaderObservers() {
        authViewModel.getCurrentUserLiveData().observe(this, user -> {
            if (user != null) {
                binding.tvUserEmail.setText(user.getEmail());
                binding.btnSignOut.setText("Sign Out");
            } else {
                binding.tvUserEmail.setText("Guest Practice Mode");
                binding.btnSignOut.setText("Sign In");
            }
        });

        binding.btnQuickPracticeHeader.setOnClickListener(v -> openPracticeEvaluationDialog());
        binding.btnSignOut.setOnClickListener(v -> handleSignOutOrLogin());
    }

    public TextToSpeechHelper getTtsHelper() {
        return ttsHelper;
    }

    public void openSoundPracticeDialog() {
        startActivity(new Intent(this, SoundPracticeActivity.class));
    }

    public void openGrammarMasteryDialog() {
        startActivity(new Intent(this, GrammarMasteryActivity.class));
    }

    public void openVoiceModulationDialog() {
        startActivity(new Intent(this, VoiceModulationActivity.class));
    }

    public void openUnitPreviewDialog(String unitTitle) {
        Intent intent = new Intent(this, UnitPreviewActivity.class);
        intent.putExtra("unit_title", unitTitle);
        startActivity(intent);
    }

    public void openPracticeEvaluationDialog() {
        startActivity(new Intent(this, SpeechAnalyzerActivity.class));
    }

    private void handleSignOutOrLogin() {
        FirebaseUser user = authViewModel.getCurrentUser();
        if (user != null) {
            authViewModel.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        } else {
            startActivity(new Intent(this, LoginActivity.class));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ttsHelper != null) {
            ttsHelper.shutdown();
        }
    }
}
